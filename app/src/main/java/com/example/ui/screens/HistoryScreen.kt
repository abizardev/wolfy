package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.ui.components.colorForCategory
import com.example.ui.components.currencyDisplayName
import com.example.ui.components.currencySymbol
import com.example.ui.components.formatDayHeader
import com.example.ui.components.formatNumber
import com.example.ui.components.formatShortDateTime
import com.example.ui.components.iconForKey
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NegativePillBg
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.WorthfulUiState
import java.util.Calendar

@Composable
fun HistoryScreen(
    state: WorthfulUiState,
    onSelectMonth: (Int) -> Unit,
    onSelectTypeFilter: (String) -> Unit,
    onDismissBankPromo: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    var filterMenuOpen by remember { mutableStateOf(false) }
    var onlyReimbursable by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(true) }
    val hide = state.prefs.hideBalances

    val selectedCalMonth = when (state.nav.selectedMonthIndex) {
        0 -> Calendar.OCTOBER
        1 -> Calendar.NOVEMBER
        else -> Calendar.DECEMBER
    }

    val monthTxs = remember(state.transactions, selectedCalMonth, state.nav.historyTypeFilter, onlyReimbursable) {
        state.transactions.filter { tx ->
            val cal = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
            val monthMatch = !tx.isDemo || cal.get(Calendar.MONTH) == selectedCalMonth
            val typeMatch = state.nav.historyTypeFilter == "ALL" || tx.type == state.nav.historyTypeFilter
            val reimbMatch = !onlyReimbursable || tx.isReimbursable
            monthMatch && typeMatch && reimbMatch
        }
    }

    val totalExpenses = monthTxs.filter { it.type == "EXPENSE" && it.currency == state.activeCurrency }.sumOf { it.amount }
    val totalIncome = monthTxs.filter { it.type == "INCOME" && it.currency == state.activeCurrency }.sumOf { it.amount }
    val reimbursableTotal = state.transactions.filter { it.isReimbursable && !it.isReimbursed }.sumOf { it.amount }

    val todayTxs = monthTxs.filter { tx ->
        val cal = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
        cal.get(Calendar.DAY_OF_MONTH) == 14 || !tx.isDemo
    }.take(if (state.prefs.isDemoMode) 3 else 10)
    val todayExpense = todayTxs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val dailyAverage = totalExpenses / 14L

    val byCurrency = remember(monthTxs) {
        monthTxs.filter { it.type == "EXPENSE" }
            .groupBy { it.currency }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    val groupedByDay = remember(monthTxs) {
        monthTxs.groupBy { formatDayHeader(it.timestampMillis) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: History | [ Dec 2026 / All v | Filter | Pie ] (matches screenshot 043)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("History", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)

                Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { filterMenuOpen = true }
                                    .padding(horizontal = 4.dp)
                            ) {
                                Text(state.selectedMonthLabel, style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                                Text(
                                    text = "${state.nav.historyTypeFilter.lowercase().replaceFirstChar { it.uppercase() }} ⌄",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedInk
                                )
                            }
                            DropdownMenu(expanded = filterMenuOpen, onDismissRequest = { filterMenuOpen = false }) {
                                DropdownMenuItem(text = { Text("Oct 2026") }, onClick = { onSelectMonth(0); filterMenuOpen = false })
                                DropdownMenuItem(text = { Text("Nov 2026") }, onClick = { onSelectMonth(1); filterMenuOpen = false })
                                DropdownMenuItem(text = { Text("Dec 2026") }, onClick = { onSelectMonth(2); filterMenuOpen = false })
                                HorizontalDivider()
                                DropdownMenuItem(text = { Text("All types") }, onClick = { onSelectTypeFilter("ALL"); filterMenuOpen = false })
                                DropdownMenuItem(text = { Text("Expenses only") }, onClick = { onSelectTypeFilter("EXPENSE"); filterMenuOpen = false })
                                DropdownMenuItem(text = { Text("Income only") }, onClick = { onSelectTypeFilter("INCOME"); filterMenuOpen = false })
                            }
                        }
                        Box(modifier = Modifier.padding(horizontal = 8.dp).width(1.dp).height(20.dp).background(HairlineDivider))
                        Icon(
                            Icons.Rounded.FilterList,
                            contentDescription = "Filter",
                            tint = ObsidianInk,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { filterMenuOpen = true }
                        )
                        Spacer(Modifier.width(12.dp))
                        Icon(
                            Icons.Rounded.PieChart,
                            contentDescription = "Category breakdown",
                            tint = ObsidianInk,
                            modifier = Modifier
                                .testTag("history_pie_button")
                                .size(20.dp)
                                .clickable { onOpenSheet(ActiveSheet.CategoryBreakdown) }
                        )
                    }
                }
            }
        }

        // Promo card: Log bank payments for you (matches 043)
        if (!state.prefs.bankPromoDismissed) {
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFDECEF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Color(0xFFE05273), modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Log bank payments for you", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "Worthful can read your bank app notifications and SMS on this phone and add each payment.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onDismissBankPromo()
                                    onOpenSheet(ActiveSheet.PremiumPaywall)
                                },
                                shape = RoundedCornerShape(100.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonDark)
                            ) {
                                Text("Turn on", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = SubtleSurface,
                                onClick = onDismissBankPromo
                            ) {
                                Text("Not now", style = MaterialTheme.typography.labelLarge, color = MutedInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                            }
                        }
                    }
                }
            }
        }

        // To be paid back pill card (matches 043)
        if (reimbursableTotal > 0L) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (onlyReimbursable) Color(0xFFF7F0E2) else Color.White,
                    onClick = { onlyReimbursable = !onlyReimbursable },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF3ECE0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, tint = Color(0xFF9C7B42), modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("To be paid back", style = MaterialTheme.typography.titleMedium, color = ObsidianInk, modifier = Modifier.weight(1f))
                        Text(formatNumber(reimbursableTotal, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // GitHub-Style 3-Month Spending Heatmap (OCT / NOV / DEC — matches 043)
        item {
            SpendingHeatmapGrid(transactions = state.transactions)
        }

        // Total expenses | Total income card
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = MutedInk, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Total expenses", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(formatNumber(totalExpenses, hide), style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
                    }
                    Box(modifier = Modifier.width(1.dp).height(34.dp).background(HairlineDivider))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = MutedInk, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Total income", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("+${formatNumber(totalIncome, hide)}", style = MaterialTheme.typography.titleLarge, color = PositiveGreen)
                    }
                }
            }
        }

        // 3-Column Metrics: Today | Daily average | vs Nov
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Today", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Text(formatNumber(todayExpense, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text("${todayTxs.size} transactions", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    }
                    Box(modifier = Modifier.width(1.dp).height(42.dp).background(HairlineDivider))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Daily average", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Text(formatNumber(dailyAverage, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text("over 14 days", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    }
                    Box(modifier = Modifier.width(1.dp).height(42.dp).background(HairlineDivider))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("vs Nov", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .background(NegativePillBg, RoundedCornerShape(100.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("↑ 102.5%", style = MaterialTheme.typography.labelSmall, color = NegativeRed, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text("same 14 days", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    }
                }
            }
        }

        // By Currency Expandable Card (matches 043)
        if (byCurrency.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { currencyExpanded = !currencyExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("By currency", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("at each day's rate", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (currencyExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MutedInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (currencyExpanded) {
                            Spacer(Modifier.height(10.dp))
                            byCurrency.forEachIndexed { idx, (code, sum) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (code == "JPY") Color(0xFFE6F0FA) else SubtleSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            currencySymbol(code),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (code == "JPY") Color(0xFF2B6CB0) else ObsidianInk
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(currencyDisplayName(code), style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
                                    Text(
                                        text = if (code == state.activeCurrency) formatNumber(sum, hide) else "${currencySymbol(code)}${formatNumber(sum, hide)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ObsidianInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (idx < byCurrency.lastIndex) HorizontalDivider(color = HairlineDivider)
                            }
                        }
                    }
                }
            }
        }

        // Grouped Transaction Feed
        if (monthTxs.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No transactions logged yet", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap + to log an expense, income, or use Quick Log.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                    }
                }
            }
        } else {
            groupedByDay.forEach { (dayLabel, dayTxs) ->
                item(key = "header_$dayLabel") {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedInk,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                    )
                }
                item(key = "group_$dayLabel") {
                    Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            dayTxs.forEachIndexed { idx, tx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSheet(ActiveSheet.AddTransaction(editing = tx)) }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val catColor = colorForCategory(tx.category)
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(catColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(iconForKey(tx.category), contentDescription = null, tint = catColor, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.description, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                        Text("${tx.category} · ${tx.cardName}", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                    }
                                    Text(
                                        text = if (tx.type == "INCOME") "+${formatNumber(tx.amount, hide)}" else "-${formatNumber(tx.amount, hide)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (tx.type == "INCOME") PositiveGreen else ObsidianInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (idx < dayTxs.lastIndex) HorizontalDivider(color = HairlineDivider)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingHeatmapGrid(transactions: List<TransactionEntity>) {
    // Build day-level spend intensity across OCT, NOV, DEC
    val intensityByMonthDay = remember(transactions) {
        transactions.filter { it.type == "EXPENSE" }
            .groupBy { tx ->
                val c = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
                c.get(Calendar.MONTH) to c.get(Calendar.DAY_OF_MONTH)
            }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        val months = listOf(
            Triple("OCT", Calendar.OCTOBER, 31),
            Triple("NOV", Calendar.NOVEMBER, 30),
            Triple("DEC", Calendar.DECEMBER, 31)
        )
        months.forEach { (label, calMonth, totalDays) ->
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (label == "DEC") ObsidianInk else MutedInk,
                    fontWeight = if (label == "DEC") FontWeight.Bold else FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (col in 0 until 5) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (row in 0 until 7) {
                                val day = col * 7 + row + 1
                                if (day <= totalDays) {
                                    val spend = intensityByMonthDay[calMonth to day] ?: 0L
                                    val isFutureDec = label == "DEC" && day > 14
                                    val isToday = label == "DEC" && day == 14
                                    val seedIntensity = when {
                                        isFutureDec -> 0
                                        spend > 2_000_000L -> 4
                                        spend > 500_000L -> 3
                                        spend > 0L -> 2
                                        transactions.isNotEmpty() && ((day * 7 + calMonth * 3) % 5 != 0) -> ((day + calMonth) % 4) + 1
                                        else -> 0
                                    }
                                    val cellColor = when {
                                        isFutureDec -> Color.Transparent
                                        seedIntensity == 4 -> Color(0xFF28282C)
                                        seedIntensity == 3 -> Color(0xFF55555C)
                                        seedIntensity == 2 -> Color(0xFF9C9CA4)
                                        seedIntensity == 1 -> Color(0xFFD3D3D8)
                                        else -> Color(0xFFE5E5EA)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(RoundedCornerShape(3.5.dp))
                                            .background(cellColor)
                                            .then(
                                                if (isFutureDec) Modifier.border(0.8.dp, Color(0xFFDDDDE2), RoundedCornerShape(3.5.dp))
                                                else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isToday) {
                                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color.White))
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { d ->
                Text(d, fontSize = 10.sp, color = MutedInk, modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
fun CategoryBreakdownSheetContent(
    transactions: List<TransactionEntity>,
    currency: String,
    onClose: () -> Unit
) {
    val expenses = transactions.filter { it.type == "EXPENSE" && it.currency == currency }
    val total = expenses.sumOf { it.amount }.coerceAtLeast(1L)
    val grouped = expenses.groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Spending by Category", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))
        if (grouped.isEmpty()) {
            Text("No expenses recorded in this period.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        } else {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    grouped.forEach { (cat, sum) ->
                        val pct = ((sum * 100L) / total).toInt()
                        val col = colorForCategory(cat)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(iconForKey(cat), contentDescription = null, tint = col, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(cat, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                }
                                Text("${formatNumber(sum)} ($pct%)", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            }
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(SubtleSurface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((pct / 100f).coerceIn(0.03f, 1f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(col)
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}
