package com.example.ui.components

import android.content.Context
import com.example.model.Brand
import com.example.model.Category
import com.example.model.Product
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ParsedListLine(
    val rawLine: String,
    val query: String,
    val quantity: Int
)

data class MatchedListItem(
    val id: String,
    val originalLine: String,
    val query: String,
    val quantity: Int,
    val isSelected: Boolean,
    val matchedProduct: Product?,
    val alternatives: List<Product>
)

data class SavedPantryList(
    val id: String,
    val name: String,
    val rawText: String,
    val itemCount: Int,
    val createdAtLabel: String
)

object SmartShoppingListParser {

    private val ignoredHeaders = setOf(
        "shopping list",
        "grocery list",
        "pantry list",
        "groceries",
        "items",
        "list",
        "to buy",
        "order list"
    )

    private val leadingBulletRegex = Regex("^[\\s•\\-*✓✔☑☐·>]+|^\\s*\\d+[.)]\\s*")
    private val leadingQtyRegex = Regex("^(\\d{1,2})\\s*(?:x|×|pcs?|packs?|pkts?|bottles?|boxes?|nos?)?\\s+(.+)$", RegexOption.IGNORE_CASE)
    private val trailingQtyRegex = Regex("^(.+?)\\s*(?:x|×|-|:)\\s*(\\d{1,2})\\s*(?:pcs?|packs?|pkts?|nos?)?$", RegexOption.IGNORE_CASE)
    private val pureNumberOrPriceRegex = Regex("^[₹\\u0024Rs.\\s\\d,./:-]+$", RegexOption.IGNORE_CASE)

    fun parseLines(rawText: String): List<ParsedListLine> {
        val rawSegments = rawText
            .replace("\r\n", "\n")
            .split('\n', ',', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val parsed = mutableListOf<ParsedListLine>()
        for (segment in rawSegments) {
            val cleanedBullet = segment.replace(leadingBulletRegex, "").trim()
            if (cleanedBullet.length < 2) continue
            if (cleanedBullet.lowercase(Locale.getDefault()) in ignoredHeaders) continue
            if (pureNumberOrPriceRegex.matches(cleanedBullet)) continue

            var qty = 1
            var itemQuery = cleanedBullet

            val leadingMatch = leadingQtyRegex.matchEntire(cleanedBullet)
            if (leadingMatch != null) {
                val parsedQty = leadingMatch.groupValues[1].toIntOrNull() ?: 1
                val remainder = leadingMatch.groupValues[2].trim()
                val isWeightUnit = remainder.lowercase(Locale.getDefault()).let { rem ->
                    rem.startsWith("kg ") || rem.startsWith("g ") || rem.startsWith("gm ") ||
                        rem.startsWith("ml ") || rem.startsWith("l ") || rem.startsWith("ltr ")
                }
                if (!isWeightUnit && parsedQty in 1..20 && remainder.length >= 2) {
                    qty = parsedQty
                    itemQuery = remainder
                }
            } else {
                val trailingMatch = trailingQtyRegex.matchEntire(cleanedBullet)
                if (trailingMatch != null) {
                    val base = trailingMatch.groupValues[1].trim()
                    val parsedQty = trailingMatch.groupValues[2].toIntOrNull() ?: 1
                    if (parsedQty in 1..20 && base.length >= 2) {
                        qty = parsedQty
                        itemQuery = base
                    }
                }
            }

            parsed += ParsedListLine(
                rawLine = cleanedBullet,
                query = itemQuery,
                quantity = qty
            )
        }
        return parsed.take(30)
    }
}

object SmartShoppingListMatcher {

    private val fillerWords = setOf(
        "fresh", "packet", "pack", "pkt", "bottle", "box", "pcs", "piece", "pieces",
        "small", "big", "large", "medium", "good", "best", "kg", "gm", "gms", "gram",
        "grams", "ltr", "litre", "liter", "ml", "of", "and", "or", "for", "the", "a"
    )

    fun matchLines(
        lines: List<ParsedListLine>,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>
    ): List<MatchedListItem> {
        return lines.mapIndexed { idx, line ->
            val directMatches = HomeCrossCategorySearchEngine.search(
                query = line.query,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById
            ).products

            val candidates = if (directMatches.isNotEmpty()) {
                directMatches
            } else {
                fallbackTokenSearch(
                    query = line.query,
                    products = products,
                    brandsById = brandsById,
                    categoriesById = categoriesById
                )
            }

            val topMatch = candidates.firstOrNull()
            val alternatives = candidates.take(5)

            MatchedListItem(
                id = "list_line_${idx}_${line.query.hashCode()}",
                originalLine = line.rawLine,
                query = line.query,
                quantity = line.quantity.coerceIn(1, 20),
                isSelected = topMatch != null && topMatch.anyVariantInStock,
                matchedProduct = topMatch,
                alternatives = alternatives
            )
        }
    }

    private val synonymGroups: List<Set<String>> = listOf(
        setOf("sooji", "suji", "rava", "semolina", "bombay rava", "chiroti"),
        setOf("maida", "refined wheat flour", "all purpose flour", "wheat flour", "flour", "atta"),
        setOf("atta", "chakki", "sharbati", "wheat", "multigrain", "flour"),
        setOf("besan", "gram flour", "sattu", "chana"),
        setOf("rice", "chawal", "basmati", "sella", "brown rice", "biryani"),
        setOf("dal", "daal", "pulses", "lentil", "toor", "arhar", "moong", "chana", "urad", "masoor", "rajma"),
        setOf("milk", "doodh", "dairy", "toned", "full cream"),
        setOf("curd", "dahi", "yogurt"),
        setOf("paneer", "cottage cheese", "cheese", "butter", "ghee"),
        setOf("oil", "tel", "mustard", "sunflower", "soyabean", "groundnut", "cooking oil", "refined"),
        setOf("tea", "chai", "pattii", "green tea", "coffee"),
        setOf("sugar", "cheeni", "jaggery", "gur"),
        setOf("salt", "namak", "sendha"),
        setOf("biscuit", "biscuits", "cookies", "rusk", "cracker"),
        setOf("chips", "namkeen", "bhujia", "sev", "mixture", "snacks", "wafers"),
        setOf("noodles", "maggi", "pasta", "vermicelli", "macaroni"),
        setOf("soap", "handwash", "hand wash", "bodywash", "bath"),
        setOf("shampoo", "conditioner", "hair oil", "hair"),
        setOf("detergent", "surf", "washing", "liquid", "dishwash", "vim"),
        setOf("masala", "spice", "spices", "haldi", "turmeric", "mirch", "chilli", "jeera", "cumin", "dhaniya")
    )

    fun findCatalogMatchesForRequirement(
        query: String,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>,
        maxResults: Int = 12
    ): List<Product> {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return emptyList()

        val ordered = LinkedHashMap<String, Product>()

        // 1. Primary cross-category search matches
        HomeCrossCategorySearchEngine.search(
            query = cleaned,
            products = products,
            brandsById = brandsById,
            categoriesById = categoriesById
        ).products.forEach { prod ->
            ordered.putIfAbsent(prod.id, prod)
        }

        // 2. Fallback token matching
        if (ordered.size < maxResults) {
            fallbackTokenSearch(
                query = cleaned,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById,
                limit = maxResults
            ).forEach { prod ->
                ordered.putIfAbsent(prod.id, prod)
            }
        }

        // 3. Indian grocery synonym & related staple expansion (e.g. sooji/suji/rava, maida/flour/atta)
        if (ordered.size < maxResults) {
            val lowered = cleaned.lowercase(Locale.getDefault())
            val queryTokens = lowered.split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }
            val expandedTerms = synonymGroups
                .filter { group ->
                    group.any { term ->
                        lowered.contains(term) || term.contains(lowered) || queryTokens.any { it == term }
                    }
                }
                .flatten()
                .filterNot { it == lowered }
                .distinct()

            if (expandedTerms.isNotEmpty()) {
                val synonymScored = products.mapNotNull { product ->
                    if (product.id in ordered) return@mapNotNull null
                    val brandName = brandsById[product.brandId]?.name.orEmpty()
                    val catName = categoriesById[product.categoryId]?.name.orEmpty()
                    val nameLower = product.name.lowercase(Locale.getDefault())
                    val subLower = "${product.subCategory} ${product.shopCategory} $catName $brandName".lowercase(Locale.getDefault())

                    var score = 0
                    expandedTerms.forEach { syn ->
                        if (nameLower.contains(syn)) {
                            score += 40
                        } else if (subLower.contains(syn)) {
                            score += 18
                        }
                    }
                    if (score == 0) return@mapNotNull null
                    if (product.anyVariantInStock) score += 12
                    product to score
                }
                    .sortedWith(
                        compareByDescending<Pair<Product, Int>> { it.second }
                            .thenByDescending { it.first.isFeatured }
                            .thenByDescending { it.first.rating }
                    )
                    .map { it.first }

                synonymScored.forEach { prod ->
                    if (ordered.size < maxResults) {
                        ordered.putIfAbsent(prod.id, prod)
                    }
                }
            }
        }

        return ordered.values.take(maxResults)
    }

    private fun fallbackTokenSearch(
        query: String,
        products: List<Product>,
        brandsById: Map<String, Brand>,
        categoriesById: Map<String, Category>,
        limit: Int = 5
    ): List<Product> {
        val tokens = query.lowercase(Locale.getDefault())
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in fillerWords }
        if (tokens.isEmpty()) return emptyList()

        return products.mapNotNull { product ->
            val brandName = brandsById[product.brandId]?.name.orEmpty()
            val catName = categoriesById[product.categoryId]?.name.orEmpty()
            val corpus = "${product.name} $brandName ${product.subBrand} ${product.subCategory} ${product.shopCategory} $catName".lowercase(Locale.getDefault())
            val nameLower = product.name.lowercase(Locale.getDefault())

            var score = 0
            tokens.forEach { token ->
                val singular = if (token.endsWith("s") && token.length > 4) token.dropLast(1) else token
                if (nameLower.contains(token) || nameLower.contains(singular)) {
                    score += 35
                } else if (corpus.contains(token) || corpus.contains(singular)) {
                    score += 18
                }
            }
            if (score == 0) return@mapNotNull null
            if (product.anyVariantInStock) score += 15
            product to score
        }
            .sortedWith(compareByDescending<Pair<Product, Int>> { it.second }.thenByDescending { it.first.rating })
            .map { it.first }
            .take(limit)
    }
}

object SavedPantryListStore {
    private const val PREFS_NAME = "quickkart_pantry_lists"
    private const val KEY_LISTS_JSON = "saved_lists_json_v1"

    fun loadAll(context: Context): List<SavedPantryList> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_LISTS_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        SavedPantryList(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            rawText = obj.optString("rawText"),
                            itemCount = obj.optInt("itemCount", 0),
                            createdAtLabel = obj.optString("createdAtLabel")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveList(context: Context, name: String, rawText: String, itemCount: Int): List<SavedPantryList> {
        val current = loadAll(context)
        val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        val newEntry = SavedPantryList(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "My Pantry List" },
            rawText = rawText.trim(),
            itemCount = itemCount,
            createdAtLabel = formatter.format(Date())
        )
        val updated = (listOf(newEntry) + current).take(15)
        persist(context, updated)
        return updated
    }

    fun deleteList(context: Context, id: String): List<SavedPantryList> {
        val updated = loadAll(context).filterNot { it.id == id }
        persist(context, updated)
        return updated
    }

    private fun persist(context: Context, lists: List<SavedPantryList>) {
        val array = JSONArray()
        lists.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("rawText", item.rawText)
                    put("itemCount", item.itemCount)
                    put("createdAtLabel", item.createdAtLabel)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LISTS_JSON, array.toString())
            .apply()
    }
}
