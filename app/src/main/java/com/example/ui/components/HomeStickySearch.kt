package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ShopCategoryTaxonomy
import com.example.model.Brand
import com.example.model.Category
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import kotlinx.coroutines.delay

data class SearchCategoryFacet(
    val categoryName: String,
    val count: Int
)

data class MatchedCategoryShortcut(
    val id: String,
    val shopCategory: String,
    val subCategory: String?,
    val displayLabel: String
)

data class HomeCrossCategorySearchResult(
    val query: String,
    val products: List<Product>,
    val categoryFacets: List<SearchCategoryFacet>,
    val matchedCategories: List<MatchedCategoryShortcut>
)

object HomeCrossCategorySearchEngine {

    val trendingQueries: List<String> = listOf(
        "rice",
        "chips",
        "paneer",
        "biscuits",
        "cheese",
        "vegetables",
        "tea",
        "namkeen",
        "milk",
        "atta"
    )

    fun search(
        query: String,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>
    ): HomeCrossCategorySearchResult {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return HomeCrossCategorySearchResult(
                query = "",
                products = emptyList(),
                categoryFacets = emptyList(),
                matchedCategories = emptyList()
            )
        }

        val normalizedQuery = trimmed.lowercase()
        val tokens = com.example.util.SmartCatalogSearchEngine.tokenize(normalizedQuery)

        val scoredProducts = com.example.util.SmartCatalogSearchEngine.searchProducts(
            query = trimmed,
            products = products,
            brandsById = brandsById,
            categoriesById = categoriesById
        )

        val facets = scoredProducts
            .groupBy { product ->
                product.shopCategory.ifBlank {
                    categoriesById[product.categoryId]?.name ?: "General Essentials"
                }
            }
            .map { (catName, list) -> SearchCategoryFacet(categoryName = catName, count = list.size) }
            .sortedByDescending { it.count }

        val matchedShortcuts = mutableListOf<MatchedCategoryShortcut>()
        ShopCategoryTaxonomy.groups.forEach { group ->
            val groupTitleLower = group.title.lowercase()
            val groupMatches = tokens.isNotEmpty() && tokens.all { groupTitleLower.contains(it) }
            if (groupMatches) {
                matchedShortcuts += MatchedCategoryShortcut(
                    id = "group_${group.id}",
                    shopCategory = group.title,
                    subCategory = null,
                    displayLabel = group.title
                )
            }
            group.subcategories.forEach { sub ->
                val combined = "${group.title} $sub".lowercase()
                if (tokens.isNotEmpty() && tokens.all { combined.contains(it) } &&
                    (sub.lowercase().contains(normalizedQuery) || tokens.any { sub.lowercase().contains(it) })
                ) {
                    matchedShortcuts += MatchedCategoryShortcut(
                        id = "sub_${group.id}_$sub",
                        shopCategory = group.title,
                        subCategory = sub,
                        displayLabel = sub
                    )
                }
            }
        }

        return HomeCrossCategorySearchResult(
            query = trimmed,
            products = scoredProducts,
            categoryFacets = facets,
            matchedCategories = matchedShortcuts.distinctBy { it.id }.take(8)
        )
    }

    fun resolveProductCategoryLabel(
        product: Product,
        categoriesById: Map<String, Category>
    ): String = product.shopCategory.ifBlank {
        categoriesById[product.categoryId]?.name ?: "General Essentials"
    }
}

/**
 * Active green header bar shown above the sticky search input when the user is searching:
 * Back arrow on the left, "Search Products" centered, and QR / Barcode scanner icon on the right.
 */
@Composable
fun HomeActiveSearchTopRow(
    onBackClick: () -> Unit,
    onQrScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(48.dp)
                .testTag("home_search_header_back")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Exit search",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = "Search Products",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center)
        )

        IconButton(
            onClick = onQrScanClick,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(48.dp)
                .testTag("home_search_header_qr_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.QrCodeScanner,
                contentDescription = stringResource(R.string.qr_scan_content_desc),
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Elevated, always-pinned sticky search bar at the top of HomeScreen.
 * Includes live cross-category text search, voice-to-text microphone input,
 * QR / barcode scanner shortcut, and catalog filter access.
 */
@Composable
fun HomeStickySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    productCount: Int,
    isFocused: Boolean,
    isScrolled: Boolean,
    isVoiceListening: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onExitSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onSearchSubmit: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    onQrScanClick: () -> Unit,
    onFilterClick: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val elevation by animateDpAsState(
        targetValue = when {
            isVoiceListening -> 7.dp
            isFocused -> 6.dp
            isScrolled -> 4.dp
            else -> 2.dp
        },
        animationSpec = tween(180),
        label = "sticky_search_elevation"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isVoiceListening -> QuickGreen
            isFocused || query.isNotBlank() -> QuickGreenDark.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "sticky_search_border"
    )
    val isActive = isFocused || query.isNotBlank()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("home_search_bar"),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = elevation,
        border = if (borderColor != Color.Transparent) BorderStroke(1.5.dp, borderColor) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search groceries across all categories",
                tint = if (isActive) QuickGreenDark else QuickGreen,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    StickyRotatingSearchHint(
                        isFocused = isFocused,
                        isVoiceListening = isVoiceListening,
                        productCount = productCount,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = QuickSlate
                    ),
                    cursorBrush = SolidColor(QuickGreen),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState -> onFocusChange(focusState.isFocused) }
                        .testTag("home_sticky_search_input")
                )
            }

            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(tween(140)),
                exit = fadeOut(tween(100))
            ) {
                IconButton(
                    onClick = onClearQuery,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("home_sticky_search_clear")
                ) {
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = CircleShape,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search query",
                                tint = QuickSlateSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Voice-to-text microphone action
            VoiceMicActionButton(
                isListening = isVoiceListening,
                onClick = onVoiceSearchClick
            )

            // QR Code & Barcode Scanner action (always 1 tap away in sticky search bar)
            if (!isActive) {
                IconButton(
                    onClick = onQrScanClick,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("home_sticky_search_qr_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = stringResource(R.string.qr_scan_content_desc),
                        tint = QuickSlateSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(QuickOutline)
                )

                IconButton(
                    onClick = onFilterClick,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("home_filter_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Filter & Sort",
                        tint = QuickSlateSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceMicActionButton(
    isListening: Boolean,
    onClick: () -> Unit
) {
    val pulseScale = if (isListening) {
        val transition = rememberInfiniteTransition(label = "mic_btn_pulse")
        val animated by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mic_btn_scale"
        )
        animated
    } else {
        1f
    }

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(42.dp)
            .testTag("home_sticky_search_voice_button")
    ) {
        if (isListening) {
            Surface(
                color = QuickGreen,
                shape = CircleShape,
                modifier = Modifier
                    .size(30.dp)
                    .scale(pulseScale)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = stringResource(R.string.voice_search_stop_content_desc),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = stringResource(R.string.voice_search_content_desc),
                tint = QuickGreen,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun StickyRotatingSearchHint(
    isFocused: Boolean,
    isVoiceListening: Boolean,
    productCount: Int,
    modifier: Modifier = Modifier
) {
    val searchHints = remember {
        listOf(
            "Search \"paneer\" across all categories",
            "Search \"atta, dal & rice\"",
            "Search \"biscuits & snacks\"",
            "Search \"milk, butter & eggs\"",
            "Search \"tea, coffee & drinks\"",
            "Search \"soaps & home care\""
        )
    }
    var hintIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(isFocused, isVoiceListening) {
        if (isFocused || isVoiceListening) return@LaunchedEffect
        while (true) {
            delay(2800)
            hintIdx = (hintIdx + 1) % searchHints.size
        }
    }

    when {
        isVoiceListening -> {
            Text(
                text = "Listening… speak a grocery item",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = QuickGreenDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier
            )
        }

        isFocused -> {
            val countLabel = if (productCount >= 100) "${(productCount / 50) * 50}+" else "$productCount"
            Text(
                text = if (productCount > 0) "Search $countLabel products" else "Search products, brands or categories...",
                fontSize = 14.sp,
                color = QuickMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier
            )
        }

        else -> {
            AnimatedContent(
                targetState = searchHints[hintIdx],
                transitionSpec = {
                    fadeIn(tween(220)).togetherWith(fadeOut(tween(160)))
                },
                label = "sticky_search_hint",
                modifier = modifier
            ) { hint ->
                Text(
                    text = hint,
                    fontSize = 13.5.sp,
                    color = QuickMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Recent Searches & Popular Searches discovery panel shown directly below the sticky bar
 * when focused with an empty query (modeled cleanly with wrapped FlowRow chips).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeStickySearchSuggestionsStrip(
    visible: Boolean,
    recentSearches: List<String>,
    onSuggestionClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onQrScanClick: () -> Unit,
    onBrowseFullCatalogClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(180)) + fadeIn(tween(160)),
        exit = shrinkVertically(tween(140)) + fadeOut(tween(100)),
        modifier = modifier
    ) {
        Surface(
            color = colorScheme.surface,
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_sticky_search_suggestions")
            ) {
                if (recentSearches.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Recent Searches",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            }
                            TextButton(
                                onClick = onClearRecentSearches,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Clear",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentSearches.forEach { term ->
                                SearchDiscoveryChip(
                                    label = term,
                                    onClick = { onSuggestionClick(term) },
                                    tag = "home_recent_search_${term.lowercase().replace(" ", "_")}"
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.65f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Popular Searches",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onQrScanClick)
                                    .testTag("home_search_panel_qr_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCodeScanner,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Scan QR",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            TextButton(
                                onClick = onBrowseFullCatalogClick,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Full Catalog",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeCrossCategorySearchEngine.trendingQueries.forEach { term ->
                            SearchDiscoveryChip(
                                label = term,
                                onClick = { onSuggestionClick(term) },
                                tag = "home_search_suggestion_${term.lowercase()}"
                            )
                        }
                    }
                }
                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun SearchDiscoveryChip(
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun HomeStickySearchResultsHeader(
    query: String,
    totalMatches: Int,
    categoryCount: Int,
    onOpenFullCatalogSearch: () -> Unit,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .testTag("home_sticky_search_results_header"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Results for \"$query\"",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (totalMatches == 0) {
                    "No products matched across categories"
                } else {
                    val itemWord = if (totalMatches == 1) "product" else "products"
                    val catWord = if (categoryCount == 1) "category" else "categories"
                    "$totalMatches $itemWord across $categoryCount $catWord"
                },
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (totalMatches > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenFullCatalogSearch)
                        .testTag("home_search_open_full_catalog")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "All Filters",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open full catalog search with filters",
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            TextButton(
                onClick = onClearSearch,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Clear",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HomeStickySearchCategoryFacets(
    facets: List<SearchCategoryFacet>,
    totalCount: Int,
    selectedCategory: String?,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (facets.size <= 1) return

    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_search_category_facets")
    ) {
        item(key = "facet_all") {
            SearchFacetChip(
                label = "All ($totalCount)",
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) }
            )
        }
        items(facets, key = { it.categoryName }) { facet ->
            SearchFacetChip(
                label = "${facet.categoryName} (${facet.count})",
                selected = selectedCategory == facet.categoryName,
                onClick = {
                    onSelectCategory(if (selectedCategory == facet.categoryName) null else facet.categoryName)
                }
            )
        }
    }
}

@Composable
private fun SearchFacetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) QuickGreen else colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, colorScheme.outline),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun HomeStickySearchTaxonomyShortcuts(
    shortcuts: List<MatchedCategoryShortcut>,
    onShortcutClick: (shopCategory: String, subCategory: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (shortcuts.isEmpty()) return
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_search_taxonomy_shortcuts")
    ) {
        Text(
            text = "Matching Categories",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(shortcuts, key = { it.id }) { shortcut ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onShortcutClick(shortcut.shopCategory, shortcut.subCategory) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = shortcut.displayLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeStickySearchEmptyState(
    query: String,
    onSuggestionClick: (String) -> Unit,
    onClearSearch: () -> Unit,
    onBrowseFullCatalog: () -> Unit,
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
            .testTag("home_sticky_search_empty")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "No matches for \"$query\"",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Try a shorter keyword or pick a popular everyday staple below.",
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HomeCrossCategorySearchEngine.trendingQueries.take(6)) { term ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, colorScheme.outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSuggestionClick(term) }
                    ) {
                        Text(
                            text = term,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onClearSearch,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colorScheme.primary)
                ) {
                    Text(
                        text = "Back to Home",
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Button(
                    onClick = onBrowseFullCatalog,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen)
                ) {
                    Text(
                        text = "Browse All",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
