package com.Tavmano2.Xaknoz.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.Tavmano2.Xaknoz.domain.model.DropStep
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

fun pegStagger(row: Int): Float = if (row % 2 == 0) -0.11f else 0.11f

@Composable
fun BoardCanvas(
    steps: List<DropStep>,
    cell: Dp,
    accent: Color,
    endAccent: Color,
    trailSteps: List<DropStep>,
    trailColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val unit = cell.toPx()
        if (steps.size > 1) {
            val points = steps.map { centerOf(it, unit) }
            for (index in 0 until points.size - 1) {
                val from = points[index]
                val to = points[index + 1]
                val last = index == points.size - 2
                val color = if (last) endAccent else accent
                val dx = to.x - from.x
                val dy = to.y - from.y
                val length = sqrt(dx * dx + dy * dy)
                val gap = unit * 0.22f
                val count = max(2, (length / gap).roundToInt())
                for (dot in 0..count) {
                    val t = dot.toFloat() / count
                    drawCircle(
                        color = color,
                        radius = unit * 0.045f,
                        center = Offset(from.x + dx * t, from.y + dy * t),
                        alpha = if (last) 0.85f else 0.55f
                    )
                }
            }
        }
        if (trailSteps.isNotEmpty()) {
            val total = trailSteps.size
            trailSteps.forEachIndexed { index, step ->
                val strength = (index + 1).toFloat() / total
                drawCircle(
                    color = trailColor,
                    radius = unit * 0.14f * strength,
                    center = centerOf(step, unit),
                    alpha = 0.18f + 0.45f * strength
                )
            }
        }
    }
}

private fun centerOf(step: DropStep, unit: Float): Offset {
    val row = if (step.row < 0) 0 else step.row
    val yFactor = if (step.row < 0) 0.04f else 0.5f
    return Offset(
        x = (step.lane + 0.5f + pegStagger(row)) * unit,
        y = (row + yFactor) * unit
    )
}
