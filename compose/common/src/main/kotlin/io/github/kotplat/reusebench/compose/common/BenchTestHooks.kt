package io.github.kotplat.reusebench.compose.common

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.kotplat.reusebench.core.FakeWalletRepository
import io.github.kotplat.reusebench.core.RecordingAnalytics

/**
 * Lets the instrumented tests (M3, Compose track) reach the app's own singletons, the same
 * way in every version: `EntryPointAccessors.fromApplication(app, BenchTestHooks::class.java)`.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface BenchTestHooks {
    fun fakeRepository(): FakeWalletRepository
    fun recordingAnalytics(): RecordingAnalytics
}
