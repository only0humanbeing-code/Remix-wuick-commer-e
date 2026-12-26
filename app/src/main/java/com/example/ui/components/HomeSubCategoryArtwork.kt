package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Returns true when [resId] is a full-bleed square studio photograph (with its own soft pastel
 * backdrop) rather than a transparent-background PNG cutout cluster. Full-bleed studio images
 * should be rendered with [ContentScale.Crop] inside a rounded square frame so they fill cleanly.
 */
fun isFullBleedCategoryDrawable(@DrawableRes resId: Int): Boolean = when (resId) {
    R.drawable.ic_cat_fruits_veg,
    R.drawable.ic_cat_foodgrains,
    R.drawable.ic_cat_beverages,
    R.drawable.ic_cat_snacks,
    R.drawable.ic_cat_beauty,
    R.drawable.ic_cat_cleaning,
    R.drawable.ic_cat_baby_care,
    R.drawable.ic_cat_stationery,
    R.drawable.ic_cat_ayurveda,
    R.drawable.img_cat_industrial_catering,
    R.drawable.img_sub_catering_containers,
    R.drawable.img_sub_bath_body,
    R.drawable.img_sub_hair_care,
    R.drawable.img_sub_pharma_wellness,
    R.drawable.img_sub_baby_hygiene_care,
    R.drawable.img_sub_baby_food_formula,
    R.drawable.img_sub_baby_wipes -> true
    else -> false
}

/**
 * Renders a photorealistic real-brand product-pack cluster for any main/sub-category
 * across QuickKart's 16 departments (Home Shop-by-Category grids, Split Category Browser,
 * and Shop By Category screen).
 */
@Composable
fun HomeSubCategoryProductArtwork(
    groupId: String,
    subCategory: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp
) {
    val drawableRes = remember(groupId, subCategory) {
        resolveSubCategoryDrawableRes(groupId, subCategory)
    }
    val fullBleed = remember(drawableRes) { isFullBleedCategoryDrawable(drawableRes) }
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = subCategory,
        contentScale = if (fullBleed) ContentScale.Crop else ContentScale.Fit,
        modifier = if (fullBleed) {
            modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius))
        } else {
            modifier.fillMaxSize()
        }
    )
}

/**
 * Resolves a main department [groupIdOrKey] to a crisp studio real-brand product-cluster
 * drawable for department headers, filter chips, and Shop by Category list rows.
 */
@DrawableRes
fun resolveMainCategoryDrawableRes(groupIdOrKey: String): Int = when (groupIdOrKey) {
    "shop_fruits_veg", "fruits_veg" -> R.drawable.ic_cat_fruits_veg
    "shop_foodgrains", "foodgrains" -> R.drawable.ic_cat_foodgrains
    "shop_bakery_dairy", "bakery_dairy" -> R.drawable.ic_past_bakery_dairy
    "shop_beverages", "beverages" -> R.drawable.ic_cat_beverages
    "shop_snacks_branded", "snacks_branded" -> R.drawable.ic_cat_snacks
    "shop_beauty_hygiene", "beauty_hygiene" -> R.drawable.ic_cat_beauty
    "shop_cleaning", "cleaning_household" -> R.drawable.ic_cat_cleaning
    "shop_kitchen_pets", "kitchen_garden_pets" -> R.drawable.ic_past_kitchen_garden_pets
    "shop_eggs_meat", "eggs_meat_fish" -> R.drawable.ic_past_eggs_meat_fish
    "shop_gourmet", "gourmet_world" -> R.drawable.ic_past_gourmet_world
    "shop_baby_care", "baby_care" -> R.drawable.ic_cat_baby_care
    "shop_stationery_toys_gifts", "stationery_toys_gifts" -> R.drawable.ic_cat_stationery
    "shop_paper_disposables", "paper_disposables" -> R.drawable.ic_past_paper_disposables
    "shop_industrial_catering", "industrial_catering" -> R.drawable.img_cat_industrial_catering
    "shop_pantry", "pantry" -> R.drawable.img_cat_pantry
    "shop_ayurveda_wellness", "ayurveda_wellness" -> R.drawable.ic_cat_ayurveda
    "shop_electronics", "electronics" -> R.drawable.ic_past_electronics
    else -> R.drawable.ic_past_top_picks
}

/**
 * Resolves every department + sub-category in [com.example.data.local.ShopCategoryTaxonomy]
 * to a dedicated studio real-brand product-cluster drawable, replacing mismatched or
 * low-quality legacy artwork with crisp branded photography.
 */
@DrawableRes
fun resolveSubCategoryDrawableRes(groupId: String, subCategory: String): Int {
    val sub = subCategory.trim().lowercase()

    when (groupId) {
        "shop_fruits_veg" -> when {
            "cut" in sub || "sprout" in sub -> return R.drawable.ic_sub_cuts_sprouts
            "exotic" in sub -> return R.drawable.ic_sub_exotic_produce
            "flower" in sub || "bouquet" in sub -> return R.drawable.ic_sub_flowers_herbs
            "herb" in sub || "seasoning" in sub -> return R.drawable.ic_sub_herbs_seasonings
            "organic" in sub -> return R.drawable.ic_sub_organic_produce
            "fruit" in sub -> return R.drawable.ic_sub_fresh_fruits
            "veg" in sub -> return R.drawable.ic_sub_fresh_vegetables
        }

        "shop_foodgrains" -> when {
            "atta" in sub || "flour" in sub || "sooji" in sub -> return R.drawable.ic_cat_foodgrains
            "dal" in sub || "pulse" in sub -> return R.drawable.ic_past_dal_pulses
            "dry fruit" in sub || "nut" in sub -> return R.drawable.ic_sub_dry_fruits
            "oil" in sub || "ghee" in sub -> return R.drawable.ic_past_oil_ghee
            "masala" in sub || "spice" in sub -> return R.drawable.ic_past_masala_spices
            "organic" in sub -> return R.drawable.ic_sub_organic_staples
            "rice" in sub -> return R.drawable.ic_sub_rice_products
            "salt" in sub || "sugar" in sub || "jaggery" in sub -> return R.drawable.ic_sub_salt_sugar
        }

        "shop_bakery_dairy" -> when {
            "bakery snack" in sub -> return R.drawable.ic_sub_bakery_snacks
            "cake" in sub || "pastr" in sub -> return R.drawable.ic_sub_cakes_pastries
            "cookie" in sub || "rusk" in sub || "khari" in sub -> return R.drawable.ic_sub_cookies_rusk
            "bread" in sub || "bun" in sub -> return R.drawable.ic_past_bakery_dairy
            "frozen" in sub -> return R.drawable.ic_past_frozen_instant
            "non dairy" in sub || "non-dairy" in sub -> return R.drawable.ic_sub_non_dairy
            "dairy" in sub -> return R.drawable.ic_sub_dairy
        }

        "shop_beverages" -> when {
            "coffee" in sub -> return R.drawable.ic_sub_coffee
            "tea" in sub -> return R.drawable.ic_past_tea_coffee
            "juice" in sub -> return R.drawable.ic_sub_fruit_juices
            "water" in sub -> return R.drawable.ic_sub_water_bottles
            "nutrition" in sub || "supplement" in sub -> return R.drawable.ic_sub_nutrition_mix
            "energy" in sub || "soft" in sub -> return R.drawable.ic_cat_beverages
        }

        "shop_snacks_branded" -> when {
            "biscuit" in sub || "cookie" in sub -> return R.drawable.ic_sub_cookies_rusk
            "breakfast" in sub || "cereal" in sub -> return R.drawable.ic_past_breakfast_instant
            "chocolate" in sub || "cand" in sub -> return R.drawable.ic_sub_chocolates_candies
            "mithai" in sub || "sweet" in sub -> return R.drawable.ic_sub_indian_mithai
            "noodle" in sub || "pasta" in sub || "vermicelli" in sub -> return R.drawable.ic_past_noodles_pasta
            "pickle" in sub || "chutney" in sub -> return R.drawable.ic_sub_pickles_chutney
            "ready to cook" in sub || "ready to eat" in sub -> return R.drawable.ic_sub_ready_to_cook
            "spread" in sub || "sauce" in sub || "ketchup" in sub -> return R.drawable.ic_sub_sauces_ketchup
            "snack" in sub || "namkeen" in sub -> return R.drawable.ic_cat_snacks
        }

        "shop_beauty_hygiene" -> when {
            "bath" in sub || "hand wash" in sub -> return R.drawable.img_sub_bath_body
            "fragrance" in sub || "deo" in sub || "perfume" in sub -> return R.drawable.ic_sub_deos_perfumes
            "hair" in sub -> return R.drawable.img_sub_hair_care
            "sexual" in sub -> return R.drawable.ic_sub_sexual_wellness
            "health" in sub || "medicine" in sub || "wellness" in sub -> return R.drawable.img_sub_pharma_wellness
            "makeup" in sub -> return R.drawable.ic_sub_makeup
            "men" in sub || "grooming" in sub -> return R.drawable.ic_sub_mens_grooming
            "oral" in sub -> return R.drawable.ic_sub_oral_care
            "skin" in sub -> return R.drawable.ic_cat_beauty
        }

        "shop_cleaning" -> when {
            "all purpose" in sub || "toilet" in sub || "cleaner" in sub -> return R.drawable.ic_sub_toilet_cleaners
            "bin" in sub || "bathroom" in sub -> return R.drawable.ic_sub_bathroom_bins
            "car" in sub || "shoe" in sub -> return R.drawable.ic_sub_car_shoe_care
            "garbage" in sub || "disposable" in sub -> return R.drawable.ic_sub_garbage_bags
            "freshener" in sub || "repellent" in sub -> return R.drawable.ic_sub_fresheners_repellents
            "mop" in sub || "brush" in sub || "scrub" in sub -> return R.drawable.ic_sub_mops_scrubs
            "party" in sub || "festive" in sub -> return R.drawable.ic_sub_party_festive
            "pooja" in sub || "puja" in sub -> return R.drawable.ic_sub_pooja_needs
            "stationery" in sub -> return R.drawable.ic_cat_stationery
            "detergent" in sub || "dishwash" in sub -> return R.drawable.ic_cat_cleaning
        }

        "shop_kitchen_pets" -> when {
            "pet" in sub -> return R.drawable.ic_sub_pet_care
            "storage" in sub || "accessor" in sub -> return R.drawable.ic_sub_kitchen_storage
            "garden" in sub -> return R.drawable.ic_sub_gardening_storage
            "steel" in sub || "utensil" in sub -> return R.drawable.ic_past_kitchen_garden_pets
        }

        "shop_eggs_meat" -> when {
            "egg" in sub -> return R.drawable.ic_sub_eggs_pack
            "poultry" in sub || "chicken" in sub -> return R.drawable.ic_sub_poultry_chicken
            "sausage" in sub || "bacon" in sub || "salami" in sub -> return R.drawable.ic_sub_sausages_coldcuts
            "mutton" in sub || "lamb" in sub -> return R.drawable.ic_sub_meat_fish
            "pork" in sub || "meat" in sub || "fish" in sub -> return R.drawable.ic_past_eggs_meat_fish
        }

        "shop_gourmet" -> when {
            "cereal" in sub || "breakfast" in sub -> return R.drawable.ic_past_breakfast_instant
            "chocolate" in sub || "biscuit" in sub -> return R.drawable.ic_sub_chocolates_candies
            "drink" in sub || "beverage" in sub -> return R.drawable.ic_sub_fruit_juices
            "oil" in sub || "vinegar" in sub -> return R.drawable.ic_past_gourmet_world
            "sauce" in sub || "spread" in sub || "dip" in sub -> return R.drawable.ic_sub_sauces_ketchup
            "dry fruit" in sub || "nut" in sub || "snack" in sub -> return R.drawable.ic_sub_dry_fruits
            "tinned" in sub || "processed" in sub -> return R.drawable.ic_sub_ready_to_cook
        }

        "shop_baby_care" -> when {
            "feminine" in sub -> return R.drawable.ic_cat_baby_care
            "diaper" in sub || "wipe" in sub -> return R.drawable.img_sub_baby_wipes
            "accessor" in sub -> return R.drawable.ic_sub_baby_accessories
            "bath" in sub || "hygiene" in sub -> return R.drawable.img_sub_baby_hygiene_care
            "food" in sub || "formula" in sub -> return R.drawable.img_sub_baby_food_formula
        }

        "shop_stationery_toys_gifts" -> when {
            "gift" in sub || "hamper" in sub || "wrap" in sub -> return R.drawable.ic_sub_gift_hampers
            "toy" in sub || "game" in sub || "puzzle" in sub -> return R.drawable.ic_sub_toys_gifts
            "notebook" in sub || "pen" in sub || "school" in sub -> return R.drawable.ic_past_stationery_toys_gifts
            "office" in sub || "art" in sub -> return R.drawable.ic_cat_stationery
        }

        "shop_paper_disposables" -> when {
            "foil" in sub || "wrap" in sub -> return R.drawable.ic_sub_foil_wraps
            "garbage" in sub || "liner" in sub -> return R.drawable.ic_sub_garbage_bags
            "plate" in sub || "cup" in sub || "cutlery" in sub -> return R.drawable.ic_sub_paper_plates_cups
            "tissue" in sub || "napkin" in sub || "roll" in sub -> return R.drawable.ic_past_paper_disposables
        }

        "shop_industrial_catering" -> when {
            "bulk" in sub || "horeca" in sub || "oil" in sub || "staple" in sub -> return R.drawable.img_cat_industrial_catering
            "container" in sub || "packaging" in sub -> return R.drawable.img_sub_catering_containers
            "sauce" in sub || "seasoning" in sub -> return R.drawable.ic_sub_sauces_ketchup
            "cleaning" in sub || "hygiene" in sub -> return R.drawable.ic_sub_toilet_cleaners
        }

        "shop_pantry" -> when {
            "tea" in sub || "coffee" in sub || "creamer" in sub -> return R.drawable.img_cat_pantry
            "biscuit" in sub || "cookie" in sub || "snack" in sub -> return R.drawable.ic_cat_snacks
            "sugar" in sub || "spread" in sub -> return R.drawable.ic_cat_foodgrains
            "cup" in sub || "tissue" in sub -> return R.drawable.ic_sub_paper_plates_cups
        }

        "shop_ayurveda_wellness" -> when {
            "juice" in sub || "tonic" in sub -> return R.drawable.ic_sub_ayurvedic_juices
            "chyawanprash" in sub || "immunity" in sub -> return R.drawable.ic_cat_ayurveda
            "supplement" in sub || "digestive" in sub || "herbal" in sub -> return R.drawable.ic_past_ayurveda_wellness
            "pain" in sub || "first aid" in sub -> return R.drawable.img_sub_pharma_wellness
        }

        "shop_electronics" -> when {
            "audio" in sub -> return R.drawable.ic_sub_audio_devices
            "electrical" in sub -> return R.drawable.ic_sub_electrical_acc
            "wearable" in sub || "smart" in sub -> return R.drawable.ic_sub_smart_wearables
            "grooming" in sub || "personal care" in sub -> return R.drawable.ic_sub_grooming_appliances
            "home" in sub || "kitchen" in sub || "appliance" in sub -> return R.drawable.ic_past_electronics
        }
    }

    return resolveMainCategoryDrawableRes(groupId)
}
