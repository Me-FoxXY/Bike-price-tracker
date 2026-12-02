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
import com.bikeprice.tracker.data.AppIdentity
import com.bikeprice.tracker.data.ThemeSettings

// Bike Price Tracker's own design system. Three distinct visual identities —
// Velocity (motorsport), Showroom (premium) and Electric (tech) — each a full
// palette + gradient + hero motif. The user picks one in Settings; Velocity is
// the default. Dark-first, with a true-black (AMOLED) option and an optional
// custom accent that overrides the identity's accent.

/** The animated texture drawn behind the hero price card, per identity. */
enum class HeroMotif { SPEED_LINES, NONE, GRID }

@Immutable
data class BikePalette(
    val canvas: Color,
    val recess: Color,
    val card: Color,
    val raised: Color,
    val floating: Color,
    val border: Color = Color(0x1AFFFFFF),
    val text: Color = Color(0xFFF5F5F5),
    val secondaryText: Color = Color(0xFFA1A1AA),
    val mutedText: Color = Color(0xFF71717A),
    val accent: Color,
    val accentEnd: Color,
    val gradientStops: List<Color>,
    val up: Color = Color(0xFFFF6B5E),     // price rose (bad for buyers)
    val down: Color = Color(0xFF4EDEA3),   // price dropped (good for buyers)
    val warning: Color = Color(0xFFF59E0B),
    val danger: Color = Color(0xFFEF4444),
    val motif: HeroMotif = HeroMotif.NONE,
)

/** Static description of an identity, for the picker and the palette builder. */
@Immutable
data class IdentitySpec(
    val id: AppIdentity,
    val label: String,
    val tagline: String,
    val accent: Color,
    val accentEnd: Color,
    val canvas: Color,
    val recess: Color,
    val card: Color,
    val raised: Color,
    val floating: Color,
    val motif: HeroMotif,
)

val IDENTITIES: List<IdentitySpec> = listOf(
    IdentitySpec(
        AppIdentity.VELOCITY, "Velocity", "Motorsport energy",
        accent = Color(0xFFFF4D3D), accentEnd = Color(0xFFFFB020),
        canvas = Color(0xFF141210), recess = Color(0xFF0D0B0A), card = Color(0xFF1E1A18),
        raised = Color(0xFF241F1C), floating = Color(0xFF2E2825), motif = HeroMotif.SPEED_LINES,
    ),
    IdentitySpec(
        AppIdentity.SHOWROOM, "Showroom", "Premium & calm",
        accent = Color(0xFFD9B45B), accentEnd = Color(0xFFEDE7D6),
        canvas = Color(0xFF121212), recess = Color(0xFF0C0C0C), card = Color(0xFF1C1C1C),
        raised = Color(0xFF212121), floating = Color(0xFF2A2A2A), motif = HeroMotif.NONE,
    ),
    IdentitySpec(
        AppIdentity.ELECTRIC, "Electric", "Modern & sharp",
        accent = Color(0xFF22D3EE), accentEnd = Color(0xFFA3E635),
        canvas = Color(0xFF0D1114), recess = Color(0xFF080B0D), card = Color(0xFF141A1D),
        raised = Color(0xFF191F23), floating = Color(0xFF232B2F), motif = HeroMotif.GRID,
    ),
)

fun identitySpec(id: AppIdentity): IdentitySpec = IDENTITIES.first { it.id == id }

/** Build the live palette from the chosen identity, optional custom accent, and AMOLED. */
fun bikePalette(settings: ThemeSettings): BikePalette {
    val spec = identitySpec(settings.identity)
    val accent = if (settings.customAccent) Color(settings.seedColor) else spec.accent
    val pureBlack = Color(0xFF000000)
    return BikePalette(
        canvas = if (settings.amoled) pureBlack else spec.canvas,
        recess = if (settings.amoled) pureBlack else spec.recess,
        card = spec.card,
        raised = spec.raised,
        floating = spec.floating,
        accent = accent,
        accentEnd = spec.accentEnd,
        gradientStops = listOf(accent, spec.accentEnd),
        motif = spec.motif,
    )
}

val LocalBikePalette = staticCompositionLocalOf {
    bikePalette(ThemeSettings())
}
val LocalReducedMotion = staticCompositionLocalOf { false }

object BikeColors {
    val current: BikePalette @Composable get() = LocalBikePalette.current
}

/** Optional custom-accent swatches (override an identity's accent). */
val AccentSwatches: List<Int> = listOf(
    0xFFFF4D3D.toInt(), 0xFFF472B6.toInt(), 0xFFA078FF.toInt(), 0xFF22D3EE.toInt(),
    0xFF4EDEA3.toInt(), 0xFFA3E635.toInt(), 0xFFF59E0B.toInt(), 0xFFD9B45B.toInt(),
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
    systemDark: Boolean, // dark-first; retained for the MainActivity signature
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
