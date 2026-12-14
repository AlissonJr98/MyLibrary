package io.github.alissonjr98.mylibrary.updater

import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import io.github.alissonjr98.mylibrary.domain.updater.UpdateInfo
import io.github.alissonjr98.mylibrary.domain.updater.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayAppUpdater @Inject constructor(
    @ApplicationContext private val context: Context
) : AppUpdater {

    override val channelName: String = "Google Play"
    override val supportsManualCheck: Boolean = false

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val state: StateFlow<UpdateState> = _state.asStateFlow()

    override suspend fun checkForUpdates(force: Boolean) {
        val manager = AppUpdateManagerFactory.create(context)
        manager.appUpdateInfo.addOnSuccessListener { info ->
            val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            if (!available) {
                _state.value = UpdateState.Idle
            }
        }
    }

    override suspend fun downloadAndInstall(info: UpdateInfo) = Unit
    override suspend fun ignoreVersion(tagName: String) = Unit
    override fun openInstallPermissionSettings() = Unit
    override fun dismiss() {
        _state.value = UpdateState.Idle
    }
}
