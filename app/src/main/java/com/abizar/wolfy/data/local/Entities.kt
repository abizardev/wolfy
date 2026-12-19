package com.abizar.wolfy.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bankName: String,
    val productName: String = "",
    val cardType: String = "DEBIT", // CREDIT, DEBIT, EWALLET, PAYLATER, LOAN, CASH
    val currency: String = "IDR",
    val balanceOrLimit: Long = 0L, // Credit/PayLater/Loan: total limit; Debit/Cash/E-wallet: current balance
    val usedAmount: Long = 0L, // Credit/PayLater/Loan: charges used; Debit: spent tracker
    val installmentsAmount: Long = 0L, // Credit installments portion
    val designPreset: String = "MIDNIGHT",
    val accentHex: Long = 0xFF1F2A3E,
    val customPhotoUri: String? = null,
    val dueDay: Int = 22,
    val isPaidThisMonth: Boolean = true,
    val sortOrder: Int = 0,
    val usageCount: Int = 0,
    val isDemo: Boolean = false,
    val syncUuid: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    val isCreditLike: Boolean
        get() = cardType == "CREDIT" || cardType == "PAYLATER" || cardType == "LOAN"

    val totalUsed: Long
        get() = usedAmount + installmentsAmount

    val remainingAmount: Long
        get() = if (isCreditLike) (balanceOrLimit - totalUsed).coerceAtLeast(0L) else balanceOrLimit

    val usedPercent: Int
        get() = if (balanceOrLimit > 0L) ((totalUsed * 100L) / balanceOrLimit).toInt().coerceIn(0, 100) else 0
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String = "EXPENSE", // EXPENSE, INCOME, TRANSFER
    val amount: Long,
    val currency: String = "IDR",
    val description: String = "",
    val cardId: Long? = null,
    val cardName: String = "Cash / other",
    val category: String = "Foods",
    val timestampMillis: Long = System.currentTimeMillis(),
    val repeatInterval: String = "None", // None, Daily, Weekly, Monthly, Yearly
    val isPending: Boolean = false,
    val adminFee: Long = 0L,
    val isReimbursed: Boolean = false,
    val isReimbursable: Boolean = false,
    val tags: String = "",
    val excludeFromMonthlyReports: Boolean = false,
    val isDemo: Boolean = false,
    val syncUuid: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val isTransfer: Boolean = false,
    val destinationCardId: Long? = null,
    val destinationCardName: String = "",
    val receiptRemotePath: String? = null,
    val aiConfidence: Float? = null,
    val source: String = "MANUAL", // MANUAL, NOTIFICATION, RECEIPT_SCAN, QUICK_LOG
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    val effectiveIsTransfer: Boolean
        get() = isTransfer || type.equals("TRANSFER", ignoreCase = true)
}

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Long,
    val currency: String = "IDR",
    val frequency: String = "Monthly", // Monthly, Weekly, Yearly
    val dueDay: Int = 5,
    val startMonthLabel: String = "Dec 2026",
    val category: String = "Household",
    val cardId: Long? = null,
    val cardName: String = "BCA Prioritas Debit",
    val autoDebit: Boolean = false,
    val platform: String = "",
    val notes: String = "",
    val isPaidThisMonth: Boolean = false,
    val isOverdue: Boolean = false,
    val iconKey: String = "bolt",
    val colorHex: Long = 0xFF2B6CB0,
    val isDemo: Boolean = false,
    val syncUuid: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val lastPaidMonthKey: String = "", // YYYY-MM when last marked paid
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Savings",
    val accountGroup: String = "Savings",
    val value: Long,
    val costBasis: Long = 0L,
    val realizedPnL: Long = 0L,
    val currency: String = "IDR",
    val valuationMode: String = "MANUAL",
    val isLiquid: Boolean = true,
    val isLiability: Boolean = false,
    val notes: String = "",
    val updatedLabel: String = "today 02:00",
    val colorHex: Long = 0xFF605796,
    val isDemo: Boolean = false
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subtitle: String = "Manual",
    val savedAmount: Long = 0L,
    val targetAmount: Long = 10_000_000L,
    val addedThisMonth: Long = 0L,
    val targetDateLabel: String = "Dec 2027",
    val iconKey: String = "target",
    val colorHex: Long = 0xFF9B375F,
    val isCompleted: Boolean = false,
    val isDemo: Boolean = false
) {
    val progressPercent: Int
        get() = if (targetAmount > 0L) ((savedAmount * 100L) / targetAmount).toInt().coerceIn(0, 100) else 0
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = "EXPENSE", // EXPENSE, INCOME, ASSET
    val iconKey: String = "restaurant",
    val colorHex: Long = 0xFF141414,
    val isDefault: Boolean = true
)

@Entity(tableName = "bill_insights")
data class BillInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String, // RECURRING_SUGGESTION, AMOUNT_UP, AMOUNT_DOWN
    val title: String,
    val subtitle: String,
    val targetBillName: String,
    val suggestedAmount: Long,
    val suggestedCategory: String = "Household",
    val isDismissed: Boolean = false,
    val isDemo: Boolean = false
)

@Entity(tableName = "merchant_category_rules")
data class MerchantCategoryRuleEntity(
    @PrimaryKey val merchantKey: String, // lowercase trimmed merchant identifier
    val displayName: String,
    val category: String,
    val txType: String = "EXPENSE",
    val userId: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_dedup")
data class NotificationDedupEntity(
    @PrimaryKey val dedupHash: String,
    val sourceApp: String,
    val merchant: String,
    val amount: Long?,
    val dateKey: String, // YYYY-MM-DD
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "pending_notifications")
data class PendingNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dedupHash: String,
    val sourceApp: String,
    val packageName: String,
    val rawTitle: String,
    val rawText: String,
    val merchant: String,
    val amount: Long? = null,
    val isAmountHidden: Boolean = false,
    val txType: String = "EXPENSE", // EXPENSE, INCOME, TRANSFER
    val suggestedCategory: String = "Foods",
    val matchedCardId: Long? = null,
    val status: String = "PENDING", // PENDING, RECORDED, DISMISSED
    val timestampMillis: Long = System.currentTimeMillis()
)
