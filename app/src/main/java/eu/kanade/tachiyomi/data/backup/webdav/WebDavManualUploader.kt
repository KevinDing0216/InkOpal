package eu.kanade.tachiyomi.data.backup.webdav

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.data.backup.create.BackupCreator
import eu.kanade.tachiyomi.data.backup.create.BackupOptions
import kotlinx.coroutines.CancellationException
import tachiyomi.domain.backup.service.BackupPreferences
import java.io.File
import kotlin.time.Clock

/**
 * Runs a user-initiated WebDAV backup directly in the calling coroutine instead of going through
 * WorkManager. Manual uploads therefore start immediately while the settings screen is in front
 * and report the real success/error result back to the UI.
 */
@Inject
@SingleIn(AppScope::class)
class WebDavManualUploader(
    private val context: Context,
    private val backupPreferences: BackupPreferences,
    private val webDavClient: WebDavClient,
    private val backupCreatorFactory: BackupCreator.Factory,
) {
    suspend fun upload(): Result<Unit> {
        val config = backupPreferences.webDavConfig()
        if (!config.isConfigured) {
            return Result.failure(WebDavException(WebDavException.Type.NOT_CONFIGURED))
        }

        val tempFile = File(context.cacheDir, "webdav_backup_${System.currentTimeMillis()}.tachibk")
        return try {
            backupCreatorFactory.create(isAutoBackup = false)
                .backupToFile(tempFile, BackupOptions())
            webDavClient.upload(config, tempFile)
            backupPreferences.lastWebDavSyncTimestamp.set(Clock.System.now().toEpochMilliseconds())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        } finally {
            tempFile.delete()
        }
    }
}
