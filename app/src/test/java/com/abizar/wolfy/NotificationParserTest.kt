package com.abizar.wolfy

import com.abizar.wolfy.data.local.NotificationParseResult
import com.abizar.wolfy.data.local.NotificationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationParserTest {

    @Test
    fun `parser recognizes all 26 Indonesian bank and e-wallet apps`() {
        assertEquals(26, NotificationParser.SUPPORTED_APPS.size)
        val requiredSamples = listOf(
            "id.co.bri.brimo" to "BRImo",
            "com.gojek.app" to "GoPay",
            "id.dana" to "DANA",
            "ovo.id" to "OVO",
            "com.bca.mobile" to "BCA",
            "id.co.bni.mobile" to "BNI",
            "id.bmri.livin" to "Livin' by Mandiri",
            "com.btpn.dc" to "Jenius",
            "com.jago.digitalbanking" to "Bank Jago",
            "com.shopeepay.id" to "ShopeePay",
            "com.telkom.mwallet" to "LinkAja",
            "com.finaccel.android" to "Kredivo",
            "io.silvrr.installment" to "Akulaku",
            "id.flip" to "Flip",
            "id.co.bankbkemobile.digitalbank" to "SeaBank",
            "com.bcadigital.blu" to "blu",
            "com.allobank.app" to "Allo Bank",
            "com.bnc.finance" to "Neo",
            "id.co.krom.bank" to "Krom",
            "id.bni.wondr" to "wondr",
            "id.co.btn.bale" to "bale BTN",
            "id.co.bankbsi.byond" to "BYOND",
            "com.bsm.activity2" to "BSI",
            "id.co.cimbniaga.mobile.android" to "OCTO",
            "net.myinfosys.PermataMobileX" to "Permata",
            "com.ocbcnisp.onemobileapp" to "OCBC"
        )
        requiredSamples.forEach { (pkg, expectedName) ->
            val matched = NotificationParser.matchSupportedApp(pkg)
            assertEquals("Package $pkg mismatch", expectedName, matched?.canonicalName)
        }
    }

    @Test
    fun `otp promo bill reminder and login notifications are silenced`() {
        val otp = NotificationParser.parseNotification(
            packageName = "com.bca.mobile",
            title = "BCA Mobile",
            text = "Kode OTP rahasia 884122. Jangan bagikan kode verifikasi ini."
        )
        assertTrue(otp is NotificationParseResult.Ignored)

        val promo = NotificationParser.parseNotification(
            packageName = "id.dana",
            title = "DANA Promo Spesial",
            text = "Serbu cashback 50% dan diskon voucher hari ini!"
        )
        assertTrue(promo is NotificationParseResult.Ignored)

        val reminder = NotificationParser.parseNotification(
            packageName = "com.finaccel.android",
            title = "Pengingat Tagihan Kredivo",
            text = "Tagihan kamu akan jatuh tempo besok, segera bayar."
        )
        assertTrue(reminder is NotificationParseResult.Ignored)

        val login = NotificationParser.parseNotification(
            packageName = "id.bmri.livin",
            title = "Keamanan Akun",
            text = "Login berhasil dari perangkat baru pada pukul 10:12."
        )
        assertTrue(login is NotificationParseResult.Ignored)
    }

    @Test
    fun `real QRIS debit and incoming transfer notifications extract merchant amount and type`() {
        val expenseRes = NotificationParser.parseNotification(
            packageName = "com.bca.mobile",
            title = "BCA Mobile",
            text = "Pembayaran QRIS berhasil di Kopi Kenangan sebesar Rp28.500 pada 12:30",
            timestampMillis = 1_700_000_000_000L
        )
        assertTrue(expenseRes is NotificationParseResult.TransactionDetected)
        val exp = expenseRes as NotificationParseResult.TransactionDetected
        assertEquals("BCA", exp.sourceApp)
        assertEquals(28_500L, exp.amount)
        assertFalse(exp.isAmountHidden)
        assertEquals("EXPENSE", exp.txType)
        assertEquals("Foods", exp.suggestedCategory)
        assertTrue(exp.merchant.contains("Kopi Kenangan", ignoreCase = true))

        val incomeRes = NotificationParser.parseNotification(
            packageName = "id.co.bankbkemobile.digitalbank",
            title = "SeaBank",
            text = "Uang masuk berhasil diterima dari Budi Santoso senilai Rp1.250.000",
            timestampMillis = 1_700_000_000_000L
        )
        assertTrue(incomeRes is NotificationParseResult.TransactionDetected)
        val inc = incomeRes as NotificationParseResult.TransactionDetected
        assertEquals("SeaBank", inc.sourceApp)
        assertEquals(1_250_000L, inc.amount)
        assertEquals("INCOME", inc.txType)
    }

    @Test
    fun `hidden amount notification sets isAmountHidden true and null amount`() {
        val hiddenRes = NotificationParser.parseNotification(
            packageName = "id.co.bri.brimo",
            title = "BRImo",
            text = "Pembayaran berhasil di Indomaret sebesar Rp***",
            timestampMillis = 1_700_000_000_000L
        )
        assertTrue(hiddenRes is NotificationParseResult.TransactionDetected)
        val detected = hiddenRes as NotificationParseResult.TransactionDetected
        assertTrue(detected.isAmountHidden)
        assertNull(detected.amount)
    }

    @Test
    fun `dedup hash ignores timestamp minutes on same day and changes next day`() {
        val day1a = NotificationParser.parseNotification(
            packageName = "id.dana",
            title = "DANA",
            text = "Pembayaran berhasil di Alfamart sebesar Rp15.000 pada 09:10",
            timestampMillis = 1_700_000_000_000L
        ) as NotificationParseResult.TransactionDetected

        val day1b = NotificationParser.parseNotification(
            packageName = "id.dana",
            title = "DANA",
            text = "Pembayaran berhasil di Alfamart sebesar Rp15.000 pada 09:11",
            timestampMillis = 1_700_000_060_000L
        ) as NotificationParseResult.TransactionDetected

        val day2 = NotificationParser.parseNotification(
            packageName = "id.dana",
            title = "DANA",
            text = "Pembayaran berhasil di Alfamart sebesar Rp15.000 pada 09:10",
            timestampMillis = 1_700_086_400_000L
        ) as NotificationParseResult.TransactionDetected

        assertEquals(day1a.dedupHash, day1b.dedupHash)
        assertTrue(day1a.dedupHash != day2.dedupHash)
    }
}
