package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SeedCatalogData
import com.example.data.remote.FirestoreOrderHistoryRepository
import com.example.data.repository.CheckoutOrderSubmission
import com.example.data.repository.DeliveryModeType
import com.example.data.repository.DemoPaymentGateway
import com.example.data.repository.PaymentGateway
import com.example.data.repository.PaymentMethodType
import com.example.data.repository.PaymentResult
import com.example.data.repository.QuickCommerceRepository
import com.example.data.repository.RazorpayOrderPayload
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.CartItemDetailed
import com.example.model.CartSummary
import com.example.model.Category
import com.example.model.DeliverySlot
import com.example.model.DietaryFilter
import com.example.model.OrderLineItem
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.ProductFilterState
import com.example.model.SavedAddress
import com.example.model.SortOption
import com.example.model.StoreConfig
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.util.DarkStoreCategorySequencer
import com.example.util.SmartCatalogSearchEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

class QuickKartViewModel(
    private val repository: QuickCommerceRepository,
    private val paymentGateway: PaymentGateway = DemoPaymentGateway(),
    private val cloudOrderHistoryRepository: FirestoreOrderHistoryRepository? = null
) : ViewModel() {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _initError = MutableStateFlow<String?>(null)
    val initError: StateFlow<String?> = _initError.asStateFlow()

    private val _uiEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiEvents: SharedFlow<String> = _uiEvents.asSharedFlow()

    private val _isProcessingOrder = MutableStateFlow(false)
    val isProcessingOrder: StateFlow<Boolean> = _isProcessingOrder.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderRecord?>(null)
    val lastPlacedOrder: StateFlow<OrderRecord?> = _lastPlacedOrder.asStateFlow()

    private val _buyNowItem = MutableStateFlow<CartItem?>(null)
    val isBuyNowMode: StateFlow<Boolean> = _buyNowItem
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _lastRemovedCartItem = MutableStateFlow<RemovedCartItem?>(null)
    val lastRemovedCartItem: StateFlow<RemovedCartItem?> = _lastRemovedCartItem.asStateFlow()

    private val _shoppingListDraftItems = MutableStateFlow<List<ShoppingListDraftItem>>(emptyList())
    val shoppingListDraftItems: StateFlow<List<ShoppingListDraftItem>> = _shoppingListDraftItems.asStateFlow()

    private val _collectedCashbackOfferIds = MutableStateFlow<Set<String>>(emptySet())
    val collectedCashbackOfferIds: StateFlow<Set<String>> = _collectedCashbackOfferIds.asStateFlow()

    val categories: StateFlow<List<Category>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val brands: StateFlow<List<Brand>> = repository.brands
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val products: StateFlow<List<Product>> = repository.products
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val addresses: StateFlow<List<SavedAddress>> = repository.addresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderRecord>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deliverySlots: StateFlow<List<DeliverySlot>> = repository.deliverySlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storeConfig: StateFlow<StoreConfig> = repository.storeConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, SeedCatalogData.defaultStoreConfig)

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.Eagerly, SeedCatalogData.defaultUserProfile)

    val notifyProductIds: StateFlow<Set<String>> = repository.notifyProductIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val savedProductIds: StateFlow<Set<String>> = repository.savedProductIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _filterState = MutableStateFlow(ProductFilterState())
    val filterState: StateFlow<ProductFilterState> = _filterState.asStateFlow()

    private fun buildCartSummary(
        items: List<CartItem>,
        allProducts: List<Product>,
        config: StoreConfig
    ): CartSummary {
        val productMap = allProducts.associateBy { it.id }
        val detailed = DarkStoreCategorySequencer.sortCartItems(
            items.mapNotNull { ci ->
                val prod = productMap[ci.productId] ?: return@mapNotNull null
                val variant = prod.variants.firstOrNull { it.id == ci.variantId } ?: return@mapNotNull null
                CartItemDetailed(prod, variant, ci.quantity)
            }
        )
        val totalCount = detailed.sumOf { it.quantity }
        val mrpTotal = detailed.sumOf { it.lineMrpTotal }
        val itemTotal = detailed.sumOf { it.lineSellingTotal }
        val itemSavings = detailed.sumOf { it.lineSavings }
        val deliveryFee = when {
            detailed.isEmpty() -> 0.0
            itemTotal >= config.freeDeliveryThreshold -> 0.0
            else -> config.baseDeliveryFee
        }
        return CartSummary(
            items = detailed,
            totalCount = totalCount,
            mrpTotal = mrpTotal,
            itemTotal = itemTotal,
            itemSavings = itemSavings,
            deliveryFee = deliveryFee,
            freeDeliveryThreshold = config.freeDeliveryThreshold,
            grandTotal = itemTotal + deliveryFee
        )
    }

    val cartSummary: StateFlow<CartSummary> = combine(
        cartItems,
        products,
        storeConfig
    ) { items, allProducts, config ->
        buildCartSummary(items, allProducts, config)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        CartSummary(emptyList(), 0, 0.0, 0.0, 0.0, 0.0, 199.0, 0.0)
    )

    val checkoutSummary: StateFlow<CartSummary> = combine(
        _buyNowItem,
        cartSummary,
        products,
        storeConfig
    ) { directItem, fullCartSummary, allProducts, config ->
        if (directItem != null) {
            buildCartSummary(listOf(directItem), allProducts, config)
        } else {
            fullCartSummary
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        CartSummary(emptyList(), 0, 0.0, 0.0, 0.0, 0.0, 199.0, 0.0)
    )

    val productsByBrandId: StateFlow<Map<String, List<Product>>> = products
        .map { list -> list.groupBy { it.brandId } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val skuCountByShopCategory: StateFlow<Map<String, Int>> = products
        .map { list -> list.groupingBy { it.shopCategory }.eachCount() }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val skuCountBySubCategory: StateFlow<Map<String, Int>> = products
        .map { list ->
            list.filter { it.subCategory.isNotBlank() }
                .groupingBy { "${it.shopCategory}||${it.subCategory}" }
                .eachCount()
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    @OptIn(FlowPreview::class)
    private val effectiveFilterState = _filterState.debounce { filter ->
        if (filter.query.isBlank()) 0L else 85L
    }

    val filteredProducts: StateFlow<List<Product>> = combine(
        products,
        brands,
        categories,
        effectiveFilterState
    ) { allProducts, allBrands, allCategories, filter ->
        val brandNames = allBrands.associate { it.id to it.name }
        val catNames = allCategories.associate { it.id to it.name }
        val query = filter.query.trim()

        val scoredMatches = allProducts.mapNotNull { prod ->
            val matchesCategory = filter.categoryId == null || prod.categoryId == filter.categoryId
            val matchesCategoriesMulti = filter.selectedCategoryIds.isEmpty() || prod.categoryId in filter.selectedCategoryIds
            val matchesBrandSingle = filter.brandId == null || prod.brandId == filter.brandId
            val matchesSubBrand = filter.subBrand == null || prod.subBrand == filter.subBrand
            val matchesShopCategory = filter.shopCategory == null || prod.shopCategory == filter.shopCategory
            val matchesSubCategory = filter.subCategory == null || prod.subCategory == filter.subCategory
            val matchesBrandsMulti = filter.selectedBrands.isEmpty() || prod.brandId in filter.selectedBrands
            val matchesMinPrice = filter.minPrice == null || prod.variants.any { it.sellingPrice >= filter.minPrice }
            val matchesMaxPrice = filter.maxPrice == null || prod.variants.any { it.sellingPrice <= filter.maxPrice }
            val matchesDiscount = filter.minDiscountPercent <= 0 || prod.variants.any { it.discountPercent >= filter.minDiscountPercent }
            val matchesRating = prod.rating >= filter.minRating
            val matchesPackSize = filter.selectedPackSizes.isEmpty() || prod.variants.any { it.label in filter.selectedPackSizes }
            val matchesDietary = when (filter.dietaryFilter) {
                DietaryFilter.ALL -> true
                DietaryFilter.VEG -> prod.isVeg
                DietaryFilter.NON_VEG -> !prod.isVeg
            }
            val matchesStock = !filter.inStockOnly || prod.anyVariantInStock

            if (!matchesCategory || !matchesCategoriesMulti || !matchesBrandSingle || !matchesSubBrand ||
                !matchesShopCategory || !matchesSubCategory || !matchesBrandsMulti ||
                !matchesMinPrice || !matchesMaxPrice || !matchesDiscount || !matchesRating ||
                !matchesPackSize || !matchesDietary || !matchesStock
            ) {
                return@mapNotNull null
            }

            if (query.isEmpty()) {
                prod to 0
            } else {
                val score = SmartCatalogSearchEngine.scoreProduct(
                    product = prod,
                    query = query,
                    brandName = brandNames[prod.brandId].orEmpty(),
                    categoryName = catNames[prod.categoryId].orEmpty()
                )
                if (score > 0) prod to score else null
            }
        }

        when (filter.sortOption) {
            SortOption.RELEVANCE -> {
                if (query.isNotEmpty()) {
                    scoredMatches.sortedWith(
                        compareByDescending<Pair<Product, Int>> { it.second }
                            .thenByDescending { it.first.anyVariantInStock }
                            .thenByDescending { it.first.rating }
                            .thenBy { it.first.name }
                    ).map { it.first }
                } else {
                    scoredMatches.map { it.first }.sortedWith(
                        compareByDescending<Product> { it.anyVariantInStock }
                            .thenByDescending { it.isFeatured }
                            .thenByDescending { it.rating }
                    )
                }
            }
            SortOption.PRICE_LOW_HIGH -> scoredMatches.map { it.first }.sortedBy { it.defaultVariant.sellingPrice }
            SortOption.PRICE_HIGH_LOW -> scoredMatches.map { it.first }.sortedByDescending { it.defaultVariant.sellingPrice }
            SortOption.SAVINGS_HIGH -> scoredMatches.map { it.first }.sortedByDescending { it.defaultVariant.savingsAmount }
            SortOption.DISCOUNT_HIGH -> scoredMatches.map { it.first }.sortedByDescending { it.defaultVariant.discountPercent }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchSuggestions: StateFlow<List<String>> = combine(
        effectiveFilterState,
        brands
    ) { filter, allBrands ->
        SmartCatalogSearchEngine.suggestQueries(filter.query, allBrands)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SmartCatalogSearchEngine.popularHinglishQuickChips.take(6)
        )

    val availablePackSizes: StateFlow<List<String>> = products
        .map { list ->
            list.flatMap { p -> p.variants.map { it.label } }
                .distinct()
                .sorted()
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadInitialCatalog()
    }

    fun retryInit() {
        _isReady.value = false
        _initError.value = null
        loadInitialCatalog()
    }

    private fun loadInitialCatalog() {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.ensureSeeded()
                }
                _initError.value = null
            } catch (e: Throwable) {
                Log.e("QuickKartViewModel", "Failed to initialize local catalog", e)
                _initError.value = e.message?.takeIf { it.isNotBlank() }
                    ?: "Unable to initialize local store database."
            } finally {
                _isReady.value = true
            }
        }
    }

    private fun launchSafe(errorMessage: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                Log.e("QuickKartViewModel", errorMessage, e)
                _uiEvents.emit(errorMessage)
            }
        }
    }

    private fun syncCloudOrderBestEffort(block: suspend (FirestoreOrderHistoryRepository) -> Unit) {
        val cloudRepo = cloudOrderHistoryRepository ?: return
        val isSignedIn = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)
        if (!isSignedIn) return
        viewModelScope.launch {
            try {
                block(cloudRepo)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                Log.w("QuickKartViewModel", "Best-effort cloud order sync failed", e)
            }
        }
    }

    // Auth
    fun verifyOtp(phone: String, otp: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val cleanedPhone = phone.filter { it.isDigit() }
        if (cleanedPhone.length != 10) {
            onError("Enter a valid 10-digit Indian mobile number")
            return
        }
        if (otp.trim() != "1234") {
            onError("Invalid OTP. Use demo OTP 1234")
            return
        }
        launchSafe("Unable to sign in right now. Please try again.") {
            repository.loginWithPhone(cleanedPhone)
            onSuccess()
        }
    }

    fun logout() {
        launchSafe("Unable to log out right now.") {
            repository.logout()
            _uiEvents.emit("Logged out successfully")
        }
    }

    // Search & Filters
    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun selectCategoryFilter(categoryId: String?) {
        _filterState.update {
            it.copy(
                categoryId = categoryId,
                brandId = null,
                subBrand = null,
                shopCategory = null,
                subCategory = null
            )
        }
    }

    fun selectBrandFilter(brandId: String?) {
        _filterState.update {
            it.copy(
                brandId = brandId,
                categoryId = null,
                subBrand = null,
                shopCategory = null,
                subCategory = null
            )
        }
    }

    fun selectSubBrandFilter(brandId: String, subBrand: String?) {
        _filterState.update {
            ProductFilterState(brandId = brandId, subBrand = subBrand)
        }
    }

    fun selectShopCategoryFilter(shopCategory: String, subCategory: String?) {
        _filterState.update {
            ProductFilterState(shopCategory = shopCategory, subCategory = subCategory)
        }
    }

    fun setSubCategoryWithinCurrentFilter(subCategory: String?) {
        _filterState.update { it.copy(subCategory = subCategory) }
    }

    fun setCategoryWithinCurrentFilter(categoryId: String?) {
        _filterState.update { it.copy(categoryId = categoryId) }
    }

    fun applyFilterState(newState: ProductFilterState) {
        _filterState.value = newState
    }

    fun clearAllFilters() {
        _filterState.update {
            ProductFilterState(
                query = it.query,
                categoryId = it.categoryId,
                brandId = it.brandId,
                subBrand = it.subBrand,
                shopCategory = it.shopCategory,
                subCategory = it.subCategory
            )
        }
    }

    fun resetFiltersCompletely() {
        _filterState.value = ProductFilterState()
    }

    // Cart
    fun getQuantityInCart(productId: String, variantId: String): Int {
        return cartItems.value.firstOrNull { it.productId == productId && it.variantId == variantId }?.quantity ?: 0
    }

    fun addOrIncrementCart(product: Product, variantId: String = product.defaultVariant.id) {
        val variant = product.variants.firstOrNull { it.id == variantId } ?: return
        if (!variant.isInStock) {
            toggleNotifyMe(product.id, product.name)
            return
        }
        val currentQty = getQuantityInCart(product.id, variant.id)
        if (currentQty >= variant.stock) {
            _uiEvents.tryEmit("Only ${variant.stock} left in stock for ${variant.label}")
            return
        }
        launchSafe("Unable to update cart right now.") {
            repository.setCartQuantity(product.id, variant.id, currentQty + 1)
        }
    }

    fun addBatchToCart(items: List<Pair<Product, Int>>) {
        if (items.isEmpty()) return
        launchSafe("Unable to add shopping list items to cart.") {
            var addedLineCount = 0
            var totalUnits = 0
            items.forEach { (product, requestedQty) ->
                val variant = product.defaultVariant
                if (!variant.isInStock) return@forEach
                val currentQty = getQuantityInCart(product.id, variant.id)
                val targetQty = (currentQty + requestedQty.coerceAtLeast(1)).coerceAtMost(variant.stock)
                if (targetQty > currentQty) {
                    repository.setCartQuantity(product.id, variant.id, targetQty)
                    addedLineCount += 1
                    totalUnits += (targetQty - currentQty)
                }
            }
            if (addedLineCount > 0) {
                _uiEvents.tryEmit("Added $totalUnits item${if (totalUnits == 1) "" else "s"} from your Shopping List to Cart!")
            }
        }
    }

    fun decrementCart(productId: String, variantId: String) {
        val currentQty = getQuantityInCart(productId, variantId)
        val nextQty = (currentQty - 1).coerceAtLeast(0)
        if (nextQty == 0 && currentQty > 0) {
            val productName = products.value.firstOrNull { it.id == productId }?.name.orEmpty()
            _lastRemovedCartItem.value = RemovedCartItem(
                productId = productId,
                variantId = variantId,
                productName = productName.ifBlank { "Item" },
                previousQuantity = currentQty
            )
        }
        launchSafe("Unable to update cart right now.") {
            repository.setCartQuantity(productId, variantId, nextQty)
        }
    }

    fun removeFromCart(productId: String, variantId: String) {
        val currentQty = getQuantityInCart(productId, variantId)
        if (currentQty <= 0) return
        val productName = products.value.firstOrNull { it.id == productId }?.name.orEmpty()
        _lastRemovedCartItem.value = RemovedCartItem(
            productId = productId,
            variantId = variantId,
            productName = productName.ifBlank { "Item" },
            previousQuantity = currentQty
        )
        launchSafe("Unable to remove item from cart.") {
            repository.setCartQuantity(productId, variantId, 0)
        }
    }

    fun undoLastCartRemoval() {
        val removed = _lastRemovedCartItem.value ?: return
        _lastRemovedCartItem.value = null
        val product = products.value.firstOrNull { it.id == removed.productId }
        val maxStock = product?.variants?.firstOrNull { it.id == removed.variantId }?.stock
            ?: removed.previousQuantity
        val restoreQty = removed.previousQuantity.coerceIn(1, maxStock.coerceAtLeast(1))
        launchSafe("Unable to restore item to cart.") {
            repository.setCartQuantity(removed.productId, removed.variantId, restoreQty)
        }
    }

    fun dismissUndoRemoval() {
        _lastRemovedCartItem.value = null
    }

    fun clearCart() {
        _lastRemovedCartItem.value = null
        launchSafe("Unable to clear cart.") {
            repository.clearCart()
        }
    }

    fun toggleNotifyMe(productId: String, productName: String) {
        launchSafe("Unable to update stock alert.") {
            val subscribed = repository.toggleNotifyProduct(productId)
            if (subscribed) {
                _uiEvents.emit("We'll notify you as soon as $productName is back in stock!")
            } else {
                _uiEvents.emit("Removed stock alert for $productName")
            }
        }
    }

    fun toggleSaveForLater(productId: String, productName: String) {
        launchSafe("Unable to update saved items.") {
            val saved = repository.toggleSaveForLater(productId)
            if (saved) {
                _uiEvents.emit("Saved $productName for later")
            } else {
                _uiEvents.emit("Removed $productName from Saved")
            }
        }
    }

    fun orderAgain(order: OrderRecord, onNavigateToCart: () -> Unit) {
        launchSafe("Unable to add past order items to cart.") {
            val currentProducts = products.value.associateBy { it.id }
            var addedCount = 0
            order.items.forEach { line ->
                val prod = currentProducts[line.productId] ?: return@forEach
                val variant = prod.variants.firstOrNull { it.id == line.variantId } ?: prod.defaultVariant
                if (variant.isInStock) {
                    val existing = getQuantityInCart(prod.id, variant.id)
                    val targetQty = (existing + line.quantity).coerceAtMost(variant.stock)
                    repository.setCartQuantity(prod.id, variant.id, targetQty)
                    addedCount++
                }
            }
            if (addedCount > 0) {
                _uiEvents.emit("Added $addedCount item(s) from ${order.id} to your cart")
                onNavigateToCart()
            } else {
                _uiEvents.emit("Items from this order are currently out of stock")
            }
        }
    }

    fun addOrderItemAgain(line: OrderLineItem) {
        launchSafe("Unable to add item to cart.") {
            val prod = products.value.firstOrNull { it.id == line.productId }
            if (prod == null) {
                _uiEvents.emit("${line.productName} is no longer available")
                return@launchSafe
            }
            val variant = prod.variants.firstOrNull { it.id == line.variantId } ?: prod.defaultVariant
            if (!variant.isInStock) {
                _uiEvents.emit("${line.productName} is currently out of stock")
                return@launchSafe
            }
            val existing = getQuantityInCart(prod.id, variant.id)
            if (existing >= variant.stock) {
                _uiEvents.emit("Maximum stock (${variant.stock}) already in cart")
                return@launchSafe
            }
            repository.setCartQuantity(prod.id, variant.id, existing + 1)
            _uiEvents.emit("Added ${line.productName} to cart")
        }
    }

    fun rateOrder(orderId: String, rating: Int, feedback: String) {
        launchSafe("Unable to submit order rating.") {
            repository.rateOrder(orderId, rating, feedback)
            syncCloudOrderBestEffort { cloudRepo ->
                cloudRepo.rateCloudOrder(orderId, rating, feedback)
            }
            _uiEvents.emit("Thanks for rating $orderId ($rating ★)!")
        }
    }

    fun requestOrderReturn(orderId: String, itemKeys: Set<String>, reason: String, isExchange: Boolean) {
        launchSafe("Unable to submit return/exchange request.") {
            repository.requestOrderReturn(orderId, itemKeys, reason, isExchange)
            val msg = if (isExchange) {
                "Exchange scheduled for $orderId — replacement arriving in next slot"
            } else {
                "Return confirmed for $orderId — refund credited to Metl quick Wallet"
            }
            _uiEvents.emit(msg)
        }
    }

    fun cancelCustomerOrder(orderId: String) {
        launchSafe("Unable to cancel order right now.") {
            repository.updateOrderStatus(orderId, OrderStatus.CANCELLED)
            syncCloudOrderBestEffort { cloudRepo ->
                cloudRepo.updateCloudOrderStatus(orderId, OrderStatus.CANCELLED)
            }
            _uiEvents.emit("Order $orderId cancelled — stock restored & wallet refunded if applicable")
        }
    }

    // Addresses
    fun saveAddress(address: SavedAddress) {
        launchSafe("Unable to save address.") {
            repository.saveAddress(address)
            _uiEvents.emit("Saved address '${address.label}'")
        }
    }

    fun setDefaultAddress(addressId: String) {
        launchSafe("Unable to switch delivery address.") {
            repository.setDefaultAddress(addressId)
        }
    }

    fun deleteAddress(addressId: String) {
        launchSafe("Unable to delete address.") {
            repository.deleteAddress(addressId)
            _uiEvents.emit("Address deleted")
        }
    }

    // Checkout & Payment
    fun prepareBuyNowCheckout(
        product: Product,
        variantId: String = product.defaultVariant.id,
        onReady: () -> Unit = {}
    ) {
        val variant = product.variants.firstOrNull { it.id == variantId } ?: return
        if (!variant.isInStock) {
            toggleNotifyMe(product.id, product.name)
            return
        }
        _lastPlacedOrder.value = null
        _buyNowItem.value = CartItem(product.id, variant.id, 1)
        onReady()
    }

    fun clearBuyNowMode() {
        _buyNowItem.value = null
    }

    fun clearCheckoutSession() {
        _buyNowItem.value = null
        _lastPlacedOrder.value = null
    }

    fun placeOrder(
        address: SavedAddress,
        slot: DeliverySlot,
        paymentMethod: PaymentMethodType,
        onOrderSuccess: (OrderRecord) -> Unit
    ) {
        placeOrder(
            address = address,
            slot = slot,
            submission = CheckoutOrderSubmission(
                deliveryMode = if (slot.isExpress) DeliveryModeType.EXPRESS else DeliveryModeType.STANDARD,
                deliveryDateLabel = "Today",
                deliveryTimeLabel = slot.timeRange,
                paymentMethod = paymentMethod,
                paymentSubLabel = paymentMethod.title
            ),
            onOrderSuccess = onOrderSuccess
        )
    }

    fun placeOrder(
        address: SavedAddress,
        slot: DeliverySlot?,
        submission: CheckoutOrderSubmission,
        onOrderSuccess: (OrderRecord) -> Unit
    ) {
        // Synchronous guard prevents duplicate submissions from rapid double-taps
        if (_isProcessingOrder.value) return

        val directItem = _buyNowItem.value
        val isBuyNow = directItem != null
        val summary = if (directItem != null) {
            buildCartSummary(listOf(directItem), products.value, storeConfig.value)
        } else {
            cartSummary.value
        }

        if (summary.items.isEmpty()) {
            _uiEvents.tryEmit("Your cart is empty")
            return
        }

        // Verify live stock availability before initiating payment
        val liveProductsById = products.value.associateBy { it.id }
        for (ci in summary.items) {
            val liveVariant = liveProductsById[ci.product.id]?.variants?.firstOrNull { it.id == ci.variant.id }
            if (liveVariant == null || liveVariant.stock < ci.quantity) {
                val available = liveVariant?.stock ?: 0
                _uiEvents.tryEmit(
                    if (available <= 0) "${ci.product.name} (${ci.variant.label}) is out of stock"
                    else "Only $available left for ${ci.product.name} (${ci.variant.label})"
                )
                return
            }
        }

        val effectiveDeliveryFee = if (submission.deliveryMode == DeliveryModeType.SELF_PICKUP) {
            0.0
        } else {
            (submission.shippingFee ?: summary.deliveryFee) + (slot?.fee ?: 0.0)
        }
        val effectiveHandlingFee = if (submission.deliveryMode == DeliveryModeType.SELF_PICKUP) {
            0.0
        } else {
            submission.handlingFee
        }
        val couponDiscount = submission.couponDiscount.coerceIn(0.0, summary.itemTotal)
        val preWalletTotal = (summary.itemTotal + effectiveDeliveryFee + effectiveHandlingFee - couponDiscount)
            .coerceAtLeast(0.0)
        val walletDeduct = when {
            submission.paymentMethod == PaymentMethodType.WALLET -> preWalletTotal
            else -> submission.walletRedeemAmount.coerceIn(0.0, preWalletTotal)
        }
        val netGatewayPayable = (preWalletTotal - walletDeduct).coerceAtLeast(0.0)

        if (walletDeduct > 0.0 && userProfile.value.walletBalance + 0.001 < walletDeduct) {
            _uiEvents.tryEmit("Insufficient Metl quick Wallet balance. Please top up or adjust redemption.")
            return
        }

        if (submission.paymentMethod == PaymentMethodType.COD && netGatewayPayable > 200_000.0) {
            _uiEvents.tryEmit("Cash on Delivery is capped at ₹2,00,000. Please use UPI, Card, Net Banking or Pay Later.")
            return
        }

        val effectiveAddress = if (submission.deliveryMode == DeliveryModeType.SELF_PICKUP) {
            address.copy(
                label = "Self-Pickup Hub",
                houseFlat = "Metl quick Hub",
                streetArea = submission.pickupHubAddress,
                city = "",
                pincode = ""
            )
        } else {
            address
        }

        val effectiveSlot = DeliverySlot(
            id = slot?.id ?: "slot_${submission.deliveryMode.id}",
            label = "${submission.deliveryMode.title} • ${submission.deliveryDateLabel}",
            timeRange = submission.deliveryTimeLabel,
            fee = effectiveDeliveryFee,
            isExpress = submission.deliveryMode == DeliveryModeType.EXPRESS,
            isEnabled = true
        )

        val paymentLabel = buildString {
            append(submission.paymentSubLabel.ifBlank { submission.paymentMethod.title })
            if (walletDeduct > 0.0 && submission.paymentMethod != PaymentMethodType.WALLET) {
                append(" + Wallet")
            }
        }

        _isProcessingOrder.value = true
        viewModelScope.launch {
            try {
                val payload = RazorpayOrderPayload(
                    amountPaise = (netGatewayPayable * 100.0).roundToLong(),
                    orderReceipt = "rcpt_${System.currentTimeMillis()}",
                    customerPhone = userProfile.value.phone.ifEmpty { address.phone },
                    customerEmail = userProfile.value.email,
                    methodType = submission.paymentMethod
                )
                when (val result = paymentGateway.processPayment(payload)) {
                    is PaymentResult.Success -> {
                        val orderItems = DarkStoreCategorySequencer.sortCartItems(summary.items).map { ci ->
                            OrderLineItem(
                                productId = ci.product.id,
                                productName = ci.product.name,
                                variantId = ci.variant.id,
                                variantLabel = ci.variant.label,
                                mrp = ci.variant.mrp,
                                unitPrice = ci.variant.sellingPrice,
                                quantity = ci.quantity,
                                imageKey = ci.product.imageKey,
                                colorHex = ci.product.colorHex,
                                shopCategory = ci.product.shopCategory,
                                subCategory = ci.product.subCategory
                            )
                        }
                        val order = repository.placeOrder(
                            address = effectiveAddress,
                            slot = effectiveSlot,
                            paymentMethodLabel = paymentLabel,
                            paymentRef = result.transactionRef,
                            items = orderItems,
                            itemTotal = summary.itemTotal,
                            deliveryFee = effectiveDeliveryFee + effectiveHandlingFee,
                            totalSavings = summary.itemSavings + couponDiscount,
                            grandTotal = preWalletTotal,
                            deductWalletAmount = walletDeduct,
                            clearCart = !isBuyNow
                        )
                        _buyNowItem.value = null
                        _lastPlacedOrder.value = order
                        syncCloudOrderBestEffort { cloudRepo ->
                            cloudRepo.saveOrderToCloud(order)
                        }
                        onOrderSuccess(order)
                    }
                    is PaymentResult.Failure -> {
                        _uiEvents.emit("Payment failed: ${result.reason}")
                    }
                }
            } catch (e: Throwable) {
                Log.e("QuickKartViewModel", "Order placement failed", e)
                _uiEvents.emit(e.message?.takeIf { it.isNotBlank() } ?: "Could not complete order. Please try again.")
            } finally {
                _isProcessingOrder.value = false
            }
        }
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrder.value = null
    }

    // Account
    fun updateProfile(name: String, email: String, notificationsEnabled: Boolean) {
        launchSafe("Unable to update profile.") {
            repository.updateProfile(name, email, notificationsEnabled)
            _uiEvents.emit("Profile preferences updated")
        }
    }

    fun topUpWallet(amount: Double) {
        launchSafe("Unable to add wallet balance.") {
            repository.topUpWallet(amount)
            _uiEvents.emit("₹${amount.toInt()} added to Metl quick Wallet")
        }
    }

    // Admin CRUD
    fun adminSaveProduct(product: Product) {
        launchSafe("Unable to save product.") {
            repository.upsertProduct(product)
            _uiEvents.emit("Saved product '${product.name}'")
        }
    }

    fun adminDeleteProduct(productId: String) {
        launchSafe("Unable to delete product.") {
            repository.deleteProduct(productId)
            _uiEvents.emit("Product deleted")
        }
    }

    fun adminSaveCategory(category: Category) {
        launchSafe("Unable to save category.") {
            repository.upsertCategory(category)
            _uiEvents.emit("Saved category '${category.name}'")
        }
    }

    fun adminDeleteCategory(categoryId: String) {
        launchSafe("Unable to delete category.") {
            repository.deleteCategory(categoryId)
            _uiEvents.emit("Category deleted")
        }
    }

    fun adminSaveBrand(brand: Brand) {
        launchSafe("Unable to save brand.") {
            repository.upsertBrand(brand)
            _uiEvents.emit("Saved brand '${brand.name}'")
        }
    }

    fun adminDeleteBrand(brandId: String) {
        launchSafe("Unable to delete brand.") {
            repository.deleteBrand(brandId)
            _uiEvents.emit("Brand deleted")
        }
    }

    fun adminUpdateOrderStatus(orderId: String, status: OrderStatus) {
        launchSafe("Unable to update order status.") {
            repository.updateOrderStatus(orderId, status)
            syncCloudOrderBestEffort { cloudRepo ->
                cloudRepo.updateCloudOrderStatus(orderId, status)
            }
            val msg = if (status == OrderStatus.CANCELLED) {
                "Order $orderId cancelled — stock restored & wallet refunded if applicable"
            } else {
                "Order $orderId updated to ${status.displayName}"
            }
            _uiEvents.emit(msg)
        }
    }

    fun adminSaveStoreConfig(config: StoreConfig) {
        launchSafe("Unable to save delivery settings.") {
            repository.updateStoreConfig(config)
            _uiEvents.emit("Delivery settings saved")
        }
    }

    fun adminSaveDeliverySlot(slot: DeliverySlot) {
        launchSafe("Unable to save delivery slot.") {
            repository.upsertDeliverySlot(slot)
            _uiEvents.emit("Saved delivery slot '${slot.label}'")
        }
    }

    fun adminDeleteDeliverySlot(slotId: String) {
        launchSafe("Unable to remove delivery slot.") {
            repository.deleteDeliverySlot(slotId)
            _uiEvents.emit("Delivery slot removed")
        }
    }

    // Shopping List Builder State
    fun addShoppingListItems(rawInput: String): Int {
        val entries = rawInput
            .replace("\r\n", "\n")
            .split('\n', ',', ';')
            .map { it.trim().replace(Regex("^[\\s•\\-*✓✔☑☐·>]+"), "").trim() }
            .filter { it.isNotBlank() }

        if (entries.isEmpty()) return 0

        _shoppingListDraftItems.update { current ->
            val updated = current.toMutableList()
            entries.forEach { term ->
                val existingIndex = updated.indexOfFirst { it.text.equals(term, ignoreCase = true) }
                if (existingIndex >= 0) {
                    val existing = updated.removeAt(existingIndex)
                    updated.add(0, existing.copy(text = term, isChecked = true))
                } else {
                    updated.add(
                        0,
                        ShoppingListDraftItem(
                            id = "sl_${System.nanoTime()}_${term.lowercase().hashCode()}",
                            text = term,
                            isChecked = true
                        )
                    )
                }
            }
            updated.take(40)
        }
        return entries.size
    }

    fun replaceShoppingListFromRawText(rawText: String) {
        val entries = rawText
            .replace("\r\n", "\n")
            .split('\n', ',', ';')
            .map { it.trim().replace(Regex("^[\\s•\\-*✓✔☑☐·>]+"), "").trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .take(40)

        _shoppingListDraftItems.value = entries.mapIndexed { idx, term ->
            ShoppingListDraftItem(
                id = "sl_${System.nanoTime()}_${idx}_${term.lowercase().hashCode()}",
                text = term,
                isChecked = true
            )
        }
    }

    fun toggleShoppingListItem(id: String) {
        _shoppingListDraftItems.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isChecked = !item.isChecked) else item
            }
        }
    }

    fun removeShoppingListItem(id: String) {
        _shoppingListDraftItems.update { list ->
            list.filterNot { it.id == id }
        }
    }

    fun clearShoppingListDraft() {
        _shoppingListDraftItems.value = emptyList()
    }

    fun collectCashbackOffer(offerId: String, amount: Int) {
        if (offerId in _collectedCashbackOfferIds.value) return
        _collectedCashbackOfferIds.update { it + offerId }
        _uiEvents.tryEmit("₹$amount cashback offer collected!")
    }

    fun notifyUser(message: String) {
        _uiEvents.tryEmit(message)
    }
}

data class ShoppingListDraftItem(
    val id: String,
    val text: String,
    val isChecked: Boolean = true
)

data class RemovedCartItem(
    val productId: String,
    val variantId: String,
    val productName: String,
    val previousQuantity: Int
)

class QuickKartViewModelFactory(
    private val repository: QuickCommerceRepository,
    private val cloudOrderHistoryRepository: FirestoreOrderHistoryRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuickKartViewModel::class.java)) {
            return QuickKartViewModel(
                repository = repository,
                cloudOrderHistoryRepository = cloudOrderHistoryRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
