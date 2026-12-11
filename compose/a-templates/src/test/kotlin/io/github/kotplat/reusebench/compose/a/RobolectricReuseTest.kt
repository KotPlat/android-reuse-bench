package io.github.kotplat.reusebench.compose.a

import android.app.Application
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import io.github.kotplat.reusebench.compose.a.reuse.AppScreen
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** M5 testability (SPEC.md, "M5 protocol"). AppScreen draws its own Snackbar host, so the test gives it a ViewModel. */
@RunWith(RobolectricTestRunner::class)
// SDK 35: Robolectric needs Java 21 to emulate SDK 36, and the project builds with Java 17.
@Config(application = Application::class, sdk = [35])
class RobolectricReuseTest {

    @get:Rule val rule = createComposeRule()

    data class TestState(override val isLoading: Boolean = false, override val errorMessage: String? = null) : ScreenState

    class TestViewModel(analytics: Analytics?) : BaseViewModel<TestState, Nothing>(TestState(), analytics, "test") {
        override fun TestState.withStatus(isLoading: Boolean, errorMessage: String?) = copy(isLoading = isLoading, errorMessage = errorMessage)
        fun load(block: suspend () -> Unit) = launchLoading(block)
    }

    @Test
    fun t4_showsTheErrorThenReportsItShown() {
        val viewModel = TestViewModel(null)
        viewModel.load { error("Boom") }
        rule.setContent { AppScreen(viewModel, title = "Test") { Text("content") } }
        assertShownThenReported { viewModel.uiState.value.errorMessage == null }
    }

    /** The Snackbar shows, then times out; the shared code reports it shown after that. */
    private fun assertShownThenReported(reported: () -> Boolean) {
        rule.onNodeWithText("Boom").assertExists()
        rule.mainClock.advanceTimeBy(10_000)
        rule.waitForIdle()
        assertEquals(true, reported())
    }
}
