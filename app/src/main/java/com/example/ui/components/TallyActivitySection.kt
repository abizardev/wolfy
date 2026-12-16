package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TallyCarbon
import com.example.ui.theme.TallyCarbonElevated
import com.example.ui.theme.TallyCardBorder
import com.example.ui.theme.TallyDotMuted
import com.example.ui.theme.TallyOrange
import java.util.Calendar

private val WeekDayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun TallySpendingActivitySection(
    transactions: List<TransactionEntity>,
    activeCurrency: String,
    monthlyBudget: Long,
    hideBalances: Boolean,
    onOpenCategoryBreakdown: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf("EXPENSE") } // "EXPENSE" or "INCOME"

    val filteredTxs = remember(transactions, activeCurrency, selectedType) {
        transactions.filter {
            it.type == selectedType &&
                it.currency == activeCurrency &&
                !it.excludeFromMonthlyReports
        }
    }

    // Aggregate amounts into Monday (0) .. Sunday (6) buckets
    val dailyTotals = remember(filteredTxs) {
        val buckets = LongArray(7)
        val cal = Calendar.getInstance()
        filteredTxs.forEach { tx ->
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
            buckets[idx] += tx.amount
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

    // Top categories for the dark card
    val topCategories = remember(filteredTxs) {
        filteredTxs
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Two-tone Editorial Header ("Spending / this week")
        Column {
            Text(
                text = if (selectedType == "EXPENSE") "Spending" else "Income",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ObsidianInk
            )
            Text(
                text = "this week",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MutedInk
            )
        }

        // Segmented Pill Switcher (Expense | Income)
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = SubtleSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("EXPENSE" to "Expense", "INCOME" to "Income").forEach { (key, label) ->
                    val active = selectedType == key
                    Box(
                        modifier = Modifier
                            .testTag("tally_activity_tab_${key.lowercase()}")
                            .weight(1f)
                            .height(44.dp)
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

        // Total Spent / Earned + Delta Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = if (selectedType == "EXPENSE") "Total spent" else "Total received",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedInk
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatCompact(totalAmount, hideBalances),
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
                    Icon(
                        imageVector = if (selectedType == "EXPENSE") {
                            Icons.AutoMirrored.Rounded.CallReceived
                        } else {
                            Icons.AutoMirrored.Rounded.CallMade
                        },
                        contentDescription = null,
                        tint = TallyOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (totalAmount == 0L) "No activity yet"
                        else if (selectedType == "EXPENSE") "12% vs last week"
                        else "+8% vs last week",
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Dot-Matrix Weekly Bar Chart Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, TallyCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
                // Floating Carbon Pill Tooltip for Selected Day
                val selectedAmount = dailyTotals.getOrElse(selectedDayIdx) { 0L }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                ) {
                    val align = when (selectedDayIdx) {
                        0 -> Alignment.CenterStart
                        1 -> Alignment.CenterStart
                        5, 6 -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }
                    val startPad = if (selectedDayIdx == 1) 28.dp else 0.dp
                    val endPad = if (selectedDayIdx == 5) 28.dp else 0.dp
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = TallyCarbon,
                        modifier = Modifier
                            .align(align)
                            .padding(start = startPad, end = endPad)
                    ) {
                        Text(
                            text = "${WeekDayLabels[selectedDayIdx]} · ${formatCompact(selectedAmount, hideBalances)}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 7 Interactive Dot-Matrix Columns (3 dots wide x 12 dots tall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeekDayLabels.forEachIndexed { idx, label ->
                        val dayVal = dailyTotals[idx]
                        val isSelected = idx == selectedDayIdx
                        val filledRows = if (dayVal <= 0L) {
                            0
                        } else {
                            ((dayVal.toFloat() / maxDayAmount.toFloat()) * 11f).toInt().coerceIn(2, 11)
                        }

                        Column(
                            modifier = Modifier
                                .testTag("tally_day_bar_$idx")
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedDayIdx = idx }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(114.dp)
                            ) {
                                val cols = 3
                                val rows = 12
                                val cellW = size.width / cols
                                val cellH = size.height / rows
                                val activeDotRadius = (minOf(cellW, cellH) * 0.34f).coerceAtMost(4.6f)
                                val mutedDotRadius = (minOf(cellW, cellH) * 0.19f).coerceAtMost(2.5f)
                                val activeColor = if (isSelected) TallyOrange else TallyCarbon

                                for (r in 0 until rows) {
                                    // Fill from bottom (row = rows - 1) upwards
                                    val rowFromBottom = (rows - 1) - r
                                    val isFilled = rowFromBottom < filledRows
                                    val cy = r * cellH + cellH / 2f
                                    for (c in 0 until cols) {
                                        val cx = c * cellW + cellW / 2f
                                        drawCircle(
                                            color = if (isFilled) activeColor else TallyDotMuted,
                                            radius = if (isFilled) activeDotRadius else mutedDotRadius,
                                            center = Offset(cx, cy)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) ObsidianInk else MutedInk
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Week 50", style = MaterialTheme.typography.labelMedium, color = SubtleInk)
                    Text(
                        text = "Avg ${formatCompact(avgPerDay, hideBalances)} / day",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedInk
                    )
                }
            }
        }

        // Carbon-Black "Top categories" Progress Card (matches bottom of Screen 3)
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
                        text = "Top categories",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "See all categories",
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                if (topCategories.isEmpty()) {
                    Text(
                        text = "Add ${if (selectedType == "EXPENSE") "expenses" else "income"} to see category pacing here.",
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
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(5.dp)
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

                    // Bottom dark category pills row (Foods, Travel, Bills, +N)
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
