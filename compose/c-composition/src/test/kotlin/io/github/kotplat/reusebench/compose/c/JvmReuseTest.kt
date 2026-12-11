package io.github.kotplat.reusebench.compose.c

import io.github.kotplat.reusebench.compose.c.reuse.Status
import io.github.kotplat.reusebench.compose.c.reuse.StatusHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** M5 testability (SPEC.md, "M5 protocol"). StatusHolder needs no ViewModel. */
@OptIn(ExperimentalCoroutinesApi::class)
class JvmReuseTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    // T1: C logs from a composable, so it is in RobolectricReuseTest.

    @Test
    fun t2_failedLoadEndsWithTheError() = runTest {
        val holder = StatusHolder()
        holder.track { error("Boom") }
        assertEquals(Status(isLoading = false, errorMessage = "Boom"), holder.status.value)
    }

    @Test
    fun t3_errorShownClearsTheError() = runTest {
        val holder = StatusHolder()
        holder.track { error("Boom") }
        holder.errorShown()
        assertEquals(Status(), holder.status.value)
    }
}
