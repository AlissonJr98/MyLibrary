package io.github.alissonjr98.mylibrary.ui.updater

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.alissonjr98.mylibrary.R
import io.github.alissonjr98.mylibrary.domain.updater.UpdateInfo
import io.github.alissonjr98.mylibrary.domain.updater.UpdateState

@Composable
fun UpdateDialog(
    state: UpdateState,
    onConfirmUpdate: (UpdateInfo) -> Unit,
    onIgnoreVersion: (String) -> Unit,
    onOpenInstallPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        is UpdateState.Available -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Text(stringResource(R.string.update_available_title, state.info.versionName))
                },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = state.info.changelog.ifBlank {
                                stringResource(R.string.update_no_changelog)
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { onConfirmUpdate(state.info) }) {
                        Text(stringResource(R.string.update_action_now))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onIgnoreVersion(state.info.tagName) }) {
                        Text(stringResource(R.string.update_action_ignore))
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_action_later))
                    }
                }
            )
        }

        is UpdateState.Downloading -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(R.string.update_downloading_title)) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { state.progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${(state.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                confirmButton = {}
            )
        }

        UpdateState.Verifying -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text(stringResource(R.string.update_verifying_title)) },
                text = { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) },
                confirmButton = {}
            )
        }

        UpdateState.NeedsInstallPermission -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_permission_title)) },
                text = { Text(stringResource(R.string.update_permission_message)) },
                confirmButton = {
                    TextButton(onClick = onOpenInstallPermission) {
                        Text(stringResource(R.string.update_permission_action))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_action_later))
                    }
                }
            )
        }

        is UpdateState.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_error_title)) },
                text = { Text(state.message) },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(android.R.string.ok))
                    }
                }
            )
        }

        else -> Unit
    }
}
