package com.bikeprice.tracker.ui.noir

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bikeprice.tracker.R
import com.bikeprice.tracker.data.ThemeSettings

// A faithful port of the Noir Ledger design system, rebranded for Bike Price Tracker.
// Dark-first, layered surfaces, a customizable accent that drives the gradient, and a
// true-black (AMOLED) option. All visual tokens live here so screens never hard-code colour.

@Immutable
data class BikePalette(
    val canvas: Color = Color(0xFF131313),
    val recess: Color = Color(0xFF0E0E0E),
    val card: Color = Color(0xFF1C1B1B),
    val raised: Color = Color(0xFF201F1F),
    val floating: Color = Color(0xFF2A2A2A),
    val border: Color = Color(0x1AFFFFFF),
    val text: Color = Color(0xFFF5F5F5),
    val secondaryText: Color = Color(0xFFA1A1AA),
    val mutedText: Color = Color(0xFF71717A),
    val accent: Color = Color(0xFFA078FF),
    val accentEnd: Color = Color(0xFF4CD7F6),
    val gradientStops: List<Color> = listOf(Color(0xFFA078FF), Color(0xFF4CD7F6)),
    val up: Color = Color(0xFFFFB4AB),      // price rose (bad for buyers)
    val down: Color = Color(0xFF4EDEA3),    // price dropped (good for buyers)
    val warning: Color = Color(0xFFF59E0B),
    val danger: Color = Color(0xFFEF4444),
)

/** Build the live palette from the user's theme settings. Accent drives the gradient start;
 *  AMOLED pushes the two deepest surfaces to pure black. */
fun bikePalette(settings: ThemeSettings): BikePalette {
    val accent = Color(settings.seedColor)
    val accentEnd = Color(0xFF4CD7F6)
    val pureBlack = Color(0xFF000000)
    return BikePalette(
        canvas = if (settings.amoled) pureBlack else Color(0xFF131313),
        recess = if (settings.amoled) pureBlack else Color(0xFF0E0E0E),
        accent = accent,
        accentEnd = accentEnd,
        gradientStops = listOf(accent, accentEnd),
    )
}

val LocalBikePalette = staticCompositionLocalOf { BikePalette() }
val LocalReducedMotion = staticCompositionLocalOf { false }

object BikeColors {
    val current: BikePalette @Composable get() = LocalBikePalette.current
}

/** Accent colours the picker offers (seed values). First is Noir's violet. */
val AccentSwatches: List<Int> = listOf(
    0xFFA078FF.toInt(), // violet (Noir)
    0xFF4CD7F6.toInt(), // cyan
    0xFF4EDEA3.toInt(), // mint
    0xFF2563EB.toInt(), // blue
    0xFFF472B6.toInt(), // pink
    0xFFEA580C.toInt(), // orange
    0xFFF59E0B.toInt(), // amber
    0xFFEF4444.toInt(), // red
)

private val jakarta = FontFamily(Font(R.font.plus_jakarta_sans))
private val mono = FontFamily(Font(R.font.jetbrains_mono))

object BikeType {
    val balance = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp)
    val headline = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp)
    val title = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp)
    val body = TextStyle(fontFamily = jakarta, fontSize = 14.sp, lineHeight = 20.sp)
    val bodyLarge = TextStyle(fontFamily = jakarta, fontSize = 16.sp, lineHeight = 24.sp)
    val amount = TextStyle(fontFamily = mono, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum")
    val amountLarge = TextStyle(fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp, fontFeatureSettings = "tnum")
    val micro = TextStyle(fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.sp)
}

object BikeSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val margin = 20.dp
    val xl = 24.dp
    val section = 32.dp
}

@Composable
fun BikeTheme(
    settings: ThemeSettings,
    systemDark: Boolean, // Noir is dark-first; retained for the MainActivity signature
    content: @Composable () -> Unit,
) {
    val palette = bikePalette(settings)
    val scheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = lerp(palette.accent, Color(0xFF000000), 0.72f),
        secondary = palette.accentEnd,
        tertiary = palette.down,
        error = palette.danger,
        background = palette.canvas,
        onBackground = palette.text,
        surface = palette.card,
        onSurface = palette.text,
        surfaceVariant = palette.raised,
        onSurfaceVariant = palette.secondaryText,
        outline = palette.border,
    )
    CompositionLocalProvider(
        LocalBikePalette provides palette,
        LocalReducedMotion provides settings.reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography(
                headlineLarge = BikeType.headline,
                titleLarge = BikeType.title,
                bodyLarge = BikeType.bodyLarge,
                bodyMedium = BikeType.body,
                labelSmall = BikeType.micro,
            ),
            content = content,
        )
    }
}
