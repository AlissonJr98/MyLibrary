package io.github.alissonjr98.mylibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.alissonjr98.mylibrary.data.preferences.AppSettings
import io.github.alissonjr98.mylibrary.data.preferences.AppSettingsPreferences
import io.github.alissonjr98.mylibrary.data.preferences.ThemeMode
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import io.github.alissonjr98.mylibrary.ui.MyLibraryAppRoot
import io.github.alissonjr98.mylibrary.ui.onboarding.OnboardingScreen
import io.github.alissonjr98.mylibrary.ui.theme.MyLibraryTheme
import io.github.alissonjr98.mylibrary.ui.updater.UpdateDialog
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appUpdater: AppUpdater

    @Inject
    lateinit var appSettingsPreferences: AppSettingsPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by appSettingsPreferences.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings(onboardingCompleted = true))
            val updateState by appUpdater.state.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()

            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            MyLibraryTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.dynamicColor
            ) {
                LaunchedEffect(Unit) {
                    appUpdater.checkForUpdates(force = false)
                }

                if (!settings.onboardingCompleted) {
                    OnboardingScreen(
                        onFinish = {
                            scope.launch { appSettingsPreferences.setOnboardingCompleted() }
                        }
                    )
                } else {
                    MyLibraryAppRoot()
                }

                UpdateDialog(
                    state = updateState,
                    onConfirmUpdate = { info ->
                        scope.launch { appUpdater.downloadAndInstall(info) }
                    },
                    onIgnoreVersion = { tag ->
                        scope.launch { appUpdater.ignoreVersion(tag) }
                    },
                    onOpenInstallPermission = {
                        appUpdater.openInstallPermissionSettings()
                    },
                    onDismiss = {
                        appUpdater.dismiss()
                    }
                )
            }
        }
    }
}
