package com.bikeprice.tracker.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import com.bikeprice.tracker.data.ThemeMode
import com.bikeprice.tracker.data.ThemeSettings

private val Black = Color(0xFF000000)
private val White = Color(0xFFFFFFFF)

/** Accent colours the picker offers (seed values). */
val AccentSwatches: List<Int> = listOf(
    0xFF2563EB.toInt(), // blue
    0xFF0B6E4F.toInt(), // green
    0xFF7C3AED.toInt(), // violet
    0xFFDB2777.toInt(), // pink
    0xFFEA580C.toInt(), // orange
    0xFF0891B2.toInt(), // cyan
    0xFFCA8A04.toInt(), // amber
    0xFFDC2626.toInt(), // red
)

/** A cohesive colour scheme derived from a single seed colour (all API levels). */
private fun seedScheme(seed: Int, dark: Boolean): ColorScheme {
    val s = Color(seed)
    return if (dark) {
        darkColorScheme(
            primary = lerp(s, White, 0.35f),
            onPrimary = lerp(s, Black, 0.65f),
            primaryContainer = lerp(s, Black, 0.55f),
            onPrimaryContainer = lerp(s, White, 0.75f),
            secondary = lerp(s, White, 0.25f),
            onSecondary = lerp(s, Black, 0.7f),
            secondaryContainer = lerp(s, Black, 0.6f),
            onSecondaryContainer = lerp(s, White, 0.7f),
            tertiary = lerp(s, White, 0.4f),
        )
    } else {
        lightColorScheme(
            primary = lerp(s, Black, 0.08f),
            onPrimary = White,
            primaryContainer = lerp(s, White, 0.78f),
            onPrimaryContainer = lerp(s, Black, 0.6f),
            secondary = lerp(s, Black, 0.2f),
            onSecondary = White,
            secondaryContainer = lerp(s, White, 0.82f),
            onSecondaryContainer = lerp(s, Black, 0.6f),
            tertiary = lerp(s, Black, 0.3f),
        )
    }
}

/** True-black override for OLED screens: push dark surfaces to pure black. */
private fun ColorScheme.amoled(): ColorScheme = copy(
    background = Black,
    surface = Black,
    surfaceContainerLowest = Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF101010),
    surfaceContainerHigh = Color(0xFF161616),
    surfaceContainerHighest = Color(0xFF1C1C1C),
)

@Composable
fun BikeTheme(
    settings: ThemeSettings,
    systemDark: Boolean,
    content: @Composable () -> Unit,
) {
    val dark = when (settings.mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val context = LocalContext.current

    var scheme = when {
        settings.dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> seedScheme(settings.seedColor, dark)
    }
    if (dark && settings.amoled) scheme = scheme.amoled()

    MaterialTheme(
        colorScheme = scheme,
        typography = BikeTypography,
        content = content,
    )
}
