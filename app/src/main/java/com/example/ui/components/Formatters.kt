package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val usSymbols = DecimalFormatSymbols(Locale.US)
private val intFormatter = DecimalFormat("#,###", usSymbols)
private val decFormatter = DecimalFormat("#,##0.##", usSymbols)

fun formatNumber(amount: Long, hide: Boolean = false): String {
    if (hide) return "••••••"
    return intFormatter.format(amount)
}

fun formatSignedNumber(amount: Long, hide: Boolean = false): String {
    if (hide) return "••••••"
    val prefix = if (amount > 0) "+" else ""
    return prefix + intFormatter.format(amount)
}

fun formatDecimal(amount: Double, hide: Boolean = false): String {
    if (hide) return "••••"
    return decFormatter.format(amount)
}

fun formatCompact(amount: Long, hide: Boolean = false): String {
    if (hide) return "•••"
    val absVal = abs(amount).toDouble()
    val sign = if (amount < 0) "-" else ""
    return when {
        absVal >= 1_000_000_000.0 -> String.format(Locale.US, "%s%.2fB", sign, absVal / 1_000_000_000.0)
        absVal >= 1_000_000.0 -> {
            val m = absVal / 1_000_000.0
            if (m >= 100) String.format(Locale.US, "%s%.0fM", sign, m)
            else String.format(Locale.US, "%s%.1fM", sign, m)
        }
        absVal >= 1_000.0 -> String.format(Locale.US, "%s%.0fK", sign, absVal / 1_000.0)
        else -> "$sign${absVal.toLong()}"
    }
}

fun currencySymbol(code: String): String = when (code.uppercase(Locale.ROOT)) {
    "IDR" -> "Rp"
    "USD" -> "$"
    "EUR" -> "€"
    "SGD" -> "S$"
    "JPY" -> "¥"
    "GBP" -> "£"
    "MYR" -> "RM"
    "AUD" -> "A$"
    else -> code
}

fun currencyDisplayName(code: String): String = when (code.uppercase(Locale.ROOT)) {
    "IDR" -> "Indonesian Rupiah"
    "USD" -> "US Dollar"
    "EUR" -> "Euro"
    "SGD" -> "Singapore Dollar"
    "JPY" -> "Japanese Yen"
    "GBP" -> "British Pound"
    "MYR" -> "Malaysian Ringgit"
    "AUD" -> "Australian Dollar"
    else -> code
}

fun currencyRateToIdr(code: String): Double = when (code.uppercase(Locale.ROOT)) {
    "IDR" -> 1.0
    "USD" -> 16_250.0
    "SGD" -> 12_150.0
    "EUR" -> 17_400.0
    "JPY" -> 115.5
    "GBP" -> 20_500.0
    "MYR" -> 3_680.0
    "AUD" -> 10_550.0
    else -> 1.0
}

fun formatOrdinal(day: Int): String {
    val mod100 = day % 100
    val suffix = if (mod100 in 11..13) "th" else when (day % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$day$suffix"
}

fun formatShortDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("MMM d · HH:mm", Locale.US)
    return sdf.format(Date(millis))
}

fun formatDayHeader(millis: Long): String {
    val sdf = SimpleDateFormat("EEE, MMM d", Locale.US)
    return sdf.format(Date(millis))
}

fun iconForKey(key: String): ImageVector = when (key.lowercase(Locale.ROOT)) {
    "restaurant", "foods" -> Icons.Rounded.Restaurant
    "directions_car", "transport", "vehicle" -> Icons.Rounded.DirectionsCar
    "home", "household", "property", "rent" -> Icons.Rounded.Home
    "autorenew", "subscriptions" -> Icons.Rounded.Autorenew
    "health", "medical", "insurance" -> Icons.Rounded.FavoriteBorder
    "checkroom", "fashion" -> Icons.Rounded.Checkroom
    "flight", "travel" -> Icons.Rounded.Flight
    "wifi", "internet" -> Icons.Rounded.Wifi
    "payments", "cash", "installment" -> Icons.Rounded.Payments
    "movie", "entertainment", "netflix" -> Icons.Rounded.Movie
    "spotify", "music" -> Icons.Rounded.MusicNote
    "youtube" -> Icons.Rounded.PlayCircle
    "chatgpt" -> Icons.Rounded.SmartToy
    "cloud", "google_one" -> Icons.Rounded.Cloud
    "bolt", "electricity" -> Icons.Rounded.Bolt
    "water" -> Icons.Rounded.WaterDrop
    "phone" -> Icons.Rounded.PhoneAndroid
    "tv", "streaming" -> Icons.Rounded.Tv
    "gym" -> Icons.Rounded.FitnessCenter
    "account_balance", "savings" -> Icons.Rounded.AccountBalance
    "trending_up", "investment", "dividend" -> Icons.AutoMirrored.Rounded.TrendingUp
    "bar_chart", "stock" -> Icons.Rounded.BarChart
    "description", "bonds" -> Icons.Rounded.Description
    "work", "salary" -> Icons.Rounded.Work
    "laptop", "freelance" -> Icons.Rounded.Laptop
    "card_giftcard", "bonus" -> Icons.Rounded.CardGiftcard
    "replay", "reimbursement" -> Icons.Rounded.Replay
    "umbrella" -> Icons.Rounded.BeachAccess
    "target" -> Icons.Rounded.TrackChanges
    "credit_card" -> Icons.Rounded.CreditCard
    "insurance_case" -> Icons.Rounded.MedicalServices
    else -> Icons.Rounded.Label
}

fun colorForCategory(name: String): Color = when (name.lowercase(Locale.ROOT)) {
    "foods" -> Color(0xFFD98A16)
    "transport" -> Color(0xFF1F9D4C)
    "household" -> Color(0xFF2B6CB0)
    "subscriptions" -> Color(0xFFE5532E)
    "health" -> Color(0xFF16A085)
    "fashion" -> Color(0xFFE06D2B)
    "travel" -> Color(0xFFD64B8A)
    "internet" -> Color(0xFF4F5FD6)
    "installment" -> Color(0xFF8A5A2B)
    "salary" -> Color(0xFF157A3D)
    "cash" -> Color(0xFFE06D2B)
    "savings" -> Color(0xFF5D4EA6)
    "investment" -> Color(0xFF169C68)
    "stock" -> Color(0xFFE09F1F)
    "bonds" -> Color(0xFF1E8E3E)
    "property" -> Color(0xFF2B7CD3)
    "vehicle" -> Color(0xFFD93F3F)
    else -> Color(0xFF5C6270)
}
