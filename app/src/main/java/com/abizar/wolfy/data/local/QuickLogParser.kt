package com.abizar.wolfy.data.local

import java.util.Calendar
import java.util.Locale

data class ParsedQuickLog(
    val amount: Long,
    val description: String,
    val category: String,
    val type: String, // EXPENSE or INCOME
    val timestampMillis: Long,
    val dateLabel: String
)

object QuickLogParser {

    private val amountRegex = Regex("""(\+|-)?\s*(\d+(?:[.,]\d+)?)\s*(k|rb|ribu|m|jt|juta)?\b""", RegexOption.IGNORE_CASE)

    fun parse(input: String): ParsedQuickLog? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        val match = amountRegex.findAll(trimmed).maxByOrNull { it.value.length } ?: return null
        val sign = match.groupValues[1]
        val rawNumber = match.groupValues[2].replace(",", ".")
        val suffix = match.groupValues[3].lowercase(Locale.ROOT)

        val baseNum = rawNumber.toDoubleOrNull() ?: return null
        val multiplier = when (suffix) {
            "k", "rb", "ribu" -> 1_000.0
            "m", "jt", "juta" -> 1_000_000.0
            else -> if (rawNumber.contains(".") && rawNumber.substringAfter(".").length == 3) {
                return parse(trimmed.replace(match.groupValues[2], match.groupValues[2].replace(".", "")))
            } else 1.0
        }
        val amount = (baseNum * multiplier).toLong()
        if (amount <= 0L) return null

        val lower = trimmed.lowercase(Locale.ROOT)
        val isIncome = sign == "+" ||
            lower.contains("salary") ||
            lower.contains("gaji") ||
            lower.contains("income") ||
            lower.contains("pemasukan") ||
            lower.contains("bonus") ||
            lower.contains("received") ||
            lower.contains("diterima") ||
            lower.contains("dividend") ||
            lower.contains("freelance")

        val cal = Calendar.getInstance()
        val dateLabel = when {
            lower.contains("yesterday") || lower.contains("kemarin") -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                "Yesterday"
            }
            lower.contains("2 days ago") || lower.contains("2 hari lalu") -> {
                cal.add(Calendar.DAY_OF_YEAR, -2)
                "2 days ago"
            }
            else -> "Today"
        }

        val category = when {
            isIncome -> when {
                lower.contains("freelance") -> "Freelance"
                lower.contains("bonus") -> "Bonus"
                lower.contains("dividend") -> "Dividend"
                else -> "Salary"
            }
            lower.containsAny("lunch", "dinner", "breakfast", "coffee", "kopi", "makan", "sushi", "pizza", "cafe", "food", "snack", "boba", "bakso", "nasi", "warteg") -> "Foods"
            lower.containsAny("grab", "gojek", "uber", "taxi", "bluebird", "fuel", "bensin", "shell", "pertamina", "toll", "tol", "train", "mrt", "bus", "parkir", "transport") -> "Transport"
            lower.containsAny("flight", "hotel", "ticket", "tiket", "bali", "japan", "tokyo", "travel", "garuda", "airbnb") -> "Travel"
            lower.containsAny("netflix", "spotify", "youtube", "chatgpt", "icloud", "subscription", "langganan") -> "Subscriptions"
            lower.containsAny("wifi", "internet", "biznet", "indihome", "pulsa", "telkomsel") -> "Internet"
            lower.containsAny("doctor", "pharmacy", "apotek", "gym", "medicine", "obat", "clinic", "health", "hospital", "dokter") -> "Health"
            lower.containsAny("shirt", "shoes", "uniqlo", "zara", "fashion", "baju", "sepatu", "jacket") -> "Fashion"
            lower.containsAny("rent", "pln", "electric", "listrik", "water", "pdam", "grocery", "groceries", "supermarket", "ikea", "home", "belanja", "indomaret", "alfamart") -> "Household"
            else -> "Foods"
        }

        var cleanedDesc = trimmed
            .replace(match.value, "")
            .replace(Regex("""\b(yesterday|kemarin|today|hari ini|2 days ago|2 hari lalu)\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (cleanedDesc.isEmpty()) cleanedDesc = category
        cleanedDesc = cleanedDesc.replaceFirstChar { it.uppercase() }

        return ParsedQuickLog(
            amount = amount,
            description = cleanedDesc,
            category = category,
            type = if (isIncome) "INCOME" else "EXPENSE",
            timestampMillis = cal.timeInMillis,
            dateLabel = dateLabel
        )
    }

    private fun String.containsAny(vararg tokens: String): Boolean =
        tokens.any { this.contains(it) }
}
