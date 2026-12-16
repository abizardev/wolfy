package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bankName: String,
    val productName: String = "",
    val cardType: String = "DEBIT", // CREDIT, DEBIT, EWALLET, PAYLATER, LOAN, CASH
    val currency: String = "IDR",
    val balanceOrLimit: Long = 0L, // For Credit/PayLater/Loan: total limit; For Debit/Cash/E-wallet: current balance
    val usedAmount: Long = 0L, // For Credit/PayLater/Loan: charges used; For Debit: spent this month
    val installmentsAmount: Long = 0L, // Credit installments portion
    val designPreset: String = "MIDNIGHT", // MIDNIGHT, GRAPHITE, OBSIDIAN, BRONZE, EMERALD_CASH, BCA_BLACK, DBS_FRESH, DANAMON, OCBC_PREMIER, BRI_PRIORITAS, MANDIRI_BONVOY, MANDIRI_PRIORITAS, AMEX_BLUE, AMEX_GOLD, AMEX_PLATINUM, APPLE_RAINBOW, APPLE_TITANIUM, BOA_CRIMSON
    val accentHex: Long = 0xFF1F2A3E,
    val customPhotoUri: String? = null,
    val dueDay: Int = 22,
    val isPaidThisMonth: Boolean = true,
    val sortOrder: Int = 0,
    val usageCount: Int = 0,
    val isDemo: Boolean = false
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
    val type: String = "EXPENSE", // EXPENSE, INCOME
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
    val isDemo: Boolean = false
)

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
    val isDemo: Boolean = false
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Savings", // Cash, Savings, Investment, Stock, Bonds, Property, Vehicle, Receivables, Mortgage, Installment
    val accountGroup: String = "Savings", // Savings, Investment, Ajaib, Stockbit, Bonds, Cash, Property, Vehicle
    val value: Long,
    val costBasis: Long = 0L,
    val realizedPnL: Long = 0L,
    val currency: String = "IDR",
    val valuationMode: String = "MANUAL", // MANUAL, MARKET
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
    val colorHex: Long = 0xFFE69F00,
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
