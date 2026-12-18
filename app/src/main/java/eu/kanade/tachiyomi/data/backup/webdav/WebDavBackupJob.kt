package eu.kanade.tachiyomi.data.backup.webdav

import android.content.Context
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dev.zacsweers.metro.Inject
import eu.kanade.tachiyomi.data.backup.BackupNotifier
import eu.kanade.tachiyomi.data.backup.create.BackupCreateJob
import eu.kanade.tachiyomi.data.backup.create.BackupCreator
import eu.kanade.tachiyomi.data.backup.create.BackupOptions
import eu.kanade.tachiyomi.data.backup.restore.BackupRestoreJob
import eu.kanade.tachiyomi.data.notification.Notifications
import eu.kanade.tachiyomi.util.system.cancelNotification
import eu.kanade.tachiyomi.util.system.isRunning
import eu.kanade.tachiyomi.util.system.setForegroundSafely
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.coroutines.CancellationException
import logcat.LogPriority
import mihon.app.di.AppGraph
import mihon.app.di.appGraph
import mihon.core.metro.metroGraph
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.backup.service.BackupPreferences
import tachiyomi.i18n.MR
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.time.Clock

class WebDavBackupJob(private val context: Context, workerParams: WorkerParameters) :
    CoroutineWorker(context, workerParams) {

    private val graph: AppGraph = context.metroGraph()

    @Inject private lateinit var backupCreatorFactory: BackupCreator.Factory

    @Inject private lateinit var webDavClient: WebDavClient

    @Inject private lateinit var backupPreferences: BackupPreferences

    @Inject private lateinit var notifier: BackupNotifier

    override suspend fun doWork(): Result {
        graph.inject(this)
        if (!FEATURE_ENABLED) return Result.success()

        val isAutoBackup = inputData.getBoolean(IS_AUTO_BACKUP_KEY, true)
        if (BackupRestoreJob.isRunning(context.workManager)) {
            return if (isAutoBackup) Result.retry() else Result.failure()
        }
        if (isAutoBackup && BackupCreateJob.isManualJobRunning(context)) return Result.retry()

        val config = backupPreferences.webDavConfig()
        if (!config.isConfigured) {
            if (!isAutoBackup) {
                notifier.showWebDavBackupError(context.stringResource(MR.strings.webdav_error_not_configured))
            }
            return Result.failure()
        }
        if (!context.isNetworkAvailable()) {
            if (!isAutoBackup) {
                notifier.showWebDavBackupError(context.stringResource(MR.strings.webdav_error_network))
            }
            return if (isAutoBackup) Result.retry() else Result.failure()
        }

        setForegroundSafely()

        val tempFile = File(context.cacheDir, "webdav_backup_${System.currentTimeMillis()}.tachibk")
        return try {
            backupCreatorFactory.create(isAutoBackup = false).backupToFile(tempFile, BackupOptions())
            webDavClient.upload(config, tempFile)
            backupPreferences.lastWebDavSyncTimestamp.set(Clock.System.now().toEpochMilliseconds())
            if (!isAutoBackup) notifier.showWebDavBackupComplete(config.remotePath)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            logcat(LogPriority.ERROR, e)
            if (isAutoBackup) {
                if (e.shouldRetry()) return Result.retry()
            } else {
                notifier.showWebDavBackupError(e.toWebDavErrorMessage(context))
            }
            Result.failure()
        } finally {
            tempFile.delete()
            context.cancelNotification(Notifications.ID_BACKUP_PROGRESS)
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        return ForegroundInfo(
            Notifications.ID_BACKUP_PROGRESS,
            notifier.showWebDavBackupProgress().build(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                0
            },
        )
    }

    companion object {
        const val FEATURE_ENABLED = false

        fun cancelScheduled(context: Context) {
            context.workManager.cancelUniqueWork(TAG_AUTO)
            context.workManager.cancelUniqueWork(TAG_MANUAL)
        }

        fun isManualJobRunning(context: Context): Boolean {
            return FEATURE_ENABLED && context.workManager.isRunning(TAG_MANUAL)
        }

        fun isRunning(context: Context): Boolean {
            return FEATURE_ENABLED &&
                (context.workManager.isRunning(TAG_AUTO) || isManualJobRunning(context))
        }

        fun setupTask(context: Context, prefInterval: Int? = null) {
            if (!FEATURE_ENABLED) {
                cancelScheduled(context)
                return
            }
            val backupPreferences = context.appGraph.backupPreferences
            val interval = prefInterval ?: backupPreferences.backupInterval.get()
            val shouldSchedule = backupPreferences.webDavAutoSync.get() &&
                backupPreferences.webDavUrl.get().isNotBlank() &&
                interval > 0
            if (!shouldSchedule) {
                context.workManager.cancelUniqueWork(TAG_AUTO)
                return
            }

            val request = PeriodicWorkRequestBuilder<WebDavBackupJob>(
                interval.toLong(),
                TimeUnit.HOURS,
                10,
                TimeUnit.MINUTES,
            )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
                .addTag(TAG_AUTO)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build(),
                )
                .setInputData(workDataOf(IS_AUTO_BACKUP_KEY to true))
                .build()

            context.workManager.enqueueUniquePeriodicWork(TAG_AUTO, ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        fun startNow(context: Context) {
            if (!FEATURE_ENABLED) return
            val request = OneTimeWorkRequestBuilder<WebDavBackupJob>()
                .addTag(TAG_MANUAL)
                .setInputData(workDataOf(IS_AUTO_BACKUP_KEY to false))
                .build()
            context.workManager.enqueueUniqueWork(TAG_MANUAL, ExistingWorkPolicy.KEEP, request)
        }
    }
}

private fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager = getSystemService(ConnectivityManager::class.java) ?: return false
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun Throwable.shouldRetry(): Boolean {
    return this is WebDavException &&
        (
            type == WebDavException.Type.NETWORK ||
                type == WebDavException.Type.UNKNOWN ||
                (type == WebDavException.Type.HTTP_ERROR && (statusCode ?: 0) >= 500)
            )
}

private const val TAG_AUTO = "WebDavBackup"
private const val TAG_MANUAL = "$TAG_AUTO:manual"
private const val IS_AUTO_BACKUP_KEY = "is_auto_backup"
