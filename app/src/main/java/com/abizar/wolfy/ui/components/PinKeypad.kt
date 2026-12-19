package com.abizar.wolfy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.NegativeRed
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PlusJakartaSansFont
import com.abizar.wolfy.ui.theme.TallyCardBorder

/**
 * Custom white iPhone-style 6-digit PIN keypad using Wolfy typography.
 * Displays entered digits immediately (visible numeric slots) with zero Android system IME keyboard.
 */
@Composable
fun WolfyIphonePinPad(
    title: String,
    subtitle: String? = null,
    enteredPin: String,
    errorMessage: String? = null,
    isLockedOut: Boolean = false,
    lockoutSecondsRemaining: Int = 0,
    onDigitClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = ObsidianInk,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(22.dp))

        // 6 visible digit boxes ("langsung muncul angka")
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(6) { index ->
                val ch = enteredPin.getOrNull(index)
                val isCurrent = index == enteredPin.length && !isLockedOut
                val borderColor by animateColorAsState(
                    targetValue = when {
                        !errorMessage.isNullOrBlank() -> NegativeRed
                        isCurrent -> ObsidianInk
                        ch != null -> Color(0xFFC8C8CE)
                        else -> Color(0xFFE4E4E9)
                    },
                    label = "pin_box_border_$index"
                )
                Surface(
                    modifier = Modifier
                        .testTag("pin_slot_$index")
                        .semantics(mergeDescendants = true) {}
                        .size(width = 44.dp, height = 54.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(if (isCurrent) 2.dp else 1.2.dp, borderColor),
                    shadowElevation = if (isCurrent) 4.dp else 1.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ch?.toString() ?: "",
                            fontFamily = PlusJakartaSansFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = ObsidianInk
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier.height(22.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLockedOut -> Text(
                    text = "Tunggu ${lockoutSecondsRemaining}s sebelum mencoba lagi",
                    style = MaterialTheme.typography.labelMedium,
                    color = NegativeRed,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("pin_lockout_label")
                )
                !errorMessage.isNullOrBlank() -> Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = NegativeRed,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("pin_error_label")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // White iPhone-style circular keypad grid
        val rows = listOf(
            listOf('1', '2', '3'),
            listOf('4', '5', '6'),
            listOf('7', '8', '9')
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            rows.forEach { rowDigits ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowDigits.forEach { d ->
                        IphonePinCircleKey(
                            label = d.toString(),
                            enabled = !isLockedOut,
                            tag = "pin_key_$d",
                            onClick = { onDigitClick(d) }
                        )
                    }
                }
            }

            // Bottom row: [spacer] [0] [backspace]
            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.size(72.dp))
                IphonePinCircleKey(
                    label = "0",
                    enabled = !isLockedOut,
                    tag = "pin_key_0",
                    onClick = { onDigitClick('0') }
                )
                Box(
                    modifier = Modifier
                        .testTag("pin_key_backspace")
                        .minimumInteractiveComponentSize()
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = !isLockedOut && enteredPin.isNotEmpty(),
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true)
                        ) { onBackspaceClick() },
                    contentAlignment = Alignment.Center
                ) {
                    SolarIcon(
                        iconRes = SolarIcons.Backspace,
                        contentDescription = "Hapus angka",
                        tint = if (enteredPin.isNotEmpty()) ObsidianInk else MutedInk.copy(alpha = 0.45f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IphonePinCircleKey(
    label: String,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .size(72.dp)
            .shadow(
                elevation = if (enabled) 5.dp else 1.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(0.8.dp, TallyCardBorder.copy(alpha = 0.85f)),
        onClick = { if (enabled) onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = PlusJakartaSansFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 27.sp,
                color = if (enabled) ObsidianInk else MutedInk.copy(alpha = 0.4f)
            )
        }
    }
}
