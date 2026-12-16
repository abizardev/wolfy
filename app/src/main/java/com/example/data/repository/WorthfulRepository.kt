package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AssetEntity
import com.example.data.local.BillEntity
import com.example.data.local.BillInsightEntity
import com.example.data.local.CardEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.GoalEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class WorthfulRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesManager
) {
    val preferences: Flow<UserPreferences> = prefs.preferencesFlow

    private val isDemoFlow: Flow<Boolean> = prefs.preferencesFlow.map { it.isDemoMode }

    val cards: Flow<List<CardEntity>> = isDemoFlow.flatMapLatest { isDemo ->
        db.cardDao().observeCards(isDemo)
    }

    val transactions: Flow<List<TransactionEntity>> = isDemoFlow.flatMapLatest { isDemo ->
        db.transactionDao().observeTransactions(isDemo)
    }

    val bills: Flow<List<BillEntity>> = isDemoFlow.flatMapLatest { isDemo ->
        db.billDao().observeBills(isDemo)
    }

    val assets: Flow<List<AssetEntity>> = isDemoFlow.flatMapLatest { isDemo ->
        db.assetDao().observeAssets(isDemo)
    }

    val goals: Flow<List<GoalEntity>> = isDemoFlow.flatMapLatest { isDemo ->
        db.goalDao().observeGoals(isDemo)
    }

    val billInsights: Flow<List<BillInsightEntity>> = isDemoFlow.flatMapLatest { isDemo ->
        db.billInsightDao().observeActive(isDemo)
    }

    val categories: Flow<List<CategoryEntity>> = db.categoryDao().observeAll()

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
        if (db.assetDao().countAssets(isDemo = true) == 0) {
            db.assetDao().insertAll(DemoDataSeeder.demoAssets())
        }
        if (db.goalDao().countGoals(isDemo = true) == 0) {
            db.goalDao().insertAll(DemoDataSeeder.demoGoals())
        }
    }

    // Cards
    suspend fun addCard(card: CardEntity): Long = db.cardDao().insert(card)
    suspend fun updateCard(card: CardEntity) = db.cardDao().update(card)
    suspend fun deleteCard(id: Long) = db.cardDao().deleteById(id)

    suspend fun markCardStatementPaid(card: CardEntity) {
        db.cardDao().update(
            card.copy(
                usedAmount = if (card.isCreditLike) 0L else card.usedAmount,
                isPaidThisMonth = true
            )
        )
    }

    // Transactions (auto-adjust linked card balance or credit usage)
    suspend fun addTransaction(tx: TransactionEntity) {
        db.transactionDao().insert(tx)
        if (!tx.isDemo) {
            prefs.incrementStreak()
        }
        val cardId = tx.cardId ?: return
        val card = db.cardDao().getById(cardId) ?: return
        val totalImpact = tx.amount + tx.adminFee
        val updatedCard = if (card.isCreditLike) {
            if (tx.type == "EXPENSE") {
                card.copy(
                    usedAmount = card.usedAmount + totalImpact,
                    usageCount = card.usageCount + 1,
                    isPaidThisMonth = false
                )
            } else {
                card.copy(
                    usedAmount = (card.usedAmount - totalImpact).coerceAtLeast(0L),
                    usageCount = card.usageCount + 1
                )
            }
        } else {
            if (tx.type == "EXPENSE") {
                card.copy(
                    balanceOrLimit = (card.balanceOrLimit - totalImpact).coerceAtLeast(0L),
                    usedAmount = card.usedAmount + totalImpact,
                    usageCount = card.usageCount + 1
                )
            } else {
                card.copy(
                    balanceOrLimit = card.balanceOrLimit + totalImpact,
                    usageCount = card.usageCount + 1
                )
            }
        }
        db.cardDao().update(updatedCard)
    }

    suspend fun updateTransaction(tx: TransactionEntity) = db.transactionDao().update(tx)
    suspend fun deleteTransaction(id: Long) = db.transactionDao().deleteById(id)

    // Bills
    suspend fun addBill(bill: BillEntity): Long = db.billDao().insert(bill)
    suspend fun addBills(bills: List<BillEntity>) = db.billDao().insertAll(bills)
    suspend fun updateBill(bill: BillEntity) = db.billDao().update(bill)
    suspend fun deleteBill(id: Long) = db.billDao().deleteById(id)

    suspend fun toggleBillPaid(bill: BillEntity) {
        db.billDao().update(
            bill.copy(
                isPaidThisMonth = !bill.isPaidThisMonth,
                isOverdue = if (!bill.isPaidThisMonth) false else bill.isOverdue
            )
        )
    }

    // Bill Insights
    suspend fun acceptBillInsight(insight: BillInsightEntity) {
        if (insight.kind == "RECURRING_SUGGESTION") {
            db.billDao().insert(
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
                db.billDao().update(existing.copy(amount = insight.suggestedAmount))
            }
        }
        db.billInsightDao().dismiss(insight.id)
    }

    suspend fun dismissBillInsight(id: Long) = db.billInsightDao().dismiss(id)

    // Assets
    suspend fun addAsset(asset: AssetEntity): Long = db.assetDao().insert(asset)
    suspend fun updateAsset(asset: AssetEntity) = db.assetDao().update(asset)
    suspend fun deleteAsset(id: Long) = db.assetDao().deleteById(id)

    // Goals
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

    // Categories
    suspend fun addCategory(category: CategoryEntity): Long = db.categoryDao().insert(category)
    suspend fun deleteCategory(id: Long) = db.categoryDao().deleteById(id)

    // Preferences & Account actions
    suspend fun completeAuth(username: String, email: String) = prefs.completeAuth(username, email)
    suspend fun completeOnboarding(
        currency: String,
        reminderDays: Int,
        remindersEnabled: Boolean,
        loggingMode: String
    ) = prefs.completeOnboarding(currency, reminderDays, remindersEnabled, loggingMode)

    suspend fun setDemoMode(enabled: Boolean) {
        ensureSeeded()
        if (enabled) db.billInsightDao().resetDemoInsights()
        prefs.setDemoMode(enabled)
    }

    suspend fun toggleHideBalances() = prefs.toggleHideBalances()
    suspend fun setMonthlyBudget(budget: Long) = prefs.setMonthlyBudget(budget)
    suspend fun setMainCurrency(currency: String) = prefs.setMainCurrency(currency)
    suspend fun dismissChecklist() = prefs.dismissChecklist()
    suspend fun dismissBankPromo() = prefs.dismissBankPromo()
    suspend fun setCardDetailsVisible(visible: Boolean) = prefs.setCardDetailsVisible(visible)
    suspend fun setAutoLogBankPayments(enabled: Boolean) = prefs.setAutoLogBankPayments(enabled)
    suspend fun setAppLock(enabled: Boolean, pin: String? = null, method: String? = null) =
        prefs.setAppLock(enabled, pin, method)

    suspend fun setUsername(username: String) = prefs.setUsername(username)
    suspend fun setEmailVerified(verified: Boolean) = prefs.setEmailVerified(verified)
    suspend fun setTwoStepEnabled(enabled: Boolean) = prefs.setTwoStepEnabled(enabled)
    suspend fun setPartnerCode(code: String) = prefs.setPartnerCode(code)
    suspend fun replayOnboarding() = prefs.replayOnboarding()
    suspend fun logOut() = prefs.logOut()

    suspend fun eraseUserData() {
        db.cardDao().clearUserCards()
        db.transactionDao().clearUserTransactions()
        db.billDao().clearUserBills()
        db.assetDao().clearUserAssets()
        db.goalDao().clearUserGoals()
        prefs.resetUserPreferences()
    }
}
