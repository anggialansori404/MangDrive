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
import net.mangdev.mangdrive.data.SampleData
import net.mangdev.mangdrive.data.TransferItem
import net.mangdev.mangdrive.data.TransferState
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import net.mangdev.mangdrive.ui.components.MetaChip
import net.mangdev.mangdrive.ui.components.ScallopIcon
import net.mangdev.mangdrive.ui.components.SectionTitle
import net.mangdev.mangdrive.ui.components.WavyProgress
import kotlin.math.PI

@Composable
fun TransferScreen(modifier: Modifier = Modifier) {
    val active = SampleData.transfers.filter { it.state == TransferState.ACTIVE }
    val done = SampleData.transfers.filter { it.state == TransferState.DONE }
    val queued = SampleData.transfers.filter { it.state == TransferState.QUEUED }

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
                    Text("Transfer", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetaChip(
                            "${active.size} aktif",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        )
                        MetaChip("14 selesai hari ini", icon = Icons.Filled.Check)
                    }
                }
                Mang(MangPose.WAVE, modifier = Modifier.size(84.dp))
            }
        }
        item { SectionTitle("Sedang berjalan") }
        items(active, key = { it.id }) { item -> ActiveTransferCard(item, phase) }
        item { SectionTitle("Selesai") }
        items(done, key = { it.id }) { item -> DoneTransferCard(item) }
        item { SectionTitle("Antrean") }
        items(queued, key = { it.id }) { item -> QueuedTransferCard(item) }
    }
}

@Composable
private fun ActiveTransferCard(item: TransferItem, phase: Float) {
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
                Box(
                    modifier = Modifier.size(42.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Pause, contentDescription = "Jeda",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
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
fun FavoritScreen(onExplore: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Favorit",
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
        Text("Belum ada favorit", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Tandai berkas dengan hati supaya cepat ditemukan di sini. Mang menunggu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp),
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onExplore, modifier = Modifier.height(54.dp)) {
            Icon(Icons.Filled.Folder, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text("Jelajahi berkas")
        }
        Spacer(Modifier.weight(1.2f))
    }
}
