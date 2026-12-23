package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BritanniaBrandCatalog
import com.example.data.local.DaburBrandCatalog
import com.example.data.local.HulBrandCatalog
import com.example.data.local.ItcBrandCatalog
import com.example.data.local.PepsiCoBrandCatalog
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Product
import com.example.ui.components.ProductVisual
import com.example.ui.components.SubBrandVisualCard
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import kotlin.math.roundToInt

data class SubBrandEntry(
    val name: String,
    val representativeProduct: Product? = null,
    val productCount: Int = 0,
    val segment: String = ""
)

private enum class MfgSortMode(val label: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    TOP_RATED("Top Rated")
}

private enum class MfgPriceBucket(val label: String) {
    ANY("Any Price"),
    UNDER_50("Under ₹50"),
    UNDER_100("Under ₹100"),
    RANGE_100_300("₹100 – ₹300"),
    ABOVE_300("₹300 & above")
}

private val SubBrandTileBg = Color(0xFFFFF7EE)

@Composable
fun ManufacturerBrandsScreen(
    manufacturer: Brand,
    productsForManufacturer: List<Product>,
    cartItems: List<CartItem> = emptyList(),
    notifyProductIds: Set<String> = emptySet(),
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSubBrandClick: (SubBrandEntry) -> Unit,
    onViewAllManufacturerProducts: () -> Unit,
    onProductClick: (Product) -> Unit = {},
    onAddClick: (Product, String) -> Unit = { _, _ -> },
    onIncrementClick: (Product, String) -> Unit = { _, _ -> },
    onDecrementClick: (Product, String) -> Unit = { _, _ -> },
    onNotifyClick: (Product) -> Unit = {},
    allBrands: List<Brand> = emptyList(),
    allProducts: List<Product> = emptyList(),
    onSwitchManufacturer: (Brand) -> Unit = {},
    onBuyNowCheckout: (Product, String) -> Unit = { _, _ -> },
    onOpenDirectoryClick: () -> Unit = {},
    savedProductIds: Set<String> = emptySet(),
    etaMinutes: Int = 10,
    onSaveClick: ((Product) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showSearchField by remember(manufacturer.id) { mutableStateOf(false) }
    var searchQuery by remember(manufacturer.id) { mutableStateOf("") }

    var sortModeName by rememberSaveable(manufacturer.id) { mutableStateOf(MfgSortMode.RELEVANCE.name) }
    var priceBucketName by rememberSaveable(manufacturer.id) { mutableStateOf(MfgPriceBucket.ANY.name) }
    var selectedFilterBrand by rememberSaveable(manufacturer.id) { mutableStateOf<String?>(null) }
    var inStockOnly by rememberSaveable(manufacturer.id) { mutableStateOf(false) }
    var vegOnly by rememberSaveable(manufacturer.id) { mutableStateOf(false) }

    var showFiltersMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showBrandMenu by remember { mutableStateOf(false) }
    var showPriceMenu by remember { mutableStateOf(false) }

    val sortMode = remember(sortModeName) {
        runCatching { MfgSortMode.valueOf(sortModeName) }.getOrDefault(MfgSortMode.RELEVANCE)
    }
    val priceBucket = remember(priceBucketName) {
        runCatching { MfgPriceBucket.valueOf(priceBucketName) }.getOrDefault(MfgPriceBucket.ANY)
    }

    val cartQtyByProductAndVariant = remember(cartItems) {
        cartItems.associate { "${it.productId}_${it.variantId}" to it.quantity }
    }

    val isItcManufacturer = manufacturer.id == ItcBrandCatalog.PARENT_BRAND_ID
    val isHulManufacturer = manufacturer.id == HulBrandCatalog.PARENT_BRAND_ID
    val isPepsiCoManufacturer = manufacturer.id == PepsiCoBrandCatalog.PARENT_BRAND_ID
    val isBritanniaManufacturer = manufacturer.id == BritanniaBrandCatalog.PARENT_BRAND_ID
    val isDaburManufacturer = manufacturer.id == DaburBrandCatalog.PARENT_BRAND_ID

    val allSubBrands = remember(productsForManufacturer, manufacturer.id, manufacturer.name) {
        val groupedBySub = productsForManufacturer.groupBy { it.subBrand.ifBlank { manufacturer.name } }
        val curatedPairs: List<Pair<String, String>>? = when {
            isItcManufacturer -> ItcBrandCatalog.brands.map { it.name to it.segment }
            isHulManufacturer -> HulBrandCatalog.brands.map { it.name to it.segment }
            isPepsiCoManufacturer -> PepsiCoBrandCatalog.brands.map { it.name to it.segment }
            isBritanniaManufacturer -> BritanniaBrandCatalog.brands.map { it.name to it.segment }
            isDaburManufacturer -> DaburBrandCatalog.brands.map { it.name to it.segment }
            else -> null
        }
        if (curatedPairs != null) {
            val curatedSet = curatedPairs.map { it.first }.toSet()
            val curatedEntries = curatedPairs.map { (subName, seg) ->
                val matchedItems = groupedBySub[subName].orEmpty()
                SubBrandEntry(
                    name = subName,
                    representativeProduct = matchedItems.firstOrNull(),
                    productCount = matchedItems.size,
                    segment = seg
                )
            }
            val extraEntries = groupedBySub
                .filterKeys { it !in curatedSet }
                .map { (subName, items) ->
                    SubBrandEntry(
                        name = subName,
                        representativeProduct = items.firstOrNull(),
                        productCount = items.size,
                        segment = items.firstOrNull()?.subCategory.orEmpty()
                    )
                }
                .sortedBy { it.name }
            curatedEntries + extraEntries
        } else {
            groupedBySub
                .map { (subName, items) ->
                    SubBrandEntry(
                        name = subName,
                        representativeProduct = items.firstOrNull(),
                        productCount = items.size
                    )
                }
                .sortedBy { it.name }
        }
    }

    val trimmedQuery = searchQuery.trim()
    val subBrands = remember(allSubBrands, trimmedQuery) {
        if (trimmedQuery.isBlank()) allSubBrands
        else allSubBrands.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
    }
    val subBrandRows = remember(subBrands) { subBrands.chunked(5) }

    val availableFilterBrands = remember(productsForManufacturer, manufacturer.name) {
        productsForManufacturer
            .map { it.subBrand.ifBlank { manufacturer.name } }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }

    val effectiveFilterBrand = remember(selectedFilterBrand, availableFilterBrands) {
        if (selectedFilterBrand != null && selectedFilterBrand in availableFilterBrands) selectedFilterBrand else null
    }

    val displayedProducts = remember(
        productsForManufacturer,
        trimmedQuery,
        effectiveFilterBrand,
        priceBucket,
        inStockOnly,
        vegOnly,
        sortMode,
        manufacturer.name
    ) {
        productsForManufacturer
            .asSequence()
            .filter { prod ->
                val effectiveSub = prod.subBrand.ifBlank { manufacturer.name }
                val matchesQuery = trimmedQuery.isBlank() ||
                    prod.name.contains(trimmedQuery, ignoreCase = true) ||
                    effectiveSub.contains(trimmedQuery, ignoreCase = true) ||
                    prod.articleNo.contains(trimmedQuery, ignoreCase = true)
                val matchesBrand = effectiveFilterBrand == null ||
                    effectiveSub.equals(effectiveFilterBrand, ignoreCase = true)
                matchesQuery && matchesBrand
            }
            .filter { prod ->
                val price = prod.defaultVariant.sellingPrice
                when (priceBucket) {
                    MfgPriceBucket.ANY -> true
                    MfgPriceBucket.UNDER_50 -> price <= 50.0
                    MfgPriceBucket.UNDER_100 -> price <= 100.0
                    MfgPriceBucket.RANGE_100_300 -> price in 100.0..300.0
                    MfgPriceBucket.ABOVE_300 -> price >= 300.0
                }
            }
            .filter { prod -> !inStockOnly || prod.defaultVariant.isInStock }
            .filter { prod -> !vegOnly || prod.isVeg }
            .let { seq ->
                when (sortMode) {
                    MfgSortMode.RELEVANCE -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenByDescending { it.isFeatured }
                            .thenBy { it.subBrand }
                            .thenBy { it.name }
                    )
                    MfgSortMode.PRICE_LOW -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenBy { it.defaultVariant.sellingPrice }
                    )
                    MfgSortMode.PRICE_HIGH -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenByDescending { it.defaultVariant.sellingPrice }
                    )
                    MfgSortMode.TOP_RATED -> seq.sortedWith(
                        compareByDescending<Product> { it.defaultVariant.isInStock }
                            .thenByDescending { it.rating }
                            .thenByDescending { it.reviewCount }
                    )
                }
            }
            .toList()
    }

    val productRows = remember(displayedProducts) { displayedProducts.chunked(2) }
    val activeFilterCount = (if (inStockOnly) 1 else 0) + (if (vegOnly) 1 else 0)
    val hasAnyActiveFilter = activeFilterCount > 0 ||
        sortMode != MfgSortMode.RELEVANCE ||
        priceBucket != MfgPriceBucket.ANY ||
        effectiveFilterBrand != null

    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Clean Green Header
        Surface(
            color = QuickGreen,
            contentColor = Color.White,
            tonalElevation = 4.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("manufacturer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = manufacturer.name.uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )
                    IconButton(
                        onClick = {
                            if (showSearchField) {
                                searchQuery = ""
                                showSearchField = false
                            } else {
                                showSearchField = true
                            }
                        },
                        modifier = Modifier.testTag("manufacturer_search_button")
                    ) {
                        Icon(
                            imageVector = if (showSearchField) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Search in ${manufacturer.name}",
                            tint = Color.White
                        )
                    }
                }

                AnimatedVisibility(visible = showSearchField) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search ${manufacturer.name} brands or products...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = QuickSlate,
                            unfocusedTextColor = QuickSlate
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("manufacturer_search_input")
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("manufacturer_brands_lazy_column"),
            contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Clean 5-Column Wrapped "Shop by Brand" Grid (non-scrolling rows, 1-tap opens brand store)
            item(key = "shop_by_brand_header") {
                Text(
                    text = "Shop by Brand",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuickSlate,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (subBrands.isEmpty()) {
                item(key = "shop_by_brand_empty") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF9FAFB),
                        border = BorderStroke(1.dp, QuickOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching ${manufacturer.name} brand found",
                                fontWeight = FontWeight.SemiBold,
                                color = QuickSlate
                            )
                            TextButton(onClick = {
                                searchQuery = ""
                                onSearchClick()
                            }) {
                                Text("Search all Metl quick products", color = QuickGreen)
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = subBrandRows,
                    key = { rowIdx, rowItems -> "sub_brand_grid_row_${rowIdx}_${rowItems.first().name}" }
                ) { _, rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { entry ->
                            SubBrandGridTile(
                                entry = entry,
                                manufacturer = manufacturer,
                                onClick = { onSubBrandClick(entry) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(5 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Section 2: Clean QuickKart-style "View All" with Filter/Sort/Brand/Price pills & 2-column product grid
            item(key = "view_all_header_and_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    HorizontalDivider(thickness = 0.8.dp, color = outlineColor.copy(alpha = 0.35f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "View All",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = onSurface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onViewAllManufacturerProducts)
                            )
                            Text(
                                text = "${displayedProducts.size} products • Express $etaMinutes-min delivery",
                                fontSize = 11.5.sp,
                                color = mutedColor
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onViewAllManufacturerProducts)
                                .testTag("manufacturer_view_all_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF3F4F6),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "View all ${manufacturer.name} products",
                                        tint = QuickSlate,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Filter / Sort / Brand / Price Pill Strip matching QuickKart split-browser layout
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manufacturer_view_all_filter_strip")
                    ) {
                        item(key = "mfg_pill_filters") {
                            Box {
                                MfgFilterDropdownPill(
                                    label = if (activeFilterCount > 0) "Filters ($activeFilterCount)" else "Filters",
                                    active = activeFilterCount > 0,
                                    leadingIcon = Icons.Rounded.Tune,
                                    onClick = { showFiltersMenu = true },
                                    modifier = Modifier.testTag("mfg_filter_toggle")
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
                                                sortModeName = MfgSortMode.RELEVANCE.name
                                                priceBucketName = MfgPriceBucket.ANY.name
                                                selectedFilterBrand = null
                                                showFiltersMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "mfg_pill_sort") {
                            Box {
                                MfgFilterDropdownPill(
                                    label = if (sortMode == MfgSortMode.RELEVANCE) "Sort" else sortMode.label.substringAfter(": "),
                                    active = sortMode != MfgSortMode.RELEVANCE,
                                    onClick = { showSortMenu = true },
                                    modifier = Modifier.testTag("mfg_filter_sort")
                                )
                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false }
                                ) {
                                    MfgSortMode.entries.forEach { mode ->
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

                        if (availableFilterBrands.size > 1) {
                            item(key = "mfg_pill_brand") {
                                Box {
                                    MfgFilterDropdownPill(
                                        label = effectiveFilterBrand ?: "Brand",
                                        active = effectiveFilterBrand != null,
                                        onClick = { showBrandMenu = true },
                                        modifier = Modifier.testTag("mfg_filter_brand")
                                    )
                                    DropdownMenu(
                                        expanded = showBrandMenu,
                                        onDismissRequest = { showBrandMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "All Brands",
                                                    fontWeight = if (effectiveFilterBrand == null) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (effectiveFilterBrand == null) QuickGreen else onSurface
                                                )
                                            },
                                            onClick = {
                                                selectedFilterBrand = null
                                                showBrandMenu = false
                                            }
                                        )
                                        availableFilterBrands.forEach { brandLabel ->
                                            val isCur = brandLabel == effectiveFilterBrand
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
                                                    selectedFilterBrand = brandLabel
                                                    showBrandMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "mfg_pill_price") {
                            Box {
                                MfgFilterDropdownPill(
                                    label = if (priceBucket == MfgPriceBucket.ANY) "Price" else priceBucket.label,
                                    active = priceBucket != MfgPriceBucket.ANY,
                                    onClick = { showPriceMenu = true },
                                    modifier = Modifier.testTag("mfg_filter_price")
                                )
                                DropdownMenu(
                                    expanded = showPriceMenu,
                                    onDismissRequest = { showPriceMenu = false }
                                ) {
                                    MfgPriceBucket.entries.forEach { bucket ->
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
                }
            }

            if (displayedProducts.isEmpty()) {
                item(key = "mfg_view_all_empty") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching products",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = onSurface
                            )
                            if (hasAnyActiveFilter) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    onClick = {
                                        inStockOnly = false
                                        vegOnly = false
                                        sortModeName = MfgSortMode.RELEVANCE.name
                                        priceBucketName = MfgPriceBucket.ANY.name
                                        selectedFilterBrand = null
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = QuickGreen
                                ) {
                                    Text(
                                        text = "Reset Filters",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // 2-Column Blinkit/QuickKart-style Compact Product Cards
                items(
                    items = productRows,
                    key = { row -> "mfg_grid_row_${row.first().id}" }
                ) { rowProducts ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowProducts.forEach { product ->
                            val variant = product.defaultVariant
                            val qty = cartQtyByProductAndVariant["${product.id}_${variant.id}"] ?: 0
                            ManufacturerGridProductCard(
                                product = product,
                                manufacturer = manufacturer,
                                quantityInCart = qty,
                                isSaved = product.id in savedProductIds,
                                etaMinutes = etaMinutes,
                                onProductClick = { onProductClick(product) },
                                onAddClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddClick(product, variant.id)
                                },
                                onIncrementClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onIncrementClick(product, variant.id)
                                },
                                onDecrementClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDecrementClick(product, variant.id)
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
            }
        }
    }
}

@Composable
private fun SubBrandGridTile(
    entry: SubBrandEntry,
    manufacturer: Brand,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("sub_brand_tile_${entry.name}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SubBrandTileBg,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                SubBrandVisualCard(
                    subBrandName = entry.name,
                    manufacturer = manufacturer,
                    cardAspectRatio = 1f,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.name,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = QuickSlate,
            modifier = Modifier.padding(horizontal = 1.dp)
        )
    }
}

@Composable
private fun MfgFilterDropdownPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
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
private fun ManufacturerGridProductCard(
    product: Product,
    manufacturer: Brand,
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
            .testTag("manufacturer_grid_card_${product.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .padding(start = 6.dp, end = 6.dp, top = 6.dp)
            ) {
                ProductVisual(
                    imageKey = product.imageKey,
                    colorHex = product.colorHex,
                    iconSize = 38.dp,
                    imageUrl = product.imageUrl,
                    brandName = product.subBrand.ifBlank { manufacturer.name },
                    brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, manufacturer.logoUrl),
                    brandColorHex = manufacturer.colorHex,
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

                // Heart Save Icon top-right
                if (onSaveClick != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .minimumInteractiveComponentSize()
                            .padding(4.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                            .clickable(onClick = onSaveClick)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from saved" else "Save product",
                            tint = if (isSaved) Color(0xFFEF4444) else Color(0xFF4B5563),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Pack Size Label + Overlapping Green-Outlined ADD / Stepper Row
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
                    label = "mfg_grid_add_${product.id}"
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
                                .testTag("carousel_add_${product.id}")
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
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = onDecrementClick)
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
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = onIncrementClick)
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

            // Price + Product Name + ETA & Star Rating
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
