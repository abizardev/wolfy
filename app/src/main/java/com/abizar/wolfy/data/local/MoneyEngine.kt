package com.abizar.wolfy.data.local

import java.util.Calendar
import kotlin.math.max

/**
 * Pure, deterministic financial calculation engine for Wolfy.
 * Handles Long-precision balances, edits, deletions, pending isolation,
 * self-transfers + admin fees, monthly bill resets, and Overview KPIs.
 */
object MoneyEngine {

    /**
     * Applies (+1) or reverts (-1) a settled transaction's impact on a single card.
     * Pending or deleted transactions have ZERO balance/usage impact.
     */
    fun applyTransactionDeltaToCard(
        card: CardEntity,
        tx: TransactionEntity,
        direction: Int // +1 to apply, -1 to revert
    ): CardEntity {
        if (tx.isPending || tx.isDeleted) return card
        val totalOutflow = tx.amount + tx.adminFee

        val affectsAsSource = tx.cardId == card.id
        val affectsAsDestination = tx.effectiveIsTransfer && tx.destinationCardId == card.id

        if (!affectsAsSource && !affectsAsDestination) return card

        var updated = card

        if (affectsAsSource) {
            updated = if (tx.effectiveIsTransfer || tx.type.equals("EXPENSE", ignoreCase = true)) {
                applyOutflow(updated, totalOutflow, direction)
            } else {
                // INCOME into card
                applyInflow(updated, tx.amount, direction)
            }
        }

        if (affectsAsDestination) {
            // Destination receives principal amount only (admin fee stays an expense on source)
            updated = applyInflow(updated, tx.amount, direction)
        }

        if (direction > 0) {
            updated = updated.copy(usageCount = updated.usageCount + 1)
        } else {
            updated = updated.copy(usageCount = (updated.usageCount - 1).coerceAtLeast(0))
        }

        return updated.copy(updatedAtMillis = System.currentTimeMillis())
    }

    private fun applyOutflow(card: CardEntity, amount: Long, direction: Int): CardEntity {
        return if (card.isCreditLike) {
            val nextUsed = (card.usedAmount + direction * amount).coerceAtLeast(0L)
            card.copy(
                usedAmount = nextUsed,
                isPaidThisMonth = if (direction > 0 && amount > 0L) false else card.isPaidThisMonth
            )
        } else {
            val nextBalance = (card.balanceOrLimit - direction * amount).coerceAtLeast(0L)
            val nextUsed = (card.usedAmount + direction * amount).coerceAtLeast(0L)
            card.copy(
                balanceOrLimit = nextBalance,
                usedAmount = nextUsed
            )
        }
    }

    private fun applyInflow(card: CardEntity, amount: Long, direction: Int): CardEntity {
        return if (card.isCreditLike) {
            val nextUsed = (card.usedAmount - direction * amount).coerceAtLeast(0L)
            card.copy(usedAmount = nextUsed)
        } else {
            val nextBalance = (card.balanceOrLimit + direction * amount).coerceAtLeast(0L)
            card.copy(balanceOrLimit = nextBalance)
        }
    }

    /**
     * How much a transaction contributes to real EXPENSE totals.
     * - Pending / deleted / excluded -> 0
     * - Self-transfer -> ONLY adminFee (transfer principal does NOT count as spending!)
     * - Regular EXPENSE -> amount + adminFee
     */
    fun expenseContribution(tx: TransactionEntity): Long {
        if (tx.isDeleted || tx.isPending || tx.excludeFromMonthlyReports) return 0L
        if (tx.effectiveIsTransfer) return tx.adminFee.coerceAtLeast(0L)
        return if (tx.type.equals("EXPENSE", ignoreCase = true)) {
            (tx.amount + tx.adminFee).coerceAtLeast(0L)
        } else {
            0L
        }
    }

    /**
     * How much a transaction contributes to real INCOME totals.
     * - Pending / deleted / excluded / self-transfer -> 0
     * - INCOME -> amount
     */
    fun incomeContribution(tx: TransactionEntity): Long {
        if (tx.isDeleted || tx.isPending || tx.excludeFromMonthlyReports || tx.effectiveIsTransfer) return 0L
        return if (tx.type.equals("INCOME", ignoreCase = true)) tx.amount.coerceAtLeast(0L) else 0L
    }

    fun currentMonthKey(nowMillis: Long = System.currentTimeMillis()): String {
        val c = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH) + 1
        return "%04d-%02d".format(year, month)
    }

    /**
     * Resets bill paid flags automatically when a new month starts.
     */
    fun rollOverBillIfNewMonth(
        bill: BillEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): BillEntity {
        val currentKey = currentMonthKey(nowMillis)
        if (!bill.isPaidThisMonth) return bill
        if (bill.lastPaidMonthKey.isBlank() || bill.lastPaidMonthKey == currentKey) {
            return bill
        }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayDay = cal.get(Calendar.DAY_OF_MONTH)
        return bill.copy(
            isPaidThisMonth = false,
            isOverdue = bill.dueDay < todayDay,
            updatedAtMillis = nowMillis
        )
    }

    /**
     * Computes Daily Average spending = Total month expense / elapsed days in that month.
     * If viewing the current month, divides by today's day of month (min 1).
     * If viewing a past month, divides by total days in that month.
     */
    fun calculateDailyAverage(
        monthExpenseTotal: Long,
        targetYear: Int,
        targetMonthZeroBased: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        if (monthExpenseTotal <= 0L) return 0L
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val curYear = now.get(Calendar.YEAR)
        val curMonth = now.get(Calendar.MONTH)

        val elapsedDays = when {
            targetYear == curYear && targetMonthZeroBased == curMonth -> {
                now.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
            }
            targetYear > curYear || (targetYear == curYear && targetMonthZeroBased > curMonth) -> 1
            else -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, targetYear)
                    set(Calendar.MONTH, targetMonthZeroBased)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
            }
        }
        return monthExpenseTotal / elapsedDays.toLong()
    }

    fun calculateRemainingDailyLimit(
        monthlyBudget: Long,
        monthSpent: Long,
        targetYear: Int,
        targetMonthZeroBased: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        if (monthlyBudget <= 0L) return 0L
        val remaining = (monthlyBudget - monthSpent).coerceAtLeast(0L)
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, targetYear)
            set(Calendar.MONTH, targetMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val totalDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        val remainingDays = if (now.get(Calendar.YEAR) == targetYear && now.get(Calendar.MONTH) == targetMonthZeroBased) {
            max(1, totalDaysInMonth - now.get(Calendar.DAY_OF_MONTH) + 1)
        } else {
            totalDaysInMonth
        }
        return remaining / remainingDays.toLong()
    }
}
