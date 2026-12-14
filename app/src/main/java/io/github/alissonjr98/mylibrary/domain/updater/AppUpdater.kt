package io.github.alissonjr98.mylibrary.domain.updater

import kotlinx.coroutines.flow.StateFlow

interface AppUpdater {
    val channelName: String
    val supportsManualCheck: Boolean
    val state: StateFlow<UpdateState>

    suspend fun checkForUpdates(force: Boolean = false)
    suspend fun downloadAndInstall(info: UpdateInfo)
    suspend fun ignoreVersion(tagName: String)
    fun openInstallPermissionSettings()
    fun dismiss()
}
