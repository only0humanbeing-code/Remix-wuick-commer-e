package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.QuickKartDatabase
import com.example.data.local.SeedCatalogData
import com.example.data.local.ShopCategoryTaxonomy
import com.example.data.repository.PaymentMethodType
import com.example.data.repository.RoomQuickCommerceRepository
import com.example.model.OrderLineItem
import com.example.model.OrderStatus
import com.example.model.ProductFilterState
import com.example.model.SavedAddress
import com.example.model.SortOption
import com.example.viewmodel.QuickKartViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var db: QuickKartDatabase
    private lateinit var repository: RoomQuickCommerceRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, QuickKartDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        repository = RoomQuickCommerceRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `app name matches Metl quick`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Metl quick", appName)
    }

    @Test
    fun `invoice catalog has only real bill SKUs with zero legacy samples and valid tax and margin`() = runTest {
        repository.ensureSeeded()
        val categories = repository.categories.first()
        val brands = repository.brands.first()
        val products = repository.products.first()

        assertEquals(12, categories.size)
        assertEquals(178, brands.size)
        assertEquals(SeedCatalogData.products.size, products.size)
        assertEquals(1309, products.size)

        // Strict invoice integrity: no legacy p01..p281, no LOTS PASS service fee (100498731 / 100639901)
        assertTrue(products.all { it.id.startsWith("art_") && it.articleNo.isNotBlank() && it.hsnCode.isNotBlank() })
        assertFalse(products.any { it.id.startsWith("p") })
        assertFalse(products.any { it.articleNo == "100498731" || it.articleNo == "100639901" || it.hsnCode == "996819" })

        val uniqueArticles = products.map { it.articleNo }.toSet()
        assertEquals(products.size, uniqueArticles.size)

        // Every brand in catalog is backed by >= 1 product
        brands.forEach { brand ->
            assertTrue("Missing products for ${brand.name}", products.any { it.brandId == brand.id })
        }

        // All invoice items initialize at 0% margin so store owner sets margins manually
        products.forEach { prod ->
            val v = prod.defaultVariant
            assertEquals("Expected 0% initial margin on ${prod.name}", 0.0, v.marginPercent, 0.01)
            assertEquals("Expected sellingPrice == costIncTax on ${prod.name}", v.purchasePriceIncTax, v.sellingPrice, 0.01)
            assertTrue("Expected mrp >= sellingPrice on ${prod.name}", v.mrp >= v.sellingPrice)
        }

        // Verify GST slabs & summed quantities from the 10 purchase bills
        val bhujia400 = products.first { it.id == "art_104451753" }
        assertEquals(16, bhujia400.defaultVariant.stock)
        assertEquals(5.0, bhujia400.gstPercent, 0.01)
        assertEquals(98.68, bhujia400.defaultVariant.purchasePriceExclTax, 0.01)
        assertEquals(103.61, bhujia400.defaultVariant.purchasePriceIncTax, 0.01)

        val bonn85 = products.first { it.id == "art_104516018" }
        assertEquals(213, bonn85.defaultVariant.stock)

        val domsPencil = products.first { it.id == "art_104529093" }
        assertEquals(0.0, domsPencil.gstPercent, 0.01)

        val register = products.first { it.id == "art_104546448" }
        assertEquals(18.0, register.gstPercent, 0.01)

        val cokeCan = products.first { it.id == "art_104540356" }
        assertEquals(28.0, cokeCan.gstPercent, 0.01)
        assertEquals(12.0, cokeCan.cessPercent, 0.01)
        assertTrue("No SKU should exceed 28% GST slab", products.all { it.gstPercent <= 28.0 })

        // Verify Veeba Smart Tomato Ketchup 1 Kg pack details & bundled front/back photos
        val veebaKetchup = products.first { it.id == "art_103696493" }
        assertEquals("Veeba Smart Tomato Ketchup 1 Kg", veebaKetchup.name)
        assertEquals("brand_veeba", veebaKetchup.brandId)
        assertEquals("Veeba", veebaKetchup.subBrand)
        assertEquals("veeba_smart_ketchup_1kg", veebaKetchup.imageKey)
        assertTrue(veebaKetchup.isFeatured)
        assertEquals(160.0, veebaKetchup.defaultVariant.mrp, 0.01)
        assertEquals(52.79, veebaKetchup.defaultVariant.purchasePriceIncTax, 0.01)
        assertEquals(5.0, veebaKetchup.gstPercent, 0.01)
        assertTrue(veebaKetchup.description.contains("10018013001531"))
        assertTrue(veebaKetchup.description.contains("8906069406079"))
        assertEquals(
            R.drawable.prod_veeba_smart_ketchup_1kg_front,
            com.example.ui.components.resolveLocalProductDrawableRes(veebaKetchup.imageKey)
        )
        assertEquals(
            R.drawable.prod_veeba_smart_ketchup_1kg_back,
            com.example.ui.components.resolveLocalProductBackDrawableRes(veebaKetchup.imageKey)
        )
    }

    @Test
    fun `cart addresses and orders persist in Room repository`() = runTest {
        repository.ensureSeeded()

        val product = SeedCatalogData.products.first()
        val variant = product.defaultVariant
        repository.setCartQuantity(product.id, variant.id, 3)

        val cartItems = repository.cartItems.first()
        assertEquals(1, cartItems.size)
        assertEquals(3, cartItems.first().quantity)

        val newAddr = SavedAddress(
            id = "addr_test",
            label = "Parents",
            recipientName = "Meera Sharma",
            phone = "9876543211",
            houseFlat = "B-204",
            streetArea = "Koramangala 4th Block",
            landmark = "Near BDA Complex",
            city = "Bengaluru",
            pincode = "560034",
            isDefault = true
        )
        repository.saveAddress(newAddr)
        val addresses = repository.addresses.first()
        assertTrue(addresses.any { it.id == "addr_test" && it.isDefault })

        val slot = SeedCatalogData.defaultDeliverySlots.first()
        val order = repository.placeOrder(
            address = newAddr,
            slot = slot,
            paymentMethodLabel = PaymentMethodType.UPI.title,
            paymentRef = "RZP_DEMO_TEST",
            items = listOf(
                OrderLineItem(
                    productId = product.id,
                    productName = product.name,
                    variantId = variant.id,
                    variantLabel = variant.label,
                    mrp = variant.mrp,
                    unitPrice = variant.sellingPrice,
                    quantity = 3,
                    imageKey = product.imageKey,
                    colorHex = product.colorHex
                )
            ),
            itemTotal = variant.sellingPrice * 3,
            deliveryFee = 25.0,
            totalSavings = variant.savingsAmount * 3,
            grandTotal = variant.sellingPrice * 3 + 25.0
        )

        assertTrue(repository.cartItems.first().isEmpty())
        val orders = repository.orders.first()
        assertTrue(orders.any { it.id == order.id })

        repository.updateOrderStatus(order.id, OrderStatus.DELIVERED)
        assertEquals(OrderStatus.DELIVERED, repository.orders.first().first { it.id == order.id }.status)
    }

    @Test
    fun `login accepts demo OTP 1234 and rejects wrong OTP`() = runTest {
        repository.ensureSeeded()
        val vm = QuickKartViewModel(repository)

        var errorMsg: String? = null
        var loggedIn = false
        vm.verifyOtp("9876543210", "9999", { loggedIn = true }, { errorMsg = it })
        assertFalse(loggedIn)
        assertTrue(errorMsg != null)

        errorMsg = null
        vm.verifyOtp("9876543210", "1234", { loggedIn = true }, { errorMsg = it })
        assertTrue(loggedIn)
        assertEquals(null, errorMsg)
        assertTrue(repository.userProfile.first().isLoggedIn)
    }

    @Test
    fun `filter and sort state updates correctly`() = runTest {
        val filter = ProductFilterState(
            minPrice = 50,
            maxPrice = 200,
            minDiscountPercent = 15,
            minRating = 4.5,
            selectedBrands = setOf("brand_haldiram"),
            selectedPackSizes = setOf("400 g"),
            sortOption = SortOption.SAVINGS_HIGH,
            inStockOnly = true
        )
        assertEquals(6, filter.activeFilterCount)
    }

    @Test
    fun `product category and cart DAOs support relational queries search by article or hsn and cascade delete`() = runTest {
        repository.ensureSeeded()

        val catDao = db.categoryDao()
        val prodDao = db.productDao()
        val cartDao = db.cartDao()

        assertEquals(12, catDao.count())
        assertEquals(SeedCatalogData.products.size, prodDao.count())

        val staplesSearch = prodDao.search("103686263").first()
        assertTrue(staplesSearch.any { it.id == "art_103686263" })

        val hsnSearch = prodDao.search("22021010").first()
        assertTrue(hsnSearch.any { it.id == "art_104540356" })

        val details = prodDao.observeAllWithDetails().first()
        val bhujiaDetail = details.first { it.product.id == "art_104451753" }
        assertEquals("Snacks & Namkeen", bhujiaDetail.category?.name)
        assertEquals("Haldiram Snacks", bhujiaDetail.brand?.name)

        // Cart DAO relational query & quantity update
        repository.setCartQuantity("art_104451753", "art_104451753_v1", 2)
        assertEquals(2, cartDao.observeTotalQuantity().first())
        val cartWithProducts = cartDao.observeCartWithProducts().first()
        assertEquals(1, cartWithProducts.size)
        assertEquals("Haldiram Bhujia 400 g", cartWithProducts.first().product?.name)

        // Deleting product cascades to cart_items
        prodDao.deleteById("art_104451753")
        assertEquals(0, cartDao.observeTotalQuantity().first())
    }

    @Test
    fun `manufacturer products group into sub-brands and filter cleanly`() = runTest {
        repository.ensureSeeded()
        val products = repository.products.first()
        val haldiramSubBrands = products
            .filter { it.brandId == "brand_haldiram" }
            .map { it.subBrand }
            .toSet()

        assertTrue(haldiramSubBrands.contains("Haldiram's Bhujia"))
        assertTrue(haldiramSubBrands.contains("Haldiram's Namkeen"))
        assertTrue(haldiramSubBrands.contains("Haldiram's Mithai"))

        val vm = QuickKartViewModel(repository)
        vm.selectSubBrandFilter("brand_haldiram", "Haldiram's Bhujia")
        assertEquals("brand_haldiram", vm.filterState.value.brandId)
        assertEquals("Haldiram's Bhujia", vm.filterState.value.subBrand)

        vm.setCategoryWithinCurrentFilter("cat_snacks")
        assertEquals("brand_haldiram", vm.filterState.value.brandId)
        assertEquals("Haldiram's Bhujia", vm.filterState.value.subBrand)
        assertEquals("cat_snacks", vm.filterState.value.categoryId)
    }

    @Test
    fun `shop by category taxonomy preserves 16 groups aliases and invoice category mapping`() = runTest {
        repository.ensureSeeded()
        val products = repository.products.first()

        assertEquals(16, ShopCategoryTaxonomy.groups.size)
        val groupTitles = ShopCategoryTaxonomy.groups.map { it.title }
        assertTrue(
            groupTitles.containsAll(
                listOf(
                    "Electronic Appliances, Home & Kitchen Essentials",
                    "Bakery, Cake, Dairy & Fresh, Frozen",
                    "Body Care & Beauty",
                    "Baby Care, Female & Hygiene",
                    "Stationery, Toys & Gifts",
                    "Paper Goods & Disposables",
                    "Industrial & Catering",
                    "Ayurveda, Health & Wellness"
                )
            )
        )

        val populatedDepartments = listOf(
            "Foodgrains, Oil & Masala",
            "Bakery, Cake, Dairy & Fresh, Frozen",
            "Beverages",
            "Snacks & Branded Foods",
            "Body Care & Beauty",
            "Cleaning & Household",
            "Gourmet & World Food",
            "Stationery, Toys & Gifts",
            "Paper Goods & Disposables",
            "Industrial & Catering",
            "Ayurveda, Health & Wellness"
        )
        populatedDepartments.forEach { title ->
            assertTrue(
                "Expected invoice products in '$title'",
                products.any { it.shopCategory == title }
            )
        }

        // Verify typo-tolerant search aliases for newly added and renamed options
        assertTrue(
            ShopCategoryTaxonomy.matchesQuery(
                ShopCategoryTaxonomy.findByTitle("Stationery, Toys & Gifts")!!,
                "stationary"
            )
        )
        assertTrue(
            ShopCategoryTaxonomy.matchesQuery(
                ShopCategoryTaxonomy.findByTitle("Paper Goods & Disposables")!!,
                "paper goods & disposable"
            )
        )
        assertTrue(
            ShopCategoryTaxonomy.matchesQuery(
                ShopCategoryTaxonomy.findByTitle("Industrial & Catering")!!,
                "cattering"
            )
        )
        assertTrue(
            ShopCategoryTaxonomy.matchesQuery(
                ShopCategoryTaxonomy.findByTitle("Ayurveda, Health & Wellness")!!,
                "ayurveda health & wellness"
            )
        )

        val vm = QuickKartViewModel(repository)
        vm.selectShopCategoryFilter("Stationery, Toys & Gifts", "Notebooks, Pens & School Supplies")
        assertEquals("Stationery, Toys & Gifts", vm.filterState.value.shopCategory)
        assertEquals("Notebooks, Pens & School Supplies", vm.filterState.value.subCategory)
        vm.setSubCategoryWithinCurrentFilter("Office & Art Stationery")
        assertEquals("Stationery, Toys & Gifts", vm.filterState.value.shopCategory)
        assertEquals("Office & Art Stationery", vm.filterState.value.subCategory)
    }

    @Test
    fun `brands have internet logo urls and sub-brand resolver returns valid urls`() = runTest {
        repository.ensureSeeded()
        val brands = repository.brands.first()
        assertEquals(178, brands.size)
        assertTrue(brands.all { it.logoUrl.startsWith("https://") && !it.logoUrl.contains(".svg", ignoreCase = true) })

        // Every parent company uses its own unique domain logo — zero duplicate borrowed competitor logos
        val uniqueLogoUrls = brands.map { it.logoUrl }.toSet()
        assertEquals("Duplicate corporate logo URL detected across parent companies", brands.size, uniqueLogoUrls.size)

        // Consumer sub-brands must never be mixed into the top-level Parent Manufacturer list
        val consumerSubBrandsOnly = setOf(
            "Yoga Bar", "Best Foods", "Ching's Secret", "Smith & Jones", "Organic India",
            "Catch", "LuvIt", "Pitaara", "Mother's Recipe", "Garnier Men", "Beardo",
            "KamaSutra", "Margo", "FunFoods", "Tops", "MTR", "Paras", "Oleev Kitchen",
            "Just Coffee", "Just Milk", "Chefy's", "Aarzoo", "Double Chabi", "Nidhi",
            "Nutraj", "Chuk-De", "Thillai's", "Nuts About You", "Star Commercial Spices"
        )
        val topLevelNames = brands.map { it.name.lowercase() }.toSet()
        consumerSubBrandsOnly.forEach { subName ->
            assertFalse(
                "Consumer brand '$subName' must not appear in top-level Parent Manufacturers",
                subName.lowercase() in topLevelNames
            )
        }

        // Verify key consumer sub-brands map to their true corporate parent companies
        val products = repository.products.first()
        assertTrue(products.any { it.subBrand == "Yoga Bar" && it.brandId == "brand_itc" })
        assertTrue(products.any { it.subBrand == "Best Foods" && it.brandId == "brand_hul" })
        assertTrue(products.any { it.subBrand == "Ching's Secret" && it.brandId == "brand_tata" })
        assertTrue(products.any { it.subBrand == "Organic India" && it.brandId == "brand_tata" })
        assertTrue(products.any { it.subBrand == "Catch" && it.brandId == "brand_ds_group" })
        assertTrue(products.any { it.subBrand == "LuvIt" && it.brandId == "brand_ds_group" })
        assertTrue(products.any { it.subBrand == "Mother's Recipe" && it.brandId == "brand_desai_brothers" })
        assertTrue(products.any { it.subBrand == "Garnier" && it.brandId == "brand_loreal" })
        assertTrue(products.any { it.subBrand == "Beardo" && it.brandId == "brand_marico" })
        assertTrue(products.any { it.subBrand == "Margo" && it.brandId == "brand_jyothy_labs" })
        assertTrue(products.any { it.subBrand == "FunFoods" && it.brandId == "brand_droetker" })

        val hul = brands.first { it.id == "brand_hul" }
        val kissanLogo = com.example.ui.components.resolveSubBrandLogoUrl("Kissan", hul.logoUrl)
        assertTrue(kissanLogo.startsWith("https://"))
        assertTrue(kissanLogo.contains("commons.wikimedia.org"))

        val fallbackLogo = com.example.ui.components.resolveSubBrandLogoUrl("Custom Sub", hul.logoUrl)
        assertEquals(hul.logoUrl, fallbackLogo)
    }

    @Test
    fun `dals and pulses leaf filters match real rajdhani and agropure dals`() = runTest {
        repository.ensureSeeded()
        val dalProducts = repository.products.first()
            .filter { it.shopCategory == "Foodgrains, Oil & Masala" && it.subCategory == "Dals & Pulses" }

        assertTrue(dalProducts.size >= 14)
        val leaves = ShopCategoryTaxonomy.leafFiltersFor("Dals & Pulses")
        assertEquals(
            listOf("Cereals & Millets", "Toor, Channa & Moong Dal", "Urad & Other Dals"),
            leaves
        )

        assertTrue(dalProducts.any { ShopCategoryTaxonomy.matchesLeafFilter(it, "Toor, Channa & Moong Dal") })
        assertTrue(dalProducts.any { ShopCategoryTaxonomy.matchesLeafFilter(it, "Urad & Other Dals") })
    }

    @Test
    fun `unitRateLabel calculates accurate per kg and per litre rates`() {
        assertEquals("(₹190/kg)", com.example.util.FormatUtils.unitRateLabel(95.0, "500 g"))
        assertEquals("(₹168/kg)", com.example.util.FormatUtils.unitRateLabel(168.0, "1 kg - Pouch"))
        assertEquals("(₹111.67/kg)", com.example.util.FormatUtils.unitRateLabel(3350.0, "30 kg"))
        assertEquals("(₹17/L)", com.example.util.FormatUtils.unitRateLabel(102.0, "1 L Pack of 6"))
        assertEquals(null, com.example.util.FormatUtils.unitRateLabel(199.0, "1 Unit"))
    }

    @Test
    fun `save for later toggles persistence in Room repository`() = runTest {
        repository.ensureSeeded()
        assertTrue(repository.savedProductIds.first().isEmpty())

        val savedNow = repository.toggleSaveForLater("art_104451753")
        assertTrue(savedNow)
        assertTrue("art_104451753" in repository.savedProductIds.first())

        val savedAfterRemove = repository.toggleSaveForLater("art_104451753")
        assertFalse(savedAfterRemove)
        assertFalse("art_104451753" in repository.savedProductIds.first())
    }

    @Test
    fun `ensureSeeded purges legacy sample products and upgrades to real invoice catalog`() = runTest {
        assertTrue(SeedCatalogData.defaultUserProfile.isLoggedIn)
        // Simulate an existing database with a stale sample category, brand, and legacy product p11
        val cat = SeedCatalogData.categories.first()
        val brand = SeedCatalogData.brands.first()
        repository.upsertCategory(cat)
        repository.upsertBrand(brand)
        val legacyProduct = SeedCatalogData.products.first().copy(
            id = "p11",
            name = "Legacy Sample Milk",
            categoryId = cat.id,
            brandId = brand.id,
            articleNo = ""
        )
        repository.upsertProduct(legacyProduct)

        repository.ensureSeeded()

        val products = repository.products.first()
        assertFalse("Legacy product p11 must be purged", products.any { it.id == "p11" })
        assertEquals(12, repository.categories.first().size)
        assertEquals(178, repository.brands.first().size)
        assertEquals(SeedCatalogData.products.size, products.size)
        assertTrue(repository.userProfile.first().isLoggedIn)

        // Verify manually edited retailer margin & active cart survive subsequent ensureSeeded() runs without cascade loss
        val targetProd = products.first { it.id == "art_104451753" }
        val updatedVariant = targetProd.defaultVariant.copy(
            marginPercent = 15.0,
            sellingPrice = 119.0
        )
        repository.upsertProduct(targetProd.copy(variants = listOf(updatedVariant)))
        repository.setCartQuantity(targetProd.id, updatedVariant.id, 4)

        repository.ensureSeeded()

        val afterReseed = repository.products.first().first { it.id == "art_104451753" }
        assertEquals(15.0, afterReseed.defaultVariant.marginPercent, 0.01)
        assertEquals(119.0, afterReseed.defaultVariant.sellingPrice, 0.01)
        assertEquals(4, repository.cartItems.first().first { it.productId == "art_104451753" }.quantity)
    }

    @Test
    fun `all invoice product brands and sub-brands resolve to https non-svg internet urls`() = runTest {
        repository.ensureSeeded()
        val brandMap = repository.brands.first().associateBy { it.id }
        val products = repository.products.first()

        products.forEach { prod ->
            val parent = brandMap[prod.brandId]
            val resolved = com.example.ui.components.resolveSubBrandLogoUrl(prod.subBrand, parent?.logoUrl.orEmpty())
            assertTrue("Expected https logo URL for ${prod.name}", resolved.startsWith("https://"))
            assertFalse("Unexpected svg URL for ${prod.name}", resolved.contains(".svg", ignoreCase = true))
        }
    }

    @Test
    fun `delivery location helper searches localities resolves pincodes and parses shared addresses`() = runTest {
        repository.ensureSeeded()
        val addresses = repository.addresses.first()
        assertTrue("Expected at least 3 default saved addresses", addresses.size >= 3)

        assertEquals("Gurugram", com.example.util.DeliveryLocationHelper.resolveCityFromPincode("122506"))
        assertEquals("Rohtak", com.example.util.DeliveryLocationHelper.resolveCityFromPincode("124103"))
        assertEquals("Bengaluru", com.example.util.DeliveryLocationHelper.resolveCityFromPincode("560038"))

        val parsed = com.example.util.DeliveryLocationHelper.parseFreeformAddresses(
            rawText = "Shop no. 2, Sector 7, Farukh Nagar, Gurugram 122506\nPhone number: 8607704884",
            defaultRecipient = "Mahendra",
            defaultPhone = "9876543210"
        )
        assertEquals(1, parsed.size)
        assertEquals("8607704884", parsed.first().phone)
        assertEquals("122506", parsed.first().pincode)
        assertEquals("Gurugram", parsed.first().city)

        addresses.forEach { addr ->
            val badge = com.example.util.DeliveryLocationHelper.formatDistanceBadge(addr)
            assertTrue("Expected km suffix in badge '$badge'", badge.endsWith("km"))
        }
    }

    @Test
    fun `shopping cart viewModel supports add increment single-tap remove undo and persists across ViewModel recreation`() = runTest {
        repository.ensureSeeded()
        val vm1 = QuickKartViewModel(repository)
        val ketchup = repository.products.first().first { it.id == "art_103696493" }
        val bhujia = repository.products.first().first { it.id == "art_104451753" }

        // Add two products & increment ketchup to qty 3
        vm1.addOrIncrementCart(ketchup)
        vm1.addOrIncrementCart(ketchup)
        vm1.addOrIncrementCart(ketchup)
        vm1.addOrIncrementCart(bhujia)

        assertEquals(3, vm1.getQuantityInCart(ketchup.id, ketchup.defaultVariant.id))
        assertEquals(1, vm1.getQuantityInCart(bhujia.id, bhujia.defaultVariant.id))
        assertEquals(4, vm1.cartSummary.value.totalCount)

        // Single-tap remove clears ketchup regardless of quantity > 1 and records undo snapshot
        vm1.removeFromCart(ketchup.id, ketchup.defaultVariant.id)
        assertEquals(0, vm1.getQuantityInCart(ketchup.id, ketchup.defaultVariant.id))
        assertEquals(1, vm1.cartSummary.value.totalCount)
        assertEquals(3, vm1.lastRemovedCartItem.value?.previousQuantity)

        // Undo restores exact previous quantity
        vm1.undoLastCartRemoval()
        assertEquals(3, vm1.getQuantityInCart(ketchup.id, ketchup.defaultVariant.id))
        assertEquals(null, vm1.lastRemovedCartItem.value)
        assertEquals(4, vm1.cartSummary.value.totalCount)

        // Simulate navigation / recreation with a fresh ViewModel on the same local Room DB
        val vm2 = QuickKartViewModel(repository)
        assertEquals(3, vm2.getQuantityInCart(ketchup.id, ketchup.defaultVariant.id))
        assertEquals(1, vm2.getQuantityInCart(bhujia.id, bhujia.defaultVariant.id))
        assertEquals(4, vm2.cartSummary.value.totalCount)
    }

    @Test
    fun `itc brand catalog contains all 39 official brands with unique bundled drawables and clean invoice mapping`() = runTest {
        repository.ensureSeeded()
        val itcCatalog = com.example.data.local.ItcBrandCatalog.brands
        assertEquals(39, itcCatalog.size)

        // All 39 ITC brand names and bundled logo drawables must be unique and valid
        assertEquals(39, itcCatalog.map { it.name }.toSet().size)
        assertEquals(39, itcCatalog.map { it.logoRes }.toSet().size)
        assertTrue(com.example.data.local.ItcBrandCatalog.corporateLogoRes != 0)

        // Spot-check key ITC brands from every row of the official poster
        val expectedNames = listOf(
            "AIM", "Homelites", "Dazzle", "Mangaldeep", "Pranah",
            "Classmate", "Paperkraft", "EDW Essenza", "Dermafique", "Mother Sparsh",
            "Fiama", "Mint-o", "Candyman", "Vivel", "Engage",
            "Nimyle", "Savlon", "Shower to Shower", "Charmis", "Aashirvaad",
            "Sunfeast", "Bingo!", "Kitchens of India", "Sunfeast YiPPee!", "Sunfeast Dark Fantasy",
            "Mom's Magic", "Farmlite", "B Natural", "Sunfeast Milkshake", "Prasuma",
            "ITC Master Chef", "24 Mantra Organic", "Sunbean", "Farmland", "Sunrise Pure",
            "Right Shift", "Sunfeast Fantastik!", "Yoga Bar", "ITC Expert Food Solutions"
        )
        assertEquals(expectedNames, itcCatalog.map { it.name })

        // Every ITC brand resolves to its exact local drawable
        itcCatalog.forEach { info ->
            assertEquals(
                "Logo resolver mismatch for ${info.name}",
                info.logoRes,
                com.example.data.local.ItcBrandCatalog.resolveLocalDrawableRes(info.name)
            )
        }

        // Every invoice product under brand_itc maps into the new official ITC brand list (zero legacy names)
        val officialSet = expectedNames.toSet()
        val itcProducts = repository.products.first().filter { it.brandId == "brand_itc" }
        assertTrue(itcProducts.isNotEmpty())
        itcProducts.forEach { prod ->
            assertTrue(
                "Legacy ITC sub-brand '${prod.subBrand}' on '${prod.name}' is not in official ITC list",
                prod.subBrand in officialSet
            )
        }
    }

    @Test
    fun `hul brand catalog contains all 47 official brands with unique bundled drawables and clean invoice mapping`() = runTest {
        repository.ensureSeeded()
        val hulCatalog = com.example.data.local.HulBrandCatalog.brands
        assertEquals(47, hulCatalog.size)

        // All 47 HUL brand names and bundled logo drawables must be unique and valid
        assertEquals(47, hulCatalog.map { it.name }.toSet().size)
        assertEquals(47, hulCatalog.map { it.logoRes }.toSet().size)
        assertTrue(com.example.data.local.HulBrandCatalog.corporateLogoRes != 0)

        // Verify exact ordered list across Page 1 (14) + Page 2 unique (14) + Page 3 (19)
        val expectedNames = listOf(
            // Page 1: Skin Cleansing & Hair Care
            "Lifebuoy", "LUX", "Pears", "Dove", "Hamam", "Rexona", "Liril",
            "VWash", "Clinic Plus", "Sunsilk", "TRESemmé", "Indulekha",
            "Love Beauty & Planet", "Glow & Lovely",
            // Page 2: Skin Care, Oral Care & Wellbeing (unique additions)
            "POND'S", "Vaseline", "LAKMÉ", "NOVOLOGY", "Simple", "Happy Place",
            "ACNESQUAD", "ELLE 18", "closeup", "Pepsodent", "Lever āyush",
            "AXE", "OZiva", "Wellbeing Nutrition",
            // Page 3: Home Care, Foods & Refreshments
            "Vim", "Domex", "Cif", "Active Wheel", "Sunlight", "Surf excel",
            "Rin", "Comfort", "Hellmann's", "Kissan", "Knorr", "Boost",
            "Horlicks", "Lipton", "Brooke Bond Taj Mahal", "Brooke Bond Red Label",
            "Brooke Bond 3 Roses", "Brooke Bond Taaza", "Bru"
        )
        assertEquals(expectedNames, hulCatalog.map { it.name })

        // Every HUL brand resolves to its exact local drawable
        hulCatalog.forEach { info ->
            assertEquals(
                "Logo resolver mismatch for ${info.name}",
                info.logoRes,
                com.example.data.local.HulBrandCatalog.resolveLocalDrawableRes(info.name)
            )
        }

        // Every invoice product under brand_hul maps cleanly into official HUL brands (poster + real Unilever invoice brands)
        val officialSet = expectedNames.toSet() + setOf("Best Foods", "Camay", "Clear")
        val hulProducts = repository.products.first().filter { it.brandId == "brand_hul" }
        assertTrue(hulProducts.isNotEmpty())
        hulProducts.forEach { prod ->
            assertTrue(
                "Legacy HUL sub-brand '${prod.subBrand}' on '${prod.name}' is not in official HUL list",
                prod.subBrand in officialSet
            )
        }
    }

    @Test
    fun `pepsico brand catalog contains all 20 official brands with unique bundled drawables and clean invoice mapping`() = runTest {
        repository.ensureSeeded()
        val pepsiCatalog = com.example.data.local.PepsiCoBrandCatalog.brands
        assertEquals(20, pepsiCatalog.size)

        // All 20 PepsiCo India brand names and bundled logo drawables must be unique and valid
        assertEquals(20, pepsiCatalog.map { it.name }.toSet().size)
        assertEquals(20, pepsiCatalog.map { it.logoRes }.toSet().size)
        assertTrue(com.example.data.local.PepsiCoBrandCatalog.corporateLogoRes != 0)

        val expectedNames = listOf(
            // Beverages (13)
            "Pepsi", "Diet Pepsi", "7UP", "Nimbooz", "Mountain Dew", "Mirinda", "Slice",
            "Tropicana", "Aquafina", "Gatorade", "Sting", "Adrenaline Rush", "Lipton Ice Tea",
            // Foods & Snacks (7)
            "Lay's", "Kurkure", "Doritos", "Cheetos", "Uncle Chipps", "Red Rock Deli", "Quaker"
        )
        assertEquals(expectedNames, pepsiCatalog.map { it.name })

        // Every PepsiCo brand resolves to its exact bundled local drawable
        pepsiCatalog.forEach { info ->
            assertEquals(
                "Logo resolver mismatch for ${info.name}",
                info.logoRes,
                com.example.data.local.PepsiCoBrandCatalog.resolveLocalDrawableRes(info.name)
            )
        }

        // Every invoice product under brand_pepsico maps cleanly into the official 20-brand list
        val officialSet = expectedNames.toSet()
        val pepsiProducts = repository.products.first().filter { it.brandId == "brand_pepsico" }
        assertTrue(pepsiProducts.isNotEmpty())
        pepsiProducts.forEach { prod ->
            assertTrue(
                "Legacy PepsiCo sub-brand '${prod.subBrand}' on '${prod.name}' is not in official PepsiCo list",
                prod.subBrand in officialSet
            )
        }
    }

    @Test
    fun `britannia brand catalog contains all 14 official brands with unique bundled drawables and clean invoice mapping`() = runTest {
        repository.ensureSeeded()
        val britCatalog = com.example.data.local.BritanniaBrandCatalog.brands
        assertEquals(14, britCatalog.size)

        // All 14 Britannia brand names and bundled logo drawables must be unique and valid
        assertEquals(14, britCatalog.map { it.name }.toSet().size)
        assertEquals(14, britCatalog.map { it.logoRes }.toSet().size)
        assertTrue(com.example.data.local.BritanniaBrandCatalog.corporateLogoRes != 0)

        val expectedNames = listOf(
            "Marie Gold", "Toastea", "Pure Magic", "Little Hearts", "Nice Time",
            "NutriChoice", "Good Day", "50-50", "Milk Bikis", "Jim Jam",
            "Bourbon", "Treat", "Bakers Pride", "Digestive Biscuit"
        )
        assertEquals(expectedNames, britCatalog.map { it.name })

        // Every Britannia brand resolves to its exact bundled local drawable
        britCatalog.forEach { info ->
            assertEquals(
                "Logo resolver mismatch for ${info.name}",
                info.logoRes,
                com.example.data.local.BritanniaBrandCatalog.resolveLocalDrawableRes(info.name)
            )
        }

        // Every invoice product under brand_britannia maps cleanly into the official 14-brand list
        val officialSet = expectedNames.toSet()
        val britProducts = repository.products.first().filter { it.brandId == "brand_britannia" }
        assertTrue(britProducts.isNotEmpty())
        britProducts.forEach { prod ->
            assertTrue(
                "Legacy Britannia sub-brand '${prod.subBrand}' on '${prod.name}' is not in official Britannia list",
                prod.subBrand in officialSet
            )
        }
    }

    @Test
    fun `dabur brand catalog contains all 9 official brands with unique bundled drawables and clean invoice mapping`() = runTest {
        repository.ensureSeeded()
        val daburCatalog = com.example.data.local.DaburBrandCatalog.brands
        assertEquals(9, daburCatalog.size)

        // All 9 Dabur brand names and bundled logo drawables must be unique and valid
        assertEquals(9, daburCatalog.map { it.name }.toSet().size)
        assertEquals(9, daburCatalog.map { it.logoRes }.toSet().size)
        assertTrue(com.example.data.local.DaburBrandCatalog.corporateLogoRes != 0)

        val expectedNames = listOf(
            "Dabur Chyawanprash", "Dabur Red", "Dabur Honey",
            "Real Fruit Power", "Siens by Dabur", "Vatika Naturals",
            "Dabur Gulabari", "Dabur Glucose-D", "Dabur Health Juices"
        )
        assertEquals(expectedNames, daburCatalog.map { it.name })

        // Every Dabur brand resolves to its exact bundled local drawable
        daburCatalog.forEach { info ->
            assertEquals(
                "Logo resolver mismatch for ${info.name}",
                info.logoRes,
                com.example.data.local.DaburBrandCatalog.resolveLocalDrawableRes(info.name)
            )
        }

        // Every invoice product under brand_dabur maps cleanly into official Dabur brands (poster + real Dabur invoice brands)
        val officialSet = expectedNames.toSet() + setOf(
            "Dabur Amla", "Dabur Anmol", "Dabur Ayurveda", "Dabur Hajmola",
            "Dabur Hommade", "Dabur Pudin Hara", "Odonil", "Sani Fresh"
        )
        val daburProducts = repository.products.first().filter { it.brandId == "brand_dabur" }
        assertTrue(daburProducts.isNotEmpty())
        daburProducts.forEach { prod ->
            assertTrue(
                "Legacy Dabur sub-brand '${prod.subBrand}' on '${prod.name}' is not in official Dabur list",
                prod.subBrand in officialSet
            )
        }
    }

    @Test
    fun `editing category preserves products and editing product preserves active cart items`() = runTest {
        repository.ensureSeeded()
        val targetCat = repository.categories.first().first { it.id == "cat_snacks" }
        val snacksBefore = repository.products.first().count { it.categoryId == targetCat.id }
        assertTrue("Expected snacks products before category edit", snacksBefore > 0)

        // Updating an existing category must NOT trigger ON DELETE CASCADE on products
        repository.upsertCategory(targetCat.copy(subtitle = "Updated Crispy Snacks"))
        val snacksAfter = repository.products.first().count { it.categoryId == targetCat.id }
        assertEquals(snacksBefore, snacksAfter)
        assertEquals(
            "Updated Crispy Snacks",
            repository.categories.first().first { it.id == targetCat.id }.subtitle
        )

        // Updating an existing product must NOT cascade-delete it from active cart_items
        val bhujia = repository.products.first().first { it.id == "art_104451753" }
        repository.setCartQuantity(bhujia.id, bhujia.defaultVariant.id, 3)
        assertEquals(3, repository.cartItems.first().first { it.productId == bhujia.id }.quantity)

        val editedVariant = bhujia.defaultVariant.copy(marginPercent = 12.0, sellingPrice = 116.0)
        repository.upsertProduct(bhujia.copy(variants = listOf(editedVariant)))

        val cartAfterEdit = repository.cartItems.first()
        assertEquals(1, cartAfterEdit.size)
        assertEquals(3, cartAfterEdit.first().quantity)
        assertEquals(116.0, repository.products.first().first { it.id == bhujia.id }.defaultVariant.sellingPrice, 0.01)
    }

    @Test
    fun `cancelling wallet order restores variant stock and refunds wallet balance idempotently`() = runTest {
        repository.ensureSeeded()
        val prod = repository.products.first().first { it.id == "art_104451753" }
        val variant = prod.defaultVariant
        val stockBefore = variant.stock
        val walletBefore = repository.userProfile.first().walletBalance
        val addr = repository.addresses.first().first()
        val slot = repository.deliverySlots.first().first()

        val qty = 2
        val total = variant.sellingPrice * qty
        val order = repository.placeOrder(
            address = addr,
            slot = slot,
            paymentMethodLabel = PaymentMethodType.WALLET.title,
            paymentRef = "QK_WALLET_TEST",
            items = listOf(
                OrderLineItem(
                    productId = prod.id,
                    productName = prod.name,
                    variantId = variant.id,
                    variantLabel = variant.label,
                    mrp = variant.mrp,
                    unitPrice = variant.sellingPrice,
                    quantity = qty,
                    imageKey = prod.imageKey,
                    colorHex = prod.colorHex
                )
            ),
            itemTotal = total,
            deliveryFee = 0.0,
            totalSavings = variant.savingsAmount * qty,
            grandTotal = total,
            deductWalletAmount = total,
            clearCart = true
        )

        assertEquals(stockBefore - qty, repository.products.first().first { it.id == prod.id }.defaultVariant.stock)
        assertEquals(walletBefore - total, repository.userProfile.first().walletBalance, 0.01)

        // Cancel order -> stock restored + wallet refunded
        repository.updateOrderStatus(order.id, OrderStatus.CANCELLED)
        assertEquals(stockBefore, repository.products.first().first { it.id == prod.id }.defaultVariant.stock)
        assertEquals(walletBefore, repository.userProfile.first().walletBalance, 0.01)

        // Re-cancelling an already cancelled order must be idempotent (no double refund / restock)
        repository.updateOrderStatus(order.id, OrderStatus.CANCELLED)
        assertEquals(stockBefore, repository.products.first().first { it.id == prod.id }.defaultVariant.stock)
        assertEquals(walletBefore, repository.userProfile.first().walletBalance, 0.01)

        // Reopening from CANCELLED -> PACKING re-deducts stock and wallet cleanly
        repository.updateOrderStatus(order.id, OrderStatus.PACKING)
        assertEquals(stockBefore - qty, repository.products.first().first { it.id == prod.id }.defaultVariant.stock)
        assertEquals(walletBefore - total, repository.userProfile.first().walletBalance, 0.01)
    }

    @Test
    fun `isolated buy now checkout preserves cart prevents double-tap duplicates and rounds paise accurately`() = runTest {
        repository.ensureSeeded()
        val capturedPayloads = mutableListOf<com.example.data.repository.RazorpayOrderPayload>()
        var gate: kotlinx.coroutines.CompletableDeferred<Unit>? = null
        val controlledGateway = object : com.example.data.repository.PaymentGateway {
            override suspend fun processPayment(
                payload: com.example.data.repository.RazorpayOrderPayload
            ): com.example.data.repository.PaymentResult {
                capturedPayloads.add(payload)
                gate?.await()
                return com.example.data.repository.PaymentResult.Success(
                    transactionRef = "TEST_REF_${capturedPayloads.size}",
                    gatewayName = "TestGateway"
                )
            }
        }

        val vm = QuickKartViewModel(repository, controlledGateway)
        val cartProd = repository.products.first().first { it.id == "art_104451753" }
        val buyNowProd = repository.products.first().first { it.id == "art_103696493" }
        val buyNowStockBefore = buyNowProd.defaultVariant.stock
        val addr = repository.addresses.first().first()
        val slot = repository.deliverySlots.first().first()

        // Put cartProd in the regular cart first
        vm.addOrIncrementCart(cartProd)
        assertEquals(1, vm.cartItems.value.size)

        // Prepare isolated Buy Now checkout for buyNowProd
        var navigated = false
        vm.prepareBuyNowCheckout(buyNowProd, buyNowProd.defaultVariant.id) { navigated = true }
        assertTrue(navigated)
        assertTrue(vm.isBuyNowMode.value)
        assertEquals(1, vm.checkoutSummary.value.totalCount)
        assertEquals(buyNowProd.id, vm.checkoutSummary.value.items.first().product.id)

        // Rapid double-tap on Place Order while first payment is still in-flight
        val firstGate = kotlinx.coroutines.CompletableDeferred<Unit>()
        gate = firstGate
        var placedCount = 0
        vm.placeOrder(addr, slot, PaymentMethodType.UPI) { placedCount++ }
        vm.placeOrder(addr, slot, PaymentMethodType.UPI) { placedCount++ }
        assertTrue(vm.isProcessingOrder.value)
        assertEquals("Second rapid tap must be ignored while processing", 1, capturedPayloads.size)

        firstGate.complete(Unit)
        assertEquals(1, placedCount)
        assertFalse(vm.isProcessingOrder.value)
        assertFalse(vm.isBuyNowMode.value)

        // Regular cart item must remain completely untouched while Buy Now item stock decremented by 1
        assertEquals(1, repository.cartItems.first().size)
        assertEquals(cartProd.id, repository.cartItems.first().first().productId)
        assertEquals(
            buyNowStockBefore - 1,
            repository.products.first().first { it.id == buyNowProd.id }.defaultVariant.stock
        )

        // Verify accurate paise rounding (no floating-point truncation)
        val expectedGrandTotal = buyNowProd.defaultVariant.sellingPrice +
            (if (buyNowProd.defaultVariant.sellingPrice >= vm.storeConfig.value.freeDeliveryThreshold) 0.0 else vm.storeConfig.value.baseDeliveryFee) +
            slot.fee
        assertEquals(Math.round(expectedGrandTotal * 100.0), capturedPayloads.first().amountPaise)
    }

    @Test
    fun `aerated beverages split 28 percent GST plus 12 percent cess and all SKUs have MRP at or above cost`() = runTest {
        repository.ensureSeeded()
        val products = repository.products.first()

        val cokeZero = products.first { it.id == "art_104540348" }
        val cokeClassic = products.first { it.id == "art_104540356" }
        assertEquals(28.0, cokeZero.gstPercent, 0.01)
        assertEquals(12.0, cokeZero.cessPercent, 0.01)
        assertTrue(cokeZero.description.contains("28% GST + 12% Cess"))

        assertEquals(28.0, cokeClassic.gstPercent, 0.01)
        assertEquals(12.0, cokeClassic.cessPercent, 0.01)
        assertTrue(cokeClassic.description.contains("28% GST + 12% Cess"))

        products.forEach { prod ->
            prod.variants.forEach { v ->
                assertTrue(
                    "MRP (${v.mrp}) must be >= costIncTax (${v.purchasePriceIncTax}) for ${prod.name}",
                    v.mrp >= v.purchasePriceIncTax
                )
            }
        }
    }

    @Test
    fun `MainActivity launches and renders without runtime crashes`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun `empty product variants never crash defaultVariant and custom admin brand survives ensureSeeded`() = runTest {
        repository.ensureSeeded()

        val emptyVariantProd = SeedCatalogData.products.first().copy(
            id = "custom_empty_var",
            variants = emptyList()
        )
        assertEquals("default", emptyVariantProd.defaultVariant.id)
        assertFalse(emptyVariantProd.anyVariantInStock)

        val customBrand = com.example.model.Brand(
            id = "custom_brand_test01",
            name = "Regional Organics",
            tagline = "Farm fresh",
            badgeText = "Local",
            colorHex = 0xFF15803D
        )
        repository.upsertBrand(customBrand)
        repository.ensureSeeded()

        assertTrue(
            "Custom empty admin brand must survive ensureSeeded()",
            repository.brands.first().any { it.id == "custom_brand_test01" }
        )
    }

    @Test
    fun `banner icon and photo drawables decode safely within mobile texture limits`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resIds = listOf(
            R.drawable.app_icon_fg,
            R.drawable.img_banner_fresh,
            R.drawable.img_banner_dairy,
            R.drawable.img_banner_snacks,
            R.drawable.img_empty_cart,
            R.drawable.prod_veeba_smart_ketchup_1kg_front,
            R.drawable.prod_veeba_smart_ketchup_1kg_back
        )
        resIds.forEach { resId ->
            val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeResource(context.resources, resId, opts)
            assertTrue("Expected positive width for drawable $resId", opts.outWidth > 0)
            assertTrue("Expected positive height for drawable $resId", opts.outHeight > 0)
            assertTrue(
                "Expected drawable $resId max dimension <= 960px, got ${opts.outWidth}x${opts.outHeight}",
                opts.outWidth <= 960 && opts.outHeight <= 960
            )
        }
    }

    @Test
    fun `navigation route builders encode special characters cleanly for single decode`() {
        val brandRoute = com.example.ui.QuickKartRoutes.brandProducts("brand_itc", "Sunfeast & YiPPee! 100%")
        assertTrue(brandRoute.startsWith("brand_products/brand_itc/"))
        val rawArg = brandRoute.substringAfter("brand_products/brand_itc/")
        assertEquals("Sunfeast & YiPPee! 100%", android.net.Uri.decode(rawArg))

        val subCatRoute = com.example.ui.QuickKartRoutes.subCategoryProducts("Foodgrains, Oil & Masala", "100% Pure + Atta")
        val segments = subCatRoute.removePrefix("subcategory_products/").split("/")
        assertEquals(2, segments.size)
        assertEquals("Foodgrains, Oil & Masala", android.net.Uri.decode(segments[0]))
        assertEquals("100% Pure + Atta", android.net.Uri.decode(segments[1]))
    }

    @Test
    fun `real multi-threaded Room database never deadlocks on re-seed or transactional mutations`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Intentionally use Room's default background query & transaction executors (NO Runnable::run!)
        // to mirror real Android mobile devices and catch any Flow-inside-withTransaction deadlock.
        val realThreadedDb = Room.inMemoryDatabaseBuilder(context, QuickKartDatabase::class.java).build()
        val realRepo = RoomQuickCommerceRepository(realThreadedDb)
        try {
            kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withTimeout(15_000L) {
                    // 1. First cold launch seed
                    realRepo.ensureSeeded()
                    // 2. Second launch / app update re-seed (previously deadlocked forever!)
                    realRepo.ensureSeeded()

                    // 3. Profile, auth, and wallet mutations inside transactions
                    realRepo.loginWithPhone("9876543210")
                    realRepo.updateProfile("Aarav K.", "aarav@quickkart.in", true)
                    realRepo.topUpWallet(500.0)
                    assertTrue(realRepo.deductWallet(50.0))

                    // 4. Notify & Save for Later toggles
                    val prod = realRepo.products.first().first { it.id == "art_104451753" }
                    assertTrue(realRepo.toggleNotifyProduct(prod.id))
                    assertFalse(realRepo.toggleNotifyProduct(prod.id))
                    assertTrue(realRepo.toggleSaveForLater(prod.id))
                    assertFalse(realRepo.toggleSaveForLater(prod.id))

                    // 5. Cart + Address save/delete
                    realRepo.setCartQuantity(prod.id, prod.defaultVariant.id, 2)
                    val tempAddr = SavedAddress(
                        id = "addr_mt_temp",
                        label = "Temp",
                        recipientName = "Tester",
                        phone = "9876543210",
                        houseFlat = "101",
                        streetArea = "MG Road",
                        landmark = "Metro",
                        city = "Gurugram",
                        pincode = "122001",
                        isDefault = true
                    )
                    realRepo.saveAddress(tempAddr)
                    realRepo.deleteAddress(tempAddr.id)
                    assertTrue(realRepo.addresses.first().any { it.isDefault })

                    // 6. Wallet order placement + cancel refund + reopen re-deduction
                    val addr = realRepo.addresses.first().first()
                    val slot = realRepo.deliverySlots.first().first()
                    val variant = prod.defaultVariant
                    val order = realRepo.placeOrder(
                        address = addr,
                        slot = slot,
                        paymentMethodLabel = PaymentMethodType.WALLET.title,
                        paymentRef = "QK_WALLET_MT",
                        items = listOf(
                            OrderLineItem(
                                productId = prod.id,
                                productName = prod.name,
                                variantId = variant.id,
                                variantLabel = variant.label,
                                mrp = variant.mrp,
                                unitPrice = variant.sellingPrice,
                                quantity = 1,
                                imageKey = prod.imageKey,
                                colorHex = prod.colorHex
                            )
                        ),
                        itemTotal = variant.sellingPrice,
                        deliveryFee = 0.0,
                        totalSavings = variant.savingsAmount,
                        grandTotal = variant.sellingPrice,
                        deductWalletAmount = variant.sellingPrice,
                        clearCart = true
                    )
                    realRepo.updateOrderStatus(order.id, OrderStatus.CANCELLED)
                    realRepo.updateOrderStatus(order.id, OrderStatus.PACKING)
                    assertEquals(
                        OrderStatus.PACKING,
                        realRepo.orders.first().first { it.id == order.id }.status
                    )

                    realRepo.logout()
                    assertFalse(realRepo.userProfile.first().isLoggedIn)
                }
            }
        } finally {
            realThreadedDb.close()
        }
    }

    @Test
    fun `room converters round-trip KSP Moshi adapters and survive malformed json`() {
        val converters = com.example.data.local.Converters()
        val sampleVariants = SeedCatalogData.products.first().variants
        val encoded = converters.fromVariantList(sampleVariants)
        assertEquals(sampleVariants, converters.toVariantList(encoded))
        assertTrue(converters.toVariantList("{corrupt_json").isEmpty())
        assertTrue(converters.toReviewList("not_json").isEmpty())
        assertTrue(converters.toOrderItemList("").isEmpty())
        assertEquals(OrderStatus.PLACED, converters.toOrderStatus("UNKNOWN_STATUS"))
    }
}
