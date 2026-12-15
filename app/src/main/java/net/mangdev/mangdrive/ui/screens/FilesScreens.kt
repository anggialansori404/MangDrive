package net.mangdev.mangdrive.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.FileKind
import net.mangdev.mangdrive.data.SampleData
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import net.mangdev.mangdrive.ui.components.MetaChip
import net.mangdev.mangdrive.ui.components.ScallopIcon
import net.mangdev.mangdrive.ui.components.SectionTitle
import net.mangdev.mangdrive.ui.components.scallopPath

@Composable
fun BerkasScreen(
    onOpenFolder: (DriveFolder) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "MangDrive",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "A",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
        item { ContainedSearchBar() }
        item { StorageSummaryCard() }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Folder", Modifier.weight(1f))
                TextButton(onClick = { /* sort menu: Phase 2 */ }) { Text("Urutkan") }
            }
        }
        items(SampleData.folders, key = { it.id }) { folder ->
            FolderRow(folder) { onOpenFolder(folder) }
        }
    }
}

@Composable
private fun ContainedSearchBar() {
    // M3 Expressive contained search: filled container, fully rounded.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(28.dp))
            .clickable { /* search view: Phase 2 */ }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.Search, contentDescription = "Cari",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "Cari berkas atau folder…",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StorageSummaryCard() {
    // Brightest surface = emphasis through containment (M3 Expressive tactic).
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScallopIcon(Icons.Filled.Cloud, size = 58.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("Penyimpanan Telegram", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(3.dp))
                Text(
                    SampleData.storageSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetaChip(SampleData.storageFiles, icon = Icons.Filled.Description)
                    MetaChip(SampleData.storageFolders, icon = Icons.Filled.Folder)
                }
            }
            Mang(MangPose.HOLD, modifier = Modifier.size(76.dp))
        }
    }
}

@Composable
private fun FolderRow(folder: DriveFolder, onClick: () -> Unit) {
    val container = if (folder.pinned) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
    val content = if (folder.pinned) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface
    Surface(
        color = container,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScallopIcon(
                Icons.Filled.Folder,
                containerColor = if (folder.pinned) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.primaryContainer,
                size = 56.dp,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(folder.name, style = MaterialTheme.typography.titleSmall, color = content)
                Text(
                    folder.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetaChip("${folder.fileCount} berkas")
                    MetaChip(folder.sizeLabel)
                }
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun FolderScreen(
    folder: DriveFolder,
    gridView: Boolean,
    onToggleView: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFile by remember { mutableStateOf<DriveFile?>(null) }
    var filter by remember { mutableStateOf("Semua") }
    val files = SampleData.folderFiles.filter {
        when (filter) {
            "Foto" -> it.kind == FileKind.IMAGE
            "Video" -> it.kind == FileKind.VIDEO
            "Dokumen" -> it.kind == FileKind.DOCUMENT
            else -> true
        }
    }
    Column(modifier = modifier.fillMaxSize().padding(top = 14.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
            Text(
                folder.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onToggleView) {
                Icon(
                    if (gridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                    contentDescription = if (gridView) "Tampilan daftar" else "Tampilan kisi",
                )
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Semua", "Foto", "Video", "Dokumen").forEach { label ->
                val isSelected = label == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondaryContainer
                        )
                        .clickable { filter = label }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${folder.fileCount} berkas · ${folder.sizeLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                "Terbaru dulu",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(12.dp))
        if (gridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(files, key = { it.id }) { file ->
                    FileGridCell(file) { selectedFile = file }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(files, key = { it.id }) { file ->
                    FileListRow(file) { selectedFile = file }
                }
            }
        }
    }
    selectedFile?.let { file ->
        FileDetailSheet(file) { selectedFile = null }
    }
}

@Composable
private fun ThumbnailPlaceholder(file: DriveFile, modifier: Modifier = Modifier) {
    // Phase 2: Coil loads the real Telegram thumbnail here.
    val sky = MaterialTheme.colorScheme.primaryContainer
    val hill = MaterialTheme.colorScheme.primary
    val sun = MaterialTheme.colorScheme.tertiaryContainer
    Box(modifier = modifier.clip(RoundedCornerShape(18.dp)).background(sky)) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(sun, radius = size.minDimension * 0.14f, center = Offset(size.width * 0.78f, size.height * 0.24f))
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
        if (file.kind == FileKind.VIDEO) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier.size(40.dp)
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.surface)
                }
            }
            file.durationLabel?.let { duration ->
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(duration, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.surface)
                }
            }
        }
    }
}

@Composable
private fun FileGridCell(file: DriveFile, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick)) {
        ThumbnailPlaceholder(file, Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(7.dp))
        Text(
            file.name, style = MaterialTheme.typography.labelMedium,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Text(
            file.dateLabel, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FileListRow(file: DriveFile, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ThumbnailPlaceholder(file, Modifier.size(54.dp))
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
private fun FileDetailSheet(file: DriveFile, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(Modifier.padding(start = 22.dp, end = 22.dp, bottom = 34.dp)) {
            ThumbnailPlaceholder(file, Modifier.fillMaxWidth().aspectRatio(1.7f))
            Spacer(Modifier.height(18.dp))
            Text(file.name, style = MaterialTheme.typography.titleLarge)
            Text(
                "${file.folderName} · diunggah ${file.dateLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaChip(file.sizeLabel)
                MetaChip(if (file.kind == FileKind.VIDEO) "MP4" else "JPEG")
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { /* download: Phase 2 */ }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Unduh")
                }
                SheetAction("Bagikan", Icons.Filled.Share, Modifier.weight(1f))
                SheetAction("Pindah", Icons.Filled.DriveFileMove, Modifier.weight(1f))
                SheetAction("Hapus", Icons.Filled.Delete, Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            DetailRow("Lokasi", "Channel ${file.folderName}")
            DetailRow("ID pesan Telegram", "#48213")
            DetailRow("Tersimpan offline", "Belum")
        }
    }
}

@Composable
private fun SheetAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.clickable { /* Phase 2 */ },
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(Modifier.height(4.dp))
            Text(
                label, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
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
            label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
