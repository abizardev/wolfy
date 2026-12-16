package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PrimaryButtonDark
import com.example.ui.theme.SubtleInk
import com.example.ui.theme.SubtleSurface

object BillBrandCategory {
    const val ALL = "All"
    const val UTILITIES_INTERNET = "Utilities & Internet"
    const val STREAMING = "Streaming"
    const val AI_CLOUD = "AI & Cloud"
    const val PAYLATER_EWALLET = "PayLater & Wallet"
    const val SHOPPING = "Shopping"
    const val TRANSPORT_TRAVEL = "Transport & Travel"
    const val GAMING_HEALTH = "Gaming & Health"

    val allCategories = listOf(
        ALL,
        UTILITIES_INTERNET,
        STREAMING,
        AI_CLOUD,
        PAYLATER_EWALLET,
        SHOPPING,
        TRANSPORT_TRAVEL,
        GAMING_HEALTH
    )
}

data class BillBrandPreset(
    val key: String,
    val name: String,
    val brandCategory: String,
    val billCategory: String,
    val colorHex: Long,
    @DrawableRes val drawableRes: Int,
    val keywords: List<String> = emptyList(),
    val paddingFraction: Float = 0.14f
)

val AllBillBrandPresets: List<BillBrandPreset> = listOf(
    // ===== Utilities & Internet (14) =====
    BillBrandPreset(
        key = "pln", name = "PLN",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Household",
        colorHex = 0xFF0E6FA6, drawableRes = R.drawable.bill_brand_pln,
        keywords = listOf("pln", "listrik", "electricity")
    ),
    BillBrandPreset(
        key = "pdam", name = "PDAM",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Household",
        colorHex = 0xFF1D7A8A, drawableRes = R.drawable.bill_brand_pdam,
        keywords = listOf("pdam", "tirta", "water", "air")
    ),
    BillBrandPreset(
        key = "pgn", name = "PGN Gas",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Household",
        colorHex = 0xFF0B6BA8, drawableRes = R.drawable.bill_brand_pgn,
        keywords = listOf("pgn", "gas")
    ),
    BillBrandPreset(
        key = "bpjs", name = "BPJS Kesehatan",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Health",
        colorHex = 0xFF147D54, drawableRes = R.drawable.bill_brand_bpjs,
        keywords = listOf("bpjs", "kesehatan")
    ),
    BillBrandPreset(
        key = "biznet", name = "Biznet",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFF4B5AD6, drawableRes = R.drawable.bill_brand_biznet,
        keywords = listOf("biznet")
    ),
    BillBrandPreset(
        key = "firstmedia", name = "First Media",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFF1D3E8A, drawableRes = R.drawable.bill_brand_firstmedia,
        keywords = listOf("first media", "firstmedia")
    ),
    BillBrandPreset(
        key = "myrepublic", name = "MyRepublic",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFF6B2D8F, drawableRes = R.drawable.bill_brand_myrepublic,
        keywords = listOf("myrepublic", "my republic")
    ),
    BillBrandPreset(
        key = "cbn", name = "CBN Fiber",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFF1A5BA6, drawableRes = R.drawable.bill_brand_cbn,
        keywords = listOf("cbn")
    ),
    BillBrandPreset(
        key = "iconnet", name = "ICONNET",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFF0D7490, drawableRes = R.drawable.bill_brand_iconnet,
        keywords = listOf("iconnet", "icon+")
    ),
    BillBrandPreset(
        key = "telkom", name = "Telkom IndiHome",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFFC81E1E, drawableRes = R.drawable.bill_brand_telkom,
        keywords = listOf("telkom", "indihome")
    ),
    BillBrandPreset(
        key = "telkomsel", name = "Telkomsel",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFFD91E18, drawableRes = R.drawable.bill_brand_telkomsel,
        keywords = listOf("telkomsel", "halo", "kartu halo"),
        paddingFraction = 0.04f
    ),
    BillBrandPreset(
        key = "xl", name = "XL Axiata",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFF0055A5, drawableRes = R.drawable.bill_brand_xl,
        keywords = listOf("xl", "axiata", "xl prioritas")
    ),
    BillBrandPreset(
        key = "indosat", name = "Indosat Ooredoo",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFFC42026, drawableRes = R.drawable.bill_brand_indosat,
        keywords = listOf("indosat", "im3", "ooredoo")
    ),
    BillBrandPreset(
        key = "smartfren", name = "Smartfren",
        brandCategory = BillBrandCategory.UTILITIES_INTERNET, billCategory = "Internet",
        colorHex = 0xFFCE1660, drawableRes = R.drawable.bill_brand_smartfren,
        keywords = listOf("smartfren")
    ),

    // ===== Streaming (13) =====
    BillBrandPreset(
        key = "netflix", name = "Netflix",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFFB71C1C, drawableRes = R.drawable.bill_brand_netflix,
        keywords = listOf("netflix")
    ),
    BillBrandPreset(
        key = "spotify", name = "Spotify",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF1B7D3A, drawableRes = R.drawable.bill_brand_spotify,
        keywords = listOf("spotify")
    ),
    BillBrandPreset(
        key = "youtube", name = "YouTube Premium",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFFC62828, drawableRes = R.drawable.bill_brand_youtube,
        keywords = listOf("youtube", "yt premium")
    ),
    BillBrandPreset(
        key = "disneyplus", name = "Disney+ Hotstar",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF113CCF, drawableRes = R.drawable.bill_brand_disneyplus,
        keywords = listOf("disney", "hotstar")
    ),
    BillBrandPreset(
        key = "hbo_max", name = "HBO Max",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF4C1D95, drawableRes = R.drawable.bill_brand_hbo_max,
        keywords = listOf("hbo", "max")
    ),
    BillBrandPreset(
        key = "primevideo", name = "Prime Video",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF006D9E, drawableRes = R.drawable.bill_brand_primevideo,
        keywords = listOf("prime video", "amazon prime")
    ),
    BillBrandPreset(
        key = "appletv", name = "Apple TV+",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF1E1E22, drawableRes = R.drawable.bill_brand_appletv,
        keywords = listOf("apple tv", "appletv")
    ),
    BillBrandPreset(
        key = "vidio", name = "Vidio",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFFD81B48, drawableRes = R.drawable.bill_brand_vidio,
        keywords = listOf("vidio")
    ),
    BillBrandPreset(
        key = "viu", name = "Viu",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFFC98A00, drawableRes = R.drawable.bill_brand_viu,
        keywords = listOf("viu")
    ),
    BillBrandPreset(
        key = "wetv", name = "WeTV",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFFD96B16, drawableRes = R.drawable.bill_brand_wetv,
        keywords = listOf("wetv")
    ),
    BillBrandPreset(
        key = "iqiyi", name = "iQIYI",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF0A8F3D, drawableRes = R.drawable.bill_brand_iqiyi,
        keywords = listOf("iqiyi")
    ),
    BillBrandPreset(
        key = "visionplus", name = "Vision+",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF1A2847, drawableRes = R.drawable.bill_brand_visionplus,
        keywords = listOf("vision+", "visionplus")
    ),
    BillBrandPreset(
        key = "cinemaxxi", name = "Cinema XXI",
        brandCategory = BillBrandCategory.STREAMING, billCategory = "Subscriptions",
        colorHex = 0xFF8C6B28, drawableRes = R.drawable.bill_brand_cinemaxxi,
        keywords = listOf("cinema xxi", "xxi", "mtix")
    ),

    // ===== AI & Cloud (16) =====
    BillBrandPreset(
        key = "chatgpt", name = "ChatGPT Plus",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF147A5E, drawableRes = R.drawable.bill_brand_chatgpt,
        keywords = listOf("chatgpt", "openai")
    ),
    BillBrandPreset(
        key = "claude", name = "Claude Pro",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFFB85D38, drawableRes = R.drawable.bill_brand_claude,
        keywords = listOf("claude", "anthropic")
    ),
    BillBrandPreset(
        key = "googlegemini", name = "Google Gemini",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF2B6CB0, drawableRes = R.drawable.bill_brand_googlegemini,
        keywords = listOf("gemini")
    ),
    BillBrandPreset(
        key = "perplexity", name = "Perplexity Pro",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF1A6B72, drawableRes = R.drawable.bill_brand_perplexity,
        keywords = listOf("perplexity")
    ),
    BillBrandPreset(
        key = "deepseek", name = "DeepSeek",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF2855B8, drawableRes = R.drawable.bill_brand_deepseek,
        keywords = listOf("deepseek")
    ),
    BillBrandPreset(
        key = "microsoftcopilot", name = "Microsoft Copilot",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF2563EB, drawableRes = R.drawable.bill_brand_microsoftcopilot,
        keywords = listOf("copilot", "microsoft 365")
    ),
    BillBrandPreset(
        key = "icloud", name = "iCloud+",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF1E70D4, drawableRes = R.drawable.bill_brand_icloud,
        keywords = listOf("icloud", "apple one")
    ),
    BillBrandPreset(
        key = "googleone", name = "Google One",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF2B6CB0, drawableRes = R.drawable.bill_brand_googleone,
        keywords = listOf("google one", "google_one", "googleone")
    ),
    BillBrandPreset(
        key = "googlecloud", name = "Google Cloud",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF1E5CB3, drawableRes = R.drawable.bill_brand_googlecloud,
        keywords = listOf("google cloud", "gcp")
    ),
    BillBrandPreset(
        key = "adobe", name = "Adobe Creative Cloud",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFFC91C1C, drawableRes = R.drawable.bill_brand_adobe,
        keywords = listOf("adobe", "photoshop", "creative cloud")
    ),
    BillBrandPreset(
        key = "canva", name = "Canva Pro",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF0097B2, drawableRes = R.drawable.bill_brand_canva,
        keywords = listOf("canva")
    ),
    BillBrandPreset(
        key = "capcut", name = "CapCut Pro",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF1C1C1E, drawableRes = R.drawable.bill_brand_capcut,
        keywords = listOf("capcut")
    ),
    BillBrandPreset(
        key = "notion", name = "Notion",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF28282C, drawableRes = R.drawable.bill_brand_notion,
        keywords = listOf("notion")
    ),
    BillBrandPreset(
        key = "zoom", name = "Zoom",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF2D8CFF, drawableRes = R.drawable.bill_brand_zoom,
        keywords = listOf("zoom")
    ),
    BillBrandPreset(
        key = "discord", name = "Discord Nitro",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF5865F2, drawableRes = R.drawable.bill_brand_discord,
        keywords = listOf("discord", "nitro")
    ),
    BillBrandPreset(
        key = "duolingo", name = "Duolingo Super",
        brandCategory = BillBrandCategory.AI_CLOUD, billCategory = "Subscriptions",
        colorHex = 0xFF479F1A, drawableRes = R.drawable.bill_brand_duolingo,
        keywords = listOf("duolingo")
    ),

    // ===== PayLater & Wallet (8) =====
    BillBrandPreset(
        key = "shopee", name = "Shopee PayLater",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFFD94423, drawableRes = R.drawable.bill_brand_shopee,
        keywords = listOf("shopee paylater", "spaylater", "shopee")
    ),
    BillBrandPreset(
        key = "shopeepay", name = "ShopeePay",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFFE64A19, drawableRes = R.drawable.bill_brand_shopeepay,
        keywords = listOf("shopeepay")
    ),
    BillBrandPreset(
        key = "kredivo", name = "Kredivo",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFF1677B8, drawableRes = R.drawable.bill_brand_kredivo,
        keywords = listOf("kredivo")
    ),
    BillBrandPreset(
        key = "akulaku", name = "Akulaku",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFFD82B28, drawableRes = R.drawable.bill_brand_akulaku,
        keywords = listOf("akulaku")
    ),
    BillBrandPreset(
        key = "atome", name = "Atome",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFF28282C, drawableRes = R.drawable.bill_brand_atome,
        keywords = listOf("atome")
    ),
    BillBrandPreset(
        key = "dana", name = "DANA",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFF118EEA, drawableRes = R.drawable.bill_brand_dana,
        keywords = listOf("dana")
    ),
    BillBrandPreset(
        key = "ovo", name = "OVO",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFF4C3494, drawableRes = R.drawable.bill_brand_ovo,
        keywords = listOf("ovo")
    ),
    BillBrandPreset(
        key = "linkaja", name = "LinkAja",
        brandCategory = BillBrandCategory.PAYLATER_EWALLET, billCategory = "Installment",
        colorHex = 0xFFD9232E, drawableRes = R.drawable.bill_brand_linkaja,
        keywords = listOf("linkaja")
    ),

    // ===== Shopping (4) =====
    BillBrandPreset(
        key = "tokopedia", name = "Tokopedia",
        brandCategory = BillBrandCategory.SHOPPING, billCategory = "Household",
        colorHex = 0xFF2B8A3E, drawableRes = R.drawable.bill_brand_tokopedia,
        keywords = listOf("tokopedia", "tokped")
    ),
    BillBrandPreset(
        key = "lazada", name = "Lazada",
        brandCategory = BillBrandCategory.SHOPPING, billCategory = "Household",
        colorHex = 0xFF1B3A8A, drawableRes = R.drawable.bill_brand_lazada,
        keywords = listOf("lazada", "lazpaylater")
    ),
    BillBrandPreset(
        key = "blibli", name = "Blibli",
        brandCategory = BillBrandCategory.SHOPPING, billCategory = "Household",
        colorHex = 0xFF0072CE, drawableRes = R.drawable.bill_brand_blibli,
        keywords = listOf("blibli")
    ),
    BillBrandPreset(
        key = "bukalapak", name = "Bukalapak",
        brandCategory = BillBrandCategory.SHOPPING, billCategory = "Household",
        colorHex = 0xFFC91C4A, drawableRes = R.drawable.bill_brand_bukalapak,
        keywords = listOf("bukalapak")
    ),

    // ===== Transport & Travel (8) =====
    BillBrandPreset(
        key = "gojek", name = "Gojek",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Household",
        colorHex = 0xFF00880D, drawableRes = R.drawable.bill_brand_gojek,
        keywords = listOf("gojek", "goplus", "gopay")
    ),
    BillBrandPreset(
        key = "grab", name = "Grab",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Household",
        colorHex = 0xFF009B4D, drawableRes = R.drawable.bill_brand_grab,
        keywords = listOf("grab")
    ),
    BillBrandPreset(
        key = "grabunlimited", name = "GrabUnlimited",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Subscriptions",
        colorHex = 0xFF008846, drawableRes = R.drawable.bill_brand_grabunlimited,
        keywords = listOf("grabunlimited", "grab unlimited")
    ),
    BillBrandPreset(
        key = "bluebird", name = "Bluebird",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Household",
        colorHex = 0xFF0066B3, drawableRes = R.drawable.bill_brand_bluebird,
        keywords = listOf("bluebird")
    ),
    BillBrandPreset(
        key = "indrive", name = "inDrive",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Household",
        colorHex = 0xFF4D8A14, drawableRes = R.drawable.bill_brand_indrive,
        keywords = listOf("indrive")
    ),
    BillBrandPreset(
        key = "maxim", name = "Maxim",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Household",
        colorHex = 0xFFC48A00, drawableRes = R.drawable.bill_brand_maxim,
        keywords = listOf("maxim")
    ),
    BillBrandPreset(
        key = "traveloka", name = "Traveloka",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Installment",
        colorHex = 0xFF1576C4, drawableRes = R.drawable.bill_brand_traveloka,
        keywords = listOf("traveloka", "tpaylater")
    ),
    BillBrandPreset(
        key = "tiket", name = "tiket.com",
        brandCategory = BillBrandCategory.TRANSPORT_TRAVEL, billCategory = "Household",
        colorHex = 0xFF0064D2, drawableRes = R.drawable.bill_brand_tiket,
        keywords = listOf("tiket", "tiket.com")
    ),

    // ===== Gaming & Health (5) =====
    BillBrandPreset(
        key = "googleplay", name = "Google Play Pass",
        brandCategory = BillBrandCategory.GAMING_HEALTH, billCategory = "Subscriptions",
        colorHex = 0xFF1A73E8, drawableRes = R.drawable.bill_brand_googleplay,
        keywords = listOf("google play", "play pass", "googleplay")
    ),
    BillBrandPreset(
        key = "steam", name = "Steam",
        brandCategory = BillBrandCategory.GAMING_HEALTH, billCategory = "Subscriptions",
        colorHex = 0xFF1B2838, drawableRes = R.drawable.bill_brand_steam,
        keywords = listOf("steam")
    ),
    BillBrandPreset(
        key = "roblox", name = "Roblox Premium",
        brandCategory = BillBrandCategory.GAMING_HEALTH, billCategory = "Subscriptions",
        colorHex = 0xFF232527, drawableRes = R.drawable.bill_brand_roblox,
        keywords = listOf("roblox")
    ),
    BillBrandPreset(
        key = "mobilelegends", name = "Mobile Legends",
        brandCategory = BillBrandCategory.GAMING_HEALTH, billCategory = "Subscriptions",
        colorHex = 0xFF283593, drawableRes = R.drawable.bill_brand_mobilelegends,
        keywords = listOf("mobile legends", "mlbb", "starlight")
    ),
    BillBrandPreset(
        key = "halodoc", name = "Halodoc",
        brandCategory = BillBrandCategory.GAMING_HEALTH, billCategory = "Health",
        colorHex = 0xFFD91E5B, drawableRes = R.drawable.bill_brand_halodoc,
        keywords = listOf("halodoc")
    )
)

private val BillBrandByKey: Map<String, BillBrandPreset> =
    AllBillBrandPresets.associateBy { it.key }

fun findBillBrand(iconKey: String, billName: String = ""): BillBrandPreset? {
    val normalizedKey = iconKey.trim().lowercase()
    BillBrandByKey[normalizedKey]?.let { return it }

    // Legacy key aliases
    when (normalizedKey) {
        "google_one" -> return BillBrandByKey["googleone"]
        "cloud" -> if (billName.contains("icloud", ignoreCase = true)) return BillBrandByKey["icloud"]
    }

    if (billName.isBlank()) return null
    val lowerName = billName.trim().lowercase()

    // Prefer longest keyword match first (e.g., "grab unlimited" before "grab", "shopeepay" before "shopee")
    var bestMatch: BillBrandPreset? = null
    var bestLen = 0
    for (preset in AllBillBrandPresets) {
        for (kw in preset.keywords) {
            if (kw.length > bestLen && lowerName.contains(kw)) {
                bestMatch = preset
                bestLen = kw.length
            }
        }
    }
    return bestMatch
}

@Composable
fun BillBrandAvatar(
    iconKey: String,
    billName: String,
    fallbackColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    cornerRadius: Dp = 11.dp,
    onColoredCard: Boolean = false
) {
    val brand = remember(iconKey, billName) { findBillBrand(iconKey, billName) }
    val shape = RoundedCornerShape(cornerRadius)

    if (brand != null) {
        val innerPad = (size * brand.paddingFraction).coerceAtLeast(2.dp)
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(Color.White)
                .border(
                    width = 0.75.dp,
                    color = if (onColoredCard) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.08f),
                    shape = shape
                )
                .padding(innerPad),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = brand.drawableRes),
                contentDescription = brand.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(if (onColoredCard) Color.White.copy(alpha = 0.18f) else fallbackColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconForKey(iconKey),
                contentDescription = billName,
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@Composable
fun BillBrandPickerGallery(
    selectedBrandKey: String?,
    onSelectBrand: (BillBrandPreset?) -> Unit,
    onBack: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(BillBrandCategory.ALL) }

    val filtered = remember(search, selectedCategory) {
        AllBillBrandPresets.filter { preset ->
            val catOk = selectedCategory == BillBrandCategory.ALL || preset.brandCategory == selectedCategory
            val q = search.trim()
            val queryOk = q.isEmpty() ||
                preset.name.contains(q, ignoreCase = true) ||
                preset.brandCategory.contains(q, ignoreCase = true) ||
                preset.keywords.any { it.contains(q, ignoreCase = true) }
            catOk && queryOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                onClick = onBack,
                modifier = Modifier
                    .testTag("bill_brand_picker_close")
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, contentDescription = "Back", tint = ObsidianInk, modifier = Modifier.size(20.dp))
                }
            }
            Text("Choose Bill Brand", style = MaterialTheme.typography.titleLarge, color = ObsidianInk)
            if (selectedBrandKey != null) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = SubtleSurface,
                    onClick = { onSelectBrand(null) }
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else {
                Spacer(Modifier.size(40.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        // Search box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedInk, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianInk),
                    modifier = Modifier
                        .testTag("bill_brand_search_input")
                        .weight(1f),
                    decorationBox = { inner ->
                        if (search.isEmpty()) Text("Search PLN, Netflix, Biznet, SPayLater...", color = SubtleInk, style = MaterialTheme.typography.bodyMedium)
                        inner()
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BillBrandCategory.allCategories.forEach { cat ->
                val isSelected = selectedCategory == cat
                val count = if (cat == BillBrandCategory.ALL) {
                    AllBillBrandPresets.size
                } else {
                    AllBillBrandPresets.count { it.brandCategory == cat }
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (isSelected) PrimaryButtonDark else Color.White,
                    border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE4E4E8)),
                    onClick = { selectedCategory = cat },
                    modifier = Modifier.testTag("bill_brand_cat_${cat.lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = "$cat ($count)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else ObsidianInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (filtered.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No matching bill brands found.", style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                }
            }
        } else {
            // 3-column grid rendered cleanly inside parent scrollable sheet
            val rows = filtered.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { preset ->
                            val isSelected = selectedBrandKey == preset.key
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = if (isSelected) BorderStroke(2.dp, PrimaryButtonDark) else BorderStroke(0.8.dp, Color(0xFFEAEAEF)),
                                onClick = { onSelectBrand(preset) },
                                modifier = Modifier
                                    .testTag("bill_brand_item_${preset.key}")
                                    .weight(1f)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        BillBrandAvatar(
                                            iconKey = preset.key,
                                            billName = preset.name,
                                            fallbackColor = Color(preset.colorHex),
                                            size = 46.dp,
                                            cornerRadius = 12.dp
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ObsidianInk,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryButtonDark),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
