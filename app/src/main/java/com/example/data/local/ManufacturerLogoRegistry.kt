package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.Brand
import java.text.Normalizer

/**
 * Strict 1-to-1 registry mapping verified parent manufacturer IDs (from [SeedManufacturerData])
 * to their exact bundled official corporate logo drawables.
 *
 * Matching is intentionally strict by exact parent `brand.id` (with an exact normalized
 * full parent company name fallback) so a company's logo is never fuzzy-matched or applied
 * to any unrelated company or consumer sub-brand.
 */
object ManufacturerLogoRegistry {

    private val logoResByBrandId: Map<String, Int> = mapOf(
        // Original 14 verified manufacturer logos
        "brand_tata" to R.drawable.ic_mfg_tata,
        "brand_itc" to R.drawable.ic_mfg_itc,
        "brand_dabur" to R.drawable.ic_mfg_dabur,
        "brand_haldiram" to R.drawable.ic_mfg_haldiram,
        "brand_loreal" to R.drawable.ic_mfg_loreal,
        "brand_colgate" to R.drawable.ic_mfg_colgate,
        "brand_mondelez" to R.drawable.ic_mfg_mondelez,
        "brand_cocacola" to R.drawable.ic_mfg_cocacola,
        "brand_patanjali" to R.drawable.ic_mfg_patanjali,
        "brand_hul" to R.drawable.ic_mfg_hul,
        "brand_pepsico" to R.drawable.ic_mfg_pepsico,
        "brand_zydus" to R.drawable.ic_mfg_zydus,
        "brand_britannia" to R.drawable.ic_mfg_britannia,
        "brand_veeba" to R.drawable.ic_mfg_veeba,

        // Expanded 36 official corporate manufacturer logos (50 total)
        "brand_pg" to R.drawable.ic_mfg_pg,
        "brand_reckitt" to R.drawable.ic_mfg_reckitt,
        "brand_nestle" to R.drawable.ic_mfg_nestle,
        "brand_godrej" to R.drawable.ic_mfg_godrej,
        "brand_marico" to R.drawable.ic_mfg_marico,
        "brand_parle" to R.drawable.ic_mfg_parle,
        "brand_emami" to R.drawable.ic_mfg_emami,
        "brand_ds_group" to R.drawable.ic_mfg_ds_group,
        "brand_adani" to R.drawable.ic_mfg_adani,
        "brand_amul" to R.drawable.ic_mfg_amul,
        "brand_mother_dairy" to R.drawable.ic_mfg_mother_dairy,
        "brand_mdh" to R.drawable.ic_mfg_mdh,
        "brand_bisleri" to R.drawable.ic_mfg_bisleri,
        "brand_bikano" to R.drawable.ic_mfg_bikano,
        "brand_goldiee" to R.drawable.ic_mfg_goldiee,
        "brand_rajdhani" to R.drawable.ic_mfg_rajdhani,
        "brand_unibic" to R.drawable.ic_mfg_unibic,
        "brand_desai_brothers" to R.drawable.ic_mfg_mothers_recipe,
        "brand_kenvue" to R.drawable.ic_mfg_kenvue,
        "brand_kellogg" to R.drawable.ic_mfg_kellogg,
        "brand_ferrero" to R.drawable.ic_mfg_ferrero,
        "brand_droetker" to R.drawable.ic_mfg_droetker,
        "brand_orkla" to R.drawable.ic_mfg_mtr,
        "brand_cargill" to R.drawable.ic_mfg_cargill,
        "brand_mars" to R.drawable.ic_mfg_mars,
        "brand_sc_johnson" to R.drawable.ic_mfg_sc_johnson,
        "brand_haleon" to R.drawable.ic_mfg_haleon,
        "brand_himalaya" to R.drawable.ic_mfg_himalaya,
        "brand_pidilite" to R.drawable.ic_mfg_pidilite,
        "brand_parle_agro" to R.drawable.ic_mfg_parle_agro,
        "brand_perfetti" to R.drawable.ic_mfg_perfetti,
        "brand_jyothy_labs" to R.drawable.ic_mfg_jyothy_labs,
        "brand_cavinkare" to R.drawable.ic_mfg_cavinkare,
        "brand_doms" to R.drawable.ic_mfg_doms,
        "brand_duracell" to R.drawable.ic_mfg_duracell,
        "brand_redbull" to R.drawable.ic_mfg_redbull
    )

    private val logoResByExactCompanyName: Map<String, Int> = mapOf(
        // Original 14 verified manufacturer logos
        "tataconsumerproducts" to R.drawable.ic_mfg_tata,
        "itclimited" to R.drawable.ic_mfg_itc,
        "daburindia" to R.drawable.ic_mfg_dabur,
        "haldiramsnacks" to R.drawable.ic_mfg_haldiram,
        "lorealindia" to R.drawable.ic_mfg_loreal,
        "colgatepalmolive" to R.drawable.ic_mfg_colgate,
        "mondelezinternational" to R.drawable.ic_mfg_mondelez,
        "thecocacolacompany" to R.drawable.ic_mfg_cocacola,
        "patanjalifoodsayurved" to R.drawable.ic_mfg_patanjali,
        "hindustanunilever" to R.drawable.ic_mfg_hul,
        "pepsicoindia" to R.drawable.ic_mfg_pepsico,
        "zyduswellness" to R.drawable.ic_mfg_zydus,
        "britanniaindustries" to R.drawable.ic_mfg_britannia,
        "vrbconsumerproductsveeba" to R.drawable.ic_mfg_veeba,

        // Expanded 36 official corporate manufacturer logos (50 total)
        "proctergamble" to R.drawable.ic_mfg_pg,
        "reckitt" to R.drawable.ic_mfg_reckitt,
        "nestleindia" to R.drawable.ic_mfg_nestle,
        "godrejconsumerproducts" to R.drawable.ic_mfg_godrej,
        "maricolimited" to R.drawable.ic_mfg_marico,
        "parleproducts" to R.drawable.ic_mfg_parle,
        "emamilimited" to R.drawable.ic_mfg_emami,
        "dsgroup" to R.drawable.ic_mfg_ds_group,
        "awlagribusinessadaniwilmar" to R.drawable.ic_mfg_adani,
        "gcmmfamul" to R.drawable.ic_mfg_amul,
        "motherdairynddb" to R.drawable.ic_mfg_mother_dairy,
        "mahashiandihattimdh" to R.drawable.ic_mfg_mdh,
        "bisleriinternational" to R.drawable.ic_mfg_bisleri,
        "bikanervalafoodsbikano" to R.drawable.ic_mfg_bikano,
        "shubhamgoldieegroup" to R.drawable.ic_mfg_goldiee,
        "victoriafoodsrajdhani" to R.drawable.ic_mfg_rajdhani,
        "unibicfoods" to R.drawable.ic_mfg_unibic,
        "desaibrothersltd" to R.drawable.ic_mfg_mothers_recipe,
        "kenvuejohnsonjohnson" to R.drawable.ic_mfg_kenvue,
        "kellanovakelloggindia" to R.drawable.ic_mfg_kellogg,
        "ferreroindia" to R.drawable.ic_mfg_ferrero,
        "droetkerindia" to R.drawable.ic_mfg_droetker,
        "orklaindiamtr" to R.drawable.ic_mfg_mtr,
        "cargillindia" to R.drawable.ic_mfg_cargill,
        "marswrigley" to R.drawable.ic_mfg_mars,
        "scjohnson" to R.drawable.ic_mfg_sc_johnson,
        "haleon" to R.drawable.ic_mfg_haleon,
        "himalayawellness" to R.drawable.ic_mfg_himalaya,
        "pidiliteindustries" to R.drawable.ic_mfg_pidilite,
        "parleagro" to R.drawable.ic_mfg_parle_agro,
        "perfettivanmelle" to R.drawable.ic_mfg_perfetti,
        "jyothylabs" to R.drawable.ic_mfg_jyothy_labs,
        "cavinkare" to R.drawable.ic_mfg_cavinkare,
        "domsindustries" to R.drawable.ic_mfg_doms,
        "duracell" to R.drawable.ic_mfg_duracell,
        "redbull" to R.drawable.ic_mfg_redbull
    )

    private fun normalizeExactName(raw: String): String {
        if (raw.isBlank()) return ""
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        val sb = StringBuilder(decomposed.length)
        for (ch in decomposed) {
            if (ch in 'a'..'z' || ch in '0'..'9') {
                sb.append(ch)
            } else if (ch in 'A'..'Z') {
                sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString()
    }

    @DrawableRes
    fun resolveLogoRes(brandId: String, brandName: String = ""): Int? {
        logoResByBrandId[brandId]?.let { return it }
        if (brandName.isBlank()) return null
        return logoResByExactCompanyName[normalizeExactName(brandName)]
    }

    fun hasLogo(brand: Brand): Boolean = resolveLogoRes(brand.id, brand.name) != null

    fun registeredBrandIds(): Set<String> = logoResByBrandId.keys
}
