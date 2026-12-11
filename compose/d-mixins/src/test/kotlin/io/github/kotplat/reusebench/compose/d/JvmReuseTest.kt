package io.github.kotplat.reusebench.compose.d

import io.github.kotplat.reusebench.compose.d.reuse.HasScreenStatus
import io.github.kotplat.reusebench.compose.d.reuse.Status
import io.github.kotplat.reusebench.compose.d.reuse.TracksScreen
import io.github.kotplat.reusebench.core.RecordingAnalytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** M5 testability (SPEC.md, "M5 protocol"). The mixins work on plain objects. */
@OptIn(ExperimentalCoroutinesApi::class)
class JvmReuseTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private class Holder : HasScreenStatus {
        override val statusFlow = MutableStateFlow(Status())
    }

    @Test
    fun t1_logsScreenOpened() {
        val recording = RecordingAnalytics()
        object : TracksScreen {
            override val analytics = recording
            override val analyticsName = "test"
        }.trackOpened()
        assertEquals(listOf("opened:test"), recording.events)
    }

    @Test
    fun t2_failedLoadEndsWithTheError() = runTest {
        val holder = Holder()
        holder.withStatus { error("Boom") }
        assertEquals(Status(isLoading = false, errorMessage = "Boom"), holder.status.value)
    }

    @Test
    fun t3_errorShownClearsTheError() = runTest {
        val holder = Holder()
        holder.withStatus { error("Boom") }
        holder.errorShown()
        assertEquals(Status(), holder.status.value)
    }
}
