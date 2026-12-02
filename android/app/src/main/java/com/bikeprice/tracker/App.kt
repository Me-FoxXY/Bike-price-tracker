package com.bikeprice.tracker

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.work.Notifier
import com.bikeprice.tracker.work.PriceCheckWorker
import java.util.concurrent.TimeUnit

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        Notifier.ensureChannel(this)
        schedulePeriodicCheck()
    }

    private fun schedulePeriodicCheck() {
        val request = PeriodicWorkRequestBuilder<PriceCheckWorker>(
            Config.CHECK_INTERVAL_HOURS, TimeUnit.HOURS,
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build(),
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "bike_price_check",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
