package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R

data class DaburBrandInfo(
    val name: String,
    val segment: String,
    @DrawableRes val logoRes: Int
)

/**
 * Official curated portfolio of Dabur India Limited trusted consumer brands with
 * high-resolution bundled logos extracted directly from the official Dabur Trusted Brand List.
 */
object DaburBrandCatalog {

    const val PARENT_BRAND_ID: String = "brand_dabur"

    @DrawableRes
    val corporateLogoRes: Int = R.drawable.ic_mfg_dabur

    val brands: List<DaburBrandInfo> = listOf(
        DaburBrandInfo("Dabur Chyawanprash", "Ayurvedic Immunity", R.drawable.logo_dabur_chyawanprash),
        DaburBrandInfo("Dabur Red", "Ayurvedic Oral Care", R.drawable.logo_dabur_red),
        DaburBrandInfo("Dabur Honey", "Pure Honey & Wellness", R.drawable.logo_dabur_honey),
        DaburBrandInfo("Real Fruit Power", "Fruit Juices & Nectars", R.drawable.logo_dabur_real),
        DaburBrandInfo("Siens by Dabur", "Health Supplements", R.drawable.logo_dabur_siens),
        DaburBrandInfo("Vatika Naturals", "Natural Hair Care", R.drawable.logo_dabur_vatika),
        DaburBrandInfo("Dabur Gulabari", "Rose Water & Skin Care", R.drawable.logo_dabur_gulabari),
        DaburBrandInfo("Dabur Glucose-D", "Instant Energy", R.drawable.logo_dabur_glucose_d),
        DaburBrandInfo("Dabur Health Juices", "Ayurvedic Juices & Tonics", R.drawable.logo_dabur_health_juices)
    )

    private val exactByNormalizedName: Map<String, DaburBrandInfo> by lazy {
        brands.associateBy { normalize(it.name) }
    }

    private fun normalize(value: String): String =
        value.trim()
            .lowercase()
            .replace("é", "e")
            .replace(Regex("[^a-z0-9]+"), "")

    /**
     * Resolves a bundled local logo drawable for any official Dabur India brand or alias.
     */
    @DrawableRes
    fun resolveLocalDrawableRes(brandName: String): Int? {
        val norm = normalize(brandName)
        if (norm.isBlank()) return null
        exactByNormalizedName[norm]?.let { return it.logoRes }
        return when {
            norm == "dabur" || norm == "daburindia" || norm == "daburindialimited" -> corporateLogoRes
            norm == "chyawanprash" || norm == "daburchyawanprash" -> R.drawable.logo_dabur_chyawanprash
            norm == "daburred" || norm == "daburredpaste" || norm == "redpaste" -> R.drawable.logo_dabur_red
            norm == "daburhoney" -> R.drawable.logo_dabur_honey
            norm == "real" || norm == "realactiv" || norm == "realfruitpower" || norm == "realjuices" -> R.drawable.logo_dabur_real
            norm == "siens" || norm == "siensbydabur" -> R.drawable.logo_dabur_siens
            norm == "vatika" || norm == "vatikanaturals" || norm == "daburvatika" -> R.drawable.logo_dabur_vatika
            norm == "gulabari" || norm == "daburgulabari" -> R.drawable.logo_dabur_gulabari
            norm == "glucosed" || norm == "daburglucosed" -> R.drawable.logo_dabur_glucose_d
            norm == "healthjuices" || norm == "daburhealthjuices" -> R.drawable.logo_dabur_health_juices
            else -> null
        }
    }
}
