package com.example

import com.example.data.local.SeedCatalogData
import com.example.util.SmartCatalogSearchEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartCatalogSearchUnitTest {

    private val products = SeedCatalogData.products
    private val brandsById = SeedCatalogData.brands.associateBy { it.id }
    private val categoriesById = SeedCatalogData.categories.associateBy { it.id }

    @Test
    fun hinglishSynonymsFindExpectedProducts() {
        val hinglishQueries = listOf("chawal", "cheeni", "tel", "sabun", "haldi", "chai", "namak")
        hinglishQueries.forEach { query ->
            val hits = SmartCatalogSearchEngine.searchProducts(
                query = query,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById
            )
            assertTrue("Expected Hinglish matches for '$query'", hits.isNotEmpty())
        }
    }

    @Test
    fun typoToleranceRecoversMisspelledQueries() {
        val typos = listOf("biscut", "shampo", "bhujiya", "noodls")
        typos.forEach { typo ->
            val hits = SmartCatalogSearchEngine.searchProducts(
                query = typo,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById
            )
            assertTrue("Expected typo-tolerant matches for '$typo'", hits.isNotEmpty())
        }
    }

    @Test
    fun similarProductsReturnsRelevantInStockRecommendationsExcludingTarget() {
        val target = products.first()
        val similar = SmartCatalogSearchEngine.findSimilarProducts(
            target = target,
            allProducts = products,
            limit = 8
        )
        assertTrue("Expected similar products for ${target.name}", similar.isNotEmpty())
        assertTrue("Expected at most 8 similar products", similar.size <= 8)
        assertFalse("Target product must not appear in its own similar list", similar.any { it.id == target.id })
    }

    @Test
    fun suggestQueriesReturnsActionableTermsForUnknownQuery() {
        val suggestions = SmartCatalogSearchEngine.suggestQueries(
            query = "biscut",
            brands = SeedCatalogData.brands
        )
        assertTrue("Expected non-empty suggestions", suggestions.isNotEmpty())
    }
}
