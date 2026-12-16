package net.mangdev.mangdrive.ui.screens

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.mangdev.mangdrive.telegram.AuthState
import net.mangdev.mangdrive.telegram.CredentialStore
import net.mangdev.mangdrive.telegram.TdClient
import net.mangdev.mangdrive.telegram.TdParameters
import net.mangdev.mangdrive.ui.components.Mang
import net.mangdev.mangdrive.ui.components.MangPose
import net.mangdev.mangdrive.ui.components.scallopPath
import java.io.File

/**
 * Login flow (mockup v6 "Masuk"): api_id/api_hash → phone → code → 2FA.
 * Driven by the real [TdClient] state machine; with the Phase 1 stub the
 * submit honestly reports that TDLib is not connected yet.
 */
@Composable
fun MasukScreen(
    tdClient: TdClient,
    onEnterDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authState by tdClient.authState.collectAsState()
    val tdError by tdClient.errorMessage.collectAsState()
    val credentialStore = remember { CredentialStore(context) }
    val saved = remember { credentialStore.load() }

    var apiId by remember { mutableStateOf(saved?.first?.toString() ?: "") }
    var apiHash by remember { mutableStateOf(saved?.second ?: "") }
    var phone by remember { mutableStateOf("+62 ") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            val halo = MaterialTheme.colorScheme.primaryContainer
            Canvas(Modifier.size(216.dp)) {
                drawPath(
                    scallopPath(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f),
                    halo,
                )
            }
            Mang(MangPose.WAVE, modifier = Modifier.size(188.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(net.mangdev.mangdrive.ui.components.t("MangDrive"), style = MaterialTheme.typography.headlineLarge)
        Text(
            net.mangdev.mangdrive.ui.components.t("Drive pribadi dari akun Telegram kamu"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(30.dp))

        when (val state = authState) {
            is AuthState.WaitQr -> {
                val qrBitmap = remember(state.link) { makeQrBitmap(state.link) }
                if (qrBitmap != null) {
                    Surface(
                        color = androidx.compose.ui.graphics.Color.White,
                        shape = RoundedCornerShape(24.dp),
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = qrBitmap,
                            contentDescription = "Kode QR masuk",
                            modifier = Modifier.padding(18.dp).size(240.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Pindai dari Telegram di perangkat lain:\n" +
                        "Pengaturan → Perangkat → Hubungkan Perangkat Desktop",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            is AuthState.WaitCode -> {
                AuthField(
                    value = code, onValueChange = { code = it.filter(Char::isDigit) },
                    label = "Kode masuk",
                    helper = "Kode dikirim lewat aplikasi Telegram.",
                    keyboardType = KeyboardType.NumberPassword,
                )
                Spacer(Modifier.height(18.dp))
                PrimaryAuthButton("Verifikasi kode", busy) {
                    if (code.length < 5) {
                        localError = "Kode masuk biasanya 5 digit."
                    } else scope.launch {
                        busy = true; tdClient.checkCode(code); busy = false
                    }
                }
            }
            is AuthState.WaitPassword -> {
                AuthField(
                    value = password, onValueChange = { password = it },
                    label = "Kata sandi cloud (2FA)",
                    helper = state.hint.takeIf { it.isNotBlank() }?.let { "Petunjuk: $it" },
                    keyboardType = KeyboardType.Password,
                    password = true,
                )
                Spacer(Modifier.height(18.dp))
                PrimaryAuthButton("Masuk", busy) {
                    scope.launch {
                        busy = true; tdClient.checkPassword(password); busy = false
                    }
                }
            }
            else -> {
                AuthField(
                    value = apiId, onValueChange = { apiId = it.filter(Char::isDigit) },
                    label = "API ID",
                    helper = "Dari my.telegram.org → API development tools",
                    keyboardType = KeyboardType.Number,
                )
                Spacer(Modifier.height(14.dp))
                AuthField(
                    value = apiHash, onValueChange = { apiHash = it.trim() },
                    label = "API Hash",
                    keyboardType = KeyboardType.Password,
                    password = true,
                )
                Spacer(Modifier.height(14.dp))
                AuthField(
                    value = phone, onValueChange = { phone = it },
                    label = "Nomor telepon",
                    keyboardType = KeyboardType.Phone,
                )
                Spacer(Modifier.height(22.dp))
                PrimaryAuthButton("Kirim kode masuk", busy) {
                    val id = apiId.toIntOrNull()
                    when {
                        id == null || id <= 0 -> localError = "API ID harus berupa angka dari my.telegram.org."
                        apiHash.length < 16 -> localError = "API Hash sepertinya belum lengkap."
                        phone.filter(Char::isDigit).length < 9 ->
                            localError = "Nomor telepon belum lengkap, sertakan kode negara."
                        else -> scope.launch {
                            localError = null
                            busy = true
                            // Persist first (Keystore-encrypted), then hand to TDLib.
                            credentialStore.save(id, apiHash)
                            tdClient.setParameters(
                                TdParameters(
                                    apiId = id,
                                    apiHash = apiHash,
                                    databaseDirectory = File(context.filesDir, "tdlib").absolutePath,
                                    deviceModel = Build.MODEL ?: "Android",
                                    systemVersion = "Android ${Build.VERSION.RELEASE}",
                                    appVersion = "0.26.0",
                                )
                            )
                            if (tdClient.authState.value == AuthState.WaitPhoneNumber) {
                                tdClient.setPhoneNumber(phone.replace(" ", ""))
                            }
                            busy = false
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = {
                    val id = apiId.toIntOrNull()
                    if (id == null || apiHash.length < 16) {
                        localError = "Isi API ID dan API Hash dulu untuk masuk dengan QR."
                    } else scope.launch {
                        localError = null
                        busy = true
                        credentialStore.save(id, apiHash)
                        tdClient.setParameters(
                            TdParameters(
                                apiId = id, apiHash = apiHash,
                                databaseDirectory = File(context.filesDir, "tdlib").absolutePath,
                                deviceModel = Build.MODEL ?: "Android",
                                systemVersion = "Android ${Build.VERSION.RELEASE}",
                                appVersion = "0.26.0",
                            )
                        )
                        tdClient.requestQrLogin()
                        busy = false
                    }
                }) { Text(net.mangdev.mangdrive.ui.components.t("Masuk dengan kode QR")) }
                Spacer(Modifier.height(4.dp))
                Text(
                    net.mangdev.mangdrive.ui.components.t("Kode dikirim lewat aplikasi Telegram.\nKredensial hanya tersimpan di perangkat ini."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        val errorMessage = localError ?: tdError ?: (authState as? AuthState.Error)?.message
        if (errorMessage != null) {
            Spacer(Modifier.height(18.dp))
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        TextButton(onClick = onEnterDemo) {
            Text(net.mangdev.mangdrive.ui.components.t("Lihat demo tampilan (data contoh)"))
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(16.dp),
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    Icons.Filled.Info, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    net.mangdev.mangdrive.ui.components.t("Bukan aplikasi Telegram"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    helper: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(net.mangdev.mangdrive.ui.components.t(label)) },
        supportingText = helper?.let { { Text(it) } },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password) PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PrimaryAuthButton(label: String, busy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().height(58.dp),
        shape = RoundedCornerShape(29.dp),
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp,
            )
        } else {
            Text(net.mangdev.mangdrive.ui.components.t(label), style = MaterialTheme.typography.labelLarge)
        }
    }
}


private fun makeQrBitmap(
    content: String,
): androidx.compose.ui.graphics.ImageBitmap? = runCatching {
    val matrix = com.google.zxing.qrcode.QRCodeWriter().encode(
        content, com.google.zxing.BarcodeFormat.QR_CODE, 640, 640,
    )
    val bitmap = android.graphics.Bitmap.createBitmap(
        640, 640, android.graphics.Bitmap.Config.RGB_565,
    )
    for (x in 0 until 640) {
        for (y in 0 until 640) {
            bitmap.setPixel(
                x, y,
                if (matrix[x, y]) android.graphics.Color.BLACK
                else android.graphics.Color.WHITE,
            )
        }
    }
    bitmap.asImageBitmap()
}.getOrNull()
