package io.github.kotplat.reusebench.compose.b.reuse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Runs [block] in viewModelScope; a failure goes to [onError] instead of crashing. */
fun ViewModel.launchCatching(onError: (Throwable) -> Unit, block: suspend () -> Unit): Job =
    viewModelScope.launch { runCatching { block() }.onFailure(onError) }
