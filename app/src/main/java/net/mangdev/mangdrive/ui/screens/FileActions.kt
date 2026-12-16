package net.mangdev.mangdrive.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.telegram.TdClient
import java.io.File

/** Download via TDLib, then copy into the public Downloads folder. */
suspend fun downloadToDownloads(
    context: Context,
    tdClient: TdClient,
    file: DriveFile,
): String {
    val repository = net.mangdev.mangdrive.data.SettingsRepository(context)
    val partInfo = net.mangdev.mangdrive.data.SplitFile.parsePart(file.name)
    if (partInfo != null && partInfo.second == 1) {
        return downloadAndJoinParts(context, tdClient, file, partInfo.first)
    }
    if (file.name.endsWith(net.mangdev.mangdrive.data.Crypto.EXTENSION)) {
        val passphrase = net.mangdev.mangdrive.telegram
            .CredentialStore(context).loadPassphrase()
            ?: return "Atur kata sandi enkripsi di Lainnya dulu"
        val encryptedPath = tdClient.downloadToLocal(file)
            ?: return "Gagal mengunduh ${file.name}"
        val decrypted = withContext(Dispatchers.IO) {
            net.mangdev.mangdrive.data.Crypto.decrypt(
                File(encryptedPath), passphrase,
                File(context.cacheDir, "dec"),
            )
        } ?: return "Kata sandi salah atau berkas rusak"
        return downloadToDownloads(
            context, tdClient,
            file.copy(
                name = decrypted.name,
                sizeBytes = decrypted.length(),
                localPath = decrypted.absolutePath,
            ),
        )
    }
    repository.queueDownload(file)
    val localPath = tdClient.downloadToLocal(file)
    if (localPath == null) {
        repository.dequeueDownload(file)
        return "Gagal mengunduh ${file.name}"
    }
    val folderPart = file.folderName
        .replace(Regex("[^A-Za-z0-9 _.-]"), "_").trim()
        .ifBlank { "Umum" }
    val relativeDir = "Download/MangDrive/$folderPart"
    return withContext(Dispatchers.IO) {
        runCatching {
            val source = File(localPath)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, file.name)
                    put(
                        MediaStore.Downloads.MIME_TYPE,
                        file.mimeType.ifBlank { "application/octet-stream" },
                    )
                    put(MediaStore.Downloads.RELATIVE_PATH, relativeDir)
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI, values,
                ) ?: error("MediaStore menolak")
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    source.inputStream().use { it.copyTo(out) }
                } ?: error("Tidak bisa menulis")
            } else {
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS,
                    ),
                    "MangDrive/$folderPart",
                ).apply { mkdirs() }
                val dest = File(dir, file.name)
                source.copyTo(dest, overwrite = true)
            }
            repository.dequeueDownload(file)
            repository.addHistory(
                type = "Simpan", name = file.name,
                detail = "$relativeDir/${file.name}" +
                    if (file.folderName.isNotBlank()) " · dari ${file.folderName}" else "",
                sizeBytes = file.sizeBytes,
            )
            "Tersimpan di $relativeDir/${file.name}"
        }.getOrElse { "Gagal menyimpan: ${it.message}" }
    }
}

/** Download via TDLib, then open the Android share sheet. */
suspend fun shareDriveFile(
    context: Context,
    tdClient: TdClient,
    file: DriveFile,
): String? {
    val repository = net.mangdev.mangdrive.data.SettingsRepository(context)
    val partInfo = net.mangdev.mangdrive.data.SplitFile.parsePart(file.name)
    if (partInfo != null && partInfo.second == 1) {
        return downloadAndJoinParts(context, tdClient, file, partInfo.first)
    }
    if (file.name.endsWith(net.mangdev.mangdrive.data.Crypto.EXTENSION)) {
        val passphrase = net.mangdev.mangdrive.telegram
            .CredentialStore(context).loadPassphrase()
            ?: return "Atur kata sandi enkripsi di Lainnya dulu"
        val encryptedPath = tdClient.downloadToLocal(file)
            ?: return "Gagal mengunduh ${file.name}"
        val decrypted = withContext(Dispatchers.IO) {
            net.mangdev.mangdrive.data.Crypto.decrypt(
                File(encryptedPath), passphrase,
                File(context.cacheDir, "dec"),
            )
        } ?: return "Kata sandi salah atau berkas rusak"
        return downloadToDownloads(
            context, tdClient,
            file.copy(
                name = decrypted.name,
                sizeBytes = decrypted.length(),
                localPath = decrypted.absolutePath,
            ),
        )
    }
    repository.queueDownload(file)
    val localPath = tdClient.downloadToLocal(file)
    if (localPath == null) {
        repository.dequeueDownload(file)
        return "Gagal mengunduh ${file.name}"
    }
    val local = File(localPath)
    // FileProvider can only share from configured roots; copy to cache.
    val shared = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        File(dir, file.name).also { local.copyTo(it, overwrite = true) }
    }
    val uri: Uri = FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", shared,
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = file.mimeType.ifBlank { "*/*" }
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan ${file.name}"))
    return null
}

/** Deletes a downloaded file recorded in history. True when removed/gone. */
suspend fun deleteDownloadedFile(
    context: Context,
    detail: String,
    name: String,
): Boolean = withContext(Dispatchers.IO) {
    val path = detail.substringBefore(" · dari").trim()
    var deleted = false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val dir = path.substringBeforeLast("/", "Download")
        runCatching {
            context.contentResolver.query(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Downloads._ID),
                "${MediaStore.Downloads.RELATIVE_PATH} LIKE ? AND " +
                    "${MediaStore.Downloads.DISPLAY_NAME} = ?",
                arrayOf("$dir%", name), null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val uri = android.content.ContentUris.withAppendedId(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, id,
                    )
                    if (context.contentResolver.delete(uri, null, null) > 0) {
                        deleted = true
                    }
                }
            }
        }
    }
    if (!deleted) {
        val file = File(
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS,
            ).parentFile,
            path,
        )
        deleted = !file.exists() || file.delete()
    }
    deleted
}

/** Downloads all .mangpartNNN siblings and reassembles the original. */
private suspend fun downloadAndJoinParts(
    context: Context,
    tdClient: TdClient,
    firstPart: DriveFile,
    originalName: String,
): String {
    val siblings = tdClient.loadFiles(firstPart.chatId, originalName)
        .mapNotNull { candidate ->
            val info = net.mangdev.mangdrive.data.SplitFile
                .parsePart(candidate.name)
            if (info != null && info.first == originalName) {
                info.second to candidate
            } else null
        }
        .sortedBy { it.first }
    if (siblings.isEmpty()) return "Bagian berkas tidak ditemukan"
    val localParts = mutableListOf<File>()
    for ((_, part) in siblings) {
        val path = tdClient.downloadToLocal(part)
            ?: return "Gagal mengunduh ${part.name}"
        localParts.add(File(path))
    }
    val joined = File(context.cacheDir, "joined/$originalName")
    withContext(Dispatchers.IO) {
        net.mangdev.mangdrive.data.SplitFile.join(localParts, joined)
    }
    val asFile = firstPart.copy(
        name = originalName,
        sizeBytes = joined.length(),
        localPath = joined.absolutePath,
    )
    return downloadToDownloads(context, tdClient, asFile)
}

/** Download every file in a folder and save one ZIP to Downloads. */
suspend fun downloadFolderAsZip(
    context: Context,
    tdClient: TdClient,
    folder: net.mangdev.mangdrive.data.DriveFolder,
): String {
    val files = mutableListOf<DriveFile>()
    var cursor: String? = null
    do {
        val page = tdClient.loadFilesPage(folder.chatId, "", cursor)
        files += page.files
        cursor = page.nextCursor
    } while (cursor != null && files.size < 500)
    if (files.isEmpty()) return "Folder kosong"
    val zipFile = File(context.cacheDir, "zip/${folder.name}.zip")
    withContext(Dispatchers.IO) {
        zipFile.parentFile?.mkdirs()
        java.util.zip.ZipOutputStream(zipFile.outputStream().buffered()).use { zip ->
            for (file in files) {
                val local = tdClient.downloadToLocal(file) ?: continue
                zip.putNextEntry(java.util.zip.ZipEntry(file.name))
                File(local).inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
    return downloadToDownloads(
        context, tdClient,
        DriveFile(
            id = "zip-${folder.chatId}", chatId = folder.chatId, messageId = 0,
            name = zipFile.name, sizeBytes = zipFile.length(),
            sizeLabel = "", dateLabel = "", dateEpoch = 0,
            kind = net.mangdev.mangdrive.data.FileKind.ARCHIVE,
            mimeType = "application/zip", localPath = zipFile.absolutePath,
            folderName = folder.name,
        ),
    )
}
