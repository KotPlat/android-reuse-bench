package io.github.kotplat.reusebench.compose.b

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.EntryPointAccessors
import io.github.kotplat.reusebench.compose.common.BenchTestHooks
import io.github.kotplat.reusebench.core.formatMoney
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * M3 safety tests, Compose track (SPEC.md, "M3 protocol, Compose track").
 * The same code in every Compose version apart from the package.
 */
@RunWith(AndroidJUnit4::class)
class SafetyTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val hooks = EntryPointAccessors.fromApplication(app, BenchTestHooks::class.java)
    private val repository = hooks.fakeRepository()
    private val analytics = hooks.recordingAnalytics()

    // ---------------------------------------------------------------- K7, K8 and a sanity check
    @Test
    fun cardDetailsShowsTheBalance() {
        val expected = currentBalance()
        openCardDetails()
        assertTrue("balance $expected not shown", waitFor { onCardDetails() && hasText(expected) })
    }

    // ---------------------------------------------------------------- K1
    @Test
    fun noCollectorWhileStopped() {
        openCardDetails()
        assertTrue(waitFor { onCardDetails() && hasText(currentBalanceCached) })
        rule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        Thread.sleep(1_000)
        assertEquals("collectors on Card details state while stopped", 0, cardDetailsSubscribers())
    }

    // ---------------------------------------------------------------- K2
    @Test
    fun errorAppears() {
        waitForHome()
        repository.failNext = true
        clickFirstCard()
        assertTrue("error never shown", waitFor(8_000) { hasText(ERROR) })
    }

    // ---------------------------------------------------------------- K3
    @Test
    fun errorIsNotShownAgainAfterRotation() {
        waitForHome()
        repository.failNext = true
        clickFirstCard()
        assertTrue("error never shown", waitFor(8_000) { hasText(ERROR) })
        // The Snackbar's timeout runs on the Compose test clock, so move it on.
        rule.mainClock.advanceTimeBy(10_000)
        assertTrue("error never went away", waitFor(5_000) { !hasText(ERROR) })
        rule.activityRule.scenario.recreate()
        Thread.sleep(2_000)
        assertFalse("error shown again after rotation", hasText(ERROR))
    }

    // ---------------------------------------------------------------- K4
    @Test
    fun loadingIsShownWhileLoading() {
        waitForHome()
        clickFirstCard()
        assertTrue("no progress indicator while loading", waitFor(3_000, pollMillis = 20) { progressShown() })
    }

    // ---------------------------------------------------------------- K6
    @Test
    fun loadingGoesAwayAfterTheDataArrives() {
        val expected = currentBalance()
        openCardDetails()
        assertTrue(waitFor { onCardDetails() && hasText(expected) })
        assertTrue("still loading after the data arrived", waitFor(3_000) { !progressShown() })
    }

    // ---------------------------------------------------------------- K5
    @Test
    fun cardDetailsLogsScreenOpenedOnce() {
        val before = analytics.events.count { it == "opened:card_details" }
        openCardDetails()
        assertTrue(waitFor { onCardDetails() })
        rule.activityRule.scenario.recreate()
        Thread.sleep(1_000)
        assertEquals(1, analytics.events.count { it == "opened:card_details" } - before)
    }

    // ---------------------------------------------------------------- helpers

    private var currentBalanceCached = ""

    private fun currentBalance(): String =
        formatMoney(runBlocking { repository.card("c1") }.balanceCents).also { currentBalanceCached = it }

    private fun waitForHome() {
        assertTrue("Home not shown", waitFor(10_000) { hasText("National Bank") })
    }

    private fun clickFirstCard() {
        rule.onAllNodesWithText("National Bank").onFirst().performClick()
    }

    private fun openCardDetails() {
        if (currentBalanceCached.isEmpty()) currentBalance()
        waitForHome()
        clickFirstCard()
    }

    private fun onCardDetails() = hasText("Card")

    private fun hasText(text: String) = try {
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    } catch (e: Throwable) {
        false
    }

    private fun progressShown() = try {
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .fetchSemanticsNodes().isNotEmpty()
    } catch (e: Throwable) {
        false
    }

    private fun waitFor(timeoutMillis: Long = 6_000, pollMillis: Long = 100, condition: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMillis
        while (System.currentTimeMillis() < end) {
            if (condition()) return true
            Thread.sleep(pollMillis)
        }
        return condition()
    }

    /** Collectors on every MutableStateFlow of the CardDetailsViewModel, including delegates. */
    private fun cardDetailsSubscribers(): Int {
        var total = -1
        rule.activityRule.scenario.onActivity { activity ->
            val all = allViewModels(activity.viewModelStore)
            val viewModel = all.firstOrNull { it.javaClass.simpleName.startsWith("CardDetailsViewModel") }
            total = viewModel?.let { flowsIn(it).sumOf { flow -> flow.subscriptionCount.value } } ?: -1
        }
        return total
    }

    /**
     * Every ViewModel reachable from the activity's store: the activity's own,
     * and those of each navigation entry, wherever the library keeps their
     * stores. Searches a few levels of fields, maps and collections.
     */
    private fun allViewModels(store: ViewModelStore): List<ViewModel> {
        val found = LinkedHashSet<ViewModel>()
        val seen = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Any, Boolean>())
        fun visit(value: Any?, depth: Int) {
            if (value == null || depth > 12 || !seen.add(value)) return
            when (value) {
                is ViewModel -> found += value
                is Map<*, *> -> value.values.forEach { visit(it, depth + 1) }
                is Iterable<*> -> value.forEach { visit(it, depth + 1) }
                is Array<*> -> value.forEach { visit(it, depth + 1) }
                else -> {
                    val name = value.javaClass.name
                    if (!name.startsWith("androidx.") && !name.startsWith("dagger.")) return
                }
            }
            if (value is Map<*, *> || value is Iterable<*> || value is Array<*>) return
            for (field in fieldsOf(value.javaClass)) {
                field.isAccessible = true
                visit(field.get(value), depth + 1)
            }
        }
        visit(store, 0)
        if (found.none { it.javaClass.simpleName.startsWith("CardDetailsViewModel") }) {
            android.util.Log.w("SafetyTest", "not found; seen: " + seen.map { it.javaClass.name }.distinct())
        }
        return found.toList()
    }

    private fun flowsIn(target: Any, depth: Int = 0): List<MutableStateFlow<*>> {
        if (depth > 1) return emptyList()
        return fieldsOf(target.javaClass).flatMap { field ->
            field.isAccessible = true
            when (val value = field.get(target)) {
                is MutableStateFlow<*> -> listOf(value)
                null -> emptyList()
                else -> if (value.javaClass.name.startsWith("io.github.kotplat")) flowsIn(value, depth + 1) else emptyList()
            }
        }
    }

    private fun fieldsOf(type: Class<*>): List<java.lang.reflect.Field> =
        generateSequence(type) { it.superclass }.takeWhile { it != Any::class.java }
            .flatMap { it.declaredFields.asSequence() }
            .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }.toList()

    private companion object {
        const val ERROR = "Something went wrong. Try again."
    }
}
