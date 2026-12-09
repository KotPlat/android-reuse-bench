package io.github.kotplat.reusebench.compose.common

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.kotplat.reusebench.core.Analytics
import io.github.kotplat.reusebench.core.FakeWalletRepository
import io.github.kotplat.reusebench.core.RecordingAnalytics
import io.github.kotplat.reusebench.core.WalletRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WalletModule {
    @Provides @Singleton fun fakeRepository(): FakeWalletRepository = FakeWalletRepository()
    @Provides fun repository(fake: FakeWalletRepository): WalletRepository = fake
    @Provides @Singleton fun recordingAnalytics(): RecordingAnalytics = RecordingAnalytics()
    @Provides fun analytics(recording: RecordingAnalytics): Analytics = recording
}
