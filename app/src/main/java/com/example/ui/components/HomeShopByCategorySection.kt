package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.luminance
import com.example.data.local.ShopCategoryGroup
import com.example.data.local.ShopCategoryTaxonomy

data class HomeCategoryGroupEntry(
    val group: ShopCategoryGroup,
    val visibleSubCategories: List<String>
)

object HomeShopByCategoryCatalog {

    // Daily grocery-first ordering of all 16 main categories from ShopCategoryTaxonomy
    private val homePreferredOrder = listOf(
        "shop_fruits_veg",
        "shop_foodgrains",
        "shop_bakery_dairy",
        "shop_snacks_branded",
        "shop_beverages",
        "shop_beauty_hygiene",
        "shop_cleaning",
        "shop_eggs_meat",
        "shop_gourmet",
        "shop_baby_care",
        "shop_kitchen_pets",
        "shop_electronics",
        "shop_ayurveda_wellness",
        "shop_paper_disposables",
        "shop_stationery_toys_gifts",
        "shop_industrial_catering",
        "shop_pantry"
    )

    val orderedGroups: List<ShopCategoryGroup> by lazy {
        val byId = ShopCategoryTaxonomy.groups.associateBy { it.id }
        val primary = homePreferredOrder.mapNotNull { byId[it] }
        val remaining = ShopCategoryTaxonomy.groups.filterNot { it.id in homePreferredOrder.toSet() }
        primary + remaining
    }

    fun buildVisibleGroups(rawQuery: String): List<HomeCategoryGroupEntry> {
        val q = rawQuery.trim()
        if (q.isEmpty()) {
            return orderedGroups.map { HomeCategoryGroupEntry(it, it.subcategories) }
        }
        return orderedGroups.mapNotNull { grp ->
            val groupMatches = ShopCategoryTaxonomy.matchesQuery(grp, q)
            val matchingSubs = grp.subcategories.filter { it.contains(q, ignoreCase = true) }
            when {
                matchingSubs.isNotEmpty() -> HomeCategoryGroupEntry(grp, matchingSubs)
                groupMatches -> HomeCategoryGroupEntry(grp, grp.subcategories)
                else -> null
            }
        }
    }
}

@Composable
fun HomeShopByCategoryHeader(
    categoryQuery: String,
    onCategoryQueryChange: (String) -> Unit,
    onSeeAllCategoriesClick: () -> Unit,
    onShopCategoryClick: (shopCategory: String, subCategory: String?) -> Unit,
    onSearchProductQuery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val trimmedQuery = categoryQuery.trim()
    val matchedGroups = if (trimmedQuery.isBlank()) {
        emptyList()
    } else {
        HomeShopByCategoryCatalog.orderedGroups.filter {
            ShopCategoryTaxonomy.matchesQuery(it, trimmedQuery)
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Shop by category",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(
                onClick = onSeeAllCategoriesClick,
                modifier = Modifier.testTag("home_see_all_categories")
            ) {
                Text(
                    text = "See All",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Inline Category & Sub-Category Search Bar
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isDark) colorScheme.surface else Color(0xFFF6F7F9),
            border = BorderStroke(1.dp, colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search category or item",
                    tint = colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (categoryQuery.isEmpty()) {
                        Text(
                            text = "Search category or item (Atta, Dal, Dairy, Snacks)...",
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = categoryQuery,
                        onValueChange = onCategoryQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (trimmedQuery.isNotBlank()) {
                                    onSearchProductQuery(trimmedQuery)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_category_search_input")
                    )
                }
                if (categoryQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onCategoryQueryChange("") },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear category search",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (trimmedQuery.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(matchedGroups, key = { "home_cat_chip_${it.id}" }) { grp ->
                    Surface(
                        onClick = { onShopCategoryClick(grp.title, null) },
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "All ${grp.title}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                item(key = "home_cat_search_all_products") {
                    Surface(
                        onClick = { onSearchProductQuery(trimmedQuery) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) colorScheme.surfaceVariant else Color(0xFFF3F8EE),
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Search products: \"$trimmedQuery\"",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeShopByCategoryEmptyCard(
    query: String,
    onSeeAllCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "No category or sub-category matching \"$query\"",
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onSeeAllCategoriesClick) {
                Text("See All →", color = colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Clean Blinkit-style main category heading followed by a 4-column grid of rounded
 * product-cluster sub-category tiles.
 */
@Composable
fun HomeMainCategoryGroupBlock(
    entry: HomeCategoryGroupEntry,
    onShopCategoryClick: (shopCategory: String, subCategory: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val group = entry.group
    val tileTint = resolveTileSurfaceTint(group.id)
    val subCategoryRows = entry.visibleSubCategories.chunked(4)
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("home_category_${group.id}")
    ) {
        // Bold Clean Main Category Title Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onShopCategoryClick(group.title, null) }
                .padding(vertical = 4.dp)
                .testTag("home_category_header_${group.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = group.title,
                fontSize = 17.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Text(
                    text = "See all",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "View all ${group.title}",
                    tint = colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Clean 4-Column Photorealistic Sub-Category Grid
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            subCategoryRows.forEach { rowSubs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowSubs.forEach { subCategory ->
                        HomeSubCategoryProductTile(
                            groupId = group.id,
                            subCategory = subCategory,
                            circleTopTint = tileTint.first,
                            circleBottomTint = tileTint.second,
                            onClick = { onShopCategoryClick(group.title, subCategory) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(4 - rowSubs.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSubCategoryProductTile(
    groupId: String,
    subCategory: String,
    circleTopTint: Color,
    circleBottomTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeSlug = subCategory.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("home_subcat_${groupId}_$safeSlug")
    ) {
        // Studio product-pack cluster: full-bleed rounded card or transparent cutout over pastel circle
        val subDrawableRes = remember(groupId, subCategory) {
            resolveSubCategoryDrawableRes(groupId, subCategory)
        }
        val isFullBleed = remember(subDrawableRes) { isFullBleedCategoryDrawable(subDrawableRes) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isFullBleed) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = circleTopTint,
                    border = BorderStroke(0.75.dp, circleBottomTint.copy(alpha = 0.85f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.size(80.dp)
                ) {
                    HomeSubCategoryProductArtwork(
                        groupId = groupId,
                        subCategory = subCategory,
                        cornerRadius = 16.dp,
                        modifier = Modifier.size(80.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(circleTopTint, circleBottomTint))
                        )
                )
                HomeSubCategoryProductArtwork(
                    groupId = groupId,
                    subCategory = subCategory,
                    modifier = Modifier
                        .size(84.dp)
                        .padding(horizontal = 1.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = subCategory,
            fontSize = 11.5.sp,
            lineHeight = 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

private fun resolveTileSurfaceTint(groupId: String): Pair<Color, Color> = when (groupId) {
    // Groceries & food: fresh soft lime-green pastel circles
    "shop_fruits_veg" -> Color(0xFFE4F6CE) to Color(0xFFD5EEB8)
    "shop_foodgrains" -> Color(0xFFE5F6CD) to Color(0xFFD6EEB6)
    "shop_snacks_branded" -> Color(0xFFE7F6D0) to Color(0xFFD8EEBA)
    "shop_beverages" -> Color(0xFFE2F6D2) to Color(0xFFD1EDBD)
    // Beauty, personal care & baby: warm cream-peach pastel circles
    "shop_beauty_hygiene" -> Color(0xFFFDEDD8) to Color(0xFFF9E2C4)
    "shop_baby_care" -> Color(0xFFFCECD7) to Color(0xFFF8E0C2)
    "shop_ayurveda_wellness" -> Color(0xFFE8F6D8) to Color(0xFFD8EEC2)
    // Household, cleaning, dairy & paper: crisp pastel sky-blue circles
    "shop_cleaning" -> Color(0xFFDCF0FC) to Color(0xFFCBE6FA)
    "shop_bakery_dairy" -> Color(0xFFDFF1FD) to Color(0xFFCFE8FB)
    "shop_paper_disposables" -> Color(0xFFDEF0FC) to Color(0xFFCDE7FA)
    "shop_kitchen_pets" -> Color(0xFFDEF1FC) to Color(0xFFCCE7FA)
    // Specialty departments
    "shop_eggs_meat" -> Color(0xFFFCECE6) to Color(0xFFF8DDD3)
    "shop_gourmet" -> Color(0xFFEBE6FC) to Color(0xFFDDD5FA)
    "shop_electronics" -> Color(0xFFE2EAFC) to Color(0xFFD2DFFA)
    "shop_stationery_toys_gifts" -> Color(0xFFFEF0D4) to Color(0xFFFAE4BC)
    "shop_industrial_catering" -> Color(0xFFE3ECF5) to Color(0xFFD4E1EE)
    "shop_pantry" -> Color(0xFFFEF3C7) to Color(0xFFFDE68A)
    else -> Color(0xFFE6F4D7) to Color(0xFFD8ECC4)
}
