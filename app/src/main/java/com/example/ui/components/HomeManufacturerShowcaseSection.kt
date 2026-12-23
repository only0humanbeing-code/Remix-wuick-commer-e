package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BritanniaBrandCatalog
import com.example.data.local.DaburBrandCatalog
import com.example.data.local.HulBrandCatalog
import com.example.data.local.ItcBrandCatalog
import com.example.data.local.ManufacturerLogoRegistry
import com.example.data.local.PepsiCoBrandCatalog
import com.example.model.Brand
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickMuted

private val ManufacturerMedallionBlue = Color(0xFF0B50A3)
private val LovedBrandNavyBorder = Color(0xFF1D428A)

/**
 * Curated spotlight order so iconic corporate brands with crisp bundled official logos
 * headline the Shop by Manufacturer carousel on Home.
 */
internal val FeaturedManufacturerSpotlightOrder: List<String> = listOf(
    "brand_pg",
    "brand_reckitt",
    "brand_cocacola",
    "brand_itc",
    "brand_hul",
    "brand_nestle",
    "brand_tata",
    "brand_britannia",
    "brand_dabur",
    "brand_pepsico",
    "brand_amul",
    "brand_parle",
    "brand_haldiram",
    "brand_mondelez",
    "brand_godrej",
    "brand_colgate",
    "brand_marico",
    "brand_patanjali",
    "brand_loreal",
    "brand_mdh",
    "brand_bisleri",
    "brand_mother_dairy",
    "brand_bikano",
    "brand_emami",
    "brand_ds_group",
    "brand_adani",
    "brand_kenvue",
    "brand_kellogg",
    "brand_ferrero",
    "brand_droetker",
    "brand_orkla",
    "brand_veeba",
    "brand_zydus",
    "brand_himalaya",
    "brand_parle_agro",
    "brand_perfetti",
    "brand_mars",
    "brand_pidilite",
    "brand_sc_johnson",
    "brand_haleon",
    "brand_unibic",
    "brand_goldiee",
    "brand_rajdhani",
    "brand_desai_brothers",
    "brand_cargill",
    "brand_jyothy_labs",
    "brand_cavinkare",
    "brand_doms",
    "brand_duracell",
    "brand_redbull"
)

/**
 * Festive Shop by Manufacturer card matching the signature retail showcase:
 * white rounded tile with celebratory confetti ribbons bursting from the top corners,
 * framing a prominent white circular medallion with a bold royal-blue ring and official logo.
 */
@Composable
fun ManufacturerConfettiMedallionCard(
    brand: Brand,
    ownedBrandCount: Int,
    skuCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val localLogoRes = remember(brand.id, brand.name) {
        ManufacturerLogoRegistry.resolveLogoRes(brand.id, brand.name)
    }
    val brandsLabel = if (ownedBrandCount == 1) "1 Brand" else "$ownedBrandCount Brands"

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.8.dp, if (isDark) colorScheme.outline else Color(0xFFE7EDF5)),
        shadowElevation = 2.dp,
        modifier = modifier
            .width(142.dp)
            .testTag("home_brand_${brand.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)),
                contentAlignment = Alignment.Center
            ) {
                FestiveCornerConfettiBackdrop(modifier = Modifier.fillMaxSize())

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(2.8.dp, ManufacturerMedallionBlue),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(106.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (localLogoRes != null) 9.dp else 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (localLogoRes != null) {
                            Image(
                                painter = painterResource(id = localLogoRes),
                                contentDescription = "${brand.name} official logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            CrispInternetLogoImage(
                                url = brand.logoUrl,
                                contentDescription = "${brand.name} logo",
                                contentScale = ContentScale.Fit,
                                minIntrinsicPx = 64f,
                                allowHighResFavicon = true,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                BrandCustomEmblemFallback(
                                    brand = brand,
                                    compact = false
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = brand.name,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "$brandsLabel • $skuCount SKUs",
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (ownedBrandCount > 1) colorScheme.primary else colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}

@Composable
private fun FestiveCornerConfettiBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val w = size.width
        val h = size.height

        val teal = Color(0xFF00B894)
        val amber = Color(0xFFF59E0B)
        val coralPink = Color(0xFFEC4899)
        val skyBlue = Color(0xFF2563EB)
        val limeGreen = Color(0xFF22C55E)

        // Top-left teal wavy ribbon streamer
        val leftTealRibbon = Path().apply {
            moveTo(w * 0.04f, h * 0.14f)
            cubicTo(w * 0.10f, h * 0.08f, w * 0.13f, h * 0.24f, w * 0.19f, h * 0.22f)
            cubicTo(w * 0.22f, h * 0.21f, w * 0.24f, h * 0.28f, w * 0.27f, h * 0.30f)
        }
        drawPath(
            path = leftTealRibbon,
            color = teal,
            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
        )

        // Top-left golden streamer
        val leftGoldRibbon = Path().apply {
            moveTo(w * 0.22f, h * 0.04f)
            cubicTo(w * 0.27f, h * 0.10f, w * 0.20f, h * 0.17f, w * 0.26f, h * 0.22f)
        }
        drawPath(
            path = leftGoldRibbon,
            color = amber,
            style = Stroke(width = w * 0.015f, cap = StrokeCap.Round)
        )

        // Mid-left coral ribbon
        val leftCoralRibbon = Path().apply {
            moveTo(w * 0.02f, h * 0.42f)
            cubicTo(w * 0.09f, h * 0.50f, w * 0.14f, h * 0.38f, w * 0.21f, h * 0.42f)
        }
        drawPath(
            path = leftCoralRibbon,
            color = coralPink.copy(alpha = 0.88f),
            style = Stroke(width = w * 0.016f, cap = StrokeCap.Round)
        )

        // Top-right teal wavy ribbon streamer (mirrored celebration burst)
        val rightTealRibbon = Path().apply {
            moveTo(w * 0.96f, h * 0.13f)
            cubicTo(w * 0.89f, h * 0.11f, w * 0.87f, h * 0.25f, w * 0.81f, h * 0.23f)
            cubicTo(w * 0.78f, h * 0.22f, w * 0.76f, h * 0.29f, w * 0.73f, h * 0.31f)
        }
        drawPath(
            path = rightTealRibbon,
            color = teal,
            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
        )

        // Top-right golden streamer
        val rightGoldRibbon = Path().apply {
            moveTo(w * 0.76f, h * 0.04f)
            cubicTo(w * 0.72f, h * 0.11f, w * 0.79f, h * 0.17f, w * 0.74f, h * 0.22f)
        }
        drawPath(
            path = rightGoldRibbon,
            color = amber,
            style = Stroke(width = w * 0.015f, cap = StrokeCap.Round)
        )

        // Mid-right coral ribbon
        val rightCoralRibbon = Path().apply {
            moveTo(w * 0.98f, h * 0.40f)
            cubicTo(w * 0.91f, h * 0.48f, w * 0.86f, h * 0.36f, w * 0.79f, h * 0.41f)
        }
        drawPath(
            path = rightCoralRibbon,
            color = coralPink.copy(alpha = 0.88f),
            style = Stroke(width = w * 0.016f, cap = StrokeCap.Round)
        )

        // Confetti dots & sparkle flecks in top-left & top-right corners
        val dots = listOf(
            Triple(0.08f, 0.08f, skyBlue),
            Triple(0.15f, 0.06f, coralPink),
            Triple(0.05f, 0.26f, amber),
            Triple(0.13f, 0.32f, limeGreen),
            Triple(0.09f, 0.54f, teal),
            Triple(0.15f, 0.62f, skyBlue),
            Triple(0.31f, 0.08f, amber),
            Triple(0.91f, 0.07f, coralPink),
            Triple(0.84f, 0.06f, skyBlue),
            Triple(0.94f, 0.27f, amber),
            Triple(0.87f, 0.33f, limeGreen),
            Triple(0.91f, 0.53f, teal),
            Triple(0.85f, 0.61f, coralPink),
            Triple(0.69f, 0.08f, skyBlue)
        )
        dots.forEachIndexed { idx, (fx, fy, color) ->
            val r = if (idx % 3 == 0) w * 0.014f else w * 0.010f
            drawCircle(
                color = color.copy(alpha = 0.88f),
                radius = r,
                center = Offset(w * fx, h * fy)
            )
        }

        // Crisp mini confetti triangles
        val leftTri = Path().apply {
            moveTo(w * 0.09f, h * 0.35f)
            lineTo(w * 0.13f, h * 0.37f)
            lineTo(w * 0.095f, h * 0.40f)
            close()
        }
        drawPath(leftTri, color = limeGreen)

        val rightTri = Path().apply {
            moveTo(w * 0.91f, h * 0.34f)
            lineTo(w * 0.87f, h * 0.37f)
            lineTo(w * 0.905f, h * 0.40f)
            close()
        }
        drawPath(rightTri, color = amber)
    }
}

private data class LovedConsumerBrandItem(
    val slug: String,
    val displayName: String,
    val parentBrandId: String,
    val subBrandName: String,
    @DrawableRes val logoRes: Int,
    val isCircularBadge: Boolean = false
)

private val CuratedBrandsYouLove: List<LovedConsumerBrandItem> = listOf(
    LovedConsumerBrandItem("aashirvaad", "Aashirvaad", ItcBrandCatalog.PARENT_BRAND_ID, "Aashirvaad", R.drawable.logo_itc_aashirvaad),
    LovedConsumerBrandItem("surf_excel", "Surf excel", HulBrandCatalog.PARENT_BRAND_ID, "Surf excel", R.drawable.logo_hul_surf_excel),
    LovedConsumerBrandItem("lays", "Lay's", PepsiCoBrandCatalog.PARENT_BRAND_ID, "Lay's", R.drawable.logo_pepsico_lays),
    LovedConsumerBrandItem("good_day", "Good Day", BritanniaBrandCatalog.PARENT_BRAND_ID, "Good Day", R.drawable.logo_britannia_good_day),
    LovedConsumerBrandItem("dove", "Dove", HulBrandCatalog.PARENT_BRAND_ID, "Dove", R.drawable.logo_hul_dove, isCircularBadge = true),
    LovedConsumerBrandItem("bingo", "Bingo!", ItcBrandCatalog.PARENT_BRAND_ID, "Bingo!", R.drawable.logo_itc_bingo),
    LovedConsumerBrandItem("real", "Real Juice", DaburBrandCatalog.PARENT_BRAND_ID, "Real Fruit Power", R.drawable.logo_dabur_real),
    LovedConsumerBrandItem("kurkure", "Kurkure", PepsiCoBrandCatalog.PARENT_BRAND_ID, "Kurkure", R.drawable.logo_pepsico_kurkure),
    LovedConsumerBrandItem("dark_fantasy", "Dark Fantasy", ItcBrandCatalog.PARENT_BRAND_ID, "Sunfeast Dark Fantasy", R.drawable.logo_itc_dark_fantasy),
    LovedConsumerBrandItem("horlicks", "Horlicks", HulBrandCatalog.PARENT_BRAND_ID, "Horlicks", R.drawable.logo_hul_horlicks),
    LovedConsumerBrandItem("bourbon", "Bourbon", BritanniaBrandCatalog.PARENT_BRAND_ID, "Bourbon", R.drawable.logo_britannia_bourbon),
    LovedConsumerBrandItem("kissan", "Kissan", HulBrandCatalog.PARENT_BRAND_ID, "Kissan", R.drawable.logo_hul_kissan),
    LovedConsumerBrandItem("pepsi", "Pepsi", PepsiCoBrandCatalog.PARENT_BRAND_ID, "Pepsi", R.drawable.logo_pepsico_pepsi),
    LovedConsumerBrandItem("dabur_honey", "Dabur Honey", DaburBrandCatalog.PARENT_BRAND_ID, "Dabur Honey", R.drawable.logo_dabur_honey),
    LovedConsumerBrandItem("yippee", "YiPPee!", ItcBrandCatalog.PARENT_BRAND_ID, "Sunfeast YiPPee!", R.drawable.logo_itc_yippee),
    LovedConsumerBrandItem("lakme", "Lakmé", HulBrandCatalog.PARENT_BRAND_ID, "LAKMÉ", R.drawable.logo_hul_lakme, isCircularBadge = true),
    LovedConsumerBrandItem("tropicana", "Tropicana", PepsiCoBrandCatalog.PARENT_BRAND_ID, "Tropicana", R.drawable.logo_pepsico_tropicana),
    LovedConsumerBrandItem("marie_gold", "Marie Gold", BritanniaBrandCatalog.PARENT_BRAND_ID, "Marie Gold", R.drawable.logo_britannia_marie_gold),
    LovedConsumerBrandItem("vim", "Vim", HulBrandCatalog.PARENT_BRAND_ID, "Vim", R.drawable.logo_hul_vim),
    LovedConsumerBrandItem("lifebuoy", "Lifebuoy", HulBrandCatalog.PARENT_BRAND_ID, "Lifebuoy", R.drawable.logo_hul_lifebuoy, isCircularBadge = true),
    LovedConsumerBrandItem("chyawanprash", "Chyawanprash", DaburBrandCatalog.PARENT_BRAND_ID, "Dabur Chyawanprash", R.drawable.logo_dabur_chyawanprash),
    LovedConsumerBrandItem("vaseline", "Vaseline", HulBrandCatalog.PARENT_BRAND_ID, "Vaseline", R.drawable.logo_hul_vaseline, isCircularBadge = true),
    LovedConsumerBrandItem("red_label", "Red Label", HulBrandCatalog.PARENT_BRAND_ID, "Brooke Bond Red Label", R.drawable.logo_hul_red_label),
    LovedConsumerBrandItem("classmate", "Classmate", ItcBrandCatalog.PARENT_BRAND_ID, "Classmate", R.drawable.logo_itc_classmate)
)

/**
 * "BRANDS You Love" circular brand medallion strip displayed directly below
 * "Shop by Manufacturer" on Home, mirroring the clean navy-ringed brand circle aesthetic.
 */
@Composable
fun BrandsYouLoveRow(
    onSubBrandDirectClick: (parentBrandId: String, subBrandName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val medallionRingColor = if (isDark) Color(0xFF60A5FA).copy(alpha = 0.72f) else LovedBrandNavyBorder

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "BRANDS You Love",
            fontSize = 16.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_brands_you_love_carousel")
        ) {
            items(
                items = CuratedBrandsYouLove,
                key = { it.slug }
            ) { item ->
                Column(
                    modifier = Modifier
                        .width(104.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSubBrandDirectClick(item.parentBrandId, item.subBrandName) }
                        .padding(vertical = 2.dp)
                        .testTag("home_loved_brand_${item.slug}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.35.dp, medallionRingColor),
                        shadowElevation = 1.dp,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (item.isCircularBadge) 4.dp else 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = item.logoRes),
                                contentDescription = "${item.displayName} brand logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.displayName,
                        fontSize = 11.5.sp,
                        lineHeight = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}
