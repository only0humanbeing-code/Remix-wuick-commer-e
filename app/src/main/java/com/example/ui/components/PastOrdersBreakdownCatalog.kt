package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Product

/**
 * Granular sub-category option inside a "Based on your Past Orders" aisle tab,
 * designed for rapid 1-tap narrowing while building a grocery cart.
 */
data class PastOrderSubOption(
    val id: String,
    val label: String,
    val shopSubCategory: String? = null,
    val matches: (Product) -> Boolean
)

/**
 * Top-level aisle tab inside the "Based on your Past Orders" Home section.
 * Each aisle cleanly breaks down into focused [subOptions] for effortless cart creation.
 */
data class PastOrderAisleTab(
    val id: String,
    val title: String,
    val iconKey: String,
    val shopCategoryTitle: String? = null,
    val matches: (Product) -> Boolean,
    val subOptions: List<PastOrderSubOption>
)

enum class PastOrderQuickFilter(val label: String) {
    POPULAR("Popular"),
    BUY_AGAIN("Buy Again"),
    UNDER_100("Under ₹100"),
    LOW_TO_HIGH("Price: Low→High"),
    IN_CART("In Cart")
}

object PastOrdersBreakdownCatalog {

    private fun Product.searchText(): String =
        "$name $subBrand $subCategory $description".lowercase()

    private fun Product.hasAnyKeyword(vararg keywords: String): Boolean {
        val text = searchText()
        return keywords.any { it in text }
    }

    val aisleTabs: List<PastOrderAisleTab> = listOf(
        PastOrderAisleTab(
            id = "top_picks",
            title = "Top Picks",
            iconKey = "top_picks",
            matches = { prod ->
                prod.shopCategory != "Electronic Appliances, Home & Kitchen Essentials" &&
                    prod.shopCategory != "Industrial & Catering"
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "daily_essentials",
                    label = "Daily Staples",
                    matches = { p ->
                        p.subCategory in setOf(
                            "Atta, Flours & Sooji",
                            "Dals & Pulses",
                            "Edible Oils & Ghee",
                            "Rice & Rice Products",
                            "Salt, Sugar & Jaggery",
                            "Dairy",
                            "Tea"
                        )
                    }
                ),
                PastOrderSubOption(
                    id = "quick_snacks",
                    label = "Tea-Time Snacks",
                    matches = { p ->
                        p.subCategory in setOf("Biscuits & Cookies", "Snacks & Namkeen", "Noodle, Pasta, Vermicelli")
                    }
                ),
                PastOrderSubOption(
                    id = "under_50",
                    label = "Under ₹50",
                    matches = { p -> p.defaultVariant.sellingPrice <= 50.0 }
                ),
                PastOrderSubOption(
                    id = "under_100",
                    label = "Under ₹100",
                    matches = { p -> p.defaultVariant.sellingPrice <= 100.0 }
                ),
                PastOrderSubOption(
                    id = "home_personal",
                    label = "Bath & Home",
                    matches = { p ->
                        p.subCategory in setOf("Bath & Hand Wash", "Oral Care", "Detergents & Dishwash", "All Purpose Cleaners")
                    }
                ),
                PastOrderSubOption(
                    id = "family_packs",
                    label = "Family & Bulk",
                    matches = { p ->
                        p.defaultVariant.sellingPrice >= 250.0 ||
                            p.defaultVariant.label.lowercase().let { l ->
                                "kg" in l || "pk" in l || "5l" in l || "5 l" in l
                            }
                    }
                )
            )
        ),
        PastOrderAisleTab(
            id = "beauty",
            title = "Beauty & Care",
            iconKey = "beauty",
            shopCategoryTitle = "Body Care & Beauty",
            matches = { prod -> prod.shopCategory == "Body Care & Beauty" },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "hair_care",
                    label = "Hair Care",
                    shopSubCategory = "Hair Care",
                    matches = { p -> p.subCategory == "Hair Care" }
                ),
                PastOrderSubOption(
                    id = "bath_soaps",
                    label = "Bath & Hand Wash",
                    shopSubCategory = "Bath & Hand Wash",
                    matches = { p -> p.subCategory == "Bath & Hand Wash" }
                ),
                PastOrderSubOption(
                    id = "skin_care",
                    label = "Skin Care",
                    shopSubCategory = "Skin Care",
                    matches = { p -> p.subCategory == "Skin Care" }
                ),
                PastOrderSubOption(
                    id = "deos_perfume",
                    label = "Deos & Fragrances",
                    shopSubCategory = "Fragrances & Deos",
                    matches = { p -> p.subCategory == "Fragrances & Deos" }
                ),
                PastOrderSubOption(
                    id = "oral_care",
                    label = "Oral Care",
                    shopSubCategory = "Oral Care",
                    matches = { p -> p.subCategory == "Oral Care" }
                ),
                PastOrderSubOption(
                    id = "mens_grooming",
                    label = "Men's Grooming",
                    shopSubCategory = "Men's Grooming",
                    matches = { p -> p.subCategory == "Men's Grooming" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "masala_spices",
            title = "Masala & Spices",
            iconKey = "masala_spices",
            shopCategoryTitle = "Foodgrains, Oil & Masala",
            matches = { prod ->
                prod.subCategory in setOf("Masalas & Spices", "Salt, Sugar & Jaggery", "Herbs & Seasonings")
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "blended_masalas",
                    label = "Blended Masalas",
                    shopSubCategory = "Masalas & Spices",
                    matches = { p ->
                        p.subCategory == "Masalas & Spices" &&
                            p.hasAnyKeyword("masala", "garam", "chole", "sambhar", "sambar", "pav bhaji", "chaat", "kitchen king", "biryani", "chicken", "meat", "paneer", "rajma", "curry")
                    }
                ),
                PastOrderSubOption(
                    id = "powdered_spices",
                    label = "Haldi, Mirch & Dhania",
                    shopSubCategory = "Masalas & Spices",
                    matches = { p ->
                        p.subCategory == "Masalas & Spices" &&
                            p.hasAnyKeyword("haldi", "turmeric", "chilli", "mirch", "coriander", "dhania", "dhaniya", "jeera", "cumin", "pepper", "powder", "hing", "amchur", "kasuri")
                    }
                ),
                PastOrderSubOption(
                    id = "whole_spices",
                    label = "Whole Spices",
                    shopSubCategory = "Masalas & Spices",
                    matches = { p ->
                        p.subCategory == "Masalas & Spices" &&
                            p.hasAnyKeyword("whole", "sabut", "elaichi", "cardamom", "clove", "laung", "cinnamon", "dalchini", "ajwain", "saunf", "methi", "mustard", "rai", "tej", "black pepper")
                    }
                ),
                PastOrderSubOption(
                    id = "salt_sugar",
                    label = "Salt, Sugar & Jaggery",
                    shopSubCategory = "Salt, Sugar & Jaggery",
                    matches = { p -> p.subCategory == "Salt, Sugar & Jaggery" }
                ),
                PastOrderSubOption(
                    id = "herbs_seasonings",
                    label = "Herbs & Oregano",
                    shopSubCategory = "Herbs & Seasonings",
                    matches = { p -> p.subCategory == "Herbs & Seasonings" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "atta_rice_grains",
            title = "Atta, Rice & Dal",
            iconKey = "atta_rice_grains",
            shopCategoryTitle = "Foodgrains, Oil & Masala",
            matches = { prod ->
                prod.subCategory in setOf(
                    "Atta, Flours & Sooji",
                    "Dals & Pulses",
                    "Rice & Rice Products",
                    "Dry Fruits",
                    "Organic Staples"
                )
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "atta_wheat",
                    label = "Chakki & Multigrain Atta",
                    shopSubCategory = "Atta, Flours & Sooji",
                    matches = { p ->
                        p.subCategory == "Atta, Flours & Sooji" &&
                            p.hasAnyKeyword("atta", "wheat", "multigrain", "sharbati", "mp ")
                    }
                ),
                PastOrderSubOption(
                    id = "besan_sooji_maida",
                    label = "Besan, Sooji & Maida",
                    shopSubCategory = "Atta, Flours & Sooji",
                    matches = { p ->
                        p.subCategory == "Atta, Flours & Sooji" &&
                            p.hasAnyKeyword("besan", "sooji", "suji", "rava", "maida", "daliya", "poha", "flour", "corn")
                    }
                ),
                PastOrderSubOption(
                    id = "dals_pulses",
                    label = "Dals & Pulses",
                    shopSubCategory = "Dals & Pulses",
                    matches = { p -> p.subCategory == "Dals & Pulses" }
                ),
                PastOrderSubOption(
                    id = "rice_basmati",
                    label = "Basmati & Daily Rice",
                    shopSubCategory = "Rice & Rice Products",
                    matches = { p -> p.subCategory == "Rice & Rice Products" }
                ),
                PastOrderSubOption(
                    id = "dry_fruits",
                    label = "Dry Fruits & Nuts",
                    shopSubCategory = "Dry Fruits",
                    matches = { p -> p.subCategory == "Dry Fruits" }
                ),
                PastOrderSubOption(
                    id = "organic_staples",
                    label = "Organic Staples",
                    shopSubCategory = "Organic Staples",
                    matches = { p -> p.subCategory == "Organic Staples" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "oil_ghee",
            title = "Oil & Ghee",
            iconKey = "oil_ghee",
            shopCategoryTitle = "Foodgrains, Oil & Masala",
            matches = { prod ->
                prod.subCategory in setOf("Edible Oils & Ghee", "Oils & Vinegar")
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "refined_oils",
                    label = "Sunflower & Refined Oil",
                    shopSubCategory = "Edible Oils & Ghee",
                    matches = { p ->
                        p.hasAnyKeyword("sunflower", "soyabean", "soya", "refined", "rice bran", "groundnut", "canola")
                    }
                ),
                PastOrderSubOption(
                    id = "mustard_oil",
                    label = "Mustard Oil",
                    shopSubCategory = "Edible Oils & Ghee",
                    matches = { p -> p.hasAnyKeyword("mustard", "kachi ghani", "sarson") }
                ),
                PastOrderSubOption(
                    id = "pure_ghee",
                    label = "Pure Ghee",
                    shopSubCategory = "Edible Oils & Ghee",
                    matches = { p -> p.hasAnyKeyword("ghee") }
                ),
                PastOrderSubOption(
                    id = "olive_vinegar",
                    label = "Olive Oil & Vinegar",
                    shopSubCategory = "Oils & Vinegar",
                    matches = { p -> p.subCategory == "Oils & Vinegar" || p.hasAnyKeyword("olive", "vinegar") }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_snacks_branded",
            title = "Snacks & Foods",
            iconKey = "snacks_branded",
            shopCategoryTitle = "Snacks & Branded Foods",
            matches = { prod -> prod.shopCategory == "Snacks & Branded Foods" },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "chips_namkeen",
                    label = "Chips & Namkeen",
                    shopSubCategory = "Snacks & Namkeen",
                    matches = { p -> p.subCategory == "Snacks & Namkeen" }
                ),
                PastOrderSubOption(
                    id = "biscuits_cookies",
                    label = "Biscuits & Cookies",
                    shopSubCategory = "Biscuits & Cookies",
                    matches = { p -> p.subCategory == "Biscuits & Cookies" }
                ),
                PastOrderSubOption(
                    id = "sauces_spreads",
                    label = "Sauces & Ketchup",
                    shopSubCategory = "Spreads, Sauces, Ketchup",
                    matches = { p -> p.subCategory == "Spreads, Sauces, Ketchup" }
                ),
                PastOrderSubOption(
                    id = "chocolates",
                    label = "Chocolates & Candies",
                    shopSubCategory = "Chocolates & Candies",
                    matches = { p -> p.subCategory == "Chocolates & Candies" }
                ),
                PastOrderSubOption(
                    id = "noodles_pasta",
                    label = "Noodles & Pasta",
                    shopSubCategory = "Noodle, Pasta, Vermicelli",
                    matches = { p -> p.subCategory == "Noodle, Pasta, Vermicelli" }
                ),
                PastOrderSubOption(
                    id = "indian_mithai",
                    label = "Indian Mithai",
                    shopSubCategory = "Indian Mithai",
                    matches = { p -> p.subCategory == "Indian Mithai" }
                ),
                PastOrderSubOption(
                    id = "ready_to_cook",
                    label = "Ready To Cook",
                    shopSubCategory = "Ready To Cook & Eat",
                    matches = { p -> p.subCategory == "Ready To Cook & Eat" }
                ),
                PastOrderSubOption(
                    id = "breakfast_cereals",
                    label = "Breakfast & Oats",
                    shopSubCategory = "Breakfast Cereals",
                    matches = { p -> p.subCategory == "Breakfast Cereals" }
                ),
                PastOrderSubOption(
                    id = "pickles_chutney",
                    label = "Pickles & Chutney",
                    shopSubCategory = "Pickles & Chutney",
                    matches = { p -> p.subCategory == "Pickles & Chutney" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_beverages",
            title = "Tea & Drinks",
            iconKey = "beverages",
            shopCategoryTitle = "Beverages",
            matches = { prod -> prod.shopCategory == "Beverages" },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "fruit_juices",
                    label = "Fruit Juices",
                    shopSubCategory = "Fruit Juices & Drinks",
                    matches = { p -> p.subCategory == "Fruit Juices & Drinks" }
                ),
                PastOrderSubOption(
                    id = "soft_energy",
                    label = "Soft & Energy Drinks",
                    shopSubCategory = "Energy & Soft Drinks",
                    matches = { p -> p.subCategory == "Energy & Soft Drinks" }
                ),
                PastOrderSubOption(
                    id = "coffee",
                    label = "Coffee",
                    shopSubCategory = "Coffee",
                    matches = { p -> p.subCategory == "Coffee" }
                ),
                PastOrderSubOption(
                    id = "tea",
                    label = "Tea",
                    shopSubCategory = "Tea",
                    matches = { p -> p.subCategory == "Tea" }
                ),
                PastOrderSubOption(
                    id = "nutrition_mix",
                    label = "Health Drinks",
                    shopSubCategory = "Nutrition Mix, Supplement",
                    matches = { p -> p.subCategory == "Nutrition Mix, Supplement" }
                ),
                PastOrderSubOption(
                    id = "water",
                    label = "Water",
                    shopSubCategory = "Water",
                    matches = { p -> p.subCategory == "Water" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_bakery_dairy",
            title = "Dairy & Bakery",
            iconKey = "bakery_dairy",
            shopCategoryTitle = "Bakery, Cake, Dairy & Fresh, Frozen",
            matches = { prod ->
                prod.shopCategory == "Bakery, Cake, Dairy & Fresh, Frozen" ||
                    prod.shopCategory == "Eggs, Meat & Fish"
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "dairy",
                    label = "Milk, Butter & Cheese",
                    shopSubCategory = "Dairy",
                    matches = { p -> p.subCategory == "Dairy" }
                ),
                PastOrderSubOption(
                    id = "cakes_pastries",
                    label = "Cakes & Pastries",
                    shopSubCategory = "Cakes & Pastries",
                    matches = { p -> p.subCategory == "Cakes & Pastries" }
                ),
                PastOrderSubOption(
                    id = "fresh_frozen",
                    label = "Frozen Snacks & Momos",
                    shopSubCategory = "Fresh & Frozen",
                    matches = { p -> p.subCategory == "Fresh & Frozen" || p.shopCategory == "Eggs, Meat & Fish" }
                ),
                PastOrderSubOption(
                    id = "rusk_bakery",
                    label = "Rusk & Bakery",
                    shopSubCategory = "Cookies, Rusk & Khari",
                    matches = { p ->
                        p.subCategory in setOf("Cookies, Rusk & Khari", "Bakery Snacks", "Breads & Buns")
                    }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_cleaning",
            title = "Cleaning & Home",
            iconKey = "cleaning_household",
            shopCategoryTitle = "Cleaning & Household",
            matches = { prod ->
                prod.shopCategory == "Cleaning & Household" ||
                    prod.shopCategory == "Paper Goods & Disposables"
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "surface_cleaners",
                    label = "Floor & Surface Cleaners",
                    shopSubCategory = "All Purpose Cleaners",
                    matches = { p -> p.subCategory == "All Purpose Cleaners" }
                ),
                PastOrderSubOption(
                    id = "detergents_dishwash",
                    label = "Detergents & Dishwash",
                    shopSubCategory = "Detergents & Dishwash",
                    matches = { p -> p.subCategory == "Detergents & Dishwash" }
                ),
                PastOrderSubOption(
                    id = "fresheners",
                    label = "Fresheners & Repellents",
                    shopSubCategory = "Fresheners & Repellents",
                    matches = { p -> p.subCategory == "Fresheners & Repellents" }
                ),
                PastOrderSubOption(
                    id = "mops_scrubs",
                    label = "Scrubs & Brushes",
                    shopSubCategory = "Mops, Brushes & Scrubs",
                    matches = { p -> p.subCategory == "Mops, Brushes & Scrubs" }
                ),
                PastOrderSubOption(
                    id = "paper_foil",
                    label = "Foil, Tissues & Bags",
                    matches = { p -> p.shopCategory == "Paper Goods & Disposables" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_baby_care",
            title = "Baby & Hygiene",
            iconKey = "baby_care",
            shopCategoryTitle = "Baby Care, Female & Hygiene",
            matches = { prod -> prod.shopCategory == "Baby Care, Female & Hygiene" },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "feminine_hygiene",
                    label = "Feminine Hygiene",
                    shopSubCategory = "Feminine Hygiene",
                    matches = { p -> p.subCategory == "Feminine Hygiene" }
                ),
                PastOrderSubOption(
                    id = "baby_bath",
                    label = "Baby Bath & Care",
                    shopSubCategory = "Baby Bath & Hygiene",
                    matches = { p -> p.subCategory == "Baby Bath & Hygiene" }
                ),
                PastOrderSubOption(
                    id = "diapers_wipes",
                    label = "Diapers & Wipes",
                    shopSubCategory = "Diapers & Wipes",
                    matches = { p -> p.subCategory == "Diapers & Wipes" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_ayurveda_wellness",
            title = "Ayurveda",
            iconKey = "ayurveda_wellness",
            shopCategoryTitle = "Ayurveda, Health & Wellness",
            matches = { prod -> prod.shopCategory == "Ayurveda, Health & Wellness" },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "herbal_digestives",
                    label = "Herbal & Digestives",
                    shopSubCategory = "Herbal Supplements & Digestives",
                    matches = { p -> p.subCategory == "Herbal Supplements & Digestives" }
                ),
                PastOrderSubOption(
                    id = "immunity_chyawanprash",
                    label = "Immunity & Honey",
                    shopSubCategory = "Chyawanprash & Immunity",
                    matches = { p -> p.subCategory == "Chyawanprash & Immunity" }
                ),
                PastOrderSubOption(
                    id = "pain_first_aid",
                    label = "Pain Relief & Balms",
                    shopSubCategory = "Pain Relief & First Aid",
                    matches = { p -> p.subCategory == "Pain Relief & First Aid" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_stationery_toys_gifts",
            title = "Stationery",
            iconKey = "stationery_toys_gifts",
            shopCategoryTitle = "Stationery, Toys & Gifts",
            matches = { prod -> prod.shopCategory == "Stationery, Toys & Gifts" },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "notebooks_pens",
                    label = "Notebooks & Pens",
                    shopSubCategory = "Notebooks, Pens & School Supplies",
                    matches = { p -> p.subCategory == "Notebooks, Pens & School Supplies" }
                ),
                PastOrderSubOption(
                    id = "office_art",
                    label = "Office & Art Supplies",
                    shopSubCategory = "Office & Art Stationery",
                    matches = { p -> p.subCategory == "Office & Art Stationery" }
                )
            )
        ),
        PastOrderAisleTab(
            id = "shop_more_bulk",
            title = "Bulk & More",
            iconKey = "industrial_catering",
            matches = { prod ->
                prod.shopCategory in setOf(
                    "Industrial & Catering",
                    "Electronic Appliances, Home & Kitchen Essentials",
                    "Gourmet & World Food",
                    "Fruits & Vegetables"
                )
            },
            subOptions = listOf(
                PastOrderSubOption(
                    id = "bulk_horeca",
                    label = "Bulk & HoReCa",
                    matches = { p -> p.shopCategory == "Industrial & Catering" }
                ),
                PastOrderSubOption(
                    id = "herbs_veg",
                    label = "Herbs & Produce",
                    matches = { p -> p.shopCategory == "Fruits & Vegetables" }
                ),
                PastOrderSubOption(
                    id = "gourmet_world",
                    label = "Gourmet & World",
                    matches = { p -> p.shopCategory == "Gourmet & World Food" }
                ),
                PastOrderSubOption(
                    id = "electricals",
                    label = "Batteries & Electricals",
                    matches = { p -> p.shopCategory == "Electronic Appliances, Home & Kitchen Essentials" }
                )
            )
        )
    )

    fun filterAndRank(
        products: List<Product>,
        aisle: PastOrderAisleTab,
        selectedSubId: String?,
        quickFilter: PastOrderQuickFilter,
        pastOrderedIds: Set<String>,
        cartProductIds: Set<String>
    ): List<Product> {
        val aisleMatches = products.filter(aisle.matches)
        val subOption = if (selectedSubId.isNullOrBlank()) {
            null
        } else {
            aisle.subOptions.firstOrNull { it.id == selectedSubId }
        }
        val subMatches = if (subOption != null) {
            aisleMatches.filter(subOption.matches)
        } else {
            aisleMatches
        }

        val refined = when (quickFilter) {
            PastOrderQuickFilter.POPULAR -> subMatches
            PastOrderQuickFilter.BUY_AGAIN -> subMatches.filter { it.id in pastOrderedIds }
            PastOrderQuickFilter.UNDER_100 -> subMatches.filter { it.defaultVariant.sellingPrice <= 100.0 }
            PastOrderQuickFilter.LOW_TO_HIGH -> subMatches
            PastOrderQuickFilter.IN_CART -> subMatches.filter { it.id in cartProductIds }
        }

        val comparator = when (quickFilter) {
            PastOrderQuickFilter.LOW_TO_HIGH -> compareBy<Product>(
                { if (it.defaultVariant.isInStock) 0 else 1 },
                { it.defaultVariant.sellingPrice },
                { it.name }
            )
            else -> Comparator<Product> { a, b ->
                val aPast = if (a.id in pastOrderedIds) 1 else 0
                val bPast = if (b.id in pastOrderedIds) 1 else 0
                if (aPast != bPast) return@Comparator bPast - aPast
                val aStock = if (a.defaultVariant.isInStock) 1 else 0
                val bStock = if (b.defaultVariant.isInStock) 1 else 0
                if (aStock != bStock) return@Comparator bStock - aStock
                val aFeat = if (a.isFeatured) 1 else 0
                val bFeat = if (b.isFeatured) 1 else 0
                if (aFeat != bFeat) return@Comparator bFeat - aFeat
                b.reviewCount - a.reviewCount
            }
        }

        return refined.sortedWith(comparator)
    }

    @DrawableRes
    fun resolveTabDrawableRes(iconKey: String): Int = when (iconKey) {
        "top_picks" -> R.drawable.ic_past_top_picks
        "beauty", "beauty_hygiene" -> R.drawable.ic_cat_beauty
        "masala_spices" -> R.drawable.ic_past_masala_spices
        "atta_rice_grains", "foodgrains" -> R.drawable.ic_cat_foodgrains
        "oil_ghee" -> R.drawable.ic_past_oil_ghee
        "snacks_branded" -> R.drawable.ic_cat_snacks
        "beverages" -> R.drawable.ic_cat_beverages
        "bakery_dairy" -> R.drawable.ic_past_bakery_dairy
        "cleaning_household" -> R.drawable.ic_cat_cleaning
        "baby_care" -> R.drawable.ic_cat_baby_care
        "ayurveda_wellness" -> R.drawable.ic_cat_ayurveda
        "stationery_toys_gifts" -> R.drawable.ic_cat_stationery
        "fruits_veg" -> R.drawable.ic_cat_fruits_veg
        "industrial_catering" -> R.drawable.ic_past_gourmet_world
        else -> R.drawable.ic_past_top_picks
    }
}

@Composable
internal fun PastOrderTabArtwork(
    iconKey: String,
    modifier: Modifier = Modifier
) {
    val drawableRes = PastOrdersBreakdownCatalog.resolveTabDrawableRes(iconKey)
    val isFullBleedTile = iconKey in setOf(
        "beauty",
        "beauty_hygiene",
        "atta_rice_grains",
        "foodgrains",
        "snacks_branded",
        "beverages",
        "cleaning_household",
        "baby_care",
        "ayurveda_wellness",
        "stationery_toys_gifts",
        "fruits_veg"
    )
    Box(
        modifier = modifier.clip(RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = if (isFullBleedTile) ContentScale.Crop else ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
