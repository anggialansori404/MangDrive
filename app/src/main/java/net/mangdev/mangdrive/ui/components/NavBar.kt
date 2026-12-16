package net.mangdev.mangdrive.ui.components

import net.mangdev.mangdrive.ui.theme.MangMotion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.mangdev.mangdrive.data.NavbarStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

enum class Destination(val label: String, val labelEn: String) {
    BERKAS("Berkas", "Files"), TRANSFER("Transfer", "Transfers"),
    FAVORIT("Favorit", "Favorites"), LAINNYA("Lainnya", "More")
}

private fun Destination.icon(selected: Boolean): ImageVector = when (this) {
    Destination.BERKAS -> if (selected) Icons.Filled.Folder else Icons.Outlined.Folder
    Destination.TRANSFER ->
        if (selected) Icons.AutoMirrored.Filled.CompareArrows else Icons.AutoMirrored.Outlined.CompareArrows
    Destination.FAVORIT -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    Destination.LAINNYA -> if (selected) Icons.Filled.MoreVert else Icons.Outlined.MoreVert
}

/**
 * Bottom navigation with the 7 owner-approved styles (mockup v5/v6).
 * Wavy shapes are drawn with Canvas paths ported from the mockup generator:
 * double-hump is a single symmetric cosine; scoop/flowing/dome/scalloped
 * follow the same formulas. Selected = filled icon + bold secondary label
 * (M3 Expressive nav guidance); unselected = outlined + medium.
 */
@Composable
fun MangNavBar(
    style: NavbarStyle,
    selected: Destination,
    onSelect: (Destination) -> Unit,
    onUpload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (style) {
        NavbarStyle.STANDAR -> {
            // Official flexible (short) navigation bar — baseline is no
            // longer recommended in the M3 Expressive update.
            ShortNavigationBar(
                modifier = modifier,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Destination.entries.forEach { dest ->
                    ShortNavigationBarItem(
                        selected = dest == selected,
                        onClick = { onSelect(dest) },
                        icon = { Icon(dest.icon(dest == selected), contentDescription = dest.label) },
                        label = { Text(t(dest.label, dest.labelEn)) },
                    )
                }
            }
        }
        NavbarStyle.FLOATING -> FloatingNavBar(selected, onSelect, modifier)
        else -> WavyNavBar(style, selected, onSelect, onUpload, modifier)
    }
}

@Composable
private fun WavyNavBar(
    style: NavbarStyle,
    selected: Destination,
    onSelect: (Destination) -> Unit,
    onUpload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = MaterialTheme.colorScheme.surface
    val background = MaterialTheme.colorScheme.background
    Box(modifier = modifier.fillMaxWidth().navigationBarsPadding().height(100.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val top = size.height * 0.30f
            val path = Path()
            if (style == NavbarStyle.SCALLOPED) {
                path.moveTo(0f, top + 6f)
                val lobes = 9
                val r = size.width / lobes / 2f
                for (i in 0 until lobes) {
                    val cx = r + i * 2f * r
                    path.arcTo(
                        rect = androidx.compose.ui.geometry.Rect(cx - r, top + 6f - r * 0.72f, cx + r, top + 6f + r * 0.72f),
                        startAngleDegrees = 180f, sweepAngleDegrees = 180f, forceMoveTo = false,
                    )
                }
                path.lineTo(size.width, size.height)
                path.lineTo(0f, size.height)
                path.close()
            } else {
                var px = 0f
                while (px <= size.width) {
                    val t = px / size.width
                    val py = when (style) {
                        NavbarStyle.DOUBLE_HUMP -> top + 7f * cos(4f * PI.toFloat() * t)
                        NavbarStyle.SCOOP -> {
                            val dist = kotlin.math.abs(t - 0.5f)
                            if (dist >= 0.22f) top
                            else top + 24f * (0.5f + 0.5f * cos(PI.toFloat() * dist / 0.22f))
                        }
                        NavbarStyle.FLOWING -> top + 9f * sin(2f * PI.toFloat() * t - PI.toFloat() / 2f) + 4f
                        NavbarStyle.DOME -> {
                            val dist = t - 0.5f
                            top - 30f * exp(-(dist / 0.18f) * (dist / 0.18f)) + 3f * cos(4f * PI.toFloat() * t)
                        }
                        else -> top
                    }
                    if (px == 0f) path.moveTo(px, py) else path.lineTo(px, py)
                    px += 4f
                }
                path.lineTo(size.width, size.height)
                path.lineTo(0f, size.height)
                path.close()
            }
            drawPath(path, surface)
        }

        Row(
            modifier = Modifier.fillMaxSize().padding(top = 26.dp),
            verticalAlignment = Alignment.Top,
        ) {
            NavItem(style, Destination.BERKAS, selected, onSelect, Modifier.weight(1f))
            NavItem(style, Destination.TRANSFER, selected, onSelect, Modifier.weight(1f))
            Spacer(Modifier.width(84.dp))
            NavItem(style, Destination.FAVORIT, selected, onSelect, Modifier.weight(1f))
            NavItem(style, Destination.LAINNYA, selected, onSelect, Modifier.weight(1f))
        }

        // Centre Unggah FAB seated in the wave, with a background ring.
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .shadow(4.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .clickable(onClick = onUpload),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = net.mangdev.mangdrive.ui.components.t("Unggah"),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Text(
                net.mangdev.mangdrive.ui.components.t("Unggah"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.offset(y = (-4).dp),
            )
        }
    }
}

@Composable
private fun NavItem(
    style: NavbarStyle,
    dest: Destination,
    selected: Destination,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = dest == selected
    // Owner rule (15 Dec): on wavy styles the selected marker is icon/label
    // colour only — no indicator shape following the bar. Pill indicator
    // stays on Standar/Floating only (separate code paths).
    val indicator = Color.Transparent
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.86f,
        animationSpec = MangMotion.fastSpatialSpec(),
        label = "navScale",
    )
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onSelect(dest) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(width = 62.dp, height = 36.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .background(indicator, selectorShape(style)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                dest.icon(isSelected),
                contentDescription = dest.label,
                tint = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            t(dest.label, dest.labelEn),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Selected-item indicator shape follows the navbar style (owner rule):
 * the selector speaks the same shape language as its bar.
 */
private fun selectorShape(style: NavbarStyle): Shape = when (style) {
    NavbarStyle.STANDAR, NavbarStyle.FLOATING -> RoundedCornerShape(50)
    NavbarStyle.SCALLOPED -> GenericShape { size, _ ->
        // Flower/scallop ellipse, same lobes as the scalloped bar.
        val cx = size.width / 2f
        val cy = size.height / 2f
        val steps = 160
        for (i in 0..steps) {
            val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
            val m = 0.88f + 0.12f * cos(angle * 10)
            val px = cx + cos(angle) * cx * m
            val py = cy + sin(angle) * cy * m
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    NavbarStyle.DOME -> GenericShape { size, _ ->
        // Arch: high domed top, gently rounded bottom corners.
        moveTo(0f, size.height)
        lineTo(0f, size.height * 0.55f)
        quadraticBezierTo(size.width / 2f, -size.height * 0.55f, size.width, size.height * 0.55f)
        lineTo(size.width, size.height)
        quadraticBezierTo(size.width / 2f, size.height * 1.12f, 0f, size.height)
        close()
    }
    else -> GenericShape { size, _ ->
        // Wavy top edge echoing the bar; rounded bottom corners.
        val amp = size.height * 0.16f
        val base = amp + 2f
        var px = 0f
        while (px <= size.width) {
            val t = px / size.width
            val py = when (style) {
                NavbarStyle.DOUBLE_HUMP -> base + amp * cos(4f * PI.toFloat() * t)
                NavbarStyle.SCOOP -> {
                    val dist = kotlin.math.abs(t - 0.5f)
                    if (dist >= 0.30f) base - amp * 0.4f
                    else base - amp * 0.4f + amp * 1.5f * (0.5f + 0.5f * cos(PI.toFloat() * dist / 0.30f))
                }
                else -> base + amp * sin(2f * PI.toFloat() * t - PI.toFloat() / 2f) // FLOWING
            }
            if (px == 0f) moveTo(px, py) else lineTo(px, py)
            px += 2f
        }
        lineTo(size.width, size.height - 8f)
        quadraticBezierTo(size.width, size.height, size.width - 8f, size.height)
        lineTo(8f, size.height)
        quadraticBezierTo(0f, size.height, 0f, size.height - 8f)
        close()
    }
}

@Composable
private fun FloatingNavBar(
    selected: Destination,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(6.dp, RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(32.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Destination.entries.forEach { dest ->
                val isSelected = dest == selected
                val container by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent,
                    animationSpec = MangMotion.fastEffectsSpec(),
                    label = "floatingIndicator",
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(container)
                        .clickable { onSelect(dest) }
                        .padding(horizontal = if (isSelected) 16.dp else 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        dest.icon(isSelected),
                        contentDescription = dest.label,
                        tint = if (isSelected) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                    if (isSelected) {
                        Spacer(Modifier.width(7.dp))
                        Text(
                            t(dest.label, dest.labelEn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}

/** Mini preview used by the Tampilan > Gaya navbar picker. */
@Composable
fun NavbarPreview(style: NavbarStyle, modifier: Modifier = Modifier) {
    val surface = MaterialTheme.colorScheme.surface
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    val fab = MaterialTheme.colorScheme.primaryContainer
    val dot = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(
        modifier = modifier
            .background(container, RoundedCornerShape(14.dp)),
    ) {
        val top = size.height - 26f
        val cx = size.width / 2f
        when (style) {
            NavbarStyle.FLOATING -> {
                drawRoundRect(
                    surface, Offset(8f, top - 4f), androidx.compose.ui.geometry.Size(size.width - 16f, 22f),
                    androidx.compose.ui.geometry.CornerRadius(11f, 11f),
                )
                drawRoundRect(
                    fab, Offset(12f, top), androidx.compose.ui.geometry.Size(34f, 14f),
                    androidx.compose.ui.geometry.CornerRadius(7f, 7f),
                )
                for (dx in listOf(-6f, 14f, 34f)) drawCircle(dot, 3f, Offset(cx + dx, top + 7f))
            }
            NavbarStyle.STANDAR -> {
                drawRect(surface, Offset(4f, top + 6f), androidx.compose.ui.geometry.Size(size.width - 8f, 16f))
                drawRoundRect(
                    fab, Offset(size.width - 30f, top - 20f), androidx.compose.ui.geometry.Size(22f, 22f),
                    androidx.compose.ui.geometry.CornerRadius(7f, 7f),
                )
                for (dx in listOf(-38f, -14f, 10f, 30f)) drawCircle(dot, 3f, Offset(cx + dx, top + 13f))
            }
            NavbarStyle.SCALLOPED -> {
                drawRect(surface, Offset(4f, top + 4f), androidx.compose.ui.geometry.Size(size.width - 8f, 18f))
                val lobes = 7
                val r = (size.width - 8f) / lobes / 2f
                for (i in 0 until lobes) {
                    drawCircle(surface, r * 0.72f, Offset(4f + r + i * 2f * r, top + 4f))
                }
                drawCircle(fab, 12f, Offset(cx, top - 10f))
                drawSelectorPreview(style, fab, Offset(cx - 40f, top + 12f))
                for (dx in listOf(-40f, -22f, 22f, 40f)) drawCircle(dot, 3f, Offset(cx + dx, top + 12f))
            }
            else -> {
                val path = Path()
                var px = 4f
                while (px <= size.width - 4f) {
                    val t = px / size.width
                    val py = when (style) {
                        NavbarStyle.DOUBLE_HUMP -> top + 4f * cos(4f * PI.toFloat() * t)
                        NavbarStyle.SCOOP -> {
                            val dist = kotlin.math.abs(t - 0.5f)
                            if (dist >= 0.22f) top
                            else top + 12f * (0.5f + 0.5f * cos(PI.toFloat() * dist / 0.22f))
                        }
                        NavbarStyle.FLOWING -> top + 5f * sin(2f * PI.toFloat() * t - PI.toFloat() / 2f) + 2f
                        NavbarStyle.DOME -> {
                            val dist = t - 0.5f
                            top - 16f * exp(-(dist / 0.18f) * (dist / 0.18f)) + 2f
                        }
                        else -> top
                    }
                    if (px == 4f) path.moveTo(px, py) else path.lineTo(px, py)
                    px += 3f
                }
                path.lineTo(size.width - 4f, size.height - 4f)
                path.lineTo(4f, size.height - 4f)
                path.close()
                drawPath(path, surface)
                drawCircle(fab, 12f, Offset(cx, top - 10f))
                drawSelectorPreview(style, fab, Offset(cx - 40f, top + 12f))
                for (dx in listOf(-40f, -22f, 22f, 40f)) drawCircle(dot, 3f, Offset(cx + dx, top + 12f))
            }
        }
    }
}

/** Draws the style's selector shape centred on [center] in previews. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSelectorPreview(
    style: NavbarStyle,
    color: Color,
    center: Offset,
) {
    val w = 30f
    val h = 17f
    val outline = selectorShape(style).createOutline(
        androidx.compose.ui.geometry.Size(w, h),
        androidx.compose.ui.unit.LayoutDirection.Ltr,
        this,
    )
    if (outline is androidx.compose.ui.graphics.Outline.Generic) {
        withTransform({ translate(center.x - w / 2f, center.y - h / 2f) }) {
            drawPath(outline.path, color)
        }
    }
}
