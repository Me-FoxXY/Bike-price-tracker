package com.bikeprice.tracker.ui.noir

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun BikeCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    ambient: Boolean = false,
    ambientSpec: AmbientGlowSpec = AmbientGlowSpec.Default,
    padding: androidx.compose.ui.unit.Dp = 16.dp,
    entranceDelayMillis: Int = 0,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = BikeColors.current
    val reducedMotion = LocalReducedMotion.current
    val entrance = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) entrance.snapTo(1f) else entrance.animateTo(1f, tween(550, delayMillis = entranceDelayMillis))
    }
    Card(
        modifier = modifier
            .graphicsLayer { alpha = entrance.value; translationY = (1f - entrance.value) * 28.dp.toPx() }
            .then(if (reducedMotion) Modifier else Modifier.animateContentSize()),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = if (elevated) colors.raised else colors.card),
    ) {
        Box(Modifier.fillMaxWidth()) {
            if (ambient) BikeAmbientGlow(Modifier.matchParentSize(), ambientSpec)
            Box(Modifier.padding(padding)) { content() }
        }
    }
}

@Composable
fun BikeSectionLabel(text: String, modifier: Modifier = Modifier, color: Color = BikeColors.current.secondaryText) {
    Text(text.uppercase(), modifier, style = BikeType.micro, color = color)
}

@Composable
fun BikePill(text: String, selected: Boolean, modifier: Modifier = Modifier, markerColor: Color? = null, onClick: () -> Unit) {
    val colors = BikeColors.current
    val reducedMotion = LocalReducedMotion.current
    val fill by animateColorAsState(if (selected) colors.floating else colors.card, animationSpec = if (reducedMotion) snap() else tween(180), label = "Pill fill")
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .background(fill, RoundedCornerShape(50))
            .border(1.dp, if (selected && markerColor != null) markerColor else if (selected) colors.accent else Color.Transparent, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (markerColor != null) Box(Modifier.size(8.dp).background(markerColor, CircleShape))
            Text(text, style = BikeType.micro, color = if (selected) colors.text else colors.secondaryText)
        }
    }
}

@Composable
fun BikeGradientButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = BikeColors.current
    val reducedMotion = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .975f else 1f, animationSpec = if (reducedMotion) snap() else spring(), label = "Button press")
    val middle = colors.gradientStops[colors.gradientStops.size / 2]
    val labelColor = if (middle.luminance() > .42f) Color(0xFF151119) else Color.White
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else .5f }
            .background(Brush.horizontalGradient(colors.gradientStops), RoundedCornerShape(14.dp))
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = BikeType.body.copy(fontWeight = FontWeight.Bold), color = labelColor)
    }
}

@Composable
fun BikeSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = BikeColors.current
    val reducedMotion = LocalReducedMotion.current
    val fill by animateColorAsState(if (checked) colors.accent else colors.floating, animationSpec = if (reducedMotion) snap() else tween(200), label = "Switch fill")
    val offset by animateFloatAsState(if (checked) 24f else 2f, animationSpec = if (reducedMotion) snap() else spring(), label = "Switch thumb")
    Box(
        modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .semantics { stateDescription = if (checked) "On" else "Off" }
            .clickable(role = Role.Switch) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.width(52.dp).height(30.dp).background(fill, CircleShape)) {
            Box(Modifier.padding(start = offset.dp, top = 4.dp).size(22.dp).background(if (checked) colors.recess else colors.secondaryText, CircleShape))
        }
    }
}

@Composable
fun BikeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colors = BikeColors.current
    val reducedMotion = LocalReducedMotion.current
    var focused by remember { mutableStateOf(false) }
    val outline by animateColorAsState(if (focused) colors.accent else colors.border, animationSpec = if (reducedMotion) snap() else tween(160), label = "Input outline")
    Row(
        modifier
            .background(colors.raised, RoundedCornerShape(14.dp))
            .border(1.dp, outline, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides if (focused) colors.accent else colors.secondaryText) { leadingIcon() }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 24.dp).onFocusChanged { focused = it.isFocused },
            textStyle = BikeType.bodyLarge.copy(color = colors.text),
            cursorBrush = SolidColor(colors.accent),
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = BikeType.bodyLarge, color = colors.mutedText)
                    }
                    inner()
                }
            },
        )
        if (trailingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides colors.secondaryText) { trailingIcon() }
        }
    }
}

@Composable
fun BikeMetric(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        BikeSectionLabel(label)
        Text(value, style = BikeType.amount, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun BikeEmptyState(title: String, detail: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val colors = BikeColors.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = BikeSpacing.margin, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = BikeType.title, color = colors.text)
        Spacer(Modifier.height(8.dp))
        Text(detail, style = BikeType.body, color = colors.secondaryText)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(24.dp))
            BikeGradientButton(action, Modifier.fillMaxWidth(), onClick = onAction)
        }
    }
}
