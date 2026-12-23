package com.example.ui.components

import com.example.R

/**
 * Exact SKU-level mapping for bundled local product packshots (front / back / side).
 * Each key belongs strictly to a single exact catalog SKU so sibling variants never inherit
 * another product's photograph.
 */
object LocalProductPhotoRegistry {

    private val frontDrawables: Map<String, Int> = mapOf(
        "veeba_smart_ketchup_1kg" to R.drawable.prod_veeba_smart_ketchup_1kg_front,
        "star_kashmiri_mirch_500g" to R.drawable.prod_star_kashmiri_mirch_500g_front,
        "epigamia_strawberry_milkshake_180ml" to R.drawable.prod_epigamia_strawberry_milkshake_180ml_front,
        "britannia_nutrichoice_digestive_100g" to R.drawable.prod_britannia_nutrichoice_digestive_100g_front,
        "nabati_nextar_brownies_34g" to R.drawable.prod_nabati_nextar_brownies_34g_front,
        "unibic_cashew_cookies_75g" to R.drawable.prod_unibic_cashew_cookies_75g_front,
        "unibic_fruit_nut_75g" to R.drawable.prod_unibic_fruit_nut_75g_front,
        "cadbury_bournvita_biscuit" to R.drawable.prod_cadbury_bournvita_biscuit_front,
        "nabati_richoco_wafer_30g" to R.drawable.prod_nabati_richoco_wafer_30g_front,
        "dark_fantasy_sandwich_vanilla_83g" to R.drawable.prod_dark_fantasy_sandwich_vanilla_83g_front,
        "americana_flick_vanilla_54g" to R.drawable.prod_americana_flick_vanilla_54g_front,
        "mother_dairy_buttermilk_200ml" to R.drawable.prod_mother_dairy_buttermilk_200ml_front,
        "coolberg_cranberry_330ml" to R.drawable.prod_coolberg_cranberry_330ml_front,
        "coolberg_malt_330ml" to R.drawable.prod_coolberg_malt_330ml_front,
        "mother_dairy_coffee_chillz_180ml" to R.drawable.prod_mother_dairy_coffee_chillz_180ml_front,
        "doritos_sweet_chilli_44g" to R.drawable.prod_doritos_sweet_chilli_44g_front,
        "mother_dairy_sweet_lassi_200ml" to R.drawable.prod_mother_dairy_sweet_lassi_200ml_front,
        "smoodh_lassi_180ml" to R.drawable.prod_smoodh_lassi_180ml_front,
        "haldiram_cheese_puffcorn_90g" to R.drawable.prod_haldiram_cheese_puffcorn_90g_front,
        "bingo_mad_angles_masala_60g" to R.drawable.prod_bingo_mad_angles_masala_60g_front,
        "haldiram_takatak_masala_95g" to R.drawable.prod_haldiram_takatak_masala_95g_front,
        "haldiram_snac_lite_finger_85g" to R.drawable.prod_haldiram_snac_lite_finger_85g_front,
        "bingo_mad_angles_tomato_66g" to R.drawable.prod_bingo_mad_angles_tomato_66g_front,
        "yakult_light_325ml" to R.drawable.prod_yakult_light_325ml_front,
        "yakult_light_mango_325ml" to R.drawable.prod_yakult_light_mango_325ml_front,
        "smoodh_chocolate_150ml" to R.drawable.prod_smoodh_chocolate_150ml_front,
        "smoodh_hazelnut_150ml" to R.drawable.prod_smoodh_hazelnut_150ml_front
    )

    private val backDrawables: Map<String, Int> = mapOf(
        "veeba_smart_ketchup_1kg" to R.drawable.prod_veeba_smart_ketchup_1kg_back,
        "epigamia_strawberry_milkshake_180ml" to R.drawable.prod_epigamia_strawberry_milkshake_180ml_back,
        "nabati_nextar_brownies_34g" to R.drawable.prod_nabati_nextar_brownies_34g_back,
        "mother_dairy_buttermilk_200ml" to R.drawable.prod_mother_dairy_buttermilk_200ml_back,
        "mother_dairy_coffee_chillz_180ml" to R.drawable.prod_mother_dairy_coffee_chillz_180ml_back,
        "mother_dairy_sweet_lassi_200ml" to R.drawable.prod_mother_dairy_sweet_lassi_200ml_back,
        "haldiram_cheese_puffcorn_90g" to R.drawable.prod_haldiram_cheese_puffcorn_90g_back,
        "smoodh_chocolate_150ml" to R.drawable.prod_smoodh_chocolate_150ml_back
    )

    private val sideDrawables: Map<String, Int> = mapOf(
        "mother_dairy_buttermilk_200ml" to R.drawable.prod_mother_dairy_buttermilk_200ml_side
    )

    /**
     * Authoritative SKU ID (`art_<articleNo>`) -> `imageKey` mapping for all bundled real
     * product photos so they render immediately even before background Room metadata sync completes.
     */
    private val productIdToImageKey: Map<String, String> = mapOf(
        "art_103696493" to "veeba_smart_ketchup_1kg",
        "art_104581448" to "star_kashmiri_mirch_500g",
        "art_104493227" to "epigamia_strawberry_milkshake_180ml",
        "art_103669905" to "britannia_nutrichoice_digestive_100g",
        "art_104525951" to "nabati_nextar_brownies_34g",
        "art_103667930" to "unibic_cashew_cookies_75g",
        "art_103668954" to "unibic_fruit_nut_75g",
        "art_103716097" to "cadbury_bournvita_biscuit",
        "art_104525963" to "nabati_richoco_wafer_30g",
        "art_104529706" to "dark_fantasy_sandwich_vanilla_83g",
        "art_104566648" to "americana_flick_vanilla_54g",
        "art_103692071" to "mother_dairy_buttermilk_200ml",
        "art_104494727" to "coolberg_cranberry_330ml",
        "art_104494724" to "coolberg_malt_330ml",
        "art_103692241" to "mother_dairy_coffee_chillz_180ml",
        "art_104453170" to "doritos_sweet_chilli_44g",
        "art_103692407" to "mother_dairy_sweet_lassi_200ml",
        "art_104550345" to "smoodh_lassi_180ml",
        "art_104532012" to "haldiram_cheese_puffcorn_90g",
        "art_103692465" to "bingo_mad_angles_masala_60g",
        "art_104453071" to "haldiram_takatak_masala_95g",
        "art_104453215" to "haldiram_snac_lite_finger_85g",
        "art_103692650" to "bingo_mad_angles_tomato_66g",
        "art_103692153" to "yakult_light_325ml",
        "art_104541366" to "yakult_light_mango_325ml",
        "art_104560648" to "smoodh_chocolate_150ml",
        "art_104560645" to "smoodh_hazelnut_150ml"
    )

    fun resolveImageKey(productId: String, currentImageKey: String): String =
        productIdToImageKey[productId] ?: currentImageKey

    fun frontRes(imageKey: String): Int? = frontDrawables[imageKey.lowercase()]

    fun backRes(imageKey: String): Int? = backDrawables[imageKey.lowercase()]

    fun sideRes(imageKey: String): Int? = sideDrawables[imageKey.lowercase()]
}
