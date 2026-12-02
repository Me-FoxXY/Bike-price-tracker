package com.bikeprice.tracker.ui.noir

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class BikeMetricItem(val label: String, val value: String, val color: Color)

/** Equal columns when values fit, otherwise one row per metric. Measured at the current font
 *  scale; prices are never abbreviated or ellipsized. */
@Composable
fun BikeMetricSummary(metrics: List<BikeMetricItem>, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gapPx = with(density) { 12.dp.roundToPx() }
        val columnWidth = (constraints.maxWidth - gapPx * (metrics.size - 1)) / metrics.size.coerceAtLeast(1)
        val fitsColumns = metrics.all {
            measurer.measure(AnnotatedString(it.value), BikeType.amount, softWrap = false).size.width <= columnWidth &&
                measurer.measure(AnnotatedString(it.label), BikeType.micro, softWrap = false).size.width <= columnWidth
        }
        if (fitsColumns) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            metrics.forEachIndexed { index, metric ->
                val last = index == metrics.lastIndex
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = if (last) Alignment.End else Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BikeSectionLabel(metric.label)
                    Text(metric.value, style = BikeType.amount, color = metric.color, maxLines = 1, softWrap = false)
                }
            }
        } else Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            metrics.forEach { BikeMetricLine(it.label, it.value, it.color) }
        }
    }
}

/** Label and amount share a line only when both fit at the user's text size. */
@Composable
fun BikeMetricLine(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val fits = measurer.measure(AnnotatedString(label), BikeType.body, softWrap = false).size.width +
            measurer.measure(AnnotatedString(value), BikeType.amount, softWrap = false).size.width +
            with(density) { 12.dp.roundToPx() } <= constraints.maxWidth
        if (fits) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = BikeType.body, color = BikeColors.current.secondaryText)
            Text(value, style = BikeType.amount, color = valueColor, maxLines = 1, softWrap = false)
        } else Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = BikeType.body, color = BikeColors.current.secondaryText)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.End) {
                Text(value, style = BikeType.amount, color = valueColor, maxLines = 1, softWrap = false, textAlign = TextAlign.End)
            }
        }
    }
}
