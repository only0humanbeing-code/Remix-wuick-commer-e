package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R

data class PepsiCoBrandInfo(
    val name: String,
    val segment: String,
    @DrawableRes val logoRes: Int
)

/**
 * Official curated portfolio of PepsiCo India consumer brands with high-resolution bundled logos
 * extracted directly from the official PepsiCo India Beverages & Foods poster.
 */
object PepsiCoBrandCatalog {

    const val PARENT_BRAND_ID: String = "brand_pepsico"

    @DrawableRes
    val corporateLogoRes: Int = R.drawable.ic_mfg_pepsico

    val brands: List<PepsiCoBrandInfo> = listOf(
        // Beverages (13 brands)
        PepsiCoBrandInfo("Pepsi", "Cola & Soft Drinks", R.drawable.logo_pepsico_pepsi),
        PepsiCoBrandInfo("Diet Pepsi", "Zero Sugar Cola", R.drawable.logo_pepsico_diet_pepsi),
        PepsiCoBrandInfo("7UP", "Lemon-Lime Drink", R.drawable.logo_pepsico_7up),
        PepsiCoBrandInfo("Nimbooz", "Lemon Refreshment", R.drawable.logo_pepsico_nimbooz),
        PepsiCoBrandInfo("Mountain Dew", "Citrus Soft Drink", R.drawable.logo_pepsico_mountain_dew),
        PepsiCoBrandInfo("Mirinda", "Orange Soft Drink", R.drawable.logo_pepsico_mirinda),
        PepsiCoBrandInfo("Slice", "Mango Drink", R.drawable.logo_pepsico_slice),
        PepsiCoBrandInfo("Tropicana", "Fruit Juices", R.drawable.logo_pepsico_tropicana),
        PepsiCoBrandInfo("Aquafina", "Packaged Water", R.drawable.logo_pepsico_aquafina),
        PepsiCoBrandInfo("Gatorade", "Sports Hydration", R.drawable.logo_pepsico_gatorade),
        PepsiCoBrandInfo("Sting", "Energy Drink", R.drawable.logo_pepsico_sting),
        PepsiCoBrandInfo("Adrenaline Rush", "Energy Drink", R.drawable.logo_pepsico_adrenaline_rush),
        PepsiCoBrandInfo("Lipton Ice Tea", "Ready-to-Drink Tea", R.drawable.logo_pepsico_lipton_ice_tea),

        // Foods & Snacks (7 brands)
        PepsiCoBrandInfo("Lay's", "Potato Chips", R.drawable.logo_pepsico_lays),
        PepsiCoBrandInfo("Kurkure", "Namkeen & Puffs", R.drawable.logo_pepsico_kurkure),
        PepsiCoBrandInfo("Doritos", "Tortilla Chips", R.drawable.logo_pepsico_doritos),
        PepsiCoBrandInfo("Cheetos", "Cheese Snacks", R.drawable.logo_pepsico_cheetos),
        PepsiCoBrandInfo("Uncle Chipps", "Potato Chips", R.drawable.logo_pepsico_uncle_chipps),
        PepsiCoBrandInfo("Red Rock Deli", "Gourmet Chips", R.drawable.logo_pepsico_red_rock_deli),
        PepsiCoBrandInfo("Quaker", "Oats & Breakfast", R.drawable.logo_pepsico_quaker)
    )

    private val exactByNormalizedName: Map<String, PepsiCoBrandInfo> by lazy {
        brands.associateBy { normalize(it.name) }
    }

    private fun normalize(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9]+"), "")

    /**
     * Resolves a bundled local logo drawable for any official PepsiCo India consumer brand or alias.
     */
    @DrawableRes
    fun resolveLocalDrawableRes(brandName: String): Int? {
        val norm = normalize(brandName)
        if (norm.isBlank()) return null
        exactByNormalizedName[norm]?.let { return it.logoRes }
        return when {
            norm == "pepsico" || norm == "pepsicoindia" -> corporateLogoRes
            norm == "7upnimbooz" || norm == "nimboozby7up" -> R.drawable.logo_pepsico_nimbooz
            norm == "lays" -> R.drawable.logo_pepsico_lays
            norm == "unclechips" || norm == "unclechipps" -> R.drawable.logo_pepsico_uncle_chipps
            norm == "liptonicedtea" || norm == "liptonicetea" -> R.drawable.logo_pepsico_lipton_ice_tea
            norm == "quakeroats" -> R.drawable.logo_pepsico_quaker
            norm == "stingenergy" -> R.drawable.logo_pepsico_sting
            else -> null
        }
    }
}
