package com.abizar.wolfy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abizar.wolfy.data.local.MoneyEngine
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.WolfyDropdownMenu
import com.abizar.wolfy.ui.components.WolfyDropdownOption
import com.abizar.wolfy.ui.components.colorForCategory
import com.abizar.wolfy.ui.components.currencySymbol
import com.abizar.wolfy.ui.components.formatDayHeader
import com.abizar.wolfy.ui.components.formatNumber
import com.abizar.wolfy.ui.components.formatShortDateTime
import com.abizar.wolfy.ui.components.iconForKey
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.HairlineDivider
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PositiveGreen
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.theme.TallyOrangeSoft
import com.abizar.wolfy.ui.theme.WarningAmber
import com.abizar.wolfy.ui.theme.WarningPillBg
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.CalendarMonthOption
import com.abizar.wolfy.ui.viewmodel.WolfyUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HistoryScreen(
    state: WolfyUiState,
    onSelectMonth: (Int) -> Unit,
    onSelectTypeFilter: (String) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val hide = state.prefs.hideBalances
    val activeCurrency = state.activeCurrency
    val activeMonth = state.currentMonthOption

    var showMonthDropdown by remember { mutableStateOf(false) }
    var showTypeDropdown by remember { mutableStateOf(false) }

    val monthTxs = remember(state.transactions, activeCurrency, activeMonth) {
        state.transactions.filter {
            it.currency == activeCurrency &&
                it.timestampMillis in activeMonth.startMillis..activeMonth.endMillis
        }
    }

    val filteredTxs = remember(monthTxs, state.nav.historyTypeFilter) {
        when (state.nav.historyTypeFilter) {
            "EXPENSE" -> monthTxs.filter { !it.effectiveIsTransfer && it.type == "EXPENSE" }
            "INCOME" -> monthTxs.filter { !it.effectiveIsTransfer && it.type == "INCOME" }
            "TRANSFER" -> monthTxs.filter { it.effectiveIsTransfer }
            else -> monthTxs
        }
    }

    val totalExpense = remember(monthTxs) { monthTxs.sumOf { MoneyEngine.expenseContribution(it) } }
    val totalIncome = remember(monthTxs) { monthTxs.sumOf { MoneyEngine.incomeContribution(it) } }
    val todayExpense = remember(monthTxs) {
        val now = Calendar.getInstance()
        val c = Calendar.getInstance()
        monthTxs.filter { tx ->
            c.timeInMillis = tx.timestampMillis
            c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                c.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
        }.sumOf { MoneyEngine.expenseContribution(it) }
    }
    val dailyAvg = remember(totalExpense, activeMonth) {
        MoneyEngine.calculateDailyAverage(totalExpense, activeMonth.year, activeMonth.monthZeroBased)
    }

    val categoryTotals = remember(monthTxs) {
        monthTxs
            .mapNotNull { tx ->
                val v = MoneyEngine.expenseContribution(tx)
                if (v > 0L) tx.category to v else null
            }
            .groupBy { it.first }
            .mapValues { (_, list) -> list.sumOf { it.second } }
            .toList()
            .sortedByDescending { it.second }
    }

    val groupedByDay = remember(filteredTxs) {
        filteredTxs.groupBy { formatDayHeader(it.timestampMillis) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header + Month Dropdown + Type Filter Dropdown
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.historyTitle, style = MaterialTheme.typography.headlineLarge, color = ObsidianInk)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, TallyCardBorder),
                            onClick = { showMonthDropdown = true },
                            modifier = Modifier
                                .testTag("history_month_dropdown")
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(activeMonth.label, style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                                Spacer(Modifier.width(4.dp))
                                SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(14.dp))
                            }
                        }

                        WolfyDropdownMenu(
                            expanded = showMonthDropdown,
                            onDismissRequest = { showMonthDropdown = false },
                            options = state.monthOptions.map { opt ->
                                WolfyDropdownOption(value = opt.index, label = opt.label, iconRes = SolarIcons.Calendar)
                            },
                            selectedValue = state.nav.selectedMonthIndex,
                            onSelect = onSelectMonth
                        )
                    }

                    Box {
                        val typeLabel = when (state.nav.historyTypeFilter) {
                            "EXPENSE" -> if (isId) "Keluar" else "Expense"
                            "INCOME" -> if (isId) "Masuk" else "Income"
                            "TRANSFER" -> "Transfer"
                            else -> if (isId) "Semua" else "All"
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = PrimaryButtonDark,
                            onClick = { showTypeDropdown = true },
                            modifier = Modifier
                                .testTag("history_type_dropdown")
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(typeLabel, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                Spacer(Modifier.width(4.dp))
                                SolarIcon(SolarIcons.Filter, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }

                        WolfyDropdownMenu(
                            expanded = showTypeDropdown,
                            onDismissRequest = { showTypeDropdown = false },
                            options = listOf(
                                WolfyDropdownOption("ALL", if (isId) "Semua" else "All", SolarIcons.List),
                                WolfyDropdownOption("EXPENSE", if (isId) "Pengeluaran" else "Expense", SolarIcons.ArrowLeftDown),
                                WolfyDropdownOption("INCOME", if (isId) "Pemasukan" else "Income", SolarIcons.ArrowRightUp),
                                WolfyDropdownOption("TRANSFER", if (isId) "Transfer Antar Dompet" else "Self-Transfer", SolarIcons.Transfer)
                            ),
                            selectedValue = state.nav.historyTypeFilter,
                            onSelect = onSelectTypeFilter
                        )
                    }
                }
            }
        }

        // 2. Ekspor CSV / PDF Banner (clean replacement for removed Log bank payments switch)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                onClick = { onOpenSheet(ActiveSheet.ExportReport) },
                modifier = Modifier
                    .testTag("history_export_banner")
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(TallyOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            SolarIcon(SolarIcons.Document, contentDescription = s.exportReport, tint = TallyOrange, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(s.exportReport, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ObsidianInk)
                            Text(
                                text = if (isId) "Unduh laporan minggu, bulan, atau tahun" else "Share weekly, monthly, or custom reports",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                        }
                    }
                    SolarIcon(SolarIcons.ChevronRight, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                }
            }
        }

        // 3. 3-Month Heatmap Card (Dynamic dates, NO white dot inside today's cell)
        item {
            SpendingHeatmapCard(
                transactions = state.transactions,
                activeCurrency = activeCurrency,
                anchorMonth = activeMonth,
                totalExpense = totalExpense,
                todayExpense = todayExpense,
                dailyAvg = dailyAvg,
                totalIncome = totalIncome,
                hideBalances = hide
            )
        }

        // 4. Spending by Category Card
        if (categoryTotals.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    onClick = { onOpenSheet(ActiveSheet.CategoryBreakdown) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(s.spendingByCategory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
                            SolarIcon(SolarIcons.ChevronRight, contentDescription = s.seeAll, tint = MutedInk, modifier = Modifier.size(18.dp))
                        }
                        val denom = totalExpense.coerceAtLeast(1L)
                        categoryTotals.take(4).forEach { (cat, amt) ->
                            val frac = (amt.toFloat() / denom.toFloat()).coerceIn(0.04f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat, style = MaterialTheme.typography.bodyMedium, color = ObsidianInk)
                                    Text(
                                        "${currencySymbol(activeCurrency)} ${formatNumber(amt, hide)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ObsidianInk
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(SubtleSurface)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(colorForCategory(cat))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Transaction List Grouped by Day
        if (filteredTxs.isEmpty()) {
            item {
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
                        Text(s.emptyTxTitle, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Spacer(Modifier.height(6.dp))
                        PrimaryButtonOrEmpty(onClick = { onOpenSheet(ActiveSheet.AddTransaction()) }, label = s.addFirstTx)
                    }
                }
            }
        } else {
            groupedByDay.forEach { (dayLabel, dayList) ->
                item(key = dayLabel) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = dayLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedInk,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, TallyCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                dayList.forEachIndexed { idx, tx ->
                                    HistoryTransactionRow(
                                        tx = tx,
                                        hide = hide,
                                        onClick = { onOpenSheet(ActiveSheet.AddTransaction(editing = tx)) }
                                    )
                                    if (idx < dayList.lastIndex) {
                                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                                    }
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
private fun PrimaryButtonOrEmpty(onClick: () -> Unit, label: String) {
    PrimaryPillButton(label = label, tag = "history_empty_add_tx", onClick = onClick)
}

@Composable
private fun SpendingHeatmapCard(
    transactions: List<TransactionEntity>,
    activeCurrency: String,
    anchorMonth: CalendarMonthOption,
    totalExpense: Long,
    todayExpense: Long,
    dailyAvg: Long,
    totalIncome: Long,
    hideBalances: Boolean
) {
    val s = LocalWolfyStrings.current
    val daySpendMap = remember(transactions, activeCurrency) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val map = mutableMapOf<String, Long>()
        transactions.filter { it.currency == activeCurrency }.forEach { tx ->
            val v = MoneyEngine.expenseContribution(tx)
            if (v > 0L) {
                val key = fmt.format(tx.timestampMillis)
                map[key] = (map[key] ?: 0L) + v
            }
        }
        map
    }
    val maxDaySpend = remember(daySpendMap) { daySpendMap.values.maxOrNull()?.coerceAtLeast(1L) ?: 1L }

    // 3 consecutive months ending on anchorMonth
    val threeMonths = remember(anchorMonth) {
        val monthFmt = SimpleDateFormat("MMM", Locale("id", "ID"))
        val base = Calendar.getInstance().apply {
            set(anchorMonth.year, anchorMonth.monthZeroBased, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        (-2..0).map { offset ->
            val c = (base.clone() as Calendar).apply { add(Calendar.MONTH, offset) }
            val y = c.get(Calendar.YEAR)
            val m = c.get(Calendar.MONTH)
            val daysInMonth = c.getActualMaximum(Calendar.DAY_OF_MONTH)
            Triple(monthFmt.format(c.time), y to m, daysInMonth)
        }
    }

    val todayCal = remember { Calendar.getInstance() }
    val todayY = todayCal.get(Calendar.YEAR)
    val todayM = todayCal.get(Calendar.MONTH)
    val todayD = todayCal.get(Calendar.DAY_OF_MONTH)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(s.totalExpense, style = MaterialTheme.typography.labelMedium, color = MutedInk)
                    Text(
                        "${currencySymbol(activeCurrency)} ${formatNumber(totalExpense, hideBalances)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(s.totalIncome, style = MaterialTheme.typography.labelMedium, color = MutedInk)
                    Text(
                        "${currencySymbol(activeCurrency)} ${formatNumber(totalIncome, hideBalances)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PositiveGreen
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                threeMonths.forEach { (monthTitle, ym, daysInMonth) ->
                    val (y, m) = ym
                    Column(modifier = Modifier.weight(1f)) {
                        Text(monthTitle, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                        Spacer(Modifier.height(6.dp))
                        val rows = (1..daysInMonth).chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            rows.forEach { rowDays ->
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    rowDays.forEach { day ->
                                        val c = Calendar.getInstance().apply { set(y, m, day) }
                                        val spend = daySpendMap[keyFmt.format(c.time)] ?: 0L
                                        val ratio = spend.toFloat() / maxDaySpend.toFloat()
                                        val cellColor = when {
                                            spend <= 0L -> SubtleSurface
                                            ratio < 0.35f -> Color(0xFFFFB29E)
                                            ratio < 0.7f -> Color(0xFFFF7A57)
                                            else -> TallyOrange
                                        }
                                        val isToday = y == todayY && m == todayM && day == todayD
                                        // Clean ring highlight if today, ZERO white dot inside the square
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(cellColor)
                                                .then(
                                                    if (isToday) Modifier.border(1.2.dp, ObsidianInk, RoundedCornerShape(3.dp))
                                                    else Modifier
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = HairlineDivider)
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(s.todayLabel, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    Text("${currencySymbol(activeCurrency)} ${formatNumber(todayExpense, hideBalances)}", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(s.dailyAvg, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    Text("${currencySymbol(activeCurrency)} ${formatNumber(dailyAvg, hideBalances)}", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                }
            }
        }
    }
}

@Composable
private fun HistoryTransactionRow(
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
            .padding(horizontal = 18.dp, vertical = 12.dp),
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
                    overflow = TextOverflow.Ellipsis
                )
                if (tx.isPending) {
                    Spacer(Modifier.width(6.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = WarningPillBg) {
                        Text(
                            "Pending",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            val sub = if (tx.effectiveIsTransfer && tx.destinationCardName.isNotBlank()) {
                "${tx.cardName} → ${tx.destinationCardName} · ${formatShortDateTime(tx.timestampMillis)}"
            } else {
                "${tx.category} · ${tx.cardName}"
            }
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
fun CategoryBreakdownSheetContent(
    transactions: List<TransactionEntity>,
    currency: String,
    hide: Boolean = false,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val grouped = remember(transactions, currency) {
        transactions
            .filter { it.currency == currency }
            .mapNotNull { tx ->
                val v = MoneyEngine.expenseContribution(tx)
                if (v > 0L) tx.category to v else null
            }
            .groupBy { it.first }
            .mapValues { (_, l) -> l.sumOf { it.second } }
            .toList()
            .sortedByDescending { it.second }
    }
    val total = grouped.sumOf { it.second }.coerceAtLeast(1L)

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
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(s.spendingByCategory, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))

        if (grouped.isEmpty()) {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Text(s.emptyTxTitle, style = MaterialTheme.typography.bodyMedium, color = MutedInk, modifier = Modifier.padding(20.dp))
            }
        } else {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    grouped.forEach { (cat, amt) ->
                        val pct = ((amt * 100L) / total).toInt().coerceIn(1, 100)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$cat ($pct%)", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                Text("${currencySymbol(currency)} ${formatNumber(amt, hide)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ObsidianInk)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(SubtleSurface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(amt.toFloat() / total.toFloat())
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(colorForCategory(cat))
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
