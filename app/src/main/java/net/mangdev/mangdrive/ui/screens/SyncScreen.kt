package net.mangdev.mangdrive.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.SettingsRepository
import net.mangdev.mangdrive.data.SyncMapping
import net.mangdev.mangdrive.telegram.TdClient
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import java.io.File

private data class LocalSyncFile(
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
)

private data class SyncPlan(
    val mapping: SyncMapping,
    val uploads: List<LocalSyncFile>,
    val skipped: Int,
    val conflicts: List<String>,
)

@Composable
fun SyncScreen(
    tdClient: TdClient,
    settingsRepository: SettingsRepository,
    demoMode: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mappings by settingsRepository.syncMappings
        .collectAsState(initial = emptyList())
    var folders by remember { mutableStateOf<List<DriveFolder>>(emptyList()) }
    var pendingLocal by remember { mutableStateOf<Pair<String, String>?>(null) }
    var plan by remember { mutableStateOf<SyncPlan?>(null) }
    var busy by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<SyncMapping?>(null) }

    val treePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val label = DocumentFile.fromTreeUri(context, uri)?.name ?: "Folder"
            pendingLocal = uri.toString() to label
            scope.launch { folders = tdClient.loadFolders() }
        }
    }

    fun toast(message: String) =
        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr(message), Toast.LENGTH_LONG).show()

    suspend fun buildPlan(mapping: SyncMapping): SyncPlan {
        val local = withContext(Dispatchers.IO) {
            val root = DocumentFile.fromTreeUri(
                context, Uri.parse(mapping.localUri),
            )
            val result = mutableListOf<LocalSyncFile>()
            fun walk(dir: DocumentFile?) {
                dir?.listFiles()?.forEach { child ->
                    if (child.isDirectory) walk(child)
                    else if (child.isFile) {
                        result.add(
                            LocalSyncFile(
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
        val uploads = mutableListOf<LocalSyncFile>()
        val conflicts = mutableListOf<String>()
        var skipped = 0
        local.forEach { file ->
            val sizes = remoteByName[file.name]
            when {
                file.sizeBytes > 2_000_000_000L -> conflicts.add(
                    "${file.name} (>2 GB, dilewati)",
                )
                sizes == null -> uploads.add(file)
                file.sizeBytes in sizes -> skipped++
                else -> conflicts.add(file.name)
            }
        }
        return SyncPlan(mapping, uploads, skipped, conflicts)
    }

    fun runSync(syncPlan: SyncPlan) {
        busy = true
        net.mangdev.mangdrive.data.SyncState.start(
            net.mangdev.mangdrive.data.SyncProgress(
                mappingId = syncPlan.mapping.id,
                folderName = syncPlan.mapping.folderName,
                currentFile = "",
                done = 0,
                total = syncPlan.uploads.size,
                automatic = false,
            ),
        )
        scope.launch {
            var done = 0
            for (file in syncPlan.uploads) {
                if (net.mangdev.mangdrive.data.SyncState.cancelRequested) break
                net.mangdev.mangdrive.data.SyncState.update(
                    file.name, done, syncPlan.uploads.size,
                )
                val cached = withContext(Dispatchers.IO) {
                    val target = File(context.cacheDir, "sync/${file.name}")
                    target.parentFile?.mkdirs()
                    runCatching {
                        context.contentResolver.openInputStream(file.uri)
                            ?.use { input ->
                                target.outputStream().use { input.copyTo(it) }
                            }
                        target
                    }.getOrNull()
                } ?: continue
                settingsRepository.queueUpload(
                    syncPlan.mapping.chatId, cached.absolutePath, file.name,
                )
                val error = tdClient.uploadFile(
                    syncPlan.mapping.chatId, cached.absolutePath, file.name,
                )
                settingsRepository.dequeueUpload(
                    syncPlan.mapping.chatId, cached.absolutePath,
                )
                if (error == null) {
                    done++
                    settingsRepository.addHistory(
                        type = "Unggah", name = file.name,
                        detail = "Sinkron ke ${syncPlan.mapping.folderName}",
                        sizeBytes = file.sizeBytes,
                    )
                }
            }
            settingsRepository.saveSyncMapping(
                syncPlan.mapping.copy(
                    lastSyncEpoch = System.currentTimeMillis() / 1000,
                    fileCount = syncPlan.skipped + done,
                ),
            )
            val cancelled =
                net.mangdev.mangdrive.data.SyncState.cancelRequested
            net.mangdev.mangdrive.data.SyncState.finish()
            busy = false
            toast(
                if (cancelled) "Sinkron dibatalkan: $done berkas terunggah"
                else "Sinkron selesai: $done berkas diunggah",
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = net.mangdev.mangdrive.ui.components.t("Kembali"),
                    )
                }
                Text(
                    net.mangdev.mangdrive.ui.components.t("Sinkron Folder"),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                net.mangdev.mangdrive.ui.components.t(
                    "Cadangkan folder lokal ke folder Telegram (unggah saja). Konflik tidak ditimpa diam-diam."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            val syncProgress by net.mangdev.mangdrive.data.SyncState.progress
                .collectAsState()
            syncProgress?.let { progress ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            net.mangdev.mangdrive.ui.components.t(
                                if (progress.automatic) "Sinkron otomatis berjalan"
                                else "Sinkron berjalan",
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            net.mangdev.mangdrive.ui.components.t(
                                "${progress.done} dari ${progress.total} berkas · ke ${progress.folderName}",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (progress.currentFile.isNotBlank()) {
                            Text(
                                progress.currentFile,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = {
                            net.mangdev.mangdrive.data.SyncState.requestCancel()
                            net.mangdev.mangdrive.data.SyncWorker.cancel(
                                context, progress.mappingId,
                            )
                            toast("Membatalkan sinkron…")
                        }) {
                            Text(net.mangdev.mangdrive.ui.components.t("Batalkan sinkron"))
                        }
                    }
                }
            }
        }
        if (mappings.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Mang(MangPose.WAVE, modifier = Modifier.size(110.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Belum ada mapping"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
        items(mappings.size) { index ->
            val mapping = mappings[index]
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Sync, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "${mapping.localLabel} → ${mapping.folderName}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { deleteTarget = mapping }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = net.mangdev.mangdrive.ui.components.t("Hapus mapping"),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    Text(
                        net.mangdev.mangdrive.ui.components.t(
                        "Unggah saja · tiap ${mapping.intervalHours} jam" +
                            if (mapping.wifiOnly) " · Wi-Fi saja" else ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        if (mapping.lastSyncEpoch > 0) {
                            "Terakhir: " + java.text.SimpleDateFormat(
                                "d MMM yyyy · HH:mm",
                                java.util.Locale("id", "ID"),
                            ).format(java.util.Date(mapping.lastSyncEpoch * 1000)) +
                                " · ${mapping.fileCount} berkas"
                        } else "Belum pernah sinkron",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = !busy && !demoMode,
                            onClick = {
                                busy = true
                                scope.launch {
                                    val syncPlan = buildPlan(mapping)
                                    busy = false
                                    runSync(syncPlan)
                                }
                            },
                        ) { Text(net.mangdev.mangdrive.ui.components.t("Sinkronkan")) }
                        OutlinedButton(
                            enabled = !busy && !demoMode,
                            onClick = {
                                busy = true
                                scope.launch {
                                    plan = buildPlan(mapping)
                                    busy = false
                                }
                            },
                        ) { Text(net.mangdev.mangdrive.ui.components.t("Preview")) }
                    }
                }
            }
        }
        item {
            OutlinedButton(
                enabled = !demoMode,
                onClick = { treePicker.launch(null) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(net.mangdev.mangdrive.ui.components.t("Tambah mapping"))
            }
            if (busy) {
                Spacer(Modifier.height(8.dp))
                Text(
                    net.mangdev.mangdrive.ui.components.t("Memproses…"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    pendingLocal?.let { (uri, label) ->
        var wifiOnly by remember { mutableStateOf(true) }
        var interval by remember { mutableStateOf(6) }
        AlertDialog(
            onDismissRequest = { pendingLocal = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Mapping $label")) },
            text = {
                Column {
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Pilih folder Telegram tujuan:"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    folders.take(8).forEach { folder ->
                        TextButton(onClick = {
                            scope.launch {
                                val mapping = SyncMapping(
                                        id = System.currentTimeMillis().toString(),
                                        localUri = uri,
                                        localLabel = label,
                                        chatId = folder.chatId,
                                        folderName = folder.name,
                                        intervalHours = interval,
                                        wifiOnly = wifiOnly,
                                )
                                settingsRepository.saveSyncMapping(mapping)
                                net.mangdev.mangdrive.data.SyncWorker
                                    .schedule(context, mapping)
                            }
                            pendingLocal = null
                            toast("Mapping ditambahkan")
                        }) { Text(folder.name) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(net.mangdev.mangdrive.ui.components.t("Wi-Fi saja"), Modifier.weight(1f))
                        Switch(
                            checked = wifiOnly,
                            onCheckedChange = { wifiOnly = it },
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 6, 24).forEach { hours ->
                            androidx.compose.material3.FilterChip(
                                selected = interval == hours,
                                onClick = { interval = hours },
                                label = { Text(net.mangdev.mangdrive.ui.components.t("$hours jam")) },
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingLocal = null }) {
                    Text(net.mangdev.mangdrive.ui.components.t("Batal"))
                }
            },
        )
    }

    plan?.let { syncPlan ->
        AlertDialog(
            onDismissRequest = { plan = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Preview rencana")) },
            text = {
                Column {
                    Text(net.mangdev.mangdrive.ui.components.t("Unggah: ${syncPlan.uploads.size} berkas baru"))
                    Text(net.mangdev.mangdrive.ui.components.t("Lewati: ${syncPlan.skipped} sudah sama"))
                    Text(net.mangdev.mangdrive.ui.components.t("Konflik: ${syncPlan.conflicts.size} (tidak ditimpa)"))
                    syncPlan.conflicts.take(5).forEach {
                        Text(
                            "· $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(net.mangdev.mangdrive.ui.components.t("Hapus remote: tidak (unggah saja)"))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    plan = null
                    runSync(syncPlan)
                }) { Text(net.mangdev.mangdrive.ui.components.t("Jalankan")) }
            },
            dismissButton = {
                TextButton(onClick = { plan = null }) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }

    deleteTarget?.let { mapping ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Hapus mapping?")) },
            text = {
                Text(
                    net.mangdev.mangdrive.ui.components.t(
                    "${mapping.localLabel} → ${mapping.folderName} " +
                        "tidak akan disinkronkan lagi. Berkas tidak dihapus."),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        settingsRepository.deleteSyncMapping(mapping.id)
                        net.mangdev.mangdrive.data.SyncWorker
                            .cancel(context, mapping.id)
                    }
                    deleteTarget = null
                }) { Text(net.mangdev.mangdrive.ui.components.t("Hapus")) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(net.mangdev.mangdrive.ui.components.t("Batal"))
                }
            },
        )
    }
}
