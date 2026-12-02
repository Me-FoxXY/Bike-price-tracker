package com.bikeprice.tracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.sp

/** One line on the chart: a label, a colour, and (date -> on-road) points. */
data class ChartSeries(
    val label: String,
    val color: Color,
    val points: List<Pair<String, Int>>,
)

/**
 * Date-aware line chart. Multiple series are aligned on a shared, sorted date
 * axis, so comparing two bikes lines up by day rather than by index.
 */
@Composable
fun PriceChart(
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
) {
    val allPoints = series.flatMap { it.points }
    if (allPoints.size < 2) {
        Text(
            "Need at least 2 days of data to draw the graph.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
        )
        return
    }

    val dates = allPoints.map { it.first }.distinct().sorted()
    val xIndex = dates.withIndex().associate { (i, d) -> d to i }
    val lastX = (dates.size - 1).coerceAtLeast(1)

    val values = allPoints.map { it.second }
    val minV = values.min()
    val maxV = values.max()
    val range = (maxV - minV).coerceAtLeast(1)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier) {
        val padX = 10f
        val padY = 14f
        val cw = size.width - padX * 2
        val ch = size.height - padY * 2

        fun px(date: String) = padX + cw * (xIndex[date] ?: 0) / lastX
        fun py(v: Int) = padY + ch * (1f - (v - minV).toFloat() / range)

        // baseline
        drawLine(gridColor, Offset(padX, padY + ch), Offset(size.width - padX, padY + ch), strokeWidth = 1.5f)

        series.forEach { s ->
            val pts = s.points.sortedBy { it.first }
            if (pts.isEmpty()) return@forEach
            val path = Path()
            pts.forEachIndexed { i, (date, v) ->
                val x = px(date); val y = py(v)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, s.color, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            pts.forEach { (date, v) -> drawCircle(s.color, radius = 4f, center = Offset(px(date), py(v))) }
        }
    }
}
