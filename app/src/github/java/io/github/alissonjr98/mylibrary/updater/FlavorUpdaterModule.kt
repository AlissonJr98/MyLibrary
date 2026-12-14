package io.github.alissonjr98.mylibrary.updater

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import javax.inject.Singleton

private class GitHubStubUpdater : AppUpdater {
    override val channelName: String = "GitHub Releases"
    override val supportsManualCheck: Boolean = true
}

@Module
@InstallIn(SingletonComponent::class)
object FlavorUpdaterModule {

    @Provides
    @Singleton
    fun provideAppUpdater(): AppUpdater = GitHubStubUpdater()
}
