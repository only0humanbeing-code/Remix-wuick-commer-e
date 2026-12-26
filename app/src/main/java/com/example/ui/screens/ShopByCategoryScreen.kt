package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.example.ui.components.SlideNavEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ShopCategoryGroup
import com.example.data.local.ShopCategoryTaxonomy
import com.example.ui.components.HOME_FILTER_ALL_ID
import com.example.ui.components.HomeCategoryFilterBar
import com.example.ui.components.HomeCategoryFilters
import com.example.ui.components.HomeMainCategoryGroupBlock
import com.example.ui.components.HomeShopByCategoryCatalog
import com.example.ui.components.HomeSubCategoryProductArtwork
import com.example.ui.components.isFullBleedCategoryDrawable
import com.example.ui.components.resolveMainCategoryDrawableRes
import com.example.ui.components.resolveSubCategoryDrawableRes
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import kotlinx.coroutines.launch

private enum class CategoryDisplayMode {
    LIST,
    ICONS
}

@Composable
fun ShopByCategoryScreen(
    totalProductCount: Int,
    onBackClick: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onSelectCategoryAll: (ShopCategoryGroup) -> Unit,
    onSelectSubCategory: (ShopCategoryGroup, String) -> Unit,
    skuCountByShopCategory: Map<String, Int> = emptyMap(),
    skuCountBySubCategory: Map<String, Int> = emptyMap(),
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var expandedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var displayMode by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver(
            save = { it.name },
            restore = { runCatching { CategoryDisplayMode.valueOf(it) }.getOrDefault(CategoryDisplayMode.LIST) }
        )
    ) { mutableStateOf(CategoryDisplayMode.LIST) }
    var selectedIconFilterId by rememberSaveable { mutableStateOf(HOME_FILTER_ALL_ID) }
    val iconListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val filteredGroups = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            ShopCategoryTaxonomy.groups
        } else {
            ShopCategoryTaxonomy.groups.filter { group ->
                ShopCategoryTaxonomy.matchesQuery(group, q)
            }
        }
    }

    val iconEntries = remember(searchQuery, selectedIconFilterId) {
        val baseEntries = HomeShopByCategoryCatalog.buildVisibleGroups(searchQuery)
        if (selectedIconFilterId == HOME_FILTER_ALL_ID) {
            baseEntries
        } else {
            baseEntries.filter { it.group.id == selectedIconFilterId }
                .ifEmpty { baseEntries }
        }
    }

    val iconGroupsByTitle = remember {
        ShopCategoryTaxonomy.groups.associateBy { it.title }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Green Header matching the reference Shop By Category screenshots + 2-option List/Icons switch
        Surface(
            color = QuickGreen,
            contentColor = Color.White,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .testTag("shop_by_category_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Shop By Category",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // White search bar + compact 2-option List / Icons toggle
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
                            .height(44.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search categories or products",
                                tint = QuickMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search $totalProductCount+ products",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = QuickMuted,
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFF111827)
                                    ),
                                    cursorBrush = SolidColor(QuickGreen),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            if (searchQuery.isNotBlank()) {
                                                onSearchSubmit(searchQuery.trim())
                                            }
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("shop_by_category_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(32.dp)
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

                    CategoryViewModeToggle(
                        selectedMode = displayMode,
                        onSelectMode = { mode ->
                            displayMode = mode
                            if (mode == CategoryDisplayMode.ICONS) {
                                selectedIconFilterId = HOME_FILTER_ALL_ID
                            }
                        }
                    )
                }
            }
        }

        AnimatedContent(
            targetState = displayMode,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                val slideIn = slideInHorizontally(
                    initialOffsetX = { if (forward) it else -it },
                    animationSpec = tween(durationMillis = 300, easing = SlideNavEasing)
                ) + fadeIn(animationSpec = tween(220))
                val slideOut = slideOutHorizontally(
                    targetOffsetX = { if (forward) -it / 3 else it / 3 },
                    animationSpec = tween(durationMillis = 300, easing = SlideNavEasing)
                ) + fadeOut(animationSpec = tween(180))
                slideIn togetherWith slideOut
            },
            label = "category_display_mode_transition",
            modifier = Modifier.weight(1f)
        ) { mode ->
            when (mode) {
                CategoryDisplayMode.LIST -> {
                    // Default: Expandable Category Accordion List (kept exactly as before)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("shop_by_category_list"),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        if (searchQuery.isNotBlank()) {
                            item(key = "search_products_shortcut") {
                                CategorySearchShortcutRow(
                                    query = searchQuery.trim(),
                                    onClick = { onSearchSubmit(searchQuery.trim()) }
                                )
                            }
                        }

                        items(filteredGroups, key = { it.id }) { group ->
                            val isExpanded = expandedGroupId == group.id ||
                                (searchQuery.isNotBlank() && group.subcategories.any {
                                    it.contains(searchQuery.trim(), ignoreCase = true)
                                })
                            val groupSkuCount = skuCountByShopCategory[group.title]

                            ShopCategoryAccordionItem(
                                group = group,
                                isExpanded = isExpanded,
                                searchQuery = searchQuery.trim(),
                                skuCount = groupSkuCount,
                                skuCountBySubCategory = skuCountBySubCategory,
                                onToggleExpand = {
                                    expandedGroupId = if (expandedGroupId == group.id) null else group.id
                                },
                                onSelectAll = { onSelectCategoryAll(group) },
                                onSelectSubCategory = { sub -> onSelectSubCategory(group, sub) }
                            )
                        }
                    }
                }

                CategoryDisplayMode.ICONS -> {
                    // Visual Icons View: matching the Home page's 16-category icon bar + 4-column visual artwork tiles
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .testTag("shop_by_category_icons_view")
                    ) {
                        HomeCategoryFilterBar(
                            options = HomeCategoryFilters.defaultOptions,
                            selectedFilterId = selectedIconFilterId,
                            onSelectFilter = { filterId ->
                                selectedIconFilterId = filterId
                                coroutineScope.launch {
                                    iconListState.animateScrollToItem(0)
                                }
                            }
                        )

                        AnimatedContent(
                            targetState = selectedIconFilterId,
                            transitionSpec = {
                                val options = HomeCategoryFilters.defaultOptions
                                val fromIdx = options.indexOfFirst { it.id == initialState }.coerceAtLeast(0)
                                val toIdx = options.indexOfFirst { it.id == targetState }.coerceAtLeast(0)
                                val forward = toIdx >= fromIdx
                                (slideInHorizontally(
                                    initialOffsetX = { if (forward) it / 2 else -it / 2 },
                                    animationSpec = tween(durationMillis = 280, easing = SlideNavEasing)
                                ) + fadeIn(animationSpec = tween(200))) togetherWith (
                                    slideOutHorizontally(
                                        targetOffsetX = { if (forward) -it / 3 else it / 3 },
                                        animationSpec = tween(durationMillis = 260, easing = SlideNavEasing)
                                    ) + fadeOut(animationSpec = tween(160))
                                )
                            },
                            label = "shop_category_icon_filter_slide",
                            modifier = Modifier.weight(1f)
                        ) { targetFilterId ->
                            val targetListState = if (targetFilterId == selectedIconFilterId) {
                                iconListState
                            } else {
                                remember(targetFilterId) { androidx.compose.foundation.lazy.LazyListState() }
                            }
                            val targetEntries = remember(searchQuery, targetFilterId) {
                                val baseEntries = HomeShopByCategoryCatalog.buildVisibleGroups(searchQuery)
                                if (targetFilterId == HOME_FILTER_ALL_ID) {
                                    baseEntries
                                } else {
                                    baseEntries.filter { it.group.id == targetFilterId }
                                        .ifEmpty { baseEntries }
                                }
                            }
                            LazyColumn(
                                state = targetListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(22.dp)
                            ) {
                                if (searchQuery.isNotBlank()) {
                                    item(key = "icons_search_products_shortcut") {
                                        CategorySearchShortcutRow(
                                            query = searchQuery.trim(),
                                            onClick = { onSearchSubmit(searchQuery.trim()) }
                                        )
                                    }
                                }

                                items(targetEntries, key = { "icons_cat_${it.group.id}" }) { entry ->
                                    HomeMainCategoryGroupBlock(
                                        entry = entry,
                                        onShopCategoryClick = { shopTitle, subCategory ->
                                            val targetGroup = iconGroupsByTitle[shopTitle] ?: entry.group
                                            if (subCategory == null) {
                                                onSelectCategoryAll(targetGroup)
                                            } else {
                                                onSelectSubCategory(targetGroup, subCategory)
                                            }
                                        }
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

@Composable
private fun CategoryViewModeToggle(
    selectedMode: CategoryDisplayMode,
    onSelectMode: (CategoryDisplayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = QuickGreenDark.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            CategoryModePill(
                label = stringResource(R.string.category_view_list_label),
                contentDesc = stringResource(R.string.category_view_list_desc),
                icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                isSelected = selectedMode == CategoryDisplayMode.LIST,
                onClick = { onSelectMode(CategoryDisplayMode.LIST) },
                testTag = "shop_category_mode_list"
            )
            CategoryModePill(
                label = stringResource(R.string.category_view_icons_label),
                contentDesc = stringResource(R.string.category_view_icons_desc),
                icon = Icons.Rounded.GridView,
                isSelected = selectedMode == CategoryDisplayMode.ICONS,
                onClick = { onSelectMode(CategoryDisplayMode.ICONS) },
                testTag = "shop_category_mode_icons"
            )
        }
    }
}

@Composable
private fun CategoryModePill(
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
        label = "cat_mode_bg_$label"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) QuickGreenDark else Color.White.copy(alpha = 0.90f),
        animationSpec = tween(160),
        label = "cat_mode_fg_$label"
    )

    Row(
        modifier = Modifier
            .height(38.dp)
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
private fun CategorySearchShortcutRow(
    query: String,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .testTag("shop_by_category_search_submit")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Search all products for \"$query\"",
                    style = MaterialTheme.typography.titleSmall,
                    color = QuickGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Search products",
                    tint = QuickGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.8.dp)
    }
}

@Composable
private fun ShopCategoryAccordionItem(
    group: ShopCategoryGroup,
    isExpanded: Boolean,
    searchQuery: String,
    skuCount: Int?,
    skuCountBySubCategory: Map<String, Int>,
    onToggleExpand: () -> Unit,
    onSelectAll: () -> Unit,
    onSelectSubCategory: (String) -> Unit
) {
    val isEmptyCategory = skuCount != null && skuCount == 0
    val contentAlpha = if (isEmptyCategory) 0.52f else 1f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .testTag("shop_category_row_${group.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val customIconRes = resolveMainCategoryDrawableRes(group.id)
            val isFullBleed = isFullBleedCategoryDrawable(customIconRes)
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = if (isFullBleed) MaterialTheme.colorScheme.surface else Color(0xFFE5F6CD),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(48.dp)
                    .alpha(contentAlpha)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = customIconRes),
                        contentDescription = group.title,
                        contentScale = if (isFullBleed) ContentScale.Crop else ContentScale.Fit,
                        modifier = if (isFullBleed) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                        }
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isExpanded) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                modifier = Modifier.weight(1f)
            )
            if (skuCount != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (skuCount > 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .testTag("shop_category_count_${group.id}")
                ) {
                    Text(
                        text = if (skuCount > 0) "$skuCount items" else "0 items",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (skuCount > 0) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse ${group.title}" else "Expand ${group.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.8.dp)

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(
                animationSpec = tween(durationMillis = 260, easing = SlideNavEasing),
                expandFrom = Alignment.Top
            ) + slideInVertically(
                initialOffsetY = { -it / 6 },
                animationSpec = tween(durationMillis = 240, easing = SlideNavEasing)
            ) + fadeIn(animationSpec = tween(200)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 220, easing = SlideNavEasing),
                shrinkTowards = Alignment.Top
            ) + slideOutVertically(
                targetOffsetY = { -it / 6 },
                animationSpec = tween(durationMillis = 200, easing = SlideNavEasing)
            ) + fadeOut(animationSpec = tween(160))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // "All <Category>" row
                SubCategoryRow(
                    label = group.allOptionLabel,
                    skuCount = skuCount,
                    isHighlighted = true,
                    onClick = onSelectAll,
                    modifier = Modifier.testTag("shop_subcat_${group.id}_all")
                )

                val visibleSubs = if (
                    searchQuery.isBlank() ||
                    group.title.contains(searchQuery, ignoreCase = true) ||
                    group.subcategories.none { it.contains(searchQuery, ignoreCase = true) }
                ) {
                    group.subcategories
                } else {
                    group.subcategories.filter { it.contains(searchQuery, ignoreCase = true) }
                }

                visibleSubs.forEach { subName ->
                    val subCount = if (skuCountBySubCategory.isNotEmpty()) {
                        skuCountBySubCategory["${group.title}::$subName"] ?: 0
                    } else null
                    SubCategoryRow(
                        label = subName,
                        groupId = group.id,
                        skuCount = subCount,
                        isHighlighted = false,
                        onClick = { onSelectSubCategory(subName) },
                        modifier = Modifier.testTag("shop_subcat_${group.id}_${subName}")
                    )
                }
            }
        }
    }
}

@Composable
private fun SubCategoryRow(
    label: String,
    skuCount: Int?,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    groupId: String? = null
) {
    val muted = skuCount != null && skuCount == 0
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(start = 24.dp, end = 16.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (groupId != null) {
                val subIconRes = resolveSubCategoryDrawableRes(groupId, label)
                val subFullBleed = isFullBleedCategoryDrawable(subIconRes)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (subFullBleed) MaterialTheme.colorScheme.surface else Color(0xFFEAF5DC),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .size(38.dp)
                        .alpha(if (muted) 0.55f else 1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        HomeSubCategoryProductArtwork(
                            groupId = groupId,
                            subCategory = label,
                            cornerRadius = 10.dp,
                            modifier = if (subFullBleed) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                            }
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (muted) 0.48f else 0.92f),
                modifier = Modifier.weight(1f)
            )
            if (skuCount != null) {
                Text(
                    text = "$skuCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (skuCount > 0) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.surfaceVariant,
            thickness = 0.8.dp,
            modifier = Modifier.padding(start = 24.dp)
        )
    }
}

