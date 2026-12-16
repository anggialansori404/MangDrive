package net.mangdev.mangdrive.ui

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import net.mangdev.mangdrive.ui.theme.MangMotion

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.mangdev.mangdrive.data.AppSettings
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.NavbarStyle
import net.mangdev.mangdrive.data.SettingsRepository
import net.mangdev.mangdrive.telegram.AuthState
import net.mangdev.mangdrive.telegram.TdClient
import net.mangdev.mangdrive.ui.components.Destination
import net.mangdev.mangdrive.ui.components.MangNavBar
import net.mangdev.mangdrive.ui.components.ScallopIcon
import net.mangdev.mangdrive.ui.screens.BerkasScreen
import net.mangdev.mangdrive.ui.screens.FavoritScreen
import net.mangdev.mangdrive.ui.screens.FolderScreen
import net.mangdev.mangdrive.ui.screens.LainnyaScreen
import net.mangdev.mangdrive.ui.screens.MasukScreen
import net.mangdev.mangdrive.ui.screens.PreviewScreen
import net.mangdev.mangdrive.ui.screens.TampilanScreen
import net.mangdev.mangdrive.ui.screens.TransferScreen
import net.mangdev.mangdrive.ui.theme.MangDriveTheme

private sealed interface Route {
    data object Auth : Route
    data class Main(val dest: Destination) : Route
    data class Folder(val folder: DriveFolder) : Route
    data class Preview(val file: DriveFile, val backTo: Route) : Route
    data object Appearance : Route
    data object Account : Route
    data object History : Route
    data object Sync : Route
}

@Composable
fun MangDriveApp(settingsRepository: SettingsRepository, tdClient: TdClient) {
    val settings by settingsRepository.settings.collectAsState(initial = AppSettings())
    val authState by tdClient.authState.collectAsState()
    val scope = rememberCoroutineScope()

    // Demo preview is explicit and labelled; a real Ready session enters directly.
    var demoMode by remember { mutableStateOf(false) }
    var route by remember { mutableStateOf<Route>(Route.Auth) }
    var showUploadSheet by remember { mutableStateOf(false) }
    var otaInfo by remember {
        mutableStateOf<net.mangdev.mangdrive.data.OtaInfo?>(null)
    }
    var otaBusy by remember { mutableStateOf(false) }
    var otaProgress by remember { mutableStateOf(0f) }
    val appContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        otaInfo = net.mangdev.mangdrive.data.OtaUpdate.check(appContext)
    }

    val inApp = demoMode || authState == AuthState.Ready
    // Real login: entering Ready must land on the dashboard, not stay
    // on the Auth route (demo mode sets the route explicitly).
    LaunchedEffect(authState) {
        if (authState == AuthState.Ready && route == Route.Auth) {
            route = Route.Main(Destination.BERKAS)
        }
    }
    val effectiveRoute = when {
        !inApp -> Route.Auth
        route == Route.Auth -> Route.Main(Destination.BERKAS)
        else -> route
    }

    androidx.activity.compose.BackHandler(
        enabled = effectiveRoute !is Route.Main && effectiveRoute != Route.Auth,
    ) {
        route = when (val r = effectiveRoute) {
            is Route.Folder -> Route.Main(Destination.BERKAS)
            is Route.Preview -> r.backTo
            Route.Appearance, Route.Account, Route.History, Route.Sync ->
                Route.Main(Destination.LAINNYA)
            else -> Route.Main(Destination.BERKAS)
        }
    }

    MangDriveTheme(settings) {
      androidx.compose.runtime.CompositionLocalProvider(
        net.mangdev.mangdrive.ui.components.LocalIconShape provides settings.iconShape,
            net.mangdev.mangdrive.ui.components.LocalLanguage provides settings.language.also { net.mangdev.mangdrive.ui.components.Lang.current = it },
      ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize().statusBarsPadding()) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = effectiveRoute,
                            transitionSpec = {
                                val spatial = MangMotion.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
                                val effects = MangMotion.defaultEffectsSpec<Float>()
                                (slideInHorizontally(spatial) { it / 6 } + fadeIn(effects))
                                    .togetherWith(
                                        slideOutHorizontally(spatial) { -it / 6 } + fadeOut(effects)
                                    )
                            },
                            label = "route",
                        ) { current ->
                            when (current) {
                                Route.Auth -> MasukScreen(
                                    tdClient = tdClient,
                                    onEnterDemo = {
                                        demoMode = true
                                        route = Route.Main(Destination.BERKAS)
                                    },
                                )
                                is Route.Main -> when (current.dest) {
                                    Destination.BERKAS -> BerkasScreen(
                                        tdClient = tdClient,
                                        settingsRepository = settingsRepository,
                                        demoMode = demoMode,
                                        onOpenFolder = { route = Route.Folder(it) },
                                    )
                                    Destination.TRANSFER -> TransferScreen(
                                        tdClient = tdClient,
                                        demoMode = demoMode,
                                    )
                                    Destination.FAVORIT -> FavoritScreen(
                                        tdClient = tdClient,
                                        settingsRepository = settingsRepository,
                                        demoMode = demoMode,
                                        onOpenFile = {
                                            route = Route.Preview(
                                                it, Route.Main(Destination.FAVORIT),
                                            )
                                        },
                                        onExplore = { route = Route.Main(Destination.BERKAS) },
                                    )
                                    Destination.LAINNYA -> LainnyaScreen(
                                        tdClient = tdClient,
                                        demoMode = demoMode,
                                        onOpenAppearance = { route = Route.Appearance },
                                        onOpenAccount = { route = Route.Account },
                                        onOpenHistory = { route = Route.History },
                                        onOpenSync = { route = Route.Sync },
                                    )
                                }
                                is Route.Folder -> FolderScreen(
                                    folder = current.folder,
                                    tdClient = tdClient,
                                    settingsRepository = settingsRepository,
                                    demoMode = demoMode,
                                    gridView = settings.gridView,
                                    onOpenFile = {
                                        route = Route.Preview(it, Route.Folder(current.folder))
                                    },
                                    onToggleView = {
                                        scope.launch { settingsRepository.setGridView(!settings.gridView) }
                                    },
                                    onBack = { route = Route.Main(Destination.BERKAS) },
                                )
                                is Route.Preview -> PreviewScreen(
                                    file = current.file,
                                    tdClient = tdClient,
                                    demoMode = demoMode,
                                    onBack = { route = current.backTo },
                                )
                                Route.Account ->
                                    net.mangdev.mangdrive.ui.screens.AccountScreen(
                                        tdClient = tdClient,
                                        demoMode = demoMode,
                                        onLoggedOut = {
                                            demoMode = false
                                            route = Route.Auth
                                        },
                                        onBack = {
                                            route = Route.Main(Destination.LAINNYA)
                                        },
                                    )
                                Route.History ->
                                    net.mangdev.mangdrive.ui.screens.HistoryScreen(
                                        settingsRepository = settingsRepository,
                                        onBack = {
                                            route = Route.Main(Destination.LAINNYA)
                                        },
                                    )
                                Route.Sync ->
                                    net.mangdev.mangdrive.ui.screens.SyncScreen(
                                        tdClient = tdClient,
                                        settingsRepository = settingsRepository,
                                        demoMode = demoMode,
                                        onBack = {
                                            route = Route.Main(Destination.LAINNYA)
                                        },
                                    )
                                Route.Appearance -> TampilanScreen(
                                    settings = settings,
                                    onThemeMode = { scope.launch { settingsRepository.setThemeMode(it) } },
                                    onPureBlack = { scope.launch { settingsRepository.setPureBlack(it) } },
                                    onSeed = { scope.launch { settingsRepository.setSeed(it) } },
                                    onDynamicColor = { scope.launch { settingsRepository.setDynamicColor(it) } },
                                    onNavbarStyle = { scope.launch { settingsRepository.setNavbarStyle(it) } },
                                    onGridView = { scope.launch { settingsRepository.setGridView(it) } },
                                    onIconShape = { scope.launch { settingsRepository.setIconShape(it) } },
                                    onLanguage = { scope.launch { settingsRepository.setLanguage(it) } },
                                    onBack = { route = Route.Main(Destination.LAINNYA) },
                                )
                            }
                        }

                        // Corner FAB only for styles without a centre FAB.
                        if (effectiveRoute is Route.Main &&
                            (settings.navbarStyle == NavbarStyle.STANDAR ||
                                settings.navbarStyle == NavbarStyle.FLOATING)
                        ) {
                            FloatingActionButton(
                                onClick = { showUploadSheet = true },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 20.dp, bottom = 18.dp),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = net.mangdev.mangdrive.ui.components.t("Unggah"))
                            }
                        }
                    }

                    if (effectiveRoute != Route.Auth) {
                        val selectedDest = when (val r = effectiveRoute) {
                            is Route.Main -> r.dest
                            is Route.Folder -> Destination.BERKAS
                            is Route.Preview -> Destination.BERKAS
                            Route.Appearance -> Destination.LAINNYA
                            Route.Account -> Destination.LAINNYA
                            Route.History, Route.Sync -> Destination.LAINNYA
                            Route.Auth -> Destination.BERKAS
                        }
                        MangNavBar(
                            style = settings.navbarStyle,
                            selected = selectedDest,
                            onSelect = { route = Route.Main(it) },
                            onUpload = { showUploadSheet = true },
                            modifier = Modifier.navigationBarsPadding(),
                        )
                    }
                }
            }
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
                        if (otaBusy) {
                            Spacer(Modifier.height(16.dp))
                            net.mangdev.mangdrive.ui.components.WavyProgress(
                                progress = otaProgress,
                                modifier = Modifier.fillMaxWidth().height(18.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Mengunduh ${(otaProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !otaBusy,
                        onClick = {
                            otaBusy = true
                            otaProgress = 0f
                            scope.launch {
                                val error = net.mangdev.mangdrive.data.OtaUpdate
                                    .downloadAndInstall(appContext, info) { otaProgress = it }
                                otaBusy = false
                                if (error != null) {
                                    android.widget.Toast.makeText(
                                        appContext, error,
                                        android.widget.Toast.LENGTH_LONG,
                                    ).show()
                                } else otaInfo = null
                            }
                        },
                    ) { Text(net.mangdev.mangdrive.ui.components.t(if (otaBusy) "Mengunduh…" else "Unduh & pasang")) }
                },
                dismissButton = {
                    TextButton(onClick = { otaInfo = null }) { Text(net.mangdev.mangdrive.ui.components.t("Nanti")) }
                },
            )
        }
        if (showUploadSheet) {
            val uploadTarget = (route as? Route.Folder)?.folder
            UploadSheet(
                settingsRepository = settingsRepository,
                appScope = scope,
                tdClient = tdClient,
                demoMode = demoMode,
                targetFolder = uploadTarget,
                onDismiss = { showUploadSheet = false },
            )
        }
      } // CompositionLocalProvider
    }

    BackHandler(
        enabled = effectiveRoute is Route.Folder ||
            effectiveRoute is Route.Preview ||
            effectiveRoute == Route.Appearance ||
            effectiveRoute == Route.Account ||
            effectiveRoute == Route.History,
    ) {
        route = when (val r = effectiveRoute) {
            is Route.Folder -> Route.Main(Destination.BERKAS)
            is Route.Preview -> r.backTo
            else -> Route.Main(Destination.LAINNYA)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadSheet(
    settingsRepository: net.mangdev.mangdrive.data.SettingsRepository,
    appScope: kotlinx.coroutines.CoroutineScope,
    tdClient: TdClient,
    demoMode: Boolean,
    targetFolder: DriveFolder?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var showNewFolder by remember { mutableStateOf(false) }
    var showFromLink by remember { mutableStateOf(false) }
    var encryptUpload by remember { mutableStateOf(false) }
    var folders by remember { mutableStateOf<List<DriveFolder>>(emptyList()) }
    var chosenTarget by remember(targetFolder?.chatId) {
        mutableStateOf(targetFolder)
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!demoMode) folders = tdClient.loadFolders()
    }

    fun toast(message: String) =
        android.widget.Toast.makeText(context, net.mangdev.mangdrive.ui.components.tr(message), android.widget.Toast.LENGTH_LONG).show()

    suspend fun resolveTargetChatId(): Long? {
        chosenTarget?.chatId?.takeIf { it != 0L }?.let { return it }
        return tdClient.loadFolders().firstOrNull { it.pinned }?.chatId
    }

    fun uploadUris(uris: List<android.net.Uri>) {
        if (demoMode) { toast("Mode demo: unggahan asli setelah login."); onDismiss(); return }
        if (uris.isEmpty()) return
        onDismiss()
        appScope.launch {
            val chatId = resolveTargetChatId()
            if (chatId == null) { toast("Folder tujuan tidak ditemukan"); return@launch }
            for (uri in uris) {
                val name = queryDisplayName(context, uri) ?: "berkas"
                var local = copyUriToCache(context, uri, name)
                if (local == null) { toast("Gagal membaca $name"); continue }
                if (encryptUpload) {
                    val passphrase = net.mangdev.mangdrive.telegram
                        .CredentialStore(context).loadPassphrase()
                    if (passphrase == null) {
                        toast("Atur kata sandi enkripsi di Lainnya dulu")
                        continue
                    }
                    local = kotlinx.coroutines.withContext(
                        kotlinx.coroutines.Dispatchers.IO,
                    ) {
                        net.mangdev.mangdrive.data.Crypto.encrypt(
                            local!!, passphrase,
                            java.io.File(context.cacheDir, "enc"),
                        )
                    }
                }
                val error = if (
                    net.mangdev.mangdrive.data.SplitFile.needsSplit(local.length())
                ) {
                    toast("Memecah $name menjadi beberapa bagian…")
                    val parts = kotlinx.coroutines.withContext(
                        kotlinx.coroutines.Dispatchers.IO,
                    ) {
                        net.mangdev.mangdrive.data.SplitFile.split(
                            local,
                            java.io.File(context.cacheDir, "split"),
                        )
                    }
                    var partError: String? = null
                    parts.forEach { part ->
                        settingsRepository.queueUpload(
                            chatId, part.absolutePath, part.name,
                        )
                        val result = tdClient.uploadFile(
                            chatId, part.absolutePath, part.name,
                        )
                        settingsRepository.dequeueUpload(
                            chatId, part.absolutePath,
                        )
                        if (result != null) partError = result
                    }
                    partError
                } else {
                    settingsRepository.queueUpload(chatId, local.absolutePath, name)
                    val result = tdClient.uploadFile(
                        chatId, local.absolutePath, name,
                    )
                    settingsRepository.dequeueUpload(chatId, local.absolutePath)
                    result
                }
                if (error == null) {
                    settingsRepository.addHistory(
                        type = "Unggah", name = name,
                        detail = "ke " + (chosenTarget?.name ?: targetFolder?.name
                            ?: "Pesan Tersimpan"),
                        sizeBytes = local.length(),
                    )
                }
                toast(error ?: "Mengunggah $name… lihat tab Transfer")
            }
        }
    }

    val documentPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris -> uploadUris(uris) }
    val mediaPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetMultipleContents(),
    ) { uris -> uploadUris(uris) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(Modifier.padding(start = 22.dp, end = 22.dp, bottom = 36.dp)) {
            Text(net.mangdev.mangdrive.ui.components.t("Unggah ke MangDrive"), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                net.mangdev.mangdrive.ui.components.t(
                    "Berkas tersimpan sebagai pesan Telegram di chat tujuan, maks 2 GB per berkas."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                net.mangdev.mangdrive.ui.components.t("Simpan ke"), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            var showTargetPicker by remember { mutableStateOf(false) }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
                    .clickable { showTargetPicker = true },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Folder, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        chosenTarget?.name
                            ?: folders.firstOrNull { it.pinned }?.name
                            ?: "Saved Messages",
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        contentDescription = net.mangdev.mangdrive.ui.components.t("Pilih folder tujuan"),
                    )
                }
            }
            if (showTargetPicker) {
                var targetQuery by remember { mutableStateOf("") }
                val options = folders.filter {
                    targetQuery.isBlank() ||
                        it.name.contains(targetQuery, ignoreCase = true)
                }
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showTargetPicker = false },
                    title = { Text(net.mangdev.mangdrive.ui.components.t("Simpan ke")) },
                    text = {
                        Column {
                            androidx.compose.material3.OutlinedTextField(
                                value = targetQuery,
                                onValueChange = { targetQuery = it },
                                label = { Text(net.mangdev.mangdrive.ui.components.t("Cari folder/chat")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.heightIn(max = 360.dp),
                            ) {
                                items(options.size) { index ->
                                    val folder = options[index]
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .clickable {
                                                chosenTarget = folder
                                                showTargetPicker = false
                                            }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        net.mangdev.mangdrive.ui.screens.FolderAvatar(
                                            folder, tdClient, demoMode, 40.dp,
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                folder.name,
                                                style = MaterialTheme.typography.bodyLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                folder.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme
                                                    .onSurfaceVariant,
                                            )
                                        }
                                        if ((chosenTarget?.chatId ?: 0L) ==
                                            folder.chatId
                                        ) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = net.mangdev.mangdrive.ui.components.t("Terpilih"),
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }
                                if (options.isEmpty()) {
                                    item {
                                        Text(
                                            net.mangdev.mangdrive.ui.components.t("Tidak ada folder cocok."),
                                            color = MaterialTheme.colorScheme
                                                .onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 12.dp),
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showTargetPicker = false }) {
                            Text(net.mangdev.mangdrive.ui.components.t("Batal"))
                        }
                    },
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Enkripsi unggahan"),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        net.mangdev.mangdrive.ui.components.t("AES-256-GCM, tersimpan sebagai .mangenc"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                androidx.compose.material3.Switch(
                    checked = encryptUpload,
                    onCheckedChange = { encryptUpload = it },
                )
            }
            Spacer(Modifier.height(20.dp))
            UploadOption(Icons.Filled.Description, "Berkas", "Dokumen, arsip, APK, dan lainnya") {
                documentPicker.launch(arrayOf("*/*"))
            }
            UploadOption(Icons.Filled.PhotoLibrary, "Foto & video", "Dari galeri perangkat") {
                mediaPicker.launch("image/*")
            }
            UploadOption(Icons.Filled.CreateNewFolder, "Folder baru", "Channel privat baru di Telegram") {
                showNewFolder = true
            }
            UploadOption(Icons.Filled.Link, "Dari tautan", "Unduh dari URL lalu simpan") {
                showFromLink = true
            }
        }
    }

    if (showNewFolder) {
        var name by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNewFolder = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Folder baru")) },
            text = {
                Column {
                    Text(
                        net.mangdev.mangdrive.ui.components.t("Folder adalah channel privat baru di akun Telegram kamu."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text(net.mangdev.mangdrive.ui.components.t("Nama folder")) }, singleLine = true,
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showNewFolder = false
                    if (demoMode) { toast("Mode demo."); return@TextButton }
                    if (name.isBlank()) { toast("Nama folder kosong"); return@TextButton }
                    onDismiss()
                    appScope.launch {
                        toast(tdClient.createFolder(name.trim())
                            ?: "Folder \"${name.trim()}\" dibuat")
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Buat")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showNewFolder = false }) {
                    Text(net.mangdev.mangdrive.ui.components.t("Batal"))
                }
            },
        )
    }

    if (showFromLink) {
        var url by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showFromLink = false },
            title = { Text(net.mangdev.mangdrive.ui.components.t("Unggah dari tautan")) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = url, onValueChange = { url = it },
                    label = { Text(net.mangdev.mangdrive.ui.components.t("URL berkas")) }, singleLine = true,
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showFromLink = false
                    if (demoMode) { toast("Mode demo."); return@TextButton }
                    if (!url.startsWith("http")) { toast("URL tidak valid"); return@TextButton }
                    onDismiss()
                    appScope.launch {
                        val chatId = resolveTargetChatId()
                        if (chatId == null) { toast("Folder tujuan tidak ditemukan"); return@launch }
                        toast("Mengunduh dari tautan…")
                        val downloaded = downloadUrlToCache(context, url.trim())
                        if (downloaded == null) {
                            toast("Gagal mengunduh dari tautan")
                        } else {
                            settingsRepository.queueUpload(
                                chatId, downloaded.absolutePath, downloaded.name,
                            )
                            val error = tdClient.uploadFile(
                                chatId, downloaded.absolutePath, downloaded.name,
                            )
                            settingsRepository.dequeueUpload(
                                chatId, downloaded.absolutePath,
                            )
                            if (error == null) {
                                settingsRepository.addHistory(
                                    type = "Unggah", name = downloaded.name,
                                    detail = "dari tautan ke " +
                                        (chosenTarget?.name ?: targetFolder?.name
                                            ?: "Pesan Tersimpan"),
                                    sizeBytes = downloaded.length(),
                                )
                            }
                            toast(error ?: "Mengunggah ${downloaded.name}… lihat tab Transfer")
                        }
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Unggah")) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showFromLink = false }) {
                    Text(net.mangdev.mangdrive.ui.components.t("Batal"))
                }
            },
        )
    }
}

private fun queryDisplayName(
    context: android.content.Context,
    uri: android.net.Uri,
): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) return cursor.getString(index)
    }
    return uri.lastPathSegment?.substringAfterLast('/')
}

private suspend fun copyUriToCache(
    context: android.content.Context,
    uri: android.net.Uri,
    name: String,
): java.io.File? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    runCatching {
        val dir = java.io.File(context.cacheDir, "uploads").apply { mkdirs() }
        val dest = java.io.File(dir, name.replace('/', '_'))
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { input.copyTo(it) }
        } ?: return@runCatching null
        dest
    }.getOrNull()
}

private suspend fun downloadUrlToCache(
    context: android.content.Context,
    url: String,
): java.io.File? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    runCatching {
        val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        connection.connectTimeout = 30_000
        connection.readTimeout = 120_000
        connection.instanceFollowRedirects = true
        val name = url.substringBefore('?').substringAfterLast('/')
            .ifBlank { "unduhan" }
        val dir = java.io.File(context.cacheDir, "uploads").apply { mkdirs() }
        val dest = java.io.File(dir, name)
        connection.inputStream.use { input ->
            dest.outputStream().use { input.copyTo(it) }
        }
        dest
    }.getOrNull()
}

@Composable
private fun UploadOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        ScallopIcon(icon, size = 52.dp)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(net.mangdev.mangdrive.ui.components.t(title), style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
