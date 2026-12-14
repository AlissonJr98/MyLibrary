package io.github.alissonjr98.mylibrary.updater

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import javax.inject.Singleton

private class PlayStubUpdater : AppUpdater {
    override val channelName: String = "Google Play"
    override val supportsManualCheck: Boolean = false
}

@Module
@InstallIn(SingletonComponent::class)
object FlavorUpdaterModule {

    @Provides
    @Singleton
    fun provideAppUpdater(): AppUpdater = PlayStubUpdater()
}
