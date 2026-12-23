package com.example.util

import com.example.model.CartItemDetailed
import com.example.model.OrderLineItem
import com.example.model.Product

data class DarkStoreAisleMeta(
    val aisleNumber: Int,
    val aisleCode: String,
    val canonicalCategory: String,
    val shortLabel: String,
    val zoneLabel: String
)

data class CartCategorySequenceGroup(
    val sequenceNumber: Int,
    val aisle: DarkStoreAisleMeta,
    val items: List<CartItemDetailed>
) {
    val skuCount: Int get() = items.size
    val totalUnits: Int get() = items.sumOf { it.quantity }
    val subtotal: Double get() = items.sumOf { it.lineSellingTotal }
}

data class OrderCategorySequenceGroup(
    val sequenceNumber: Int,
    val aisle: DarkStoreAisleMeta,
    val items: List<OrderLineItem>
) {
    val skuCount: Int get() = items.size
    val totalUnits: Int get() = items.sumOf { it.quantity }
}

/**
 * Canonical dark-store picking & customer-review category sequence engine.
 *
 * Regardless of the random order in which a shopper adds items to Cart, all cart lines
 * and placed order lines are automatically arranged in strict category/aisle order:
 *   Fresh & Vegetables -> Foodgrains -> Dairy & Bakery -> Eggs & Meat -> Beverages ->
 *   Snacks & Branded Foods -> Gourmet -> Body Care & Beauty -> Baby & Hygiene ->
 *   Ayurveda & Wellness -> Cleaning & Household -> Paper & Disposables ->
 *   Kitchen & Pets -> Stationery & Toys -> Industrial & Catering -> Electronics.
 */
object DarkStoreCategorySequencer {

    private val canonicalAisles: List<DarkStoreAisleMeta> = listOf(
        DarkStoreAisleMeta(
            aisleNumber = 1,
            aisleCode = "A01",
            canonicalCategory = "Fruits & Vegetables",
            shortLabel = "Fruits & Veg",
            zoneLabel = "Fresh Produce"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 2,
            aisleCode = "A02",
            canonicalCategory = "Foodgrains, Oil & Masala",
            shortLabel = "Foodgrains",
            zoneLabel = "Staples & Masala"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 3,
            aisleCode = "A03",
            canonicalCategory = "Bakery, Cake, Dairy & Fresh, Frozen",
            shortLabel = "Dairy & Bakery",
            zoneLabel = "Chilled & Bakery"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 4,
            aisleCode = "A04",
            canonicalCategory = "Eggs, Meat & Fish",
            shortLabel = "Eggs & Meat",
            zoneLabel = "Cold Chain"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 5,
            aisleCode = "A05",
            canonicalCategory = "Beverages",
            shortLabel = "Beverages",
            zoneLabel = "Drinks & Coolers"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 6,
            aisleCode = "A06",
            canonicalCategory = "Snacks & Branded Foods",
            shortLabel = "Snacks",
            zoneLabel = "Snacks & Biscuits"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 7,
            aisleCode = "A07",
            canonicalCategory = "Gourmet & World Food",
            shortLabel = "Gourmet",
            zoneLabel = "World Food"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 8,
            aisleCode = "A08",
            canonicalCategory = "Body Care & Beauty",
            shortLabel = "Personal Care",
            zoneLabel = "Personal Care"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 9,
            aisleCode = "A09",
            canonicalCategory = "Baby Care, Female & Hygiene",
            shortLabel = "Baby & Hygiene",
            zoneLabel = "Baby & Hygiene"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 10,
            aisleCode = "A10",
            canonicalCategory = "Ayurveda, Health & Wellness",
            shortLabel = "Health & Wellness",
            zoneLabel = "Wellness"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 11,
            aisleCode = "A11",
            canonicalCategory = "Cleaning & Household",
            shortLabel = "Home & Cleaning",
            zoneLabel = "Household Care"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 12,
            aisleCode = "A12",
            canonicalCategory = "Paper Goods & Disposables",
            shortLabel = "Disposables",
            zoneLabel = "Paper & Wrap"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 13,
            aisleCode = "A13",
            canonicalCategory = "Kitchen, Garden & Pets",
            shortLabel = "Kitchen & Pets",
            zoneLabel = "Home & Pets"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 14,
            aisleCode = "A14",
            canonicalCategory = "Stationery, Toys & Gifts",
            shortLabel = "Stationery",
            zoneLabel = "General Merch"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 15,
            aisleCode = "A15",
            canonicalCategory = "Industrial & Catering",
            shortLabel = "Bulk & HoReCa",
            zoneLabel = "Bulk Storage"
        ),
        DarkStoreAisleMeta(
            aisleNumber = 16,
            aisleCode = "A16",
            canonicalCategory = "Electronic Appliances, Home & Kitchen Essentials",
            shortLabel = "Electronics",
            zoneLabel = "Appliances"
        )
    )

    private val aisleByNormalizedTitle: Map<String, DarkStoreAisleMeta> =
        canonicalAisles.associateBy { it.canonicalCategory.lowercase() }

    private val fallbackCategoryIdToTitle: Map<String, String> = mapOf(
        "cat_veg" to "Fruits & Vegetables",
        "cat_fruits" to "Fruits & Vegetables",
        "cat_staples" to "Foodgrains, Oil & Masala",
        "cat_oil" to "Foodgrains, Oil & Masala",
        "cat_dairy" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "cat_frozen" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "cat_drinks" to "Beverages",
        "cat_snacks" to "Snacks & Branded Foods",
        "cat_bakery" to "Snacks & Branded Foods",
        "cat_breakfast" to "Snacks & Branded Foods",
        "cat_personal" to "Body Care & Beauty",
        "cat_cleaning" to "Cleaning & Household"
    )

    private val fallbackImageKeyToTitle: Map<String, String> = mapOf(
        "tomato" to "Fruits & Vegetables",
        "onion" to "Fruits & Vegetables",
        "potato" to "Fruits & Vegetables",
        "banana" to "Fruits & Vegetables",
        "apple" to "Fruits & Vegetables",
        "atta" to "Foodgrains, Oil & Masala",
        "dal" to "Foodgrains, Oil & Masala",
        "rice" to "Foodgrains, Oil & Masala",
        "oil" to "Foodgrains, Oil & Masala",
        "ghee" to "Foodgrains, Oil & Masala",
        "spice" to "Foodgrains, Oil & Masala",
        "milk" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "butter" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "curd" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "paneer" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "bread" to "Bakery, Cake, Dairy & Fresh, Frozen",
        "tea" to "Beverages",
        "coffee" to "Beverages",
        "juice" to "Beverages",
        "water" to "Beverages",
        "beverages" to "Beverages",
        "milkshake" to "Beverages",
        "namkeen" to "Snacks & Branded Foods",
        "snacks" to "Snacks & Branded Foods",
        "biscuit" to "Snacks & Branded Foods",
        "cookie" to "Snacks & Branded Foods",
        "chocolate" to "Snacks & Branded Foods",
        "noodles" to "Snacks & Branded Foods",
        "soap" to "Body Care & Beauty",
        "toothpaste" to "Body Care & Beauty",
        "hairoil" to "Body Care & Beauty",
        "skincare" to "Body Care & Beauty",
        "dishwash" to "Cleaning & Household",
        "cleaner" to "Cleaning & Household",
        "spray" to "Cleaning & Household"
    )

    private val otherAisle = DarkStoreAisleMeta(
        aisleNumber = 99,
        aisleCode = "A99",
        canonicalCategory = "Groceries & Essentials",
        shortLabel = "Essentials",
        zoneLabel = "General Store"
    )

    fun resolveAisle(
        shopCategory: String,
        categoryId: String = "",
        imageKey: String = ""
    ): DarkStoreAisleMeta {
        val trimmed = shopCategory.trim()
        if (trimmed.isNotEmpty()) {
            aisleByNormalizedTitle[trimmed.lowercase()]?.let { return it }
            val lower = trimmed.lowercase()
            canonicalAisles.firstOrNull {
                lower in it.canonicalCategory.lowercase() || it.shortLabel.lowercase() in lower
            }?.let { return it }
            return DarkStoreAisleMeta(
                aisleNumber = 98,
                aisleCode = "A98",
                canonicalCategory = trimmed,
                shortLabel = trimmed.substringBefore(",").take(18),
                zoneLabel = "Store Shelf"
            )
        }
        val mappedTitle = fallbackCategoryIdToTitle[categoryId.lowercase()]
            ?: fallbackImageKeyToTitle[imageKey.lowercase()]
        return mappedTitle?.let { aisleByNormalizedTitle[it.lowercase()] } ?: otherAisle
    }

    fun resolveAisle(product: Product): DarkStoreAisleMeta =
        resolveAisle(
            shopCategory = product.shopCategory,
            categoryId = product.categoryId,
            imageKey = product.imageKey
        )

    fun resolveAisle(line: OrderLineItem, productsById: Map<String, Product> = emptyMap()): DarkStoreAisleMeta {
        val live = productsById[line.productId]
        return resolveAisle(
            shopCategory = line.shopCategory.ifBlank { live?.shopCategory.orEmpty() },
            categoryId = live?.categoryId.orEmpty(),
            imageKey = live?.imageKey ?: line.imageKey
        )
    }

    fun sortCartItems(items: List<CartItemDetailed>): List<CartItemDetailed> {
        if (items.size <= 1) return items
        return items.sortedWith(
            compareBy<CartItemDetailed>(
                { resolveAisle(it.product).aisleNumber },
                { resolveAisle(it.product).canonicalCategory.lowercase() },
                { it.product.subCategory.lowercase() },
                { it.product.name.lowercase() },
                { it.variant.label.lowercase() }
            )
        )
    }

    fun groupCartItems(items: List<CartItemDetailed>): List<CartCategorySequenceGroup> {
        if (items.isEmpty()) return emptyList()
        val sorted = sortCartItems(items)
        val buckets = LinkedHashMap<String, Pair<DarkStoreAisleMeta, MutableList<CartItemDetailed>>>()
        for (item in sorted) {
            val aisle = resolveAisle(item.product)
            val entry = buckets.getOrPut(aisle.canonicalCategory) { aisle to mutableListOf() }
            entry.second.add(item)
        }
        return buckets.values.mapIndexed { idx, (aisle, groupItems) ->
            CartCategorySequenceGroup(
                sequenceNumber = idx + 1,
                aisle = aisle,
                items = groupItems
            )
        }
    }

    fun sortOrderItems(
        items: List<OrderLineItem>,
        productsById: Map<String, Product> = emptyMap()
    ): List<OrderLineItem> {
        if (items.size <= 1) return items
        return items.sortedWith(
            compareBy<OrderLineItem>(
                { resolveAisle(it, productsById).aisleNumber },
                { resolveAisle(it, productsById).canonicalCategory.lowercase() },
                { it.subCategory.ifBlank { productsById[it.productId]?.subCategory.orEmpty() }.lowercase() },
                { it.productName.lowercase() },
                { it.variantLabel.lowercase() }
            )
        )
    }

    fun groupOrderItems(
        items: List<OrderLineItem>,
        productsById: Map<String, Product> = emptyMap()
    ): List<OrderCategorySequenceGroup> {
        if (items.isEmpty()) return emptyList()
        val sorted = sortOrderItems(items, productsById)
        val buckets = LinkedHashMap<String, Pair<DarkStoreAisleMeta, MutableList<OrderLineItem>>>()
        for (line in sorted) {
            val aisle = resolveAisle(line, productsById)
            val entry = buckets.getOrPut(aisle.canonicalCategory) { aisle to mutableListOf() }
            entry.second.add(line)
        }
        return buckets.values.mapIndexed { idx, (aisle, groupItems) ->
            OrderCategorySequenceGroup(
                sequenceNumber = idx + 1,
                aisle = aisle,
                items = groupItems
            )
        }
    }
}
