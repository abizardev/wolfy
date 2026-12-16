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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BillEntity
import com.example.ui.components.BillBrandAvatar
import com.example.ui.components.SolarIcon
import com.example.ui.components.SolarIcons
import com.example.ui.components.formatCompact
import com.example.ui.components.formatNumber
import com.example.ui.components.formatOrdinal
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositivePillBg
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TallyCarbon
import com.example.ui.theme.TallyCarbonElevated
import com.example.ui.theme.TallyCardBorder
import com.example.ui.theme.TallyOrange
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.WorthfulUiState

@Composable
fun BillsScreen(
    state: WorthfulUiState,
    onToggleCalendarMode: (Boolean) -> Unit,
    onToggleHideBalances: () -> Unit,
    onToggleBillPaid: (BillEntity) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val hide = state.prefs.hideBalances
    val calendarMode = state.nav.billsCalendarMode
    var selectedDay by remember { mutableIntStateOf(14) }
    var billToConfirmPay by remember { mutableStateOf<BillEntity?>(null) }

    val totalAmount = state.bills.sumOf { it.amount }
    val paidAmount = state.bills.filter { it.isPaidThisMonth }.sumOf { it.amount }
    val leftToPay = (totalAmount - paidAmount).coerceAtLeast(0L)
    val paidPercent = if (totalAmount > 0L) ((paidAmount * 100L) / totalAmount).toInt().coerceIn(0, 100) else 0
    val paidCount = state.bills.count { it.isPaidThisMonth }
    val unpaidCount = state.bills.size - paidCount

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Bills + controls + Add Bill (+) button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Bills", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
                    Text(
                        text = if (state.bills.isEmpty()) "No bills added" else if (unpaidCount == 0) "All settled this month" else "$unpaidCount unpaid · $paidCount paid",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, TallyCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.selectedMonthLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = ObsidianInk
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .width(1.dp)
                                    .height(18.dp)
                                    .background(HairlineDivider)
                            )
                            Box(
                                modifier = Modifier
                                    .testTag("bills_list_toggle")
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (!calendarMode) ObsidianInk else Color.Transparent)
                                    .clickable { onToggleCalendarMode(false) },
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(
                                    SolarIcons.List,
                                    contentDescription = "List view",
                                    tint = if (!calendarMode) Color.White else ObsidianInk,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .testTag("bills_calendar_toggle")
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (calendarMode) ObsidianInk else Color.Transparent)
                                    .clickable { onToggleCalendarMode(true) },
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(
                                    SolarIcons.Calendar,
                                    contentDescription = "Calendar view",
                                    tint = if (calendarMode) Color.White else ObsidianInk,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .testTag("bills_add_button")
                            .minimumInteractiveComponentSize()
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(ObsidianInk)
                            .clickable { onOpenSheet(ActiveSheet.AddBill()) },
                        contentAlignment = Alignment.Center
                    ) {
                        SolarIcon(
                            iconRes = SolarIcons.Add,
                            contentDescription = "Add Bill",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (calendarMode) {
            // Bills Calendar View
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
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, TallyCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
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
                                onRequestConfirmPaid = { billToConfirmPay = bill },
                                onEdit = { onOpenSheet(ActiveSheet.AddBill(editing = bill)) }
                            )
                        }
                    }
                }
            }
        } else {
            // Carbon Bento "Left to pay" Summary Widget with Circular Ring Gauge
            item {
                BillsSummaryBentoCard(
                    leftToPay = leftToPay,
                    totalAmount = totalAmount,
                    paidAmount = paidAmount,
                    paidPercent = paidPercent,
                    paidCount = paidCount,
                    totalCount = state.bills.size,
                    hide = hide,
                    onToggleHide = onToggleHideBalances
                )
            }

            // Stacked Bill Cards Deck with Clear Payment Confirmation Buttons
            if (state.bills.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SolarIcon(SolarIcons.Bill, contentDescription = null, tint = MutedInk, modifier = Modifier.size(38.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No recurring bills yet", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Tap + above to add electricity, internet, rent, or subscriptions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Your Bills", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Text("Tap Pay to confirm · Tap card to edit", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                    }
                }

                item {
                    OverlappingBillsDeck(
                        bills = state.bills,
                        hide = hide,
                        onRequestConfirmPaid = { billToConfirmPay = it },
                        onEdit = { onOpenSheet(ActiveSheet.AddBill(editing = it)) }
                    )
                }
            }
        }
    }

    // Payment Confirmation Dialog
    val activeBill = billToConfirmPay
    if (activeBill != null) {
        val markingPaid = !activeBill.isPaidThisMonth
        AlertDialog(
            onDismissRequest = { billToConfirmPay = null },
            containerColor = CardSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BillBrandAvatar(
                        iconKey = activeBill.iconKey,
                        billName = activeBill.name,
                        fallbackColor = Color(activeBill.colorHex),
                        size = 42.dp,
                        cornerRadius = 12.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = activeBill.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Due ${formatOrdinal(activeBill.dueDay)} · ${activeBill.cardName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedInk
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SubtleSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bill Amount", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                            Text(
                                text = formatNumber(activeBill.amount, hide),
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = if (markingPaid) {
                            "Confirm that this bill has been paid for ${state.selectedMonthLabel}?"
                        } else {
                            "This bill is currently marked as paid. Do you want to mark it as unpaid again?"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ObsidianInk
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleBillPaid(activeBill)
                        billToConfirmPay = null
                    },
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (markingPaid) PositiveGreen else PrimaryButtonDark
                    ),
                    modifier = Modifier.testTag("bill_confirm_pay_dialog_btn")
                ) {
                    Text(
                        text = if (markingPaid) "Confirm Paid" else "Mark Unpaid",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            billToConfirmPay = null
                            onOpenSheet(ActiveSheet.AddBill(editing = activeBill))
                        }
                    ) {
                        Text("Edit", color = MutedInk)
                    }
                    TextButton(onClick = { billToConfirmPay = null }) {
                        Text("Cancel", color = ObsidianInk)
                    }
                }
            }
        )
    }
}

@Composable
private fun BillsSummaryBentoCard(
    leftToPay: Long,
    totalAmount: Long,
    paidAmount: Long,
    paidPercent: Int,
    paidCount: Int,
    totalCount: Int,
    hide: Boolean,
    onToggleHide: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(TallyCarbon, Color(0xFF1F1C1A), Color(0xFF161618))
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Left to pay",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(TallyCarbonElevated)
                                .clickable { onToggleHide() },
                            contentAlignment = Alignment.Center
                        ) {
                            SolarIcon(
                                iconRes = if (hide) SolarIcons.Eye else SolarIcons.EyeClosed,
                                contentDescription = "Toggle balance",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatNumber(leftToPay, hide),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$paidCount of $totalCount bills paid",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (paidCount == totalCount && totalCount > 0) PositivePillBg else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Circular Ring Progress Gauge (widget reference style)
                Box(
                    modifier = Modifier.size(94.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                        val stroke = 9.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.14f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = TallyOrange,
                            startAngle = -90f,
                            sweepAngle = 360f * (paidPercent / 100f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$paidPercent%",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "paid",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            // Bottom 2-column metric strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Monthly", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (hide) "••••••" else formatCompact(totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Paid So Far", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (hide) "••••••" else formatCompact(paidAmount),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF7BE8B0),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlappingBillsDeck(
    bills: List<BillEntity>,
    hide: Boolean,
    onRequestConfirmPaid: (BillEntity) -> Unit,
    onEdit: (BillEntity) -> Unit
) {
    val peek = 84.dp
    val cardHeight = 114.dp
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
                            listOf(baseColor, baseColor.copy(alpha = 0.86f))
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
                            size = 40.dp,
                            cornerRadius = 12.dp,
                            onColoredCard = true
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = bill.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Due ${formatOrdinal(bill.dueDay)} · ${bill.cardName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatNumber(bill.amount, hide),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        // Prominent Payment Status / Confirm Button
                        Box(
                            modifier = Modifier
                                .testTag("bill_pay_action_${bill.id}")
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    when {
                                        bill.isPaidThisMonth -> PositiveGreen
                                        bill.isOverdue -> TallyOrange
                                        else -> Color.White
                                    }
                                )
                                .clickable { onRequestConfirmPaid(bill) }
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SolarIcon(
                                    iconRes = if (bill.isPaidThisMonth) SolarIcons.CheckCircle else SolarIcons.Check,
                                    contentDescription = if (bill.isPaidThisMonth) "Paid" else "Confirm Pay",
                                    tint = if (bill.isPaidThisMonth || bill.isOverdue) Color.White else ObsidianInk,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = when {
                                        bill.isPaidThisMonth -> "Paid"
                                        bill.isOverdue -> "Pay Now"
                                        else -> "Pay"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (bill.isPaidThisMonth || bill.isOverdue) Color.White else ObsidianInk,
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

@Composable
private fun BillsCalendarGridCard(
    bills: List<BillEntity>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val billsByDay = remember(bills) { bills.groupBy { it.dueDay } }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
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
    onRequestConfirmPaid: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, TallyCardBorder),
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
                size = 42.dp,
                cornerRadius = 12.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(bill.name, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                Text(bill.cardName, style = MaterialTheme.typography.bodySmall, color = MutedInk)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatNumber(bill.amount, hide),
                    style = MaterialTheme.typography.titleSmall,
                    color = ObsidianInk,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            if (bill.isPaidThisMonth) PositivePillBg
                            else if (bill.isOverdue) TallyOrange
                            else SubtleSurface
                        )
                        .clickable { onRequestConfirmPaid() }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SolarIcon(
                            iconRes = SolarIcons.CheckCircle,
                            contentDescription = null,
                            tint = if (bill.isPaidThisMonth) PositiveGreen else if (bill.isOverdue) Color.White else ObsidianInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (bill.isPaidThisMonth) "Paid" else if (bill.isOverdue) "Pay Now" else "Pay",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bill.isPaidThisMonth) PositiveGreen else if (bill.isOverdue) Color.White else ObsidianInk,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
