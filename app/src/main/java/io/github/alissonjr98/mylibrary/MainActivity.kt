package io.github.alissonjr98.mylibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import io.github.alissonjr98.mylibrary.domain.updater.UpdateState
import io.github.alissonjr98.mylibrary.ui.theme.MyLibraryTheme
import io.github.alissonjr98.mylibrary.ui.updater.UpdateDialog
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appUpdater: AppUpdater

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyLibraryTheme {
                val updateState by appUpdater.state.collectAsStateWithLifecycle()
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    appUpdater.checkForUpdates(force = false)
                }

                SetupWelcomeScreen(
                    channelName = appUpdater.channelName,
                    versionName = BuildConfig.VERSION_NAME,
                    supportsManualCheck = appUpdater.supportsManualCheck,
                    isUpToDate = updateState is UpdateState.UpToDate,
                    onCheckUpdates = {
                        scope.launch { appUpdater.checkForUpdates(force = true) }
                    }
                )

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

@Composable
private fun SetupWelcomeScreen(
    channelName: String,
    versionName: String,
    supportsManualCheck: Boolean,
    isUpToDate: Boolean,
    onCheckUpdates: () -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.setup_welcome_title),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.setup_welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.setup_channel_label, channelName),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.setup_version_label, versionName),
                    style = MaterialTheme.typography.labelLarge
                )
                if (supportsManualCheck) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = onCheckUpdates) {
                        Text(stringResource(R.string.update_check_button))
                    }
                    if (isUpToDate) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.update_up_to_date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
