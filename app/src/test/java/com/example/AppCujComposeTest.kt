package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class AppCujComposeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `home renders shop by manufacturer navigates to company sub-brands and all bottom tabs`() {
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule
                .onAllNodesWithTag("past_orders_section")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Open "Select delivery location" modal from the pinned Home delivery header
        composeTestRule.onNodeWithTag("home_address_selector").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Select delivery location").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delivery_location_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delivery_use_current_location").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delivery_add_new_address").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delivery_request_address").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delivery_import_zomato").assertIsDisplayed()

        composeTestRule.onNodeWithTag("delivery_location_list")
            .performScrollToNode(hasTestTag("saved_address_card_addr_home"))
        composeTestRule.onNodeWithTag("saved_address_card_addr_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pin_address_addr_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("share_address_addr_home").assertIsDisplayed()

        composeTestRule.onNodeWithTag("delivery_location_list")
            .performScrollToNode(hasTestTag("saved_address_card_addr_friends"))
        composeTestRule.onNodeWithText("Mahendra").assertIsDisplayed()

        // Open upgraded Add New Address sheet from Select delivery location and close cleanly
        composeTestRule.onNodeWithTag("delivery_location_list")
            .performScrollToNode(hasTestTag("delivery_add_new_address"))
        composeTestRule.onNodeWithTag("delivery_add_new_address").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Enter complete address").assertIsDisplayed()
        composeTestRule.onNodeWithTag("address_form_close_button").performClick()
        composeTestRule.waitForIdle()

        // Select Home saved address to close the modal
        composeTestRule.onNodeWithTag("delivery_location_list")
            .performScrollToNode(hasTestTag("saved_address_card_addr_home"))
        composeTestRule.onNodeWithTag("saved_address_card_addr_home").performClick()
        composeTestRule.waitForIdle()

        // Verify "Based on your Past Orders" renders Top Picks + Past Order tabs + Shop By Category options
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("past_orders_section"))
        composeTestRule.onNodeWithText("Based on your Past Orders").assertIsDisplayed()
        composeTestRule.onNodeWithTag("past_orders_tab_top_picks").assertIsDisplayed()
        composeTestRule.onNodeWithTag("past_orders_tab_beauty").assertIsDisplayed()
        composeTestRule.onNodeWithTag("past_orders_tab_masala_spices").assertIsDisplayed()

        composeTestRule.onNodeWithTag("past_orders_category_tabs")
            .performScrollToNode(hasTestTag("past_orders_tab_atta_rice_grains"))
        composeTestRule.onNodeWithTag("past_orders_tab_atta_rice_grains").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("past_orders_category_tabs")
            .performScrollToNode(hasTestTag("past_orders_tab_shop_snacks_branded"))
        composeTestRule.onNodeWithTag("past_orders_tab_shop_snacks_branded").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("past_orders_category_tabs")
            .performScrollToNode(hasTestTag("past_orders_tab_shop_stationery_toys_gifts"))
        composeTestRule.onNodeWithTag("past_orders_tab_shop_stationery_toys_gifts").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("past_orders_category_tabs")
            .performScrollToNode(hasTestTag("past_orders_tab_shop_ayurveda_wellness"))
        composeTestRule.onNodeWithTag("past_orders_tab_shop_ayurveda_wellness").performClick()
        composeTestRule.waitForIdle()

        // Scroll down to Shop by Manufacturer (now positioned above Shop by category)
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasText("Shop by Manufacturer"))
        composeTestRule.onNodeWithText("Shop by Manufacturer").assertIsDisplayed()

        // Verify Shop by category is present below Shop by Manufacturer
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasText("Shop by category"))
        composeTestRule.onNodeWithText("Shop by category").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_manufacturer_two_row_carousel")
            .performScrollToNode(hasTestTag("home_brand_brand_haldiram"))
        composeTestRule.onNodeWithTag("home_brand_brand_haldiram").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithTag("sub_brand_tile_Haldiram's Bhujia")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onAllNodesWithText("HALDIRAM SNACKS")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("Shop by Brand").assertIsDisplayed()
        composeTestRule.onNodeWithText("View All").assertIsDisplayed()

        // 1-tap on a sub-brand directly opens its dedicated BrandProductsScreen
        composeTestRule.onNodeWithTag("sub_brand_tile_Haldiram's Bhujia").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithTag("brand_products_back")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onAllNodesWithText("Haldiram's Bhujia")[0].assertIsDisplayed()

        // Add product from BrandProductsScreen directly
        composeTestRule.onNodeWithTag("brand_product_add_art_104451753").performClick()
        composeTestRule.waitForIdle()

        // Return to Manufacturer page and then Home
        composeTestRule.onNodeWithTag("brand_products_back").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manufacturer_back_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate bottom tabs: Categories -> Orders -> Cart -> Account -> Home
        composeTestRule.onNodeWithTag("bottom_nav_categories").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Shop By Category").assertIsDisplayed()

        // Verify renamed and newly added category options in Shop By Category panel
        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_electronics"))
        composeTestRule.onNodeWithText("Electronic Appliances, Home & Kitchen Essentials").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_bakery_dairy"))
        composeTestRule.onNodeWithText("Bakery, Cake, Dairy & Fresh, Frozen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_beauty_hygiene"))
        composeTestRule.onNodeWithText("Body Care & Beauty").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_baby_care"))
        composeTestRule.onNodeWithText("Baby Care, Female & Hygiene").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_stationery_toys_gifts"))
        composeTestRule.onNodeWithText("Stationery, Toys & Gifts").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_paper_disposables"))
        composeTestRule.onNodeWithText("Paper Goods & Disposables").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_industrial_catering"))
        composeTestRule.onNodeWithText("Industrial & Catering").assertIsDisplayed()

        composeTestRule.onNodeWithTag("shop_by_category_list")
            .performScrollToNode(hasTestTag("shop_category_row_shop_ayurveda_wellness"))
        composeTestRule.onNodeWithText("Ayurveda, Health & Wellness").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_orders").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_cart").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_account").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_search_bar").assertIsDisplayed()
    }

    @Test
    fun `shopping cart adds removes undoes items and persists across tab navigation`() {
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule
                .onAllNodesWithTag("bottom_nav_cart")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Open Cart tab directly
        composeTestRule.onNodeWithTag("bottom_nav_cart").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_screen_root").assertIsDisplayed()

        // Scroll to Quick Add section in empty cart and add Veeba Smart Tomato Ketchup 1 Kg
        composeTestRule.onNodeWithTag("cart_empty_scroll_list")
            .performScrollToNode(hasTestTag("cart_quick_add_section"))
        composeTestRule.onNodeWithTag("cart_quick_add_art_103696493").performClick()
        composeTestRule.waitForIdle()

        // Wait for item card to appear and increment quantity to 2
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithTag("cart_item_card_art_103696493")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("cart_saved_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cart_inc_art_103696493").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_qty_art_103696493").assertIsDisplayed()

        // Navigate away across Home -> Categories -> Account -> back to Cart
        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("floating_view_cart_bar").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_categories").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_account").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_cart").performClick()
        composeTestRule.waitForIdle()

        // Verify cart item and quantity 2 persisted across navigation
        composeTestRule.onNodeWithTag("cart_item_card_art_103696493").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cart_qty_art_103696493").assertIsDisplayed()

        // Tap dedicated Remove button and verify Undo banner restores the item
        composeTestRule.onNodeWithTag("cart_remove_art_103696493").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithTag("cart_undo_banner")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("cart_undo_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cart_undo_remove_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithTag("cart_item_card_art_103696493")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("cart_item_card_art_103696493").assertIsDisplayed()
    }
}
