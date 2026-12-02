package com.bikeprice.tracker.ui.screens

import android.os.Build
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.ThemeMode
import com.bikeprice.tracker.data.ThemeSettings
import com.bikeprice.tracker.ui.theme.AccentSwatches
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val repo = Graph.repository
    val theme by repo.theme.collectAsState(initial = ThemeSettings())
    val scope = rememberCoroutineScope()
    fun update(block: (ThemeSettings) -> ThemeSettings) = scope.launch { repo.setTheme(block(theme)) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Appearance", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Mode
                Text("Theme", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = theme.mode == mode,
                            onClick = { update { it.copy(mode = mode) } },
                            label = { Text(mode.name.lowercase().replaceFirstChar { c -> c.uppercase() }) },
                        )
                    }
                }

                SettingSwitch(
                    title = "True-black dark",
                    subtitle = "Pure black surfaces — saves battery on OLED",
                    checked = theme.amoled,
                    onChange = { on -> update { it.copy(amoled = on) } },
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    SettingSwitch(
                        title = "Material You",
                        subtitle = "Use colours from your wallpaper",
                        checked = theme.dynamic,
                        onChange = { on -> update { it.copy(dynamic = on) } },
                    )
                }
            }
        }

        // Accent colour
        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Accent colour", fontWeight = FontWeight.SemiBold)
                if (theme.dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Text(
                        "Turn off Material You to pick a custom accent.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccentSwatches.forEach { swatch ->
                        val selected = !theme.dynamic && theme.seedColor == swatch
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .let {
                                    if (selected) it.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else it
                                }
                                .clickable { update { it.copy(seedColor = swatch, dynamic = false) } },
                        ) {
                            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) { drawCircle(Color(swatch)) }
                        }
                    }
                }
            }
        }

        Text("About", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Bike Price Tracker", fontWeight = FontWeight.SemiBold)
                Text(
                    "Prices are indicative, sourced from public listings (BikeWale & BikeDekho). " +
                        "Always confirm the final on-road quote with your dealer before booking.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
