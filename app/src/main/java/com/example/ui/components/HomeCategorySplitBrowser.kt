package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Brand
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import kotlin.math.roundToInt

private enum class SplitSortMode(val label: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    TOP_RATED("Top Rated")
}

private enum class SplitPriceBucket(val label: String) {
    ANY("Any Price"),
    UNDER_50("Under ₹50"),
    UNDER_100("Under ₹100"),
    RANGE_100_300("₹100 – ₹300"),
    ABOVE_300("₹300 & above")
}

/**
 * Blinkit-style two-pane split category browser shown right beneath the Home category strip:
 * - Left vertical scrollable sub-category rail with circular thumbnails and a green active edge bar.
 * - Right pane with Filter/Sort/Brand/Price dropdown pills, soft tinted hero banner,
 *   and a clean 2-column product grid with overlapping ADD / − 1 + controls.
 */
@Composable
fun HomeCategorySplitBrowser(
    option: HomeCategoryFilterOption,
    categoryProducts: List<Product>,
    brandById: Map<String, Brand>,
    cartQtyByProductId: Map<String, Int>,
    savedProductIds: Set<String>,
    etaMinutes: Int,
    hasCartItems: Boolean,
    onClearFilter: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddClick: (Product) -> Unit,
    onIncrementClick: (Product) -> Unit,
    onDecrementClick: (Product) -> Unit,
    onSaveClick: ((Product) -> Unit)?,
    onSeeAllInCatalog: ((shopCategory: String, subCategory: String?) -> Unit)?,
    modifier: Modifier = Modifier,
    initialSubCategory: String? = null,
    searchQuery: String = "",
    showCloseButton: Boolean = true,
    showBottomActionPills: Boolean = true,
    columnsPerRow: Int = 2,
    showLeftSubCatRail: Boolean = true,
    cartQtyByProductVariant: Map<String, Int> = emptyMap(),
    onAddVariantClick: ((Product, String) -> Unit)? = null,
    onIncrementVariantClick: ((Product, String) -> Unit)? = null,
    onDecrementVariantClick: ((Product, String) -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val railState = rememberLazyListState()
    val gridState = rememberLazyListState()

    var selectedSubCategory by rememberSaveable(option.id, initialSubCategory) {
        mutableStateOf(initialSubCategory)
    }
    var sortModeName by rememberSaveable(option.id) { mutableStateOf(SplitSortMode.RELEVANCE.name) }
    var priceBucketName by rememberSaveable(option.id) { mutableStateOf(SplitPriceBucket.ANY.name) }
    var selectedBrandName by rememberSaveable(option.id) { mutableStateOf<String?>(null) }
    var inStockOnly by rememberSaveable(option.id) { mutableStateOf(false) }
    var vegOnly by rememberSaveable(option.id) { mutableStateOf(false) }

    val defaultViewMode = when {
        columnsPerRow >= 3 -> ProductViewMode.TRIPLE
        columnsPerRow == 1 -> ProductViewMode.SINGLE
        else -> ProductViewMode.DOUBLE
    }
    var viewModeName by rememberSaveable(option.id, columnsPerRow) {
        mutableStateOf(defaultViewMode.name)
    }
    val activeViewMode = remember(viewModeName) {
        ProductViewMode.entries.firstOrNull { it.name == viewModeName } ?: defaultViewMode
    }
    var showFiltersMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showBrandMenu by remember { mutableStateOf(false) }
    var showPriceMenu by remember { mutableStateOf(false) }

    val sortMode = remember(sortModeName) {
        runCatching { SplitSortMode.valueOf(sortModeName) }.getOrDefault(SplitSortMode.RELEVANCE)
    }
    val priceBucket = remember(priceBucketName) {
        runCatching { SplitPriceBucket.valueOf(priceBucketName) }.getOrDefault(SplitPriceBucket.ANY)
    }

    // Build ordered left-rail sub-categories strictly scoped to this department's official taxonomy
    val railSubCategories = remember(option.id, categoryProducts) {
        val taxonomySubs = HomeCategoryFilters.subcategoriesFor(option)
        val sourceSubs = if (taxonomySubs.isNotEmpty()) {
            taxonomySubs
        } else {
            categoryProducts.map { it.subCategory }.filter { it.isNotBlank() }.distinct()
        }
        sourceSubs.sortedByDescending { sub ->
            categoryProducts.count { it.subCategory.equals(sub, ignoreCase = true) }
        }
    }

    val subCategoryProducts = remember(categoryProducts, selectedSubCategory) {
        val target = selectedSubCategory
        if (target.isNullOrBlank()) {
            categoryProducts
        } else {
            val exact = categoryProducts.filter { it.subCategory.equals(target, ignoreCase = true) }
            if (exact.isNotEmpty()) exact else {
                val token = target.lowercase().substringBefore(",").substringBefore("&").trim()
                categoryProducts.filter {
                    it.name.lowercase().contains(token) || it.subCategory.lowercase().contains(token)
                }
            }
        }
    }

    val availableBrands = remember(subCategoryProducts, brandById) {
        subCategoryProducts
            .map { p -> p.subBrand.ifBlank { brandById[p.brandId]?.name.orEmpty() } }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(16)
    }

    val effectiveBrand = remember(selectedBrandName, availableBrands) {
        if (selectedBrandName != null && selectedBrandName in availableBrands) selectedBrandName else null
    }

    val trimmedSearch = searchQuery.trim()
    val displayedProducts = remember(
        subCategoryProducts,
        trimmedSearch,
        effectiveBrand,
        priceBucket,
        inStockOnly,
        vegOnly,
        sortMode,
        brandById
    ) {
        subCategoryProducts
            .asSequence()
            .filter { p ->
                if (trimmedSearch.isBlank()) true else {
                    val bName = p.subBrand.ifBlank { brandById[p.brandId]?.name.orEmpty() }
                    p.name.contains(trimmedSearch, ignoreCase = true) ||
                        bName.contains(trimmedSearch, ignoreCase = true) ||
                        p.subCategory.contains(trimmedSearch, ignoreCase = true) ||
                        p.articleNo.contains(trimmedSearch, ignoreCase = true)
                }
            }
            .filter { p ->
                if (effectiveBrand == null) true else {
                    val bName = p.subBrand.ifBlank { brandById[p.brandId]?.name.orEmpty() }
                    bName.equals(effectiveBrand, ignoreCase = true)
                }
            }
            .filter { p ->
                val price = p.defaultVariant.sellingPrice
                when (priceBucket) {
                    SplitPriceBucket.ANY -> true
                    SplitPriceBucket.UNDER_50 -> price <= 50.0
                    SplitPriceBucket.UNDER_100 -> price <= 100.0
                    SplitPriceBucket.RANGE_100_300 -> price in 100.0..300.0
                    SplitPriceBucket.ABOVE_300 -> price >= 300.0
                }
            }
            .filter { p -> !inStockOnly || p.defaultVariant.isInStock }
            .filter { p -> !vegOnly || p.isVeg }
            .let { seq ->
                when (sortMode) {
                    SplitSortMode.RELEVANCE -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenByDescending { it.isFeatured }
                            .thenByDescending { it.reviewCount }
                    )
                    SplitSortMode.PRICE_LOW -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenBy { it.defaultVariant.sellingPrice }
                    )
                    SplitSortMode.PRICE_HIGH -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenByDescending { it.defaultVariant.sellingPrice }
                    )
                    SplitSortMode.TOP_RATED -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenByDescending { it.rating }
                            .thenByDescending { it.reviewCount }
                    )
                }
            }
            .toList()
    }

    val productRows = remember(displayedProducts, activeViewMode) {
        displayedProducts.chunked(activeViewMode.columns.coerceAtLeast(1))
    }
    val activeFilterCount = (if (inStockOnly) 1 else 0) + (if (vegOnly) 1 else 0)
    val hasAnyActiveFilter = activeFilterCount > 0 ||
        sortMode != SplitSortMode.RELEVANCE ||
        priceBucket != SplitPriceBucket.ANY ||
        effectiveBrand != null

    LaunchedEffect(option.id, initialSubCategory, showLeftSubCatRail) {
        if (showLeftSubCatRail) {
            val targetIdx = if (initialSubCategory.isNullOrBlank()) {
                0
            } else {
                val found = railSubCategories.indexOfFirst { it.equals(initialSubCategory, ignoreCase = true) }
                if (found >= 0) found + 1 else 0
            }
            railState.scrollToItem(targetIdx)
        }
        gridState.scrollToItem(0)
    }
    LaunchedEffect(selectedSubCategory, trimmedSearch, sortMode, priceBucket, effectiveBrand, inStockOnly, vegOnly) {
        gridState.scrollToItem(0)
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val bgColor = MaterialTheme.colorScheme.background
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .testTag("home_category_split_browser")
    ) {
        // LEFT VERTICAL SUB-CATEGORY RAIL (Blinkit-style inline mode)
        if (showLeftSubCatRail) {
            LazyColumn(
                state = railState,
                contentPadding = PaddingValues(
                    top = 6.dp,
                    bottom = if (hasCartItems) 104.dp else 28.dp
                ),
                modifier = Modifier
                    .width(82.dp)
                    .fillMaxHeight()
                    .background(surfaceColor)
                    .testTag("home_split_subcat_rail")
            ) {
                item(key = "rail_all_${option.id}") {
                    SplitRailItem(
                        label = "All",
                        selected = selectedSubCategory == null,
                        accentColor = option.accentColor,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSubCategory = null
                        },
                        modifier = Modifier.testTag("split_rail_item_all")
                    ) {
                        if (option.iconRes != null) {
                            Image(
                                painter = painterResource(id = option.iconRes),
                                contentDescription = "All ${option.sectionTitle}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            )
                        } else {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = "All ${option.sectionTitle}",
                                tint = option.accentColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = railSubCategories,
                    key = { _, sub -> "rail_${option.id}_$sub" }
                ) { _, subName ->
                    val isSelected = selectedSubCategory == subName
                    val conciseLabel = remember(subName) {
                        subName
                            .replace(" & Vegetables", "")
                            .replace(" & Veggies", "")
                            .replace(" & School Supplies", "")
                            .replace(" & Seasonings", "")
                    }
                    SplitRailItem(
                        label = conciseLabel,
                        selected = isSelected,
                        accentColor = option.accentColor,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSubCategory = subName
                        },
                        modifier = Modifier.testTag("split_rail_item_$subName")
                    ) {
                        HomeSubCategoryProductArtwork(
                            groupId = option.id,
                            subCategory = subName,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            VerticalDivider(
                thickness = 0.8.dp,
                color = outlineColor.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxHeight()
            )
        }

        // RIGHT CONTENT PANE: Filter Pills + Soft Tinted Banner + Product Grid
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            // Top Filter / Sort / Brand / Price Pill Strip
            Surface(
                color = surfaceColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_split_filter_strip")
                    ) {
                        // View-layout toggle box (Single 1 / Double 2 / Triple 3)
                        item(key = "pill_view_mode") {
                            ProductViewModeToggleButton(
                                currentMode = activeViewMode,
                                onModeChange = { next -> viewModeName = next.name },
                                boxHeight = 34.dp,
                                tag = "split_view_mode_toggle"
                            )
                        }

                        // Filters Pill
                        item(key = "pill_filters") {
                            Box {
                                SplitFilterDropdownPill(
                                    label = if (activeFilterCount > 0) "Filters ($activeFilterCount)" else "Filters",
                                    active = activeFilterCount > 0,
                                    leadingIcon = Icons.Rounded.Tune,
                                    onClick = { showFiltersMenu = true },
                                    modifier = Modifier.testTag("split_filter_toggle")
                                )
                                DropdownMenu(
                                    expanded = showFiltersMenu,
                                    onDismissRequest = { showFiltersMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("In Stock Only", fontWeight = if (inStockOnly) FontWeight.Bold else FontWeight.Normal) },
                                        trailingIcon = if (inStockOnly) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(18.dp)) }
                                        } else null,
                                        onClick = {
                                            inStockOnly = !inStockOnly
                                            showFiltersMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Pure Veg Only", fontWeight = if (vegOnly) FontWeight.Bold else FontWeight.Normal) },
                                        trailingIcon = if (vegOnly) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(18.dp)) }
                                        } else null,
                                        onClick = {
                                            vegOnly = !vegOnly
                                            showFiltersMenu = false
                                        }
                                    )
                                    if (hasAnyActiveFilter) {
                                        HorizontalDivider()
                                        DropdownMenuItem(
                                            text = { Text("Reset All Filters", color = QuickGreen, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                inStockOnly = false
                                                vegOnly = false
                                                sortModeName = SplitSortMode.RELEVANCE.name
                                                priceBucketName = SplitPriceBucket.ANY.name
                                                selectedBrandName = null
                                                showFiltersMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Sort Pill
                        item(key = "pill_sort") {
                            Box {
                                SplitFilterDropdownPill(
                                    label = if (sortMode == SplitSortMode.RELEVANCE) "Sort" else sortMode.label.substringAfter(": "),
                                    active = sortMode != SplitSortMode.RELEVANCE,
                                    onClick = { showSortMenu = true },
                                    modifier = Modifier.testTag("split_filter_sort")
                                )
                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false }
                                ) {
                                    SplitSortMode.entries.forEach { mode ->
                                        val isCur = mode == sortMode
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = mode.label,
                                                    fontWeight = if (isCur) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isCur) QuickGreen else onSurface
                                                )
                                            },
                                            trailingIcon = if (isCur) {
                                                { Icon(Icons.Rounded.Check, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(18.dp)) }
                                            } else null,
                                            onClick = {
                                                sortModeName = mode.name
                                                showSortMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Brand / Type Pill
                        if (availableBrands.isNotEmpty()) {
                            item(key = "pill_brand") {
                                Box {
                                    SplitFilterDropdownPill(
                                        label = effectiveBrand ?: "Brand",
                                        active = effectiveBrand != null,
                                        onClick = { showBrandMenu = true },
                                        modifier = Modifier.testTag("split_filter_brand")
                                    )
                                    DropdownMenu(
                                        expanded = showBrandMenu,
                                        onDismissRequest = { showBrandMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "All Brands",
                                                    fontWeight = if (effectiveBrand == null) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (effectiveBrand == null) QuickGreen else onSurface
                                                )
                                            },
                                            onClick = {
                                                selectedBrandName = null
                                                showBrandMenu = false
                                            }
                                        )
                                        availableBrands.forEach { brandLabel ->
                                            val isCur = brandLabel == effectiveBrand
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = brandLabel,
                                                        fontWeight = if (isCur) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isCur) QuickGreen else onSurface
                                                    )
                                                },
                                                trailingIcon = if (isCur) {
                                                    { Icon(Icons.Rounded.Check, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(18.dp)) }
                                                } else null,
                                                onClick = {
                                                    selectedBrandName = brandLabel
                                                    showBrandMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Price Pill
                        item(key = "pill_price") {
                            Box {
                                SplitFilterDropdownPill(
                                    label = if (priceBucket == SplitPriceBucket.ANY) "Price" else priceBucket.label,
                                    active = priceBucket != SplitPriceBucket.ANY,
                                    onClick = { showPriceMenu = true },
                                    modifier = Modifier.testTag("split_filter_price")
                                )
                                DropdownMenu(
                                    expanded = showPriceMenu,
                                    onDismissRequest = { showPriceMenu = false }
                                ) {
                                    SplitPriceBucket.entries.forEach { bucket ->
                                        val isCur = bucket == priceBucket
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = bucket.label,
                                                    fontWeight = if (isCur) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isCur) QuickGreen else onSurface
                                                )
                                            },
                                            trailingIcon = if (isCur) {
                                                { Icon(Icons.Rounded.Check, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(18.dp)) }
                                            } else null,
                                            onClick = {
                                                priceBucketName = bucket.name
                                                showPriceMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (!showLeftSubCatRail && railSubCategories.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("split_horizontal_subcat_strip")
                        ) {
                            item(key = "h_sub_all") {
                                val selected = selectedSubCategory == null
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSubCategory = null
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) QuickGreen else surfaceColor,
                                    border = BorderStroke(1.dp, if (selected) QuickGreen else outlineColor.copy(alpha = 0.55f)),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 13.dp)
                                    ) {
                                        Text(
                                            text = "All",
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (selected) Color.White else onSurface
                                        )
                                    }
                                }
                            }
                            items(railSubCategories, key = { "h_sub_$it" }) { subName ->
                                val selected = selectedSubCategory == subName
                                val conciseLabel = remember(subName) {
                                    subName
                                        .replace(" & Vegetables", "")
                                        .replace(" & Veggies", "")
                                        .replace(" & School Supplies", "")
                                        .replace(" & Seasonings", "")
                                }
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSubCategory = subName
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) QuickGreen else surfaceColor,
                                    border = BorderStroke(1.dp, if (selected) QuickGreen else outlineColor.copy(alpha = 0.55f)),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = conciseLabel,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (selected) Color.White else onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.6.dp, color = outlineColor.copy(alpha = 0.4f))
                }
            }

            // Right Scrollable Product Feed
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val effectiveCols = when (activeViewMode) {
                    ProductViewMode.SINGLE -> 1
                    ProductViewMode.DOUBLE -> 2
                    ProductViewMode.TRIPLE -> when {
                        maxWidth >= 840.dp -> 5
                        maxWidth >= 600.dp -> 4
                        else -> 3
                    }
                }
                val activeRows = remember(displayedProducts, effectiveCols) {
                    displayedProducts.chunked(effectiveCols)
                }

                AnimatedContent(
                    targetState = selectedSubCategory,
                    transitionSpec = {
                        val allTabs = listOf<String?>(null) + railSubCategories
                        val fromIdx = allTabs.indexOf(initialState).coerceAtLeast(0)
                        val toIdx = allTabs.indexOf(targetState).coerceAtLeast(0)
                        val forward = toIdx >= fromIdx
                        (slideInHorizontally(
                            initialOffsetX = { if (forward) (it * 0.55f).roundToInt() else -(it * 0.55f).roundToInt() },
                            animationSpec = tween(durationMillis = 270, easing = SlideNavEasing)
                        ) + fadeIn(animationSpec = tween(210))) togetherWith (
                            slideOutHorizontally(
                                targetOffsetX = { if (forward) -(it / 3) else (it / 3) },
                                animationSpec = tween(durationMillis = 240, easing = SlideNavEasing)
                            ) + fadeOut(animationSpec = tween(160))
                        )
                    },
                    label = "split_subcat_product_slide",
                    modifier = Modifier.fillMaxSize()
                ) { targetSub ->
                    val targetSubProducts = remember(categoryProducts, targetSub) {
                        if (targetSub.isNullOrBlank()) {
                            categoryProducts
                        } else {
                            val exact = categoryProducts.filter { it.subCategory.equals(targetSub, ignoreCase = true) }
                            if (exact.isNotEmpty()) exact else {
                                val token = targetSub.lowercase().substringBefore(",").substringBefore("&").trim()
                                categoryProducts.filter {
                                    it.name.lowercase().contains(token) || it.subCategory.lowercase().contains(token)
                                }
                            }
                        }
                    }
                    val targetBrands = remember(targetSubProducts, brandById) {
                        targetSubProducts
                            .map { p -> p.subBrand.ifBlank { brandById[p.brandId]?.name.orEmpty() } }
                            .filter { it.isNotBlank() }
                            .groupingBy { it }
                            .eachCount()
                            .entries
                            .sortedByDescending { it.value }
                            .map { it.key }
                            .take(16)
                    }
                    val targetBrand = remember(selectedBrandName, targetBrands) {
                        if (selectedBrandName != null && selectedBrandName in targetBrands) selectedBrandName else null
                    }
                    val targetDisplayedProducts = remember(
                        targetSubProducts,
                        trimmedSearch,
                        targetBrand,
                        priceBucket,
                        inStockOnly,
                        vegOnly,
                        sortMode,
                        brandById
                    ) {
                        targetSubProducts
                            .asSequence()
                            .filter { p ->
                                if (trimmedSearch.isBlank()) true else {
                                    val bName = p.subBrand.ifBlank { brandById[p.brandId]?.name.orEmpty() }
                                    p.name.contains(trimmedSearch, ignoreCase = true) ||
                                        bName.contains(trimmedSearch, ignoreCase = true) ||
                                        p.subCategory.contains(trimmedSearch, ignoreCase = true) ||
                                        p.articleNo.contains(trimmedSearch, ignoreCase = true)
                                }
                            }
                            .filter { p ->
                                if (targetBrand == null) true else {
                                    val bName = p.subBrand.ifBlank { brandById[p.brandId]?.name.orEmpty() }
                                    bName.equals(targetBrand, ignoreCase = true)
                                }
                            }
                            .filter { p ->
                                val price = p.defaultVariant.sellingPrice
                                when (priceBucket) {
                                    SplitPriceBucket.ANY -> true
                                    SplitPriceBucket.UNDER_50 -> price <= 50.0
                                    SplitPriceBucket.UNDER_100 -> price <= 100.0
                                    SplitPriceBucket.RANGE_100_300 -> price in 100.0..300.0
                                    SplitPriceBucket.ABOVE_300 -> price >= 300.0
                                }
                            }
                            .filter { p -> !inStockOnly || p.defaultVariant.isInStock }
                            .filter { p -> !vegOnly || p.isVeg }
                            .let { seq ->
                                when (sortMode) {
                                    SplitSortMode.RELEVANCE -> seq.sortedWith(
                                        compareByDescending<Product> { it.defaultVariant.isInStock }
                                            .thenByDescending { it.isFeatured }
                                            .thenByDescending { it.reviewCount }
                                    )
                                    SplitSortMode.PRICE_LOW -> seq.sortedWith(
                                        compareByDescending<Product> { it.defaultVariant.isInStock }
                                            .thenBy { it.defaultVariant.sellingPrice }
                                    )
                                    SplitSortMode.PRICE_HIGH -> seq.sortedWith(
                                        compareByDescending<Product> { it.defaultVariant.isInStock }
                                            .thenByDescending { it.defaultVariant.sellingPrice }
                                    )
                                    SplitSortMode.TOP_RATED -> seq.sortedWith(
                                        compareByDescending<Product> { it.defaultVariant.isInStock }
                                            .thenByDescending { it.rating }
                                            .thenByDescending { it.reviewCount }
                                    )
                                }
                            }
                            .toList()
                    }
                    val targetActiveRows = remember(targetDisplayedProducts, effectiveCols) {
                        targetDisplayedProducts.chunked(effectiveCols)
                    }
                    val targetGridState = if (targetSub == selectedSubCategory) {
                        gridState
                    } else {
                        remember(option.id, targetSub) { LazyListState() }
                    }
                    // Shadow outer names cleanly within this sliding page scope
                    val displayedProducts = targetDisplayedProducts
                    val activeRows = targetActiveRows
                    val productRows = targetActiveRows

                LazyColumn(
                    state = targetGridState,
                    contentPadding = PaddingValues(
                        bottom = if (hasCartItems) 104.dp else 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (effectiveCols >= 3) 18.dp else 10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_split_product_grid")
                ) {
                // Soft Tinted Category Hero Header Banner (like Blinkit's "Fresh seasonal fruits" wash)
                item(key = "split_hero_banner") {
                    val bannerTitle = targetSub ?: option.sectionTitle
                    val bannerSubtitle = if (displayedProducts.size == 1) {
                        "1 product • Express $etaMinutes-min delivery"
                    } else {
                        "${displayedProducts.size} products • Express $etaMinutes-min delivery"
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        option.accentColor.copy(alpha = 0.16f),
                                        option.accentColor.copy(alpha = 0.05f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(start = 12.dp, end = 10.dp, top = 12.dp, bottom = 6.dp)
                            .testTag("home_filtered_results_header")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bannerTitle,
                                    fontSize = 16.5.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = bannerSubtitle,
                                    fontSize = 11.5.sp,
                                    color = mutedColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = surfaceColor,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (targetSub != null) {
                                            HomeSubCategoryProductArtwork(
                                                groupId = option.id,
                                                subCategory = targetSub,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else if (option.iconRes != null) {
                                            val isFullBleed = isFullBleedCategoryDrawable(option.iconRes)
                                            Image(
                                                painter = painterResource(id = option.iconRes),
                                                contentDescription = null,
                                                contentScale = if (isFullBleed) ContentScale.Crop else ContentScale.Fit,
                                                modifier = if (isFullBleed) {
                                                    Modifier.fillMaxSize()
                                                } else {
                                                    Modifier
                                                        .fillMaxSize()
                                                        .padding(3.dp)
                                                }
                                            )
                                        } else {
                                            Icon(
                                                imageVector = option.icon,
                                                contentDescription = null,
                                                tint = option.accentColor,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }

                                if (showCloseButton) {
                                    Surface(
                                        onClick = onClearFilter,
                                        shape = CircleShape,
                                        color = surfaceColor.copy(alpha = 0.92f),
                                        border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .size(30.dp)
                                            .testTag("home_clear_category_filter")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Back to All Home",
                                                tint = mutedColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Empty State if filters narrow to 0
                if (displayedProducts.isEmpty()) {
                    item(key = "split_empty") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = surfaceColor,
                            border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("home_filtered_empty_state")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No matching items here",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (hasAnyActiveFilter) {
                                        "Try clearing a filter or switching sub-categories."
                                    } else {
                                        "Tap All on the left rail to browse the full department."
                                    },
                                    fontSize = 12.sp,
                                    color = mutedColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    onClick = {
                                        if (hasAnyActiveFilter) {
                                            inStockOnly = false
                                            vegOnly = false
                                            sortModeName = SplitSortMode.RELEVANCE.name
                                            priceBucketName = SplitPriceBucket.ANY.name
                                            selectedBrandName = null
                                        } else {
                                            selectedSubCategory = null
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = QuickGreen
                                ) {
                                    Text(
                                        text = if (hasAnyActiveFilter) "Reset Filters" else "Show All Items",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                } else if (activeViewMode == ProductViewMode.SINGLE) {
                    // Single-product horizontal DMart-Ready style card list
                    items(
                        items = displayedProducts,
                        key = { product -> "split_single_${product.id}" }
                    ) { product ->
                        ProductSingleRowCard(
                            product = product,
                            brand = brandById[product.brandId],
                            qtyForVariant = { vid ->
                                cartQtyByProductVariant["${product.id}_$vid"]
                                    ?: if (vid == product.defaultVariant.id) (cartQtyByProductId[product.id] ?: 0) else 0
                            },
                            onProductClick = { onProductClick(product) },
                            onAddClick = { vid ->
                                if (onAddVariantClick != null) onAddVariantClick(product, vid)
                                else onAddClick(product)
                            },
                            onIncrementClick = { vid ->
                                if (onIncrementVariantClick != null) onIncrementVariantClick(product, vid)
                                else onIncrementClick(product)
                            },
                            onDecrementClick = { vid ->
                                if (onDecrementVariantClick != null) onDecrementVariantClick(product, vid)
                                else onDecrementClick(product)
                            },
                            isSaved = product.id in savedProductIds,
                            onSaveClick = onSaveClick?.let { cb -> { cb(product) } },
                            etaMinutes = etaMinutes,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                } else if (effectiveCols >= 3) {
                    // Truly lazy 3-Column Blinkit-style Product Grid (adaptive 3/4/5 cols)
                    items(
                        items = activeRows,
                        key = { row -> "split_3col_row_${row.first().id}" }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { product ->
                                BlinkitThreeColumnProductCard(
                                    product = product,
                                    brand = brandById[product.brandId],
                                    cartQtyByProductId = cartQtyByProductId,
                                    cartQtyByProductVariant = cartQtyByProductVariant,
                                    isSaved = product.id in savedProductIds,
                                    etaMinutes = etaMinutes,
                                    onProductClick = { onProductClick(product) },
                                    onAddClick = { vid ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (onAddVariantClick != null) {
                                            onAddVariantClick(product, vid)
                                        } else {
                                            onAddClick(product)
                                        }
                                    },
                                    onIncrementClick = { vid ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (onIncrementVariantClick != null) {
                                            onIncrementVariantClick(product, vid)
                                        } else {
                                            onIncrementClick(product)
                                        }
                                    },
                                    onDecrementClick = { vid ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (onDecrementVariantClick != null) {
                                            onDecrementVariantClick(product, vid)
                                        } else {
                                            onDecrementClick(product)
                                        }
                                    },
                                    onSaveClick = onSaveClick?.let { cb -> { cb(product) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(effectiveCols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    // 2-Column Blinkit-style Compact Product Grid
                    items(
                        items = productRows,
                        key = { row -> "split_row_${row.first().id}" }
                    ) { rowProducts ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowProducts.forEach { product ->
                                SplitCategoryProductCard(
                                    product = product,
                                    brand = brandById[product.brandId],
                                    quantityInCart = cartQtyByProductId[product.id] ?: 0,
                                    isSaved = product.id in savedProductIds,
                                    etaMinutes = etaMinutes,
                                    onProductClick = { onProductClick(product) },
                                    onAddClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onAddClick(product)
                                    },
                                    onIncrementClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onIncrementClick(product)
                                    },
                                    onDecrementClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDecrementClick(product)
                                    },
                                    onSaveClick = onSaveClick?.let { cb -> { cb(product) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowProducts.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Bottom "See all products ▸" pill (inline Home split mode only)
                    if (showBottomActionPills) {
                        item(key = "split_footer") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val shopTitle = option.shopCategoryTitle
                                if (onSeeAllInCatalog != null && shopTitle != null) {
                                    Surface(
                                        onClick = { onSeeAllInCatalog(shopTitle, targetSub) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = surfaceColor,
                                        border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("home_filtered_open_catalog")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "See all products",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = onSurface
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = onSurface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    onClick = onClearFilter,
                                    shape = RoundedCornerShape(12.dp),
                                    color = QuickGreen.copy(alpha = 0.11f),
                                    border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .testTag("home_filtered_back_to_all")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Back to All Home",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuickGreenDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
                }
            }
        }
    }
}

@Composable
private fun SplitRailItem(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    val barHeight by animateDpAsState(
        targetValue = if (selected) 46.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rail_bar_h_$label"
    )
    val thumbBg by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        animationSpec = tween(160),
        label = "rail_thumb_bg_$label"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = thumbBg,
                border = if (selected) BorderStroke(1.8.dp, QuickGreen) else null,
                modifier = Modifier.size(52.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    iconContent()
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                fontSize = 10.5.sp,
                lineHeight = 12.5.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Right-edge signature emerald vertical indicator bar
        if (barHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(4.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                    .background(QuickGreen)
            )
        }
    }
}

@Composable
private fun SplitFilterDropdownPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) QuickGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) QuickGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        shadowElevation = if (active) 0.dp else 0.5.dp,
        modifier = modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (active) QuickGreen else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                color = if (active) QuickGreenDark else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = if (active) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SplitCategoryProductCard(
    product: Product,
    brand: Brand?,
    quantityInCart: Int,
    isSaved: Boolean,
    etaMinutes: Int,
    onProductClick: () -> Unit,
    onAddClick: () -> Unit,
    onIncrementClick: () -> Unit,
    onDecrementClick: () -> Unit,
    onSaveClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val variant = product.defaultVariant
    val inStock = variant.isInStock
    val inCart = quantityInCart > 0

    Surface(
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (inCart) 1.3.dp else 0.7.dp,
            color = if (inCart) QuickGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .clickable(onClick = onProductClick)
            .testTag("split_product_card_${product.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            // Product Visual + Save Heart + Overlapping ADD / Stepper button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .padding(start = 6.dp, end = 6.dp, top = 6.dp)
            ) {
                ProductVisual(
                    imageKey = product.imageKey,
                    colorHex = product.colorHex,
                    iconSize = 38.dp,
                    imageUrl = product.imageUrl,
                    brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                    brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, brand?.logoUrl.orEmpty()),
                    brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                )

                // Veg / Non-Veg dot top-left
                val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)
                Surface(
                    color = Color.White.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.dp, dietColor),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .size(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(6.5.dp)
                                .background(dietColor, CircleShape)
                        )
                    }
                }

                // Heart Save Icon top-right (matching Blinkit reference)
                if (onSaveClick != null) {
                    Surface(
                        onClick = onSaveClick,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isSaved) "Remove from saved" else "Save product",
                                tint = if (isSaved) Color(0xFFEF4444) else Color(0xFF4B5563),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // Pack Label + Overlapping ADD / Live Stepper Row (matching Blinkit reference)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp)
                    .offset(y = (-6).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = variant.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                AnimatedContent(
                    targetState = inStock to inCart,
                    transitionSpec = {
                        (fadeIn(tween(140)) + scaleIn(initialScale = 0.9f))
                            .togetherWith(fadeOut(tween(100)) + scaleOut(targetScale = 0.9f))
                            .using(SizeTransform(clip = false))
                    },
                    label = "split_card_add_${product.id}"
                ) { (stockAvail, hasQty) ->
                    if (!stockAvail) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "OOS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    } else if (!hasQty) {
                        Surface(
                            onClick = onAddClick,
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, QuickGreen),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("split_add_${product.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 13.dp)
                            ) {
                                Text(
                                    text = "ADD",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuickGreen
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = QuickGreen,
                            shadowElevation = 2.dp,
                            modifier = Modifier.height(30.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            ) {
                                IconButton(
                                    onClick = onDecrementClick,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease ${product.name}",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "$quantityInCart",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                IconButton(
                                    onClick = onIncrementClick,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase ${product.name}",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Price (MRP, no discount) + Product Name + ETA/Rating
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "₹${variant.sellingPrice.roundToInt()}",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = product.name,
                    fontSize = 12.sp,
                    lineHeight = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(32.dp)
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "$etaMinutes mins",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = String.format("%.1f", product.rating),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BlinkitThreeColumnProductCard(
    product: Product,
    brand: Brand?,
    cartQtyByProductId: Map<String, Int>,
    cartQtyByProductVariant: Map<String, Int>,
    isSaved: Boolean,
    etaMinutes: Int,
    onProductClick: () -> Unit,
    onAddClick: (variantId: String) -> Unit,
    onIncrementClick: (variantId: String) -> Unit,
    onDecrementClick: (variantId: String) -> Unit,
    onSaveClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var selectedVariantId by remember(product.id) { mutableStateOf(product.defaultVariant.id) }
    val selectedVariant = product.variants.firstOrNull { it.id == selectedVariantId } ?: product.defaultVariant
    var showVariantMenu by remember { mutableStateOf(false) }

    val qty = if (cartQtyByProductVariant.isNotEmpty()) {
        cartQtyByProductVariant["${product.id}_${selectedVariant.id}"] ?: 0
    } else {
        cartQtyByProductId[product.id] ?: 0
    }
    val inStock = selectedVariant.isInStock
    val inCart = qty > 0
    val hasMultipleOptions = product.variants.size > 1
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onProductClick)
            .testTag("split_3col_card_${product.id}")
    ) {
        // Upper Rounded Card: Full product photo + pagination dots + veg dot + pack size & ADD strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isDarkSurface) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF6F7F9),
            border = BorderStroke(
                width = if (inCart) 1.3.dp else 0.7.dp,
                color = if (inCart) QuickGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.95f)
                        .background(if (isDarkSurface) MaterialTheme.colorScheme.surfaceVariant else Color.White)
                ) {
                    ProductVisual(
                        imageKey = product.imageKey,
                        colorHex = product.colorHex,
                        iconSize = 36.dp,
                        imageUrl = product.imageUrl,
                        brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                        brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, brand?.logoUrl.orEmpty()),
                        brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )

                    // Subtle heart save toggle top-right
                    if (onSaveClick != null) {
                        Surface(
                            onClick = onSaveClick,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isSaved) "Remove from saved" else "Save product",
                                    tint = if (isSaved) Color(0xFFEF4444) else Color(0xFF4B5563),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    // Bottom-left pagination dots hint matching Blinkit screenshot
                    if (hasMultipleOptions) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 6.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val dotCount = product.variants.size.coerceAtMost(4)
                            val activeIndex = product.variants.indexOfFirst { it.id == selectedVariant.id }
                                .coerceIn(0, dotCount - 1)
                            repeat(dotCount) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(if (idx == activeIndex) 5.dp else 4.dp)
                                        .background(
                                            if (idx == activeIndex) Color(0xFF1F2937) else Color(0xFF9CA3AF).copy(alpha = 0.7f),
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }

                    // Bottom-right Veg / Non-Veg square badge matching Blinkit screenshot
                    val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(3.dp),
                        border = BorderStroke(1.dp, dietColor),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .size(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(dietColor, CircleShape)
                            )
                        }
                    }
                }

                // Bottom integrated bar: pack size left + outlined green ADD ("X options") right
                Surface(
                    color = if (isDarkSurface) MaterialTheme.colorScheme.surface else Color(0xFFF3F6F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 5.dp, end = 3.dp, top = 3.dp, bottom = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedVariant.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (hasMultipleOptions) {
                                        Modifier.clickable { showVariantMenu = true }
                                    } else {
                                        Modifier
                                    }
                                )
                        )

                        Spacer(Modifier.width(2.dp))

                        Box {
                            AnimatedContent(
                                targetState = inStock to inCart,
                                transitionSpec = {
                                    (fadeIn(tween(140)) + scaleIn(initialScale = 0.9f))
                                        .togetherWith(fadeOut(tween(100)) + scaleOut(targetScale = 0.9f))
                                        .using(SizeTransform(clip = false))
                                },
                                label = "blinkit_3col_add_${product.id}"
                            ) { (stockAvail, hasQty) ->
                                if (!stockAvail) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "OOS",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                                        )
                                    }
                                } else if (!hasQty) {
                                    Surface(
                                        onClick = {
                                            if (hasMultipleOptions) {
                                                showVariantMenu = true
                                            } else {
                                                onAddClick(selectedVariant.id)
                                            }
                                        },
                                        shape = RoundedCornerShape(7.dp),
                                        color = if (isDarkSurface) MaterialTheme.colorScheme.surface else Color.White,
                                        border = BorderStroke(1.2.dp, QuickGreen),
                                        modifier = Modifier.testTag("split_3col_add_${product.id}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(
                                                horizontal = if (hasMultipleOptions) 5.dp else 10.dp,
                                                vertical = if (hasMultipleOptions) 2.5.dp else 6.dp
                                            )
                                        ) {
                                            Text(
                                                text = "ADD",
                                                fontSize = 10.5.sp,
                                                lineHeight = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = QuickGreenDark
                                            )
                                            if (hasMultipleOptions) {
                                                Text(
                                                    text = "${product.variants.size} options",
                                                    fontSize = 7.5.sp,
                                                    lineHeight = 8.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = QuickGreenDark.copy(alpha = 0.85f),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = QuickGreen,
                                        modifier = Modifier.height(27.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 1.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onDecrementClick(selectedVariant.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Remove,
                                                    contentDescription = "Decrease ${product.name}",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Text(
                                                text = "$qty",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 2.dp)
                                            )
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onIncrementClick(selectedVariant.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Increase ${product.name}",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            DropdownMenu(
                                expanded = showVariantMenu,
                                onDismissRequest = { showVariantMenu = false }
                            ) {
                                product.variants.forEach { v ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${v.label} — ₹${v.sellingPrice.roundToInt()}")
                                        },
                                        onClick = {
                                            selectedVariantId = v.id
                                            showVariantMenu = false
                                            onAddClick(v.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(5.dp))

        // Price Row: bold ₹ price + muted strikethrough MRP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "₹${selectedVariant.sellingPrice.roundToInt()}",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                Text(
                    text = "₹${selectedVariant.mrp.roundToInt()}",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(2.dp))

        // 2-line product title matching Blinkit screenshot
        Text(
            text = product.name,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        )

        Spacer(Modifier.height(3.dp))

        // Compact gold 5-star rating row matching Blinkit screenshot
        if (product.rating > 0) {
            Row(
                modifier = Modifier.padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                val filledStars = product.rating.roundToInt().coerceIn(0, 5)
                repeat(5) { idx ->
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (idx < filledStars) Color(0xFFF4B400) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.size(10.dp)
                    )
                }
                if (product.reviewCount > 0) {
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = formatCompactReviewCount(product.reviewCount),
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
        }

        // Delivery ETA line matching Blinkit screenshot
        Row(
            modifier = Modifier.padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(10.5.dp)
            )
            Text(
                text = "$etaMinutes mins",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatCompactReviewCount(count: Int): String = when {
    count >= 100000 -> String.format("%.1f lac", count / 100000f)
    count >= 1000 -> String.format("%.1fk", count / 1000f)
    else -> "($count)"
}
