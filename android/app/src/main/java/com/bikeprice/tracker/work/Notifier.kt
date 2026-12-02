package com.bikeprice.tracker.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.bikeprice.tracker.MainActivity
import com.bikeprice.tracker.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object Notifier {
    private const val CHANNEL_ID = "price_drops"

    private val inr: NumberFormat = NumberFormat.getInstance(Locale("en", "IN"))
    private fun rupees(v: Int) = "₹" + inr.format(v)

    fun ensureChannel(ctx: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Price drops",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = "Alerts when a tracked bike's on-road price drops" }
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** One notification per bike (id derived from bikeId so drops don't overwrite). */
    fun showDrop(ctx: Context, bikeId: String, name: String, city: String, dropTo: Int, from: Int) {
        val saved = from - dropTo
        val openApp = PendingIntent.getActivity(
            ctx,
            bikeId.hashCode(),
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_price)
            .setContentTitle("$name dropped to ${rupees(dropTo)}")
            .setContentText("Down ${rupees(abs(saved))} (was ${rupees(from)})" + if (city.isNotBlank()) " — $city" else "")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "The $name on-road price" + (if (city.isNotBlank()) " in $city" else "") +
                        " fell to ${rupees(dropTo)}, down ${rupees(abs(saved))} from ${rupees(from)}. " +
                        "Good time to get a written quote from the dealer.",
                ),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()

        try {
            NotificationManagerCompat.from(ctx).notify(bikeId.hashCode(), notif)
        } catch (_: SecurityException) {
            // Permission not granted yet; the next drop after the user allows it will come through.
        }
    }
}
