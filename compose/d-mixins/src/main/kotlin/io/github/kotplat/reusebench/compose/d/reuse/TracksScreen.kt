package io.github.kotplat.reusebench.compose.d.reuse

import io.github.kotplat.reusebench.core.Analytics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

/**
 * ViewModels that log "screen opened". Call [trackOpened] from init: a
 * ViewModel outlives rotation, so it logs once per screen. Implement
 * [analyticsName] as a getter (`get() = "transfer"`), so it is ready in init
 * whatever the declaration order.
 */
interface TracksScreen {
    val analytics: Analytics
    val analyticsName: String

    fun trackOpened() = analytics.screenOpened(analyticsName)

    /**
     * Logs "screen ready" once, when loading first finishes. Launch it from
     * init after loading has started. Screens with nothing to load pass no status.
     */
    suspend fun trackReady(status: Flow<Status> = flowOf(Status())) {
        status.first { !it.isLoading }
        analytics.screenReady(analyticsName)
    }
}
