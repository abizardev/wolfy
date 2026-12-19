package com.abizar.wolfy.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.abizar.wolfy.data.local.BillEntity
import com.abizar.wolfy.data.local.BillInsightEntity
import com.abizar.wolfy.ui.components.BillBrandAvatar
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.currencySymbol
import com.abizar.wolfy.ui.components.formatCompact
import com.abizar.wolfy.ui.components.formatNumber
import com.abizar.wolfy.ui.components.formatOrdinal
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.NegativePillBg
import com.abizar.wolfy.ui.theme.NegativeRed
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PositiveGreen
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleInk
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.CalendarMonthOption
import com.abizar.wolfy.ui.viewmodel.WolfyUiState
import java.util.Calendar

@Composable
fun BillsScreen(
    state: WolfyUiState,
    onToggleCalendarMode: (Boolean) -> Unit,
    onToggleHideBalances: () -> Unit,
    onToggleBillPaid: (BillEntity) -> Unit,
    onAcceptInsight: (BillInsightEntity) -> Unit,
    onDismissInsight: (Long) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val hide = state.prefs.hideBalances
    val bills = state.bills
    val remaining = bills.filter { !it.isPaidThisMonth }.sumOf { it.amount }
    val paid = bills.filter { it.isPaidThisMonth }.sumOf { it.amount }
    val activeCurrency = state.activeCurrency
    var confirmPayBill by remember { mutableStateOf<BillEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = s.navBills,
                        style = MaterialTheme.typography.headlineLarge,
                        color = ObsidianInk
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        onClick = onToggleHideBalances,
                        modifier = Modifier
                            .testTag("bills_eye_toggle")
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            SolarIcon(
                                iconRes = if (hide) SolarIcons.EyeClosed else SolarIcons.Eye,
                                contentDescription = if (isId) "Sembunyikan nominal" else "Hide amounts",
                                tint = ObsidianInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        onClick = { onToggleCalendarMode(!state.nav.billsCalendarMode) },
                        modifier = Modifier
                            .testTag("bills_calendar_toggle")
                            .minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SolarIcon(
                                iconRes = if (state.nav.billsCalendarMode) SolarIcons.List else SolarIcons.Calendar,
                                contentDescription = if (isId) "Ganti tampilan" else "Toggle view",
                                tint = ObsidianInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.nav.billsCalendarMode) (if (isId) "Daftar" else "List")
                                else (if (isId) "Kalender" else "Calendar"),
                                style = MaterialTheme.typography.labelLarge,
                                color = ObsidianInk
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = PrimaryButtonDark,
                        onClick = { onOpenSheet(ActiveSheet.AddBill()) },
                        modifier = Modifier
                            .testTag("bills_add_button")
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            SolarIcon(SolarIcons.Add, contentDescription = if (isId) "Tambah tagihan" else "Add bill", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // 2. Remaining & Paid Summary
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(if (isId) "Belum Dibayar" else "Remaining", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${currencySymbol(activeCurrency)} ${formatNumber(remaining, hide)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(if (isId) "Sudah Lunas" else "Paid", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${currencySymbol(activeCurrency)} ${formatNumber(paid, hide)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PositiveGreen,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Insights (only if available)
        if (state.billInsights.isNotEmpty()) {
            item {
                val insight = state.billInsights.first()
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TallyOrange.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(insight.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text(insight.subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = PrimaryButtonDark,
                                onClick = { onAcceptInsight(insight) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (isId) "Terapkan" else "Apply",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = SubtleSurface,
                                onClick = { onDismissInsight(insight.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = s.notifDismiss,
                                    color = MutedInk,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Calendar Mode vs Deck Mode
        if (state.nav.billsCalendarMode) {
            item {
                BillsCalendarGridCard(
                    month = state.currentMonthOption,
                    bills = bills,
                    onBillClick = { onOpenSheet(ActiveSheet.AddBill(editing = it)) }
                )
            }
        } else {
            item {
                if (bills.isEmpty()) {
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
                            Text(
                                text = if (isId) "Belum ada tagihan bulanan" else "No recurring bills yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianInk
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isId) "Tambahkan listrik, internet, cicilan, atau langgananmu." else "Add electricity, internet, or subscriptions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                            Spacer(Modifier.height(14.dp))
                            PrimaryPillButton(
                                label = if (isId) "Tambah Tagihan" else "Add Bill",
                                tag = "empty_add_bill_button",
                                onClick = { onOpenSheet(ActiveSheet.AddBill()) }
                            )
                        }
                    }
                } else {
                    OverlappingBillsDeck(
                        bills = bills,
                        hide = hide,
                        onBillClick = { onOpenSheet(ActiveSheet.AddBill(editing = it)) },
                        onTogglePaid = { bill ->
                            if (bill.isPaidThisMonth) {
                                onToggleBillPaid(bill)
                            } else {
                                confirmPayBill = bill
                            }
                        }
                    )
                }
            }
        }
    }

    confirmPayBill?.let { bill ->
        AlertDialog(
            onDismissRequest = { confirmPayBill = null },
            title = {
                Text(if (isId) "Konfirmasi Pembayaran" else "Confirm Bill Payment", color = ObsidianInk)
            },
            text = {
                Text(
                    if (isId) {
                        "Tandai ${bill.name} (${currencySymbol(bill.currency)} ${formatNumber(bill.amount, hide)}) sudah dibayar bulan ini?"
                    } else {
                        "Mark ${bill.name} (${currencySymbol(bill.currency)} ${formatNumber(bill.amount, hide)}) as paid this month?"
                    },
                    color = MutedInk
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onToggleBillPaid(bill)
                        confirmPayBill = null
                    }
                ) {
                    Text(if (isId) "Ya, Lunas" else "Mark Paid", color = PositiveGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmPayBill = null }) {
                    Text(s.cancel, color = MutedInk)
                }
            }
        )
    }
}

@Composable
private fun BillsCalendarGridCard(
    month: CalendarMonthOption,
    bills: List<BillEntity>,
    onBillClick: (BillEntity) -> Unit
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

    val byDay = remember(bills) { bills.groupBy { it.dueDay.coerceIn(1, 31) } }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TallyCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(month.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
            Spacer(Modifier.height(10.dp))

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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { day ->
                        if (day == 0) {
                            Spacer(Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val dayBills = byDay[day].orEmpty()
                            val hasBills = dayBills.isNotEmpty()
                            val first = dayBills.firstOrNull()
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (hasBills) Color(first!!.colorHex).copy(alpha = 0.14f) else SubtleSurface.copy(alpha = 0.5f))
                                    .then(
                                        if (hasBills) Modifier.clickable { onBillClick(first!!) } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (hasBills) FontWeight.Bold else FontWeight.Normal,
                                        color = ObsidianInk
                                    )
                                    if (hasBills) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (first!!.isPaidThisMonth) PositiveGreen else Color(first.colorHex))
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun OverlappingBillsDeck(
    bills: List<BillEntity>,
    hide: Boolean,
    onBillClick: (BillEntity) -> Unit,
    onTogglePaid: (BillEntity) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val stepOffset = 78.dp
    val cardHeight = 148.dp
    val totalHeight = cardHeight + stepOffset * (bills.size - 1).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeight)
            .animateContentSize()
    ) {
        bills.forEachIndexed { idx, bill ->
            val baseColor = Color(bill.colorHex)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = baseColor,
                onClick = { onBillClick(bill) },
                modifier = Modifier
                    .testTag("bill_card_${bill.id}")
                    .offset(y = stepOffset * idx)
                    .zIndex(idx.toFloat())
                    .fillMaxWidth()
                    .height(cardHeight)
                    .border(0.8.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(baseColor, baseColor.copy(alpha = 0.8f))))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatOrdinal(bill.dueDay)} · ${bill.cardName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${currencySymbol(bill.currency)} ${formatCompact(bill.amount, hide)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (bill.isPaidThisMonth) PositiveGreen else Color.White.copy(alpha = 0.24f),
                                onClick = { onTogglePaid(bill) },
                                modifier = Modifier
                                    .testTag("bill_pay_toggle_${bill.id}")
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    SolarIcon(
                                        iconRes = if (bill.isPaidThisMonth) SolarIcons.Check else SolarIcons.Add,
                                        contentDescription = if (bill.isPaidThisMonth) (if (isId) "Lunas" else "Paid") else (if (isId) "Bayar" else "Pay"),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (bill.isPaidThisMonth) {
                                if (isId) "Lunas bulan ini" else "Paid this month"
                            } else if (bill.isOverdue) {
                                if (isId) "Terlambat" else "Overdue"
                            } else {
                                if (isId) "Menunggu pembayaran" else "Upcoming"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (bill.isOverdue && !bill.isPaidThisMonth) NegativePillBg else Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = bill.frequency,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }
    }
}
