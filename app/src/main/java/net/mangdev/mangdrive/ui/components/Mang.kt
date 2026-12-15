package net.mangdev.mangdrive.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MangPose { WAVE, HOLD, HEART, SLEEP }

/**
 * Mang, the MangDrive mascot — original flat-vector cloud courier drawn on
 * Compose Canvas (geometry ported from tools/draw_mockups_v6.py).
 *
 * Dynamic color rule (owner-confirmed): every color comes from
 * MaterialTheme.colorScheme roles, so Mang recolors with seed color,
 * Material You dynamic color, dark and pure-black themes:
 * body = primaryContainer→primary, arms/sprout = primary,
 * cap/shoes = tertiary family, belly = surface, cheeks = errorContainer tint.
 */
@Composable
fun Mang(
    pose: MangPose,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val body = lerp(scheme.primaryContainer, scheme.primary, 0.45f)
    val bodyDark = scheme.primary
    val belly = scheme.surface
    val cap = lerp(scheme.tertiaryContainer, scheme.tertiary, 0.55f)
    val capDark = scheme.tertiary
    val cheek = lerp(scheme.errorContainer, scheme.error, 0.35f)
    val ink = scheme.onSurface
    val shadow = scheme.surfaceContainerHighest
    val plane = scheme.secondary
    val heart = scheme.error
    val docFill = scheme.surfaceContainerLowest
    val docLine = scheme.outlineVariant

    val transition = rememberInfiniteTransition(label = "mang")
    // Gentle bob.
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "bob",
    )
    // Blink: eyes open most of the cycle, close briefly.
    val blink by transition.animateFloat(
        initialValue = 1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3400
                1f at 0
                1f at 3000
                0.08f at 3120
                1f at 3280
            }
        ),
        label = "blink",
    )
    // Wave arm swing.
    val wave by transition.animateFloat(
        initialValue = -10f, targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "wave",
    )
    val bobOffset = if (animated) (bob - 0.5f) * 4f else 0f
    val eyeScale = if (animated) blink else 1f
    val waveAngle = if (animated) wave else 0f

    Canvas(modifier = modifier) {
        // Design space matches the mockup generator: x in [-115, 115],
        // y in [-130, 115], origin at Mang's centre.
        val s = minOf(size.width / 230f, size.height / 245f)
        val cx = size.width / 2f
        val cy = size.height / 2f + bobOffset * s
        fun x(v: Float) = cx + v * s
        fun y(v: Float) = cy + v * s
        fun r(v: Float) = v * s
        fun oval(x1: Float, y1: Float, x2: Float, y2: Float, color: Color) =
            drawOval(color, Offset(x(x1), y(y1)), Size(r(x2 - x1), r(y2 - y1)))
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float) =
            drawLine(color, Offset(x(x1), y(y1)), Offset(x(x2), y(y2)), r(width), StrokeCap.Round)

        // Ground shadow + shoes
        oval(-62f, 92f, 62f, 110f, shadow)
        oval(-52f, 78f, -8f, 100f, cap)
        oval(10f, 78f, 54f, 100f, cap)

        // Raised waving arm (behind body)
        if (pose == MangPose.WAVE) {
            rotate(degrees = waveAngle, pivot = Offset(x(52f), y(6f))) {
                line(52f, 6f, 88f, -52f, bodyDark, 17f)
                oval(76f, -72f, 104f, -44f, body)
                line(90f, -58f, 92f, -84f, bodyDark, 6f)
                line(90f, -58f, 104f, -72f, bodyDark, 6f)
                line(90f, -58f, 106f, -56f, bodyDark, 6f)
            }
        }

        // Cloud body
        oval(-72f, -58f, 72f, 92f, body)
        oval(-78f, -6f, -18f, 66f, body)
        oval(20f, -14f, 80f, 62f, body)
        oval(-44f, -84f, 48f, 6f, body)
        // Belly
        oval(-40f, 18f, 40f, 88f, belly)

        // Arms by pose
        when (pose) {
            MangPose.HOLD, MangPose.HEART -> {
                line(-56f, 22f, -30f, 52f, bodyDark, 16f)
                line(56f, 22f, 30f, 52f, bodyDark, 16f)
            }
            MangPose.SLEEP -> {
                line(-58f, 18f, -74f, 58f, bodyDark, 16f)
                line(58f, 18f, 74f, 58f, bodyDark, 16f)
            }
            MangPose.WAVE -> {
                line(-56f, 16f, -84f, 48f, bodyDark, 16f)
                oval(-96f, 40f, -70f, 66f, body)
            }
        }

        // Cap + sprout
        drawArc(
            color = cap, startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(x(-56f), y(-104f)), size = Size(r(112f), r(74f)),
        )
        drawRoundRect(
            color = capDark,
            topLeft = Offset(x(-64f), y(-74f)), size = Size(r(134f), r(22f)),
            cornerRadius = CornerRadius(r(8f), r(8f)),
        )
        oval(-4f, -122f, 24f, -98f, bodyDark)
        oval(-26f, -116f, 2f, -94f, body)
        line(-2f, -100f, -2f, -88f, bodyDark, 5f)

        // Face
        if (pose == MangPose.SLEEP) {
            for (ex in listOf(-27f, 27f)) {
                drawArc(
                    color = ink, startAngle = 15f, sweepAngle = 150f, useCenter = false,
                    topLeft = Offset(x(ex - 13f), y(-34f)), size = Size(r(26f), r(22f)),
                    style = Stroke(width = r(5f), cap = StrokeCap.Round),
                )
            }
            drawOval(
                color = ink, topLeft = Offset(x(-7f), y(-4f)), size = Size(r(14f), r(14f)),
                style = Stroke(width = r(4f)),
            )
        } else {
            for (ex in listOf(-27f, 27f)) {
                val eyeH = 26f * eyeScale
                oval(ex - 8f, -25f - eyeH / 2f, ex + 8f, -25f + eyeH / 2f, ink)
                if (eyeScale > 0.4f) oval(ex - 3f, -34f, ex + 4f, -26f, Color.White)
            }
            drawArc(
                color = ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                topLeft = Offset(x(-16f), y(-24f)), size = Size(r(32f), r(32f)),
                style = Stroke(width = r(5f), cap = StrokeCap.Round),
            )
        }
        oval(-56f, -16f, -32f, 2f, cheek)
        oval(32f, -16f, 56f, 2f, cheek)

        // Held document
        if (pose == MangPose.HOLD) {
            drawRoundRect(
                color = docFill,
                topLeft = Offset(x(-34f), y(30f)), size = Size(r(68f), r(62f)),
                cornerRadius = CornerRadius(r(8f), r(8f)),
            )
            drawRoundRect(
                color = docLine,
                topLeft = Offset(x(-34f), y(30f)), size = Size(r(68f), r(62f)),
                cornerRadius = CornerRadius(r(8f), r(8f)),
                style = Stroke(width = r(3f)),
            )
            val fold = Path().apply {
                moveTo(x(16f), y(30f)); lineTo(x(34f), y(48f)); lineTo(x(16f), y(48f)); close()
            }
            drawPath(fold, scheme.secondaryContainer)
            // tiny mountain glyph
            val glyph = Path().apply {
                moveTo(x(-16f), y(68f)); lineTo(x(-4f), y(50f)); lineTo(x(4f), y(60f))
                lineTo(x(10f), y(52f)); lineTo(x(18f), y(68f)); close()
            }
            drawPath(glyph, bodyDark)
            line(-20f, 78f, 20f, 78f, docLine, 5f)
            oval(-44f, 48f, -20f, 72f, body)
            oval(20f, 48f, 44f, 72f, body)
        }

        // Held heart
        if (pose == MangPose.HEART) {
            val heartPath = Path().apply {
                val hx = cx; val hy = y(52f); val hr = r(26f)
                moveTo(hx, hy + hr * 0.9f)
                cubicTo(hx - hr * 1.5f, hy, hx - hr * 0.8f, hy - hr * 1.1f, hx, hy - hr * 0.35f)
                cubicTo(hx + hr * 0.8f, hy - hr * 1.1f, hx + hr * 1.5f, hy, hx, hy + hr * 0.9f)
                close()
            }
            drawPath(heartPath, heart)
        }

        // Paper plane (nod to Telegram, not its logo)
        if (pose == MangPose.WAVE) {
            val px = x(-104f); val py = y(-66f)
            val planePath = Path().apply {
                moveTo(px, py)
                lineTo(px + r(46f), py - r(16f))
                lineTo(px + r(14f), py + r(22f))
                lineTo(px + r(8f), py + r(4f))
                close()
            }
            drawPath(planePath, plane)
            line(-130f, -48f, -110f, -54f, docLine, 4f)
            line(-142f, -32f, -116f, -40f, docLine, 4f)
        }
    }
}

/** Scalloped ("flower") container path, echoing the M3 expressive shape library. */
fun scallopPath(center: Offset, radius: Float, lobes: Int = 12): Path {
    val path = Path()
    val steps = lobes * 16
    for (i in 0..steps) {
        val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
        val rr = radius * (0.88f + 0.12f * cos(angle * lobes))
        val px = center.x + cos(angle) * rr
        val py = center.y + sin(angle) * rr
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}
