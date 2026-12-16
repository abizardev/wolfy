package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CardEntity
import com.example.data.local.TransactionEntity
import com.example.ui.components.WorthfulCardFace
import com.example.ui.components.colorForCategory
import com.example.ui.components.formatNumber
import com.example.ui.components.formatShortDateTime
import com.example.ui.components.iconForKey
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositivePillBg
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.CardSort
import com.example.ui.viewmodel.PrimaryScreen
import com.example.ui.viewmodel.WalletFilter
import com.example.ui.viewmodel.WorthfulUiState

@Composable
fun WalletScreen(
    state: WorthfulUiState,
    onSelectFilter: (WalletFilter) -> Unit,
    onSelectSort: (CardSort) -> Unit,
    onReorderCard: (CardEntity, Boolean) -> Unit,
    onToggleHideBalances: () -> Unit,
    onDismissChecklist: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit
) {
    var filterMenuOpen by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }

    val sortedCards = remember(state.cards, state.nav.cardSort) {
        when (state.nav.cardSort) {
            CardSort.MOST_USED -> state.cards.sortedByDescending { it.usageCount }
            CardSort.HIGHEST_BALANCE -> state.cards.sortedByDescending { it.remainingAmount }
            CardSort.NAME -> state.cards.sortedBy { it.bankName.lowercase() }
        }
    }

    val creditCards = sortedCards.filter { it.cardType == "CREDIT" }
    val debitCards = sortedCards.filter { it.cardType == "DEBIT" }
    val ewalletCards = sortedCards.filter { it.cardType == "EWALLET" }
    val otherCards = sortedCards.filter { it.cardType in listOf("PAYLATER", "LOAN", "CASH") }

    val filteredCards = when (state.nav.walletFilter) {
        WalletFilter.ALL -> sortedCards
        WalletFilter.CREDIT -> creditCards
        WalletFilter.DEBIT -> debitCards
        WalletFilter.EWALLET -> ewalletCards
        WalletFilter.OTHER -> otherCards
    }

    val hide = state.prefs.hideBalances
    val showChecklist = !state.prefs.isDemoMode && !state.prefs.checklistDismissed

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Bar (matches screenshots 014, 038, 039, 040)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .testTag("wallet_group_dropdown")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { filterMenuOpen = true }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = state.nav.walletFilter.label,
                            style = MaterialTheme.typography.displayMedium,
                            color = ObsidianInk
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Switch wallet group",
                            tint = MutedInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = filterMenuOpen,
                        onDismissRequest = { filterMenuOpen = false },
                        modifier = Modifier
                            .width(220.dp)
                            .background(Color.White)
                    ) {
                        listOf(
                            WalletFilter.ALL to Icons.Rounded.Wallet,
                            WalletFilter.CREDIT to Icons.Rounded.CreditCard,
                            WalletFilter.DEBIT to Icons.Rounded.CreditCard,
                            WalletFilter.EWALLET to Icons.Rounded.AccountBalanceWallet,
                            WalletFilter.OTHER to Icons.Rounded.MoreHoriz
                        ).forEach { (filter, icon) ->
                            DropdownMenuItem(
                                text = { Text(filter.label, fontWeight = if (state.nav.walletFilter == filter) FontWeight.Bold else FontWeight.Normal) },
                                leadingIcon = {
                                    if (state.nav.walletFilter == filter) {
                                        Icon(Icons.Rounded.Check, null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                    }
                                },
                                trailingIcon = { Icon(icon, null, tint = ObsidianInk, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    onSelectFilter(filter)
                                    filterMenuOpen = false
                                }
                            )
                        }
                        HorizontalDivider(color = HairlineDivider)
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Sort", fontWeight = FontWeight.Medium)
                                    Text(state.nav.cardSort.label, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                }
                            },
                            leadingIcon = { Icon(Icons.Rounded.SwapVert, null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                filterMenuOpen = false
                                sortMenuOpen = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (reorderMode) "Done Reordering" else "Reorder Cards") },
                            leadingIcon = { Icon(Icons.Rounded.Reorder, null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                reorderMode = !reorderMode
                                filterMenuOpen = false
                            }
                        )
                    }

                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        CardSort.entries.forEach { sortOpt ->
                            DropdownMenuItem(
                                text = { Text(sortOpt.label) },
                                trailingIcon = {
                                    if (state.nav.cardSort == sortOpt) {
                                        Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                                    }
                                },
                                onClick = {
                                    onSelectSort(sortOpt)
                                    sortMenuOpen = false
                                }
                            )
                        }
                    }
                }

                // Right pills: Star + Streak Flame | Home (Overview)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        onClick = { onOpenSheet(ActiveSheet.StreakInfo) },
                        modifier = Modifier.testTag("wallet_streak_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.StarOutline, contentDescription = "Premium", tint = ObsidianInk, modifier = Modifier.size(20.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "Streak", tint = ObsidianInk, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("${state.activeStreak}", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        onClick = { onNavigate(PrimaryScreen.OVERVIEW) },
                        modifier = Modifier
                            .testTag("wallet_overview_shortcut")
                            .size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Home, contentDescription = "Overview", tint = ObsidianInk, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Get Started Checklist Card (matches screenshot 014)
        if (showChecklist) {
            item {
                GetStartedChecklistCard(
                    hasCard = state.cards.isNotEmpty(),
                    hasTransaction = state.transactions.isNotEmpty(),
                    hasBill = state.bills.isNotEmpty(),
                    hasAsset = state.assets.isNotEmpty(),
                    hasBudget = state.prefs.monthlyBudget > 0L,
                    onDismiss = onDismissChecklist,
                    onAddCard = { onOpenSheet(ActiveSheet.AddCard()) },
                    onAddTransaction = { onOpenSheet(ActiveSheet.AddTransaction()) },
                    onAddBill = { onOpenSheet(ActiveSheet.AddBill()) },
                    onAddAsset = { onOpenSheet(ActiveSheet.AddAsset()) },
                    onSetBudget = { onOpenSheet(ActiveSheet.EditBudget) },
                    onOpenDemoPrompt = { onOpenSheet(ActiveSheet.DemoDataPrompt) }
                )
            }
        }

        // Remaining Summary Card (adapts cleanly by selected filter: All vs Credit vs Debit/etc.)
        item {
            WalletRemainingCard(
                filter = state.nav.walletFilter,
                allCards = sortedCards,
                creditCards = creditCards,
                debitCards = debitCards,
                ewalletCards = ewalletCards,
                otherCards = otherCards,
                hideBalances = hide,
                onToggleHide = onToggleHideBalances,
                onFilterTap = onSelectFilter
            )
        }

        // Reorder mode helper banner
        if (reorderMode && filteredCards.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Reorder cards", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Text(
                                "Done",
                                style = MaterialTheme.typography.titleSmall,
                                color = PositiveGreen,
                                modifier = Modifier.clickable { reorderMode = false }
                            )
                        }
                        filteredCards.forEachIndexed { idx, card ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(card.bankName, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onReorderCard(card, true) }, enabled = idx > 0) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move up")
                                }
                                IconButton(onClick = { onReorderCard(card, false) }, enabled = idx < filteredCards.lastIndex) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move down")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Grouped Overlapping Card Stacks (matches screenshots 014, 038, 040)
        if (filteredCards.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = MutedInk, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No cards here yet", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap + below to add a credit card, bank account, or cash wallet.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(14.dp))
                        PrimaryPillButton("Add Card", "empty_wallet_add_card") {
                            onOpenSheet(ActiveSheet.AddCard())
                        }
                    }
                }
            }
        } else {
            val sections: List<Pair<String, List<CardEntity>>> = when (state.nav.walletFilter) {
                WalletFilter.ALL -> listOf(
                    "Credit" to creditCards,
                    "Debit" to debitCards,
                    "E-wallet" to ewalletCards,
                    "Other" to otherCards
                ).filter { it.second.isNotEmpty() }
                else -> listOf(state.nav.walletFilter.label to filteredCards)
            }

            sections.forEach { (sectionTitle, sectionCards) ->
                item(key = "section_$sectionTitle") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(sectionTitle, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Text(
                                text = "${sectionCards.size} card${if (sectionCards.size != 1) "s" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                        }

                        OverlappingCardDeck(
                            cards = sectionCards,
                            hideBalances = hide || !state.prefs.cardDetailsVisible,
                            onCardClick = { card -> onOpenSheet(ActiveSheet.CardDetail(card.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlappingCardDeck(
    cards: List<CardEntity>,
    hideBalances: Boolean,
    onCardClick: (CardEntity) -> Unit
) {
    val peekHeight = 64.dp
    val fullCardHeight = 204.dp
    val totalHeight = if (cards.isEmpty()) 0.dp else fullCardHeight + peekHeight * (cards.size - 1)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        cards.forEachIndexed { index, card ->
            val topOffset = peekHeight * index
            Box(
                modifier = Modifier
                    .padding(top = topOffset)
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onCardClick(card) }
                    .testTag("wallet_card_${card.id}")
            ) {
                WorthfulCardFace(
                    card = card,
                    height = fullCardHeight,
                    hideBalance = hideBalances,
                    showBalanceBadge = true,
                    compactHeaderOnly = index < cards.lastIndex
                )
            }
        }
    }
}

@Composable
private fun WalletRemainingCard(
    filter: WalletFilter,
    allCards: List<CardEntity>,
    creditCards: List<CardEntity>,
    debitCards: List<CardEntity>,
    ewalletCards: List<CardEntity>,
    otherCards: List<CardEntity>,
    hideBalances: Boolean,
    onToggleHide: () -> Unit,
    onFilterTap: (WalletFilter) -> Unit
) {
    val activeList = when (filter) {
        WalletFilter.ALL -> allCards
        WalletFilter.CREDIT -> creditCards
        WalletFilter.DEBIT -> debitCards
        WalletFilter.EWALLET -> ewalletCards
        WalletFilter.OTHER -> otherCards
    }
    val remainingTotal = activeList.sumOf { it.remainingAmount }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Remaining", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatNumber(remainingTotal, hide = hideBalances),
                    style = MaterialTheme.typography.displayLarge,
                    color = ObsidianInk
                )
                Surface(
                    shape = CircleShape,
                    color = SubtleSurface,
                    onClick = onToggleHide,
                    modifier = Modifier
                        .testTag("wallet_hide_balance_toggle")
                        .size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hideBalances) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle balance visibility",
                            tint = MutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = HairlineDivider)
            Spacer(Modifier.height(12.dp))

            when {
                filter == WalletFilter.ALL && allCards.size > 1 -> {
                    val creditRem = creditCards.sumOf { it.remainingAmount }
                    val creditLimit = creditCards.sumOf { it.balanceOrLimit }
                    val creditUsed = creditCards.sumOf { it.totalUsed }
                    val creditPct = if (creditLimit > 0) ((creditUsed * 100L) / creditLimit).toInt() else 0

                    val debitRem = debitCards.sumOf { it.remainingAmount }
                    val ewalletRem = ewalletCards.sumOf { it.remainingAmount }
                    val otherRem = otherCards.sumOf { it.remainingAmount }
                    val cashOnly = otherCards.filter { it.cardType == "CASH" }.sumOf { it.remainingAmount }

                    if (creditCards.isNotEmpty()) {
                        WalletBreakdownRow(
                            icon = Icons.Rounded.CreditCard,
                            title = "Credit",
                            subtitle = "${creditCards.size} card${if (creditCards.size > 1) "s" else ""}",
                            amount = formatNumber(creditRem, hideBalances),
                            amountSub = "left · $creditPct% used",
                            onClick = { onFilterTap(WalletFilter.CREDIT) }
                        )
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    if (debitCards.isNotEmpty()) {
                        WalletBreakdownRow(
                            icon = Icons.Rounded.CreditCard,
                            title = "Debit",
                            subtitle = "${debitCards.size} card${if (debitCards.size > 1) "s" else ""}",
                            amount = formatNumber(debitRem, hideBalances),
                            amountSub = "balance",
                            onClick = { onFilterTap(WalletFilter.DEBIT) }
                        )
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    if (ewalletCards.isNotEmpty()) {
                        WalletBreakdownRow(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "E-wallet",
                            subtitle = "${ewalletCards.size} card${if (ewalletCards.size > 1) "s" else ""}",
                            amount = formatNumber(ewalletRem, hideBalances),
                            amountSub = "balance",
                            onClick = { onFilterTap(WalletFilter.EWALLET) }
                        )
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    if (otherCards.isNotEmpty()) {
                        WalletBreakdownRow(
                            icon = Icons.Rounded.Wallet,
                            title = "Other",
                            subtitle = "Loan, PayLater, cash",
                            amount = formatNumber(otherRem, hideBalances),
                            amountSub = if (cashOnly > 0) "left · ${formatNumber(cashOnly, hideBalances)} cash" else "balance",
                            onClick = { onFilterTap(WalletFilter.OTHER) }
                        )
                    }
                }
                filter == WalletFilter.CREDIT -> {
                    val totalLimit = creditCards.sumOf { it.balanceOrLimit }
                    val used = creditCards.sumOf { it.totalUsed }
                    val pct = if (totalLimit > 0) ((used * 100L) / totalLimit).toInt() else 0
                    KeyValueMetricRow("Total limit", null, formatNumber(totalLimit, hideBalances))
                    Spacer(Modifier.height(8.dp))
                    KeyValueMetricRow("Used", "$pct%", formatNumber(used, hideBalances))
                }
                else -> {
                    val startMonth = activeList.sumOf { it.balanceOrLimit + it.usedAmount }
                    val used = activeList.sumOf { it.usedAmount }
                    val pct = if (startMonth > 0) ((used * 100L) / startMonth).toInt() else 0
                    KeyValueMetricRow("Start of month", null, formatNumber(startMonth, hideBalances))
                    Spacer(Modifier.height(8.dp))
                    KeyValueMetricRow("Money in", null, "0")
                    Spacer(Modifier.height(8.dp))
                    KeyValueMetricRow("Used", "$pct%", formatNumber(used, hideBalances))
                }
            }
        }
    }
}

@Composable
private fun WalletBreakdownRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    amount: String,
    amountSub: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SubtleSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(amount, style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
            Text(amountSub, style = MaterialTheme.typography.bodySmall, color = MutedInk)
        }
    }
}

@Composable
private fun KeyValueMetricRow(label: String, centerText: String?, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MutedInk)
        if (centerText != null) {
            Text(centerText, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        }
        Text(value, style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GetStartedChecklistCard(
    hasCard: Boolean,
    hasTransaction: Boolean,
    hasBill: Boolean,
    hasAsset: Boolean,
    hasBudget: Boolean,
    onDismiss: () -> Unit,
    onAddCard: () -> Unit,
    onAddTransaction: () -> Unit,
    onAddBill: () -> Unit,
    onAddAsset: () -> Unit,
    onSetBudget: () -> Unit,
    onOpenDemoPrompt: () -> Unit
) {
    val completedCount = listOf(hasCard, hasTransaction, hasBill, hasAsset, hasBudget).count { it }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Get started", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$completedCount of 5", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = CircleShape, color = SubtleSurface, onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss checklist", tint = MutedInk, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(SubtleSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(completedCount / 5f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(ObsidianInk)
                )
            }

            Spacer(Modifier.height(12.dp))
            ChecklistRow("Add a wallet", hasCard, onAddCard)
            ChecklistRow("Log a transaction", hasTransaction, onAddTransaction)
            ChecklistRow("Add a bill", hasBill, onAddBill)
            ChecklistRow("Add savings or an asset", hasAsset, onAddAsset)
            ChecklistRow("Set a monthly budget", hasBudget, onSetBudget)

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier
                    .testTag("checklist_demo_data_row")
                    .fillMaxWidth()
                    .clickable { onOpenDemoPrompt() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Look around with demo data", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
            }
        }
    }
}

@Composable
private fun ChecklistRow(label: String, done: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !done) { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) ObsidianInk else SubtleInk,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (done) MutedInk else ObsidianInk,
            modifier = Modifier.weight(1f)
        )
        if (!done) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SubtleInk, modifier = Modifier.size(18.dp))
        }
    }
}

// ============================================================
// Card Detail Modal Sheet (Matches Screenshot 042)
// ============================================================

@Composable
fun CardDetailSheetContent(
    card: CardEntity,
    transactions: List<TransactionEntity>,
    monthLabel: String,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onMarkPaid: () -> Unit,
    onEditCard: () -> Unit,
    onDeleteCard: () -> Unit,
    onAddTransactionForCard: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onClose: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val cardTxs = remember(transactions, card) {
        transactions.filter { it.cardId == card.id || it.cardName.equals(card.bankName, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(680.dp)
            .background(CanvasBackground)
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar: Back | < Dec 2026 > | Search + More
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SheetCircleIcon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Back", Color.White, ObsidianInk, onClose)

                    Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = MutedInk, modifier = Modifier.size(20.dp).clickable { onPrevMonth() })
                            Spacer(Modifier.width(6.dp))
                            Text(monthLabel, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = MutedInk, modifier = Modifier.size(20.dp).clickable { onNextMonth() })
                        }
                    }

                    Box {
                        Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                Icon(
                                    Icons.Rounded.MoreHoriz,
                                    contentDescription = "Card options",
                                    tint = ObsidianInk,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { menuOpen = true }
                                )
                            }
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Edit card") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; onEditCard() }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete card", color = NegativeRed) },
                                leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = NegativeRed, modifier = Modifier.size(18.dp)) },
                                onClick = { menuOpen = false; onDeleteCard() }
                            )
                        }
                    }
                }
            }

            // Full Card Artwork
            item {
                WorthfulCardFace(
                    card = card,
                    height = 216.dp,
                    showBalanceBadge = false
                )
            }

            // Remaining limit / balance stats card (matches screenshot 042)
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(if (card.isCreditLike) "Remaining limit" else "Current balance", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(formatNumber(card.remainingAmount), style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                            if (card.isCreditLike) {
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .background(SubtleSurface, RoundedCornerShape(100.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("${card.usedPercent}% used", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                }
                            }
                        }

                        if (card.isCreditLike) {
                            Spacer(Modifier.height(12.dp))
                            // Dual-segment progress bar: Charges (obsidian) + Installments (amber gold)
                            val limit = card.balanceOrLimit.coerceAtLeast(1L).toFloat()
                            val chargesFrac = (card.usedAmount / limit).coerceIn(0f, 1f)
                            val installFrac = (card.installmentsAmount / limit).coerceIn(0f, 1f - chargesFrac)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(SubtleSurface),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (chargesFrac > 0.005f) {
                                    Box(modifier = Modifier.weight(chargesFrac).height(7.dp).background(ObsidianInk))
                                }
                                if (installFrac > 0.005f) {
                                    Box(modifier = Modifier.weight(installFrac).height(7.dp).background(WarningAmber))
                                }
                                val remFrac = (1f - chargesFrac - installFrac).coerceAtLeast(0.01f)
                                Spacer(modifier = Modifier.weight(remFrac))
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${formatNumber(card.totalUsed)} used", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                                Text("of ${formatNumber(card.balanceOrLimit)}", style = MaterialTheme.typography.labelLarge, color = MutedInk)
                            }

                            Spacer(Modifier.height(14.dp))
                            Surface(shape = RoundedCornerShape(18.dp), color = SubtleSurface, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp)) {
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(modifier = Modifier.size(width = 16.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(ObsidianInk))
                                        Spacer(Modifier.height(6.dp))
                                        Text("Charges", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                        Text(formatNumber(card.usedAmount), style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                                    }
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(modifier = Modifier.size(width = 16.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(WarningAmber))
                                        Spacer(Modifier.height(6.dp))
                                        Text("Installments", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                        Text(formatNumber(card.installmentsAmount), style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Surface(shape = RoundedCornerShape(18.dp), color = SubtleSurface, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Statement balance", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                        Text(
                                            text = if (card.isPaidThisMonth) "0" else formatNumber(card.usedAmount),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (card.isPaidThisMonth) PositiveGreen else ObsidianInk
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Due Dec ${card.dueDay}", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(if (card.isPaidThisMonth) PositivePillBg else Color(0xFFFDE8E8), RoundedCornerShape(100.dp))
                                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = if (card.isPaidThisMonth) "Paid" else "Due",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (card.isPaidThisMonth) PositiveGreen else NegativeRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Transactions on this Card
            if (cardTxs.isNotEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Recent activity", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Spacer(Modifier.height(10.dp))
                            cardTxs.take(6).forEachIndexed { idx, tx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditTransaction(tx) }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val catColor = colorForCategory(tx.category)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(catColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(iconForKey(tx.category), contentDescription = null, tint = catColor, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.description, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                        Text(formatShortDateTime(tx.timestampMillis), style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                    }
                                    Text(
                                        text = if (tx.type == "INCOME") "+${formatNumber(tx.amount)}" else "-${formatNumber(tx.amount)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (tx.type == "INCOME") PositiveGreen else ObsidianInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (idx < cardTxs.take(6).lastIndex) HorizontalDivider(color = HairlineDivider)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Floating Pill Action Bar (Paid | Edit Limit | + — matches screenshot 042)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                onClick = onMarkPaid,
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (card.isPaidThisMonth) "Paid" else "Mark Paid",
                        style = MaterialTheme.typography.titleMedium,
                        color = PositiveGreen
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                onClick = onEditCard,
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (card.isCreditLike) "Edit Limit" else "Edit Balance",
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianInk
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp,
                onClick = onAddTransactionForCard,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add transaction", tint = ObsidianInk)
                }
            }
        }
    }
}
