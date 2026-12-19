package com.abizar.wolfy.data.repository

import androidx.room.withTransaction
import com.abizar.wolfy.data.local.AssetEntity
import com.abizar.wolfy.data.local.BillEntity
import com.abizar.wolfy.data.local.BillInsightEntity
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.CategoryEntity
import com.abizar.wolfy.data.local.DemoDataSeeder
import com.abizar.wolfy.data.local.GoalEntity
import com.abizar.wolfy.data.local.MerchantCategoryRuleEntity
import com.abizar.wolfy.data.local.MoneyEngine
import com.abizar.wolfy.data.local.NotificationDedupEntity
import com.abizar.wolfy.data.local.NotificationParseResult
import com.abizar.wolfy.data.local.NotificationParser
import com.abizar.wolfy.data.local.PendingNotificationEntity
import com.abizar.wolfy.data.local.PinSecurityManager
import com.abizar.wolfy.data.local.PreferencesManager
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.data.local.UserPreferences
import com.abizar.wolfy.data.local.WolfyDatabase
import com.abizar.wolfy.data.remote.ReceiptDraftResult
import com.abizar.wolfy.data.remote.ResizedReceiptImage
import com.abizar.wolfy.data.remote.SupabaseService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class WolfyRepository(
    private val db: WolfyDatabase,
    private val prefs: PreferencesManager,
    val supabase: SupabaseService = SupabaseService()
) {
    val preferences: Flow<UserPreferences> = prefs.preferencesFlow

    private data class ScopeKey(val isDemo: Boolean, val userId: String)

    private val scopeFlow: Flow<ScopeKey> = prefs.preferencesFlow.map { p ->
        val uid = if (p.isDemoMode) "" else p.supabaseUserId
        ScopeKey(isDemo = p.isDemoMode, userId = uid)
    }

    val cards: Flow<List<CardEntity>> = scopeFlow.flatMapLatest { scope ->
        db.cardDao().observeCards(scope.isDemo, scope.userId)
    }

    val transactions: Flow<List<TransactionEntity>> = scopeFlow.flatMapLatest { scope ->
        db.transactionDao().observeTransactions(scope.isDemo, scope.userId)
    }

    val bills: Flow<List<BillEntity>> = scopeFlow.flatMapLatest { scope ->
        db.billDao().observeBills(scope.isDemo, scope.userId)
    }

    val assets: Flow<List<AssetEntity>> = scopeFlow.map { it.isDemo }.flatMapLatest { isDemo ->
        db.assetDao().observeAssets(isDemo)
    }

    val goals: Flow<List<GoalEntity>> = scopeFlow.map { it.isDemo }.flatMapLatest { isDemo ->
        db.goalDao().observeGoals(isDemo)
    }

    val billInsights: Flow<List<BillInsightEntity>> = scopeFlow.map { it.isDemo }.flatMapLatest { isDemo ->
        db.billInsightDao().observeActive(isDemo)
    }

    val categories: Flow<List<CategoryEntity>> = db.categoryDao().observeAll()

    val pendingNotifications: Flow<List<PendingNotificationEntity>> =
        db.pendingNotificationDao().observePending()

    val merchantRules: Flow<List<MerchantCategoryRuleEntity>> =
        db.merchantCategoryRuleDao().observeAll()

    suspend fun ensureSeeded() {
        if (db.categoryDao().count() == 0) {
            db.categoryDao().insertAll(DemoDataSeeder.defaultCategories())
        }
        if (db.cardDao().countCards(isDemo = true) == 0 || db.cardDao().countDemoWithRealArt() == 0) {
            db.cardDao().clearDemoCards()
            db.cardDao().insertAll(DemoDataSeeder.demoCards())
        }
        if (db.transactionDao().countTransactions(isDemo = true) == 0) {
            db.transactionDao().insertAll(DemoDataSeeder.demoTransactions())
        }
        if (db.billDao().countBills(isDemo = true) == 0 || db.billDao().countDemoWithBrandLogos() == 0) {
            db.billDao().clearDemoBills()
            db.billDao().insertAll(DemoDataSeeder.demoBills())
        }
        if (db.billInsightDao().count(isDemo = true) == 0) {
            db.billInsightDao().insertAll(DemoDataSeeder.demoBillInsights())
        }
        resetMonthlyBillsIfNeeded()
    }

    suspend fun resetMonthlyBillsIfNeeded(nowMillis: Long = System.currentTimeMillis()) {
        val paidBills = db.billDao().getPaidUserBills()
        paidBills.forEach { bill ->
            val rolled = MoneyEngine.rollOverBillIfNewMonth(bill, nowMillis)
            if (rolled != bill) {
                db.billDao().update(rolled)
            }
        }
    }

    // ============================================================
    // Cards
    // ============================================================

    suspend fun addCard(card: CardEntity): Long {
        val userId = currentActiveUserId(card.isDemo)
        return db.cardDao().insert(
            card.copy(
                userId = userId,
                syncUuid = card.syncUuid.ifBlank { UUID.randomUUID().toString() },
                updatedAtMillis = System.currentTimeMillis(),
                isDeleted = false
            )
        )
    }

    suspend fun updateCard(card: CardEntity) {
        val existing = db.cardDao().getById(card.id)
        db.cardDao().update(
            card.copy(
                userId = existing?.userId ?: currentActiveUserId(card.isDemo),
                syncUuid = existing?.syncUuid?.ifBlank { card.syncUuid } ?: card.syncUuid,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCard(id: Long) {
        val existing = db.cardDao().getById(id) ?: return
        if (existing.userId.isNotBlank() && !existing.isDemo) {
            db.cardDao().update(existing.copy(isDeleted = true, updatedAtMillis = System.currentTimeMillis()))
        } else {
            db.cardDao().deleteById(id)
        }
    }

    suspend fun markCardStatementPaid(card: CardEntity) {
        db.cardDao().update(
            card.copy(
                usedAmount = if (card.isCreditLike) 0L else card.usedAmount,
                isPaidThisMonth = true,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // ============================================================
    // Transactions (Transactional Financial Engine)
    // ============================================================

    suspend fun addTransaction(tx: TransactionEntity): Long {
        val userId = currentActiveUserId(tx.isDemo)
        val normalizedTx = tx.copy(
            userId = userId,
            syncUuid = tx.syncUuid.ifBlank { UUID.randomUUID().toString() },
            updatedAtMillis = System.currentTimeMillis(),
            isDeleted = false
        )
        val insertedId = db.withTransaction {
            val id = db.transactionDao().insert(normalizedTx)
            applyCardEffects(normalizedTx, direction = +1)
            id
        }
        if (!normalizedTx.isDemo) {
            prefs.incrementStreak()
        }
        return insertedId
    }

    suspend fun updateTransaction(tx: TransactionEntity) {
        db.withTransaction {
            val oldTx = db.transactionDao().getById(tx.id)
            if (oldTx != null) {
                applyCardEffects(oldTx, direction = -1)
            }
            val updated = tx.copy(
                userId = oldTx?.userId ?: currentActiveUserId(tx.isDemo),
                syncUuid = oldTx?.syncUuid?.ifBlank { tx.syncUuid } ?: tx.syncUuid,
                updatedAtMillis = System.currentTimeMillis()
            )
            db.transactionDao().update(updated)
            applyCardEffects(updated, direction = +1)
        }
    }

    suspend fun deleteTransaction(id: Long) {
        db.withTransaction {
            val oldTx = db.transactionDao().getById(id) ?: return@withTransaction
            applyCardEffects(oldTx, direction = -1)
            if (oldTx.userId.isNotBlank() && !oldTx.isDemo) {
                db.transactionDao().update(
                    oldTx.copy(
                        isDeleted = true,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            } else {
                db.transactionDao().deleteById(id)
            }
        }
    }

    private suspend fun applyCardEffects(tx: TransactionEntity, direction: Int) {
        if (tx.isPending || tx.isDeleted) return
        tx.cardId?.let { srcId ->
            db.cardDao().getById(srcId)?.let { srcCard ->
                val updatedSrc = MoneyEngine.applyTransactionDeltaToCard(srcCard, tx, direction)
                db.cardDao().update(updatedSrc)
            }
        }
        val destId = tx.destinationCardId
        if (tx.effectiveIsTransfer && destId != null && destId != tx.cardId) {
            db.cardDao().getById(destId)?.let { destCard ->
                val updatedDest = MoneyEngine.applyTransactionDeltaToCard(destCard, tx, direction)
                db.cardDao().update(updatedDest)
            }
        }
    }

    // ============================================================
    // Bills
    // ============================================================

    suspend fun addBill(bill: BillEntity): Long {
        val userId = currentActiveUserId(bill.isDemo)
        return db.billDao().insert(
            bill.copy(
                userId = userId,
                syncUuid = bill.syncUuid.ifBlank { UUID.randomUUID().toString() },
                lastPaidMonthKey = if (bill.isPaidThisMonth) MoneyEngine.currentMonthKey() else "",
                updatedAtMillis = System.currentTimeMillis(),
                isDeleted = false
            )
        )
    }

    suspend fun addBills(bills: List<BillEntity>) {
        val now = System.currentTimeMillis()
        val p = prefs.preferencesFlow.first()
        val uid = if (p.isDemoMode) "" else p.supabaseUserId
        db.billDao().insertAll(bills.map {
            it.copy(
                userId = if (it.isDemo) "" else uid,
                syncUuid = it.syncUuid.ifBlank { UUID.randomUUID().toString() },
                updatedAtMillis = now
            )
        })
    }

    suspend fun updateBill(bill: BillEntity) {
        val existing = db.billDao().getById(bill.id)
        db.billDao().update(
            bill.copy(
                userId = existing?.userId ?: currentActiveUserId(bill.isDemo),
                syncUuid = existing?.syncUuid?.ifBlank { bill.syncUuid } ?: bill.syncUuid,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBill(id: Long) {
        val existing = db.billDao().getById(id) ?: return
        if (existing.userId.isNotBlank() && !existing.isDemo) {
            db.billDao().update(existing.copy(isDeleted = true, updatedAtMillis = System.currentTimeMillis()))
        } else {
            db.billDao().deleteById(id)
        }
    }

    suspend fun toggleBillPaid(bill: BillEntity) {
        val nextPaid = !bill.isPaidThisMonth
        val nextMonthKey = if (nextPaid) MoneyEngine.currentMonthKey() else ""
        db.billDao().update(
            bill.copy(
                isPaidThisMonth = nextPaid,
                lastPaidMonthKey = nextMonthKey,
                isOverdue = if (nextPaid) false else bill.isOverdue,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // Bill Insights
    suspend fun acceptBillInsight(insight: BillInsightEntity) {
        if (insight.kind == "RECURRING_SUGGESTION") {
            addBill(
                BillEntity(
                    name = insight.targetBillName,
                    amount = insight.suggestedAmount,
                    category = insight.suggestedCategory,
                    dueDay = 15,
                    isPaidThisMonth = false,
                    iconKey = "autorenew",
                    colorHex = 0xFF605796,
                    isDemo = insight.isDemo
                )
            )
        } else {
            val existing = db.billDao().findByName(insight.targetBillName, insight.isDemo)
            if (existing != null) {
                updateBill(existing.copy(amount = insight.suggestedAmount))
            }
        }
        db.billInsightDao().dismiss(insight.id)
    }

    suspend fun dismissBillInsight(id: Long) = db.billInsightDao().dismiss(id)

    // Assets & Goals (kept internally so Room compiles cleanly)
    suspend fun addAsset(asset: AssetEntity): Long = db.assetDao().insert(asset)
    suspend fun updateAsset(asset: AssetEntity) = db.assetDao().update(asset)
    suspend fun deleteAsset(id: Long) = db.assetDao().deleteById(id)
    suspend fun addGoal(goal: GoalEntity): Long = db.goalDao().insert(goal)
    suspend fun updateGoal(goal: GoalEntity) = db.goalDao().update(goal)
    suspend fun deleteGoal(id: Long) = db.goalDao().deleteById(id)
    suspend fun contributeToGoal(goal: GoalEntity, delta: Long) {
        val nextSaved = (goal.savedAmount + delta).coerceAtLeast(0L)
        db.goalDao().update(
            goal.copy(
                savedAmount = nextSaved,
                addedThisMonth = goal.addedThisMonth + delta,
                isCompleted = nextSaved >= goal.targetAmount
            )
        )
    }

    // Categories & Merchant Category Memory
    suspend fun addCategory(category: CategoryEntity): Long = db.categoryDao().insert(category)
    suspend fun deleteCategory(id: Long) = db.categoryDao().deleteById(id)

    suspend fun rememberMerchantCategory(merchant: String, category: String, txType: String) {
        val key = NotificationParser.normalizeMerchantKey(merchant)
        if (key.isBlank()) return
        val p = prefs.preferencesFlow.first()
        db.merchantCategoryRuleDao().upsert(
            MerchantCategoryRuleEntity(
                merchantKey = key,
                displayName = merchant.trim(),
                category = category,
                txType = txType,
                userId = p.supabaseUserId,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // ============================================================
    // Bank / E-Wallet Notification Pipeline
    // ============================================================

    suspend fun processIncomingBankNotification(
        packageName: String,
        title: String,
        text: String,
        timestampMillis: Long = System.currentTimeMillis(),
        appLabelHint: String = ""
    ): PendingNotificationEntity? {
        val p = prefs.preferencesFlow.first()
        if (!p.autoLogBankPayments) return null

        val parsed = NotificationParser.parseNotification(
            packageName = packageName,
            title = title,
            text = text,
            timestampMillis = timestampMillis,
            appLabelHint = appLabelHint
        )
        if (parsed !is NotificationParseResult.TransactionDetected) return null

        // Daily deduplication: skip if already seen today
        if (db.notificationDedupDao().exists(parsed.dedupHash) > 0) {
            return null
        }

        // Lookup merchant memory first
        val merchantKey = NotificationParser.normalizeMerchantKey(parsed.merchant)
        val remembered = if (merchantKey.isNotBlank()) db.merchantCategoryRuleDao().findByKey(merchantKey) else null

        var finalCategory = remembered?.category ?: parsed.suggestedCategory
        var finalMerchant = parsed.merchant

        // If no local merchant rule yet, optionally classify via Supabase Edge Function (Groq openai/gpt-oss-20b)
        if (remembered == null && p.aiCategorizeEnabled && p.isCloudLoggedIn && supabase.isConfigured) {
            val allCats = db.categoryDao().getAll()
                .filter { it.type == parsed.txType }
                .map { it.name }
            if (allCats.isNotEmpty()) {
                supabase.categorizeNotificationViaEdge(
                    accessToken = p.supabaseAccessToken,
                    text = "${parsed.rawTitle} ${parsed.rawText}",
                    merchant = parsed.merchant,
                    txType = parsed.txType,
                    categories = allCats
                ).onSuccess { ai ->
                    finalCategory = ai.category
                    if (ai.merchantClean.isNotBlank()) finalMerchant = ai.merchantClean
                }
            }
        }

        // Match user card if any
        val activeCards = db.cardDao().getActiveCards(isDemo = false, userId = p.supabaseUserId)
        val matchedCard = activeCards.firstOrNull { card ->
            parsed.cardMatchHints.any { hint ->
                card.bankName.contains(hint, ignoreCase = true) || card.productName.contains(hint, ignoreCase = true)
            }
        }

        db.notificationDedupDao().insert(
            NotificationDedupEntity(
                dedupHash = parsed.dedupHash,
                sourceApp = parsed.sourceApp,
                merchant = finalMerchant,
                amount = parsed.amount,
                dateKey = parsed.dateKey,
                createdAtMillis = timestampMillis
            )
        )

        val pending = PendingNotificationEntity(
            dedupHash = parsed.dedupHash,
            sourceApp = parsed.sourceApp,
            packageName = parsed.packageName,
            rawTitle = parsed.rawTitle,
            rawText = parsed.rawText,
            merchant = finalMerchant,
            amount = parsed.amount,
            isAmountHidden = parsed.isAmountHidden,
            txType = parsed.txType,
            suggestedCategory = finalCategory,
            matchedCardId = matchedCard?.id,
            status = "PENDING",
            timestampMillis = timestampMillis
        )
        val id = db.pendingNotificationDao().insert(pending)
        return pending.copy(id = id)
    }

    suspend fun approvePendingNotification(
        pendingId: Long,
        overrideCategory: String? = null,
        overrideAmount: Long? = null,
        overrideCardId: Long? = null
    ): Boolean {
        val pending = db.pendingNotificationDao().getById(pendingId) ?: return false
        val amount = overrideAmount ?: pending.amount ?: return false
        if (amount <= 0L) return false

        val category = overrideCategory ?: pending.suggestedCategory
        val cardId = overrideCardId ?: pending.matchedCardId
        val card = cardId?.let { db.cardDao().getById(it) }

        addTransaction(
            TransactionEntity(
                type = pending.txType,
                amount = amount,
                currency = "IDR",
                description = pending.merchant,
                cardId = card?.id,
                cardName = card?.let { "${it.bankName} ${it.productName}".trim() } ?: pending.sourceApp,
                category = category,
                timestampMillis = pending.timestampMillis,
                source = "NOTIFICATION",
                isDemo = false
            )
        )
        if (overrideCategory != null && overrideCategory != pending.suggestedCategory) {
            rememberMerchantCategory(pending.merchant, overrideCategory, pending.txType)
        }
        db.pendingNotificationDao().updateStatusAndCategory(pendingId, "RECORDED", category)
        return true
    }

    suspend fun updatePendingNotificationCategory(pendingId: Long, newCategory: String) {
        val pending = db.pendingNotificationDao().getById(pendingId) ?: return
        db.pendingNotificationDao().updateStatusAndCategory(pendingId, pending.status, newCategory)
        rememberMerchantCategory(pending.merchant, newCategory, pending.txType)
    }

    suspend fun dismissPendingNotification(pendingId: Long) {
        db.pendingNotificationDao().updateStatus(pendingId, "DISMISSED")
    }

    // ============================================================
    // Receipt Scan Draft (Groq qwen/qwen3.8-27b via Supabase Edge Function)
    // ============================================================

    suspend fun scanReceiptToDraft(resizedImage: ResizedReceiptImage): Result<ReceiptDraftResult> {
        val p = prefs.preferencesFlow.first()
        val cats = db.categoryDao().getAll().filter { it.type == "EXPENSE" }.map { it.name }
        return supabase.scanReceiptViaEdge(
            accessToken = p.supabaseAccessToken,
            resizedImage = resizedImage,
            categories = cats
        )
    }

    // ============================================================
    // Supabase Cloud Auth & Per-User Sync (NO PIN hashes synced)
    // ============================================================

    suspend fun signUpCloud(email: String, password: String): Result<Unit> {
        return supabase.signUp(email, password).mapCatching { auth ->
            prefs.saveCloudSession(auth.userId, auth.email, auth.accessToken, auth.refreshToken)
            claimOfflineRecordsToUser(auth.userId)
            syncWithCloud().getOrThrow()
        }
    }

    suspend fun signInCloud(email: String, password: String): Result<Unit> {
        return supabase.signIn(email, password).mapCatching { auth ->
            prefs.saveCloudSession(auth.userId, auth.email, auth.accessToken, auth.refreshToken)
            claimOfflineRecordsToUser(auth.userId)
            syncWithCloud().getOrThrow()
        }
    }

    private suspend fun claimOfflineRecordsToUser(userId: String) {
        if (userId.isBlank()) return
        db.withTransaction {
            db.cardDao().claimOfflineCards(userId)
            db.transactionDao().claimOfflineTransactions(userId)
            db.billDao().claimOfflineBills(userId)
        }
    }

    suspend fun syncWithCloud(): Result<Unit> {
        val p = prefs.preferencesFlow.first()
        if (!p.isCloudLoggedIn || !supabase.isConfigured) {
            return Result.failure(IllegalStateException("SUPABASE_AUTH_REQUIRED"))
        }
        val uid = p.supabaseUserId
        val token = p.supabaseAccessToken

        // 1. Push local cards, transactions, bills, merchant rules
        val localCards = db.cardDao().getAllUserCardsForSync(uid)
        supabase.upsertCards(token, uid, localCards).onFailure { return Result.failure(it) }

        val localTxs = db.transactionDao().getAllUserTransactionsForSync(uid)
        supabase.upsertTransactions(token, uid, localTxs).onFailure { return Result.failure(it) }

        val localBills = db.billDao().getAllUserBillsForSync(uid)
        supabase.upsertBills(token, uid, localBills).onFailure { return Result.failure(it) }

        val localRules = db.merchantCategoryRuleDao().getAllForUser(uid)
        supabase.upsertMerchantRules(token, uid, localRules).onFailure { return Result.failure(it) }

        // 2. Pull remote rows and merge using syncUuid + updatedAtMillis + tombstone isDeleted
        val remoteCards = supabase.pullCards(token, uid).getOrElse { return Result.failure(it) }
        val remoteTxs = supabase.pullTransactions(token, uid).getOrElse { return Result.failure(it) }
        val remoteBills = supabase.pullBills(token, uid).getOrElse { return Result.failure(it) }

        db.withTransaction {
            remoteCards.forEach { rc ->
                val existing = db.cardDao().getBySyncUuid(rc.syncUuid)
                if (existing == null) {
                    db.cardDao().insert(rc.copy(id = 0L, userId = uid))
                } else if (rc.updatedAtMillis > existing.updatedAtMillis) {
                    db.cardDao().update(rc.copy(id = existing.id, userId = uid))
                }
            }
            remoteTxs.forEach { rt ->
                val existing = db.transactionDao().getBySyncUuid(rt.syncUuid)
                if (existing == null) {
                    db.transactionDao().insert(rt.copy(id = 0L, userId = uid))
                } else if (rt.updatedAtMillis > existing.updatedAtMillis) {
                    db.transactionDao().update(rt.copy(id = existing.id, userId = uid))
                }
            }
            remoteBills.forEach { rb ->
                val existing = db.billDao().getBySyncUuid(rb.syncUuid)
                if (existing == null) {
                    db.billDao().insert(rb.copy(id = 0L, userId = uid))
                } else if (rb.updatedAtMillis > existing.updatedAtMillis) {
                    db.billDao().update(rb.copy(id = existing.id, userId = uid))
                }
            }
        }

        prefs.setLastSyncMillis(System.currentTimeMillis())
        return Result.success(Unit)
    }

    // ============================================================
    // Preferences & PIN Security
    // ============================================================

    suspend fun completeOfflineAuth(username: String, email: String) =
        prefs.completeOfflineAuth(username, email)

    suspend fun setDemoMode(enabled: Boolean) {
        ensureSeeded()
        if (enabled) db.billInsightDao().resetDemoInsights()
        prefs.setDemoMode(enabled)
    }

    suspend fun toggleHideBalances() = prefs.toggleHideBalances()
    suspend fun setMonthlyBudget(budget: Long) = prefs.setMonthlyBudget(budget)
    suspend fun setMainCurrency(currency: String) = prefs.setMainCurrency(currency)
    suspend fun setAppLanguage(lang: String) = prefs.setAppLanguage(lang)
    suspend fun dismissChecklist() = prefs.dismissChecklist()
    suspend fun setCardDetailsVisible(visible: Boolean) = prefs.setCardDetailsVisible(visible)
    suspend fun setAutoLogBankPayments(enabled: Boolean) = prefs.setAutoLogBankPayments(enabled)
    suspend fun setAiCategorizeEnabled(enabled: Boolean) = prefs.setAiCategorizeEnabled(enabled)
    suspend fun setUsername(username: String) = prefs.setUsername(username)

    suspend fun setPinLock(enabled: Boolean, rawPin: String? = null): Boolean {
        if (!enabled) {
            prefs.setHashedAppLock(enabled = false)
            return true
        }
        if (rawPin == null) return false
        if (PinSecurityManager.validateNewPin(rawPin) != com.abizar.wolfy.data.local.PinValidationError.NONE) {
            return false
        }
        val (hash, salt) = PinSecurityManager.hashPin(rawPin)
        prefs.setHashedAppLock(enabled = true, pinHash = hash, pinSalt = salt)
        return true
    }

    suspend fun verifyPinAttempt(rawPin: String, nowMillis: Long = System.currentTimeMillis()): PinVerifyOutcome {
        val p = prefs.preferencesFlow.first()
        val lockout = PinSecurityManager.lockoutStatus(p.pinFailedAttempts, p.pinLockoutUntilMillis, nowMillis)
        if (lockout.isLockedOut) {
            return PinVerifyOutcome.LockedOut(lockout.remainingSeconds)
        }
        val ok = PinSecurityManager.verifyPin(rawPin, p.appLockPinHash, p.appLockPinSalt)
        if (ok) {
            prefs.recordPinAttemptResult(success = true)
            return PinVerifyOutcome.Success
        } else {
            val (nextFails, lockUntil) = PinSecurityManager.nextStateAfterFailure(p.pinFailedAttempts, nowMillis)
            prefs.recordPinAttemptResult(success = false, nextFailures = nextFails, lockoutUntilMillis = lockUntil)
            return if (lockUntil > nowMillis) {
                val secs = ((lockUntil - nowMillis + 999L) / 1000L).toInt()
                PinVerifyOutcome.LockedOut(secs)
            } else {
                PinVerifyOutcome.WrongPin(remainingAttempts = PinSecurityManager.MAX_FAILED_ATTEMPTS - nextFails)
            }
        }
    }

    suspend fun logOut() = prefs.logOut()

    suspend fun eraseUserData() {
        val p = prefs.preferencesFlow.first()
        val uid = p.supabaseUserId
        db.withTransaction {
            db.cardDao().clearUserCards(uid)
            db.transactionDao().clearUserTransactions(uid)
            db.billDao().clearUserBills(uid)
            db.assetDao().clearUserAssets()
            db.goalDao().clearUserGoals()
        }
        prefs.resetUserPreferences()
    }

    private suspend fun currentActiveUserId(isDemo: Boolean): String {
        if (isDemo) return ""
        return prefs.preferencesFlow.first().supabaseUserId
    }
}

sealed interface PinVerifyOutcome {
    data object Success : PinVerifyOutcome
    data class WrongPin(val remainingAttempts: Int) : PinVerifyOutcome
    data class LockedOut(val remainingSeconds: Int) : PinVerifyOutcome
}
