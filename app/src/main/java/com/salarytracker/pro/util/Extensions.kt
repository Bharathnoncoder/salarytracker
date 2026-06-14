package com.salarytracker.pro.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

fun Double.toCurrencyString(symbol: String = "₹"): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = 2
    formatter.minimumFractionDigits = 0
    return "$symbol${formatter.format(this)}"
}

fun Long.toDateString(pattern: String = "dd MMM yyyy"): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(this))

fun Long.toMonthYearString(): String =
    SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(this))

fun Calendar.toMonthString(): String = String.format("%02d", get(Calendar.MONTH) + 1)
fun Calendar.toYearString(): String = get(Calendar.YEAR).toString()

fun Double.formatPercent(): String = "${"%.1f".format(this)}%"
