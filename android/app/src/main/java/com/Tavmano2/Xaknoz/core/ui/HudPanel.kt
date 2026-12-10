package com.Tavmano2.Xaknoz.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    accent: Color = AccentSecondary,
    container: Color = SurfaceGlass.copy(alpha = 0.62f),
    corner: Dp = 20.dp,
    borderAlpha: Float = 0.42f,
    bracketLength: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = container,
        border = BorderStroke(1.2.dp, accent.copy(alpha = borderAlpha))
    ) {
        Box {
            CornerBrackets(
                modifier = Modifier.matchParentSize(),
                accent = accent,
                length = bracketLength
            )
            content()
        }
    }
}

@Composable
fun CornerBrackets(
    modifier: Modifier = Modifier,
    accent: Color = AccentSecondary,
    length: Dp = 20.dp,
    inset: Dp = 10.dp,
    alpha: Float = 0.6f
) {
    Canvas(modifier = modifier) {
        val len = length.toPx()
        val pad = inset.toPx()
        val stroke = 2f
        val w = size.width
        val h = size.height
        val color = accent.copy(alpha = alpha)
        drawLine(color, Offset(pad, pad + len), Offset(pad, pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(pad, pad), Offset(pad + len, pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(w - pad - len, pad), Offset(w - pad, pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(w - pad, pad), Offset(w - pad, pad + len), stroke, StrokeCap.Round)
        drawLine(color, Offset(pad, h - pad - len), Offset(pad, h - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(pad, h - pad), Offset(pad + len, h - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(w - pad - len, h - pad), Offset(w - pad, h - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(w - pad, h - pad - len), Offset(w - pad, h - pad), stroke, StrokeCap.Round)
    }
}
