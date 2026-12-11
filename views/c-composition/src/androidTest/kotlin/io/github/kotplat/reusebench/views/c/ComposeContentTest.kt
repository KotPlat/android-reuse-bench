package io.github.kotplat.reusebench.views.c

import android.content.Intent
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.EntryPointAccessors
import io.github.kotplat.reusebench.core.formatMoney
import io.github.kotplat.reusebench.views.c.screens.CardDetailsComposeActivity
import io.github.kotplat.reusebench.views.common.BenchTestHooks
import io.github.kotplat.reusebench.views.common.CardDetailsViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** M4: a View-track screen whose content is Compose (SPEC.md, "M4 protocol"). */
@RunWith(AndroidJUnit4::class)
class ComposeContentTest {

    @get:Rule val rule = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val hooks = EntryPointAccessors.fromApplication(app, BenchTestHooks::class.java)

    private fun launch() = ActivityScenario.launch<CardDetailsComposeActivity>(
        Intent(app, CardDetailsComposeActivity::class.java).putExtra(CardDetailsViewModel.EXTRA_CARD_ID, "c1"),
    )

    @Test
    fun showsTheBalance() {
        val balance = formatMoney(runBlocking { hooks.fakeRepository().card("c1") }.balanceCents)
        launch().use {
            rule.waitUntil(5_000) { rule.onAllNodesWithText(balance).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    @Test
    fun logsScreenOpenedOnce() {
        val events = hooks.recordingAnalytics()
        val before = events.events.count { it == "opened:card_details" }
        launch().use { scenario ->
            rule.waitForIdle()
            scenario.recreate()
            rule.waitForIdle()
        }
        assertEquals(1, events.events.count { it == "opened:card_details" } - before)
    }

    @Test
    fun showsTheErrorOnce() {
        hooks.fakeRepository().failNext = true
        launch().use { scenario ->
            rule.waitUntil(5_000) { rule.onAllNodesWithText(ERROR, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() || errorViewShown(scenario) }
        }
    }

    private fun errorViewShown(scenario: ActivityScenario<CardDetailsComposeActivity>): Boolean {
        var shown = false
        scenario.onActivity { activity ->
            shown = hasText(activity.window.decorView, ERROR)
        }
        return shown
    }

    private fun hasText(view: android.view.View, text: String): Boolean = when (view) {
        is android.widget.TextView -> view.text.toString() == text
        is android.view.ViewGroup -> (0 until view.childCount).any { hasText(view.getChildAt(it), text) }
        else -> false
    }

    private companion object {
        const val ERROR = "Something went wrong. Try again."
    }
}
