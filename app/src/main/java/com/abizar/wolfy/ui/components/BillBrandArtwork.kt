package com.abizar.wolfy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.abizar.wolfy.R
import com.abizar.wolfy.ui.theme.LocalWolfyStrings
import com.abizar.wolfy.ui.theme.MutedInk
import com.abizar.wolfy.ui.theme.ObsidianInk
import com.abizar.wolfy.ui.theme.PrimaryButtonDark
import com.abizar.wolfy.ui.theme.SubtleInk
import com.abizar.wolfy.ui.theme.SubtleSurface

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
    // Utilities & Internet (14)
    BillBrandPreset("pln", "PLN", BillBrandCategory.UTILITIES_INTERNET, "Household", 0xFF0E6FA6, R.drawable.bill_brand_pln, listOf("pln", "listrik", "electricity")),
    BillBrandPreset("pdam", "PDAM", BillBrandCategory.UTILITIES_INTERNET, "Household", 0xFF1D7A8A, R.drawable.bill_brand_pdam, listOf("pdam", "tirta", "water", "air")),
    BillBrandPreset("pgn", "PGN Gas", BillBrandCategory.UTILITIES_INTERNET, "Household", 0xFF0B6BA8, R.drawable.bill_brand_pgn, listOf("pgn", "gas")),
    BillBrandPreset("bpjs", "BPJS Kesehatan", BillBrandCategory.UTILITIES_INTERNET, "Health", 0xFF147D54, R.drawable.bill_brand_bpjs, listOf("bpjs", "kesehatan")),
    BillBrandPreset("biznet", "Biznet", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFF4B5AD6, R.drawable.bill_brand_biznet, listOf("biznet")),
    BillBrandPreset("firstmedia", "First Media", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFF1D3E8A, R.drawable.bill_brand_firstmedia, listOf("first media", "firstmedia")),
    BillBrandPreset("myrepublic", "MyRepublic", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFF6B2D8F, R.drawable.bill_brand_myrepublic, listOf("myrepublic", "my republic")),
    BillBrandPreset("cbn", "CBN Fiber", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFF1A5BA6, R.drawable.bill_brand_cbn, listOf("cbn")),
    BillBrandPreset("iconnet", "ICONNET", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFF0D7490, R.drawable.bill_brand_iconnet, listOf("iconnet", "icon+")),
    BillBrandPreset("telkom", "Telkom IndiHome", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFFC81E1E, R.drawable.bill_brand_telkom, listOf("telkom", "indihome")),
    BillBrandPreset("telkomsel", "Telkomsel", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFFD91E18, R.drawable.bill_brand_telkomsel, listOf("telkomsel", "halo", "kartu halo"), paddingFraction = 0.04f),
    BillBrandPreset("xl", "XL Axiata", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFF0055A5, R.drawable.bill_brand_xl, listOf("xl", "axiata", "xl prioritas")),
    BillBrandPreset("indosat", "Indosat Ooredoo", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFFC42026, R.drawable.bill_brand_indosat, listOf("indosat", "im3", "ooredoo")),
    BillBrandPreset("smartfren", "Smartfren", BillBrandCategory.UTILITIES_INTERNET, "Internet", 0xFFCE1660, R.drawable.bill_brand_smartfren, listOf("smartfren")),

    // Streaming (13)
    BillBrandPreset("netflix", "Netflix", BillBrandCategory.STREAMING, "Subscriptions", 0xFFB71C1C, R.drawable.bill_brand_netflix, listOf("netflix")),
    BillBrandPreset("spotify", "Spotify", BillBrandCategory.STREAMING, "Subscriptions", 0xFF1B7D3A, R.drawable.bill_brand_spotify, listOf("spotify")),
    BillBrandPreset("youtube", "YouTube Premium", BillBrandCategory.STREAMING, "Subscriptions", 0xFFC62828, R.drawable.bill_brand_youtube, listOf("youtube", "yt premium")),
    BillBrandPreset("disneyplus", "Disney+ Hotstar", BillBrandCategory.STREAMING, "Subscriptions", 0xFF113CCF, R.drawable.bill_brand_disneyplus, listOf("disney", "hotstar")),
    BillBrandPreset("hbo_max", "HBO Max", BillBrandCategory.STREAMING, "Subscriptions", 0xFF4C1D95, R.drawable.bill_brand_hbo_max, listOf("hbo", "max")),
    BillBrandPreset("primevideo", "Prime Video", BillBrandCategory.STREAMING, "Subscriptions", 0xFF006D9E, R.drawable.bill_brand_primevideo, listOf("prime video", "amazon prime")),
    BillBrandPreset("appletv", "Apple TV+", BillBrandCategory.STREAMING, "Subscriptions", 0xFF1E1E22, R.drawable.bill_brand_appletv, listOf("apple tv", "appletv")),
    BillBrandPreset("vidio", "Vidio", BillBrandCategory.STREAMING, "Subscriptions", 0xFFD81B48, R.drawable.bill_brand_vidio, listOf("vidio")),
    BillBrandPreset("viu", "Viu", BillBrandCategory.STREAMING, "Subscriptions", 0xFFC98A00, R.drawable.bill_brand_viu, listOf("viu")),
    BillBrandPreset("wetv", "WeTV", BillBrandCategory.STREAMING, "Subscriptions", 0xFFD96B16, R.drawable.bill_brand_wetv, listOf("wetv")),
    BillBrandPreset("iqiyi", "iQIYI", BillBrandCategory.STREAMING, "Subscriptions", 0xFF0A8F3D, R.drawable.bill_brand_iqiyi, listOf("iqiyi")),
    BillBrandPreset("visionplus", "Vision+", BillBrandCategory.STREAMING, "Subscriptions", 0xFF1A2847, R.drawable.bill_brand_visionplus, listOf("vision+", "visionplus")),
    BillBrandPreset("cinemaxxi", "Cinema XXI", BillBrandCategory.STREAMING, "Subscriptions", 0xFF8C6B28, R.drawable.bill_brand_cinemaxxi, listOf("cinema xxi", "xxi", "mtix")),

    // AI & Cloud (16)
    BillBrandPreset("chatgpt", "ChatGPT Plus", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF147A5E, R.drawable.bill_brand_chatgpt, listOf("chatgpt", "openai")),
    BillBrandPreset("claude", "Claude Pro", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFFB85D38, R.drawable.bill_brand_claude, listOf("claude", "anthropic")),
    BillBrandPreset("googlegemini", "Google Gemini", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF2B6CB0, R.drawable.bill_brand_googlegemini, listOf("gemini")),
    BillBrandPreset("perplexity", "Perplexity Pro", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF1A6B72, R.drawable.bill_brand_perplexity, listOf("perplexity")),
    BillBrandPreset("deepseek", "DeepSeek", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF2855B8, R.drawable.bill_brand_deepseek, listOf("deepseek")),
    BillBrandPreset("microsoftcopilot", "Microsoft Copilot", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF2563EB, R.drawable.bill_brand_microsoftcopilot, listOf("copilot", "microsoft 365")),
    BillBrandPreset("icloud", "iCloud+", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF1E70D4, R.drawable.bill_brand_icloud, listOf("icloud", "apple one")),
    BillBrandPreset("googleone", "Google One", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF2B6CB0, R.drawable.bill_brand_googleone, listOf("google one", "google_one", "googleone")),
    BillBrandPreset("googlecloud", "Google Cloud", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF1E5CB3, R.drawable.bill_brand_googlecloud, listOf("google cloud", "gcp")),
    BillBrandPreset("adobe", "Adobe Creative Cloud", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFFC91C1C, R.drawable.bill_brand_adobe, listOf("adobe", "photoshop", "creative cloud")),
    BillBrandPreset("canva", "Canva Pro", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF0097B2, R.drawable.bill_brand_canva, listOf("canva")),
    BillBrandPreset("capcut", "CapCut Pro", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF1C1C1E, R.drawable.bill_brand_capcut, listOf("capcut")),
    BillBrandPreset("notion", "Notion", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF28282C, R.drawable.bill_brand_notion, listOf("notion")),
    BillBrandPreset("zoom", "Zoom", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF2D8CFF, R.drawable.bill_brand_zoom, listOf("zoom")),
    BillBrandPreset("discord", "Discord Nitro", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF5865F2, R.drawable.bill_brand_discord, listOf("discord", "nitro")),
    BillBrandPreset("duolingo", "Duolingo Super", BillBrandCategory.AI_CLOUD, "Subscriptions", 0xFF479F1A, R.drawable.bill_brand_duolingo, listOf("duolingo")),

    // PayLater & Wallet (8)
    BillBrandPreset("shopee", "Shopee PayLater", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFFD94423, R.drawable.bill_brand_shopee, listOf("shopee paylater", "spaylater", "shopee")),
    BillBrandPreset("shopeepay", "ShopeePay", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFFE64A19, R.drawable.bill_brand_shopeepay, listOf("shopeepay")),
    BillBrandPreset("kredivo", "Kredivo", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFF1677B8, R.drawable.bill_brand_kredivo, listOf("kredivo")),
    BillBrandPreset("akulaku", "Akulaku", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFFD82B28, R.drawable.bill_brand_akulaku, listOf("akulaku")),
    BillBrandPreset("atome", "Atome", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFF28282C, R.drawable.bill_brand_atome, listOf("atome")),
    BillBrandPreset("dana", "DANA", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFF118EEA, R.drawable.bill_brand_dana, listOf("dana")),
    BillBrandPreset("ovo", "OVO", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFF4C3494, R.drawable.bill_brand_ovo, listOf("ovo")),
    BillBrandPreset("linkaja", "LinkAja", BillBrandCategory.PAYLATER_EWALLET, "Installment", 0xFFD9232E, R.drawable.bill_brand_linkaja, listOf("linkaja")),

    // Shopping (4)
    BillBrandPreset("tokopedia", "Tokopedia", BillBrandCategory.SHOPPING, "Household", 0xFF2B8A3E, R.drawable.bill_brand_tokopedia, listOf("tokopedia", "tokped")),
    BillBrandPreset("lazada", "Lazada", BillBrandCategory.SHOPPING, "Household", 0xFF1B3A8A, R.drawable.bill_brand_lazada, listOf("lazada", "lazpaylater")),
    BillBrandPreset("blibli", "Blibli", BillBrandCategory.SHOPPING, "Household", 0xFF0072CE, R.drawable.bill_brand_blibli, listOf("blibli")),
    BillBrandPreset("bukalapak", "Bukalapak", BillBrandCategory.SHOPPING, "Household", 0xFFC91C4A, R.drawable.bill_brand_bukalapak, listOf("bukalapak")),

    // Transport & Travel (8)
    BillBrandPreset("gojek", "Gojek", BillBrandCategory.TRANSPORT_TRAVEL, "Household", 0xFF00880D, R.drawable.bill_brand_gojek, listOf("gojek", "goplus", "gopay")),
    BillBrandPreset("grab", "Grab", BillBrandCategory.TRANSPORT_TRAVEL, "Household", 0xFF009B4D, R.drawable.bill_brand_grab, listOf("grab")),
    BillBrandPreset("grabunlimited", "GrabUnlimited", BillBrandCategory.TRANSPORT_TRAVEL, "Subscriptions", 0xFF008846, R.drawable.bill_brand_grabunlimited, listOf("grabunlimited", "grab unlimited")),
    BillBrandPreset("bluebird", "Bluebird", BillBrandCategory.TRANSPORT_TRAVEL, "Household", 0xFF0066B3, R.drawable.bill_brand_bluebird, listOf("bluebird")),
    BillBrandPreset("indrive", "inDrive", BillBrandCategory.TRANSPORT_TRAVEL, "Household", 0xFF4D8A14, R.drawable.bill_brand_indrive, listOf("indrive")),
    BillBrandPreset("maxim", "Maxim", BillBrandCategory.TRANSPORT_TRAVEL, "Household", 0xFFC48A00, R.drawable.bill_brand_maxim, listOf("maxim")),
    BillBrandPreset("traveloka", "Traveloka", BillBrandCategory.TRANSPORT_TRAVEL, "Installment", 0xFF1576C4, R.drawable.bill_brand_traveloka, listOf("traveloka", "tpaylater")),
    BillBrandPreset("tiket", "tiket.com", BillBrandCategory.TRANSPORT_TRAVEL, "Household", 0xFF0064D2, R.drawable.bill_brand_tiket, listOf("tiket", "tiket.com")),

    // Gaming & Health (5)
    BillBrandPreset("googleplay", "Google Play Pass", BillBrandCategory.GAMING_HEALTH, "Subscriptions", 0xFF1A73E8, R.drawable.bill_brand_googleplay, listOf("google play", "play pass", "googleplay")),
    BillBrandPreset("steam", "Steam", BillBrandCategory.GAMING_HEALTH, "Subscriptions", 0xFF1B2838, R.drawable.bill_brand_steam, listOf("steam")),
    BillBrandPreset("roblox", "Roblox Premium", BillBrandCategory.GAMING_HEALTH, "Subscriptions", 0xFF232527, R.drawable.bill_brand_roblox, listOf("roblox")),
    BillBrandPreset("mobilelegends", "Mobile Legends", BillBrandCategory.GAMING_HEALTH, "Subscriptions", 0xFF283593, R.drawable.bill_brand_mobilelegends, listOf("mobile legends", "mlbb", "starlight")),
    BillBrandPreset("halodoc", "Halodoc", BillBrandCategory.GAMING_HEALTH, "Health", 0xFFD91E5B, R.drawable.bill_brand_halodoc, listOf("halodoc"))
)

private val BillBrandByKey: Map<String, BillBrandPreset> =
    AllBillBrandPresets.associateBy { it.key }

fun findBillBrand(iconKey: String, billName: String = ""): BillBrandPreset? {
    val normalizedKey = iconKey.trim().lowercase()
    BillBrandByKey[normalizedKey]?.let { return it }

    when (normalizedKey) {
        "google_one" -> return BillBrandByKey["googleone"]
        "cloud" -> if (billName.contains("icloud", ignoreCase = true)) return BillBrandByKey["icloud"]
    }

    if (billName.isBlank()) return null
    val lowerName = billName.trim().lowercase()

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
            SolarIcon(
                iconRes = iconForKey(iconKey),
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
    val s = LocalWolfyStrings.current
    val isId = s.langCode == "id"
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
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SolarIcon(SolarIcons.Close, contentDescription = s.close, tint = ObsidianInk, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = if (isId) "Pilih Brand Tagihan" else "Choose Bill Brand",
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianInk
            )
            if (selectedBrandKey != null) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = SubtleSurface,
                    onClick = { onSelectBrand(null) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = if (isId) "Hapus" else "Clear",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else {
                Spacer(Modifier.size(44.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SolarIcon(SolarIcons.Search, contentDescription = null, tint = MutedInk, modifier = Modifier.size(20.dp))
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
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (search.isEmpty()) {
                                Text(
                                    if (isId) "Cari PLN, Netflix, Biznet, SPayLater..." else "Search PLN, Netflix, Biznet, SPayLater...",
                                    color = SubtleInk,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            inner()
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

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
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bill_brand_cat_${cat.lowercase().replace(" ", "_")}")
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
                    Text(
                        if (isId) "Brand tagihan tidak ditemukan." else "No matching bill brands found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk
                    )
                }
            }
        } else {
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
                                    .minimumInteractiveComponentSize()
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
                                            SolarIcon(SolarIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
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
