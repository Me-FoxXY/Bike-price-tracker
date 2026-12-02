package com.bikeprice.tracker.ui.noir

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

@Immutable
data class AmbientGlowSpec(val durationMillis: Int = 7000, val primaryAlpha: Float = .16f, val secondaryAlpha: Float = .09f) {
    companion object {
        val Default = AmbientGlowSpec()
        val Hero = AmbientGlowSpec(durationMillis = 5600, primaryAlpha = .15f, secondaryAlpha = .085f)
    }
}

/** A moving light that stays inside the card, uses no blur, and only invalidates drawing. */
@Composable
fun BikeAmbientGlow(modifier: Modifier = Modifier, spec: AmbientGlowSpec = AmbientGlowSpec.Default) {
    val colors = BikeColors.current
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    var visible by remember { mutableStateOf(false) }
    val animated = visible && !LocalReducedMotion.current && lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    val phase = if (animated) {
        val transition = rememberInfiniteTransition(label = "Card light drift")
        transition.animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(spec.durationMillis, easing = LinearEasing), RepeatMode.Reverse), label = "Light position",
        )
    } else rememberUpdatedState(.5f)
    Canvas(modifier.clipToBounds().onGloballyPositioned { visible = !it.boundsInWindow().isEmpty }) {
        val position = phase.value
        val radius = size.width.coerceAtLeast(1f) * .8f
        val first = Offset(size.width * (.15f + .65f * position), size.height * .06f)
        val second = Offset(size.width * (.85f - .5f * position), size.height * .95f)
        drawCircle(
            Brush.radialGradient(listOf(colors.gradientStops.first().copy(alpha = spec.primaryAlpha), Color.Transparent), center = first, radius = radius),
            radius, first,
        )
        drawCircle(
            Brush.radialGradient(listOf(colors.gradientStops.last().copy(alpha = spec.secondaryAlpha), Color.Transparent), center = second, radius = radius * .7f),
            radius * .7f, second,
        )
    }
}

/** One bounded reveal per data period. Read this state in draw/graphicsLayer. */
@Composable
fun rememberBikeReveal(key: Any? = Unit, visible: Boolean = true): State<Float> {
    val reduced = LocalReducedMotion.current
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(key, reduced, visible) {
        if (reduced) progress.snapTo(1f) else {
            progress.snapTo(0f)
            if (visible) progress.animateTo(1f, tween(durationMillis = 850, delayMillis = 100))
        }
    }
    return progress.asState()
}
