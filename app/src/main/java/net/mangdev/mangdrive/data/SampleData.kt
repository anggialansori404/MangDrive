package net.mangdev.mangdrive.data

/**
 * Realistic sample content for the Phase 1 shell (mockup v6 data).
 * Phase 2 replaces this with the Room index fed by TDLib; the UI models
 * stay the same shape.
 */
data class DriveFolder(
    val id: String,
    val name: String,
    val subtitle: String,
    val fileCount: Int,
    val sizeLabel: String,
    val pinned: Boolean = false,
    /** Telegram chat id; 0 for demo/sample folders. */
    val chatId: Long = 0L,
    /** Telegram chat photo file id; 0 when the chat has no photo. */
    val photoFileId: Int = 0,
)

enum class FileKind { IMAGE, VIDEO, DOCUMENT, ARCHIVE, AUDIO }

data class DriveFile(
    val id: String,
    val name: String,
    val kind: FileKind,
    val sizeLabel: String,
    val dateLabel: String,
    val durationLabel: String? = null,
    val folderName: String = "",
    val chatId: Long = 0L,
    val messageId: Long = 0L,
    val fileId: Int = 0,
    val sizeBytes: Long = 0L,
    val mimeType: String = "",
    val localPath: String = "",
    val thumbnailFileId: Int = 0,
    val dateEpoch: Long = 0L,
)

fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "—"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < units.lastIndex) { value /= 1024; unit++ }
    return if (unit == 0) "$bytes B"
    else String.format(java.util.Locale("id"), "%.1f %s", value, units[unit]).replace('.', ',')
}

fun formatDate(epochSeconds: Long): String =
    java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale("id"))
        .format(java.util.Date(epochSeconds * 1000))

fun formatDuration(seconds: Int): String =
    if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds % 3600 / 60, seconds % 60)
    else "%d:%02d".format(seconds / 60, seconds % 60)

enum class TransferState { ACTIVE, QUEUED, DONE }

data class TransferItem(
    val id: String,
    val name: String,
    val detail: String,
    val progress: Float,
    val speedLabel: String? = null,
    val state: TransferState,
    val upload: Boolean,
    val fileId: Int = 0,
)

object SampleData {
    const val storageSummary = "48,2 GB terpakai · tanpa batas total"
    const val storageFiles = "1.284 berkas"
    const val storageFolders = "6 folder"

    val folders = listOf(
        DriveFolder("saved", "Saved Messages", "Pesan tersimpan · folder utama", 412, "18,4 GB", pinned = true),
        DriveFolder("foto", "Backup Foto", "Channel privat", 638, "21,7 GB"),
        DriveFolder("kerja", "Dokumen Kerja", "Channel privat", 96, "2,1 GB"),
        DriveFolder("arsip", "Arsip APK & ISO", "Channel privat", 57, "5,6 GB"),
        DriveFolder("musik", "Musik & Podcast", "Channel privat", 81, "0,4 GB"),
    )

    val folderFiles = listOf(
        DriveFile("f1", "IMG_20261212.jpg", FileKind.IMAGE, "6,8 MB", "12 Des 2026", folderName = "Backup Foto"),
        DriveFile("f2", "VID_gerbang.mp4", FileKind.VIDEO, "84 MB", "12 Des 2026", "0:42", "Backup Foto"),
        DriveFile("f3", "IMG_keluarga.jpg", FileKind.IMAGE, "6,8 MB", "12 Des 2026", folderName = "Backup Foto"),
        DriveFile("f4", "IMG_20261210.jpg", FileKind.IMAGE, "5,1 MB", "10 Des 2026", folderName = "Backup Foto"),
        DriveFile("f5", "VID_persib.mp4", FileKind.VIDEO, "842 MB", "10 Des 2026", "2:17", "Backup Foto"),
        DriveFile("f6", "IMG_sawah.jpg", FileKind.IMAGE, "4,4 MB", "9 Des 2026", folderName = "Backup Foto"),
        DriveFile("f7", "IMG_20261208.jpg", FileKind.IMAGE, "7,2 MB", "8 Des 2026", folderName = "Backup Foto"),
        DriveFile("f8", "IMG_kopi.jpg", FileKind.IMAGE, "3,9 MB", "8 Des 2026", folderName = "Backup Foto"),
        DriveFile("f9", "VID_hujan.mp4", FileKind.VIDEO, "126 MB", "7 Des 2026", "1:05", "Backup Foto"),
        DriveFile("f10", "IMG_20261205.jpg", FileKind.IMAGE, "5,6 MB", "5 Des 2026", folderName = "Backup Foto"),
        DriveFile("f11", "IMG_bandung.jpg", FileKind.IMAGE, "6,1 MB", "5 Des 2026", folderName = "Backup Foto"),
        DriveFile("f12", "VID_malam.mp4", FileKind.VIDEO, "58 MB", "4 Des 2026", "0:31", "Backup Foto"),
    )

    val transfers = listOf(
        TransferItem(
            "t1", "backup-laptop-2026.zip", "Ke Saved Messages · 1,42 GB",
            progress = 0.68f, speedLabel = "8,4 MB/dtk · sisa ±54 dtk",
            state = TransferState.ACTIVE, upload = true,
        ),
        TransferItem(
            "t2", "VID_persib_full.mp4", "Dari Backup Foto · 842 MB",
            progress = 0.23f, speedLabel = "5,1 MB/dtk · sisa ±2 mnt",
            state = TransferState.ACTIVE, upload = false,
        ),
        TransferItem(
            "t3", "laporan-desember.pdf", "Dokumen Kerja · 4,2 MB",
            progress = 1f, state = TransferState.DONE, upload = true,
        ),
        TransferItem(
            "t4", "IMG_keluarga.jpg", "Backup Foto · 6,8 MB",
            progress = 1f, state = TransferState.DONE, upload = false,
        ),
        TransferItem(
            "t5", "arsip-proyek-2025.7z", "Ke Arsip APK & ISO · 1,9 GB",
            progress = 0f, state = TransferState.QUEUED, upload = true,
        ),
    )
}
