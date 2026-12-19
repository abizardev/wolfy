package com.abizar.wolfy.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.abizar.wolfy.data.local.CategoryEntity
import com.abizar.wolfy.data.local.PinSecurityManager
import com.abizar.wolfy.data.local.PinValidationError
import com.abizar.wolfy.data.local.UserPreferences
import com.abizar.wolfy.service.WolfyNotificationListenerService
import com.abizar.wolfy.ui.components.CardColorSwatch
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.WolfyIphonePinPad
import com.abizar.wolfy.ui.components.currencySymbol
import com.abizar.wolfy.ui.components.formatCompact
import com.abizar.wolfy.ui.components.formatNumber
import com.abizar.wolfy.ui.components.iconForKey
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.HairlineDivider
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.NegativeRed
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PositiveGreen
import com.abizar.wolfy.ui.theme.PositivePillBg
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleInk
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.theme.TallyOrangeSoft
import com.abizar.wolfy.ui.theme.WarningAmber
import com.abizar.wolfy.ui.theme.WarningPillBg
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.CloudAuthState
import com.abizar.wolfy.ui.viewmodel.PrimaryScreen
import com.abizar.wolfy.ui.viewmodel.WolfyUiState

@Composable
fun SettingsScreen(
    state: WolfyUiState,
    onToggleDemoMode: (Boolean) -> Unit,
    onToggleCardDetails: (Boolean) -> Unit,
    onToggleAutoLogBank: (Boolean) -> Unit,
    onToggleAiCategorize: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSyncNow: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var listenerGranted by remember {
        mutableStateOf(WolfyNotificationListenerService.isNotificationListenerEnabled(context))
    }
    var postNotifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        postNotifGranted = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                listenerGranted = WolfyNotificationListenerService.isNotificationListenerEnabled(context)
                postNotifGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
                Text(s.profileTitle, style = MaterialTheme.typography.headlineLarge, color = ObsidianInk)
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    onClick = { onOpenSheet(ActiveSheet.StreakInfo) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolarIcon(SolarIcons.Fire, contentDescription = "Streak", tint = TallyOrange, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("${state.activeStreak}d", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                    }
                }
            }
        }

        // 2. Account & Cloud Sync Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                onClick = { onOpenSheet(ActiveSheet.AccountSettings) },
                modifier = Modifier
                    .testTag("settings_account_card")
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryButtonDark),
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(SolarIcons.User, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(state.prefs.username, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
                                Text(
                                    text = if (state.prefs.isCloudLoggedIn) {
                                        state.prefs.email.ifBlank { "Supabase Cloud" }
                                    } else {
                                        s.cloudSignedOut
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        SolarIcon(SolarIcons.ChevronRight, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                    }

                    if (state.prefs.isCloudLoggedIn) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = HairlineDivider)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.prefs.lastSyncMillis > 0L) {
                                    if (isId) "Tersinkron ke cloud" else "Synced to cloud"
                                } else {
                                    if (isId) "Siap sinkronisasi" else "Ready to sync"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = PositiveGreen
                            )
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = PrimaryButtonDark,
                                onClick = onSyncNow,
                                modifier = Modifier
                                    .testTag("settings_sync_now_button")
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (state.cloudAuthState.isSyncing) "..." else s.syncNow,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Bank & E-Wallet Notification Reader Card (Core Feature)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (listenerGranted) PositivePillBg else WarningPillBg),
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(
                                    SolarIcons.BellRing,
                                    contentDescription = s.notifReaderTitle,
                                    tint = if (listenerGranted) PositiveGreen else WarningAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(s.notifReaderTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
                                Text(
                                    text = if (listenerGranted) s.notifPermissionOn else s.notifPermissionOff,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (listenerGranted) PositiveGreen else WarningAmber
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = PrimaryButtonDark,
                            onClick = {
                                context.startActivity(WolfyNotificationListenerService.openNotificationListenerSettingsIntent())
                            },
                            modifier = Modifier
                                .testTag("open_notif_listener_settings")
                                .minimumInteractiveComponentSize()
                                .weight(1f)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(s.openNotifSettings, color = Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (!postNotifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyOrangeSoft,
                                onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(if (isId) "Izin Prompt" else "Allow Alerts", color = TallyOrange, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = HairlineDivider)

                    SettingsSwitchRow(
                        iconRes = SolarIcons.Bell,
                        title = s.autoLogBankToggle,
                        checked = state.prefs.autoLogBankPayments,
                        testTag = "switch_auto_log_bank",
                        onCheckedChange = onToggleAutoLogBank
                    )
                    HorizontalDivider(color = HairlineDivider)
                    SettingsSwitchRow(
                        iconRes = SolarIcons.Bot,
                        title = s.aiCategorizeToggle,
                        checked = state.prefs.aiCategorizeEnabled,
                        testTag = "switch_ai_categorize",
                        onCheckedChange = onToggleAiCategorize
                    )
                }
            }
        }

        // 4. Language (ID / EN) & Budget & Currency & Export
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    // Language Picker Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SolarIcon(SolarIcons.Global, contentDescription = s.languageLabel, tint = ObsidianInk, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(s.languageLabel, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = SubtleSurface
                        ) {
                            Row(modifier = Modifier.padding(3.dp)) {
                                listOf("id" to "ID", "en" to "EN").forEach { (code, label) ->
                                    val selected = state.prefs.appLanguage == code
                                    Box(
                                        modifier = Modifier
                                            .testTag("settings_lang_$code")
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(if (selected) PrimaryButtonDark else Color.Transparent)
                                            .clickable { onSetLanguage(code) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MutedInk
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))

                    SettingsNavRow(
                        iconRes = SolarIcons.Target,
                        title = if (isId) "Batas Pengeluaran Bulanan" else "Monthly Budget",
                        trailingText = if (state.activeMonthlyBudget > 0L) {
                            "${currencySymbol(state.activeCurrency)} ${formatCompact(state.activeMonthlyBudget)}"
                        } else {
                            if (isId) "Belum diatur" else "Not set"
                        },
                        testTag = "settings_budget_row",
                        onClick = { onOpenSheet(ActiveSheet.EditBudget) }
                    )

                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))

                    SettingsNavRow(
                        iconRes = SolarIcons.Document,
                        title = s.exportCsvPdf,
                        trailingText = "CSV / PDF",
                        testTag = "settings_export_row",
                        onClick = { onOpenSheet(ActiveSheet.ExportReport) }
                    )

                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))

                    SettingsNavRow(
                        iconRes = SolarIcons.Global,
                        title = if (isId) "Kurs Mata Uang" else "Currency & Rates",
                        trailingText = state.activeCurrency,
                        testTag = "settings_currency_row",
                        onClick = { onOpenSheet(ActiveSheet.CurrencyRates) }
                    )
                }
            }
        }

        // 5. Data & Categories
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsNavRow(
                        iconRes = SolarIcons.ArrowRightUp,
                        title = if (isId) "Kategori Pemasukan" else "Income Categories",
                        trailingText = "${state.categories.count { it.type == "INCOME" }}",
                        testTag = "settings_income_cats",
                        onClick = { onOpenSheet(ActiveSheet.ManageCategories("INCOME")) }
                    )
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                    SettingsNavRow(
                        iconRes = SolarIcons.ArrowLeftDown,
                        title = if (isId) "Kategori Pengeluaran" else "Expense Categories",
                        trailingText = "${state.categories.count { it.type == "EXPENSE" }}",
                        testTag = "settings_expense_cats",
                        onClick = { onOpenSheet(ActiveSheet.ManageCategories("EXPENSE")) }
                    )
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                    SettingsNavRow(
                        iconRes = SolarIcons.Card,
                        title = if (isId) "Kelola Kartu & Dompet" else "Manage Cards",
                        trailingText = "${state.cards.size}",
                        testTag = "settings_manage_cards",
                        onClick = { onNavigate(PrimaryScreen.WALLET) }
                    )
                }
            }
        }

        // 6. Security & App Lock + Demo Mode + Coming Soon Conveniences
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsNavRow(
                        iconRes = SolarIcons.Lock,
                        title = s.appLockTitle,
                        trailingText = if (state.prefs.appLockEnabled) "ON" else "OFF",
                        testTag = "settings_applock_row",
                        onClick = { onOpenSheet(ActiveSheet.AppLockSettings) }
                    )
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        SettingsSwitchRow(
                            iconRes = SolarIcons.Eye,
                            title = if (isId) "Tampilkan Detail Kartu" else "Show Card Details",
                            checked = state.prefs.cardDetailsVisible,
                            testTag = "switch_card_details",
                            onCheckedChange = onToggleCardDetails
                        )
                    }
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        SettingsSwitchRow(
                            iconRes = SolarIcons.Star,
                            title = if (isId) "Mode Pratinjau Demo" else "Demo Preview Mode",
                            checked = state.prefs.isDemoMode,
                            testTag = "switch_demo_mode",
                            onCheckedChange = onToggleDemoMode
                        )
                    }
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                    SettingsNavRow(
                        iconRes = SolarIcons.UsersGroup,
                        title = if (isId) "Dompet Bersama" else "Shared Partner Wallet",
                        trailingText = s.comingSoon,
                        testTag = "settings_partner_coming_soon",
                        onClick = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    @DrawableRes iconRes: Int,
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            SolarIcon(iconRes, contentDescription = title, tint = ObsidianInk, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryButtonDark
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsNavRow(
    @DrawableRes iconRes: Int,
    title: String,
    trailingText: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            SolarIcon(iconRes, contentDescription = title, tint = ObsidianInk, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(trailingText, style = MaterialTheme.typography.bodySmall, color = MutedInk)
            Spacer(Modifier.width(6.dp))
            SolarIcon(SolarIcons.ChevronRight, contentDescription = null, tint = SubtleInk, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun AccountSettingsSheetContent(
    prefs: UserPreferences,
    cloudAuthState: CloudAuthState,
    onUpdateUsername: (String) -> Unit,
    onSignInCloud: (String, String) -> Unit,
    onSignUpCloud: (String, String) -> Unit,
    onSyncNow: () -> Unit,
    onLogOut: () -> Unit,
    onEraseData: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    var username by remember(prefs.username) { mutableStateOf(prefs.username) }
    var email by remember { mutableStateOf(prefs.email) }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var confirmErase by remember { mutableStateOf(false) }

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
            Text(s.cloudSyncTitle, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isId) "Nama Tampilan" else "Display Name", style = MaterialTheme.typography.labelLarge, color = MutedInk)
                SoftInputField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = "Pengguna Wolfy",
                    tag = "account_username_input"
                )
                PrimaryPillButton(
                    label = if (isId) "Simpan Nama" else "Save Name",
                    tag = "account_save_name_button",
                    onClick = { onUpdateUsername(username.trim().ifBlank { "Pengguna Wolfy" }) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (prefs.isCloudLoggedIn) {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isId) "Terhubung ke Supabase (${prefs.email})" else "Connected to Supabase (${prefs.email})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PositiveGreen
                    )
                    PrimaryPillButton(
                        label = if (cloudAuthState.isSyncing) s.loading else s.syncNow,
                        tag = "account_sync_now_button",
                        onClick = onSyncNow
                    )
                    TextButton(
                        onClick = onLogOut,
                        modifier = Modifier
                            .testTag("account_logout_button")
                            .minimumInteractiveComponentSize()
                            .fillMaxWidth()
                    ) {
                        Text(if (isId) "Keluar Akun" else "Sign Out", color = ObsidianInk)
                    }
                }
            }
        } else {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isId) "Masuk / Daftar Supabase untuk sinkronisasi & Scan Struk AI" else "Sign in / Sign up to sync & use AI Receipt Scan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk
                    )
                    SoftInputField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = s.emailPlaceholder,
                        keyboardType = KeyboardType.Email,
                        tag = "account_cloud_email"
                    )
                    Surface(shape = RoundedCornerShape(16.dp), color = CanvasBackground.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                        BasicTextField(
                            value = password,
                            onValueChange = { password = it },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                            modifier = Modifier
                                .testTag("account_cloud_password")
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            decorationBox = { inner ->
                                Box {
                                    if (password.isEmpty()) Text(s.passwordPlaceholder, color = SubtleInk, style = MaterialTheme.typography.bodyLarge)
                                    inner()
                                }
                            }
                        )
                    }
                    if (!cloudAuthState.errorMessage.isNullOrBlank()) {
                        Text(cloudAuthState.errorMessage, style = MaterialTheme.typography.labelMedium, color = NegativeRed)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSignInCloud(email.trim(), password) },
                            enabled = !cloudAuthState.isBusy && email.contains("@") && password.length >= 6,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonDark),
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            if (cloudAuthState.isBusy) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            else Text(s.signIn, color = Color.White)
                        }
                        Button(
                            onClick = {
                                isSignUp = true
                                onSignUpCloud(email.trim(), password)
                            },
                            enabled = !cloudAuthState.isBusy && email.contains("@") && password.length >= 6,
                            colors = ButtonDefaults.buttonColors(containerColor = SubtleSurface, contentColor = ObsidianInk),
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(s.signUp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        TextButton(
            onClick = { confirmErase = true },
            modifier = Modifier
                .testTag("account_erase_data_button")
                .minimumInteractiveComponentSize()
                .fillMaxWidth()
        ) {
            Text(if (isId) "Hapus Semua Data Lokal" else "Erase All Local Data", color = NegativeRed)
        }
        Spacer(Modifier.height(14.dp))
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            title = { Text(if (isId) "Hapus Data Lokal?" else "Erase Local Data?") },
            text = { Text(if (isId) "Semua kartu, transaksi, dan tagihan offline akan dihapus permanen." else "All offline cards, transactions, and bills will be permanently erased.") },
            confirmButton = {
                TextButton(onClick = { confirmErase = false; onEraseData() }) {
                    Text(s.delete, color = NegativeRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmErase = false }) { Text(s.cancel) }
            }
        )
    }
}

/**
 * PIN setup / disable sheet using white iPhone-style 6-digit keypad.
 * - Rejects "123456" (allows "111111")
 * - Confirms match in 2nd step
 * - Zero backdoor PIN
 */
@Composable
fun AppLockSettingsSheetContent(
    prefs: UserPreferences,
    onConfigurePin: (enabled: Boolean, rawPin: String?, onDone: (Boolean) -> Unit) -> Unit,
    onLockNow: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    var isSettingPin by remember { mutableStateOf(!prefs.appLockEnabled || !prefs.hasConfiguredPin) }
    var step by remember { mutableIntStateOf(1) } // 1 = enter new, 2 = confirm
    var firstPin by remember { mutableStateOf("") }
    var currentPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(s.appLockTitle, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))

        if (!isSettingPin && prefs.appLockEnabled && prefs.hasConfiguredPin) {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isId) "PIN 6 angka aktif dan di-hash secara lokal." else "6-digit PIN is active and hashed locally.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PositiveGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    PrimaryPillButton(
                        label = if (isId) "Ubah PIN 6 Angka" else "Change 6-Digit PIN",
                        tag = "applock_change_pin_button",
                        onClick = {
                            isSettingPin = true
                            step = 1
                            firstPin = ""
                            currentPin = ""
                            errorMsg = null
                        }
                    )
                    PrimaryPillButton(
                        label = if (isId) "Kunci Sekarang (Tes PIN)" else "Lock Now (Test PIN)",
                        tag = "applock_test_now_button",
                        onClick = {
                            onClose()
                            onLockNow()
                        }
                    )
                    TextButton(
                        onClick = {
                            onConfigurePin(false, null) { onClose() }
                        },
                        modifier = Modifier
                            .testTag("applock_disable_button")
                            .minimumInteractiveComponentSize()
                            .fillMaxWidth()
                    ) {
                        Text(if (isId) "Matikan Kunci PIN" else "Disable PIN Lock", color = NegativeRed)
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(vertical = 20.dp, horizontal = 14.dp)) {
                    WolfyIphonePinPad(
                        title = if (step == 1) s.setPinTitle else s.confirmPinTitle,
                        subtitle = if (step == 1) {
                            if (isId) "Pilih 6 angka acak (bukan 123456)" else "Pick 6 digits (not 123456)"
                        } else {
                            if (isId) "Ulangi 6 angka yang sama" else "Re-enter the same 6 digits"
                        },
                        enteredPin = currentPin,
                        errorMessage = errorMsg,
                        onDigitClick = { ch ->
                            if (currentPin.length < PinSecurityManager.PIN_LENGTH) {
                                val next = currentPin + ch
                                currentPin = next
                                errorMsg = null
                                if (next.length == PinSecurityManager.PIN_LENGTH) {
                                    if (step == 1) {
                                        when (PinSecurityManager.validateNewPin(next)) {
                                            PinValidationError.SEQUENTIAL_123456 -> {
                                                errorMsg = s.pinRejected123456
                                                currentPin = ""
                                            }
                                            PinValidationError.NOT_SIX_DIGITS -> {
                                                currentPin = ""
                                            }
                                            PinValidationError.NONE -> {
                                                firstPin = next
                                                currentPin = ""
                                                step = 2
                                            }
                                        }
                                    } else {
                                        if (next == firstPin) {
                                            onConfigurePin(true, next) { ok ->
                                                if (ok) onClose()
                                            }
                                        } else {
                                            errorMsg = s.pinMismatch
                                            currentPin = ""
                                            step = 1
                                            firstPin = ""
                                        }
                                    }
                                }
                            }
                        },
                        onBackspaceClick = {
                            if (currentPin.isNotEmpty()) currentPin = currentPin.dropLast(1)
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun ManageCategoriesSheetContent(
    type: String,
    categories: List<CategoryEntity>,
    onAddCategory: (String, String, Long) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    val filtered = categories.filter { it.type == type }
    var newName by remember { mutableStateOf("") }
    val palette = listOf(0xFF141414, 0xFFFF441A, 0xFF178048, 0xFF1D4ED8, 0xFF6B2D8F, 0xFF8C6B28)
    var colorIdx by remember { mutableIntStateOf(0) }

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
            Text(
                text = if (type == "INCOME") (if (isId) "Kategori Pemasukan" else "Income Categories")
                else (if (isId) "Kategori Pengeluaran" else "Expense Categories"),
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk
            )
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftInputField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = if (isId) "Nama kategori baru" else "New category name",
                    tag = "new_category_name_input"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palette.forEachIndexed { idx, hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { colorIdx = idx }
                        ) {
                            CardColorSwatch(Color(hex), selected = colorIdx == idx, size = 30.dp, isCircle = true)
                        }
                    }
                }
                // Dark primary button (never orange) per user design fix
                PrimaryPillButton(
                    label = if (isId) "Tambah Kategori" else "Add Category",
                    tag = "add_category_submit_button",
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onAddCategory(newName.trim(), type, palette[colorIdx])
                        newName = ""
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                filtered.forEachIndexed { idx, cat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(cat.colorHex).copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                SolarIcon(iconForKey(cat.iconKey), contentDescription = cat.name, tint = Color(cat.colorHex), modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(cat.name, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                        }
                        if (!cat.isDefault) {
                            Surface(
                                shape = CircleShape,
                                color = SubtleSurface,
                                onClick = { onDeleteCategory(cat.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    SolarIcon(SolarIcons.Trash, contentDescription = s.delete, tint = NegativeRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    if (idx < filtered.lastIndex) {
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun DemoDataPromptSheetContent(
    onTurnOn: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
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
            Text(if (isId) "Pratinjau Data Demo" else "Demo Data Preview", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (isId) "Jelajahi Wolfy dengan data contoh yang terpisah aman dari data transaksimu." else "Explore Wolfy with sample cards and bills isolated from your real data.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedInk
        )
        Spacer(Modifier.height(16.dp))
        PrimaryPillButton(
            label = if (isId) "Aktifkan Mode Demo" else "Turn On Demo Mode",
            tag = "confirm_enable_demo_button",
            onClick = onTurnOn
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun StreakInfoSheetContent(
    streakCount: Int,
    onClose: () -> Unit
) {
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetCircleIcon(SolarIcons.Close, s.close, Color.White, ObsidianInk, onClose)
            Text(if (isId) "Streak Catatan" else "Logging Streak", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(TallyOrangeSoft),
            contentAlignment = Alignment.Center
        ) {
            SolarIcon(SolarIcons.Fire, contentDescription = null, tint = TallyOrange, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("$streakCount", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = ObsidianInk)
        Text(
            text = if (isId) "Transaksi tercatat berturut-turut" else "Logged transactions streak",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedInk
        )
        Spacer(Modifier.height(20.dp))
    }
}
