package com.abizar.wolfy.data.remote

import com.abizar.wolfy.BuildConfig
import com.abizar.wolfy.data.local.BillEntity
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.MerchantCategoryRuleEntity
import com.abizar.wolfy.data.local.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SupabaseAuthResult(
    val userId: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String
)

data class AiCategorizeResult(
    val category: String,
    val confidence: Float,
    val merchantClean: String
)

data class ReceiptDraftResult(
    val merchant: String,
    val amount: Long,
    val currency: String,
    val category: String,
    val notes: String,
    val confidence: Float
)

/**
 * Supabase REST / Auth / Storage / Edge Functions client.
 * Security:
 * - Only uses public SUPABASE_URL + SUPABASE_PUBLISHABLE_KEY from BuildConfig.
 * - Never embeds or requests GROQ_API_KEY in the Android app (stays inside Supabase Edge Functions).
 */
class SupabaseService(
    private val baseUrl: String = BuildConfig.SUPABASE_URL.trim().trimEnd('/'),
    private val publishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val jpegMedia = "image/jpeg".toMediaType()

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") &&
            !baseUrl.contains("PLACEHOLDER", ignoreCase = true) &&
            publishableKey.isNotBlank() &&
            !publishableKey.contains("PLACEHOLDER", ignoreCase = true)

    suspend fun signUp(email: String, password: String): Result<SupabaseAuthResult> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("SUPABASE_NOT_CONFIGURED"))
        runCatching {
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .addHeader("apikey", publishableKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                }
                val json = JSONObject(bodyStr)
                val userObj = json.optJSONObject("user") ?: json
                val accessToken = json.optString("access_token", "")
                if (accessToken.isBlank()) {
                    throw IllegalStateException("EMAIL_CONFIRMATION_REQUIRED")
                }
                SupabaseAuthResult(
                    userId = userObj.optString("id"),
                    email = userObj.optString("email", email.trim()),
                    accessToken = accessToken,
                    refreshToken = json.optString("refresh_token", "")
                )
            }
        }
    }

    suspend fun signIn(email: String, password: String): Result<SupabaseAuthResult> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("SUPABASE_NOT_CONFIGURED"))
        runCatching {
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=password")
                .addHeader("apikey", publishableKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                }
                val json = JSONObject(bodyStr)
                val userObj = json.getJSONObject("user")
                SupabaseAuthResult(
                    userId = userObj.getString("id"),
                    email = userObj.optString("email", email.trim()),
                    accessToken = json.getString("access_token"),
                    refreshToken = json.optString("refresh_token", "")
                )
            }
        }
    }

    suspend fun categorizeNotificationViaEdge(
        accessToken: String,
        text: String,
        merchant: String,
        txType: String,
        categories: List<String>
    ): Result<AiCategorizeResult> = withContext(Dispatchers.IO) {
        if (!isConfigured || accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("SUPABASE_AUTH_REQUIRED"))
        }
        runCatching {
            val payload = JSONObject().apply {
                put("text", text)
                put("merchant", merchant)
                put("txType", txType)
                put("categories", JSONArray(categories))
            }
            val req = Request.Builder()
                .url("$baseUrl/functions/v1/categorize-tx")
                .addHeader("apikey", publishableKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                val json = JSONObject(bodyStr)
                AiCategorizeResult(
                    category = json.optString("category", categories.firstOrNull() ?: "Foods"),
                    confidence = json.optDouble("confidence", 0.7).toFloat(),
                    merchantClean = json.optString("merchant_clean", merchant)
                )
            }
        }
    }

    suspend fun scanReceiptViaEdge(
        accessToken: String,
        resizedImage: ResizedReceiptImage,
        categories: List<String>
    ): Result<ReceiptDraftResult> = withContext(Dispatchers.IO) {
        if (!isConfigured || accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("SUPABASE_AUTH_REQUIRED"))
        }
        runCatching {
            val payload = JSONObject().apply {
                put("imageBase64", resizedImage.base64)
                put("mimeType", "image/jpeg")
                put("categories", JSONArray(categories))
            }
            val req = Request.Builder()
                .url("$baseUrl/functions/v1/scan-receipt")
                .addHeader("apikey", publishableKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                val json = JSONObject(bodyStr)
                ReceiptDraftResult(
                    merchant = json.optString("merchant", ""),
                    amount = json.optLong("total_amount", 0L),
                    currency = json.optString("currency", "IDR"),
                    category = json.optString("category", categories.firstOrNull() ?: "Foods"),
                    notes = json.optString("notes", ""),
                    confidence = json.optDouble("confidence", 0.7).toFloat()
                )
            }
        }
    }

    suspend fun uploadReceiptPhoto(
        accessToken: String,
        userId: String,
        txUuid: String,
        jpegBytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured || accessToken.isBlank() || userId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("SUPABASE_AUTH_REQUIRED"))
        }
        val objectPath = "$userId/$txUuid.jpg"
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/storage/v1/object/receipts/$objectPath")
                .addHeader("apikey", publishableKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("x-upsert", "true")
                .post(jpegBytes.toRequestBody(jpegMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val bodyStr = resp.body?.string().orEmpty()
                    throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                }
                objectPath
            }
        }
    }

    suspend fun upsertCards(accessToken: String, userId: String, cards: List<CardEntity>): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (cards.isEmpty()) return@withContext Result.success(Unit)
            val arr = JSONArray()
            cards.forEach { c ->
                arr.put(JSONObject().apply {
                    put("sync_uuid", c.syncUuid)
                    put("user_id", userId)
                    put("local_id", c.id)
                    put("bank_name", c.bankName)
                    put("product_name", c.productName)
                    put("card_type", c.cardType)
                    put("currency", c.currency)
                    put("balance_or_limit", c.balanceOrLimit)
                    put("used_amount", c.usedAmount)
                    put("installments_amount", c.installmentsAmount)
                    put("design_preset", c.designPreset)
                    put("accent_hex", c.accentHex)
                    put("due_day", c.dueDay)
                    put("is_paid_this_month", c.isPaidThisMonth)
                    put("sort_order", c.sortOrder)
                    put("usage_count", c.usageCount)
                    put("notes", c.notes)
                    put("updated_at_millis", c.updatedAtMillis)
                    put("is_deleted", c.isDeleted)
                })
            }
            postRestUpsert(accessToken, "cards", arr)
        }

    suspend fun pullCards(accessToken: String, userId: String): Result<List<CardEntity>> =
        getRestRows(accessToken, "cards", userId).map { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CardEntity(
                    id = o.optLong("local_id", 0L),
                    bankName = o.optString("bank_name"),
                    productName = o.optString("product_name", ""),
                    cardType = o.optString("card_type", "DEBIT"),
                    currency = o.optString("currency", "IDR"),
                    balanceOrLimit = o.optLong("balance_or_limit", 0L),
                    usedAmount = o.optLong("used_amount", 0L),
                    installmentsAmount = o.optLong("installments_amount", 0L),
                    designPreset = o.optString("design_preset", "MIDNIGHT"),
                    accentHex = o.optLong("accent_hex", 0xFF1F2A3E),
                    dueDay = o.optInt("due_day", 20),
                    isPaidThisMonth = o.optBoolean("is_paid_this_month", false),
                    sortOrder = o.optInt("sort_order", 0),
                    usageCount = o.optInt("usage_count", 0),
                    isDemo = false,
                    syncUuid = o.optString("sync_uuid"),
                    userId = userId,
                    notes = o.optString("notes", ""),
                    updatedAtMillis = o.optLong("updated_at_millis", 0L),
                    isDeleted = o.optBoolean("is_deleted", false)
                )
            }
        }

    suspend fun upsertTransactions(accessToken: String, userId: String, txs: List<TransactionEntity>): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (txs.isEmpty()) return@withContext Result.success(Unit)
            val arr = JSONArray()
            txs.forEach { t ->
                arr.put(JSONObject().apply {
                    put("sync_uuid", t.syncUuid)
                    put("user_id", userId)
                    put("local_id", t.id)
                    put("type", t.type)
                    put("amount", t.amount)
                    put("admin_fee", t.adminFee)
                    put("currency", t.currency)
                    put("description", t.description)
                    put("card_id", t.cardId ?: 0L)
                    put("card_name", t.cardName)
                    put("destination_card_id", t.destinationCardId)
                    put("destination_card_name", t.destinationCardName)
                    put("is_transfer", t.isTransfer)
                    put("category", t.category)
                    put("timestamp_millis", t.timestampMillis)
                    put("exclude_from_monthly_reports", t.excludeFromMonthlyReports)
                    put("is_reimbursable", t.isReimbursable)
                    put("is_reimbursed", t.isReimbursed)
                    put("is_pending", t.isPending)
                    put("repeat_interval", t.repeatInterval)
                    put("notes", t.tags)
                    put("receipt_remote_path", t.receiptRemotePath)
                    put("source", t.source)
                    put("updated_at_millis", t.updatedAtMillis)
                    put("is_deleted", t.isDeleted)
                })
            }
            postRestUpsert(accessToken, "transactions", arr)
        }

    suspend fun pullTransactions(accessToken: String, userId: String): Result<List<TransactionEntity>> =
        getRestRows(accessToken, "transactions", userId).map { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val destId = if (o.isNull("destination_card_id")) null else o.optLong("destination_card_id")
                val srcCardId = o.optLong("card_id", 0L).takeIf { it > 0L }
                TransactionEntity(
                    id = o.optLong("local_id", 0L),
                    type = o.optString("type", "EXPENSE"),
                    amount = o.optLong("amount", 0L),
                    adminFee = o.optLong("admin_fee", 0L),
                    currency = o.optString("currency", "IDR"),
                    description = o.optString("description", ""),
                    cardId = srcCardId,
                    cardName = o.optString("card_name", ""),
                    destinationCardId = destId,
                    destinationCardName = o.optString("destination_card_name", ""),
                    isTransfer = o.optBoolean("is_transfer", false),
                    category = o.optString("category", "Foods"),
                    timestampMillis = o.optLong("timestamp_millis", 0L),
                    excludeFromMonthlyReports = o.optBoolean("exclude_from_monthly_reports", false),
                    isReimbursable = o.optBoolean("is_reimbursable", false),
                    isReimbursed = o.optBoolean("is_reimbursed", false),
                    isPending = o.optBoolean("is_pending", false),
                    repeatInterval = o.optString("repeat_interval", "None"),
                    tags = o.optString("notes", ""),
                    receiptRemotePath = if (o.isNull("receipt_remote_path")) null else o.optString("receipt_remote_path"),
                    source = o.optString("source", "MANUAL"),
                    isDemo = false,
                    syncUuid = o.optString("sync_uuid"),
                    userId = userId,
                    updatedAtMillis = o.optLong("updated_at_millis", 0L),
                    isDeleted = o.optBoolean("is_deleted", false)
                )
            }
        }

    suspend fun upsertBills(accessToken: String, userId: String, bills: List<BillEntity>): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (bills.isEmpty()) return@withContext Result.success(Unit)
            val arr = JSONArray()
            bills.forEach { b ->
                arr.put(JSONObject().apply {
                    put("sync_uuid", b.syncUuid)
                    put("user_id", userId)
                    put("local_id", b.id)
                    put("name", b.name)
                    put("amount", b.amount)
                    put("currency", b.currency)
                    put("frequency", b.frequency)
                    put("due_day", b.dueDay)
                    put("start_month_label", b.startMonthLabel)
                    put("category", b.category)
                    put("card_name", b.cardName)
                    put("auto_debit", b.autoDebit)
                    put("is_paid_this_month", b.isPaidThisMonth)
                    put("last_paid_month_key", b.lastPaidMonthKey)
                    put("is_overdue", b.isOverdue)
                    put("icon_key", b.iconKey)
                    put("color_hex", b.colorHex)
                    put("notes", b.notes)
                    put("updated_at_millis", b.updatedAtMillis)
                    put("is_deleted", b.isDeleted)
                })
            }
            postRestUpsert(accessToken, "bills", arr)
        }

    suspend fun pullBills(accessToken: String, userId: String): Result<List<BillEntity>> =
        getRestRows(accessToken, "bills", userId).map { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                BillEntity(
                    id = o.optLong("local_id", 0L),
                    name = o.optString("name"),
                    amount = o.optLong("amount", 0L),
                    currency = o.optString("currency", "IDR"),
                    frequency = o.optString("frequency", "Monthly"),
                    dueDay = o.optInt("due_day", 15),
                    startMonthLabel = o.optString("start_month_label", ""),
                    category = o.optString("category", "Household"),
                    cardName = o.optString("card_name", ""),
                    autoDebit = o.optBoolean("auto_debit", false),
                    isPaidThisMonth = o.optBoolean("is_paid_this_month", false),
                    lastPaidMonthKey = o.optString("last_paid_month_key", ""),
                    isOverdue = o.optBoolean("is_overdue", false),
                    iconKey = o.optString("icon_key", "bolt"),
                    colorHex = o.optLong("color_hex", 0xFF2B6CB0),
                    notes = o.optString("notes", ""),
                    isDemo = false,
                    syncUuid = o.optString("sync_uuid"),
                    userId = userId,
                    updatedAtMillis = o.optLong("updated_at_millis", 0L),
                    isDeleted = o.optBoolean("is_deleted", false)
                )
            }
        }

    suspend fun upsertMerchantRules(
        accessToken: String,
        userId: String,
        rules: List<MerchantCategoryRuleEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (rules.isEmpty()) return@withContext Result.success(Unit)
        val arr = JSONArray()
        rules.forEach { r ->
            arr.put(JSONObject().apply {
                put("user_id", userId)
                put("merchant_key", r.merchantKey)
                put("display_name", r.displayName)
                put("category", r.category)
                put("tx_type", r.txType)
                put("updated_at_millis", r.updatedAtMillis)
            })
        }
        postRestUpsert(accessToken, "merchant_category_rules", arr, conflictCol = "user_id,merchant_key")
    }

    private suspend fun postRestUpsert(
        accessToken: String,
        table: String,
        payload: JSONArray,
        conflictCol: String = "sync_uuid"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured || accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("SUPABASE_AUTH_REQUIRED"))
        }
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/$table?on_conflict=$conflictCol")
                .addHeader("apikey", publishableKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val bodyStr = resp.body?.string().orEmpty()
                    throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                }
            }
        }
    }

    private suspend fun getRestRows(
        accessToken: String,
        table: String,
        userId: String
    ): Result<JSONArray> = withContext(Dispatchers.IO) {
        if (!isConfigured || accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("SUPABASE_AUTH_REQUIRED"))
        }
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/$table?user_id=eq.$userId&select=*")
                .addHeader("apikey", publishableKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException(parseSupabaseError(bodyStr, resp.code))
                JSONArray(bodyStr)
            }
        }
    }

    private fun parseSupabaseError(body: String, code: Int): String {
        return try {
            val obj = JSONObject(body)
            obj.optString("msg").ifBlank {
                obj.optString("error_description").ifBlank {
                    obj.optString("message").ifBlank {
                        obj.optString("error").ifBlank { "HTTP $code" }
                    }
                }
            }
        } catch (_: Exception) {
            "HTTP $code"
        }
    }
}
