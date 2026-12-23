package com.example.util

import com.example.model.Brand
import com.example.model.Category
import com.example.model.Product
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * Unified, deterministic on-device search engine for QuickKart's 1,300+ SKU catalog.
 * Supports:
 * - Multi-word tokenized matching across title, brand, sub-brand, pack size, category, HSN, and article number
 * - Indian Hinglish grocery synonyms (e.g. chawal -> rice, cheeni -> sugar, tel -> oil, sabun -> soap, haldi -> turmeric)
 * - Typo tolerance via bounded Levenshtein edit distance (e.g. "biscut", "shampo", "bujiya", "magi")
 * - Stock-boosted relevance scoring and zero-result recovery suggestions
 */
object SmartCatalogSearchEngine {

    private val hinglishSynonymGroups: List<Set<String>> = listOf(
        setOf("atta", "gehun", "gehu", "chakki", "sharbati", "wheat", "multigrain", "flour"),
        setOf("maida", "refined flour", "all purpose flour", "flour"),
        setOf("sooji", "suji", "rava", "semolina", "bombay rava", "chiroti"),
        setOf("besan", "gram flour", "sattu", "chana"),
        setOf("rice", "chawal", "basmati", "sella", "sona masoori", "kolam", "biryani", "poha"),
        setOf("dal", "daal", "pulses", "lentil", "toor", "arhar", "moong", "chana", "urad", "masoor", "rajma", "kabuli"),
        setOf("sugar", "cheeni", "chini", "shakar", "jaggery", "gur", "gud", "misri"),
        setOf("salt", "namak", "sendha", "kala namak", "iodised"),
        setOf("oil", "tel", "mustard", "sarson", "sunflower", "soyabean", "groundnut", "refined", "olive", "cooking oil"),
        setOf("ghee", "desi ghee", "cow ghee", "butter", "makkhan", "makhan"),
        setOf("milk", "doodh", "dudh", "dairy", "toned", "full cream", "dairy whitener"),
        setOf("curd", "dahi", "yogurt", "lassi", "chaas", "buttermilk"),
        setOf("paneer", "cottage cheese", "cheese", "cheddar", "mozzarella"),
        setOf("tea", "chai", "chay", "patti", "green tea", "coffee", "espresso", "cappuccino"),
        setOf("masala", "spice", "spices", "masale", "garam masala", "chat masala"),
        setOf("haldi", "turmeric"),
        setOf("mirch", "mirchi", "chilli", "chili", "pepper", "kali mirch"),
        setOf("jeera", "jira", "cumin"),
        setOf("dhaniya", "dhania", "coriander"),
        setOf("hing", "asafoetida"),
        setOf("biscuit", "biscuits", "cookie", "cookies", "rusk", "cracker", "marie", "cream"),
        setOf("namkeen", "bhujia", "bhujiya", "sev", "mixture", "chips", "snacks", "wafers", "kurkure", "chivda"),
        setOf("noodles", "noodle", "maggi", "yippee", "pasta", "vermicelli", "sewai", "macaroni", "hakka"),
        setOf("soap", "sabun", "handwash", "hand wash", "bodywash", "body wash", "bath"),
        setOf("shampoo", "conditioner", "hair oil", "tel", "serum", "hair"),
        setOf("detergent", "surf", "washing", "washing powder", "liquid detergent", "fabric", "comfort"),
        setOf("dishwash", "bartan", "vim", "pril", "scrubber", "cleaner", "harpic", "lizol", "phenyl", "floor"),
        setOf("toothpaste", "paste", "manjan", "toothbrush", "brush", "mouthwash", "colgate", "pepsodent", "sensodyne"),
        setOf("ketchup", "sauce", "tomato", "jam", "pickle", "achaar", "achar", "chutney", "mayo", "mayonnaise"),
        setOf("honey", "shahad", "sahed"),
        setOf("almond", "almonds", "badam", "cashew", "kaju", "raisin", "kishmish", "pistachio", "pista", "walnut", "akhrot", "dry fruit"),
        setOf("juice", "cold drink", "soda", "cola", "pepsi", "coke", "sprite", "frooti", "real", "tropicana", "drink", "water"),
        setOf("chocolate", "chocolates", "candy", "toffee", "mint", "dairy milk", "kitkat", "munch"),
        setOf("diaper", "diapers", "wipes", "baby", "cerelac"),
        setOf("momos", "momo", "frozen", "nuggets", "fries", "paratha", "chicken"),
        setOf("deodorant", "deo", "perfume", "talc", "powder", "lotion", "cream", "face wash", "facewash")
    )

    // Precomputed lookup map: token -> all related Hinglish/English synonyms
    private val synonymLookup: Map<String, Set<String>> = buildMap {
        val mutable = mutableMapOf<String, MutableSet<String>>()
        for (group in hinglishSynonymGroups) {
            for (term in group) {
                val set = mutable.getOrPut(term) { mutableSetOf() }
                set.addAll(group)
                // Also index single-word parts of multi-word terms like "desi ghee" -> "desi" isn't generic, keep exact phrases
            }
        }
        mutable.forEach { (k, v) -> put(k, v.toSet()) }
    }

    val popularHinglishQuickChips: List<String> = listOf(
        "Atta", "Chawal", "Tel", "Cheeni", "Chai", "Biscuits", "Namkeen", "Sabun", "Shampoo", "Masala", "Ghee", "Dal"
    )

    private val tokenSplitRegex = Regex("[^a-z0-9]+")

    fun tokenize(text: String): List<String> {
        return text.lowercase(Locale.ROOT)
            .split(tokenSplitRegex)
            .filter { it.isNotBlank() }
    }

    /**
     * Scores a single product against a query. Returns 0 if the product does not match.
     */
    fun scoreProduct(
        product: Product,
        query: String,
        brandName: String,
        categoryName: String
    ): Int {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isEmpty()) return 1

        val queryTokens = tokenize(normalizedQuery)
        if (queryTokens.isEmpty()) return 1

        val nameLower = product.name.lowercase(Locale.ROOT)
        val brandLower = brandName.lowercase(Locale.ROOT)
        val subBrandLower = product.subBrand.lowercase(Locale.ROOT)
        val shopCatLower = product.shopCategory.lowercase(Locale.ROOT)
        val subCatLower = product.subCategory.lowercase(Locale.ROOT)
        val catLower = categoryName.lowercase(Locale.ROOT)
        val variantsLower = product.variants.joinToString(" ") { it.label }.lowercase(Locale.ROOT)
        val articleLower = product.articleNo.lowercase(Locale.ROOT)
        val hsnLower = product.hsnCode.lowercase(Locale.ROOT)
        val descLower = product.description.lowercase(Locale.ROOT)

        val primaryText = "$nameLower $brandLower $subBrandLower $variantsLower"
        val fullCorpus = "$primaryText $shopCatLower $subCatLower $catLower $articleLower $hsnLower $descLower"

        // Fast path: exact article or exact title match
        var totalScore = 0
        if (articleLower.isNotBlank() && articleLower == normalizedQuery) {
            totalScore += 260
        }
        if (nameLower == normalizedQuery) {
            totalScore += 170
        } else if (nameLower.startsWith(normalizedQuery)) {
            totalScore += 100
        } else if (nameLower.contains(normalizedQuery)) {
            totalScore += 65
        } else if (brandLower.contains(normalizedQuery) || subBrandLower.contains(normalizedQuery)) {
            totalScore += 48
        } else if (subCatLower.contains(normalizedQuery) || shopCatLower.contains(normalizedQuery) || catLower.contains(normalizedQuery)) {
            totalScore += 32
        }

        // Lazy word set for fuzzy typo matching (only split if direct + synonym match fails)
        var corpusWords: List<String>? = null

        var matchedTokenCount = 0
        for (token in queryTokens) {
            val singular = if (token.length > 4 && token.endsWith("s")) token.dropLast(1) else token

            // 1. Direct substring match in primary fields or full corpus
            when {
                nameLower.startsWith(token) || nameLower.contains(" $token") -> {
                    totalScore += 34
                    matchedTokenCount++
                }
                nameLower.contains(token) || (singular != token && nameLower.contains(singular)) -> {
                    totalScore += 26
                    matchedTokenCount++
                }
                brandLower.contains(token) || subBrandLower.contains(token) -> {
                    totalScore += 22
                    matchedTokenCount++
                }
                variantsLower.contains(token) -> {
                    totalScore += 18
                    matchedTokenCount++
                }
                fullCorpus.contains(token) || (singular != token && fullCorpus.contains(singular)) -> {
                    totalScore += 14
                    matchedTokenCount++
                }
                else -> {
                    // 2. Hinglish / Grocery synonym expansion
                    val synonyms = synonymLookup[token] ?: synonymLookup[singular]
                    val synonymHit = synonyms?.firstOrNull { syn ->
                        syn != token && (nameLower.contains(syn) || fullCorpus.contains(syn))
                    }
                    if (synonymHit != null) {
                        totalScore += if (nameLower.contains(synonymHit)) 24 else 14
                        matchedTokenCount++
                    } else if (token.length >= 4) {
                        // 3. Lightweight fuzzy typo tolerance (Levenshtein distance <= 1 for 4-6 chars, <= 2 for >=7 chars)
                        val maxDist = if (token.length >= 7) 2 else 1
                        if (corpusWords == null) {
                            corpusWords = tokenize("$nameLower $brandLower $subBrandLower $subCatLower $catLower").distinct()
                        }
                        var bestFuzzyHit = false
                        for (word in corpusWords) {
                            if (word.length < 3 || abs(word.length - token.length) > maxDist) continue
                            // Fast first-char or second-char gate to keep 1,309 SKU scan sub-10ms
                            if (word[0] != token[0] && (word.length < 2 || word[1] != token[1])) continue
                            if (boundedLevenshtein(token, word, maxDist) <= maxDist) {
                                bestFuzzyHit = true
                                break
                            }
                        }
                        if (bestFuzzyHit) {
                            totalScore += 12
                            matchedTokenCount++
                        } else {
                            // Check fuzzy match against Hinglish synonym keys (e.g., "bujiya" -> "bhujia", "biscut" -> "biscuit")
                            var synFuzzyMatched = false
                            for ((synKey, synSet) in synonymLookup) {
                                if (synKey.length < 4 || abs(synKey.length - token.length) > 1) continue
                                if (synKey[0] != token[0]) continue
                                if (boundedLevenshtein(token, synKey, 1) <= 1) {
                                    if (synSet.any { fullCorpus.contains(it) }) {
                                        synFuzzyMatched = true
                                        break
                                    }
                                }
                            }
                            if (synFuzzyMatched) {
                                totalScore += 11
                                matchedTokenCount++
                            }
                        }
                    }
                }
            }
        }

        // All query tokens must match (multi-word precision) — except if query has 3+ words, allow 1 unmatched filler
        val requiredMatches = if (queryTokens.size >= 3) queryTokens.size - 1 else queryTokens.size
        if (matchedTokenCount < requiredMatches || totalScore <= 0) {
            return 0
        }

        if (product.anyVariantInStock) totalScore += 25
        if (product.isFeatured) totalScore += 8
        return totalScore
    }

    /**
     * Ranks and filters a list of products using Hinglish + multi-word + fuzzy tolerance.
     */
    fun searchProducts(
        query: String,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>
    ): List<Product> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return products

        return products.mapNotNull { product ->
            val brandName = brandsById[product.brandId]?.name.orEmpty()
            val catName = categoriesById[product.categoryId]?.name.orEmpty()
            val score = scoreProduct(product, trimmed, brandName, catName)
            if (score > 0) product to score else null
        }
            .sortedWith(
                compareByDescending<Pair<Product, Int>> { it.second }
                    .thenByDescending { it.first.anyVariantInStock }
                    .thenByDescending { it.first.rating }
                    .thenBy { it.first.name }
            )
            .map { it.first }
    }

    /**
     * Generates helpful "Try searching for..." chips when a search returns empty or very few hits.
     */
    fun suggestQueries(
        query: String,
        brands: List<Brand>
    ): List<String> {
        val trimmed = query.trim().lowercase(Locale.ROOT)
        if (trimmed.isEmpty()) return popularHinglishQuickChips.take(8)

        val tokens = tokenize(trimmed)
        val suggestions = LinkedHashSet<String>()

        // 1. Closest Hinglish synonym terms
        for (token in tokens) {
            if (token.length < 3) continue
            for ((key, group) in synonymLookup) {
                if (key.startsWith(token.take(2)) && boundedLevenshtein(token, key, 2) <= 2) {
                    group.take(2).forEach { syn ->
                        suggestions.add(syn.replaceFirstChar { it.uppercase(Locale.ROOT) })
                    }
                }
            }
        }

        // 2. Closest brand names
        val firstToken = tokens.firstOrNull().orEmpty()
        if (firstToken.length >= 3) {
            brands.forEach { brand ->
                val bLower = brand.name.lowercase(Locale.ROOT)
                if (bLower.contains(firstToken.take(3)) ||
                    (bLower.length >= 4 && boundedLevenshtein(firstToken, bLower.substringBefore(" "), 2) <= 2)
                ) {
                    suggestions.add(brand.name)
                }
            }
        }

        // 3. Fill with popular Indian grocery staples so user always has instant taps
        for (chip in popularHinglishQuickChips) {
            if (suggestions.size >= 6) break
            suggestions.add(chip)
        }
        return suggestions.take(6)
    }

    /**
     * Finds stocked similar/related items for Product Detail discovery.
     */
    fun findSimilarProducts(
        target: Product,
        allProducts: List<Product>,
        limit: Int = 10
    ): List<Product> {
        if (allProducts.isEmpty()) return emptyList()
        return allProducts
            .asSequence()
            .filter { it.id != target.id }
            .mapNotNull { candidate ->
                var score = 0
                if (target.subCategory.isNotBlank() && candidate.subCategory.equals(target.subCategory, ignoreCase = true)) {
                    score += 60
                }
                if (target.shopCategory.isNotBlank() && candidate.shopCategory.equals(target.shopCategory, ignoreCase = true)) {
                    score += 30
                }
                if (candidate.categoryId == target.categoryId) {
                    score += 20
                }
                if (candidate.brandId == target.brandId) {
                    score += 10
                }
                if (score == 0) return@mapNotNull null
                if (candidate.anyVariantInStock) score += 25
                if (candidate.isVeg == target.isVeg) score += 5
                candidate to score
            }
            .sortedWith(
                compareByDescending<Pair<Product, Int>> { it.second }
                    .thenByDescending { it.first.defaultVariant.discountPercent }
                    .thenByDescending { it.first.rating }
            )
            .map { it.first }
            .take(limit)
            .toList()
    }

    /**
     * Fast early-exit bounded Levenshtein distance.
     */
    private fun boundedLevenshtein(a: String, b: String, maxDistance: Int): Int {
        val lenA = a.length
        val lenB = b.length
        if (abs(lenA - lenB) > maxDistance) return maxDistance + 1
        if (a == b) return 0

        var prev = IntArray(lenB + 1) { it }
        var curr = IntArray(lenB + 1)

        for (i in 1..lenA) {
            curr[0] = i
            var rowMin = i
            val charA = a[i - 1]
            for (j in 1..lenB) {
                val cost = if (charA == b[j - 1]) 0 else 1
                val value = min(
                    min(prev[j] + 1, curr[j - 1] + 1),
                    prev[j - 1] + cost
                )
                curr[j] = value
                if (value < rowMin) rowMin = value
            }
            if (rowMin > maxDistance) return maxDistance + 1
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[lenB]
    }
}
