package io.github.kotplat.reusebench.compose.b.reuse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.kotplat.reusebench.core.Analytics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Logs "screen ready" once, when [isLoading] first turns false. Call from
 * init after loading has started; a ViewModel outlives rotation, so it logs
 * once per screen.
 */
fun ViewModel.logReadyWhenLoaded(analytics: Analytics, screen: String, isLoading: Flow<Boolean>) {
    viewModelScope.launch {
        isLoading.first { !it }
        analytics.screenReady(screen)
    }
}
