package com.bikeprice.tracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun CenterBox(height: Int = 240, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().height(height.dp), contentAlignment = Alignment.Center) { content() }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    CenterBox {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Something went wrong", fontWeight = FontWeight.Bold)
            Text(
                message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            )
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}

/** A thumbnail: the bike's image, or a tinted placeholder icon. */
@Composable
fun BikeThumb(imageUrl: String?, size: Int = 56) {
    val shape = RoundedCornerShape(12.dp)
    if (imageUrl.isNullOrBlank()) {
        Box(
            Modifier
                .size(size.dp)
                .clip(shape)
                .padding(2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.TwoWheeler,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.dp).clip(shape),
        )
    }
}

@Composable
fun BikeListItem(
    title: String,
    subtitle: String,
    price: Int?,
    priceLabel: String,
    imageUrl: String?,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BikeThumb(imageUrl)
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            if (trailing != null) {
                trailing()
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    Text(priceLabel, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(rupeeCompact(price), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
