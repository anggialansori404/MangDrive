package net.mangdev.mangdrive.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.SampleData
import net.mangdev.mangdrive.data.SettingsRepository
import net.mangdev.mangdrive.telegram.TdClient
import net.mangdev.mangdrive.data.TransferItem
import net.mangdev.mangdrive.data.TransferState
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import net.mangdev.mangdrive.ui.components.MetaChip
import net.mangdev.mangdrive.ui.components.ScallopIcon
import net.mangdev.mangdrive.ui.components.SectionTitle
import net.mangdev.mangdrive.ui.components.WavyProgress
import androidx.compose.foundation.clickable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import kotlin.math.PI

@Composable
fun TransferScreen(
    tdClient: TdClient,
    demoMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val liveTransfers by tdClient.transfers.collectAsState()
    val transfers = if (demoMode) SampleData.transfers else liveTransfers
    val active = transfers.filter { it.state == TransferState.ACTIVE }
    val done = transfers.filter { it.state == TransferState.DONE }
    val queued = transfers.filter { it.state == TransferState.QUEUED }

    // Wave phase travels while transfers are active (expressive, alive).
    val transition = rememberInfiniteTransition(label = "transferWave")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(net.mangdev.mangdrive.ui.components.t("Transfer"), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetaChip(
                            "${active.size} aktif",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        )
                        MetaChip("${done.size} selesai", icon = Icons.Filled.Check)
                    }
                }
                Mang(MangPose.WAVE, modifier = Modifier.size(84.dp))
            }
        }
        if (transfers.isEmpty()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                ) {
                    Mang(MangPose.SLEEP, modifier = Modifier.size(120.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Belum ada transfer. Unggah atau unduh berkas untuk mulai."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        if (active.isNotEmpty()) {
            item { SectionTitle("Sedang berjalan") }
            items(active, key = { it.id }) { item -> ActiveTransferCard(item, phase, tdClient) }
        }
        if (done.isNotEmpty()) {
            item { SectionTitle("Selesai") }
            items(done, key = { it.id }) { item -> DoneTransferCard(item) }
        }
        if (queued.isNotEmpty()) {
            item { SectionTitle("Antrean") }
            items(queued, key = { it.id }) { item -> QueuedTransferCard(item) }
        }
    }
}

@Composable
private fun ActiveTransferCard(item: TransferItem, phase: Float, tdClient: TdClient) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScallopIcon(
                    if (item.upload) Icons.Filled.Upload else Icons.Filled.Download,
                    size = 52.dp,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        item.name, style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        item.detail, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val scope = rememberCoroutineScope()
                var paused by remember(item.fileId) { mutableStateOf(false) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(42.dp)
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer, CircleShape,
                            )
                            .clickable {
                                paused = !paused
                                scope.launch {
                                    tdClient.setTransferPaused(item.fileId, paused)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (paused) "Lanjut" else "Jeda",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Box(
                        modifier = Modifier.size(42.dp)
                            .background(
                                MaterialTheme.colorScheme.errorContainer, CircleShape,
                            )
                            .clickable {
                                scope.launch { tdClient.cancelTransfer(item.fileId) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Close, contentDescription = net.mangdev.mangdrive.ui.components.t("Batalkan"),
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                WavyProgress(
                    progress = item.progress,
                    phase = phase,
                    modifier = Modifier.weight(1f).height(18.dp),
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    "${(item.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            item.speedLabel?.let { speed ->
                Spacer(Modifier.height(6.dp))
                Text(
                    speed, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DoneTransferCard(item: TransferItem) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScallopIcon(Icons.Filled.Description, size = 52.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.name, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    item.detail, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            MetaChip("Selesai", icon = Icons.Filled.Check)
        }
    }
}

@Composable
private fun QueuedTransferCard(item: TransferItem) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScallopIcon(
                Icons.Filled.Description,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                size = 52.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.name, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    item.detail, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            MetaChip("Menunggu", icon = Icons.Filled.Schedule)
        }
    }
}

@Composable
fun FavoritScreen(
    tdClient: TdClient,
    settingsRepository: SettingsRepository,
    demoMode: Boolean,
    onOpenFile: (DriveFile) -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val favorites by settingsRepository.favorites.collectAsState(initial = emptyList())
    var selectedFile by remember { mutableStateOf<DriveFile?>(null) }
    if (favorites.isNotEmpty()) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(net.mangdev.mangdrive.ui.components.t("Favorit"), style = MaterialTheme.typography.headlineMedium)
            }
            items(favorites, key = { it.id }) { file ->
                FileListRow(file, tdClient, onClick = { selectedFile = file })
            }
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
                onDeleted = { selectedFile = null },
                onDismiss = { selectedFile = null },
            )
        }
        return
    }
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            net.mangdev.mangdrive.ui.components.t("Favorit"),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.Start),
        )
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            // Scalloped halo behind sleeping Mang.
            val halo = MaterialTheme.colorScheme.primaryContainer
            androidx.compose.foundation.Canvas(Modifier.size(250.dp)) {
                drawPath(
                    net.mangdev.mangdrive.ui.components.scallopPath(
                        center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension / 2f,
                    ),
                    color = halo,
                )
            }
            Mang(MangPose.SLEEP, modifier = Modifier.size(210.dp))
        }
        Spacer(Modifier.height(26.dp))
        Text(net.mangdev.mangdrive.ui.components.t("Belum ada favorit"), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            net.mangdev.mangdrive.ui.components.t("Tandai berkas dengan hati supaya cepat ditemukan di sini. Mang menunggu."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp),
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onExplore, modifier = Modifier.height(54.dp)) {
            Icon(Icons.Filled.Folder, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text(net.mangdev.mangdrive.ui.components.t("Jelajahi berkas"))
        }
        Spacer(Modifier.weight(1.2f))
    }
}
