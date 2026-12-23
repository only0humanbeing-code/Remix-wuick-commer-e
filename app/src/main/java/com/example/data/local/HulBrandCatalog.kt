package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R

data class HulBrandInfo(
    val name: String,
    val segment: String,
    @DrawableRes val logoRes: Int,
    val isCircularBadge: Boolean = false
)

/**
 * Official curated portfolio of Hindustan Unilever Limited (HUL) consumer brands with
 * high-resolution bundled logos extracted directly from the 3 official HUL brand posters
 * (Skin Cleansing & Hair Care, Skin Care / Oral Care / Wellbeing, and Home Care / Foods / Refreshments).
 */
object HulBrandCatalog {

    const val PARENT_BRAND_ID: String = "brand_hul"

    @DrawableRes
    val corporateLogoRes: Int = R.drawable.ic_mfg_hul

    val brands: List<HulBrandInfo> = listOf(
        // Page 1: Skin Cleansing & Hair Care (14 brands)
        HulBrandInfo("Lifebuoy", "Skin Cleansing", R.drawable.logo_hul_lifebuoy, isCircularBadge = true),
        HulBrandInfo("LUX", "Skin Cleansing", R.drawable.logo_hul_lux, isCircularBadge = true),
        HulBrandInfo("Pears", "Skin Cleansing", R.drawable.logo_hul_pears, isCircularBadge = true),
        HulBrandInfo("Dove", "Skin & Hair Care", R.drawable.logo_hul_dove, isCircularBadge = true),
        HulBrandInfo("Hamam", "Skin Cleansing", R.drawable.logo_hul_hamam, isCircularBadge = true),
        HulBrandInfo("Rexona", "Deodorants & Care", R.drawable.logo_hul_rexona, isCircularBadge = true),
        HulBrandInfo("Liril", "Skin Cleansing", R.drawable.logo_hul_liril, isCircularBadge = true),
        HulBrandInfo("VWash", "Intimate Hygiene", R.drawable.logo_hul_vwash, isCircularBadge = true),
        HulBrandInfo("Clinic Plus", "Hair Care", R.drawable.logo_hul_clinic_plus, isCircularBadge = true),
        HulBrandInfo("Sunsilk", "Hair Care", R.drawable.logo_hul_sunsilk, isCircularBadge = true),
        HulBrandInfo("TRESemmé", "Hair Care", R.drawable.logo_hul_tresemme, isCircularBadge = true),
        HulBrandInfo("Indulekha", "Ayurvedic Hair Care", R.drawable.logo_hul_indulekha, isCircularBadge = true),
        HulBrandInfo("Love Beauty & Planet", "Hair & Skin Care", R.drawable.logo_hul_love_beauty_planet, isCircularBadge = true),
        HulBrandInfo("Glow & Lovely", "Skin Care", R.drawable.logo_hul_glow_lovely, isCircularBadge = true),

        // Page 2: Skin Care, Oral Care & Wellbeing (14 additional unique brands)
        HulBrandInfo("POND'S", "Skin Care", R.drawable.logo_hul_ponds, isCircularBadge = true),
        HulBrandInfo("Vaseline", "Skin Care", R.drawable.logo_hul_vaseline, isCircularBadge = true),
        HulBrandInfo("LAKMÉ", "Beauty & Cosmetics", R.drawable.logo_hul_lakme, isCircularBadge = true),
        HulBrandInfo("NOVOLOGY", "Clinical Skin Care", R.drawable.logo_hul_novology, isCircularBadge = true),
        HulBrandInfo("Simple", "Gentle Skin Care", R.drawable.logo_hul_simple, isCircularBadge = true),
        HulBrandInfo("Happy Place", "Bath & Body", R.drawable.logo_hul_happy_place, isCircularBadge = true),
        HulBrandInfo("ACNESQUAD", "Acne Skin Care", R.drawable.logo_hul_acnesquad, isCircularBadge = true),
        HulBrandInfo("ELLE 18", "Colour Cosmetics", R.drawable.logo_hul_elle_18, isCircularBadge = true),
        HulBrandInfo("closeup", "Oral Care", R.drawable.logo_hul_closeup, isCircularBadge = true),
        HulBrandInfo("Pepsodent", "Oral Care", R.drawable.logo_hul_pepsodent, isCircularBadge = true),
        HulBrandInfo("Lever āyush", "Ayurvedic Care", R.drawable.logo_hul_ayush, isCircularBadge = true),
        HulBrandInfo("AXE", "Fragrances & Deos", R.drawable.logo_hul_axe, isCircularBadge = true),
        HulBrandInfo("OZiva", "Health & Wellbeing", R.drawable.logo_hul_oziva, isCircularBadge = true),
        HulBrandInfo("Wellbeing Nutrition", "Health & Wellbeing", R.drawable.logo_hul_wellbeing, isCircularBadge = true),

        // Page 3: Home Care, Foods & Refreshments (19 brands)
        HulBrandInfo("Vim", "Dishwash & Home Care", R.drawable.logo_hul_vim, isCircularBadge = false),
        HulBrandInfo("Domex", "Toilet & Floor Care", R.drawable.logo_hul_domex, isCircularBadge = false),
        HulBrandInfo("Cif", "Surface Cleaners", R.drawable.logo_hul_cif, isCircularBadge = false),
        HulBrandInfo("Active Wheel", "Fabric Wash", R.drawable.logo_hul_active_wheel, isCircularBadge = false),
        HulBrandInfo("Sunlight", "Fabric Wash", R.drawable.logo_hul_sunlight, isCircularBadge = false),
        HulBrandInfo("Surf excel", "Fabric Wash", R.drawable.logo_hul_surf_excel, isCircularBadge = false),
        HulBrandInfo("Rin", "Fabric Wash", R.drawable.logo_hul_rin, isCircularBadge = false),
        HulBrandInfo("Comfort", "Fabric Conditioner", R.drawable.logo_hul_comfort, isCircularBadge = false),
        HulBrandInfo("Hellmann's", "Mayonnaise & Spreads", R.drawable.logo_hul_hellmanns, isCircularBadge = false),
        HulBrandInfo("Kissan", "Jams & Ketchup", R.drawable.logo_hul_kissan, isCircularBadge = false),
        HulBrandInfo("Knorr", "Soups & Culinary", R.drawable.logo_hul_knorr, isCircularBadge = false),
        HulBrandInfo("Boost", "Health Food Drinks", R.drawable.logo_hul_boost, isCircularBadge = false),
        HulBrandInfo("Horlicks", "Health Food Drinks", R.drawable.logo_hul_horlicks, isCircularBadge = false),
        HulBrandInfo("Lipton", "Tea & Iced Tea", R.drawable.logo_hul_lipton, isCircularBadge = false),
        HulBrandInfo("Brooke Bond Taj Mahal", "Premium Tea", R.drawable.logo_hul_taj_mahal, isCircularBadge = false),
        HulBrandInfo("Brooke Bond Red Label", "Tea", R.drawable.logo_hul_red_label, isCircularBadge = false),
        HulBrandInfo("Brooke Bond 3 Roses", "Tea", R.drawable.logo_hul_3_roses, isCircularBadge = false),
        HulBrandInfo("Brooke Bond Taaza", "Tea", R.drawable.logo_hul_taaza, isCircularBadge = false),
        HulBrandInfo("Bru", "Coffee", R.drawable.logo_hul_bru, isCircularBadge = false)
    )

    private val exactByNormalizedName: Map<String, HulBrandInfo> by lazy {
        brands.associateBy { normalize(it.name) }
    }

    private fun normalize(value: String): String =
        value.trim()
            .lowercase()
            .replace("é", "e")
            .replace("ā", "a")
            .replace(Regex("[^a-z0-9]+"), "")

    fun resolveBrandInfo(brandName: String): HulBrandInfo? {
        val norm = normalize(brandName)
        if (norm.isBlank()) return null
        exactByNormalizedName[norm]?.let { return it }
        val aliasTarget = when {
            norm == "ponds" -> "ponds"
            norm == "lakme" -> "lakme"
            norm == "tresemme" -> "tresemme"
            norm == "ayush" || norm == "leverayush" -> "leverayush"
            norm == "wellbeing" || norm == "wellbeingnutrition" -> "wellbeingnutrition"
            norm == "findyourhappyplace" -> "happyplace"
            norm == "wheel" || norm == "activewheel" -> "activewheel"
            norm == "surf" || norm == "surfexcel" -> "surfexcel"
            norm == "bestfoods" || norm == "hellmanns" -> "hellmanns"
            norm == "redlabel" || norm == "brookebondredlabel" -> "brookebondredlabel"
            norm == "tajmahal" || norm == "brookebondtajmahal" -> "brookebondtajmahal"
            norm == "3roses" || norm == "threeroses" || norm == "brookebond3roses" -> "brookebond3roses"
            norm == "taaza" || norm == "brookebondtaaza" -> "brookebondtaaza"
            norm == "closeup" -> "closeup"
            norm == "glowlovely" || norm == "glowandlovely" || norm == "fairandlovely" -> "glowlovely"
            norm == "lovebeautyandplanet" || norm == "lovebeautyplanet" -> "lovebeautyplanet"
            else -> null
        }
        return aliasTarget?.let { exactByNormalizedName[it] }
    }

    /**
     * Resolves a bundled local logo drawable for any official HUL consumer brand or alias.
     */
    @DrawableRes
    fun resolveLocalDrawableRes(brandName: String): Int? {
        val norm = normalize(brandName)
        if (norm.isBlank()) return null
        if (norm == "hul" || norm == "hindustanunilever" || norm == "hindustanunileverlimited") {
            return corporateLogoRes
        }
        return resolveBrandInfo(brandName)?.logoRes
    }
}
