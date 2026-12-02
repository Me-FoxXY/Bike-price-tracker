package com.bikeprice.tracker

object Config {
    /** Base URL of the deployed Cloudflare Worker (set in build.gradle.kts). */
    val API_BASE: String = BuildConfig.API_BASE.trimEnd('/')

    /** Background drop-check cadence. Android requires at least 15 minutes. */
    const val CHECK_INTERVAL_HOURS = 6L

    /** Default city used when tracking a new bike. */
    const val DEFAULT_CITY = "Thiruvananthapuram"
}
