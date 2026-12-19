package com.abizar.wolfy.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDateRangePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abizar.wolfy.data.export.ExportFormat
import com.abizar.wolfy.data.export.ExportPeriod
import com.abizar.wolfy.data.local.BillEntity
import com.abizar.wolfy.data.local.CardEntity
import com.abizar.wolfy.data.local.CategoryEntity
import com.abizar.wolfy.data.local.PendingNotificationEntity
import com.abizar.wolfy.data.local.QuickLogParser
import com.abizar.wolfy.data.local.TransactionEntity
import com.abizar.wolfy.ui.components.AllCardArtPresets
import com.abizar.wolfy.ui.components.BillBrandAvatar
import com.abizar.wolfy.ui.components.BillBrandPickerGallery
import com.abizar.wolfy.ui.components.CardArtCategory
import com.abizar.wolfy.ui.components.CardColorSwatch
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.WolfyCardFace
import com.abizar.wolfy.ui.components.WolfyDropdownMenu
import com.abizar.wolfy.ui.components.WolfyDropdownOption
import com.abizar.wolfy.ui.components.currencyDisplayName
import com.abizar.wolfy.ui.components.currencyRateToIdr
import com.abizar.wolfy.ui.components.currencySymbol
import com.abizar.wolfy.ui.components.findBillBrand
import com.abizar.wolfy.ui.components.findCardArtPreset
import com.abizar.wolfy.ui.components.formatNumber
import com.abizar.wolfy.ui.components.formatShortDate
import com.abizar.wolfy.ui.components.formatShortDateTime
import com.abizar.wolfy.ui.components.iconForKey
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.DashedBorderGray
import com.abizar.wolfy.ui.theme.HairlineDivider
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.NegativeRed
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PositiveGreen
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleInk
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.theme.TallyOrangeSoft
import com.abizar.wolfy.ui.theme.WarningAmber
import com.abizar.wolfy.ui.viewmodel.ReceiptScanState
import java.util.UUID

// ============================================================
// 1. Add / Edit Transaction (Supports Expense, Income, Self-Transfer + Pending Bank Notification)
// ============================================================

@Composable
fun AddTransactionSheetContent(
    cards: List<CardEntity>,
    categories: List<CategoryEntity>,
    currency: String,
    preselectedCardId: Long? = null,
    editing: TransactionEntity? = null,
    pendingPrefill: PendingNotificationEntity? = null,
    onSave: (TransactionEntity, Long?) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onAddCategory: (String, String, Long) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"

    val initialType = when {
        editing != null -> if (editing.effectiveIsTransfer) "TRANSFER" else editing.type
        pendingPrefill != null -> pendingPrefill.txType
        else -> "EXPENSE"
    }
    var txType by remember { mutableStateOf(initialType) }
    var amountText by remember {
        mutableStateOf(
            when {
                editing != null -> editing.amount.toString()
                pendingPrefill?.amount != null -> pendingPrefill.amount.toString()
                else -> ""
            }
        )
    }
    var adminFeeText by remember {
        mutableStateOf(if (editing != null && editing.adminFee > 0L) editing.adminFee.toString() else "")
    }
    var description by remember {
        mutableStateOf(editing?.description ?: pendingPrefill?.merchant ?: "")
    }
    val initialSourceCard = cards.find { it.id == (editing?.cardId ?: preselectedCardId ?: pendingPrefill?.matchedCardId) }
        ?: cards.firstOrNull()
    var selectedCard by remember { mutableStateOf(initialSourceCard) }

    val initialDestCard = cards.find { it.id == editing?.destinationCardId }
        ?: cards.firstOrNull { it.id != initialSourceCard?.id }
    var selectedDestCard by remember { mutableStateOf(initialDestCard) }

    val filteredCategories = remember(categories, txType) {
        val target = if (txType == "INCOME") "INCOME" else "EXPENSE"
        categories.filter { it.type == target }
    }
    var selectedCategory by remember(txType) {
        mutableStateOf(
            editing?.category
                ?: pendingPrefill?.suggestedCategory
                ?: filteredCategories.firstOrNull()?.name
                ?: "Foods"
        )
    }
    var isPending by remember { mutableStateOf(editing?.isPending ?: false) }
    var excludeMonthly by remember { mutableStateOf(editing?.excludeFromMonthlyReports ?: false) }
    var showSourceCardDropdown by remember { mutableStateOf(false) }
    var showDestCardDropdown by remember { mutableStateOf(false) }
    var showCatDropdown by remember { mutableStateOf(false) }
    var showQuickAddCat by remember { mutableStateOf(false) }
    var quickCatName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose, "close_tx_sheet")
            Text(
                text = when {
                    editing != null -> if (isId) "Edit Transaksi" else "Edit Transaction"
                    pendingPrefill != null -> if (isId) "Lengkapi Transaksi Bank" else "Complete Bank Alert"
                    else -> if (isId) "Catat Transaksi" else "Add Transaction"
                },
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk
            )
            val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
            SheetCircleIcon(
                iconRes = SolarIcons.Check,
                contentDescription = s.save,
                bg = if (parsedAmount > 0L) PrimaryButtonDark else SubtleSurface,
                tint = Color.White,
                onClick = {
                    if (parsedAmount > 0L) {
                        val parsedFee = adminFeeText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val isXfer = txType == "TRANSFER"
                        val dest = if (isXfer) selectedDestCard else null
                        val tx = TransactionEntity(
                            id = editing?.id ?: 0L,
                            type = if (isXfer) "TRANSFER" else txType,
                            amount = parsedAmount,
                            currency = editing?.currency ?: currency,
                            description = description.trim().ifBlank {
                                if (isXfer) (if (isId) "Transfer Saldo" else "Self Transfer") else selectedCategory
                            },
                            cardId = selectedCard?.id,
                            cardName = selectedCard?.let { "${it.bankName} ${it.productName}".trim() } ?: "Tunai",
                            category = if (isXfer) "Transfer" else selectedCategory,
                            timestampMillis = editing?.timestampMillis ?: pendingPrefill?.timestampMillis ?: System.currentTimeMillis(),
                            isPending = isPending,
                            adminFee = parsedFee,
                            excludeFromMonthlyReports = excludeMonthly,
                            isDemo = editing?.isDemo ?: false,
                            syncUuid = editing?.syncUuid ?: UUID.randomUUID().toString(),
                            userId = editing?.userId ?: "",
                            isTransfer = isXfer,
                            destinationCardId = dest?.id,
                            destinationCardName = dest?.let { "${it.bankName} ${it.productName}".trim() } ?: "",
                            source = editing?.source ?: if (pendingPrefill != null) "NOTIFICATION" else "MANUAL"
                        )
                        onSave(tx, pendingPrefill?.id)
                    }
                },
                tag = "save_tx_button"
            )
        }

        Spacer(Modifier.height(16.dp))

        // 3-Mode Pill Switcher: Expense | Income | Transfer
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = SubtleSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                val modes = if (isId) {
                    listOf("EXPENSE" to "Keluar", "INCOME" to "Masuk", "TRANSFER" to "Transfer")
                } else {
                    listOf("EXPENSE" to "Expense", "INCOME" to "Income", "TRANSFER" to "Transfer")
                }
                modes.forEach { (key, label) ->
                    val selected = txType == key
                    Box(
                        modifier = Modifier
                            .testTag("tx_type_${key.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selected) PrimaryButtonDark else Color.Transparent)
                            .clickable { txType = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else MutedInk)
                    }
                }
            }
        }

        if (pendingPrefill?.isAmountHidden == true) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(14.dp), color = TallyOrangeSoft, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = s.notifHiddenAmountHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = TallyOrange,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Unconditional inner() BasicTextField for reliable numeric editing!
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(currencySymbol(currency), style = MaterialTheme.typography.displayMedium, color = MutedInk)
            Spacer(Modifier.width(8.dp))
            Box(contentAlignment = Alignment.CenterStart) {
                if (amountText.isEmpty()) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                        color = SubtleInk
                    )
                }
                BasicTextField(
                    value = amountText,
                    onValueChange = { input -> amountText = input.filter { it.isDigit() }.take(13) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, color = ObsidianInk),
                    modifier = Modifier.testTag("tx_amount_input")
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InlineRowInput(
                    label = if (isId) "Keterangan" else "Description",
                    value = description,
                    onValueChange = { description = it },
                    placeholder = if (isId) "Misal: Kopi Kenangan" else "e.g. Coffee",
                    tag = "tx_description_input"
                )
                HorizontalDivider(color = HairlineDivider)

                // Source Card / Wallet Dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { showSourceCardDropdown = true }
                            .padding(vertical = 15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (txType == "TRANSFER") (if (isId) "Dari Dompet" else "From Wallet")
                            else (if (isId) "Kartu / Dompet" else "Card / Wallet"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianInk
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                selectedCard?.let { "${it.bankName} ${it.productName}".trim() } ?: "Tunai",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedInk
                            )
                            Spacer(Modifier.width(4.dp))
                            SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                        }
                    }

                    WolfyDropdownMenu(
                        expanded = showSourceCardDropdown,
                        onDismissRequest = { showSourceCardDropdown = false },
                        options = cards.map { c ->
                            WolfyDropdownOption(
                                value = c.id,
                                label = "${c.bankName} ${c.productName}".trim(),
                                iconRes = SolarIcons.Card,
                                subtitle = "${currencySymbol(c.currency)} ${formatNumber(c.remainingAmount)}"
                            )
                        },
                        selectedValue = selectedCard?.id ?: -1L,
                        onSelect = { id -> selectedCard = cards.find { it.id == id } }
                    )
                }

                // Destination Card (for Self-Transfer)
                if (txType == "TRANSFER") {
                    HorizontalDivider(color = HairlineDivider)
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { showDestCardDropdown = true }
                                .padding(vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isId) "Ke Dompet" else "To Wallet", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    selectedDestCard?.let { "${it.bankName} ${it.productName}".trim() }
                                        ?: (if (isId) "Pilih tujuan" else "Select destination"),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MutedInk
                                )
                                Spacer(Modifier.width(4.dp))
                                SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                            }
                        }

                        WolfyDropdownMenu(
                            expanded = showDestCardDropdown,
                            onDismissRequest = { showDestCardDropdown = false },
                            options = cards.filter { it.id != selectedCard?.id }.map { c ->
                                WolfyDropdownOption(
                                    value = c.id,
                                    label = "${c.bankName} ${c.productName}".trim(),
                                    iconRes = SolarIcons.Card,
                                    subtitle = "${currencySymbol(c.currency)} ${formatNumber(c.remainingAmount)}"
                                )
                            },
                            selectedValue = selectedDestCard?.id ?: -1L,
                            onSelect = { id -> selectedDestCard = cards.find { it.id == id } }
                        )
                    }
                } else {
                    HorizontalDivider(color = HairlineDivider)
                    // Category Picker
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { showCatDropdown = true }
                                .padding(vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isId) "Kategori" else "Category", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedCategory, style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                                Spacer(Modifier.width(4.dp))
                                SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                            }
                        }

                        WolfyDropdownMenu(
                            expanded = showCatDropdown,
                            onDismissRequest = { showCatDropdown = false },
                            options = filteredCategories.map { cat ->
                                WolfyDropdownOption(value = cat.name, label = cat.name, iconRes = iconForKey(cat.iconKey))
                            } + WolfyDropdownOption(
                                value = "__NEW__",
                                label = if (isId) "+ Kategori Baru" else "+ New Category",
                                iconRes = SolarIcons.Add
                            ),
                            selectedValue = selectedCategory,
                            onSelect = { chosen ->
                                if (chosen == "__NEW__") showQuickAddCat = true
                                else selectedCategory = chosen
                            }
                        )
                    }
                }

                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(
                    label = if (isId) "Biaya Admin" else "Admin Fee",
                    value = adminFeeText,
                    onValueChange = { adminFeeText = it.filter { c -> c.isDigit() }.take(9) },
                    placeholder = "0",
                    tag = "tx_admin_fee_input",
                    keyboardType = KeyboardType.Number
                )
            }
        }

        if (showQuickAddCat) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) {
                    SoftInputField(quickCatName, { quickCatName = it }, if (isId) "Nama kategori" else "Category name")
                }
                PrimaryPillButton(
                    label = s.save,
                    tag = "quick_add_cat_save",
                    enabled = quickCatName.isNotBlank(),
                    onClick = {
                        val clean = quickCatName.trim()
                        onAddCategory(clean, if (txType == "INCOME") "INCOME" else "EXPENSE", 0xFF141414)
                        selectedCategory = clean
                        quickCatName = ""
                        showQuickAddCat = false
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleDashedPill(if (isId) "Tandai Pending" else "Pending", isPending) { isPending = !isPending }
            ToggleDashedPill(if (isId) "Kecualikan Laporan" else "Exclude Reports", excludeMonthly) { excludeMonthly = !excludeMonthly }
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(16.dp))
            TextButton(
                onClick = { onDelete(editing.id) },
                modifier = Modifier
                    .testTag("delete_tx_button")
                    .minimumInteractiveComponentSize()
                    .fillMaxWidth()
            ) {
                Text(if (isId) "Hapus Transaksi" else "Delete Transaction", color = NegativeRed)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ============================================================
// 2. Quick Text Log Sheet
// ============================================================

@Composable
fun QuickLogChatSheetContent(
    currency: String,
    cards: List<CardEntity>,
    onConfirmSave: (TransactionEntity) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    var input by remember { mutableStateOf("") }
    val parsed = remember(input) { QuickLogParser.parse(input) }
    val defaultCard = cards.firstOrNull()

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
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(if (isId) "Catat Cepat" else "Quick Text Log", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))
        SoftInputField(
            value = input,
            onValueChange = { input = it },
            placeholder = if (isId) "Contoh: Makan siang 45rb atau +Gaji 8jt" else "e.g. Lunch 45k or +Salary 8m",
            tag = "quick_log_input"
        )
        Spacer(Modifier.height(12.dp))
        if (parsed != null) {
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(parsed.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
                    Text(
                        "${parsed.type} · ${parsed.category} · ${currencySymbol(currency)} ${formatNumber(parsed.amount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (parsed.type == "INCOME") PositiveGreen else TallyOrange
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            PrimaryPillButton(
                label = if (isId) "Simpan ke Dompet" else "Save Transaction",
                tag = "quick_log_confirm_button",
                onClick = {
                    onConfirmSave(
                        TransactionEntity(
                            type = parsed.type,
                            amount = parsed.amount,
                            currency = currency,
                            description = parsed.description,
                            cardId = defaultCard?.id,
                            cardName = defaultCard?.let { "${it.bankName} ${it.productName}".trim() } ?: "Tunai",
                            category = parsed.category,
                            timestampMillis = parsed.timestampMillis,
                            source = "QUICK_LOG"
                        )
                    )
                }
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ============================================================
// 3. Scan Receipt (Groq qwen/qwen3.8-27b via Supabase Edge Function -> Draft Approval)
// ============================================================

@Composable
fun ScanReceiptSheetContent(
    currency: String,
    cards: List<CardEntity>,
    categories: List<CategoryEntity>,
    scanState: ReceiptScanState,
    onPickImageUri: (Uri) -> Unit,
    onResetScan: () -> Unit,
    onConfirmSaveDraft: (TransactionEntity) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickImageUri(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(if (isId) "Scan Struk Belanja" else "Scan Receipt (AI)", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))

        when (scanState) {
            is ReceiptScanState.Idle -> {
                Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(TallyOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            SolarIcon(SolarIcons.Camera, contentDescription = null, tint = TallyOrange, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isId) "Foto struk akan dikompres lalu dianalisis menjadi draf. Kamu tetap perlu konfirmasi sebelum dicatat." else "Receipt photos are resized and extracted as an editable draft for your approval.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        PrimaryPillButton(
                            label = if (isId) "Pilih Foto Struk" else "Pick Receipt Photo",
                            tag = "pick_receipt_photo_button",
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                    }
                }
            }

            is ReceiptScanState.Scanning -> {
                Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = TallyOrange)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isId) "Mengekstrak item struk via AI..." else "Extracting receipt draft via AI...",
                            style = MaterialTheme.typography.titleSmall,
                            color = ObsidianInk
                        )
                    }
                }
            }

            is ReceiptScanState.Error -> {
                Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(scanState.message, style = MaterialTheme.typography.bodyMedium, color = NegativeRed, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(14.dp))
                        PrimaryPillButton(if (isId) "Coba Lagi" else "Try Again", "retry_scan_button", onClick = onResetScan)
                    }
                }
            }

            is ReceiptScanState.DraftReady -> {
                val draft = scanState.draft
                var merchant by remember(draft) { mutableStateOf(draft.merchant) }
                var amountText by remember(draft) { mutableStateOf(if (draft.amount > 0L) draft.amount.toString() else "") }
                var selectedCategory by remember(draft) { mutableStateOf(draft.category.ifBlank { "Foods" }) }
                var selectedCard by remember(cards) { mutableStateOf(cards.firstOrNull()) }
                var showCatDrop by remember { mutableStateOf(false) }
                var showCardDrop by remember { mutableStateOf(false) }

                Surface(shape = RoundedCornerShape(16.dp), color = TallyOrangeSoft, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isId) "Draf dari struk (${(draft.confidence * 100).toInt()}%) — periksa & setujui sebelum dicatat." else "Receipt draft (${(draft.confidence * 100).toInt()}%) — review before saving.",
                        style = MaterialTheme.typography.labelMedium,
                        color = TallyOrange,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SoftInputField(merchant, { merchant = it }, "Merchant / Toko", tag = "receipt_draft_merchant")
                        SoftInputField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                            placeholder = "Nominal",
                            keyboardType = KeyboardType.Number,
                            tag = "receipt_draft_amount"
                        )
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { showCatDrop = true }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(if (isId) "Kategori" else "Category", color = ObsidianInk)
                                Text(selectedCategory, color = MutedInk)
                            }
                            WolfyDropdownMenu(
                                expanded = showCatDrop,
                                onDismissRequest = { showCatDrop = false },
                                options = categories.filter { it.type == "EXPENSE" }.map {
                                    WolfyDropdownOption(it.name, it.name, iconForKey(it.iconKey))
                                },
                                selectedValue = selectedCategory,
                                onSelect = { selectedCategory = it }
                            )
                        }
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { showCardDrop = true }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(if (isId) "Kartu / Dompet" else "Card", color = ObsidianInk)
                                Text(selectedCard?.bankName ?: "Tunai", color = MutedInk)
                            }
                            WolfyDropdownMenu(
                                expanded = showCardDrop,
                                onDismissRequest = { showCardDrop = false },
                                options = cards.map { WolfyDropdownOption(it.id, "${it.bankName} ${it.productName}".trim(), SolarIcons.Card) },
                                selectedValue = selectedCard?.id ?: -1L,
                                onSelect = { id -> selectedCard = cards.find { it.id == id } }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                val amt = amountText.toLongOrNull() ?: 0L
                PrimaryPillButton(
                    label = if (isId) "Setujui & Catat" else "Approve & Save",
                    tag = "approve_receipt_draft_button",
                    enabled = amt > 0L && merchant.isNotBlank(),
                    onClick = {
                        onConfirmSaveDraft(
                            TransactionEntity(
                                type = "EXPENSE",
                                amount = amt,
                                currency = currency,
                                description = merchant.trim(),
                                cardId = selectedCard?.id,
                                cardName = selectedCard?.let { "${it.bankName} ${it.productName}".trim() } ?: "Tunai",
                                category = selectedCategory,
                                tags = draft.notes,
                                aiConfidence = draft.confidence,
                                source = "RECEIPT_SCAN"
                            )
                        )
                    }
                )
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ============================================================
// 4. Add / Edit Card (Preserves balance/used/color when editing!)
// ============================================================

@Composable
fun AddCardSheetContent(
    defaultCurrency: String,
    editing: CardEntity? = null,
    onSave: (CardEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"

    var bankName by remember { mutableStateOf(editing?.bankName ?: "") }
    var productName by remember { mutableStateOf(editing?.productName ?: "") }
    var cardType by remember { mutableStateOf(editing?.cardType ?: "DEBIT") }
    var balanceText by remember { mutableStateOf(if (editing != null) editing.balanceOrLimit.toString() else "") }
    var selectedPreset by remember { mutableStateOf(editing?.designPreset ?: "ID_BCA_EVERYDAY") }
    var selectedArtCat by remember { mutableStateOf(CardArtCategory.ALL) }
    var showTypeDropdown by remember { mutableStateOf(false) }

    val isCreditLike = cardType == "CREDIT" || cardType == "PAYLATER" || cardType == "LOAN"
    val previewCard = remember(bankName, productName, cardType, balanceText, selectedPreset, editing) {
        (editing ?: CardEntity(bankName = bankName.ifBlank { "Bank" })).copy(
            bankName = bankName.ifBlank { "Bank" },
            productName = productName,
            cardType = cardType,
            balanceOrLimit = balanceText.toLongOrNull() ?: 0L,
            designPreset = selectedPreset,
            currency = editing?.currency ?: defaultCurrency
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(
                text = if (editing != null) (if (isId) "Edit Kartu" else "Edit Card")
                else (if (isId) "Tambah Kartu / Dompet" else "Add Card / Wallet"),
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk
            )
            SheetCircleIcon(
                iconRes = SolarIcons.Check,
                contentDescription = s.save,
                bg = if (bankName.isNotBlank()) PrimaryButtonDark else SubtleSurface,
                tint = Color.White,
                onClick = {
                    if (bankName.isNotBlank()) {
                        val bal = balanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val finalCard = if (editing != null) {
                            editing.copy(
                                bankName = bankName.trim(),
                                productName = productName.trim(),
                                cardType = cardType,
                                balanceOrLimit = bal,
                                designPreset = selectedPreset
                            )
                        } else {
                            CardEntity(
                                bankName = bankName.trim(),
                                productName = productName.trim(),
                                cardType = cardType,
                                currency = defaultCurrency,
                                balanceOrLimit = bal,
                                designPreset = selectedPreset
                            )
                        }
                        onSave(finalCard)
                    }
                },
                tag = "save_card_button"
            )
        }

        Spacer(Modifier.height(14.dp))
        WolfyCardFace(card = previewCard, height = 176.dp)
        Spacer(Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InlineRowInput(
                    label = if (isId) "Nama Bank / Wallet" else "Bank / Wallet",
                    value = bankName,
                    onValueChange = { bankName = it },
                    placeholder = "BCA / GoPay / Mandiri",
                    tag = "card_bank_input"
                )
                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(
                    label = if (isId) "Produk / Nama Kartu" else "Product",
                    value = productName,
                    onValueChange = { productName = it },
                    placeholder = "Debit / Platinum",
                    tag = "card_product_input"
                )
                HorizontalDivider(color = HairlineDivider)

                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { showTypeDropdown = true }
                            .padding(vertical = 15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isId) "Jenis" else "Type", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(cardType, style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                            Spacer(Modifier.width(4.dp))
                            SolarIcon(SolarIcons.ChevronDown, contentDescription = null, tint = MutedInk, modifier = Modifier.size(16.dp))
                        }
                    }

                    WolfyDropdownMenu(
                        expanded = showTypeDropdown,
                        onDismissRequest = { showTypeDropdown = false },
                        options = listOf("DEBIT", "CREDIT", "EWALLET", "PAYLATER", "CASH", "LOAN").map {
                            WolfyDropdownOption(it, it, SolarIcons.Card)
                        },
                        selectedValue = cardType,
                        onSelect = { cardType = it }
                    )
                }

                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(
                    label = if (isCreditLike) {
                        if (isId) "Limit Kredit" else "Credit Limit"
                    } else {
                        if (isId) "Saldo" else "Balance"
                    },
                    value = balanceText,
                    onValueChange = { balanceText = it.filter { c -> c.isDigit() }.take(13) },
                    placeholder = "0",
                    tag = "card_balance_input",
                    keyboardType = KeyboardType.Number
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(if (isId) "Desain Kartu" else "Card Design", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardArtCategory.allCategories.forEach { cat ->
                val sel = selectedArtCat == cat
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (sel) PrimaryButtonDark else Color.White,
                    border = if (sel) null else BorderStroke(1.dp, TallyCardBorder),
                    onClick = { selectedArtCat = cat },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        cat,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (sel) Color.White else ObsidianInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        val artList = AllCardArtPresets.filter { selectedArtCat == CardArtCategory.ALL || it.category == selectedArtCat }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            artList.forEach { preset ->
                val sel = selectedPreset == preset.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) PrimaryButtonDark else TallyCardBorder),
                    onClick = {
                        selectedPreset = preset.id
                        if (editing == null && bankName.isBlank()) {
                            bankName = preset.brand
                            productName = preset.title
                            cardType = preset.type
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .width(120.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        WolfyCardFace(
                            card = CardEntity(bankName = preset.brand, productName = preset.title, cardType = preset.type, designPreset = preset.id),
                            height = 68.dp,
                            showBalanceBadge = false,
                            compactHeaderOnly = true
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(preset.brand, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ObsidianInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(
                onClick = { onDelete(editing.id) },
                modifier = Modifier.minimumInteractiveComponentSize().fillMaxWidth()
            ) {
                Text(if (isId) "Hapus Kartu" else "Delete Card", color = NegativeRed)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun AddCashSheetContent(
    defaultCurrency: String,
    onSave: (CardEntity) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    var name by remember { mutableStateOf(if (isId) "Uang Tunai" else "Cash Wallet") }
    var amountText by remember { mutableStateOf("") }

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
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(if (isId) "Dompet Tunai" else "Cash Wallet", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))
        SoftInputField(name, { name = it }, if (isId) "Nama dompet" else "Wallet name", tag = "cash_name_input")
        Spacer(Modifier.height(10.dp))
        SoftInputField(amountText, { amountText = it.filter { c -> c.isDigit() } }, "${currencySymbol(defaultCurrency)} 0", KeyboardType.Number, tag = "cash_amount_input")
        Spacer(Modifier.height(16.dp))
        PrimaryPillButton(
            label = s.save,
            tag = "save_cash_button",
            onClick = {
                val bal = amountText.toLongOrNull() ?: 0L
                onSave(
                    CardEntity(
                        bankName = name.trim().ifBlank { "Tunai" },
                        productName = "Cash",
                        cardType = "CASH",
                        currency = defaultCurrency,
                        balanceOrLimit = bal,
                        designPreset = "EMERALD_CASH",
                        accentHex = 0xFF1E5C42
                    )
                )
            }
        )
        Spacer(Modifier.height(16.dp))
    }
}

// ============================================================
// 5. Add / Edit Bill Sheet
// ============================================================

@Composable
fun AddBillSheetContent(
    defaultCurrency: String,
    cards: List<CardEntity>,
    editing: BillEntity? = null,
    onSave: (BillEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    var showBrandPicker by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf(editing?.name ?: "") }
    var amountText by remember { mutableStateOf(editing?.amount?.toString() ?: "") }
    var dueDayText by remember { mutableStateOf((editing?.dueDay ?: 15).toString()) }
    var selectedBrandKey by remember {
        mutableStateOf(
            if (editing != null) findBillBrand(editing.iconKey, editing.name)?.key else null
        )
    }
    var colorHex by remember { mutableStateOf(editing?.colorHex ?: 0xFF2B6CB0) }
    var selectedCard by remember {
        mutableStateOf(cards.find { it.id == editing?.cardId } ?: cards.firstOrNull())
    }
    var showCardDrop by remember { mutableStateOf(false) }

    if (showBrandPicker) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            BillBrandPickerGallery(
                selectedBrandKey = selectedBrandKey,
                onSelectBrand = { preset ->
                    if (preset != null) {
                        selectedBrandKey = preset.key
                        if (name.isBlank() || editing == null) name = preset.name
                        colorHex = preset.colorHex
                    } else {
                        selectedBrandKey = null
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
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(
                text = if (editing != null) (if (isId) "Edit Tagihan" else "Edit Bill") else (if (isId) "Tambah Tagihan" else "Add Bill"),
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk
            )
            val amt = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
            SheetCircleIcon(
                iconRes = SolarIcons.Check,
                contentDescription = s.save,
                bg = if (name.isNotBlank() && amt > 0L) PrimaryButtonDark else SubtleSurface,
                tint = Color.White,
                onClick = {
                    if (name.isNotBlank() && amt > 0L) {
                        val day = (dueDayText.filter { it.isDigit() }.toIntOrNull() ?: 15).coerceIn(1, 31)
                        val base = editing ?: BillEntity(name = name, amount = amt)
                        onSave(
                            base.copy(
                                name = name.trim(),
                                amount = amt,
                                currency = editing?.currency ?: defaultCurrency,
                                dueDay = day,
                                cardId = selectedCard?.id,
                                cardName = selectedCard?.let { "${it.bankName} ${it.productName}".trim() } ?: "Tunai",
                                iconKey = selectedBrandKey ?: base.iconKey,
                                colorHex = colorHex
                            )
                        )
                    }
                },
                tag = "save_bill_button"
            )
        }

        Spacer(Modifier.height(14.dp))

        // Brand Logo Picker Button
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            onClick = { showBrandPicker = true },
            modifier = Modifier
                .testTag("bill_brand_picker_button")
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BillBrandAvatar(
                        iconKey = selectedBrandKey ?: "bolt",
                        billName = name.ifBlank { "PLN" },
                        fallbackColor = Color(colorHex),
                        size = 42.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (isId) "Pilih Logo Brand Tagihan" else "Choose Brand Logo",
                        style = MaterialTheme.typography.titleSmall,
                        color = ObsidianInk
                    )
                }
                SolarIcon(SolarIcons.ChevronRight, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InlineRowInput(if (isId) "Nama Tagihan" else "Bill Name", name, { name = it }, "PLN / Biznet / Netflix", "bill_name_input")
                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(if (isId) "Nominal" else "Amount", amountText, { amountText = it.filter { c -> c.isDigit() } }, "0", "bill_amount_input", KeyboardType.Number)
                HorizontalDivider(color = HairlineDivider)
                InlineRowInput(if (isId) "Tanggal Jatuh Tempo (1-31)" else "Due Day (1-31)", dueDayText, { dueDayText = it.filter { c -> c.isDigit() }.take(2) }, "15", "bill_due_day_input", KeyboardType.Number)
                HorizontalDivider(color = HairlineDivider)

                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { showCardDrop = true }
                            .padding(vertical = 15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isId) "Dibayar Dengan" else "Paid From", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                        Text(selectedCard?.bankName ?: "Tunai", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
                    }
                    WolfyDropdownMenu(
                        expanded = showCardDrop,
                        onDismissRequest = { showCardDrop = false },
                        options = cards.map { WolfyDropdownOption(it.id, "${it.bankName} ${it.productName}".trim(), SolarIcons.Card) },
                        selectedValue = selectedCard?.id ?: -1L,
                        onSelect = { id -> selectedCard = cards.find { it.id == id } }
                    )
                }
            }
        }

        if (editing != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            TextButton(
                onClick = { onDelete(editing.id) },
                modifier = Modifier.minimumInteractiveComponentSize().fillMaxWidth()
            ) {
                Text(if (isId) "Hapus Tagihan" else "Delete Bill", color = NegativeRed)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ============================================================
// 6. Pending Bank Notifications Sheet (Full Queue List + Category Picker)
// ============================================================

@Composable
fun PendingNotificationsSheetContent(
    items: List<PendingNotificationEntity>,
    categories: List<CategoryEntity>,
    onApprove: (PendingNotificationEntity) -> Unit,
    onDismiss: (Long) -> Unit,
    onChangeCategory: (Long, String) -> Unit,
    onOpenManualAmount: (PendingNotificationEntity) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(s.notifQueueTitle, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))

        if (items.isEmpty()) {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (s.langCode == "id") "Semua notifikasi transaksi sudah diproses." else "All detected bank alerts are handled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { item ->
                    var showCat by remember(item.id) { mutableStateOf(false) }
                    val cats = categories.filter { it.type == (if (item.txType == "INCOME") "INCOME" else "EXPENSE") }
                    Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.sourceApp, style = MaterialTheme.typography.labelLarge, color = TallyOrange)
                                Text(formatShortDateTime(item.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MutedInk)
                            }
                            Text(item.merchant.ifBlank { item.rawTitle }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
                            Text(
                                text = if (item.isAmountHidden || item.amount == null) {
                                    s.notifHiddenAmountHint
                                } else {
                                    "Rp ${formatNumber(item.amount)} · ${item.suggestedCategory}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (item.isAmountHidden || item.amount == null) WarningAmber else ObsidianInk
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = PrimaryButtonDark,
                                    onClick = {
                                        if (item.isAmountHidden || item.amount == null) onOpenManualAmount(item)
                                        else onApprove(item)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(s.notifRecord, color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(100.dp),
                                        color = SubtleSurface,
                                        onClick = { showCat = true },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(s.notifChangeCategory, color = ObsidianInk, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                    }
                                    WolfyDropdownMenu(
                                        expanded = showCat,
                                        onDismissRequest = { showCat = false },
                                        options = cats.map { WolfyDropdownOption(it.name, it.name, iconForKey(it.iconKey)) },
                                        selectedValue = item.suggestedCategory,
                                        onSelect = { newCat -> onChangeCategory(item.id, newCat) }
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = SubtleSurface,
                                    onClick = { onDismiss(item.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(s.notifDismiss, color = MutedInk, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ============================================================
// 7. Export CSV / PDF Report Sheet
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportReportSheetContent(
    onExport: (ExportPeriod, ExportFormat, Long?, Long?) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    var period by remember { mutableStateOf(ExportPeriod.THIS_MONTH) }
    var format by remember { mutableStateOf(ExportFormat.PDF) }
    var customStart by remember { mutableStateOf<Long?>(null) }
    var customEnd by remember { mutableStateOf<Long?>(null) }
    var showRangePicker by remember { mutableStateOf(false) }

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
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(s.exportReport, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))

        Text(if (isId) "Periode Laporan" else "Report Period", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
        Spacer(Modifier.height(8.dp))

        val periodLabels = listOf(
            ExportPeriod.THIS_WEEK to (if (isId) "Minggu Ini" else "This Week"),
            ExportPeriod.THIS_MONTH to (if (isId) "Bulan Ini" else "This Month"),
            ExportPeriod.THIS_YEAR to (if (isId) "Tahun Ini" else "This Year"),
            ExportPeriod.CUSTOM to s.customRangeLabel
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            periodLabels.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (p, label) ->
                        val active = period == p
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) PrimaryButtonDark else Color.White,
                            border = BorderStroke(1.dp, if (active) PrimaryButtonDark else TallyCardBorder),
                            onClick = {
                                period = p
                                if (p == ExportPeriod.CUSTOM) showRangePicker = true
                            },
                            modifier = Modifier
                                .testTag("export_period_${p.name.lowercase()}")
                                .minimumInteractiveComponentSize()
                                .weight(1f)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else ObsidianInk)
                            }
                        }
                    }
                }
            }
        }

        if (period == ExportPeriod.CUSTOM && customStart != null && customEnd != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${formatShortDate(customStart!!)} - ${formatShortDate(customEnd!!)}",
                style = MaterialTheme.typography.bodySmall,
                color = TallyOrange
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(if (isId) "Format File" else "File Format", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(ExportFormat.PDF to "PDF (Laporan Rapi)", ExportFormat.CSV to "CSV (Excel)").forEach { (f, label) ->
                val active = format == f
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) PrimaryButtonDark else Color.White,
                    border = BorderStroke(1.dp, if (active) PrimaryButtonDark else TallyCardBorder),
                    onClick = { format = f },
                    modifier = Modifier
                        .testTag("export_format_${f.name.lowercase()}")
                        .minimumInteractiveComponentSize()
                        .weight(1f)
                ) {
                    Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else ObsidianInk)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        PrimaryPillButton(
            label = if (isId) "Ekspor & Bagikan" else "Export & Share",
            tag = "confirm_export_button",
            onClick = { onExport(period, format, customStart, customEnd) }
        )
        Spacer(Modifier.height(18.dp))
    }

    if (showRangePicker) {
        val state = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    customStart = state.selectedStartDateMillis
                    customEnd = state.selectedEndDateMillis?.let { it + 86_399_999L }
                    showRangePicker = false
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showRangePicker = false }) { Text(s.cancel) }
            }
        ) {
            DateRangePicker(state = state, modifier = Modifier.height(420.dp))
        }
    }
}

// ============================================================
// 8. Edit Budget & Currency Rates
// ============================================================

@Composable
fun EditBudgetSheetContent(
    currentBudget: Long,
    currency: String,
    onSave: (Long) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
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
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(if (isId) "Batas Pengeluaran Bulanan" else "Monthly Budget", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isId) "Atur batas belanja per bulan untuk menghitung sisa batas harian di Overview." else "Set a monthly spending limit to track daily pace in Overview.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedInk
        )
        Spacer(Modifier.height(14.dp))
        SoftInputField(
            value = budgetText,
            onValueChange = { budgetText = it.filter { c -> c.isDigit() } },
            placeholder = "${currencySymbol(currency)} 10,000,000",
            keyboardType = KeyboardType.Number,
            tag = "budget_amount_input"
        )
        Spacer(Modifier.height(16.dp))
        PrimaryPillButton(if (isId) "Simpan Batas Bulanan" else "Save budget", "save_budget_button") {
            val amount = budgetText.filter { it.isDigit() }.toLongOrNull() ?: 0L
            onSave(amount)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun CurrencyRatesSheetContent(
    activeCurrency: String,
    onSelectCurrency: (String) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val currencies = listOf("IDR", "USD", "SGD", "EUR", "JPY", "GBP", "MYR", "AUD")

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
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(if (isId) "Mata Uang Utama & Kurs" else "Currency & Rates", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                currencies.forEachIndexed { idx, code ->
                    val selected = activeCurrency == code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable {
                                onSelectCurrency(code)
                                onClose()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("$code (${currencySymbol(code)})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ObsidianInk)
                            Text(currencyDisplayName(code), style = MaterialTheme.typography.bodySmall, color = MutedInk)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("≈ Rp ${formatNumber(currencyRateToIdr(code).toLong())}", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            if (selected) {
                                Spacer(Modifier.width(8.dp))
                                SolarIcon(SolarIcons.Check, contentDescription = null, tint = TallyOrange, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (idx < currencies.lastIndex) HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ============================================================
// Reusable Sheet Building Blocks
// ============================================================

@Composable
fun SheetCircleIcon(
    @DrawableRes iconRes: Int,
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
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            SolarIcon(iconRes, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun PrimaryPillButton(
    label: String,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(100.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryButtonDark,
            contentColor = Color.White,
            disabledContainerColor = SubtleSurface,
            disabledContentColor = MutedInk
        ),
        modifier = Modifier
            .testTag(tag)
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SoftInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    tag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CanvasBackground.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(placeholder, color = SubtleInk, style = MaterialTheme.typography.bodyLarge)
                    inner()
                }
            }
        )
    }
}

@Composable
private fun ToggleDashedPill(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (active) PrimaryButtonDark else Color.Transparent,
        border = BorderStroke(1.dp, if (active) PrimaryButtonDark else DashedBorderGray),
        onClick = onClick,
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) Color.White else MutedInk,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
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
