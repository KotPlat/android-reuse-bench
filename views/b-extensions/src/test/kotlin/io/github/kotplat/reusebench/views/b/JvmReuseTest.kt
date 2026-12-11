package io.github.kotplat.reusebench.views.b

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.testing.TestLifecycleOwner
import io.github.kotplat.reusebench.views.b.reuse.collectOnStarted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
        flow.collectOnStarted(owner) { seen += it }
        flow.tryEmit("created")
        owner.currentState = Lifecycle.State.STARTED
        flow.tryEmit("started")
        owner.currentState = Lifecycle.State.CREATED
        flow.tryEmit("stopped")
        assertEquals(listOf("started"), seen)
    }
}
