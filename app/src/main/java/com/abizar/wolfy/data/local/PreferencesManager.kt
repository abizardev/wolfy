package com.abizar.wolfy.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wolfyDataStore by preferencesDataStore(name = "wolfy_prefs")

data class UserPreferences(
    val hasCompletedAuth: Boolean = false,
    val username: String = "Pengguna Wolfy",
    val email: String = "",
    val mainCurrency: String = "IDR",
    val monthlyBudget: Long = 0L,
    val appLanguage: String = "id", // "id" (default Indonesian) or "en"
    val isDemoMode: Boolean = false,
    val hideBalances: Boolean = false,
    val checklistDismissed: Boolean = false,
    val cardDetailsVisible: Boolean = true,
    val autoLogBankPayments: Boolean = true,
    val aiCategorizeEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String = "",
    val appLockPinSalt: String = "",
    val pinFailedAttempts: Int = 0,
    val pinLockoutUntilMillis: Long = 0L,
    val streakCount: Int = 0,
    // Supabase authenticated session (scoped per user, NEVER stores Groq key)
    val supabaseUserId: String = "",
    val supabaseAccessToken: String = "",
    val supabaseRefreshToken: String = "",
    val lastSyncMillis: Long = 0L
) {
    val hasConfiguredPin: Boolean
        get() = appLockPinHash.isNotBlank() && appLockPinSalt.isNotBlank()

    val isCloudLoggedIn: Boolean
        get() = supabaseUserId.isNotBlank() && supabaseAccessToken.isNotBlank()
}

class PreferencesManager(private val context: Context) {

    private object Keys {
        val HAS_COMPLETED_AUTH = booleanPreferencesKey("has_completed_auth")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val MAIN_CURRENCY = stringPreferencesKey("main_currency")
        val MONTHLY_BUDGET = longPreferencesKey("monthly_budget")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val IS_DEMO_MODE = booleanPreferencesKey("is_demo_mode")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val CHECKLIST_DISMISSED = booleanPreferencesKey("checklist_dismissed")
        val CARD_DETAILS_VISIBLE = booleanPreferencesKey("card_details_visible")
        val AUTO_LOG_BANK_PAYMENTS = booleanPreferencesKey("auto_log_bank_payments")
        val AI_CATEGORIZE_ENABLED = booleanPreferencesKey("ai_categorize_enabled")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
        val APP_LOCK_PIN_SALT = stringPreferencesKey("app_lock_pin_salt")
        val PIN_FAILED_ATTEMPTS = intPreferencesKey("pin_failed_attempts")
        val PIN_LOCKOUT_UNTIL = longPreferencesKey("pin_lockout_until")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val SUPABASE_USER_ID = stringPreferencesKey("supabase_user_id")
        val SUPABASE_ACCESS_TOKEN = stringPreferencesKey("supabase_access_token")
        val SUPABASE_REFRESH_TOKEN = stringPreferencesKey("supabase_refresh_token")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    val preferencesFlow: Flow<UserPreferences> = context.wolfyDataStore.data.map { p ->
        UserPreferences(
            hasCompletedAuth = p[Keys.HAS_COMPLETED_AUTH] ?: false,
            username = p[Keys.USERNAME] ?: "Pengguna Wolfy",
            email = p[Keys.EMAIL] ?: "",
            mainCurrency = p[Keys.MAIN_CURRENCY] ?: "IDR",
            monthlyBudget = p[Keys.MONTHLY_BUDGET] ?: 0L,
            appLanguage = p[Keys.APP_LANGUAGE] ?: "id",
            isDemoMode = p[Keys.IS_DEMO_MODE] ?: false,
            hideBalances = p[Keys.HIDE_BALANCES] ?: false,
            checklistDismissed = p[Keys.CHECKLIST_DISMISSED] ?: false,
            cardDetailsVisible = p[Keys.CARD_DETAILS_VISIBLE] ?: true,
            autoLogBankPayments = p[Keys.AUTO_LOG_BANK_PAYMENTS] ?: true,
            aiCategorizeEnabled = p[Keys.AI_CATEGORIZE_ENABLED] ?: true,
            appLockEnabled = p[Keys.APP_LOCK_ENABLED] ?: false,
            appLockPinHash = p[Keys.APP_LOCK_PIN_HASH] ?: "",
            appLockPinSalt = p[Keys.APP_LOCK_PIN_SALT] ?: "",
            pinFailedAttempts = p[Keys.PIN_FAILED_ATTEMPTS] ?: 0,
            pinLockoutUntilMillis = p[Keys.PIN_LOCKOUT_UNTIL] ?: 0L,
            streakCount = p[Keys.STREAK_COUNT] ?: 0,
            supabaseUserId = p[Keys.SUPABASE_USER_ID] ?: "",
            supabaseAccessToken = p[Keys.SUPABASE_ACCESS_TOKEN] ?: "",
            supabaseRefreshToken = p[Keys.SUPABASE_REFRESH_TOKEN] ?: "",
            lastSyncMillis = p[Keys.LAST_SYNC_MILLIS] ?: 0L
        )
    }

    suspend fun completeOfflineAuth(username: String, email: String) {
        context.wolfyDataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = true
            it[Keys.USERNAME] = username.ifBlank { "Pengguna Wolfy" }
            it[Keys.EMAIL] = email.trim()
        }
    }

    suspend fun saveCloudSession(userId: String, email: String, accessToken: String, refreshToken: String) {
        context.wolfyDataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = true
            it[Keys.SUPABASE_USER_ID] = userId
            it[Keys.EMAIL] = email
            it[Keys.USERNAME] = email.substringBefore("@").ifBlank { "Pengguna Wolfy" }
            it[Keys.SUPABASE_ACCESS_TOKEN] = accessToken
            it[Keys.SUPABASE_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun clearCloudSessionOnly() {
        context.wolfyDataStore.edit {
            it[Keys.SUPABASE_USER_ID] = ""
            it[Keys.SUPABASE_ACCESS_TOKEN] = ""
            it[Keys.SUPABASE_REFRESH_TOKEN] = ""
            it[Keys.LAST_SYNC_MILLIS] = 0L
        }
    }

    suspend fun setLastSyncMillis(millis: Long) {
        context.wolfyDataStore.edit { it[Keys.LAST_SYNC_MILLIS] = millis }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.wolfyDataStore.edit {
            it[Keys.IS_DEMO_MODE] = enabled
            if (enabled) {
                it[Keys.HAS_COMPLETED_AUTH] = true
            }
        }
    }

    suspend fun toggleHideBalances() {
        context.wolfyDataStore.edit {
            it[Keys.HIDE_BALANCES] = !(it[Keys.HIDE_BALANCES] ?: false)
        }
    }

    suspend fun setMonthlyBudget(budget: Long) {
        context.wolfyDataStore.edit { it[Keys.MONTHLY_BUDGET] = budget }
    }

    suspend fun setMainCurrency(currency: String) {
        context.wolfyDataStore.edit { it[Keys.MAIN_CURRENCY] = currency }
    }

    suspend fun setAppLanguage(lang: String) {
        val safe = if (lang == "en") "en" else "id"
        context.wolfyDataStore.edit { it[Keys.APP_LANGUAGE] = safe }
    }

    suspend fun dismissChecklist() {
        context.wolfyDataStore.edit { it[Keys.CHECKLIST_DISMISSED] = true }
    }

    suspend fun setCardDetailsVisible(visible: Boolean) {
        context.wolfyDataStore.edit { it[Keys.CARD_DETAILS_VISIBLE] = visible }
    }

    suspend fun setAutoLogBankPayments(enabled: Boolean) {
        context.wolfyDataStore.edit { it[Keys.AUTO_LOG_BANK_PAYMENTS] = enabled }
    }

    suspend fun setAiCategorizeEnabled(enabled: Boolean) {
        context.wolfyDataStore.edit { it[Keys.AI_CATEGORIZE_ENABLED] = enabled }
    }

    suspend fun setHashedAppLock(enabled: Boolean, pinHash: String? = null, pinSalt: String? = null) {
        context.wolfyDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = enabled
            if (pinHash != null && pinSalt != null) {
                it[Keys.APP_LOCK_PIN_HASH] = pinHash
                it[Keys.APP_LOCK_PIN_SALT] = pinSalt
            }
            if (!enabled) {
                it[Keys.APP_LOCK_PIN_HASH] = ""
                it[Keys.APP_LOCK_PIN_SALT] = ""
                it[Keys.PIN_FAILED_ATTEMPTS] = 0
                it[Keys.PIN_LOCKOUT_UNTIL] = 0L
            }
        }
    }

    suspend fun recordPinAttemptResult(success: Boolean, nextFailures: Int = 0, lockoutUntilMillis: Long = 0L) {
        context.wolfyDataStore.edit {
            if (success) {
                it[Keys.PIN_FAILED_ATTEMPTS] = 0
                it[Keys.PIN_LOCKOUT_UNTIL] = 0L
            } else {
                it[Keys.PIN_FAILED_ATTEMPTS] = nextFailures
                it[Keys.PIN_LOCKOUT_UNTIL] = lockoutUntilMillis
            }
        }
    }

    suspend fun setUsername(username: String) {
        context.wolfyDataStore.edit { it[Keys.USERNAME] = username }
    }

    suspend fun incrementStreak() {
        context.wolfyDataStore.edit {
            val current = it[Keys.STREAK_COUNT] ?: 0
            it[Keys.STREAK_COUNT] = current + 1
        }
    }

    suspend fun logOut() {
        context.wolfyDataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = false
            it[Keys.IS_DEMO_MODE] = false
            it[Keys.SUPABASE_USER_ID] = ""
            it[Keys.SUPABASE_ACCESS_TOKEN] = ""
            it[Keys.SUPABASE_REFRESH_TOKEN] = ""
            it[Keys.LAST_SYNC_MILLIS] = 0L
        }
    }

    suspend fun resetUserPreferences() {
        context.wolfyDataStore.edit {
            it[Keys.MONTHLY_BUDGET] = 0L
            it[Keys.CHECKLIST_DISMISSED] = false
            it[Keys.STREAK_COUNT] = 0
        }
    }
}
