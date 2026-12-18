package tachiyomi.domain.backup.service

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore
import tachiyomi.domain.backup.model.WebDavConfig

@Inject
@SingleIn(AppScope::class)
class BackupPreferences(
    preferenceStore: PreferenceStore,
) {

    val backupInterval: Preference<Int> = preferenceStore.getInt("backup_interval", 12)

    val lastAutoBackupTimestamp: Preference<Long> = preferenceStore.getLong(
        Preference.appStateKey("last_auto_backup_timestamp"),
        0L,
    )

    val webDavUrl: Preference<String> = preferenceStore.getString("webdav_url", "")

    val webDavUsername: Preference<String> = preferenceStore.getString(
        Preference.privateKey("webdav_username"),
        "",
    )

    val webDavPassword: Preference<String> = preferenceStore.getString(
        Preference.privateKey("webdav_password"),
        "",
    )

    val webDavRemotePath: Preference<String> = preferenceStore.getString(
        "webdav_remote_path",
        WebDavConfig.DEFAULT_REMOTE_PATH,
    )

    val webDavAutoSync: Preference<Boolean> = preferenceStore.getBoolean("webdav_auto_sync", false)

    val lastWebDavSyncTimestamp: Preference<Long> = preferenceStore.getLong(
        Preference.appStateKey("last_webdav_sync_timestamp"),
        0L,
    )

    fun webDavConfig(): WebDavConfig = WebDavConfig(
        baseUrl = webDavUrl.get(),
        username = webDavUsername.get(),
        password = webDavPassword.get(),
        remotePath = webDavRemotePath.get(),
    )
}
