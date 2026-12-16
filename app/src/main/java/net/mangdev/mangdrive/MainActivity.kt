package net.mangdev.mangdrive

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import net.mangdev.mangdrive.telegram.AuthState
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import net.mangdev.mangdrive.telegram.CredentialStore
import net.mangdev.mangdrive.telegram.TdParameters
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import net.mangdev.mangdrive.data.SettingsRepository
import net.mangdev.mangdrive.telegram.RealTdClient
import net.mangdev.mangdrive.ui.MangDriveApp

class MainActivity : ComponentActivity() {
    // Process-wide singleton: TDLib locks its database per client, so
    // recreating the client on activity restart breaks the session
    // ("Can't lock file td.binlog"). Never close it on activity destroy.
    private val tdClient: RealTdClient get() = sharedTdClient

    private var wasTransferring = false

    private fun observeTransfers() {
        lifecycleScope.launch {
            tdClient.transfers.collect { transfers ->
                val active = transfers.filter {
                    it.state == net.mangdev.mangdrive.data.TransferState.ACTIVE
                }
                if (active.isNotEmpty()) {
                    wasTransferring = true
                    val first = active.first()
                    TransferService.start(
                        this@MainActivity,
                        if (first.upload) "Mengunggah ke MangDrive"
                        else "Mengunduh dari MangDrive",
                        "${first.name} · ${active.size} transfer aktif",
                        (first.progress * 100).toInt(),
                    )
                } else if (wasTransferring) {
                    wasTransferring = false
                    TransferService.stop(this@MainActivity)
                    TransferService.notifyDone(
                        this@MainActivity, "Transfer selesai",
                        "Semua unggahan/unduhan MangDrive selesai.",
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        observeTransfers()
        resumePendingTransfers()
        handleShareIntent(intent)
    }

    /** Share-sheet intake: upload shared files to Saved Messages. */
    private fun handleShareIntent(intent: Intent?) {
        val uris: List<Uri> = when (intent?.action) {
            Intent.ACTION_SEND ->
                listOfNotNull(intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
            Intent.ACTION_SEND_MULTIPLE ->
                intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM) ?: emptyList()
            else -> emptyList()
        }
        if (uris.isEmpty()) return
        lifecycleScope.launch {
            val ready = withTimeoutOrNull(120_000) {
                tdClient.authState.first { it == AuthState.Ready }
            }
            if (ready == null) {
                Toast.makeText(
                    this@MainActivity,
                    "Masuk dulu, lalu bagikan lagi berkasnya ke MangDrive.",
                    Toast.LENGTH_LONG,
                ).show()
                return@launch
            }
            val savedChatId = tdClient.loadFolders().firstOrNull { it.pinned }?.chatId
            if (savedChatId == null) return@launch
            for (uri in uris) {
                val name = queryName(uri) ?: "berkas"
                val local = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(cacheDir, "uploads").apply { mkdirs() }
                        val dest = File(dir, name.replace('/', '_'))
                        contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { input.copyTo(it) }
                        } ?: return@runCatching null
                        dest
                    }.getOrNull()
                } ?: continue
                val error = tdClient.uploadFile(savedChatId, local.absolutePath, name)
                Toast.makeText(
                    this@MainActivity,
                    error ?: "Mengunggah $name ke Saved Messages…",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    private fun queryName(uri: Uri): String? {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) return cursor.getString(index)
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    companion object {
        val sharedTdClient: RealTdClient by lazy { RealTdClient() }
    }

    private fun resumePendingTransfers() {
        lifecycleScope.launch {
            kotlinx.coroutines.delay(4_000)
            val repository = SettingsRepository(applicationContext)
            repository.syncMappings.first().forEach { mapping ->
                net.mangdev.mangdrive.data.SyncWorker
                    .schedule(applicationContext, mapping)
            }
            repository.pendingDownloads().forEach { file ->
                net.mangdev.mangdrive.ui.screens.downloadToDownloads(
                    applicationContext, tdClient, file,
                )
            }
            repository.pendingUploads().forEach { (chatId, path, name) ->
                val local = File(path)
                if (local.exists()) {
                    tdClient.uploadFile(chatId, path, name)
                }
                repository.dequeueUpload(chatId, path)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Restore an existing Telegram session automatically when
        // credentials are saved: setTdlibParameters moves TDLib to
        // Ready (session exists) or WaitPhoneNumber (fresh login).
        CredentialStore(applicationContext).load()?.let { (apiId, apiHash) ->
            lifecycleScope.launch {
                tdClient.setParameters(
                    TdParameters(
                        apiId = apiId,
                        apiHash = apiHash,
                        databaseDirectory = File(filesDir, "tdlib").absolutePath,
                        deviceModel = Build.MODEL ?: "Android",
                        systemVersion = "Android ${Build.VERSION.RELEASE}",
                        appVersion = "0.24.0",
                    )
                )
            }
        }
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        observeTransfers()
        resumePendingTransfers()
        handleShareIntent(intent)
        val settingsRepository = SettingsRepository(applicationContext)
        setContent {
            MangDriveApp(
                settingsRepository = settingsRepository,
                tdClient = tdClient,
            )
        }
    }

}
