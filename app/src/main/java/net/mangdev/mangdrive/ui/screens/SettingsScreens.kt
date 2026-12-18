package net.mangdev.mangdrive.ui.screens

import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.runtime.collectAsState
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    tdClient: net.mangdev.mangdrive.telegram.TdClient,
    demoMode: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenHistory: () -> Unit = {},
    onOpenSync: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showPassphrase by remember { mutableStateOf(false) }
    var showProxy by remember {
        mutableStateOf(false)
    }
    var showCache by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var otaProgress by remember { mutableStateOf<Float?>(null) }
    var otaInfo by remember {
        mutableStateOf<net.mangdev.mangdrive.data.OtaInfo?>(null)
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text(net.mangdev.mangdrive.ui.components.t("Lainnya"), style = MaterialTheme.typography.headlineMedium) }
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
                    net.mangdev.mangdrive.ui.components.ProfileAvatar(
                        tdClient = tdClient, demoMode = demoMode, size = 58.dp,
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(net.mangdev.mangdrive.ui.components.t(if (demoMode) "Mode demo" else "Terhubung ke Telegram"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            net.mangdev.mangdrive.ui.components.t(if (demoMode) "Belum terhubung ke Telegram" else "Sesi aktif di perangkat ini"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        MetaChip(if (demoMode) "Data contoh" else "Aktif")
                    }
                    Mang(MangPose.WAVE, modifier = Modifier.size(78.dp))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuRow(Icons.Filled.Palette, net.mangdev.mangdrive.ui.components.t("Tampilan", "Appearance"), "Tema, skema warna, gaya navbar", onOpenAppearance)
                MenuRow(Icons.Filled.AccountCircle, net.mangdev.mangdrive.ui.components.t("Akun Telegram", "Telegram account"), "Sesi, folder channel, keluar", onOpenAccount)
                MenuRow(
                    Icons.Filled.Storage, net.mangdev.mangdrive.ui.components.t("Penyimpanan & cache", "Storage & cache"),
                    "Cache pratinjau di perangkat · ketuk untuk bersihkan",
                ) { showCache = true }
                MenuRow(
                    Icons.Filled.History, net.mangdev.mangdrive.ui.components.t("Riwayat", "History"),
                    "Hasil simpan dari Telegram & unggahan",
                    onOpenHistory,
                )
                MenuRow(
                    Icons.Filled.Sync, net.mangdev.mangdrive.ui.components.t("Sinkron Folder", "Folder Sync"),
                    "Cadangkan folder lokal ke Telegram",
                    onOpenSync,
                )
                MenuRow(
                    Icons.Filled.Lock, net.mangdev.mangdrive.ui.components.t("Kata sandi enkripsi", "Encryption passphrase"),
                    "Untuk unggah terenkripsi (.mangenc)",
                ) { showPassphrase = true }
                MenuRow(Icons.Filled.VpnKey, "Proxy", "SOCKS5 / HTTP untuk koneksi Telegram") {
                    showProxy = true
                }
                MenuRow(
                    Icons.Filled.SystemUpdate, net.mangdev.mangdrive.ui.components.t("Periksa pembaruan", "Check for updates"),
                    "Versi terpasang 1.0.5 · OTA dari GitHub",
                ) {
                    scope.launch {
                        val info = net.mangdev.mangdrive.data.OtaUpdate.check(context)
                        if (info == null) {
                            android.widget.Toast.makeText(
                                context, net.mangdev.mangdrive.ui.components.tr("Sudah versi terbaru (1.0.5)"),
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                        } else {
                            otaInfo = info
                        }
                    }
                }
                MenuRow(Icons.Filled.Info, net.mangdev.mangdrive.ui.components.t("Tentang MangDrive", "About MangDrive"), "Versi 1.0.5 · lisensi GPL-3.0") {
                    showAbout = true
                }
            }
        }
    }
    if (showCache) {
        val cacheBytes = remember {
            context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCache = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Penyimpanan & cache")) },
            text = {
                Text(
                    net.mangdev.mangdrive.ui.components.t("Cache pratinjau:") +
                        " ${net.mangdev.mangdrive.data.formatBytes(cacheBytes)}. " +
                        net.mangdev.mangdrive.ui.components.t(
                            "Berkas asli tetap aman di Telegram; membersihkan cache hanya menghapus salinan pratinjau di perangkat."
                        ),
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showCache = false
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                    }
                    android.widget.Toast.makeText(
                        context, net.mangdev.mangdrive.ui.components.tr("Cache dibersihkan"), android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }) { Text(net.mangdev.mangdrive.ui.components.t("Bersihkan cache")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showCache = false },
                ) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }
    otaInfo?.let { info ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { otaInfo = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Pembaruan tersedia")) },
            text = {
                Column {
                    Text(
                        net.mangdev.mangdrive.ui.components.t(
                        "MangDrive ${info.version} (${info.commit}) tersedia. " +
                            "Versi terpasang " +
                            net.mangdev.mangdrive.data.OtaUpdate.CURRENT_VERSION + "."),
                    )
                    if (info.notes.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            net.mangdev.mangdrive.ui.components.t("Perubahan:"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            info.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    otaInfo = null
                    scope.launch {
                        otaProgress = 0f
                        val error = net.mangdev.mangdrive.data.OtaUpdate
                            .downloadAndInstall(context, info) { otaProgress = it }
                        otaProgress = null
                        if (error != null) {
                            android.widget.Toast.makeText(
                                context, net.mangdev.mangdrive.ui.components.tr(error), android.widget.Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Unduh")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { otaInfo = null },
                ) { Text(net.mangdev.mangdrive.ui.components.t("Nanti")) }
            },
        )
    }
    otaProgress?.let { progress ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            title = { Text(net.mangdev.mangdrive.ui.components.t("Mengunduh pembaruan")) },
            text = {
                Column {
                    net.mangdev.mangdrive.ui.components.WavyProgress(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth().height(18.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {},
        )
    }
    if (showAbout) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAbout = false },
            title = null,
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(76.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier.size(62.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerLowest,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Mang(MangPose.WAVE, modifier = Modifier.size(52.dp))
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                net.mangdev.mangdrive.ui.components.t("MangDrive"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            )
                            Text(
                                net.mangdev.mangdrive.ui.components.t("Cloud storage pribadi di atas Telegram"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MetaChip("v1.0.5")
                                MetaChip("GPL-3.0")
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    androidx.compose.material3.HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    listOf(
                        "Pengembang" to "Anggi Al Ansori (Kang Anggi)",
                        "Berbasis konsep" to "Telegram-Drive oleh caamer20",
                        "Repositori referensi" to "github.com/caamer20/Telegram-Drive",
                        "Implementasi" to "Clean-room Android · Kotlin + Compose",
                        "Lisensi" to "GPL-3.0",
                    ).forEach { (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                net.mangdev.mangdrive.ui.components.t(label),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                net.mangdev.mangdrive.ui.components.t(value),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                modifier = Modifier.weight(1.4f),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            net.mangdev.mangdrive.ui.components.t("Bukan aplikasi resmi Telegram."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp),
                        )
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showAbout = false },
                ) { Text(net.mangdev.mangdrive.ui.components.t("Tutup")) }
            },
        )
    }
    if (showPassphrase) {
        val context = androidx.compose.ui.platform.LocalContext.current
        var passphrase by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPassphrase = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Kata sandi enkripsi")) },
            text = {
                Column {
                    Text(
                        net.mangdev.mangdrive.ui.components.t(
                            "Dipakai untuk mengenkripsi unggahan (.mangenc) dan membuka unduhan terenkripsi. Disimpan terenkripsi di perangkat (Android Keystore)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Kata sandi")) },
                        visualTransformation = androidx.compose.ui.text.input
                            .PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    if (passphrase.isNotBlank()) {
                        net.mangdev.mangdrive.telegram.CredentialStore(context)
                            .savePassphrase(passphrase)
                        android.widget.Toast.makeText(
                            context, net.mangdev.mangdrive.ui.components.tr("Kata sandi tersimpan"),
                            android.widget.Toast.LENGTH_LONG,
                        ).show()
                    }
                    showPassphrase = false
                }) { Text(net.mangdev.mangdrive.ui.components.t("Simpan")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showPassphrase = false },
                ) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }
    if (showProxy) {
        var type by remember {
            mutableStateOf("SOCKS5")
        }
        var server by remember {
            mutableStateOf("")
        }
        var port by remember {
            mutableStateOf("1080")
        }
        var username by remember {
            mutableStateOf("")
        }
        var password by remember {
            mutableStateOf("")
        }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showProxy = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Proxy Telegram")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SOCKS5", "HTTP").forEach { label ->
                            androidx.compose.material3.FilterChip(
                                selected = type == label,
                                onClick = { type = label },
                                label = { Text(net.mangdev.mangdrive.ui.components.t(label)) },
                            )
                        }
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = server, onValueChange = { server = it },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Server")) }, singleLine = true,
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = port, onValueChange = { port = it.filter(Char::isDigit) },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Port")) }, singleLine = true,
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = username, onValueChange = { username = it },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Username (opsional)")) }, singleLine = true,
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Password (opsional)")) }, singleLine = true,
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showProxy = false
                    scope.launch {
                        val error = tdClient.setProxy(
                            type, server.trim(), port.toIntOrNull() ?: 1080,
                            username, password,
                        )
                        android.widget.Toast.makeText(
                            context, net.mangdev.mangdrive.ui.components.tr(error ?: "Proxy aktif"), android.widget.Toast.LENGTH_LONG,
                        ).show()
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Aktifkan")) }
            },
            dismissButton = {
                Row {
                    androidx.compose.material3.TextButton(onClick = {
                        showProxy = false
                        scope.launch {
                            val error = tdClient.disableProxy()
                            android.widget.Toast.makeText(
                                context, net.mangdev.mangdrive.ui.components.tr(error ?: "Proxy dimatikan"),
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                        }
                    }) { Text(net.mangdev.mangdrive.ui.components.t("Matikan")) }
                    androidx.compose.material3.TextButton(
                        onClick = { showProxy = false },
                    ) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
                }
            },
        )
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
                Text(net.mangdev.mangdrive.ui.components.t(title), style = MaterialTheme.typography.titleSmall)
                Text(
                    net.mangdev.mangdrive.ui.components.t(subtitle), style = MaterialTheme.typography.bodySmall,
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
    onIconShape: (net.mangdev.mangdrive.data.IconShape) -> Unit = {},
    onLanguage: (String) -> Unit = {},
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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = net.mangdev.mangdrive.ui.components.t("Kembali"))
                }
                Text(net.mangdev.mangdrive.ui.components.t("Tampilan"), style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            SettingsCard(
                icon = Icons.Filled.Language,
                title = net.mangdev.mangdrive.ui.components.t(
                    "Bahasa", "Language",
                ),
                subtitle = "Bahasa Indonesia / English",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.material3.FilterChip(
                        selected = settings.language == "id",
                        onClick = { onLanguage("id") },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Bahasa Indonesia")) },
                    )
                    androidx.compose.material3.FilterChip(
                        selected = settings.language == "en",
                        onClick = { onLanguage("en") },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("English")) },
                    )
                }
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
            SettingsCard(
                icon = Icons.Filled.Palette,
                title = "Bentuk ikon",
                subtitle = "Standar tanpa holder, atau shape expressive Material",
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.height(392.dp),
                    userScrollEnabled = false,
                ) {
                    items(
                        net.mangdev.mangdrive.data.IconShape.entries.toList(),
                        key = { it.name },
                    ) { shape ->
                        val selected = shape == settings.iconShape
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (selected) Modifier.border(
                                            3.dp, MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(16.dp),
                                        ) else Modifier
                                    )
                                    .clickable { onIconShape(shape) },
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.runtime.CompositionLocalProvider(
                                    net.mangdev.mangdrive.ui.components.LocalIconShape
                                        provides shape,
                                ) {
                                    ScallopIcon(Icons.Filled.Palette, size = 50.dp)
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(20.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary, CircleShape,
                                            ),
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
                                shape.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1, softWrap = false,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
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
                    Text(net.mangdev.mangdrive.ui.components.t(title), style = MaterialTheme.typography.titleMedium)
                    subtitle?.let {
                        Text(
                            net.mangdev.mangdrive.ui.components.t(it), style = MaterialTheme.typography.bodySmall,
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
                net.mangdev.mangdrive.ui.components.t(label),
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
            Text(net.mangdev.mangdrive.ui.components.t(title), style = MaterialTheme.typography.titleSmall)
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


@Composable
fun AccountScreen(
    tdClient: net.mangdev.mangdrive.telegram.TdClient,
    demoMode: Boolean,
    onLoggedOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var info by remember { mutableStateOf<String?>(null) }
    var confirmLogout by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!demoMode) info = tdClient.accountInfo()
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = net.mangdev.mangdrive.ui.components.t("Kembali"))
                }
                Text(net.mangdev.mangdrive.ui.components.t("Akun Telegram"), style = MaterialTheme.typography.headlineSmall)
            }
        }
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
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (demoMode) "Mode demo"
                            else info ?: "Memuat akun…",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (demoMode) {
                                "Belum terhubung ke Telegram. Keluar dari demo " +
                                    "untuk masuk dengan akun asli."
                            } else {
                                "Sesi tersimpan aman di perangkat ini. " +
                                    "Folder adalah chat/channel/grup akun ini."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Mang(MangPose.WAVE, modifier = Modifier.size(78.dp))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuRow(
                    Icons.Filled.AccountCircle, "Keluar",
                    if (demoMode) "Keluar dari mode demo"
                    else "Akhiri sesi Telegram di perangkat ini",
                ) { confirmLogout = true }
            }
        }
    }
    if (confirmLogout) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Keluar?")) },
            text = {
                Text(
                    if (demoMode) "Keluar dari mode demo?"
                    else "Sesi Telegram di perangkat ini akan diakhiri. " +
                        "Berkas tetap aman di Telegram.",
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    confirmLogout = false
                    scope.launch {
                        if (!demoMode) tdClient.logOut()
                        onLoggedOut()
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Keluar")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { confirmLogout = false },
                ) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }
}


@Composable
fun HistoryScreen(
    settingsRepository: net.mangdev.mangdrive.data.SettingsRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries by settingsRepository.history
        .collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf("Semua") }
    var deleteTarget by remember {
        mutableStateOf<net.mangdev.mangdrive.data.HistoryEntry?>(null)
    }
    val shown = entries.filter { filter == "Semua" || it.type == filter }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = net.mangdev.mangdrive.ui.components.t("Kembali"))
                }
                Text(
                    net.mangdev.mangdrive.ui.components.t("Riwayat"), style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                if (entries.isNotEmpty()) {
                    androidx.compose.material3.TextButton(onClick = {
                        scope.launch { settingsRepository.clearHistory() }
                    }) { Text(net.mangdev.mangdrive.ui.components.t("Bersihkan")) }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semua", "Unggah", "Simpan").forEach { label ->
                    androidx.compose.material3.FilterChip(
                        selected = filter == label,
                        onClick = { filter = label },
                        label = { Text(net.mangdev.mangdrive.ui.components.t(label), maxLines = 1, softWrap = false) },
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Mang(MangPose.SLEEP, modifier = Modifier.size(110.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Belum ada riwayat"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        net.mangdev.mangdrive.ui.components.t(
                        "Unggahan dan berkas yang disimpan dari Telegram " +
                            "akan tercatat di sini."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
        items(shown.size) { index ->
            val entry = shown[index]
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).background(
                            if (entry.type == "Unggah") {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            CircleShape,
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (entry.type == "Unggah") Icons.Filled.Upload
                            else Icons.Filled.Download,
                            contentDescription = entry.type,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            entry.name, style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                        )
                        Text(
                            entry.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            java.text.SimpleDateFormat(
                                "d MMM yyyy · HH:mm", java.util.Locale("id", "ID"),
                            ).format(java.util.Date(entry.timeEpoch * 1000)) +
                                if (entry.sizeBytes > 0) {
                                    " · " + formatHistorySize(entry.sizeBytes)
                                } else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    MetaChip(entry.type)
                    if (entry.type == "Simpan") {
                        IconButton(onClick = { deleteTarget = entry }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = net.mangdev.mangdrive.ui.components.t("Hapus hasil unduhan"),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
    deleteTarget?.let { entry ->
        val context = androidx.compose.ui.platform.LocalContext.current
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Hapus hasil unduhan?")) },
            text = {
                Text(
                    net.mangdev.mangdrive.ui.components.t(
                    "\"${entry.name}\" akan dihapus dari folder Download " +
                        "beserta catatan riwayatnya."),
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    deleteTarget = null
                    scope.launch {
                        val ok = deleteDownloadedFile(
                            context, entry.detail, entry.name,
                        )
                        if (ok) settingsRepository.removeHistory(entry)
                        android.widget.Toast.makeText(
                            context,
                            net.mangdev.mangdrive.ui.components.tr(
                                if (ok) "Hasil unduhan dihapus"
                                else "Gagal menghapus berkas"
                            ),
                            android.widget.Toast.LENGTH_LONG,
                        ).show()
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Hapus")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { deleteTarget = null },
                ) { Text(net.mangdev.mangdrive.ui.components.t("Batal")) }
            },
        )
    }
}

private fun formatHistorySize(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> "%.1f GB".format(bytes / 1e9)
    bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1e6)
    bytes >= 1_000 -> "%.0f KB".format(bytes / 1e3)
    else -> "$bytes B"
}
