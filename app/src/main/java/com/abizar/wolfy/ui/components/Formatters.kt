package com.abizar.wolfy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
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
    val sdf = SimpleDateFormat("dd MMM · HH:mm", Locale("id", "ID"))
    return sdf.format(Date(millis))
}

fun formatDayHeader(millis: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd MMM", Locale("id", "ID"))
    return sdf.format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    return sdf.format(Date(millis))
}

@DrawableRes
fun iconForKey(key: String): Int = when (key.lowercase(Locale.ROOT)) {
    "restaurant", "foods", "food", "coffee", "dining" -> SolarIcons.Food
    "directions_car", "transport", "vehicle", "fuel", "grab", "gojek" -> SolarIcons.Car
    "home", "household", "property", "rent" -> SolarIcons.Home
    "autorenew", "subscriptions", "subscription" -> SolarIcons.Repeat
    "health", "medical", "insurance", "pharmacy" -> SolarIcons.Heart
    "checkroom", "fashion", "clothes" -> SolarIcons.Fashion
    "flight", "travel" -> SolarIcons.Plane
    "wifi", "internet" -> SolarIcons.Wifi
    "payments", "cash", "installment", "transfer" -> SolarIcons.Transfer
    "bills", "bill", "utilities" -> SolarIcons.Bill
    "movie", "entertainment", "netflix" -> SolarIcons.Movie
    "spotify", "music" -> SolarIcons.Music
    "youtube" -> SolarIcons.PlayCircle
    "chatgpt", "ai" -> SolarIcons.Bot
    "cloud", "google_one", "icloud" -> SolarIcons.Cloud
    "bolt", "electricity", "pln" -> SolarIcons.Bolt
    "water", "pdam" -> SolarIcons.Waterdrop
    "phone", "mobile", "telkomsel" -> SolarIcons.Smartphone
    "tv", "streaming" -> SolarIcons.Tv
    "gym", "fitness", "sports" -> SolarIcons.Dumbbell
    "account_balance", "savings", "bank" -> SolarIcons.Bank
    "trending_up", "investment", "dividend" -> SolarIcons.GraphUp
    "bar_chart", "stock" -> SolarIcons.BarChart
    "description", "bonds" -> SolarIcons.Document
    "work", "salary", "payroll" -> SolarIcons.Suitcase
    "laptop", "freelance" -> SolarIcons.Laptop
    "card_giftcard", "bonus", "gift" -> SolarIcons.Gift
    "replay", "reimbursement" -> SolarIcons.Restart
    "umbrella" -> SolarIcons.Umbrella
    "target" -> SolarIcons.Target
    "credit_card", "card" -> SolarIcons.Card
    "insurance_case" -> SolarIcons.MedicalKit
    "shopping", "groceries", "ecommerce" -> SolarIcons.Bag
    else -> SolarIcons.Tag
}

/**
 * Monochrome obsidian/charcoal category palette per History/Breakdown design requirement.
 */
fun colorForCategory(name: String): Color = when (name.lowercase(Locale.ROOT)) {
    "foods" -> Color(0xFF141416)
    "transport" -> Color(0xFF232327)
    "household" -> Color(0xFF2E2E33)
    "subscriptions" -> Color(0xFF3A3A40)
    "health" -> Color(0xFF1C1C20)
    "fashion" -> Color(0xFF45454C)
    "travel" -> Color(0xFF29292E)
    "internet" -> Color(0xFF343439)
    "installment" -> Color(0xFF1F1F24)
    else -> Color(0xFF141416)
}
