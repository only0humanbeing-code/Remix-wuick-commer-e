package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.example.model.CartItem
import com.example.model.Product
import com.example.ui.components.BrandCustomEmblemFallback
import com.example.ui.components.BrandVisualIcon
import com.example.ui.components.CrispInternetLogoImage
import com.example.ui.components.ProductVisual
import com.example.ui.components.ServiceThemeModeChip
import com.example.ui.components.SubBrandVisualCard
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.util.FormatUtils

private enum class ManufacturerDisplayMode {
    LIST,
    ICONS
}

private enum class DirectoryFilterMode {
    ALL,
    MULTI_BRAND,
    IN_CART
}

private data class SubBrandGroupSummary(
    val subBrandName: String,
    val parentBrand: Brand,
    val productCount: Int
)

private data class ManufacturerDirectorySummary(
    val brand: Brand,
    val totalProducts: Int,
    val subBrands: List<SubBrandGroupSummary>,
    val products: List<Product>
)

private val DirectoryAddCoral = Color(0xFFE05353)

@Composable
fun ShopByManufacturerScreen(
    brands: List<Brand>,
    products: List<Product>,
    onBackClick: () -> Unit,
    onManufacturerClick: (Brand) -> Unit,
    onViewCompanyAllProducts: (Brand) -> Unit,
    onSubBrandClick: (brandId: String, subBrandName: String) -> Unit,
    onProductClick: (Product) -> Unit,
    cartItems: List<CartItem> = emptyList(),
    onAddClick: (Product, String) -> Unit = { _, _ -> },
    onIncrementClick: (Product, String) -> Unit = { _, _ -> },
    onDecrementClick: (Product, String) -> Unit = { _, _ -> },
    onBuyNowCheckout: (Product, String) -> Unit = { _, _ -> },
    onCheckoutClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    serviceBrandSuffix: String? = null,
    serviceHeaderColor: Color? = null,
    serviceHeaderDarkColor: Color? = null,
    serviceAccentColor: Color? = null,
    isDarkThemeOverride: Boolean? = null,
    onToggleDarkTheme: ((Boolean) -> Unit)? = null
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var displayMode by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver(
            save = { it.name },
            restore = { runCatching { ManufacturerDisplayMode.valueOf(it) }.getOrDefault(ManufacturerDisplayMode.LIST) }
        )
    ) { mutableStateOf(ManufacturerDisplayMode.LIST) }
    var filterMode by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver(
            save = { it.name },
            restore = { runCatching { DirectoryFilterMode.valueOf(it) }.getOrDefault(DirectoryFilterMode.ALL) }
        )
    ) { mutableStateOf(DirectoryFilterMode.ALL) }

    val brandMap = remember(brands) { brands.associateBy { it.id } }

    val cartQtyMap = remember(cartItems) {
        cartItems.associate { "${it.productId}_${it.variantId}" to it.quantity }
    }

    val companyCartQtyMap = remember(cartItems, products) {
        val prodToBrand = products.associate { it.id to it.brandId }
        val counts = mutableMapOf<String, Int>()
        cartItems.forEach { item ->
            val bid = prodToBrand[item.productId]
            if (bid != null) {
                counts[bid] = (counts[bid] ?: 0) + item.quantity
            }
        }
        counts
    }

    val companiesInCartCount = companyCartQtyMap.count { it.value > 0 }
    val totalCartUnits = cartItems.sumOf { it.quantity }

    val directorySummaries = remember(brands, products) {
        val groupedProducts = products.groupBy { it.brandId }
        brands.map { brand ->
            val brandProducts = groupedProducts[brand.id].orEmpty()
                .sortedWith(
                    compareByDescending<Product> { it.anyVariantInStock }
                        .thenByDescending { it.isFeatured }
                        .thenBy { it.name }
                )
            val groupedBySub = brandProducts.groupBy { it.subBrand.ifBlank { brand.name } }
            val curatedNames: List<String>? = when (brand.id) {
                ItcBrandCatalog.PARENT_BRAND_ID -> ItcBrandCatalog.brands.map { it.name }
                HulBrandCatalog.PARENT_BRAND_ID -> HulBrandCatalog.brands.map { it.name }
                PepsiCoBrandCatalog.PARENT_BRAND_ID -> PepsiCoBrandCatalog.brands.map { it.name }
                BritanniaBrandCatalog.PARENT_BRAND_ID -> BritanniaBrandCatalog.brands.map { it.name }
                DaburBrandCatalog.PARENT_BRAND_ID -> DaburBrandCatalog.brands.map { it.name }
                else -> null
            }
            val subGroups = if (curatedNames != null) {
                val curatedSet = curatedNames.toSet()
                val curatedSummaries = curatedNames.map { subName ->
                    SubBrandGroupSummary(
                        subBrandName = subName,
                        parentBrand = brand,
                        productCount = groupedBySub[subName]?.size ?: 0
                    )
                }
                val extraSummaries = groupedBySub
                    .filterKeys { it !in curatedSet }
                    .map { (subName, list) ->
                        SubBrandGroupSummary(
                            subBrandName = subName,
                            parentBrand = brand,
                            productCount = list.size
                        )
                    }
                    .sortedBy { it.subBrandName }
                curatedSummaries + extraSummaries
            } else {
                groupedBySub
                    .map { (subName, list) ->
                        SubBrandGroupSummary(
                            subBrandName = subName,
                            parentBrand = brand,
                            productCount = list.size
                        )
                    }
                    .sortedBy { it.subBrandName }
            }
            ManufacturerDirectorySummary(
                brand = brand,
                totalProducts = brandProducts.size,
                subBrands = subGroups,
                products = brandProducts
            )
        }
    }

    val multiBrandCount = remember(directorySummaries) {
        directorySummaries.count { it.subBrands.size > 1 }
    }

    val allSubBrandSummaries = remember(directorySummaries) {
        directorySummaries.flatMap { it.subBrands }
    }

    val trimmedQuery = searchQuery.trim()

    val matchingIconCompanies = remember(directorySummaries, trimmedQuery) {
        if (trimmedQuery.isBlank()) {
            directorySummaries
        } else {
            directorySummaries.filter { summary ->
                summary.brand.name.contains(trimmedQuery, ignoreCase = true) ||
                    summary.brand.tagline.contains(trimmedQuery, ignoreCase = true) ||
                    summary.subBrands.any { it.subBrandName.contains(trimmedQuery, ignoreCase = true) }
            }
        }
    }

    val matchingCompanies = remember(directorySummaries, trimmedQuery, filterMode, companyCartQtyMap) {
        val byQuery = if (trimmedQuery.isBlank()) {
            directorySummaries
        } else {
            directorySummaries.filter { summary ->
                summary.brand.name.contains(trimmedQuery, ignoreCase = true) ||
                    summary.brand.tagline.contains(trimmedQuery, ignoreCase = true) ||
                    summary.subBrands.any { it.subBrandName.contains(trimmedQuery, ignoreCase = true) } ||
                    summary.products.any { it.name.contains(trimmedQuery, ignoreCase = true) }
            }
        }
        when (filterMode) {
            DirectoryFilterMode.ALL -> byQuery
            DirectoryFilterMode.MULTI_BRAND -> byQuery.filter { it.subBrands.size > 1 }
            DirectoryFilterMode.IN_CART -> byQuery.filter { (companyCartQtyMap[it.brand.id] ?: 0) > 0 }
        }
    }

    val matchingSubBrands = remember(allSubBrandSummaries, trimmedQuery) {
        if (trimmedQuery.isBlank()) {
            emptyList()
        } else {
            allSubBrandSummaries.filter {
                it.subBrandName.contains(trimmedQuery, ignoreCase = true) ||
                    it.parentBrand.name.contains(trimmedQuery, ignoreCase = true)
            }
        }
    }

    val matchingProducts = remember(products, brandMap, trimmedQuery) {
        if (trimmedQuery.isBlank()) {
            emptyList()
        } else {
            products.filter { prod ->
                prod.name.contains(trimmedQuery, ignoreCase = true) ||
                    prod.subBrand.contains(trimmedQuery, ignoreCase = true) ||
                    (brandMap[prod.brandId]?.name?.contains(trimmedQuery, ignoreCase = true) == true)
            }.take(30)
        }
    }

    val isDarkTheme = isDarkThemeOverride ?: (MaterialTheme.colorScheme.background.luminance() < 0.5f)
    val isServiceShell = !serviceBrandSuffix.isNullOrBlank()
    val headerBgColor = if (isServiceShell) {
        if (isDarkTheme) (serviceHeaderDarkColor ?: Color(0xFF172554))
        else (serviceHeaderColor ?: Color(0xFFDBEAFE))
    } else {
        QuickGreen
    }
    val headerTitleColor = if (isServiceShell) {
        if (isDarkTheme) Color.White else Color(0xFF0F172A)
    } else {
        Color.White
    }
    val headerAccent = if (isServiceShell) {
        if (isDarkTheme) Color(0xFF93C5FD) else (serviceAccentColor ?: Color(0xFF1D4ED8))
    } else {
        Color.White
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) MaterialTheme.colorScheme.background else Color(0xFFF8FAFC))
    ) {
        // Sticky Header (Amazon-style branded sub-store header for B2B, or standard Green header)
        Surface(
            color = headerBgColor,
            contentColor = headerTitleColor,
            shadowElevation = if (isServiceShell) 1.dp else 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                if (isServiceShell) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(horizontal = 6.dp)
                    ) {
                        if (onToggleDarkTheme != null) {
                            ServiceThemeModeChip(
                                isDarkTheme = isDarkTheme,
                                accentColor = headerAccent,
                                onToggleDarkTheme = onToggleDarkTheme,
                                testTag = "b2b_theme_mode_toggle",
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 4.dp)
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = if (onToggleDarkTheme != null) 80.dp else 48.dp)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = headerTitleColor,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) { append("metl ") }
                                    withStyle(
                                        SpanStyle(
                                            color = headerAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) { append(serviceBrandSuffix.orEmpty()) }
                                },
                                fontSize = 21.sp,
                                letterSpacing = (-0.4).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Shop by Manufacturer • ${brands.size} Companies • ${products.size} SKUs",
                                fontSize = 10.5.sp,
                                color = headerTitleColor.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .testTag("shop_by_manufacturer_close")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close ${serviceBrandSuffix.orEmpty()}",
                                tint = headerTitleColor
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("shop_by_manufacturer_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Shop by Manufacturer",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${brands.size} Parent Companies • ${allSubBrandSummaries.size} Owned Brands • ${products.size} SKUs",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // White search bar + 2-option List / Icons toggle matching Shop By Category
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = QuickMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = if (displayMode == ManufacturerDisplayMode.ICONS) {
                                            "Search companies..."
                                        } else {
                                            "Search company, brand, product..."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = QuickMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = QuickSlate
                                    ),
                                    cursorBrush = SolidColor(QuickGreen),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("manufacturer_directory_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("manufacturer_search_clear")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = QuickMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    ManufacturerViewModeToggle(
                        selectedMode = displayMode,
                        onSelectMode = { displayMode = it }
                    )
                }
            }
        }

        AnimatedContent(
            targetState = displayMode,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "manufacturer_display_mode_transition",
            modifier = Modifier.weight(1f)
        ) { mode ->
            when (mode) {
                ManufacturerDisplayMode.ICONS -> {
                    ManufacturerIconsOnlyGrid(
                        companies = matchingIconCompanies,
                        searchQuery = trimmedQuery,
                        onCompanyClick = { summary -> onManufacturerClick(summary.brand) },
                        onClearSearch = { searchQuery = "" }
                    )
                }

                ManufacturerDisplayMode.LIST -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Fast Multi-Company Filter Chips + Express Multi-Company Checkout Strip
                        Surface(
                            color = Color.White,
                            border = BorderStroke(0.8.dp, QuickOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        FilterChip(
                                            selected = filterMode == DirectoryFilterMode.ALL,
                                            onClick = { filterMode = DirectoryFilterMode.ALL },
                                            label = {
                                                Text(
                                                    text = "All Companies (${brands.size})",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = QuickGreenContainer,
                                                selectedLabelColor = QuickGreen
                                            ),
                                            modifier = Modifier.testTag("dir_filter_all")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = filterMode == DirectoryFilterMode.MULTI_BRAND,
                                            onClick = { filterMode = DirectoryFilterMode.MULTI_BRAND },
                                            label = {
                                                Text(
                                                    text = "Multi-Brand Conglomerates ($multiBrandCount)",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = QuickGreenContainer,
                                                selectedLabelColor = QuickGreen
                                            ),
                                            modifier = Modifier.testTag("dir_filter_multibrand")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = filterMode == DirectoryFilterMode.IN_CART,
                                            onClick = { filterMode = DirectoryFilterMode.IN_CART },
                                            label = {
                                                Text(
                                                    text = "In Your Cart ($companiesInCartCount)",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = QuickGreenContainer,
                                                selectedLabelColor = QuickGreen
                                            ),
                                            modifier = Modifier.testTag("dir_filter_in_cart")
                                        )
                                    }
                                }

                                if (totalCartUnits > 0) {
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        color = QuickGreenContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, QuickGreen),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Multi-Company Cart Ready",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = QuickSlate
                                                )
                                                Text(
                                                    text = "$totalCartUnits item(s) across $companiesInCartCount parent company(s)",
                                                    fontSize = 11.sp,
                                                    color = QuickSlateSecondary
                                                )
                                            }
                                            Button(
                                                onClick = onCheckoutClick,
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .height(34.dp)
                                                    .testTag("directory_fast_checkout_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bolt,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = "Fast Checkout",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("shop_by_manufacturer_list"),
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
            if (trimmedQuery.isNotBlank()) {
                // Search Results: Matching Owned Consumer Brands Strip
                if (matchingSubBrands.isNotEmpty()) {
                    item(key = "search_subbrands_header") {
                        Text(
                            text = "Matching Owned Brands (${matchingSubBrands.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuickSlate
                        )
                    }
                    item(key = "search_subbrands_row") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                matchingSubBrands,
                                key = { "${it.parentBrand.id}_${it.subBrandName}" }
                            ) { sub ->
                                Surface(
                                    onClick = { onSubBrandClick(sub.parentBrand.id, sub.subBrandName) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, QuickOutline),
                                    modifier = Modifier
                                        .width(124.dp)
                                        .testTag("directory_subbrand_${sub.subBrandName}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val isCuratedParent = sub.parentBrand.id == ItcBrandCatalog.PARENT_BRAND_ID ||
                                            sub.parentBrand.id == HulBrandCatalog.PARENT_BRAND_ID ||
                                            sub.parentBrand.id == PepsiCoBrandCatalog.PARENT_BRAND_ID ||
                                            sub.parentBrand.id == BritanniaBrandCatalog.PARENT_BRAND_ID ||
                                            sub.parentBrand.id == DaburBrandCatalog.PARENT_BRAND_ID
                                        SubBrandVisualCard(
                                            subBrandName = sub.subBrandName,
                                            manufacturer = sub.parentBrand,
                                            cardAspectRatio = if (isCuratedParent) 1.48f else 1f,
                                            modifier = if (isCuratedParent) {
                                                Modifier.fillMaxWidth()
                                            } else {
                                                Modifier.size(64.dp)
                                            }
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = sub.subBrandName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuickSlate,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "by ${sub.parentBrand.name}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = QuickGreen,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Search Results: Matching Parent Companies
                if (matchingCompanies.isNotEmpty()) {
                    item(key = "search_companies_header") {
                        Text(
                            text = "Parent Companies (${matchingCompanies.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuickSlate
                        )
                    }
                }
            }

            if (matchingCompanies.isEmpty() && matchingSubBrands.isEmpty() && matchingProducts.isEmpty()) {
                item(key = "empty_search") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, QuickOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (filterMode == DirectoryFilterMode.IN_CART && trimmedQuery.isBlank()) {
                                    "No companies in your cart yet — add products from any company card below"
                                } else {
                                    "No companies, owned brands, or products matched \"$trimmedQuery\""
                                },
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuickSlate,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(onClick = {
                                searchQuery = ""
                                filterMode = DirectoryFilterMode.ALL
                            }) {
                                Text("Show All Parent Companies", color = QuickGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(matchingCompanies, key = { "company_${it.brand.id}" }) { summary ->
                    ManufacturerDirectoryCard(
                        summary = summary,
                        companyCartQty = companyCartQtyMap[summary.brand.id] ?: 0,
                        cartQtyMap = cartQtyMap,
                        onManufacturerClick = { onManufacturerClick(summary.brand) },
                        onViewCompanyAllProducts = { onViewCompanyAllProducts(summary.brand) },
                        onSubBrandClick = { subName ->
                            onSubBrandClick(summary.brand.id, subName)
                        },
                        onProductClick = onProductClick,
                        onAddClick = onAddClick,
                        onIncrementClick = onIncrementClick,
                        onDecrementClick = onDecrementClick,
                        onBuyNowCheckout = onBuyNowCheckout
                    )
                }
            }

            // Search Results: Matching Products directly with inline Add & Buy
            if (trimmedQuery.isNotBlank() && matchingProducts.isNotEmpty()) {
                item(key = "search_products_header") {
                    Text(
                        text = "Matching Products (${matchingProducts.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate
                    )
                }
                items(matchingProducts, key = { "prod_${it.id}" }) { prod ->
                    val parentBrand = brandMap[prod.brandId]
                    val variant = prod.defaultVariant
                    val qty = cartQtyMap["${prod.id}_${variant.id}"] ?: 0
                    val subLogoUrl = resolveSubBrandLogoUrl(prod.subBrand, parentBrand?.logoUrl.orEmpty())
                    Surface(
                        onClick = { onProductClick(prod) },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, if (qty > 0) QuickGreen else QuickOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directory_product_${prod.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductVisual(
                                imageKey = prod.imageKey,
                                colorHex = prod.colorHex,
                                iconSize = 26.dp,
                                imageUrl = prod.imageUrl,
                                brandName = prod.subBrand.ifBlank { parentBrand?.name.orEmpty() },
                                brandLogoUrl = subLogoUrl,
                                brandColorHex = parentBrand?.colorHex ?: 0xFF0C831FL,
                                modifier = Modifier.size(62.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${prod.subBrand.ifBlank { parentBrand?.name.orEmpty() }} • by ${parentBrand?.name.orEmpty()}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = prod.name,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickSlate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${variant.label} • ",
                                        fontSize = 11.5.sp,
                                        color = QuickMuted
                                    )
                                    Text(
                                        text = FormatUtils.inr(variant.sellingPrice),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuickSlate
                                    )
                                    if (variant.mrp > variant.sellingPrice) {
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = FormatUtils.inr(variant.mrp),
                                            fontSize = 10.5.sp,
                                            color = QuickMuted,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            if (variant.isInStock) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { onBuyNowCheckout(prod, variant.id) },
                                        shape = RoundedCornerShape(7.dp),
                                        color = Color(0xFFF0FDF4),
                                        border = BorderStroke(1.dp, QuickGreen),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 7.dp)
                                        ) {
                                            Text(
                                                text = "Buy",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = QuickGreen
                                            )
                                        }
                                    }
                                    if (qty == 0) {
                                        Button(
                                            onClick = { onAddClick(prod, variant.id) },
                                            shape = RoundedCornerShape(7.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DirectoryAddCoral),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text(
                                                text = "+ Add",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    } else {
                                        Surface(
                                            color = DirectoryAddCoral,
                                            shape = RoundedCornerShape(7.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { onDecrementClick(prod, variant.id) },
                                                    modifier = Modifier.size(26.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Remove,
                                                        contentDescription = "Decrease",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "$qty",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                IconButton(
                                                    onClick = { onIncrementClick(prod, variant.id) },
                                                    modifier = Modifier.size(26.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Increase",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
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
                }
            }
        }
    }
}

@Composable
private fun ManufacturerViewModeToggle(
    selectedMode: ManufacturerDisplayMode,
    onSelectMode: (ManufacturerDisplayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = QuickGreenDark.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ManufacturerModePill(
                label = stringResource(R.string.category_view_list_label),
                contentDesc = stringResource(R.string.manufacturer_view_list_desc),
                icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                isSelected = selectedMode == ManufacturerDisplayMode.LIST,
                onClick = { onSelectMode(ManufacturerDisplayMode.LIST) },
                testTag = "shop_manufacturer_mode_list"
            )
            ManufacturerModePill(
                label = stringResource(R.string.category_view_icons_label),
                contentDesc = stringResource(R.string.manufacturer_view_icons_desc),
                icon = Icons.Rounded.GridView,
                isSelected = selectedMode == ManufacturerDisplayMode.ICONS,
                onClick = { onSelectMode(ManufacturerDisplayMode.ICONS) },
                testTag = "shop_manufacturer_mode_icons"
            )
        }
    }
}

@Composable
private fun ManufacturerModePill(
    label: String,
    contentDesc: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Transparent,
        animationSpec = tween(160),
        label = "mfg_mode_bg_$label"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) QuickGreenDark else Color.White.copy(alpha = 0.90f),
        animationSpec = tween(160),
        label = "mfg_mode_fg_$label"
    )

    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(42.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 9.dp)
            .semantics {
                selected = isSelected
                contentDescription = contentDesc
            }
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ManufacturerIconsOnlyGrid(
    companies: List<ManufacturerDirectorySummary>,
    searchQuery: String,
    onCompanyClick: (ManufacturerDirectorySummary) -> Unit,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val tileSurfaceColor = if (isDarkSurface) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        Color(0xFFFFF5EB)
    }
    val screenBg = if (isDarkSurface) MaterialTheme.colorScheme.background else Color.White

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .testTag("shop_by_manufacturer_icons_grid_root")
    ) {
        val columnCount = when {
            maxWidth >= 840.dp -> 7
            maxWidth >= 600.dp -> 5
            else -> 4
        }

        if (companies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No companies matched \"$searchQuery\"",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(onClick = onClearSearch) {
                        Text("Show All Companies", color = QuickGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shop_by_manufacturer_icons_grid")
            ) {
                items(
                    items = companies,
                    key = { "mfg_icon_${it.brand.id}" }
                ) { summary ->
                    ManufacturerIconGridTile(
                        brand = summary.brand,
                        tileBackgroundColor = tileSurfaceColor,
                        onClick = { onCompanyClick(summary) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ManufacturerIconGridTile(
    brand: Brand,
    tileBackgroundColor: Color,
    onClick: () -> Unit
) {
    val localLogoRes = remember(brand.id, brand.name) {
        ManufacturerLogoRegistry.resolveLogoRes(brand.id, brand.name)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 2.dp)
            .testTag("manufacturer_icon_tile_${brand.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = tileBackgroundColor,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.06f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (localLogoRes != null) {
                    Image(
                        painter = painterResource(id = localLogoRes),
                        contentDescription = "${brand.name} logo",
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
                        BrandCustomEmblemFallback(brand = brand, compact = true)
                    }
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        Text(
            text = brand.name,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ManufacturerDirectoryCard(
    summary: ManufacturerDirectorySummary,
    companyCartQty: Int,
    cartQtyMap: Map<String, Int>,
    onManufacturerClick: () -> Unit,
    onViewCompanyAllProducts: () -> Unit,
    onSubBrandClick: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddClick: (Product, String) -> Unit,
    onIncrementClick: (Product, String) -> Unit,
    onDecrementClick: (Product, String) -> Unit,
    onBuyNowCheckout: (Product, String) -> Unit
) {
    val brand = summary.brand
    var selectedSubBrand by remember(brand.id) { mutableStateOf<String?>(null) }

    val inlineProducts = remember(summary.products, selectedSubBrand, brand.name) {
        val base = if (selectedSubBrand == null) {
            summary.products
        } else {
            summary.products.filter { it.subBrand.ifBlank { brand.name } == selectedSubBrand }
        }
        base.take(10)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (companyCartQty > 0) QuickGreen else QuickOutline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("directory_company_${brand.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Parent Company Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onManufacturerClick)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandVisualIcon(
                    brand = brand,
                    size = 56.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "PARENT COMPANY",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = QuickMuted
                        )
                        if (companyCartQty > 0) {
                            Surface(
                                color = QuickGreen,
                                shape = RoundedCornerShape(5.dp)
                            ) {
                                Text(
                                    text = "✓ $companyCartQty IN CART",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = brand.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuickSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = QuickGreenContainer,
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = brand.badgeText,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuickGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = brand.tagline,
                        fontSize = 11.5.sp,
                        color = QuickSlateSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${summary.subBrands.size} Owned Brand(s) • ${summary.totalProducts} SKUs",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickGreen
                    )
                }
            }

            // Owned Consumer Brands Filter Chips (tap to filter inline quick-add products)
            if (summary.subBrands.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (summary.subBrands.size > 1) {
                        item(key = "${brand.id}_all_chip") {
                            Surface(
                                onClick = { selectedSubBrand = null },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedSubBrand == null) QuickGreen else Color(0xFFF3F4F6),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selectedSubBrand == null) QuickGreen else QuickOutline
                                )
                            ) {
                                Text(
                                    text = "All ${summary.subBrands.size} Brands",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedSubBrand == null) Color.White else QuickSlate,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    items(summary.subBrands, key = { "${brand.id}_${it.subBrandName}" }) { sub ->
                        val active = selectedSubBrand == sub.subBrandName
                        Surface(
                            onClick = {
                                selectedSubBrand = if (active) null else sub.subBrandName
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) QuickGreen else Color(0xFFFDF5EE),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (active) QuickGreen else Color(0xFFF3E4D3)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${sub.subBrandName} (${sub.productCount})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.White else QuickSlate,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Inline Express Product Strip: add multiple products across multiple companies without leaving the screen!
            if (inlineProducts.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(inlineProducts, key = { "inline_${brand.id}_${it.id}" }) { prod ->
                        val variant = prod.defaultVariant
                        val qty = cartQtyMap["${prod.id}_${variant.id}"] ?: 0
                        val subLogoUrl = resolveSubBrandLogoUrl(prod.subBrand, brand.logoUrl)

                        Surface(
                            onClick = { onProductClick(prod) },
                            shape = RoundedCornerShape(11.dp),
                            color = Color(0xFFFAFAFA),
                            border = BorderStroke(1.dp, if (qty > 0) QuickGreen else QuickOutline),
                            modifier = Modifier.width(152.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(82.dp)
                                ) {
                                    ProductVisual(
                                        imageKey = prod.imageKey,
                                        colorHex = prod.colorHex,
                                        iconSize = 28.dp,
                                        imageUrl = prod.imageUrl,
                                        brandName = prod.subBrand.ifBlank { brand.name },
                                        brandLogoUrl = subLogoUrl,
                                        brandColorHex = brand.colorHex,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Text(
                                    text = prod.subBrand.ifBlank { brand.name },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = prod.name,
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = QuickSlate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.heightIn(min = 28.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = FormatUtils.inr(variant.sellingPrice),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuickSlate
                                    )
                                    Text(
                                        text = variant.label,
                                        fontSize = 10.sp,
                                        color = QuickMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (variant.isInStock) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = { onBuyNowCheckout(prod, variant.id) },
                                            shape = RoundedCornerShape(7.dp),
                                            color = Color(0xFFF0FDF4),
                                            border = BorderStroke(1.dp, QuickGreen),
                                            modifier = Modifier
                                                .height(30.dp)
                                                .testTag("dir_quick_buy_${prod.id}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 7.dp)
                                            ) {
                                                Text(
                                                    text = "Buy",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = QuickGreen
                                                )
                                            }
                                        }

                                        if (qty == 0) {
                                            Button(
                                                onClick = { onAddClick(prod, variant.id) },
                                                shape = RoundedCornerShape(7.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = DirectoryAddCoral),
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(30.dp)
                                                    .testTag("dir_quick_add_${prod.id}")
                                            ) {
                                                Text(
                                                    text = "+ Add",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        } else {
                                            Surface(
                                                color = DirectoryAddCoral,
                                                shape = RoundedCornerShape(7.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(30.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(
                                                        onClick = { onDecrementClick(prod, variant.id) },
                                                        modifier = Modifier.size(26.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Remove,
                                                            contentDescription = "Decrease",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "$qty",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                    IconButton(
                                                        onClick = { onIncrementClick(prod, variant.id) },
                                                        modifier = Modifier.size(26.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Add,
                                                            contentDescription = "Increase",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(13.dp)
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
                Spacer(Modifier.height(10.dp))
            }

            HorizontalDivider(color = QuickOutline)

            // Action Buttons: All Company Products + Open Parent Company Hub
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val activeSub = selectedSubBrand
                        if (activeSub != null) {
                            onSubBrandClick(activeSub)
                        } else {
                            onViewCompanyAllProducts()
                        }
                    },
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, QuickGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("directory_all_products_${brand.id}")
                ) {
                    Text(
                        text = selectedSubBrand?.let { "$it Page" } ?: "All SKUs (${summary.totalProducts})",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onManufacturerClick,
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("directory_view_brands_${brand.id}")
                ) {
                    Text(
                        text = "Company Hub (${summary.subBrands.size})",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
