package com.abizar.wolfy.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abizar.wolfy.data.export.ExportFormat
import com.abizar.wolfy.data.export.ExportPeriod
import com.abizar.wolfy.data.export.ReportExporter
import com.abizar.wolfy.data.local.BillEntity
import com.abizar.wolfy.data.local.BillInsightEntity
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.CategoryEntity
import com.abizar.wolfy.data.local.MerchantCategoryRuleEntity
import com.abizar.wolfy.data.local.PendingNotificationEntity
import com.abizar.wolfy.data.local.PinSecurityManager
import com.abizar.wolfy.data.local.PreferencesManager
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.data.local.UserPreferences
import com.abizar.wolfy.data.local.WolfyDatabase
import com.abizar.wolfy.data.remote.ImageResizer
import com.abizar.wolfy.data.remote.ReceiptDraftResult
import com.abizar.wolfy.data.repository.PinVerifyOutcome
import com.abizar.wolfy.data.repository.WolfyRepository
import com.abizar.wolfy.service.WolfyNotificationListenerService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class PrimaryScreen {
    WALLET, OVERVIEW, HISTORY, BILLS, SETTINGS
}

enum class WalletFilter(val labelId: String, val labelEn: String) {
    ALL("Semua Dompet", "All Wallets"),
    CREDIT("Kartu Kredit", "Credit"),
    DEBIT("Kartu Debit", "Debit"),
    EWALLET("E-Wallet", "E-Wallet"),
    OTHER("Lainnya", "Other");

    fun display(lang: String): String = if (lang == "en") labelEn else labelId
}

enum class CardSort(val labelId: String, val labelEn: String) {
    MOST_USED("Sering Dipakai", "Most Used"),
    HIGHEST_BALANCE("Saldo Terbesar", "Highest Balance"),
    NAME("Nama", "Name");

    fun display(lang: String): String = if (lang == "en") labelEn else labelId
}

data class CalendarMonthOption(
    val index: Int,
    val year: Int,
    val monthZeroBased: Int,
    val label: String,
    val startMillis: Long,
    val endMillis: Long
)

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data object QuickActions : ActiveSheet
    data class AddTransaction(
        val preselectedCardId: Long? = null,
        val editing: TransactionEntity? = null,
        val pendingPrefill: PendingNotificationEntity? = null
    ) : ActiveSheet
    data object QuickLogChat : ActiveSheet
    data object ScanReceipt : ActiveSheet
    data class AddCard(val editing: CardEntity? = null) : ActiveSheet
    data object AddCash : ActiveSheet
    data class AddBill(val editing: BillEntity? = null) : ActiveSheet
    data class CardDetail(val cardId: Long) : ActiveSheet
    data object DemoDataPrompt : ActiveSheet
    data object EditBudget : ActiveSheet
    data object StreakInfo : ActiveSheet
    data object CurrencyRates : ActiveSheet
    data object CategoryBreakdown : ActiveSheet
    data object AccountSettings : ActiveSheet
    data object AppLockSettings : ActiveSheet
    data class ManageCategories(val type: String) : ActiveSheet
    data class PendingNotifications(
        val focusPendingId: Long? = null,
        val openCategoryPicker: Boolean = false
    ) : ActiveSheet
    data object ExportReport : ActiveSheet
}

sealed interface ReceiptScanState {
    data object Idle : ReceiptScanState
    data object Scanning : ReceiptScanState
    data class DraftReady(
        val draft: ReceiptDraftResult,
        val imageUriString: String
    ) : ReceiptScanState
    data class Error(val message: String) : ReceiptScanState
}

data class CloudAuthState(
    val isBusy: Boolean = false,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null
)

data class PinScreenState(
    val errorMessage: String? = null
)

data class NavigationUiState(
    val currentScreen: PrimaryScreen = PrimaryScreen.WALLET,
    val walletFilter: WalletFilter = WalletFilter.ALL,
    val cardSort: CardSort = CardSort.MOST_USED,
    val selectedMonthIndex: Int = 5, // Last of 6 dynamic months = current month
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val billsCalendarMode: Boolean = false,
    val historyTypeFilter: String = "ALL", // ALL, EXPENSE, INCOME, TRANSFER
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val isAppLockedNow: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isCustomDateRangeActive: Boolean
        get() = customStartMillis != null && customEndMillis != null
}

data class WolfyUiState(
    val prefs: UserPreferences = UserPreferences(),
    val nav: NavigationUiState = NavigationUiState(),
    val cards: List<CardEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val bills: List<BillEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val billInsights: List<BillInsightEntity> = emptyList(),
    val pendingNotifications: List<PendingNotificationEntity> = emptyList(),
    val merchantRules: List<MerchantCategoryRuleEntity> = emptyList(),
    val monthOptions: List<CalendarMonthOption> = buildRecentMonthOptions(),
    val receiptScanState: ReceiptScanState = ReceiptScanState.Idle,
    val cloudAuthState: CloudAuthState = CloudAuthState(),
    val pinScreenState: PinScreenState = PinScreenState(),
    val isLoaded: Boolean = false
) {
    val activeCurrency: String
        get() = if (prefs.isDemoMode) "IDR" else prefs.mainCurrency

    val activeMonthlyBudget: Long
        get() = if (prefs.isDemoMode) 33_436_038L else prefs.monthlyBudget

    val activeStreak: Int
        get() = if (prefs.isDemoMode) 12 else prefs.streakCount

    val currentMonthOption: CalendarMonthOption
        get() = monthOptions.getOrElse(nav.selectedMonthIndex) { monthOptions.last() }

    val selectedMonthLabel: String
        get() = currentMonthOption.label
}

fun buildRecentMonthOptions(
    count: Int = 6,
    nowMillis: Long = System.currentTimeMillis()
): List<CalendarMonthOption> {
    val fmt = SimpleDateFormat("MMM yyyy", Locale("id", "ID"))
    val base = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val list = mutableListOf<CalendarMonthOption>()
    for (i in 0 until count) {
        val offsetFromToday = -(count - 1 - i)
        val c = (base.clone() as Calendar).apply { add(Calendar.MONTH, offsetFromToday) }
        val start = c.timeInMillis
        val endCal = (c.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        list.add(
            CalendarMonthOption(
                index = i,
                year = c.get(Calendar.YEAR),
                monthZeroBased = c.get(Calendar.MONTH),
                label = fmt.format(c.time),
                startMillis = start,
                endMillis = endCal.timeInMillis
            )
        )
    }
    return list
}

class WolfyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WolfyRepository(
        db = WolfyDatabase.getInstance(application),
        prefs = PreferencesManager(application)
    )

    private val navState = MutableStateFlow(NavigationUiState())
    private val loadedFlow = MutableStateFlow(false)
    private val receiptStateFlow = MutableStateFlow<ReceiptScanState>(ReceiptScanState.Idle)
    private val cloudAuthFlow = MutableStateFlow(CloudAuthState())
    private val pinStateFlow = MutableStateFlow(PinScreenState())
    private val monthOptionsFlow = MutableStateFlow(buildRecentMonthOptions())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val p = repository.preferences.first()
            if (p.appLockEnabled && p.hasConfiguredPin) {
                navState.update { it.copy(isAppLockedNow = true) }
            }
            loadedFlow.value = true
        }
    }

    private data class CoreBundle(
        val cards: List<CardEntity>,
        val transactions: List<TransactionEntity>,
        val bills: List<BillEntity>,
        val categories: List<CategoryEntity>,
        val billInsights: List<BillInsightEntity>,
        val pendingNotifications: List<PendingNotificationEntity>,
        val merchantRules: List<MerchantCategoryRuleEntity>
    )

    private val corePart1 = combine(
        repository.cards,
        repository.transactions,
        repository.bills,
        repository.categories
    ) { cards, txs, bills, cats ->
        listOf(cards, txs, bills, cats)
    }

    private val corePart2 = combine(
        repository.billInsights,
        repository.pendingNotifications,
        repository.merchantRules
    ) { insights, pending, rules ->
        Triple(insights, pending, rules)
    }

    @Suppress("UNCHECKED_CAST")
    private val coreBundle = combine(corePart1, corePart2) { p1, p2 ->
        CoreBundle(
            cards = p1[0] as List<CardEntity>,
            transactions = p1[1] as List<TransactionEntity>,
            bills = p1[2] as List<BillEntity>,
            categories = p1[3] as List<CategoryEntity>,
            billInsights = p2.first,
            pendingNotifications = p2.second,
            merchantRules = p2.third
        )
    }

    private val auxState = combine(
        receiptStateFlow,
        cloudAuthFlow,
        pinStateFlow,
        monthOptionsFlow,
        loadedFlow
    ) { receipt, cloud, pin, months, loaded ->
        AuxStateBundle(receipt, cloud, pin, months, loaded)
    }

    private data class AuxStateBundle(
        val receiptScanState: ReceiptScanState,
        val cloudAuthState: CloudAuthState,
        val pinScreenState: PinScreenState,
        val monthOptions: List<CalendarMonthOption>,
        val isLoaded: Boolean
    )

    val uiState: StateFlow<WolfyUiState> = combine(
        repository.preferences,
        navState,
        coreBundle,
        auxState
    ) { prefs, nav, core, aux ->
        WolfyUiState(
            prefs = prefs,
            nav = nav,
            cards = core.cards,
            transactions = core.transactions,
            bills = core.bills,
            categories = core.categories,
            billInsights = core.billInsights,
            pendingNotifications = core.pendingNotifications,
            merchantRules = core.merchantRules,
            monthOptions = aux.monthOptions,
            receiptScanState = aux.receiptScanState,
            cloudAuthState = aux.cloudAuthState,
            pinScreenState = aux.pinScreenState,
            isLoaded = aux.isLoaded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WolfyUiState()
    )

    // ============================================================
    // Navigation & Filtering
    // ============================================================

    fun navigateTo(screen: PrimaryScreen) {
        navState.update { it.copy(currentScreen = screen, activeSheet = ActiveSheet.None) }
    }

    fun setWalletFilter(filter: WalletFilter) {
        navState.update { it.copy(walletFilter = filter) }
    }

    fun setCardSort(sort: CardSort) {
        navState.update { it.copy(cardSort = sort) }
    }

    fun setSelectedMonthIndex(index: Int) {
        val maxIdx = monthOptionsFlow.value.lastIndex.coerceAtLeast(0)
        navState.update {
            it.copy(
                selectedMonthIndex = index.coerceIn(0, maxIdx),
                customStartMillis = null,
                customEndMillis = null
            )
        }
    }

    fun setCustomDateRange(startMillis: Long?, endMillis: Long?) {
        navState.update { it.copy(customStartMillis = startMillis, customEndMillis = endMillis) }
    }

    fun setBillsCalendarMode(calendarMode: Boolean) {
        navState.update { it.copy(billsCalendarMode = calendarMode) }
    }

    fun setHistoryTypeFilter(filter: String) {
        navState.update { it.copy(historyTypeFilter = filter) }
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet is ActiveSheet.ScanReceipt) {
            receiptStateFlow.value = ReceiptScanState.Idle
        }
        navState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        navState.update { it.copy(activeSheet = ActiveSheet.None) }
    }

    fun showMessage(msg: String) {
        navState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearMessage() {
        navState.update { it.copy(snackbarMessage = null) }
    }

    fun onAppResumeRefresh() {
        monthOptionsFlow.value = buildRecentMonthOptions()
        viewModelScope.launch {
            repository.resetMonthlyBillsIfNeeded()
        }
    }

    fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val pendingId = intent.getLongExtra(WolfyNotificationListenerService.EXTRA_PENDING_ID, -1L)
        if (pendingId <= 0L) return
        val mode = intent.getStringExtra(WolfyNotificationListenerService.EXTRA_ACTION_MODE)
        viewModelScope.launch {
            if (mode == WolfyNotificationListenerService.MODE_MANUAL_AMOUNT) {
                val pending = uiState.value.pendingNotifications.find { it.id == pendingId }
                if (pending != null) {
                    openSheet(ActiveSheet.AddTransaction(pendingPrefill = pending))
                } else {
                    openSheet(ActiveSheet.PendingNotifications(focusPendingId = pendingId))
                }
            } else {
                openSheet(
                    ActiveSheet.PendingNotifications(
                        focusPendingId = pendingId,
                        openCategoryPicker = mode == WolfyNotificationListenerService.MODE_CHANGE_CATEGORY
                    )
                )
            }
        }
        intent.removeExtra(WolfyNotificationListenerService.EXTRA_PENDING_ID)
        intent.removeExtra(WolfyNotificationListenerService.EXTRA_ACTION_MODE)
    }

    // ============================================================
    // PIN App Lock & Security
    // ============================================================

    fun lockAppIfEnabled() {
        val prefs = uiState.value.prefs
        if (prefs.appLockEnabled && prefs.hasConfiguredPin) {
            pinStateFlow.value = PinScreenState()
            navState.update { it.copy(isAppLockedNow = true) }
        }
    }

    fun unlockApp() {
        pinStateFlow.value = PinScreenState()
        navState.update { it.copy(isAppLockedNow = false) }
    }

    fun verifyPinInput(rawPin: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            when (val outcome = repository.verifyPinAttempt(rawPin)) {
                is PinVerifyOutcome.Success -> {
                    unlockApp()
                    onResult(true)
                }
                is PinVerifyOutcome.WrongPin -> {
                    val isId = uiState.value.prefs.appLanguage != "en"
                    val msg = if (isId) {
                        "PIN salah. Sisa percobaan: ${outcome.remainingAttempts}"
                    } else {
                        "Wrong PIN. Attempts left: ${outcome.remainingAttempts}"
                    }
                    pinStateFlow.value = PinScreenState(errorMessage = msg)
                    onResult(false)
                }
                is PinVerifyOutcome.LockedOut -> {
                    val isId = uiState.value.prefs.appLanguage != "en"
                    val msg = if (isId) {
                        "Terlalu banyak percobaan. Tunggu ${outcome.remainingSeconds} detik"
                    } else {
                        "Too many attempts. Wait ${outcome.remainingSeconds} seconds"
                    }
                    pinStateFlow.value = PinScreenState(errorMessage = msg)
                    onResult(false)
                }
            }
        }
    }

    fun configurePinLock(enabled: Boolean, rawPin: String? = null, onConfigured: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.setPinLock(enabled, rawPin)
            val isId = uiState.value.prefs.appLanguage != "en"
            if (ok) {
                showMessage(
                    when {
                        !enabled -> if (isId) "Kunci PIN dimatikan" else "PIN lock disabled"
                        else -> if (isId) "PIN 6 angka aktif" else "6-digit PIN enabled"
                    }
                )
            } else {
                showMessage(if (isId) "PIN tidak valid (hindari 123456)" else "Invalid PIN (123456 not allowed)")
            }
            onConfigured(ok)
        }
    }

    // ============================================================
    // Auth, Cloud Sync & Language
    // ============================================================

    fun completeOfflineAuth(username: String, email: String) {
        viewModelScope.launch {
            repository.completeOfflineAuth(
                username = username.ifBlank { "Pengguna Wolfy" },
                email = email.trim()
            )
            navState.update { it.copy(currentScreen = PrimaryScreen.WALLET) }
        }
    }

    fun signInCloud(email: String, password: String) {
        viewModelScope.launch {
            cloudAuthFlow.value = CloudAuthState(isBusy = true)
            val result = repository.signInCloud(email, password)
            result.onSuccess {
                cloudAuthFlow.value = CloudAuthState(isBusy = false)
                val isId = uiState.value.prefs.appLanguage != "en"
                showMessage(if (isId) "Berhasil masuk & sinkronisasi cloud" else "Signed in & synced")
                closeSheet()
            }.onFailure { err ->
                cloudAuthFlow.value = CloudAuthState(
                    isBusy = false,
                    errorMessage = mapCloudError(err.message)
                )
            }
        }
    }

    fun signUpCloud(email: String, password: String) {
        viewModelScope.launch {
            cloudAuthFlow.value = CloudAuthState(isBusy = true)
            val result = repository.signUpCloud(email, password)
            result.onSuccess {
                cloudAuthFlow.value = CloudAuthState(isBusy = false)
                val isId = uiState.value.prefs.appLanguage != "en"
                showMessage(if (isId) "Akun dibuat & tersinkron" else "Account created & synced")
                closeSheet()
            }.onFailure { err ->
                cloudAuthFlow.value = CloudAuthState(
                    isBusy = false,
                    errorMessage = mapCloudError(err.message)
                )
            }
        }
    }

    fun clearCloudError() {
        cloudAuthFlow.update { it.copy(errorMessage = null) }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            cloudAuthFlow.update { it.copy(isSyncing = true, errorMessage = null) }
            val result = repository.syncWithCloud()
            val isId = uiState.value.prefs.appLanguage != "en"
            result.onSuccess {
                cloudAuthFlow.update { it.copy(isSyncing = false) }
                showMessage(if (isId) "Sinkronisasi cloud selesai" else "Cloud sync complete")
            }.onFailure { err ->
                val readable = mapCloudError(err.message)
                cloudAuthFlow.update { it.copy(isSyncing = false, errorMessage = readable) }
                showMessage(readable)
            }
        }
    }

    private fun mapCloudError(raw: String?): String {
        val isId = uiState.value.prefs.appLanguage != "en"
        return when (raw) {
            "SUPABASE_NOT_CONFIGURED" -> if (isId) {
                "Supabase belum dikonfigurasi di Secrets. Gunakan mode Offline sementara."
            } else {
                "Supabase is not configured in Secrets yet. Use Offline mode for now."
            }
            "EMAIL_CONFIRMATION_REQUIRED" -> if (isId) {
                "Cek email untuk verifikasi akun sebelum masuk."
            } else {
                "Check your inbox to confirm your email before signing in."
            }
            "SUPABASE_AUTH_REQUIRED" -> if (isId) {
                "Masuk akun Supabase terlebih dahulu."
            } else {
                "Please sign in to your Supabase account first."
            }
            else -> raw ?: if (isId) "Gagal menghubungi server" else "Network error"
        }
    }

    fun setAppLanguage(lang: String) {
        viewModelScope.launch { repository.setAppLanguage(lang) }
    }

    fun setMainCurrency(currency: String) {
        viewModelScope.launch {
            repository.setMainCurrency(currency)
            showMessage("Currency: $currency")
        }
    }

    fun enableDemoData(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDemoMode(enabled)
            val isId = uiState.value.prefs.appLanguage != "en"
            navState.update {
                it.copy(
                    activeSheet = ActiveSheet.None,
                    snackbarMessage = if (enabled) {
                        if (isId) "Mode Demo aktif" else "Demo Data enabled"
                    } else {
                        if (isId) "Kembali ke data asli kamu" else "Switched back to your data"
                    }
                )
            }
        }
    }

    fun toggleHideBalances() {
        viewModelScope.launch { repository.toggleHideBalances() }
    }

    fun setMonthlyBudget(amount: Long) {
        viewModelScope.launch {
            repository.setMonthlyBudget(amount)
            closeSheet()
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Batas pengeluaran bulanan diperbarui" else "Monthly budget updated")
        }
    }

    fun dismissChecklist() {
        viewModelScope.launch { repository.dismissChecklist() }
    }

    // ============================================================
    // CRUD: Cards
    // ============================================================

    fun saveCard(card: CardEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            val isId = uiState.value.prefs.appLanguage != "en"
            if (card.id == 0L) {
                repository.addCard(card.copy(isDemo = isDemo, sortOrder = uiState.value.cards.size))
                showMessage(if (isId) "${card.bankName} ditambahkan" else "${card.bankName} added")
            } else {
                repository.updateCard(card)
                showMessage(if (isId) "${card.bankName} diperbarui" else "${card.bankName} updated")
            }
            closeSheet()
        }
    }

    fun deleteCard(id: Long) {
        viewModelScope.launch {
            repository.deleteCard(id)
            closeSheet()
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Kartu dihapus" else "Card removed")
        }
    }

    fun markCardPaid(card: CardEntity) {
        viewModelScope.launch {
            repository.markCardStatementPaid(card)
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Tagihan kartu ditandai lunas" else "Statement marked as paid")
        }
    }

    fun reorderCard(card: CardEntity, moveUp: Boolean) {
        viewModelScope.launch {
            val list = uiState.value.cards.toMutableList()
            val idx = list.indexOfFirst { it.id == card.id }
            if (idx == -1) return@launch
            val targetIdx = if (moveUp) idx - 1 else idx + 1
            if (targetIdx !in list.indices) return@launch
            val a = list[idx]
            val b = list[targetIdx]
            repository.updateCard(a.copy(sortOrder = targetIdx))
            repository.updateCard(b.copy(sortOrder = idx))
        }
    }

    // ============================================================
    // CRUD: Transactions & Pending Notifications
    // ============================================================

    fun saveTransaction(tx: TransactionEntity, fromPendingId: Long? = null) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            val isId = uiState.value.prefs.appLanguage != "en"
            if (fromPendingId != null) {
                val card = tx.cardId?.let { id -> uiState.value.cards.find { it.id == id } }
                repository.approvePendingNotification(
                    pendingId = fromPendingId,
                    overrideCategory = tx.category,
                    overrideAmount = tx.amount,
                    overrideCardId = card?.id ?: tx.cardId
                )
                showMessage(if (isId) "Transaksi notifikasi tercatat" else "Notification transaction logged")
            } else if (tx.id == 0L) {
                repository.addTransaction(tx.copy(isDemo = isDemo))
                showMessage(if (isId) "Transaksi dicatat" else "Transaction logged")
            } else {
                repository.updateTransaction(tx)
                showMessage(if (isId) "Transaksi & saldo diperbarui" else "Transaction & balance updated")
            }
            closeSheet()
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            closeSheet()
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Transaksi dihapus & saldo dikembalikan" else "Transaction deleted & balance restored")
        }
    }

    fun approvePendingNotification(
        pendingId: Long,
        overrideCategory: String? = null,
        overrideAmount: Long? = null,
        overrideCardId: Long? = null
    ) {
        viewModelScope.launch {
            val ok = repository.approvePendingNotification(pendingId, overrideCategory, overrideAmount, overrideCardId)
            if (!ok) {
                val pending = uiState.value.pendingNotifications.find { it.id == pendingId }
                if (pending != null) {
                    openSheet(ActiveSheet.AddTransaction(pendingPrefill = pending))
                }
            } else {
                val isId = uiState.value.prefs.appLanguage != "en"
                showMessage(if (isId) "Transaksi dicatat ke dompet" else "Transaction recorded")
            }
        }
    }

    fun updatePendingCategory(pendingId: Long, newCategory: String) {
        viewModelScope.launch {
            repository.updatePendingNotificationCategory(pendingId, newCategory)
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Kategori disimpan untuk merchant ini" else "Category remembered for merchant")
        }
    }

    fun dismissPendingNotification(pendingId: Long) {
        viewModelScope.launch {
            repository.dismissPendingNotification(pendingId)
        }
    }

    // ============================================================
    // Groq Receipt Scan (qwen/qwen3.8-27b via Supabase Edge Function)
    // ============================================================

    fun scanReceiptUri(uri: Uri) {
        viewModelScope.launch {
            receiptStateFlow.value = ReceiptScanState.Scanning
            val app = getApplication<Application>()
            val resized = withContext(Dispatchers.IO) {
                ImageResizer.resizeUriToJpeg(app, uri, maxDimensionPx = 1024, jpegQuality = 80)
            }
            if (resized == null) {
                val isId = uiState.value.prefs.appLanguage != "en"
                receiptStateFlow.value = ReceiptScanState.Error(
                    if (isId) "Gagal membaca file gambar struk." else "Could not decode receipt image."
                )
                return@launch
            }
            val result = repository.scanReceiptToDraft(resized)
            result.onSuccess { draft ->
                receiptStateFlow.value = ReceiptScanState.DraftReady(draft, uri.toString())
            }.onFailure { err ->
                receiptStateFlow.value = ReceiptScanState.Error(mapCloudError(err.message))
            }
        }
    }

    fun resetReceiptScan() {
        receiptStateFlow.value = ReceiptScanState.Idle
    }

    // ============================================================
    // CRUD: Bills & Insights
    // ============================================================

    fun saveBill(bill: BillEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            val isId = uiState.value.prefs.appLanguage != "en"
            if (bill.id == 0L) {
                repository.addBill(bill.copy(isDemo = isDemo))
                showMessage(if (isId) "${bill.name} ditambahkan" else "${bill.name} added")
            } else {
                repository.updateBill(bill)
                showMessage(if (isId) "${bill.name} diperbarui" else "${bill.name} updated")
            }
            closeSheet()
        }
    }

    fun toggleBillPaid(bill: BillEntity) {
        viewModelScope.launch { repository.toggleBillPaid(bill) }
    }

    fun deleteBill(id: Long) {
        viewModelScope.launch {
            repository.deleteBill(id)
            closeSheet()
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Tagihan dihapus" else "Bill removed")
        }
    }

    fun acceptBillInsight(insight: BillInsightEntity) {
        viewModelScope.launch {
            repository.acceptBillInsight(insight)
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Tagihan diperbarui" else "Bill updated")
        }
    }

    fun dismissBillInsight(id: Long) {
        viewModelScope.launch { repository.dismissBillInsight(id) }
    }

    // ============================================================
    // Categories & Profile Settings
    // ============================================================

    fun addCategory(name: String, type: String, colorHex: Long) {
        viewModelScope.launch {
            repository.addCategory(
                CategoryEntity(
                    name = name.trim(),
                    type = type,
                    iconKey = "tag",
                    colorHex = colorHex,
                    isDefault = false
                )
            )
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Kategori '$name' ditambahkan" else "Category '$name' added")
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            repository.deleteCategory(id)
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Kategori dihapus" else "Category deleted")
        }
    }

    fun setCardDetailsVisible(visible: Boolean) {
        viewModelScope.launch { repository.setCardDetailsVisible(visible) }
    }

    fun setAutoLogBankPayments(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoLogBankPayments(enabled)
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(
                if (enabled) {
                    if (isId) "Deteksi notifikasi bank aktif" else "Bank notification reader active"
                } else {
                    if (isId) "Deteksi notifikasi dijeda" else "Bank notification reader paused"
                }
            )
        }
    }

    fun setAiCategorizeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAiCategorizeEnabled(enabled) }
    }

    fun updateUsername(username: String) {
        viewModelScope.launch {
            repository.setUsername(username)
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Nama profil diperbarui" else "Username updated")
        }
    }

    fun eraseAllUserData() {
        viewModelScope.launch {
            repository.eraseUserData()
            closeSheet()
            val isId = uiState.value.prefs.appLanguage != "en"
            showMessage(if (isId) "Semua data lokal dihapus" else "All local user data erased")
        }
    }

    fun logOut() {
        viewModelScope.launch {
            repository.logOut()
            closeSheet()
        }
    }

    // ============================================================
    // CSV & PDF Report Export
    // ============================================================

    fun exportTransactionsReport(
        period: ExportPeriod,
        format: ExportFormat,
        customStartMillis: Long? = null,
        customEndMillis: Long? = null
    ) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val s = uiState.value
            val isId = s.prefs.appLanguage != "en"
            val (startMs, endMs, label) = resolvePeriodBounds(period, customStartMillis, customEndMillis, isId)
            val filtered = ReportExporter.filterTransactionsByRange(s.transactions, startMs, endMs)

            if (filtered.isEmpty()) {
                showMessage(if (isId) "Tidak ada transaksi pada periode tersebut" else "No transactions in that period")
                return@launch
            }

            withContext(Dispatchers.IO) {
                if (format == ExportFormat.CSV) {
                    val file = ReportExporter.exportCsvFile(app, filtered, s.activeCurrency, label)
                    withContext(Dispatchers.Main) {
                        ReportExporter.shareExportedFile(app, file, "text/csv", "Wolfy Report CSV")
                    }
                } else {
                    val file = ReportExporter.exportPdfFile(app, filtered, s.activeCurrency, label, startMs, endMs)
                    withContext(Dispatchers.Main) {
                        ReportExporter.shareExportedFile(app, file, "application/pdf", "Wolfy Report PDF")
                    }
                }
            }
            closeSheet()
        }
    }

    private fun resolvePeriodBounds(
        period: ExportPeriod,
        customStart: Long?,
        customEnd: Long?,
        isId: Boolean
    ): Triple<Long, Long, String> {
        val cal = Calendar.getInstance()
        return when (period) {
            ExportPeriod.THIS_WEEK -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 6)
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                Triple(start, cal.timeInMillis, if (isId) "Minggu Ini" else "This Week")
            }
            ExportPeriod.THIS_MONTH -> {
                val m = uiState.value.currentMonthOption
                Triple(m.startMillis, m.endMillis, m.label)
            }
            ExportPeriod.THIS_YEAR -> {
                val y = cal.get(Calendar.YEAR)
                cal.set(y, Calendar.JANUARY, 1, 0, 0, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.set(y, Calendar.DECEMBER, 31, 23, 59, 59)
                cal.set(Calendar.MILLISECOND, 999)
                Triple(start, cal.timeInMillis, if (isId) "Tahun $y" else "Year $y")
            }
            ExportPeriod.CUSTOM -> {
                val start = customStart ?: uiState.value.currentMonthOption.startMillis
                val end = customEnd ?: System.currentTimeMillis()
                Triple(start, end, if (isId) "Periode Kustom" else "Custom Range")
            }
        }
    }
}
