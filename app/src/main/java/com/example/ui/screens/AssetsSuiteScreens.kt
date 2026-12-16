package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AssetEntity
import com.example.data.local.GoalEntity
import com.example.ui.components.GuillocheCurrencyBackground
import com.example.ui.components.colorForCategory
import com.example.ui.components.currencyDisplayName
import com.example.ui.components.currencyRateToIdr
import com.example.ui.components.currencySymbol
import com.example.ui.components.formatCompact
import com.example.ui.components.formatDecimal
import com.example.ui.components.formatNumber
import com.example.ui.components.formatSignedNumber
import com.example.ui.components.iconForKey
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.DeckBronze
import com.example.ui.theme.DeckCharcoal
import com.example.ui.theme.DeckCrimson
import com.example.ui.theme.DeckEmerald
import com.example.ui.theme.DeckPurple
import com.example.ui.theme.DeckRoyalBlue
import com.example.ui.theme.DeckRust
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositivePillBg
import com.example.ui.theme.SubtleSurface
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.AssetsSubView
import com.example.ui.viewmodel.WorthfulUiState

@Composable
fun AssetsSuiteScreen(
    state: WorthfulUiState,
    onSelectSubView: (AssetsSubView) -> Unit,
    onSelectMonth: (Int) -> Unit,
    onToggleHideBalances: () -> Unit,
    onContributeGoal: (GoalEntity, Long) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    var subViewMenuOpen by remember { mutableStateOf(false) }
    var monthMenuOpen by remember { mutableStateOf(false) }
    var goalFilter by remember { mutableStateOf("Active") }
    var goalFilterMenuOpen by remember { mutableStateOf(false) }
    var goalToContribute by remember { mutableStateOf<GoalEntity?>(null) }

    val hide = state.prefs.hideBalances
    val subView = state.nav.assetsSubView

    val positiveAssets = state.assets.filter { !it.isLiability }
    val liabilityAssets = state.assets.filter { it.isLiability }
    val bankAndCashBalance = state.cards.filter { !it.isCreditLike }.sumOf { it.remainingAmount }
    val creditCardDebt = state.cards.filter { it.isCreditLike }.sumOf { it.totalUsed }

    val totalAssets = positiveAssets.sumOf { it.value } + bankAndCashBalance
    val liquidAssets = positiveAssets.filter { it.isLiquid }.sumOf { it.value } + bankAndCashBalance
    val nonLiquidAssets = positiveAssets.filter { !it.isLiquid && it.category != "Receivables" }.sumOf { it.value }
    val receivables = positiveAssets.filter { it.category == "Receivables" }.sumOf { it.value }
    val totalLiabilities = liabilityAssets.sumOf { it.value } + creditCardDebt
    val netWorth = totalAssets - totalLiabilities

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Assets/Goals/Wealth Dropdown | Month or Active Filter Pill (matches 046, 048, 049, 050)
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
                            .testTag("assets_subview_dropdown")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { subViewMenuOpen = true }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(subView.label, style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Switch view", tint = MutedInk, modifier = Modifier.size(22.dp))
                    }
                    DropdownMenu(
                        expanded = subViewMenuOpen,
                        onDismissRequest = { subViewMenuOpen = false },
                        modifier = Modifier.width(190.dp).background(Color.White)
                    ) {
                        listOf(
                            Triple(AssetsSubView.ASSETS, "Assets", Icons.Rounded.PieChart),
                            Triple(AssetsSubView.GOALS, "Goals", Icons.Rounded.TrackChanges),
                            Triple(AssetsSubView.WEALTH, "Wealth", Icons.AutoMirrored.Rounded.TrendingUp)
                        ).forEach { (sv, label, icon) ->
                            DropdownMenuItem(
                                text = { Text(label, fontWeight = if (subView == sv) FontWeight.Bold else FontWeight.Normal) },
                                leadingIcon = {
                                    if (subView == sv) Icon(Icons.Rounded.Check, null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                },
                                trailingIcon = { Icon(icon, null, tint = ObsidianInk, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    onSelectSubView(sv)
                                    subViewMenuOpen = false
                                }
                            )
                        }
                    }
                }

                when (subView) {
                    AssetsSubView.GOALS -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                Surface(shape = RoundedCornerShape(100.dp), color = Color.White, onClick = { goalFilterMenuOpen = true }) {
                                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        val count = when (goalFilter) {
                                            "Active" -> state.goals.count { !it.isCompleted }
                                            "Completed" -> state.goals.count { it.isCompleted }
                                            else -> state.goals.size
                                        }
                                        Text("$goalFilter  $count", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                                    }
                                }
                                DropdownMenu(expanded = goalFilterMenuOpen, onDismissRequest = { goalFilterMenuOpen = false }) {
                                    listOf("Active", "Completed", "All").forEach { f ->
                                        DropdownMenuItem(text = { Text(f) }, onClick = { goalFilter = f; goalFilterMenuOpen = false })
                                    }
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                onClick = { onOpenSheet(ActiveSheet.AddGoal()) },
                                modifier = Modifier.testTag("add_goal_top_button").size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add goal", tint = ObsidianInk, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    else -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                Surface(shape = RoundedCornerShape(100.dp), color = Color.White, onClick = { monthMenuOpen = true }) {
                                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(state.selectedMonthLabel, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                                    }
                                }
                                DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                                    listOf(0 to "Oct 2026", 1 to "Nov 2026", 2 to "Dec 2026").forEach { (idx, lbl) ->
                                        DropdownMenuItem(text = { Text(lbl) }, onClick = { onSelectMonth(idx); monthMenuOpen = false })
                                    }
                                }
                            }
                            Surface(shape = CircleShape, color = Color.White, onClick = { onOpenSheet(ActiveSheet.Portfolio) }, modifier = Modifier.size(42.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.FilterList, contentDescription = "Portfolio", tint = ObsidianInk, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        when (subView) {
            // ================================================
            // ASSETS VIEW (Matches Screenshot 046)
            // ================================================
            AssetsSubView.ASSETS -> {
                item {
                    val catSums = positiveAssets.groupBy { it.category }
                        .mapValues { (_, list) -> list.sumOf { it.value } }
                        .toList()
                        .sortedByDescending { it.second }
                    val safeTotal = totalAssets.coerceAtLeast(1L)

                    Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Total assets", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(formatNumber(totalAssets, hide), style = MaterialTheme.typography.displayLarge, color = ObsidianInk)
                                Surface(shape = CircleShape, color = SubtleSurface, onClick = onToggleHideBalances, modifier = Modifier.size(36.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(if (hide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = "Hide balances", tint = MutedInk, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("vs Nov ", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                                Text(
                                    text = if (state.prefs.isDemoMode) "+86,830,579 (+4.8%)" else "+0 (0%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PositiveGreen
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                            // Segmented allocation bar
                            SegmentedAllocationBar(
                                segments = catSums.map { (cat, sum) ->
                                    colorForCategory(cat) to (sum.toFloat() / safeTotal.toFloat()).coerceAtLeast(0.03f)
                                }.ifEmpty { listOf(SubtleSurface to 1f) }
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                catSums.take(3).forEach { (cat, sum) ->
                                    val pct = ((sum * 100L) / safeTotal).toInt()
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colorForCategory(cat)))
                                        Spacer(Modifier.width(5.dp))
                                        Text("$cat $pct%", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = HairlineDivider)
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .testTag("assets_open_portfolio_row")
                                    .fillMaxWidth()
                                    .clickable { onOpenSheet(ActiveSheet.Portfolio) },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFE5A000), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${positiveAssets.size} prices updated today 02:00", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Portfolio", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Currencies Section with Guilloche Deck (matches 046)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Currencies", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onOpenSheet(ActiveSheet.CurrencyRates) }
                        ) {
                            Text("Rates", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                item {
                    val idrSum = totalAssets - positiveAssets.filter { it.currency != "IDR" }.sumOf { it.value }
                    val usdIdr = positiveAssets.filter { it.currency == "USD" }.sumOf { it.value }
                    val sgdIdr = positiveAssets.filter { it.currency == "SGD" }.sumOf { it.value }
                    val jpyIdr = positiveAssets.filter { it.currency == "JPY" }.sumOf { it.value }
                    val safeTot = totalAssets.coerceAtLeast(1L)

                    val currencyCards = buildList {
                        add(CurrencyDeckItem("IDR", "Indonesian Rupiah", "Main currency", formatNumber(idrSum, hide), "${((idrSum * 100) / safeTot)}%", DeckCharcoal))
                        if (usdIdr > 0L) add(CurrencyDeckItem("USD", "US Dollar", "≈ ${formatCompact(usdIdr, hide)}", formatDecimal(usdIdr / currencyRateToIdr("USD"), hide), "${((usdIdr * 100) / safeTot).coerceAtLeast(1)}%", DeckEmerald))
                        if (sgdIdr > 0L) add(CurrencyDeckItem("SGD", "Singapore Dollar", "≈ ${formatCompact(sgdIdr, hide)}", formatDecimal(sgdIdr / currencyRateToIdr("SGD"), hide), "${((sgdIdr * 100) / safeTot).coerceAtLeast(1)}%", DeckRust))
                        if (jpyIdr > 0L) add(CurrencyDeckItem("JPY", "Japanese Yen", "≈ ${formatCompact(jpyIdr, hide)}", formatNumber((jpyIdr / currencyRateToIdr("JPY")).toLong(), hide), "0.2%", DeckRoyalBlue))
                    }

                    val peek = 66.dp
                    val bottomCardH = 190.dp
                    val totalH = bottomCardH + peek * (currencyCards.size - 1).coerceAtLeast(0)

                    Box(modifier = Modifier.fillMaxWidth().height(totalH)) {
                        currencyCards.forEachIndexed { idx, item ->
                            val isLast = idx == currencyCards.lastIndex
                            Box(
                                modifier = Modifier
                                    .padding(top = peek * idx)
                                    .fillMaxWidth()
                                    .height(if (isLast) bottomCardH else 96.dp)
                                    .shadow(8.dp, RoundedCornerShape(22.dp))
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onOpenSheet(ActiveSheet.CurrencyRates) }
                            ) {
                                GuillocheCurrencyBackground(
                                    color = item.color,
                                    symbol = currencySymbol(item.code),
                                    modifier = Modifier.fillMaxSize()
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.White.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(currencySymbol(item.code), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(item.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(item.amountDisplay, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(3.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(100.dp))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(item.pctDisplay, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                            }
                                        }
                                    }

                                    if (isLast && item.code != "IDR") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Column {
                                                Text("Rate (1 ${item.code})", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                                                Text("Rp ${formatDecimal(currencyRateToIdr(item.code))}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                            }
                                            Text("Daily rate", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Individual Asset Holdings Section
                if (positiveAssets.isNotEmpty()) {
                    item {
                        Text("Holdings", style = MaterialTheme.typography.titleMedium, color = ObsidianInk, modifier = Modifier.padding(start = 4.dp))
                    }
                    item {
                        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                positiveAssets.forEachIndexed { idx, asset ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenSheet(ActiveSheet.AddAsset(editing = asset)) }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val col = Color(asset.colorHex)
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(col.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(iconForKey(asset.category), contentDescription = null, tint = col, modifier = Modifier.size(19.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(asset.name, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                            Text("${asset.category} · ${asset.currency}", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                        }
                                        Text(formatNumber(asset.value, hide), style = MaterialTheme.typography.titleSmall, color = ObsidianInk, fontWeight = FontWeight.Bold)
                                    }
                                    if (idx < positiveAssets.lastIndex) HorizontalDivider(color = HairlineDivider)
                                }
                            }
                        }
                    }
                }
            }

            // ================================================
            // GOALS VIEW (Matches Screenshot 049)
            // ================================================
            AssetsSubView.GOALS -> {
                val filteredGoals = state.goals.filter { g ->
                    when (goalFilter) {
                        "Active" -> !g.isCompleted
                        "Completed" -> g.isCompleted
                        else -> true
                    }
                }
                val totalSaved = filteredGoals.sumOf { it.savedAmount }
                val totalTarget = filteredGoals.sumOf { it.targetAmount }
                val stillNeeded = (totalTarget - totalSaved).coerceAtLeast(0L)
                val addedInDec = filteredGoals.sumOf { it.addedThisMonth }
                val pctTarget = if (totalTarget > 0L) ((totalSaved * 100L) / totalTarget).toInt() else 0

                item {
                    Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Saved", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(formatNumber(totalSaved, hide), style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(PositivePillBg, RoundedCornerShape(100.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("$pctTarget% of target", style = MaterialTheme.typography.labelSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(shape = CircleShape, color = SubtleSurface, onClick = onToggleHideBalances, modifier = Modifier.size(34.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(if (hide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null, tint = MutedInk, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = HairlineDivider)
                            Spacer(Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Target", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                                Text(formatNumber(totalTarget, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Still needed", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                                Text(formatNumber(stillNeeded, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Added in Dec", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                                Text("+${formatNumber(addedInDec, hide)}", style = MaterialTheme.typography.titleMedium, color = PositiveGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (filteredGoals.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No savings goals yet", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                                Spacer(Modifier.height(10.dp))
                                PrimaryPillButton("Create a Goal", "empty_create_goal") {
                                    onOpenSheet(ActiveSheet.AddGoal())
                                }
                            }
                        }
                    }
                } else {
                    item {
                        val peek = 72.dp
                        val lastH = 148.dp
                        val totalH = lastH + peek * (filteredGoals.size - 1)
                        Box(modifier = Modifier.fillMaxWidth().height(totalH)) {
                            filteredGoals.forEachIndexed { idx, goal ->
                                val isLast = idx == filteredGoals.lastIndex
                                val bgCol = Color(goal.colorHex)
                                Box(
                                    modifier = Modifier
                                        .padding(top = peek * idx)
                                        .fillMaxWidth()
                                        .height(if (isLast) lastH else 104.dp)
                                        .shadow(8.dp, RoundedCornerShape(22.dp))
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Brush.linearGradient(listOf(bgCol, bgCol.copy(alpha = 0.85f))))
                                        .clickable { goalToContribute = goal }
                                        .padding(16.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color.White.copy(alpha = 0.18f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(iconForKey(goal.iconKey), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(goal.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                                    Text(goal.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1)
                                                }
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(formatNumber(goal.savedAmount, hide), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                                Spacer(Modifier.height(3.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(100.dp))
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text("${goal.progressPercent}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                                }
                                            }
                                        }
                                        if (isLast) {
                                            Column {
                                                Text("Still needed: ${formatNumber((goal.targetAmount - goal.savedAmount).coerceAtLeast(0L), hide)}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                                                Spacer(Modifier.height(6.dp))
                                                Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(100.dp)).background(Color.White.copy(alpha = 0.24f))) {
                                                    Box(modifier = Modifier.fillMaxWidth((goal.progressPercent / 100f).coerceIn(0.03f, 1f)).height(5.dp).clip(RoundedCornerShape(100.dp)).background(Color.White))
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

            // ================================================
            // WEALTH / NET WORTH VIEW (Matches Screenshot 050)
            // ================================================
            AssetsSubView.WEALTH -> {
                item {
                    Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Total", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(formatNumber(netWorth, hide), style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(PositivePillBg, RoundedCornerShape(100.dp))
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Text(if (state.prefs.isDemoMode) "↑ 6.0%" else "0%", style = MaterialTheme.typography.labelSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(shape = CircleShape, color = SubtleSurface, onClick = onToggleHideBalances, modifier = Modifier.size(34.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(if (hide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null, tint = MutedInk, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = HairlineDivider)
                            Spacer(Modifier.height(12.dp))
                            WealthSummaryRow("Liquid Assets", formatNumber(liquidAssets, hide), ObsidianInk)
                            WealthSummaryRow("Non-Liquid Assets", formatNumber(nonLiquidAssets, hide), ObsidianInk)
                            WealthSummaryRow("Receivables", formatNumber(receivables, hide), ObsidianInk)
                            WealthSummaryRow("Liabilities", "-${formatNumber(totalLiabilities, hide)}", ObsidianInk)
                            WealthSummaryRow("vs Nov", if (state.prefs.isDemoMode) "+74,452,121" else "+0", PositiveGreen)
                        }
                    }
                }

                item {
                    val propertyVal = positiveAssets.filter { it.category == "Property" }.sumOf { it.value }
                    val investmentsVal = positiveAssets.filter { it.category in listOf("Investment", "Stock", "Bonds") }.sumOf { it.value }
                    val cashAndBankVal = bankAndCashBalance + positiveAssets.filter { it.category in listOf("Cash", "Savings") }.sumOf { it.value }
                    val otherAssetsVal = positiveAssets.filter { it.category == "Vehicle" }.sumOf { it.value }
                    val mortgageVal = liabilityAssets.filter { it.category == "Mortgage" }.sumOf { it.value }
                    val installmentVal = liabilityAssets.filter { it.category == "Installment" }.sumOf { it.value }

                    val wealthCards = listOf(
                        WealthDeckItem("Property", "Non-liquid · 1", formatNumber(propertyVal, hide), "↑ 2.6%", Icons.Rounded.Home, DeckPurple),
                        WealthDeckItem("Cash & bank", "Liquid · ${state.cards.count { !it.isCreditLike }}", formatNumber(cashAndBankVal, hide), "↑ 16.7%", Icons.Rounded.AccountBalance, DeckEmerald),
                        WealthDeckItem("Other assets", "Non-liquid", formatNumber(otherAssetsVal, hide), "↑ 2.2%", Icons.Rounded.Inventory2, DeckBronze),
                        WealthDeckItem("Investments", "Liquid", formatNumber(investmentsVal, hide), "↑ 3.2%", Icons.AutoMirrored.Rounded.TrendingUp, DeckRoyalBlue),
                        WealthDeckItem("Receivables", "Non-liquid", formatNumber(receivables, hide), "", Icons.Rounded.Group, DeckRust),
                        WealthDeckItem("Mortgage", "1 item", "-${formatNumber(mortgageVal, hide)}", "", Icons.Rounded.Home, DeckCrimson),
                        WealthDeckItem("Installment", "1 item", "-${formatNumber(installmentVal, hide)}", "", Icons.Rounded.History, Color(0xFF7D4856)),
                        WealthDeckItem("Credit cards", "${state.cards.count { it.isCreditLike }} cards", "-${formatNumber(creditCardDebt, hide)}", "", Icons.Rounded.CreditCard, Color(0xFFA66B6B))
                    ).filter { it.amount != "0" && it.amount != "-0" }

                    if (wealthCards.isNotEmpty()) {
                        val peek = 72.dp
                        val lastH = 104.dp
                        val totalH = lastH + peek * (wealthCards.size - 1)
                        Box(modifier = Modifier.fillMaxWidth().height(totalH)) {
                            wealthCards.forEachIndexed { idx, w ->
                                Box(
                                    modifier = Modifier
                                        .padding(top = peek * idx)
                                        .fillMaxWidth()
                                        .height(lastH)
                                        .shadow(8.dp, RoundedCornerShape(22.dp))
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Brush.linearGradient(listOf(w.color, w.color.copy(alpha = 0.85f))))
                                        .padding(16.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.White.copy(alpha = 0.18f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(w.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(w.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                                Text(w.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(w.amount, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                            if (w.delta.isNotEmpty()) {
                                                Spacer(Modifier.height(3.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.Black.copy(alpha = 0.32f), RoundedCornerShape(100.dp))
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(w.delta, style = MaterialTheme.typography.labelSmall, color = Color.White)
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
        }
    }

    // Goal Contribution / Edit Dialog
    goalToContribute?.let { goal ->
        var addText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { goalToContribute = null },
            title = { Text(goal.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Saved ${formatNumber(goal.savedAmount)} of ${formatNumber(goal.targetAmount)} (${goal.progressPercent}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk
                    )
                    SoftInputField(
                        value = addText,
                        onValueChange = { addText = it.filter { c -> c.isDigit() } },
                        placeholder = "Add funds amount",
                        keyboardType = KeyboardType.Number
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val delta = addText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    if (delta > 0L) onContributeGoal(goal, delta)
                    goalToContribute = null
                }) { Text("Add Funds") }
            },
            dismissButton = {
                TextButton(onClick = {
                    val g = goal
                    goalToContribute = null
                    onOpenSheet(ActiveSheet.AddGoal(editing = g))
                }) { Text("Edit Goal") }
            }
        )
    }
}

private data class CurrencyDeckItem(
    val code: String,
    val name: String,
    val subtitle: String,
    val amountDisplay: String,
    val pctDisplay: String,
    val color: Color
)

private data class WealthDeckItem(
    val title: String,
    val subtitle: String,
    val amount: String,
    val delta: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
private fun WealthSummaryRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MutedInk)
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SegmentedAllocationBar(segments: List<Pair<Color, Float>>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(100.dp)),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        segments.forEach { (color, weight) ->
            Box(
                modifier = Modifier
                    .weight(weight.coerceAtLeast(0.02f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

// ============================================================
// Portfolio Modal Sheet (Matches Screenshot 047)
// ============================================================

@Composable
fun PortfolioSheetContent(
    assets: List<AssetEntity>,
    hide: Boolean,
    onOpenGoals: () -> Unit,
    onRefreshPrices: () -> Unit,
    onClose: () -> Unit
) {
    val portfolioAssets = remember(assets) {
        assets.filter { !it.isLiability && it.isLiquid }
    }
    val totalVal = portfolioAssets.sumOf { it.value }
    val unrealized = portfolioAssets.sumOf { (it.value - it.costBasis).coerceAtLeast(0L) }
    val realized = portfolioAssets.sumOf { it.realizedPnL }
    val totalPnL = unrealized + realized
    val totalCost = portfolioAssets.sumOf { it.costBasis }.coerceAtLeast(1L)
    val pnlPct = (totalPnL * 100.0) / totalCost.toDouble()

    val groups = remember(portfolioAssets) {
        portfolioAssets.groupBy { it.accountGroup }
            .map { (groupName, list) ->
                val sum = list.sumOf { it.value }
                val gain = list.sumOf { (it.value - it.costBasis).coerceAtLeast(0L) }
                val cost = list.sumOf { it.costBasis }.coerceAtLeast(1L)
                val pct = (gain * 100.0) / cost.toDouble()
                Triple(groupName, list, Triple(sum, gain, pct))
            }
            .sortedByDescending { it.third.first }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(680.dp)
            .background(CanvasBackground)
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
                Text("Portfolio", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetCircleIcon(Icons.Rounded.TrackChanges, "Goals", Color.White, ObsidianInk, onOpenGoals)
                    SheetCircleIcon(Icons.Rounded.Refresh, "Refresh prices", Color.White, ObsidianInk, onRefreshPrices)
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total portfolio", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                    Spacer(Modifier.height(4.dp))
                    Text(formatNumber(totalVal, hide), style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                    Spacer(Modifier.height(14.dp))

                    Surface(shape = RoundedCornerShape(18.dp), color = SubtleSurface, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Total P&L", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            Spacer(Modifier.height(4.dp))
                            Text(formatSignedNumber(totalPnL, hide), style = MaterialTheme.typography.headlineSmall, color = PositiveGreen)
                            Text("▲ ${formatDecimal(pnlPct)}%", style = MaterialTheme.typography.labelMedium, color = PositiveGreen)
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = HairlineDivider)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Unrealized ${formatSignedNumber(unrealized, hide)}", style = MaterialTheme.typography.labelSmall, color = ObsidianInk)
                                Text("Realized ${formatSignedNumber(realized, hide)}", style = MaterialTheme.typography.labelSmall, color = ObsidianInk)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    val safeT = totalVal.coerceAtLeast(1L).toFloat()
                    SegmentedAllocationBar(
                        segments = groups.map { (name, list, stats) ->
                            Color(list.first().colorHex) to (stats.first / safeT)
                        }.ifEmpty { listOf(SubtleSurface to 1f) }
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        groups.take(3).forEach { (name, list, stats) ->
                            val pct = ((stats.first * 100L) / totalVal.coerceAtLeast(1L)).toInt()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(list.first().colorHex)))
                                Spacer(Modifier.width(5.dp))
                                Text("$name $pct%", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                    }
                }
            }
        }

        // Account / All Filter Pills
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(100.dp), color = Color.White, modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Account", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                        }
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
                Surface(shape = RoundedCornerShape(100.dp), color = Color.White, modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FilterList, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("All", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                        }
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Overlapping Portfolio Account Cards
        if (groups.isNotEmpty()) {
            item {
                val peek = 74.dp
                val cardH = 104.dp
                val totalH = cardH + peek * (groups.size - 1)
                Box(modifier = Modifier.fillMaxWidth().height(totalH)) {
                    groups.forEachIndexed { idx, (groupName, list, stats) ->
                        val bg = Color(list.first().colorHex)
                        val sharePct = ((stats.first * 100L) / totalVal.coerceAtLeast(1L)).toInt()
                        Box(
                            modifier = Modifier
                                .padding(top = peek * idx)
                                .fillMaxWidth()
                                .height(cardH)
                                .shadow(8.dp, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.linearGradient(listOf(bg, bg.copy(alpha = 0.85f))))
                                .padding(16.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(iconForKey(list.first().category), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(groupName, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("${list.size} holding${if (list.size != 1) "s" else ""}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatNumber(stats.first, hide), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(3.dp))
                                    if (stats.second > 0L) {
                                        Text("▲ ${formatNumber(stats.second, hide)} · ${formatDecimal(stats.third)}%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.92f))
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .background(Color.Black.copy(alpha = 0.32f), RoundedCornerShape(100.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("$sharePct%", style = MaterialTheme.typography.labelSmall, color = Color.White)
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
}

@Composable
fun CurrencyRatesSheetContent(onClose: () -> Unit) {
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
            Text("Exchange Rates (vs IDR)", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                listOf("USD", "SGD", "EUR", "JPY", "GBP", "MYR", "AUD").forEachIndexed { idx, code ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(currencyDisplayName(code), style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            Text("1 $code (${currencySymbol(code)})", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                        Text("Rp ${formatDecimal(currencyRateToIdr(code))}", style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                    }
                    if (idx < 6) HorizontalDivider(color = HairlineDivider)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
