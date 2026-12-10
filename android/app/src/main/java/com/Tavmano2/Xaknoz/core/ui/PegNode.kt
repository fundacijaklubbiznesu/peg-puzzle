package com.Tavmano2.Xaknoz.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentClear
import com.Tavmano2.Xaknoz.core.theme.AccentPrimary
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.TextMuted
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.domain.model.PegType

fun pegAccent(type: PegType, highContrast: Boolean): Color = when (type) {
    PegType.EMPTY -> if (highContrast) TextPrimary else TextMuted
    PegType.SLIDE_LEFT -> AccentSecondary
    PegType.SLIDE_RIGHT -> if (highContrast) TextPrimary else AccentPrimary
    PegType.FLIP -> AccentChip
    PegType.BOOST -> AccentClear
    PegType.BLOCK -> if (highContrast) TextPrimary else TextMuted
}

@Composable
fun PegNode(
    type: PegType,
    locked: Boolean,
    hasChip: Boolean,
    highContrast: Boolean,
    flashing: Boolean,
    shaking: Boolean,
    cell: Dp,
    stagger: Float,
    chipScale: Float,
    description: String,
    stateLabel: String,
    onTap: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val accent = pegAccent(type, highContrast)
    val flash by animateFloatAsState(
        targetValue = if (flashing) 1.24f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "pegFlash"
    )
    val shake by animateFloatAsState(
        targetValue = if (shaking) 1f else 0f,
        animationSpec = tween(durationMillis = 90),
        label = "pegShake"
    )
    Box(
        modifier = modifier
            .size(cell)
            .then(if (onTap != null) Modifier.clickable { onTap() } else Modifier)
            .semantics { stateDescription = stateLabel },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = description,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(accent.copy(alpha = if (highContrast) 1f else 0.82f)),
            modifier = Modifier
                .size(cell * 0.62f)
                .graphicsLayer {
                    translationX = (stagger + shake * 0.08f) * cell.toPx()
                    scaleX = flash
                    scaleY = flash
                    alpha = if (type == PegType.EMPTY) 0.5f else 0.95f
                }
        )
        Canvas(
            modifier = Modifier
                .size(cell * 0.62f)
                .graphicsLayer {
                    translationX = (stagger + shake * 0.08f) * cell.toPx()
                }
        ) {
            drawGlyph(type, accent, locked, highContrast)
        }
        if (hasChip) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(cell * 0.40f)
                    .graphicsLayer {
                        translationX = stagger * cell.toPx()
                        scaleX = chipScale
                        scaleY = chipScale
                    }
            )
        }
    }
}

private fun DrawScope.drawGlyph(
    type: PegType,
    accent: Color,
    locked: Boolean,
    highContrast: Boolean
) {
    val w = size.width
    val cx = w / 2f
    val cy = size.height / 2f
    val unit = w * 0.26f
    val stroke = if (highContrast) 3f else 2f
    when (type) {
        PegType.EMPTY -> drawCircle(
            color = accent,
            radius = unit * 0.55f,
            style = Stroke(width = stroke)
        )
        PegType.SLIDE_LEFT -> drawTriangle(cx, cy, unit, true, accent)
        PegType.SLIDE_RIGHT -> drawTriangle(cx, cy, unit, false, accent)
        PegType.FLIP -> {
            drawTriangle(cx - unit * 0.35f, cy, unit * 0.7f, true, accent)
            drawTriangle(cx + unit * 0.35f, cy, unit * 0.7f, false, accent.copy(alpha = 0.6f))
        }
        PegType.BOOST -> {
            drawChevron(cx, cy - unit * 0.45f, unit, accent, stroke)
            drawChevron(cx, cy + unit * 0.35f, unit, accent, stroke)
        }
        PegType.BLOCK -> {
            drawRect(
                color = accent,
                topLeft = Offset(cx - unit * 0.7f, cy - unit * 0.7f),
                size = Size(unit * 1.4f, unit * 1.4f)
            )
            drawLine(
                color = AccentPrimary,
                start = Offset(cx - unit * 0.7f, cy + unit * 0.7f),
                end = Offset(cx + unit * 0.7f, cy - unit * 0.7f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
    if (highContrast && type != PegType.EMPTY) {
        drawCircle(
            color = Color.White,
            radius = unit * 1.05f,
            style = Stroke(width = 2f),
            alpha = 0.55f
        )
    }
    if (locked) {
        drawCircle(
            color = accent,
            radius = unit * 1.2f,
            style = Stroke(width = 2f),
            alpha = 0.7f
        )
    }
}

private fun DrawScope.drawTriangle(
    cx: Float,
    cy: Float,
    unit: Float,
    pointLeft: Boolean,
    color: Color
) {
    val path = Path()
    if (pointLeft) {
        path.moveTo(cx - unit, cy + unit * 0.75f)
        path.lineTo(cx + unit * 0.75f, cy - unit * 0.85f)
        path.lineTo(cx + unit * 0.75f, cy + unit * 0.75f)
    } else {
        path.moveTo(cx + unit, cy + unit * 0.75f)
        path.lineTo(cx - unit * 0.75f, cy - unit * 0.85f)
        path.lineTo(cx - unit * 0.75f, cy + unit * 0.75f)
    }
    path.close()
    drawPath(path = path, color = color)
}

private fun DrawScope.drawChevron(
    cx: Float,
    cy: Float,
    unit: Float,
    color: Color,
    stroke: Float
) {
    drawLine(
        color = color,
        start = Offset(cx - unit * 0.8f, cy - unit * 0.35f),
        end = Offset(cx, cy + unit * 0.35f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(cx, cy + unit * 0.35f),
        end = Offset(cx + unit * 0.8f, cy - unit * 0.35f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
}
