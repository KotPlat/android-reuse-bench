package io.github.kotplat.reusebench.views.d

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.testing.TestLifecycleOwner
import io.github.kotplat.reusebench.views.d.reuse.CollectsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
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
        Screen(owner).collect(flow, seen)
        flow.tryEmit("created")
        owner.currentState = Lifecycle.State.STARTED
        flow.tryEmit("started")
        owner.currentState = Lifecycle.State.CREATED
        flow.tryEmit("stopped")
        assertEquals(listOf("started"), seen)
    }

    private class Screen(owner: TestLifecycleOwner) : CollectsState, LifecycleOwner by owner {
        fun collect(flow: Flow<String>, seen: MutableList<String>) = flow.collectOnStarted { seen += it }
    }
}
