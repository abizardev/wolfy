package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AssetEntity
import com.example.data.local.BillEntity
import com.example.data.local.BillInsightEntity
import com.example.data.local.CardEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.GoalEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.data.repository.WorthfulRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PrimaryScreen {
    WALLET, HISTORY, OVERVIEW, BILLS, SETTINGS
}

enum class WalletFilter(val label: String) {
    ALL("Wallet"),
    CREDIT("Credit"),
    DEBIT("Debit"),
    EWALLET("E-wallet"),
    OTHER("Other")
}

enum class CardSort(val label: String) {
    MOST_USED("Most Used"),
    HIGHEST_BALANCE("Highest Balance"),
    NAME("Name")
}

enum class AssetsSubView(val label: String) {
    ASSETS("Assets"),
    GOALS("Goals"),
    WEALTH("Wealth")
}

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data object QuickActions : ActiveSheet
    data class AddTransaction(val preselectedCardId: Long? = null, val editing: TransactionEntity? = null) : ActiveSheet
    data object QuickLogChat : ActiveSheet
    data object ScanReceipt : ActiveSheet
    data class AddCard(val editing: CardEntity? = null) : ActiveSheet
    data object AddCash : ActiveSheet
    data class AddBill(val editing: BillEntity? = null) : ActiveSheet
    data class AddAsset(val editing: AssetEntity? = null) : ActiveSheet
    data class AddGoal(val editing: GoalEntity? = null) : ActiveSheet
    data class CardDetail(val cardId: Long) : ActiveSheet
    data object Portfolio : ActiveSheet
    data object DemoDataPrompt : ActiveSheet
    data object EditBudget : ActiveSheet
    data object StreakInfo : ActiveSheet
    data object CurrencyRates : ActiveSheet
    data object CategoryBreakdown : ActiveSheet
    // Settings sub-sheets
    data object GetPremiumFree : ActiveSheet
    data object AccountSettings : ActiveSheet
    data object AppLockSettings : ActiveSheet
    data object PartnerSettings : ActiveSheet
    data object PremiumPaywall : ActiveSheet
    data class ManageCategories(val type: String) : ActiveSheet
}

data class NavigationUiState(
    val currentScreen: PrimaryScreen = PrimaryScreen.WALLET,
    val walletFilter: WalletFilter = WalletFilter.ALL,
    val cardSort: CardSort = CardSort.MOST_USED,
    val assetsSubView: AssetsSubView = AssetsSubView.ASSETS,
    val selectedMonthIndex: Int = 2, // 0=Oct 2026, 1=Nov 2026, 2=Dec 2026
    val billsCalendarMode: Boolean = false,
    val historyTypeFilter: String = "ALL", // ALL, EXPENSE, INCOME
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val isAppLockedNow: Boolean = false,
    val snackbarMessage: String? = null
)

data class WorthfulUiState(
    val prefs: UserPreferences = UserPreferences(),
    val nav: NavigationUiState = NavigationUiState(),
    val cards: List<CardEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val bills: List<BillEntity> = emptyList(),
    val assets: List<AssetEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val billInsights: List<BillInsightEntity> = emptyList(),
    val isLoaded: Boolean = false
) {
    val activeCurrency: String
        get() = if (prefs.isDemoMode) "IDR" else prefs.mainCurrency

    val activeMonthlyBudget: Long
        get() = if (prefs.isDemoMode) 33_436_038L else prefs.monthlyBudget

    val activeStreak: Int
        get() = if (prefs.isDemoMode) 37 else prefs.streakCount

    val selectedMonthLabel: String
        get() = when (nav.selectedMonthIndex) {
            0 -> "Oct 2026"
            1 -> "Nov 2026"
            else -> "Dec 2026"
        }
}

class WorthfulViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorthfulRepository(
        db = AppDatabase.getInstance(application),
        prefs = PreferencesManager(application)
    )

    private val navState = MutableStateFlow(NavigationUiState())
    private val loadedFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            loadedFlow.value = true
        }
    }

    private data class CoreDataBundle(
        val cards: List<CardEntity>,
        val transactions: List<TransactionEntity>,
        val bills: List<BillEntity>,
        val assets: List<AssetEntity>,
        val goals: List<GoalEntity>
    )

    private val coreBundle = combine(
        repository.cards,
        repository.transactions,
        repository.bills,
        repository.assets,
        repository.goals
    ) { cards, txs, bills, assets, goals ->
        CoreDataBundle(cards, txs, bills, assets, goals)
    }

    val uiState: StateFlow<WorthfulUiState> = combine(
        repository.preferences,
        navState,
        coreBundle,
        repository.categories,
        repository.billInsights,
        loadedFlow
    ) { values ->
        val prefs = values[0] as UserPreferences
        val nav = values[1] as NavigationUiState
        val bundle = values[2] as CoreDataBundle
        @Suppress("UNCHECKED_CAST")
        val cats = values[3] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val insights = values[4] as List<BillInsightEntity>
        val loaded = values[5] as Boolean
        WorthfulUiState(
            prefs = prefs,
            nav = nav,
            cards = bundle.cards,
            transactions = bundle.transactions,
            bills = bundle.bills,
            assets = bundle.assets,
            goals = bundle.goals,
            categories = cats,
            billInsights = insights,
            isLoaded = loaded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorthfulUiState()
    )

    // Navigation & UI controls
    fun navigateTo(screen: PrimaryScreen) {
        navState.update { it.copy(currentScreen = screen, activeSheet = ActiveSheet.None) }
    }

    fun setWalletFilter(filter: WalletFilter) {
        navState.update { it.copy(walletFilter = filter) }
    }

    fun setCardSort(sort: CardSort) {
        navState.update { it.copy(cardSort = sort) }
    }

    fun setAssetsSubView(view: AssetsSubView) {
        navState.update { it.copy(assetsSubView = view) }
    }

    fun setSelectedMonthIndex(index: Int) {
        navState.update { it.copy(selectedMonthIndex = index.coerceIn(0, 2)) }
    }

    fun setBillsCalendarMode(calendarMode: Boolean) {
        navState.update { it.copy(billsCalendarMode = calendarMode) }
    }

    fun setHistoryTypeFilter(filter: String) {
        navState.update { it.copy(historyTypeFilter = filter) }
    }

    fun openSheet(sheet: ActiveSheet) {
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

    fun unlockApp() {
        navState.update { it.copy(isAppLockedNow = false) }
    }

    fun lockAppNow() {
        if (uiState.value.prefs.appLockEnabled && uiState.value.prefs.appLockPin.isNotEmpty()) {
            navState.update { it.copy(isAppLockedNow = true) }
        }
    }

    // Auth & Onboarding
    fun completeAuth(username: String, email: String) {
        viewModelScope.launch {
            repository.completeAuth(username.ifBlank { "worthful_user" }, email.ifBlank { "guest@worthful.app" })
        }
    }

    fun completeOnboarding(
        currency: String,
        initialCard: CardEntity?,
        initialBills: List<BillEntity>,
        reminderDays: Int,
        remindersEnabled: Boolean,
        loggingMode: String
    ) {
        viewModelScope.launch {
            if (initialCard != null) {
                repository.addCard(initialCard.copy(isDemo = false))
            }
            if (initialBills.isNotEmpty()) {
                repository.addBills(initialBills.map { it.copy(isDemo = false) })
            }
            repository.completeOnboarding(currency, reminderDays, remindersEnabled, loggingMode)
            navState.update { it.copy(currentScreen = PrimaryScreen.WALLET) }
        }
    }

    fun enableDemoData(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDemoMode(enabled)
            navState.update {
                it.copy(
                    activeSheet = ActiveSheet.None,
                    snackbarMessage = if (enabled) "Demo Data turned on" else "Switched back to your data"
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
            showMessage("Monthly budget updated")
        }
    }

    fun dismissChecklist() {
        viewModelScope.launch { repository.dismissChecklist() }
    }

    fun dismissBankPromo() {
        viewModelScope.launch { repository.dismissBankPromo() }
    }

    // CRUD: Cards
    fun saveCard(card: CardEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            if (card.id == 0L) {
                repository.addCard(card.copy(isDemo = isDemo, sortOrder = uiState.value.cards.size))
                showMessage("${card.bankName} added")
            } else {
                repository.updateCard(card)
                showMessage("${card.bankName} updated")
            }
            closeSheet()
        }
    }

    fun deleteCard(id: Long) {
        viewModelScope.launch {
            repository.deleteCard(id)
            closeSheet()
            showMessage("Card removed")
        }
    }

    fun markCardPaid(card: CardEntity) {
        viewModelScope.launch {
            repository.markCardStatementPaid(card)
            showMessage("Statement marked as paid")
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

    // CRUD: Transactions
    fun saveTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            if (tx.id == 0L) {
                repository.addTransaction(tx.copy(isDemo = isDemo))
                showMessage("Transaction logged")
            } else {
                repository.updateTransaction(tx)
                showMessage("Transaction updated")
            }
            closeSheet()
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            closeSheet()
            showMessage("Transaction deleted")
        }
    }

    // CRUD: Bills
    fun saveBill(bill: BillEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            if (bill.id == 0L) {
                repository.addBill(bill.copy(isDemo = isDemo))
                showMessage("${bill.name} added")
            } else {
                repository.updateBill(bill)
                showMessage("${bill.name} updated")
            }
            closeSheet()
        }
    }

    fun toggleBillPaid(bill: BillEntity) {
        viewModelScope.launch {
            repository.toggleBillPaid(bill)
        }
    }

    fun deleteBill(id: Long) {
        viewModelScope.launch {
            repository.deleteBill(id)
            closeSheet()
            showMessage("Bill removed")
        }
    }

    fun acceptBillInsight(insight: BillInsightEntity) {
        viewModelScope.launch {
            repository.acceptBillInsight(insight)
            showMessage("Bill updated")
        }
    }

    fun dismissBillInsight(id: Long) {
        viewModelScope.launch { repository.dismissBillInsight(id) }
    }

    // CRUD: Assets
    fun saveAsset(asset: AssetEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            if (asset.id == 0L) {
                repository.addAsset(asset.copy(isDemo = isDemo))
                showMessage("${asset.name} added")
            } else {
                repository.updateAsset(asset)
                showMessage("${asset.name} updated")
            }
            closeSheet()
        }
    }

    fun deleteAsset(id: Long) {
        viewModelScope.launch {
            repository.deleteAsset(id)
            closeSheet()
            showMessage("Asset deleted")
        }
    }

    // CRUD: Goals
    fun saveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            val isDemo = uiState.value.prefs.isDemoMode
            if (goal.id == 0L) {
                repository.addGoal(goal.copy(isDemo = isDemo))
                showMessage("${goal.name} goal created")
            } else {
                repository.updateGoal(goal)
                showMessage("${goal.name} updated")
            }
            closeSheet()
        }
    }

    fun contributeToGoal(goal: GoalEntity, amount: Long) {
        viewModelScope.launch {
            repository.contributeToGoal(goal, amount)
            showMessage("Added funds to ${goal.name}")
        }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteGoal(id)
            closeSheet()
            showMessage("Goal deleted")
        }
    }

    // Categories
    fun addCategory(name: String, type: String, colorHex: Long) {
        viewModelScope.launch {
            repository.addCategory(
                CategoryEntity(
                    name = name.trim(),
                    type = type,
                    iconKey = "label",
                    colorHex = colorHex,
                    isDefault = false
                )
            )
            showMessage("Category '$name' added")
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            repository.deleteCategory(id)
            showMessage("Category deleted")
        }
    }

    // Settings
    fun setCardDetailsVisible(visible: Boolean) {
        viewModelScope.launch { repository.setCardDetailsVisible(visible) }
    }

    fun setAutoLogBankPayments(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoLogBankPayments(enabled)
            showMessage(if (enabled) "Auto-log bank payments active" else "Auto-log bank payments paused")
        }
    }

    fun setAppLock(enabled: Boolean, pin: String? = null, method: String? = null) {
        viewModelScope.launch {
            repository.setAppLock(enabled, pin, method)
            showMessage(if (enabled) "App Lock enabled" else "App Lock disabled")
        }
    }

    fun updateUsername(username: String) {
        viewModelScope.launch {
            repository.setUsername(username)
            showMessage("Username updated")
        }
    }

    fun verifyEmail() {
        viewModelScope.launch {
            repository.setEmailVerified(true)
            showMessage("Verification link sent & verified")
        }
    }

    fun setTwoStep(enabled: Boolean) {
        viewModelScope.launch { repository.setTwoStepEnabled(enabled) }
    }

    fun generatePartnerCode() {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = (1..6).map { chars.random() }.joinToString("")
        val formatted = "${code.substring(0, 3)}-${code.substring(3)}"
        viewModelScope.launch {
            repository.setPartnerCode(formatted)
            showMessage("Invite code generated: $formatted")
        }
    }

    fun replayAppTour() {
        viewModelScope.launch {
            repository.replayOnboarding()
            closeSheet()
        }
    }

    fun eraseAllUserData() {
        viewModelScope.launch {
            repository.eraseUserData()
            closeSheet()
            showMessage("All local user data erased")
        }
    }

    fun logOut() {
        viewModelScope.launch {
            repository.logOut()
            closeSheet()
        }
    }
}
