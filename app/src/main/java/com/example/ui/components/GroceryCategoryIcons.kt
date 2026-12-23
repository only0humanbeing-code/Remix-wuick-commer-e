package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Category
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary

enum class GroceryIconArtKind {
    ALL,
    VEGETABLES,
    FRUITS,
    DAIRY,
    STAPLES,
    SPICES_OIL,
    SNACKS,
    DRINKS,
    BAKERY,
    BREAKFAST,
    FROZEN,
    CLEANING,
    PERSONAL_CARE,
    EGGS_MEAT,
    BABY_CARE
}

data class GroceryCategoryPalette(
    val artKind: GroceryIconArtKind,
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color
)

fun resolveGroceryCategoryPalette(
    iconKeyOrLabel: String,
    fallbackColorHex: Long? = null
): GroceryCategoryPalette {
    val key = iconKeyOrLabel.trim().lowercase()
    return when {
        key == "all" || key == "all categories" -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.ALL,
            bgTop = Color(0xFFE7F9EE),
            bgBottom = Color(0xFFC8F0D8),
            accent = QuickGreen
        )
        key == "veg" || listOf("vegetable", "veggie", "herbs", "salad", "potato", "onion", "tomato").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.VEGETABLES,
            bgTop = Color(0xFFE6FAEC),
            bgBottom = Color(0xFFC2F0D0),
            accent = Color(0xFF15803D)
        )
        key == "fruits" || listOf("fruit", "mango", "apple", "banana", "berry", "citrus").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.FRUITS,
            bgTop = Color(0xFFFFEFE5),
            bgBottom = Color(0xFFFFD6BF),
            accent = Color(0xFFEA580C)
        )
        key == "dairy" || listOf("dairy", "milk", "curd", "paneer", "butter", "cheese", "bread").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.DAIRY,
            bgTop = Color(0xFFE8F4FF),
            bgBottom = Color(0xFFC7E4FF),
            accent = Color(0xFF0284C7)
        )
        key == "staples" || listOf("atta", "rice", "dal", "pulse", "grain", "flour", "staple", "sugar", "salt", "besan", "sooji").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.STAPLES,
            bgTop = Color(0xFFFFF5DF),
            bgBottom = Color(0xFFFDE3B0),
            accent = Color(0xFFB45309)
        )
        key == "spices" || listOf("masala", "spice", "oil", "ghee", "edible", "dry fruit", "pickle").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.SPICES_OIL,
            bgTop = Color(0xFFFFEAEA),
            bgBottom = Color(0xFFFFCBCB),
            accent = Color(0xFFDC2626)
        )
        key == "snacks" || listOf("snack", "chips", "namkeen", "bhujia", "noodle", "pasta", "ketchup", "sauce", "chocolate", "sweet").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.SNACKS,
            bgTop = Color(0xFFFFF2DB),
            bgBottom = Color(0xFFFFDCA3),
            accent = Color(0xFFD97706)
        )
        key == "drinks" || listOf("tea", "coffee", "juice", "drink", "beverage", "water", "soda", "cola").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.DRINKS,
            bgTop = Color(0xFFE4F8F5),
            bgBottom = Color(0xFFBBECE4),
            accent = Color(0xFF0F766E)
        )
        key == "bakery" || listOf("biscuit", "cookie", "cake", "rusk", "bakery", "pastry", "muffin").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.BAKERY,
            bgTop = Color(0xFFFCEBF4),
            bgBottom = Color(0xFFF9CEE5),
            accent = Color(0xFFDB2777)
        )
        key == "breakfast" || listOf("breakfast", "oat", "cereal", "muesli", "honey", "jam", "spread", "gourmet").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.BREAKFAST,
            bgTop = Color(0xFFEDF2FF),
            bgBottom = Color(0xFFD2DFFF),
            accent = Color(0xFF2563EB)
        )
        key == "frozen" || listOf("ice cream", "frozen", "momo", "nugget", "cold").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.FROZEN,
            bgTop = Color(0xFFE6F7FF),
            bgBottom = Color(0xFFBEE9FF),
            accent = Color(0xFF0369A1)
        )
        key == "cleaning" || listOf("clean", "detergent", "wash", "household", "home", "disinfect", "tissue", "paper", "kitchen", "utensil").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.CLEANING,
            bgTop = Color(0xFFE6FBF2),
            bgBottom = Color(0xFFBCEFD9),
            accent = Color(0xFF059669)
        )
        key == "personal" || listOf("personal", "beauty", "bath", "hair", "oral", "skin", "soap", "shampoo", "deo", "ayurveda", "wellness", "health").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.PERSONAL_CARE,
            bgTop = Color(0xFFF3EBFF),
            bgBottom = Color(0xFFE0CEFF),
            accent = Color(0xFF7C3AED)
        )
        listOf("egg", "meat", "fish", "chicken", "poultry").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.EGGS_MEAT,
            bgTop = Color(0xFFFFEDED),
            bgBottom = Color(0xFFFFD0D0),
            accent = Color(0xFFB91C1C)
        )
        listOf("baby", "diaper", "hygiene", "feminine").any { it in key } -> GroceryCategoryPalette(
            artKind = GroceryIconArtKind.BABY_CARE,
            bgTop = Color(0xFFFFECF2),
            bgBottom = Color(0xFFFFCEDE),
            accent = Color(0xFFE11D48)
        )
        else -> {
            val baseBg = if (fallbackColorHex != null) Color(fallbackColorHex) else Color(0xFFE8F7EA)
            GroceryCategoryPalette(
                artKind = GroceryIconArtKind.ALL,
                bgTop = baseBg,
                bgBottom = baseBg.copy(alpha = 0.72f),
                accent = QuickGreen
            )
        }
    }
}

/**
 * Illustrated multi-color grocery category icon rendered in crisp resolution-independent
 * Compose Canvas inside a soft gradient squircle medallion.
 */
@Composable
fun GroceryCategoryIconMedallion(
    iconKeyOrLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    selected: Boolean = false,
    fallbackColorHex: Long? = null
) {
    val palette = remember(iconKeyOrLabel, fallbackColorHex) {
        resolveGroceryCategoryPalette(iconKeyOrLabel, fallbackColorHex)
    }
    val cornerRadius = (size.value * 0.30f).dp
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.accent else palette.accent.copy(alpha = 0.24f),
        animationSpec = tween(180),
        label = "medallion_border"
    )

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = BorderStroke(if (selected) 1.8.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = if (selected) {
                            listOf(palette.bgTop, palette.bgBottom)
                        } else {
                            listOf(Color.White, palette.bgTop)
                        }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(size * 0.16f)
            ) {
                // Subtle warm specular orb behind icon
                drawCircle(
                    color = Color.White.copy(alpha = if (selected) 0.52f else 0.72f),
                    radius = this.size.minDimension * 0.48f,
                    center = Offset(this.size.width * 0.42f, this.size.height * 0.38f)
                )
                drawGroceryArt(palette.artKind, palette.accent)
            }
        }
    }
}

/**
 * Horizontally scrolling illustrated category navigation bar for ProductListScreen.
 * Features All + every grocery category with bespoke multi-color icons, active spring pill,
 * and automatic smooth centering when selection changes.
 */
@Composable
fun ProductListCategoryIconStrip(
    categories: List<Category>,
    selectedCategoryId: String?,
    onCategorySelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val selectedIndex = remember(categories, selectedCategoryId) {
        if (selectedCategoryId == null) 0
        else (categories.indexOfFirst { it.id == selectedCategoryId } + 1).coerceAtLeast(0)
    }

    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem((selectedIndex - 1).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_list_category_strip")
    ) {
        item(key = "__all_categories__") {
            ProductListCategoryTile(
                label = "All Items",
                iconKeyOrLabel = "all",
                fallbackColorHex = 0xFFE8F7EA,
                isSelected = selectedCategoryId == null,
                onClick = { onCategorySelect(null) },
                testTag = "product_list_category_all"
            )
        }

        itemsIndexed(categories, key = { _, cat -> cat.id }) { _, cat ->
            val isSelected = selectedCategoryId == cat.id
            ProductListCategoryTile(
                label = shortCategoryChipTitle(cat.name),
                iconKeyOrLabel = cat.iconKey.ifBlank { cat.name },
                fallbackColorHex = cat.colorHex,
                isSelected = isSelected,
                onClick = { onCategorySelect(if (isSelected) null else cat.id) },
                testTag = "product_list_category_${cat.id}"
            )
        }
    }
}

@Composable
private fun ProductListCategoryTile(
    label: String,
    iconKeyOrLabel: String,
    fallbackColorHex: Long?,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = remember(iconKeyOrLabel, fallbackColorHex) {
        resolveGroceryCategoryPalette(iconKeyOrLabel, fallbackColorHex)
    }
    val indicatorWidth by animateDpAsState(
        targetValue = if (isSelected) 30.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pl_cat_indicator"
    )
    val tileBg by animateColorAsState(
        targetValue = if (isSelected) palette.bgTop.copy(alpha = 0.72f) else Color.Transparent,
        animationSpec = tween(180),
        label = "pl_cat_tile_bg"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) QuickGreenDark else QuickSlateSecondary,
        animationSpec = tween(180),
        label = "pl_cat_label"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = 68.dp, max = 86.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tileBg)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accent),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 5.dp, vertical = 5.dp)
            .semantics {
                selected = isSelected
                contentDescription = "Filter category $label"
            }
            .testTag(testTag)
    ) {
        GroceryCategoryIconMedallion(
            iconKeyOrLabel = iconKeyOrLabel,
            size = 46.dp,
            selected = isSelected,
            fallbackColorHex = fallbackColorHex
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) QuickSlate else labelColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (isSelected) palette.accent else Color.Transparent)
        )
    }
}

private fun shortCategoryChipTitle(name: String): String = when (name) {
    "Fresh Vegetables" -> "Vegetables"
    "Fresh Fruits" -> "Fresh Fruits"
    "Dairy & Bread" -> "Dairy & Bread"
    "Atta, Rice & Dal" -> "Atta & Rice"
    "Masala & Oil" -> "Masala & Oil"
    "Snacks & Namkeen" -> "Snacks"
    "Tea, Coffee & Juice" -> "Beverages"
    "Biscuits & Cakes" -> "Biscuits"
    "Breakfast & Oats" -> "Breakfast"
    "Ice Cream & Frozen" -> "Frozen"
    "Home & Cleaning" -> "Cleaning"
    "Personal Care" -> "Personal Care"
    else -> name
}

private fun DrawScope.drawGroceryArt(kind: GroceryIconArtKind, accent: Color) {
    val w = size.width
    val h = size.height

    when (kind) {
        GroceryIconArtKind.ALL -> {
            // Crisp 4-tile emerald showcase grid
            val gap = w * 0.11f
            val box = (w - gap * 3f) / 2f
            val r = CornerRadius(box * 0.30f, box * 0.30f)
            drawRoundRect(QuickGreen, Offset(gap, gap), Size(box, box), r)
            drawRoundRect(Color(0xFFEA580C), Offset(gap * 2 + box, gap), Size(box, box), r)
            drawRoundRect(Color(0xFF0284C7), Offset(gap, gap * 2 + box), Size(box, box), r)
            drawRoundRect(Color(0xFFD97706), Offset(gap * 2 + box, gap * 2 + box), Size(box, box), r)
        }

        GroceryIconArtKind.VEGETABLES -> {
            // Crisp orange carrot + lush green leafy broccoli/herb cluster
            drawCircle(Color(0xFF16A34A), radius = w * 0.23f, center = Offset(w * 0.33f, h * 0.44f))
            drawCircle(Color(0xFF22C55E), radius = w * 0.19f, center = Offset(w * 0.48f, h * 0.36f))
            drawRoundRect(
                color = Color(0xFF15803D),
                topLeft = Offset(w * 0.34f, h * 0.56f),
                size = Size(w * 0.14f, h * 0.28f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            // Carrot silhouette angled right
            val carrot = Path().apply {
                moveTo(w * 0.54f, h * 0.38f)
                lineTo(w * 0.84f, h * 0.44f)
                lineTo(w * 0.62f, h * 0.88f)
                close()
            }
            drawPath(carrot, color = Color(0xFFF97316))
            // Carrot leafy sprout
            drawLine(Color(0xFF15803D), Offset(w * 0.69f, h * 0.40f), Offset(w * 0.72f, h * 0.18f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
            drawLine(Color(0xFF22C55E), Offset(w * 0.69f, h * 0.40f), Offset(w * 0.84f, h * 0.24f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        }

        GroceryIconArtKind.FRUITS -> {
            // Glossy red apple + sunny citrus slice behind
            drawCircle(Color(0xFFFACC15), radius = w * 0.26f, center = Offset(w * 0.67f, h * 0.40f))
            drawCircle(Color(0xFFFEF08A), radius = w * 0.19f, center = Offset(w * 0.67f, h * 0.40f))
            // Apple twin lobes
            drawCircle(Color(0xFFEF4444), radius = w * 0.24f, center = Offset(w * 0.37f, h * 0.58f))
            drawCircle(Color(0xFFDC2626), radius = w * 0.24f, center = Offset(w * 0.54f, h * 0.58f))
            drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.42f), radius = w * 0.07f, center = Offset(w * 0.32f, h * 0.49f))
            // Stem + bright leaf
            drawLine(Color(0xFF78350F), Offset(w * 0.45f, h * 0.36f), Offset(w * 0.49f, h * 0.18f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
            val leaf = Path().apply {
                moveTo(w * 0.48f, h * 0.28f)
                quadraticTo(w * 0.66f, h * 0.14f, w * 0.68f, h * 0.32f)
                quadraticTo(w * 0.56f, h * 0.36f, w * 0.48f, h * 0.28f)
                close()
            }
            drawPath(leaf, Color(0xFF16A34A))
        }

        GroceryIconArtKind.DAIRY -> {
            // Crisp sky-blue milk bottle + golden bread loaf silhouette
            drawRoundRect(
                color = Color(0xFFF59E0B),
                topLeft = Offset(w * 0.48f, h * 0.40f),
                size = Size(w * 0.40f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
            drawRoundRect(
                color = Color(0xFFFEF3C7),
                topLeft = Offset(w * 0.54f, h * 0.48f),
                size = Size(w * 0.28f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            // Milk bottle front-left
            drawRoundRect(
                color = Color(0xFFFFFFFF),
                topLeft = Offset(w * 0.16f, h * 0.32f),
                size = Size(w * 0.38f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(w * 0.16f, h * 0.52f),
                size = Size(w * 0.38f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawRoundRect(
                color = Color(0xFF0369A1),
                topLeft = Offset(w * 0.24f, h * 0.16f),
                size = Size(w * 0.22f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(w * 0.16f, h * 0.32f),
                size = Size(w * 0.38f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = Stroke(width = w * 0.045f)
            )
        }

        GroceryIconArtKind.STAPLES -> {
            // Warm terracotta rice/grain bowl + golden wheat stalk
            drawArc(
                color = Color(0xFFB45309),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.12f, h * 0.24f),
                size = Size(w * 0.76f, h * 0.64f)
            )
            // Fluffy rice/grain mound
            drawArc(
                color = Color(0xFFFFFBEB),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.18f, h * 0.30f),
                size = Size(w * 0.64f, h * 0.44f)
            )
            // Bowl rim accent
            drawLine(
                color = Color(0xFFF59E0B),
                start = Offset(w * 0.14f, h * 0.56f),
                end = Offset(w * 0.86f, h * 0.56f),
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
            // Golden wheat grains
            drawCircle(Color(0xFFD97706), w * 0.055f, Offset(w * 0.42f, h * 0.22f))
            drawCircle(Color(0xFFF59E0B), w * 0.055f, Offset(w * 0.54f, h * 0.18f))
            drawCircle(Color(0xFFD97706), w * 0.055f, Offset(w * 0.63f, h * 0.26f))
        }

        GroceryIconArtKind.SPICES_OIL -> {
            // Golden oil droplet + vibrant red chili accent
            val drop = Path().apply {
                moveTo(w * 0.40f, h * 0.14f)
                cubicTo(w * 0.64f, h * 0.44f, w * 0.68f, h * 0.80f, w * 0.40f, h * 0.84f)
                cubicTo(w * 0.12f, h * 0.80f, w * 0.16f, h * 0.44f, w * 0.40f, h * 0.14f)
                close()
            }
            drawPath(drop, color = Color(0xFFF59E0B))
            drawCircle(Color(0xFFFEF3C7), radius = w * 0.07f, center = Offset(w * 0.33f, h * 0.56f))
            // Red spice chili curve right
            val chili = Path().apply {
                moveTo(w * 0.74f, h * 0.28f)
                quadraticTo(w * 0.90f, h * 0.56f, w * 0.58f, h * 0.84f)
                quadraticTo(w * 0.68f, h * 0.54f, w * 0.62f, h * 0.34f)
                close()
            }
            drawPath(chili, color = Color(0xFFDC2626))
            drawLine(Color(0xFF15803D), Offset(w * 0.68f, h * 0.31f), Offset(w * 0.74f, h * 0.18f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        }

        GroceryIconArtKind.SNACKS -> {
            // Crispy snack pouch + golden potato chip discs
            drawRoundRect(
                color = Color(0xFFEA580C),
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.52f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
            drawRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(w * 0.18f, h * 0.38f),
                size = Size(w * 0.52f, h * 0.24f)
            )
            drawCircle(Color(0xFFDC2626), w * 0.10f, Offset(w * 0.44f, h * 0.50f))
            // Overlapping golden chips on bottom-right
            drawCircle(Color(0xFFF59E0B), w * 0.16f, Offset(w * 0.74f, h * 0.66f))
            drawCircle(Color(0xFFFDE047), w * 0.13f, Offset(w * 0.72f, h * 0.72f))
        }

        GroceryIconArtKind.DRINKS -> {
            // Steaming teal chai/coffee cup + golden citrus garnish
            drawCircle(Color(0xFFF59E0B), w * 0.16f, Offset(w * 0.72f, h * 0.34f))
            drawRoundRect(
                color = Color(0xFF0F766E),
                topLeft = Offset(w * 0.16f, h * 0.36f),
                size = Size(w * 0.54f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
            // Cup handle
            drawArc(
                color = Color(0xFF0F766E),
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.58f, h * 0.44f),
                size = Size(w * 0.24f, h * 0.26f),
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
            )
            // Steam wisps
            drawLine(Color(0xFF14B8A6), Offset(w * 0.32f, h * 0.28f), Offset(w * 0.36f, h * 0.14f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            drawLine(Color(0xFF14B8A6), Offset(w * 0.50f, h * 0.28f), Offset(w * 0.54f, h * 0.14f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            // White cup stripe
            drawLine(Color(0xFFCCFBF1), Offset(w * 0.26f, h * 0.58f), Offset(w * 0.60f, h * 0.58f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        }

        GroceryIconArtKind.BAKERY -> {
            // Frosted cupcake / biscuit treat
            val cup = Path().apply {
                moveTo(w * 0.22f, h * 0.52f)
                lineTo(w * 0.78f, h * 0.52f)
                lineTo(w * 0.68f, h * 0.86f)
                lineTo(w * 0.32f, h * 0.86f)
                close()
            }
            drawPath(cup, Color(0xFFD97706))
            // Pink frosting swirls
            drawCircle(Color(0xFFEC4899), w * 0.20f, Offset(w * 0.35f, h * 0.44f))
            drawCircle(Color(0xFFEC4899), w * 0.20f, Offset(w * 0.65f, h * 0.44f))
            drawCircle(Color(0xFFF472B6), w * 0.22f, Offset(w * 0.50f, h * 0.34f))
            // Cherry on top
            drawCircle(Color(0xFFDC2626), w * 0.09f, Offset(w * 0.50f, h * 0.17f))
        }

        GroceryIconArtKind.BREAKFAST -> {
            // Cheerful sunny-side bowl + golden honey spoon
            drawArc(
                color = Color(0xFF2563EB),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.14f, h * 0.28f),
                size = Size(w * 0.72f, h * 0.60f)
            )
            // Oats & berries inside
            drawCircle(Color(0xFFFDE68A), w * 0.14f, Offset(w * 0.36f, h * 0.50f))
            drawCircle(Color(0xFFF59E0B), w * 0.14f, Offset(w * 0.54f, h * 0.48f))
            drawCircle(Color(0xFFEF4444), w * 0.08f, Offset(w * 0.66f, h * 0.52f))
            // Spoon handle sticking out
            drawLine(Color(0xFF60A5FA), Offset(w * 0.64f, h * 0.44f), Offset(w * 0.82f, h * 0.18f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        }

        GroceryIconArtKind.FROZEN -> {
            // Swirl ice-cream cone + frost sparkle
            val cone = Path().apply {
                moveTo(w * 0.30f, h * 0.48f)
                lineTo(w * 0.70f, h * 0.48f)
                lineTo(w * 0.50f, h * 0.90f)
                close()
            }
            drawPath(cone, Color(0xFFD97706))
            drawCircle(Color(0xFF38BDF8), w * 0.22f, Offset(w * 0.40f, h * 0.38f))
            drawCircle(Color(0xFFF472B6), w * 0.22f, Offset(w * 0.60f, h * 0.38f))
            drawCircle(Color(0xFFE0F2FE), w * 0.18f, Offset(w * 0.50f, h * 0.24f))
            // Frost sparkle dot
            drawCircle(Color(0xFF0284C7), w * 0.055f, Offset(w * 0.82f, h * 0.22f))
        }

        GroceryIconArtKind.CLEANING -> {
            // Sparkling spray bottle + shiny soap bubbles
            drawRoundRect(
                color = Color(0xFF059669),
                topLeft = Offset(w * 0.20f, h * 0.40f),
                size = Size(w * 0.44f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
            drawRoundRect(
                color = Color(0xFF34D399),
                topLeft = Offset(w * 0.28f, h * 0.54f),
                size = Size(w * 0.28f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            // Spray nozzle
            drawLine(Color(0xFF047857), Offset(w * 0.42f, h * 0.40f), Offset(w * 0.42f, h * 0.22f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            drawLine(Color(0xFF047857), Offset(w * 0.34f, h * 0.22f), Offset(w * 0.64f, h * 0.22f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            // Bubbles
            drawCircle(Color(0xFF38BDF8), w * 0.11f, Offset(w * 0.78f, h * 0.34f))
            drawCircle(Color(0xFF7DD3FC), w * 0.07f, Offset(w * 0.82f, h * 0.54f))
        }

        GroceryIconArtKind.PERSONAL_CARE -> {
            // Botanical lavender lotion bottle + spa blossom petal
            drawRoundRect(
                color = Color(0xFF7C3AED),
                topLeft = Offset(w * 0.20f, h * 0.34f),
                size = Size(w * 0.44f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
            drawRoundRect(
                color = Color(0xFFC4B5FD),
                topLeft = Offset(w * 0.28f, h * 0.50f),
                size = Size(w * 0.28f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            // Pump dispenser neck
            drawLine(Color(0xFF5B21B6), Offset(w * 0.42f, h * 0.34f), Offset(w * 0.42f, h * 0.18f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            drawLine(Color(0xFF5B21B6), Offset(w * 0.42f, h * 0.18f), Offset(w * 0.58f, h * 0.18f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            // Botanical petal right
            val petal = Path().apply {
                moveTo(w * 0.72f, h * 0.76f)
                quadraticTo(w * 0.94f, h * 0.52f, w * 0.76f, h * 0.38f)
                quadraticTo(w * 0.58f, h * 0.54f, w * 0.72f, h * 0.76f)
                close()
            }
            drawPath(petal, Color(0xFFEC4899))
        }

        GroceryIconArtKind.EGGS_MEAT -> {
            // Crisp egg pair
            drawOval(Color(0xFFFDE68A), Offset(w * 0.18f, h * 0.22f), Size(w * 0.44f, h * 0.58f))
            drawOval(Color(0xFFDC2626), Offset(w * 0.42f, h * 0.30f), Size(w * 0.42f, h * 0.54f))
            drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.45f), w * 0.07f, Offset(w * 0.54f, h * 0.46f))
        }

        GroceryIconArtKind.BABY_CARE -> {
            // Soft rosy heart + golden star
            val heart = Path().apply {
                moveTo(w * 0.50f, h * 0.80f)
                cubicTo(w * 0.14f, h * 0.56f, w * 0.16f, h * 0.20f, w * 0.50f, h * 0.36f)
                cubicTo(w * 0.84f, h * 0.20f, w * 0.86f, h * 0.56f, w * 0.50f, h * 0.80f)
                close()
            }
            drawPath(heart, accent)
            drawCircle(Color(0xFFFDE047), w * 0.11f, Offset(w * 0.76f, h * 0.24f))
        }
    }
}
