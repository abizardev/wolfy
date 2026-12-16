package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.worthfulDataStore by preferencesDataStore(name = "worthful_prefs")

data class UserPreferences(
    val hasCompletedAuth: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val username: String = "worthful_user",
    val email: String = "you@email.com",
    val mainCurrency: String = "IDR",
    val monthlyBudget: Long = 0L,
    val reminderDaysBefore: Int = 3,
    val remindersEnabled: Boolean = false,
    val loggingMode: String = "MANUAL", // MANUAL or BANK_MESSAGES
    val isDemoMode: Boolean = false,
    val hideBalances: Boolean = false,
    val checklistDismissed: Boolean = false,
    val bankPromoDismissed: Boolean = false,
    val cardDetailsVisible: Boolean = true,
    val autoLogBankPayments: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "",
    val appLockMethod: String = "PIN", // PHONE, PIN, PATTERN
    val streakCount: Int = 0,
    val partnerCode: String = "",
    val twoStepEnabled: Boolean = false,
    val isEmailVerified: Boolean = false,
    val trialDaysLeft: Int = 3
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val HAS_COMPLETED_AUTH = booleanPreferencesKey("has_completed_auth")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val MAIN_CURRENCY = stringPreferencesKey("main_currency")
        val MONTHLY_BUDGET = longPreferencesKey("monthly_budget")
        val REMINDER_DAYS = intPreferencesKey("reminder_days")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val LOGGING_MODE = stringPreferencesKey("logging_mode")
        val IS_DEMO_MODE = booleanPreferencesKey("is_demo_mode")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val CHECKLIST_DISMISSED = booleanPreferencesKey("checklist_dismissed")
        val BANK_PROMO_DISMISSED = booleanPreferencesKey("bank_promo_dismissed")
        val CARD_DETAILS_VISIBLE = booleanPreferencesKey("card_details_visible")
        val AUTO_LOG_BANK_PAYMENTS = booleanPreferencesKey("auto_log_bank_payments")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN = stringPreferencesKey("app_lock_pin")
        val APP_LOCK_METHOD = stringPreferencesKey("app_lock_method")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val PARTNER_CODE = stringPreferencesKey("partner_code")
        val TWO_STEP_ENABLED = booleanPreferencesKey("two_step_enabled")
        val EMAIL_VERIFIED = booleanPreferencesKey("email_verified")
        val TRIAL_DAYS_LEFT = intPreferencesKey("trial_days_left")
    }

    val preferencesFlow: Flow<UserPreferences> = context.worthfulDataStore.data.map { p ->
        UserPreferences(
            hasCompletedAuth = p[Keys.HAS_COMPLETED_AUTH] ?: false,
            hasCompletedOnboarding = p[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            username = p[Keys.USERNAME] ?: "worthful_user",
            email = p[Keys.EMAIL] ?: "you@email.com",
            mainCurrency = p[Keys.MAIN_CURRENCY] ?: "IDR",
            monthlyBudget = p[Keys.MONTHLY_BUDGET] ?: 0L,
            reminderDaysBefore = p[Keys.REMINDER_DAYS] ?: 3,
            remindersEnabled = p[Keys.REMINDERS_ENABLED] ?: false,
            loggingMode = p[Keys.LOGGING_MODE] ?: "MANUAL",
            isDemoMode = p[Keys.IS_DEMO_MODE] ?: false,
            hideBalances = p[Keys.HIDE_BALANCES] ?: false,
            checklistDismissed = p[Keys.CHECKLIST_DISMISSED] ?: false,
            bankPromoDismissed = p[Keys.BANK_PROMO_DISMISSED] ?: false,
            cardDetailsVisible = p[Keys.CARD_DETAILS_VISIBLE] ?: true,
            autoLogBankPayments = p[Keys.AUTO_LOG_BANK_PAYMENTS] ?: true,
            appLockEnabled = p[Keys.APP_LOCK_ENABLED] ?: false,
            appLockPin = p[Keys.APP_LOCK_PIN] ?: "",
            appLockMethod = p[Keys.APP_LOCK_METHOD] ?: "PIN",
            streakCount = p[Keys.STREAK_COUNT] ?: 0,
            partnerCode = p[Keys.PARTNER_CODE] ?: "",
            twoStepEnabled = p[Keys.TWO_STEP_ENABLED] ?: false,
            isEmailVerified = p[Keys.EMAIL_VERIFIED] ?: false,
            trialDaysLeft = p[Keys.TRIAL_DAYS_LEFT] ?: 3
        )
    }

    suspend fun completeAuth(username: String, email: String) {
        context.worthfulDataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = true
            it[Keys.USERNAME] = username
            it[Keys.EMAIL] = email
        }
    }

    suspend fun completeOnboarding(
        currency: String,
        reminderDays: Int,
        remindersEnabled: Boolean,
        loggingMode: String
    ) {
        context.worthfulDataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = true
            it[Keys.HAS_COMPLETED_ONBOARDING] = true
            it[Keys.MAIN_CURRENCY] = currency
            it[Keys.REMINDER_DAYS] = reminderDays
            it[Keys.REMINDERS_ENABLED] = remindersEnabled
            it[Keys.LOGGING_MODE] = loggingMode
        }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.worthfulDataStore.edit {
            it[Keys.IS_DEMO_MODE] = enabled
            if (enabled) {
                it[Keys.HAS_COMPLETED_AUTH] = true
                it[Keys.HAS_COMPLETED_ONBOARDING] = true
            }
        }
    }

    suspend fun toggleHideBalances() {
        context.worthfulDataStore.edit {
            it[Keys.HIDE_BALANCES] = !(it[Keys.HIDE_BALANCES] ?: false)
        }
    }

    suspend fun setMonthlyBudget(budget: Long) {
        context.worthfulDataStore.edit { it[Keys.MONTHLY_BUDGET] = budget }
    }

    suspend fun setMainCurrency(currency: String) {
        context.worthfulDataStore.edit { it[Keys.MAIN_CURRENCY] = currency }
    }

    suspend fun dismissChecklist() {
        context.worthfulDataStore.edit { it[Keys.CHECKLIST_DISMISSED] = true }
    }

    suspend fun dismissBankPromo() {
        context.worthfulDataStore.edit { it[Keys.BANK_PROMO_DISMISSED] = true }
    }

    suspend fun setCardDetailsVisible(visible: Boolean) {
        context.worthfulDataStore.edit { it[Keys.CARD_DETAILS_VISIBLE] = visible }
    }

    suspend fun setAutoLogBankPayments(enabled: Boolean) {
        context.worthfulDataStore.edit { it[Keys.AUTO_LOG_BANK_PAYMENTS] = enabled }
    }

    suspend fun setAppLock(enabled: Boolean, pin: String? = null, method: String? = null) {
        context.worthfulDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = enabled
            if (pin != null) it[Keys.APP_LOCK_PIN] = pin
            if (method != null) it[Keys.APP_LOCK_METHOD] = method
        }
    }

    suspend fun setUsername(username: String) {
        context.worthfulDataStore.edit { it[Keys.USERNAME] = username }
    }

    suspend fun setEmailVerified(verified: Boolean) {
        context.worthfulDataStore.edit { it[Keys.EMAIL_VERIFIED] = verified }
    }

    suspend fun setTwoStepEnabled(enabled: Boolean) {
        context.worthfulDataStore.edit { it[Keys.TWO_STEP_ENABLED] = enabled }
    }

    suspend fun setPartnerCode(code: String) {
        context.worthfulDataStore.edit { it[Keys.PARTNER_CODE] = code }
    }

    suspend fun incrementStreak() {
        context.worthfulDataStore.edit {
            val current = it[Keys.STREAK_COUNT] ?: 0
            it[Keys.STREAK_COUNT] = current + 1
        }
    }

    suspend fun replayOnboarding() {
        context.worthfulDataStore.edit {
            it[Keys.HAS_COMPLETED_ONBOARDING] = false
        }
    }

    suspend fun logOut() {
        context.worthfulDataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = false
            it[Keys.HAS_COMPLETED_ONBOARDING] = false
            it[Keys.IS_DEMO_MODE] = false
        }
    }

    suspend fun resetUserPreferences() {
        context.worthfulDataStore.edit {
            it[Keys.MONTHLY_BUDGET] = 0L
            it[Keys.CHECKLIST_DISMISSED] = false
            it[Keys.BANK_PROMO_DISMISSED] = false
            it[Keys.STREAK_COUNT] = 0
        }
    }
}
