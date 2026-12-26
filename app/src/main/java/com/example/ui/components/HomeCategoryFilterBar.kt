package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EggAlt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ShopCategoryTaxonomy
import com.example.model.Category
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary

const val HOME_FILTER_ALL_ID = "all"

data class HomeCategoryFilterOption(
    val id: String,
    val chipLabel: String,
    val sectionTitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val catalogCategoryId: String? = null,
    val shopCategoryTitle: String? = null,
    @DrawableRes val iconRes: Int? = null
)

object HomeCategoryFilters {

    /**
     * All + all 16 main QuickKart categories from [ShopCategoryTaxonomy.groups],
     * each paired with a distinct representative icon, concise label, and accent palette.
     */
    val defaultOptions: List<HomeCategoryFilterOption> = listOf(
        HomeCategoryFilterOption(
            id = HOME_FILTER_ALL_ID,
            chipLabel = "All",
            sectionTitle = "All Categories",
            icon = Icons.Rounded.GridView,
            accentColor = QuickGreen
        ),
        HomeCategoryFilterOption(
            id = "shop_fruits_veg",
            chipLabel = "Fruits & Veg",
            sectionTitle = "Fruits & Vegetables",
            icon = Icons.Rounded.Eco,
            accentColor = Color(0xFF16A34A),
            catalogCategoryId = "cat_fruits",
            shopCategoryTitle = "Fruits & Vegetables",
            iconRes = R.drawable.ic_cat_fruits_veg
        ),
        HomeCategoryFilterOption(
            id = "shop_foodgrains",
            chipLabel = "Foodgrains",
            sectionTitle = "Foodgrains, Oil & Masala",
            icon = Icons.Rounded.RiceBowl,
            accentColor = Color(0xFFB45309),
            catalogCategoryId = "cat_staples",
            shopCategoryTitle = "Foodgrains, Oil & Masala",
            iconRes = R.drawable.ic_cat_foodgrains
        ),
        HomeCategoryFilterOption(
            id = "shop_bakery_dairy",
            chipLabel = "Dairy & Bakery",
            sectionTitle = "Bakery, Cake, Dairy & Fresh, Frozen",
            icon = Icons.Rounded.BakeryDining,
            accentColor = Color(0xFF0284C7),
            catalogCategoryId = "cat_dairy",
            shopCategoryTitle = "Bakery, Cake, Dairy & Fresh, Frozen",
            iconRes = R.drawable.ic_past_bakery_dairy
        ),
        HomeCategoryFilterOption(
            id = "shop_beverages",
            chipLabel = "Beverages",
            sectionTitle = "Beverages",
            icon = Icons.Rounded.LocalCafe,
            accentColor = Color(0xFF0D9488),
            catalogCategoryId = "cat_drinks",
            shopCategoryTitle = "Beverages",
            iconRes = R.drawable.ic_cat_beverages
        ),
        HomeCategoryFilterOption(
            id = "shop_snacks_branded",
            chipLabel = "Snacks",
            sectionTitle = "Snacks & Branded Foods",
            icon = Icons.Rounded.Fastfood,
            accentColor = Color(0xFFEA580C),
            catalogCategoryId = "cat_snacks",
            shopCategoryTitle = "Snacks & Branded Foods",
            iconRes = R.drawable.ic_cat_snacks
        ),
        HomeCategoryFilterOption(
            id = "shop_beauty_hygiene",
            chipLabel = "Body & Beauty",
            sectionTitle = "Body Care & Beauty",
            icon = Icons.Rounded.Spa,
            accentColor = Color(0xFFDB2777),
            catalogCategoryId = "cat_personal",
            shopCategoryTitle = "Body Care & Beauty",
            iconRes = R.drawable.ic_cat_beauty
        ),
        HomeCategoryFilterOption(
            id = "shop_cleaning",
            chipLabel = "Cleaning",
            sectionTitle = "Cleaning & Household",
            icon = Icons.Rounded.CleaningServices,
            accentColor = Color(0xFF2563EB),
            catalogCategoryId = "cat_cleaning",
            shopCategoryTitle = "Cleaning & Household",
            iconRes = R.drawable.ic_cat_cleaning
        ),
        HomeCategoryFilterOption(
            id = "shop_electronics",
            chipLabel = "Electronics",
            sectionTitle = "Electronic Appliances, Home & Kitchen Essentials",
            icon = Icons.Rounded.DevicesOther,
            accentColor = Color(0xFF4F46E5),
            shopCategoryTitle = "Electronic Appliances, Home & Kitchen Essentials",
            iconRes = R.drawable.ic_past_electronics
        ),
        HomeCategoryFilterOption(
            id = "shop_kitchen_pets",
            chipLabel = "Kitchen & Pets",
            sectionTitle = "Kitchen, Garden & Pets",
            icon = Icons.Rounded.Kitchen,
            accentColor = Color(0xFF059669),
            shopCategoryTitle = "Kitchen, Garden & Pets",
            iconRes = R.drawable.ic_past_kitchen_garden_pets
        ),
        HomeCategoryFilterOption(
            id = "shop_eggs_meat",
            chipLabel = "Eggs & Meat",
            sectionTitle = "Eggs, Meat & Fish",
            icon = Icons.Rounded.EggAlt,
            accentColor = Color(0xFFDC2626),
            shopCategoryTitle = "Eggs, Meat & Fish",
            iconRes = R.drawable.ic_past_eggs_meat_fish
        ),
        HomeCategoryFilterOption(
            id = "shop_gourmet",
            chipLabel = "Gourmet",
            sectionTitle = "Gourmet & World Food",
            icon = Icons.Rounded.Restaurant,
            accentColor = Color(0xFF7C3AED),
            catalogCategoryId = "cat_breakfast",
            shopCategoryTitle = "Gourmet & World Food",
            iconRes = R.drawable.ic_past_gourmet_world
        ),
        HomeCategoryFilterOption(
            id = "shop_baby_care",
            chipLabel = "Baby & Hygiene",
            sectionTitle = "Baby Care, Female & Hygiene",
            icon = Icons.Rounded.ChildCare,
            accentColor = Color(0xFFE11D48),
            shopCategoryTitle = "Baby Care, Female & Hygiene",
            iconRes = R.drawable.ic_cat_baby_care
        ),
        HomeCategoryFilterOption(
            id = "shop_stationery_toys_gifts",
            chipLabel = "Stationery",
            sectionTitle = "Stationery, Toys & Gifts",
            icon = Icons.Rounded.MenuBook,
            accentColor = Color(0xFFCA8A04),
            shopCategoryTitle = "Stationery, Toys & Gifts",
            iconRes = R.drawable.ic_cat_stationery
        ),
        HomeCategoryFilterOption(
            id = "shop_paper_disposables",
            chipLabel = "Paper Goods",
            sectionTitle = "Paper Goods & Disposables",
            icon = Icons.Rounded.TakeoutDining,
            accentColor = Color(0xFF0891B2),
            shopCategoryTitle = "Paper Goods & Disposables",
            iconRes = R.drawable.ic_past_paper_disposables
        ),
        HomeCategoryFilterOption(
            id = "shop_industrial_catering",
            chipLabel = "Catering",
            sectionTitle = "Industrial & Catering",
            icon = Icons.Rounded.Storefront,
            accentColor = Color(0xFF334155),
            shopCategoryTitle = "Industrial & Catering",
            iconRes = R.drawable.img_cat_industrial_catering
        ),
        HomeCategoryFilterOption(
            id = "shop_pantry",
            chipLabel = "Pantry",
            sectionTitle = "Pantry Essentials",
            icon = Icons.Rounded.LocalCafe,
            accentColor = Color(0xFFB45309),
            shopCategoryTitle = "Pantry",
            iconRes = R.drawable.img_cat_pantry
        ),
        HomeCategoryFilterOption(
            id = "shop_ayurveda_wellness",
            chipLabel = "Ayurveda",
            sectionTitle = "Ayurveda, Health & Wellness",
            icon = Icons.Rounded.HealthAndSafety,
            accentColor = Color(0xFF15803D),
            shopCategoryTitle = "Ayurveda, Health & Wellness",
            iconRes = R.drawable.ic_cat_ayurveda
        )
    )

    fun buildOptions(categories: List<Category>): List<HomeCategoryFilterOption> = defaultOptions

    fun subcategoriesFor(option: HomeCategoryFilterOption): List<String> {
        val title = option.shopCategoryTitle ?: return emptyList()
        return ShopCategoryTaxonomy.findByTitle(title)?.subcategories.orEmpty()
    }

    fun filterProducts(products: List<Product>, filterId: String): List<Product> {
        if (filterId == HOME_FILTER_ALL_ID) return products
        val option = defaultOptions.firstOrNull { it.id == filterId }
        val targetShopTitle = option?.shopCategoryTitle

        if (filterId == "shop_pantry") {
            return products.filter { p -> matchesFallbackHeuristic(p, filterId) }
        }

        if (targetShopTitle != null) {
            return products.filter { p ->
                if (p.shopCategory.isNotBlank()) {
                    p.shopCategory.equals(targetShopTitle, ignoreCase = true)
                } else {
                    matchesFallbackHeuristic(p, filterId)
                }
            }
        }

        return products.filter { p -> matchesFallbackHeuristic(p, filterId) }
    }

    private fun matchesFallbackHeuristic(p: Product, filterId: String): Boolean {
        val lowerName = p.name.lowercase()
        val lowerShop = p.shopCategory.lowercase()
        val lowerSub = p.subCategory.lowercase()
        val lowerDesc = p.description.lowercase()

        return when (filterId) {
            "shop_fruits_veg" ->
                p.categoryId == "cat_fruits" ||
                    p.categoryId == "cat_veg" ||
                    "fruit" in lowerShop ||
                    "veg" in lowerShop ||
                    "fruit" in lowerSub ||
                    "veg" in lowerSub

            "shop_foodgrains" ->
                p.categoryId == "cat_staples" ||
                    p.categoryId == "cat_oil" ||
                    "foodgrain" in lowerShop

            "shop_bakery_dairy" ->
                p.categoryId == "cat_dairy" ||
                    p.categoryId == "cat_bakery" ||
                    p.categoryId == "cat_frozen" ||
                    "dairy" in lowerShop ||
                    "bakery" in lowerShop

            "shop_beverages" ->
                p.categoryId == "cat_drinks" ||
                    "beverage" in lowerShop

            "shop_snacks_branded" ->
                p.categoryId == "cat_snacks" ||
                    p.categoryId == "cat_breakfast" ||
                    "snack" in lowerShop

            "shop_beauty_hygiene" ->
                p.categoryId == "cat_personal" ||
                    "body care" in lowerShop ||
                    "beauty" in lowerShop

            "shop_cleaning" ->
                p.categoryId == "cat_cleaning" ||
                    "cleaning" in lowerShop ||
                    "household" in lowerShop

            "shop_electronics" ->
                "electronic" in lowerShop ||
                    "appliance" in lowerShop ||
                    listOf("battery", "bulb", "led", "charger", "cable", "trimmer", "kettle", "mixer", "earphone")
                        .any { it in lowerName || it in lowerDesc }

            "shop_kitchen_pets" ->
                "kitchen" in lowerShop ||
                    "pet" in lowerShop ||
                    listOf("utensil", "container", "bottle", "tiffin", "scrubber", "pet", "dog", "cat", "garden")
                        .any { it in lowerName || it in lowerSub }

            "shop_eggs_meat" ->
                "egg" in lowerShop ||
                    "meat" in lowerShop ||
                    listOf("egg", "chicken", "mutton", "fish", "sausage", "salami", "poultry")
                        .any { it in lowerName || it in lowerSub }

            "shop_gourmet" ->
                "gourmet" in lowerShop ||
                    listOf("olive", "pasta", "muesli", "peanut butter", "mayo", "dip", "vinegar")
                        .any { it in lowerName || it in lowerSub }

            "shop_baby_care" ->
                "baby" in lowerShop ||
                    listOf("baby", "diaper", "wipes", "cerelac", "sanitary", "whisper", "stayfree")
                        .any { it in lowerName || it in lowerDesc }

            "shop_stationery_toys_gifts" ->
                "stationery" in lowerShop ||
                    "toys" in lowerShop ||
                    listOf("pen", "notebook", "pencil", "tape", "glue", "toy", "gift", "craft", "marker")
                        .any { it in lowerName || it in lowerSub }

            "shop_paper_disposables" ->
                "paper" in lowerShop ||
                    "disposable" in lowerShop ||
                    listOf("tissue", "napkin", "foil", "wrap", "garbage bag", "paper plate", "paper cup", "kitchen roll")
                        .any { it in lowerName || it in lowerSub }

            "shop_industrial_catering" ->
                "industrial" in lowerShop ||
                    "catering" in lowerShop ||
                    listOf("5 kg", "5kg", "10 kg", "10kg", "15 l", "15l", "5 l", "5l", "bulk", "horeca")
                        .any { it in lowerName || p.variants.any { v -> v.label.lowercase().contains(it) } }

            "shop_pantry" ->
                "pantry" in lowerShop ||
                    listOf(
                        "tea", "coffee", "sugar", "biscuit", "cookie", "rusk", "creamer",
                        "milk powder", "whitener", "jam", "honey", "soup", "noodle",
                        "paper cup", "tissue", "napkin", "ketchup", "sauce", "namkeen", "chips"
                    ).any { it in lowerName || it in lowerSub }

            "shop_ayurveda_wellness" ->
                "ayurveda" in lowerShop ||
                    "wellness" in lowerShop ||
                    listOf("chyawanprash", "tulsi", "giloy", "ashwagandha", "ayurvedic")
                        .any { it in lowerName || it in lowerDesc }

            else -> p.categoryId == filterId
        }
    }
}

/**
 * Horizontally scrolling visual category navigation bar displaying All + 16 main categories
 * with tinted squircle icon badges, clean labels, and an animated active underline indicator.
 */
@Composable
fun HomeCategoryFilterBar(
    options: List<HomeCategoryFilterOption>,
    selectedFilterId: String,
    onSelectFilter: (String) -> Unit,
    onManufacturersClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val rowState = rememberLazyListState()
    val hasBrandsShortcut = onManufacturersClick != null
    val selectedIndex = remember(options, selectedFilterId, hasBrandsShortcut) {
        val rawIdx = options.indexOfFirst { it.id == selectedFilterId }.coerceAtLeast(0)
        if (hasBrandsShortcut && rawIdx > 0) rawIdx + 1 else rawIdx
    }

    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) {
            rowState.animateScrollToItem(index = (selectedIndex - 1).coerceAtLeast(0))
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    Surface(
        color = colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                state = rowState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_category_filter_bar")
            ) {
                val firstOption = options.firstOrNull()
                if (firstOption != null) {
                    item(key = firstOption.id) {
                        HomeCategoryFilterChipItem(
                            option = firstOption,
                            isSelected = firstOption.id == selectedFilterId,
                            onSelectFilter = onSelectFilter
                        )
                    }
                }

                if (onManufacturersClick != null) {
                    item(key = "home_shortcut_manufacturers") {
                        val brandsAccent = Color(0xFF0A3868)
                        val interactionSource = remember { MutableInteractionSource() }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .widthIn(min = 66.dp, max = 86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(color = brandsAccent),
                                    role = Role.Button,
                                    onClick = onManufacturersClick
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .semantics {
                                    contentDescription = "Shop by Manufacturer"
                                }
                                .testTag("home_filter_chip_manufacturers")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) colorScheme.outline else brandsAccent.copy(alpha = 0.28f)
                                ),
                                shadowElevation = 1.dp,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_mfg_tata),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                        )
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_mfg_hul),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_mfg_itc),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                        )
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_mfg_britannia),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(5.dp))

                            Text(
                                text = "Brands",
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .width(0.dp)
                                    .height(3.dp)
                            )
                        }
                    }
                }

                val remainingOptions = if (options.size > 1) options.drop(1) else emptyList()
                itemsIndexed(
                    items = remainingOptions,
                    key = { _, option -> option.id }
                ) { _, option ->
                    HomeCategoryFilterChipItem(
                        option = option,
                        isSelected = option.id == selectedFilterId,
                        onSelectFilter = onSelectFilter
                    )
                }
            }
            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.65f), thickness = 1.dp)
        }
    }
}

@Composable
private fun HomeCategoryFilterChipItem(
    option: HomeCategoryFilterOption,
    isSelected: Boolean,
    onSelectFilter: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    val badgeBg by animateColorAsState(
        targetValue = if (isSelected) option.accentColor else option.accentColor.copy(alpha = if (isDark) 0.24f else 0.11f),
        animationSpec = tween(180),
        label = "cat_icon_bg_${option.id}"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) Color.White else if (isDark) colorScheme.primary else option.accentColor,
        animationSpec = tween(180),
        label = "cat_icon_tint_${option.id}"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (isDark) colorScheme.primary else QuickGreenDark
        } else {
            colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "cat_label_color_${option.id}"
    )
    val indicatorWidth by animateDpAsState(
        targetValue = if (isSelected) 34.dp else 0.dp,
        animationSpec = tween(200),
        label = "cat_indicator_w_${option.id}"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = 66.dp, max = 86.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = option.accentColor),
                role = Role.Tab,
                onClick = {
                    if (isSelected && option.id != HOME_FILTER_ALL_ID) {
                        onSelectFilter(HOME_FILTER_ALL_ID)
                    } else {
                        onSelectFilter(option.id)
                    }
                }
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .semantics {
                selected = isSelected
                contentDescription = "Filter by ${option.sectionTitle}"
            }
            .testTag("home_filter_chip_${option.id}")
    ) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = if (option.iconRes != null) {
                if (isDark) Color(0xFFEFF4F8) else option.accentColor.copy(alpha = if (isSelected) 0.18f else 0.11f)
            } else {
                badgeBg
            },
            border = if (isSelected) {
                BorderStroke(if (option.iconRes != null) 2.dp else 1.5.dp, if (isDark) colorScheme.primary else option.accentColor)
            } else {
                BorderStroke(1.dp, if (isDark) colorScheme.outline else option.accentColor.copy(alpha = 0.22f))
            },
            shadowElevation = if (isSelected) 3.dp else 0.dp,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (option.iconRes != null) {
                    val fullBleed = isFullBleedCategoryDrawable(option.iconRes)
                    Image(
                        painter = painterResource(id = option.iconRes),
                        contentDescription = null,
                        contentScale = if (fullBleed) ContentScale.Crop else ContentScale.Fit,
                        modifier = if (fullBleed) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                        }
                    )
                } else {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(5.dp))

        Text(
            text = option.chipLabel,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                .background(if (isSelected) option.accentColor else Color.Transparent)
        )
    }
}

@Composable
fun HomeFilteredCategoryHeader(
    option: HomeCategoryFilterOption,
    resultCount: Int,
    onClearFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("home_filtered_results_header"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                color = option.accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = if (option.iconRes != null) BorderStroke(1.dp, option.accentColor.copy(alpha = 0.30f)) else null,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (option.iconRes != null) {
                        Image(
                            painter = painterResource(id = option.iconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                        )
                    } else {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = option.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = option.sectionTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (resultCount == 1) "1 product available" else "$resultCount products available",
                    fontSize = 12.5.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Surface(
            onClick = onClearFilter,
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.primaryContainer,
            border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .height(36.dp)
                .testTag("home_clear_category_filter")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear category filter",
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Clear",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun HomeFilteredSubCategoryRow(
    option: HomeCategoryFilterOption,
    onSubCategoryClick: (shopCategory: String, subCategory: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shopTitle = option.shopCategoryTitle ?: return
    val subcategories = remember(option.id) { HomeCategoryFilters.subcategoriesFor(option) }
    if (subcategories.isEmpty()) return
    val colorScheme = MaterialTheme.colorScheme

    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_filtered_subcategories_row")
    ) {
        items(subcategories, key = { it }) { sub ->
            Surface(
                shape = RoundedCornerShape(50),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outline),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onSubCategoryClick(shopTitle, sub) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sub,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeFilteredEmptyCard(
    categoryTitle: String,
    onShowAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("home_filtered_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Inventory2,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No products stocked in $categoryTitle yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Switch back to All to browse every category and wholesale deal.",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onShowAllClick,
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("home_filtered_show_all_btn")
            ) {
                Text(
                    text = "Show All Products",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
