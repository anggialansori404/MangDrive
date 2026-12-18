package net.mangdev.mangdrive.data

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.documentfile.provider.DocumentFile
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import net.mangdev.mangdrive.MainActivity
import net.mangdev.mangdrive.telegram.AuthState
import net.mangdev.mangdrive.telegram.CredentialStore
import net.mangdev.mangdrive.telegram.TdParameters
import java.io.File
import java.util.concurrent.TimeUnit

/** Periodic Folder Sync (upload-only) via WorkManager. */
class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val mappingId = inputData.getString(KEY_MAPPING_ID)
            ?: return Result.failure()
        val repository = SettingsRepository(applicationContext)
        val mapping = repository.syncMappings.first()
            .firstOrNull { it.id == mappingId } ?: return Result.success()

        val tdClient = MainActivity.sharedTdClient
        val credentials = CredentialStore(applicationContext).load()
            ?: return Result.success()
        tdClient.setParameters(
            TdParameters(
                apiId = credentials.first,
                apiHash = credentials.second,
                databaseDirectory = File(
                    applicationContext.filesDir, "tdlib",
                ).absolutePath,
                deviceModel = Build.MODEL ?: "Android",
                systemVersion = "Android ${Build.VERSION.RELEASE}",
                appVersion = "1.0.4",
            ),
        )
        val ready = withTimeoutOrNull(60_000) {
            tdClient.authState.first { it == AuthState.Ready }
        }
        if (ready == null) return Result.retry()
        delay(1_000)

        val local = withContext(Dispatchers.IO) {
            val root = DocumentFile.fromTreeUri(
                applicationContext, Uri.parse(mapping.localUri),
            )
            val result = mutableListOf<Triple<Uri, String, Long>>()
            fun walk(dir: DocumentFile?) {
                dir?.listFiles()?.forEach { child ->
                    if (child.isDirectory) walk(child)
                    else if (child.isFile) {
                        result.add(
                            Triple(
                                child.uri,
                                child.name ?: "berkas",
                                child.length(),
                            ),
                        )
                    }
                }
            }
            walk(root)
            result
        }
        val remote = mutableListOf<Pair<String, Long>>()
        var cursor: String? = null
        do {
            val page = tdClient.loadFilesPage(mapping.chatId, "", cursor)
            remote.addAll(page.files.map { it.name to it.sizeBytes })
            cursor = page.nextCursor
        } while (!cursor.isNullOrBlank() && remote.size < 5000)
        val remoteByName = remote.groupBy({ it.first }, { it.second })

        val uploads = local.filter { (_, name, size) ->
            val sizes = remoteByName[name]
            size <= 2_000_000_000L && sizes == null
        }
        SyncState.start(
            SyncProgress(
                mappingId = mapping.id,
                folderName = mapping.folderName,
                currentFile = "",
                done = 0,
                total = uploads.size,
                automatic = true,
            ),
        )
        var done = 0
        var skipped = 0
        for ((uri, name, size) in local) {
            if (SyncState.cancelRequested) break
            SyncState.update(name, done, uploads.size)
            val sizes = remoteByName[name]
            when {
                size > 2_000_000_000L -> Unit
                sizes != null && size in sizes -> skipped++
                sizes != null -> Unit // conflict: never overwrite
                else -> {
                    val cached = withContext(Dispatchers.IO) {
                        val target = File(
                            applicationContext.cacheDir, "sync/$name",
                        )
                        target.parentFile?.mkdirs()
                        runCatching {
                            applicationContext.contentResolver
                                .openInputStream(uri)?.use { input ->
                                    target.outputStream().use {
                                        input.copyTo(it)
                                    }
                                }
                            target
                        }.getOrNull()
                    } ?: continue
                    repository.queueUpload(
                        mapping.chatId, cached.absolutePath, name,
                    )
                    val error = tdClient.uploadFile(
                        mapping.chatId, cached.absolutePath, name,
                    )
                    repository.dequeueUpload(
                        mapping.chatId, cached.absolutePath,
                    )
                    if (error == null) {
                        done++
                        repository.addHistory(
                            type = "Unggah", name = name,
                            detail = "Sinkron otomatis ke ${mapping.folderName}",
                            sizeBytes = size,
                        )
                    }
                }
            }
        }
        SyncState.finish()
        repository.saveSyncMapping(
            mapping.copy(
                lastSyncEpoch = System.currentTimeMillis() / 1000,
                fileCount = skipped + done,
            ),
        )
        return Result.success()
    }

    companion object {
        private const val KEY_MAPPING_ID = "mapping_id"

        fun schedule(context: Context, mapping: SyncMapping) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(
                    if (mapping.wifiOnly) NetworkType.UNMETERED
                    else NetworkType.CONNECTED,
                )
                .build()
            val request = PeriodicWorkRequestBuilder<SyncWorker>(
                mapping.intervalHours.toLong().coerceAtLeast(1),
                TimeUnit.HOURS,
            )
                .setConstraints(constraints)
                .setInputData(workDataOf(KEY_MAPPING_ID to mapping.id))
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "mangdrive-sync-${mapping.id}",
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }

        fun cancel(context: Context, mappingId: String) {
            WorkManager.getInstance(context)
                .cancelUniqueWork("mangdrive-sync-$mappingId")
        }
    }
}
