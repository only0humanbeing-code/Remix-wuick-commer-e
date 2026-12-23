package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R

data class BritanniaBrandInfo(
    val name: String,
    val segment: String,
    @DrawableRes val logoRes: Int
)

/**
 * Official curated portfolio of Britannia Industries consumer brands with high-resolution
 * bundled logos matching the exact official Britannia Brands directory.
 */
object BritanniaBrandCatalog {

    const val PARENT_BRAND_ID: String = "brand_britannia"

    @DrawableRes
    val corporateLogoRes: Int = R.drawable.ic_mfg_britannia

    val brands: List<BritanniaBrandInfo> = listOf(
        BritanniaBrandInfo("Marie Gold", "Tea-Time Biscuits", R.drawable.logo_britannia_marie_gold),
        BritanniaBrandInfo("Toastea", "Crisp Rusk", R.drawable.logo_britannia_toastea),
        BritanniaBrandInfo("Pure Magic", "Choco Cookies", R.drawable.logo_britannia_pure_magic),
        BritanniaBrandInfo("Little Hearts", "Pop-Heart Biscuits", R.drawable.logo_britannia_little_hearts),
        BritanniaBrandInfo("Nice Time", "Coconut Biscuits", R.drawable.logo_britannia_nice_time),
        BritanniaBrandInfo("NutriChoice", "Healthy Biscuits", R.drawable.logo_britannia_nutrichoice),
        BritanniaBrandInfo("Good Day", "Butter Cookies", R.drawable.logo_britannia_good_day),
        BritanniaBrandInfo("50-50", "Sweet & Salty Crackers", R.drawable.logo_britannia_50_50),
        BritanniaBrandInfo("Milk Bikis", "Milk Biscuits", R.drawable.logo_britannia_milk_bikis),
        BritanniaBrandInfo("Jim Jam", "Jam Cream Biscuits", R.drawable.logo_britannia_jim_jam),
        BritanniaBrandInfo("Bourbon", "Choco Cream Biscuits", R.drawable.logo_britannia_bourbon),
        BritanniaBrandInfo("Treat", "Wafers & Cream Biscuits", R.drawable.logo_britannia_treat),
        BritanniaBrandInfo("Bakers Pride", "Artisan Bakery & Cakes", R.drawable.logo_britannia_bakers_pride),
        BritanniaBrandInfo("Digestive Biscuit", "Wholesome Wheat", R.drawable.logo_britannia_digestive_biscuit)
    )

    private val exactByNormalizedName: Map<String, BritanniaBrandInfo> by lazy {
        brands.associateBy { normalize(it.name) }
    }

    private fun normalize(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9]+"), "")

    /**
     * Resolves a bundled local logo drawable for any official Britannia Industries brand or alias.
     */
    @DrawableRes
    fun resolveLocalDrawableRes(brandName: String): Int? {
        val norm = normalize(brandName)
        if (norm.isBlank()) return null
        exactByNormalizedName[norm]?.let { return it.logoRes }
        return when {
            norm == "britannia" || norm == "britanniaindustries" -> corporateLogoRes
            norm == "treatwafers" || norm == "britanniatreat" -> R.drawable.logo_britannia_treat
            norm == "britanniacakes" || norm == "bakerspride" -> R.drawable.logo_britannia_bakers_pride
            norm == "britanniagoodday" -> R.drawable.logo_britannia_good_day
            norm == "britanniabourbon" -> R.drawable.logo_britannia_bourbon
            norm == "britanniamariegold" -> R.drawable.logo_britannia_marie_gold
            norm == "britannia5050" || norm == "fiftyfifty" -> R.drawable.logo_britannia_50_50
            norm == "britannianutrichoice" -> R.drawable.logo_britannia_nutrichoice
            norm == "britanniadigestive" -> R.drawable.logo_britannia_digestive_biscuit
            else -> null
        }
    }
}
