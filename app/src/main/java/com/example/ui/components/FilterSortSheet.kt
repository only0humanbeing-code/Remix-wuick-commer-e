package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Brand
import com.example.model.Category
import com.example.model.DietaryFilter
import com.example.model.Product
import com.example.model.ProductFilterState
import com.example.model.SortOption
import com.example.ui.theme.QuickGreen
import com.example.util.SmartCatalogSearchEngine

private enum class FilterFacetTab(val label: String, val searchPlaceholder: String?) {
    CATEGORIES("Categories", "Search by category"),
    BRANDS("Brands", "Search by brand"),
    PRICE("Price", null),
    PACK_SIZE("Pack Size", "Search by pack size"),
    OFFERS("Offers", null),
    DIETARY("Veg/Non Veg", null),
    RATING("Rating", null),
    SORT("Sort By", null)
}

private data class PriceBucket(
    val label: String,
    val min: Int?,
    val max: Int?
)

private val priceBuckets = listOf(
    PriceBucket("Any Price", null, null),
    PriceBucket("Under ₹50", null, 50),
    PriceBucket("₹50 – ₹100", 50, 100),
    PriceBucket("₹100 – ₹150", 100, 150),
    PriceBucket("₹150 – ₹300", 150, 300),
    PriceBucket("₹300 – ₹500", 300, 500),
    PriceBucket("Above ₹500", 500, null)
)

private val discountOptions = listOf(
    0 to "Any Discount",
    5 to "5% & above OFF",
    10 to "10% & above OFF",
    15 to "15% & above OFF",
    20 to "20% & above OFF",
    25 to "25% & above OFF",
    30 to "30% & above OFF"
)

private val ratingOptions = listOf(
    0.0 to "All Ratings",
    4.0 to "4.0★ & above",
    4.5 to "4.5★ & above",
    4.7 to "4.7★ & above"
)

@Composable
fun FilterSortBottomSheet(
    currentFilter: ProductFilterState,
    brands: List<Brand>,
    packSizes: List<String>,
    onApply: (ProductFilterState) -> Unit,
    onDismiss: () -> Unit,
    categories: List<Category> = emptyList(),
    products: List<Product> = emptyList()
) {
    var draft by remember(currentFilter) { mutableStateOf(currentFilter) }
    var activeTab by rememberSaveable { mutableStateOf(FilterFacetTab.CATEGORIES) }
    var searchByTab by remember { mutableStateOf(mapOf<FilterFacetTab, String>()) }

    val brandNames = remember(brands) { brands.associate { it.id to it.name } }
    val categoryNames = remember(categories) { categories.associate { it.id to it.name } }

    // Products scoped to the active screen (search query, route category/brand/sub-category)
    val scopedProducts = remember(products, currentFilter, brandNames, categoryNames) {
        if (products.isEmpty()) emptyList()
        else {
            val q = currentFilter.query.trim()
            products.filter { prod ->
                val matchesCat = currentFilter.categoryId == null || prod.categoryId == currentFilter.categoryId
                val matchesBrand = currentFilter.brandId == null || prod.brandId == currentFilter.brandId
                val matchesSubBrand = currentFilter.subBrand == null || prod.subBrand == currentFilter.subBrand
                val matchesShopCat = currentFilter.shopCategory == null || prod.shopCategory == currentFilter.shopCategory
                val matchesSubCat = currentFilter.subCategory == null || prod.subCategory == currentFilter.subCategory
                val matchesQuery = q.isEmpty() || SmartCatalogSearchEngine.scoreProduct(
                    product = prod,
                    query = q,
                    brandName = brandNames[prod.brandId].orEmpty(),
                    categoryName = categoryNames[prod.categoryId].orEmpty()
                ) > 0
                matchesCat && matchesBrand && matchesSubBrand && matchesShopCat && matchesSubCat && matchesQuery
            }
        }
    }

    val liveMatchCount = remember(scopedProducts, draft) {
        if (scopedProducts.isEmpty()) null
        else {
            val minP = draft.minPrice
            val maxP = draft.maxPrice
            scopedProducts.count { prod ->
                val matchesCats = draft.selectedCategoryIds.isEmpty() || prod.categoryId in draft.selectedCategoryIds
                val matchesBrands = draft.selectedBrands.isEmpty() || prod.brandId in draft.selectedBrands
                val matchesMin = minP == null || prod.variants.any { it.sellingPrice >= minP }
                val matchesMax = maxP == null || prod.variants.any { it.sellingPrice <= maxP }
                val matchesDisc = draft.minDiscountPercent <= 0 || prod.variants.any { it.discountPercent >= draft.minDiscountPercent }
                val matchesRating = prod.rating >= draft.minRating
                val matchesPack = draft.selectedPackSizes.isEmpty() || prod.variants.any { it.label in draft.selectedPackSizes }
                val matchesDietary = when (draft.dietaryFilter) {
                    DietaryFilter.ALL -> true
                    DietaryFilter.VEG -> prod.isVeg
                    DietaryFilter.NON_VEG -> !prod.isVeg
                }
                val matchesStock = !draft.inStockOnly || prod.anyVariantInStock
                matchesCats && matchesBrands && matchesMin && matchesMax &&
                    matchesDisc && matchesRating && matchesPack && matchesDietary && matchesStock
            }
        }
    }

    val categoryCounts = remember(scopedProducts) {
        scopedProducts.groupingBy { it.categoryId }.eachCount()
    }
    val brandCounts = remember(scopedProducts) {
        scopedProducts.groupingBy { it.brandId }.eachCount()
    }
    val packCounts = remember(scopedProducts) {
        val map = mutableMapOf<String, Int>()
        scopedProducts.forEach { prod ->
            prod.variants.map { it.label }.distinct().forEach { label ->
                map[label] = (map[label] ?: 0) + 1
            }
        }
        map
    }
    val vegCount = remember(scopedProducts) { scopedProducts.count { it.isVeg } }
    val nonVegCount = remember(scopedProducts) { scopedProducts.count { !it.isVeg } }
    val inStockCount = remember(scopedProducts) { scopedProducts.count { it.anyVariantInStock } }

    val hasAnyFilterSelected = draft.activeFilterCount > 0 || draft.sortOption != SortOption.RELEVANCE
    val hasChanges = draft != currentFilter
    val facetSearchQuery = searchByTab[activeTab].orEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .imePadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                horizontalAlignment = Alignment.End
            ) {
                // Floating circular X close button above the top-right corner of the sheet
                Box(
                    modifier = Modifier
                        .padding(end = 14.dp, bottom = 10.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .testTag("filter_sheet_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Filters",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Main split-view Filter sheet
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.76f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                    ) {
                        // Sheet Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Filters",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (draft.activeFilterCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = QuickGreen.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "${draft.activeFilterCount} active",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), thickness = 0.8.dp)

                        // Two-pane split content
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            // Left facet rail
                            Column(
                                modifier = Modifier
                                    .width(126.dp)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    .verticalScroll(rememberScrollState())
                            ) {
                                FilterFacetTab.entries.forEach { tab ->
                                    val isSelected = tab == activeTab
                                    val activeCount = when (tab) {
                                        FilterFacetTab.CATEGORIES -> draft.selectedCategoryIds.size
                                        FilterFacetTab.BRANDS -> draft.selectedBrands.size
                                        FilterFacetTab.PRICE -> if (draft.minPrice != null || draft.maxPrice != null) 1 else 0
                                        FilterFacetTab.PACK_SIZE -> draft.selectedPackSizes.size
                                        FilterFacetTab.OFFERS ->
                                            (if (draft.minDiscountPercent > 0) 1 else 0) + (if (draft.inStockOnly) 1 else 0)
                                        FilterFacetTab.DIETARY -> if (draft.dietaryFilter != DietaryFilter.ALL) 1 else 0
                                        FilterFacetTab.RATING -> if (draft.minRating > 0.0) 1 else 0
                                        FilterFacetTab.SORT -> if (draft.sortOption != SortOption.RELEVANCE) 1 else 0
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.surface
                                                else Color.Transparent
                                            )
                                            .clickable(role = Role.Tab) { activeTab = tab }
                                            .testTag("filter_tab_${tab.name.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.5.dp)
                                                .height(28.dp)
                                                .background(
                                                    color = if (isSelected) QuickGreen else Color.Transparent,
                                                    shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                                                )
                                        )
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = 10.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = tab.label,
                                                fontSize = 13.5.sp,
                                                lineHeight = 17.sp,
                                                fontWeight = if (isSelected || activeCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (activeCount > 0) {
                                                Spacer(Modifier.width(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .background(QuickGreen, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "$activeCount",
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), thickness = 0.8.dp)

                            // Right facet options pane
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                activeTab.searchPlaceholder?.let { placeholder ->
                                    FacetSearchField(
                                        query = facetSearchQuery,
                                        placeholder = placeholder,
                                        onQueryChange = { updated ->
                                            searchByTab = searchByTab + (activeTab to updated)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }

                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentPadding = PaddingValues(
                                        top = if (activeTab.searchPlaceholder == null) 8.dp else 0.dp,
                                        bottom = 12.dp
                                    )
                                ) {
                                    when (activeTab) {
                                        FilterFacetTab.CATEGORIES -> {
                                            val q = facetSearchQuery.trim()
                                            val filteredCats = categories
                                                .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) }
                                                .sortedWith(
                                                    compareByDescending<Category> { it.id in draft.selectedCategoryIds }
                                                        .thenByDescending { categoryCounts[it.id] ?: 0 }
                                                        .thenBy { it.name }
                                                )
                                            if (filteredCats.isEmpty()) {
                                                item { EmptyFacetHint("No matching categories") }
                                            } else {
                                                items(filteredCats, key = { "cat_${it.id}" }) { cat ->
                                                    val checked = cat.id in draft.selectedCategoryIds
                                                    FilterCheckboxRow(
                                                        label = cat.name,
                                                        checked = checked,
                                                        count = if (scopedProducts.isNotEmpty()) categoryCounts[cat.id] ?: 0 else null,
                                                        onClick = {
                                                            val next = if (checked) draft.selectedCategoryIds - cat.id
                                                            else draft.selectedCategoryIds + cat.id
                                                            draft = draft.copy(selectedCategoryIds = next)
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        FilterFacetTab.BRANDS -> {
                                            val q = facetSearchQuery.trim()
                                            val filteredBrands = brands
                                                .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) }
                                                .sortedWith(
                                                    compareByDescending<Brand> { it.id in draft.selectedBrands }
                                                        .thenByDescending { brandCounts[it.id] ?: 0 }
                                                        .thenBy { it.name }
                                                )
                                            if (filteredBrands.isEmpty()) {
                                                item { EmptyFacetHint("No matching brands") }
                                            } else {
                                                items(filteredBrands, key = { "brand_${it.id}" }) { brand ->
                                                    val checked = brand.id in draft.selectedBrands
                                                    FilterCheckboxRow(
                                                        label = brand.name,
                                                        checked = checked,
                                                        count = if (scopedProducts.isNotEmpty()) brandCounts[brand.id] ?: 0 else null,
                                                        onClick = {
                                                            val next = if (checked) draft.selectedBrands - brand.id
                                                            else draft.selectedBrands + brand.id
                                                            draft = draft.copy(selectedBrands = next)
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        FilterFacetTab.PRICE -> {
                                            items(priceBuckets, key = { "price_${it.label}" }) { bucket ->
                                                val checked = draft.minPrice == bucket.min && draft.maxPrice == bucket.max
                                                val count = if (scopedProducts.isEmpty()) null else {
                                                    scopedProducts.count { prod ->
                                                        val okMin = bucket.min == null || prod.variants.any { it.sellingPrice >= bucket.min }
                                                        val okMax = bucket.max == null || prod.variants.any { it.sellingPrice <= bucket.max }
                                                        okMin && okMax
                                                    }
                                                }
                                                FilterCheckboxRow(
                                                    label = bucket.label,
                                                    checked = checked,
                                                    count = count,
                                                    onClick = {
                                                        draft = draft.copy(minPrice = bucket.min, maxPrice = bucket.max)
                                                    }
                                                )
                                            }
                                        }

                                        FilterFacetTab.PACK_SIZE -> {
                                            val q = facetSearchQuery.trim()
                                            val filteredPacks = packSizes
                                                .filter { q.isEmpty() || it.contains(q, ignoreCase = true) }
                                                .sortedWith(
                                                    compareByDescending<String> { it in draft.selectedPackSizes }
                                                        .thenByDescending { packCounts[it] ?: 0 }
                                                        .thenBy { it }
                                                )
                                            if (filteredPacks.isEmpty()) {
                                                item { EmptyFacetHint("No matching pack sizes") }
                                            } else {
                                                items(filteredPacks, key = { "pack_$it" }) { pack ->
                                                    val checked = pack in draft.selectedPackSizes
                                                    FilterCheckboxRow(
                                                        label = pack,
                                                        checked = checked,
                                                        count = if (scopedProducts.isNotEmpty()) packCounts[pack] ?: 0 else null,
                                                        onClick = {
                                                            val next = if (checked) draft.selectedPackSizes - pack
                                                            else draft.selectedPackSizes + pack
                                                            draft = draft.copy(selectedPackSizes = next)
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        FilterFacetTab.OFFERS -> {
                                            items(discountOptions, key = { "disc_${it.first}" }) { (pct, label) ->
                                                val checked = draft.minDiscountPercent == pct
                                                val count = if (scopedProducts.isEmpty()) null else {
                                                    if (pct == 0) scopedProducts.size
                                                    else scopedProducts.count { p -> p.variants.any { it.discountPercent >= pct } }
                                                }
                                                FilterCheckboxRow(
                                                    label = label,
                                                    checked = checked,
                                                    count = count,
                                                    onClick = { draft = draft.copy(minDiscountPercent = pct) }
                                                )
                                            }
                                            item {
                                                HorizontalDivider(
                                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                            item {
                                                FilterCheckboxRow(
                                                    label = "In-Stock Items Only",
                                                    checked = draft.inStockOnly,
                                                    count = if (scopedProducts.isNotEmpty()) inStockCount else null,
                                                    onClick = { draft = draft.copy(inStockOnly = !draft.inStockOnly) }
                                                )
                                            }
                                        }

                                        FilterFacetTab.DIETARY -> {
                                            items(DietaryFilter.entries, key = { "diet_${it.name}" }) { option ->
                                                val checked = draft.dietaryFilter == option
                                                val count = if (scopedProducts.isEmpty()) null else when (option) {
                                                    DietaryFilter.ALL -> scopedProducts.size
                                                    DietaryFilter.VEG -> vegCount
                                                    DietaryFilter.NON_VEG -> nonVegCount
                                                }
                                                val badgeColor = when (option) {
                                                    DietaryFilter.VEG -> Color(0xFF16A34A)
                                                    DietaryFilter.NON_VEG -> Color(0xFFDC2626)
                                                    DietaryFilter.ALL -> null
                                                }
                                                FilterCheckboxRow(
                                                    label = when (option) {
                                                        DietaryFilter.ALL -> "All Items"
                                                        DietaryFilter.VEG -> "Vegetarian"
                                                        DietaryFilter.NON_VEG -> "Non-Vegetarian"
                                                    },
                                                    checked = checked,
                                                    count = count,
                                                    leadingDotColor = badgeColor,
                                                    onClick = { draft = draft.copy(dietaryFilter = option) }
                                                )
                                            }
                                        }

                                        FilterFacetTab.RATING -> {
                                            items(ratingOptions, key = { "rating_${it.first}" }) { (minR, label) ->
                                                val checked = draft.minRating == minR
                                                val count = if (scopedProducts.isEmpty()) null else {
                                                    scopedProducts.count { it.rating >= minR }
                                                }
                                                FilterCheckboxRow(
                                                    label = label,
                                                    checked = checked,
                                                    count = count,
                                                    onClick = { draft = draft.copy(minRating = minR) }
                                                )
                                            }
                                        }

                                        FilterFacetTab.SORT -> {
                                            items(SortOption.entries, key = { "sort_${it.name}" }) { option ->
                                                FilterCheckboxRow(
                                                    label = option.label,
                                                    checked = draft.sortOption == option,
                                                    count = null,
                                                    onClick = { draft = draft.copy(sortOption = option) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), thickness = 0.8.dp)

                        // Bottom action bar: CLEAR ALL | APPLY
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    draft = ProductFilterState(
                                        query = draft.query,
                                        categoryId = draft.categoryId,
                                        brandId = draft.brandId,
                                        subBrand = draft.subBrand,
                                        shopCategory = draft.shopCategory,
                                        subCategory = draft.subCategory
                                    )
                                    searchByTab = emptyMap()
                                },
                                enabled = hasAnyFilterSelected || hasChanges,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reset_filters_button")
                            ) {
                                Text(
                                    text = "CLEAR ALL",
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp,
                                    color = if (hasAnyFilterSelected || hasChanges) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }

                            Button(
                                onClick = { onApply(draft) },
                                enabled = hasChanges || hasAnyFilterSelected,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = QuickGreen,
                                    contentColor = Color.White,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(48.dp)
                                    .testTag("apply_filters_button")
                            ) {
                                Text(
                                    text = if (liveMatchCount != null && (hasChanges || hasAnyFilterSelected)) {
                                        "APPLY ($liveMatchCount)"
                                    } else {
                                        "APPLY"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FacetSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp)
            )
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            .padding(start = 10.dp, end = if (query.isNotEmpty()) 0.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(QuickGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("filter_facet_search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterCheckboxRow(
    label: String,
    checked: Boolean,
    count: Int?,
    onClick: () -> Unit,
    leadingDotColor: Color? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Crisp square checkbox matching the reference layout
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(
                    color = if (checked) QuickGreen else Color.Transparent,
                    shape = RoundedCornerShape(3.dp)
                )
                .border(
                    width = 1.6.dp,
                    color = if (checked) QuickGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(3.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        if (leadingDotColor != null) {
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .border(1.2.dp, leadingDotColor, RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(leadingDotColor, CircleShape)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$count",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyFacetHint(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
