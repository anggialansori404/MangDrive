package net.mangdev.mangdrive.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.mangdev.mangdrive.data.AppSettings
import net.mangdev.mangdrive.data.NavbarStyle
import net.mangdev.mangdrive.data.SeedColor
import net.mangdev.mangdrive.data.ThemeMode
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import net.mangdev.mangdrive.ui.components.MetaChip
import net.mangdev.mangdrive.ui.components.NavbarPreview
import net.mangdev.mangdrive.ui.components.ScallopIcon
import net.mangdev.mangdrive.ui.components.scallopPath

@Composable
fun LainnyaScreen(
    onOpenAppearance: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text("Lainnya", style = MaterialTheme.typography.headlineMedium) }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(58.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "A", style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Mode demo", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Belum terhubung ke Telegram",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        MetaChip("Data contoh")
                    }
                    Mang(MangPose.WAVE, modifier = Modifier.size(78.dp))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuRow(Icons.Filled.Palette, "Tampilan", "Tema, skema warna, gaya navbar", onOpenAppearance)
                MenuRow(Icons.Filled.AccountCircle, "Akun Telegram", "Sesi, folder channel, keluar", onOpenAccount)
                MenuRow(Icons.Filled.Storage, "Penyimpanan & cache", "48,2 GB di Telegram · cache 312 MB") {}
                MenuRow(Icons.Filled.Lock, "Keamanan", "Kunci aplikasi, sidik jari") {}
                MenuRow(Icons.Filled.Favorite, "Dukung pengembang", "Terima kasih (⁠^⁠‿⁠^⁠)") {}
                MenuRow(Icons.Filled.Language, "Bahasa", "Bahasa Indonesia") {}
                MenuRow(Icons.Filled.Info, "Tentang MangDrive", "Versi 0.1.0 · lisensi GPL-3.0") {}
            }
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScallopIcon(icon, size = 50.dp)
            Spacer(Modifier.width(15.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TampilanScreen(
    settings: AppSettings,
    onThemeMode: (ThemeMode) -> Unit,
    onPureBlack: (Boolean) -> Unit,
    onSeed: (SeedColor) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onNavbarStyle: (NavbarStyle) -> Unit,
    onGridView: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Text("Tampilan", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            SettingsCard(
                icon = Icons.Filled.LightMode,
                title = "Tema aplikasi",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSegment("Sistem", Icons.Filled.PhoneAndroid, settings.themeMode == ThemeMode.SYSTEM, Modifier.weight(1f)) {
                        onThemeMode(ThemeMode.SYSTEM)
                    }
                    ThemeSegment("Terang", Icons.Filled.LightMode, settings.themeMode == ThemeMode.LIGHT, Modifier.weight(1f)) {
                        onThemeMode(ThemeMode.LIGHT)
                    }
                    ThemeSegment("Gelap", Icons.Filled.DarkMode, settings.themeMode == ThemeMode.DARK, Modifier.weight(1f)) {
                        onThemeMode(ThemeMode.DARK)
                    }
                }
            }
        }
        item {
            SettingsCard(
                icon = Icons.Filled.Palette,
                title = "Skema warna",
                subtitle = "Pilih warna dasar (seed) · Mang ikut berubah",
                trailing = { Mang(MangPose.HEART, modifier = Modifier.size(64.dp)) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SeedColor.entries.forEach { seed ->
                        val selected = seed == settings.seed && !settings.dynamicColor
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(seed.argb))
                                .then(
                                    if (selected) Modifier.border(
                                        3.dp, MaterialTheme.colorScheme.primary, CircleShape
                                    ) else Modifier
                                )
                                .clickable { onSeed(seed) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = seed.label, tint = Color.White)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                SwitchRow(
                    title = "Warna dinamis",
                    subtitle = "Ikuti warna wallpaper (Material You)",
                    checked = settings.dynamicColor,
                    onCheckedChange = onDynamicColor,
                )
            }
        }
        item {
            SettingsCard(
                icon = Icons.Filled.SwapHoriz,
                title = "Gaya navbar",
                subtitle = "Bentuk navigasi bawah, bebas diganti",
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.height(196.dp),
                    userScrollEnabled = false,
                ) {
                    items(NavbarStyle.entries.toList(), key = { it.name }) { style ->
                        val selected = style == settings.navbarStyle
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (selected) Modifier.border(
                                            3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)
                                        ) else Modifier
                                    )
                                    .clickable { onNavbarStyle(style) },
                            ) {
                                NavbarPreview(style, Modifier.fillMaxSize())
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(20.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Filled.Check, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                style.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        item {
            SettingsCard(icon = Icons.Filled.DarkMode, title = "Tema hitam pekat") {
                SwitchRow(
                    title = "Hitam murni",
                    subtitle = "Untuk layar OLED, aktif di tema gelap",
                    checked = settings.pureBlack,
                    onCheckedChange = onPureBlack,
                )
            }
        }
        item {
            SettingsCard(icon = Icons.Filled.GridView, title = "Tampilan awal folder") {
                SwitchRow(
                    title = "Tampilan kisi",
                    subtitle = "Kisi untuk foto, daftar untuk dokumen",
                    checked = settings.gridView,
                    onCheckedChange = onGridView,
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScallopIcon(icon, size = 50.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    subtitle?.let {
                        Text(
                            it, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                trailing?.invoke()
            }
            Spacer(Modifier.height(18.dp))
            content()
        }
    }
}

@Composable
private fun ThemeSegment(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondaryContainer
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon, contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            thumbContent = if (checked) {
                {
                    Icon(
                        Icons.Filled.Check, contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                }
            } else null,
        )
    }
}
