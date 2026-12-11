package io.github.kotplat.reusebench.compose.b

import androidx.lifecycle.ViewModel
import io.github.kotplat.reusebench.compose.b.reuse.launchCatching
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** M5 testability (SPEC.md, "M5 protocol"). B shares only launchCatching here; the loading and error state is each ViewModel's own. */
@OptIn(ExperimentalCoroutinesApi::class)
class JvmReuseTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    // T1 and T3: no shared code. Each B ViewModel logs and clears its own error.

    @Test
    fun t2_failedLoadReachesOnError() {
        val viewModel = object : ViewModel() {}
        var caught: String? = null
        viewModel.launchCatching(onError = { caught = it.message }) { error("Boom") }
        assertEquals("Boom", caught)
    }
}
