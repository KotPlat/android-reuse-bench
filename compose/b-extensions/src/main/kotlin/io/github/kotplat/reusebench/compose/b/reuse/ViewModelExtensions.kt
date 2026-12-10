package io.github.kotplat.reusebench.compose.b.reuse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Runs [block] in viewModelScope; a failure goes to [onError] instead of
 * crashing. Cancellation is rethrown, never treated as an error.
 */
fun ViewModel.launchCatching(onError: (Exception) -> Unit, block: suspend () -> Unit): Job =
    viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError(e)
        }
    }
