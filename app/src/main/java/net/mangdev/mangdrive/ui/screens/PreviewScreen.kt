package net.mangdev.mangdrive.ui.screens

import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.graphics.graphicsLayer
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.os.ParcelFileDescriptor
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.FileKind
import net.mangdev.mangdrive.telegram.TdClient
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import java.io.File

@Composable
fun PreviewScreen(
    file: DriveFile,
    tdClient: TdClient,
    demoMode: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var localPath by remember(file.id) {
        mutableStateOf<String?>(
            file.localPath.takeIf { it.isNotBlank() && File(it).exists() },
        )
    }
    var failed by remember(file.id) { mutableStateOf(demoMode) }
    var downloading by remember(file.id) { mutableStateOf(false) }

    Column(modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = net.mangdev.mangdrive.ui.components.t("Kembali"))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    file.name, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${file.sizeLabel} · ${file.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = {
                scope.launch {
                    Toast.makeText(
                        context,
                        net.mangdev.mangdrive.ui.components.tr(downloadToDownloads(context, tdClient, file)),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }) {
                Icon(Icons.Filled.Download, contentDescription = net.mangdev.mangdrive.ui.components.t("Unduh"))
            }
        }

        Box(
            Modifier.weight(1f).fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            contentAlignment = Alignment.Center,
        ) {
            when {
                localPath == null && !failed && !downloading -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp),
                ) {
                    Mang(MangPose.HOLD, modifier = Modifier.size(110.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        file.name, style = MaterialTheme.typography.titleMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t(
                        "${file.sizeLabel} · ${file.dateLabel}" +
                            if (file.folderName.isNotBlank()) " · ${file.folderName}" else ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t(
                        "Berkas ini belum diunduh ke perangkat. " +
                            "Pratinjau akan mengunduhnya dulu (${file.sizeLabel})."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = {
                        downloading = true
                        scope.launch {
                            localPath = tdClient.downloadToLocal(file)
                            failed = localPath == null
                            downloading = false
                        }
                    }) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(net.mangdev.mangdrive.ui.components.t("Unduh & pratinjau"))
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        scope.launch {
                            Toast.makeText(
                                context,
                                net.mangdev.mangdrive.ui.components.tr(downloadToDownloads(context, tdClient, file)),
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    }) { Text(net.mangdev.mangdrive.ui.components.t("Unduh ke folder Download saja")) }
                }
                localPath == null && !failed -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Mengunduh pratinjau… ${file.sizeLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                failed -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp),
                ) {
                    Mang(MangPose.SLEEP, modifier = Modifier.size(110.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (demoMode) "Pratinjau asli tersedia setelah login Telegram."
                        else "Pratinjau gagal diunduh. Coba tombol unduh.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                else -> PreviewContent(file, File(localPath!!), tdClient)
            }
        }
    }
}

@Composable
private fun PreviewContent(file: DriveFile, local: File, tdClient: TdClient) {
    when {
        file.kind == FileKind.IMAGE || file.mimeType.startsWith("image/") ->
            ZoomableImage(local, file.name)
        file.kind == FileKind.VIDEO || file.mimeType.startsWith("video/") ->
            ExoVideoPreview(local, file, tdClient)
        file.kind == FileKind.AUDIO || file.mimeType.startsWith("audio/") ->
            AudioPreview(file, local)
        file.mimeType == "application/pdf" || file.name.endsWith(".pdf", true) ->
            PdfPreview(local)
        file.name.endsWith(".zip", true) ||
            file.mimeType == "application/zip" -> ZipPreview(file, local)
        else -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Mang(MangPose.HOLD, modifier = Modifier.size(110.dp))
            Spacer(Modifier.height(12.dp))
            Text(
                net.mangdev.mangdrive.ui.components.t(
                "Tidak ada pratinjau untuk jenis berkas ini. " +
                    "Berkas sudah terunduh di perangkat; pakai tombol unduh " +
                    "untuk menyimpannya ke folder Download."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AudioPreview(file: DriveFile, local: File) {
    val player = remember(local.absolutePath) {
        MediaPlayer().apply {
            runCatching {
                setDataSource(local.absolutePath)
                prepare()
            }
        }
    }
    var playing by remember { mutableStateOf(false) }
    DisposableEffect(player) {
        onDispose { runCatching { player.release() } }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(32.dp),
    ) {
        Mang(MangPose.HEART, modifier = Modifier.size(130.dp))
        Spacer(Modifier.height(18.dp))
        Text(file.name, style = MaterialTheme.typography.titleMedium)
        file.durationLabel?.let {
            Text(
                it, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            if (playing) player.pause() else player.start()
            playing = !playing
        }) {
            Icon(
                if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = null,
            )
            Spacer(Modifier.size(8.dp))
            Text(net.mangdev.mangdrive.ui.components.t(if (playing) "Jeda" else "Putar"))
        }
    }
}

@Composable
private fun PdfPreview(local: File) {
    var page by remember(local.absolutePath) { mutableStateOf(0) }
    var pageCount by remember(local.absolutePath) { mutableStateOf(0) }
    var bitmap by remember(local.absolutePath, page) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(local.absolutePath, page) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                ParcelFileDescriptor.open(local, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                    PdfRenderer(fd).use { renderer ->
                        pageCount = renderer.pageCount
                        renderer.openPage(page.coerceIn(0, renderer.pageCount - 1)).use { pdfPage ->
                            val scale = 2
                            Bitmap.createBitmap(
                                pdfPage.width * scale, pdfPage.height * scale,
                                Bitmap.Config.ARGB_8888,
                            ).also { bmp ->
                                bmp.eraseColor(android.graphics.Color.WHITE)
                                pdfPage.render(
                                    bmp, null, null,
                                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY,
                                )
                            }
                        }
                    }
                }
            }.getOrNull()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = net.mangdev.mangdrive.ui.components.t("Halaman ${page + 1}"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                CircularProgressIndicator()
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { if (page > 0) page-- }, enabled = page > 0) {
                Text(net.mangdev.mangdrive.ui.components.t("Sebelumnya"))
            }
            Text(
                "Halaman ${page + 1} dari ${maxOf(pageCount, 1)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(
                onClick = { if (page < pageCount - 1) page++ },
                enabled = page < pageCount - 1,
            ) { Text(net.mangdev.mangdrive.ui.components.t("Berikutnya")) }
        }
    }
}


@Composable
private fun ZoomableImage(local: File, name: String) {
    var scale by remember(local.absolutePath) {
        androidx.compose.runtime.mutableFloatStateOf(1f)
    }
    var offset by remember(local.absolutePath) {
        mutableStateOf(androidx.compose.ui.geometry.Offset.Zero)
    }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 6f)
        offset = if (scale <= 1f) {
            androidx.compose.ui.geometry.Offset.Zero
        } else offset + panChange
    }
    Box(
        Modifier.fillMaxSize().transformable(transformState),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = local,
            contentDescription = name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
                .graphicsLayer(
                    scaleX = scale, scaleY = scale,
                    translationX = offset.x, translationY = offset.y,
                ),
        )
    }
}

@Composable
private fun ZipPreview(file: DriveFile, local: File) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var entries by remember(local.absolutePath) {
        mutableStateOf<List<Pair<String, Long>>>(emptyList())
    }
    LaunchedEffect(local.absolutePath) {
        entries = withContext(Dispatchers.IO) {
            runCatching {
                java.util.zip.ZipFile(local).use { zip ->
                    zip.entries().toList()
                        .filter { !it.isDirectory }
                        .map { it.name to it.size }
                }
            }.getOrDefault(emptyList())
        }
    }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(
            "${entries.size} berkas di dalam arsip",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(12.dp))
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(entries.size) { index ->
                val (name, size) = entries[index]
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        name, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        net.mangdev.mangdrive.data.formatBytes(size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    val message = withContext(Dispatchers.IO) {
                        runCatching {
                            val destDir = File(
                                android.os.Environment.getExternalStoragePublicDirectory(
                                    android.os.Environment.DIRECTORY_DOWNLOADS,
                                ),
                                file.name.removeSuffix(".zip"),
                            ).apply { mkdirs() }
                            java.util.zip.ZipFile(local).use { zip ->
                                zip.entries().toList()
                                    .filter { !it.isDirectory }
                                    .forEach { entry ->
                                        val dest = File(destDir, entry.name)
                                        // Zip-slip guard.
                                        require(
                                            dest.canonicalPath.startsWith(
                                                destDir.canonicalPath,
                                            ),
                                        )
                                        dest.parentFile?.mkdirs()
                                        zip.getInputStream(entry).use { input ->
                                            dest.outputStream().use { input.copyTo(it) }
                                        }
                                    }
                            }
                            "Diekstrak ke Download/${destDir.name}"
                        }.getOrElse { "Gagal ekstrak: ${it.message}" }
                    }
                    Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr(message), Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(net.mangdev.mangdrive.ui.components.t("Ekstrak ke Download")) }
    }
}


@Composable
private fun ExoVideoPreview(
    local: File,
    file: DriveFile,
    tdClient: TdClient,
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("mangdrive_video", android.content.Context.MODE_PRIVATE)
    }
    val player = remember(local.absolutePath) {
        androidx.media3.exoplayer.ExoPlayer.Builder(context).build().apply {
            setMediaItem(
                androidx.media3.common.MediaItem.fromUri(
                    android.net.Uri.fromFile(local),
                ),
            )
            prepare()
            val resume = prefs.getLong(local.absolutePath, 0L)
            if (resume > 5_000) seekTo(resume)
            playWhenReady = true
        }
    }
    var speed by remember { mutableStateOf(1f) }
    val scope = rememberCoroutineScope()
    androidx.compose.runtime.LaunchedEffect(file.id) {
        val base = file.name.substringBeforeLast(".")
        val subtitle = tdClient.loadFiles(file.chatId, base).firstOrNull {
            it.name == "$base.srt" || it.name == "$base.vtt"
        } ?: return@LaunchedEffect
        val path = tdClient.downloadToLocal(subtitle)
            ?: return@LaunchedEffect
        val mime = if (subtitle.name.endsWith(".vtt")) {
            androidx.media3.common.MimeTypes.TEXT_VTT
        } else {
            androidx.media3.common.MimeTypes.APPLICATION_SUBRIP
        }
        val position = player.currentPosition
        player.setMediaItem(
            androidx.media3.common.MediaItem.Builder()
                .setUri(android.net.Uri.fromFile(local))
                .setSubtitleConfigurations(
                    listOf(
                        androidx.media3.common.MediaItem.SubtitleConfiguration
                            .Builder(android.net.Uri.fromFile(File(path)))
                            .setMimeType(mime)
                            .setLanguage("id")
                            .setSelectionFlags(
                                androidx.media3.common.C.SELECTION_FLAG_DEFAULT,
                            )
                            .build(),
                    ),
                )
                .build(),
            position,
        )
        player.prepare()
        player.playWhenReady = true
    }
    DisposableEffect(player) {
        onDispose {
            val pos = player.currentPosition
            val dur = player.duration
            if (dur > 0 && pos > 5_000 && pos < dur - 10_000) {
                prefs.edit().putLong(local.absolutePath, pos).apply()
            } else {
                prefs.edit().remove(local.absolutePath).apply()
            }
            player.release()
        }
    }
    Column(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                androidx.media3.ui.PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        val inPip = (context as? android.app.Activity)
            ?.isInPictureInPictureMode == true
        if (!inPip) Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                net.mangdev.mangdrive.ui.components.t("Kecepatan"), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            androidx.compose.material3.TextButton(onClick = {
                val activity = context as? android.app.Activity
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    activity?.enterPictureInPictureMode(
                        android.app.PictureInPictureParams.Builder()
                            .setAspectRatio(android.util.Rational(16, 9))
                            .build(),
                    )
                }
            }) { Text(net.mangdev.mangdrive.ui.components.t("PiP")) }
            listOf(0.5f, 1f, 1.5f, 2f).forEach { value ->
                androidx.compose.material3.FilterChip(
                    selected = speed == value,
                    onClick = {
                        speed = value
                        player.setPlaybackSpeed(value)
                    },
                    label = { Text(net.mangdev.mangdrive.ui.components.t("${value}x")) },
                )
            }
        }
    }
}
