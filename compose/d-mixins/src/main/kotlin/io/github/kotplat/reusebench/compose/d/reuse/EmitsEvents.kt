package io.github.kotplat.reusebench.compose.d.reuse

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow

/** One-off events. The ViewModel provides the [eventChannel]. */
interface EmitsEvents<E> {
    val eventChannel: Channel<E>

    /** Create it once (`eventChannel.receiveAsFlow()`), not in a getter: a new
     *  Flow on every read would restart any effect keyed on it. */
    val events: Flow<E>

    suspend fun emit(event: E) = eventChannel.send(event)
}
