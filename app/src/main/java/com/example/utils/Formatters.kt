package com.example.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indonesianLocale = Locale("in", "ID")

fun formatRupiah(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(indonesianLocale)
    return "Rp ${nf.format(amount)}"
}

fun formatNumber(amount: Long): String {
    return NumberFormat.getNumberInstance(indonesianLocale).format(amount)
}

fun formatDateTime(millis: Long): String {
    if (millis <= 0L) return "-"
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesianLocale)
    return sdf.format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0L) return "-"
    val sdf = SimpleDateFormat("dd/MM/yy", indonesianLocale)
    return sdf.format(Date(millis))
}

fun formatDateKey(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date(millis))
}

fun formatDayLabel(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM", indonesianLocale)
    return sdf.format(Date(millis))
}
