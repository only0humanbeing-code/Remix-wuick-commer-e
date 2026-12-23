package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import kotlin.math.roundToInt

private val quickStapleSuggestions = listOf(
    "Milk", "Paneer", "Atta", "Rice", "Oil", "Dal", "Tea", "Biscuits", "Chips", "Soap"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ShoppingListWriteStep(
    draftText: String,
    onDraftChange: (String) -> Unit,
    isVoiceListening: Boolean,
    onVoiceDictateClick: () -> Unit,
    onBack: () -> Unit,
    onMatchList: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("shopping_list_write_view")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Shopping List options",
                    tint = QuickSlate
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Write or Paste Your List",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuickSlate
                )
                Text(
                    text = "One item per line or comma-separated (e.g. \"2x Milk, Atta\")",
                    fontSize = 12.sp,
                    color = QuickSlateSecondary
                )
            }
            Surface(
                shape = CircleShape,
                color = if (isVoiceListening) QuickGreen else QuickGreenContainer,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onVoiceDictateClick)
                    .testTag("shopping_list_write_voice_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isVoiceListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                        contentDescription = if (isVoiceListening) "Stop dictating list" else "Dictate list items by voice",
                        tint = if (isVoiceListening) Color.White else QuickGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = draftText,
            onValueChange = onDraftChange,
            placeholder = {
                Text(
                    text = "2 Amul Milk\nPaneer\nAashirvaad Atta\nLays Chips\nTata Tea",
                    fontSize = 13.5.sp,
                    color = QuickMuted
                )
            },
            minLines = 4,
            maxLines = 7,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = QuickGreen,
                unfocusedBorderColor = QuickOutline,
                cursorColor = QuickGreen,
                focusedContainerColor = Color(0xFFFAFCF8),
                unfocusedContainerColor = Color(0xFFFAFCF8)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shopping_list_write_input")
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Quick tap to add everyday staples:",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = QuickSlateSecondary
        )
        Spacer(Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickStapleSuggestions.forEach { staple ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    border = BorderStroke(1.dp, QuickOutline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            val next = if (draftText.isBlank()) staple else "${draftText.trimEnd()}\n$staple"
                            onDraftChange(next)
                        }
                        .testTag("shopping_list_quick_staple_${staple.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = staple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = QuickSlate
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onMatchList,
            enabled = draftText.isNotBlank(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("shopping_list_match_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Find Matching Products",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun ShoppingListReviewStep(
    items: List<MatchedListItem>,
    onToggleSelect: (String) -> Unit,
    onQuantityChange: (String, Int) -> Unit,
    onSwapProduct: (String, Product) -> Unit,
    onEditListClick: () -> Unit,
    onSaveList: (String) -> Unit,
    onSearchUnmatched: (String) -> Unit,
    onAddSelectedToCart: () -> Unit
) {
    var showSaveNameRow by remember { mutableStateOf(false) }
    var saveListName by remember { mutableStateOf("") }
    var savedConfirmation by remember { mutableStateOf(false) }

    val selectedMatched = remember(items) {
        items.filter { it.isSelected && it.matchedProduct != null }
    }
    val totalUnits = remember(selectedMatched) { selectedMatched.sumOf { it.quantity } }
    val estimatedTotal = remember(selectedMatched) {
        selectedMatched.sumOf { (it.matchedProduct?.defaultVariant?.sellingPrice ?: 0.0) * it.quantity }
    }
    val estimatedSavings = remember(selectedMatched) {
        selectedMatched.sumOf { (it.matchedProduct?.defaultVariant?.savingsAmount ?: 0.0) * it.quantity }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 14.dp)
            .testTag("shopping_list_review_view")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onEditListClick,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Edit list text",
                    tint = QuickSlate
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Smart Cart Matches",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuickSlate
                )
                Text(
                    text = "Matched ${items.count { it.matchedProduct != null }} of ${items.size} items • Tap to adjust or swap",
                    fontSize = 12.sp,
                    color = QuickSlateSecondary
                )
            }
            TextButton(
                onClick = { showSaveNameRow = !showSaveNameRow },
                modifier = Modifier.testTag("shopping_list_save_toggle")
            ) {
                Icon(
                    imageVector = if (savedConfirmation) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                    contentDescription = null,
                    tint = QuickGreenDark,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (savedConfirmation) "Saved" else "Save",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuickGreenDark
                )
            }
        }

        if (showSaveNameRow) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = saveListName,
                    onValueChange = { saveListName = it },
                    singleLine = true,
                    placeholder = { Text("List name (e.g. Weekly Pantry)", fontSize = 13.sp) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shopping_list_save_name_input")
                )
                Button(
                    onClick = {
                        onSaveList(saveListName.ifBlank { "My Pantry List" })
                        savedConfirmation = true
                        showSaveNameRow = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("shopping_list_save_confirm")
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
        }

        HorizontalDivider(color = QuickOutline.copy(alpha = 0.65f))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { item ->
                MatchedListItemCard(
                    item = item,
                    onToggleSelect = { onToggleSelect(item.id) },
                    onQuantityChange = { nextQty -> onQuantityChange(item.id, nextQty) },
                    onSwapProduct = { alt -> onSwapProduct(item.id, alt) },
                    onSearchUnmatched = { onSearchUnmatched(item.query) }
                )
            }
        }

        HorizontalDivider(color = QuickOutline.copy(alpha = 0.65f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            if (estimatedSavings > 0.0) {
                Text(
                    text = "You save ₹${estimatedSavings.roundToInt()} on MRP • Delivered in 10 mins",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = QuickGreenDark,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Button(
                onClick = onAddSelectedToCart,
                enabled = selectedMatched.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("shopping_list_add_all_to_cart")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingCartCheckout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (totalUnits > 0) {
                        "Add $totalUnits Item${if (totalUnits == 1) "" else "s"} to Cart • ₹${estimatedTotal.roundToInt()}"
                    } else {
                        "Select Items to Add"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MatchedListItemCard(
    item: MatchedListItem,
    onToggleSelect: () -> Unit,
    onQuantityChange: (Int) -> Unit,
    onSwapProduct: (Product) -> Unit,
    onSearchUnmatched: () -> Unit
) {
    var showSwapRow by remember { mutableStateOf(false) }
    val product = item.matchedProduct

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (item.isSelected && product != null) Color.White else Color(0xFFF8FAFC),
        border = BorderStroke(
            1.dp,
            if (item.isSelected && product != null) QuickGreen.copy(alpha = 0.4f) else QuickOutline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (product != null) {
                    Checkbox(
                        checked = item.isSelected,
                        onCheckedChange = { onToggleSelect() },
                        colors = CheckboxDefaults.colors(checkedColor = QuickGreen),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "From list: \"${item.originalLine}\"",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = QuickGreenDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (product != null) {
                        val variant = product.defaultVariant
                        Text(
                            text = product.name,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuickSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = variant.label,
                                fontSize = 11.5.sp,
                                color = QuickSlateSecondary
                            )
                            Text(
                                text = "₹${variant.sellingPrice.roundToInt()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuickSlate
                            )
                            if (variant.mrp > variant.sellingPrice) {
                                Text(
                                    text = "₹${variant.mrp.roundToInt()}",
                                    fontSize = 11.sp,
                                    color = QuickMuted,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No exact product match found",
                            fontSize = 12.5.sp,
                            color = QuickSlateSecondary
                        )
                    }
                }

                if (product != null) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = QuickGreenContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onQuantityChange((item.quantity - 1).coerceAtLeast(1)) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = QuickGreenDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${item.quantity}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuickGreenDark,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                            IconButton(
                                onClick = { onQuantityChange((item.quantity + 1).coerceAtMost(20)) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase quantity",
                                    tint = QuickGreenDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    TextButton(onClick = onSearchUnmatched) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text("Search", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = QuickGreen)
                    }
                }
            }

            if (product != null && item.alternatives.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showSwapRow = !showSwapRow },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = QuickGreenDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (showSwapRow) "Hide alternatives" else "Swap (${item.alternatives.size - 1} more)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuickGreenDark
                        )
                    }
                }

                if (showSwapRow) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 4.dp)
                    ) {
                        items(item.alternatives, key = { it.id }) { alt ->
                            val isChosen = alt.id == product.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isChosen) QuickGreen else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onSwapProduct(alt)
                                        showSwapRow = false
                                    }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(
                                        text = alt.name,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isChosen) Color.White else QuickSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${alt.defaultVariant.label} • ₹${alt.defaultVariant.sellingPrice.roundToInt()}",
                                        fontSize = 10.5.sp,
                                        color = if (isChosen) Color.White.copy(alpha = 0.9f) else QuickSlateSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ShoppingListSavedView(
    savedLists: List<SavedPantryList>,
    onBack: () -> Unit,
    onCreateNewList: () -> Unit,
    onOpenSavedList: (SavedPantryList) -> Unit,
    onDeleteSavedList: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("shopping_list_saved_view")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = QuickSlate
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saved Pantry Lists",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuickSlate
                )
                Text(
                    text = "Reorder your favorite grocery lists in 1 tap",
                    fontSize = 12.sp,
                    color = QuickSlateSecondary
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (savedLists.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, QuickOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "No saved pantry lists yet",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickSlate
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Scan, upload, or write a list and tap Save to reuse it anytime.",
                        fontSize = 12.5.sp,
                        color = QuickSlateSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onCreateNewList,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen)
                    ) {
                        Text("Create Your First List", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedLists, key = { it.id }) { saved ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, QuickOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = saved.name,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickSlate
                                )
                                Text(
                                    text = "${saved.itemCount} items • ${saved.createdAtLabel}",
                                    fontSize = 11.5.sp,
                                    color = QuickSlateSecondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = saved.rawText.replace('\n', ','),
                                    fontSize = 12.sp,
                                    color = QuickMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { onOpenSavedList(saved) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, QuickGreen),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Load",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickGreen
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSavedList(saved.id) },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete saved list",
                                    tint = QuickMuted,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
