package io.github.alissonjr98.mylibrary.domain.updater

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val progress: Float, val info: UpdateInfo) : UpdateState
    data object Verifying : UpdateState
    data object Installing : UpdateState
    data object NeedsInstallPermission : UpdateState
    data class Error(val message: String) : UpdateState
}
