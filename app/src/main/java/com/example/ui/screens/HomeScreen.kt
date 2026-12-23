package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BritanniaBrandCatalog
import com.example.data.local.DaburBrandCatalog
import com.example.data.local.HulBrandCatalog
import com.example.data.local.ItcBrandCatalog
import com.example.data.local.ManufacturerLogoRegistry
import com.example.data.local.PepsiCoBrandCatalog
import com.example.data.local.ShopCategoryTaxonomy
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Category
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.model.SavedAddress
import com.example.model.StoreConfig
import com.example.ui.components.ActiveOrderTrackingBanner
import com.example.ui.components.BrandVisualIcon
import com.example.ui.components.BrandsYouLoveRow
import com.example.ui.components.FeaturedManufacturerSpotlightOrder
import com.example.ui.components.HOME_FILTER_ALL_ID
import com.example.ui.components.ManufacturerConfettiMedallionCard
import com.example.ui.components.HomeActiveSearchTopRow
import com.example.ui.components.HomeCategoryFilterBar
import com.example.ui.components.HomeCategoryFilters
import com.example.ui.components.HomeCategorySplitBrowser
import com.example.ui.components.HomeCrossCategorySearchEngine
import com.example.ui.components.HomeFilteredCategoryHeader
import com.example.ui.components.HomeFilteredEmptyCard
import com.example.ui.components.HomeFilteredSubCategoryRow
import com.example.ui.components.HomeMainCategoryGroupBlock
import com.example.ui.components.HomeQrBarcodeScannerDialog
import com.example.ui.components.HomeShopByCategoryCatalog
import com.example.ui.components.HomeShopByCategoryEmptyCard
import com.example.ui.components.HomeShopByCategoryHeader
import com.example.ui.components.HomeSmartShoppingListSheet
import com.example.ui.components.HomeStickySearchBar
import com.example.ui.components.HomeStickySearchCategoryFacets
import com.example.ui.components.HomeStickySearchEmptyState
import com.example.ui.components.HomeStickySearchResultsHeader
import com.example.ui.components.HomeStickySearchSuggestionsStrip
import com.example.ui.components.HomeStickySearchTaxonomyShortcuts
import com.example.ui.components.HomeVoiceSearchPanel
import com.example.ui.components.PastOrdersCarouselSection
import com.example.ui.components.ProductCard
import com.example.ui.components.QrBarcodeLookupResult
import com.example.ui.components.QrBarcodeProductMatcher
import com.example.ui.components.QuickKartLogoBadge
import com.example.ui.components.CartOffersCashbackModal
import com.example.ui.components.HomeAiCommandCard
import com.example.ui.components.HomeCashbackOffersCard
import com.example.ui.components.ScrollToTopFab
import com.example.ui.components.activeDeliveryOrders
import com.example.ui.components.rememberGroceryVoiceSearchController
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class HeroBannerData(
    val title: String,
    val subtitle: String,
    val badge: String,
    val ctaText: String,
    val imageRes: Int,
    val categoryId: String
)

@Composable
fun HomeScreen(
    categories: List<Category>,
    brands: List<Brand>,
    activeAddress: SavedAddress?,
    storeConfig: StoreConfig,
    onAddressClick: () -> Unit,
    onSearchBarClick: () -> Unit,
    onFilterClick: () -> Unit,
    onAdminClick: () -> Unit,
    onAccountClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCategoryClick: (Category) -> Unit,
    onShopCategoryClick: (shopCategory: String, subCategory: String?) -> Unit,
    onBrandClick: (Brand) -> Unit,
    onSeeAllCategoriesClick: () -> Unit,
    onViewAllProducts: () -> Unit,
    modifier: Modifier = Modifier,
    userName: String = "Customer",
    savedCount: Int = 0,
    onSavedItemsClick: () -> Unit = onAccountClick,
    products: List<Product> = emptyList(),
    orders: List<OrderRecord> = emptyList(),
    cartItems: List<CartItem> = emptyList(),
    onProductClick: (Product) -> Unit = {},
    onAddClick: (Product) -> Unit = {},
    onIncrementClick: (Product) -> Unit = {},
    onDecrementClick: (Product) -> Unit = {},
    onAddBatchToCart: (List<Pair<Product, Int>>) -> Unit = { batch ->
        batch.forEach { (product, qty) -> repeat(qty) { onAddClick(product) } }
    },
    onSeeAllManufacturersClick: () -> Unit = onViewAllProducts,
    onSubBrandDirectClick: (brandId: String, subBrand: String) -> Unit = { _, _ -> },
    onCompanyAllProductsClick: (Brand) -> Unit = onBrandClick,
    onSearchProductQuery: (String) -> Unit = { onSearchBarClick() },
    notifyProductIds: Set<String> = emptySet(),
    onNotifyClick: (Product) -> Unit = {},
    onTrackOrderClick: (OrderRecord) -> Unit = { onOrdersClick() },
    onOpenShoppingListBuilder: (initialRawText: String?) -> Unit = {},
    onOpen3DStudio: () -> Unit = {},
    onOpenAiStudio: (tab: String, presetPrompt: String?) -> Unit = { _, _ -> },
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (Boolean) -> Unit = {},
    productsByBrandId: Map<String, List<Product>> = emptyMap(),
    savedProductIds: Set<String> = emptySet(),
    onSaveClick: ((Product) -> Unit)? = null,
    cartSubtotal: Double = 0.0,
    collectedCashbackOfferIds: Set<String> = emptySet(),
    onCollectCashbackOffer: (offerId: String, amount: Int) -> Unit = { _, _ -> }
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchFocusRequester = remember { FocusRequester() }

    var homeSearchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var selectedSearchCategoryFacet by rememberSaveable { mutableStateOf<String?>(null) }
    var showQrScanner by rememberSaveable { mutableStateOf(false) }
    var showCashbackOffersSheet by rememberSaveable { mutableStateOf(false) }
    var showShoppingListSheet by rememberSaveable { mutableStateOf(false) }
    var recentSearches by rememberSaveable(
        stateSaver = listSaver(
            save = { it },
            restore = { it }
        )
    ) { mutableStateOf(listOf<String>()) }
    var categoryQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryFilterId by rememberSaveable { mutableStateOf(HOME_FILTER_ALL_ID) }

    val recordRecentSearch: (String) -> Unit = { rawTerm ->
        val normalized = rawTerm.trim()
        if (normalized.length >= 2) {
            recentSearches = (listOf(normalized) + recentSearches.filterNot {
                it.equals(normalized, ignoreCase = true)
            }).take(6)
        }
    }

    val voiceSearchController = rememberGroceryVoiceSearchController(
        onPartialQuery = { partial ->
            homeSearchQuery = partial
        },
        onFinalQuery = { spokenQuery ->
            homeSearchQuery = spokenQuery
            recordRecentSearch(spokenQuery)
            isSearchFocused = false
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    )

    val categoryFilterOptions = remember(categories) {
        HomeCategoryFilters.buildOptions(categories)
    }
    val selectedCategoryOption = remember(categoryFilterOptions, selectedCategoryFilterId) {
        categoryFilterOptions.firstOrNull { it.id == selectedCategoryFilterId }
            ?: categoryFilterOptions.firstOrNull()
            ?: HomeCategoryFilters.buildOptions(emptyList()).first()
    }
    val filteredCategoryProducts = remember(products, selectedCategoryFilterId) {
        HomeCategoryFilters.filterProducts(products, selectedCategoryFilterId)
    }
    val filteredProductRows = remember(filteredCategoryProducts) {
        filteredCategoryProducts.chunked(2)
    }
    val cartQtyByProductId = remember(cartItems) {
        cartItems.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.quantity } }
    }
    val brandById = remember(brands) { brands.associateBy { it.id } }
    val categoryById = remember(categories) { categories.associateBy { it.id } }
    val activeOrders = remember(orders) { activeDeliveryOrders(orders) }
    val visibleShopCategoryGroups = remember(categoryQuery) {
        HomeShopByCategoryCatalog.buildVisibleGroups(categoryQuery)
    }

    val isSearchingProducts = homeSearchQuery.isNotBlank()
    val isSearchActive = isSearchFocused || isSearchingProducts || voiceSearchController.isListening
    val stickySearchResult = remember(homeSearchQuery, products, brandById, categoryById) {
        HomeCrossCategorySearchEngine.search(
            query = homeSearchQuery,
            products = products,
            brandsById = brandById,
            categoriesById = categoryById
        )
    }
    val visibleSearchProducts = remember(stickySearchResult, selectedSearchCategoryFacet, categoryById) {
        val facet = selectedSearchCategoryFacet
        if (facet == null) {
            stickySearchResult.products
        } else {
            stickySearchResult.products.filter { product ->
                HomeCrossCategorySearchEngine.resolveProductCategoryLabel(product, categoryById) == facet
            }
        }
    }
    val visibleSearchProductRows = remember(visibleSearchProducts) {
        visibleSearchProducts.chunked(2)
    }

    LaunchedEffect(homeSearchQuery) {
        selectedSearchCategoryFacet = null
        if (homeSearchQuery.isNotBlank()) {
            listState.scrollToItem(0)
        }
    }

    val exitStickySearch: () -> Unit = {
        voiceSearchController.onStopListening()
        voiceSearchController.onDismissNotice()
        homeSearchQuery = ""
        selectedSearchCategoryFacet = null
        isSearchFocused = false
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    val openQrScanner: () -> Unit = {
        voiceSearchController.onStopListening()
        focusManager.clearFocus()
        keyboardController?.hide()
        showQrScanner = true
    }

    BackHandler(enabled = drawerState.isOpen) {
        drawerScope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && isSearchActive) {
        exitStickySearch()
    }
    BackHandler(enabled = !drawerState.isOpen && !isSearchActive && selectedCategoryFilterId != HOME_FILTER_ALL_ID) {
        selectedCategoryFilterId = HOME_FILTER_ALL_ID
    }

    // Collapse top brand row when scrolled; keep Sticky Search Bar ALWAYS pinned at top of Home
    val showTopBrandRow by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 48
        }
    }
    val isHeaderScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12
        }
    }
    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }

    val banners = listOf(
        HeroBannerData(
            title = "Farm Fresh Harvest",
            subtitle = "Fresh daily staples & groceries at genuine MRP",
            badge = "10 MIN EXPRESS",
            ctaText = "SHOP NOW",
            imageRes = R.drawable.img_banner_fresh,
            categoryId = "cat_veg"
        ),
        HeroBannerData(
            title = "Morning Dairy & Bread",
            subtitle = "Chilled Amul milk, butter, paneer & hot wheat bread",
            badge = "FRESH DAILY",
            ctaText = "TRY NOW",
            imageRes = R.drawable.img_banner_dairy,
            categoryId = "cat_dairy"
        ),
        HeroBannerData(
            title = "Chai & Crunch Time",
            subtitle = "Assam tea, Haldiram's bhujia & roasted makhana",
            badge = "SNACK TIME",
            ctaText = "EXPLORE",
            imageRes = R.drawable.img_banner_snacks,
            categoryId = "cat_snacks"
        )
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerShape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp),
                modifier = Modifier.width(304.dp)
            ) {
                // Dark charcoal greeting header matching Screenshot 1
                Surface(
                    color = Color(0xFF424242),
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val displayFirst = userName.trim().ifBlank { "Customer" }.substringBefore(" ")
                    Text(
                        text = "Hello, $displayFirst",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    )
                }

                // Active Delivery Address + Edit pencil
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            drawerScope.launch { drawerState.close() }
                            onAddressClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Delivery Address",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = activeAddress?.let {
                            "${it.streetArea}, ${it.city}- ${it.pincode}"
                        } ?: "Select Delivery Address",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Change Address",
                        tint = QuickGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Delivery ETA strip
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Get it in ${storeConfig.etaMinutes} mins",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 6.dp)
                ) {
                    DrawerNavItem(
                        label = "Home",
                        icon = Icons.Outlined.Home,
                        onClick = { drawerScope.launch { drawerState.close() } }
                    )
                    DrawerNavItem(
                        label = "My Account",
                        icon = Icons.Outlined.AccountCircle,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onAccountClick()
                        }
                    )
                    DrawerNavItem(
                        label = "Metl AI Kitchen • Chef & Snap",
                        icon = Icons.Rounded.AutoAwesome,
                        showChevron = true,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onOpenAiStudio("chef", null)
                        }
                    )
                    DrawerNavItem(
                        label = if (savedCount > 0) "Saved For Later / My List ($savedCount)" else "Saved For Later / My List",
                        icon = Icons.Outlined.BookmarkBorder,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onSavedItemsClick()
                        }
                    )
                    DrawerNavItem(
                        label = "Shop By Category",
                        icon = Icons.Outlined.Category,
                        showChevron = true,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onSeeAllCategoriesClick()
                        }
                    )
                    DrawerNavItem(
                        label = "Shop By Manufacturer",
                        icon = Icons.Outlined.Storefront,
                        showChevron = true,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onSeeAllManufacturersClick()
                        }
                    )
                    DrawerNavItem(
                        label = "Explore All Products",
                        icon = Icons.Outlined.Inventory2,
                        showArrow = true,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onViewAllProducts()
                        }
                    )
                    DrawerNavItem(
                        label = "Cart Offers & Cashback",
                        icon = Icons.Outlined.LocalOffer,
                        showChevron = true,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            showCashbackOffersSheet = true
                        }
                    )
                    DrawerNavItem(
                        label = "My Orders",
                        icon = Icons.Outlined.ReceiptLong,
                        onClick = {
                            drawerScope.launch { drawerState.close() }
                            onOrdersClick()
                        }
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleDarkTheme(!isDarkTheme)
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("drawer_dark_mode_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = QuickGreen,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dark Mode",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isDarkTheme) "On • Night theme" else "Off • Crisp daylight",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleDarkTheme(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = QuickGreen
                            ),
                            modifier = Modifier.testTag("drawer_dark_mode_switch")
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    ListItem(
                        headlineContent = {
                            Text(
                                "Admin Panel",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                "Manage products, brands, orders & slots",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = QuickGreen
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .clickable {
                                drawerScope.launch { drawerState.close() }
                                onAdminClick()
                            }
                            .testTag("home_admin_button")
                    )
                }
            }
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // PINNED STICKY GREEN HEADER: Top brand row collapses smoothly on scroll; Sticky Search Bar ALWAYS stays anchored!
            val headerElevation by animateDpAsState(
                targetValue = if (isHeaderScrolled || isSearchActive) 6.dp else 4.dp,
                animationSpec = tween(180),
                label = "home_header_elevation"
            )
            Surface(
                color = QuickGreen,
                contentColor = Color.White,
                shadowElevation = headerElevation
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp)
                        .padding(top = 4.dp, bottom = 12.dp)
                ) {
                    AnimatedVisibility(
                        visible = showTopBrandRow && !isSearchActive,
                        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                IconButton(
                                    onClick = { drawerScope.launch { drawerState.open() } },
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .testTag("home_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Open Navigation Menu",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                QuickKartLogoBadge(
                                    compact = true,
                                    lightOnGreen = true,
                                    modifier = Modifier.align(Alignment.Center)
                                )

                                Row(
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleDarkTheme(!isDarkTheme)
                                        },
                                        modifier = Modifier.testTag("home_dark_mode_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                            contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onAccountClick,
                                        modifier = Modifier.testTag("home_account_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountCircle,
                                            contentDescription = "Account Profile",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }

                    // Delivery ETA + Address Row (collapses while actively typing in sticky search to maximize result space)
                    AnimatedVisibility(
                        visible = !isSearchActive,
                        enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(150)) + fadeOut(tween(100))
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onAddressClick)
                                    .padding(vertical = 3.dp)
                                    .testTag("home_address_selector"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocalShipping,
                                            contentDescription = "Delivery ETA",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Get it in ${storeConfig.etaMinutes} mins",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = activeAddress?.let {
                                            "${it.label} - ${it.houseFlat}, ${it.streetArea}, ${it.city}"
                                        } ?: "Select Delivery Address",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Surface(
                                    color = QuickGreenDark.copy(alpha = 0.72f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = "Change Address",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    // Active "Search Products" top bar with Back + QR Scanner icon (shown when searching)
                    AnimatedVisibility(
                        visible = isSearchActive,
                        enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(150)) + fadeOut(tween(100))
                    ) {
                        HomeActiveSearchTopRow(
                            onBackClick = exitStickySearch,
                            onQrScanClick = openQrScanner
                        )
                    }

                    // Always-Pinned Interactive Sticky Search Bar + Smart Shopping List Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeStickySearchBar(
                            query = homeSearchQuery,
                            onQueryChange = { updated -> homeSearchQuery = updated },
                            productCount = products.size,
                            isFocused = isSearchFocused,
                            isScrolled = isHeaderScrolled,
                            isVoiceListening = voiceSearchController.isListening,
                            onFocusChange = { focused -> isSearchFocused = focused },
                            onExitSearch = exitStickySearch,
                            onClearQuery = {
                                homeSearchQuery = ""
                                selectedSearchCategoryFacet = null
                            },
                            onSearchSubmit = {
                                recordRecentSearch(homeSearchQuery)
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            },
                            onVoiceSearchClick = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                voiceSearchController.onToggleMic()
                            },
                            onQrScanClick = openQrScanner,
                            onFilterClick = onFilterClick,
                            focusRequester = searchFocusRequester,
                            modifier = Modifier.weight(1f)
                        )

                        if (!isSearchActive) {
                            Surface(
                                onClick = {
                                    voiceSearchController.onStopListening()
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    showShoppingListSheet = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                shadowElevation = if (isHeaderScrolled) 4.dp else 2.dp,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_shopping_list_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EditNote,
                                        contentDescription = "Open Smart Shopping List",
                                        tint = QuickGreenDark,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    Text(
                                        text = "List",
                                        fontSize = 10.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuickGreenDark
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    voiceSearchController.onStopListening()
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onOpen3DStudio()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0E291E),
                                shadowElevation = if (isHeaderScrolled) 4.dp else 2.dp,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_3d_studio_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ViewInAr,
                                        contentDescription = "Open interactive 3D product studio",
                                        tint = Color(0xFF4ADE80),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "3D",
                                        fontSize = 10.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Voice Listening / Status Feedback Panel directly beneath the sticky bar
            HomeVoiceSearchPanel(controller = voiceSearchController)

            // Recent & Popular Search Discovery Panel when sticky search bar is focused with an empty query
            HomeStickySearchSuggestionsStrip(
                visible = isSearchFocused && !isSearchingProducts && !voiceSearchController.isListening,
                recentSearches = recentSearches,
                onSuggestionClick = { suggestion ->
                    homeSearchQuery = suggestion
                    recordRecentSearch(suggestion)
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                onClearRecentSearches = { recentSearches = emptyList() },
                onQrScanClick = openQrScanner,
                onBrowseFullCatalogClick = {
                    exitStickySearch()
                    onSearchBarClick()
                }
            )

            // Horizontal Scrollable Category Filter Bar pinned below header (hidden while viewing live cross-category search results)
            AnimatedVisibility(
                visible = !isSearchingProducts,
                enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(100))
            ) {
                HomeCategoryFilterBar(
                    options = categoryFilterOptions,
                    selectedFilterId = selectedCategoryFilterId,
                    onSelectFilter = { filterId ->
                        selectedCategoryFilterId = filterId
                        drawerScope.launch { listState.animateScrollToItem(0) }
                    },
                    onManufacturersClick = onSeeAllManufacturersClick
                )
            }

            // Scrollable Storefront / Blinkit-Style Split Category Browser / Live Cross-Category Search Results
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
            if (!isSearchingProducts && selectedCategoryFilterId != HOME_FILTER_ALL_ID) {
                HomeCategorySplitBrowser(
                    option = selectedCategoryOption,
                    categoryProducts = filteredCategoryProducts,
                    brandById = brandById,
                    cartQtyByProductId = cartQtyByProductId,
                    savedProductIds = savedProductIds,
                    etaMinutes = storeConfig.etaMinutes,
                    hasCartItems = cartItems.isNotEmpty(),
                    onClearFilter = { selectedCategoryFilterId = HOME_FILTER_ALL_ID },
                    onProductClick = onProductClick,
                    onAddClick = onAddClick,
                    onIncrementClick = onIncrementClick,
                    onDecrementClick = onDecrementClick,
                    onSaveClick = onSaveClick,
                    onSeeAllInCatalog = onShopCategoryClick,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_lazy_column"),
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = if (cartItems.isNotEmpty()) 96.dp else 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (isSearchingProducts) {
                    item(key = "home_sticky_search_header") {
                        HomeStickySearchResultsHeader(
                            query = stickySearchResult.query,
                            totalMatches = stickySearchResult.products.size,
                            categoryCount = stickySearchResult.categoryFacets.size,
                            onOpenFullCatalogSearch = {
                                val submitted = stickySearchResult.query
                                exitStickySearch()
                                onSearchProductQuery(submitted)
                            },
                            onClearSearch = exitStickySearch
                        )
                    }

                    if (stickySearchResult.matchedCategories.isNotEmpty()) {
                        item(key = "home_sticky_search_taxonomy") {
                            HomeStickySearchTaxonomyShortcuts(
                                shortcuts = stickySearchResult.matchedCategories,
                                onShortcutClick = { shopCategory, subCategory ->
                                    exitStickySearch()
                                    onShopCategoryClick(shopCategory, subCategory)
                                }
                            )
                        }
                    }

                    if (stickySearchResult.categoryFacets.size > 1) {
                        item(key = "home_sticky_search_facets") {
                            HomeStickySearchCategoryFacets(
                                facets = stickySearchResult.categoryFacets,
                                totalCount = stickySearchResult.products.size,
                                selectedCategory = selectedSearchCategoryFacet,
                                onSelectCategory = { facet -> selectedSearchCategoryFacet = facet }
                            )
                        }
                    }

                    if (visibleSearchProducts.isEmpty()) {
                        item(key = "home_sticky_search_empty") {
                            HomeStickySearchEmptyState(
                                query = stickySearchResult.query,
                                onSuggestionClick = { suggestion ->
                                    homeSearchQuery = suggestion
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                },
                                onClearSearch = exitStickySearch,
                                onBrowseFullCatalog = {
                                    val submitted = stickySearchResult.query
                                    exitStickySearch()
                                    onSearchProductQuery(submitted)
                                }
                            )
                        }
                    } else {
                        items(
                            items = visibleSearchProductRows,
                            key = { row -> "home_search_row_${row.first().id}" }
                        ) { rowProducts ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowProducts.forEach { product ->
                                    ProductCard(
                                        product = product,
                                        quantityInCart = cartQtyByProductId[product.id] ?: 0,
                                        isNotified = product.id in notifyProductIds,
                                        onProductClick = { onProductClick(product) },
                                        onAddClick = { onAddClick(product) },
                                        onIncrementClick = { onIncrementClick(product) },
                                        onDecrementClick = { onDecrementClick(product) },
                                        onNotifyClick = { onNotifyClick(product) },
                                        brand = brandById[product.brandId],
                                        isSaved = product.id in savedProductIds,
                                        onSaveClick = onSaveClick?.let { cb -> { cb(product) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowProducts.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }

                        item(key = "home_sticky_search_footer") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = exitStickySearch,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_search_back_home")
                                ) {
                                    Text(
                                        text = "Back to Home",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        val submitted = stickySearchResult.query
                                        exitStickySearch()
                                        onSearchProductQuery(submitted)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_search_footer_full_catalog")
                                ) {
                                    Text(
                                        text = "Sort & Filter →",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                } else if (selectedCategoryFilterId != HOME_FILTER_ALL_ID) {
                    item(key = "home_filtered_header") {
                        HomeFilteredCategoryHeader(
                            option = selectedCategoryOption,
                            resultCount = filteredCategoryProducts.size,
                            onClearFilter = { selectedCategoryFilterId = HOME_FILTER_ALL_ID }
                        )
                    }

                    item(key = "home_filtered_subcategories") {
                        HomeFilteredSubCategoryRow(
                            option = selectedCategoryOption,
                            onSubCategoryClick = { shopCategory, subCategory ->
                                onShopCategoryClick(shopCategory, subCategory)
                            }
                        )
                    }

                if (filteredCategoryProducts.isEmpty()) {
                    item(key = "home_filtered_empty") {
                        HomeFilteredEmptyCard(
                            categoryTitle = selectedCategoryOption.sectionTitle,
                            onShowAllClick = { selectedCategoryFilterId = HOME_FILTER_ALL_ID }
                        )
                    }
                } else {
                    items(
                        items = filteredProductRows,
                        key = { row -> "home_filtered_row_${row.first().id}" }
                    ) { rowProducts ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowProducts.forEach { product ->
                                ProductCard(
                                    product = product,
                                    quantityInCart = cartQtyByProductId[product.id] ?: 0,
                                    isNotified = product.id in notifyProductIds,
                                    onProductClick = { onProductClick(product) },
                                    onAddClick = { onAddClick(product) },
                                    onIncrementClick = { onIncrementClick(product) },
                                    onDecrementClick = { onDecrementClick(product) },
                                    onNotifyClick = { onNotifyClick(product) },
                                    brand = brandById[product.brandId],
                                    isSaved = product.id in savedProductIds,
                                    onSaveClick = onSaveClick?.let { cb -> { cb(product) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowProducts.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    item(key = "home_filtered_footer") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedCategoryFilterId = HOME_FILTER_ALL_ID },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_filtered_back_to_all")
                            ) {
                                Text(
                                    text = "Back to All Home",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            val shopTitle = selectedCategoryOption.shopCategoryTitle
                            val matchedCategory = selectedCategoryOption.catalogCategoryId?.let { catId ->
                                categories.firstOrNull { it.id == catId }
                            }
                            if (shopTitle != null || matchedCategory != null) {
                                OutlinedButton(
                                    onClick = {
                                        if (shopTitle != null) {
                                            onShopCategoryClick(shopTitle, null)
                                        } else if (matchedCategory != null) {
                                            onCategoryClick(matchedCategory)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_filtered_open_catalog")
                                ) {
                                    Text(
                                        text = "Sort & Filter →",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
            // Real-Time Active Delivery Tracker Banner (visible whenever an active delivery is in progress)
            if (activeOrders.isNotEmpty()) {
                item(key = "home_active_order_tracker") {
                    ActiveOrderTrackingBanner(
                        order = activeOrders.first(),
                        activeOrderCount = activeOrders.size,
                        onTrackClick = { onTrackOrderClick(activeOrders.first()) },
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }

            // Metl AI Kitchen Command Card (Chef Kits, Snap Fridge, Concierge, Party Plan)
            item(key = "home_ai_command_card") {
                HomeAiCommandCard(
                    onOpenAiStudio = onOpenAiStudio,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // Full-Width Sharp Hero Banner Pager + Indicator Dots
            item {
                val pagerState = rememberPagerState(pageCount = { banners.size })

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { pageIndex ->
                        val banner = banners[pageIndex]
                        val targetCat = categories.firstOrNull { it.id == banner.categoryId }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(174.dp)
                                .clickable {
                                    if (targetCat != null) onCategoryClick(targetCat) else onViewAllProducts()
                                }
                                .testTag("hero_banner_${banner.categoryId}"),
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 2.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = banner.imageRes),
                                    contentDescription = banner.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(0xCC0F172A),
                                                    Color(0x660F172A),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(16.dp)
                                        .width(210.dp)
                                ) {
                                    Surface(
                                        color = QuickAmber,
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Text(
                                            text = banner.badge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF111827),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = banner.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = banner.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 2
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        color = Color(0xFFDC2626),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = banner.ctaText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        banners.forEachIndexed { idx, _ ->
                            val isSelected = idx == pagerState.currentPage
                            val pillWidth by animateDpAsState(
                                targetValue = if (isSelected) 16.dp else 6.dp,
                                animationSpec = tween(220),
                                label = "banner_indicator_width"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(5.dp)
                                    .width(pillWidth)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.onBackground
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }
                }
            }

            // Cart Offers & Cashback Bar (Free delivery + ₹100 / ₹200 / ₹300 Collect offers)
            item(key = "home_cashback_offers_strip") {
                HomeCashbackOffersCard(
                    cartSubtotal = cartSubtotal,
                    freeDeliveryThreshold = storeConfig.freeDeliveryThreshold,
                    baseDeliveryFee = storeConfig.baseDeliveryFee,
                    collectedOfferIds = collectedCashbackOfferIds,
                    onOpenOffersClick = { showCashbackOffersSheet = true },
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // Extra B2B/Quick-Commerce Highlight Strip (Credit Cards, Instant UPI & High Margin Savings)
            item {
                Surface(
                    onClick = onViewAllProducts,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .testTag("home_promo_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Wholesale Margins + UPI & Cards",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Up to 26% retailer margin across top FMCG packs • Fast ${storeConfig.etaMinutes}-min dispatch",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            color = Color(0xFF1E3A8A),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CreditCard,
                                    contentDescription = "Digital payments accepted",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = QuickAmber,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            // "Based on your Past Orders" Horizontal Category Tab Bar + 2-Row Right-to-Left Product Shelf (above Shop by category)
            if (products.isNotEmpty()) {
                item(key = "past_orders_carousel_section") {
                    PastOrdersCarouselSection(
                        products = products,
                        brands = brands,
                        orders = orders,
                        cartItems = cartItems,
                        onProductClick = onProductClick,
                        onAddClick = onAddClick,
                        onIncrementClick = onIncrementClick,
                        onDecrementClick = onDecrementClick,
                        onAddBatchToCart = onAddBatchToCart,
                        onExploreSubCategory = onShopCategoryClick
                    )
                }
            }

            // BRANDS You Love row (Shop by Manufacturer removed from Home page only)
            item(key = "home_brands_you_love") {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    BrandsYouLoveRow(
                        onSubBrandDirectClick = onSubBrandDirectClick
                    )
                }
            }

            // Shop by category: All 16 Main Categories with Sub-Category Icon Grids (Blinkit-style)
            item(key = "home_shop_by_category_header") {
                HomeShopByCategoryHeader(
                    categoryQuery = categoryQuery,
                    onCategoryQueryChange = { categoryQuery = it },
                    onSeeAllCategoriesClick = onSeeAllCategoriesClick,
                    onShopCategoryClick = onShopCategoryClick,
                    onSearchProductQuery = onSearchProductQuery
                )
            }

            if (visibleShopCategoryGroups.isEmpty()) {
                item(key = "home_shop_by_category_empty") {
                    HomeShopByCategoryEmptyCard(
                        query = categoryQuery.trim(),
                        onSeeAllCategoriesClick = onSeeAllCategoriesClick
                    )
                }
            } else {
                items(
                    items = visibleShopCategoryGroups,
                    key = { "home_cat_group_${it.group.id}" }
                ) { groupEntry ->
                    HomeMainCategoryGroupBlock(
                        entry = groupEntry,
                        onShopCategoryClick = onShopCategoryClick
                    )
                }
            }

            // QuickKart Official Payment Safety & Transparency Notice Card (modeled cleanly after reference app)
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.5.dp, QuickGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = Color(0xFFDC2626),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Metl quick never asks for advance cash payments from customers or kirana partners.",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Pay securely in-app via UPI, Card, or Wallet — or Cash on Delivery only at verified doorstep handover.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            }
        }
            ScrollToTopFab(
                visible = showScrollToTop,
                onClick = { drawerScope.launch { listState.animateScrollToItem(0) } },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 16.dp,
                        bottom = if (cartItems.isNotEmpty()) 90.dp else 18.dp
                    )
            )
            }
        }
    }
    }

    if (showQrScanner) {
        HomeQrBarcodeScannerDialog(
            onCodeScanned = { rawCode ->
                showQrScanner = false
                when (val lookup = QrBarcodeProductMatcher.resolve(rawCode, products)) {
                    is QrBarcodeLookupResult.ExactProduct -> {
                        homeSearchQuery = lookup.product.name
                        recordRecentSearch(lookup.product.name)
                        isSearchFocused = false
                        onProductClick(lookup.product)
                    }

                    is QrBarcodeLookupResult.SearchQuery -> {
                        homeSearchQuery = lookup.query
                        recordRecentSearch(lookup.query)
                        isSearchFocused = false
                    }
                }
            },
            onDismiss = { showQrScanner = false }
        )
    }

    if (showShoppingListSheet) {
        HomeSmartShoppingListSheet(
            products = products,
            brandsById = brandById,
            categoriesById = categoryById,
            onAddBatchToCart = onAddBatchToCart,
            onSearchUnmatchedQuery = { unmatchedQuery ->
                homeSearchQuery = unmatchedQuery
                recordRecentSearch(unmatchedQuery)
            },
            onDismiss = { showShoppingListSheet = false },
            onOpenWriteListPage = { initialRawText ->
                showShoppingListSheet = false
                onOpenShoppingListBuilder(initialRawText)
            }
        )
    }

    if (showCashbackOffersSheet) {
        CartOffersCashbackModal(
            cartSubtotal = cartSubtotal,
            freeDeliveryThreshold = storeConfig.freeDeliveryThreshold,
            baseDeliveryFee = storeConfig.baseDeliveryFee,
            collectedOfferIds = collectedCashbackOfferIds,
            onCollectOffer = onCollectCashbackOffer,
            onDismiss = { showCashbackOffersSheet = false }
        )
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    showChevron: Boolean = false,
    showArrow: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = QuickGreen,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        } else if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    actionTestTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        TextButton(
            onClick = onActionClick,
            modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
