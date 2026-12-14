package io.github.alissonjr98.mylibrary.updater

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import io.github.alissonjr98.mylibrary.domain.updater.UpdateInfo
import io.github.alissonjr98.mylibrary.domain.updater.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Singleton

private class PlayStubUpdater : AppUpdater {
    override val channelName: String = "Google Play"
    override val supportsManualCheck: Boolean = false
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val state: StateFlow<UpdateState> = _state.asStateFlow()

    override suspend fun checkForUpdates(force: Boolean) = Unit
    override suspend fun downloadAndInstall(info: UpdateInfo) = Unit
    override suspend fun ignoreVersion(tagName: String) = Unit
    override fun openInstallPermissionSettings() = Unit
    override fun dismiss() = Unit
}

@Module
@InstallIn(SingletonComponent::class)
object FlavorUpdaterModule {

    @Provides
    @Singleton
    fun provideAppUpdater(): AppUpdater = PlayStubUpdater()
}
