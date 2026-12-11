package io.github.kotplat.reusebench.compose.c

import android.app.Application
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import io.github.kotplat.reusebench.compose.c.reuse.ErrorSnackbarEffect
import io.github.kotplat.reusebench.compose.c.reuse.LocalAnalytics
import io.github.kotplat.reusebench.compose.c.reuse.TrackScreenOpened
import io.github.kotplat.reusebench.core.RecordingAnalytics
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** M5 testability (SPEC.md, "M5 protocol"). C logs and shows errors from composables. */
@RunWith(RobolectricTestRunner::class)
// SDK 35: Robolectric needs Java 21 to emulate SDK 36, and the project builds with Java 17.
@Config(application = Application::class, sdk = [35])
class RobolectricReuseTest {

    @get:Rule val rule = createComposeRule()

    @Test
    fun t1_logsScreenOpenedOnceAcrossRecreation() {
        val analytics = RecordingAnalytics()
        val tester = StateRestorationTester(rule)
        tester.setContent {
            CompositionLocalProvider(LocalAnalytics provides analytics) { TrackScreenOpened("test") }
        }
        rule.waitForIdle()
        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()
        assertEquals(listOf("opened:test"), analytics.events)
    }

    @Test
    fun t4_showsTheErrorThenReportsItShown() {
        var shown = 0
        rule.setContent {
            val snackbar = remember { SnackbarHostState() }
            ErrorSnackbarEffect("Boom", snackbar, onShown = { shown++ })
            SnackbarHost(snackbar)
        }
        assertShownThenReported { shown == 1 }
    }

    /** The Snackbar shows, then times out; the shared code reports it shown after that. */
    private fun assertShownThenReported(reported: () -> Boolean) {
        rule.onNodeWithText("Boom").assertExists()
        rule.mainClock.advanceTimeBy(10_000)
        rule.waitForIdle()
        assertEquals(true, reported())
    }
}
