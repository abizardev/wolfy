package com.abizar.wolfy

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abizar.wolfy.ui.components.OpenDockMenu
import com.abizar.wolfy.ui.components.QuickActionsSheetContent
import com.abizar.wolfy.ui.components.WolfyFloatingDockOverlay
import com.abizar.wolfy.ui.screens.AccountSettingsSheetContent
import com.abizar.wolfy.ui.screens.AddBillSheetContent
import com.abizar.wolfy.ui.screens.AddCardSheetContent
import com.abizar.wolfy.ui.screens.AddCashSheetContent
import com.abizar.wolfy.ui.screens.AddTransactionSheetContent
import com.abizar.wolfy.ui.screens.AppLockOverlayScreen
import com.abizar.wolfy.ui.screens.AppLockSettingsSheetContent
import com.abizar.wolfy.ui.screens.AuthWelcomeScreen
import com.abizar.wolfy.ui.screens.BillsScreen
import com.abizar.wolfy.ui.screens.CardDetailSheetContent
import com.abizar.wolfy.ui.screens.CategoryBreakdownSheetContent
import com.abizar.wolfy.ui.screens.CurrencyRatesSheetContent
import com.abizar.wolfy.ui.screens.DemoDataPromptSheetContent
import com.abizar.wolfy.ui.screens.EditBudgetSheetContent
import com.abizar.wolfy.ui.screens.ExportReportSheetContent
import com.abizar.wolfy.ui.screens.HistoryScreen
import com.abizar.wolfy.ui.screens.ManageCategoriesSheetContent
import com.abizar.wolfy.ui.screens.OverviewScreen
import com.abizar.wolfy.ui.screens.PendingNotificationsSheetContent
import com.abizar.wolfy.ui.screens.QuickLogChatSheetContent
import com.abizar.wolfy.ui.screens.ScanReceiptSheetContent
import com.abizar.wolfy.ui.screens.SettingsScreen
import com.abizar.wolfy.ui.screens.StreakInfoSheetContent
import com.abizar.wolfy.ui.screens.WalletScreen
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.WolfyTheme
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.PrimaryScreen
import com.abizar.wolfy.ui.viewmodel.WolfyViewModel

class MainActivity : ComponentActivity() {

    private val wolfyViewModel: WolfyViewModel by viewModels()
    private var wentBackground = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        wolfyViewModel.handleNotificationIntent(intent)
        setContent {
            val state by wolfyViewModel.uiState.collectAsStateWithLifecycle()
            WolfyTheme(language = state.prefs.appLanguage) {
                WolfyAppRoot(viewModel = wolfyViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        wolfyViewModel.handleNotificationIntent(intent)
    }

    override fun onStop() {
        super.onStop()
        wentBackground = true
    }

    override fun onResume() {
        super.onResume()
        wolfyViewModel.onAppResumeRefresh()
        if (wentBackground) {
            wentBackground = false
            wolfyViewModel.lockAppIfEnabled()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WolfyAppRoot(
    viewModel: WolfyViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var openDockMenu by remember { mutableStateOf(OpenDockMenu.NONE) }

    LaunchedEffect(state.nav.snackbarMessage) {
        val msg = state.nav.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    if (!state.isLoaded) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    // 1. Cryptographic PIN Lock Screen (no backdoor, no IME keyboard)
    if (state.nav.isAppLockedNow && state.prefs.appLockEnabled && state.prefs.hasConfiguredPin) {
        AppLockOverlayScreen(
            lockoutUntilMillis = state.prefs.pinLockoutUntilMillis,
            failedAttempts = state.prefs.pinFailedAttempts,
            errorMessage = state.pinScreenState.errorMessage,
            onVerifyPin = { pin, onFinished ->
                viewModel.verifyPinInput(pin, onFinished)
            }
        )
        return
    }

    // 2. Clean Single-Screen Welcome (Supabase Cloud, Offline, or Demo -> straight to Beranda)
    if (!state.prefs.hasCompletedAuth) {
        AuthWelcomeScreen(
            language = state.prefs.appLanguage,
            cloudAuthState = state.cloudAuthState,
            onChangeLanguage = viewModel::setAppLanguage,
            onSignInCloud = viewModel::signInCloud,
            onSignUpCloud = viewModel::signUpCloud,
            onContinueOffline = viewModel::completeOfflineAuth,
            onStartDemo = { viewModel.enableDemoData(true) }
        )
        return
    }

    // Back handling on secondary tabs
    BackHandler(enabled = openDockMenu != OpenDockMenu.NONE || state.nav.currentScreen != PrimaryScreen.WALLET) {
        when {
            openDockMenu != OpenDockMenu.NONE -> openDockMenu = OpenDockMenu.NONE
            state.nav.currentScreen != PrimaryScreen.WALLET -> viewModel.navigateTo(PrimaryScreen.WALLET)
        }
    }

    // 3. Main Wolfy 5-Tab App Shell
    Box(modifier = Modifier.fillMaxSize()) {
        when (state.nav.currentScreen) {
            PrimaryScreen.WALLET -> WalletScreen(
                state = state,
                onSelectFilter = viewModel::setWalletFilter,
                onSelectSort = viewModel::setCardSort,
                onReorderCard = viewModel::reorderCard,
                onToggleHideBalances = viewModel::toggleHideBalances,
                onDismissChecklist = viewModel::dismissChecklist,
                onApprovePending = { pending ->
                    viewModel.approvePendingNotification(pending.id)
                },
                onDismissPending = viewModel::dismissPendingNotification,
                onChangePendingCategory = viewModel::updatePendingCategory,
                onOpenSheet = viewModel::openSheet,
                onNavigate = viewModel::navigateTo
            )
            PrimaryScreen.OVERVIEW -> OverviewScreen(
                state = state,
                onSelectMonth = viewModel::setSelectedMonthIndex,
                onSelectCustomRange = viewModel::setCustomDateRange,
                onOpenSheet = viewModel::openSheet,
                onNavigate = viewModel::navigateTo
            )
            PrimaryScreen.HISTORY -> HistoryScreen(
                state = state,
                onSelectMonth = viewModel::setSelectedMonthIndex,
                onSelectTypeFilter = viewModel::setHistoryTypeFilter,
                onOpenSheet = viewModel::openSheet
            )
            PrimaryScreen.BILLS -> BillsScreen(
                state = state,
                onToggleCalendarMode = viewModel::setBillsCalendarMode,
                onToggleHideBalances = viewModel::toggleHideBalances,
                onToggleBillPaid = viewModel::toggleBillPaid,
                onAcceptInsight = viewModel::acceptBillInsight,
                onDismissInsight = viewModel::dismissBillInsight,
                onOpenSheet = viewModel::openSheet
            )
            PrimaryScreen.SETTINGS -> SettingsScreen(
                state = state,
                onToggleDemoMode = viewModel::enableDemoData,
                onToggleCardDetails = viewModel::setCardDetailsVisible,
                onToggleAutoLogBank = viewModel::setAutoLogBankPayments,
                onToggleAiCategorize = viewModel::setAiCategorizeEnabled,
                onSetLanguage = viewModel::setAppLanguage,
                onSyncNow = viewModel::syncCloudNow,
                onOpenSheet = viewModel::openSheet,
                onNavigate = viewModel::navigateTo
            )
        }

        // Floating 5-Tab Navigation Capsule + Demo Banner
        WolfyFloatingDockOverlay(
            currentScreen = state.nav.currentScreen,
            isDemoMode = state.prefs.isDemoMode,
            openMenu = openDockMenu,
            onOpenMenuChange = { openDockMenu = it },
            onNavigate = viewModel::navigateTo,
            onOpenAction = viewModel::openSheet,
            onTurnOffDemo = { viewModel.enableDemoData(false) }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 128.dp, start = 16.dp, end = 16.dp)
        )
    }

    // 4. Modal Bottom Sheets
    val activeSheet = state.nav.activeSheet
    if (activeSheet !is ActiveSheet.None) {
        ModalBottomSheet(
            onDismissRequest = viewModel::closeSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CanvasBackground,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            when (activeSheet) {
                is ActiveSheet.QuickActions -> QuickActionsSheetContent(
                    onSelectAction = { next -> viewModel.openSheet(next) },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AddTransaction -> AddTransactionSheetContent(
                    cards = state.cards,
                    categories = state.categories,
                    currency = state.activeCurrency,
                    preselectedCardId = activeSheet.preselectedCardId,
                    editing = activeSheet.editing,
                    pendingPrefill = activeSheet.pendingPrefill,
                    onSave = viewModel::saveTransaction,
                    onDelete = if (activeSheet.editing != null) viewModel::deleteTransaction else null,
                    onAddCategory = viewModel::addCategory,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.QuickLogChat -> QuickLogChatSheetContent(
                    currency = state.activeCurrency,
                    cards = state.cards,
                    onConfirmSave = { tx -> viewModel.saveTransaction(tx, null) },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.ScanReceipt -> ScanReceiptSheetContent(
                    currency = state.activeCurrency,
                    cards = state.cards,
                    categories = state.categories,
                    scanState = state.receiptScanState,
                    onPickImageUri = viewModel::scanReceiptUri,
                    onResetScan = viewModel::resetReceiptScan,
                    onConfirmSaveDraft = { tx -> viewModel.saveTransaction(tx, null) },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AddCard -> AddCardSheetContent(
                    defaultCurrency = state.activeCurrency,
                    editing = activeSheet.editing,
                    onSave = viewModel::saveCard,
                    onDelete = if (activeSheet.editing != null) viewModel::deleteCard else null,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AddCash -> AddCashSheetContent(
                    defaultCurrency = state.activeCurrency,
                    onSave = viewModel::saveCard,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AddBill -> AddBillSheetContent(
                    defaultCurrency = state.activeCurrency,
                    cards = state.cards,
                    editing = activeSheet.editing,
                    onSave = viewModel::saveBill,
                    onDelete = if (activeSheet.editing != null) viewModel::deleteBill else null,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.CardDetail -> {
                    val card = state.cards.find { it.id == activeSheet.cardId }
                    if (card != null) {
                        CardDetailSheetContent(
                            card = card,
                            transactions = state.transactions,
                            monthOptions = state.monthOptions,
                            selectedMonthIndex = state.nav.selectedMonthIndex,
                            hideBalances = state.prefs.hideBalances,
                            onSelectMonthIndex = viewModel::setSelectedMonthIndex,
                            onMarkPaid = { viewModel.markCardPaid(card) },
                            onEditCard = { viewModel.openSheet(ActiveSheet.AddCard(editing = card)) },
                            onDeleteCard = { viewModel.deleteCard(card.id) },
                            onAddTransactionForCard = { viewModel.openSheet(ActiveSheet.AddTransaction(preselectedCardId = card.id)) },
                            onEditTransaction = { tx -> viewModel.openSheet(ActiveSheet.AddTransaction(editing = tx)) },
                            onClose = viewModel::closeSheet
                        )
                    } else {
                        viewModel.closeSheet()
                    }
                }
                is ActiveSheet.DemoDataPrompt -> DemoDataPromptSheetContent(
                    onTurnOn = { viewModel.enableDemoData(true) },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.EditBudget -> EditBudgetSheetContent(
                    currentBudget = state.activeMonthlyBudget,
                    currency = state.activeCurrency,
                    onSave = viewModel::setMonthlyBudget,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.StreakInfo -> StreakInfoSheetContent(
                    streakCount = state.activeStreak,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.CurrencyRates -> CurrencyRatesSheetContent(
                    activeCurrency = state.activeCurrency,
                    onSelectCurrency = viewModel::setMainCurrency,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.CategoryBreakdown -> CategoryBreakdownSheetContent(
                    transactions = state.transactions,
                    currency = state.activeCurrency,
                    hide = state.prefs.hideBalances,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AccountSettings -> AccountSettingsSheetContent(
                    prefs = state.prefs,
                    cloudAuthState = state.cloudAuthState,
                    onUpdateUsername = viewModel::updateUsername,
                    onSignInCloud = viewModel::signInCloud,
                    onSignUpCloud = viewModel::signUpCloud,
                    onSyncNow = viewModel::syncCloudNow,
                    onLogOut = viewModel::logOut,
                    onEraseData = viewModel::eraseAllUserData,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AppLockSettings -> AppLockSettingsSheetContent(
                    prefs = state.prefs,
                    onConfigurePin = viewModel::configurePinLock,
                    onLockNow = viewModel::lockAppIfEnabled,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.ManageCategories -> ManageCategoriesSheetContent(
                    type = activeSheet.type,
                    categories = state.categories,
                    onAddCategory = viewModel::addCategory,
                    onDeleteCategory = viewModel::deleteCategory,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.PendingNotifications -> PendingNotificationsSheetContent(
                    items = state.pendingNotifications,
                    categories = state.categories,
                    onApprove = { p -> viewModel.approvePendingNotification(p.id) },
                    onDismiss = viewModel::dismissPendingNotification,
                    onChangeCategory = viewModel::updatePendingCategory,
                    onOpenManualAmount = { p -> viewModel.openSheet(ActiveSheet.AddTransaction(pendingPrefill = p)) },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.ExportReport -> ExportReportSheetContent(
                    onExport = viewModel::exportTransactionsReport,
                    onClose = viewModel::closeSheet
                )
                ActiveSheet.None -> Unit
            }
        }
    }
}
