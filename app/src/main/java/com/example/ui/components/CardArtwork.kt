package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CardEntity
import kotlin.math.cos
import kotlin.math.sin

object CardArtCategory {
    const val ALL = "All"
    const val BANK_UTAMA = "Bank Utama"
    const val BANK_DIGITAL = "Bank Digital"
    const val EWALLET = "E-Wallet"
    const val PAYLATER = "PayLater"
    const val BANK_LAIN = "Bank Lain"
    const val GLOBAL_MINIMAL = "Global & Minimal"

    val allCategories = listOf(
        ALL,
        BANK_UTAMA,
        BANK_DIGITAL,
        EWALLET,
        PAYLATER,
        BANK_LAIN,
        GLOBAL_MINIMAL
    )
}

data class CardArtPreset(
    val id: String,
    val title: String,
    val brand: String,
    val country: String,
    val type: String, // CREDIT, DEBIT, EWALLET, PAYLATER, CASH
    val category: String,
    @DrawableRes val drawableRes: Int? = null
)

val AllCardArtPresets = listOf(
    // ===== Bank Utama (20 kartu) =====
    CardArtPreset("ID_BCA_EVERYDAY", "Everyday Card", "BCA", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bca_everyday),
    CardArtPreset("ID_BCA_PLATINUM", "Platinum Mastercard", "BCA", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bca_platinum),
    CardArtPreset("ID_MANDIRI_LIVIN", "Mandiri Livin' Everyday", "Mandiri", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_mandiri_livin_everyday),
    CardArtPreset("ID_MANDIRI_PLATINUM", "Visa Platinum (2026)", "Mandiri", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_mandiri_visa_platinum),
    CardArtPreset("ID_BRI_BRITAMA", "BritAma Debit Mastercard", "BRI", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bri_britama_debit),
    CardArtPreset("ID_BRI_PLATINUM", "Platinum Mastercard", "BRI", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bri_platinum),
    CardArtPreset("ID_BNI_DEBIT_GOLD", "Debit Gold Mastercard", "BNI", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bni_debit_gold),
    CardArtPreset("ID_BNI_PLATINUM", "Visa Platinum", "BNI", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bni_visa_platinum),
    CardArtPreset("ID_CIMB_OCTO", "Octo Debit", "CIMB Niaga", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_cimb_octo_debit),
    CardArtPreset("ID_CIMB_PLATINUM", "Platinum Mastercard", "CIMB Niaga", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_cimb_platinum),
    CardArtPreset("ID_PERMATA_DEBIT", "ME Visa Debit Plus", "Permata", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_permata_me_debit),
    CardArtPreset("ID_PERMATA_CREDIT", "ME Credit", "Permata", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_permata_me_credit),
    CardArtPreset("ID_DANAMON_DEBIT", "Debit Mastercard", "Danamon", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_danamon_debit),
    CardArtPreset("ID_DANAMON_JCB", "JCB Precious", "Danamon", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_danamon_jcb_precious),
    CardArtPreset("ID_BTN_DEBIT_GPN", "Debit GPN", "BTN", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_btn_debit_gpn),
    CardArtPreset("ID_BTN_PLATINUM", "BRI BTN Platinum Visa", "BTN", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_btn_platinum_visa),
    CardArtPreset("ID_BSI_DEBIT_GOLD", "Debit Visa Gold", "BSI", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bsi_debit_gold),
    CardArtPreset("ID_BSI_HASANAH_GOLD", "Hasanah Card Gold", "BSI", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_bsi_hasanah_gold),
    CardArtPreset("ID_MEGA_DEBIT", "Debit Platinum", "Mega", "Indonesia", "DEBIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_mega_debit_platinum),
    CardArtPreset("ID_MEGA_PLATINUM", "Platinum Visa", "Mega", "Indonesia", "CREDIT", CardArtCategory.BANK_UTAMA, R.drawable.card_id_mega_platinum_visa),

    // ===== Bank Digital (4 kartu) =====
    CardArtPreset("ID_JAGO_DEBIT", "Debit", "Jago", "Indonesia", "DEBIT", CardArtCategory.BANK_DIGITAL, R.drawable.card_id_jago_debit),
    CardArtPreset("ID_JENIUS_DEBIT", "Debit", "Jenius", "Indonesia", "DEBIT", CardArtCategory.BANK_DIGITAL, R.drawable.card_id_jenius_debit),
    CardArtPreset("ID_BLU_DEBIT", "bluDebit Card", "blu", "Indonesia", "DEBIT", CardArtCategory.BANK_DIGITAL, R.drawable.card_id_blu_debit),
    CardArtPreset("ID_SEABANK_DEBIT", "Debit", "SeaBank", "Indonesia", "DEBIT", CardArtCategory.BANK_DIGITAL, R.drawable.card_id_seabank_debit),

    // ===== E-Wallet (5 kartu) =====
    CardArtPreset("ID_GOPAY", "E-Wallet", "GoPay", "Indonesia", "EWALLET", CardArtCategory.EWALLET, R.drawable.card_id_gopay),
    CardArtPreset("ID_OVO", "E-Wallet", "OVO", "Indonesia", "EWALLET", CardArtCategory.EWALLET, R.drawable.card_id_ovo),
    CardArtPreset("ID_DANA", "E-Wallet", "DANA", "Indonesia", "EWALLET", CardArtCategory.EWALLET, R.drawable.card_id_dana),
    CardArtPreset("ID_SHOPEEPAY", "E-Wallet", "ShopeePay", "Indonesia", "EWALLET", CardArtCategory.EWALLET, R.drawable.card_id_shopeepay),
    CardArtPreset("ID_LINKAJA", "E-Wallet", "LinkAja", "Indonesia", "EWALLET", CardArtCategory.EWALLET, R.drawable.card_id_linkaja),

    // ===== PayLater (3 kartu) =====
    CardArtPreset("ID_KREDIVO", "PayLater", "Kredivo", "Indonesia", "PAYLATER", CardArtCategory.PAYLATER, R.drawable.card_id_kredivo),
    CardArtPreset("ID_SPAYLATER", "SPayLater", "Shopee", "Indonesia", "PAYLATER", CardArtCategory.PAYLATER, R.drawable.card_id_spaylater),
    CardArtPreset("ID_GOPAY_LATER", "GoPay Later", "GoPay", "Indonesia", "PAYLATER", CardArtCategory.PAYLATER, R.drawable.card_id_gopay_later),

    // ===== Bank Lain (4 kartu) =====
    CardArtPreset("ID_OCBC_NYALA", "Nyala Global Debit", "OCBC", "Indonesia", "DEBIT", CardArtCategory.BANK_LAIN, R.drawable.card_id_ocbc_nyala_debit),
    CardArtPreset("ID_PANIN_DEBIT", "DebitPanin Mastercard", "PaninBank", "Indonesia", "DEBIT", CardArtCategory.BANK_LAIN, R.drawable.card_id_panin_debit),
    CardArtPreset("ID_MAYBANK_DEBIT", "Debit Mastercard", "Maybank", "Indonesia", "DEBIT", CardArtCategory.BANK_LAIN, R.drawable.card_id_maybank_debit),
    CardArtPreset("ID_UOB_ONE_DEBIT", "One Debit Visa", "UOB", "Indonesia", "DEBIT", CardArtCategory.BANK_LAIN, R.drawable.card_id_uob_one_debit),

    // ===== Global & Minimal (Canvas art presets) =====
    CardArtPreset("BCA_BLACK", "Visa Signature Black", "BCA", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("DBS_FRESH", "Live Fresh", "DBS", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("DANAMON", "World Mastercard", "Danamon", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("OCBC_PREMIER", "Premier Banking", "OCBC", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("BRI_PRIORITAS", "Prioritas", "BRI", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("MANDIRI_BONVOY", "Marriott Bonvoy", "Mandiri", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("MANDIRI_PRIORITAS", "Prioritas", "Mandiri", "Indonesia", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("AMEX_BLUE", "Blue Cash Everyday", "American Express", "United States", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("AMEX_GOLD", "Gold Card", "American Express", "United States", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("AMEX_PLATINUM", "Platinum Card", "American Express", "United States", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("APPLE_RAINBOW", "Card (Wallet)", "Apple", "United States", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("APPLE_TITANIUM", "Card Titanium", "Apple", "United States", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("BOA_CRIMSON", "Cash Rewards", "Bank of America", "United States", "CREDIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("MIDNIGHT", "Midnight Navy", "Minimal", "Global", "DEBIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("GRAPHITE", "Graphite Matte", "Minimal", "Global", "DEBIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("OBSIDIAN", "Obsidian Black", "Minimal", "Global", "DEBIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("BRONZE", "Warm Bronze", "Minimal", "Global", "DEBIT", CardArtCategory.GLOBAL_MINIMAL),
    CardArtPreset("EMERALD_CASH", "Emerald Cash", "Cash", "Global", "CASH", CardArtCategory.GLOBAL_MINIMAL)
)

private val PresetById: Map<String, CardArtPreset> = AllCardArtPresets.associateBy { it.id }

fun findCardArtPreset(presetId: String): CardArtPreset? = PresetById[presetId]

@Composable
fun WorthfulCardFace(
    card: CardEntity,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    hideBalance: Boolean = false,
    showBalanceBadge: Boolean = true,
    compactHeaderOnly: Boolean = false
) {
    val shape = RoundedCornerShape(22.dp)
    val presetInfo = findCardArtPreset(card.designPreset)
    val bundledDrawable = presetInfo?.drawableRes

    val isLightCard = card.designPreset == "AMEX_PLATINUM" ||
        card.designPreset == "APPLE_TITANIUM" ||
        card.designPreset == "APPLE_RAINBOW" ||
        card.designPreset == "AMEX_GOLD"
    val primaryTextColor = if (isLightCard) Color(0xFF1A1A1E) else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(0.75.dp, Color.Black.copy(alpha = 0.08f), shape)
    ) {
        if (!card.customPhotoUri.isNullOrBlank()) {
            AsyncImage(
                model = card.customPhotoUri,
                contentDescription = card.bankName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.24f))
            )
        } else if (bundledDrawable != null) {
            // Render authentic bundled card photograph without duplicate chip/text overlays
            Image(
                painter = painterResource(id = bundledDrawable),
                contentDescription = "${card.bankName} ${card.productName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (showBalanceBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.62f),
                            shape = RoundedCornerShape(100.dp)
                        )
                        .padding(horizontal = 11.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formatNumber(card.remainingAmount, hide = hideBalance),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            return
        } else {
            CardArtCanvas(
                preset = card.designPreset,
                currency = card.currency,
                accentColor = Color(card.accentHex)
            )
        }

        // Foreground labels & balance badge (for Canvas presets or custom user photos)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 15.dp)
        ) {
            // Top Row: Bank title / brand & balance pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    when (card.designPreset) {
                        "BCA_BLACK" -> {
                            Text(
                                text = "BCA",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        "DBS_FRESH" -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "live ",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .background(Color.White, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "fresh",
                                        color = Color(0xFFD91E18),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        "OCBC_PREMIER" -> {
                            Text(
                                text = "OCBC",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }
                        "BRI_PRIORITAS" -> {
                            Text(
                                text = "BRI",
                                color = Color(0xFFD6A85C),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Prioritas",
                                color = Color(0xFFD6A85C).copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        "MANDIRI_BONVOY" -> {
                            Text(
                                text = "MARRIOTT",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = "BONVOY",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }
                        "MANDIRI_PRIORITAS" -> {
                            Text(
                                text = "mandırı",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "prioritas",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                        else -> {
                            val topLabel = when {
                                card.designPreset == "EMERALD_CASH" || card.cardType == "CASH" -> card.bankName
                                card.bankName.isNotBlank() -> card.bankName
                                else -> card.cardType.lowercase().replaceFirstChar { it.uppercase() }
                            }
                            Text(
                                text = topLabel,
                                color = primaryTextColor,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (card.productName.isNotBlank() && !compactHeaderOnly) {
                                Text(
                                    text = card.productName,
                                    color = primaryTextColor.copy(alpha = 0.72f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (showBalanceBadge) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = Color.Black.copy(alpha = 0.52f),
                                shape = RoundedCornerShape(100.dp)
                            )
                            .padding(horizontal = 11.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = formatNumber(card.remainingAmount, hide = hideBalance),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (card.designPreset == "BCA_BLACK") {
                    Text(
                        text = "BLACK",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            if (!compactHeaderOnly) {
                // EMV Chip on non-cash cards
                if (card.cardType != "CASH" && card.designPreset != "EMERALD_CASH") {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EmvChip()
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = primaryTextColor.copy(alpha = 0.72f),
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(90f)
                        )
                    }
                }

                // Bottom row
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = if (card.cardType == "CASH") card.bankName else card.bankName.ifBlank { "Your bank" },
                        color = primaryTextColor.copy(alpha = 0.92f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (card.designPreset) {
                            "BCA_BLACK" -> "VISA Signature"
                            "DBS_FRESH" -> "by DBS"
                            "EMERALD_CASH" -> "CASH"
                            else -> card.cardType
                        },
                        color = primaryTextColor.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun EmvChip() {
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFE5D29A), Color(0xFFC4A75E), Color(0xFFEBD9A7))
                )
            )
            .border(0.6.dp, Color(0xFF8C7235), RoundedCornerShape(6.dp))
    )
}

@Composable
fun CardArtCanvas(
    preset: String,
    currency: String = "IDR",
    accentColor: Color = Color(0xFF1F2A3E),
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (preset) {
            "BCA_BLACK" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF56595E), Color(0xFF232529), Color(0xFF0A0B0D)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                // Metallic silver swept curves
                val ribbon = Path().apply {
                    moveTo(w * 0.42f, 0f)
                    cubicTo(w * 0.65f, h * 0.35f, w * 0.25f, h * 0.65f, w * 0.56f, h)
                    lineTo(0f, h)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(
                    ribbon,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF7B7F86), Color(0xFF3E4147), Color(0xFF2B2D32)),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.55f, h)
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = w * 0.28f,
                    center = Offset(w * 0.52f, h * 0.72f),
                    style = Stroke(width = 6f)
                )
            }
            "DBS_FRESH" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFFD814), Color(0xFFF6C200), Color(0xFFEAB308))
                    )
                )
                val redWave = Path().apply {
                    moveTo(0f, h * 0.22f)
                    cubicTo(w * 0.35f, h * 0.08f, w * 0.25f, h * 0.78f, w * 0.68f, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(redWave, color = Color(0xFFE02424))
                drawCircle(Color(0xFF141414), radius = w * 0.14f, center = Offset(w * 0.16f, h * 0.84f))
                drawCircle(Color.White.copy(alpha = 0.9f), radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.55f))
            }
            "DANAMON" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF1A2024), Color(0xFF0D1114))
                    )
                )
                // Ornate concentric filigree waves
                for (i in 1..12) {
                    drawCircle(
                        color = Color(0xFF7A8B94).copy(alpha = 0.16f),
                        radius = w * 0.07f * i,
                        center = Offset(w * 0.72f, h * 0.5f),
                        style = Stroke(width = 2f)
                    )
                }
                // White stepped swoosh
                val swoosh = Path().apply {
                    moveTo(w * 0.06f, h * 0.28f)
                    lineTo(w * 0.48f, h * 0.36f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.06f, h * 0.42f)
                    close()
                }
                drawPath(swoosh, color = Color.White.copy(alpha = 0.88f))
            }
            "OCBC_PREMIER" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFD9C7A3), Color(0xFFB59E74), Color(0xFF9E875E)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                val sheen = Path().apply {
                    moveTo(w * 0.45f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(w * 0.25f, h)
                    close()
                }
                drawPath(sheen, color = Color.White.copy(alpha = 0.12f))
            }
            "BRI_PRIORITAS" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF4F341E), Color(0xFF2D1C0F), Color(0xFF1F130A))
                    )
                )
                drawCircle(
                    color = Color(0xFFD6A85C).copy(alpha = 0.12f),
                    radius = w * 0.38f,
                    center = Offset(w * 0.85f, h * 0.2f)
                )
            }
            "MANDIRI_BONVOY" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF164B94), Color(0xFF0B2D63), Color(0xFF071D44))
                    )
                )
                // Batik diamond medallion pattern
                val step = w / 5f
                for (row in 0..3) {
                    for (col in 0..5) {
                        val cx = col * step + if (row % 2 == 1) step / 2f else 0f
                        val cy = row * step * 0.72f
                        drawCircle(
                            color = Color(0xFF4E89D8).copy(alpha = 0.22f),
                            radius = step * 0.36f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
            }
            "MANDIRI_PRIORITAS" -> {
                drawRect(Color(0xFF0C0D10))
                // Radiant concentric halftone dot pattern
                val cx = w * 0.42f
                val cy = h * 0.92f
                for (ring in 2..10) {
                    val radius = ring * (w * 0.058f)
                    val dots = ring * 7
                    for (d in 0 until dots) {
                        val angle = (2.0 * Math.PI * d) / dots
                        val px = cx + (radius * cos(angle)).toFloat()
                        val py = cy + (radius * sin(angle)).toFloat()
                        if (px in 0f..w && py in 0f..h) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.45f),
                                radius = 2.4f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }
                // Mastercard-style dual circles bottom right
                drawCircle(Color(0xFFEB001B).copy(alpha = 0.85f), radius = h * 0.14f, center = Offset(w * 0.80f, h * 0.78f))
                drawCircle(Color(0xFFF79E1B).copy(alpha = 0.85f), radius = h * 0.14f, center = Offset(w * 0.88f, h * 0.78f))
            }
            "AMEX_BLUE" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF1A8FE3), Color(0xFF0B55A8), Color(0xFF073B7A))
                    )
                )
                drawCircle(Color.White.copy(alpha = 0.16f), radius = h * 0.65f, center = Offset(w * 0.25f, h * 0.5f))
                drawCircle(Color.White.copy(alpha = 0.1f), radius = h * 0.48f, center = Offset(w * 0.25f, h * 0.5f), style = Stroke(3f))
            }
            "AMEX_GOLD" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFE7D080), Color(0xFFCBB056), Color(0xFFB59638))
                    )
                )
                drawRoundRect(
                    color = Color(0xFF2B2412).copy(alpha = 0.4f),
                    topLeft = Offset(14f, 14f),
                    size = Size(w - 28f, h - 28f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(3f)
                )
            }
            "AMEX_PLATINUM" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFE6E8EC), Color(0xFFC9CDD4), Color(0xFFDDE0E5))
                    )
                )
                drawRoundRect(
                    color = Color(0xFF33363C).copy(alpha = 0.35f),
                    topLeft = Offset(14f, 14f),
                    size = Size(w - 28f, h - 28f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(3f)
                )
            }
            "APPLE_RAINBOW" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7), Color(0xFFFFCA28), Color(0xFF9CCC65)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
            }
            "APPLE_TITANIUM" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFAFAFC), Color(0xFFECEEF2))
                    )
                )
            }
            "BOA_CRIMSON" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFB8122A), Color(0xFF7D0A1B), Color(0xFF540511))
                    )
                )
                val stripe = Path().apply {
                    moveTo(0f, h * 0.25f)
                    lineTo(w * 0.65f, 0f)
                    lineTo(w * 0.85f, 0f)
                    lineTo(0f, h * 0.45f)
                    close()
                }
                drawPath(stripe, color = Color.White.copy(alpha = 0.14f))
            }
            "EMERALD_CASH" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF427862), Color(0xFF285543), Color(0xFF173629)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                drawGuillochePattern(w, h)
            }
            "GRAPHITE" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF323338), Color(0xFF1C1D20), Color(0xFF111214))
                    )
                )
            }
            "BRONZE" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF4A3B31), Color(0xFF261E19), Color(0xFF14100E))
                    )
                )
            }
            "OBSIDIAN" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF22242A), Color(0xFF0E1014))
                    )
                )
            }
            else -> {
                // MIDNIGHT or custom accentColor
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(
                            accentColor.copy(alpha = 0.92f),
                            accentColor.copy(alpha = 0.72f).compositeOverBlack(0.35f),
                            Color(0xFF0B101A)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGuillochePattern(w: Float, h: Float) {
    val center = Offset(w * 0.76f, h * 0.48f)
    val rx = h * 0.46f
    val ry = h * 0.24f
    for (i in 0 until 18) {
        rotate(degrees = i * 10f, pivot = center) {
            drawOval(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 1.6f)
            )
        }
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.18f),
        radius = h * 0.16f,
        center = center,
        style = Stroke(width = 1.8f)
    )
    // Gentle bottom waves
    for (line in 0..3) {
        val yBase = h * (0.76f + line * 0.06f)
        val p = Path().apply {
            moveTo(0f, yBase)
            cubicTo(w * 0.3f, yBase - 14f, w * 0.65f, yBase + 16f, w, yBase - 6f)
        }
        drawPath(p, color = Color.White.copy(alpha = 0.09f), style = Stroke(width = 1.5f))
    }
}

private fun Color.compositeOverBlack(darkness: Float): Color =
    Color(
        red = red * (1f - darkness),
        green = green * (1f - darkness),
        blue = blue * (1f - darkness),
        alpha = 1f
    )

@Composable
fun GuillocheCurrencyBackground(
    color: Color,
    symbol: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(color, color.compositeOverBlack(0.28f))
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawGuillochePattern(size.width, size.height)
        }
        Text(
            text = symbol,
            color = Color.White.copy(alpha = 0.22f),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 56.dp)
        )
    }
}

@Composable
fun CardColorSwatch(
    color: Color,
    selected: Boolean,
    size: Dp = 36.dp,
    isCircle: Boolean = false
) {
    val shape = if (isCircle) CircleShape else RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .size(width = if (isCircle) size else size + 8.dp, height = size)
            .then(
                if (selected) Modifier.border(2.dp, Color(0xFF141416), shape).padding(3.dp)
                else Modifier
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(color, color.compositeOverBlack(0.42f))
                )
            )
    )
}
