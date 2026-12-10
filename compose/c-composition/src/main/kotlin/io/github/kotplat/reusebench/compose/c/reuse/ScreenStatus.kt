package io.github.kotplat.reusebench.compose.c.reuse

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Status(val isLoading: Boolean = false, val errorMessage: String? = null)

/** Loading and error for one screen. ViewModels get it with `ScreenStatus by StatusHolder()`. */
interface ScreenStatus {
    val status: StateFlow<Status>

    /** Runs [block] with loading on; returns null and keeps the error if it fails. */
    suspend fun <T> track(block: suspend () -> T): T?

    /** The UI calls this once it has shown the error, so it is not shown again. */
    fun errorShown()
}

class StatusHolder(loading: Boolean = false) : ScreenStatus {
    private val _status = MutableStateFlow(Status(isLoading = loading))
    override val status: StateFlow<Status> = _status.asStateFlow()

    override suspend fun <T> track(block: suspend () -> T): T? {
        _status.value = Status(isLoading = true)
        return try {
            block().also { _status.value = Status() }
        } catch (e: CancellationException) {
            throw e // never swallow cancellation
        } catch (e: Exception) {
            _status.value = Status(errorMessage = e.message)
            null
        }
    }

    override fun errorShown() = _status.update { it.copy(errorMessage = null) }
}
