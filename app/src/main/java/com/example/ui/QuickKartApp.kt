package com.example.ui

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.example.ui.components.SlideNavEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ShopCategoryTaxonomy
import com.example.data.remote.SupportChatRepository
import com.example.model.Product
import com.example.model.SavedAddress
import com.example.model.SupportTicketStatus
import com.example.ui.components.FilterSortBottomSheet
import com.example.ui.components.SmartShoppingListParser
import com.example.ui.components.FloatingMiniCartButton
import com.example.ui.components.HomeCategoryFilterOption
import com.example.ui.components.HomeCategoryFilters
import com.example.ui.components.SelectDeliveryLocationModal
import com.example.ui.components.ServiceHubBrandedHeader
import com.example.ui.components.ServiceHubShellScreen
import com.example.ui.components.ServiceHubVertical
import com.example.ui.b2b.business.MyBusinessScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.BrandProductsScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ManufacturerBrandsScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.components.SmartShoppingListMatcher
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.Product3DStudioScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductListScreen
import com.example.ui.screens.ShopByCategoryScreen
import com.example.ui.screens.ShopByManufacturerScreen
import com.example.ui.screens.ShopCategorySplitScreen
import com.example.ui.screens.ShoppingListBuilderScreen
import com.example.ui.screens.ShoppingListResultsScreen
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickMuted
import com.example.util.FormatUtils
import com.example.util.SmartCatalogSearchEngine
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.QuickKartViewModel
import kotlinx.coroutines.flow.collectLatest

object QuickKartRoutes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val MANUFACTURERS = "manufacturers"
    const val CATALOG = "catalog"
    const val ORDERS = "orders"
    const val PRINT = "print"
    const val SERVICE_HUB = "service_hub/{serviceId}"
    const val ORDER_DETAIL = "order/{orderId}"
    const val CART = "cart"
    const val ACCOUNT = "account"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val MANUFACTURER_BRANDS = "manufacturer/{brandId}"
    const val BRAND_PRODUCTS = "brand_products/{brandId}/{subBrand}"
    const val SUBCATEGORY_PRODUCTS = "subcategory_products/{shopCategory}/{subCategory}"
    const val CHECKOUT = "checkout"
    const val ADMIN = "admin"
    const val SHOPPING_LIST_WRITE = "shopping_list_write"
    const val SHOPPING_LIST_RESULTS = "shopping_list_results"
    const val STUDIO_3D = "studio_3d/{mode}/{productId}"
    const val AI_STUDIO = "ai_studio/{initialTab}"
    const val B2B_MY_BUSINESS = "b2b_my_business"

    fun serviceHub(serviceId: String) = "service_hub/${Uri.encode(serviceId)}"
    fun orderDetail(orderId: String) = "order/${Uri.encode(orderId)}"
    fun productDetail(productId: String) = "product/${Uri.encode(productId)}"
    fun manufacturerBrands(brandId: String) = "manufacturer/${Uri.encode(brandId)}"
    fun brandProducts(brandId: String, subBrand: String?): String {
        val encodedBrand = Uri.encode(brandId)
        val encoded = if (subBrand.isNullOrBlank()) "__ALL__" else Uri.encode(subBrand)
        return "brand_products/$encodedBrand/$encoded"
    }
    fun subCategoryProducts(shopCategory: String, subCategory: String?): String {
        val encodedCat = Uri.encode(shopCategory)
        val encodedSub = if (subCategory.isNullOrBlank()) "__ALL__" else Uri.encode(subCategory)
        return "subcategory_products/$encodedCat/$encodedSub"
    }
    fun studio3D(mode: String = "showcase", productId: String = "__ALL__"): String {
        return "studio_3d/${Uri.encode(mode)}/${Uri.encode(productId)}"
    }
    fun aiStudio(tab: String = "chef"): String {
        return "ai_studio/${Uri.encode(tab)}"
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickKartApp(
    viewModel: QuickKartViewModel,
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (Boolean) -> Unit = {}
) {
    val isReady by viewModel.isReady.collectAsStateWithLifecycle()
    val initError by viewModel.initError.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val brands by viewModel.brands.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val productsByBrandId by viewModel.productsByBrandId.collectAsStateWithLifecycle()
    val skuCountByShopCategory by viewModel.skuCountByShopCategory.collectAsStateWithLifecycle()
    val skuCountBySubCategory by viewModel.skuCountBySubCategory.collectAsStateWithLifecycle()
    val searchSuggestions by viewModel.searchSuggestions.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val availablePackSizes by viewModel.availablePackSizes.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()
    val checkoutSummary by viewModel.checkoutSummary.collectAsStateWithLifecycle()
    val isBuyNowMode by viewModel.isBuyNowMode.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val deliverySlots by viewModel.deliverySlots.collectAsStateWithLifecycle()
    val storeConfig by viewModel.storeConfig.collectAsStateWithLifecycle()
    val notifyProductIds by viewModel.notifyProductIds.collectAsStateWithLifecycle()
    val savedProductIds by viewModel.savedProductIds.collectAsStateWithLifecycle()
    val isProcessingOrder by viewModel.isProcessingOrder.collectAsStateWithLifecycle()
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()
    val lastRemovedCartItem by viewModel.lastRemovedCartItem.collectAsStateWithLifecycle()
    val shoppingListDraftItems by viewModel.shoppingListDraftItems.collectAsStateWithLifecycle()
    val collectedCashbackOfferIds by viewModel.collectedCashbackOfferIds.collectAsStateWithLifecycle()

    val aiViewModel: AiAssistantViewModel = viewModel()
    val aiChefState by aiViewModel.chefState.collectAsStateWithLifecycle()
    val aiVisionState by aiViewModel.visionState.collectAsStateWithLifecycle()
    val aiCartDoctorState by aiViewModel.cartDoctorState.collectAsStateWithLifecycle()
    val aiProductInsightState by aiViewModel.productInsightState.collectAsStateWithLifecycle()
    val aiChatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiChatSending by aiViewModel.isChatSending.collectAsStateWithLifecycle()
    var pendingAiPresetPrompt by remember { mutableStateOf<String?>(null) }

    val appContext = LocalContext.current
    val supportRepo = remember(appContext) { SupportChatRepository(appContext) }
    val supportTickets by supportRepo.tickets.collectAsStateWithLifecycle()
    val supportStaffRoster by supportRepo.staffRoster.collectAsStateWithLifecycle()
    val activeSupportTicket = remember(supportTickets) {
        supportTickets.firstOrNull { it.status != SupportTicketStatus.RESOLVED }
    }
    val openSupportCount = remember(supportTickets) {
        supportTickets.count { it.status != SupportTicketStatus.RESOLVED }
    }
    val onlineStaffCount = remember(supportStaffRoster) {
        supportStaffRoster.count { it.isOnline }
    }
    LaunchedEffect(userProfile.name) {
        aiViewModel.syncCustomerName(userProfile.name)
    }

    val cartBadgeScale = remember { Animatable(1f) }
    LaunchedEffect(cartSummary.totalCount) {
        if (cartSummary.totalCount > 0) {
            cartBadgeScale.snapTo(1.28f)
            cartBadgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showAddressPickerSheet by remember { mutableStateOf(false) }
    var openOrdersHistorySignal by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (!isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = QuickGreen)
        }
        return
    }

    if (initError != null && products.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Couldn't load Metl quick catalog",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = initError ?: "A local storage error occurred while loading the store.",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickMuted
                    )
                    Button(
                        onClick = viewModel::retryInit,
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("retry_init_button")
                    ) {
                        Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    if (!userProfile.isLoggedIn) {
        LoginScreen(
            onVerifyOtp = { phone, otp, onError ->
                viewModel.verifyOtp(
                    phone = phone,
                    otp = otp,
                    onSuccess = { },
                    onError = onError
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomTabs = listOf(
        BottomNavTab(QuickKartRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
        BottomNavTab(QuickKartRoutes.CATEGORIES, "Categories", Icons.Rounded.Category, Icons.Outlined.Category),
        BottomNavTab(QuickKartRoutes.PRINT, "Print", Icons.Rounded.Print, Icons.Outlined.Print),
        BottomNavTab(QuickKartRoutes.CART, "Cart", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
        BottomNavTab(QuickKartRoutes.ACCOUNT, "Account", Icons.Rounded.Person, Icons.Outlined.Person)
    )

    val showBottomBar = currentRoute in setOf(
        QuickKartRoutes.HOME,
        QuickKartRoutes.CATEGORIES,
        QuickKartRoutes.MANUFACTURERS,
        QuickKartRoutes.CATALOG,
        QuickKartRoutes.MANUFACTURER_BRANDS,
        QuickKartRoutes.BRAND_PRODUCTS,
        QuickKartRoutes.ORDERS,
        QuickKartRoutes.CART,
        QuickKartRoutes.ACCOUNT
    )

    val showFloatingCartBanner = currentRoute != null && currentRoute !in setOf(
        QuickKartRoutes.CART,
        QuickKartRoutes.CHECKOUT,
        QuickKartRoutes.ADMIN,
        QuickKartRoutes.SHOPPING_LIST_WRITE,
        QuickKartRoutes.STUDIO_3D,
        QuickKartRoutes.AI_STUDIO,
        QuickKartRoutes.PRINT,
        QuickKartRoutes.SERVICE_HUB,
        QuickKartRoutes.B2B_MY_BUSINESS
    ) && cartSummary.totalCount > 0

    val activeAddress: SavedAddress? = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()

    fun navigateTopTab(route: String) {
        if (route == QuickKartRoutes.HOME) {
            val popped = navController.popBackStack(QuickKartRoutes.HOME, inclusive = false)
            if (!popped && currentRoute != QuickKartRoutes.HOME) {
                navController.navigate(QuickKartRoutes.HOME) {
                    launchSingleTop = true
                }
            }
            return
        }
        navController.navigate(route) {
            popUpTo(QuickKartRoutes.HOME) { saveState = false }
            launchSingleTop = true
        }
    }

    fun openFastCheckout() {
        viewModel.clearBuyNowMode()
        viewModel.clearLastPlacedOrder()
        navController.navigate(QuickKartRoutes.CHECKOUT) {
            launchSingleTop = true
        }
    }

    fun buyNowAndCheckout(prod: Product, vid: String) {
        viewModel.prepareBuyNowCheckout(prod, vid) {
            navController.navigate(QuickKartRoutes.CHECKOUT) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showFloatingCartBanner) 72.dp else 0.dp)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(durationMillis = 280, easing = SlideNavEasing)
                ) + fadeIn(animationSpec = tween(180)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(durationMillis = 220, easing = SlideNavEasing)
                ) + fadeOut(animationSpec = tween(150))
            ) {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.8.dp)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route ||
                                (tab.route == QuickKartRoutes.CATEGORIES && (currentRoute == QuickKartRoutes.CATALOG || currentRoute == QuickKartRoutes.SUBCATEGORY_PRODUCTS))
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (tab.route == QuickKartRoutes.CATEGORIES) {
                                        viewModel.resetFiltersCompletely()
                                    }
                                    navigateTopTab(tab.route)
                                },
                                icon = {
                                    if (tab.route == QuickKartRoutes.CART && cartSummary.totalCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = QuickGreen,
                                                    contentColor = Color.White,
                                                    modifier = Modifier.scale(cartBadgeScale.value)
                                                ) {
                                                    Text("${cartSummary.totalCount}")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = QuickGreen,
                                    selectedTextColor = QuickGreen,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val standardScreenModifier = Modifier
            .fillMaxSize()
            .background(QuickGreen)
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.background)

        val topLevelTabRoutes = remember {
            setOf(
                QuickKartRoutes.HOME,
                QuickKartRoutes.CATEGORIES,
                QuickKartRoutes.ORDERS,
                QuickKartRoutes.CART,
                QuickKartRoutes.ACCOUNT
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = QuickKartRoutes.HOME,
            enterTransition = {
                val fromTop = initialState.destination.route in topLevelTabRoutes
                val toTop = targetState.destination.route in topLevelTabRoutes
                if (fromTop && toTop) {
                    fadeIn(animationSpec = tween(180, easing = SlideNavEasing))
                } else {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(durationMillis = 340, easing = SlideNavEasing)
                    )
                }
            },
            exitTransition = {
                val fromTop = initialState.destination.route in topLevelTabRoutes
                val toTop = targetState.destination.route in topLevelTabRoutes
                if (fromTop && toTop) {
                    fadeOut(animationSpec = tween(150, easing = SlideNavEasing))
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> -(fullWidth / 4) },
                        animationSpec = tween(durationMillis = 340, easing = SlideNavEasing)
                    ) + fadeOut(
                        targetAlpha = 0.86f,
                        animationSpec = tween(durationMillis = 340, easing = SlideNavEasing)
                    )
                }
            },
            popEnterTransition = {
                val fromTop = initialState.destination.route in topLevelTabRoutes
                val toTop = targetState.destination.route in topLevelTabRoutes
                if (fromTop && toTop) {
                    fadeIn(animationSpec = tween(180, easing = SlideNavEasing))
                } else {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> -(fullWidth / 4) },
                        animationSpec = tween(durationMillis = 320, easing = SlideNavEasing)
                    ) + fadeIn(
                        initialAlpha = 0.86f,
                        animationSpec = tween(durationMillis = 320, easing = SlideNavEasing)
                    )
                }
            },
            popExitTransition = {
                val fromTop = initialState.destination.route in topLevelTabRoutes
                val toTop = targetState.destination.route in topLevelTabRoutes
                if (fromTop && toTop) {
                    fadeOut(animationSpec = tween(150, easing = SlideNavEasing))
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(durationMillis = 320, easing = SlideNavEasing)
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(QuickKartRoutes.HOME) {
                HomeScreen(
                    categories = categories,
                    brands = brands,
                    activeAddress = activeAddress,
                    storeConfig = storeConfig,
                    onAddressClick = { showAddressPickerSheet = true },
                    onSearchBarClick = {
                        viewModel.resetFiltersCompletely()
                        navController.navigate(QuickKartRoutes.CATALOG)
                    },
                    onFilterClick = {
                        navController.navigate(QuickKartRoutes.CATALOG)
                        showFilterSheet = true
                    },
                    onAdminClick = { navController.navigate(QuickKartRoutes.ADMIN) },
                    onAccountClick = { navigateTopTab(QuickKartRoutes.ACCOUNT) },
                    onOrdersClick = { navigateTopTab(QuickKartRoutes.ORDERS) },
                    onCategoryClick = { cat ->
                        viewModel.selectCategoryFilter(cat.id)
                        navController.navigate(QuickKartRoutes.CATALOG)
                    },
                    onShopCategoryClick = { shopCategory, subCategory ->
                        viewModel.selectShopCategoryFilter(shopCategory, subCategory)
                        navController.navigate(QuickKartRoutes.subCategoryProducts(shopCategory, subCategory))
                    },
                    onBrandClick = { brand ->
                        navController.navigate(QuickKartRoutes.manufacturerBrands(brand.id))
                    },
                    onSeeAllCategoriesClick = { navigateTopTab(QuickKartRoutes.CATEGORIES) },
                    onViewAllProducts = {
                        viewModel.resetFiltersCompletely()
                        navController.navigate(QuickKartRoutes.CATALOG)
                    },
                    userName = userProfile.name,
                    savedCount = savedProductIds.size,
                    onSavedItemsClick = { navigateTopTab(QuickKartRoutes.ACCOUNT) },
                    products = products,
                    orders = orders,
                    cartItems = cartItems,
                    onProductClick = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onAddClick = { prod -> viewModel.addOrIncrementCart(prod) },
                    onIncrementClick = { prod -> viewModel.addOrIncrementCart(prod) },
                    onDecrementClick = { prod -> viewModel.decrementCart(prod.id, prod.defaultVariant.id) },
                    onAddBatchToCart = { batch -> viewModel.addBatchToCart(batch) },
                    notifyProductIds = notifyProductIds,
                    onNotifyClick = { prod -> viewModel.toggleNotifyMe(prod.id, prod.name) },
                    onSeeAllManufacturersClick = { navController.navigate(QuickKartRoutes.MANUFACTURERS) },
                    onSubBrandDirectClick = { brandId, subBrand ->
                        viewModel.selectSubBrandFilter(brandId, subBrand)
                        navController.navigate(QuickKartRoutes.brandProducts(brandId, subBrand))
                    },
                    onCompanyAllProductsClick = { brand ->
                        viewModel.selectSubBrandFilter(brand.id, null)
                        navController.navigate(QuickKartRoutes.brandProducts(brand.id, null))
                    },
                    onSearchProductQuery = { query ->
                        viewModel.resetFiltersCompletely()
                        viewModel.updateSearchQuery(query)
                        navController.navigate(QuickKartRoutes.CATALOG)
                    },
                    onTrackOrderClick = { activeOrder ->
                        navController.navigate(QuickKartRoutes.orderDetail(activeOrder.id))
                    },
                    onOpenShoppingListBuilder = { initialRawText ->
                        if (!initialRawText.isNullOrBlank()) {
                            viewModel.replaceShoppingListFromRawText(initialRawText)
                        }
                        navController.navigate(QuickKartRoutes.SHOPPING_LIST_WRITE) {
                            launchSingleTop = true
                        }
                    },
                    onOpen3DStudio = {
                        navController.navigate(QuickKartRoutes.studio3D(mode = "showcase")) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAiStudio = { tab, presetPrompt ->
                        pendingAiPresetPrompt = presetPrompt
                        navController.navigate(QuickKartRoutes.aiStudio(tab)) {
                            launchSingleTop = true
                        }
                    },
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    productsByBrandId = productsByBrandId,
                    savedProductIds = savedProductIds,
                    onSaveClick = { prod -> viewModel.toggleSaveForLater(prod.id, prod.name) },
                    cartSubtotal = cartSummary.itemTotal,
                    collectedCashbackOfferIds = collectedCashbackOfferIds,
                    onCollectCashbackOffer = { offerId, amount ->
                        viewModel.collectCashbackOffer(offerId, amount)
                    },
                    onOpenServiceHub = { vertical ->
                        if (vertical == ServiceHubVertical.PRINT) {
                            navigateTopTab(QuickKartRoutes.PRINT)
                        } else {
                            navController.navigate(QuickKartRoutes.serviceHub(vertical.id)) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(QuickKartRoutes.MANUFACTURERS) {
                ShopByManufacturerScreen(
                    brands = brands,
                    products = products,
                    onBackClick = { navController.popBackStack() },
                    onManufacturerClick = { brand ->
                        navController.navigate(QuickKartRoutes.manufacturerBrands(brand.id))
                    },
                    onViewCompanyAllProducts = { brand ->
                        viewModel.selectSubBrandFilter(brand.id, null)
                        navController.navigate(QuickKartRoutes.brandProducts(brand.id, null))
                    },
                    onSubBrandClick = { brandId, subBrandName ->
                        viewModel.selectSubBrandFilter(brandId, subBrandName)
                        navController.navigate(QuickKartRoutes.brandProducts(brandId, subBrandName))
                    },
                    onProductClick = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    cartItems = cartItems,
                    onAddClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                    onIncrementClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                    onDecrementClick = { prod, vid -> viewModel.decrementCart(prod.id, vid) },
                    onBuyNowCheckout = ::buyNowAndCheckout,
                    onCheckoutClick = ::openFastCheckout
                )
            }

            composable(QuickKartRoutes.CATEGORIES) {
                ShopByCategoryScreen(
                    totalProductCount = products.size,
                    onBackClick = { navigateTopTab(QuickKartRoutes.HOME) },
                    onSearchSubmit = { query ->
                        viewModel.resetFiltersCompletely()
                        viewModel.updateSearchQuery(query)
                        navController.navigate(QuickKartRoutes.CATALOG)
                    },
                    onSelectCategoryAll = { group ->
                        viewModel.selectShopCategoryFilter(group.title, null)
                        navController.navigate(QuickKartRoutes.subCategoryProducts(group.title, null))
                    },
                    onSelectSubCategory = { group, subName ->
                        viewModel.selectShopCategoryFilter(group.title, subName)
                        navController.navigate(QuickKartRoutes.subCategoryProducts(group.title, subName))
                    },
                    skuCountByShopCategory = skuCountByShopCategory,
                    skuCountBySubCategory = skuCountBySubCategory
                )
            }

            composable(QuickKartRoutes.CATALOG) {
                val selectedCat = categories.firstOrNull { it.id == filterState.categoryId }
                val selectedBrand = brands.firstOrNull { it.id == filterState.brandId }
                val dynamicTitle = selectedCat?.name ?: selectedBrand?.name ?: "Explore Products"
                ProductListScreen(
                    title = dynamicTitle,
                    showBackButton = true,
                    categories = categories,
                    brands = brands,
                    filteredProducts = filteredProducts,
                    filterState = filterState,
                    cartItems = cartItems,
                    notifyProductIds = notifyProductIds,
                    onBackClick = { navController.popBackStack() },
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategorySelect = viewModel::selectCategoryFilter,
                    onBrandSelect = viewModel::selectBrandFilter,
                    onOpenFilterSheet = { showFilterSheet = true },
                    onResetFilters = viewModel::resetFiltersCompletely,
                    onProductClick = { prod -> navController.navigate(QuickKartRoutes.productDetail(prod.id)) },
                    onAddClick = { prod -> viewModel.addOrIncrementCart(prod) },
                    onIncrementClick = { prod -> viewModel.addOrIncrementCart(prod) },
                    onDecrementClick = { prod -> viewModel.decrementCart(prod.id, prod.defaultVariant.id) },
                    onNotifyClick = { prod -> viewModel.toggleNotifyMe(prod.id, prod.name) },
                    searchSuggestions = searchSuggestions,
                    savedProductIds = savedProductIds,
                    onSaveClick = { prod -> viewModel.toggleSaveForLater(prod.id, prod.name) },
                    modifier = standardScreenModifier
                )
            }

            composable(
                route = QuickKartRoutes.MANUFACTURER_BRANDS,
                arguments = listOf(navArgument("brandId") { type = NavType.StringType })
            ) { entry ->
                val brandId = entry.arguments?.getString("brandId").orEmpty()
                val manufacturer = brands.firstOrNull { it.id == brandId }
                if (manufacturer == null) {
                    Box(standardScreenModifier, contentAlignment = Alignment.Center) {
                        Text("Manufacturer not found")
                    }
                } else {
                    val mfgProducts = productsByBrandId[brandId].orEmpty()
                    ManufacturerBrandsScreen(
                        manufacturer = manufacturer,
                        productsForManufacturer = mfgProducts,
                        cartItems = cartItems,
                        notifyProductIds = notifyProductIds,
                        onBackClick = { navController.popBackStack() },
                        onSearchClick = {
                            viewModel.selectBrandFilter(brandId)
                            navController.navigate(QuickKartRoutes.CATALOG)
                        },
                        onSubBrandClick = { subEntry ->
                            val targetSub = if (
                                subEntry.name == manufacturer.name &&
                                mfgProducts.none { it.subBrand == subEntry.name }
                            ) {
                                null
                            } else {
                                subEntry.name
                            }
                            viewModel.selectSubBrandFilter(brandId, targetSub)
                            navController.navigate(QuickKartRoutes.brandProducts(brandId, targetSub))
                        },
                        onViewAllManufacturerProducts = {
                            viewModel.selectSubBrandFilter(brandId, null)
                            navController.navigate(QuickKartRoutes.brandProducts(brandId, null))
                        },
                        onProductClick = { prod ->
                            navController.navigate(QuickKartRoutes.productDetail(prod.id))
                        },
                        onAddClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                        onIncrementClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                        onDecrementClick = { prod, vid -> viewModel.decrementCart(prod.id, vid) },
                        onNotifyClick = { prod -> viewModel.toggleNotifyMe(prod.id, prod.name) },
                        allBrands = brands,
                        allProducts = products,
                        onSwitchManufacturer = { nextBrand ->
                            navController.navigate(QuickKartRoutes.manufacturerBrands(nextBrand.id)) {
                                popUpTo(QuickKartRoutes.MANUFACTURER_BRANDS) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onBuyNowCheckout = ::buyNowAndCheckout,
                        onOpenDirectoryClick = {
                            navController.navigate(QuickKartRoutes.MANUFACTURERS) {
                                launchSingleTop = true
                            }
                        },
                        savedProductIds = savedProductIds,
                        etaMinutes = storeConfig.etaMinutes,
                        onSaveClick = { prod -> viewModel.toggleSaveForLater(prod.id, prod.name) },
                        modifier = standardScreenModifier
                    )
                }
            }

            composable(
                route = QuickKartRoutes.BRAND_PRODUCTS,
                arguments = listOf(
                    navArgument("brandId") { type = NavType.StringType },
                    navArgument("subBrand") { type = NavType.StringType }
                )
            ) { entry ->
                val brandId = entry.arguments?.getString("brandId").orEmpty()
                val rawSubBrand = entry.arguments?.getString("subBrand").orEmpty()
                val subBrand = if (rawSubBrand == "__ALL__") null else rawSubBrand
                val manufacturer = brands.firstOrNull { it.id == brandId }
                val title = subBrand ?: manufacturer?.name ?: "Products"

                val allSubBrandProducts = remember(productsByBrandId, brandId, subBrand) {
                    val forBrand = productsByBrandId[brandId].orEmpty()
                    if (subBrand == null) forBrand else forBrand.filter { it.subBrand == subBrand }
                }
                val displayedProducts = if (
                    filterState.brandId == brandId && filterState.subBrand == subBrand
                ) {
                    filteredProducts
                } else {
                    allSubBrandProducts
                }

                BrandProductsScreen(
                    title = title,
                    categories = categories,
                    allSubBrandProducts = allSubBrandProducts,
                    products = displayedProducts,
                    filterState = filterState,
                    cartItems = cartItems,
                    notifyProductIds = notifyProductIds,
                    etaMinutes = storeConfig.etaMinutes,
                    onBackClick = { navController.popBackStack() },
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategoryChipClick = viewModel::setCategoryWithinCurrentFilter,
                    onOpenFilterSheet = { showFilterSheet = true },
                    onProductClick = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onAddClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                    onIncrementClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                    onDecrementClick = { prod, vid -> viewModel.decrementCart(prod.id, vid) },
                    onNotifyClick = { prod -> viewModel.toggleNotifyMe(prod.id, prod.name) },
                    brands = brands,
                    onBuyNowCheckout = ::buyNowAndCheckout,
                    modifier = standardScreenModifier
                )
            }

            composable(
                route = QuickKartRoutes.SUBCATEGORY_PRODUCTS,
                arguments = listOf(
                    navArgument("shopCategory") { type = NavType.StringType },
                    navArgument("subCategory") { type = NavType.StringType }
                )
            ) { entry ->
                val shopCategory = entry.arguments?.getString("shopCategory").orEmpty()
                val rawSubCategory = entry.arguments?.getString("subCategory").orEmpty()
                val initialSub = if (rawSubCategory == "__ALL__") null else rawSubCategory

                val matchedOption = remember(shopCategory) {
                    HomeCategoryFilters.defaultOptions.firstOrNull { opt ->
                        opt.shopCategoryTitle.equals(shopCategory, ignoreCase = true) ||
                            opt.sectionTitle.equals(shopCategory, ignoreCase = true)
                    } ?: HomeCategoryFilterOption(
                        id = ShopCategoryTaxonomy.findByTitle(shopCategory)?.id ?: shopCategory,
                        chipLabel = shopCategory,
                        sectionTitle = shopCategory,
                        icon = Icons.Rounded.Category,
                        accentColor = QuickGreen,
                        shopCategoryTitle = shopCategory
                    )
                }

                val categoryProducts = remember(products, matchedOption, shopCategory) {
                    val filtered = HomeCategoryFilters.filterProducts(products, matchedOption.id)
                    if (filtered.isNotEmpty()) filtered
                    else products.filter { it.shopCategory.equals(shopCategory, ignoreCase = true) }
                }

                ShopCategorySplitScreen(
                    option = matchedOption,
                    initialSubCategory = initialSub,
                    categoryProducts = categoryProducts,
                    brands = brands,
                    cartItems = cartItems,
                    savedProductIds = savedProductIds,
                    etaMinutes = storeConfig.etaMinutes,
                    onBackClick = { navController.popBackStack() },
                    onProductClick = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onAddClick = { prod -> viewModel.addOrIncrementCart(prod, prod.defaultVariant.id) },
                    onIncrementClick = { prod -> viewModel.addOrIncrementCart(prod, prod.defaultVariant.id) },
                    onDecrementClick = { prod -> viewModel.decrementCart(prod.id, prod.defaultVariant.id) },
                    onSaveClick = { prod -> viewModel.toggleSaveForLater(prod.id, prod.name) },
                    onAddVariantClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                    onIncrementVariantClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                    onDecrementVariantClick = { prod, vid -> viewModel.decrementCart(prod.id, vid) },
                    totalCartCount = cartSummary.totalCount,
                    onCartClick = { navigateTopTab(QuickKartRoutes.CART) },
                    onAccountClick = { navigateTopTab(QuickKartRoutes.ACCOUNT) },
                    modifier = standardScreenModifier
                )
            }

            composable(
                route = QuickKartRoutes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { entry ->
                val productId = entry.arguments?.getString("productId")
                val product = products.firstOrNull { it.id == productId }
                if (product == null) {
                    Box(standardScreenModifier, contentAlignment = Alignment.Center) {
                        Text("Product not found")
                    }
                } else {
                    val productBrand = brands.firstOrNull { it.id == product.brandId }
                    val sameSubBrandCount = remember(products, product.brandId, product.subBrand) {
                        if (product.subBrand.isBlank()) 0
                        else products.count { it.brandId == product.brandId && it.subBrand == product.subBrand }
                    }
                    val targetSubBrand = if (sameSubBrandCount > 1) product.subBrand else null
                    val seeMoreBrandLabel = targetSubBrand
                        ?: productBrand?.name
                        ?: product.subBrand.ifBlank { "Brand" }

                    val similarProducts = remember(product.id, products) {
                        SmartCatalogSearchEngine.findSimilarProducts(
                            target = product,
                            allProducts = products,
                            limit = 8
                        )
                    }

                    ProductDetailScreen(
                        product = product,
                        brand = productBrand,
                        category = categories.firstOrNull { it.id == product.categoryId },
                        cartItems = cartItems,
                        totalCartCount = cartSummary.totalCount,
                        isNotified = product.id in notifyProductIds,
                        isSaved = product.id in savedProductIds,
                        etaMinutes = storeConfig.etaMinutes,
                        seeMoreBrandLabel = seeMoreBrandLabel,
                        onBackClick = { navController.popBackStack() },
                        onSearchClick = {
                            viewModel.resetFiltersCompletely()
                            navController.navigate(QuickKartRoutes.CATALOG)
                        },
                        onCartClick = { navigateTopTab(QuickKartRoutes.CART) },
                        onSeeMoreBrandClick = {
                            viewModel.selectSubBrandFilter(product.brandId, targetSubBrand)
                            navController.navigate(QuickKartRoutes.brandProducts(product.brandId, targetSubBrand))
                        },
                        onSaveForLaterClick = { viewModel.toggleSaveForLater(product.id, product.name) },
                        onAddClick = { vid -> viewModel.addOrIncrementCart(product, vid) },
                        onIncrementClick = { vid -> viewModel.addOrIncrementCart(product, vid) },
                        onDecrementClick = { vid -> viewModel.decrementCart(product.id, vid) },
                        onNotifyClick = { viewModel.toggleNotifyMe(product.id, product.name) },
                        onOpen3DStudio = {
                            navController.navigate(QuickKartRoutes.studio3D(mode = "product", productId = product.id)) {
                                launchSingleTop = true
                            }
                        },
                        similarProducts = similarProducts,
                        onBuyNowClick = { vid -> buyNowAndCheckout(product, vid) },
                        onSimilarProductClick = { sim ->
                            navController.navigate(QuickKartRoutes.productDetail(sim.id))
                        },
                        onSimilarAddClick = { sim -> viewModel.addOrIncrementCart(sim) },
                        aiInsightState = aiProductInsightState,
                        onGenerateAiInsight = {
                            aiViewModel.loadProductInsight(
                                product = product,
                                brandName = productBrand?.name.orEmpty(),
                                products = products,
                                brands = brands,
                                categories = categories
                            )
                        },
                        onAiPairingAddClick = { sim -> viewModel.addOrIncrementCart(sim) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            composable(QuickKartRoutes.ORDERS) {
                OrdersScreen(
                    orders = orders,
                    products = products,
                    onOrderClick = { order ->
                        navController.navigate(QuickKartRoutes.orderDetail(order.id))
                    },
                    onOrderAgain = { order ->
                        viewModel.orderAgain(order) {
                            navigateTopTab(QuickKartRoutes.CART)
                        }
                    },
                    onRateOrder = { orderId, rating, feedback ->
                        viewModel.rateOrder(orderId, rating, feedback)
                    },
                    onReturnExchange = { orderId, itemKeys, reason, isExchange ->
                        viewModel.requestOrderReturn(orderId, itemKeys, reason, isExchange)
                    },
                    onBrowseGroceries = { navigateTopTab(QuickKartRoutes.HOME) },
                    openHistorySignal = openOrdersHistorySignal,
                    modifier = standardScreenModifier
                )
            }

            val segmentCartContent: @Composable (Modifier) -> Unit = { mod ->
                val quickAddProducts = remember(products) {
                    products
                        .filter { it.anyVariantInStock }
                        .sortedWith(
                            compareByDescending<Product> { it.id == "art_103696493" }
                                .thenByDescending { it.isFeatured }
                                .thenByDescending { it.defaultVariant.discountPercent }
                        )
                }
                CartScreen(
                    cartSummary = cartSummary,
                    storeConfig = storeConfig,
                    brands = brands,
                    quickAddProducts = quickAddProducts,
                    lastRemovedCartItem = lastRemovedCartItem,
                    onIncrement = { pid, vid ->
                        products.firstOrNull { it.id == pid }?.let { prod ->
                            viewModel.addOrIncrementCart(prod, vid)
                        }
                    },
                    onDecrement = { pid, vid -> viewModel.decrementCart(pid, vid) },
                    onRemoveItem = { pid, vid -> viewModel.removeFromCart(pid, vid) },
                    onUndoRemove = viewModel::undoLastCartRemoval,
                    onDismissUndo = viewModel::dismissUndoRemoval,
                    onQuickAddProduct = { prod -> viewModel.addOrIncrementCart(prod) },
                    onProductClick = { prod -> navController.navigate(QuickKartRoutes.productDetail(prod.id)) },
                    onClearCart = viewModel::clearCart,
                    onBrowseProducts = { navigateTopTab(QuickKartRoutes.CATEGORIES) },
                    onCheckoutClick = ::openFastCheckout,
                    activeAddress = activeAddress,
                    onAddressClick = { showAddressPickerSheet = true },
                    aiDoctorState = aiCartDoctorState,
                    onAnalyzeCartClick = { forceRefresh ->
                        aiViewModel.analyzeCart(
                            cartItems = cartSummary.items,
                            itemTotal = cartSummary.itemTotal,
                            freeDeliveryThreshold = cartSummary.freeDeliveryThreshold,
                            etaMinutes = storeConfig.etaMinutes,
                            products = products,
                            brands = brands,
                            categories = categories,
                            forceRefresh = forceRefresh
                        )
                    },
                    onAddAiProduct = { prod -> viewModel.addOrIncrementCart(prod) },
                    onAddMoreInCategory = { shopCategory ->
                        viewModel.selectShopCategoryFilter(shopCategory, null)
                        navController.navigate(QuickKartRoutes.subCategoryProducts(shopCategory, null))
                    },
                    modifier = mod
                )
            }

            val segmentAccountContent: @Composable (Modifier) -> Unit = { mod ->
                val savedProducts = remember(products, savedProductIds) {
                    products.filter { it.id in savedProductIds }
                }
                AccountScreen(
                    userProfile = userProfile,
                    addresses = addresses,
                    onUpdateProfile = viewModel::updateProfile,
                    onTopUpWallet = viewModel::topUpWallet,
                    onSaveAddress = viewModel::saveAddress,
                    onSetDefaultAddress = viewModel::setDefaultAddress,
                    onDeleteAddress = viewModel::deleteAddress,
                    onOpenAdminPanel = { navController.navigate(QuickKartRoutes.ADMIN) },
                    onLogout = viewModel::logout,
                    savedProducts = savedProducts,
                    onOpenSavedProduct = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onRemoveSavedProduct = { prod ->
                        viewModel.toggleSaveForLater(prod.id, prod.name)
                    },
                    orders = orders,
                    onOpenOrderDetail = { orderId ->
                        navController.navigate(QuickKartRoutes.orderDetail(orderId))
                    },
                    onReorderOrder = { order ->
                        viewModel.orderAgain(order) {
                            navigateTopTab(QuickKartRoutes.CART)
                        }
                    },
                    onOpenOrderHistoryTab = {
                        openOrdersHistorySignal++
                        navigateTopTab(QuickKartRoutes.ORDERS)
                    },
                    onBrowseGroceries = { navigateTopTab(QuickKartRoutes.HOME) },
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    totalProductCount = products.size,
                    activeTicketCount = openSupportCount,
                    onOpenConcierge = {
                        navController.navigate(QuickKartRoutes.aiStudio("chat")) {
                            launchSingleTop = true
                        }
                    },
                    modifier = mod
                )
            }

            composable(QuickKartRoutes.PRINT) {
                ServiceHubShellScreen(
                    vertical = ServiceHubVertical.PRINT,
                    cartCount = cartSummary.totalCount,
                    onCloseClick = { navigateTopTab(QuickKartRoutes.HOME) },
                    cartContent = segmentCartContent,
                    accountContent = segmentAccountContent,
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(
                route = QuickKartRoutes.SERVICE_HUB,
                arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
            ) { entry ->
                val serviceId = entry.arguments?.getString("serviceId")
                val vertical = ServiceHubVertical.fromId(serviceId) ?: ServiceHubVertical.B2B
                val closeHub: () -> Unit = {
                    if (!navController.popBackStack()) {
                        navigateTopTab(QuickKartRoutes.HOME)
                    }
                }
                ServiceHubShellScreen(
                    vertical = vertical,
                    cartCount = cartSummary.totalCount,
                    onCloseClick = closeHub,
                    cartContent = segmentCartContent,
                    accountContent = if (vertical == ServiceHubVertical.B2B) {
                        { mod ->
                            val savedProducts = remember(products, savedProductIds) {
                                products.filter { it.id in savedProductIds }
                            }
                            AccountScreen(
                                userProfile = userProfile,
                                addresses = addresses,
                                onUpdateProfile = viewModel::updateProfile,
                                onTopUpWallet = viewModel::topUpWallet,
                                onSaveAddress = viewModel::saveAddress,
                                onSetDefaultAddress = viewModel::setDefaultAddress,
                                onDeleteAddress = viewModel::deleteAddress,
                                onOpenAdminPanel = { navController.navigate(QuickKartRoutes.ADMIN) },
                                onLogout = viewModel::logout,
                                savedProducts = savedProducts,
                                onOpenSavedProduct = { prod ->
                                    navController.navigate(QuickKartRoutes.productDetail(prod.id))
                                },
                                onRemoveSavedProduct = { prod ->
                                    viewModel.toggleSaveForLater(prod.id, prod.name)
                                },
                                orders = orders,
                                onOpenOrderDetail = { orderId ->
                                    navController.navigate(QuickKartRoutes.orderDetail(orderId))
                                },
                                onReorderOrder = { order ->
                                    viewModel.orderAgain(order) {
                                        navigateTopTab(QuickKartRoutes.CART)
                                    }
                                },
                                onOpenOrderHistoryTab = {
                                    openOrdersHistorySignal++
                                    navigateTopTab(QuickKartRoutes.ORDERS)
                                },
                                onBrowseGroceries = { navigateTopTab(QuickKartRoutes.HOME) },
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = onToggleDarkTheme,
                                totalProductCount = products.size,
                                activeTicketCount = openSupportCount,
                                onOpenConcierge = {
                                    navController.navigate(QuickKartRoutes.aiStudio("chat")) {
                                        launchSingleTop = true
                                    }
                                },
                                showMyBusinessOption = true,
                                onOpenMyBusiness = {
                                    navController.navigate(QuickKartRoutes.B2B_MY_BUSINESS) {
                                        launchSingleTop = true
                                    }
                                },
                                modifier = mod
                            )
                        }
                    } else {
                        segmentAccountContent
                    },
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = if (vertical == ServiceHubVertical.B2B) onToggleDarkTheme else null,
                    homeContent = if (vertical == ServiceHubVertical.B2B) {
                        { mod ->
                            Column(
                                modifier = mod
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                                    .testTag("b2b_blank_home_screen")
                            ) {
                                ServiceHubBrandedHeader(
                                    vertical = vertical,
                                    subtitle = null,
                                    onCloseClick = closeHub,
                                    isDarkTheme = isDarkTheme,
                                    onToggleDarkTheme = onToggleDarkTheme
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }
                        }
                    } else null,
                    categoriesContent = if (vertical == ServiceHubVertical.B2B) {
                        { mod ->
                            ShopByManufacturerScreen(
                                brands = brands,
                                products = products,
                                onBackClick = closeHub,
                                onManufacturerClick = { brand ->
                                    navController.navigate(QuickKartRoutes.manufacturerBrands(brand.id))
                                },
                                onViewCompanyAllProducts = { brand ->
                                    viewModel.selectSubBrandFilter(brand.id, null)
                                    navController.navigate(QuickKartRoutes.brandProducts(brand.id, null))
                                },
                                onSubBrandClick = { brandId, subBrandName ->
                                    viewModel.selectSubBrandFilter(brandId, subBrandName)
                                    navController.navigate(QuickKartRoutes.brandProducts(brandId, subBrandName))
                                },
                                onProductClick = { prod ->
                                    navController.navigate(QuickKartRoutes.productDetail(prod.id))
                                },
                                cartItems = cartItems,
                                onAddClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                                onIncrementClick = { prod, vid -> viewModel.addOrIncrementCart(prod, vid) },
                                onDecrementClick = { prod, vid -> viewModel.decrementCart(prod.id, vid) },
                                onBuyNowCheckout = ::buyNowAndCheckout,
                                onCheckoutClick = ::openFastCheckout,
                                serviceBrandSuffix = vertical.brandSuffix,
                                serviceHeaderColor = vertical.softHeaderColor,
                                serviceHeaderDarkColor = vertical.softHeaderDarkColor,
                                serviceAccentColor = vertical.accentColor,
                                isDarkThemeOverride = isDarkTheme,
                                onToggleDarkTheme = onToggleDarkTheme,
                                modifier = mod
                            )
                        }
                    } else null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(
                route = QuickKartRoutes.ORDER_DETAIL,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                val order = orders.firstOrNull { it.id == orderId }
                if (order == null) {
                    Box(standardScreenModifier, contentAlignment = Alignment.Center) {
                        Text("Order not found")
                    }
                } else {
                    OrderDetailScreen(
                        order = order,
                        products = products,
                        cartItems = cartItems,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { prodId ->
                            navController.navigate(QuickKartRoutes.productDetail(prodId))
                        },
                        onAddItemAgain = { line ->
                            viewModel.addOrderItemAgain(line)
                        },
                        onReorderAll = { ord ->
                            viewModel.orderAgain(ord) {
                                navigateTopTab(QuickKartRoutes.CART)
                            }
                        },
                        onRateOrder = { oid, stars, feedback ->
                            viewModel.rateOrder(oid, stars, feedback)
                        },
                        onReturnExchange = { oid, itemKeys, reason, isExchange ->
                            viewModel.requestOrderReturn(oid, itemKeys, reason, isExchange)
                        },
                        onCancelOrder = { oid ->
                            viewModel.cancelCustomerOrder(oid)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            composable(QuickKartRoutes.CART) {
                val quickAddProducts = remember(products) {
                    products
                        .filter { it.anyVariantInStock }
                        .sortedWith(
                            compareByDescending<Product> { it.id == "art_103696493" }
                                .thenByDescending { it.isFeatured }
                                .thenByDescending { it.defaultVariant.discountPercent }
                        )
                }
                CartScreen(
                    cartSummary = cartSummary,
                    storeConfig = storeConfig,
                    brands = brands,
                    quickAddProducts = quickAddProducts,
                    lastRemovedCartItem = lastRemovedCartItem,
                    onIncrement = { pid, vid ->
                        products.firstOrNull { it.id == pid }?.let { prod ->
                            viewModel.addOrIncrementCart(prod, vid)
                        }
                    },
                    onDecrement = { pid, vid -> viewModel.decrementCart(pid, vid) },
                    onRemoveItem = { pid, vid -> viewModel.removeFromCart(pid, vid) },
                    onUndoRemove = viewModel::undoLastCartRemoval,
                    onDismissUndo = viewModel::dismissUndoRemoval,
                    onQuickAddProduct = { prod -> viewModel.addOrIncrementCart(prod) },
                    onProductClick = { prod -> navController.navigate(QuickKartRoutes.productDetail(prod.id)) },
                    onClearCart = viewModel::clearCart,
                    onBrowseProducts = { navigateTopTab(QuickKartRoutes.CATEGORIES) },
                    onCheckoutClick = ::openFastCheckout,
                    activeAddress = activeAddress,
                    onAddressClick = { showAddressPickerSheet = true },
                    aiDoctorState = aiCartDoctorState,
                    onAnalyzeCartClick = { forceRefresh ->
                        aiViewModel.analyzeCart(
                            cartItems = cartSummary.items,
                            itemTotal = cartSummary.itemTotal,
                            freeDeliveryThreshold = cartSummary.freeDeliveryThreshold,
                            etaMinutes = storeConfig.etaMinutes,
                            products = products,
                            brands = brands,
                            categories = categories,
                            forceRefresh = forceRefresh
                        )
                    },
                    onAddAiProduct = { prod -> viewModel.addOrIncrementCart(prod) },
                    onAddMoreInCategory = { shopCategory ->
                        viewModel.selectShopCategoryFilter(shopCategory, null)
                        navController.navigate(QuickKartRoutes.subCategoryProducts(shopCategory, null))
                    },
                    modifier = standardScreenModifier
                )
            }

            composable(QuickKartRoutes.CHECKOUT) {
                DisposableEffect(Unit) {
                    onDispose {
                        viewModel.clearBuyNowMode()
                    }
                }
                CheckoutScreen(
                    cartSummary = checkoutSummary,
                    addresses = addresses,
                    deliverySlots = deliverySlots,
                    userProfile = userProfile,
                    isProcessing = isProcessingOrder,
                    placedOrder = lastPlacedOrder,
                    onBackClick = {
                        viewModel.clearCheckoutSession()
                        navController.popBackStack()
                    },
                    onAddAddress = viewModel::saveAddress,
                    onOpenLocationPicker = { showAddressPickerSheet = true },
                    onPlaceOrder = { addr, slot, method ->
                        viewModel.placeOrder(addr, slot, method) {}
                    },
                    onPlaceOrderWithSubmission = { addr, slot, submission ->
                        viewModel.placeOrder(addr, slot, submission) {}
                    },
                    onViewOrdersAfterSuccess = {
                        val placedId = lastPlacedOrder?.id
                        viewModel.clearCheckoutSession()
                        if (placedId != null) {
                            navController.navigate(QuickKartRoutes.orderDetail(placedId)) {
                                popUpTo(QuickKartRoutes.HOME) { saveState = false }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(QuickKartRoutes.ORDERS) {
                                popUpTo(QuickKartRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onContinueShoppingAfterSuccess = {
                        viewModel.clearCheckoutSession()
                        navigateTopTab(QuickKartRoutes.HOME)
                    },
                    isBuyNowMode = isBuyNowMode,
                    etaMinutes = storeConfig.etaMinutes,
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(QuickKartRoutes.ACCOUNT) {
                val savedProducts = remember(products, savedProductIds) {
                    products.filter { it.id in savedProductIds }
                }
                AccountScreen(
                    userProfile = userProfile,
                    addresses = addresses,
                    onUpdateProfile = viewModel::updateProfile,
                    onTopUpWallet = viewModel::topUpWallet,
                    onSaveAddress = viewModel::saveAddress,
                    onSetDefaultAddress = viewModel::setDefaultAddress,
                    onDeleteAddress = viewModel::deleteAddress,
                    onOpenAdminPanel = { navController.navigate(QuickKartRoutes.ADMIN) },
                    onLogout = viewModel::logout,
                    savedProducts = savedProducts,
                    onOpenSavedProduct = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onRemoveSavedProduct = { prod ->
                        viewModel.toggleSaveForLater(prod.id, prod.name)
                    },
                    orders = orders,
                    onOpenOrderDetail = { orderId ->
                        navController.navigate(QuickKartRoutes.orderDetail(orderId))
                    },
                    onReorderOrder = { order ->
                        viewModel.orderAgain(order) {
                            navigateTopTab(QuickKartRoutes.CART)
                        }
                    },
                    onOpenOrderHistoryTab = {
                        openOrdersHistorySignal++
                        navigateTopTab(QuickKartRoutes.ORDERS)
                    },
                    onBrowseGroceries = { navigateTopTab(QuickKartRoutes.HOME) },
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    totalProductCount = products.size,
                    activeTicketCount = openSupportCount,
                    onOpenConcierge = {
                        navController.navigate(QuickKartRoutes.aiStudio("chat")) {
                            launchSingleTop = true
                        }
                    },
                    modifier = standardScreenModifier
                )
            }

            composable(QuickKartRoutes.ADMIN) {
                AdminScreen(
                    products = products,
                    categories = categories,
                    brands = brands,
                    orders = orders,
                    deliverySlots = deliverySlots,
                    storeConfig = storeConfig,
                    onExitAdmin = { navController.popBackStack() },
                    onSaveProduct = viewModel::adminSaveProduct,
                    onDeleteProduct = viewModel::adminDeleteProduct,
                    onSaveCategory = viewModel::adminSaveCategory,
                    onDeleteCategory = viewModel::adminDeleteCategory,
                    onSaveBrand = viewModel::adminSaveBrand,
                    onDeleteBrand = viewModel::adminDeleteBrand,
                    onUpdateOrderStatus = viewModel::adminUpdateOrderStatus,
                    onSaveStoreConfig = viewModel::adminSaveStoreConfig,
                    onSaveDeliverySlot = viewModel::adminSaveDeliverySlot,
                    onDeleteDeliverySlot = viewModel::adminDeleteDeliverySlot,
                    supportTickets = supportTickets,
                    supportStaffRoster = supportStaffRoster,
                    onToggleStaffOnline = supportRepo::toggleStaffOnline,
                    onAddStaffMember = supportRepo::addStaffMember,
                    onAssignSupportStaff = supportRepo::assignTicketToStaff,
                    onSendStaffReply = supportRepo::sendStaffMessage,
                    onResolveSupportTicket = supportRepo::resolveTicket,
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(QuickKartRoutes.SHOPPING_LIST_WRITE) {
                ShoppingListBuilderScreen(
                    items = shoppingListDraftItems,
                    onAddItems = viewModel::addShoppingListItems,
                    onToggleItem = viewModel::toggleShoppingListItem,
                    onRemoveItem = viewModel::removeShoppingListItem,
                    onListSavedFeedback = viewModel::notifyUser,
                    onProceed = {
                        navController.navigate(QuickKartRoutes.SHOPPING_LIST_RESULTS) {
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() },
                    onReplaceItems = viewModel::replaceShoppingListFromRawText,
                    modifier = standardScreenModifier
                )
            }

            composable(QuickKartRoutes.SHOPPING_LIST_RESULTS) {
                ShoppingListResultsScreen(
                    draftItems = shoppingListDraftItems,
                    products = products,
                    brands = brands,
                    categories = categories,
                    cartItems = cartItems,
                    savedProductIds = savedProductIds,
                    etaMinutes = storeConfig.etaMinutes,
                    onProductClick = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onAddVariantToCart = { prod, variantId ->
                        viewModel.addOrIncrementCart(prod, variantId)
                    },
                    onDecrementVariantInCart = { productId, variantId ->
                        viewModel.decrementCart(productId, variantId)
                    },
                    onToggleSaveProduct = { prod ->
                        viewModel.toggleSaveForLater(prod.id, prod.name)
                    },
                    onSeeAllForQuery = { query ->
                        viewModel.resetFiltersCompletely()
                        viewModel.updateSearchQuery(query)
                        navController.navigate(QuickKartRoutes.CATALOG)
                    },
                    onBack = { navController.popBackStack() },
                    onOpen3DStudio = {
                        navController.navigate(QuickKartRoutes.studio3D(mode = "shopping_list")) {
                            launchSingleTop = true
                        }
                    },
                    onAddAllTopPicks = { batch -> viewModel.addBatchToCart(batch) },
                    modifier = standardScreenModifier
                )
            }

            composable(
                route = QuickKartRoutes.STUDIO_3D,
                arguments = listOf(
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("productId") { type = NavType.StringType }
                )
            ) { entry ->
                val mode = entry.arguments?.getString("mode").orEmpty()
                val rawProductId = entry.arguments?.getString("productId").orEmpty()
                val brandsById = remember(brands) { brands.associateBy { it.id } }
                val categoriesById = remember(categories) { categories.associateBy { it.id } }

                val studioTitle = when (mode) {
                    "product" -> "3D Product Inspector"
                    "shopping_list" -> "Shopping List 3D Stage"
                    else -> "Metl quick 3D Showcase"
                }

                val studioProducts = remember(mode, rawProductId, products, shoppingListDraftItems, brandsById, categoriesById) {
                    when (mode) {
                        "product" -> {
                            listOfNotNull(products.firstOrNull { it.id == rawProductId })
                        }
                        "shopping_list" -> {
                            val activeReqs = shoppingListDraftItems.filter { it.isChecked }
                                .ifEmpty { shoppingListDraftItems }
                            val matched = activeReqs.mapNotNull { req ->
                                SmartShoppingListMatcher.findCatalogMatchesForRequirement(
                                    query = req.text,
                                    products = products,
                                    brandsById = brandsById,
                                    categoriesById = categoriesById,
                                    maxResults = 1
                                ).firstOrNull()
                            }.distinctBy { it.id }.take(6)
                            if (matched.isNotEmpty()) matched else products.take(5)
                        }
                        else -> {
                            // Curate a visually diverse multi-pack showcase (pouch, bottle, carton, jar, box)
                            val diverse = mutableListOf<Product>()
                            val usedIds = mutableSetOf<String>()
                            val buckets = listOf(
                                listOf("atta", "rice", "dal", "chips"),
                                listOf("oil", "coke", "pepsi", "shampoo"),
                                listOf("milk", "butter", "juice", "paneer"),
                                listOf("ghee", "honey", "coffee", "jam"),
                                listOf("biscuit", "tea", "soap", "masala")
                            )
                            buckets.forEach { keywords ->
                                val hit = products.firstOrNull { p ->
                                    p.id !in usedIds && keywords.any { kw ->
                                        "${p.name} ${p.imageKey} ${p.subCategory}".lowercase().contains(kw)
                                    }
                                }
                                if (hit != null) {
                                    diverse += hit
                                    usedIds += hit.id
                                }
                            }
                            if (diverse.size < 5) {
                                products.filter { it.id !in usedIds }.take(5 - diverse.size).forEach { diverse += it }
                            }
                            diverse
                        }
                    }
                }

                Product3DStudioScreen(
                    title = studioTitle,
                    studioProducts = studioProducts,
                    brands = brands,
                    cartItems = cartItems,
                    totalCartCount = cartSummary.totalCount,
                    onAddProduct = { prod -> viewModel.addOrIncrementCart(prod) },
                    onDecrementProduct = { prod -> viewModel.decrementCart(prod.id, prod.defaultVariant.id) },
                    onOpenCart = { navigateTopTab(QuickKartRoutes.CART) },
                    onOpenProductDetail = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onBack = { navController.popBackStack() },
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(
                route = QuickKartRoutes.AI_STUDIO,
                arguments = listOf(
                    navArgument("initialTab") { type = NavType.StringType }
                )
            ) { entry ->
                val initialTab = entry.arguments?.getString("initialTab")
                    ?.let { Uri.decode(it) }
                    ?.ifBlank { "chef" }
                    ?: "chef"
                AiStudioScreen(
                    initialTab = initialTab,
                    initialPresetPrompt = pendingAiPresetPrompt,
                    chefState = aiChefState,
                    visionState = aiVisionState,
                    chatMessages = aiChatMessages,
                    isChatSending = isAiChatSending,
                    onGenerateMealKit = { craving, servings, diet, budgetInr ->
                        aiViewModel.generateMealKit(
                            craving = craving,
                            servings = servings,
                            diet = diet,
                            budgetInr = budgetInr,
                            products = products,
                            brands = brands,
                            categories = categories
                        )
                    },
                    onScanBitmap = { bitmap, mode, note ->
                        aiViewModel.scanPhoto(
                            bitmap = bitmap,
                            mode = mode,
                            note = note,
                            products = products,
                            brands = brands,
                            categories = categories
                        )
                    },
                    onResetVision = aiViewModel::resetVision,
                    onSendChatMessage = { text ->
                        aiViewModel.sendChatMessage(
                            userText = text,
                            cartItems = cartSummary.items,
                            products = products,
                            brands = brands,
                            categories = categories,
                            orders = orders,
                            storeConfig = storeConfig,
                            customerName = userProfile.name
                        )
                    },
                    onClearChat = aiViewModel::clearChat,
                    onAddProduct = { prod -> viewModel.addOrIncrementCart(prod) },
                    onAddAllProducts = { prods ->
                        viewModel.addBatchToCart(prods.map { it to 1 })
                    },
                    onProductClick = { prod ->
                        navController.navigate(QuickKartRoutes.productDetail(prod.id))
                    },
                    onMatchShoppingListText = { rawText ->
                        val parsedLines = SmartShoppingListParser.parseLines(rawText)
                        val brandsById = brands.associateBy { it.id }
                        val categoriesById = categories.associateBy { it.id }
                        val matchedItems = SmartShoppingListMatcher.matchLines(
                            lines = parsedLines,
                            products = products,
                            brandsById = brandsById,
                            categoriesById = categoriesById
                        )
                        val matchedProducts = matchedItems.mapNotNull { it.matchedProduct }.distinctBy { it.id }
                        val unmatchedCount = matchedItems.count { it.matchedProduct == null }
                        aiViewModel.addMatchedShoppingListMessage(
                            rawListText = rawText,
                            matchedProducts = matchedProducts,
                            unmatchedCount = unmatchedCount
                        )
                    },
                    activeTicket = activeSupportTicket ?: supportTickets.firstOrNull {
                        it.status == SupportTicketStatus.RESOLVED && it.rating == null
                    },
                    onlineStaffCount = onlineStaffCount,
                    latestOrderId = orders.firstOrNull()?.id,
                    aiConversationSummary = aiViewModel::buildConversationSummary,
                    onEscalateToHuman = { dept, note ->
                        supportRepo.createOrReuseTicket(
                            customerName = userProfile.name.ifBlank { "Customer" },
                            orderId = orders.firstOrNull()?.id,
                            department = dept,
                            aiSummary = aiViewModel.buildConversationSummary(),
                            initialCustomerNote = note
                        )
                    },
                    onSendLiveSupportMessage = { ticketId, text ->
                        supportRepo.sendCustomerMessage(
                            ticketId = ticketId,
                            customerName = userProfile.name.ifBlank { "Customer" },
                            text = text
                        )
                    },
                    onRateResolvedTicket = { ticketId, stars, feedback ->
                        supportRepo.rateTicket(ticketId, stars, feedback)
                    },
                    onBack = {
                        pendingAiPresetPrompt = null
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(QuickKartRoutes.B2B_MY_BUSINESS) {
                MyBusinessScreen(
                    userProfile = userProfile,
                    orders = orders,
                    onBackClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

            val miniCartModifier = when {
                showBottomBar -> Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 14.dp,
                        end = 14.dp,
                        bottom = innerPadding.calculateBottomPadding() + 10.dp
                    )
                currentRoute == QuickKartRoutes.PRODUCT_DETAIL -> Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, bottom = 64.dp)
                currentRoute == QuickKartRoutes.ORDER_DETAIL -> Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, bottom = 82.dp)
                currentRoute == QuickKartRoutes.SHOPPING_LIST_RESULTS -> Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, bottom = 80.dp)
                else -> Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
            }

            FloatingMiniCartButton(
                visible = showFloatingCartBanner,
                cartSummary = cartSummary,
                onCheckoutClick = ::openFastCheckout,
                onViewCartClick = { navigateTopTab(QuickKartRoutes.CART) },
                modifier = miniCartModifier
            )
        }
    }

    if (showFilterSheet) {
        FilterSortBottomSheet(
            currentFilter = filterState,
            brands = brands,
            packSizes = availablePackSizes,
            categories = categories,
            products = products,
            onApply = { updated ->
                viewModel.applyFilterState(updated)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }

    if (showAddressPickerSheet) {
        SelectDeliveryLocationModal(
            addresses = addresses,
            orders = orders,
            userProfile = userProfile,
            onSelectAddress = { selectedAddr ->
                viewModel.setDefaultAddress(selectedAddr.id)
                showAddressPickerSheet = false
            },
            onPinDefaultAddress = { addressId ->
                viewModel.setDefaultAddress(addressId)
            },
            onSaveAddress = { newOrEditedAddr ->
                viewModel.saveAddress(newOrEditedAddr)
            },
            onDeleteAddress = { addressId ->
                viewModel.deleteAddress(addressId)
            },
            onDismiss = { showAddressPickerSheet = false }
        )
    }
}
