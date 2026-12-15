package net.mangdev.mangdrive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import net.mangdev.mangdrive.data.SettingsRepository
import net.mangdev.mangdrive.telegram.StubTdClient
import net.mangdev.mangdrive.ui.MangDriveApp

class MainActivity : ComponentActivity() {
    // Phase 1: native TDLib not linked yet (no usable Maven artifact);
    // swap StubTdClient for the real client without touching the UI.
    private val tdClient = StubTdClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settingsRepository = SettingsRepository(applicationContext)
        setContent {
            MangDriveApp(
                settingsRepository = settingsRepository,
                tdClient = tdClient,
            )
        }
    }

    override fun onDestroy() {
        tdClient.close()
        super.onDestroy()
    }
}
