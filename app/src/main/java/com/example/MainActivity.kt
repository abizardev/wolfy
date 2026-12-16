package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.example.ui.components.OpenDockMenu
import com.example.ui.components.WorthfulFloatingDockOverlay
import com.example.ui.screens.AccountSettingsSheetContent
import com.example.ui.screens.AddAssetSheetContent
import com.example.ui.screens.AddBillSheetContent
import com.example.ui.screens.AddCardSheetContent
import com.example.ui.screens.AddCashSheetContent
import com.example.ui.screens.AddGoalSheetContent
import com.example.ui.screens.AddTransactionSheetContent
import com.example.ui.screens.AppLockOverlayScreen
import com.example.ui.screens.AppLockSettingsSheetContent
import com.example.ui.screens.AssetsSuiteScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.CardDetailSheetContent
import com.example.ui.screens.CategoryBreakdownSheetContent
import com.example.ui.screens.CurrencyRatesSheetContent
import com.example.ui.screens.DemoDataPromptSheetContent
import com.example.ui.screens.EditBudgetSheetContent
import com.example.ui.screens.GetPremiumFreeSheetContent
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ManageCategoriesSheetContent
import com.example.ui.screens.OnboardingFlowScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PartnerSettingsSheetContent
import com.example.ui.screens.PortfolioSheetContent
import com.example.ui.screens.PremiumPaywallSheetContent
import com.example.ui.screens.QuickLogChatSheetContent
import com.example.ui.screens.ScanReceiptSheetContent
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StreakInfoSheetContent
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.WorthfulTheme
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.AssetsSubView
import com.example.ui.viewmodel.PrimaryScreen
import com.example.ui.viewmodel.WorthfulViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorthfulTheme {
                WorthfulAppRoot()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorthfulAppRoot(
    viewModel: WorthfulViewModel = viewModel()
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

    // 1. App Lock Overlay if locked
    if (state.nav.isAppLockedNow && state.prefs.appLockPin.isNotEmpty()) {
        AppLockOverlayScreen(
            expectedPin = state.prefs.appLockPin,
            onUnlocked = viewModel::unlockApp
        )
        return
    }

    // 2. First Open Auth Screen (Screenshot 001-002)
    if (!state.prefs.hasCompletedAuth) {
        AuthWelcomeScreen(
            onAuthCompleted = { username, email ->
                viewModel.completeAuth(username, email)
            }
        )
        return
    }

    // 3. 5-Step Setup Onboarding Flow (Screenshots 003-013)
    if (!state.prefs.hasCompletedOnboarding) {
        OnboardingFlowScreen(
            onStartDemoData = { viewModel.enableDemoData(true) },
            onFinishSetup = { currency, card, bills, days, remindersOn, loggingMode ->
                viewModel.completeOnboarding(currency, card, bills, days, remindersOn, loggingMode)
            }
        )
        return
    }

    // Back handling on secondary screens or expanded dock menus
    BackHandler(enabled = openDockMenu != OpenDockMenu.NONE || state.nav.currentScreen != PrimaryScreen.WALLET) {
        when {
            openDockMenu != OpenDockMenu.NONE -> openDockMenu = OpenDockMenu.NONE
            state.nav.currentScreen != PrimaryScreen.WALLET -> viewModel.navigateTo(PrimaryScreen.WALLET)
        }
    }

    // 4. Main Worthful App Shell
    Box(modifier = Modifier.fillMaxSize()) {
        when (state.nav.currentScreen) {
            PrimaryScreen.WALLET -> WalletScreen(
                state = state,
                onSelectFilter = viewModel::setWalletFilter,
                onSelectSort = viewModel::setCardSort,
                onReorderCard = viewModel::reorderCard,
                onToggleHideBalances = viewModel::toggleHideBalances,
                onDismissChecklist = viewModel::dismissChecklist,
                onOpenSheet = viewModel::openSheet,
                onNavigate = viewModel::navigateTo
            )
            PrimaryScreen.OVERVIEW -> OverviewScreen(
                state = state,
                onSelectMonth = viewModel::setSelectedMonthIndex,
                onOpenSheet = viewModel::openSheet,
                onNavigate = viewModel::navigateTo
            )
            PrimaryScreen.HISTORY -> HistoryScreen(
                state = state,
                onSelectMonth = viewModel::setSelectedMonthIndex,
                onSelectTypeFilter = viewModel::setHistoryTypeFilter,
                onDismissBankPromo = viewModel::dismissBankPromo,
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
            PrimaryScreen.ASSETS -> AssetsSuiteScreen(
                state = state,
                onSelectSubView = viewModel::setAssetsSubView,
                onSelectMonth = viewModel::setSelectedMonthIndex,
                onToggleHideBalances = viewModel::toggleHideBalances,
                onContributeGoal = viewModel::contributeToGoal,
                onOpenSheet = viewModel::openSheet
            )
            PrimaryScreen.SETTINGS -> SettingsScreen(
                state = state,
                onToggleDemoMode = viewModel::enableDemoData,
                onToggleCardDetails = viewModel::setCardDetailsVisible,
                onReplayAppTour = viewModel::replayAppTour,
                onOpenSheet = viewModel::openSheet,
                onNavigate = viewModel::navigateTo
            )
        }

        // Floating 3-Circle Worthful Dock + Speed Dials + Demo Banner
        WorthfulFloatingDockOverlay(
            currentScreen = state.nav.currentScreen,
            isDemoMode = state.prefs.isDemoMode,
            openMenu = openDockMenu,
            onOpenMenuChange = { openDockMenu = it },
            onNavigate = viewModel::navigateTo,
            onOpenAction = viewModel::openSheet,
            onTurnOffDemo = { viewModel.enableDemoData(false) }
        )

        // Snackbar above floating chrome
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (state.prefs.isDemoMode) 142.dp else 94.dp, start = 16.dp, end = 16.dp)
        )
    }

    // Active Modal Bottom Sheets
    val activeSheet = state.nav.activeSheet
    if (activeSheet !is ActiveSheet.None) {
        ModalBottomSheet(
            onDismissRequest = viewModel::closeSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CanvasBackground,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            when (activeSheet) {
                is ActiveSheet.AddTransaction -> AddTransactionSheetContent(
                    cards = state.cards,
                    categories = state.categories,
                    currency = state.activeCurrency,
                    preselectedCardId = activeSheet.preselectedCardId,
                    editing = activeSheet.editing,
                    onSave = viewModel::saveTransaction,
                    onDelete = if (activeSheet.editing != null) viewModel::deleteTransaction else null,
                    onAddCategory = viewModel::addCategory,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.QuickLogChat -> QuickLogChatSheetContent(
                    currency = state.activeCurrency,
                    cards = state.cards,
                    onConfirmSave = viewModel::saveTransaction,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.ScanReceipt -> ScanReceiptSheetContent(
                    currency = state.activeCurrency,
                    cards = state.cards,
                    onSaveReceipt = viewModel::saveTransaction,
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
                is ActiveSheet.AddAsset -> AddAssetSheetContent(
                    defaultCurrency = state.activeCurrency,
                    editing = activeSheet.editing,
                    onSave = viewModel::saveAsset,
                    onDelete = if (activeSheet.editing != null) viewModel::deleteAsset else null,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AddGoal -> AddGoalSheetContent(
                    editing = activeSheet.editing,
                    onSave = viewModel::saveGoal,
                    onDelete = if (activeSheet.editing != null) viewModel::deleteGoal else null,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.CardDetail -> {
                    val card = state.cards.find { it.id == activeSheet.cardId }
                    if (card != null) {
                        CardDetailSheetContent(
                            card = card,
                            transactions = state.transactions,
                            monthLabel = state.selectedMonthLabel,
                            onPrevMonth = { viewModel.setSelectedMonthIndex(state.nav.selectedMonthIndex - 1) },
                            onNextMonth = { viewModel.setSelectedMonthIndex(state.nav.selectedMonthIndex + 1) },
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
                is ActiveSheet.Portfolio -> PortfolioSheetContent(
                    assets = state.assets,
                    hide = state.prefs.hideBalances,
                    onOpenGoals = {
                        viewModel.closeSheet()
                        viewModel.setAssetsSubView(AssetsSubView.GOALS)
                        viewModel.navigateTo(PrimaryScreen.ASSETS)
                    },
                    onRefreshPrices = { viewModel.showMessage("Portfolio prices updated") },
                    onClose = viewModel::closeSheet
                )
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
                    onOpenPremium = { viewModel.openSheet(ActiveSheet.PremiumPaywall) },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.CurrencyRates -> CurrencyRatesSheetContent(
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.CategoryBreakdown -> CategoryBreakdownSheetContent(
                    transactions = state.transactions,
                    currency = state.activeCurrency,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.GetPremiumFree -> GetPremiumFreeSheetContent(
                    onClaim = {
                        viewModel.closeSheet()
                        viewModel.showMessage("Reward claim submitted for review")
                    },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AccountSettings -> AccountSettingsSheetContent(
                    prefs = state.prefs,
                    onUpdateUsername = viewModel::updateUsername,
                    onVerifyEmail = viewModel::verifyEmail,
                    onToggleTwoStep = viewModel::setTwoStep,
                    onOpenPaywall = { viewModel.openSheet(ActiveSheet.PremiumPaywall) },
                    onLogOut = viewModel::logOut,
                    onEraseData = viewModel::eraseAllUserData,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.AppLockSettings -> AppLockSettingsSheetContent(
                    prefs = state.prefs,
                    onUpdateLock = viewModel::setAppLock,
                    onTestLockNow = viewModel::lockAppNow,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.PartnerSettings -> PartnerSettingsSheetContent(
                    partnerCode = state.prefs.partnerCode,
                    onGenerateCode = viewModel::generatePartnerCode,
                    onJoinCode = { viewModel.showMessage("Linked with partner code $it") },
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.PremiumPaywall -> PremiumPaywallSheetContent(
                    trialDaysLeft = state.prefs.trialDaysLeft,
                    onClose = viewModel::closeSheet
                )
                is ActiveSheet.ManageCategories -> ManageCategoriesSheetContent(
                    type = activeSheet.type,
                    categories = state.categories,
                    onAddCategory = viewModel::addCategory,
                    onDeleteCategory = viewModel::deleteCategory,
                    onClose = viewModel::closeSheet
                )
                ActiveSheet.None -> Unit
            }
        }
    }
}
