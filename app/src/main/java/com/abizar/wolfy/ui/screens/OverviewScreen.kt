package com.abizar.wolfy.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abizar.wolfy.data.local.MoneyEngine
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.TallySpendingActivitySection
import com.abizar.wolfy.ui.components.WolfyDropdownMenu
import com.abizar.wolfy.ui.components.WolfyDropdownOption
import com.abizar.wolfy.ui.components.colorForCategory
import com.abizar.wolfy.ui.components.currencySymbol
import com.abizar.wolfy.ui.components.formatCompact
import com.abizar.wolfy.ui.components.formatNumber
import com.abizar.wolfy.ui.components.formatShortDate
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
import com.abizar.wolfy.ui.theme.WidgetBlueStroke
import com.abizar.wolfy.ui.theme.WidgetBrownEnd
import com.abizar.wolfy.ui.theme.WidgetBrownStart
import com.abizar.wolfy.ui.theme.WidgetGlowPink
import com.abizar.wolfy.ui.theme.WidgetGlowPurple
import com.abizar.wolfy.ui.theme.WidgetMintTick
import com.abizar.wolfy.ui.theme.WidgetNavyEnd
import com.abizar.wolfy.ui.theme.WidgetNavyStart
import com.abizar.wolfy.ui.theme.WidgetRingOrange
import com.abizar.wolfy.ui.theme.WidgetTealEnd
import com.abizar.wolfy.ui.theme.WidgetTealStart
import com.abizar.wolfy.ui.theme.WidgetVioletEnd
import com.abizar.wolfy.ui.theme.WidgetVioletStart
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.CalendarMonthOption
import com.abizar.wolfy.ui.viewmodel.PrimaryScreen
import com.abizar.wolfy.ui.viewmodel.WolfyUiState
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(
    state: WolfyUiState,
    onSelectMonth: (Int) -> Unit,
    onSelectCustomRange: (Long?, Long?) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val hide = state.prefs.hideBalances
    val activeCurrency = state.activeCurrency
    val activeMonth = state.currentMonthOption

    var showMonthDropdown by remember { mutableStateOf(false) }
    var showCustomRangePicker by remember { mutableStateOf(false) }

    val startMs = state.nav.customStartMillis ?: activeMonth.startMillis
    val endMs = state.nav.customEndMillis ?: activeMonth.endMillis

    val periodTxs = remember(state.transactions, activeCurrency, startMs, endMs) {
        state.transactions.filter {
            it.currency == activeCurrency && it.timestampMillis in startMs..endMs
        }
    }

    val totalSpent = remember(periodTxs) { periodTxs.sumOf { MoneyEngine.expenseContribution(it) } }
    val totalIncome = remember(periodTxs) { periodTxs.sumOf { MoneyEngine.incomeContribution(it) } }
    val netSurplus = totalIncome - totalSpent
    val savingsRatePct = remember(totalIncome, netSurplus) {
        if (totalIncome > 0L) ((netSurplus.coerceAtLeast(0L) * 100L) / totalIncome).toInt().coerceIn(0, 100)
        else 0
    }

    val totalAvailableLiquid = remember(state.cards) {
        state.cards.filter { !it.isCreditLike }.sumOf { it.balanceOrLimit }
    }
    val unpaidBills = remember(state.bills) {
        state.bills.filter { !it.isPaidThisMonth }.sumOf { it.amount }
    }
    val projectedEndBalance = (totalAvailableLiquid - unpaidBills).coerceAtLeast(0L)

    val dailyLimitRemaining = remember(state.activeMonthlyBudget, totalSpent, activeMonth) {
        MoneyEngine.calculateRemainingDailyLimit(
            monthlyBudget = state.activeMonthlyBudget,
            monthSpent = totalSpent,
            targetYear = activeMonth.year,
            targetMonthZeroBased = activeMonth.monthZeroBased
        )
    }

    val periodLabel = if (state.nav.isCustomDateRangeActive) {
        "${formatShortDate(startMs)} - ${formatShortDate(endMs)}"
    } else {
        activeMonth.label
    }

    val todayDayOfMonth = remember { Calendar.getInstance().get(Calendar.DAY_OF_MONTH) }
    var selectedDay by remember(activeMonth.index) { mutableIntStateOf(todayDayOfMonth) }

    val dayExpenses = remember(periodTxs, selectedDay, activeMonth) {
        val cal = Calendar.getInstance()
        periodTxs.filter { tx ->
            cal.timeInMillis = tx.timestampMillis
            cal.get(Calendar.DAY_OF_MONTH) == selectedDay
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header + WolfyDropdownMenu Month / Custom Range
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.overviewTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = ObsidianInk
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, TallyCardBorder),
                            onClick = { showMonthDropdown = true },
                            modifier = Modifier
                                .testTag("overview_month_dropdown")
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = periodLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ObsidianInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(6.dp))
                                SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(14.dp))
                            }
                        }

                        val dropdownOptions = state.monthOptions.map { opt ->
                            WolfyDropdownOption<Int>(
                                value = opt.index,
                                label = opt.label,
                                iconRes = SolarIcons.Calendar
                            )
                        } + WolfyDropdownOption(
                            value = -1,
                            label = s.customRangeLabel,
                            iconRes = SolarIcons.CalendarMark
                        )

                        WolfyDropdownMenu(
                            expanded = showMonthDropdown,
                            onDismissRequest = { showMonthDropdown = false },
                            options = dropdownOptions,
                            selectedValue = if (state.nav.isCustomDateRangeActive) -1 else state.nav.selectedMonthIndex,
                            onSelect = { idx ->
                                if (idx == -1) {
                                    showCustomRangePicker = true
                                } else {
                                    onSelectMonth(idx)
                                }
                            }
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = PrimaryButtonDark,
                        onClick = { onOpenSheet(ActiveSheet.EditBudget) },
                        modifier = Modifier
                            .testTag("overview_budget_button")
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            SolarIcon(SolarIcons.Settings, contentDescription = "Atur anggaran", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // 2. Dark Gradient 2x2 Bento Widgets ("Widget bulan ini")
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = s.thisMonthWidgets,
                    style = MaterialTheme.typography.titleMedium,
                    color = MutedInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CashFlowBentoCard(
                        title = s.cashFlow,
                        subtitle = s.netSurplus,
                        amountText = "${currencySymbol(activeCurrency)}${formatCompact(netSurplus, hide)}",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(PrimaryScreen.HISTORY) }
                    )
                    SavingsRateBentoCard(
                        title = s.savingsRate,
                        goalBadge = s.goalLabel,
                        savedLabel = s.savedLabel,
                        percent = savingsRatePct,
                        incomeText = "IN ${formatCompact(totalIncome, hide)}",
                        outText = "OUT ${formatCompact(totalSpent, hide)}",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSheet(ActiveSheet.EditBudget) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DailyLimitBentoCard(
                        title = s.dailyLimit,
                        subtitle = s.remainingPerDay,
                        amountText = if (state.activeMonthlyBudget > 0L) {
                            "${currencySymbol(activeCurrency)}${formatCompact(dailyLimitRemaining, hide)}"
                        } else {
                            if (isId) "Atur" else "Set"
                        },
                        fillRatio = if (state.activeMonthlyBudget > 0L) {
                            (1f - (totalSpent.toFloat() / state.activeMonthlyBudget.toFloat())).coerceIn(0f, 1f)
                        } else 0.5f,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSheet(ActiveSheet.EditBudget) }
                    )
                    MonthEndBentoCard(
                        title = s.monthEnd,
                        subtitle = s.projectedAfterBills,
                        amountText = "${currencySymbol(activeCurrency)}${formatCompact(projectedEndBalance, hide)}",
                        progress = if (totalAvailableLiquid > 0L) {
                            (projectedEndBalance.toFloat() / totalAvailableLiquid.toFloat()).coerceIn(0.08f, 1f)
                        } else 0.2f,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(PrimaryScreen.BILLS) }
                    )
                }
            }
        }

        // 3. Tally-inspired Segmented Weekly Bar Chart + Dark Top Categories
        item {
            TallySpendingActivitySection(
                transactions = periodTxs,
                activeCurrency = activeCurrency,
                monthlyBudget = state.activeMonthlyBudget,
                hideBalances = hide,
                onOpenCategoryBreakdown = { onOpenSheet(ActiveSheet.CategoryBreakdown) }
            )
        }

        // 4. Interactive Calendar Grid Highlighting Selected Day
        item {
            OverviewCalendarGridCard(
                month = activeMonth,
                transactions = periodTxs,
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it }
            )
        }

        // 5. Expenses on Selected Day
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "${s.expensesOnDate} $selectedDay ${activeMonth.label}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk
                    )
                    Spacer(Modifier.height(10.dp))
                    if (dayExpenses.isEmpty()) {
                        Text(
                            text = s.noExpensesOnDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedInk
                        )
                    } else {
                        dayExpenses.forEachIndexed { idx, tx ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSheet(ActiveSheet.AddTransaction(editing = tx)) }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colorForCategory(tx.category).copy(alpha = 0.08f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SolarIcon(iconForKey(tx.category), contentDescription = tx.category, tint = ObsidianInk, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.description.ifBlank { tx.category }, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                    Text(formatShortDateTime(tx.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                }
                                Text(
                                    text = "${currencySymbol(tx.currency)} ${formatNumber(tx.amount, hide)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.type == "INCOME") PositiveGreen else ObsidianInk
                                )
                            }
                            if (idx < dayExpenses.lastIndex) {
                                HorizontalDivider(color = HairlineDivider)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomRangePicker) {
        val pickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = state.nav.customStartMillis ?: activeMonth.startMillis,
            initialSelectedEndDateMillis = state.nav.customEndMillis ?: activeMonth.endMillis
        )
        DatePickerDialog(
            onDismissRequest = { showCustomRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sMs = pickerState.selectedStartDateMillis
                        val eMs = pickerState.selectedEndDateMillis
                        if (sMs != null && eMs != null) {
                            onSelectCustomRange(sMs, eMs + 86_399_999L)
                        }
                        showCustomRangePicker = false
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCustomRangePicker = false }) { Text(s.cancel) }
            }
        ) {
            DateRangePicker(state = pickerState, modifier = Modifier.height(420.dp))
        }
    }
}

@Composable
private fun CashFlowBentoCard(
    title: String,
    subtitle: String,
    amountText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WidgetNavyEnd,
        onClick = onClick,
        modifier = modifier.height(166.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(WidgetNavyStart, WidgetNavyEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    SolarIcon(SolarIcons.ArrowRightUp, contentDescription = null, tint = WidgetBlueStroke, modifier = Modifier.size(14.dp))
                }
            }
            Column {
                Text(amountText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
                val p = Path().apply {
                    moveTo(0f, size.height * 0.8f)
                    cubicTo(size.width * 0.28f, size.height * 0.72f, size.width * 0.45f, size.height * 0.18f, size.width, size.height * 0.35f)
                }
                drawPath(p, color = WidgetBlueStroke, style = Stroke(width = 6f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun SavingsRateBentoCard(
    title: String,
    goalBadge: String,
    savedLabel: String,
    percent: Int,
    incomeText: String,
    outText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WidgetBrownEnd,
        onClick = onClick,
        modifier = modifier.height(166.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(WidgetBrownStart, WidgetBrownEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                Text(goalBadge, style = MaterialTheme.typography.labelSmall, color = WidgetRingOrange, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(66.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 11f)
                    )
                    drawArc(
                        color = WidgetRingOrange,
                        startAngle = -90f,
                        sweepAngle = (percent / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 11f, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$percent%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(savedLabel, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color.White.copy(alpha = 0.65f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(incomeText, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f), maxLines = 1)
                Text(outText, style = MaterialTheme.typography.labelSmall, color = WidgetRingOrange, maxLines = 1)
            }
        }
    }
}

@Composable
private fun DailyLimitBentoCard(
    title: String,
    subtitle: String,
    amountText: String,
    fillRatio: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WidgetTealEnd,
        onClick = onClick,
        modifier = modifier.height(166.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(WidgetTealStart, WidgetTealEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                SolarIcon(SolarIcons.Calendar, contentDescription = null, tint = WidgetMintTick, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(amountText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val ticks = 12
                val activeTicks = (fillRatio * ticks).toInt().coerceIn(1, ticks)
                for (i in 0 until ticks) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (i < activeTicks) WidgetMintTick else Color.White.copy(alpha = 0.14f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthEndBentoCard(
    title: String,
    subtitle: String,
    amountText: String,
    progress: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WidgetVioletEnd,
        onClick = onClick,
        modifier = modifier.height(166.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(WidgetVioletStart, WidgetVioletEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                SolarIcon(SolarIcons.Bill, contentDescription = null, tint = WidgetGlowPurple, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(amountText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(10.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Brush.horizontalGradient(listOf(WidgetGlowPurple, WidgetGlowPink)))
                )
            }
        }
    }
}

@Composable
private fun OverviewCalendarGridCard(
    month: CalendarMonthOption,
    transactions: List<TransactionEntity>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val cal = remember(month) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, month.year)
            set(Calendar.MONTH, month.monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startOffset = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 6
    }

    val daysWithSpend = remember(transactions) {
        val c = Calendar.getInstance()
        transactions.mapNotNull { tx ->
            if (MoneyEngine.expenseContribution(tx) <= 0L) null
            else {
                c.timeInMillis = tx.timestampMillis
                c.get(Calendar.DAY_OF_MONTH)
            }
        }.toSet()
    }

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
                Text(month.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
                Text(
                    text = if (isId) "Ketuk tanggal" else "Tap a day",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk
                )
            }
            Spacer(Modifier.height(12.dp))

            val headers = if (isId) listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
            else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            Row(modifier = Modifier.fillMaxWidth()) {
                headers.forEach { d ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(d, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            val cells = List(startOffset) { 0 } + (1..totalDays).toList()
            cells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    week.forEach { day ->
                        if (day == 0) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val isSelected = day == selectedDay
                            val hasSpend = day in daysWithSpend
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(if (isSelected) TallyOrange else Color.Transparent)
                                    .border(
                                        width = if (hasSpend && !isSelected) 1.dp else 0.dp,
                                        color = if (hasSpend && !isSelected) TallyOrange.copy(alpha = 0.5f) else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectDay(day) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected || hasSpend) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else ObsidianInk
                                )
                            }
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}
