package com.abizar.wolfy.data.local

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SupportedBankApp(
    val canonicalName: String,
    val cardMatchHints: List<String>,
    val packageIds: List<String>,
    val nameKeywords: List<String>
)

sealed interface NotificationParseResult {
    data class Ignored(val reason: String) : NotificationParseResult
    data class TransactionDetected(
        val sourceApp: String,
        val packageName: String,
        val merchant: String,
        val amount: Long?,
        val isAmountHidden: Boolean,
        val txType: String, // EXPENSE, INCOME, TRANSFER
        val suggestedCategory: String,
        val dedupHash: String,
        val dateKey: String,
        val cardMatchHints: List<String>,
        val rawTitle: String,
        val rawText: String
    ) : NotificationParseResult
}

/**
 * Pure parser for Indonesian bank & e-wallet notifications (26 supported apps).
 * Strictly silences promos, OTP codes, bill reminders, and login/security alerts.
 */
object NotificationParser {

    val SUPPORTED_APPS: List<SupportedBankApp> = listOf(
        SupportedBankApp("BRImo", listOf("BRI"), listOf("id.co.bri.brimo"), listOf("brimo", "bri mobile")),
        SupportedBankApp("GoPay", listOf("GoPay", "Gojek"), listOf("com.gojek.app", "com.gopay.app", "id.co.gopay"), listOf("gopay")),
        SupportedBankApp("DANA", listOf("DANA"), listOf("id.dana"), listOf("dana")),
        SupportedBankApp("OVO", listOf("OVO"), listOf("ovo.id"), listOf("ovo")),
        SupportedBankApp("BCA", listOf("BCA"), listOf("com.bca", "com.bca.mybca", "com.bca.mobile"), listOf("bca mobile", "mybca", "bca")),
        SupportedBankApp("BNI", listOf("BNI"), listOf("src.com.bni", "id.co.bni.mobile"), listOf("bni mobile", "bni")),
        SupportedBankApp("Livin' by Mandiri", listOf("Mandiri"), listOf("id.bmri.livin"), listOf("livin", "mandiri")),
        SupportedBankApp("Jenius", listOf("Jenius", "BTPN"), listOf("com.btpn.dc"), listOf("jenius")),
        SupportedBankApp("Bank Jago", listOf("Jago"), listOf("com.jago.digitalBanking", "com.jago.digitalbanking"), listOf("jago", "bank jago")),
        SupportedBankApp("ShopeePay", listOf("ShopeePay", "Shopee", "SPayLater"), listOf("com.shopee.id", "com.shopeepay.id"), listOf("shopeepay")),
        SupportedBankApp("LinkAja", listOf("LinkAja"), listOf("com.telkom.mwallet"), listOf("linkaja")),
        SupportedBankApp("Kredivo", listOf("Kredivo"), listOf("com.finaccel.android"), listOf("kredivo")),
        SupportedBankApp("Akulaku", listOf("Akulaku"), listOf("io.silvrr.installment"), listOf("akulaku")),
        SupportedBankApp("Flip", listOf("Flip"), listOf("id.flip"), listOf("flip")),
        SupportedBankApp("SeaBank", listOf("SeaBank"), listOf("id.co.bankbkemobile.digitalbank"), listOf("seabank")),
        SupportedBankApp("blu", listOf("blu", "BCA Digital"), listOf("com.bcadigital.blu"), listOf("blu")),
        SupportedBankApp("Allo Bank", listOf("Allo"), listOf("com.allobank.app"), listOf("allo bank", "allo")),
        SupportedBankApp("Neo", listOf("Neo", "neobank", "BNC"), listOf("com.bnc.finance"), listOf("neobank", "neo")),
        SupportedBankApp("Krom", listOf("Krom"), listOf("id.co.krom.bank"), listOf("krom")),
        SupportedBankApp("wondr", listOf("wondr", "BNI"), listOf("id.bni.wondr"), listOf("wondr")),
        SupportedBankApp("bale BTN", listOf("BTN", "bale"), listOf("id.co.btn.mobile", "id.co.btn.bale"), listOf("bale", "btn mobile")),
        SupportedBankApp("BYOND", listOf("BSI", "BYOND"), listOf("id.co.bankbsi.byond"), listOf("byond")),
        SupportedBankApp("BSI", listOf("BSI"), listOf("com.bsm.activity2"), listOf("bsi mobile", "bsi")),
        SupportedBankApp("OCTO", listOf("CIMB", "OCTO"), listOf("id.co.cimbniaga.mobile.android"), listOf("octo", "cimb")),
        SupportedBankApp("Permata", listOf("Permata"), listOf("net.myinfosys.PermataMobileX"), listOf("permata", "permatame")),
        SupportedBankApp("OCBC", listOf("OCBC"), listOf("com.ocbcnisp.onemobileapp"), listOf("ocbc"))
    )

    private val OTP_KEYWORDS = listOf(
        "otp", "kode verifikasi", "kode rahasia", "jangan bagikan kode", "verification code",
        "security code", "one time password", "token verifikasi", "passcode", "kode keamanan"
    )

    private val LOGIN_ALERT_KEYWORDS = listOf(
        "login berhasil", "berhasil masuk ke akun", "perangkat baru", "new device",
        "aktivitas login", "password diubah", "pin diubah", "sesi baru", "logged in from"
    )

    private val BILL_REMINDER_KEYWORDS = listOf(
        "jatuh tempo", "pengingat tagihan", "jangan lupa bayar", "segera bayar",
        "tagihanmu menunggu", "due date reminder", "payment reminder", "akan jatuh tempo",
        "waktunya bayar tagihan", "bill reminder"
    )

    private val PROMO_KEYWORDS = listOf(
        "promo", "cashback", "diskon", "discount", "voucher", "gratis ongkir",
        "flash sale", "undian", "hadiah", "klaim sekarang", "serbu", "penawaran spesial",
        "extra poin", "extra points", "deals", "potongan harga", "traktir"
    )

    private val TRANSACTION_CONFIRM_VERBS = listOf(
        "pembayaran berhasil", "transaksi berhasil", "berhasil dibayar", "berhasil bayar",
        "transfer berhasil", "berhasil transfer", "top up berhasil", "isi saldo berhasil",
        "uang masuk", "dana masuk", "saldo masuk", "berhasil diterima", "kamu menerima",
        "pembelian berhasil", "belanja berhasil", "tarik tunai berhasil", "penarikan berhasil",
        "qris berhasil", "pembayaran qris", "sukses melakukan transaksi", "payment successful",
        "transaction successful", "debit sebesar", "kredit sebesar", "terdebit", "terkredit",
        "kamu membayar", "kamu transfer", "bayar ke", "kirim uang ke", "berhasil mengirim"
    )

    private val INCOME_SIGNALS = listOf(
        "uang masuk", "dana masuk", "saldo masuk", "berhasil diterima", "kamu menerima",
        "kredit sebesar", "terkredit", "transfer masuk", "received", "top up berhasil", "isi saldo berhasil"
    )

    private val TRANSFER_SIGNALS = listOf(
        "transfer ke", "kirim uang ke", "berhasil transfer", "pindah buku", "pemindahan dana"
    )

    private val HIDDEN_AMOUNT_MARKERS = listOf(
        "rp***", "rp ***", "rp xxx", "idr***", "nominal disembunyikan", "amount hidden", "rp •••"
    )

    private val AMOUNT_REGEX = Regex(
        """(?:Rp\.?|IDR)\s*([0-9]{1,3}(?:[.,][0-9]{3})+|[0-9]+)(?:[.,][0-9]{1,2})?\b""",
        RegexOption.IGNORE_CASE
    )
    private val SHORTHAND_AMOUNT_REGEX = Regex(
        """(?:Rp\.?|IDR)\s*(\d+(?:[.,]\d+)?)\s*(rb|ribu|k|jt|juta|m)\b""",
        RegexOption.IGNORE_CASE
    )
    private val MERCHANT_EXTRACT_REGEX = Regex(
        """(?:di|ke|dari|merchant|penerima|tujuan|at|to|from)\s+([A-Za-z0-9&'.\- ]{2,36})(?:\s+(?:sebesar|senilai|Rp|IDR|berhasil|sukses|pada|jam|tgl|via|menggunakan)\b|[.,!]|$)""",
        RegexOption.IGNORE_CASE
    )

    fun matchSupportedApp(packageName: String, appLabelHint: String = ""): SupportedBankApp? {
        val pkg = packageName.trim().lowercase(Locale.ROOT)
        SUPPORTED_APPS.firstOrNull { app ->
            app.packageIds.any { it.equals(pkg, ignoreCase = true) }
        }?.let { return it }

        val hint = appLabelHint.trim().lowercase(Locale.ROOT)
        if (hint.isNotBlank()) {
            return SUPPORTED_APPS.firstOrNull { app ->
                app.nameKeywords.any { kw -> hint.contains(kw) }
            }
        }
        return null
    }

    fun parseNotification(
        packageName: String,
        title: String,
        text: String,
        timestampMillis: Long = System.currentTimeMillis(),
        appLabelHint: String = ""
    ): NotificationParseResult {
        val app = matchSupportedApp(packageName, "$appLabelHint $title")
            ?: return NotificationParseResult.Ignored("Unsupported app: $packageName")

        val combined = "$title $text".replace(Regex("""\s+"""), " ").trim()
        if (combined.isBlank()) return NotificationParseResult.Ignored("Empty notification")
        val lower = combined.lowercase(Locale.ROOT)

        // 1. Strict noise filtering FIRST
        if (OTP_KEYWORDS.any { lower.contains(it) }) {
            return NotificationParseResult.Ignored("OTP / verification silenced")
        }
        if (LOGIN_ALERT_KEYWORDS.any { lower.contains(it) }) {
            return NotificationParseResult.Ignored("Login / security alert silenced")
        }
        if (BILL_REMINDER_KEYWORDS.any { lower.contains(it) }) {
            return NotificationParseResult.Ignored("Bill reminder silenced")
        }

        val hasStrongTxConfirm = TRANSACTION_CONFIRM_VERBS.any { lower.contains(it) }
        val hasPromoSignal = PROMO_KEYWORDS.any { lower.contains(it) }
        if (hasPromoSignal && !hasStrongTxConfirm) {
            return NotificationParseResult.Ignored("Promo / marketing silenced")
        }
        if (!hasStrongTxConfirm) {
            return NotificationParseResult.Ignored("Not a genuine transaction confirmation")
        }

        // 2. Parse amount or masked/hidden amount
        val isExplicitHidden = HIDDEN_AMOUNT_MARKERS.any { lower.contains(it) }
        val parsedAmount = if (isExplicitHidden) null else extractAmount(combined)
        val isAmountHidden = isExplicitHidden || parsedAmount == null

        // 3. Determine transaction type
        val txType = when {
            INCOME_SIGNALS.any { lower.contains(it) } -> "INCOME"
            TRANSFER_SIGNALS.any { lower.contains(it) } && !lower.contains("qris") -> "EXPENSE"
            else -> "EXPENSE"
        }

        // 4. Extract merchant & initial deterministic category
        val merchant = extractMerchant(title, text, app.canonicalName)
        val suggestedCategory = guessCategoryDeterministic(merchant, combined, txType)

        // 5. Daily deduplication hash (resets next day)
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMillis))
        val normalizedBody = lower
            .replace(Regex("""\b\d{2}:\d{2}(?::\d{2})?\b"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        val dedupHash = sha256("${app.canonicalName.lowercase(Locale.ROOT)}|$normalizedBody|$dateKey")

        return NotificationParseResult.TransactionDetected(
            sourceApp = app.canonicalName,
            packageName = packageName,
            merchant = merchant,
            amount = parsedAmount,
            isAmountHidden = isAmountHidden,
            txType = txType,
            suggestedCategory = suggestedCategory,
            dedupHash = dedupHash,
            dateKey = dateKey,
            cardMatchHints = app.cardMatchHints,
            rawTitle = title.trim(),
            rawText = text.trim()
        )
    }

    fun extractAmount(input: String): Long? {
        SHORTHAND_AMOUNT_REGEX.find(input)?.let { m ->
            val rawNum = m.groupValues[1].replace(",", ".").toDoubleOrNull() ?: return@let
            val mult = when (m.groupValues[2].lowercase(Locale.ROOT)) {
                "rb", "ribu", "k" -> 1_000.0
                "jt", "juta", "m" -> 1_000_000.0
                else -> 1.0
            }
            val value = (rawNum * mult).toLong()
            if (value > 0L) return value
        }

        val matches = AMOUNT_REGEX.findAll(input).toList()
        for (m in matches) {
            val digitsOnly = m.groupValues[1].replace(".", "").replace(",", "")
            val parsed = digitsOnly.toLongOrNull()
            if (parsed != null && parsed > 0L) return parsed
        }
        return null
    }

    private fun extractMerchant(title: String, text: String, sourceApp: String): String {
        val m = MERCHANT_EXTRACT_REGEX.find(text) ?: MERCHANT_EXTRACT_REGEX.find(title)
        val candidate = m?.groupValues?.getOrNull(1)?.trim()
            ?.replace(Regex("""\s+(sebesar|senilai|berhasil|sukses)$""", RegexOption.IGNORE_CASE), "")
            ?.trim()
        if (!candidate.isNullOrBlank() && candidate.length >= 2) {
            return candidate
        }
        val cleanTitle = title.trim()
        return if (cleanTitle.isNotBlank() && !cleanTitle.equals(sourceApp, ignoreCase = true)) {
            cleanTitle.take(40)
        } else {
            "Transaksi $sourceApp"
        }
    }

    fun normalizeMerchantKey(merchant: String): String =
        merchant.trim().lowercase(Locale.ROOT).replace(Regex("""[^a-z0-9 ]"""), "").replace(Regex("""\s+"""), " ")

    fun guessCategoryDeterministic(merchant: String, fullText: String, txType: String): String {
        val lower = "$merchant $fullText".lowercase(Locale.ROOT)
        if (txType == "INCOME") {
            return when {
                lower.contains("gaji") || lower.contains("payroll") || lower.contains("salary") -> "Salary"
                lower.contains("bonus") -> "Bonus"
                lower.contains("dividen") || lower.contains("bunga") -> "Dividend"
                else -> "Freelance"
            }
        }
        return when {
            lower.containsAny("kopi", "coffee", "kenangan", "starbucks", "fore", "tuku", "janji jiwa", "restoran", "resto", "cafe", "kafe", "makan", "warung", "mie", "bakso", "gofood", "grabfood", "shopeefood", "kfc", "mcd", "hokben", "sushi", "bakery") -> "Foods"
            lower.containsAny("goride", "gocar", "grab", "bluebird", "maxim", "indrive", "kai", "kereta", "mrt", "lrt", "tj", "transjakarta", "spbu", "pertamina", "shell", "bp", "bensin", "tol", "parkir", "etoll") -> "Transport"
            lower.containsAny("pln", "listrik", "pdam", "air", "indomaret", "alfamart", "superindo", "hypermart", "lotte", "ranch market", "ikea", "ace", "tokopedia", "shopee", "blibli", "lazada") -> "Household"
            lower.containsAny("indihome", "biznet", "first media", "myrepublic", "telkomsel", "xl", "indosat", "by.u", "smartfren", "pulsa", "paket data", "wifi") -> "Internet"
            lower.containsAny("netflix", "spotify", "youtube", "disney", "icloud", "google one", "chatgpt", "claude", "gemini", "canva", "vidio", "viu") -> "Subscriptions"
            lower.containsAny("apotek", "kimia farma", "k24", "halodoc", "rs ", "rumah sakit", "klinik", "dokter", "bpjs", "prodia", "gym") -> "Health"
            lower.containsAny("uniqlo", "zara", "h&m", "nike", "adidas", "sepatu", "baju", "fashion") -> "Fashion"
            lower.containsAny("garuda", "traveloka", "tiket", "airasia", "hotel", "pesawat", "airbnb") -> "Travel"
            lower.containsAny("kredivo", "akulaku", "spaylater", "cicilan", "angsuran") -> "Installment"
            lower.containsAny("xxi", "cgv", "cinepolis", "steam", "playstation", "roblox", "tix id") -> "Entertainment"
            else -> "Foods"
        }
    }

    private fun String.containsAny(vararg words: String): Boolean = words.any { this.contains(it) }

    fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
