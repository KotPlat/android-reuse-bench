package io.github.kotplat.reusebench.compose.d.reuse

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/** UI mixin for screen objects: collect one-off events while STARTED. */
interface CollectsEvents {
    @Composable
    fun <T> EventsEffect(events: Flow<T>, onEvent: suspend (T) -> Unit) {
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        val currentOnEvent by rememberUpdatedState(onEvent)
        LaunchedEffect(events, lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { events.collect { currentOnEvent(it) } }
        }
    }
}
