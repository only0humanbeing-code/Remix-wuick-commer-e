package com.example

import com.example.data.local.SeedCatalogData
import com.example.ui.components.PastOrderQuickFilter
import com.example.ui.components.PastOrdersBreakdownCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class PastOrdersBreakdownUnitTest {

    @Test
    fun allAislesHaveUniqueIdsAndStockedProducts() {
        val products = SeedCatalogData.products
        val tabs = PastOrdersBreakdownCatalog.aisleTabs

        assertTrue("Expected at least 10 curated aisles", tabs.size >= 10)
        assertTrue(
            "Duplicate aisle IDs detected",
            tabs.map { it.id }.toSet().size == tabs.size
        )

        tabs.forEach { tab ->
            val matched = products.filter(tab.matches)
            assertTrue(
                "Aisle '${tab.title}' (${tab.id}) should match at least 1 product",
                matched.isNotEmpty()
            )
            val populatedSubs = tab.subOptions.filter { sub -> matched.any(sub.matches) }
            assertTrue(
                "Aisle '${tab.title}' should have at least 2 populated sub-category breakdown options",
                populatedSubs.size >= 2
            )
        }
    }

    @Test
    fun filterAndRankPrioritizesPastOrdersAndSupportsQuickFilters() {
        val products = SeedCatalogData.products
        val snacksAisle = PastOrdersBreakdownCatalog.aisleTabs.first { it.id == "shop_snacks_branded" }
        val biscuitsProducts = PastOrdersBreakdownCatalog.filterAndRank(
            products = products,
            aisle = snacksAisle,
            selectedSubId = "biscuits_cookies",
            quickFilter = PastOrderQuickFilter.POPULAR,
            pastOrderedIds = emptySet(),
            cartProductIds = emptySet()
        )
        assertTrue("Expected biscuits breakdown to return items", biscuitsProducts.isNotEmpty())
        assertTrue(
            "All items in biscuits breakdown must be Biscuits & Cookies",
            biscuitsProducts.all { it.subCategory == "Biscuits & Cookies" }
        )

        val chosenPastId = biscuitsProducts.last().id
        val reranked = PastOrdersBreakdownCatalog.filterAndRank(
            products = products,
            aisle = snacksAisle,
            selectedSubId = "biscuits_cookies",
            quickFilter = PastOrderQuickFilter.POPULAR,
            pastOrderedIds = setOf(chosenPastId),
            cartProductIds = emptySet()
        )
        assertTrue(
            "Previously ordered item must bubble to the very top of its sub-category",
            reranked.first().id == chosenPastId
        )

        val under100 = PastOrdersBreakdownCatalog.filterAndRank(
            products = products,
            aisle = snacksAisle,
            selectedSubId = "biscuits_cookies",
            quickFilter = PastOrderQuickFilter.UNDER_100,
            pastOrderedIds = emptySet(),
            cartProductIds = emptySet()
        )
        assertTrue(
            "Under ₹100 quick filter must only include items <= ₹100",
            under100.all { it.defaultVariant.sellingPrice <= 100.0 }
        )

        val lowToHigh = PastOrdersBreakdownCatalog.filterAndRank(
            products = products,
            aisle = snacksAisle,
            selectedSubId = "biscuits_cookies",
            quickFilter = PastOrderQuickFilter.LOW_TO_HIGH,
            pastOrderedIds = emptySet(),
            cartProductIds = emptySet()
        )
        val inStockPrices = lowToHigh.filter { it.defaultVariant.isInStock }.map { it.defaultVariant.sellingPrice }
        assertTrue(
            "Low-to-high sort must be non-decreasing for in-stock items",
            inStockPrices.zipWithNext().all { (a, b) -> a <= b }
        )
    }
}
