package net.mangdev.mangdrive.ui.components

import androidx.compose.ui.draw.clip
import androidx.compose.runtime.setValue
import net.mangdev.mangdrive.ui.theme.MangMotion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** App-wide icon holder shape, provided from Tampilan settings. */
val LocalLanguage = androidx.compose.runtime.compositionLocalOf { "id" }

/** Bilingual string: Indonesian default, English when language = "en". */
@androidx.compose.runtime.Composable
fun t(id: String, en: String): String =
    if (LocalLanguage.current == "en") en else id

val LocalIconShape = androidx.compose.runtime.compositionLocalOf {
    net.mangdev.mangdrive.data.IconShape.SCALLOP
}

fun iconShapePath(
    shape: net.mangdev.mangdrive.data.IconShape,
    center: Offset,
    radius: Float,
): Path {
    val path = Path()
    fun polar(angle: Double, r: Float): Offset = Offset(
        center.x + (kotlin.math.cos(angle) * r).toFloat(),
        center.y + (kotlin.math.sin(angle) * r).toFloat(),
    )
    when (shape) {
        net.mangdev.mangdrive.data.IconShape.KOTAK -> {
            val r = radius * 0.92f
            val corner = r * 0.38f
            path.moveTo(center.x - r + corner, center.y - r)
            path.lineTo(center.x + r - corner, center.y - r)
            path.quadraticBezierTo(center.x + r, center.y - r, center.x + r, center.y - r + corner)
            path.lineTo(center.x + r, center.y + r - corner)
            path.quadraticBezierTo(center.x + r, center.y + r, center.x + r - corner, center.y + r)
            path.lineTo(center.x - r + corner, center.y + r)
            path.quadraticBezierTo(center.x - r, center.y + r, center.x - r, center.y + r - corner)
            path.lineTo(center.x - r, center.y - r + corner)
            path.quadraticBezierTo(center.x - r, center.y - r, center.x - r + corner, center.y - r)
            path.close()
        }
        net.mangdev.mangdrive.data.IconShape.ARCH -> {
            path.moveTo(center.x - radius, center.y + radius)
            path.lineTo(center.x - radius, center.y)
            path.arcTo(
                androidx.compose.ui.geometry.Rect(
                    center.x - radius, center.y - radius,
                    center.x + radius, center.y + radius,
                ), 180f, 180f, false,
            )
            path.lineTo(center.x + radius, center.y + radius)
            path.close()
        }
        net.mangdev.mangdrive.data.IconShape.DIAMOND -> {
            path.moveTo(center.x, center.y - radius)
            path.lineTo(center.x + radius, center.y)
            path.lineTo(center.x, center.y + radius)
            path.lineTo(center.x - radius, center.y)
            path.close()
        }
        net.mangdev.mangdrive.data.IconShape.PENTAGON -> {
            for (i in 0 until 5) {
                val point = polar(-PI / 2 + i * 2 * PI / 5, radius)
                if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            path.close()
        }
        net.mangdev.mangdrive.data.IconShape.HATI -> {
            val r = radius
            path.moveTo(center.x, center.y + r * 0.95f)
            path.cubicTo(
                center.x - r * 1.25f, center.y + r * 0.15f,
                center.x - r * 0.95f, center.y - r * 0.95f,
                center.x, center.y - r * 0.30f,
            )
            path.cubicTo(
                center.x + r * 0.95f, center.y - r * 0.95f,
                center.x + r * 1.25f, center.y + r * 0.15f,
                center.x, center.y + r * 0.95f,
            )
            path.close()
        }
        net.mangdev.mangdrive.data.IconShape.PILL -> {
            val w = radius * 1.22f
            val h = radius * 0.74f
            path.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = center.x - w, top = center.y - h,
                    right = center.x + w, bottom = center.y + h,
                    radiusX = h, radiusY = h,
                ),
            )
        }
        else -> {
            val (lobes, depth) = when (shape) {
                net.mangdev.mangdrive.data.IconShape.COOKIE6 -> 6 to 0.14f
                net.mangdev.mangdrive.data.IconShape.COOKIE9 -> 9 to 0.10f
                net.mangdev.mangdrive.data.IconShape.BUNGA -> 8 to 0.18f
                net.mangdev.mangdrive.data.IconShape.SUNNY -> 16 to 0.16f
                net.mangdev.mangdrive.data.IconShape.GEM -> 4 to 0.08f
                net.mangdev.mangdrive.data.IconShape.CLOVER -> 4 to 0.20f
                else -> 12 to 0.12f // SCALLOP
            }
            val steps = 180
            for (i in 0..steps) {
                val angle = i.toDouble() / steps * 2 * PI
                val m = (1f - depth) + depth * kotlin.math.cos(angle * lobes).toFloat()
                val point = polar(angle, radius * m)
                if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            path.close()
        }
    }
    return path
}

/** Expressive icon holder; shape from LocalIconShape (Standar = bare icon). */
@Composable
fun ScallopIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    size: androidx.compose.ui.unit.Dp = 56.dp,
) {
    val shape = LocalIconShape.current
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (shape == net.mangdev.mangdrive.data.IconShape.STANDAR) {
            Icon(
                icon, contentDescription = null, tint = iconColor,
                modifier = Modifier.size(size * 0.62f),
            )
        } else {
            Canvas(Modifier.size(size)) {
                drawPath(
                    iconShapePath(
                        shape,
                        Offset(this.size.width / 2f, this.size.height / 2f),
                        this.size.minDimension / 2f,
                    ),
                    containerColor,
                )
            }
            Icon(
                icon, contentDescription = null, tint = iconColor,
                modifier = Modifier.size(size * 0.46f),
            )
        }
    }
}

/** Tonal meta chip (file count, size, status). */
@Composable
fun MetaChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Row(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(t(text), style = MaterialTheme.typography.labelSmall, color = contentColor, maxLines = 1, softWrap = false)
    }
}

/**
 * M3 Expressive wavy linear progress (custom Canvas so the wave phase can
 * animate with the expressive spring; track stays flat per DESIGN.md).
 */
@Composable
fun WavyProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    phase: Float = 0f,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = MangMotion.defaultSpatialSpec(),
        label = "wavyProgress",
    )
    Canvas(modifier = modifier) {
        val cy = size.height / 2f
        drawLine(trackColor, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 7f, cap = StrokeCap.Round)
        val endX = size.width * animated
        if (endX > 4f) {
            val path = Path()
            var px = 0f
            while (px <= endX) {
                val py = cy + sin((px / 26f) * 2f * PI.toFloat() + phase) * size.height * 0.32f
                if (px == 0f) path.moveTo(px, py) else path.lineTo(px, py)
                px += 4f
            }
            drawPath(path, color, style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawCircle(color, radius = 6f, center = Offset(endX, cy))
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        t(text),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}


@Composable
fun ProfileAvatar(
    tdClient: net.mangdev.mangdrive.telegram.TdClient,
    demoMode: Boolean,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    var photoPath by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<String?>(null)
    }
    var initial by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf("A")
    }
    androidx.compose.runtime.LaunchedEffect(demoMode) {
        if (!demoMode) {
            initial = tdClient.accountInfo()?.trim()?.firstOrNull()
                ?.uppercase() ?: "A"
            val fileId = tdClient.profilePhotoFileId()
            if (fileId != 0) photoPath = tdClient.downloadThumbnail(fileId)
        }
    }
    if (photoPath != null) {
        coil.compose.AsyncImage(
            model = java.io.File(photoPath!!),
            contentDescription = t("Foto profil Telegram"),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = modifier.size(size)
                .clip(
                    androidx.compose.foundation.shape.CircleShape,
                ),
        )
    } else {
        Box(
            modifier = modifier.size(size).background(
                MaterialTheme.colorScheme.primaryContainer,
                androidx.compose.foundation.shape.CircleShape,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                initial,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

private val EN_STRINGS = mapOf(
    "Aktifkan" to "Enable", "Batal" to "Cancel", "Berikutnya" to "Next",
    "Bersihkan" to "Clear", "Bersihkan cache" to "Clear cache",
    "Buat" to "Create", "Cari folder/chat" to "Search folders/chats",
    "Ekstrak ke Download" to "Extract to Download",
    "Folder baru" to "New folder", "Ganti nama" to "Rename",
    "Ganti nama berkas" to "Rename file",
    "Ganti nama folder" to "Rename folder", "Hapus" to "Delete",
    "Hapus berkas?" to "Delete file?",
    "Hapus folder (keluar chat)" to "Delete folder (leave chat)",
    "Hapus folder?" to "Delete folder?",
    "Hapus hasil unduhan?" to "Delete downloaded file?",
    "Hapus mapping?" to "Delete mapping?",
    "Hapus remote: tidak (unggah saja)" to "Remote delete: no (upload only)",
    "Jalankan" to "Run", "Jelajahi berkas" to "Browse files",
    "Kata sandi" to "Passphrase",
    "Kata sandi enkripsi" to "Encryption passphrase",
    "Keluar" to "Log out", "Keluar?" to "Log out?",
    "Lihat demo tampilan (data contoh)" to "View demo (sample data)",
    "Masuk dengan kode QR" to "Log in with QR code",
    "Matikan" to "Disable", "Memuat folder…" to "Loading folders…",
    "Mengunduh" to "Downloading", "Mengunduh berkas" to "Downloading files",
    "Mengunduh pembaruan" to "Downloading update",
    "Nama baru" to "New name", "Nama folder" to "Folder name",
    "Nanti" to "Later", "Pembaruan tersedia" to "Update available",
    "Penyimpanan & cache" to "Storage & cache",
    "Preview rencana" to "Plan preview", "Proxy Telegram" to "Telegram proxy",
    "Sebelumnya" to "Previous", "Sembunyikan" to "Hide",
    "Simpan" to "Save", "Simpan ke" to "Save to",
    "Sinkronkan" to "Sync now", "Tambah mapping" to "Add mapping",
    "Tutup" to "Close", "URL berkas" to "File URL",
    "Unduh" to "Download", "Unduh & pratinjau" to "Download & preview",
    "Unduh ke folder Download saja" to "Save to Download only",
    "Unggah" to "Upload", "Unggah dari tautan" to "Upload from link",
    "Berkas" to "Files", "Favorit" to "Favorites", "Lainnya" to "More",
    "Semua" to "All", "Foto" to "Photos", "Dokumen" to "Documents",
    "Terbaru" to "Newest", "Terbesar" to "Largest", "Nama" to "Name",
    "Tampilan" to "Appearance", "Riwayat" to "History",
    "Tema aplikasi" to "App theme", "Sistem" to "System",
    "Terang" to "Light", "Gelap" to "Dark",
    "Skema warna" to "Color scheme", "Gaya navbar" to "Navbar style",
    "Bentuk ikon" to "Icon shape", "Bahasa" to "Language",
    "Sinkron Folder" to "Folder Sync",
    "Akun Telegram" to "Telegram account",
    "Periksa pembaruan" to "Check for updates",
    "Tentang MangDrive" to "About MangDrive",
    "Belum ada riwayat" to "No history yet",
    "Belum ada mapping" to "No mappings yet",
    "Belum ada favorit" to "No favorites yet",
    "Enkripsi unggahan" to "Encrypt uploads",
    "Unggah ke MangDrive" to "Upload to MangDrive",
    "Dari tautan" to "From link", "Foto & video" to "Photos & videos",
    "Kecepatan" to "Speed", "Muat lebih banyak" to "Load more",
    "Cari berkas atau folder…" to "Search files or folders…",
    "Folder" to "Folders", "Pesan Tersimpan" to "Saved Messages",
    "Wi-Fi saja" to "Wi-Fi only", "Perubahan:" to "Changes:",
    "Selesai" to "Done", "Aktif" to "Active", "Antrean" to "Queued",
    "Favoritkan" to "Favorite", "Bagikan" to "Share",
    "Pindah" to "Move", "Lihat" to "View", "Batal pilih" to "Clear selection",
)


private val EN_EXTRA = mapOf(
    "Akhiri sesi Telegram di perangkat ini" to "End the Telegram session on this device",
    "Belum ada berkas di sini. Unggah lewat tombol +." to "No files here yet. Upload with the + button.",
    "Belum ada folder. Buat folder baru lewat tombol +." to "No folders yet. Create one with the + button.",
    "Belum ada transfer. Unggah atau unduh berkas untuk mulai." to "No transfers yet. Upload or download a file to start.",
    "Belum diunduh" to "Not downloaded",
    "Belum pernah sinkron" to "Never synced",
    "Belum terhubung ke Telegram" to "Not connected to Telegram",
    "Bentuk navigasi bawah, bebas diganti" to "Bottom navigation shape, freely switchable",
    "Berbasis konsep" to "Based on the concept of",
    "Berkas tetap aman di Telegram." to "Files stay safe in Telegram.",
    "Bukan aplikasi Telegram" to "Not a Telegram app",
    "Bukan aplikasi resmi Telegram." to "Not an official Telegram app.",
    "Cache pratinjau di perangkat · ketuk untuk bersihkan" to "Preview cache on device · tap to clear",
    "Cadangkan folder lokal ke Telegram" to "Back up a local folder to Telegram",
    "Channel privat baru di Telegram" to "New private channel in Telegram",
    "Cloud storage pribadi di atas Telegram" to "Personal cloud storage on top of Telegram",
    "Dari galeri perangkat" to "From device gallery",
    "Dari my.telegram.org → API development tools" to "From my.telegram.org → API development tools",
    "Data contoh" to "Sample data",
    "Dokumen, arsip, APK, dan lainnya" to "Documents, archives, APKs, and more",
    "Drive pribadi dari akun Telegram kamu" to "Personal drive from your Telegram account",
    "Folder adalah channel privat baru di akun Telegram kamu." to "A folder is a new private channel in your Telegram account.",
    "Folder adalah chat/channel/grup akun ini." to "Folders are this account's chats/channels/groups.",
    "Foto profil Telegram" to "Telegram profile photo",
    "Kata sandi enkripsi" to "Encryption passphrase",
    "AES-256-GCM, tersimpan sebagai .mangenc" to "AES-256-GCM, stored as .mangenc",
    "Tema, warna, navbar, ikon, bahasa" to "Theme, color, navbar, icons, language",
    "Akun, proxy, penyimpanan" to "Account, proxy, storage",
    "Unggah & simpan" to "Uploads & saves",
    "Versi terbaru dari GitHub" to "Latest version from GitHub",
    "Pengembang & kredit" to "Developer & credits",
    "Pesan tersimpan · folder utama" to "Saved Messages · main folder",
    "Semua berkas" to "All files",
    "Berkas di dalamnya tidak bisa diakses lagi dari MangDrive." to "Files inside will no longer be accessible from MangDrive.",
    "API ID harus berupa angka dari my.telegram.org." to "API ID must be a number from my.telegram.org.",
    "API Hash sepertinya belum lengkap." to "API Hash looks incomplete.",
    "Masuk" to "Log in", "Nomor telepon" to "Phone number",
    "Kode verifikasi" to "Verification code",
    "Kata sandi 2FA" to "2FA password",
    "Kirim kode" to "Send code", "Verifikasi" to "Verify",
    "Pindai dengan Telegram di HP lain" to "Scan with Telegram on another phone",
    "Standar" to "Standard", "Kotak" to "Square", "Bunga" to "Flower",
    "Hati" to "Heart", "Tanpa bentuk" to "No shape",
    "Warna dinamis (Material You)" to "Dynamic color (Material You)",
    "Hitam pekat (AMOLED)" to "Pure black (AMOLED)",
    "Ikuti sistem" to "Follow system",
    "Pilih folder lokal" to "Choose local folder",
    "Folder tujuan" to "Destination folder",
    "Interval" to "Interval", "Terakhir sinkron" to "Last synced",
    "Hapus hasil unduhan" to "Delete downloaded file",
    "Hasil unduhan dihapus" to "Downloaded file deleted",
    "Riwayat dibersihkan" to "History cleared",
    "Cache dibersihkan" to "Cache cleared",
    "Berkas dihapus" to "File deleted",
        "Versi terpasang" to "Installed version",
        "Versi" to "Version", "lisensi" to "license",
        "OTA dari GitHub" to "OTA from GitHub",
        "Mengunggah" to "Uploading", "Mengunduh" to "Downloading",
        "Selesai" to "Done", "Gagal:" to "Failed:",
        "Unggah saja" to "Upload only", "tiap" to "every",
        "jam" to "h", "Wi-Fi saja" to "Wi-Fi only",
        "Sinkron otomatis ke" to "Auto sync to",
        "Sinkron ke" to "Sync to",
        "dari tautan ke" to "from link to",
        "akan dihapus dari Telegram untuk semua pihak" to
            "will be deleted from Telegram for everyone",
        "akan dihapus dari folder Download beserta catatan riwayatnya" to
            "will be deleted from the Download folder along with its history entry",
        "transfer aktif" to "active transfers",
        "Unggahan dan unduhan MangDrive" to "MangDrive uploads and downloads",
        "Mengunggah ke MangDrive" to "Uploading to MangDrive",
        "Mengunduh dari MangDrive" to "Downloading from MangDrive",
        "Mengantre · " to "Queued · ",
        "dari " to "of ",
        "berkas · ke " to "files · to ",
        "Sinkron dibatalkan: " to "Sync cancelled: ",
        "berkas terunggah" to "files uploaded",
        "Membatalkan sinkron…" to "Cancelling sync…",
        "Sedang berjalan" to "In progress",
        "Unggahan dan berkas yang disimpan dari Telegram akan tercatat di sini." to
            "Uploads and files saved from Telegram will be recorded here.",
        "Anda akan keluar dari chat" to "You will leave the chat",
        "Berkas sudah terunduh di perangkat; pakai tombol unduh untuk menyimpannya ke folder Download." to
            "The file is already downloaded; use the download button to save it to the Download folder.",
        "Pindai dari Telegram di perangkat lain:" to "Scan from Telegram on another device:",
    "Folder dihapus" to "Folder deleted",
    "Favorit diperbarui" to "Favorites updated",
    "Batalkan" to "Cancel transfer",
    "Jeda" to "Pause", "Lanjut" to "Resume",
    "Sembunyikan" to "Hide", "Tampilkan" to "Show", "Penyimpanan Telegram" to "Telegram storage",
    "Sembunyikan lagi" to "Hide again",
    "Tampilkan tersembunyi" to "Show hidden",
    "Memuat…" to "Loading…", "Muat lebih banyak" to "Load more",
    "Memproses…" to "Processing…", "Menunggu" to "Waiting",
    "Kembali" to "Back", "Opsi folder" to "Folder options",
    "ID pesan Telegram" to "Telegram message ID",
    "Cari" to "Search",  "Transfer" to "Transfers",
    "tanpa batas" to "unlimited",
    "tanpa batas total" to "unlimited total",
    "Pesan tersimpan · folder utama" to "Saved Messages · main folder",
    "Grup" to "Group", "Channel" to "Channel",
    "aktif" to "active", "selesai" to "done",
    "Terhubung ke Telegram" to "Connected to Telegram",
    "Sesi aktif di perangkat ini" to "Active session on this device",
    "Tema, skema warna, gaya navbar" to "Theme, color scheme, navbar style",
    "Sesi, folder channel, keluar" to "Session, channel folders, log out",
    "Hasil simpan dari Telegram & unggahan" to "Saved from Telegram & uploads",
    "Untuk unggah terenkripsi (.mangenc)" to "For encrypted uploads (.mangenc)",
    "Tandai berkas dengan hati supaya cepat ditemukan di sini. Mang menunggu." to
        "Heart a file to find it here quickly. Mang is waiting.",
    "Unduh dari URL lalu simpan" to "Download from a URL and save",
    "Berkas tersimpan sebagai pesan Telegram di chat tujuan, maks 2 GB per berkas." to
        "Files are stored as Telegram messages in the destination chat, max 2 GB per file.",
    "16 berkas" to "16 files",
    "Salin" to "Copy", "Detail" to "Details",
    "Ukuran" to "Size", "Tanggal" to "Date", "Jenis" to "Type",
    "Lokasi" to "Location", "Sumber" to "Source",
    "Pilih warna dasar (seed) · Mang ikut berubah" to "Pick a seed color · Mang follows",
    "Ikuti warna wallpaper (Material You)" to "Follow wallpaper colors (Material You)",
    "Standar tanpa holder, atau shape expressive Material" to "Standard without holder, or expressive Material shapes",
    "Untuk layar OLED, aktif di tema gelap" to "For OLED screens, active in dark theme",
    "Kisi untuk foto, daftar untuk dokumen" to "Grid for photos, list for documents",
    "Tampilan berkas" to "File layout", "Kisi" to "Grid", "Daftar" to "List",
    "Mode tema" to "Theme mode", "Warna dasar" to "Seed color",
    "Hitam pekat" to "Pure black", "Tampilkan" to "Show", "Penyimpanan Telegram" to "Telegram storage",
    "Sembunyikan lagi" to "Hide again",
    "Tampilkan tersembunyi" to "Show hidden",
    "Memuat…" to "Loading…", "Muat lebih banyak" to "Load more",
    "Memproses…" to "Processing…", "Menunggu" to "Waiting",
    "Kembali" to "Back", "Opsi folder" to "Folder options",
    "ID pesan Telegram" to "Telegram message ID",
    "Cari" to "Search",  "Transfer" to "Transfers",
    "tanpa batas" to "unlimited",
    "tanpa batas total" to "unlimited total",
    "Pesan tersimpan · folder utama" to "Saved Messages · main folder",
    "Grup" to "Group", "Channel" to "Channel",
    "aktif" to "active", "selesai" to "done",
    "Terhubung ke Telegram" to "Connected to Telegram",
    "Sesi aktif di perangkat ini" to "Active session on this device",
    "Tema, skema warna, gaya navbar" to "Theme, color scheme, navbar style",
    "Sesi, folder channel, keluar" to "Session, channel folders, log out",
    "Hasil simpan dari Telegram & unggahan" to "Saved from Telegram & uploads",
    "Untuk unggah terenkripsi (.mangenc)" to "For encrypted uploads (.mangenc)",
    "Tandai berkas dengan hati supaya cepat ditemukan di sini. Mang menunggu." to
        "Heart a file to find it here quickly. Mang is waiting.",
    "Unduh dari URL lalu simpan" to "Download from a URL and save",
    "Berkas tersimpan sebagai pesan Telegram di chat tujuan, maks 2 GB per berkas." to
        "Files are stored as Telegram messages in the destination chat, max 2 GB per file.",
    "16 berkas" to "16 files", "berkas" to "files", "dipilih" to "selected",
)

/** Dictionary lookup: Indonesian source string -> English when needed. */
@androidx.compose.runtime.Composable
fun t(id: String): String =
    if (LocalLanguage.current == "en") EN_STRINGS[id] ?: EN_EXTRA[id] ?: EN_AUDIT[id] ?: tr(id) else id


private val EN_AUDIT = mapOf(
    "Mode demo" to "Demo mode",
    "Keluar dari mode demo" to "Exit demo mode",
    "Keluar dari mode demo?" to "Exit demo mode?",
    "Muat ulang" to "Reload",
    "Pengembang" to "Developer",
    "Pilih folder tujuan" to "Choose destination folder",
    "Pindah ke folder" to "Move to folder",
    "Pratinjau asli tersedia setelah login Telegram." to "Real preview is available after Telegram login.",
    "Pratinjau gagal diunduh. Coba tombol unduh." to "Preview failed to download. Try the download button.",
    "Proxy aktif" to "Proxy active",
    "SOCKS5 / HTTP untuk koneksi Telegram" to "SOCKS5 / HTTP for the Telegram connection",
    "Tampilan awal folder" to "Folder start layout",
    "Tampilan daftar" to "List layout",
    "Tampilan kisi" to "Grid layout",
    "Tema hitam pekat" to "Pure black theme",
    "Tersimpan offline" to "Saved offline",
    "Tersimpan" to "Saved",
    "Tidak ada folder cocok." to "No matching folders.",
    "Transfer selesai" to "Transfers complete",
    "URL tidak valid" to "Invalid URL",
    "Unduh & pasang" to "Download & install",
    "Warna dinamis" to "Dynamic color",
    "Kata sandi cloud (2FA)" to "Cloud password (2FA)",
    "Kata sandi tersimpan" to "Passphrase saved",
    "Kirim kode masuk" to "Send login code",
    "Kode QR masuk" to "Login QR code",
    "Kode masuk" to "Login code",
    "Kode masuk biasanya 5 digit." to "The login code is usually 5 digits.",
    "Konflik tidak ditimpa diam-diam." to "Conflicts are never silently overwritten.",
    "Memuat akun…" to "Loading account…",
    "Mengunduh dari tautan…" to "Downloading from link…",
    "Nama folder kosong" to "Folder name is empty",
    "Pilih folder Telegram tujuan:" to "Choose the destination Telegram folder:",
    "Verifikasi kode" to "Verify code",
    "Belum" to "Not yet",
    "Channel privat" to "Private channel",
    "Hapus mapping" to "Delete mapping",
    "Nama (@username) · +62…" to "Name (@username) · +62…",
    "Proses unduh juga terlihat di tab Transfer." to "Download progress also shows in the Transfers tab.",
    "Semua unggahan/unduhan MangDrive selesai." to "All MangDrive uploads/downloads are complete.",
    "Gagal mengunduh dari tautan" to "Failed to download from link",
    "Gagal mengunduh pembaruan." to "Failed to download the update.",
    "Kata sandi salah atau berkas rusak" to "Wrong passphrase or corrupted file",
    "Atur kata sandi enkripsi di Lainnya dulu" to "Set the encryption passphrase in More first",
    "Mode demo: unduhan asli setelah login." to "Demo mode: real downloads after login.",
    "Mode demo: unggahan asli setelah login." to "Demo mode: real uploads after login.",
    "Nama tampil di MangDrive (disimpan sebagai caption Telegram)." to
        "Display name in MangDrive (stored as the Telegram caption).",
    "Nomor telepon belum lengkap, sertakan kode negara." to
        "Phone number is incomplete, include the country code.",
    "Isi API ID dan API Hash dulu untuk masuk dengan QR." to
        "Enter API ID and API Hash first to log in with QR.",
    "Izinkan MangDrive memasang aplikasi, lalu periksa pembaruan lagi." to
        "Allow MangDrive to install apps, then check for updates again.",
    "Kode dikirim lewat aplikasi Telegram." to "Code sent via the Telegram app.",
    "Masuk dulu, lalu bagikan lagi berkasnya ke MangDrive." to
        "Log in first, then share the file to MangDrive again.",
    "Pengaturan → Perangkat → Hubungkan Perangkat Desktop" to
        "Settings → Devices → Link Desktop Device",
    "Folder belum termuat. Periksa koneksi, lalu ketuk ikon muat ulang di kanan atas." to
        "Folders not loaded yet. Check your connection, then tap the reload icon at top right.",
    "Berkas ini belum diunduh ke perangkat. " to "This file is not downloaded to the device yet. ",
    "Tidak ada pratinjau untuk jenis berkas ini. " to "No preview for this file type. ",
    "Unggahan dan berkas yang disimpan dari Telegram akan tercatat di sini." to
        "Uploads and files saved from Telegram will be recorded here.",
    "Anda akan keluar dari chat" to "You will leave the chat",
    "Pindai dari Telegram di perangkat lain:" to "Scan from Telegram on another device:",
    "tersedia." to "is available.",
    "Berkas ini belum diunduh ke perangkat." to "This file is not downloaded to the device yet.",
    "Tidak ada pratinjau untuk jenis berkas ini." to "No preview for this file type.",
    "Versi terpasang " to "Installed version ", "Versi " to "Version ",
        "lisensi" to "license", "OTA dari GitHub" to "OTA from GitHub",
    "Selesai · " to "Done · ",
    "arsip" to "archive", "dokumen" to "document", "foto" to "photo",
    "Tidak bisa menulis" to "Cannot write",
    "Unduh folder sebagai ZIP" to "Download folder as ZIP",
    "Folder kosong" to "Folder is empty",
    "Sinkron berjalan" to "Sync in progress",
    "Sinkron otomatis berjalan" to "Automatic sync in progress",
    "Batalkan sinkron" to "Cancel sync",
    "Mapping ditambahkan" to "Mapping added",
    "Terakhir: " to "Last: ",
    "tidak akan disinkronkan lagi. Berkas tidak dihapus." to
        "will no longer sync. Files are not deleted.",
    "Cadangkan folder lokal ke folder Telegram (unggah saja). " to
        "Back up a local folder to a Telegram folder (upload only). ",
    "Berkas asli tetap aman di Telegram; membersihkan cache " to
        "Original files stay safe in Telegram; clearing cache ",
    "hanya menghapus salinan pratinjau di perangkat." to
        "only deletes preview copies on the device.",
    "Dipakai untuk mengenkripsi unggahan (.mangenc) " to
        "Used to encrypt uploads (.mangenc) ",
    "terenkripsi di perangkat (Android Keystore)." to
        "encrypted on device (Android Keystore).",
    "Sesi Telegram di perangkat ini akan diakhiri. " to
        "The Telegram session on this device will be ended. ",
    "Sesi tersimpan aman di perangkat ini. " to
        "The session is stored safely on this device. ",
    "untuk masuk dengan akun asli." to "to log in with a real account.",
    "Cache pratinjau:" to "Preview cache:",
    "Berkas asli tetap aman di Telegram; membersihkan cache hanya menghapus salinan pratinjau di perangkat." to
        "Original files stay safe in Telegram; clearing cache only deletes preview copies on the device.",
    "Dipakai untuk mengenkripsi unggahan (.mangenc) dan membuka unduhan terenkripsi. Disimpan terenkripsi di perangkat (Android Keystore)." to
        "Used to encrypt uploads (.mangenc) and open encrypted downloads. Stored encrypted on device (Android Keystore).",
    "Cadangkan folder lokal ke folder Telegram (unggah saja). Konflik tidak ditimpa diam-diam." to
        "Back up a local folder to a Telegram folder (upload only). Conflicts are never silently overwritten.",
    "Telegram-Drive oleh caamer20" to "Telegram-Drive by caamer20",
    "Repositori referensi" to "Reference repository",
    "Implementasi" to "Implementation",
    "Lisensi" to "License",
    "Username (opsional)" to "Username (optional)",
    "Password (opsional)" to "Password (optional)",
    "Belum terhubung ke Telegram. Keluar dari demo " to
        "Not connected to Telegram. Exit demo ",
)

object Lang { @Volatile var current: String = "id" }

/** Non-composable translation for toasts/notifications. */
fun tr(message: String): String {
    if (Lang.current != "en") return message
    EN_STRINGS[message]?.let { return it }
    EN_EXTRA[message]?.let { return it }
    EN_AUDIT[message]?.let { return it }
    var out = message
    val swaps = listOf(
        "berkas dihapus" to "files deleted", " berkas" to " files",
        " aktif" to " active", " selesai" to " done",
        "tersembunyi" to "hidden",
        "berkas dipindah ke" to "files moved to",
        "berkas tersimpan di Download" to "files saved to Download",
        "berkas selesai" to "files done",
        "dari" to "of",
        "Dipindah ke" to "Moved to",
        "Disalin ke" to "Copied to",
        "Gagal mengunduh" to "Failed to download",
        "Gagal menghapus berkas" to "Failed to delete file",
        "Gagal menyimpan:" to "Failed to save:",
        "Gagal ekstrak:" to "Failed to extract:",
        "Gagal membaca" to "Failed to read",
        "Diekstrak ke" to "Extracted to",
        "Mode demo." to "Demo mode.",
        "Mode demo:" to "Demo mode:",
        "unduhan asli setelah login." to "real downloads after login.",
        "Tersimpan di" to "Saved to",
        "tersimpan di" to "saved to",
        "Unggahan selesai" to "Upload complete",
        "Unduhan selesai" to "Download complete",
        "Sinkron selesai" to "Sync complete",
        "berkas baru" to "new files",
        "sudah sama" to "already identical",
        "tidak ditimpa" to "not overwritten",
        "Konflik:" to "Conflicts:",
        "Lewati:" to "Skipped:",
        "Unggah:" to "Upload:",
        "Nama diganti, muat ulang folder" to "Renamed, reload the folder",
        "Nama folder diganti" to "Folder renamed",
        "Folder dibuat" to "Folder created",
        "Kata sandi disimpan" to "Passphrase saved",
        "Proxy disimpan" to "Proxy saved",
        "Proxy dimatikan" to "Proxy disabled",
        "Sudah versi terbaru" to "Already on the latest version",
        "Pembaruan tersedia:" to "Update available:",
        "Gagal memeriksa pembaruan" to "Failed to check for updates",
        "Izinkan instalasi dari MangDrive dulu" to
            "Allow installs from MangDrive first",
        "Berkas tidak ditemukan" to "File not found",
        "Bagian berkas tidak ditemukan" to "File parts not found",
        "Folder tujuan tidak ditemukan" to "Destination folder not found",
        "Atur kata sandi enkripsi di Lainnya dulu" to
            "Set the encryption passphrase in More first",
        "Kata sandi salah atau berkas rusak" to
            "Wrong passphrase or corrupted file",
        "Hasil unduhan dihapus" to "Downloaded file deleted",
        "Riwayat dibersihkan" to "History cleared",
        "Cache dibersihkan" to "Cache cleared",
        "Favorit diperbarui" to "Favorites updated",
        "Berkas dihapus" to "File deleted",
        "Versi terpasang" to "Installed version",
        "Versi" to "Version", "lisensi" to "license",
        "OTA dari GitHub" to "OTA from GitHub",
        "Mengunggah" to "Uploading", "Mengunduh" to "Downloading",
        "Selesai" to "Done", "Gagal:" to "Failed:",
        "Unggah saja" to "Upload only", "tiap" to "every",
        "jam" to "h", "Wi-Fi saja" to "Wi-Fi only",
        "Sinkron otomatis ke" to "Auto sync to",
        "Sinkron ke" to "Sync to",
        "dari tautan ke" to "from link to",
        "akan dihapus dari Telegram untuk semua pihak" to
            "will be deleted from Telegram for everyone",
        "akan dihapus dari folder Download beserta catatan riwayatnya" to
            "will be deleted from the Download folder along with its history entry",
        "transfer aktif" to "active transfers",
        "Unggahan dan unduhan MangDrive" to "MangDrive uploads and downloads",
        "Mengunggah ke MangDrive" to "Uploading to MangDrive",
        "Mengunduh dari MangDrive" to "Downloading from MangDrive",
        "Mengantre · " to "Queued · ",
        "dari " to "of ",
        "berkas · ke " to "files · to ",
        "Sinkron dibatalkan: " to "Sync cancelled: ",
        "berkas terunggah" to "files uploaded",
        "Membatalkan sinkron…" to "Cancelling sync…",
        "Sedang berjalan" to "In progress",
        "Unggahan dan berkas yang disimpan dari Telegram akan tercatat di sini." to
            "Uploads and files saved from Telegram will be recorded here.",
        "Anda akan keluar dari chat" to "You will leave the chat",
        "Berkas sudah terunduh di perangkat; pakai tombol unduh untuk menyimpannya ke folder Download." to
            "The file is already downloaded; use the download button to save it to the Download folder.",
        "Pindai dari Telegram di perangkat lain:" to "Scan from Telegram on another device:",
        "Folder dihapus" to "Folder deleted",
    )
    for ((id, en) in swaps) out = out.replace(id, en)
    return out
}
