package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Product
import com.example.ui.components.HomeCategoryFilterOption
import com.example.ui.components.HomeCategorySplitBrowser
import com.example.ui.components.edgeSwipeBack
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickSlate

/**
 * Full-screen Shop by Category destination (opened when tapping "See all >" or any sub-category
 * under a department): clean green header with back & inline search above the two-pane split
 * sub-category rail + 2-column Blinkit-style product grid.
 */
@Composable
fun ShopCategorySplitScreen(
    option: HomeCategoryFilterOption,
    initialSubCategory: String?,
    categoryProducts: List<Product>,
    brands: List<Brand>,
    cartItems: List<CartItem>,
    savedProductIds: Set<String>,
    etaMinutes: Int,
    onBackClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddClick: (Product) -> Unit,
    onIncrementClick: (Product) -> Unit,
    onDecrementClick: (Product) -> Unit,
    onSaveClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
    onAddVariantClick: ((Product, String) -> Unit)? = null,
    onIncrementVariantClick: ((Product, String) -> Unit)? = null,
    onDecrementVariantClick: ((Product, String) -> Unit)? = null,
    totalCartCount: Int = 0,
    onCartClick: (() -> Unit)? = null,
    onAccountClick: (() -> Unit)? = null
) {
    var showSearchField by rememberSaveable(option.id) { mutableStateOf(false) }
    var searchQuery by rememberSaveable(option.id) { mutableStateOf("") }

    val brandById = remember(brands) { brands.associateBy { it.id } }
    val cartQtyByProductId = remember(cartItems) {
        cartItems.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.quantity } }
    }
    val cartQtyByProductVariant = remember(cartItems) {
        cartItems.associate { "${it.productId}_${it.variantId}" to it.quantity }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .edgeSwipeBack(onBack = onBackClick)
            .testTag("shop_category_split_screen")
    ) {
        Surface(
            color = QuickGreen,
            contentColor = Color.White,
            tonalElevation = 4.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("shop_category_split_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = option.sectionTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = {
                            if (showSearchField) {
                                searchQuery = ""
                                showSearchField = false
                            } else {
                                showSearchField = true
                            }
                        },
                        modifier = Modifier.testTag("shop_category_split_search_button")
                    ) {
                        Icon(
                            imageVector = if (showSearchField) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Search in ${option.sectionTitle}",
                            tint = Color.White
                        )
                    }
                    if (onCartClick != null) {
                        IconButton(
                            onClick = onCartClick,
                            modifier = Modifier.testTag("shop_category_split_cart_button")
                        ) {
                            if (totalCartCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = Color.White,
                                            contentColor = QuickGreen
                                        ) {
                                            Text(
                                                text = if (totalCartCount > 99) "99+" else "$totalCartCount",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShoppingCart,
                                        contentDescription = "Cart ($totalCartCount items)",
                                        tint = Color.White
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                    if (onAccountClick != null) {
                        IconButton(
                            onClick = onAccountClick,
                            modifier = Modifier.testTag("shop_category_split_account_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "Account",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showSearchField) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search inside ${option.sectionTitle}...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = QuickSlate,
                            unfocusedTextColor = QuickSlate
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("shop_category_split_search_input")
                    )
                }
            }
        }

        HomeCategorySplitBrowser(
            option = option,
            categoryProducts = categoryProducts,
            brandById = brandById,
            cartQtyByProductId = cartQtyByProductId,
            savedProductIds = savedProductIds,
            etaMinutes = etaMinutes,
            hasCartItems = cartItems.isNotEmpty(),
            onClearFilter = onBackClick,
            onProductClick = onProductClick,
            onAddClick = onAddClick,
            onIncrementClick = onIncrementClick,
            onDecrementClick = onDecrementClick,
            onSaveClick = onSaveClick,
            onSeeAllInCatalog = null,
            initialSubCategory = initialSubCategory,
            searchQuery = searchQuery,
            showCloseButton = false,
            showBottomActionPills = false,
            columnsPerRow = 3,
            showLeftSubCatRail = false,
            cartQtyByProductVariant = cartQtyByProductVariant,
            onAddVariantClick = onAddVariantClick,
            onIncrementVariantClick = onIncrementVariantClick,
            onDecrementVariantClick = onDecrementVariantClick,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}
