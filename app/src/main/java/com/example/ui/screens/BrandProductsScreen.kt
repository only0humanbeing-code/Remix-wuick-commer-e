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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Category
import com.example.model.Product
import com.example.model.ProductFilterState
import com.example.ui.components.DeliveryEtaBadge
import com.example.ui.components.GroceryCategoryIconMedallion
import com.example.ui.components.ProductCompactThreeColCard
import com.example.ui.components.ProductSingleRowCard
import com.example.ui.components.ProductViewMode
import com.example.ui.components.ProductViewModeToggleButton
import com.example.ui.components.ProductVisual
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.util.FormatUtils
import kotlin.math.roundToInt

private val BrandAddCoral = Color(0xFFE05353)

private enum class BrandProductsSortMode(val label: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    TOP_RATED("Top Rated")
}

@Composable
fun BrandProductsScreen(
    title: String,
    categories: List<Category>,
    allSubBrandProducts: List<Product>,
    products: List<Product>,
    filterState: ProductFilterState,
    cartItems: List<CartItem>,
    notifyProductIds: Set<String>,
    etaMinutes: Int,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChipClick: (String?) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddClick: (Product, String) -> Unit,
    onIncrementClick: (Product, String) -> Unit,
    onDecrementClick: (Product, String) -> Unit,
    onNotifyClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
    brands: List<Brand> = emptyList(),
    customChipLabels: List<String>? = null,
    selectedCustomChip: String? = null,
    onCustomChipClick: ((String?) -> Unit)? = null,
    leafChipLabels: List<String>? = null,
    selectedLeafChip: String? = null,
    onLeafChipClick: ((String) -> Unit)? = null,
    onBuyNowCheckout: ((Product, String) -> Unit)? = null
) {
    var showSearchField by remember { mutableStateOf(false) }

    val brandNameById = remember(brands) { brands.associate { it.id to it.name } }
    val availableFilterBrands = remember(allSubBrandProducts, brandNameById) {
        allSubBrandProducts
            .map { p -> p.subBrand.ifBlank { brandNameById[p.brandId].orEmpty() } }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }
    var selectedFilterBrand by rememberSaveable(title) { mutableStateOf<String?>(null) }
    var showBrandMenu by remember { mutableStateOf(false) }
    var sortModeName by rememberSaveable(title) { mutableStateOf(BrandProductsSortMode.RELEVANCE.name) }
    var showSortMenu by remember { mutableStateOf(false) }
    val sortMode = remember(sortModeName) {
        BrandProductsSortMode.entries.firstOrNull { it.name == sortModeName }
            ?: BrandProductsSortMode.RELEVANCE
    }
    val effectiveFilterBrand = remember(selectedFilterBrand, availableFilterBrands) {
        if (selectedFilterBrand != null && selectedFilterBrand in availableFilterBrands) selectedFilterBrand else null
    }
    val displayedProducts = remember(products, effectiveFilterBrand, brandNameById, sortMode) {
        val brandFiltered = if (effectiveFilterBrand == null) {
            products
        } else {
            products.filter { p ->
                val bName = p.subBrand.ifBlank { brandNameById[p.brandId].orEmpty() }
                bName.equals(effectiveFilterBrand, ignoreCase = true)
            }
        }
        when (sortMode) {
            BrandProductsSortMode.RELEVANCE -> brandFiltered
            BrandProductsSortMode.PRICE_LOW -> brandFiltered.sortedWith(
                compareByDescending<Product> { it.defaultVariant.isInStock }
                    .thenBy { it.defaultVariant.sellingPrice }
            )
            BrandProductsSortMode.PRICE_HIGH -> brandFiltered.sortedWith(
                compareByDescending<Product> { it.defaultVariant.isInStock }
                    .thenByDescending { it.defaultVariant.sellingPrice }
            )
            BrandProductsSortMode.TOP_RATED -> brandFiltered.sortedWith(
                compareByDescending<Product> { it.defaultVariant.isInStock }
                    .thenByDescending { it.rating }
                    .thenByDescending { it.reviewCount }
            )
        }
    }

    val availableCategories = remember(allSubBrandProducts, categories) {
        val catIds = allSubBrandProducts.map { it.categoryId }.toSet()
        categories.filter { it.id in catIds }
    }
    val cartQtyMap = cartItems.associate { "${it.productId}_${it.variantId}" to it.quantity }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Green Header matching reference screenshots 4 & 6
        Surface(
            color = QuickGreen,
            contentColor = Color.White,
            tonalElevation = 4.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("brand_products_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showSearchField = !showSearchField }) {
                        Icon(
                            imageVector = if (showSearchField) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Search in $title",
                            tint = Color.White
                        )
                    }
                }

                AnimatedVisibility(visible = showSearchField) {
                    OutlinedTextField(
                        value = filterState.query,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search inside $title...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = Color(0xFF111827),
                            unfocusedTextColor = Color(0xFF111827)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 3rd-level leaf sub-filter strip (white rounded cards on light gray bar, red highlight when active)
        if (!leafChipLabels.isNullOrEmpty() && onLeafChipClick != null) {
            Surface(
                color = Color(0xFFEAECEE),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(leafChipLabels, key = { it }) { chipLabel ->
                        val selected = selectedLeafChip == chipLabel
                        Surface(
                            onClick = { onLeafChipClick(chipLabel) },
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 0.8.dp,
                                color = if (selected) QuickRed else Color(0xFFD1D5DB)
                            ),
                            shadowElevation = if (selected) 2.dp else 0.5.dp,
                            modifier = Modifier
                                .widthIn(min = 104.dp, max = 164.dp)
                                .heightIn(min = 48.dp)
                                .testTag("leaf_chip_$chipLabel")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = chipLabel,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) QuickRed else Color(0xFF1F2937)
                                )
                            }
                        }
                    }
                }
            }
        } else if (customChipLabels != null && onCustomChipClick != null) {
            // Subcategories strip when opened from Department "All" view
            if (customChipLabels.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCustomChip == null,
                                onClick = { onCustomChipClick(null) },
                                leadingIcon = {
                                    GroceryCategoryIconMedallion(
                                        iconKeyOrLabel = "all",
                                        size = 22.dp,
                                        selected = selectedCustomChip == null
                                    )
                                },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuickGreenContainer,
                                    selectedLabelColor = QuickGreen
                                ),
                                modifier = Modifier.testTag("subcat_chip_all")
                            )
                        }
                        items(customChipLabels, key = { it }) { chipLabel ->
                            val selected = selectedCustomChip == chipLabel
                            FilterChip(
                                selected = selected,
                                onClick = { onCustomChipClick(if (selected) null else chipLabel) },
                                leadingIcon = {
                                    GroceryCategoryIconMedallion(
                                        iconKeyOrLabel = chipLabel,
                                        size = 22.dp,
                                        selected = selected
                                    )
                                },
                                label = { Text(chipLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuickGreenContainer,
                                    selectedLabelColor = QuickGreen
                                ),
                                modifier = Modifier.testTag("subcat_chip_$chipLabel")
                            )
                        }
                    }
                }
            }
        } else if (availableCategories.isNotEmpty() || filterState.categoryId != null) {
            val isDarkStrip = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val stripBg = if (isDarkStrip) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFEAECEE)
            val cardBg = if (isDarkStrip) MaterialTheme.colorScheme.surface else Color.White
            val unselectedBorder = if (isDarkStrip) MaterialTheme.colorScheme.outline else Color(0xFFD1D5DB)
            val unselectedText = if (isDarkStrip) MaterialTheme.colorScheme.onSurface else Color(0xFF1F2937)
            Surface(
                color = stripBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "brand_cat_all") {
                        val allSelected = filterState.categoryId == null
                        Surface(
                            onClick = { onCategoryChipClick(null) },
                            shape = RoundedCornerShape(8.dp),
                            color = cardBg,
                            border = BorderStroke(
                                width = if (allSelected) 1.5.dp else 0.8.dp,
                                color = if (allSelected) QuickRed else unselectedBorder
                            ),
                            shadowElevation = if (allSelected) 2.dp else 0.5.dp,
                            modifier = Modifier
                                .widthIn(min = 84.dp)
                                .heightIn(min = 48.dp)
                                .testTag("brand_category_chip_all")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                GroceryCategoryIconMedallion(
                                    iconKeyOrLabel = "all",
                                    size = 30.dp,
                                    selected = allSelected
                                )
                                Text(
                                    text = "All",
                                    textAlign = TextAlign.Start,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (allSelected) QuickRed else unselectedText
                                )
                            }
                        }
                    }

                    items(availableCategories, key = { it.id }) { cat ->
                        val selected = filterState.categoryId == cat.id
                        Surface(
                            onClick = { onCategoryChipClick(if (selected) null else cat.id) },
                            shape = RoundedCornerShape(8.dp),
                            color = cardBg,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 0.8.dp,
                                color = if (selected) QuickRed else unselectedBorder
                            ),
                            shadowElevation = if (selected) 2.dp else 0.5.dp,
                            modifier = Modifier
                                .widthIn(min = 118.dp, max = 186.dp)
                                .heightIn(min = 48.dp)
                                .testTag("brand_category_chip_${cat.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                GroceryCategoryIconMedallion(
                                    iconKeyOrLabel = cat.iconKey.ifBlank { cat.name },
                                    fallbackColorHex = cat.colorHex,
                                    size = 30.dp,
                                    selected = selected
                                )
                                Text(
                                    text = cat.name,
                                    textAlign = TextAlign.Start,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) QuickRed else unselectedText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Count + View Toggle + Filter bar
        var viewModeName by rememberSaveable { mutableStateOf(ProductViewMode.DOUBLE.name) }
        val activeViewMode = remember(viewModeName) {
            ProductViewMode.entries.firstOrNull { it.name == viewModeName } ?: ProductViewMode.DOUBLE
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${displayedProducts.size} Items",
                    style = MaterialTheme.typography.titleSmall,
                    color = QuickMuted,
                    maxLines = 1
                )

                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (availableFilterBrands.size > 1) {
                        item(key = "bp_ctrl_brand") {
                        Box {
                            val isBrandActive = effectiveFilterBrand != null
                            Surface(
                                onClick = { showBrandMenu = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isBrandActive) QuickGreenContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isBrandActive) QuickGreen else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .widthIn(max = 120.dp)
                                    .testTag("brand_products_brand_filter")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = effectiveFilterBrand ?: "Brand",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isBrandActive) QuickGreen else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isBrandActive) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Filter by Brand",
                                        tint = if (isBrandActive) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showBrandMenu,
                                onDismissRequest = { showBrandMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "All Brands",
                                            fontWeight = if (effectiveFilterBrand == null) FontWeight.Bold else FontWeight.Normal,
                                            color = if (effectiveFilterBrand == null) QuickGreen else MaterialTheme.colorScheme.onSurface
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
                                                color = if (isCur) QuickGreen else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        trailingIcon = if (isCur) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = QuickGreen,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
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

                    item(key = "bp_ctrl_sort") {
                        Box {
                            val isSortActive = sortMode != BrandProductsSortMode.RELEVANCE
                            Surface(
                                onClick = { showSortMenu = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSortActive) QuickGreenContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSortActive) QuickGreen else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("brand_products_sort_filter")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (isSortActive) sortMode.label.substringAfter(": ") else "Sort",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSortActive) QuickGreen else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isSortActive) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Sort products",
                                        tint = if (isSortActive) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                BrandProductsSortMode.entries.forEach { mode ->
                                    val isCur = mode == sortMode
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = mode.label,
                                                fontWeight = if (isCur) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCur) QuickGreen else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        trailingIcon = if (isCur) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = QuickGreen,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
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

                    item(key = "bp_ctrl_view") {
                        ProductViewModeToggleButton(
                            currentMode = activeViewMode,
                            onModeChange = { next -> viewModeName = next.name },
                            boxHeight = 34.dp,
                            tag = "brand_products_view_mode_toggle"
                        )
                    }

                    item(key = "bp_ctrl_filter") {
                        Surface(
                            onClick = onOpenFilterSheet,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("brand_products_filter")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (filterState.activeFilterCount > 0) {
                                            Badge(containerColor = QuickGreen, contentColor = Color.White) {
                                                Text("${filterState.activeFilterCount}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Filter",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("Filter", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        // Blinkit-style 2-column (double) product grid scroll
        val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val gridBackdrop = if (isDarkSurface) {
            MaterialTheme.colorScheme.background
        } else {
            Color(0xFFF6FAF3)
        }

        if (displayedProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gridBackdrop)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching products found",
                    style = MaterialTheme.typography.titleMedium,
                    color = QuickMuted
                )
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gridBackdrop)
            ) {
                val columnCount = when (activeViewMode) {
                    ProductViewMode.SINGLE -> 1
                    ProductViewMode.DOUBLE -> when {
                        maxWidth >= 840.dp -> 4
                        maxWidth >= 600.dp -> 3
                        else -> 2
                    }
                    ProductViewMode.TRIPLE -> when {
                        maxWidth >= 840.dp -> 5
                        maxWidth >= 600.dp -> 4
                        else -> 3
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("brand_products_double_grid"),
                    contentPadding = PaddingValues(
                        start = 10.dp,
                        end = 10.dp,
                        top = 12.dp,
                        bottom = 28.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(if (activeViewMode == ProductViewMode.TRIPLE) 8.dp else 10.dp),
                    verticalArrangement = Arrangement.spacedBy(if (activeViewMode == ProductViewMode.SINGLE) 10.dp else 14.dp)
                ) {
                    items(displayedProducts, key = { it.id }) { product ->
                        val productBrand = brands.firstOrNull { it.id == product.brandId }
                        when (activeViewMode) {
                            ProductViewMode.SINGLE -> ProductSingleRowCard(
                                product = product,
                                brand = productBrand,
                                qtyForVariant = { vid -> cartQtyMap["${product.id}_$vid"] ?: 0 },
                                onProductClick = { onProductClick(product) },
                                onAddClick = { vid -> onAddClick(product, vid) },
                                onIncrementClick = { vid -> onIncrementClick(product, vid) },
                                onDecrementClick = { vid -> onDecrementClick(product, vid) },
                                isNotified = product.id in notifyProductIds,
                                onNotifyClick = { onNotifyClick(product) },
                                etaMinutes = etaMinutes
                            )
                            ProductViewMode.DOUBLE -> BrandProductGridCard(
                                product = product,
                                brand = productBrand,
                                etaMinutes = etaMinutes,
                                qtyForVariant = { vid -> cartQtyMap["${product.id}_$vid"] ?: 0 },
                                isNotified = product.id in notifyProductIds,
                                isDarkSurface = isDarkSurface,
                                onProductClick = { onProductClick(product) },
                                onAddClick = { vid -> onAddClick(product, vid) },
                                onIncrementClick = { vid -> onIncrementClick(product, vid) },
                                onDecrementClick = { vid -> onDecrementClick(product, vid) },
                                onNotifyClick = { onNotifyClick(product) },
                                onBuyNowClick = if (onBuyNowCheckout != null) {
                                    { vid -> onBuyNowCheckout(product, vid) }
                                } else null
                            )
                            ProductViewMode.TRIPLE -> ProductCompactThreeColCard(
                                product = product,
                                brand = productBrand,
                                qtyForVariant = { vid -> cartQtyMap["${product.id}_$vid"] ?: 0 },
                                onProductClick = { onProductClick(product) },
                                onAddClick = { vid -> onAddClick(product, vid) },
                                onIncrementClick = { vid -> onIncrementClick(product, vid) },
                                onDecrementClick = { vid -> onDecrementClick(product, vid) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandProductGridCard(
    product: Product,
    brand: Brand?,
    etaMinutes: Int,
    qtyForVariant: (String) -> Int,
    isNotified: Boolean,
    isDarkSurface: Boolean,
    onProductClick: () -> Unit,
    onAddClick: (String) -> Unit,
    onIncrementClick: (String) -> Unit,
    onDecrementClick: (String) -> Unit,
    onNotifyClick: () -> Unit,
    onBuyNowClick: ((String) -> Unit)? = null
) {
    var selectedVariantId by remember(product.id) { mutableStateOf(product.defaultVariant.id) }
    val selectedVariant = product.variants.firstOrNull { it.id == selectedVariantId } ?: product.defaultVariant
    var showVariantMenu by remember { mutableStateOf(false) }

    val qty = qtyForVariant(selectedVariant.id)
    val inStock = selectedVariant.isInStock
    val cardColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isDarkSurface) {
        MaterialTheme.colorScheme.outline
    } else {
        Color(0xFFE5ECE0)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onProductClick)
            .testTag("brand_product_card_${product.id}")
    ) {
        // Upper white card: large rounded product image + integrated pack-size & ADD strip
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = cardColor,
            border = BorderStroke(1.dp, if (qty > 0) QuickGreen.copy(alpha = 0.65f) else cardBorderColor),
            shadowElevation = if (isDarkSurface) 0.dp else 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.02f)
                        .background(if (isDarkSurface) MaterialTheme.colorScheme.surfaceVariant else Color.White)
                ) {
                    val badgeLogoUrl = resolveSubBrandLogoUrl(
                        product.subBrand,
                        brand?.logoUrl.orEmpty()
                    )
                    ProductVisual(
                        imageKey = product.imageKey,
                        colorHex = product.colorHex,
                        iconSize = 48.dp,
                        imageUrl = product.imageUrl,
                        brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                        brandLogoUrl = badgeLogoUrl,
                        brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    )

                    val ribbonText = when {
                        selectedVariant.discountPercent > 0 -> "${selectedVariant.discountPercent}% OFF"
                        selectedVariant.marginPercent > 0.0 -> "${selectedVariant.marginPercent.roundToInt()}% MARGIN"
                        else -> null
                    }
                    if (ribbonText != null) {
                        Surface(
                            color = QuickGreenDark,
                            shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 10.dp),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Text(
                                text = ribbonText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Veg / Non-Veg indicator badge bottom-left
                    val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(3.dp),
                        border = BorderStroke(1.dp, dietColor),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(7.dp)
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

                    // Variant pagination dots hint matching Blinkit product image
                    if (product.variants.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.22f),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val dotCount = product.variants.size.coerceAtMost(4)
                            val activeIndex = product.variants.indexOfFirst { it.id == selectedVariant.id }
                                .coerceIn(0, dotCount - 1)
                            repeat(dotCount) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(if (idx == activeIndex) 6.dp else 4.5.dp)
                                        .background(
                                            if (idx == activeIndex) Color.White else Color.White.copy(alpha = 0.55f),
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }

                    if (!inStock) {
                        Surface(
                            color = Color.White.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, QuickMuted.copy(alpha = 0.5f)),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Text(
                                text = "OUT OF STOCK",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF374151),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Blinkit signature bottom strip: Pack size on left, outlined green ADD / stepper on right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 9.dp, end = 5.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .then(
                                    if (product.variants.size > 1) {
                                        Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { showVariantMenu = true }
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedVariant.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (product.variants.size > 1) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Select pack size",
                                    tint = QuickGreenDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showVariantMenu,
                            onDismissRequest = { showVariantMenu = false }
                        ) {
                            product.variants.forEach { variant ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${variant.label} — ${FormatUtils.inr(variant.sellingPrice)}")
                                    },
                                    onClick = {
                                        selectedVariantId = variant.id
                                        showVariantMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(4.dp))

                    AnimatedContent(
                        targetState = Triple(inStock, qty > 0, isNotified),
                        transitionSpec = {
                            (fadeIn(tween(160)) + scaleIn(initialScale = 0.90f, animationSpec = tween(160)))
                                .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.90f, animationSpec = tween(120)))
                                .using(SizeTransform(clip = false))
                        },
                        label = "brand_grid_action_${product.id}"
                    ) { (stockAvail, hasQty, notified) ->
                        if (!stockAvail) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable(onClick = onNotifyClick)
                                    .testTag("brand_product_notify_${product.id}")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (notified) QuickGreenContainer else Color.Transparent,
                                    border = BorderStroke(1.2.dp, if (notified) QuickGreen else BrandAddCoral)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (notified) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                            contentDescription = if (notified) "Notified" else "Notify Me",
                                            tint = if (notified) QuickGreen else BrandAddCoral,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (notified) "Saved" else "Notify",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (notified) QuickGreen else BrandAddCoral
                                        )
                                    }
                                }
                            }
                        } else if (!hasQty) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { onAddClick(selectedVariant.id) }
                                    .testTag("brand_product_add_${product.id}")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (isDarkSurface) MaterialTheme.colorScheme.surface else Color.White,
                                    border = BorderStroke(1.4.dp, QuickGreen),
                                    shadowElevation = 0.5.dp
                                ) {
                                    Text(
                                        text = "ADD",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = QuickGreenDark,
                                        letterSpacing = 0.3.sp,
                                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = QuickGreen,
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { onDecrementClick(selectedVariant.id) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease ${product.name}",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = "$qty",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { onIncrementClick(selectedVariant.id) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase ${product.name}",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        // Price row matching Blinkit: Bold price + strikethrough MRP
        val unitRate = remember(selectedVariant.sellingPrice, selectedVariant.label) {
            FormatUtils.unitRateLabel(selectedVariant.sellingPrice, selectedVariant.label)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = FormatUtils.inr(selectedVariant.sellingPrice),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                Text(
                    text = FormatUtils.inr(selectedVariant.mrp),
                    fontSize = 12.sp,
                    color = QuickMuted,
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1
                )
            } else if (unitRate != null) {
                Text(
                    text = unitRate,
                    fontSize = 11.sp,
                    color = QuickMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(3.dp))

        // 2-line product title matching Blinkit
        Text(
            text = product.name,
            fontSize = 13.sp,
            lineHeight = 16.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp)
        )

        Spacer(Modifier.height(4.dp))

        // ETA line matching Blinkit's small clock + "8 mins", with optional Buy Now shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = QuickGreenDark,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "$etaMinutes mins",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = QuickMuted
                )
            }

            if (inStock && onBuyNowClick != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onBuyNowClick(selectedVariant.id) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("brand_product_buy_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = QuickGreenDark,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Buy",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickGreenDark
                    )
                }
            }
        }
    }
}
