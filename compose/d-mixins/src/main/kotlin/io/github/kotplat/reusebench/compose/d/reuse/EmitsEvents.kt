package io.github.kotplat.reusebench.compose.d.reuse

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** One-off events. The ViewModel provides the [eventChannel]. */
interface EmitsEvents<E> {
    val eventChannel: Channel<E>

    val events: Flow<E> get() = eventChannel.receiveAsFlow()

    suspend fun emit(event: E) = eventChannel.send(event)
}
