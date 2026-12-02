package com.bikeprice.tracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bikeprice.tracker.data.Graph

/**
 * Background drop-checker. For every FAVOURITED bike that is being tracked, it
 * compares the latest on-road price against the last one we alerted on and fires
 * a per-bike notification on a drop.
 */
class PriceCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = Graph.prefs
        val repo = Graph.repository

        val favourites = prefs.favouritesSnapshot()
        if (favourites.isEmpty()) return Result.success()

        val latest = try {
            repo.latest()
        } catch (_: Exception) {
            return Result.retry()
        }

        for (lp in latest) {
            if (lp.bikeId !in favourites) continue
            val onRoad = lp.onRoad ?: continue
            val lastSeen = prefs.lastSeen(lp.bikeId)
            if (lastSeen != null && onRoad < lastSeen) {
                Notifier.showDrop(
                    applicationContext,
                    bikeId = lp.bikeId,
                    name = lp.displayName,
                    city = lp.city,
                    dropTo = onRoad,
                    from = lastSeen,
                )
            }
            prefs.setLastSeen(lp.bikeId, onRoad)
        }
        return Result.success()
    }
}
