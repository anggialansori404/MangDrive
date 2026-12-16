package net.mangdev.mangdrive.data

import kotlinx.coroutines.flow.first
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class SeedColor(val label: String, val argb: Long) {
    MOSS("Moss", 0xFF5B8C1E),
    SKY("Sky", 0xFF1E88E5),
    VIOLET("Violet", 0xFF7C4DFF),
    MAGENTA("Magenta", 0xFFD81B9A),
    AMBER("Amber", 0xFFE08A00),
    TEAL("Teal", 0xFF00897B),
}

enum class NavbarStyle(val label: String) {
    STANDAR("Standar flex"),
    DOUBLE_HUMP("Double-hump"),
    SCOOP("Scoop"),
    FLOWING("Flowing"),
    SCALLOPED("Scalloped"),
    DOME("Dome"),
    FLOATING("Floating pill"),
}

enum class IconShape(val label: String) {
    STANDAR("Standar"),
    SCALLOP("Scallop"),
    COOKIE6("Cookie 6"),
    COOKIE9("Cookie 9"),
    BUNGA("Bunga"),
    SUNNY("Sunny"),
    GEM("Gem"),
    CLOVER("Clover"),
    KOTAK("Kotak"),
    ARCH("Arch"),
    DIAMOND("Diamond"),
    PENTAGON("Pentagon"),
    HATI("Hati"),
    PILL("Pill"),
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val seed: SeedColor = SeedColor.MOSS,
    val dynamicColor: Boolean = false,
    val navbarStyle: NavbarStyle = NavbarStyle.DOUBLE_HUMP,
    val gridView: Boolean = true,
    val sortMode: String = "Terbaru",
    val iconShape: IconShape = IconShape.SCALLOP,
    val language: String = "id",
)

private val Context.dataStore by preferencesDataStore(name = "mangdrive_settings")

class SettingsRepository(rawContext: Context) {
    // Always applicationContext: two DataStore instances for one file
    // (activity vs application) throw and silently lose writes.
    private val context: Context = rawContext.applicationContext
    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val pureBlack = booleanPreferencesKey("pure_black")
        val seed = stringPreferencesKey("seed_color")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val navbarStyle = stringPreferencesKey("navbar_style")
        val gridView = booleanPreferencesKey("grid_view")
        val sortMode = stringPreferencesKey("sort_mode")
        val iconShape = stringPreferencesKey("icon_shape")
        val favorites = stringSetPreferencesKey("favorites")
        val hiddenFolders = stringSetPreferencesKey("hidden_folders")
        val history = stringSetPreferencesKey("history")
        val pendingDownloads = stringSetPreferencesKey("pending_downloads")
        val pendingUploads = stringSetPreferencesKey("pending_uploads")
        val syncMappings = stringSetPreferencesKey("sync_mappings")
        val language = stringPreferencesKey("language")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.themeMode]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            pureBlack = prefs[Keys.pureBlack] ?: false,
            seed = prefs[Keys.seed]?.let { runCatching { SeedColor.valueOf(it) }.getOrNull() }
                ?: SeedColor.MOSS,
            dynamicColor = prefs[Keys.dynamicColor] ?: false,
            navbarStyle = prefs[Keys.navbarStyle]?.let {
                runCatching { NavbarStyle.valueOf(it) }.getOrNull()
            } ?: NavbarStyle.DOUBLE_HUMP,
            gridView = prefs[Keys.gridView] ?: true,
            sortMode = prefs[Keys.sortMode] ?: "Terbaru",
            iconShape = prefs[Keys.iconShape]?.let {
                runCatching { IconShape.valueOf(it) }.getOrNull()
            } ?: IconShape.SCALLOP,
            language = prefs[Keys.language] ?: "id",
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) =
        context.dataStore.edit { it[Keys.themeMode] = mode.name }

    suspend fun setPureBlack(value: Boolean) =
        context.dataStore.edit { it[Keys.pureBlack] = value }

    suspend fun setSeed(seed: SeedColor) =
        context.dataStore.edit { it[Keys.seed] = seed.name }

    suspend fun setDynamicColor(value: Boolean) =
        context.dataStore.edit { it[Keys.dynamicColor] = value }

    suspend fun setNavbarStyle(style: NavbarStyle) =
        context.dataStore.edit { it[Keys.navbarStyle] = style.name }

    suspend fun setGridView(value: Boolean) =
        context.dataStore.edit { it[Keys.gridView] = value }

    suspend fun setSortMode(value: String) =
        context.dataStore.edit { it[Keys.sortMode] = value }

    suspend fun setIconShape(value: IconShape) =
        context.dataStore.edit { it[Keys.iconShape] = value.name }

    suspend fun setLanguage(value: String) =
        context.dataStore.edit { it[Keys.language] = value }

    /** Favorited files with enough metadata to render without TDLib. */
    val favorites: Flow<List<DriveFile>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.favorites] ?: emptySet()).mapNotNull { decodeFavorite(it) }
            .sortedByDescending { it.dateEpoch }
    }

    val hiddenFolders: Flow<Set<Long>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.hiddenFolders] ?: emptySet()).mapNotNull { it.toLongOrNull() }.toSet()
    }

    suspend fun setFolderHidden(chatId: Long, hidden: Boolean) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.hiddenFolders] ?: emptySet()).toMutableSet()
            if (hidden) current.add(chatId.toString()) else current.remove(chatId.toString())
            prefs[Keys.hiddenFolders] = current
        }
    }

    suspend fun toggleFavorite(file: DriveFile) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.favorites] ?: emptySet()).toMutableSet()
            val existing = current.firstOrNull { it.startsWith("${file.chatId}|${file.messageId}|") }
            if (existing != null) current.remove(existing) else current.add(encodeFavorite(file))
            prefs[Keys.favorites] = current
        }
    }

    val history: Flow<List<HistoryEntry>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.history] ?: emptySet()).mapNotNull { raw ->
            val parts = raw.split("|")
            if (parts.size < 5) null else HistoryEntry(
                timeEpoch = parts[0].toLongOrNull() ?: 0L,
                type = parts[1], name = parts[2], detail = parts[3],
                sizeBytes = parts[4].toLongOrNull() ?: 0L,
            )
        }.sortedByDescending { it.timeEpoch }
    }

    suspend fun addHistory(type: String, name: String, detail: String, sizeBytes: Long) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.history] ?: emptySet()).toMutableList()
            val clean = { v: String -> v.replace("|", "/") }
            current.add(
                listOf(
                    System.currentTimeMillis() / 1000, clean(type), clean(name),
                    clean(detail), sizeBytes,
                ).joinToString("|"),
            )
            // Keep the newest 200 entries.
            prefs[Keys.history] = current
                .sortedByDescending { it.substringBefore("|").toLongOrNull() ?: 0L }
                .take(200).toSet()
        }
    }

    suspend fun removeHistory(entry: HistoryEntry) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.history] ?: emptySet()).toMutableSet()
            current.removeAll {
                val parts = it.split("|")
                parts.size >= 3 &&
                    parts[0].toLongOrNull() == entry.timeEpoch &&
                    parts[2] == entry.name.replace("|", "/")
            }
            prefs[Keys.history] = current
        }
    }

    // Durable transfer queue: unfinished jobs resume on next launch.
    suspend fun queueDownload(file: DriveFile) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.pendingDownloads] ?: emptySet()).toMutableSet()
            current.add(
                listOf(
                    file.chatId, file.messageId, file.fileId, file.sizeBytes,
                    file.mimeType.replace("|", "/"),
                    file.folderName.replace("|", "/"),
                    file.name.replace("|", "/"),
                ).joinToString("|"),
            )
            prefs[Keys.pendingDownloads] = current
        }
    }

    suspend fun dequeueDownload(file: DriveFile) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.pendingDownloads] ?: emptySet()).toMutableSet()
            current.removeAll {
                val parts = it.split("|")
                parts.size >= 3 &&
                    parts[0].toLongOrNull() == file.chatId &&
                    parts[1].toLongOrNull() == file.messageId
            }
            prefs[Keys.pendingDownloads] = current
        }
    }

    suspend fun pendingDownloads(): List<DriveFile> {
        val prefs = context.dataStore.data.first()
        return (prefs[Keys.pendingDownloads] ?: emptySet()).mapNotNull { raw ->
            val parts = raw.split("|")
            if (parts.size < 7) null else DriveFile(
                id = "queue-${parts[0]}-${parts[1]}",
                name = parts[6], kind = FileKind.DOCUMENT,
                sizeLabel = "", dateLabel = "",
                folderName = parts[5],
                chatId = parts[0].toLongOrNull() ?: 0L,
                messageId = parts[1].toLongOrNull() ?: 0L,
                fileId = parts[2].toIntOrNull() ?: 0,
                sizeBytes = parts[3].toLongOrNull() ?: 0L,
                mimeType = parts[4],
            )
        }
    }

    suspend fun queueUpload(chatId: Long, localPath: String, name: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.pendingUploads] ?: emptySet()).toMutableSet()
            current.add(
                listOf(chatId, localPath.replace("|", "/"), name.replace("|", "/"))
                    .joinToString("|"),
            )
            prefs[Keys.pendingUploads] = current
        }
    }

    suspend fun dequeueUpload(chatId: Long, localPath: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.pendingUploads] ?: emptySet()).toMutableSet()
            current.removeAll {
                val parts = it.split("|")
                parts.size >= 2 && parts[0].toLongOrNull() == chatId &&
                    parts[1] == localPath.replace("|", "/")
            }
            prefs[Keys.pendingUploads] = current
        }
    }

    suspend fun pendingUploads(): List<Triple<Long, String, String>> {
        val prefs = context.dataStore.data.first()
        return (prefs[Keys.pendingUploads] ?: emptySet()).mapNotNull { raw ->
            val parts = raw.split("|")
            if (parts.size < 3) null else Triple(
                parts[0].toLongOrNull() ?: 0L, parts[1], parts[2],
            )
        }
    }

    val syncMappings: Flow<List<SyncMapping>> =
        context.dataStore.data.map { prefs ->
            (prefs[Keys.syncMappings] ?: emptySet()).mapNotNull { raw ->
                val parts = raw.split("|")
                if (parts.size < 7) null else SyncMapping(
                    id = parts[0], localUri = parts[1], localLabel = parts[2],
                    chatId = parts[3].toLongOrNull() ?: 0L,
                    folderName = parts[4],
                    intervalHours = parts[5].toIntOrNull() ?: 6,
                    wifiOnly = parts[6] == "1",
                    lastSyncEpoch = parts.getOrNull(7)?.toLongOrNull() ?: 0L,
                    fileCount = parts.getOrNull(8)?.toIntOrNull() ?: 0,
                )
            }
        }

    suspend fun saveSyncMapping(mapping: SyncMapping) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.syncMappings] ?: emptySet())
                .filterNot { it.substringBefore("|") == mapping.id }
                .toMutableSet()
            val clean = { v: String -> v.replace("|", "/") }
            current.add(
                listOf(
                    mapping.id, clean(mapping.localUri), clean(mapping.localLabel),
                    mapping.chatId, clean(mapping.folderName),
                    mapping.intervalHours, if (mapping.wifiOnly) "1" else "0",
                    mapping.lastSyncEpoch, mapping.fileCount,
                ).joinToString("|"),
            )
            prefs[Keys.syncMappings] = current
        }
    }

    suspend fun deleteSyncMapping(id: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.syncMappings] = (prefs[Keys.syncMappings] ?: emptySet())
                .filterNot { it.substringBefore("|") == id }.toSet()
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { it.remove(Keys.history) }
    }

    private fun encodeFavorite(f: DriveFile): String = listOf(
        f.chatId, f.messageId, f.fileId, f.thumbnailFileId, f.sizeBytes,
        f.dateEpoch, f.kind.name, f.mimeType, f.folderName, f.name,
    ).joinToString("|") { it.toString().replace("|", "/") }

    private fun decodeFavorite(raw: String): DriveFile? {
        val parts = raw.split("|")
        if (parts.size < 10) return null
        val chatId = parts[0].toLongOrNull() ?: return null
        val messageId = parts[1].toLongOrNull() ?: return null
        val size = parts[4].toLongOrNull() ?: 0L
        val date = parts[5].toLongOrNull() ?: 0L
        return DriveFile(
            id = "$chatId:$messageId", name = parts[9],
            kind = runCatching { FileKind.valueOf(parts[6]) }.getOrDefault(FileKind.DOCUMENT),
            sizeLabel = formatBytes(size), dateLabel = formatDate(date),
            folderName = parts[8], chatId = chatId, messageId = messageId,
            fileId = parts[2].toIntOrNull() ?: 0, sizeBytes = size,
            mimeType = parts[7], thumbnailFileId = parts[3].toIntOrNull() ?: 0,
            dateEpoch = date,
        )
    }
}


data class HistoryEntry(
    val timeEpoch: Long,
    val type: String, // "Unggah" or "Simpan"
    val name: String,
    val detail: String,
    val sizeBytes: Long,
)


data class SyncMapping(
    val id: String,
    val localUri: String,
    val localLabel: String,
    val chatId: Long,
    val folderName: String,
    val intervalHours: Int = 6,
    val wifiOnly: Boolean = true,
    val lastSyncEpoch: Long = 0L,
    val fileCount: Int = 0,
)
