package com.abizar.wolfy.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.CategoryEntity
import com.abizar.wolfy.data.local.PendingNotificationEntity
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.WolfyCardFace
import com.abizar.wolfy.ui.components.WolfyDropdownMenu
import com.abizar.wolfy.ui.components.WolfyDropdownOption
import com.abizar.wolfy.ui.components.colorForCategory
import com.abizar.wolfy.ui.components.currencySymbol
import com.abizar.wolfy.ui.components.formatCompact
import com.abizar.wolfy.ui.components.formatNumber
import com.abizar.wolfy.ui.components.formatOrdinal
import com.abizar.wolfy.ui.components.formatShortDateTime
import com.abizar.wolfy.ui.components.iconForKey
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.CardSurface
import com.abizar.wolfy.ui.theme.HairlineDivider
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.NegativeRed
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PositiveGreen
import com.abizar.wolfy.ui.theme.PositivePillBg
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleInk
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCarbon
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.theme.TallyOrangeSoft
import com.abizar.wolfy.ui.theme.WarningAmber
import com.abizar.wolfy.ui.theme.WarningPillBg
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.CalendarMonthOption
import com.abizar.wolfy.ui.viewmodel.CardSort
import com.abizar.wolfy.ui.viewmodel.PrimaryScreen
import com.abizar.wolfy.ui.viewmodel.WalletFilter
import com.abizar.wolfy.ui.viewmodel.WolfyUiState

@Composable
fun WalletScreen(
    state: WolfyUiState,
    onSelectFilter: (WalletFilter) -> Unit,
    onSelectSort: (CardSort) -> Unit,
    onReorderCard: (CardEntity, Boolean) -> Unit,
    onToggleHideBalances: () -> Unit,
    onDismissChecklist: () -> Unit,
    onApprovePending: (PendingNotificationEntity) -> Unit,
    onDismissPending: (Long) -> Unit,
    onChangePendingCategory: (Long, String) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val hide = state.prefs.hideBalances
    var showWalletDropdown by remember { mutableStateOf(false) }
    var showSortDropdown by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }

    val filteredCards = remember(state.cards, state.nav.walletFilter, state.nav.cardSort) {
        val base = when (state.nav.walletFilter) {
            WalletFilter.ALL -> state.cards
            WalletFilter.CREDIT -> state.cards.filter { it.isCreditLike }
            WalletFilter.DEBIT -> state.cards.filter { it.cardType == "DEBIT" }
            WalletFilter.EWALLET -> state.cards.filter { it.cardType == "EWALLET" }
            WalletFilter.OTHER -> state.cards.filter { it.cardType == "CASH" || it.cardType == "LOAN" }
        }
        when (state.nav.cardSort) {
            CardSort.MOST_USED -> base.sortedWith(compareBy<CardEntity> { it.sortOrder }.thenByDescending { it.usageCount })
            CardSort.HIGHEST_BALANCE -> base.sortedByDescending { it.remainingAmount }
            CardSort.NAME -> base.sortedBy { it.bankName }
        }
    }

    val activeCurrency = state.activeCurrency
    val availableDebit = filteredCards.filter { !it.isCreditLike }.sumOf { it.balanceOrLimit }
    val creditUsedTotal = filteredCards.filter { it.isCreditLike }.sumOf { it.totalUsed }
    val creditLimitTotal = filteredCards.filter { it.isCreditLike }.sumOf { it.balanceOrLimit }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Wolfy Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .testTag("wallet_filter_dropdown_button")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { showWalletDropdown = true }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PrimaryButtonDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.prefs.username.take(1).uppercase().ifBlank { "W" },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${s.greetingMorning} ${state.prefs.username.substringBefore(" ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedInk
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = state.nav.walletFilter.display(s.langCode),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ObsidianInk
                                )
                                Spacer(Modifier.width(4.dp))
                                SolarIcon(
                                    iconRes = SolarIcons.ChevronDown,
                                    contentDescription = "Filter dompet",
                                    tint = ObsidianInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    WolfyDropdownMenu(
                        expanded = showWalletDropdown,
                        onDismissRequest = { showWalletDropdown = false },
                        options = WalletFilter.entries.map { filter ->
                            WolfyDropdownOption(
                                value = filter,
                                label = filter.display(s.langCode),
                                iconRes = when (filter) {
                                    WalletFilter.ALL -> SolarIcons.Wallet
                                    WalletFilter.CREDIT -> SolarIcons.Card
                                    WalletFilter.DEBIT -> SolarIcons.Card2
                                    WalletFilter.EWALLET -> SolarIcons.Smartphone
                                    WalletFilter.OTHER -> SolarIcons.Banknote
                                }
                            )
                        },
                        selectedValue = state.nav.walletFilter,
                        onSelect = { onSelectFilter(it) }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderCircleAction(
                        iconRes = if (hide) SolarIcons.EyeClosed else SolarIcons.Eye,
                        contentDescription = if (isId) "Sembunyikan saldo" else "Hide balances",
                        testTag = "hide_balance_button",
                        onClick = onToggleHideBalances
                    )
                    HeaderCircleAction(
                        iconRes = SolarIcons.Add,
                        contentDescription = if (isId) "Aksi cepat" else "Quick actions",
                        testTag = "wallet_quick_add_button",
                        isPrimary = true,
                        onClick = { onOpenSheet(ActiveSheet.QuickActions) }
                    )
                    Box {
                        HeaderCircleAction(
                            iconRes = SolarIcons.MoreDots,
                            contentDescription = if (isId) "Urutkan kartu" else "Sort cards",
                            testTag = "card_sort_menu_button",
                            onClick = { showSortDropdown = true }
                        )
                        val sortOptions = remember(s.langCode) {
                            CardSort.entries.map { sort ->
                                WolfyDropdownOption<String>(
                                    value = sort.name,
                                    label = sort.display(s.langCode),
                                    iconRes = SolarIcons.SortVertical
                                )
                            } + WolfyDropdownOption(
                                value = "TOGGLE_REORDER",
                                label = if (isId) "Atur Urutan Kartu" else "Reorder Cards",
                                iconRes = SolarIcons.Reorder
                            )
                        }
                        WolfyDropdownMenu(
                            expanded = showSortDropdown,
                            onDismissRequest = { showSortDropdown = false },
                            options = sortOptions,
                            selectedValue = state.nav.cardSort.name,
                            onSelect = { selectedKey ->
                                if (selectedKey == "TOGGLE_REORDER") {
                                    reorderMode = !reorderMode
                                } else {
                                    CardSort.entries.find { it.name == selectedKey }?.let(onSelectSort)
                                }
                            }
                        )
                    }
                }
            }
        }

        // 2. Hero Balance Card (Orange Fluted Gradient)
        item {
            WolfyHeroBalanceCard(
                currency = activeCurrency,
                availableDebit = availableDebit,
                creditUsed = creditUsedTotal,
                creditLimit = creditLimitTotal,
                hideBalances = hide,
                onTapAddTx = { onOpenSheet(ActiveSheet.AddTransaction()) },
                onTapScan = { onOpenSheet(ActiveSheet.ScanReceipt) },
                onTapBills = { onNavigate(PrimaryScreen.BILLS) },
                onTapRates = { onOpenSheet(ActiveSheet.CurrencyRates) }
            )
        }

        // 3. Pending Bank/E-Wallet Notifications Queue (Catat / Tolak / Ganti kategori)
        if (state.pendingNotifications.isNotEmpty() && !state.prefs.isDemoMode) {
            item {
                PendingNotificationQueueCard(
                    items = state.pendingNotifications,
                    expenseCategories = state.categories.filter { it.type == "EXPENSE" },
                    incomeCategories = state.categories.filter { it.type == "INCOME" },
                    onApprove = onApprovePending,
                    onDismiss = onDismissPending,
                    onChangeCategory = onChangePendingCategory,
                    onOpenFullAmount = { item ->
                        onOpenSheet(ActiveSheet.AddTransaction(pendingPrefill = item))
                    },
                    onOpenQueueSheet = {
                        onOpenSheet(ActiveSheet.PendingNotifications())
                    }
                )
            }
        }

        // 4. 4-step Onboarding Checklist (Assets removed cleanly)
        if (!state.prefs.checklistDismissed) {
            item {
                WolfyChecklistCard(
                    hasCard = state.cards.isNotEmpty(),
                    hasTransaction = state.transactions.isNotEmpty(),
                    hasBill = state.bills.isNotEmpty(),
                    hasBudget = state.activeMonthlyBudget > 0L,
                    onDismiss = onDismissChecklist,
                    onAction = { step ->
                        when (step) {
                            0 -> onOpenSheet(ActiveSheet.AddCard())
                            1 -> onOpenSheet(ActiveSheet.AddTransaction())
                            2 -> onOpenSheet(ActiveSheet.AddBill())
                            3 -> onOpenSheet(ActiveSheet.EditBudget)
                        }
                    }
                )
            }
        }

        // 5. Wallet Summary Breakdown (Debit vs Credit)
        if (filteredCards.isNotEmpty()) {
            item {
                WalletBreakdownSummaryCard(
                    cards = filteredCards,
                    currency = activeCurrency,
                    hide = hide
                )
            }
        }

        // 6. Overlapping Card Deck (or Empty Card State)
        item {
            if (filteredCards.isEmpty()) {
                EmptyCardStateCard(
                    onAddCard = { onOpenSheet(ActiveSheet.AddCard()) }
                )
            } else {
                OverlappingCardDeck(
                    cards = filteredCards,
                    hideBalances = hide,
                    reorderMode = reorderMode,
                    onDoneReorder = { reorderMode = false },
                    onReorder = onReorderCard,
                    onCardClick = { card -> onOpenSheet(ActiveSheet.CardDetail(card.id)) }
                )
            }
        }

        // 7. Recent Transactions Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.recentTransactions,
                        style = MaterialTheme.typography.titleLarge,
                        color = ObsidianInk
                    )
                    if (state.transactions.isNotEmpty()) {
                        TextButton(
                            onClick = { onNavigate(PrimaryScreen.HISTORY) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = s.seeAll,
                                color = TallyOrange,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                if (state.transactions.isEmpty()) {
                    EmptyTransactionsCard(
                        onAddTx = { onOpenSheet(ActiveSheet.AddTransaction()) }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            val recent = state.transactions.take(6)
                            recent.forEachIndexed { idx, tx ->
                                WalletTransactionRow(
                                    tx = tx,
                                    hide = hide,
                                    onClick = { onOpenSheet(ActiveSheet.AddTransaction(editing = tx)) }
                                )
                                if (idx < recent.lastIndex) {
                                    HorizontalDivider(
                                        color = HairlineDivider,
                                        modifier = Modifier.padding(horizontal = 18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCircleAction(
    iconRes: Int,
    contentDescription: String,
    testTag: String,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (isPrimary) PrimaryButtonDark else Color.White,
        border = if (isPrimary) null else BorderStroke(1.dp, TallyCardBorder),
        onClick = onClick,
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            SolarIcon(
                iconRes = iconRes,
                contentDescription = contentDescription,
                tint = if (isPrimary) Color.White else ObsidianInk,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun WolfyHeroBalanceCard(
    currency: String,
    availableDebit: Long,
    creditUsed: Long,
    creditLimit: Long,
    hideBalances: Boolean,
    onTapAddTx: () -> Unit,
    onTapScan: () -> Unit,
    onTapBills: () -> Unit,
    onTapRates: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = TallyOrange,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp), spotColor = TallyOrange.copy(alpha = 0.28f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFF5A26), TallyOrange, Color(0xFFE03419))
                    )
                )
        ) {
            // Subtle Fluted Vertical Stripes (referencing reference UI hero card)
            Canvas(modifier = Modifier.matchParentSize()) {
                val stripes = 18
                val w = size.width / stripes
                for (i in 0 until stripes) {
                    if (i % 2 == 0) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
                            start = Offset(i * w, 0f),
                            end = Offset(i * w, size.height),
                            strokeWidth = w * 0.45f
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.availableBalance,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.Black.copy(alpha = 0.22f),
                        onClick = onTapRates,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currency,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "${currencySymbol(currency)} ${formatNumber(availableDebit, hideBalances)}",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (creditLimit > 0L || creditUsed > 0L) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${s.creditUsed}: ${currencySymbol(currency)} ${formatNumber(creditUsed, hideBalances)} / ${formatCompact(creditLimit, hideBalances)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Glassmorphic Quick Action Bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Black.copy(alpha = 0.22f),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HeroQuickPill(
                            iconRes = SolarIcons.Add,
                            label = if (isId) "Catat" else "Log",
                            tag = "hero_add_tx",
                            onClick = onTapAddTx
                        )
                        HeroQuickPill(
                            iconRes = SolarIcons.Camera,
                            label = if (isId) "Scan Struk" else "Scan",
                            tag = "hero_scan_receipt",
                            onClick = onTapScan
                        )
                        HeroQuickPill(
                            iconRes = SolarIcons.Bill,
                            label = s.navBills,
                            tag = "hero_open_bills",
                            onClick = onTapBills
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroQuickPill(
    iconRes: Int,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SolarIcon(iconRes, contentDescription = label, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}

@Composable
private fun PendingNotificationQueueCard(
    items: List<PendingNotificationEntity>,
    expenseCategories: List<CategoryEntity>,
    incomeCategories: List<CategoryEntity>,
    onApprove: (PendingNotificationEntity) -> Unit,
    onDismiss: (Long) -> Unit,
    onChangeCategory: (Long, String) -> Unit,
    onOpenFullAmount: (PendingNotificationEntity) -> Unit,
    onOpenQueueSheet: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val first = items.first()
    var showCatDropdown by remember(first.id) { mutableStateOf(false) }
    val cats = if (first.txType == "INCOME") incomeCategories else expenseCategories

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, TallyOrange.copy(alpha = 0.45f)),
        modifier = Modifier
            .testTag("pending_notif_queue_card")
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(TallyOrangeSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        SolarIcon(SolarIcons.BellRing, contentDescription = null, tint = TallyOrange, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${s.notifQueueTitle} (${items.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk
                        )
                        Text(
                            text = "${first.sourceApp} · ${formatShortDateTime(first.timestampMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedInk
                        )
                    }
                }
                if (items.size > 1) {
                    TextButton(
                        onClick = onOpenQueueSheet,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(s.seeAll, color = TallyOrange, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = first.merchant.ifBlank { first.rawTitle },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (first.isAmountHidden || first.amount == null) {
                            s.notifHiddenAmountHint
                        } else {
                            "${if (first.txType == "INCOME") "+" else "-"}Rp ${formatNumber(first.amount)}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            first.isAmountHidden || first.amount == null -> WarningAmber
                            first.txType == "INCOME" -> PositiveGreen
                            else -> ObsidianInk
                        }
                    )
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = SubtleSurface,
                        onClick = { showCatDropdown = true },
                        modifier = Modifier
                            .testTag("pending_change_cat_button")
                            .minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = first.suggestedCategory,
                                style = MaterialTheme.typography.labelMedium,
                                color = ObsidianInk,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(4.dp))
                            SolarIcon(SolarIcons.ChevronDown, contentDescription = s.notifChangeCategory, tint = ObsidianInk, modifier = Modifier.size(13.dp))
                        }
                    }

                    WolfyDropdownMenu(
                        expanded = showCatDropdown,
                        onDismissRequest = { showCatDropdown = false },
                        options = cats.map { cat ->
                            WolfyDropdownOption(
                                value = cat.name,
                                label = cat.name,
                                iconRes = iconForKey(cat.iconKey)
                            )
                        },
                        selectedValue = first.suggestedCategory,
                        onSelect = { newCat -> onChangeCategory(first.id, newCat) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = PrimaryButtonDark,
                    onClick = {
                        if (first.isAmountHidden || first.amount == null) {
                            onOpenFullAmount(first)
                        } else {
                            onApprove(first)
                        }
                    },
                    modifier = Modifier
                        .testTag("pending_record_button")
                        .minimumInteractiveComponentSize()
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = s.notifRecord,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = SubtleSurface,
                    onClick = { onDismiss(first.id) },
                    modifier = Modifier
                        .testTag("pending_dismiss_button")
                        .minimumInteractiveComponentSize()
                        .height(44.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = s.notifDismiss,
                            color = MutedInk,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WolfyChecklistCard(
    hasCard: Boolean,
    hasTransaction: Boolean,
    hasBill: Boolean,
    hasBudget: Boolean,
    onDismiss: () -> Unit,
    onAction: (Int) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val steps = if (isId) {
        listOf(
            "Tambah kartu bank atau e-wallet" to hasCard,
            "Catat transaksi pertama" to hasTransaction,
            "Tambah tagihan bulanan" to hasBill,
            "Atur batas pengeluaran bulanan" to hasBudget
        )
    } else {
        listOf(
            "Add your first card or e-wallet" to hasCard,
            "Log your first transaction" to hasTransaction,
            "Add a monthly recurring bill" to hasBill,
            "Set a monthly spending budget" to hasBudget
        )
    }
    val completedCount = steps.count { it.second }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isId) "Mulai dengan Wolfy ($completedCount/4)" else "Getting started ($completedCount/4)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianInk
                )
                Surface(
                    shape = CircleShape,
                    color = SubtleSurface,
                    onClick = onDismiss,
                    modifier = Modifier
                        .testTag("dismiss_checklist_button")
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        SolarIcon(SolarIcons.Close, contentDescription = s.close, tint = MutedInk, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { completedCount / 4f },
                color = TallyOrange,
                trackColor = SubtleSurface,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
            Spacer(Modifier.height(12.dp))

            steps.forEachIndexed { idx, (label, done) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onAction(idx) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SolarIcon(
                        iconRes = if (done) SolarIcons.CheckCircle else SolarIcons.Circle,
                        contentDescription = null,
                        tint = if (done) PositiveGreen else MutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (done) MutedInk else ObsidianInk,
                        fontWeight = if (done) FontWeight.Normal else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (!done) {
                        SolarIcon(SolarIcons.ChevronRight, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletBreakdownSummaryCard(
    cards: List<CardEntity>,
    currency: String,
    hide: Boolean
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val debitCount = cards.count { !it.isCreditLike }
    val creditCount = cards.count { it.isCreditLike }
    val debitSum = cards.filter { !it.isCreditLike }.sumOf { it.balanceOrLimit }
    val creditLimit = cards.filter { it.isCreditLike }.sumOf { it.balanceOrLimit }
    val creditUsed = cards.filter { it.isCreditLike }.sumOf { it.totalUsed }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isId) "Debit & Tunai ($debitCount)" else "Debit & Wallets ($debitCount)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedInk
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${currencySymbol(currency)}${formatCompact(debitSum, hide)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianInk
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(38.dp)
                    .background(HairlineDivider)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isId) "Kredit Terpakai ($creditCount)" else "Credit Used ($creditCount)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedInk
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${currencySymbol(currency)}${formatCompact(creditUsed, hide)} / ${formatCompact(creditLimit, hide)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (creditUsed > 0L) TallyOrange else ObsidianInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OverlappingCardDeck(
    cards: List<CardEntity>,
    hideBalances: Boolean,
    reorderMode: Boolean,
    onDoneReorder: () -> Unit,
    onReorder: (CardEntity, Boolean) -> Unit,
    onCardClick: (CardEntity) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    Column(modifier = Modifier.fillMaxWidth()) {
        if (reorderMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isId) "Ketuk panah untuk atur urutan" else "Tap arrows to reorder",
                    style = MaterialTheme.typography.labelLarge,
                    color = TallyOrange
                )
                TextButton(
                    onClick = onDoneReorder,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(if (isId) "Selesai" else "Done", color = ObsidianInk)
                }
            }
        }

        if (reorderMode) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cards.forEachIndexed { idx, card ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            WolfyCardFace(card = card, height = 104.dp, hideBalance = hideBalances)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                onClick = { onReorder(card, true) },
                                enabled = idx > 0,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    SolarIcon(SolarIcons.ArrowUp, contentDescription = "Naik", tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                onClick = { onReorder(card, false) },
                                enabled = idx < cards.lastIndex,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    SolarIcon(SolarIcons.ArrowDown, contentDescription = "Turun", tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val stepOffset = 74.dp
            val fullHeight = 196.dp
            val stackHeight = fullHeight + stepOffset * (cards.size - 1).coerceAtLeast(0)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stackHeight)
                    .animateContentSize()
            ) {
                cards.forEachIndexed { idx, card ->
                    val isLast = idx == cards.lastIndex
                    Box(
                        modifier = Modifier
                            .offset(y = stepOffset * idx)
                            .zIndex(idx.toFloat())
                            .fillMaxWidth()
                            .testTag("wallet_card_${card.id}")
                            .clickable { onCardClick(card) }
                    ) {
                        WolfyCardFace(
                            card = card,
                            height = fullHeight,
                            hideBalance = hideBalances,
                            showBalanceBadge = true,
                            compactHeaderOnly = !isLast
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCardStateCard(onAddCard: () -> Unit) {
    val s = LocalWolfyStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SubtleSurface),
                contentAlignment = Alignment.Center
            ) {
                SolarIcon(SolarIcons.Card, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(s.emptyCardsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
            Spacer(Modifier.height(4.dp))
            Text(s.emptyCardsSubtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
            Spacer(Modifier.height(14.dp))
            PrimaryPillButton(s.addFirstCard, "empty_add_card_button", onClick = onAddCard)
        }
    }
}

@Composable
private fun EmptyTransactionsCard(onAddTx: () -> Unit) {
    val s = LocalWolfyStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(s.emptyTxTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
            Spacer(Modifier.height(4.dp))
            Text(s.emptyTxSubtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
            Spacer(Modifier.height(14.dp))
            PrimaryPillButton(s.addFirstTx, "empty_add_tx_button", onClick = onAddTx)
        }
    }
}

@Composable
private fun WalletTransactionRow(
    tx: TransactionEntity,
    hide: Boolean,
    onClick: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (tx.effectiveIsTransfer) Color(0xFFEAF2FF) else colorForCategory(tx.category).copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            SolarIcon(
                iconRes = if (tx.effectiveIsTransfer) SolarIcons.Transfer else iconForKey(tx.category),
                contentDescription = tx.category,
                tint = if (tx.effectiveIsTransfer) Color(0xFF1D4ED8) else ObsidianInk,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = tx.description.ifBlank { tx.category },
                    style = MaterialTheme.typography.titleSmall,
                    color = ObsidianInk,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (tx.isPending) {
                    Spacer(Modifier.width(6.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = WarningPillBg) {
                        Text(
                            text = "Pending",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            val meta = if (tx.effectiveIsTransfer && tx.destinationCardName.isNotBlank()) {
                "${tx.cardName} → ${tx.destinationCardName}"
            } else {
                "${tx.cardName} · ${formatShortDateTime(tx.timestampMillis)}"
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (tx.adminFee > 0L) {
                Text(
                    text = "${if (isId) "Biaya admin" else "Admin fee"}: ${currencySymbol(tx.currency)} ${formatNumber(tx.adminFee, hide)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = when {
                tx.effectiveIsTransfer -> "${currencySymbol(tx.currency)} ${formatNumber(tx.amount, hide)}"
                tx.type == "INCOME" -> "+${currencySymbol(tx.currency)} ${formatNumber(tx.amount, hide)}"
                else -> "-${currencySymbol(tx.currency)} ${formatNumber(tx.amount, hide)}"
            },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = when {
                tx.effectiveIsTransfer -> Color(0xFF1D4ED8)
                tx.type == "INCOME" -> PositiveGreen
                else -> ObsidianInk
            }
        )
    }
}

@Composable
fun CardDetailSheetContent(
    card: CardEntity,
    transactions: List<TransactionEntity>,
    monthOptions: List<CalendarMonthOption>,
    selectedMonthIndex: Int,
    hideBalances: Boolean,
    onSelectMonthIndex: (Int) -> Unit,
    onMarkPaid: () -> Unit,
    onEditCard: () -> Unit,
    onDeleteCard: () -> Unit,
    onAddTransactionForCard: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val activeMonth = monthOptions.getOrElse(selectedMonthIndex) { monthOptions.last() }
    var showMonthDropdown by remember { mutableStateOf(false) }

    val cardTxs = remember(transactions, card.id, activeMonth) {
        transactions.filter {
            (it.cardId == card.id || it.destinationCardId == card.id) &&
                it.timestampMillis in activeMonth.startMillis..activeMonth.endMillis
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
                Text("${card.bankName} ${card.productName}".trim(), style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
                SheetCircleIcon(SolarIcons.Edit, s.edit, Color.White, ObsidianInk, onEditCard, "edit_card_button")
            }
        }

        item {
            WolfyCardFace(card = card, height = 200.dp, hideBalance = hideBalances)
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            if (card.isCreditLike) (if (isId) "Total Limit" else "Credit Limit")
                            else (if (isId) "Saldo Sekarang" else "Current Balance"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk
                        )
                        Text(
                            "${currencySymbol(card.currency)} ${formatNumber(card.balanceOrLimit, hideBalances)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk
                        )
                    }
                    if (card.isCreditLike) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isId) "Terpakai" else "Used", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Text(
                                "${currencySymbol(card.currency)} ${formatNumber(card.totalUsed, hideBalances)} (${card.usedPercent}%)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TallyOrange
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isId) "Jatuh Tempo" else "Due Date", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Text("${formatOrdinal(card.dueDay)}", style = MaterialTheme.typography.bodyMedium, color = ObsidianInk)
                        }
                        if (!card.isPaidThisMonth && card.usedAmount > 0L) {
                            Spacer(Modifier.height(4.dp))
                            PrimaryPillButton(
                                label = if (isId) "Tandai Tagihan Lunas" else "Mark Statement Paid",
                                tag = "mark_card_paid_button",
                                onClick = onMarkPaid
                            )
                        } else if (card.isPaidThisMonth) {
                            Surface(shape = RoundedCornerShape(100.dp), color = PositivePillBg) {
                                Text(
                                    text = if (isId) "Tagihan bulan ini lunas" else "Paid this month",
                                    color = PositiveGreen,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Month picker using WolfyDropdownMenu + Add tx on this card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        onClick = { showMonthDropdown = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(activeMonth.label, style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                            Spacer(Modifier.width(6.dp))
                            SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(14.dp))
                        }
                    }

                    WolfyDropdownMenu(
                        expanded = showMonthDropdown,
                        onDismissRequest = { showMonthDropdown = false },
                        options = monthOptions.map { opt ->
                            WolfyDropdownOption(value = opt.index, label = opt.label, iconRes = SolarIcons.Calendar)
                        },
                        selectedValue = selectedMonthIndex,
                        onSelect = onSelectMonthIndex
                    )
                }

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = PrimaryButtonDark,
                    onClick = onAddTransactionForCard,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolarIcon(SolarIcons.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isId) "Catat di Kartu Ini" else "Log on Card", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            if (cardTxs.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isId) "Belum ada transaksi di ${activeMonth.label}." else "No transactions in ${activeMonth.label}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        cardTxs.forEachIndexed { idx, tx ->
                            WalletTransactionRow(tx = tx, hide = hideBalances, onClick = { onEditTransaction(tx) })
                            if (idx < cardTxs.lastIndex) {
                                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            TextButton(
                onClick = onDeleteCard,
                modifier = Modifier
                    .testTag("delete_card_detail_button")
                    .minimumInteractiveComponentSize()
                    .fillMaxWidth()
            ) {
                Text(if (isId) "Hapus Kartu Ini" else "Delete Card", color = NegativeRed)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
