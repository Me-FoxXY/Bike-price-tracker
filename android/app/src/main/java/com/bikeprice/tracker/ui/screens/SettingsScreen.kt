package com.bikeprice.tracker.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.ThemeSettings
import com.bikeprice.tracker.ui.noir.AccentSwatches
import com.bikeprice.tracker.ui.noir.BikeCard
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeSectionLabel
import com.bikeprice.tracker.ui.noir.BikeSwitch
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.noir.IDENTITIES
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val repo = Graph.repository
    val theme by repo.theme.collectAsState(initial = ThemeSettings())
    val scope = rememberCoroutineScope()
    val colors = BikeColors.current
    fun update(block: (ThemeSettings) -> ThemeSettings) = scope.launch { repo.setTheme(block(theme)) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(4.dp))

        // Visual style (identity) picker
        BikeCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Style", style = BikeType.title, color = colors.text)
                BikeSectionLabel("THE WHOLE APP'S LOOK & FEEL")
                IDENTITIES.forEach { spec ->
                    val selected = theme.identity == spec.id && !theme.customAccent
                    val ring by animateColorAsState(if (selected) spec.accent else colors.border, label = "Identity ring")
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.recess)
                            .border(if (selected) 2.dp else 1.dp, ring, RoundedCornerShape(16.dp))
                            .clickable { update { it.copy(identity = spec.id, customAccent = false) } }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(spec.accent, spec.accentEnd))))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(spec.label, style = BikeType.bodyLarge, color = colors.text)
                            Text(spec.tagline, style = BikeType.body, color = colors.secondaryText)
                        }
                        if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(spec.accent))
                    }
                }
            }
        }

        // Optional custom accent
        BikeCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Custom accent", style = BikeType.title, color = colors.text)
                BikeSectionLabel("OVERRIDE THE STYLE'S ACCENT COLOUR")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    AccentSwatches.forEach { swatch ->
                        val selected = theme.customAccent && theme.seedColor == swatch
                        Box(
                            Modifier.size(32.dp).clip(CircleShape)
                                .let { if (selected) it.border(3.dp, colors.text, CircleShape) else it }
                                .clickable { update { it.copy(seedColor = swatch, customAccent = true) } },
                        ) {
                            Canvas(Modifier.fillMaxSize()) { drawCircle(Color(swatch)) }
                        }
                    }
                }
            }
        }

        // Display
        BikeCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Display", style = BikeType.title, color = colors.text)
                SettingRow("True-black (AMOLED)", "Pure black surfaces — saves battery on OLED screens", theme.amoled) { on -> update { it.copy(amoled = on) } }
                SettingRow("Reduced motion", "Turn off ambient glow, reveals and press animations", theme.reducedMotion) { on -> update { it.copy(reducedMotion = on) } }
            }
        }

        // About
        BikeCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("About", style = BikeType.title, color = colors.text)
                Text(
                    "Bike Price Tracker shows indicative prices sourced from public listings (BikeWale & BikeDekho). " +
                        "Always confirm the final on-road quote with your dealer before booking. No account, no tracking — " +
                        "your saved bikes stay on this device.",
                    style = BikeType.body, color = colors.secondaryText,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = BikeColors.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = BikeType.bodyLarge, color = colors.text)
            Text(subtitle, style = BikeType.body, color = colors.secondaryText)
        }
        BikeSwitch(checked = checked, onCheckedChange = onChange)
    }
}
