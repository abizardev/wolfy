package com.abizar.wolfy

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.PinSecurityManager
import com.abizar.wolfy.data.local.PreferencesManager
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.data.local.WolfyDatabase
import com.abizar.wolfy.data.repository.WolfyRepository
import com.abizar.wolfy.ui.components.WolfyIphonePinPad
import com.abizar.wolfy.ui.screens.AuthWelcomeScreen
import com.abizar.wolfy.ui.theme.WolfyTheme
import com.abizar.wolfy.ui.viewmodel.CloudAuthState
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WolfyRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: WolfyDatabase
    private lateinit var repository: WolfyRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, WolfyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = WolfyRepository(db = db, prefs = PreferencesManager(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app identity and resources use Wolfy and com abizar wolfy`() {
        assertEquals("Wolfy", context.getString(R.string.app_name))
        assertEquals("com.abizar.wolfy", context.packageName)
    }

    @Test
    fun `pin hashing and salted verification work roundtrip without backdoor`() {
        val (hash, salt) = PinSecurityManager.hashPin("111111")
        assertTrue(PinSecurityManager.verifyPin("111111", hash, salt))
        assertFalse(PinSecurityManager.verifyPin("123456", hash, salt))
        assertFalse(PinSecurityManager.verifyPin("000000", hash, salt))
    }

    @Test
    fun `repository transaction edit and delete atomically update and restore card balance`() = runBlocking {
        val bcaId = repository.addCard(
            CardEntity(
                bankName = "BCA",
                productName = "Tahapan",
                cardType = "DEBIT",
                balanceOrLimit = 1_000_000L
            )
        )
        val gopayId = repository.addCard(
            CardEntity(
                bankName = "GoPay",
                productName = "Wallet",
                cardType = "EWALLET",
                balanceOrLimit = 200_000L
            )
        )

        val txId = repository.addTransaction(
            TransactionEntity(
                type = "EXPENSE",
                amount = 150_000L,
                description = "Makan Siang",
                cardId = bcaId,
                cardName = "BCA"
            )
        )
        assertEquals(850_000L, db.cardDao().getById(bcaId)!!.balanceOrLimit)

        // Edit transaction amount from 150k -> 300k
        val savedTx = db.transactionDao().getById(txId)!!
        repository.updateTransaction(savedTx.copy(amount = 300_000L))
        assertEquals(700_000L, db.cardDao().getById(bcaId)!!.balanceOrLimit)

        // Delete transaction -> balance reverts to 1,000,000
        repository.deleteTransaction(txId)
        assertEquals(1_000_000L, db.cardDao().getById(bcaId)!!.balanceOrLimit)

        // Self-transfer 250k + 2.5k admin fee from BCA -> GoPay
        val transferId = repository.addTransaction(
            TransactionEntity(
                type = "TRANSFER",
                isTransfer = true,
                amount = 250_000L,
                adminFee = 2_500L,
                cardId = bcaId,
                cardName = "BCA",
                destinationCardId = gopayId,
                destinationCardName = "GoPay"
            )
        )
        assertEquals(747_500L, db.cardDao().getById(bcaId)!!.balanceOrLimit)
        assertEquals(450_000L, db.cardDao().getById(gopayId)!!.balanceOrLimit)

        // Delete self-transfer -> both wallets revert
        repository.deleteTransaction(transferId)
        assertEquals(1_000_000L, db.cardDao().getById(bcaId)!!.balanceOrLimit)
        assertEquals(200_000L, db.cardDao().getById(gopayId)!!.balanceOrLimit)
    }

    @Test
    fun `welcome screen exposes cloud auth offline mode demo preview and language toggle`() {
        var offlineTapped = false
        var demoTapped = false
        var selectedLang by mutableStateOf("id")

        composeRule.setContent {
            WolfyTheme(language = selectedLang) {
                AuthWelcomeScreen(
                    language = selectedLang,
                    cloudAuthState = CloudAuthState(),
                    onChangeLanguage = { selectedLang = it },
                    onSignInCloud = { _, _ -> },
                    onSignUpCloud = { _, _ -> },
                    onContinueOffline = { _, _ -> offlineTapped = true },
                    onStartDemo = { demoTapped = true }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("welcome_lang_en").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("en", selectedLang)

        composeRule.onNodeWithTag("auth_offline_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("auth_demo_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertTrue(offlineTapped)
        assertTrue(demoTapped)
    }

    @Test
    fun `iphone pin keypad shows digits immediately and handles backspace and lockout`() {
        var entered by mutableStateOf("")
        var locked by mutableStateOf(false)

        composeRule.setContent {
            WolfyTheme {
                WolfyIphonePinPad(
                    title = "Masukkan PIN",
                    enteredPin = entered,
                    isLockedOut = locked,
                    lockoutSecondsRemaining = if (locked) 30 else 0,
                    onDigitClick = { d -> if (entered.length < 6) entered += d },
                    onBackspaceClick = { if (entered.isNotEmpty()) entered = entered.dropLast(1) }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pin_key_7").performClick()
        composeRule.onNodeWithTag("pin_key_4").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pin_slot_0").assertTextEquals("7")
        composeRule.onNodeWithTag("pin_slot_1").assertTextEquals("4")

        composeRule.onNodeWithTag("pin_key_backspace").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pin_slot_1").assertTextEquals("")

        locked = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pin_lockout_label").assertIsDisplayed()
    }
}
