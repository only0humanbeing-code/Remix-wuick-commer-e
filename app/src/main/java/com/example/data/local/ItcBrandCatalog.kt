package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R

data class ItcBrandInfo(
    val name: String,
    val segment: String,
    @DrawableRes val logoRes: Int
)

/**
 * Official curated portfolio of ITC Limited consumer brands with high-resolution bundled logos
 * extracted directly from the ITC Enduring Value brand poster.
 */
object ItcBrandCatalog {

    const val PARENT_BRAND_ID: String = "brand_itc"

    @DrawableRes
    val corporateLogoRes: Int = R.drawable.ic_mfg_itc

    val brands: List<ItcBrandInfo> = listOf(
        // Matches, Agarbatti & Home Rituals
        ItcBrandInfo("AIM", "Matches", R.drawable.logo_itc_aim),
        ItcBrandInfo("Homelites", "Matches", R.drawable.logo_itc_homelites),
        ItcBrandInfo("Dazzle", "Matches", R.drawable.logo_itc_dazzle),
        ItcBrandInfo("Mangaldeep", "Incense", R.drawable.logo_itc_mangaldeep),
        ItcBrandInfo("Pranah", "Wellness & Rituals", R.drawable.logo_itc_pranah),

        // Education & Stationery
        ItcBrandInfo("Classmate", "Stationery", R.drawable.logo_itc_classmate),
        ItcBrandInfo("Paperkraft", "Fine Stationery", R.drawable.logo_itc_paperkraft),

        // Personal Care, Beauty & Hygiene
        ItcBrandInfo("EDW Essenza", "Fragrances", R.drawable.logo_itc_edw_essenza),
        ItcBrandInfo("Dermafique", "Skincare", R.drawable.logo_itc_dermafique),
        ItcBrandInfo("Mother Sparsh", "Baby & Ayurvedic Care", R.drawable.logo_itc_mother_sparsh),
        ItcBrandInfo("Fiama", "Bath & Body", R.drawable.logo_itc_fiama),
        ItcBrandInfo("Mint-o", "Confectionery", R.drawable.logo_itc_minto),
        ItcBrandInfo("Candyman", "Confectionery", R.drawable.logo_itc_candyman),
        ItcBrandInfo("Vivel", "Bath & Soaps", R.drawable.logo_itc_vivel),
        ItcBrandInfo("Engage", "Fragrances", R.drawable.logo_itc_engage),
        ItcBrandInfo("Nimyle", "Home Hygiene", R.drawable.logo_itc_nimyle),
        ItcBrandInfo("Savlon", "Antiseptic & Hygiene", R.drawable.logo_itc_savlon),
        ItcBrandInfo("Shower to Shower", "Personal Care", R.drawable.logo_itc_shower_to_shower),
        ItcBrandInfo("Charmis", "Skincare", R.drawable.logo_itc_charmis),

        // Staples, Biscuits, Snacks & Packaged Foods
        ItcBrandInfo("Aashirvaad", "Staples & Atta", R.drawable.logo_itc_aashirvaad),
        ItcBrandInfo("Sunfeast", "Biscuits & Bakery", R.drawable.logo_itc_sunfeast),
        ItcBrandInfo("Bingo!", "Chips & Snacks", R.drawable.logo_itc_bingo),
        ItcBrandInfo("Kitchens of India", "Ready-to-Eat", R.drawable.logo_itc_kitchens_of_india),
        ItcBrandInfo("Sunfeast YiPPee!", "Noodles & Pasta", R.drawable.logo_itc_yippee),
        ItcBrandInfo("Sunfeast Dark Fantasy", "Choco Cookies", R.drawable.logo_itc_dark_fantasy),
        ItcBrandInfo("Mom's Magic", "Cookies", R.drawable.logo_itc_moms_magic),
        ItcBrandInfo("Farmlite", "Health Biscuits", R.drawable.logo_itc_farmlite),
        ItcBrandInfo("B Natural", "Juices & Beverages", R.drawable.logo_itc_b_natural),
        ItcBrandInfo("Sunfeast Milkshake", "Dairy Beverages", R.drawable.logo_itc_sunfeast_milkshake),
        ItcBrandInfo("Prasuma", "Frozen & Gourmet", R.drawable.logo_itc_prasuma),
        ItcBrandInfo("ITC Master Chef", "Frozen & Spices", R.drawable.logo_itc_master_chef),
        ItcBrandInfo("24 Mantra Organic", "Organic Staples", R.drawable.logo_itc_24_mantra),
        ItcBrandInfo("Sunbean", "Gourmet Coffee", R.drawable.logo_itc_sunbean),
        ItcBrandInfo("Farmland", "Fresh Produce", R.drawable.logo_itc_farmland),
        ItcBrandInfo("Sunrise Pure", "Spices", R.drawable.logo_itc_sunrise_pure),
        ItcBrandInfo("Right Shift", "Healthy Nutrition", R.drawable.logo_itc_right_shift),
        ItcBrandInfo("Sunfeast Fantastik!", "Choco Treats", R.drawable.logo_itc_fantastik),
        ItcBrandInfo("Yoga Bar", "Healthy Bars & Oats", R.drawable.logo_itc_yoga_bar),
        ItcBrandInfo("ITC Expert Food Solutions", "HoReCa & Foodservice", R.drawable.logo_itc_expert_food)
    )

    private val exactByNormalizedName: Map<String, ItcBrandInfo> by lazy {
        brands.associateBy { normalize(it.name) }
    }

    private fun normalize(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9]+"), "")

    /**
     * Resolves a bundled local logo drawable for any official ITC consumer brand or legacy alias.
     */
    @DrawableRes
    fun resolveLocalDrawableRes(brandName: String): Int? {
        val norm = normalize(brandName)
        if (norm.isBlank()) return null
        exactByNormalizedName[norm]?.let { return it.logoRes }
        return when {
            norm == "itc" || norm == "itclimited" -> corporateLogoRes
            norm == "homelites" || norm == "homelite" -> R.drawable.logo_itc_homelites
            norm == "minto" || norm == "mintoo" -> R.drawable.logo_itc_minto
            norm == "essenza" || norm == "edwessenza" || norm == "essenzadiwills" -> R.drawable.logo_itc_edw_essenza
            norm == "sunfeastwowzers" || norm == "wowzers" -> R.drawable.logo_itc_sunfeast
            norm == "yippee" || norm == "sunfeastyippee" -> R.drawable.logo_itc_yippee
            norm == "darkfantasy" || norm == "sunfeastdarkfantasy" -> R.drawable.logo_itc_dark_fantasy
            norm == "fantastik" || norm == "sunfeastfantastik" -> R.drawable.logo_itc_fantastik
            norm == "momsmagic" || norm == "sunfeastmomsmagic" -> R.drawable.logo_itc_moms_magic
            norm == "farmlite" || norm == "sunfeastfarmlite" -> R.drawable.logo_itc_farmlite
            norm == "sunbeean" -> R.drawable.logo_itc_sunbean
            norm == "24mantra" || norm == "24mantraorganic" -> R.drawable.logo_itc_24_mantra
            norm == "sunrise" || norm == "sunrisepure" -> R.drawable.logo_itc_sunrise_pure
            norm == "masterchef" || norm == "itcmasterchef" -> R.drawable.logo_itc_master_chef
            norm == "expertfoodsolutions" || norm == "itcexpertfoodsolutions" -> R.drawable.logo_itc_expert_food
            norm == "yogabar" -> R.drawable.logo_itc_yoga_bar
            else -> null
        }
    }
}
