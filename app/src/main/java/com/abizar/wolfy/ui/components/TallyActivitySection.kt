package com.abizar.wolfy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abizar.wolfy.data.local.MoneyEngine
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.ui.theme.CardSurface
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PositiveGreen
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCarbon
import com.abizar.wolfy.ui.theme.TallyCarbonElevated
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import java.util.Calendar

@Composable
fun TallySpendingActivitySection(
    transactions: List<TransactionEntity>,
    activeCurrency: String,
    monthlyBudget: Long,
    hideBalances: Boolean,
    onOpenCategoryBreakdown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val weekDayLabels = remember(isId) {
        if (isId) listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    var selectedType by remember { mutableStateOf("EXPENSE") }

    val contributionPairs = remember(transactions, activeCurrency, selectedType) {
        transactions
            .filter { it.currency == activeCurrency }
            .mapNotNull { tx ->
                val value = if (selectedType == "EXPENSE") {
                    MoneyEngine.expenseContribution(tx)
                } else {
                    MoneyEngine.incomeContribution(tx)
                }
                if (value > 0L) tx to value else null
            }
    }

    val dailyTotals = remember(contributionPairs) {
        val buckets = LongArray(7)
        val cal = Calendar.getInstance()
        contributionPairs.forEach { (tx, value) ->
            cal.timeInMillis = tx.timestampMillis
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val idx = when (dow) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                else -> 6
            }
            buckets[idx] += value
        }
        buckets.toList()
    }

    val peakDayIdx = remember(dailyTotals) {
        val maxVal = dailyTotals.maxOrNull() ?: 0L
        if (maxVal > 0L) dailyTotals.indexOf(maxVal) else 2
    }
    var selectedDayIdx by remember(selectedType, peakDayIdx) { mutableIntStateOf(peakDayIdx) }

    val totalAmount = remember(dailyTotals) { dailyTotals.sum() }
    val avgPerDay = remember(totalAmount) { totalAmount / 7L }
    val maxDayAmount = remember(dailyTotals) { dailyTotals.maxOrNull()?.coerceAtLeast(1L) ?: 1L }

    val topCategories = remember(contributionPairs) {
        contributionPairs
            .groupBy { it.first.category }
            .mapValues { (_, list) -> list.sumOf { it.second } }
            .toList()
            .sortedByDescending { it.second }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = when {
                    selectedType == "EXPENSE" && isId -> "Pengeluaran"
                    selectedType == "EXPENSE" -> "Spending"
                    isId -> "Pemasukan"
                    else -> "Income"
                },
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ObsidianInk
            )
            Text(
                text = if (isId) "periode ini" else "this period",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MutedInk
            )
        }

        Surface(
            shape = RoundedCornerShape(100.dp),
            color = SubtleSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                val tabs = if (isId) {
                    listOf("EXPENSE" to "Pengeluaran", "INCOME" to "Pemasukan")
                } else {
                    listOf("EXPENSE" to "Expense", "INCOME" to "Income")
                }
                tabs.forEach { (key, label) ->
                    val active = selectedType == key
                    Box(
                        modifier = Modifier
                            .testTag("tally_activity_tab_${key.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (active) TallyCarbon else Color.Transparent)
                            .clickable { selectedType = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Color.White else MutedInk
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = if (selectedType == "EXPENSE") {
                        if (isId) "Total keluar" else "Total spent"
                    } else {
                        if (isId) "Total masuk" else "Total received"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedInk
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${currencySymbol(activeCurrency)}${formatCompact(totalAmount, hideBalances)}",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ObsidianInk
                )
            }

            Surface(
                shape = RoundedCornerShape(100.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, TallyCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SolarIcon(
                        iconRes = if (selectedType == "EXPENSE") SolarIcons.ArrowLeftDown else SolarIcons.ArrowRightUp,
                        contentDescription = null,
                        tint = if (selectedType == "EXPENSE") TallyOrange else PositiveGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (totalAmount == 0L) {
                            if (isId) "Belum ada aktivitas" else "No activity yet"
                        } else {
                            if (isId) "${contributionPairs.size} transaksi" else "${contributionPairs.size} entries"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, TallyCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
                val selectedAmount = dailyTotals.getOrElse(selectedDayIdx) { 0L }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = TallyCarbon
                    ) {
                        Text(
                            text = "${weekDayLabels[selectedDayIdx]} · ${formatCompact(selectedAmount, hideBalances)}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = if (isId) {
                            "Rata-rata ${formatCompact(avgPerDay, hideBalances)} / hari"
                        } else {
                            "Avg ${formatCompact(avgPerDay, hideBalances)} / day"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedInk,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(16.dp))

                val accentColor = if (selectedType == "EXPENSE") TallyOrange else PositiveGreen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    weekDayLabels.forEachIndexed { idx, label ->
                        val dayVal = dailyTotals[idx]
                        val isSelected = idx == selectedDayIdx
                        val totalSegments = 10
                        val filledSegments = if (dayVal <= 0L) {
                            1
                        } else {
                            ((dayVal.toFloat() / maxDayAmount.toFloat()) * totalSegments).toInt().coerceIn(2, totalSegments)
                        }

                        Column(
                            modifier = Modifier
                                .testTag("tally_day_bar_$idx")
                                .minimumInteractiveComponentSize()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedDayIdx = idx }
                                .padding(vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)
                            ) {
                                for (seg in (totalSegments - 1) downTo 0) {
                                    val isFilled = dayVal > 0L && seg < filledSegments
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when {
                                                    isFilled && isSelected -> accentColor
                                                    isFilled -> TallyCarbon
                                                    else -> SubtleSurface.copy(alpha = 0.72f)
                                                }
                                            )
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) accentColor else MutedInk
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = TallyCarbon,
            onClick = onOpenCategoryBreakdown,
            modifier = Modifier
                .testTag("tally_top_categories_card")
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.topCategories,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                    SolarIcon(
                        iconRes = SolarIcons.ChevronRight,
                        contentDescription = s.seeAll,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                if (topCategories.isEmpty()) {
                    Text(
                        text = if (isId) {
                            "Catat transaksi untuk melihat rincian kategori."
                        } else {
                            "Add entries to see category pacing here."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                } else {
                    val denominator = if (selectedType == "EXPENSE" && monthlyBudget > 0L) {
                        monthlyBudget
                    } else {
                        totalAmount.coerceAtLeast(1L)
                    }

                    topCategories.take(3).forEachIndexed { idx, (catName, amount) ->
                        val catCap = (denominator * (if (idx == 0) 0.45f else 0.25f)).toLong().coerceAtLeast(amount)
                        val progress = (amount.toFloat() / catCap.toFloat()).coerceIn(0.08f, 1f)
                        val barColor = if (idx == 0) TallyOrange else Color(0xFFB5B5BA)

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = catName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatCompact(amount, hideBalances),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = " / ${formatCompact(catCap, hideBalances)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.45f)
                                    )
                                }
                            }
                            Spacer(Modifier.height(7.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(barColor)
                                )
                            }
                        }
                        if (idx < minOf(2, topCategories.lastIndex)) {
                            Spacer(Modifier.height(14.dp))
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val visiblePills = topCategories.take(3)
                        visiblePills.forEachIndexed { idx, (catName, _) ->
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyCarbonElevated,
                                border = BorderStroke(
                                    width = 0.8.dp,
                                    color = if (idx == 0) TallyOrange.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.1f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (idx == 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(TallyOrange)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = catName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        val extraCount = (topCategories.size - 3).coerceAtLeast(0)
                        if (extraCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyCarbonElevated,
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.1f))
                            ) {
                                Text(
                                    text = "+$extraCount",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
