package com.bikeprice.tracker.data

import android.content.Context
import okhttp3.Cache
import java.io.File

/** Minimal manual DI, initialised once from Application.onCreate. */
object Graph {
    lateinit var repository: Repository
        private set
    lateinit var prefs: PrefsStore
        private set

    fun init(context: Context) {
        if (::repository.isInitialized) return
        val cache = Cache(File(context.cacheDir, "http_cache"), 10L * 1024 * 1024) // 10 MB
        val api = BikeApi(cache)
        prefs = PrefsStore(context.applicationContext)
        repository = Repository(api, prefs, context.applicationContext)
    }
}
