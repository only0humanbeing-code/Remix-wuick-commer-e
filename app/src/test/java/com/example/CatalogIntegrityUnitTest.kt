package com.example

import com.example.data.local.Converters
import com.example.data.local.ManufacturerLogoRegistry
import com.example.data.local.SeedCatalogData
import com.example.data.local.ShopCategoryTaxonomy
import com.example.data.local.toEntity
import com.example.ui.components.HOME_FILTER_ALL_ID
import com.example.ui.components.HomeCategoryFilters
import com.example.ui.components.SmartShoppingListMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogIntegrityUnitTest {

    @Test
    fun seedCatalogHasValidForeignKeysAndNoDuplicateIds() {
        val categoryIds = SeedCatalogData.categories.map { it.id }
        val brandIds = SeedCatalogData.brands.map { it.id }
        val productIds = SeedCatalogData.products.map { it.id }

        assertEquals("Duplicate category IDs", categoryIds.size, categoryIds.toSet().size)
        assertEquals("Duplicate brand IDs", brandIds.size, brandIds.toSet().size)
        assertEquals("Duplicate product IDs", productIds.size, productIds.toSet().size)

        val categorySet = categoryIds.toSet()
        val brandSet = brandIds.toSet()

        val missingCategories = SeedCatalogData.products
            .filter { it.categoryId !in categorySet }
            .map { "${it.id}->${it.categoryId}" }
        val missingBrands = SeedCatalogData.products
            .filter { it.brandId !in brandSet }
            .map { "${it.id}->${it.brandId}" }

        assertTrue("Products with unknown categoryId: $missingCategories", missingCategories.isEmpty())
        assertTrue("Products with unknown brandId: $missingBrands", missingBrands.isEmpty())

        val emptyVariants = SeedCatalogData.products.filter { it.variants.isEmpty() }.map { it.id }
        assertTrue("Products with empty variants: $emptyVariants", emptyVariants.isEmpty())

        SeedCatalogData.products.forEach { prod ->
            val vIds = prod.variants.map { it.id }
            assertEquals("Duplicate variant IDs in ${prod.id}", vIds.size, vIds.toSet().size)
        }
    }

    @Test
    fun moshiConvertersRoundTripSeedData() {
        val converters = Converters()
        val sampleProduct = SeedCatalogData.products.first()
        val variantsJson = converters.fromVariantList(sampleProduct.variants)
        val restoredVariants = converters.toVariantList(variantsJson)
        assertEquals(sampleProduct.variants.size, restoredVariants.size)
        assertEquals(sampleProduct.variants.first().id, restoredVariants.first().id)

        val sampleOrder = SeedCatalogData.sampleOrders.first()
        val itemsJson = converters.fromOrderItemList(sampleOrder.items)
        val restoredItems = converters.toOrderItemList(itemsJson)
        assertEquals(sampleOrder.items.size, restoredItems.size)
    }

    @Test
    fun taxonomyAndSmartShoppingListAreConsistent() {
        assertFalse(ShopCategoryTaxonomy.groups.isEmpty())
        val brandsById = SeedCatalogData.brands.associateBy { it.id }
        val categoriesById = SeedCatalogData.categories.associateBy { it.id }

        val attaMatches = SmartShoppingListMatcher.findCatalogMatchesForRequirement(
            query = "atta",
            products = SeedCatalogData.products,
            brandsById = brandsById,
            categoriesById = categoriesById
        )
        assertTrue("Expected atta matches", attaMatches.isNotEmpty())

        val entityCount = SeedCatalogData.products.map { it.toEntity() }.size
        assertEquals(SeedCatalogData.products.size, entityCount)
    }

    @Test
    fun sixtyThreeInvoiceCatalogHasAccurateDisambiguationsOriginsAndTaxonomy() {
        val products = SeedCatalogData.products
        val brands = SeedCatalogData.brands
        assertEquals(1309, products.size)
        assertEquals(178, brands.size)

        // Every (shopCategory, subCategory) must exist in ShopCategoryTaxonomy
        val validPairs = ShopCategoryTaxonomy.groups.flatMap { g ->
            g.subcategories.map { sub -> g.title to sub }
        }.toSet()
        val invalidTaxonomy = products.filter { (it.shopCategory to it.subCategory) !in validPairs }
        assertTrue(
            "Invalid taxonomy pairs: ${invalidTaxonomy.take(5).map { "${it.id}:${it.shopCategory}>${it.subCategory}" }}",
            invalidTaxonomy.isEmpty()
        )

        // Every manufacturer badge includes an origin country and bullet separator
        brands.forEach { brand ->
            assertTrue(
                "Expected origin badge with '•' on ${brand.name}, got '${brand.badgeText}'",
                brand.badgeText.contains("•")
            )
        }

        // Verify tricky brand/manufacturer disambiguations (no mix-ups!)
        val byId = products.associateBy { it.id }
        assertEquals("brand_kissan_mills", byId.getValue("art_104575359").brandId)
        assertEquals("brand_veeba", byId.getValue("art_104579645").brandId)
        assertEquals("Zyro", byId.getValue("art_104579645").subBrand)
        assertEquals("brand_pansari", byId.getValue("art_104500513").brandId)
        assertEquals("Oreal", byId.getValue("art_104500513").subBrand)
        assertEquals("brand_organic_tattva", byId.getValue("art_104568651").brandId)
        assertEquals("brand_godrej", byId.getValue("art_103668056").brandId)
        assertEquals("Park Avenue", byId.getValue("art_103668056").subBrand)
        assertEquals("brand_zydus", byId.getValue("art_103675348").brandId)
        assertEquals("Complan", byId.getValue("art_103675348").subBrand)

        // Verify zero keyword-collision category misclassifications
        assertEquals("Indian Mithai", byId.getValue("art_104541436").subCategory)
        assertEquals("Noodle, Pasta, Vermicelli", byId.getValue("art_103675761").subCategory)
        assertEquals("Snacks & Namkeen", byId.getValue("art_104465724").subCategory)

        // Verify non-veg flag on Prasuma Original Chicken Momos
        assertFalse(byId.getValue("art_103723925").isVeg)
        assertTrue(byId.getValue("art_104451753").isVeg)

        // Verify smart shopping list matcher works across common queries
        val brandsById = brands.associateBy { it.id }
        val categoriesById = SeedCatalogData.categories.associateBy { it.id }
        listOf("atta", "maida", "sooji", "ghee", "dal", "chips", "soap", "pen").forEach { q ->
            val matches = SmartShoppingListMatcher.findCatalogMatchesForRequirement(
                query = q,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById
            )
            assertTrue("Expected smart list matches for '$q'", matches.isNotEmpty())
        }
    }

    @Test
    fun allListedProductsSellAtMrpWithNoDiscount() {
        val products = SeedCatalogData.products
        assertTrue(products.isNotEmpty())
        products.forEach { product ->
            product.variants.forEach { variant ->
                assertEquals(
                    "Expected sellingPrice == mrp for ${product.id} (${product.name})",
                    variant.mrp,
                    variant.sellingPrice,
                    0.0001
                )
                assertEquals(
                    "Expected 0% discount for ${product.id}",
                    0,
                    variant.discountPercent
                )
                assertEquals(
                    "Expected 0.0 margin for ${product.id}",
                    0.0,
                    variant.marginPercent,
                    0.0001
                )
                assertEquals(
                    "Expected 0.0 savings for ${product.id}",
                    0.0,
                    variant.savingsAmount,
                    0.0001
                )
            }
        }
    }

    @Test
    fun manufacturerLogoRegistryStrictlyMapsAll50OfficialBrands() {
        val registeredIds = ManufacturerLogoRegistry.registeredBrandIds()
        assertEquals(50, registeredIds.size)

        val brandsById = SeedCatalogData.brands.associateBy { it.id }
        val resolvedDrawables = mutableSetOf<Int>()

        registeredIds.forEach { brandId ->
            val brand = brandsById[brandId]
            assertNotNull("Registered logo brandId $brandId missing from SeedCatalogData.brands", brand)
            val resById = ManufacturerLogoRegistry.resolveLogoRes(brand!!.id)
            val resByNameOnly = ManufacturerLogoRegistry.resolveLogoRes("", brand.name)
            assertNotNull("Expected drawable for $brandId", resById)
            assertEquals("Exact company name fallback must match id mapping for ${brand.name}", resById, resByNameOnly)
            assertTrue("Expected hasLogo=true for ${brand.name}", ManufacturerLogoRegistry.hasLogo(brand))
            resolvedDrawables.add(resById!!)
        }

        assertEquals("Each of the 50 manufacturers must map to a unique drawable", 50, resolvedDrawables.size)

        val unmatchedBrands = SeedCatalogData.brands.filter { it.id !in registeredIds }
        assertEquals(SeedCatalogData.brands.size - 50, unmatchedBrands.size)
        unmatchedBrands.forEach { brand ->
            assertNull(
                "Unregistered brand ${brand.id} (${brand.name}) must not receive another company's logo",
                ManufacturerLogoRegistry.resolveLogoRes(brand.id, brand.name)
            )
        }
    }

    @Test
    fun homeCategoryFiltersStrictlyScopeEveryDepartmentWithoutLeaks() {
        val products = SeedCatalogData.products
        val departmentOptions = HomeCategoryFilters.defaultOptions.filter { it.id != HOME_FILTER_ALL_ID }
        assertEquals(ShopCategoryTaxonomy.groups.size, departmentOptions.size)

        departmentOptions.forEach { option ->
            val title = option.shopCategoryTitle
            assertNotNull("Missing shopCategoryTitle for ${option.id}", title)
            val taxonomyGroup = ShopCategoryTaxonomy.findByTitle(title!!)
            assertNotNull("shopCategoryTitle '$title' not found in ShopCategoryTaxonomy", taxonomyGroup)

            val expectedSubs = HomeCategoryFilters.subcategoriesFor(option)
            assertEquals(taxonomyGroup!!.subcategories, expectedSubs)

            val filtered = HomeCategoryFilters.filterProducts(products, option.id)
            val leaked = filtered.filterNot { it.shopCategory.equals(title, ignoreCase = true) }
            assertTrue(
                "Department '$title' leaked ${leaked.size} products from other departments: " +
                    leaked.take(5).map { "${it.name} [${it.shopCategory} > ${it.subCategory}]" },
                leaked.isEmpty()
            )
        }

        val foodgrains = HomeCategoryFilters.filterProducts(products, "shop_foodgrains")
        assertTrue("Expected Foodgrains products to be non-empty", foodgrains.isNotEmpty())
        val allowedFoodgrainSubs = ShopCategoryTaxonomy.findByTitle("Foodgrains, Oil & Masala")!!.subcategories.toSet()
        val unexpectedSubs = foodgrains.map { it.subCategory }.toSet() - allowedFoodgrainSubs
        assertTrue("Unexpected Foodgrains subcategories: $unexpectedSubs", unexpectedSubs.isEmpty())
    }
}
