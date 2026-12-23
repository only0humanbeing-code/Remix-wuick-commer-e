package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiMatchedIngredient
import com.example.data.ai.AiMealKit
import com.example.model.Product
import com.example.ui.components.ProductVisual
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickAmberContainer
import com.example.ui.theme.QuickGold
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.util.FormatUtils
import com.example.viewmodel.AiChefUiState

private val chefCravingPresets = listOf(
    "High-protein paneer dinner",
    "Sunday chole & puri brunch",
    "Evening chai & crispy snacks",
    "Kids tiffin under ₹200",
    "15-min masala pasta",
    "Late-night Maggi upgrade"
)

private val dietModes = listOf("Veg", "High Protein", "Jain", "Low Carb", "Quick 15m", "Non-Veg")
private val budgetOptions = listOf(200, 350, 500, 800)

@Composable
fun AiChefTab(
    state: AiChefUiState,
    initialPresetPrompt: String?,
    onGenerateKit: (craving: String, servings: Int, diet: String, budgetInr: Int) -> Unit,
    onAddProduct: (Product) -> Unit,
    onAddAllKitProducts: (List<Product>) -> Unit,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var craving by rememberSaveable { mutableStateOf(initialPresetPrompt.orEmpty()) }
    var servings by rememberSaveable { mutableIntStateOf(2) }
    var selectedDiet by rememberSaveable { mutableStateOf("Veg") }
    var budgetInr by rememberSaveable { mutableIntStateOf(350) }

    LaunchedEffect(initialPresetPrompt) {
        if (!initialPresetPrompt.isNullOrBlank()) {
            craving = initialPresetPrompt
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "chef_controls") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "What are you craving?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )

                    OutlinedTextField(
                        value = craving,
                        onValueChange = { craving = it },
                        placeholder = { Text("e.g., Spicy paneer roll for 4 or Sunday brunch") },
                        singleLine = false,
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chef_prompt_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(chefCravingPresets) { preset ->
                            FilterChip(
                                selected = craving == preset,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    craving = preset
                                },
                                label = { Text(preset, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuickGreenContainer,
                                    selectedLabelColor = QuickGreenDark
                                )
                            )
                        }
                    }

                    Text(
                        text = "Diet & Style",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dietModes) { diet ->
                            FilterChip(
                                selected = selectedDiet == diet,
                                onClick = { selectedDiet = diet },
                                label = { Text(diet, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuickGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Servings",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { if (servings > 1) servings-- },
                                    modifier = Modifier.testTag("ai_chef_servings_minus")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease servings")
                                }
                                Text(
                                    text = "$servings",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                IconButton(
                                    onClick = { if (servings < 12) servings++ },
                                    modifier = Modifier.testTag("ai_chef_servings_plus")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase servings")
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Budget Target",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                budgetOptions.forEach { amount ->
                                    val active = budgetInr == amount
                                    Surface(
                                        color = if (active) QuickGreen else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        onClick = { budgetInr = amount },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .widthIn(min = 48.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        ) {
                                            Text(
                                                text = "₹$amount",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val finalPrompt = craving.ifBlank { chefCravingPresets.first() }
                            if (craving.isBlank()) craving = finalPrompt
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onGenerateKit(finalPrompt, servings, selectedDiet, budgetInr)
                        },
                        enabled = state !is AiChefUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_chef_generate_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = QuickAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state is AiChefUiState.Loading) "Crafting Meal Kit..." else "Generate One-Tap Meal Kit",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        item(key = "chef_result") {
            AnimatedContent(targetState = state, label = "chef_state_anim") { current ->
                when (current) {
                    AiChefUiState.Idle -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = QuickGreenContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = QuickGreenDark,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Recipe → Live Store Cart in 1 Tap",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuickGreenDark
                                )
                                Text(
                                    text = "Pick any mood or type in Hindi/English. Metl AI writes the recipe, computes macros, and matches real in-stock products.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    AiChefUiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = QuickGreen, strokeWidth = 3.dp)
                                Text(
                                    text = "Metl Chef is crafting your recipe & matching live SKUs...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    is AiChefUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = QuickRedContainer,
                            border = BorderStroke(1.dp, QuickRed.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = current.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = QuickRed
                                )
                                OutlinedButton(
                                    onClick = {
                                        onGenerateKit(
                                            craving.ifBlank { chefCravingPresets.first() },
                                            servings,
                                            selectedDiet,
                                            budgetInr
                                        )
                                    }
                                ) {
                                    Text("Retry Chef", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    is AiChefUiState.Success -> {
                        MealKitResultCard(
                            kit = current.kit,
                            onAddProduct = onAddProduct,
                            onAddAll = onAddAllKitProducts,
                            onProductClick = onProductClick
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun MealKitResultCard(
    kit: AiMealKit,
    onAddProduct: (Product) -> Unit,
    onAddAll: (List<Product>) -> Unit,
    onProductClick: (Product) -> Unit
) {
    val matchedProducts = kit.ingredients.mapNotNull { it.matchedProduct }.distinctBy { it.id }
    val kitTotalPrice = matchedProducts.sumOf { it.defaultVariant.sellingPrice }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, QuickGreen.copy(alpha = 0.4f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_chef_result_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF143612), Color(0xFF437416))))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${kit.cuisine} • ${kit.difficulty} • ${kit.servings} servings",
                        style = MaterialTheme.typography.labelMedium,
                        color = QuickAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = kit.recipeName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = kit.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MacroBadge(Icons.Rounded.Schedule, "${kit.prepTimeMinutes + kit.cookTimeMinutes} min")
                        MacroBadge(Icons.Rounded.LocalFireDepartment, "${kit.caloriesPerServing} kcal")
                        MacroBadge(Icons.Rounded.AutoAwesome, "${kit.proteinGrams}g protein")
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = QuickAmberContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TipsAndUpdates,
                            contentDescription = null,
                            tint = QuickGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Chef Tip: ${kit.chefTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF451A03),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Matched Ingredients (${matchedProducts.size}/${kit.ingredients.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (matchedProducts.isNotEmpty()) {
                        Text(
                            text = FormatUtils.inr(kitTotalPrice),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuickGreenDark
                        )
                    }
                }

                kit.ingredients.forEach { ing ->
                    AiMatchedIngredientRow(
                        ingredient = ing,
                        onAddProduct = onAddProduct,
                        onProductClick = onProductClick
                    )
                }

                if (matchedProducts.isNotEmpty()) {
                    Button(
                        onClick = { onAddAll(matchedProducts) },
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_chef_add_all_btn")
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Add Entire Kit (${matchedProducts.size} items • ${FormatUtils.inr(kitTotalPrice)})",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (kit.steps.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = "Step-by-Step Cooking",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    kit.steps.forEachIndexed { idx, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(QuickGreenContainer, CircleShape)
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuickGreenDark
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiMatchedIngredientRow(
    ingredient: AiMatchedIngredient,
    onAddProduct: (Product) -> Unit,
    onProductClick: (Product) -> Unit
) {
    val prod = ingredient.matchedProduct
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = prod != null) { if (prod != null) onProductClick(prod) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (prod != null) {
                ProductVisual(
                    imageKey = prod.imageKey,
                    colorHex = prod.colorHex,
                    iconSize = 26.dp,
                    imageUrl = prod.imageUrl,
                    modifier = Modifier.size(44.dp)
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(QuickGreenContainer, RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = QuickGreenDark, modifier = Modifier.size(18.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prod?.name ?: ingredient.ingredientName,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${ingredient.neededQuantity}${if (ingredient.reason.isNotBlank()) " • ${ingredient.reason}" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = QuickMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (prod != null) {
                    Text(
                        text = "${prod.defaultVariant.label} • ${FormatUtils.inr(prod.defaultVariant.sellingPrice)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = QuickGreenDark,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Not found in stock — add from search",
                        style = MaterialTheme.typography.labelSmall,
                        color = QuickMuted
                    )
                }
            }

            if (prod != null) {
                IconButton(
                    onClick = { onAddProduct(prod) },
                    modifier = Modifier.testTag("ai_ing_add_${prod.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .background(QuickGreen, RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${prod.name}",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Surface(
        color = Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = QuickAmber, modifier = Modifier.size(13.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
