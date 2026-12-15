package net.mangdev.mangdrive.ui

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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import net.mangdev.mangdrive.ui.screens.TampilanScreen
import net.mangdev.mangdrive.ui.screens.TransferScreen
import net.mangdev.mangdrive.ui.theme.MangDriveTheme

private sealed interface Route {
    data object Auth : Route
    data class Main(val dest: Destination) : Route
    data class Folder(val folder: DriveFolder) : Route
    data object Appearance : Route
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MangDriveApp(settingsRepository: SettingsRepository, tdClient: TdClient) {
    val settings by settingsRepository.settings.collectAsState(initial = AppSettings())
    val authState by tdClient.authState.collectAsState()
    val scope = rememberCoroutineScope()

    // Demo preview is explicit and labelled; a real Ready session enters directly.
    var demoMode by remember { mutableStateOf(false) }
    var route by remember { mutableStateOf<Route>(Route.Auth) }
    var showUploadSheet by remember { mutableStateOf(false) }

    val inApp = demoMode || authState == AuthState.Ready
    val effectiveRoute = if (!inApp) Route.Auth else route

    MangDriveTheme(settings) {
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
                                val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Int>()
                                val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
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
                                        onOpenFolder = { route = Route.Folder(it) },
                                    )
                                    Destination.TRANSFER -> TransferScreen()
                                    Destination.FAVORIT -> FavoritScreen(
                                        onExplore = { route = Route.Main(Destination.BERKAS) },
                                    )
                                    Destination.LAINNYA -> LainnyaScreen(
                                        onOpenAppearance = { route = Route.Appearance },
                                        onOpenAccount = {
                                            demoMode = false
                                            route = Route.Auth
                                        },
                                    )
                                }
                                is Route.Folder -> FolderScreen(
                                    folder = current.folder,
                                    gridView = settings.gridView,
                                    onToggleView = {
                                        scope.launch { settingsRepository.setGridView(!settings.gridView) }
                                    },
                                    onBack = { route = Route.Main(Destination.BERKAS) },
                                )
                                Route.Appearance -> TampilanScreen(
                                    settings = settings,
                                    onThemeMode = { scope.launch { settingsRepository.setThemeMode(it) } },
                                    onPureBlack = { scope.launch { settingsRepository.setPureBlack(it) } },
                                    onSeed = { scope.launch { settingsRepository.setSeed(it) } },
                                    onDynamicColor = { scope.launch { settingsRepository.setDynamicColor(it) } },
                                    onNavbarStyle = { scope.launch { settingsRepository.setNavbarStyle(it) } },
                                    onGridView = { scope.launch { settingsRepository.setGridView(it) } },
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
                                Icon(Icons.Filled.Add, contentDescription = "Unggah")
                            }
                        }
                    }

                    if (effectiveRoute != Route.Auth) {
                        val selectedDest = when (val r = effectiveRoute) {
                            is Route.Main -> r.dest
                            is Route.Folder -> Destination.BERKAS
                            Route.Appearance -> Destination.LAINNYA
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

        if (showUploadSheet) {
            UploadSheet(onDismiss = { showUploadSheet = false })
        }
    }

    BackHandler(enabled = effectiveRoute is Route.Folder || effectiveRoute == Route.Appearance) {
        route = when (effectiveRoute) {
            is Route.Folder -> Route.Main(Destination.BERKAS)
            else -> Route.Main(Destination.LAINNYA)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(Modifier.padding(start = 22.dp, end = 22.dp, bottom = 36.dp)) {
            Text("Unggah ke MangDrive", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Berkas tersimpan sebagai pesan Telegram, maks 2 GB per berkas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            UploadOption(Icons.Filled.Description, "Berkas", "Dokumen, arsip, APK, dan lainnya", onDismiss)
            UploadOption(Icons.Filled.PhotoLibrary, "Foto & video", "Dari galeri perangkat", onDismiss)
            UploadOption(Icons.Filled.CreateNewFolder, "Folder baru", "Channel privat baru di Telegram", onDismiss)
            UploadOption(Icons.Filled.Link, "Dari tautan", "Unduh dari URL lalu simpan", onDismiss)
        }
    }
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
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
