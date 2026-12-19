package com.abizar.wolfy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abizar.wolfy.ui.theme.HairlineDivider
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.TallyOrange

data class WolfyDropdownOption<T>(
    val value: T,
    val label: String,
    @DrawableRes val iconRes: Int? = null,
    val subtitle: String? = null
)

/**
 * Unified Apple-style rounded floating dropdown menu used across Wolfy.
 */
@Composable
fun <T> WolfyDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<WolfyDropdownOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    minWidth: Dp = 196.dp
) {
    MaterialTheme(
        shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(20.dp))
    ) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = Modifier
                .widthIn(min = minWidth, max = 270.dp)
                .background(Color.White)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(0.6.dp, Color(0xFFE7E7EB))
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    options.forEachIndexed { idx, opt ->
                        val isSelected = opt.value == selectedValue
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) Color(0xFFF3F3F6) else Color.Transparent
                                )
                                .clickable {
                                    onSelect(opt.value)
                                    onDismissRequest()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.size(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        SolarIcon(
                                            iconRes = SolarIcons.Check,
                                            contentDescription = null,
                                            tint = TallyOrange,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = opt.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = ObsidianInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!opt.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = opt.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF8A8A90),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (opt.iconRes != null) {
                                Spacer(Modifier.width(10.dp))
                                SolarIcon(
                                    iconRes = opt.iconRes,
                                    contentDescription = null,
                                    tint = ObsidianInk,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        if (idx < options.lastIndex) {
                            HorizontalDivider(
                                color = HairlineDivider.copy(alpha = 0.65f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(Modifier.height(1.dp))
                        }
                    }
                }
            }
        }
    }
}
