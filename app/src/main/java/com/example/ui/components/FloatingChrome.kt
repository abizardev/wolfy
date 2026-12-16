package com.example.ui.components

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
import androidx.compose.foundation.layout.height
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
import com.example.ui.screens.SheetCircleIcon
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleSurface
import com.example.ui.theme.TallyCardBorder
import com.example.ui.theme.TallyOrange
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.PrimaryScreen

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
fun WorthfulFloatingDockOverlay(
    currentScreen: PrimaryScreen,
    isDemoMode: Boolean,
    openMenu: OpenDockMenu,
    onOpenMenuChange: (OpenDockMenu) -> Unit,
    onNavigate: (PrimaryScreen) -> Unit,
    onOpenAction: (ActiveSheet) -> Unit,
    onTurnOffDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 5-tab white capsule pill bar (Assets removed; Dashboard uses Home icon)
    val navItems = remember {
        listOf(
            DockNavItem(
                screen = PrimaryScreen.WALLET,
                label = "Home",
                iconRes = SolarIcons.Home,
                tag = "nav_menu_wallet"
            ),
            DockNavItem(
                screen = PrimaryScreen.HISTORY,
                label = "History",
                iconRes = SolarIcons.History,
                tag = "nav_menu_history"
            ),
            DockNavItem(
                screen = PrimaryScreen.OVERVIEW,
                label = "Overview",
                iconRes = SolarIcons.PieChart,
                tag = "nav_menu_overview"
            ),
            DockNavItem(
                screen = PrimaryScreen.BILLS,
                label = "Bills",
                iconRes = SolarIcons.Bill,
                tag = "nav_menu_bills"
            ),
            DockNavItem(
                screen = PrimaryScreen.SETTINGS,
                label = "Settings",
                iconRes = SolarIcons.Settings,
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
                                text = "Demo",
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianInk,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = " · Safe preview",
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
                                text = "Turn off",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // White Capsule Floating Bottom Navigation Bar (5 icons, active dark circle)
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
            SheetCircleIcon(SolarIcons.Close, "Close", Color.White, ObsidianInk, onClose)
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                QuickActionRow(SolarIcons.Transfer, "Add Transaction", "Record expense or income", "plus_add_tx") {
                    onSelectAction(ActiveSheet.AddTransaction())
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(SolarIcons.ChatMoney, "Log by Chat", "Type naturally to log spending", "plus_log_chat") {
                    onSelectAction(ActiveSheet.QuickLogChat)
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(SolarIcons.BillList, "Scan Receipt", "Extract receipt total & items", "plus_scan_receipt") {
                    onSelectAction(ActiveSheet.ScanReceipt)
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(SolarIcons.Card, "Add Card", "Credit, debit, e-wallet or PayLater", "plus_add_card") {
                    onSelectAction(ActiveSheet.AddCard())
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(SolarIcons.Banknote, "Add Cash", "Track physical cash wallet", "plus_add_cash") {
                    onSelectAction(ActiveSheet.AddCash)
                }
                HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                QuickActionRow(SolarIcons.CalendarMark, "Add Bill", "Track recurring monthly bills", "plus_add_bill") {
                    onSelectAction(ActiveSheet.AddBill())
                }
            }
        }
        Spacer(Modifier.height(14.dp))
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
