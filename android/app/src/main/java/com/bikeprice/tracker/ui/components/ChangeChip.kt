package com.bikeprice.tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

val DropGreen = Color(0xFF0B6E4F)
val RiseRed = Color(0xFFB3261E)

/** Small pill showing a price change: ▼ green for a drop, ▲ red for a rise. */
@Composable
fun ChangeChip(delta: Int?, modifier: Modifier = Modifier) {
    if (delta == null || delta == 0) {
        Text(
            if (delta == 0) "No change" else "New",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            modifier = modifier,
        )
        return
    }
    val down = delta < 0
    val c = if (down) DropGreen else RiseRed
    Text(
        text = (if (down) "▼ " else "▲ ") + rupeeCompact(abs(delta)),
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(c)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
