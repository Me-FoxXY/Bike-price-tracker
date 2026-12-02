package com.bikeprice.tracker.ui.noir

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect

/** One line on the chart: a label, a colour, and (date -> on-road) points. */
data class ChartSeries(
    val label: String,
    val color: Color,
    val points: List<Pair<String, Int>>,
)

/**
 * Date-aware line chart on a shared, sorted date axis, so two bikes line up by day.
 * The line sweeps in via [rememberBikeReveal]; a faint baseline grid sits underneath.
 */
@Composable
fun BikePriceChart(
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    revealKey: Any? = Unit,
    fill: Boolean = false,
) {
    val colors = BikeColors.current
    val allPoints = series.flatMap { it.points }
    if (allPoints.size < 2) {
        Text("Need at least 2 days of data to draw the graph.", style = BikeType.body, color = colors.secondaryText)
        return
    }
    val reveal by rememberBikeReveal(key = revealKey)

    val dates = allPoints.map { it.first }.distinct().sorted()
    val xIndex = dates.withIndex().associate { (i, d) -> d to i }
    val lastX = (dates.size - 1).coerceAtLeast(1)
    val values = allPoints.map { it.second }
    val minV = values.min()
    val maxV = values.max()
    val range = (maxV - minV).coerceAtLeast(1)

    Canvas(modifier) {
        val padX = 12f
        val padY = 16f
        val cw = size.width - padX * 2
        val ch = size.height - padY * 2

        fun px(date: String) = padX + cw * (xIndex[date] ?: 0) / lastX
        fun py(v: Int) = padY + ch * (1f - (v - minV).toFloat() / range)

        // Faint grid: baseline + 2 interior lines.
        for (g in 0..2) {
            val y = padY + ch * g / 2f
            drawLine(colors.border, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1f)
        }

        clipRect(left = 0f, top = 0f, right = padX + cw * reveal, bottom = size.height) {
            series.forEach { s ->
                val pts = s.points.sortedBy { it.first }
                if (pts.isEmpty()) return@forEach
                val baseY = padY + ch
                if (fill) {
                    val area = Path()
                    pts.forEachIndexed { i, (date, v) ->
                        val x = px(date); val y = py(v)
                        if (i == 0) { area.moveTo(x, baseY); area.lineTo(x, y) } else area.lineTo(x, y)
                    }
                    area.lineTo(px(pts.last().first), baseY)
                    area.close()
                    drawPath(
                        area,
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(s.color.copy(alpha = 0.30f), s.color.copy(alpha = 0f)),
                            startY = padY, endY = baseY,
                        ),
                    )
                }
                val path = Path()
                pts.forEachIndexed { i, (date, v) ->
                    val x = px(date); val y = py(v)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, s.color, style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                pts.forEach { (date, v) -> drawCircle(s.color, radius = 5f, center = Offset(px(date), py(v))) }
            }
        }
    }
}
