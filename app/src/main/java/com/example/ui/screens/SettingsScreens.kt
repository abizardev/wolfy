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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pattern
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import com.example.data.local.CardEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.WorthfulCardFace
import com.example.ui.components.iconForKey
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
import com.example.ui.theme.TallyDotMuted
import com.example.ui.theme.TallyOrange
import com.example.ui.theme.TallyOrangeDarkBg
import com.example.ui.theme.TallyOrangeSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.PrimaryScreen
import com.example.ui.viewmodel.WorthfulUiState

// ============================================================
// Main Settings Screen (Tally Industrial Minimal Aesthetic)
// ============================================================

@Composable
fun SettingsScreen(
    state: WorthfulUiState,
    onToggleDemoMode: (Boolean) -> Unit,
    onToggleCardDetails: (Boolean) -> Unit,
    onReplayAppTour: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Two-Tone Editorial Header + Profile Quick Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 32.sp,
                            lineHeight = 35.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ObsidianInk
                    )
                    Text(
                        text = "preferences",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 32.sp,
                            lineHeight = 35.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MutedInk
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = CardSurface,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        onClick = onReplayAppTour,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Replay App Tour", tint = ObsidianInk, modifier = Modifier.size(19.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = CardSurface,
                        border = BorderStroke(1.dp, TallyCardBorder),
                        onClick = { onOpenSheet(ActiveSheet.AccountSettings) },
                        modifier = Modifier
                            .testTag("settings_account_quick_btn")
                            .size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Person, contentDescription = "Account", tint = ObsidianInk, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Tally Carbon-Black Hero Profile & Premium Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = TallyCarbon,
                onClick = { onOpenSheet(ActiveSheet.AccountSettings) },
                modifier = Modifier
                    .testTag("settings_hero_profile_card")
                    .fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle dot-matrix motif in top-right corner
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 14.dp, end = 16.dp)
                            .size(width = 110.dp, height = 70.dp)
                    ) {
                        val cols = 9
                        val rows = 6
                        val stepX = size.width / cols
                        val stepY = size.height / rows
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = 2f,
                                    center = Offset(c * stepX + stepX / 2f, r * stepY + stepY / 2f)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(TallyOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = state.prefs.username.firstOrNull()?.uppercase() ?: "W",
                                        color = Color.White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "@${state.prefs.username}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = state.prefs.email.ifBlank { "Local private vault" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.58f)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyCarbonElevated,
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f))
                            ) {
                                Text(
                                    text = state.activeCurrency,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = TallyOrangeDarkBg,
                                onClick = { onOpenSheet(ActiveSheet.GetPremiumFree) },
                                modifier = Modifier.testTag("settings_get_premium_free")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(TallyOrange)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = "Get Premium Free · ${state.prefs.trialDaysLeft}d trial",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TallyOrange,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(TallyOrange)
                                )
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-5).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.88f))
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4 Tactile Quick-Action Tiles (Screen 2 style: first tile accent orange)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TallyQuickTile(
                    icon = Icons.Rounded.Person,
                    label = "Account",
                    accentOrange = true,
                    tag = "settings_account_row",
                    onClick = { onOpenSheet(ActiveSheet.AccountSettings) },
                    modifier = Modifier.weight(1f)
                )
                TallyQuickTile(
                    icon = Icons.Rounded.Group,
                    label = "Partner",
                    accentOrange = false,
                    tag = "settings_partner_row",
                    onClick = { onOpenSheet(ActiveSheet.PartnerSettings) },
                    modifier = Modifier.weight(1f)
                )
                TallyQuickTile(
                    icon = Icons.Rounded.CreditCard,
                    label = "Cards (${state.cards.size})",
                    accentOrange = false,
                    tag = "settings_cards_tile",
                    onClick = { onNavigate(PrimaryScreen.WALLET) },
                    modifier = Modifier.weight(1f)
                )
                TallyQuickTile(
                    icon = Icons.Rounded.CardGiftcard,
                    label = "Rewards",
                    accentOrange = false,
                    tag = "settings_rewards_tile",
                    onClick = { onOpenSheet(ActiveSheet.GetPremiumFree) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2-Column Tally Bento Controls (Demo Mode dot-bar card + Dark App Lock toggle card)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Card: Demo Data with Tally dot-bar indicator
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder),
                    onClick = {
                        if (!state.prefs.isDemoMode) onOpenSheet(ActiveSheet.DemoDataPrompt)
                        else onToggleDemoMode(false)
                    },
                    modifier = Modifier
                        .testTag("settings_demo_card")
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sandbox", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                            Switch(
                                checked = state.prefs.isDemoMode,
                                onCheckedChange = { wantOn ->
                                    if (wantOn) onOpenSheet(ActiveSheet.DemoDataPrompt)
                                    else onToggleDemoMode(false)
                                },
                                modifier = Modifier.testTag("settings_demo_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = TallyOrange,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = SubtleSurface,
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }
                        Text(
                            text = if (state.prefs.isDemoMode) "Demo On" else "Demo Off",
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianInk,
                            fontWeight = FontWeight.Bold
                        )
                        // Tally 10-dot status progress bar
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(10) { idx ->
                                val filled = state.prefs.isDemoMode && idx < 7
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (filled) TallyOrange else TallyDotMuted)
                                )
                            }
                        }
                    }
                }

                // Right Card: Carbon-Black App Lock Security Card (matches "Virtual card / Active [orange switch]")
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = TallyCarbon,
                    onClick = { onOpenSheet(ActiveSheet.AppLockSettings) },
                    modifier = Modifier
                        .testTag("settings_applock_row")
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("App Lock", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f))
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = if (state.prefs.appLockEnabled) TallyOrange else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.prefs.appLockEnabled) "Active" else "Off",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            // Signature pill indicator
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(if (state.prefs.appLockEnabled) TallyOrange else TallyCarbonElevated)
                                    .padding(3.dp),
                                contentAlignment = if (state.prefs.appLockEnabled) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (state.prefs.appLockEnabled) "PIN protected" else "Tap to set PIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Display & Preferences Section
        item {
            SettingsSectionGroup(title = "Preferences") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsTintedIcon(Icons.Rounded.CreditCard, SubtleSurface, ObsidianInk)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Card Details", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                        Text("Show limits & usage under cards", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                    }
                    Switch(
                        checked = state.prefs.cardDetailsVisible,
                        onCheckedChange = onToggleCardDetails,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = TallyOrange,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SubtleSurface,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.AutoAwesome,
                    iconBg = TallyOrangeSoft,
                    iconTint = TallyOrange,
                    title = "Replay the App Tour",
                    onClick = onReplayAppTour
                )
            }
        }

        // Data & Categories Management Section
        item {
            SettingsSectionGroup(title = "Data & Categories") {
                SettingsRowItem(
                    icon = Icons.Rounded.ArrowDownward,
                    iconBg = SubtleSurface,
                    iconTint = ObsidianInk,
                    title = "Income Categories",
                    onClick = { onOpenSheet(ActiveSheet.ManageCategories("INCOME")) }
                )
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.ArrowUpward,
                    iconBg = TallyOrangeSoft,
                    iconTint = TallyOrange,
                    title = "Expense Categories",
                    onClick = { onOpenSheet(ActiveSheet.ManageCategories("EXPENSE")) }
                )
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.Work,
                    iconBg = SubtleSurface,
                    iconTint = ObsidianInk,
                    title = "Asset Categories",
                    onClick = { onOpenSheet(ActiveSheet.ManageCategories("ASSET")) }
                )
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRowItem(
                    icon = Icons.Rounded.CreditCard,
                    iconBg = SubtleSurface,
                    iconTint = ObsidianInk,
                    title = "Manage Cards",
                    trailingValue = "${state.cards.size}",
                    onClick = { onNavigate(PrimaryScreen.WALLET) }
                )
            }
        }
    }
}

@Composable
private fun TallyQuickTile(
    icon: ImageVector,
    label: String,
    accentOrange: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, TallyCardBorder),
        onClick = onClick,
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (accentOrange) TallyOrange else SubtleSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (accentOrange) Color.White else ObsidianInk,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ObsidianInk,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingsSectionGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = ObsidianInk, modifier = Modifier.padding(start = 4.dp))
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, TallyCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsTintedIcon(icon: ImageVector, bg: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    trailingValue: String? = null,
    tag: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsTintedIcon(icon, iconBg, iconTint)
        Spacer(Modifier.width(14.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
        if (trailingValue != null) {
            Surface(shape = RoundedCornerShape(100.dp), color = SubtleSurface) {
                Text(
                    text = trailingValue,
                    style = MaterialTheme.typography.labelMedium,
                    color = ObsidianInk,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SubtleInk, modifier = Modifier.size(18.dp))
    }
}

// ============================================================
// Demo Data Prompt Sheet (Matches Screenshot 035)
// ============================================================

@Composable
fun DemoDataPromptSheetContent(
    onTurnOn: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Demo Data", style = MaterialTheme.typography.titleLarge, color = ObsidianInk, modifier = Modifier.align(Alignment.Center))
        }

        Spacer(Modifier.height(22.dp))

        // Mini Stacked Card Visual (OCBC / Marriott / BCA Black — matches 035)
        Box(
            modifier = Modifier
                .width(230.dp)
                .height(186.dp)
        ) {
            WorthfulCardFace(
                card = CardEntity(bankName = "OCBC", productName = "PREMIER BANKING", cardType = "CREDIT", designPreset = "OCBC_PREMIER"),
                height = 126.dp,
                showBalanceBadge = false,
                compactHeaderOnly = true
            )
            WorthfulCardFace(
                card = CardEntity(bankName = "Mandiri", productName = "MARRIOTT BONVOY", cardType = "CREDIT", designPreset = "MANDIRI_BONVOY"),
                height = 126.dp,
                showBalanceBadge = false,
                compactHeaderOnly = true,
                modifier = Modifier.padding(top = 24.dp)
            )
            WorthfulCardFace(
                card = CardEntity(bankName = "BCA", productName = "BLACK", cardType = "CREDIT", designPreset = "BCA_BLACK"),
                height = 136.dp,
                showBalanceBadge = false,
                modifier = Modifier
                    .padding(top = 48.dp)
                    .shadow(12.dp, RoundedCornerShape(22.dp))
            )
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 4.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Demo Data", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Look around with demo data", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))

        DemoGuaranteeRow(Icons.Rounded.Shield, "Your data stays as it is")
        DemoGuaranteeRow(Icons.Rounded.AutoAwesome, "Every page filled with example data")
        DemoGuaranteeRow(Icons.Rounded.PowerSettingsNew, "Turn it off anytime with one tap")

        Spacer(Modifier.height(22.dp))
        PrimaryPillButton("Turn on demo data", "confirm_turn_on_demo", onClick = onTurnOn)
        Spacer(Modifier.height(10.dp))
        Text(
            "Not now",
            style = MaterialTheme.typography.titleSmall,
            color = MutedInk,
            modifier = Modifier
                .clickable { onClose() }
                .padding(vertical = 8.dp)
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun DemoGuaranteeRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE5E5EA)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
    }
}

// ============================================================
// Get Premium Free Sheet (Matches Screenshot 030)
// ============================================================

@Composable
fun GetPremiumFreeSheetContent(
    onClaim: () -> Unit,
    onClose: () -> Unit
) {
    var showClaimDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        SheetCircleIcon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Back", Color.White, ObsidianInk, onClose)
        Spacer(Modifier.height(12.dp))
        Text("Get Premium Free", style = MaterialTheme.typography.displayMedium, color = ObsidianInk)
        Spacer(Modifier.height(4.dp))
        Text("Post about Worthful, get Premium.", style = MaterialTheme.typography.bodyLarge, color = MutedInk)
        Spacer(Modifier.height(18.dp))

        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PremiumTierRow("2K views", "1 month of Premium", "Every Premium feature for 30 days.")
                PremiumTierRow("20K views", "6 months of Premium", "Backup, automation and live prices.")
                PremiumTierRow("100K views", "1 year of Premium", "Twelve months, nothing to pay.")
                PremiumTierRow("500K views", "Premium for life", "Never pay for Worthful.")
                HorizontalDivider(color = HairlineDivider)
                Text(
                    "Claim as soon as a post reaches a tier. If it keeps growing, claim it again and we add the difference.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedInk
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("What to post", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
        Spacer(Modifier.height(10.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PostRuleRow(Icons.Rounded.Language, "Any public app", "TikTok, Instagram, Threads, X and more.")
                HorizontalDivider(color = HairlineDivider)
                PostRuleRow(Icons.Rounded.PhoneAndroid, "Worthful on screen", "A screen recording or screenshots.")
                HorizontalDivider(color = HairlineDivider)
                PostRuleRow(Icons.Rounded.Edit, "Your own words", "A sentence of your own, not a repost.")
            }
        }

        Spacer(Modifier.height(20.dp))
        PrimaryPillButton("Claim a Reward", "claim_reward_button") { showClaimDialog = true }
        Spacer(Modifier.height(14.dp))
    }

    if (showClaimDialog) {
        var postUrl by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showClaimDialog = false },
            title = { Text("Submit your post link") },
            text = { SoftInputField(value = postUrl, onValueChange = { postUrl = it }, placeholder = "https://...") },
            confirmButton = {
                TextButton(onClick = {
                    showClaimDialog = false
                    onClaim()
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showClaimDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PremiumTierRow(views: String, reward: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(12.dp)
                .clip(CircleShape)
                .background(WarningAmber.copy(alpha = 0.25f))
                .padding(3.dp)
                .clip(CircleShape)
                .background(WarningAmber)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(views, style = MaterialTheme.typography.labelLarge, color = WarningAmber)
            Text(reward, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MutedInk)
        }
    }
}

@Composable
private fun PostRuleRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
        }
    }
}

// ============================================================
// Account Settings Sheet (Matches Screenshot 031)
// ============================================================

@Composable
fun AccountSettingsSheetContent(
    prefs: UserPreferences,
    onUpdateUsername: (String) -> Unit,
    onVerifyEmail: () -> Unit,
    onToggleTwoStep: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onLogOut: () -> Unit,
    onEraseData: () -> Unit,
    onClose: () -> Unit
) {
    var editingName by remember { mutableStateOf(false) }
    var confirmErase by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Account", style = MaterialTheme.typography.titleLarge, color = ObsidianInk, modifier = Modifier.align(Alignment.Center))
        }

        // Profile Card
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(50.dp).clip(CircleShape).background(PrimaryButtonDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        prefs.username.firstOrNull()?.uppercase() ?: "W",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("@${prefs.username}", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                    Text("● Free Trial · ${prefs.trialDaysLeft}d left", style = MaterialTheme.typography.bodySmall, color = PositiveGreen)
                }
                Surface(shape = CircleShape, color = SubtleSurface, onClick = { editingName = true }, modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit username", tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Free trial banner
        Surface(shape = RoundedCornerShape(22.dp), color = PositivePillBg.copy(alpha = 0.7f), onClick = onOpenPaywall, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Free trial active", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    Text("${prefs.trialDaysLeft} days left", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MutedInk)
            }
        }

        // Restore purchases
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, onClick = onOpenPaywall, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsTintedIcon(Icons.Rounded.Refresh, Color(0xFFFDF0E6), Color(0xFFE06D2B))
                Spacer(Modifier.width(12.dp))
                Text("Restore purchases", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SubtleInk)
            }
        }

        // Security section
        SettingsSectionGroup(title = "Security") {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsTintedIcon(Icons.Rounded.Email, Color(0xFFF3EFE2), WarningAmber)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (prefs.isEmailVerified) "Email verified" else "Verify your email", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    Text(prefs.email, style = MaterialTheme.typography.bodySmall, color = MutedInk)
                }
                if (!prefs.isEmailVerified) {
                    Surface(shape = RoundedCornerShape(100.dp), color = SubtleSurface, onClick = onVerifyEmail) {
                        Text("Send Link", style = MaterialTheme.typography.labelLarge, color = ObsidianInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsRowItem(Icons.Rounded.Key, Color(0xFFFDF3DC), Color(0xFFD69A15), "Change password") {}
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsRowItem(
                Icons.Rounded.Security,
                Color(0xFFE4F4EE),
                PositiveGreen,
                "Two-step verification",
                trailingValue = if (prefs.twoStepEnabled) "On" else "Off"
            ) { onToggleTwoStep(!prefs.twoStepEnabled) }
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsRowItem(Icons.Rounded.List, Color(0xFFE8F1FB), Color(0xFF2B6CB0), "Active sessions", trailingValue = "1 device") {}
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsRowItem(Icons.Rounded.History, Color(0xFFE4F4EE), PositiveGreen, "Account activity") {}
        }

        // Danger actions (Log out, Erase data, Delete account)
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column {
                DangerRow(Icons.AutoMirrored.Rounded.Logout, "Log out") { confirmLogout = true }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                DangerRow(Icons.Rounded.DeleteOutline, "Erase data") { confirmErase = true }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
                DangerRow(Icons.Rounded.Delete, "Delete account") { confirmLogout = true }
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    if (editingName) {
        var nextName by remember { mutableStateOf(prefs.username) }
        AlertDialog(
            onDismissRequest = { editingName = false },
            title = { Text("Edit username") },
            text = { SoftInputField(value = nextName, onValueChange = { nextName = it }, placeholder = "username") },
            confirmButton = {
                TextButton(onClick = {
                    if (nextName.isNotBlank()) onUpdateUsername(nextName.trim())
                    editingName = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingName = false }) { Text("Cancel") } }
        )
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            title = { Text("Erase local data?") },
            text = { Text("This deletes all your locally stored cards, transactions, bills, assets, and goals from Room.") },
            confirmButton = {
                TextButton(onClick = { confirmErase = false; onEraseData() }) { Text("Erase", color = NegativeRed) }
            },
            dismissButton = { TextButton(onClick = { confirmErase = false }) { Text("Cancel") } }
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Log out?") },
            text = { Text("Return to the welcome screen. Your local Room data remains saved on this phone.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onLogOut() }) { Text("Log out", color = NegativeRed) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DangerRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsTintedIcon(icon, Color(0xFFFDEBEB), NegativeRed)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = NegativeRed)
    }
}

// ============================================================
// App Lock Settings Sheet + Full-Screen PIN Overlay (Screenshot 033)
// ============================================================

@Composable
fun AppLockSettingsSheetContent(
    prefs: UserPreferences,
    onUpdateLock: (Boolean, String?, String?) -> Unit,
    onTestLockNow: () -> Unit,
    onClose: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("App Lock", style = MaterialTheme.typography.titleLarge, color = ObsidianInk, modifier = Modifier.align(Alignment.Center))
        }

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Require unlock to open", style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.appLockEnabled,
                    onCheckedChange = { want ->
                        if (want && prefs.appLockPin.isEmpty()) showPinDialog = true
                        else onUpdateLock(want, null, null)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = TallyOrange,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = SubtleSurface,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }
        Text("Also locks when you've been away for a minute.", style = MaterialTheme.typography.bodySmall, color = MutedInk)

        SettingsSectionGroup(title = "Unlock With") {
            AppLockMethodRow(Icons.Rounded.PhoneAndroid, Color(0xFFFDEBEB), Color(0xFFE06D6D), "Phone unlock", "Uses device screen lock", prefs.appLockMethod == "PHONE") {
                onUpdateLock(true, prefs.appLockPin.ifEmpty { "123456" }, "PHONE")
            }
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
            AppLockMethodRow(Icons.Rounded.Tag, Color(0xFFE6F0FA), Color(0xFF2B6CB0), "Worthful PIN", "6 digits, just for Worthful", prefs.appLockMethod == "PIN") {
                showPinDialog = true
            }
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 16.dp))
            AppLockMethodRow(Icons.Rounded.Pattern, Color(0xFFFDF3DC), Color(0xFFD69A15), "Worthful pattern", "4 or more dots, just for Worthful", prefs.appLockMethod == "PATTERN") {
                showPinDialog = true
            }
        }

        if (prefs.appLockEnabled && prefs.appLockPin.isNotEmpty()) {
            PrimaryPillButton("Lock App Now", "test_app_lock_button") {
                onClose()
                onTestLockNow()
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    if (showPinDialog) {
        var pinText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 6-digit Worthful PIN") },
            text = {
                SoftInputField(
                    value = pinText,
                    onValueChange = { pinText = it.filter { c -> c.isDigit() }.take(6) },
                    placeholder = "Enter 6 digits",
                    keyboardType = KeyboardType.Number
                )
            },
            confirmButton = {
                TextButton(
                    enabled = pinText.length == 6,
                    onClick = {
                        onUpdateLock(true, pinText, "PIN")
                        showPinDialog = false
                    }
                ) { Text("Save PIN") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AppLockMethodRow(
    icon: ImageVector,
    bg: Color,
    tint: Color,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsTintedIcon(icon, bg, tint)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
        }
        if (selected) {
            Text("Active", style = MaterialTheme.typography.labelSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AppLockOverlayScreen(
    expectedPin: String,
    onUnlocked: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(24.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(14.dp))
            Text("Enter Worthful PIN", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
            if (wrong) {
                Spacer(Modifier.height(6.dp))
                Text("Incorrect PIN, try again", style = MaterialTheme.typography.bodySmall, color = NegativeRed)
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(6) { idx ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (idx < entered.length) ObsidianInk else Color(0xFFD0D0D8))
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "DEL")).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(72.dp))
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                onClick = {
                                    wrong = false
                                    if (key == "DEL") {
                                        if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                    } else if (entered.length < 6) {
                                        entered += key
                                        if (entered.length == 6) {
                                            if (entered == expectedPin) onUnlocked()
                                            else {
                                                wrong = true
                                                entered = ""
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "DEL") Icon(Icons.Rounded.Backspace, contentDescription = "Delete", tint = ObsidianInk)
                                    else Text(key, style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

// ============================================================
// Partner Sheet (Matches Screenshot 034)
// ============================================================

@Composable
fun PartnerSettingsSheetContent(
    partnerCode: String,
    onGenerateCode: () -> Unit,
    onJoinCode: (String) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Invite, 1=Enter Code
    var codeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Partner", style = MaterialTheme.typography.titleLarge, color = ObsidianInk, modifier = Modifier.align(Alignment.Center))
        }

        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Share and edit your money together.", style = MaterialTheme.typography.bodyLarge, color = MutedInk)

                Surface(shape = RoundedCornerShape(100.dp), color = SubtleSurface, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(0 to "Invite", 1 to "Enter Code").forEach { (idx, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(if (tab == idx) Color.White else Color.Transparent)
                                    .clickable { tab = idx }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                            }
                        }
                    }
                }

                if (tab == 0) {
                    if (partnerCode.isNotEmpty()) {
                        Surface(shape = RoundedCornerShape(16.dp), color = SubtleSurface, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = partnerCode,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ObsidianInk,
                                textAlign = TextAlign.Center,
                                letterSpacing = 3.sp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)
                            )
                        }
                    }
                    PrimaryPillButton("Generate Invite Code", "partner_generate_button", onClick = onGenerateCode)
                } else {
                    SoftInputField(value = codeInput, onValueChange = { codeInput = it.uppercase() }, placeholder = "XXX-XXX")
                    PrimaryPillButton("Link Partner", "partner_link_button", enabled = codeInput.length >= 6) {
                        onJoinCode(codeInput)
                        onClose()
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

// ============================================================
// Premium Paywall Sheet (Matches Screenshot 032)
// ============================================================

@Composable
fun PremiumPaywallSheetContent(
    trialDaysLeft: Int,
    onClose: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val slides = listOf(
        "Bank messages log themselves" to "Bank alerts and receipts become transactions automatically.",
        "Backup your data" to "Your new phone picks up right where your old one left off.",
        "Live market prices" to "Track stocks, ETFs, crypto, and FX rates every day."
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(100.dp), color = PositivePillBg) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = PositiveGreen, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("$trialDaysLeft days left in your free trial", style = MaterialTheme.typography.labelMedium, color = PositiveGreen, fontWeight = FontWeight.Bold)
                }
            }
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
        }

        Spacer(Modifier.height(22.dp))
        Text(slides[page].first, style = MaterialTheme.typography.headlineMedium, color = ObsidianInk, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(slides[page].second, style = MaterialTheme.typography.bodyMedium, color = MutedInk, textAlign = TextAlign.Center)

        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            slides.indices.forEach { idx ->
                Box(
                    modifier = Modifier
                        .size(width = if (idx == page) 22.dp else 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(if (idx == page) ObsidianInk else Color(0xFFCCCCCC))
                        .clickable { page = idx }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Worthful Premium", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
                Spacer(Modifier.height(6.dp))
                Text("All features are unlocked locally during your trial.", style = MaterialTheme.typography.bodyMedium, color = MutedInk, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                PrimaryPillButton("Continue with Free Trial", "paywall_continue", onClick = onClose)
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

// ============================================================
// Manage Categories Sheet & Streak Sheet
// ============================================================

@Composable
fun ManageCategoriesSheetContent(
    type: String,
    categories: List<CategoryEntity>,
    onAddCategory: (String, String, Long) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    onClose: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    val filtered = categories.filter { it.type == type }
    val title = "${type.lowercase().replaceFirstChar { it.uppercase() }} Categories"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
            Text(title, style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SoftInputField(value = newName, onValueChange = { newName = it }, placeholder = "New category name", modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    if (newName.isNotBlank()) {
                        onAddCategory(newName.trim(), type, 0xFF5D4EA6)
                        newName = ""
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonDark)
            ) { Text("Add") }
        }

        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                filtered.forEachIndexed { idx, cat ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(iconForKey(cat.iconKey), contentDescription = null, tint = Color(cat.colorHex), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(cat.name, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
                        if (!cat.isDefault) {
                            IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = NegativeRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (idx < filtered.lastIndex) HorizontalDivider(color = HairlineDivider)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun StreakInfoSheetContent(
    streakCount: Int,
    onOpenPremium: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SheetCircleIcon(Icons.Rounded.Close, "Close", Color.White, ObsidianInk, onClose)
        }
        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFE06D2B), modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(10.dp))
        Text("$streakCount-day logging streak", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
        Spacer(Modifier.height(6.dp))
        Text(
            "Log at least one transaction each day to keep your financial awareness streak alive.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedInk,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        PrimaryPillButton("Explore Premium Perks", "streak_premium_btn", onClick = onOpenPremium)
        Spacer(Modifier.height(10.dp))
    }
}
