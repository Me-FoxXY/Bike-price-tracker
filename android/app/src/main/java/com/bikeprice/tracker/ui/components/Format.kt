package com.bikeprice.tracker.ui.components

import java.text.NumberFormat
import java.util.Locale

private val INR: NumberFormat = NumberFormat.getInstance(Locale("en", "IN"))

fun rupee(v: Int?): String = if (v == null) "—" else "₹" + INR.format(v)

/** Compact rupee for tight spaces: ₹1.86L, ₹1.2Cr. */
fun rupeeCompact(v: Int?): String {
    if (v == null) return "—"
    return when {
        v >= 10_000_000 -> "₹%.2fCr".format(v / 1_00_00_000.0)
        v >= 100_000 -> "₹%.2fL".format(v / 100_000.0)
        else -> "₹" + INR.format(v)
    }
}
