package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SolarIcon
import com.example.ui.components.SolarIcons
import com.example.ui.components.TallySpendingActivitySection
import com.example.ui.components.formatCompact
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
import com.example.ui.viewmodel.PrimaryScreen
import com.example.ui.viewmodel.WorthfulUiState
import java.util.Calendar

@Composable
fun OverviewScreen(
    state: WorthfulUiState,
    onSelectMonth: (Int) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit
) {
    var monthMenuOpen by remember { mutableStateOf(false) }
    val hide = state.prefs.hideBalances
    val selectedCalMonth = when (state.nav.selectedMonthIndex) {
        0 -> Calendar.OCTOBER
        1 -> Calendar.NOVEMBER
        else -> Calendar.DECEMBER
    }

    val monthTxs = remember(state.transactions, selectedCalMonth) {
        state.transactions.filter { tx ->
            if (tx.excludeFromMonthlyReports) return@filter false
            val c = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
            c.get(Calendar.MONTH) == selectedCalMonth || !tx.isDemo
        }
    }
    val totalOut = monthTxs.filter { it.type == "EXPENSE" && it.currency == state.activeCurrency }.sumOf { it.amount }
    val totalIn = monthTxs.filter { it.type == "INCOME" && it.currency == state.activeCurrency }.sumOf { it.amount }
    val budget = state.activeMonthlyBudget
    val leftToSpend = (budget - totalOut).coerceAtLeast(0L)
    val daysLeft = 17
    val dailyLimit = if (budget > 0L) leftToSpend / daysLeft else 0L
    val budgetUsedPct = if (budget > 0L) ((totalOut * 100L) / budget).toInt().coerceIn(0, 100) else 0

    val categoryTotals = remember(monthTxs, state.activeCurrency) {
        monthTxs.filter { it.type == "EXPENSE" && it.currency == state.activeCurrency }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }
    val topCat = categoryTotals.firstOrNull()

    val unpaidBills = state.bills.filter { !it.isPaidThisMonth }
    val upcomingBillsTotal = unpaidBills.sumOf { it.amount }
    val liquidBalance = state.cards.filter { !it.isCreditLike }.sumOf { it.remainingAmount }
    val forecastEndMonth = (liquidBalance - upcomingBillsTotal).coerceAtLeast(0L)
    val savingsRate = if (totalIn > 0L) (((totalIn - totalOut).coerceAtLeast(0L) * 100L) / totalIn).toInt() else 0
    val displaySavingsRate = if (state.prefs.isDemoMode) 42 else savingsRate

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Overview | [ Dec 2026 v | Home ]
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overview", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TallyCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { monthMenuOpen = true }
                            ) {
                                Text(state.selectedMonthLabel, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                Spacer(Modifier.width(4.dp))
                                SolarIcon(SolarIcons.ChevronDown, contentDescription = "Select month", tint = MutedInk, modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                                listOf(0 to "Oct 2026", 1 to "Nov 2026", 2 to "Dec 2026").forEach { (idx, lbl) ->
                                    DropdownMenuItem(text = { Text(lbl) }, onClick = { onSelectMonth(idx); monthMenuOpen = false })
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .width(1.dp)
                                .height(18.dp)
                                .background(HairlineDivider)
                        )
                        SolarIcon(
                            iconRes = SolarIcons.Home,
                            contentDescription = "Back to Home",
                            tint = ObsidianInk,
                            modifier = Modifier
                                .size(19.dp)
                                .clickable { onNavigate(PrimaryScreen.WALLET) }
                        )
                    }
                }
            }
        }

        // Weekly Activity Section (Expense | Income + Segmented Bar Chart + Top Categories)
        item {
            TallySpendingActivitySection(
                transactions = monthTxs,
                activeCurrency = state.activeCurrency,
                monthlyBudget = budget,
                hideBalances = hide,
                onOpenCategoryBreakdown = { onOpenSheet(ActiveSheet.CategoryBreakdown) }
            )
        }

        // 1. Left-to-Spend Hero Widget (Calories Ring style from widget_908ff1fb.jpg — ultra readable!)
        item {
            val leftPct = if (budget > 0L) (100 - budgetUsedPct).coerceIn(0, 100) else 0
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = TallyCarbon,
                onClick = { onOpenSheet(ActiveSheet.EditBudget) },
                modifier = Modifier
                    .testTag("overview_budget_hero_card")
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = TallyCarbonElevated
                        ) {
                            Text(
                                text = if (budget > 0L) "LEFT TO SPEND · $daysLeft DAYS" else "MONTHLY SPEND",
                                style = MaterialTheme.typography.labelSmall,
                                color = TallyOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = if (budget > 0L) formatCompact(leftToSpend, hide) else formatCompact(totalOut, hide),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column {
                                Text(if (budget > 0L) "SPENT" else "IN", fontSize = 10.sp, color = Color.White.copy(alpha = 0.52f), fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (budget > 0L) formatCompact(totalOut, hide) else formatCompact(totalIn, hide),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(if (budget > 0L) "BUDGET" else "OUT", fontSize = 10.sp, color = Color.White.copy(alpha = 0.52f), fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (budget > 0L) formatCompact(budget, hide) else formatCompact(totalOut, hide),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    // Ring Gauge on right
                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 14f
                            drawArc(
                                color = Color.White.copy(alpha = 0.14f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            val sweep = if (budget > 0L) (leftPct / 100f) * 360f else 180f
                            drawArc(
                                color = TallyOrange,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (budget > 0L) "$leftPct%" else "Tap",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (budget > 0L) "left" else "budget",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Trend Comparison Widget (Clean Legend + Smooth Curve Chart — no overlapping labels!)
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, TallyCardBorder),
                onClick = { onNavigate(PrimaryScreen.HISTORY) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text("Spending Trend", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (totalOut == 0L) "No data" else formatCompact(totalOut, hide),
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianInk
                            )
                        }
                        if (totalOut > 0L) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyOrangeSoft
                            ) {
                                Text(
                                    text = "↑ 102.5% vs Nov",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TallyOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Explicit non-overlapping legend
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TallyOrange))
                            Spacer(Modifier.width(6.dp))
                            Text("Dec (Current)", style = MaterialTheme.typography.labelSmall, color = ObsidianInk, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MutedInk))
                            Spacer(Modifier.width(6.dp))
                            Text("Nov (Prev)", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                        }
                    }

                    if (totalOut > 0L) {
                        Spacer(Modifier.height(12.dp))
                        TrendComparisonChart(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                        )
                    }
                }
            }
        }

        // 3. Row 1: Top Category Bars Widget + Budget Pace Widget (high readability)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Category Widget (Readable Horizontal Bars)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    onClick = { onOpenSheet(ActiveSheet.CategoryBreakdown) },
                    modifier = Modifier
                        .weight(1f)
                        .height(198.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Top Category", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (topCat == null) "None" else formatCompact(topCat.second, hide),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianInk,
                                maxLines = 1
                            )
                        }

                        if (topCat == null) {
                            Text("Expenses by category appear here.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        } else {
                            val safeTotal = totalOut.coerceAtLeast(1L)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                categoryTotals.take(3).forEachIndexed { idx, (catName, amt) ->
                                    val pct = ((amt * 100L) / safeTotal).toInt().coerceIn(0, 100)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = catName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ObsidianInk,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (idx == 0) TallyOrange else MutedInk,
                                                fontWeight = FontWeight.Bold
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
                                                    .fillMaxWidth((pct / 100f).coerceIn(0.06f, 1f))
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(100.dp))
                                                    .background(if (idx == 0) TallyOrange else ObsidianInk)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Budget Daily Pace Widget (Segmented Ticks + Clear Status Pill)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    onClick = { onOpenSheet(ActiveSheet.EditBudget) },
                    modifier = Modifier
                        .weight(1f)
                        .height(198.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Daily Budget", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Spacer(Modifier.height(3.dp))
                            if (budget == 0L) {
                                Text("Not set", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = ObsidianInk)
                            } else {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = formatCompact(dailyLimit, hide),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = ObsidianInk,
                                        maxLines = 1
                                    )
                                    Text(" /d", style = MaterialTheme.typography.labelMedium, color = MutedInk, modifier = Modifier.padding(bottom = 2.dp))
                                }
                            }
                        }

                        if (budget == 0L) {
                            Text("Tap to set your monthly spending cap.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                val overPace = budgetUsedPct > 75
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (overPace) NegativePillBg else PositivePillBg
                                ) {
                                    Text(
                                        text = if (overPace) "Too fast · $budgetUsedPct%" else "On track · $budgetUsedPct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (overPace) NegativeRed else PositiveGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                // Segmented progress ticks ("Today Progress" style)
                                val filledTicks = ((budgetUsedPct / 100f) * 10).toInt().coerceIn(1, 10)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    repeat(10) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(if (idx < filledTicks) 1f else 0.6f)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if (idx < filledTicks) TallyOrange else SubtleSurface)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Row 2: Money Flow Widget + Savings Rate Widget (ultra legible)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Money Flow Widget (Clear horizontal In vs Out rows)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    onClick = { onNavigate(PrimaryScreen.HISTORY) },
                    modifier = Modifier
                        .weight(1f)
                        .height(192.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Money Flow", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Spacer(Modifier.height(3.dp))
                            val spentRatio = if (totalIn > 0L) ((totalOut * 100L) / totalIn).toInt() else 0
                            Text(
                                text = if (totalIn == 0L) "No income" else "$spentRatio% spent",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianInk
                            )
                        }

                        if (totalIn == 0L) {
                            Text("Log income to compare inflow vs outflow.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        } else {
                            val maxFlow = maxOf(totalIn, totalOut).coerceAtLeast(1L).toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Income bar
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("In", style = MaterialTheme.typography.labelSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
                                        Text(formatCompact(totalIn, hide), style = MaterialTheme.typography.labelSmall, color = ObsidianInk, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(SubtleSurface)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((totalIn / maxFlow).coerceIn(0.08f, 1f))
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(PositiveGreen)
                                        )
                                    }
                                }
                                // Expense bar
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Out", style = MaterialTheme.typography.labelSmall, color = TallyOrange, fontWeight = FontWeight.Bold)
                                        Text(formatCompact(totalOut, hide), style = MaterialTheme.typography.labelSmall, color = ObsidianInk, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(SubtleSurface)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((totalOut / maxFlow).coerceIn(0.08f, 1f))
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(TallyOrange)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Savings Rate Widget (Dark Carbon card, crisp bars + readable labels)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = TallyCarbon,
                    onClick = { onNavigate(PrimaryScreen.HISTORY) },
                    modifier = Modifier
                        .weight(1f)
                        .height(192.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Savings Rate", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.65f))
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "$displaySavingsRate%",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text("Monthly saved", style = MaterialTheme.typography.labelSmall, color = TallyOrange)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            listOf("Jul" to 0.38f, "Aug" to 0.45f, "Sep" to 0.40f, "Oct" to 0.56f, "Nov" to 0.82f).forEachIndexed { i, (m, f) ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((46 * f).dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (i == 4) TallyOrange else Color.White.copy(alpha = 0.22f))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = m,
                                        fontSize = 10.sp,
                                        color = if (i == 4) Color.White else Color.White.copy(alpha = 0.55f),
                                        fontWeight = if (i == 4) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Forecast Widget (Clean Trajectory Line + Clear Pill Markers)
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("End-of-Month Forecast", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = formatCompact(forecastEndMonth, hide),
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianInk
                            )
                        }
                        Surface(shape = RoundedCornerShape(100.dp), color = SubtleSurface) {
                            Text(
                                text = "On Dec 31",
                                style = MaterialTheme.typography.labelMedium,
                                color = ObsidianInk,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Trajectory bar showing Now -> Projected after bills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Now\n${formatCompact(liquidBalance, hide)}", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(SubtleSurface)
                        ) {
                            val ratio = if (liquidBalance > 0L) (forecastEndMonth.toFloat() / liquidBalance.toFloat()).coerceIn(0.15f, 1f) else 0.5f
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Brush.horizontalGradient(listOf(ObsidianInk, TallyOrange)))
                            )
                        }
                        Text("Dec 31\n${formatCompact(forecastEndMonth, hide)}", style = MaterialTheme.typography.labelSmall, color = ObsidianInk, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 6. Upcoming Bills Widget
        item {
            val dueDays = unpaidBills.map { it.dueDay }.toSet()
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, TallyCardBorder),
                onClick = { onNavigate(PrimaryScreen.BILLS) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Upcoming Bills", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Spacer(Modifier.height(2.dp))
                            Text(formatCompact(upcomingBillsTotal, hide), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = ObsidianInk)
                        }
                        Surface(shape = RoundedCornerShape(100.dp), color = TallyOrangeSoft) {
                            Text(
                                text = "${unpaidBills.size} bill${if (unpaidBills.size != 1) "s" else ""} left",
                                style = MaterialTheme.typography.labelMedium,
                                color = TallyOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1..7, 8..14, 15..21).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                week.forEach { d ->
                                    val hasBill = d in dueDays
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (hasBill) TallyOrange else SubtleSurface.copy(alpha = 0.7f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (hasBill) Color.White else MutedInk,
                                            fontWeight = if (hasBill) FontWeight.Bold else FontWeight.Medium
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
}

@Composable
private fun TrendComparisonChart(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle horizontal baseline gridlines
        listOf(0.25f, 0.55f, 0.85f).forEach { yFrac ->
            drawLine(
                color = Color(0xFFE6E6E2),
                start = Offset(0f, h * yFrac),
                end = Offset(w, h * yFrac),
                strokeWidth = 2f
            )
        }

        // Nov (previous month) dashed line across full width
        val novPoints = listOf(0.84f, 0.76f, 0.66f, 0.58f, 0.50f, 0.40f, 0.32f, 0.24f)
        val novLine = Path().apply {
            novPoints.forEachIndexed { idx, yFrac ->
                val x = w * (idx.toFloat() / (novPoints.size - 1))
                if (idx == 0) moveTo(x, h * yFrac) else lineTo(x, h * yFrac)
            }
        }
        drawPath(
            novLine,
            color = SubtleInk,
            style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)), cap = StrokeCap.Round)
        )

        // Dec (current month) smooth gradient fill + orange stroke up to mid-month
        val decPoints = listOf(0.88f, 0.68f, 0.54f, 0.36f, 0.30f, 0.18f)
        val decWidth = w * 0.65f
        val decFill = Path().apply {
            moveTo(0f, h)
            decPoints.forEachIndexed { idx, yFrac ->
                val x = decWidth * (idx.toFloat() / (decPoints.size - 1))
                lineTo(x, h * yFrac)
            }
            lineTo(decWidth, h)
            close()
        }
        drawPath(
            decFill,
            brush = Brush.verticalGradient(
                listOf(TallyOrange.copy(alpha = 0.28f), TallyOrange.copy(alpha = 0.02f))
            )
        )

        val decLine = Path().apply {
            decPoints.forEachIndexed { idx, yFrac ->
                val x = decWidth * (idx.toFloat() / (decPoints.size - 1))
                if (idx == 0) moveTo(x, h * yFrac) else lineTo(x, h * yFrac)
            }
        }
        drawPath(
            decLine,
            color = TallyOrange,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        // End point indicator
        val endX = decWidth
        val endY = h * decPoints.last()
        drawCircle(color = Color.White, radius = 9f, center = Offset(endX, endY))
        drawCircle(color = TallyOrange, radius = 6f, center = Offset(endX, endY))
    }
}
