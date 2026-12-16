package net.mangdev.mangdrive.ui.screens

import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.async
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Close
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.FileKind
import net.mangdev.mangdrive.data.SampleData
import net.mangdev.mangdrive.data.SettingsRepository
import net.mangdev.mangdrive.telegram.TdClient
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import net.mangdev.mangdrive.ui.components.MetaChip
import net.mangdev.mangdrive.ui.components.ScallopIcon
import net.mangdev.mangdrive.ui.components.SectionTitle
import java.io.File

@Composable
fun BerkasScreen(
    tdClient: TdClient,
    settingsRepository: SettingsRepository,
    demoMode: Boolean,
    onOpenFolder: (DriveFolder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var folders by remember { mutableStateOf<List<DriveFolder>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(demoMode, refreshKey) {
        loading = true
        folders = if (demoMode) SampleData.folders else tdClient.loadFolders()
        loading = false
    }

    val hiddenFolders by settingsRepository.hiddenFolders.collectAsState(initial = emptySet())
    var showHidden by remember { mutableStateOf(false) }
    val visible = folders.filter {
        (showHidden || it.chatId !in hiddenFolders) &&
            (query.isBlank() || it.name.contains(query, ignoreCase = true))
    }
    val totalFiles = folders.sumOf { maxOf(it.fileCount, 0) }
    var folderPageSize by remember { mutableStateOf(20) }
    var folderPage by remember { mutableStateOf(0) }
    val folderPageCount = if (folderPageSize <= 0) 1
        else maxOf(1, (visible.size + folderPageSize - 1) / folderPageSize)
    val safeFolderPage = folderPage.coerceIn(0, folderPageCount - 1)
    val pagedFolders = if (folderPageSize <= 0) visible
        else visible.drop(safeFolderPage * folderPageSize).take(folderPageSize)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    net.mangdev.mangdrive.ui.components.t("MangDrive"),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { refreshKey++ }) {
                    Icon(Icons.Filled.Refresh, contentDescription = net.mangdev.mangdrive.ui.components.t("Muat ulang"))
                }
                net.mangdev.mangdrive.ui.components.ProfileAvatar(
                    tdClient = tdClient, demoMode = demoMode, size = 46.dp,
                )
            }
        }
        item { ContainedSearchBar(query) { query = it; folderPage = 0 } }
        item {
            StorageSummaryCard(
                summary = if (demoMode) SampleData.storageSummary
                else "${folders.size} folder · " + net.mangdev.mangdrive.ui.components.t("tanpa batas total"),
                filesLabel = if (demoMode) "$totalFiles berkas" else "Telegram",
                foldersLabel = "${folders.size} folder",
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Folder", Modifier.weight(1f))
                if (hiddenFolders.isNotEmpty()) {
                    TextButton(onClick = { showHidden = !showHidden }) {
                        Text(net.mangdev.mangdrive.ui.components.t(if (showHidden) "Sembunyikan lagi" else "Tampilkan tersembunyi"))
                    }
                }
            }
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    net.mangdev.mangdrive.ui.components.t("Tampilkan"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                listOf(10, 20, 50, 0).forEach { size ->
                    FilterChip(
                        if (size == 0) "Semua" else size.toString(),
                        folderPageSize == size,
                    ) { folderPageSize = size; folderPage = 0 }
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    enabled = safeFolderPage > 0,
                    onClick = { folderPage = safeFolderPage - 1 },
                ) { Text("‹") }
                Text(
                    "${safeFolderPage + 1} / $folderPageCount",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, softWrap = false,
                )
                TextButton(
                    enabled = safeFolderPage < folderPageCount - 1,
                    onClick = { folderPage = safeFolderPage + 1 },
                ) { Text("›") }
            }
        }
        if (loading) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (visible.isEmpty()) {
            item {
                Text(
                    net.mangdev.mangdrive.ui.components.t(when {
                        query.isNotBlank() ->
                            "Tidak ada folder cocok dengan \"$query\"."
                        !demoMode ->
                            "Folder belum termuat. Periksa koneksi, lalu ketuk " +
                                "ikon muat ulang di kanan atas."
                        else -> "Belum ada folder. Buat folder baru lewat tombol +."
                    }),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(pagedFolders, key = { it.chatId }) { folder ->
            FolderRow(
                folder = folder,
                tdClient = tdClient,
                settingsRepository = settingsRepository,
                demoMode = demoMode,
                isHidden = folder.chatId in hiddenFolders,
                onChanged = { refreshKey++ },
            ) { onOpenFolder(folder) }
        }
    }
}

@Composable
private fun ContainedSearchBar(query: String, onQuery: (String) -> Unit) {
    // M3 Expressive contained search: filled container, fully rounded.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(28.dp))
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.Search, contentDescription = net.mangdev.mangdrive.ui.components.t("Cari"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    net.mangdev.mangdrive.ui.components.t("Cari berkas atau folder…"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StorageSummaryCard(summary: String, filesLabel: String, foldersLabel: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    net.mangdev.mangdrive.ui.components.t("Penyimpanan Telegram"),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, softWrap = false,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetaChip(filesLabel, icon = Icons.Filled.Description)
                    MetaChip(foldersLabel, icon = Icons.Filled.Folder)
                }
            }
            Mang(MangPose.HOLD, modifier = Modifier.size(92.dp))
        }
    }
}

@Composable
private fun FolderRow(
    folder: DriveFolder,
    tdClient: TdClient,
    settingsRepository: SettingsRepository,
    demoMode: Boolean,
    isHidden: Boolean,
    onChanged: () -> Unit,
    onClick: () -> Unit,
) {
    val container = if (folder.pinned) MaterialTheme.colorScheme.surfaceContainerHighest
    else MaterialTheme.colorScheme.surface
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var renameOpen by remember { mutableStateOf(false) }
    var deleteOpen by remember { mutableStateOf(false) }
    Surface(
        color = container,
        shape = RoundedCornerShape(24.dp),
        border = if (folder.pinned) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FolderAvatar(folder, tdClient, demoMode, 56.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(folder.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    net.mangdev.mangdrive.ui.components.t(folder.subtitle) + if (isHidden) " · " + net.mangdev.mangdrive.ui.components.t("tersembunyi") else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                var lazyCount by remember(folder.chatId) {
                    mutableStateOf(folder.fileCount)
                }
                LaunchedEffect(folder.chatId) {
                    if (!demoMode && folder.chatId != 0L && lazyCount < 0) {
                        lazyCount = tdClient.countFiles(folder.chatId)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetaChip(if (lazyCount < 0) "… berkas" else "$lazyCount berkas")
                    MetaChip(folder.sizeLabel)
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = net.mangdev.mangdrive.ui.components.t("Opsi folder"))
                }
                androidx.compose.material3.DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                ) {
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(net.mangdev.mangdrive.ui.components.t("Ganti nama")) },
                        onClick = { menuOpen = false; renameOpen = true },
                    )
                    if (!folder.pinned) {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(net.mangdev.mangdrive.ui.components.t("Hapus folder (keluar chat)")) },
                            onClick = { menuOpen = false; deleteOpen = true },
                        )
                    }
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(net.mangdev.mangdrive.ui.components.t("Unduh folder sebagai ZIP")) },
                        onClick = {
                            menuOpen = false
                            scope.launch {
                                val msg = downloadFolderAsZip(context, tdClient, folder)
                                Toast.makeText(
                                    context,
                                    net.mangdev.mangdrive.ui.components.tr(msg),
                                    Toast.LENGTH_LONG,
                                ).show()
                            }
                        },
                    )
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(net.mangdev.mangdrive.ui.components.t(if (isHidden) "Tampilkan" else "Sembunyikan")) },
                        onClick = {
                            menuOpen = false
                            scope.launch {
                                settingsRepository.setFolderHidden(folder.chatId, !isHidden)
                            }
                        },
                    )
                }
            }
        }
    }
    if (deleteOpen) {
        AlertDialog(
            onDismissRequest = { deleteOpen = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Hapus folder?")) },
            text = {
                Text(
                    net.mangdev.mangdrive.ui.components.t(
                    "Anda akan keluar dari chat \"${folder.name}\". " +
                        "Berkas di dalamnya tidak bisa diakses lagi dari MangDrive."),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    deleteOpen = false
                    if (demoMode) {
                        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr("Mode demo."), Toast.LENGTH_LONG).show()
                        return@TextButton
                    }
                    scope.launch {
                        val error = tdClient.leaveFolder(folder.chatId)
                        Toast.makeText(
                            context, net.mangdev.mangdrive.ui.components.tr(error ?: "Folder dihapus"), Toast.LENGTH_LONG,
                        ).show()
                        if (error == null) onChanged()
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Hapus")) }
            },
            dismissButton = {
                TextButton(onClick = { deleteOpen = false }) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }
    if (renameOpen) {
        var name by remember { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { renameOpen = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Ganti nama folder")) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text(net.mangdev.mangdrive.ui.components.t("Nama folder")) }, singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    renameOpen = false
                    if (demoMode) {
                        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr("Mode demo."), Toast.LENGTH_LONG).show()
                        return@TextButton
                    }
                    scope.launch {
                        val error = tdClient.renameFolder(folder.chatId, name.trim())
                        Toast.makeText(
                            context, net.mangdev.mangdrive.ui.components.tr(error ?: "Nama folder diganti"), Toast.LENGTH_LONG,
                        ).show()
                        if (error == null) onChanged()
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Simpan")) }
            },
            dismissButton = {
                TextButton(onClick = { renameOpen = false }) { Text(net.mangdev.mangdrive.ui.components.t("Batal"), maxLines = 1, softWrap = false) }
            },
        )
    }
}

@Composable
fun FolderScreen(
    folder: DriveFolder,
    tdClient: TdClient,
    settingsRepository: SettingsRepository,
    demoMode: Boolean,
    gridView: Boolean,
    onToggleView: () -> Unit,
    onOpenFile: (DriveFile) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFile by remember { mutableStateOf<DriveFile?>(null) }
    var filter by remember { mutableStateOf("Semua") }
    val settingsState by settingsRepository.settings
        .collectAsState(initial = net.mangdev.mangdrive.data.AppSettings())
    var sort by remember(settingsState.sortMode) {
        mutableStateOf(settingsState.sortMode)
    }
    var query by remember { mutableStateOf("") }
    var files by remember { mutableStateOf<List<DriveFile>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableStateOf(0) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var downloadProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var nextCursor by remember { mutableStateOf<String?>(null) }
    var loadingMore by remember { mutableStateOf(false) }
    var bulkMove by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(folder.chatId, query, refreshKey) {
        loading = true
        if (demoMode) {
            files = SampleData.folderFiles.filter {
                query.isBlank() || it.name.contains(query, ignoreCase = true)
            }
            nextCursor = null
        } else {
            val page = tdClient.loadFilesPage(folder.chatId, query, null)
            files = page.files.map { it.copy(folderName = folder.name) }
            nextCursor = page.nextCursor
        }
        loading = false
    }

    val visible = files.filter {
        when (filter) {
            "Foto" -> it.kind == FileKind.IMAGE
            "Video" -> it.kind == FileKind.VIDEO
            "Dokumen" -> it.kind == FileKind.DOCUMENT || it.kind == FileKind.ARCHIVE
            "Audio" -> it.kind == FileKind.AUDIO
            else -> true
        }
    }.let { list ->
        when (sort) {
            "Terbesar" -> list.sortedByDescending { it.sizeBytes }
            "Nama" -> list.sortedBy { it.name.lowercase() }
            else -> list.sortedByDescending { it.dateEpoch }
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(top = 14.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = net.mangdev.mangdrive.ui.components.t("Kembali"))
            }
            Text(
                folder.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = { refreshKey++ }) {
                Icon(Icons.Filled.Refresh, contentDescription = net.mangdev.mangdrive.ui.components.t("Muat ulang"))
            }
            IconButton(onClick = onToggleView) {
                Icon(
                    if (gridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                    contentDescription = if (gridView) "Tampilan daftar" else "Tampilan kisi",
                )
            }
        }
        if (selectedIds.isNotEmpty()) {
            val selectedFiles = visible.filter { it.id in selectedIds }
            Row(
                modifier = Modifier
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "${selectedIds.size} " + net.mangdev.mangdrive.ui.components.t("dipilih"),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, softWrap = false,
                    modifier = Modifier.padding(end = 4.dp),
                )
                BulkIcon(Icons.Filled.Favorite, "Favoritkan") {
                    scope.launch {
                        selectedFiles.forEach { settingsRepository.toggleFavorite(it) }
                        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr("Favorit diperbarui"), Toast.LENGTH_LONG).show()
                        selectedIds = emptySet()
                    }
                }
                BulkIcon(Icons.Filled.Download, "Unduh") {
                    if (demoMode) {
                        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr("Mode demo."), Toast.LENGTH_LONG).show()
                    } else scope.launch {
                        val targets = selectedFiles.toList()
                        tdClient.queueDownloads(targets)
                        downloadProgress = 0 to targets.size
                        val done = java.util.concurrent.atomic.AtomicInteger(0)
                        val semaphore = kotlinx.coroutines.sync.Semaphore(3)
                        val results = targets.map { file ->
                            async {
                                semaphore.withPermit {
                                    val result = downloadToDownloads(
                                        context, tdClient, file,
                                    )
                                    downloadProgress =
                                        done.incrementAndGet() to targets.size
                                    result
                                }
                            }
                        }.awaitAll()
                        downloadProgress = null
                        val ok = results.count { it.startsWith("Tersimpan") }
                        Toast.makeText(
                            context,
                            net.mangdev.mangdrive.ui.components.tr("$ok dari ${targets.size} berkas tersimpan di Download"),
                            Toast.LENGTH_LONG,
                        ).show()
                        selectedIds = emptySet()
                    }
                }
                BulkIcon(Icons.Filled.DriveFileMove, "Pindah") {
                    if (!demoMode) bulkMove = true
                }
                BulkIcon(Icons.Filled.Delete, "Hapus") {
                    if (demoMode) {
                        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr("Mode demo."), Toast.LENGTH_LONG).show()
                    } else scope.launch {
                        var deleted = 0
                        selectedFiles.forEach { if (tdClient.deleteFile(it)) deleted++ }
                        Toast.makeText(
                            context, net.mangdev.mangdrive.ui.components.tr("$deleted berkas dihapus"), Toast.LENGTH_LONG,
                        ).show()
                        selectedIds = emptySet()
                        refreshKey++
                    }
                }
                BulkIcon(Icons.Filled.Close, "Batal pilih") {
                    selectedIds = emptySet()
                }
            }
        }
        Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            ContainedSearchBar(query) { query = it }
        }
        Row(
            modifier = Modifier
                .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Semua", "Foto", "Video", "Dokumen", "Audio").forEach { label ->
                FilterChip(label, label == filter) { filter = label }
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${visible.size} " + net.mangdev.mangdrive.ui.components.t("berkas"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            listOf("Terbaru", "Terbesar", "Nama").forEach { label ->
                TextButton(onClick = {
                    sort = label
                    scope.launch { settingsRepository.setSortMode(label) }
                }) {
                    Text(
                        net.mangdev.mangdrive.ui.components.t(label),
                        fontWeight = if (sort == label) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
        if (loading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else if (visible.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Mang(MangPose.SLEEP, modifier = Modifier.size(110.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Belum ada berkas di sini. Unggah lewat tombol +."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else if (gridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(visible, key = { it.id }) { file ->
                    FileGridCell(
                        file, tdClient, selected = file.id in selectedIds,
                        onClick = {
                            if (selectedIds.isNotEmpty()) {
                                selectedIds = if (file.id in selectedIds) {
                                    selectedIds - file.id
                                } else selectedIds + file.id
                            } else selectedFile = file
                        },
                        onLongClick = { selectedIds = selectedIds + file.id },
                    )
                }

                if (nextCursor != null) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth(), Alignment.Center) {
                            TextButton(
                                enabled = !loadingMore,
                                onClick = {
                                    loadingMore = true
                                    scope.launch {
                                        val page = tdClient.loadFilesPage(
                                            folder.chatId, query, nextCursor,
                                        )
                                        files = (files + page.files.map {
                                            it.copy(folderName = folder.name)
                                        }).distinctBy { it.id }
                                        nextCursor = page.nextCursor
                                        loadingMore = false
                                    }
                                },
                            ) {
                                Text(
                                    net.mangdev.mangdrive.ui.components.t(if (loadingMore) "Memuat…" else "Muat lebih banyak"),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(visible, key = { it.id }) { file ->
                    FileListRow(
                        file, tdClient, selected = file.id in selectedIds,
                        onClick = {
                            if (selectedIds.isNotEmpty()) {
                                selectedIds = if (file.id in selectedIds) {
                                    selectedIds - file.id
                                } else selectedIds + file.id
                            } else selectedFile = file
                        },
                        onLongClick = { selectedIds = selectedIds + file.id },
                    )
                }

                if (nextCursor != null) {
                    item {
                        Box(Modifier.fillMaxWidth(), Alignment.Center) {
                            TextButton(
                                enabled = !loadingMore,
                                onClick = {
                                    loadingMore = true
                                    scope.launch {
                                        val page = tdClient.loadFilesPage(
                                            folder.chatId, query, nextCursor,
                                        )
                                        files = (files + page.files.map {
                                            it.copy(folderName = folder.name)
                                        }).distinctBy { it.id }
                                        nextCursor = page.nextCursor
                                        loadingMore = false
                                    }
                                },
                            ) {
                                Text(
                                    net.mangdev.mangdrive.ui.components.t(if (loadingMore) "Memuat…" else "Muat lebih banyak"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    downloadProgress?.let { (doneCount, totalCount) ->
        AlertDialog(
            onDismissRequest = { downloadProgress = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Mengunduh berkas")) },
            text = {
                Column {
                    net.mangdev.mangdrive.ui.components.WavyProgress(
                        progress = if (totalCount == 0) 0f
                        else doneCount.toFloat() / totalCount,
                        modifier = Modifier.fillMaxWidth().height(18.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "$doneCount dari $totalCount berkas selesai",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { downloadProgress = null }) {
                    Text(net.mangdev.mangdrive.ui.components.t("Sembunyikan"))
                }
            },
        )
    }
    if (bulkMove) {
        var targetFolders by remember { mutableStateOf<List<DriveFolder>>(emptyList()) }
        LaunchedEffect(Unit) {
            targetFolders = tdClient.loadFolders().filter { it.chatId != folder.chatId }
        }
        AlertDialog(
            onDismissRequest = { bulkMove = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Pindah ${selectedIds.size} berkas ke")) },
            text = {
                Column {
                    if (targetFolders.isEmpty()) Text(net.mangdev.mangdrive.ui.components.t("Memuat folder…"))
                    targetFolders.forEach { target ->
                        TextButton(onClick = {
                            bulkMove = false
                            val toMove = visible.filter { it.id in selectedIds }
                            scope.launch {
                                var moved = 0
                                toMove.forEach {
                                    if (tdClient.copyOrMoveFile(it, target.chatId, true) == null) {
                                        moved++
                                    }
                                }
                                Toast.makeText(
                                    context, net.mangdev.mangdrive.ui.components.tr("$moved berkas dipindah ke ${target.name}"),
                                    Toast.LENGTH_LONG,
                                ).show()
                                selectedIds = emptySet()
                                refreshKey++
                            }
                        }) { Text(target.name) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { bulkMove = false }) { Text(net.mangdev.mangdrive.ui.components.t("Batal"), maxLines = 1, softWrap = false) }
            },
        )
    }
    selectedFile?.let { file ->
        FileDetailSheet(
            file = file,
            tdClient = tdClient,
            settingsRepository = settingsRepository,
            demoMode = demoMode,
            onPreview = {
                selectedFile = null
                onOpenFile(file)
            },
            onDeleted = {
                selectedFile = null
                refreshKey++
            },
            onDismiss = { selectedFile = null },
        )
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondaryContainer
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            net.mangdev.mangdrive.ui.components.t(label),
            maxLines = 1, softWrap = false,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
fun FileThumbnail(file: DriveFile, tdClient: TdClient?, modifier: Modifier = Modifier) {
    var thumbPath by remember(file.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(file.id) {
        if (tdClient != null && file.thumbnailFileId != 0) {
            thumbPath = tdClient.downloadThumbnail(file.thumbnailFileId)
        } else if (file.localPath.isNotBlank() && file.kind == FileKind.IMAGE) {
            thumbPath = file.localPath
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
    ) {
        if (thumbPath != null) {
            AsyncImage(
                model = File(thumbPath!!),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val hill = MaterialTheme.colorScheme.primary
            val sun = MaterialTheme.colorScheme.tertiaryContainer
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    sun, radius = size.minDimension * 0.14f,
                    center = Offset(size.width * 0.78f, size.height * 0.24f),
                )
                val mountains = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(size.width * 0.38f, size.height * 0.38f)
                    lineTo(size.width * 0.62f, size.height * 0.66f)
                    lineTo(size.width * 0.82f, size.height * 0.44f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(mountains, hill.copy(alpha = 0.75f))
            }
        }
        if (file.localPath.isBlank()) {
            Box(
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                    .background(
                        MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                        CircleShape,
                    )
                    .padding(5.dp),
            ) {
                Icon(
                    Icons.Filled.Download, contentDescription = net.mangdev.mangdrive.ui.components.t("Belum diunduh"),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        if (file.kind == FileKind.VIDEO) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier.size(40.dp)
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.PlayArrow, contentDescription = null,
                        tint = MaterialTheme.colorScheme.surface,
                    )
                }
            }
            file.durationLabel?.let { duration ->
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        .background(
                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                            RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        duration, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.surface,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridCell(
    file: DriveFile,
    tdClient: TdClient,
    selected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
) {
    Column(
        Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else androidx.compose.ui.graphics.Color.Transparent,
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp),
    ) {
        FileThumbnail(file, tdClient, Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(7.dp))
        Text(
            file.name, style = MaterialTheme.typography.labelMedium,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${file.sizeLabel} · ${file.dateLabel}", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListRow(
    file: DriveFile,
    tdClient: TdClient?,
    selected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FileThumbnail(file, tdClient, Modifier.size(54.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    file.name, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${file.sizeLabel} · ${file.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileDetailSheet(
    file: DriveFile,
    tdClient: TdClient,
    settingsRepository: SettingsRepository,
    demoMode: Boolean,
    onPreview: () -> Unit,
    onDeleted: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var renameFileOpen by remember { mutableStateOf(false) }
    var moveMode by remember { mutableStateOf<Boolean?>(null) }
    val favorites by settingsRepository.favorites.collectAsState(initial = emptyList())
    val isFavorite = favorites.any { it.chatId == file.chatId && it.messageId == file.messageId }

    fun toast(message: String) =
        Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr(message), Toast.LENGTH_LONG).show()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(Modifier.padding(start = 22.dp, end = 22.dp, bottom = 34.dp)) {
            Box(Modifier.clickable(onClick = onPreview)) {
                FileThumbnail(file, tdClient, Modifier.fillMaxWidth().aspectRatio(1.7f))
            }
            Spacer(Modifier.height(18.dp))
            Text(file.name, style = MaterialTheme.typography.titleLarge)
            Text(
                "${file.folderName} · ${file.dateLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaChip(file.sizeLabel)
                MetaChip(file.mimeType.ifBlank { file.kind.name })
                if (busy) MetaChip("Memproses…")
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetAction(
                    "Unduh", Icons.Filled.Download, Modifier.weight(1f),
                    primary = true,
                ) {
                    if (demoMode) {
                        toast("Mode demo: unduhan asli setelah login.")
                        return@SheetAction
                    }
                    busy = true
                    scope.launch {
                        toast(downloadToDownloads(context, tdClient, file))
                        busy = false
                    }
                }
                SheetAction("Lihat", Icons.Filled.PlayArrow, Modifier.weight(1f), onClick = onPreview)
                SheetAction(
                    if (isFavorite) "Favorit" else "Favoritkan",
                    if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    Modifier.weight(1f),
                ) {
                    scope.launch { settingsRepository.toggleFavorite(file) }
                }
                SheetAction("Bagikan", Icons.Filled.Share, Modifier.weight(1f)) {
                    if (demoMode) { toast("Mode demo."); return@SheetAction }
                    busy = true
                    scope.launch {
                        shareDriveFile(context, tdClient, file)?.let { toast(it) }
                        busy = false
                    }
                }
                SheetAction("Hapus", Icons.Filled.Delete, Modifier.weight(1f)) {
                    if (demoMode) toast("Mode demo.") else confirmDelete = true
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SheetAction("Pindah", Icons.Filled.DriveFileMove, Modifier.weight(1f)) {
                    if (demoMode) toast("Mode demo.") else moveMode = true
                }
                SheetAction("Salin", Icons.Filled.Description, Modifier.weight(1f)) {
                    if (demoMode) toast("Mode demo.") else moveMode = false
                }
                SheetAction("Ganti nama", Icons.Filled.Edit, Modifier.weight(1f)) {
                    if (demoMode) toast("Mode demo.") else renameFileOpen = true
                }
            }
            Spacer(Modifier.height(22.dp))
            DetailRow("Lokasi", file.folderName.ifBlank { "Telegram" })
            DetailRow("ID pesan Telegram", "#${file.messageId}")
            DetailRow(
                "Tersimpan offline",
                if (file.localPath.isNotBlank()) "Ya" else "Belum",
            )
        }
    }

    if (busy) {
        AlertDialog(
            onDismissRequest = { busy = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Mengunduh")) },
            text = {
                Column {
                    Text(
                        file.name,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                    )
                    Spacer(Modifier.height(14.dp))
                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Proses unduh juga terlihat di tab Transfer."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {},
        )
    }
    if (renameFileOpen) {
        var newName by remember { mutableStateOf(file.name) }
        AlertDialog(
            onDismissRequest = { renameFileOpen = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Ganti nama berkas")) },
            text = {
                Column {
                    androidx.compose.material3.OutlinedTextField(
                        value = newName, onValueChange = { newName = it },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Nama baru")) }, singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Nama tampil di MangDrive (disimpan sebagai caption Telegram)."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    renameFileOpen = false
                    scope.launch {
                        val error = tdClient.renameFile(file, newName.trim())
                        toast(error ?: "Nama diganti, muat ulang folder")
                        if (error == null) onDeleted()
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Simpan")) }
            },
            dismissButton = {
                TextButton(onClick = { renameFileOpen = false }) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }
    moveMode?.let { move ->
        var targetFolders by remember { mutableStateOf<List<DriveFolder>>(emptyList()) }
        LaunchedEffect(Unit) {
            targetFolders = tdClient.loadFolders().filter { it.chatId != file.chatId }
        }
        AlertDialog(
            onDismissRequest = { moveMode = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t(if (move) "Pindah ke folder" else "Salin ke folder")) },
            text = {
                Column {
                    if (targetFolders.isEmpty()) {
                        Text(net.mangdev.mangdrive.ui.components.t("Memuat folder…"))
                    }
                    targetFolders.forEach { target ->
                        TextButton(onClick = {
                            moveMode = null
                            busy = true
                            scope.launch {
                                val error = tdClient.copyOrMoveFile(
                                    file, target.chatId, move,
                                )
                                toast(
                                    error ?: if (move) "Dipindah ke ${target.name}"
                                    else "Disalin ke ${target.name}",
                                )
                                busy = false
                                if (error == null && move) onDeleted()
                            }
                        }) { Text(target.name) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { moveMode = null }) { Text(net.mangdev.mangdrive.ui.components.t("Batal"), maxLines = 1, softWrap = false) }
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Hapus berkas?")) },
            text = { Text(net.mangdev.mangdrive.ui.components.t("${file.name} akan dihapus dari Telegram untuk semua pihak.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        if (tdClient.deleteFile(file)) {
                            toast("Berkas dihapus")
                            onDeleted()
                        } else {
                            toast("Gagal menghapus berkas")
                        }
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Hapus"), maxLines = 1, softWrap = false) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(net.mangdev.mangdrive.ui.components.t("Batal"), maxLines = 1, softWrap = false) }
            },
        )
    }
}

@Composable
private fun SheetAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        color = if (primary) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                icon, contentDescription = label,
                tint = if (primary) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                net.mangdev.mangdrive.ui.components.t(label), style = MaterialTheme.typography.labelMedium,
                color = if (primary) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1, softWrap = false,
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            net.mangdev.mangdrive.ui.components.t(label), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}


@Composable
private fun BulkIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(44.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon, contentDescription = description,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}


@Composable
fun FolderAvatar(
    folder: DriveFolder,
    tdClient: TdClient?,
    demoMode: Boolean,
    size: androidx.compose.ui.unit.Dp,
) {
    var photoPath by remember(folder.photoFileId) { mutableStateOf<String?>(null) }
    LaunchedEffect(folder.photoFileId) {
        if (!demoMode && tdClient != null && folder.photoFileId != 0) {
            photoPath = tdClient.downloadThumbnail(folder.photoFileId)
        }
    }
    if (photoPath != null) {
        AsyncImage(
            model = File(photoPath!!),
            contentDescription = folder.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape),
        )
    } else {
        ScallopIcon(
            Icons.Filled.Folder,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            size = size,
        )
    }
}
