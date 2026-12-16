package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.AssetEntity
import com.example.data.local.BillEntity
import com.example.data.local.CardEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.GoalEntity
import com.example.data.local.ParsedQuickLog
import com.example.data.local.QuickLogParser
import com.example.data.local.TransactionEntity
import com.example.ui.components.AllCardArtPresets
import com.example.ui.components.BillBrandAvatar
import com.example.ui.components.BillBrandPickerGallery
import com.example.ui.components.CardArtCategory
import com.example.ui.components.CardColorSwatch
import com.example.ui.components.WorthfulCardFace
import com.example.ui.components.colorForCategory
import com.example.ui.components.findBillBrand
import com.example.ui.components.findCardArtPreset
import com.example.ui.components.currencyDisplayName
import com.example.ui.components.currencySymbol
import com.example.ui.components.formatNumber
import com.example.ui.components.iconForKey
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.DashedBorderGray
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositivePillBg
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface

// ============================================================
// 1. Add / Edit Transaction Sheet (Screenshots 017, 018, 019)
// ============================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddTransactionSheetContent(
    cards: List<CardEntity>,
    categories: List<CategoryEntity>,
    currency: String,
    preselectedCardId: Long?,
    editing: TransactionEntity?,
    onSave: (TransactionEntity) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onAddCategory: (String, String, Long) -> Unit,
    onClose: () -> Unit
) {
    var txType by remember { mutableStateOf(editing?.type ?: "EXPENSE") }
    var typeMenuOpen by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf(editing?.amount?.toString() ?: "") }
    var description by remember { mutableStateOf(editing?.description ?: "") }
    val initialCard = cards.find { it.id == (editing?.cardId ?: preselectedCardId) }
    var selectedCard by remember { mutableStateOf(initialCard) }
    var cardMenuOpen by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(editing?.category ?: if (txType == "INCOME") "Salary" else "Foods") }
    var showAllCategories by remember { mutableStateOf(false) }
    var showNewCatDialog by remember { mutableStateOf(false) }
    var repeatInterval by remember { mutableStateOf(editing?.repeatInterval ?: "None") }
    var repeatMenuOpen by remember { mutableStateOf(false) }
    var isPending by remember { mutableStateOf(editing?.isPending ?: false) }
    var adminFeeText by remember { mutableStateOf(if ((editing?.adminFee ?: 0L) > 0) editing!!.adminFee.toString() else "") }
    var showAdminFee by remember { mutableStateOf((editing?.adminFee ?: 0L) > 0) }
    var isReimbursable by remember { mutableStateOf(editing?.isReimbursable ?: false) }
    var excludeFromReports by remember { mutableStateOf(editing?.excludeFromMonthlyReports ?: false) }
    var tags by remember { mutableStateOf(editing?.tags ?: "") }
    var showTags by remember { mutableStateOf(!editing?.tags.isNullOrBlank()) }

    val filteredCats = remember(categories, txType) {
        categories.filter { it.type == txType }
    }
    val visibleCats = if (showAllCategories) filteredCats else filteredCats.take(5)
    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header: X, Expense/Income Dropdown, Checkmark
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)

            Box {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White,
                    onClick = { typeMenuOpen = true },
                    modifier = Modifier.testTag("tx_type_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (txType == "EXPENSE") Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = ObsidianInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (txType == "EXPENSE") "Expense" else "Income",
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianInk
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("↕", color = MutedInk, fontSize = 12.sp)
                    }
                }
                DropdownMenu(expanded = typeMenuOpen, onDismissRequest = { typeMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Expense") },
                        leadingIcon = { Icon(Icons.Rounded.ArrowUpward, null, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            txType = "EXPENSE"
                            selectedCategory = "Foods"
                            typeMenuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Income") },
                        leadingIcon = { Icon(Icons.Rounded.ArrowDownward, null, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            txType = "INCOME"
                            selectedCategory = "Salary"
                            typeMenuOpen = false
                        }
                    )
                }
            }

            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Save transaction",
                bg = if (parsedAmount > 0L) PrimaryButtonDark else Color(0xFF7D7D82),
                tint = Color.White,
                tag = "tx_save_button",
                onClick = {
                    if (parsedAmount > 0L) {
                        onSave(
                            TransactionEntity(
                                id = editing?.id ?: 0L,
                                type = txType,
                                amount = parsedAmount,
                                currency = currency,
                                description = description.ifBlank { selectedCategory },
                                cardId = selectedCard?.id,
                                cardName = selectedCard?.bankName ?: "Cash / other",
                                category = selectedCategory,
                                timestampMillis = editing?.timestampMillis ?: System.currentTimeMillis(),
                                repeatInterval = repeatInterval,
                                isPending = isPending,
                                adminFee = adminFeeText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                                isReimbursable = isReimbursable,
                                tags = tags,
                                excludeFromMonthlyReports = excludeFromReports,
                                isDemo = editing?.isDemo ?: false
                            )
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(18.dp))

        // Giant Centered Amount Input
        BasicTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.displayLarge.copy(
                fontSize = 44.sp,
                color = if (amountText.isEmpty()) MutedInk else ObsidianInk,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .testTag("tx_amount_input")
                .fillMaxWidth(),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (amountText.isEmpty()) {
                        Text("0", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = MutedInk)
                    } else {
                        Text(
                            text = formatNumber(parsedAmount),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianInk
                        )
                    }
                    // Keep editable field invisible overlay for clean cursor
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp)) {
                        if (amountText.isEmpty()) inner()
                    }
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        // Optional Description Input
        BasicTextField(
            value = description,
            onValueChange = { description = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk, textAlign = TextAlign.Center),
            modifier = Modifier
                .testTag("tx_description_input")
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (description.isEmpty()) Text("Description (optional)", color = MutedInk, style = MaterialTheme.typography.bodyLarge)
                    inner()
                }
            }
        )

        Spacer(Modifier.height(14.dp))

        // Account / Card Picker Pill
        Box {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                onClick = { cardMenuOpen = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(selectedCard?.bankName ?: "Cash / other", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                }
            }
            DropdownMenu(expanded = cardMenuOpen, onDismissRequest = { cardMenuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Cash / other") },
                    onClick = {
                        selectedCard = null
                        cardMenuOpen = false
                    }
                )
                cards.forEach { card ->
                    DropdownMenuItem(
                        text = { Text("${card.bankName} (${card.cardType.lowercase()})") },
                        onClick = {
                            selectedCard = card
                            cardMenuOpen = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Date pill
        Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.DateRange, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Today · Now", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
            }
        }

        Spacer(Modifier.height(18.dp))

        // Category Chips FlowRow (matches screenshots 017 & 019)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleCats.forEach { cat ->
                val isSelected = selectedCategory == cat.name
                val catColor = Color(cat.colorHex)
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (isSelected) catColor.copy(alpha = 0.16f) else Color.White,
                    border = if (isSelected) BorderStroke(1.5.dp, catColor) else null,
                    onClick = { selectedCategory = cat.name }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(iconForKey(cat.iconKey), contentDescription = null, tint = catColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(cat.name, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    }
                }
            }

            if (!showAllCategories && filteredCats.size > 5) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = CanvasBackground,
                    border = BorderStroke(1.dp, DashedBorderGray),
                    onClick = { showAllCategories = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("All", style = MaterialTheme.typography.titleSmall, color = MutedInk)
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = CanvasBackground,
                    border = BorderStroke(1.dp, DashedBorderGray),
                    onClick = { showNewCatDialog = true }
                ) {
                    Text(
                        text = "+ Add new category",
                        style = MaterialTheme.typography.titleSmall,
                        color = MutedInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Repeat Picker
        Box {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                onClick = { repeatMenuOpen = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Autorenew, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (repeatInterval == "None") "Repeat" else repeatInterval, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                }
            }
            DropdownMenu(expanded = repeatMenuOpen, onDismissRequest = { repeatMenuOpen = false }) {
                listOf("None", "Daily", "Weekly", "Monthly", "Yearly").forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt) },
                        onClick = {
                            repeatInterval = opt
                            repeatMenuOpen = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Dashed Option Pills (+ Pending, + Admin fee, + Reimbursed, + Tags, + Exclude from monthly reports)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToggleDashedPill("+ Pending", isPending) { isPending = !isPending }
            ToggleDashedPill("+ Admin fee", showAdminFee) { showAdminFee = !showAdminFee }
            ToggleDashedPill("+ Reimbursed", isReimbursable) { isReimbursable = !isReimbursable }
            ToggleDashedPill("+ Tags", showTags) { showTags = !showTags }
            ToggleDashedPill("+ Exclude from monthly reports", excludeFromReports) { excludeFromReports = !excludeFromReports }
        }

        if (showAdminFee) {
            Spacer(Modifier.height(10.dp))
            SoftInputField(
                value = adminFeeText,
                onValueChange = { adminFeeText = it.filter { c -> c.isDigit() } },
                placeholder = "Admin fee amount",
                keyboardType = KeyboardType.Number
            )
        }
        if (showTags) {
            Spacer(Modifier.height(10.dp))
            SoftInputField(
                value = tags,
                onValueChange = { tags = it },
                placeholder = "Tags (e.g. work, vacation)"
            )
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = { onDelete(editing.id) }) {
                Icon(Icons.Rounded.Delete, contentDescription = null, tint = NegativeRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete transaction", color = NegativeRed)
            }
        }

        Spacer(Modifier.height(20.dp))
    }

    if (showNewCatDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCatDialog = false },
            title = { Text("New $txType category") },
            text = {
                SoftInputField(value = newCatName, onValueChange = { newCatName = it }, placeholder = "Category name")
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCatName.isNotBlank()) {
                        onAddCategory(newCatName.trim(), txType, 0xFF5D4EA6)
                        selectedCategory = newCatName.trim()
                        showNewCatDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showNewCatDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ============================================================
// 2. Quick Log by Chat Sheet (Screenshot 020)
// ============================================================

@Composable
fun QuickLogChatSheetContent(
    currency: String,
    cards: List<CardEntity>,
    onConfirmSave: (TransactionEntity) -> Unit,
    onClose: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var parsedPreview by remember { mutableStateOf<ParsedQuickLog?>(null) }
    var parseError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(520.dp)
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text(
                text = "Quick Log",
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Write what you spent, like \"lunch 45k yesterday\". You check it before it's saved.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedInk
        )

        Spacer(Modifier.height(14.dp))

        // Quick example chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            listOf("lunch 45k yesterday", "coffee 35k", "grab 28k transport", "salary +15m").forEach { ex ->
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White,
                    onClick = {
                        inputText = ex
                        parsedPreview = QuickLogParser.parse(ex)
                        parseError = null
                    }
                ) {
                    Text(
                        ex,
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Live Parsed Confirmation Card
        parsedPreview?.let { p ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PositiveGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${p.type.lowercase().replaceFirstChar { it.uppercase() }} · ${p.category}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PositiveGreen
                            )
                        }
                        Text(p.dateLabel, style = MaterialTheme.typography.bodySmall, color = MutedInk)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(p.description, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
                    Text(
                        text = "${currencySymbol(currency)} ${formatNumber(p.amount)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (p.type == "INCOME") PositiveGreen else ObsidianInk
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryPillButton("Save transaction", "quick_log_confirm_save") {
                        val defaultCard = cards.firstOrNull()
                        onConfirmSave(
                            TransactionEntity(
                                type = p.type,
                                amount = p.amount,
                                currency = currency,
                                description = p.description,
                                cardId = defaultCard?.id,
                                cardName = defaultCard?.bankName ?: "Cash / other",
                                category = p.category,
                                timestampMillis = p.timestampMillis
                            )
                        )
                    }
                }
            }
        }

        if (parseError != null) {
            Text(parseError!!, style = MaterialTheme.typography.bodySmall, color = NegativeRed)
        }

        Spacer(Modifier.weight(1f))

        // Bottom Chat Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                modifier = Modifier.weight(1f)
            ) {
                BasicTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        parseError = null
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                    modifier = Modifier
                        .testTag("quick_log_input")
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    decorationBox = { inner ->
                        if (inputText.isEmpty()) Text("Write a transaction", color = SubtleInk)
                        inner()
                    }
                )
            }
            Spacer(Modifier.width(10.dp))
            SheetCircleIcon(
                icon = Icons.Rounded.ArrowUpward,
                contentDescription = "Parse transaction",
                bg = if (inputText.isNotBlank()) PrimaryButtonDark else Color(0xFFB5B5BC),
                tint = Color.White,
                tag = "quick_log_parse_button",
                onClick = {
                    val result = QuickLogParser.parse(inputText)
                    if (result != null) {
                        parsedPreview = result
                        parseError = null
                    } else {
                        parseError = "Include an amount, e.g. \"coffee 35k\" or \"dinner 120000\""
                    }
                }
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "Read on this phone. The text isn't sent anywhere.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedInk
        )
        Spacer(Modifier.height(8.dp))
    }
}

// ============================================================
// 3. Scan Receipt Sheet (Screenshot 021 — Play-Policy Compliant Photo Picker)
// ============================================================

@Composable
fun ScanReceiptSheetContent(
    currency: String,
    cards: List<CardEntity>,
    onSaveReceipt: (TransactionEntity) -> Unit,
    onClose: () -> Unit
) {
    var receiptUri by remember { mutableStateOf<Uri?>(null) }
    var merchant by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Foods") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            receiptUri = uri
            if (merchant.isBlank()) merchant = "Receipt Purchase"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Scan Receipt", style = MaterialTheme.typography.titleLarge, color = ObsidianInk, modifier = Modifier.align(Alignment.Center))
        }

        Spacer(Modifier.height(18.dp))

        // Viewfinder / Receipt Photo Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF141416))
                .clickable {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (receiptUri != null) {
                AsyncImage(
                    model = receiptUri,
                    contentDescription = "Receipt image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Tap to pick a receipt photo", color = Color.White, style = MaterialTheme.typography.titleSmall)
                    Text("Zero-permission Android Photo Picker", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        SoftInputField(value = merchant, onValueChange = { merchant = it }, placeholder = "Merchant name (e.g. GrandLucky)")
        Spacer(Modifier.height(10.dp))
        SoftInputField(
            value = totalText,
            onValueChange = { totalText = it.filter { ch -> ch.isDigit() } },
            placeholder = "Receipt total (${currencySymbol(currency)})",
            keyboardType = KeyboardType.Number
        )
        Spacer(Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            listOf("Foods", "Household", "Transport", "Fashion", "Health").forEach { cat ->
                val active = category == cat
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (active) ObsidianInk else Color.White,
                    onClick = { category = cat }
                ) {
                    Text(
                        cat,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color.White else ObsidianInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        val parsed = totalText.filter { it.isDigit() }.toLongOrNull() ?: 0L
        PrimaryPillButton(
            text = "Log Receipt Transaction",
            tag = "scan_receipt_save",
            enabled = parsed > 0L
        ) {
            val card = cards.firstOrNull()
            onSaveReceipt(
                TransactionEntity(
                    type = "EXPENSE",
                    amount = parsed,
                    currency = currency,
                    description = merchant.ifBlank { "Scanned Receipt" },
                    cardId = card?.id,
                    cardName = card?.bankName ?: "Cash / other",
                    category = category
                )
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ============================================================
// 4. Add Card Sheet + Choose Card Art Gallery (Screenshots 022, 023)
// ============================================================

@Composable
fun AddCardSheetContent(
    defaultCurrency: String,
    editing: CardEntity?,
    onSave: (CardEntity) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onClose: () -> Unit
) {
    var showArtGallery by remember { mutableStateOf(false) }
    var bankName by remember { mutableStateOf(editing?.bankName ?: "") }
    var productName by remember { mutableStateOf(editing?.productName ?: "") }
    var cardType by remember { mutableStateOf(editing?.cardType ?: "CREDIT") }
    var currency by remember { mutableStateOf(editing?.currency ?: defaultCurrency) }
    var currencyMenuOpen by remember { mutableStateOf(false) }
    var limitText by remember { mutableStateOf(editing?.balanceOrLimit?.takeIf { it > 0 }?.toString() ?: "") }
    var designPreset by remember { mutableStateOf(editing?.designPreset ?: "ID_BCA_PLATINUM") }
    var colorMenuOpen by remember { mutableStateOf(false) }
    var customPhotoUri by remember { mutableStateOf(editing?.customPhotoUri) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) customPhotoUri = uri.toString()
    }

    if (showArtGallery) {
        ChooseCardArtGallery(
            selectedPreset = designPreset,
            onSelect = { preset ->
                designPreset = preset.id
                if (preset.brand != "Minimal") {
                    bankName = preset.brand
                    productName = preset.title
                } else if (productName.isBlank()) {
                    productName = preset.title
                }
                if (preset.type != "CASH") {
                    cardType = preset.type
                }
                customPhotoUri = null
                showArtGallery = false
            },
            onClose = { showArtGallery = false }
        )
        return
    }

    val previewCard = CardEntity(
        id = editing?.id ?: 0L,
        bankName = bankName.ifBlank { "BCA" },
        productName = productName.ifBlank { "Everyday card" },
        cardType = cardType,
        currency = currency,
        balanceOrLimit = limitText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
        designPreset = designPreset,
        customPhotoUri = customPhotoUri
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text(if (editing != null) "Edit Card" else "Add Card", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Save card",
                bg = if (bankName.isNotBlank()) PrimaryButtonDark else Color(0xFF7D7D82),
                tint = Color.White,
                tag = "add_card_save",
                onClick = {
                    val resolvedName = bankName.ifBlank { "My Card" }
                    onSave(
                        previewCard.copy(
                            bankName = resolvedName,
                            productName = productName,
                            usedAmount = editing?.usedAmount ?: 0L,
                            installmentsAmount = editing?.installmentsAmount ?: 0L,
                            dueDay = editing?.dueDay ?: 22,
                            isPaidThisMonth = editing?.isPaidThisMonth ?: true,
                            sortOrder = editing?.sortOrder ?: 0,
                            isDemo = editing?.isDemo ?: false
                        )
                    )
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        WorthfulCardFace(
            card = previewCard,
            height = 196.dp,
            showBalanceBadge = false,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(Modifier.height(14.dp))

        // Style row: Color pill | Designs | Photo (matches screenshot 022)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White,
                    onClick = { colorMenuOpen = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(ObsidianInk)
                        )
                        Spacer(Modifier.width(8.dp))
                        val presetDisplayName = findCardArtPreset(designPreset)?.brand
                            ?: designPreset.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
                        Text(
                            text = presetDisplayName.take(12),
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianInk
                        )
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                DropdownMenu(expanded = colorMenuOpen, onDismissRequest = { colorMenuOpen = false }) {
                    listOf(
                        "ID_BCA_PLATINUM" to "BCA Platinum",
                        "ID_MANDIRI_PLATINUM" to "Mandiri Platinum",
                        "ID_BRI_BRITAMA" to "BRI BritAma",
                        "ID_BNI_PLATINUM" to "BNI Platinum",
                        "ID_JAGO_DEBIT" to "Jago Debit",
                        "ID_BLU_DEBIT" to "bluDebit Card",
                        "ID_GOPAY" to "GoPay E-Wallet",
                        "ID_SPAYLATER" to "SPayLater",
                        "GRAPHITE" to "Graphite Matte",
                        "MIDNIGHT" to "Midnight Navy"
                    ).forEach { (presetId, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                designPreset = presetId
                                findCardArtPreset(presetId)?.let { preset ->
                                    if (preset.brand != "Minimal") {
                                        bankName = preset.brand
                                        productName = preset.title
                                    }
                                    if (preset.type != "CASH") cardType = preset.type
                                }
                                customPhotoUri = null
                                colorMenuOpen = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                onClick = { showArtGallery = true },
                modifier = Modifier.testTag("card_designs_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Style, contentDescription = null, tint = Color(0xFF1A73E8), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Designs", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                }
            }

            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Photo", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Bank & Product Name Grouped White Card
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InlineRowInput("Bank", bankName, { bankName = it }, "BCA", "add_card_bank_input")
                HorizontalDivider(color = HairlineDivider)
                InlineRowInput("Product name", productName, { productName = it }, "Everyday card", "add_card_product_input")
            }
        }

        Spacer(Modifier.height(14.dp))

        // Segmented Card Type Selector (Credit, Debit, E-Wallet, PayLater, Loan)
        Surface(shape = RoundedCornerShape(100.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(
                    "CREDIT" to "Credit",
                    "DEBIT" to "Debit",
                    "EWALLET" to "E-Wallet",
                    "PAYLATER" to "PayLater",
                    "LOAN" to "Loan"
                ).forEach { (key, label) ->
                    val selected = cardType == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selected) ObsidianInk else Color.Transparent)
                            .clickable { cardType = key }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else MutedInk)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Currency & Credit Limit / Balance Card
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { currencyMenuOpen = true }
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Currency", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(SubtleSurface, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(currencySymbol(currency), style = MaterialTheme.typography.labelSmall, color = MutedInk)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("${currencyDisplayName(currency)} ", style = MaterialTheme.typography.bodyMedium, color = ObsidianInk)
                            Text("$currency ↕", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                    }
                    DropdownMenu(expanded = currencyMenuOpen, onDismissRequest = { currencyMenuOpen = false }) {
                        listOf("IDR", "USD", "SGD", "EUR", "JPY", "GBP").forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${currencySymbol(c)} ${currencyDisplayName(c)} ($c)") },
                                onClick = {
                                    currency = c
                                    currencyMenuOpen = false
                                }
                            )
                        }
                    }
                }
                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(
                    label = if (cardType == "CREDIT" || cardType == "PAYLATER" || cardType == "LOAN") "Credit limit" else "Balance",
                    value = limitText,
                    onValueChange = { limitText = it.filter { ch -> ch.isDigit() } },
                    placeholder = "0",
                    tag = "add_card_limit_input",
                    keyboardType = KeyboardType.Number
                )
            }
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { onDelete(editing.id) }) {
                Icon(Icons.Rounded.Delete, contentDescription = null, tint = NegativeRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Remove card", color = NegativeRed)
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ChooseCardArtGallery(
    selectedPreset: String,
    onSelect: (com.example.ui.components.CardArtPreset) -> Unit,
    onClose: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(CardArtCategory.ALL) }
    var tempSelected by remember { mutableStateOf(selectedPreset) }

    val categories = CardArtCategory.allCategories
    val filtered = remember(search, selectedCategory) {
        AllCardArtPresets.filter { preset ->
            val catMatches = selectedCategory == CardArtCategory.ALL || preset.category == selectedCategory
            val query = search.trim()
            val queryMatches = query.isBlank() ||
                preset.title.contains(query, ignoreCase = true) ||
                preset.brand.contains(query, ignoreCase = true) ||
                preset.category.contains(query, ignoreCase = true) ||
                preset.type.contains(query, ignoreCase = true)
            catMatches && queryMatches
        }
    }
    // Group by category in "All" view, or by Bank/Brand when inside a specific category like Bank Utama
    val grouped = remember(filtered, selectedCategory) {
        if (selectedCategory == CardArtCategory.ALL) {
            filtered.groupBy { it.category }
        } else {
            filtered.groupBy { it.brand }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(660.dp)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Choose Card Art", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Apply design",
                bg = PrimaryButtonDark,
                tint = Color.White,
                tag = "card_art_apply_button",
                onClick = {
                    val chosen = AllCardArtPresets.find { it.id == tempSelected } ?: AllCardArtPresets.first()
                    onSelect(chosen)
                }
            )
        }

        Spacer(Modifier.height(14.dp))

        // Search input
        Surface(shape = RoundedCornerShape(100.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianInk),
                    modifier = Modifier
                        .testTag("card_art_search_input")
                        .fillMaxWidth(),
                    decorationBox = { inner ->
                        if (search.isEmpty()) Text("Search bank, e-wallet, or card art", color = SubtleInk)
                        inner()
                    }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Category Filter Chips (Bank Utama, Bank Digital, E-Wallet, PayLater, Bank Lain, Global & Minimal)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            categories.forEach { cat ->
                val active = selectedCategory == cat
                val count = if (cat == CardArtCategory.ALL) AllCardArtPresets.size
                else AllCardArtPresets.count { it.category == cat }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (active) ObsidianInk else Color.White,
                    onClick = { selectedCategory = cat },
                    modifier = Modifier.testTag("card_art_cat_${cat.lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = if (cat == CardArtCategory.ALL) "All ($count)" else "$cat ($count)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color.White else ObsidianInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            grouped.forEach { (sectionTitle, presets) ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(sectionTitle, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                        Text("${presets.size} cards", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                    }
                    presets.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { preset ->
                                val isSel = tempSelected == preset.id
                                val typeLabel = when (preset.type) {
                                    "CREDIT" -> "Credit"
                                    "DEBIT" -> "Debit"
                                    "EWALLET" -> "E-Wallet"
                                    "PAYLATER" -> "PayLater"
                                    else -> "Cash"
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { tempSelected = preset.id }
                                        .testTag("card_art_item_${preset.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .then(
                                                if (isSel) Modifier.border(2.5.dp, ObsidianInk, RoundedCornerShape(24.dp)).padding(2.dp)
                                                else Modifier
                                            )
                                    ) {
                                        WorthfulCardFace(
                                            card = CardEntity(
                                                bankName = preset.brand,
                                                productName = preset.title,
                                                cardType = preset.type,
                                                designPreset = preset.id
                                            ),
                                            height = 104.dp,
                                            showBalanceBadge = false,
                                            compactHeaderOnly = true
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (selectedCategory == CardArtCategory.ALL && preset.brand != "Minimal") {
                                                "${preset.brand} · ${preset.title}"
                                            } else {
                                                preset.title
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ObsidianInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(SubtleSurface, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(typeLabel, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 5. Add Cash Sheet (Screenshot 024)
// ============================================================

@Composable
fun AddCashSheetContent(
    defaultCurrency: String,
    onSave: (CardEntity) -> Unit,
    onClose: () -> Unit
) {
    val swatches = listOf(
        0xFF336652L, 0xFF2B2C30L, 0xFF17181CL, 0xFF202D45L, 0xFF3A312AL, 0xFF1F2B3DL
    )
    var selectedColorIdx by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("Cash") }
    var currency by remember { mutableStateOf(defaultCurrency) }
    var currencyMenuOpen by remember { mutableStateOf(false) }
    var balanceText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Add Cash", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Save cash wallet",
                bg = PrimaryButtonDark,
                tint = Color.White,
                tag = "add_cash_save",
                onClick = {
                    onSave(
                        CardEntity(
                            bankName = name.ifBlank { "Cash" },
                            productName = "Cash Wallet",
                            cardType = "CASH",
                            currency = currency,
                            balanceOrLimit = balanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                            designPreset = if (selectedColorIdx == 0) "EMERALD_CASH" else "MIDNIGHT",
                            accentHex = swatches[selectedColorIdx]
                        )
                    )
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        WorthfulCardFace(
            card = CardEntity(
                bankName = name.ifBlank { "Cash" },
                cardType = "CASH",
                currency = currency,
                designPreset = if (selectedColorIdx == 0) "EMERALD_CASH" else "MIDNIGHT",
                accentHex = swatches[selectedColorIdx]
            ),
            height = 192.dp,
            showBalanceBadge = false,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            swatches.forEachIndexed { idx, hex ->
                Box(modifier = Modifier.clickable { selectedColorIdx = idx }) {
                    CardColorSwatch(color = Color(hex), selected = selectedColorIdx == idx, size = 34.dp, isCircle = true)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InlineRowInput("Name", name, { name = it }, "Cash")
                HorizontalDivider(color = HairlineDivider)
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { currencyMenuOpen = true }
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Currency", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                        Text("${currencySymbol(currency)} ${currencyDisplayName(currency)} $currency ↕", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                    }
                    DropdownMenu(expanded = currencyMenuOpen, onDismissRequest = { currencyMenuOpen = false }) {
                        listOf("IDR", "USD", "SGD", "EUR", "JPY").forEach { c ->
                            DropdownMenuItem(text = { Text("${currencySymbol(c)} $c") }, onClick = {
                                currency = c
                                currencyMenuOpen = false
                            })
                        }
                    }
                }
                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(
                    label = "Starting balance",
                    value = balanceText,
                    onValueChange = { balanceText = it.filter { c -> c.isDigit() } },
                    placeholder = "0",
                    keyboardType = KeyboardType.Number
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ============================================================
// 6. Add / Edit Bill Sheet (Screenshot 025)
// ============================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddBillSheetContent(
    defaultCurrency: String,
    cards: List<CardEntity>,
    editing: BillEntity?,
    onSave: (BillEntity) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onClose: () -> Unit
) {
    var amountText by remember { mutableStateOf(editing?.amount?.takeIf { it > 0 }?.toString() ?: "") }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var currency by remember { mutableStateOf(editing?.currency ?: defaultCurrency) }
    var frequency by remember { mutableStateOf(editing?.frequency ?: "Monthly") }
    var dueDay by remember { mutableIntStateOf(editing?.dueDay ?: 5) }
    var dayMenuOpen by remember { mutableStateOf(false) }
    var freqMenuOpen by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(editing?.category ?: "Household") }
    var autoDebit by remember { mutableStateOf(editing?.autoDebit ?: false) }
    var selectedCardName by remember { mutableStateOf(editing?.cardName ?: cards.firstOrNull()?.bankName ?: "BCA Prioritas Debit") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }
    var showNotes by remember { mutableStateOf(!editing?.notes.isNullOrBlank()) }
    var selectedBrandKey by remember {
        mutableStateOf(findBillBrand(editing?.iconKey ?: "", editing?.name ?: "")?.key)
    }
    var showBrandPicker by remember { mutableStateOf(false) }

    val parsed = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val activeBrand = remember(selectedBrandKey, name) {
        if (selectedBrandKey != null) findBillBrand(selectedBrandKey!!, "") else findBillBrand("", name)
    }

    if (showBrandPicker) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            BillBrandPickerGallery(
                selectedBrandKey = selectedBrandKey,
                onSelectBrand = { preset ->
                    val previousBrandName = selectedBrandKey?.let { findBillBrand(it, "")?.name }
                    selectedBrandKey = preset?.key
                    if (preset != null) {
                        category = preset.billCategory
                        if (name.isBlank() || name == previousBrandName) {
                            name = preset.name
                        }
                    }
                    showBrandPicker = false
                },
                onBack = { showBrandPicker = false }
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text(if (editing != null) "Edit Bill" else "Add Bill", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Save bill",
                bg = if (parsed > 0L && name.isNotBlank()) PrimaryButtonDark else Color(0xFF7D7D82),
                tint = Color.White,
                tag = "add_bill_save",
                onClick = {
                    if (parsed > 0L) {
                        val resolvedBrand = activeBrand
                        val resolvedIconKey = resolvedBrand?.key ?: when (category) {
                            "Internet" -> "wifi"
                            "Subscriptions" -> "tv"
                            "Health" -> "health"
                            else -> "bolt"
                        }
                        val resolvedColor = resolvedBrand?.colorHex
                            ?: (colorForCategory(category).toArgb().toLong() and 0xFFFFFFFFL)
                        onSave(
                            BillEntity(
                                id = editing?.id ?: 0L,
                                name = name.ifBlank { resolvedBrand?.name ?: "Monthly Bill" },
                                amount = parsed,
                                currency = currency,
                                frequency = frequency,
                                dueDay = dueDay,
                                category = category,
                                cardName = selectedCardName,
                                autoDebit = autoDebit,
                                notes = notes,
                                isPaidThisMonth = editing?.isPaidThisMonth ?: false,
                                isOverdue = editing?.isOverdue ?: false,
                                iconKey = resolvedIconKey,
                                colorHex = resolvedColor,
                                isDemo = editing?.isDemo ?: false
                            )
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(14.dp))

        // Brand Logo Picker Trigger Pill
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = Color.White,
            border = if (activeBrand != null) BorderStroke(1.2.dp, Color(activeBrand.colorHex).copy(alpha = 0.4f)) else BorderStroke(1.dp, Color(0xFFE4E4E8)),
            onClick = { showBrandPicker = true },
            modifier = Modifier.testTag("bill_choose_brand_button")
        ) {
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BillBrandAvatar(
                    iconKey = activeBrand?.key ?: when (category) {
                        "Internet" -> "wifi"
                        "Subscriptions" -> "tv"
                        "Health" -> "health"
                        else -> "bolt"
                    },
                    billName = activeBrand?.name ?: name,
                    fallbackColor = colorForCategory(category),
                    size = 30.dp,
                    cornerRadius = 9.dp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = activeBrand?.name ?: "Choose brand logo",
                    style = MaterialTheme.typography.titleSmall,
                    color = ObsidianInk
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        BasicTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, color = ObsidianInk, textAlign = TextAlign.Center),
            modifier = Modifier.testTag("bill_amount_input").fillMaxWidth(),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (amountText.isEmpty()) Text("0", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = MutedInk)
                    inner()
                }
            }
        )

        Spacer(Modifier.height(6.dp))

        BasicTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk, textAlign = TextAlign.Center),
            modifier = Modifier.testTag("bill_name_input").fillMaxWidth().padding(vertical = 6.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (name.isEmpty()) Text("Electricity bill", color = MutedInk, style = MaterialTheme.typography.bodyLarge)
                    inner()
                }
            }
        )

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                Text("${currencySymbol(currency)} $currency", style = MaterialTheme.typography.titleSmall, color = ObsidianInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
            Box {
                Surface(shape = RoundedCornerShape(100.dp), color = Color.White, onClick = { freqMenuOpen = true }) {
                    Text("$frequency ⌄", style = MaterialTheme.typography.titleSmall, color = ObsidianInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
                DropdownMenu(expanded = freqMenuOpen, onDismissRequest = { freqMenuOpen = false }) {
                    listOf("Monthly", "Weekly", "Yearly").forEach { f ->
                        DropdownMenuItem(text = { Text(f) }, onClick = { frequency = f; freqMenuOpen = false })
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box {
                Surface(shape = RoundedCornerShape(100.dp), color = Color.White, onClick = { dayMenuOpen = true }) {
                    Text("Day $dueDay ⌄", style = MaterialTheme.typography.titleSmall, color = ObsidianInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
                DropdownMenu(expanded = dayMenuOpen, onDismissRequest = { dayMenuOpen = false }) {
                    listOf(1, 2, 5, 10, 12, 15, 18, 20, 22, 25, 28, 30).forEach { d ->
                        DropdownMenuItem(text = { Text("Day $d") }, onClick = { dueDay = d; dayMenuOpen = false })
                    }
                }
            }
            Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                Text("Starts Dec 2026", style = MaterialTheme.typography.titleSmall, color = ObsidianInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Household", "Internet", "Subscriptions", "Health", "Installment").forEach { cat ->
                val sel = category == cat
                val col = colorForCategory(cat)
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (sel) col.copy(alpha = 0.16f) else Color.White,
                    border = if (sel) BorderStroke(1.5.dp, col) else null,
                    onClick = { category = cat }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(iconForKey(cat), contentDescription = null, tint = col, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(cat, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToggleDashedPill("+ Auto-debit", autoDebit) { autoDebit = !autoDebit }
            ToggleDashedPill("+ Notes", showNotes) { showNotes = !showNotes }
        }

        if (showNotes) {
            Spacer(Modifier.height(10.dp))
            SoftInputField(value = notes, onValueChange = { notes = it }, placeholder = "Bill notes or account number")
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { onDelete(editing.id) }) {
                Text("Delete bill", color = NegativeRed)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ============================================================
// 7. Add / Edit Asset Sheet (Screenshot 026)
// ============================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddAssetSheetContent(
    defaultCurrency: String,
    editing: AssetEntity?,
    onSave: (AssetEntity) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onClose: () -> Unit
) {
    var valuationMode by remember { mutableStateOf(editing?.valuationMode ?: "MANUAL") }
    var valueText by remember { mutableStateOf(editing?.value?.takeIf { it > 0 }?.toString() ?: "") }
    var currency by remember { mutableStateOf(editing?.currency ?: defaultCurrency) }
    var currencyMenuOpen by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var category by remember { mutableStateOf(editing?.category ?: "Savings") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }
    var showNotes by remember { mutableStateOf(!editing?.notes.isNullOrBlank()) }

    val parsed = valueText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)

            Surface(shape = RoundedCornerShape(100.dp), color = Color.White) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf("MANUAL" to "Manual value", "MARKET" to "Market price").forEach { (key, label) ->
                        val active = valuationMode == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (active) ObsidianInk else Color.Transparent)
                                .clickable { valuationMode = key }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else MutedInk)
                        }
                    }
                }
            }

            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Save asset",
                bg = if (parsed > 0L) PrimaryButtonDark else Color(0xFF7D7D82),
                tint = Color.White,
                tag = "add_asset_save",
                onClick = {
                    if (parsed > 0L) {
                        onSave(
                            AssetEntity(
                                id = editing?.id ?: 0L,
                                name = name.ifBlank { "$category account" },
                                category = category,
                                accountGroup = category,
                                value = parsed,
                                costBasis = editing?.costBasis?.takeIf { it > 0 } ?: parsed,
                                currency = currency,
                                valuationMode = valuationMode,
                                isLiquid = category in listOf("Cash", "Savings", "Investment", "Stock", "Bonds"),
                                notes = notes,
                                colorHex = colorForCategory(category).toArgb().toLong() and 0xFFFFFFFFL,
                                isDemo = editing?.isDemo ?: false
                            )
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(18.dp))

        BasicTextField(
            value = valueText,
            onValueChange = { valueText = it.filter { c -> c.isDigit() } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, color = ObsidianInk, textAlign = TextAlign.Center),
            modifier = Modifier.testTag("asset_amount_input").fillMaxWidth(),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (valueText.isEmpty()) Text("0", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = MutedInk)
                    inner()
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        Box {
            Surface(shape = RoundedCornerShape(100.dp), color = Color.White, onClick = { currencyMenuOpen = true }) {
                Text("$currency ⌄", style = MaterialTheme.typography.titleSmall, color = ObsidianInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
            DropdownMenu(expanded = currencyMenuOpen, onDismissRequest = { currencyMenuOpen = false }) {
                listOf("IDR", "USD", "SGD", "JPY", "EUR").forEach { c ->
                    DropdownMenuItem(text = { Text(c) }, onClick = { currency = c; currencyMenuOpen = false })
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        BasicTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk, textAlign = TextAlign.Center),
            modifier = Modifier.testTag("asset_name_input").fillMaxWidth().padding(vertical = 6.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (name.isEmpty()) Text("Savings account", color = MutedInk, style = MaterialTheme.typography.bodyLarge)
                    inner()
                }
            }
        )

        Spacer(Modifier.height(16.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Cash", "Savings", "Investment", "Stock", "Bonds", "Property", "Vehicle").forEach { cat ->
                val sel = category == cat
                val col = colorForCategory(cat)
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (sel) col.copy(alpha = 0.16f) else Color.White,
                    border = if (sel) BorderStroke(1.5.dp, col) else null,
                    onClick = { category = cat }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(iconForKey(cat), contentDescription = null, tint = col, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(cat, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        if (category == "Cash") {
            Text(
                text = "Spend from this cash? Add it as a cash wallet.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedInk
            )
            Spacer(Modifier.height(10.dp))
        }

        ToggleDashedPill("+ Notes", showNotes) { showNotes = !showNotes }
        if (showNotes) {
            Spacer(Modifier.height(10.dp))
            SoftInputField(value = notes, onValueChange = { notes = it }, placeholder = "Institution or ticker notes")
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { onDelete(editing.id) }) {
                Text("Delete asset", color = NegativeRed)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ============================================================
// 8. Add / Edit Goal Sheet & Monthly Budget Sheet
// ============================================================

@Composable
fun AddGoalSheetContent(
    editing: GoalEntity?,
    onSave: (GoalEntity) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onClose: () -> Unit
) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var targetText by remember { mutableStateOf(editing?.targetAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var savedText by remember { mutableStateOf(editing?.savedAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var targetDate by remember { mutableStateOf(editing?.targetDateLabel ?: "Dec 2027") }
    val colors = listOf(0xFF9B375FL, 0xFF1E7B52L, 0xFFA34B1DL, 0xFF147D18L, 0xFF5D5394L, 0xFF2B6CB0L)
    var colorIdx by remember { mutableIntStateOf(0) }

    val target = targetText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val saved = savedText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text(if (editing != null) "Edit Goal" else "New Goal", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            SheetCircleIcon(
                icon = Icons.Rounded.Check,
                contentDescription = "Save goal",
                bg = if (name.isNotBlank() && target > 0L) PrimaryButtonDark else Color(0xFF7D7D82),
                tint = Color.White,
                tag = "add_goal_save",
                onClick = {
                    if (name.isNotBlank() && target > 0L) {
                        onSave(
                            GoalEntity(
                                id = editing?.id ?: 0L,
                                name = name.trim(),
                                subtitle = "By $targetDate · Manual",
                                savedAmount = saved,
                                targetAmount = target,
                                addedThisMonth = editing?.addedThisMonth ?: saved,
                                targetDateLabel = targetDate,
                                colorHex = editing?.colorHex ?: colors[colorIdx],
                                isCompleted = saved >= target,
                                isDemo = editing?.isDemo ?: false
                            )
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
        SoftInputField(value = name, onValueChange = { name = it }, placeholder = "Goal name (e.g. Japan Trip 2027)")
        Spacer(Modifier.height(10.dp))
        SoftInputField(value = targetText, onValueChange = { targetText = it.filter { c -> c.isDigit() } }, placeholder = "Target amount", keyboardType = KeyboardType.Number)
        Spacer(Modifier.height(10.dp))
        SoftInputField(value = savedText, onValueChange = { savedText = it.filter { c -> c.isDigit() } }, placeholder = "Saved so far", keyboardType = KeyboardType.Number)
        Spacer(Modifier.height(10.dp))
        SoftInputField(value = targetDate, onValueChange = { targetDate = it }, placeholder = "Target date (e.g. Dec 2027)")
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            colors.forEachIndexed { idx, hex ->
                Box(modifier = Modifier.clickable { colorIdx = idx }) {
                    CardColorSwatch(Color(hex), selected = colorIdx == idx, size = 32.dp, isCircle = true)
                }
            }
        }
        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { onDelete(editing.id) }) { Text("Delete goal", color = NegativeRed) }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun EditBudgetSheetContent(
    currentBudget: Long,
    currency: String,
    onSave: (Long) -> Unit,
    onClose: () -> Unit
) {
    var budgetText by remember { mutableStateOf(if (currentBudget > 0) currentBudget.toString() else "") }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Monthly Budget", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Set a monthly spending limit to track daily pace in Overview.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        Spacer(Modifier.height(14.dp))
        SoftInputField(
            value = budgetText,
            onValueChange = { budgetText = it.filter { c -> c.isDigit() } },
            placeholder = "${currencySymbol(currency)} 10,000,000",
            keyboardType = KeyboardType.Number,
            tag = "budget_amount_input"
        )
        Spacer(Modifier.height(16.dp))
        PrimaryPillButton("Save budget", "save_budget_button") {
            val amount = budgetText.filter { it.isDigit() }.toLongOrNull() ?: 0L
            onSave(amount)
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ============================================================
// Reusable Sheet Building Blocks
// ============================================================

@Composable
fun SheetCircleIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    bg: Color,
    tint: Color,
    onClick: () -> Unit,
    tag: String = ""
) {
    Surface(
        shape = CircleShape,
        color = bg,
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ToggleDashedPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (active) PrimaryButtonDark else Color.Transparent,
        border = BorderStroke(1.dp, if (active) PrimaryButtonDark else DashedBorderGray),
        onClick = onClick
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) Color.White else MutedInk,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun InlineRowInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    tag: String = "",
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk, textAlign = TextAlign.End),
            modifier = Modifier
                .weight(1f)
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterEnd, modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty()) Text(placeholder, color = SubtleInk, style = MaterialTheme.typography.bodyLarge)
                    inner()
                }
            }
        )
    }
}
