package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.BrandDao
import com.example.data.local.CartDao
import com.example.data.local.CategoryDao
import com.example.data.local.NotifySubscriptionEntity
import com.example.data.local.ProductDao
import com.example.data.local.QuickKartDatabase
import com.example.data.local.SavedForLaterEntity
import com.example.data.local.SeedCatalogData
import com.example.data.local.StoreOpsDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Category
import com.example.model.DeliverySlot
import com.example.model.OrderLineItem
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.SavedAddress
import com.example.model.StoreConfig
import com.example.model.UserProfile
import com.example.util.DarkStoreCategorySequencer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

interface QuickCommerceRepository {
    val categories: Flow<List<Category>>
    val brands: Flow<List<Brand>>
    val products: Flow<List<Product>>
    val cartItems: Flow<List<CartItem>>
    val addresses: Flow<List<SavedAddress>>
    val orders: Flow<List<OrderRecord>>
    val deliverySlots: Flow<List<DeliverySlot>>
    val storeConfig: Flow<StoreConfig>
    val userProfile: Flow<UserProfile>
    val notifyProductIds: Flow<Set<String>>
    val savedProductIds: Flow<Set<String>>

    suspend fun ensureSeeded()

    // Auth & Profile
    suspend fun loginWithPhone(phone: String)
    suspend fun logout()
    suspend fun updateProfile(name: String, email: String, notificationsEnabled: Boolean)
    suspend fun topUpWallet(amount: Double)
    suspend fun deductWallet(amount: Double): Boolean

    // Cart
    suspend fun setCartQuantity(productId: String, variantId: String, quantity: Int)
    suspend fun clearCart()

    // Notify Me & Save For Later
    suspend fun toggleNotifyProduct(productId: String): Boolean
    suspend fun toggleSaveForLater(productId: String): Boolean

    // Addresses
    suspend fun saveAddress(address: SavedAddress)
    suspend fun setDefaultAddress(addressId: String)
    suspend fun deleteAddress(addressId: String)

    // Orders
    suspend fun placeOrder(
        address: SavedAddress,
        slot: DeliverySlot,
        paymentMethodLabel: String,
        paymentRef: String,
        items: List<OrderLineItem>,
        itemTotal: Double,
        deliveryFee: Double,
        totalSavings: Double,
        grandTotal: Double,
        deductWalletAmount: Double = 0.0,
        clearCart: Boolean = true
    ): OrderRecord

    // Admin Catalog & Store Management
    suspend fun upsertProduct(product: Product)
    suspend fun deleteProduct(productId: String)
    suspend fun upsertCategory(category: Category)
    suspend fun deleteCategory(categoryId: String)
    suspend fun upsertBrand(brand: Brand)
    suspend fun deleteBrand(brandId: String)
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus)
    suspend fun rateOrder(orderId: String, rating: Int, feedback: String)
    suspend fun requestOrderReturn(orderId: String, itemKeys: Set<String>, reason: String, isExchange: Boolean)
    suspend fun updateStoreConfig(config: StoreConfig)
    suspend fun upsertDeliverySlot(slot: DeliverySlot)
    suspend fun deleteDeliverySlot(slotId: String)
}

class RoomQuickCommerceRepository(
    private val categoryDao: CategoryDao,
    private val brandDao: BrandDao,
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val storeOpsDao: StoreOpsDao,
    private val database: QuickKartDatabase? = null
) : QuickCommerceRepository {

    constructor(database: QuickKartDatabase) : this(
        categoryDao = database.categoryDao(),
        brandDao = database.brandDao(),
        productDao = database.productDao(),
        cartDao = database.cartDao(),
        storeOpsDao = database.storeOpsDao(),
        database = database
    )

    private suspend fun <T> runInTransaction(block: suspend () -> T): T {
        val db = database
        return if (db != null) db.withTransaction { block() } else block()
    }

    override val categories: Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    private val seedBrandRank: Map<String, Int> by lazy {
        SeedCatalogData.brands.mapIndexed { index, brand -> brand.id to index }.toMap()
    }

    override val brands: Flow<List<Brand>> =
        brandDao.observeAll().map { list ->
            list.map { it.toDomain() }
                .sortedWith(
                    compareBy<Brand>(
                        { seedBrandRank[it.id] ?: Int.MAX_VALUE },
                        { it.name.lowercase() }
                    )
                )
        }

    override val products: Flow<List<Product>> =
        productDao.observeAll().map { list -> list.map { it.toDomain() } }

    override val cartItems: Flow<List<CartItem>> =
        cartDao.observeCartItems().map { list -> list.map { it.toDomain() } }

    override val addresses: Flow<List<SavedAddress>> =
        storeOpsDao.observeAddresses().map { list -> list.map { it.toDomain() } }

    override val orders: Flow<List<OrderRecord>> =
        storeOpsDao.observeOrders().map { list -> list.map { it.toDomain() } }

    override val deliverySlots: Flow<List<DeliverySlot>> =
        storeOpsDao.observeDeliverySlots().map { list -> list.map { it.toDomain() } }

    override val storeConfig: Flow<StoreConfig> =
        storeOpsDao.observeStoreConfig().map { it?.toDomain() ?: SeedCatalogData.defaultStoreConfig }

    override val userProfile: Flow<UserProfile> =
        storeOpsDao.observeUserProfile().map { it?.toDomain() ?: SeedCatalogData.defaultUserProfile }

    override val notifyProductIds: Flow<Set<String>> =
        storeOpsDao.observeNotifyProductIds().map { it.toSet() }

    override val savedProductIds: Flow<Set<String>> =
        storeOpsDao.observeSavedProductIds().map { it.toSet() }

    override suspend fun ensureSeeded() {
        runInTransaction {
            if (categoryDao.count() == 0) {
                categoryDao.insertAll(SeedCatalogData.categories.map { it.toEntity() })
                brandDao.insertAll(SeedCatalogData.brands.map { it.toEntity() })
                productDao.insertAll(SeedCatalogData.products.map { it.toEntity() })
                storeOpsDao.insertAddresses(SeedCatalogData.defaultAddresses.map { it.toEntity() })
                storeOpsDao.insertDeliverySlots(SeedCatalogData.defaultDeliverySlots.map { it.toEntity() })
                storeOpsDao.upsertStoreConfig(SeedCatalogData.defaultStoreConfig.toEntity())
                storeOpsDao.upsertUserProfile(SeedCatalogData.defaultUserProfile.toEntity())
                storeOpsDao.insertOrders(SeedCatalogData.sampleOrders.map { it.toEntity() })
            } else {
                categoryDao.insertAllIgnore(SeedCatalogData.categories.map { it.toEntity() })
                // 1. Insert any newly introduced parent company rows without replacing existing rows
                //    (REPLACE on brands would trigger SQLite ON DELETE CASCADE on products), and only
                //    UPDATE rows whose fields actually changed to keep cold starts fast.
                brandDao.insertAllIgnore(SeedCatalogData.brands.map { it.toEntity() })
                val existingBrandsById = brandDao.getAll().associateBy { it.id }
                SeedCatalogData.brands.forEach { seedBrand ->
                    val current = existingBrandsById[seedBrand.id]
                    if (current == null ||
                        current.name != seedBrand.name ||
                        current.tagline != seedBrand.tagline ||
                        current.badgeText != seedBrand.badgeText ||
                        current.colorHex != seedBrand.colorHex ||
                        current.logoUrl != seedBrand.logoUrl
                    ) {
                        brandDao.updateBrandDetails(
                            id = seedBrand.id,
                            name = seedBrand.name,
                            tagline = seedBrand.tagline,
                            badgeText = seedBrand.badgeText,
                            colorHex = seedBrand.colorHex,
                            logoUrl = seedBrand.logoUrl
                        )
                    }
                }
                // 2. Clean legacy non-invoice sample products and insert any missing invoice SKUs.
                productDao.deleteLegacySampleProducts()
                val existingProducts = productDao.getAll()
                val existingById = existingProducts.associateBy { it.id }
                val missingProducts = SeedCatalogData.products.filter { it.id !in existingById }
                if (missingProducts.isNotEmpty()) {
                    productDao.insertAllIgnore(missingProducts.map { it.toEntity() })
                }
                // 3. Re-point existing invoice SKUs to their verified parent manufacturer, sub-brand,
                //    tax split (GST/Cess), artwork/description, and verified MRP while preserving manual
                //    Admin Panel pricing/margin/stock edits.
                SeedCatalogData.products.forEach { seedProd ->
                    val current = existingById[seedProd.id]
                    if (current != null) {
                        val metadataChanged = current.name != seedProd.name ||
                            current.description != seedProd.description ||
                            current.imageKey != seedProd.imageKey ||
                            current.brandId != seedProd.brandId ||
                            current.subBrand != seedProd.subBrand ||
                            current.shopCategory != seedProd.shopCategory ||
                            current.subCategory != seedProd.subCategory ||
                            current.isFeatured != seedProd.isFeatured ||
                            current.gstPercent != seedProd.gstPercent ||
                            current.cessPercent != seedProd.cessPercent

                        if (metadataChanged) {
                            productDao.updateCatalogMetadata(
                                id = seedProd.id,
                                name = seedProd.name,
                                description = seedProd.description,
                                imageKey = seedProd.imageKey,
                                brandId = seedProd.brandId,
                                subBrand = seedProd.subBrand,
                                shopCategory = seedProd.shopCategory,
                                subCategory = seedProd.subCategory,
                                isFeatured = seedProd.isFeatured,
                                gstPercent = seedProd.gstPercent,
                                cessPercent = seedProd.cessPercent
                            )
                        }

                        // Sync seeded MRP and selling price via SQL UPDATE (never REPLACE)
                        // so any active cart items referencing this product are never cascade-deleted.
                        val curVar = current.variants.firstOrNull()
                        val seedVar = seedProd.variants.firstOrNull()
                        if (curVar != null && seedVar != null &&
                            curVar.marginPercent == 0.0 &&
                            (curVar.mrp != seedVar.mrp || curVar.sellingPrice != seedVar.sellingPrice)
                        ) {
                            val updatedVariants = current.variants.mapIndexed { index, v ->
                                if (index == 0) {
                                    v.copy(
                                        mrp = seedVar.mrp,
                                        sellingPrice = seedVar.sellingPrice,
                                        marginPercent = 0.0
                                    )
                                } else v
                            }
                            productDao.updateVariants(seedProd.id, updatedVariants)
                        }
                    }
                }
                // 4. Only after products point to true parent manufacturers, remove retired sub-brand rows.
                brandDao.deleteUnusedBrandsNotIn(SeedCatalogData.brands.map { it.id })
                if (storeOpsDao.getAddresses().isEmpty()) {
                    storeOpsDao.insertAddresses(SeedCatalogData.defaultAddresses.map { it.toEntity() })
                }
                if (storeOpsDao.getDeliverySlots().isEmpty()) {
                    storeOpsDao.insertDeliverySlots(SeedCatalogData.defaultDeliverySlots.map { it.toEntity() })
                }
                if (storeOpsDao.getStoreConfig() == null) {
                    storeOpsDao.upsertStoreConfig(SeedCatalogData.defaultStoreConfig.toEntity())
                }
                if (storeOpsDao.getUserProfile() == null) {
                    storeOpsDao.upsertUserProfile(SeedCatalogData.defaultUserProfile.toEntity())
                }
            }
        }
    }

    override suspend fun loginWithPhone(phone: String) = runInTransaction {
        val current = storeOpsDao.getUserProfile()?.toDomain() ?: SeedCatalogData.defaultUserProfile
        storeOpsDao.upsertUserProfile(current.copy(phone = phone, isLoggedIn = true).toEntity())
    }

    override suspend fun logout() = runInTransaction {
        val current = storeOpsDao.getUserProfile()?.toDomain() ?: SeedCatalogData.defaultUserProfile
        storeOpsDao.upsertUserProfile(current.copy(isLoggedIn = false).toEntity())
    }

    override suspend fun updateProfile(name: String, email: String, notificationsEnabled: Boolean) = runInTransaction {
        val current = storeOpsDao.getUserProfile()?.toDomain() ?: SeedCatalogData.defaultUserProfile
        storeOpsDao.upsertUserProfile(
            current.copy(
                name = name.trim().ifEmpty { current.name },
                email = email.trim().ifEmpty { current.email },
                notificationsEnabled = notificationsEnabled
            ).toEntity()
        )
    }

    override suspend fun topUpWallet(amount: Double) {
        if (amount <= 0.0) return
        runInTransaction {
            val current = storeOpsDao.getUserProfile()?.toDomain() ?: SeedCatalogData.defaultUserProfile
            storeOpsDao.upsertUserProfile(current.copy(walletBalance = current.walletBalance + amount).toEntity())
        }
    }

    override suspend fun deductWallet(amount: Double): Boolean = runInTransaction {
        val current = storeOpsDao.getUserProfile()?.toDomain() ?: SeedCatalogData.defaultUserProfile
        if (current.walletBalance < amount) return@runInTransaction false
        storeOpsDao.upsertUserProfile(current.copy(walletBalance = current.walletBalance - amount).toEntity())
        true
    }

    override suspend fun setCartQuantity(productId: String, variantId: String, quantity: Int) = runInTransaction {
        if (quantity <= 0) {
            cartDao.deleteItem(productId, variantId)
        } else {
            val existing = cartDao.getItem(productId, variantId)
            if (existing != null) {
                cartDao.updateQuantity(productId, variantId, quantity)
            } else {
                cartDao.upsert(CartItem(productId, variantId, quantity).toEntity())
            }
        }
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }

    override suspend fun toggleNotifyProduct(productId: String): Boolean = runInTransaction {
        if (storeOpsDao.isProductNotified(productId)) {
            storeOpsDao.removeNotifySubscription(productId)
            false
        } else {
            storeOpsDao.addNotifySubscription(NotifySubscriptionEntity(productId))
            true
        }
    }

    override suspend fun toggleSaveForLater(productId: String): Boolean = runInTransaction {
        if (storeOpsDao.isProductSaved(productId)) {
            storeOpsDao.removeSavedForLater(productId)
            false
        } else {
            storeOpsDao.addSavedForLater(SavedForLaterEntity(productId))
            true
        }
    }

    override suspend fun saveAddress(address: SavedAddress) = runInTransaction {
        if (address.isDefault) {
            storeOpsDao.clearDefaultAddresses()
        }
        storeOpsDao.upsertAddress(address.toEntity())
    }

    override suspend fun setDefaultAddress(addressId: String) = runInTransaction {
        storeOpsDao.clearDefaultAddresses()
        storeOpsDao.setDefaultAddress(addressId)
    }

    override suspend fun deleteAddress(addressId: String) = runInTransaction {
        storeOpsDao.deleteAddress(addressId)
        val remaining = storeOpsDao.getAddresses()
        if (remaining.isNotEmpty() && remaining.none { it.isDefault }) {
            storeOpsDao.setDefaultAddress(remaining.first().id)
        }
    }

    override suspend fun placeOrder(
        address: SavedAddress,
        slot: DeliverySlot,
        paymentMethodLabel: String,
        paymentRef: String,
        items: List<OrderLineItem>,
        itemTotal: Double,
        deliveryFee: Double,
        totalSavings: Double,
        grandTotal: Double,
        deductWalletAmount: Double,
        clearCart: Boolean
    ): OrderRecord = runInTransaction {
        // 1. Atomically verify and deduct wallet balance if paying via QuickKart Wallet
        if (deductWalletAmount > 0.0) {
            val profile = storeOpsDao.getUserProfile()?.toDomain()
                ?: SeedCatalogData.defaultUserProfile
            if (profile.walletBalance + 0.001 < deductWalletAmount) {
                throw IllegalStateException("Insufficient Metl quick Wallet balance")
            }
            val updatedBalance = (profile.walletBalance - deductWalletAmount).coerceAtLeast(0.0)
            storeOpsDao.upsertUserProfile(profile.copy(walletBalance = updatedBalance).toEntity())
        }

        // 2. Generate a collision-free Order ID
        var orderId: String
        var attempts = 0
        do {
            orderId = if (attempts < 10) {
                "QK-${Random.nextInt(100000, 999999)}"
            } else {
                "QK-${System.currentTimeMillis() % 1_000_000L}-${Random.nextInt(100, 999)}"
            }
            attempts++
        } while (storeOpsDao.getOrderById(orderId) != null)

        val createdNow = System.currentTimeMillis()
        val expectedMillis = if (slot.isExpress) {
            createdNow + 900_000L // +15 mins
        } else {
            createdNow + 14_400_000L // +4 hours
        }
        val sequencedOrderItems = DarkStoreCategorySequencer.sortOrderItems(
            items.map { it.copy(itemStatus = "ACTIVE") }
        )
        val record = OrderRecord(
            id = orderId,
            createdAtMillis = createdNow,
            status = OrderStatus.PLACED,
            addressSnapshot = "${address.label}: ${address.shortSummary}",
            deliverySlotLabel = "${slot.label} (${slot.timeRange})",
            paymentMethodLabel = paymentMethodLabel,
            paymentRef = paymentRef,
            items = sequencedOrderItems,
            itemTotal = itemTotal,
            deliveryFee = deliveryFee,
            totalSavings = totalSavings,
            grandTotal = grandTotal,
            expectedDeliveryMillis = expectedMillis
        )
        storeOpsDao.upsertOrder(record.toEntity())

        // 3. Deduct variant stock cleanly via in-place UPDATE (never REPLACE, so cart_items never cascade-delete)
        items.groupBy { it.productId }.forEach { (pid, orderedLines) ->
            val entity = productDao.getById(pid) ?: return@forEach
            val updatedVariants = entity.variants.map { variant ->
                val qtyOrdered = orderedLines.filter { it.variantId == variant.id }.sumOf { it.quantity }
                if (qtyOrdered > 0) {
                    variant.copy(stock = (variant.stock - qtyOrdered).coerceAtLeast(0))
                } else {
                    variant
                }
            }
            productDao.updateVariants(pid, updatedVariants)
        }

        // 4. Clear cart only for full-cart checkout (preserve cart for isolated Buy Now orders)
        if (clearCart) {
            cartDao.clearCart()
        }
        record
    }

    override suspend fun upsertProduct(product: Product) {
        productDao.upsertSafe(product.toEntity())
    }

    override suspend fun deleteProduct(productId: String) {
        productDao.deleteById(productId)
    }

    override suspend fun upsertCategory(category: Category) {
        categoryDao.upsertSafe(category.toEntity())
    }

    override suspend fun deleteCategory(categoryId: String) {
        categoryDao.deleteById(categoryId)
    }

    override suspend fun upsertBrand(brand: Brand) {
        if (brandDao.getById(brand.id) != null) {
            brandDao.updateBrandDetails(
                id = brand.id,
                name = brand.name,
                tagline = brand.tagline,
                badgeText = brand.badgeText,
                colorHex = brand.colorHex,
                logoUrl = brand.logoUrl
            )
        } else {
            brandDao.insertAllIgnore(listOf(brand.toEntity()))
        }
    }

    override suspend fun deleteBrand(brandId: String) {
        brandDao.deleteById(brandId)
    }

    override suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        runInTransaction {
            val existing = storeOpsDao.getOrderById(orderId)?.toDomain() ?: return@runInTransaction
            if (existing.status == status) return@runInTransaction

            val isWalletPaid = existing.paymentMethodLabel.contains("Wallet", ignoreCase = true) ||
                existing.paymentRef.startsWith("QK_WALLET", ignoreCase = true) ||
                existing.paymentRef.startsWith("DEMO_WALLET", ignoreCase = true)

            val transitioningToCancelled = existing.status != OrderStatus.CANCELLED && status == OrderStatus.CANCELLED
            val reopeningFromCancelled = existing.status == OrderStatus.CANCELLED && status != OrderStatus.CANCELLED

            if (transitioningToCancelled) {
                // Restore ordered stock back to inventory
                existing.items.groupBy { it.productId }.forEach { (pid, orderedLines) ->
                    val entity = productDao.getById(pid) ?: return@forEach
                    val restoredVariants = entity.variants.map { variant ->
                        val qtyOrdered = orderedLines.filter { it.variantId == variant.id }.sumOf { it.quantity }
                        if (qtyOrdered > 0) variant.copy(stock = variant.stock + qtyOrdered) else variant
                    }
                    productDao.updateVariants(pid, restoredVariants)
                }
                // Refund QuickKart Wallet if order was paid by wallet
                if (isWalletPaid && existing.grandTotal > 0.0) {
                    val profile = storeOpsDao.getUserProfile()?.toDomain()
                        ?: SeedCatalogData.defaultUserProfile
                    storeOpsDao.upsertUserProfile(
                        profile.copy(walletBalance = profile.walletBalance + existing.grandTotal).toEntity()
                    )
                }
            } else if (reopeningFromCancelled) {
                // Re-deduct stock and wallet if a cancelled order is re-activated
                existing.items.groupBy { it.productId }.forEach { (pid, orderedLines) ->
                    val entity = productDao.getById(pid) ?: return@forEach
                    val deductedVariants = entity.variants.map { variant ->
                        val qtyOrdered = orderedLines.filter { it.variantId == variant.id }.sumOf { it.quantity }
                        if (qtyOrdered > 0) {
                            variant.copy(stock = (variant.stock - qtyOrdered).coerceAtLeast(0))
                        } else {
                            variant
                        }
                    }
                    productDao.updateVariants(pid, deductedVariants)
                }
                if (isWalletPaid && existing.grandTotal > 0.0) {
                    val profile = storeOpsDao.getUserProfile()?.toDomain()
                        ?: SeedCatalogData.defaultUserProfile
                    storeOpsDao.upsertUserProfile(
                        profile.copy(walletBalance = (profile.walletBalance - existing.grandTotal).coerceAtLeast(0.0)).toEntity()
                    )
                }
            }

            val updatedItems = when (status) {
                OrderStatus.DELIVERED -> existing.items.map {
                    if (it.itemStatus == "CANCELLED" || it.itemStatus == "RETURNED") it else it.copy(itemStatus = "DELIVERED")
                }
                OrderStatus.CANCELLED -> existing.items.map { it.copy(itemStatus = "CANCELLED") }
                OrderStatus.RETURNED -> existing.items.map { it.copy(itemStatus = "RETURNED") }
                else -> existing.items.map { it.copy(itemStatus = "ACTIVE") }
            }
            val deliveredAt = if (status == OrderStatus.DELIVERED) {
                existing.deliveredAtMillis ?: System.currentTimeMillis()
            } else {
                existing.deliveredAtMillis
            }

            storeOpsDao.upsertOrder(
                existing.copy(
                    status = status,
                    items = updatedItems,
                    deliveredAtMillis = deliveredAt
                ).toEntity()
            )
        }
    }

    override suspend fun rateOrder(orderId: String, rating: Int, feedback: String) {
        runInTransaction {
            val existing = storeOpsDao.getOrderById(orderId)?.toDomain() ?: return@runInTransaction
            storeOpsDao.upsertOrder(
                existing.copy(
                    rating = rating.coerceIn(1, 5),
                    ratingFeedback = feedback.trim()
                ).toEntity()
            )
        }
    }

    override suspend fun requestOrderReturn(
        orderId: String,
        itemKeys: Set<String>,
        reason: String,
        isExchange: Boolean
    ) {
        runInTransaction {
            val existing = storeOpsDao.getOrderById(orderId)?.toDomain() ?: return@runInTransaction
            val targetKeys = itemKeys.ifEmpty {
                existing.items.map { "${it.productId}::${it.variantId}" }.toSet()
            }
            val updatedItems = existing.items.map { item ->
                val key = "${item.productId}::${item.variantId}"
                if (key in targetKeys) item.copy(itemStatus = "RETURNED") else item
            }
            val allReturned = updatedItems.all { it.itemStatus == "RETURNED" }
            val nextStatus = if (!isExchange && allReturned) OrderStatus.RETURNED else existing.status
            val reasonPrefix = if (isExchange) "Exchange requested: " else "Return requested: "

            if (!isExchange && existing.status != OrderStatus.RETURNED) {
                // Refund returned items value back to QuickKart Wallet for instant customer convenience
                val refundAmount = existing.items
                    .filter { "${it.productId}::${it.variantId}" in targetKeys && it.itemStatus != "RETURNED" }
                    .sumOf { it.unitPrice * it.quantity }
                if (refundAmount > 0.0) {
                    val profile = storeOpsDao.getUserProfile()?.toDomain()
                        ?: SeedCatalogData.defaultUserProfile
                    storeOpsDao.upsertUserProfile(
                        profile.copy(walletBalance = profile.walletBalance + refundAmount).toEntity()
                    )
                }
            }

            storeOpsDao.upsertOrder(
                existing.copy(
                    status = nextStatus,
                    items = updatedItems,
                    returnReason = "$reasonPrefix${reason.trim().ifBlank { "Customer requested" }}"
                ).toEntity()
            )
        }
    }

    override suspend fun updateStoreConfig(config: StoreConfig) {
        storeOpsDao.upsertStoreConfig(config.toEntity())
    }

    override suspend fun upsertDeliverySlot(slot: DeliverySlot) {
        storeOpsDao.upsertDeliverySlot(slot.toEntity())
    }

    override suspend fun deleteDeliverySlot(slotId: String) {
        storeOpsDao.deleteDeliverySlot(slotId)
    }
}
