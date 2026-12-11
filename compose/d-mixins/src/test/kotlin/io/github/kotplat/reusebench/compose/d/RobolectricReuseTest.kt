package io.github.kotplat.reusebench.compose.d

import android.app.Application
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import io.github.kotplat.reusebench.compose.d.reuse.ShowsStatus
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** M5 testability (SPEC.md, "M5 protocol"). ShowsStatus is an interface of composables, so the test makes an object. */
@RunWith(RobolectricTestRunner::class)
// SDK 35: Robolectric needs Java 21 to emulate SDK 36, and the project builds with Java 17.
@Config(application = Application::class, sdk = [35])
class RobolectricReuseTest {

    @get:Rule val rule = createComposeRule()

    @Test
    fun t4_showsTheErrorThenReportsItShown() {
        var shown = 0
        val screen = object : ShowsStatus {}
        rule.setContent {
            val snackbar = remember { SnackbarHostState() }
            screen.ErrorSnackbarEffect("Boom", snackbar, onShown = { shown++ })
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
