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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import eu.kanade.tachiyomi.data.backup.webdav.WebDavBackupJob
import eu.kanade.tachiyomi.data.backup.webdav.toWebDavErrorMessage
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

class WebDavSettingsScreen : Screen() {

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow
        val backupPreferences = remember { context.appGraph.backupPreferences }
        val webDavClient = remember { context.appGraph.webDavClient }

        val serverUrl by backupPreferences.webDavUrl.collectAsState()
        val username by backupPreferences.webDavUsername.collectAsState()
        val password by backupPreferences.webDavPassword.collectAsState()
        val remotePath by backupPreferences.webDavRemotePath.collectAsState()
        val autoSync by backupPreferences.webDavAutoSync.collectAsState()
        val backupInterval by backupPreferences.backupInterval.collectAsState()

        var passwordVisible by remember { mutableStateOf(false) }
        var testing by remember { mutableStateOf(false) }
        var testMessage by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()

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
                    onValueChange = { backupPreferences.webDavUrl.set(it) },
                    label = { Text(stringResource(MR.strings.pref_webdav_server_url)) },
                    placeholder = { Text(stringResource(MR.strings.pref_webdav_server_url_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { backupPreferences.webDavUsername.set(it) },
                    label = { Text(stringResource(MR.strings.pref_webdav_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { backupPreferences.webDavPassword.set(it) },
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
                    onValueChange = { backupPreferences.webDavRemotePath.set(it) },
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
                        if (testing) return@Button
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
                    enabled = !testing,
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
            }
        }
    }
}
