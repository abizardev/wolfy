package com.abizar.wolfy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abizar.wolfy.data.local.PinSecurityManager
import com.abizar.wolfy.ui.components.SolarIcon
import com.abizar.wolfy.ui.components.SolarIcons
import com.abizar.wolfy.ui.components.WolfyIphonePinPad
import com.abizar.wolfy.ui.theme.CanvasBackground
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.NegativeRed
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleInk
import com.abizar.wolfy.ui.theme.SubtleSurface
import com.abizar.wolfy.ui.theme.TallyCardBorder
import com.abizar.wolfy.ui.theme.TallyOrange
import com.abizar.wolfy.ui.viewmodel.CloudAuthState
import kotlinx.coroutines.delay

/**
 * Single clean welcome screen for Wolfy (replaces the old 5-step onboarding wizard).
 * Supports ID/EN language toggle, Supabase email+password login/signup, Offline mode, and safe Demo Preview.
 */
@Composable
fun AuthWelcomeScreen(
    language: String,
    cloudAuthState: CloudAuthState,
    onChangeLanguage: (String) -> Unit,
    onSignInCloud: (email: String, password: String) -> Unit,
    onSignUpCloud: (email: String, password: String) -> Unit,
    onContinueOffline: (username: String, email: String) -> Unit,
    onStartDemo: () -> Unit
) {
    val s = LocalWolfyStrings.current
    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Brand Row + Language Pill (ID | EN)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryButtonDark,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "W",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Wolfy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianInk
                )
            }

            // ID | EN pill
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TallyCardBorder)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    listOf("id" to "ID", "en" to "EN").forEach { (code, label) ->
                        val active = language == code
                        Box(
                            modifier = Modifier
                                .testTag("welcome_lang_$code")
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (active) PrimaryButtonDark else Color.Transparent)
                                .clickable { onChangeLanguage(code) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MutedInk
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Clean Dot-Matrix Hero Card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = BorderStroke(1.dp, TallyCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cols = 16
                        val rows = 6
                        val dx = size.width / (cols - 1).coerceAtLeast(1)
                        val dy = size.height / (rows - 1).coerceAtLeast(1)
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val highlight = (r in 1..4 && c in 4..6) || (r in 1..4 && c in 9..11)
                                drawCircle(
                                    color = when {
                                        highlight && c >= 9 -> TallyOrange
                                        highlight -> ObsidianInk
                                        else -> Color(0xFFE4E4E0)
                                    },
                                    radius = if (highlight) 4.8.dp.toPx() else 2.2.dp.toPx(),
                                    center = Offset(c * dx, r * dy)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.welcomeTagline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ObsidianInk,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (s.langCode == "id") {
                        "Pantau saldo, notifikasi bank, dan scan struk tanpa ribet."
                    } else {
                        "Track balances, bank notifications, and receipt drafts effortlessly."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Cloud Auth Card (Sign In / Sign Up)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, TallyCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Mode switch tabs
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = SubtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(false to s.signIn, true to s.signUp).forEach { (mode, label) ->
                            val selected = isSignUpMode == mode
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(if (selected) PrimaryButtonDark else Color.Transparent)
                                    .clickable {
                                        isSignUpMode = mode
                                        localError = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MutedInk
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CanvasBackground.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolarIcon(SolarIcons.Letter, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = email,
                            onValueChange = { email = it; localError = null },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                            modifier = Modifier
                                .testTag("auth_email_input")
                                .weight(1f),
                            decorationBox = { inner ->
                                Box {
                                    if (email.isEmpty()) Text(s.emailPlaceholder, color = SubtleInk, style = MaterialTheme.typography.bodyLarge)
                                    inner()
                                }
                            }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CanvasBackground.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolarIcon(SolarIcons.Lock, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = password,
                            onValueChange = { password = it; localError = null },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                            modifier = Modifier
                                .testTag("auth_password_input")
                                .weight(1f),
                            decorationBox = { inner ->
                                Box {
                                    if (password.isEmpty()) Text(s.passwordPlaceholder, color = SubtleInk, style = MaterialTheme.typography.bodyLarge)
                                    inner()
                                }
                            }
                        )
                    }
                }

                val errMsg = localError ?: cloudAuthState.errorMessage
                if (!errMsg.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.labelMedium,
                        color = NegativeRed
                    )
                }

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        val trimmedEmail = email.trim()
                        when {
                            trimmedEmail.isBlank() || !trimmedEmail.contains("@") -> {
                                localError = if (s.langCode == "id") "Masukkan email yang valid." else "Enter a valid email."
                            }
                            password.length < 6 -> {
                                localError = if (s.langCode == "id") "Kata sandi minimal 6 karakter." else "Password must be at least 6 characters."
                            }
                            isSignUpMode -> onSignUpCloud(trimmedEmail, password)
                            else -> onSignInCloud(trimmedEmail, password)
                        }
                    },
                    enabled = !cloudAuthState.isBusy,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonDark),
                    modifier = Modifier
                        .testTag("auth_cloud_submit_button")
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (cloudAuthState.isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (isSignUpMode) s.signUp else s.signIn,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Start Offline immediately -> goes straight to Beranda
        OutlinedButton(
            onClick = {
                val cleanName = email.trim().substringBefore("@").ifBlank { "Pengguna Wolfy" }
                onContinueOffline(cleanName, email.trim())
            },
            shape = RoundedCornerShape(100.dp),
            border = BorderStroke(1.dp, TallyCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = ObsidianInk),
            modifier = Modifier
                .testTag("auth_offline_button")
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = s.continueOffline,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(10.dp))

        // Optional Demo Mode preview button
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = Color.Transparent,
            onClick = onStartDemo,
            modifier = Modifier
                .testTag("auth_demo_button")
                .minimumInteractiveComponentSize()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TallyOrange)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (s.langCode == "id") "Coba Pratinjau Demo" else "Try Demo Preview",
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedInk
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = s.offlineNotice,
            style = MaterialTheme.typography.bodySmall,
            color = SubtleInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

/**
 * Full-screen white iPhone-style 6-digit PIN Lock screen.
 * No backdoor, no Android IME keyboard, immediate visible digits, and 30s lockout countdown after 5 wrong attempts.
 */
@Composable
fun AppLockOverlayScreen(
    lockoutUntilMillis: Long,
    failedAttempts: Int,
    errorMessage: String?,
    onVerifyPin: (pin: String, onFinished: (Boolean) -> Unit) -> Unit
) {
    val s = LocalWolfyStrings.current
    var entered by remember { mutableStateOf("") }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var remainingSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(lockoutUntilMillis) {
        while (true) {
            val now = System.currentTimeMillis()
            nowMillis = now
            val status = PinSecurityManager.lockoutStatus(failedAttempts, lockoutUntilMillis, now)
            remainingSeconds = status.remainingSeconds
            if (!status.isLockedOut) break
            delay(1000L)
        }
    }

    val isLockedOut = remainingSeconds > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = CanvasBackground,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                SolarIcon(
                    iconRes = SolarIcons.Lock,
                    contentDescription = s.appLockTitle,
                    tint = ObsidianInk,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        WolfyIphonePinPad(
            title = s.enterPinTitle,
            subtitle = if (s.langCode == "id") {
                "Masukkan 6 angka PIN kamu"
            } else {
                "Enter your 6-digit PIN"
            },
            enteredPin = entered,
            errorMessage = errorMessage,
            isLockedOut = isLockedOut,
            lockoutSecondsRemaining = remainingSeconds,
            onDigitClick = { digit ->
                if (!isLockedOut && entered.length < PinSecurityManager.PIN_LENGTH) {
                    val next = entered + digit
                    entered = next
                    if (next.length == PinSecurityManager.PIN_LENGTH) {
                        onVerifyPin(next) { success ->
                            if (!success) {
                                entered = ""
                            }
                        }
                    }
                }
            },
            onBackspaceClick = {
                if (entered.isNotEmpty()) {
                    entered = entered.dropLast(1)
                }
            }
        )
    }
}
