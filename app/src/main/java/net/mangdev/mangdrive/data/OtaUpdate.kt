package net.mangdev.mangdrive.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class OtaInfo(
    val version: String,
    val commit: String,
    val apkName: String,
    val notes: String = "",
)

object OtaUpdate {
    const val CURRENT_VERSION = "1.0.3"
    private const val BASE =
        "https://github.com/anggialansori404/MangDrive/releases/download/"
    private var releaseBase = BASE + "debug/"

    private fun isDebuggable(context: Context): Boolean =
        (context.applicationInfo.flags and
            android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0

    suspend fun check(context: Context? = null): OtaInfo? = withContext(Dispatchers.IO) {
        val channel = if (context != null && !isDebuggable(context)) {
            "version-release.json"
        } else {
            "version.json"
        }
        val versionUrl = BASE + "debug/" + channel
        runCatching {
            val connection = URL(versionUrl).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = true
            val text = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(text)
            val version = json.getString("version")
            if (!isNewer(version, CURRENT_VERSION)) return@runCatching null
            val abi = Build.SUPPORTED_ABIS.firstOrNull {
                it in listOf("arm64-v8a", "armeabi-v7a", "x86_64")
            } ?: "arm64-v8a"
            releaseBase = json.optString("base").ifBlank { BASE + "debug/" }
            OtaInfo(
                version = version,
                commit = json.optString("commit"),
                apkName = json.getString("apk").replace("ABI", abi),
                notes = json.optString("notes"),
            )
        }.getOrNull()
    }

    private fun isNewer(candidate: String, current: String): Boolean {
        val a = candidate.split(".").map { it.toIntOrNull() ?: 0 }
        val b = current.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    /** Downloads the APK and opens the system installer. Returns error or null. */
    suspend fun downloadAndInstall(
        context: Context,
        info: OtaInfo,
        onProgress: (Float) -> Unit = {},
    ): String? {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return "Izinkan MangDrive memasang aplikasi, lalu periksa pembaruan lagi."
        }
        val apk = withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                val dest = File(dir, info.apkName)
                dest.delete()
                val connection =
                    URL(releaseBase + info.apkName).openConnection() as HttpURLConnection
                connection.connectTimeout = 15_000
                connection.readTimeout = 60_000
                connection.instanceFollowRedirects = true
                val total = connection.contentLengthLong
                connection.inputStream.use { input ->
                    dest.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var done = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            done += read
                            if (total > 0) {
                                withContext(Dispatchers.Main) {
                                    onProgress(done.toFloat() / total)
                                }
                            }
                        }
                    }
                }
                if (total > 0 && dest.length() != total) {
                    dest.delete()
                    error("Unduhan tidak lengkap")
                }
                dest
            }.getOrNull()
        } ?: return "Gagal mengunduh pembaruan."
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", apk,
        )
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
        return null
    }
}
