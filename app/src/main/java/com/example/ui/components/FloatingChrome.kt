package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.TallyCarbon
import com.example.ui.theme.TallyCardBorder
import com.example.ui.theme.TallyOrange
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.PrimaryScreen

enum class OpenDockMenu {
    NONE, LEFT_SECTIONS, PLUS_ACTIONS, RIGHT_UTILITY
}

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
    val leftIcon = when (currentScreen) {
        PrimaryScreen.HISTORY -> Icons.Rounded.ShoppingCart
        PrimaryScreen.BILLS -> Icons.Rounded.EventNote
        PrimaryScreen.ASSETS -> Icons.Rounded.Work
        else -> Icons.Rounded.CreditCard
    }
    val rightIcon = if (currentScreen == PrimaryScreen.SETTINGS) {
        Icons.Rounded.Settings
    } else {
        Icons.Rounded.GridView
    }
    val isLeftSectionActive = currentScreen in listOf(
        PrimaryScreen.WALLET,
        PrimaryScreen.HISTORY,
        PrimaryScreen.BILLS,
        PrimaryScreen.ASSETS
    )
    val isRightUtilityActive = currentScreen in listOf(
        PrimaryScreen.OVERVIEW,
        PrimaryScreen.SETTINGS
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Scrim when any dock menu is expanded
        AnimatedVisibility(
            visible = openMenu != OpenDockMenu.NONE,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.14f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onOpenMenuChange(OpenDockMenu.NONE) }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Left Speed-Dial Menu (Assets, Bills, History, Wallet)
            AnimatedVisibility(
                visible = openMenu == OpenDockMenu.LEFT_SECTIONS,
                enter = fadeIn() + slideInVertically(spring()) { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Column(
                    modifier = Modifier
                        .padding(bottom = 14.dp)
                        .width(220.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    SpeedDialRow(
                        icon = Icons.Rounded.Work,
                        label = "Assets",
                        isSelected = currentScreen == PrimaryScreen.ASSETS,
                        tag = "nav_menu_assets",
                        onClick = {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onNavigate(PrimaryScreen.ASSETS)
                        }
                    )
                    SpeedDialRow(
                        icon = Icons.Rounded.EventNote,
                        label = "Bills",
                        isSelected = currentScreen == PrimaryScreen.BILLS,
                        tag = "nav_menu_bills",
                        onClick = {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onNavigate(PrimaryScreen.BILLS)
                        }
                    )
                    SpeedDialRow(
                        icon = Icons.Rounded.ShoppingCart,
                        label = "History",
                        isSelected = currentScreen == PrimaryScreen.HISTORY,
                        tag = "nav_menu_history",
                        onClick = {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onNavigate(PrimaryScreen.HISTORY)
                        }
                    )
                    SpeedDialRow(
                        icon = Icons.Rounded.CreditCard,
                        label = "Wallet",
                        isSelected = currentScreen == PrimaryScreen.WALLET,
                        tag = "nav_menu_wallet",
                        onClick = {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onNavigate(PrimaryScreen.WALLET)
                        }
                    )
                }
            }

            // Center Plus Action Card Menu
            AnimatedVisibility(
                visible = openMenu == OpenDockMenu.PLUS_ACTIONS,
                enter = fadeIn() + scaleIn(spring(), initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.92f)
            ) {
                Surface(
                    modifier = Modifier
                        .padding(bottom = 14.dp)
                        .width(248.dp)
                        .shadow(16.dp, RoundedCornerShape(26.dp)),
                    shape = RoundedCornerShape(26.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        PlusActionRow(Icons.Rounded.SwapVert, "Add Transaction", "plus_add_tx") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.AddTransaction())
                        }
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                        PlusActionRow(Icons.Rounded.ChatBubbleOutline, "Log by Chat", "plus_log_chat") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.QuickLogChat)
                        }
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                        PlusActionRow(Icons.Rounded.ReceiptLong, "Scan Receipt", "plus_scan_receipt") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.ScanReceipt)
                        }
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                        PlusActionRow(Icons.Rounded.CreditCard, "Add Card", "plus_add_card") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.AddCard())
                        }
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                        PlusActionRow(Icons.Rounded.Payments, "Add Cash", "plus_add_cash") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.AddCash)
                        }
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                        PlusActionRow(Icons.Rounded.EventNote, "Add Bill", "plus_add_bill") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.AddBill())
                        }
                        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(horizontal = 18.dp))
                        PlusActionRow(Icons.Rounded.Work, "Add Asset", "plus_add_asset") {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onOpenAction(ActiveSheet.AddAsset())
                        }
                    }
                }
            }

            // Right Speed-Dial Menu (Settings, Overview)
            AnimatedVisibility(
                visible = openMenu == OpenDockMenu.RIGHT_UTILITY,
                enter = fadeIn() + slideInVertically(spring()) { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Column(
                    modifier = Modifier
                        .padding(bottom = 14.dp)
                        .width(220.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    SpeedDialRowRight(
                        label = "Settings",
                        icon = Icons.Rounded.Settings,
                        isSelected = currentScreen == PrimaryScreen.SETTINGS,
                        tag = "nav_menu_settings",
                        onClick = {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onNavigate(PrimaryScreen.SETTINGS)
                        }
                    )
                    SpeedDialRowRight(
                        label = "Overview",
                        icon = Icons.Rounded.GridView,
                        isSelected = currentScreen == PrimaryScreen.OVERVIEW,
                        tag = "nav_menu_overview",
                        onClick = {
                            onOpenMenuChange(OpenDockMenu.NONE)
                            onNavigate(PrimaryScreen.OVERVIEW)
                        }
                    )
                }
            }

            // Demo Data floating pill banner (Tally palette)
            if (isDemoMode && openMenu == OpenDockMenu.NONE) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .shadow(10.dp, RoundedCornerShape(100.dp)),
                    shape = RoundedCornerShape(100.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, TallyCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = TallyOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Demo Data",
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianInk,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = " · Your data is safe",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                        }
                        Box(
                            modifier = Modifier
                                .testTag("demo_turn_off_button")
                                .clip(RoundedCornerShape(100.dp))
                                .background(PrimaryButtonDark)
                                .clickable { onTurnOffDemo() }
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = "Turn off",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Tally-Style Carbon Black Floating Pill Dock with Signal Orange Center Action
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = TallyCarbon,
                shadowElevation = 16.dp,
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TallyDockSideButton(
                        icon = if (openMenu == OpenDockMenu.LEFT_SECTIONS) Icons.Rounded.Close else leftIcon,
                        contentDescription = "Sections menu",
                        isActive = isLeftSectionActive || openMenu == OpenDockMenu.LEFT_SECTIONS,
                        tag = "dock_sections_button",
                        onClick = {
                            onOpenMenuChange(
                                if (openMenu == OpenDockMenu.LEFT_SECTIONS) OpenDockMenu.NONE
                                else OpenDockMenu.LEFT_SECTIONS
                            )
                        }
                    )

                    // Signature Signal-Orange Center Plus Action Circle
                    Surface(
                        modifier = Modifier
                            .testTag("dock_plus_button")
                            .size(56.dp),
                        shape = CircleShape,
                        color = TallyOrange,
                        onClick = {
                            onOpenMenuChange(
                                if (openMenu == OpenDockMenu.PLUS_ACTIONS) OpenDockMenu.NONE
                                else OpenDockMenu.PLUS_ACTIONS
                            )
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (openMenu == OpenDockMenu.PLUS_ACTIONS) Icons.Rounded.Close else Icons.Rounded.Add,
                                contentDescription = "Quick add menu",
                                tint = Color.White,
                                modifier = Modifier.size(27.dp)
                            )
                        }
                    }

                    TallyDockSideButton(
                        icon = if (openMenu == OpenDockMenu.RIGHT_UTILITY) Icons.Rounded.Close else rightIcon,
                        contentDescription = "Overview and settings menu",
                        isActive = isRightUtilityActive || openMenu == OpenDockMenu.RIGHT_UTILITY,
                        tag = "dock_utility_button",
                        onClick = {
                            onOpenMenuChange(
                                if (openMenu == OpenDockMenu.RIGHT_UTILITY) OpenDockMenu.NONE
                                else OpenDockMenu.RIGHT_UTILITY
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TallyDockSideButton(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(tag)
            .size(52.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) Color.White else Color.White.copy(alpha = 0.55f),
                modifier = Modifier.size(23.dp)
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (isActive) TallyOrange else Color.Transparent)
            )
        }
    }
}

@Composable
private fun SpeedDialRow(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .testTag(tag)
            .clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier
                .size(50.dp)
                .shadow(8.dp, CircleShape),
            shape = CircleShape,
            color = if (isSelected) TallyOrange else TallyCarbon
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Surface(
            modifier = Modifier.shadow(6.dp, RoundedCornerShape(100.dp)),
            shape = RoundedCornerShape(100.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, TallyCardBorder)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun SpeedDialRowRight(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .testTag(tag)
            .clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.shadow(6.dp, RoundedCornerShape(100.dp)),
            shape = RoundedCornerShape(100.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, TallyCardBorder)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
        Surface(
            modifier = Modifier
                .size(50.dp)
                .shadow(8.dp, CircleShape),
            shape = CircleShape,
            color = if (isSelected) TallyOrange else TallyCarbon
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PlusActionRow(
    icon: ImageVector,
    label: String,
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
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = ObsidianInk,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = ObsidianInk
        )
    }
}
