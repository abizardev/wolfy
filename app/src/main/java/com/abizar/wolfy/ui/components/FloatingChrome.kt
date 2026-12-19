package com.abizar.wolfy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abizar.wolfy.ui.screens.SheetCircleIcon
import com.abizar.wolfy.ui.theme.CardSurface
import com.abizar.wolfy.ui.theme.HairlineDivider
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.viewmodel.ActiveSheet
import com.abizar.wolfy.ui.viewmodel.PrimaryScreen

enum class OpenDockMenu {
    NONE
}

private data class DockNavItem(
    val screen: PrimaryScreen,
    val label: String,
    @DrawableRes val iconRes: Int,
    val tag: String
)

@Composable
fun WolfyFloatingDockOverlay(
    currentScreen: PrimaryScreen,
    isDemoMode: Boolean,
    openMenu: OpenDockMenu,
    onOpenMenuChange: (OpenDockMenu) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit,
    onOpenAction: (ActiveSheet) -> Unit,
    onTurnOffDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalWolfyStrings.current
    // 5 tabs in requested order:
    // 1. Beranda  2. Overview  3. History  4. Bills  5. Profile
    val navItems = remember(s) {
        listOf(
            DockNavItem(
                screen = PrimaryScreen.WALLET,
                label = s.navHome,
                iconRes = SolarIcons.Home,
                tag = "nav_menu_wallet"
            ),
            DockNavItem(
                screen = PrimaryScreen.OVERVIEW,
                label = s.navOverview,
                iconRes = SolarIcons.PieChart,
                tag = "nav_menu_overview"
            ),
            DockNavItem(
                screen = PrimaryScreen.HISTORY,
                label = s.navHistory,
                iconRes = SolarIcons.History,
                tag = "nav_menu_history"
            ),
            DockNavItem(
                screen = PrimaryScreen.BILLS,
                label = s.navBills,
                iconRes = SolarIcons.Bill,
                tag = "nav_menu_bills"
            ),
            DockNavItem(
                screen = PrimaryScreen.SETTINGS,
                label = s.navProfile,
                iconRes = SolarIcons.User,
                tag = "nav_menu_settings"
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isDemoMode) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .shadow(8.dp, RoundedCornerShape(100.dp)),
                    shape = RoundedCornerShape(100.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TallyOrange)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.demoLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianInk,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = s.demoSafePreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .testTag("demo_turn_off_button")
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(100.dp))
                                .background(PrimaryButtonDark)
                                .clickable { onTurnOffDemo() }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = s.turnOff,
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // White Capsule Floating Bottom Navigation Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(100.dp)),
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEach { item ->
                        val selected = currentScreen == item.screen
                        val circleBg by animateColorAsState(
                            targetValue = if (selected) ObsidianInk else Color.Transparent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dock_circle_bg_${item.screen}"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (selected) Color.White else Color(0xFF7D7D84),
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dock_icon_tint_${item.screen}"
                        )

                        Box(
                            modifier = Modifier
                                .testTag(item.tag)
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(circleBg)
                                .clickable {
                                    if (openMenu != OpenDockMenu.NONE) {
                                        onOpenMenuChange(OpenDockMenu.NONE)
                                    }
                                    onNavigate(item.screen)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            SolarIcon(
                                iconRes = item.iconRes,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionsSheetContent(
    onSelectAction: (ActiveSheet) -> Unit,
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
            Text(
                text = if (isId) "Aksi Cepat" else "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk
            )
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.size(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                QuickActionRow(
                    SolarIcons.Transfer,
                    if (isId) "Tambah Transaksi" else "Add Transaction",
                    if (isId) "Catat pengeluaran, pemasukan, atau pindah saldo" else "Record expense, income, or self-transfer",
                    "plus_add_tx"
                ) {
                    onSelectAction(ActiveSheet.AddTransaction())
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(
                    SolarIcons.ChatMoney,
                    if (isId) "Catat Lewat Teks" else "Quick Text Log",
                    if (isId) "Ketik natural misal 'Kopi 25rb'" else "Type naturally e.g. 'Coffee 25k'",
                    "plus_log_chat"
                ) {
                    onSelectAction(ActiveSheet.QuickLogChat)
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(
                    SolarIcons.BillList,
                    if (isId) "Scan Struk (AI)" else "Scan Receipt (AI)",
                    if (isId) "Ekstrak draft dari foto struk belanja" else "Extract draft from receipt photo",
                    "plus_scan_receipt"
                ) {
                    onSelectAction(ActiveSheet.ScanReceipt)
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(
                    SolarIcons.Card,
                    if (isId) "Tambah Kartu / E-Wallet" else "Add Card / E-Wallet",
                    if (isId) "Debit, kredit, e-wallet, atau PayLater" else "Debit, credit, e-wallet, or PayLater",
                    "plus_add_card"
                ) {
                    onSelectAction(ActiveSheet.AddCard())
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(
                    SolarIcons.Banknote,
                    if (isId) "Tambah Dompet Tunai" else "Add Cash Wallet",
                    if (isId) "Pantau uang tunai fisik" else "Track physical cash balance",
                    "plus_add_cash"
                ) {
                    onSelectAction(ActiveSheet.AddCash)
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(
                    SolarIcons.CalendarMark,
                    if (isId) "Tambah Tagihan" else "Add Bill",
                    if (isId) "Tagihan bulanan dengan reset otomatis" else "Monthly bills with auto-reset",
                    "plus_add_bill"
                ) {
                    onSelectAction(ActiveSheet.AddBill())
                }
            }
        }
        Spacer(Modifier.size(14.dp))
    }
}

@Composable
private fun QuickActionRow(
    @DrawableRes iconRes: Int,
    label: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(tag)
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SubtleSurface),
            contentAlignment = Alignment.Center
        ) {
            SolarIcon(
                iconRes = iconRes,
                contentDescription = label,
                tint = ObsidianInk,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianInk
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedInk
            )
        }
        SolarIcon(
            iconRes = SolarIcons.ChevronRight,
            contentDescription = null,
            tint = MutedInk,
            modifier = Modifier.size(18.dp)
        )
    }
}
