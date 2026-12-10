package io.github.kotplat.reusebench.compose.d.reuse

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class Status(val isLoading: Boolean = false, val errorMessage: String? = null)

/**
 * Loading and error for a ViewModel. An interface cannot hold state, so the
 * ViewModel provides [statusFlow]; the interface brings the behaviour.
 */
interface HasScreenStatus {
    val statusFlow: MutableStateFlow<Status>

    val status: StateFlow<Status> get() = statusFlow

    /** Runs [block] with loading on; returns null and keeps the error if it fails. */
    suspend fun <T> withStatus(block: suspend () -> T): T? {
        statusFlow.value = Status(isLoading = true)
        return try {
            block().also { statusFlow.value = Status() }
        } catch (e: CancellationException) {
            throw e // never swallow cancellation
        } catch (e: Exception) {
            statusFlow.value = Status(errorMessage = e.message)
            null
        }
    }

    /** The UI calls this once it has shown the error, so it is not shown again. */
    fun errorShown() = statusFlow.update { it.copy(errorMessage = null) }
}
