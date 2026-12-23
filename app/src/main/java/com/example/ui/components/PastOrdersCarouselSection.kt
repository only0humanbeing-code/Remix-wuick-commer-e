package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import kotlin.math.roundToInt

private val QuickAddActionYellow = Color(0xFFFACC15)
private val QuickAddInk = Color(0xFF111827)

@Composable
fun PastOrdersCarouselSection(
    products: List<Product>,
    brands: List<Brand>,
    orders: List<OrderRecord>,
    cartItems: List<CartItem>,
    onProductClick: (Product) -> Unit,
    onAddClick: (Product) -> Unit,
    onIncrementClick: (Product) -> Unit,
    onDecrementClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
    onAddBatchToCart: ((List<Pair<Product, Int>>) -> Unit)? = null,
    onExploreSubCategory: ((shopCategory: String, subCategory: String?) -> Unit)? = null
) {
    if (products.isEmpty()) return

    val haptic = LocalHapticFeedback.current
    val aisleTabs = remember { PastOrdersBreakdownCatalog.aisleTabs }

    var selectedTabId by rememberSaveable { mutableStateOf(aisleTabs.first().id) }
    var selectedSubId by rememberSaveable { mutableStateOf<String?>(null) }
    var quickFilterName by rememberSaveable { mutableStateOf(PastOrderQuickFilter.POPULAR.name) }
    var visibleLimit by rememberSaveable { mutableIntStateOf(16) }

    val activeTab = aisleTabs.firstOrNull { it.id == selectedTabId } ?: aisleTabs.first()
    val quickFilter = remember(quickFilterName) {
        runCatching { PastOrderQuickFilter.valueOf(quickFilterName) }
            .getOrDefault(PastOrderQuickFilter.POPULAR)
    }

    val aisleRowState = rememberLazyListState()
    val subRowState = rememberLazyListState()
    val productRowState = rememberLazyListState()

    val brandMap = remember(brands) { brands.associateBy { it.id } }
    val cartQtyMap = remember(cartItems) {
        cartItems.associate { "${it.productId}_${it.variantId}" to it.quantity }
    }
    val cartProductIds = remember(cartItems) {
        cartItems.filter { it.quantity > 0 }.map { it.productId }.toSet()
    }
    val pastOrderedIds = remember(orders) {
        orders.flatMap { order -> order.items.map { it.productId } }.toSet()
    }

    // Live per-aisle in-cart count so customers see which aisles they already stocked
    val inCartCountByAisle = remember(products, cartProductIds) {
        if (cartProductIds.isEmpty()) {
            emptyMap()
        } else {
            val cartProducts = products.filter { it.id in cartProductIds }
            aisleTabs.associate { tab ->
                tab.id to cartProducts.count(tab.matches)
            }
        }
    }

    // All products matching the selected aisle (used to compute live sub-category counts)
    val aisleProducts = remember(products, activeTab.id) {
        products.filter(activeTab.matches)
    }

    // Only display sub-category breakdown chips that actually have stocked products
    val populatedSubOptions = remember(aisleProducts, activeTab.id) {
        activeTab.subOptions.mapNotNull { sub ->
            val count = aisleProducts.count(sub.matches)
            if (count > 0) sub to count else null
        }
    }

    // Reset sub-option if the previously selected sub-option doesn't belong to the new aisle
    val effectiveSubId = remember(selectedSubId, populatedSubOptions) {
        if (populatedSubOptions.any { it.first.id == selectedSubId }) selectedSubId else null
    }

    val filteredProducts = remember(
        products,
        activeTab.id,
        effectiveSubId,
        quickFilter,
        pastOrderedIds,
        cartProductIds
    ) {
        PastOrdersBreakdownCatalog.filterAndRank(
            products = products,
            aisle = activeTab,
            selectedSubId = effectiveSubId,
            quickFilter = quickFilter,
            pastOrderedIds = pastOrderedIds,
            cartProductIds = cartProductIds
        )
    }

    val displayedProducts = remember(filteredProducts, visibleLimit) {
        filteredProducts.take(visibleLimit)
    }
    val hasMoreInline = filteredProducts.size > displayedProducts.size
    val productColumns = remember(displayedProducts) {
        displayedProducts.chunked(2)
    }

    // Quick-Add top 3 unadded in-stock items from current view for 1-tap cart creation
    val quickAddCandidates = remember(filteredProducts, cartProductIds) {
        filteredProducts
            .filter { it.defaultVariant.isInStock && it.id !in cartProductIds }
            .take(3)
    }

    val hasPastInView = remember(aisleProducts, pastOrderedIds) {
        aisleProducts.any { it.id in pastOrderedIds }
    }
    val hasInCartInView = remember(aisleProducts, cartProductIds) {
        aisleProducts.any { it.id in cartProductIds }
    }
    val aisleInCartTotal = remember(aisleProducts, cartQtyMap) {
        aisleProducts.sumOf { prod ->
            val v = prod.defaultVariant
            val q = cartQtyMap["${prod.id}_${v.id}"] ?: 0
            q * v.sellingPrice
        }
    }
    val aisleInCartUnits = remember(aisleProducts, cartQtyMap) {
        aisleProducts.sumOf { prod ->
            cartQtyMap["${prod.id}_${prod.defaultVariant.id}"] ?: 0
        }
    }

    // Smooth auto-scroll when aisle, sub-option, or filter changes
    LaunchedEffect(activeTab.id) {
        val idx = aisleTabs.indexOfFirst { it.id == activeTab.id }.coerceAtLeast(0)
        aisleRowState.animateScrollToItem((idx - 1).coerceAtLeast(0))
        subRowState.scrollToItem(0)
        productRowState.scrollToItem(0)
    }
    LaunchedEffect(effectiveSubId, quickFilter) {
        productRowState.scrollToItem(0)
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val shelfBgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceColor)
            .testTag("past_orders_section")
    ) {
        // Header Row + Live Cart Pill + 1-Tap Quick-Add Batch Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Based on your Past Orders",
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = onSurfaceColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val subtitleText = if (aisleInCartUnits > 0) {
                    "$aisleInCartUnits added from ${activeTab.title} • ₹${aisleInCartTotal.roundToInt()}"
                } else {
                    "Pick an aisle & sub-category to build your cart fast"
                }
                Text(
                    text = subtitleText,
                    fontSize = 12.sp,
                    fontWeight = if (aisleInCartUnits > 0) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (aisleInCartUnits > 0) MaterialTheme.colorScheme.primary else mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (quickAddCandidates.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val batch = quickAddCandidates.map { it to 1 }
                        if (onAddBatchToCart != null) {
                            onAddBatchToCart(batch)
                        } else {
                            quickAddCandidates.forEach(onAddClick)
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = QuickGreen,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("past_orders_quick_add_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddShoppingCart,
                            contentDescription = "Quick add top ${quickAddCandidates.size} items",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "+ Add ${quickAddCandidates.size}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Tier 1: Clean Visual Aisle Tabs with Live In-Cart Corner Badges
        LazyRow(
            state = aisleRowState,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("past_orders_category_tabs")
        ) {
            itemsIndexed(aisleTabs, key = { _, tab -> tab.id }) { _, tab ->
                val selected = tab.id == activeTab.id
                val tabCartCount = inCartCountByAisle[tab.id] ?: 0
                val cardBg by animateColorAsState(
                    targetValue = if (selected) {
                        QuickGreen.copy(alpha = 0.14f)
                    } else {
                        surfaceColor
                    },
                    animationSpec = tween(180),
                    label = "past_tab_bg_${tab.id}"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (selected) QuickGreen else outlineColor.copy(alpha = 0.45f),
                    animationSpec = tween(180),
                    label = "past_tab_border_${tab.id}"
                )

                Surface(
                    onClick = {
                        if (selectedTabId != tab.id) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTabId = tab.id
                            selectedSubId = null
                            quickFilterName = PastOrderQuickFilter.POPULAR.name
                            visibleLimit = 16
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .width(86.dp)
                        .testTag("past_orders_tab_${tab.id}")
                ) {
                    Box {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 5.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PastOrderTabArtwork(
                                iconKey = tab.iconKey,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tab.title,
                                fontSize = 10.5.sp,
                                lineHeight = 12.5.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.primary else onSurfaceColor,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.height(25.dp)
                            )
                        }

                        if (tabCartCount > 0) {
                            Surface(
                                color = QuickGreen,
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$tabCartCount",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tier 2: Granular Sub-Category Breakdown Pill Row for Effortless Narrowing
        if (populatedSubOptions.isNotEmpty()) {
            LazyRow(
                state = subRowState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("past_orders_sub_options_row")
            ) {
                item(key = "sub_all_${activeTab.id}") {
                    val allSelected = effectiveSubId == null
                    PastOrderBreakdownPill(
                        label = "All",
                        count = aisleProducts.size,
                        selected = allSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSubId = null
                            visibleLimit = 16
                        },
                        modifier = Modifier.testTag("past_orders_sub_chip_all")
                    )
                }

                items(
                    items = populatedSubOptions,
                    key = { (sub, _) -> "${activeTab.id}_${sub.id}" }
                ) { (sub, count) ->
                    val isSubSelected = effectiveSubId == sub.id
                    PastOrderBreakdownPill(
                        label = sub.label,
                        count = count,
                        selected = isSubSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSubId = if (isSubSelected) null else sub.id
                            visibleLimit = 16
                        },
                        modifier = Modifier.testTag("past_orders_sub_chip_${sub.id}")
                    )
                }
            }
        }

        // Tier 3: Smart Quick-Filter Utility Bar (Popular / Buy Again / Under ₹100 / Low→High / In Cart)
        val availableQuickFilters = remember(hasPastInView, hasInCartInView) {
            buildList {
                add(PastOrderQuickFilter.POPULAR)
                if (hasPastInView) add(PastOrderQuickFilter.BUY_AGAIN)
                add(PastOrderQuickFilter.UNDER_100)
                add(PastOrderQuickFilter.LOW_TO_HIGH)
                if (hasInCartInView) add(PastOrderQuickFilter.IN_CART)
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "filter_icon") {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Quick filter",
                    tint = mutedColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            items(availableQuickFilters, key = { it.name }) { filterOption ->
                val active = quickFilter == filterOption
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        quickFilterName = if (active && filterOption != PastOrderQuickFilter.POPULAR) {
                            PastOrderQuickFilter.POPULAR.name
                        } else {
                            filterOption.name
                        }
                        visibleLimit = 16
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) QuickGreen.copy(alpha = 0.14f) else Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (active) QuickGreen else outlineColor.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("past_orders_sort_${filterOption.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = QuickGreen,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = filterOption.label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) MaterialTheme.colorScheme.primary else mutedColor
                        )
                    }
                }
            }
            item(key = "result_count_chip") {
                Text(
                    text = "• ${filteredProducts.size} items",
                    fontSize = 11.sp,
                    color = mutedColor,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // 2-Row Horizontally Scrollable Product Shelf (sized responsively so BOTH rows fit completely at once on mobile screens)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(shelfBgColor)
                .padding(vertical = 6.dp)
        ) {
            val isCompactMobile = maxWidth < 400.dp
            val horizontalPad = if (isCompactMobile) 10.dp else 12.dp
            val columnGap = if (isCompactMobile) 7.dp else 9.dp
            val rowGap = if (isCompactMobile) 7.dp else 8.dp
            val shelfCardWidth = if (maxWidth >= 600.dp) {
                132.dp
            } else {
                ((maxWidth - (horizontalPad * 2) - (columnGap * 2)) / 3.06f).coerceIn(106.dp, 126.dp)
            }
            val cardImageHeight = if (isCompactMobile) 64.dp else 72.dp
            val actionCardHeight = if (isCompactMobile) 166.dp else 176.dp

            if (filteredProducts.isEmpty()) {
                PastOrdersEmptyFilterBanner(
                    onReset = {
                        selectedSubId = null
                        quickFilterName = PastOrderQuickFilter.POPULAR.name
                    }
                )
            } else {
                LazyRow(
                    state = productRowState,
                    contentPadding = PaddingValues(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.spacedBy(columnGap),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("past_orders_product_row")
                ) {
                    items(
                        items = productColumns,
                        key = { col -> col.joinToString("_") { it.id } }
                    ) { columnProducts ->
                        Column(verticalArrangement = Arrangement.spacedBy(rowGap)) {
                            columnProducts.forEach { product ->
                                val variant = product.defaultVariant
                                val qty = cartQtyMap["${product.id}_${variant.id}"] ?: 0
                                PastOrderShelfProductCard(
                                    product = product,
                                    brand = brandMap[product.brandId],
                                    quantityInCart = qty,
                                    isBoughtBefore = product.id in pastOrderedIds,
                                    cardWidth = shelfCardWidth,
                                    imageHeight = cardImageHeight,
                                    compact = isCompactMobile,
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
                                    }
                                )
                            }
                        }
                    }

                    // Inline "Show More" / "View Full Aisle" convenience column
                    if (hasMoreInline || (onExploreSubCategory != null && activeTab.shopCategoryTitle != null)) {
                        item(key = "load_more_col_${activeTab.id}_${effectiveSubId.orEmpty()}") {
                            val remaining = (filteredProducts.size - displayedProducts.size).coerceAtLeast(0)
                            val activeSubObj = populatedSubOptions.firstOrNull { it.first.id == effectiveSubId }?.first
                            Column(
                                verticalArrangement = Arrangement.spacedBy(rowGap),
                                modifier = Modifier.width(shelfCardWidth)
                            ) {
                                if (hasMoreInline) {
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            visibleLimit += 16
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = surfaceColor,
                                        border = BorderStroke(1.2.dp, QuickGreen.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(actionCardHeight)
                                            .testTag("past_orders_load_more_btn")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = QuickGreen.copy(alpha = 0.14f),
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Load more products",
                                                        tint = QuickGreen,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "Show More",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = "+$remaining more",
                                                fontSize = 10.5.sp,
                                                color = mutedColor,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                if (onExploreSubCategory != null && activeTab.shopCategoryTitle != null) {
                                    Surface(
                                        onClick = {
                                            onExploreSubCategory(
                                                activeTab.shopCategoryTitle,
                                                activeSubObj?.shopSubCategory
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = QuickGreen.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(actionCardHeight)
                                            .testTag("past_orders_explore_all_btn")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = QuickGreen,
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                        contentDescription = "Explore full aisle",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "Explore All",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = activeSubObj?.label ?: activeTab.title,
                                                fontSize = 10.sp,
                                                color = mutedColor,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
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
        HorizontalDivider(color = outlineColor.copy(alpha = 0.45f), thickness = 0.8.dp)
    }
}

@Composable
private fun PastOrderBreakdownPill(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) QuickGreen else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        animationSpec = tween(160),
        label = "sub_pill_bg_$label"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(160),
        label = "sub_pill_text_$label"
    )
    val countBgColor = if (selected) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
    val countTextColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier.height(30.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = countBgColor
            ) {
                Text(
                    text = "$count",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = countTextColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun PastOrdersEmptyFilterBanner(
    onReset: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "No matching items for this quick filter",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                onClick = onReset,
                shape = RoundedCornerShape(999.dp),
                color = QuickGreen
            ) {
                Text(
                    text = "Show All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun PastOrderShelfProductCard(
    product: Product,
    brand: Brand?,
    quantityInCart: Int,
    isBoughtBefore: Boolean,
    cardWidth: Dp,
    imageHeight: Dp,
    compact: Boolean,
    onProductClick: () -> Unit,
    onAddClick: () -> Unit,
    onIncrementClick: () -> Unit,
    onDecrementClick: () -> Unit
) {
    val variant = product.defaultVariant
    val inStock = variant.isInStock
    val inCart = quantityInCart > 0
    val cardBorder by animateColorAsState(
        targetValue = if (inCart) QuickGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        animationSpec = tween(160),
        label = "shelf_card_border_${product.id}"
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (inCart) 1.5.dp else 0.8.dp, cardBorder),
        shadowElevation = if (inCart) 2.dp else 0.5.dp,
        modifier = Modifier
            .width(cardWidth)
            .clickable(onClick = onProductClick)
            .testTag("past_order_card_${product.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight),
                    contentAlignment = Alignment.Center
                ) {
                    ProductVisual(
                        imageKey = product.imageKey,
                        colorHex = product.colorHex,
                        iconSize = if (compact) 28.dp else 32.dp,
                        imageUrl = product.imageUrl,
                        brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                        brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, brand?.logoUrl.orEmpty()),
                        brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(3.dp))

                DeliveryEtaBadge(
                    etaMinutes = 10,
                    compact = true,
                    testTagKey = "past_${product.id}"
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = product.name,
                    fontSize = if (compact) 11.sp else 11.5.sp,
                    lineHeight = if (compact) 13.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(if (compact) 27.dp else 29.dp)
                )

                Spacer(Modifier.height(1.dp))

                Text(
                    text = variant.label,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                // Compact inline Price + Circular "+" / Stepper Row so both shelf rows stay completely visible together
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "₹",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Text(
                            text = "${variant.sellingPrice.roundToInt()}",
                            fontSize = if (compact) 13.sp else 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    AnimatedContent(
                        targetState = inStock to inCart,
                        transitionSpec = {
                            (fadeIn(tween(150)) + scaleIn(
                                initialScale = 0.88f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            )).togetherWith(
                                fadeOut(tween(110)) + scaleOut(targetScale = 0.88f, animationSpec = tween(110))
                            ).using(SizeTransform(clip = false))
                        },
                        label = "past_order_add_action"
                    ) { (stockAvailable, hasCartQty) ->
                        if (!stockAvailable) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "OOS",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)
                                )
                            }
                        } else if (!hasCartQty) {
                            Surface(
                                onClick = onAddClick,
                                shape = CircleShape,
                                color = QuickAddActionYellow,
                                shadowElevation = 1.5.dp,
                                modifier = Modifier
                                    .size(if (compact) 29.dp else 30.dp)
                                    .testTag("past_order_add_${product.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${product.name}",
                                        tint = QuickAddInk,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = QuickGreen,
                                shadowElevation = 1.5.dp,
                                modifier = Modifier.height(26.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                                    modifier = Modifier.padding(horizontal = 1.dp)
                                ) {
                                    IconButton(
                                        onClick = onDecrementClick,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease ${product.name}",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = "$quantityInCart",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    IconButton(
                                        onClick = onIncrementClick,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase ${product.name}",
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

            // Top-Left "Ordered" micro-pill on past-ordered items
            AnimatedVisibility(
                visible = isBoughtBefore,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            ) {
                Surface(
                    color = QuickGreen,
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Ordered before",
                            tint = Color.White,
                            modifier = Modifier.size(9.dp)
                        )
                        Text(
                            text = "Again",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
