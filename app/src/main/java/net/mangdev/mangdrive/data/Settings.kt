package net.mangdev.mangdrive.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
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

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val seed: SeedColor = SeedColor.MOSS,
    val dynamicColor: Boolean = false,
    val navbarStyle: NavbarStyle = NavbarStyle.DOUBLE_HUMP,
    val gridView: Boolean = true,
)

private val Context.dataStore by preferencesDataStore(name = "mangdrive_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val pureBlack = booleanPreferencesKey("pure_black")
        val seed = stringPreferencesKey("seed_color")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val navbarStyle = stringPreferencesKey("navbar_style")
        val gridView = booleanPreferencesKey("grid_view")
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
}
