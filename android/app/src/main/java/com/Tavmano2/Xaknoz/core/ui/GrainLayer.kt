package com.Tavmano2.Xaknoz.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private val GRAIN_PALETTE = listOf(
    Color(0xFF00F5FF),
    Color(0xFFFF006E),
    Color(0xFFFFC14D),
    Color(0xFF7CFF6B),
    Color(0xFFF2F4FF),
    Color(0xFF6B7398)
)

private data class GrainDot(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val color: Color
)

@Composable
fun GrainLayer(
    modifier: Modifier = Modifier,
    count: Int = 1400,
    seed: Int = 1337,
    bright: Boolean = false
) {
    val dots = remember(count, seed, bright) {
        val random = Random(seed)
        List(count) {
            val strong = random.nextFloat() < if (bright) 0.45f else 0.28f
            GrainDot(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = if (strong) 1.0f + random.nextFloat() * 2.4f else 0.6f + random.nextFloat() * 1.3f,
                alpha = if (strong) 0.30f + random.nextFloat() * 0.55f else 0.08f + random.nextFloat() * 0.22f,
                color = GRAIN_PALETTE[random.nextInt(GRAIN_PALETTE.size)]
            )
        }
    }
    Canvas(modifier = modifier) {
        dots.forEach { dot ->
            drawCircle(
                color = dot.color,
                radius = dot.radius,
                center = Offset(dot.x * size.width, dot.y * size.height),
                alpha = dot.alpha
            )
        }
    }
}
