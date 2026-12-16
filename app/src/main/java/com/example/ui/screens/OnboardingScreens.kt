package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BillEntity
import com.example.data.local.CardEntity
import com.example.ui.components.CardColorSwatch
import com.example.ui.components.WorthfulCardFace
import com.example.ui.components.currencySymbol
import com.example.ui.components.formatNumber
import com.example.ui.components.formatOrdinal
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositivePillBg
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthWelcomeScreen(
    onAuthCompleted: (username: String, email: String) -> Unit
) {
    var showEmailSheet by remember { mutableStateOf(false) }
    var isLoginMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))

        // Worthful Mascot Icon (matches screenshot 001)
        Image(
            painter = painterResource(id = R.drawable.ic_worthful_launcher_1797259466452),
            contentDescription = "Worthful icon",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(88.dp)
                .shadow(14.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
        )

        Spacer(Modifier.height(22.dp))

        Text(
            text = "Create your account",
            style = MaterialTheme.typography.headlineLarge,
            color = ObsidianInk,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your money, in one place.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedInk,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.weight(1f))

        // Sign up with Apple-style dark pill
        Button(
            onClick = { onAuthCompleted("worthful_user", "apple@worthful.app") },
            modifier = Modifier
                .testTag("auth_apple_button")
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text(
                text = "Continue with Local Profile",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }

        Spacer(Modifier.height(10.dp))

        // Sign up with Google-style outlined white pill
        OutlinedButton(
            onClick = { onAuthCompleted("worthful_user", "google@worthful.app") },
            modifier = Modifier
                .testTag("auth_google_button")
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFD5D5DC))
        ) {
            Text(
                text = "G",
                color = Color(0xFF4285F4),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Sign up with Google",
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk
            )
        }

        Spacer(Modifier.height(10.dp))

        // Sign up with email
        OutlinedButton(
            onClick = {
                isLoginMode = false
                showEmailSheet = true
            },
            modifier = Modifier
                .testTag("auth_email_button")
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFD5D5DC))
        ) {
            Icon(
                imageVector = Icons.Rounded.Email,
                contentDescription = null,
                tint = ObsidianInk,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Sign up with email",
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Continue without an account",
            style = MaterialTheme.typography.titleSmall,
            color = MutedInk,
            modifier = Modifier
                .testTag("auth_guest_button")
                .clickable { onAuthCompleted("guest", "guest@worthful.app") }
                .padding(vertical = 8.dp, horizontal = 12.dp)
        )

        HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
            Text(
                text = "Log in",
                style = MaterialTheme.typography.titleSmall,
                color = ObsidianInk,
                modifier = Modifier.clickable {
                    isLoginMode = true
                    showEmailSheet = true
                }
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "By continuing, you agree to the Terms and Privacy Policy.",
            style = MaterialTheme.typography.bodySmall,
            color = SubtleInk,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
    }

    if (showEmailSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEmailSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CanvasBackground,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            EmailSignUpSheetContent(
                isLogin = isLoginMode,
                onToggleMode = { isLoginMode = !isLoginMode },
                onClose = { showEmailSheet = false },
                onSubmit = { username, email ->
                    showEmailSheet = false
                    onAuthCompleted(username, email)
                }
            )
        }
    }
}

@Composable
private fun EmailSignUpSheetContent(
    isLogin: Boolean,
    onToggleMode: () -> Unit,
    onClose: () -> Unit,
    onSubmit: (username: String, email: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val emailValid = email.contains("@") && email.contains(".")
    val usernameValid = isLogin || username.matches(Regex("^[a-zA-Z0-9_-]{3,20}$"))
    val passwordValid = password.length >= 8
    val canSubmit = emailValid && usernameValid && passwordValid

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                onClick = onClose,
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterStart)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ObsidianInk)
                }
            }
            Text(
                text = if (isLogin) "Log in with email" else "Sign up with email",
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Email", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                BasicTextField(
                    value = email,
                    onValueChange = { email = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .testTag("signup_email_input")
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    decorationBox = { inner ->
                        if (email.isEmpty()) Text("you@email.com", color = SubtleInk)
                        inner()
                    }
                )
                HorizontalDivider(color = HairlineDivider)

                if (!isLogin) {
                    Spacer(Modifier.height(10.dp))
                    Text("Username", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                    BasicTextField(
                        value = username,
                        onValueChange = { username = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                        modifier = Modifier
                            .testTag("signup_username_input")
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        decorationBox = { inner ->
                            if (username.isEmpty()) Text("yourname", color = SubtleInk)
                            inner()
                        }
                    )
                    HorizontalDivider(color = HairlineDivider)
                }

                Spacer(Modifier.height(10.dp))
                Text("Password", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicTextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                        modifier = Modifier
                            .testTag("signup_password_input")
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        decorationBox = { inner ->
                            if (password.isEmpty()) Text("••••••••", color = SubtleInk)
                            inner()
                        }
                    )
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle password",
                            tint = MutedInk
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        ValidationHintRow("Email", "you@email.com", emailValid)
        if (!isLogin) {
            ValidationHintRow("Username", "3–20 characters: a–z, 0–9, - or _", usernameValid)
        }
        ValidationHintRow("Password", "At least 8 characters", passwordValid)

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                val resolvedName = if (username.isNotBlank()) username else email.substringBefore("@")
                onSubmit(resolvedName, email)
            },
            enabled = canSubmit,
            modifier = Modifier
                .testTag("signup_submit_button")
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryButtonDark,
                disabledContainerColor = Color(0xFFDCDCE0)
            )
        ) {
            Text(
                text = if (isLogin) "Log in" else "Create account",
                style = MaterialTheme.typography.titleMedium,
                color = if (canSubmit) Color.White else MutedInk
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isLogin) "New to Worthful? " else "Already have an account? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk
            )
            Text(
                text = if (isLogin) "Sign up" else "Log in",
                style = MaterialTheme.typography.titleSmall,
                color = ObsidianInk,
                modifier = Modifier.clickable { onToggleMode() }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ValidationHintRow(label: String, hint: String, valid: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        Icon(
            imageVector = if (valid) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (valid) PositiveGreen else SubtleInk,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
        Text(" · $hint", style = MaterialTheme.typography.bodySmall, color = MutedInk)
    }
}

// ============================================================
// Onboarding 5-Step Setup Flow (Screenshots 003 - 013)
// ============================================================

private data class OnboardingBillOption(
    val name: String,
    val icon: ImageVector,
    val iconKey: String,
    val defaultDay: Int,
    val category: String
)

private val presetBillOptions = listOf(
    OnboardingBillOption("Electricity", Icons.Rounded.Bolt, "bolt", 5, "Household"),
    OnboardingBillOption("Internet", Icons.Rounded.Wifi, "wifi", 12, "Internet"),
    OnboardingBillOption("Phone", Icons.Rounded.PhoneAndroid, "phone", 15, "Internet"),
    OnboardingBillOption("Rent", Icons.Rounded.Home, "home", 1, "Household"),
    OnboardingBillOption("Streaming", Icons.Rounded.Tv, "tv", 25, "Subscriptions"),
    OnboardingBillOption("Music", Icons.Rounded.MusicNote, "music", 26, "Subscriptions"),
    OnboardingBillOption("Insurance", Icons.Rounded.MedicalServices, "health", 18, "Health"),
    OnboardingBillOption("Gym", Icons.Rounded.FitnessCenter, "gym", 10, "Health")
)

private val setupCardDesignPresets = listOf(
    "MIDNIGHT" to Color(0xFF1F2A3E),
    "GRAPHITE" to Color(0xFF28292D),
    "BRONZE" to Color(0xFF3E342D),
    "AMEX_BLUE" to Color(0xFF1E3A5F),
    "OBSIDIAN" to Color(0xFF121316)
)

@Composable
fun OnboardingFlowScreen(
    onStartDemoData: () -> Unit,
    onFinishSetup: (
        currency: String,
        initialCard: CardEntity?,
        initialBills: List<BillEntity>,
        reminderDays: Int,
        remindersEnabled: Boolean,
        loggingMode: String
    ) -> Unit
) {
    // Steps: 0=Welcome, 1=Currency, 2=Add Card, 3=Pick Bills, 4=Bill Amounts, 5=Reminders, 6=Logging Mode, 7=All Set
    var step by remember { mutableIntStateOf(0) }

    var selectedCurrency by remember { mutableStateOf("IDR") }
    var cardType by remember { mutableStateOf("DEBIT") }
    var cardName by remember { mutableStateOf("") }
    var cardBalanceText by remember { mutableStateOf("") }
    var selectedDesignIndex by remember { mutableIntStateOf(0) }

    val selectedBillNames = remember { mutableStateListOf<String>() }
    val billAmounts = remember { mutableStateMapOf<String, String>() }
    val billDueDays = remember {
        mutableStateMapOf<String, Int>().apply {
            presetBillOptions.forEach { put(it.name, it.defaultDay) }
        }
    }

    var reminderDays by remember { mutableIntStateOf(3) }
    var remindersEnabled by remember { mutableStateOf(false) }
    var loggingMode by remember { mutableStateOf("MANUAL") }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        remindersEnabled = granted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        step = 6
    }

    val previewCard = CardEntity(
        bankName = cardName.ifBlank { "Your bank" },
        cardType = cardType,
        currency = selectedCurrency,
        balanceOrLimit = cardBalanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
        designPreset = setupCardDesignPresets[selectedDesignIndex].first,
        accentHex = setupCardDesignPresets[selectedDesignIndex].second.toArgb().toLong() and 0xFFFFFFFFL
    )

    val finishAll = {
        val cardToSave = if (cardName.isNotBlank() || previewCard.balanceOrLimit > 0L) {
            previewCard
        } else null

        val billsToSave = selectedBillNames.mapNotNull { bName ->
            val opt = presetBillOptions.find { it.name == bName } ?: return@mapNotNull null
            BillEntity(
                name = opt.name,
                amount = billAmounts[bName]?.filter { it.isDigit() }?.toLongOrNull() ?: 0L,
                currency = selectedCurrency,
                dueDay = billDueDays[bName] ?: opt.defaultDay,
                category = opt.category,
                iconKey = opt.iconKey,
                colorHex = 0xFF2B6CB0
            )
        }
        onFinishSetup(
            selectedCurrency,
            cardToSave,
            billsToSave,
            reminderDays,
            remindersEnabled,
            loggingMode
        )
    }

    if (step == 0) {
        OnboardingWelcomeHero(
            onSkip = finishAll,
            onSetUpWallet = { step = 1 },
            onLookAroundDemo = onStartDemoData
        )
        return
    }

    val progressSegment = when (step) {
        1 -> 1
        2 -> 2
        3, 4 -> 3
        5 -> 4
        else -> 5
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Progress Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step < 7) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    onClick = { step = (step - 1).coerceAtLeast(0) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Back", tint = ObsidianInk)
                    }
                }
                Spacer(Modifier.width(12.dp))
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 1..5) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (i <= progressSegment) ObsidianInk else Color(0xFFD2D2D8))
                    )
                }
            }

            if (step < 7) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.titleSmall,
                    color = MutedInk,
                    modifier = Modifier
                        .testTag("onboarding_skip_button")
                        .clickable { finishAll() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        // Top Live Card Preview Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box {
                    OnboardingMiniCardPreview(
                        card = previewCard,
                        currency = selectedCurrency
                    )
                    if (step == 7) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 10.dp, y = 10.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(PositiveGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Dynamic preview widgets beneath card for Steps 3, 5, 6
                if (step == 3) {
                    Spacer(Modifier.height(16.dp))
                    if (selectedBillNames.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .border(1.dp, Color(0xFFD5D5DC), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Bills you pick show up here", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedBillNames.take(2).forEach { name ->
                                val opt = presetBillOptions.first { it.name == name }
                                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(opt.icon, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Text(name, style = MaterialTheme.typography.titleSmall, color = ObsidianInk, modifier = Modifier.weight(1f))
                                        Text("Due on the ${formatOrdinal(billDueDays[name] ?: opt.defaultDay)}", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                    }
                                }
                            }
                            Text(
                                text = "${selectedBillNames.size} bill${if (selectedBillNames.size > 1) "s" else ""} a month",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                        }
                    }
                } else if (step == 5) {
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_worthful_launcher_1797259466452),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Worthful", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                                    Text("9:00 AM", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                }
                                val sampleBill = selectedBillNames.firstOrNull() ?: "Electricity"
                                val daysLabel = when (reminderDays) {
                                    1 -> "tomorrow"
                                    7 -> "in a week"
                                    else -> "in 3 days"
                                }
                                Text("$sampleBill is due $daysLabel.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                    }
                } else if (step == 6) {
                    Spacer(Modifier.height(14.dp))
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF28B446)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Your bank", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                                Text("Card purchase of 54,000 at SUPERMARKET.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_worthful_launcher_1797259466452),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Worthful", style = MaterialTheme.typography.labelLarge, color = ObsidianInk)
                                Text("Logged: Foods -54,000, from your bank message.", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sheet White Card Area
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 22.dp)
            ) {
                when (step) {
                    1 -> {
                        var moreExpanded by remember { mutableStateOf(false) }
                        Text("Which currency do you count in?", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Totals show in this currency. Add others anytime.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("IDR", "USD", "EUR").forEach { code ->
                                val selected = selectedCurrency == code
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (selected) ObsidianInk else Color.White,
                                    border = if (selected) null else BorderStroke(1.dp, HairlineDivider),
                                    onClick = { selectedCurrency = code }
                                ) {
                                    Text(
                                        text = "${currencySymbol(code)} $code",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) Color.White else ObsidianInk,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                            Box {
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (selectedCurrency !in listOf("IDR", "USD", "EUR")) ObsidianInk else Color.White,
                                    border = BorderStroke(1.dp, HairlineDivider),
                                    onClick = { moreExpanded = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (selectedCurrency !in listOf("IDR", "USD", "EUR")) selectedCurrency else "More",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selectedCurrency !in listOf("IDR", "USD", "EUR")) Color.White else ObsidianInk
                                        )
                                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                                DropdownMenu(expanded = moreExpanded, onDismissRequest = { moreExpanded = false }) {
                                    listOf("SGD", "JPY", "GBP", "MYR", "AUD").forEach { code ->
                                        DropdownMenuItem(
                                            text = { Text("${currencySymbol(code)} $code") },
                                            onClick = {
                                                selectedCurrency = code
                                                moreExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        PrimaryPillButton("Next", "onboarding_next_1") { step = 2 }
                    }

                    2 -> {
                        Text("Add the card you use most", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Bank and balance are enough for now.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("CREDIT" to "Credit", "DEBIT" to "Debit", "PAYLATER" to "PayLater", "CASH" to "Cash").forEach { (key, label) ->
                                val active = cardType == key
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (active) ObsidianInk else Color.White,
                                    border = if (active) null else BorderStroke(1.dp, HairlineDivider),
                                    onClick = { cardType = key }
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else ObsidianInk,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Name", style = MaterialTheme.typography.labelMedium, color = ObsidianInk)
                        Spacer(Modifier.height(6.dp))
                        SoftInputField(
                            value = cardName,
                            onValueChange = { cardName = it },
                            placeholder = "Bank or card name",
                            tag = "onboarding_card_name"
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(if (cardType == "CREDIT") "Credit limit" else "Balance", style = MaterialTheme.typography.labelMedium, color = ObsidianInk)
                        Spacer(Modifier.height(6.dp))
                        SoftInputField(
                            value = cardBalanceText,
                            onValueChange = { cardBalanceText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "${currencySymbol(selectedCurrency)} 0",
                            keyboardType = KeyboardType.Number,
                            tag = "onboarding_card_balance"
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Card design", style = MaterialTheme.typography.labelLarge, color = MutedInk)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                setupCardDesignPresets.forEachIndexed { idx, (_, color) ->
                                    Box(modifier = Modifier.clickable { selectedDesignIndex = idx }) {
                                        CardColorSwatch(color = color, selected = selectedDesignIndex == idx, size = 28.dp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        PrimaryPillButton(
                            text = if (cardName.isNotBlank()) "Add card" else "Continue",
                            tag = "onboarding_add_card"
                        ) { step = 3 }
                    }

                    3 -> {
                        Text("What do you pay every month?", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Pick a few. Worthful reminds you before each one.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            presetBillOptions.chunked(4).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { opt ->
                                        val selected = opt.name in selectedBillNames
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (selected) Color.White else SubtleSurface)
                                                .border(
                                                    width = if (selected) 1.5.dp else 0.dp,
                                                    color = if (selected) ObsidianInk else Color.Transparent,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    if (selected) selectedBillNames.remove(opt.name)
                                                    else selectedBillNames.add(opt.name)
                                                }
                                                .padding(vertical = 14.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = ObsidianInk,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(16.dp)
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(opt.icon, contentDescription = opt.name, tint = ObsidianInk, modifier = Modifier.size(22.dp))
                                                Spacer(Modifier.height(6.dp))
                                                Text(opt.name, style = MaterialTheme.typography.labelSmall, color = ObsidianInk, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        PrimaryPillButton(
                            text = if (selectedBillNames.isEmpty()) "Add bills" else "Add ${selectedBillNames.size} bill${if (selectedBillNames.size > 1) "s" else ""}",
                            tag = "onboarding_add_bills",
                            enabled = selectedBillNames.isNotEmpty()
                        ) { step = 4 }
                        if (selectedBillNames.isEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Skip bills",
                                style = MaterialTheme.typography.titleSmall,
                                color = MutedInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { step = 5 }
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }

                    4 -> {
                        Text("How much is each one?", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Roughly is fine. Set the day it's due.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(14.dp))
                        selectedBillNames.forEach { bName ->
                            val opt = presetBillOptions.first { it.name == bName }
                            var dayMenuOpen by remember { mutableStateOf(false) }
                            val dueDay = billDueDays[bName] ?: opt.defaultDay
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SubtleSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(opt.icon, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bName, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                                    Box {
                                        Text(
                                            text = "Due on the ${formatOrdinal(dueDay)} ↕",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedInk,
                                            modifier = Modifier.clickable { dayMenuOpen = true }
                                        )
                                        DropdownMenu(expanded = dayMenuOpen, onDismissRequest = { dayMenuOpen = false }) {
                                            listOf(1, 5, 10, 12, 15, 20, 25, 28).forEach { d ->
                                                DropdownMenuItem(
                                                    text = { Text("Due on the ${formatOrdinal(d)}") },
                                                    onClick = {
                                                        billDueDays[bName] = d
                                                        dayMenuOpen = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(128.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SubtleSurface)
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(currencySymbol(selectedCurrency), color = MutedInk, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.width(6.dp))
                                        BasicTextField(
                                            value = billAmounts[bName] ?: "",
                                            onValueChange = { billAmounts[bName] = it.filter { ch -> ch.isDigit() } },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            textStyle = MaterialTheme.typography.titleSmall.copy(color = ObsidianInk, textAlign = TextAlign.End),
                                            modifier = Modifier.fillMaxWidth(),
                                            decorationBox = { inner ->
                                                if ((billAmounts[bName] ?: "").isEmpty()) {
                                                    Text("0", color = SubtleInk, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                                }
                                                inner()
                                            }
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = HairlineDivider)
                        }
                        Spacer(Modifier.height(16.dp))
                        PrimaryPillButton("Next", "onboarding_bills_next") { step = 5 }
                    }

                    5 -> {
                        Text("When should we remind you?", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("One reminder before each bill is due.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(14.dp))
                        listOf(
                            1 to "The day before",
                            3 to "3 days before",
                            7 to "A week before"
                        ).forEach { (days, label) ->
                            val selected = reminderDays == days
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SubtleSurface,
                                border = if (selected) BorderStroke(1.5.dp, ObsidianInk) else null,
                                onClick = { reminderDays = days },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (selected) ObsidianInk else MutedInk
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(label, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        PrimaryPillButton("Turn on reminders", "onboarding_reminders_on") {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                remindersEnabled = true
                                step = 6
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Not now",
                            style = MaterialTheme.typography.titleSmall,
                            color = MutedInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    remindersEnabled = false
                                    step = 6
                                }
                                .padding(vertical = 8.dp)
                        )
                    }

                    6 -> {
                        Text("How do you want to log spending?", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("You can switch anytime in Settings.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(14.dp))

                        LoggingChoiceCard(
                            icon = Icons.Rounded.ChatBubbleOutline,
                            title = "From bank messages",
                            badge = "Premium",
                            subtitle = "Bank alerts and receipts become transactions.",
                            selected = loggingMode == "BANK_MESSAGES",
                            onClick = { loggingMode = "BANK_MESSAGES" }
                        )
                        Spacer(Modifier.height(10.dp))
                        LoggingChoiceCard(
                            icon = Icons.Rounded.Add,
                            title = "I'll add them",
                            badge = null,
                            subtitle = "Pull down on Spending, or tap +.",
                            selected = loggingMode == "MANUAL",
                            onClick = { loggingMode = "MANUAL" }
                        )
                        Spacer(Modifier.height(18.dp))
                        PrimaryPillButton("Continue", "onboarding_logging_continue") { step = 7 }
                    }

                    7 -> {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = PositivePillBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = PositiveGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Your Premium trial is on", style = MaterialTheme.typography.labelLarge, color = PositiveGreen)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("You're all set", style = MaterialTheme.typography.headlineMedium, color = ObsidianInk)
                        Spacer(Modifier.height(4.dp))
                        Text("Change any of this later in Settings.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        Spacer(Modifier.height(16.dp))

                        SummaryRowItem(
                            icon = Icons.Rounded.CreditCard,
                            label = previewCard.bankName,
                            value = formatNumber(previewCard.balanceOrLimit)
                        )
                        HorizontalDivider(color = HairlineDivider)
                        val totalBillSum = selectedBillNames.sumOf { billAmounts[it]?.filter { c -> c.isDigit() }?.toLongOrNull() ?: 0L }
                        SummaryRowItem(
                            icon = Icons.Rounded.DateRange,
                            label = "${selectedBillNames.size} bills a month",
                            value = formatNumber(totalBillSum)
                        )
                        HorizontalDivider(color = HairlineDivider)
                        SummaryRowItem(
                            icon = Icons.Rounded.Notifications,
                            label = "Reminders",
                            value = if (remindersEnabled) "$reminderDays days before" else "Off"
                        )
                        HorizontalDivider(color = HairlineDivider)
                        SummaryRowItem(
                            icon = Icons.Rounded.ChatBubbleOutline,
                            label = "Logging",
                            value = if (loggingMode == "BANK_MESSAGES") "Bank alerts" else "By hand"
                        )

                        Spacer(Modifier.height(20.dp))
                        PrimaryPillButton("Open my Wallet", "onboarding_open_wallet") { finishAll() }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingWelcomeHero(
    onSkip: () -> Unit,
    onSetUpWallet: () -> Unit,
    onLookAroundDemo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.titleSmall,
                color = MutedInk,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable { onSkip() }
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.weight(1f))

        // Fanned Cards + Floating Pill Badges (matches screenshot 003)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Left tilted BCA Platinum card
            WorthfulCardFace(
                card = CardEntity(bankName = "BCA", productName = "Platinum Mastercard", cardType = "CREDIT", designPreset = "ID_BCA_PLATINUM"),
                height = 150.dp,
                showBalanceBadge = false,
                compactHeaderOnly = true,
                modifier = Modifier
                    .width(210.dp)
                    .offset(x = (-32).dp, y = 12.dp)
                    .rotate(-12f)
            )
            // Right tilted Jago Debit card
            WorthfulCardFace(
                card = CardEntity(bankName = "Jago", productName = "Debit", cardType = "DEBIT", designPreset = "ID_JAGO_DEBIT"),
                height = 150.dp,
                showBalanceBadge = false,
                compactHeaderOnly = true,
                modifier = Modifier
                    .width(210.dp)
                    .offset(x = 34.dp, y = 14.dp)
                    .rotate(10f)
            )
            // Front Mandiri Visa Platinum 2026 card
            WorthfulCardFace(
                card = CardEntity(bankName = "Mandiri", productName = "Visa Platinum (2026)", cardType = "CREDIT", designPreset = "ID_MANDIRI_PLATINUM"),
                height = 162.dp,
                showBalanceBadge = false,
                modifier = Modifier
                    .width(248.dp)
                    .shadow(18.dp, RoundedCornerShape(22.dp))
            )

            // Floating Electricity pill top-left
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 4.dp, y = 6.dp)
                    .shadow(10.dp, RoundedCornerShape(100.dp)),
                shape = RoundedCornerShape(100.dp),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.DateRange, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Electricity", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    Spacer(Modifier.width(6.dp))
                    Text("due in 3 days", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                }
            }

            // Floating Lunch pill bottom-right
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (-6).dp)
                    .shadow(10.dp, RoundedCornerShape(100.dp)),
                shape = RoundedCornerShape(100.dp),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lunch", style = MaterialTheme.typography.titleSmall, color = ObsidianInk)
                    Spacer(Modifier.width(8.dp))
                    Text("14", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "See all your money in\none place.",
            style = MaterialTheme.typography.displayMedium,
            color = ObsidianInk
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Cards, bills, spending and net worth. Set yours up in five quick steps.",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedInk
        )
        Spacer(Modifier.height(24.dp))

        PrimaryPillButton("Set up my wallet", "onboarding_start_setup", onClick = onSetUpWallet)
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = Color.White,
            onClick = onLookAroundDemo,
            modifier = Modifier
                .testTag("onboarding_demo_button")
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Look around with demo data", style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun OnboardingMiniCardPreview(card: CardEntity, currency: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(186.dp)
            .shadow(14.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Color(card.accentHex))
    ) {
        WorthfulCardFace(
            card = card,
            height = 186.dp,
            showBalanceBadge = false
        )
        // Overlay balance pill matching screenshot 004-008
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (card.balanceOrLimit == 0L) "${currencySymbol(currency)}0" else formatNumber(card.balanceOrLimit),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(3.dp))
            Text("Balance", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun LoggingChoiceCard(
    icon: ImageVector,
    title: String,
    badge: String?,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SubtleSurface,
        border = if (selected) BorderStroke(1.5.dp, ObsidianInk) else null,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = ObsidianInk)
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(PositivePillBg, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(badge, style = MaterialTheme.typography.labelSmall, color = PositiveGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedInk)
            }
        }
    }
}

@Composable
private fun SummaryRowItem(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SubtleSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = ObsidianInk, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = ObsidianInk, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SoftInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    tag: String = ""
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SubtleSurface)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
            decorationBox = { inner ->
                if (value.isEmpty()) Text(placeholder, color = SubtleInk, style = MaterialTheme.typography.bodyLarge)
                inner()
            }
        )
    }
}

@Composable
fun PrimaryPillButton(
    text: String,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .testTag(tag)
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(100.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryButtonDark,
            disabledContainerColor = Color(0xFFDCDCE0)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) Color.White else MutedInk
        )
    }
}
