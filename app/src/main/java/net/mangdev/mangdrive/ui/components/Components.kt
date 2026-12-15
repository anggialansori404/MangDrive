package net.mangdev.mangdrive.ui.components

import net.mangdev.mangdrive.ui.theme.MangMotion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Scalloped expressive icon holder (file/folder identity only, per DESIGN.md). */
@Composable
fun ScallopIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    size: androidx.compose.ui.unit.Dp = 56.dp,
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            drawPath(
                scallopPath(Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension / 2f),
                containerColor,
            )
        }
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(size * 0.46f))
    }
}

/** Tonal meta chip (file count, size, status). */
@Composable
fun MetaChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Row(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, style = MaterialTheme.typography.labelSmall, color = contentColor)
    }
}

/**
 * M3 Expressive wavy linear progress (custom Canvas so the wave phase can
 * animate with the expressive spring; track stays flat per DESIGN.md).
 */
@Composable
fun WavyProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    phase: Float = 0f,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = MangMotion.defaultSpatialSpec(),
        label = "wavyProgress",
    )
    Canvas(modifier = modifier) {
        val cy = size.height / 2f
        drawLine(trackColor, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 7f, cap = StrokeCap.Round)
        val endX = size.width * animated
        if (endX > 4f) {
            val path = Path()
            var px = 0f
            while (px <= endX) {
                val py = cy + sin((px / 26f) * 2f * PI.toFloat() + phase) * size.height * 0.32f
                if (px == 0f) path.moveTo(px, py) else path.lineTo(px, py)
                px += 4f
            }
            drawPath(path, color, style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawCircle(color, radius = 6f, center = Offset(endX, cy))
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}
