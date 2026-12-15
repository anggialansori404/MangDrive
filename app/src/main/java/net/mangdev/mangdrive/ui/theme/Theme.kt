package net.mangdev.mangdrive.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import net.mangdev.mangdrive.data.AppSettings
import net.mangdev.mangdrive.data.ThemeMode

/**
 * Seed-color scheme generation.
 *
 * Colors are derived from one seed by HSL tonal steps, mirroring how M3
 * dynamic color builds tonal palettes from a source color. UI code must
 * only ever read MaterialTheme.colorScheme roles — never these raw values —
 * so seed changes, dynamic color, dark and pure-black all flow through.
 */
private fun tone(seed: Color, lightness: Float, saturationScale: Float = 1f, hueShift: Float = 0f): Color {
    val (h, s) = rgbToHs(seed)
    val hue = (h + hueShift + 360f) % 360f
    val sat = (s * saturationScale).coerceIn(0f, 1f)
    return hslToColor(hue, sat, lightness.coerceIn(0f, 1f))
}

private fun rgbToHs(color: Color): Pair<Float, Float> {
    val r = color.red; val g = color.green; val b = color.blue
    val max = maxOf(r, g, b); val min = minOf(r, g, b)
    val l = (max + min) / 2f
    if (max == min) return 0f to 0f
    val d = max - min
    val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
    val h = when (max) {
        r -> 60f * (((g - b) / d) % 6f)
        g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }
    return ((h + 360f) % 360f) to s
}

private fun hslToColor(h: Float, s: Float, l: Float): Color {
    val c = (1f - kotlin.math.abs(2f * l - 1f)) * s
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r, g, b) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m)
}

private fun lightSchemeFromSeed(seed: Color): ColorScheme {
    val primary = tone(seed, 0.30f, 0.95f)
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = tone(seed, 0.86f, 0.75f),
        onPrimaryContainer = tone(seed, 0.14f, 0.9f),
        secondary = tone(seed, 0.34f, 0.45f),
        onSecondary = Color.White,
        secondaryContainer = tone(seed, 0.89f, 0.45f),
        onSecondaryContainer = tone(seed, 0.16f, 0.5f),
        // Tertiary: complementary warm accent (Mang's cap lives here).
        tertiary = tone(seed, 0.38f, 0.95f, hueShift = 150f),
        onTertiary = Color.White,
        tertiaryContainer = tone(seed, 0.84f, 0.85f, hueShift = 150f),
        onTertiaryContainer = tone(seed, 0.16f, 0.9f, hueShift = 150f),
        background = tone(seed, 0.93f, 0.42f),
        onBackground = tone(seed, 0.10f, 0.35f),
        surface = tone(seed, 0.97f, 0.35f),
        onSurface = tone(seed, 0.10f, 0.35f),
        surfaceVariant = tone(seed, 0.90f, 0.35f),
        onSurfaceVariant = tone(seed, 0.32f, 0.30f),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = tone(seed, 0.96f, 0.32f),
        surfaceContainer = tone(seed, 0.94f, 0.36f),
        surfaceContainerHigh = tone(seed, 0.92f, 0.40f),
        surfaceContainerHighest = tone(seed, 0.90f, 0.44f),
        outline = tone(seed, 0.55f, 0.30f),
        outlineVariant = tone(seed, 0.80f, 0.35f),
    )
}

private fun darkSchemeFromSeed(seed: Color): ColorScheme {
    return darkColorScheme(
        primary = tone(seed, 0.78f, 0.80f),
        onPrimary = tone(seed, 0.16f, 0.9f),
        primaryContainer = tone(seed, 0.30f, 0.70f),
        onPrimaryContainer = tone(seed, 0.90f, 0.70f),
        secondary = tone(seed, 0.78f, 0.40f),
        onSecondary = tone(seed, 0.16f, 0.45f),
        secondaryContainer = tone(seed, 0.28f, 0.40f),
        onSecondaryContainer = tone(seed, 0.90f, 0.40f),
        tertiary = tone(seed, 0.80f, 0.85f, hueShift = 150f),
        onTertiary = tone(seed, 0.16f, 0.9f, hueShift = 150f),
        tertiaryContainer = tone(seed, 0.30f, 0.75f, hueShift = 150f),
        onTertiaryContainer = tone(seed, 0.90f, 0.80f, hueShift = 150f),
        background = tone(seed, 0.08f, 0.30f),
        onBackground = tone(seed, 0.92f, 0.25f),
        surface = tone(seed, 0.10f, 0.28f),
        onSurface = tone(seed, 0.92f, 0.25f),
        surfaceVariant = tone(seed, 0.22f, 0.28f),
        onSurfaceVariant = tone(seed, 0.78f, 0.25f),
        surfaceContainerLowest = tone(seed, 0.05f, 0.28f),
        surfaceContainerLow = tone(seed, 0.12f, 0.28f),
        surfaceContainer = tone(seed, 0.15f, 0.30f),
        surfaceContainerHigh = tone(seed, 0.19f, 0.32f),
        surfaceContainerHighest = tone(seed, 0.23f, 0.34f),
        outline = tone(seed, 0.55f, 0.25f),
        outlineVariant = tone(seed, 0.32f, 0.28f),
    )
}

private fun ColorScheme.pureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222),
    surfaceVariant = Color(0xFF1E1E1E),
)

/** Emphasized-leaning type scale (M3 Expressive): bold headlines, clear hierarchy. */
private val MangTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MangDriveTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val seed = Color(settings.seed.argb)
    var scheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkSchemeFromSeed(seed)
        else -> lightSchemeFromSeed(seed)
    }
    if (dark && settings.pureBlack) scheme = scheme.pureBlack()

    // Expressive motion scheme: spring physics tokens (spatial overshoots,
    // effects never do) drive every Material component + our custom motion.
    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        typography = MangTypography,
        content = content,
    )
}
