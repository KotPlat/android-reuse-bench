package io.github.kotplat.reusebench.views.c

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.testing.TestLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** M5 testability (SPEC.md, "M5 protocol"). Lifecycle-aware collection on the JVM, with TestLifecycleOwner. */
@OptIn(ExperimentalCoroutinesApi::class)
class JvmReuseTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun t2_collectsOnlyWhileStarted() {
        val owner = TestLifecycleOwner(Lifecycle.State.CREATED, dispatcher)
        val flow = MutableSharedFlow<String>(extraBufferCapacity = 1)
        val seen = mutableListOf<String>()
        // C has no collection helper of its own: its screens write this AndroidX chain.
        flow.flowWithLifecycle(owner.lifecycle).onEach { seen += it }.launchIn(owner.lifecycleScope)
        flow.tryEmit("created")
        owner.currentState = Lifecycle.State.STARTED
        flow.tryEmit("started")
        owner.currentState = Lifecycle.State.CREATED
        flow.tryEmit("stopped")
        assertEquals(listOf("started"), seen)
    }
}
