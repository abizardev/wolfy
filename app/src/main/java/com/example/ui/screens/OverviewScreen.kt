package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TallySpendingActivitySection
import com.example.ui.components.formatCompact
import com.example.ui.components.formatNumber
import com.example.ui.theme.BentoBlueBg
import com.example.ui.theme.BentoBlueStrong
import com.example.ui.theme.BentoLavenderBg
import com.example.ui.theme.BentoLavenderFill
import com.example.ui.theme.BentoLavenderLine
import com.example.ui.theme.BentoMintBg
import com.example.ui.theme.BentoMintStrong
import com.example.ui.theme.BentoOliveBg
import com.example.ui.theme.BentoOliveFill
import com.example.ui.theme.BentoPeachBg
import com.example.ui.theme.BentoPeachLight
import com.example.ui.theme.BentoPeachMid
import com.example.ui.theme.BentoPeachPale
import com.example.ui.theme.BentoPeachStrong
import com.example.ui.theme.BentoPinkBg
import com.example.ui.theme.BentoPinkSoft
import com.example.ui.theme.BentoPinkStrong
import com.example.ui.theme.BentoSageBg
import com.example.ui.theme.BentoSageStrong
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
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

    // Top categories breakdown
    val categoryTotals = remember(monthTxs, state.activeCurrency) {
        monthTxs.filter { it.type == "EXPENSE" && it.currency == state.activeCurrency }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }
    val topCat = categoryTotals.firstOrNull()
    val topCatPct = if (totalOut > 0 && topCat != null) ((topCat.second * 100L) / totalOut).toInt() else 0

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
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: Overview | [ Dec 2026 v | Home ]
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overview", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)

                Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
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
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Select month", tint = MutedInk, modifier = Modifier.size(16.dp))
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
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Back to Wallet",
                            tint = ObsidianInk,
                            modifier = Modifier
                                .size(19.dp)
                                .clickable { onNavigate(PrimaryScreen.WALLET) }
                        )
                    }
                }
            }
        }

        // Tally 3rd-Screen Module: Spending This Week (Dot-Matrix Bar Chart + Carbon Top Categories)
        item {
            TallySpendingActivitySection(
                transactions = monthTxs,
                activeCurrency = state.activeCurrency,
                monthlyBudget = budget,
                hideBalances = hide,
                onOpenCategoryBreakdown = { onOpenSheet(ActiveSheet.CategoryBreakdown) }
            )
        }

        // Hero Card: Left to spend (with black left accent strip) or Spent (matches 028 & 036)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                onClick = { onOpenSheet(ActiveSheet.EditBudget) },
                modifier = Modifier
                    .testTag("overview_budget_hero_card")
                    .fillMaxWidth()
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    if (budget > 0L) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(132.dp)
                                .background(ObsidianInk)
                        )
                    }
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        if (budget > 0L) {
                            Text("Left to spend · $daysLeft days left", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            Spacer(Modifier.height(6.dp))
                            Text(formatCompact(leftToSpend, hide), style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp), color = ObsidianInk)
                            Spacer(Modifier.height(6.dp))
                            Text("${formatCompact(totalOut, hide)} spent · ${formatCompact(budget, hide)} budget", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        } else {
                            Text("Spent", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            Spacer(Modifier.height(6.dp))
                            Text(formatCompact(totalOut, hide), style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp), color = ObsidianInk)
                            Spacer(Modifier.height(6.dp))
                            Text("${formatCompact(totalIn, hide)} in · ${formatCompact(totalOut, hide)} out", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        }
                    }
                }
            }
        }

        // Trend Blush Pink Card (matches 028 & 036)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BentoPinkBg,
                onClick = { onNavigate(PrimaryScreen.HISTORY) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Trend", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            if (totalOut > 0L) {
                                Spacer(Modifier.width(10.dp))
                                Text("↑ 102.5% vs Nov", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                        if (totalOut == 0L) {
                            Spacer(Modifier.height(4.dp))
                            Text("Add a transaction to see your month.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        } else {
                            Spacer(Modifier.height(2.dp))
                            Text(formatCompact(totalOut, hide), style = MaterialTheme.typography.headlineLarge, color = ObsidianInk)
                        }
                    }
                    if (totalOut > 0L) {
                        TrendAreaChart(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(98.dp)
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        // 2-Column Row 1: Top Category (Peach) + Budget (Olive)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Category Treemap Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BentoPeachBg,
                    onClick = { onOpenSheet(ActiveSheet.CategoryBreakdown) },
                    modifier = Modifier
                        .weight(1f)
                        .height(if (totalOut > 0L) 232.dp else 120.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Top Category", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            if (topCat == null) {
                                Spacer(Modifier.height(4.dp))
                                Text("Your biggest category shows here.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            } else {
                                Text(formatCompact(topCat.second, hide), style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                                Text("${topCat.first} · $topCatPct%", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                        if (topCat != null) {
                            CategoryTreemapMini(
                                categories = categoryTotals,
                                total = totalOut,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }

                // Budget Daily Pace Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BentoOliveBg,
                    onClick = { onOpenSheet(ActiveSheet.EditBudget) },
                    modifier = Modifier
                        .weight(1f)
                        .height(if (totalOut > 0L) 232.dp else 120.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Budget", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            if (budget == 0L) {
                                Spacer(Modifier.height(4.dp))
                                Text("Set a budget to get a daily limit.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            } else {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(formatCompact(dailyLimit, hide), style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                                    Spacer(Modifier.width(4.dp))
                                    Text("/ day", style = MaterialTheme.typography.bodySmall, color = ObsidianInk, modifier = Modifier.padding(bottom = 3.dp))
                                }
                                Text(if (budgetUsedPct > 75) "Too fast" else "On track", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                        if (budget > 0L) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(BentoOliveFill.copy(alpha = 0.45f))
                            ) {
                                // Filled usage bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((budgetUsedPct / 100f).coerceIn(0.05f, 1f))
                                        .background(BentoOliveFill)
                                )
                                // Vertical "Today" pace line at ~45%
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.45f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .width(1.5.dp)
                                            .fillMaxHeight()
                                            .background(ObsidianInk)
                                    )
                                }
                                Text(
                                    text = "$budgetUsedPct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianInk,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                )
                                Text(
                                    text = "Today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianInk,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 8.dp, start = 24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2-Column Row 2: Money Flow (Sky Blue) + Savings Rate (Mint Green)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BentoBlueBg,
                    onClick = { onNavigate(PrimaryScreen.HISTORY) },
                    modifier = Modifier
                        .weight(1f)
                        .height(if (totalIn > 0L) 196.dp else 120.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Money Flow", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            if (totalIn == 0L) {
                                Spacer(Modifier.height(4.dp))
                                Text("Add your income to see where it goes.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            } else {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(formatCompact(totalIn, hide), style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                                    Spacer(Modifier.width(4.dp))
                                    Text("in", style = MaterialTheme.typography.bodySmall, color = ObsidianInk, modifier = Modifier.padding(bottom = 3.dp))
                                }
                                val spentRatio = ((totalOut * 100L) / totalIn.coerceAtLeast(1L)).toInt()
                                Text("$spentRatio% spent", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                        if (totalIn > 0L) {
                            Spacer(Modifier.weight(1f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(0.75f)
                                        .background(BentoBlueStrong)
                                        .padding(6.dp)
                                ) {
                                    Text("${formatCompact(totalIn, hide)} in", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(0.95f)
                                        .background(BentoBlueStrong.copy(alpha = 0.25f))
                                        .padding(6.dp)
                                ) {
                                    Text("${formatCompact(totalOut, hide)} out", color = ObsidianInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BentoMintBg,
                    onClick = { onNavigate(PrimaryScreen.ASSETS) },
                    modifier = Modifier
                        .weight(1f)
                        .height(if (totalIn > 0L) 196.dp else 120.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Savings Rate", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            if (totalIn == 0L) {
                                Spacer(Modifier.height(4.dp))
                                Text("Shows after a full month with income.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            } else {
                                Text("$displaySavingsRate%", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                                Text("vs last month", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                        if (totalIn > 0L) {
                            Spacer(Modifier.weight(1f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                listOf("Jul" to 0.35f, "Aug" to 0.42f, "Sep" to 0.38f, "Oct" to 0.50f, "Nov" to 0.78f).forEachIndexed { i, (m, f) ->
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(m, fontSize = 9.sp, color = ObsidianInk)
                                        Spacer(Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(f)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(if (i == 4) BentoMintStrong else BentoMintStrong.copy(alpha = 0.25f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Forecast Lavender Card (matches 028)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BentoLavenderBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Forecast", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Spacer(Modifier.width(10.dp))
                            Text("On Dec 31", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(formatCompact(forecastEndMonth, hide), style = MaterialTheme.typography.headlineLarge, color = ObsidianInk)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawLine(
                                color = BentoLavenderLine,
                                start = Offset(0f, 8f),
                                end = Offset(size.width, 8f),
                                strokeWidth = 4f
                            )
                            drawRect(
                                color = BentoLavenderFill,
                                topLeft = Offset(0f, 10f),
                                size = androidx.compose.ui.geometry.Size(size.width, size.height - 10f)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Today", style = MaterialTheme.typography.labelSmall, color = ObsidianInk)
                            Text("Dec 31", style = MaterialTheme.typography.labelSmall, color = ObsidianInk)
                        }
                    }
                }
            }
        }

        // Upcoming Sage Green Card (matches 028)
        item {
            val dueDays = unpaidBills.map { it.dueDay }.toSet()
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BentoSageBg,
                onClick = { onNavigate(PrimaryScreen.BILLS) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Upcoming", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Spacer(Modifier.width(10.dp))
                        Text("${unpaidBills.size} bill${if (unpaidBills.size != 1) "s" else ""} left", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(formatCompact(upcomingBillsTotal, hide), style = MaterialTheme.typography.headlineLarge, color = ObsidianInk)
                    Spacer(Modifier.height(14.dp))
                    // Mini calendar strip rows (Days 1-21)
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
                                            .height(26.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (hasBill) BentoSageStrong else Color.White.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (hasBill) Color.White else MutedInk,
                                            fontWeight = if (hasBill) FontWeight.Bold else FontWeight.Normal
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
private fun TrendAreaChart(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Current month (left 45%) solid magenta area
            val decPoints = listOf(0.82f, 0.62f, 0.52f, 0.34f, 0.30f, 0.20f, 0.16f)
            val decPath = Path().apply {
                moveTo(0f, h)
                decPoints.forEachIndexed { idx, yFrac ->
                    val x = (w * 0.44f) * (idx.toFloat() / (decPoints.size - 1))
                    lineTo(x, h * yFrac)
                }
                lineTo(w * 0.44f, h)
                close()
            }
            drawPath(decPath, color = BentoPinkStrong)

            // Previous month (right 56%) soft area + dashed top line
            val novPoints = listOf(0.60f, 0.56f, 0.50f, 0.47f, 0.44f, 0.24f, 0.20f, 0.10f)
            val novFill = Path().apply {
                moveTo(w * 0.44f, h)
                novPoints.forEachIndexed { idx, yFrac ->
                    val x = w * 0.44f + (w * 0.56f) * (idx.toFloat() / (novPoints.size - 1))
                    lineTo(x, h * yFrac)
                }
                lineTo(w, h)
                close()
            }
            drawPath(novFill, color = BentoPinkSoft.copy(alpha = 0.72f))

            val novLine = Path().apply {
                novPoints.forEachIndexed { idx, yFrac ->
                    val x = w * 0.44f + (w * 0.56f) * (idx.toFloat() / (novPoints.size - 1))
                    if (idx == 0) moveTo(x, h * yFrac) else lineTo(x, h * yFrac)
                }
            }
            drawPath(
                novLine,
                color = BentoPinkStrong.copy(alpha = 0.65f),
                style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
            )
        }
        Text("Dec", style = MaterialTheme.typography.labelSmall, color = ObsidianInk, modifier = Modifier.align(Alignment.TopCenter).padding(end = 36.dp))
        Text("Nov", style = MaterialTheme.typography.labelSmall, color = ObsidianInk, modifier = Modifier.align(Alignment.TopEnd).padding(end = 14.dp, top = 12.dp))
    }
}

@Composable
private fun CategoryTreemapMini(
    categories: List<Pair<String, Long>>,
    total: Long,
    modifier: Modifier = Modifier
) {
    val safeTotal = total.coerceAtLeast(1L)
    val c1 = categories.getOrNull(0)
    val c2 = categories.getOrNull(1)
    val c3 = categories.getOrNull(2)
    val c4 = categories.getOrNull(3)

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        // Left column: #1 big block + #2 bottom block
        Column(modifier = Modifier.weight(0.56f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (c1 != null) {
                Box(
                    modifier = Modifier
                        .weight(0.74f)
                        .fillMaxWidth()
                        .background(BentoPeachStrong)
                        .padding(8.dp)
                ) {
                    Text("${c1.first}\n${(c1.second * 100 / safeTotal)}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 14.sp)
                }
            }
            if (c2 != null) {
                Box(
                    modifier = Modifier
                        .weight(0.26f)
                        .fillMaxWidth()
                        .background(BentoPeachMid)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("${c2.first} ${(c2.second * 100 / safeTotal)}%", color = ObsidianInk, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        // Right column: #3, #4, Other
        Column(modifier = Modifier.weight(0.44f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (c3 != null) {
                Box(
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxWidth()
                        .background(BentoPeachLight)
                        .padding(6.dp)
                ) {
                    Text("${c3.first}\n${(c3.second * 100 / safeTotal)}%", color = ObsidianInk, fontSize = 10.sp, lineHeight = 12.sp)
                }
            }
            if (c4 != null) {
                Box(
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxWidth()
                        .background(BentoPeachPale)
                        .padding(6.dp)
                ) {
                    Text("${c4.first}\n${(c4.second * 100 / safeTotal)}%", color = ObsidianInk, fontSize = 10.sp, lineHeight = 12.sp)
                }
            }
            Box(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxWidth()
                    .background(BentoPeachPale.copy(alpha = 0.7f))
                    .padding(6.dp)
            ) {
                val accounted = listOfNotNull(c1, c2, c3, c4).sumOf { it.second }
                val otherPct = (((safeTotal - accounted).coerceAtLeast(0L) * 100L) / safeTotal).toInt()
                Text("Other\n$otherPct%", color = ObsidianInk, fontSize = 10.sp, lineHeight = 12.sp)
            }
        }
    }
}
