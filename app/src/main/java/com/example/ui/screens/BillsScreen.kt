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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BillEntity
import com.example.data.local.BillInsightEntity
import com.example.ui.components.BillBrandAvatar
import com.example.ui.components.findBillBrand
import com.example.ui.components.formatNumber
import com.example.ui.components.formatOrdinal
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
import com.example.ui.viewmodel.WorthfulUiState

@Composable
fun BillsScreen(
    state: WorthfulUiState,
    onToggleCalendarMode: (Boolean) -> Unit,
    onToggleHideBalances: () -> Unit,
    onToggleBillPaid: (BillEntity) -> Unit,
    onAcceptInsight: (BillInsightEntity) -> Unit,
    onDismissInsight: (Long) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val hide = state.prefs.hideBalances
    val calendarMode = state.nav.billsCalendarMode
    var selectedDay by remember { mutableIntStateOf(14) }

    val totalAmount = state.bills.sumOf { it.amount }
    val paidAmount = state.bills.filter { it.isPaidThisMonth }.sumOf { it.amount }
    val leftToPay = (totalAmount - paidAmount).coerceAtLeast(0L)
    val paidPercent = if (totalAmount > 0L) ((paidAmount * 100L) / totalAmount).toInt() else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Bills v | [ Dec 2026 Monthly | Sort | List | Calendar ] (matches 044 & 045)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Bills", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(20.dp))
                }

                Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.selectedMonthLabel, style = MaterialTheme.typography.labelLarge, color = if (calendarMode) MutedInk else ObsidianInk)
                            Text("Monthly ⌄", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                        }
                        Box(modifier = Modifier.padding(horizontal = 8.dp).width(1.dp).height(20.dp).background(HairlineDivider))
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Sort", tint = ObsidianInk, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .testTag("bills_list_toggle")
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (!calendarMode) Color(0xFFE6E6EA) else Color.Transparent)
                                .clickable { onToggleCalendarMode(false) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ViewAgenda, contentDescription = "List view", tint = ObsidianInk, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .testTag("bills_calendar_toggle")
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (calendarMode) Color(0xFFE6E6EA) else Color.Transparent)
                                .clickable { onToggleCalendarMode(true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar view", tint = ObsidianInk, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (calendarMode) {
            // Bills Calendar View (matches screenshot 045)
            item {
                BillsCalendarGridCard(
                    bills = state.bills,
                    selectedDay = selectedDay,
                    onSelectDay = { selectedDay = it }
                )
            }
            item {
                val dayBills = state.bills.filter { it.dueDay == selectedDay }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Dec $selectedDay, 2026",
                        style = MaterialTheme.typography.titleMedium,
                        color = MutedInk,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    if (dayBills.isEmpty()) {
                        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 26.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Nothing due this day.", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                            }
                        }
                    } else {
                        dayBills.forEach { bill ->
                            BillCompactRowCard(
                                bill = bill,
                                hide = hide,
                                onTogglePaid = { onToggleBillPaid(bill) },
                                onEdit = { onOpenSheet(ActiveSheet.AddBill(editing = bill)) }
                            )
                        }
                    }
                }
            }
        } else {
            // Bills List View (matches screenshot 044)
            item {
                Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Left to pay", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(formatNumber(leftToPay, hide), style = MaterialTheme.typography.displayLarge, color = ObsidianInk)
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .background(PositivePillBg, RoundedCornerShape(100.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("$paidPercent% paid", style = MaterialTheme.typography.labelSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(shape = CircleShape, color = SubtleSurface, onClick = onToggleHideBalances, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (hide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = "Toggle balance",
                                        tint = MutedInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = HairlineDivider)
                        Spacer(Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                            Text(formatNumber(totalAmount, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Paid", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                            Text(formatNumber(paidAmount, hide), style = MaterialTheme.typography.titleMedium, color = ObsidianInk, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("vs Nov", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                            Text(if (state.prefs.isDemoMode) "↑ 708.6%" else "0%", style = MaterialTheme.typography.titleSmall, color = NegativeRed)
                        }
                    }
                }
            }

            // Smart Bill Insights (matches screenshot 044!)
            state.billInsights.forEach { insight ->
                item(key = "insight_${insight.id}") {
                    BillInsightCard(
                        insight = insight,
                        onAccept = { onAcceptInsight(insight) },
                        onDismiss = { onDismissInsight(insight.id) }
                    )
                }
            }

            // Stacked Bill Cards Deck
            if (state.bills.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.EventNote, contentDescription = null, tint = MutedInk, modifier = Modifier.size(38.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No recurring bills yet", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Spacer(Modifier.height(4.dp))
                            Text("Tap + to add electricity, internet, rent, or subscriptions.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                    }
                }
            } else {
                item {
                    OverlappingBillsDeck(
                        bills = state.bills,
                        hide = hide,
                        onTogglePaid = onToggleBillPaid,
                        onEdit = { onOpenSheet(ActiveSheet.AddBill(editing = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BillInsightCard(
    insight: BillInsightEntity,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    when (insight.kind) {
        "RECURRING_SUGGESTION" -> {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SubtleSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Autorenew, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(insight.title, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Text(insight.subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonDark)
                        ) {
                            Text("Add as Bill", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = SubtleSurface,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Not a Bill", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                            }
                        }
                    }
                }
            }
        }
        else -> {
            val isUp = insight.kind == "AMOUNT_UP"
            val matchedBrand = remember(insight.targetBillName) { findBillBrand("", insight.targetBillName) }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (isUp) Color(0xFFEBE4D7) else Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.Top) {
                    if (matchedBrand != null) {
                        BillBrandAvatar(
                            iconKey = matchedBrand.key,
                            billName = insight.targetBillName,
                            fallbackColor = Color(matchedBrand.colorHex),
                            size = 38.dp,
                            cornerRadius = 11.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isUp) Icons.AutoMirrored.Rounded.CallMade else Icons.AutoMirrored.Rounded.CallReceived,
                            contentDescription = null,
                            tint = if (isUp) WarningAmber else ObsidianInk,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(insight.title, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text(insight.subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            Text(
                                text = "Update bill to ${formatNumber(insight.suggestedAmount)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianInk,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier.clickable { onAccept() }
                            )
                            Text(
                                text = "Ignore",
                                style = MaterialTheme.typography.titleSmall,
                                color = MutedInk,
                                modifier = Modifier.clickable { onDismiss() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlappingBillsDeck(
    bills: List<BillEntity>,
    hide: Boolean,
    onTogglePaid: (BillEntity) -> Unit,
    onEdit: (BillEntity) -> Unit
) {
    val peek = 74.dp
    val cardHeight = 104.dp
    val totalHeight = cardHeight + peek * (bills.size - 1)

    Box(modifier = Modifier.fillMaxWidth().height(totalHeight)) {
        bills.forEachIndexed { idx, bill ->
            val baseColor = Color(bill.colorHex)
            Box(
                modifier = Modifier
                    .padding(top = peek * idx)
                    .fillMaxWidth()
                    .height(cardHeight)
                    .shadow(8.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(baseColor, baseColor.copy(alpha = 0.85f))
                        )
                    )
                    .clickable { onEdit(bill) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        BillBrandAvatar(
                            iconKey = bill.iconKey,
                            billName = bill.name,
                            fallbackColor = baseColor,
                            size = 38.dp,
                            cornerRadius = 11.dp,
                            onColoredCard = true
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(bill.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Due ${formatOrdinal(bill.dueDay)} · ${bill.cardName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatNumber(bill.amount, hide), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    when {
                                        bill.isPaidThisMonth -> Color.Black.copy(alpha = 0.35f)
                                        bill.isOverdue -> Color(0xFF141416)
                                        else -> Color.White.copy(alpha = 0.22f)
                                    }
                                )
                                .clickable { onTogglePaid(bill) }
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = when {
                                    bill.isPaidThisMonth -> "Paid ✓"
                                    bill.isOverdue -> "Overdue"
                                    else -> "Mark paid"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillsCalendarGridCard(
    bills: List<BillEntity>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val billsByDay = remember(bills) { bills.groupBy { it.dueDay } }

    Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("December 2026", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.height(14.dp))

            // Dec 1, 2026 is Tuesday -> 2 leading days (29, 30 Nov)
            val cells: List<Int?> = listOf(null, null) + (1..31).toList() + listOf(null, null)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cells.chunked(7).forEachIndexed { weekIdx, week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEachIndexed { dayCol, dayNum ->
                            if (dayNum == null) {
                                val mutedLabel = if (weekIdx == 0) "${29 + dayCol}" else "${dayCol - 4}"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .padding(4.dp)
                                ) {
                                    Text(mutedLabel, style = MaterialTheme.typography.bodySmall, color = SubtleInk)
                                }
                            } else {
                                val dayBills = billsByDay[dayNum].orEmpty()
                                val isSelected = selectedDay == dayNum
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF3F4F6))
                                        .then(
                                            if (isSelected) Modifier.border(1.8.dp, ObsidianInk, RoundedCornerShape(12.dp))
                                            else Modifier
                                        )
                                        .clickable { onSelectDay(dayNum) }
                                        .padding(5.dp)
                                ) {
                                    Text("$dayNum", style = MaterialTheme.typography.bodySmall, color = ObsidianInk)
                                    if (dayBills.isNotEmpty()) {
                                        val first = dayBills.first()
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 2.dp)
                                        ) {
                                            BillBrandAvatar(
                                                iconKey = first.iconKey,
                                                billName = first.name,
                                                fallbackColor = Color(first.colorHex),
                                                size = 28.dp,
                                                cornerRadius = 8.dp
                                            )
                                            if (dayBills.size > 1) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .background(ObsidianInk, RoundedCornerShape(100.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text("+${dayBills.size - 1}", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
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
}

@Composable
private fun BillCompactRowCard(
    bill: BillEntity,
    hide: Boolean,
    onTogglePaid: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BillBrandAvatar(
                iconKey = bill.iconKey,
                billName = bill.name,
                fallbackColor = Color(bill.colorHex),
                size = 40.dp,
                cornerRadius = 12.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(bill.name, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                Text(bill.cardName, style = MaterialTheme.typography.bodySmall, color = MutedInk)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatNumber(bill.amount, hide), style = MaterialTheme.typography.titleSmall, color = ObsidianInk, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onTogglePaid() }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (bill.isPaidThisMonth) PositiveGreen else SubtleInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (bill.isPaidThisMonth) "Paid" else "Mark paid", style = MaterialTheme.typography.labelSmall, color = if (bill.isPaidThisMonth) PositiveGreen else MutedInk)
                }
            }
        }
    }
}
