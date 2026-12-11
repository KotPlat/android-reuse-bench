package io.github.kotplat.reusebench.compose.a

import io.github.kotplat.reusebench.compose.a.reuse.BaseViewModel
import io.github.kotplat.reusebench.compose.a.reuse.ScreenState
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.RecordingAnalytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** M5 testability (SPEC.md, "M5 protocol"). T1 to T3 test BaseViewModel on the JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class JvmReuseTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    data class TestState(override val isLoading: Boolean = false, override val errorMessage: String? = null) : ScreenState

    class TestViewModel(analytics: Analytics?) : BaseViewModel<TestState, Nothing>(TestState(), analytics, "test") {
        override fun TestState.withStatus(isLoading: Boolean, errorMessage: String?) = copy(isLoading = isLoading, errorMessage = errorMessage)
        fun load(block: suspend () -> Unit) = launchLoading(block)
    }

    @Test
    fun t1_logsScreenOpenedOncePerViewModel() {
        val analytics = RecordingAnalytics()
        TestViewModel(analytics)
        assertEquals(listOf("opened:test"), analytics.events)
    }

    @Test
    fun t2_failedLoadEndsWithTheError() {
        val viewModel = TestViewModel(null)
        viewModel.load { error("Boom") }
        assertEquals(TestState(isLoading = false, errorMessage = "Boom"), viewModel.uiState.value)
    }

    @Test
    fun t3_errorShownClearsTheError() {
        val viewModel = TestViewModel(null)
        viewModel.load { error("Boom") }
        viewModel.errorShown()
        assertNull(viewModel.uiState.value.errorMessage)
    }
}
