package com.abizar.wolfy

import com.abizar.wolfy.data.export.ReportExporter
import com.abizar.wolfy.data.local.BillEntity
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.MoneyEngine
import com.abizar.wolfy.data.local.PinLockoutStatus
import com.abizar.wolfy.data.local.PinSecurityManager
import com.abizar.wolfy.data.local.PinValidationError
import com.abizar.wolfy.data.local.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class MoneyEngineAndSyncTest {

    @Test
    fun `debit card expense apply and revert restores exact balance`() {
        val card = CardEntity(
            id = 1L,
            bankName = "BCA",
            cardType = "DEBIT",
            balanceOrLimit = 5_000_000L,
            usedAmount = 0L,
            usageCount = 2
        )
        val tx = TransactionEntity(
            id = 10L,
            type = "EXPENSE",
            amount = 250_000L,
            adminFee = 2_500L,
            cardId = 1L,
            isPending = false
        )

        val afterApply = MoneyEngine.applyTransactionDeltaToCard(card, tx, +1)
        assertEquals(4_747_500L, afterApply.balanceOrLimit)
        assertEquals(252_500L, afterApply.usedAmount)
        assertEquals(3, afterApply.usageCount)

        val afterRevert = MoneyEngine.applyTransactionDeltaToCard(afterApply, tx, -1)
        assertEquals(5_000_000L, afterRevert.balanceOrLimit)
        assertEquals(0L, afterRevert.usedAmount)
        assertEquals(2, afterRevert.usageCount)
    }

    @Test
    fun `credit card expense and payment adjust usedAmount accurately`() {
        val credit = CardEntity(
            id = 2L,
            bankName = "Mandiri",
            cardType = "CREDIT",
            balanceOrLimit = 20_000_000L,
            usedAmount = 1_000_000L,
            isPaidThisMonth = true
        )
        val expense = TransactionEntity(
            id = 11L,
            type = "EXPENSE",
            amount = 500_000L,
            cardId = 2L
        )
        val afterSpend = MoneyEngine.applyTransactionDeltaToCard(credit, expense, +1)
        assertEquals(1_500_000L, afterSpend.usedAmount)
        assertFalse(afterSpend.isPaidThisMonth)

        val afterRevert = MoneyEngine.applyTransactionDeltaToCard(afterSpend, expense, -1)
        assertEquals(1_000_000L, afterRevert.usedAmount)
    }

    @Test
    fun `pending and deleted transactions have zero balance and report impact`() {
        val card = CardEntity(id = 3L, bankName = "GoPay", cardType = "EWALLET", balanceOrLimit = 300_000L)
        val pendingTx = TransactionEntity(
            id = 12L,
            type = "EXPENSE",
            amount = 100_000L,
            cardId = 3L,
            isPending = true
        )
        val deletedTx = pendingTx.copy(isPending = false, isDeleted = true)

        assertEquals(300_000L, MoneyEngine.applyTransactionDeltaToCard(card, pendingTx, +1).balanceOrLimit)
        assertEquals(300_000L, MoneyEngine.applyTransactionDeltaToCard(card, deletedTx, +1).balanceOrLimit)
        assertEquals(0L, MoneyEngine.expenseContribution(pendingTx))
        assertEquals(0L, MoneyEngine.expenseContribution(deletedTx))
    }

    @Test
    fun `self transfer excludes principal from spending and charges adminFee on source`() {
        val source = CardEntity(id = 1L, bankName = "BCA", cardType = "DEBIT", balanceOrLimit = 2_000_000L)
        val dest = CardEntity(id = 2L, bankName = "GoPay", cardType = "EWALLET", balanceOrLimit = 100_000L)
        val transfer = TransactionEntity(
            id = 20L,
            type = "TRANSFER",
            amount = 500_000L,
            adminFee = 2_500L,
            cardId = 1L,
            isTransfer = true,
            destinationCardId = 2L
        )

        val nextSource = MoneyEngine.applyTransactionDeltaToCard(source, transfer, +1)
        val nextDest = MoneyEngine.applyTransactionDeltaToCard(dest, transfer, +1)

        assertEquals(1_497_500L, nextSource.balanceOrLimit)
        assertEquals(600_000L, nextDest.balanceOrLimit)
        assertEquals(2_500L, MoneyEngine.expenseContribution(transfer))
        assertEquals(0L, MoneyEngine.incomeContribution(transfer))
    }

    @Test
    fun `monthly bill resets isPaidThisMonth when new month starts`() {
        val novMillis = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 15, 10, 0, 0)
        }.timeInMillis
        val decMillis = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 10, 0, 0)
        }.timeInMillis

        val bill = BillEntity(
            id = 5L,
            name = "Biznet",
            amount = 375_000L,
            dueDay = 5,
            isPaidThisMonth = true,
            lastPaidMonthKey = "2026-11"
        )

        val sameMonth = MoneyEngine.rollOverBillIfNewMonth(bill, novMillis)
        assertTrue(sameMonth.isPaidThisMonth)

        val nextMonth = MoneyEngine.rollOverBillIfNewMonth(bill, decMillis)
        assertFalse(nextMonth.isPaidThisMonth)
        assertTrue(nextMonth.isOverdue)
    }

    @Test
    fun `daily average and remaining daily limit calculations are deterministic`() {
        val nowMillis = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 12, 0, 0)
        }.timeInMillis

        val dailyAvg = MoneyEngine.calculateDailyAverage(1_000_000L, 2026, Calendar.DECEMBER, nowMillis)
        assertEquals(100_000L, dailyAvg)

        // Dec has 31 days; on Dec 10 remaining days inclusive = 22
        val remLimit = MoneyEngine.calculateRemainingDailyLimit(3_200_000L, 1_000_000L, 2026, Calendar.DECEMBER, nowMillis)
        assertEquals(100_000L, remLimit)
    }

    @Test
    fun `pin validation allows 111111 rejects 123456 and enforces 5-attempt lockout`() {
        assertEquals(PinValidationError.NONE, PinSecurityManager.validateNewPin("111111"))
        assertEquals(PinValidationError.NONE, PinSecurityManager.validateNewPin("849203"))
        assertEquals(PinValidationError.SEQUENTIAL_123456, PinSecurityManager.validateNewPin("123456"))
        assertEquals(PinValidationError.NOT_SIX_DIGITS, PinSecurityManager.validateNewPin("12345"))
        assertEquals(PinValidationError.NOT_SIX_DIGITS, PinSecurityManager.validateNewPin("12ab56"))

        var failures = 0
        var lockUntil = 0L
        val t0 = 1_700_000_000_000L
        repeat(4) {
            val (nextF, until) = PinSecurityManager.nextStateAfterFailure(failures, t0)
            failures = nextF
            lockUntil = until
            assertEquals(0L, lockUntil)
        }
        val (resetFailures, triggeredLockUntil) = PinSecurityManager.nextStateAfterFailure(failures, t0)
        assertEquals(0, resetFailures)
        assertEquals(t0 + PinSecurityManager.LOCKOUT_DURATION_MS, triggeredLockUntil)

        val status: PinLockoutStatus = PinSecurityManager.lockoutStatus(0, triggeredLockUntil, t0 + 5_000L)
        assertTrue(status.isLockedOut)
        assertEquals(25, status.remainingSeconds)
    }

    @Test
    fun `csv exporter builds utf8 bom header and escapes quotes`() {
        val txs = listOf(
            TransactionEntity(
                id = 1L,
                type = "EXPENSE",
                amount = 45_000L,
                currency = "IDR",
                description = "Kopi \"Tuku\"",
                category = "Foods",
                cardName = "GoPay",
                timestampMillis = 1_700_000_000_000L,
                source = "NOTIFICATION"
            )
        )
        val csv = ReportExporter.buildCsvContent(txs, "IDR")
        assertTrue(csv.startsWith("\uFEFFDate,Type,Description"))
        assertTrue(csv.contains("\"Kopi \"\"Tuku\"\"\""))
        assertTrue(csv.contains("45000"))
    }
}
