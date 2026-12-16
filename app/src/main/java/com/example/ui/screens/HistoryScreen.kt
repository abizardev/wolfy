package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.data.local.TransactionEntity
import com.example.ui.components.SolarIcon
import com.example.ui.components.SolarIcons
import com.example.ui.components.colorForCategory
import com.example.ui.components.formatCompact
import com.example.ui.components.formatDayHeader
import com.example.ui.components.formatNumber
import com.example.ui.components.formatShortDateTime
import com.example.ui.components.iconForKey
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NegativePillBg
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositivePillBg
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TallyCarbon
import com.example.ui.theme.TallyCarbonElevated
import com.example.ui.theme.TallyCardBorder
import com.example.ui.theme.TallyOrange
import com.example.ui.theme.TallyOrangeSoft
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.WorthfulUiState
import java.util.Calendar

@Composable
fun HistoryScreen(
    state: WorthfulUiState,
    onSelectMonth: (Int) -> Unit,
    onSelectTypeFilter: (String) -> Unit,
    onToggleAutoLogBank: (Boolean) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    var filterMenuOpen by remember { mutableStateOf(false) }
    val hide = state.prefs.hideBalances

    val selectedCalMonth = when (state.nav.selectedMonthIndex) {
        0 -> Calendar.OCTOBER
        1 -> Calendar.NOVEMBER
        else -> Calendar.DECEMBER
    }

    val monthTxs = remember(state.transactions, selectedCalMonth, state.nav.historyTypeFilter) {
        state.transactions.filter { tx ->
            val cal = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
            val monthMatch = !tx.isDemo || cal.get(Calendar.MONTH) == selectedCalMonth
            val typeMatch = state.nav.historyTypeFilter == "ALL" || tx.type == state.nav.historyTypeFilter
            monthMatch && typeMatch
        }
    }

    val totalExpenses = monthTxs.filter { it.type == "EXPENSE" && it.currency == state.activeCurrency }.sumOf { it.amount }
    val totalIncome = monthTxs.filter { it.type == "INCOME" && it.currency == state.activeCurrency }.sumOf { it.amount }

    val todayTxs = monthTxs.filter { tx ->
        val cal = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
        cal.get(Calendar.DAY_OF_MONTH) == 14 || !tx.isDemo
    }.take(if (state.prefs.isDemoMode) 3 else 10)
    val todayExpense = todayTxs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val dailyAverage = totalExpenses / 14L

    val groupedByDay = remember(monthTxs) {
        monthTxs.groupBy { formatDayHeader(it.timestampMillis) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: History | [ Dec 2026 / All | Filter | Pie | + ]
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("History", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, TallyCardBorder)
                    ) {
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
                            SolarIcon(
                                SolarIcons.Filter,
                                contentDescription = "Filter",
                                tint = ObsidianInk,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(20.dp)
                                    .clickable { filterMenuOpen = true }
                            )
                            Spacer(Modifier.width(10.dp))
                            SolarIcon(
                                SolarIcons.PieChart,
                                contentDescription = "Category breakdown",
                                tint = ObsidianInk,
                                modifier = Modifier
                                    .testTag("history_pie_button")
                                    .minimumInteractiveComponentSize()
                                    .size(20.dp)
                                    .clickable { onOpenSheet(ActiveSheet.CategoryBreakdown) }
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = ObsidianInk,
                        onClick = { onOpenSheet(ActiveSheet.AddTransaction()) },
                        modifier = Modifier
                            .testTag("history_add_tx_button")
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            SolarIcon(SolarIcons.Add, contentDescription = "Add transaction", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        }

        // Active Auto-Log Bank Payments Banner (enabled by default, toggleable directly)
        item {
            val autoLogActive = state.prefs.autoLogBankPayments
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (autoLogActive) PositivePillBg else SubtleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        SolarIcon(
                            iconRes = SolarIcons.BellRing,
                            contentDescription = null,
                            tint = if (autoLogActive) PositiveGreen else MutedInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Log bank payments", style = MaterialTheme.typography.titleSmall, color = ObsidianInk, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (autoLogActive) PositivePillBg else SubtleSurface
                            ) {
                                Text(
                                    text = if (autoLogActive) "Active" else "Off",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (autoLogActive) PositiveGreen else MutedInk,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (autoLogActive) "Reading bank notifications automatically" else "Tap switch to auto-log bank alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedInk
                        )
                    }
                    Switch(
                        checked = autoLogActive,
                        onCheckedChange = onToggleAutoLogBank,
                        modifier = Modifier.testTag("history_autolog_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = TallyOrange,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SubtleSurface,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        }

        // GitHub-Style 3-Month Spending Heatmap (OCT / NOV / DEC)
        item {
            SpendingHeatmapGrid(transactions = state.transactions)
        }

        // Widget Row 1: Total Expenses & Total Income (inspired by widget_908ff1fb.jpg)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Expenses Dark Gradient Widget
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF331510), Color(0xFF141416))
                            )
                        )
                        .clickable { onSelectTypeFilter(if (state.nav.historyTypeFilter == "EXPENSE") "ALL" else "EXPENSE") }
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Expense", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f))
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(TallyOrange.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(SolarIcons.ArrowRightUp, contentDescription = null, tint = TallyOrange, modifier = Modifier.size(14.dp))
                            }
                        }

                        Text(
                            text = formatCompact(totalExpenses, hide),
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Smooth orange sparkline wave
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        ) {
                            val pts = listOf(0.75f, 0.45f, 0.62f, 0.28f, 0.52f, 0.20f, 0.36f)
                            val path = Path().apply {
                                pts.forEachIndexed { idx, y ->
                                    val x = size.width * (idx.toFloat() / (pts.size - 1))
                                    val py = size.height * y
                                    if (idx == 0) moveTo(x, py) else lineTo(x, py)
                                }
                            }
                            drawPath(path, color = TallyOrange, style = Stroke(width = 4f, cap = StrokeCap.Round))
                        }
                    }
                }

                // Total Income Dark Emerald Gradient Widget
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0E2C1E), Color(0xFF141416))
                            )
                        )
                        .clickable { onSelectTypeFilter(if (state.nav.historyTypeFilter == "INCOME") "ALL" else "INCOME") }
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Income", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f))
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PositiveGreen.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(SolarIcons.ArrowLeftDown, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(14.dp))
                            }
                        }

                        Text(
                            text = "+${formatCompact(totalIncome, hide)}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFF4ADE80),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Mini green ascending curve
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        ) {
                            val pts = listOf(0.85f, 0.78f, 0.68f, 0.50f, 0.56f, 0.30f, 0.16f)
                            val path = Path().apply {
                                pts.forEachIndexed { idx, y ->
                                    val x = size.width * (idx.toFloat() / (pts.size - 1))
                                    val py = size.height * y
                                    if (idx == 0) moveTo(x, py) else lineTo(x, py)
                                }
                            }
                            drawPath(path, color = Color(0xFF4ADE80), style = Stroke(width = 4f, cap = StrokeCap.Round))
                        }
                    }
                }
            }
        }

        // Widget Row 2: Today Progress Widget & Daily Pace Ring Widget (inspired by widget_908ff1fb.jpg)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today Spend + Segmented Tick Bars Widget
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(148.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Today", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Text("${todayTxs.size} tx", style = MaterialTheme.typography.labelSmall, color = TallyOrange, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = formatCompact(todayExpense, hide),
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp, fontWeight = FontWeight.Bold),
                            color = ObsidianInk,
                            maxLines = 1
                        )

                        // Segmented vertical progress bars ("Today Progress" style in widget_908ff1fb.jpg)
                        val activeBars = if (dailyAverage > 0L) ((todayExpense * 12L) / dailyAverage).toInt().coerceIn(2, 12) else 4
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            repeat(12) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(if (idx < activeBars) 26.dp else 18.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (idx < activeBars) TallyOrange else SubtleSurface)
                                )
                            }
                        }
                    }
                }

                // Daily Average & vs Nov Widget with Ring Gauge
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = TallyCarbon,
                    modifier = Modifier
                        .weight(1f)
                        .height(148.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Daily Avg", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.65f))
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyCarbonElevated
                            ) {
                                Text(
                                    text = "vs Nov ↑",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TallyOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.14f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = TallyOrange,
                                        startAngle = -90f,
                                        sweepAngle = 245f,
                                        useCenter = false,
                                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                                    )
                                }
                                Text("14d", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Column {
                                Text(
                                    text = formatCompact(dailyAverage, hide),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text("per day", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.55f))
                            }
                        }
                    }
                }
            }
        }

        // Grouped Daily Transaction Feed (Redesigned Day Header & Solar Linear Badges)
        if (monthTxs.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        SolarIcon(SolarIcons.History, contentDescription = null, tint = MutedInk, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No transactions logged yet", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap + above to log an expense or income.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                    }
                }
            }
        } else {
            groupedByDay.forEach { (dayLabel, dayTxs) ->
                val dayExpenseSum = dayTxs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val dayIncomeSum = dayTxs.filter { it.type == "INCOME" }.sumOf { it.amount }
                item(key = "header_$dayLabel") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SubtleSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(SolarIcons.Calendar, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(14.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianInk,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val netDay = dayIncomeSum - dayExpenseSum
                        Text(
                            text = if (netDay >= 0) "+${formatCompact(netDay, hide)}" else "-${formatCompact(-netDay, hide)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (netDay >= 0) PositiveGreen else MutedInk,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                item(key = "group_$dayLabel") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            dayTxs.forEachIndexed { idx, tx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenSheet(ActiveSheet.AddTransaction(editing = tx)) }
                                        .padding(vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isIncome = tx.type == "INCOME"
                                    val iconBg = if (isIncome) PositivePillBg else SubtleSurface
                                    val iconTint = if (isIncome) PositiveGreen else ObsidianInk
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(iconBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SolarIcon(
                                            iconRes = iconForKey(tx.category),
                                            contentDescription = tx.category,
                                            tint = iconTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.description,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ObsidianInk,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "${tx.category} · ${tx.cardName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (isIncome) "+${formatNumber(tx.amount, hide)}" else "-${formatNumber(tx.amount, hide)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isIncome) PositiveGreen else ObsidianInk,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formatShortDateTime(tx.timestampMillis).substringAfter("· ").ifBlank { "Logged" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SubtleInk
                                        )
                                    }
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
            SheetCircleIcon(SolarIcons.Close, "Close", Color.White, ObsidianInk, onClose)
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
                                    SolarIcon(iconForKey(cat), contentDescription = null, tint = col, modifier = Modifier.size(18.dp))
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
