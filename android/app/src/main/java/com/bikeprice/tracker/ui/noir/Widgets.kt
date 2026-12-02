package com.bikeprice.tracker.ui.noir

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private val INR: NumberFormat = NumberFormat.getInstance(Locale("en", "IN"))

fun rupee(v: Int?): String = if (v == null) "—" else "₹" + INR.format(v)

/** Compact rupee for tight spaces: ₹1.86L, ₹1.2Cr. */
fun rupeeCompact(v: Int?): String {
    if (v == null) return "—"
    return when {
        v >= 10_000_000 -> "₹%.2fCr".format(v / 1_00_00_000.0)
        v >= 100_000 -> "₹%.2fL".format(v / 100_000.0)
        else -> "₹" + INR.format(v)
    }
}

@Composable
fun CenterColumn(height: Int = 240, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().height(height.dp), contentAlignment = Alignment.Center) { content() }
}

/** Small pill showing a price change: ▼ a drop (good for buyers), ▲ a rise. */
@Composable
fun BikeChangeChip(delta: Int?, modifier: Modifier = Modifier) {
    val colors = BikeColors.current
    if (delta == null || delta == 0) {
        Text(
            if (delta == 0) "No change" else "New",
            color = colors.mutedText,
            style = BikeType.micro,
            modifier = modifier,
        )
        return
    }
    val down = delta < 0
    val c = if (down) colors.down else colors.up
    Text(
        text = (if (down) "▼ " else "▲ ") + rupeeCompact(abs(delta)),
        color = c,
        style = BikeType.micro,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(c.copy(alpha = .14f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

/** A thumbnail: the bike's image, or a tinted placeholder on a recessed tile. */
@Composable
fun BikeThumb(imageUrl: String?, size: Int = 56) {
    val colors = BikeColors.current
    val shape = RoundedCornerShape(14.dp)
    if (imageUrl.isNullOrBlank()) {
        Box(
            Modifier.size(size.dp).clip(shape).background(colors.recess),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.TwoWheeler, contentDescription = null, tint = colors.accent, modifier = Modifier.size((size * 0.46f).dp))
        }
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.dp).clip(shape).background(colors.recess),
        )
    }
}

/** A shimmering placeholder block for skeleton loading states. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier, shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(12.dp)) {
    val colors = BikeColors.current
    val reduced = LocalReducedMotion.current
    val x = if (reduced) 0f else {
        val t = rememberInfiniteTransition(label = "Shimmer")
        val v by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Restart), label = "Shimmer sweep")
        v
    }
    val brush = Brush.linearGradient(
        colors = listOf(colors.raised, colors.floating, colors.raised),
        start = Offset(x * 600f - 300f, 0f),
        end = Offset(x * 600f, 0f),
    )
    Box(modifier.clip(shape).background(brush))
}

/** Loading skeleton for the Browse list. */
@Composable
fun BikeCardSkeleton() {
    BikeCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ShimmerBox(Modifier.size(56.dp), RoundedCornerShape(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(Modifier.fillMaxWidth(0.6f).height(16.dp))
                ShimmerBox(Modifier.fillMaxWidth(0.35f).height(12.dp))
            }
            ShimmerBox(Modifier.size(width = 64.dp, height = 18.dp))
        }
    }
}

/** Error state styled like the Noir empty state, with a retry action. */
@Composable
fun BikeErrorState(message: String, onRetry: () -> Unit) {
    BikeEmptyState("Something went wrong", message, "Retry", onRetry)
}
