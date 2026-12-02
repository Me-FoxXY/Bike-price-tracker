package com.bikeprice.tracker.ui.noir

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bikeprice.tracker.R

/** Shared brand mark: the launcher identity surrounded by slow orbital light. */
@Composable
fun BikeSeal(modifier: Modifier = Modifier, active: Boolean = false) {
    val colors = BikeColors.current
    val reduced = LocalReducedMotion.current
    val rotation = if (reduced) 25f else {
        val motion = rememberInfiniteTransition(label = "Seal orbit")
        val angle by motion.animateFloat(0f, 360f, infiniteRepeatable(tween(if (active) 2400 else 22000, easing = LinearEasing)), label = "Orbital light")
        angle
    }
    val tint = colors.accent
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2
            drawCircle(Brush.radialGradient(listOf(tint.copy(alpha = .18f), Color.Transparent), radius = radius), radius)
            val inset = size.minDimension * .13f
            val ring = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(tint.copy(alpha = .18f), 0f, 360f, false, Offset(inset, inset), ring, style = Stroke(1.dp.toPx()))
            drawArc(tint, rotation, 64f, false, Offset(inset, inset), ring, style = Stroke(2.dp.toPx()))
            drawArc(colors.accentEnd, -rotation + 180f, 48f, false, Offset(inset + 7.dp.toPx(), inset + 7.dp.toPx()), Size(ring.width - 14.dp.toPx(), ring.height - 14.dp.toPx()), style = Stroke(1.dp.toPx()))
        }
        Image(painterResource(R.drawable.ic_launcher_foreground), "Bike Price Tracker logo", Modifier.fillMaxSize(.92f))
    }
}
