package com.example.data.ai

import com.example.model.Brand
import com.example.model.Category
import com.example.model.Product
import com.example.model.SupportDepartment
import com.example.util.SmartCatalogSearchEngine

data class AiMatchedIngredient(
    val ingredientName: String,
    val neededQuantity: String,
    val reason: String,
    val isOptional: Boolean = false,
    val matchedProduct: Product? = null,
    val alternateProducts: List<Product> = emptyList()
)

data class AiMealKit(
    val recipeName: String,
    val tagline: String,
    val cuisine: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val proteinGrams: Int,
    val difficulty: String,
    val estimatedBudgetInr: Int,
    val chefTip: String,
    val ingredients: List<AiMatchedIngredient>,
    val steps: List<String>
)

enum class AiVisionMode(val label: String, val subtitle: String, val promptHint: String) {
    FRIDGE_PANTRY(
        label = "Fridge / Pantry",
        subtitle = "Spot what's missing & restock fast",
        promptHint = "Scan this fridge, shelf, or pantry photo. List visible items and suggest essential missing Indian kitchen staples or meal completers to order."
    ),
    DISH_RECIPE(
        label = "Dish Photo",
        subtitle = "Reverse-engineer ingredients from any dish",
        promptHint = "Identify the dish in this photo and extract the grocery ingredients needed to cook it at home."
    ),
    SHOPPING_SLIP(
        label = "Handwritten List",
        subtitle = "Convert paper notes & bills into cart items",
        promptHint = "Read every grocery item on this handwritten slip, note, or printed list (including Hinglish names) and output clean searchable product names."
    )
}

data class AiVisionScanResult(
    val sceneTitle: String,
    val summary: String,
    val detectedItems: List<String>,
    val suggestedToOrder: List<AiMatchedIngredient>,
    val mealIdea: String
)

data class AiCartRecommendation(
    val query: String,
    val reason: String,
    val tag: String,
    val matchedProduct: Product? = null
)

data class AiCartDoctorResult(
    val balanceScore: Int,
    val headline: String,
    val mealInspiration: String,
    val savingsTip: String,
    val missingPairings: List<AiCartRecommendation>,
    val smartWarnings: List<String>
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val recommendedProducts: List<Product> = emptyList(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val shouldOfferHumanHandoff: Boolean = false,
    val suggestedDepartment: SupportDepartment? = null
)

data class AiProductInsight(
    val headline: String,
    val healthNote: String,
    val storageHack: String,
    val bestPairing: String,
    val quickRecipeTitle: String,
    val quickRecipeLine: String,
    val pairingQueries: List<String>,
    val matchedPairings: List<Product> = emptyList()
)

object AiCatalogMatcher {

    fun matchQueryToProducts(
        query: String,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>,
        excludeIds: Set<String> = emptySet(),
        limit: Int = 3
    ): List<Product> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || products.isEmpty()) return emptyList()

        val ranked = products.asSequence()
            .filter { it.id !in excludeIds && it.anyVariantInStock }
            .mapNotNull { product ->
                val score = SmartCatalogSearchEngine.scoreProduct(
                    product = product,
                    query = trimmed,
                    brandName = brandsById[product.brandId]?.name.orEmpty(),
                    categoryName = categoriesById[product.categoryId]?.name.orEmpty()
                )
                if (score > 0) product to score else null
            }
            .sortedWith(
                compareByDescending<Pair<Product, Int>> { it.second }
                    .thenByDescending { it.first.isFeatured }
                    .thenByDescending { it.first.rating }
            )
            .take(limit)
            .map { it.first }
            .toList()

        if (ranked.isNotEmpty()) return ranked

        // Fallback: try individual meaningful tokens so phrases like "fresh coriander bunch" still match "coriander"
        val tokens = SmartCatalogSearchEngine.tokenize(trimmed)
            .filter { it.length >= 3 && it !in GENERIC_STOP_WORDS }
            .sortedByDescending { it.length }

        for (token in tokens) {
            val hit = products.asSequence()
                .filter { it.id !in excludeIds && it.anyVariantInStock }
                .mapNotNull { product ->
                    val score = SmartCatalogSearchEngine.scoreProduct(
                        product = product,
                        query = token,
                        brandName = brandsById[product.brandId]?.name.orEmpty(),
                        categoryName = categoriesById[product.categoryId]?.name.orEmpty()
                    )
                    if (score > 0) product to score else null
                }
                .sortedByDescending { it.second }
                .take(limit)
                .map { it.first }
                .toList()
            if (hit.isNotEmpty()) return hit
        }
        return emptyList()
    }

    fun extractChatProductMatches(
        aiText: String,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>,
        limit: Int = 4
    ): List<Product> {
        val bracketRegex = Regex("\\[\\[([^\\]]{2,48})\\]\\]")
        val extractedQueries = bracketRegex.findAll(aiText)
            .map { it.groupValues[1].trim() }
            .distinct()
            .toList()

        val found = mutableListOf<Product>()
        val usedIds = mutableSetOf<String>()
        for (q in extractedQueries) {
            val best = matchQueryToProducts(
                query = q,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById,
                excludeIds = usedIds,
                limit = 1
            ).firstOrNull()
            if (best != null) {
                found += best
                usedIds += best.id
                if (found.size >= limit) break
            }
        }
        return found
    }

    fun extractHandoffDepartment(aiText: String): SupportDepartment? {
        val match = Regex("\\[\\[HANDOFF:([A-Z_]+)\\]\\]").find(aiText) ?: return null
        return SupportDepartment.fromName(match.groupValues[1])
    }

    fun stripProductMarkers(aiText: String): String {
        return aiText
            .replace(Regex("\\[\\[HANDOFF:[A-Z_]+\\]\\]"), "")
            .replace(Regex("\\[\\[([^\\]]+)\\]\\]"), "$1")
            .trim()
    }

    private val GENERIC_STOP_WORDS = setOf(
        "fresh", "organic", "pack", "small", "large", "medium", "bunch", "piece",
        "pieces", "optional", "taste", "with", "and", "for", "extra", "powder",
        "whole", "chopped", "sliced", "boiled", "cups", "cup", "tbsp", "tsp", "grams",
        "gram", "liter", "litre", "bottle", "packet", "pouch", "jar", "box", "kg", "gm"
    )
}
