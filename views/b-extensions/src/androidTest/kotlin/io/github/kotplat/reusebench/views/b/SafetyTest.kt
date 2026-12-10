package io.github.kotplat.reusebench.views.b

import android.app.Application
import android.content.Intent
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.viewbinding.ViewBinding
import dagger.hilt.android.EntryPointAccessors
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.b.screens.CardDetailsActivity
import io.github.kotplat.reusebench.views.b.screens.SplashActivity
import io.github.kotplat.reusebench.views.b.screens.TransferActivity
import io.github.kotplat.reusebench.views.common.BenchTestHooks
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import io.github.kotplat.reusebench.views.common.R
import io.github.kotplat.reusebench.views.common.TransferViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.hamcrest.Matchers.allOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * M3 safety tests (SPEC.md, "M3 protocol"). The same code in every View
 * version apart from the package. Each test shows one kind of mistake.
 */
@RunWith(AndroidJUnit4::class)
class SafetyTest {

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val hooks = EntryPointAccessors.fromApplication(app, BenchTestHooks::class.java)
    private val repository = hooks.fakeRepository()
    private val analytics = hooks.recordingAnalytics()

    // ---------------------------------------------------------------- V1, V2, V8
    @Test
    fun cardDetailsShowsTheBalance() {
        val expected = currentBalance()
        cardDetails().use {
            assertTrue("balance $expected not shown", waitFor { displayedWithText(R.id.balance, expected) })
        }
    }

    // ---------------------------------------------------------------- V3
    @Test
    fun cardDetailsDoesNotUpdateWhileStopped() {
        val before = currentBalance()
        cardDetails().use { scenario ->
            assertTrue(waitFor { text(scenario, R.id.balance) == before })
            scenario.moveToState(Lifecycle.State.CREATED)
            runBlocking { repository.transfer("c1", "01000000000", 100) }
            scenario.onActivity { ViewModelProvider(it)[CardDetailsViewModel::class.java].load() }
            Thread.sleep(2_000)
            assertEquals("the stopped screen was updated", before, text(scenario, R.id.balance))
            scenario.moveToState(Lifecycle.State.RESUMED)
            val after = formatMoney(runBlocking { repository.card("c1") }.balanceCents)
            assertTrue("no update after resuming", waitFor { text(scenario, R.id.balance) == after })
        }
    }

    // ---------------------------------------------------------------- V4
    @Test
    fun pickerHasOneCollectorPerView() {
        transfer().use { scenario ->
            assertTrue(waitFor { picker(scenario)?.isResumed == true })
            Thread.sleep(500)
            val before = uiStateSubscribers(scenario)
            scenario.onActivity { activity ->
                val fragments = activity.supportFragmentManager
                val picker = checkNotNull(fragments.findFragmentById(R.id.pickerContainer))
                fragments.beginTransaction().detach(picker).commitNow()
                fragments.beginTransaction().attach(picker).commitNow()
            }
            Thread.sleep(500)
            assertEquals("collectors on TransferViewModel.uiState", before, uiStateSubscribers(scenario))
        }
    }

    // ---------------------------------------------------------------- V5
    @Test
    fun pickerDropsItsBindingWithItsView() {
        transfer().use { scenario ->
            assertTrue(waitFor { picker(scenario)?.isResumed == true })
            var retained: String? = null
            scenario.onActivity { activity ->
                val fragments = activity.supportFragmentManager
                val picker = checkNotNull(fragments.findFragmentById(R.id.pickerContainer))
                fragments.beginTransaction().detach(picker).commitNow()
                retained = findViewBinding(picker)
            }
            assertEquals("a ViewBinding outlives the Fragment's view", null, retained)
        }
    }

    // ---------------------------------------------------------------- V6
    @Test
    fun errorIsNotShownAgainAfterRotation() {
        repository.failNext = true
        cardDetails().use { scenario ->
            assertTrue("error never shown", waitFor { displayedWithText(null, ERROR) })
            scenario.recreate()
            Thread.sleep(1_500)
            assertFalse("error shown again after rotation", displayedWithText(null, ERROR))
        }
    }

    // ---------------------------------------------------------------- V7
    @Test
    fun splashReachesHome() {
        ActivityScenario.launch(SplashActivity::class.java).use {
            assertTrue("Home not shown", waitFor { displayed(R.id.cards) })
        }
    }

    // ---------------------------------------------------------------- V9
    @Test
    fun cardDetailsLogsScreenOpenedOnce() {
        val before = analytics.events.count { it == "opened:card_details" }
        cardDetails().use { scenario ->
            Thread.sleep(500)
            scenario.recreate()
            Thread.sleep(500)
        }
        assertEquals(1, analytics.events.count { it == "opened:card_details" } - before)
    }

    // ---------------------------------------------------------------- helpers

    private fun cardDetails(): ActivityScenario<CardDetailsActivity> = ActivityScenario.launch(
        Intent(app, CardDetailsActivity::class.java).putExtra(CardDetailsViewModel.EXTRA_CARD_ID, "c1"),
    )

    private fun transfer(): ActivityScenario<TransferActivity> = ActivityScenario.launch(TransferActivity::class.java)

    private fun currentBalance() = formatMoney(runBlocking { repository.card("c1") }.balanceCents)

    private fun picker(scenario: ActivityScenario<TransferActivity>): Fragment? {
        var fragment: Fragment? = null
        scenario.onActivity { fragment = it.supportFragmentManager.findFragmentById(R.id.pickerContainer) }
        return fragment
    }

    private fun uiStateSubscribers(scenario: ActivityScenario<TransferActivity>): Int {
        var count = -1
        scenario.onActivity {
            val state = ViewModelProvider(it)[TransferViewModel::class.java].uiState
            count = (state as MutableStateFlow<*>).subscriptionCount.value
        }
        return count
    }

    private fun <A : android.app.Activity> text(scenario: ActivityScenario<A>, id: Int): String? {
        var value: String? = null
        scenario.onActivity { value = it.findViewById<TextView>(id)?.text?.toString() }
        return value
    }

    private fun displayed(id: Int): Boolean = try {
        onView(withId(id)).check(matches(isDisplayed())); true
    } catch (e: Throwable) {
        false
    }

    private fun displayedWithText(id: Int?, text: String): Boolean = try {
        val matcher = if (id == null) withText(text) else allOf(withId(id), withText(text))
        onView(matcher).check(matches(isDisplayed())); true
    } catch (e: Throwable) {
        android.util.Log.w("SafetyTest", "not displayed", e); false
    }

    private fun waitFor(timeoutMillis: Long = 5_000, condition: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMillis
        while (System.currentTimeMillis() < end) {
            if (condition()) return true
            Thread.sleep(100)
        }
        return condition()
    }

    /** A ViewBinding held by the Fragment, directly or one object deep (a delegate). */
    private fun findViewBinding(fragment: Fragment): String? {
        fun fieldsOf(type: Class<*>, stopAt: Class<*>): List<java.lang.reflect.Field> =
            generateSequence(type) { it.superclass }.takeWhile { it != stopAt && it != Any::class.java }
                .flatMap { it.declaredFields.asSequence() }.toList()
        for (field in fieldsOf(fragment.javaClass, Fragment::class.java)) {
            field.isAccessible = true
            val value = field.get(fragment) ?: continue
            if (value is ViewBinding) return field.name
            if (value is View || value.javaClass.name.startsWith("java.")) continue
            for (inner in fieldsOf(value.javaClass, Any::class.java)) {
                if (java.lang.reflect.Modifier.isStatic(inner.modifiers)) continue
                inner.isAccessible = true
                if (inner.get(value) is ViewBinding) return "${field.name}.${inner.name}"
            }
        }
        return null
    }

    private companion object {
        const val ERROR = "Something went wrong. Try again."
    }
}
