package eu.kanade.presentation.more.settings.screen.data

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.util.Screen
import eu.kanade.presentation.util.relativeTimeSpanString
import eu.kanade.tachiyomi.data.backup.create.BackupCreateJob
import eu.kanade.tachiyomi.data.backup.restore.BackupRestoreJob
import eu.kanade.tachiyomi.data.backup.webdav.WebDavBackupJob
import eu.kanade.tachiyomi.data.backup.webdav.toWebDavErrorMessage
import eu.kanade.tachiyomi.util.storage.getUriCompat
import eu.kanade.tachiyomi.util.system.toast
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Visibility
import mihon.icons.materialsymbols.rounded.VisibilityOff
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.lang.withIOContext
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.CheckboxItem
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.io.File

class WebDavSettingsScreen : Screen() {

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow
        val backupPreferences = remember { context.appGraph.backupPreferences }
        val webDavClient = remember { context.appGraph.webDavClient }
        val manualUploader = remember { context.appGraph.webDavManualUploader }

        val autoSync by backupPreferences.webDavAutoSync.collectAsState()
        val backupInterval by backupPreferences.backupInterval.collectAsState()
        val lastSync by backupPreferences.lastWebDavSyncTimestamp.collectAsState()

        var serverUrl by remember { mutableStateOf(backupPreferences.webDavUrl.get()) }
        var username by remember { mutableStateOf(backupPreferences.webDavUsername.get()) }
        var password by remember { mutableStateOf(backupPreferences.webDavPassword.get()) }
        var remotePath by remember { mutableStateOf(backupPreferences.webDavRemotePath.get()) }
        var passwordVisible by remember { mutableStateOf(false) }
        var testing by remember { mutableStateOf(false) }
        var uploading by remember { mutableStateOf(false) }
        var testMessage by remember { mutableStateOf<String?>(null) }
        var restoring by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val configured = serverUrl.isNotBlank()

        fun persistSettings() {
            serverUrl = serverUrl.trim()
            username = username.trim()
            remotePath = remotePath.trim()
            if (remotePath.isBlank()) {
                remotePath = backupPreferences.webDavRemotePath.defaultValue()
            }
            backupPreferences.webDavUrl.set(serverUrl)
            backupPreferences.webDavUsername.set(username)
            backupPreferences.webDavPassword.set(password)
            backupPreferences.webDavRemotePath.set(remotePath)
            WebDavBackupJob.setupTask(context)
        }

        LaunchedEffect(autoSync, backupInterval, serverUrl) {
            WebDavBackupJob.setupTask(context)
        }

        Scaffold(
            topBar = {
                AppBar(
                    title = stringResource(MR.strings.webdav_backup_sync),
                    navigateUp = navigator::pop,
                )
            },
        ) { contentPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = {
                        serverUrl = it
                    },
                    label = { Text(stringResource(MR.strings.pref_webdav_server_url)) },
                    placeholder = { Text(stringResource(MR.strings.pref_webdav_server_url_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                    },
                    label = { Text(stringResource(MR.strings.pref_webdav_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                    },
                    label = { Text(stringResource(MR.strings.pref_webdav_password)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    MaterialSymbols.Rounded.VisibilityOff
                                } else {
                                    MaterialSymbols.Rounded.Visibility
                                },
                                contentDescription = null,
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = remotePath,
                    onValueChange = {
                        remotePath = it
                    },
                    label = { Text(stringResource(MR.strings.pref_webdav_remote_path)) },
                    placeholder = { Text(stringResource(MR.strings.pref_webdav_remote_path_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = stringResource(MR.strings.webdav_credentials_local_only),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Button(
                    onClick = {
                        persistSettings()
                        testMessage = context.stringResource(MR.strings.webdav_settings_saved)
                        context.toast(MR.strings.webdav_settings_saved)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(MR.strings.webdav_save_settings))
                }

                Button(
                    onClick = {
                        if (testing || uploading) return@Button
                        persistSettings()
                        testing = true
                        testMessage = null
                        scope.launch {
                            testMessage = try {
                                withIOContext {
                                    webDavClient.testConnection(backupPreferences.webDavConfig())
                                }
                                context.stringResource(MR.strings.webdav_connection_success)
                            } catch (e: Throwable) {
                                e.toWebDavErrorMessage(context)
                            } finally {
                                testing = false
                            }
                        }
                    },
                    enabled = !testing && !uploading,
                ) {
                    Text(
                        stringResource(
                            if (testing) {
                                MR.strings.webdav_testing_connection
                            } else {
                                MR.strings.webdav_test_connection
                            },
                        ),
                    )
                }

                testMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                CheckboxItem(
                    label = stringResource(MR.strings.webdav_auto_sync),
                    pref = backupPreferences.webDavAutoSync,
                )

                Text(
                    text = stringResource(MR.strings.webdav_auto_sync_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider()

                Text(
                    text = if (lastSync > 0) {
                        stringResource(MR.strings.webdav_last_sync, relativeTimeSpanString(lastSync))
                    } else {
                        stringResource(MR.strings.webdav_never_synced)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Button(
                    onClick = {
                        if (
                            uploading ||
                            BackupCreateJob.isManualJobRunning(context) ||
                            BackupRestoreJob.isRunning(context.workManager) ||
                            WebDavBackupJob.isRunning(context)
                        ) {
                            context.toast(MR.strings.webdav_job_running)
                        } else {
                            persistSettings()
                            uploading = true
                            testMessage = null
                            scope.launch {
                                val result = try {
                                    withIOContext { manualUploader.upload() }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Throwable) {
                                    Result.failure(e)
                                }
                                uploading = false
                                result.onSuccess {
                                    val message = context.stringResource(MR.strings.webdav_backup_complete)
                                    testMessage = message
                                    context.toast(message)
                                }.onFailure { error ->
                                    val message = error.toWebDavErrorMessage(context)
                                    testMessage = message
                                    context.toast(message)
                                }
                            }
                        }
                    },
                    enabled = configured && !uploading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (uploading) {
                                MR.strings.webdav_uploading_backup
                            } else {
                                MR.strings.webdav_backup_now
                            },
                        ),
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (restoring || uploading) return@OutlinedButton
                        if (BackupRestoreJob.isRunning(context.workManager)) {
                            context.toast(MR.strings.restore_in_progress)
                            return@OutlinedButton
                        }
                        persistSettings()
                        restoring = true
                        scope.launch {
                            val file = File(
                                context.cacheDir,
                                "webdav_restore_${System.currentTimeMillis()}.tachibk",
                            )
                            try {
                                withIOContext {
                                    webDavClient.download(backupPreferences.webDavConfig(), file)
                                }
                                restoring = false
                                navigator.push(RestoreBackupScreen(file.getUriCompat(context).toString()))
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Throwable) {
                                file.delete()
                                restoring = false
                                context.toast(e.toWebDavErrorMessage(context))
                            }
                        }
                    },
                    enabled = configured && !restoring && !uploading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (restoring) {
                                MR.strings.webdav_restore_downloading
                            } else {
                                MR.strings.webdav_restore_now
                            },
                        ),
                    )
                }
            }
        }
    }
}
