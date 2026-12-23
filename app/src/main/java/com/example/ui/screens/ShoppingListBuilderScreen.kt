package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.SavedPantryListStore
import com.example.ui.components.rememberGroceryVoiceSearchController
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.viewmodel.ShoppingListDraftItem

private val quickSuggestionStaples = listOf(
    "atta", "maida", "sooji", "milk", "paneer", "rice", "besan", "oil", "tea", "biscuits"
)

private data class MonthlyListTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val rawText: String
)

private val monthlyListTemplates = listOf(
    MonthlyListTemplate(
        id = "monthly_ration",
        title = "Monthly Kitchen Ration",
        subtitle = "Atta, Rice, Oil, Sugar, Salt, Tea, Haldi",
        rawText = "atta\nrice\ndal\ncooking oil\nsugar\nsalt\ntea\nhaldi"
    ),
    MonthlyListTemplate(
        id = "chai_snacks",
        title = "Chai & Snacks Restock",
        subtitle = "Tea, Coffee, Biscuits, Namkeen, Noodles",
        rawText = "tea\ncoffee\nbiscuits\nnamkeen\nchips\nnoodles"
    ),
    MonthlyListTemplate(
        id = "bath_cleaning",
        title = "Bath & Cleaning Pack",
        subtitle = "Soap, Shampoo, Toothpaste, Detergent",
        rawText = "soap\nshampoo\ntoothpaste\ndetergent\ndishwash\nhandwash"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShoppingListBuilderScreen(
    items: List<ShoppingListDraftItem>,
    onAddItems: (String) -> Int,
    onToggleItem: (String) -> Unit,
    onRemoveItem: (String) -> Unit,
    onListSavedFeedback: (String) -> Unit,
    onProceed: () -> Unit,
    onBack: () -> Unit,
    onReplaceItems: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputFocusRequester = remember { FocusRequester() }
    val inputInteractionSource = remember { MutableInteractionSource() }
    val isInputFocused by inputInteractionSource.collectIsFocusedAsState()

    var itemInput by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveListTitle by remember { mutableStateOf("") }
    var savedLists by remember { mutableStateOf(SavedPantryListStore.loadAll(context)) }

    val voiceController = rememberGroceryVoiceSearchController(
        onPartialQuery = { partial ->
            if (partial.isNotBlank()) {
                itemInput = partial
            }
        },
        onFinalQuery = { spoken ->
            if (spoken.isNotBlank()) {
                onAddItems(spoken)
                itemInput = ""
            }
        }
    )

    val commitCurrentInput: () -> Unit = {
        val raw = itemInput.trim()
        if (raw.isNotEmpty()) {
            onAddItems(raw)
            itemInput = ""
        }
    }

    val checkedCount = remember(items) { items.count { it.isChecked } }
    val canProceed = checkedCount > 0 || itemInput.isNotBlank()
    val canSave = items.isNotEmpty() || itemInput.isNotBlank()

    val borderColor by animateColorAsState(
        targetValue = if (isInputFocused) QuickGreen else MaterialTheme.colorScheme.outline,
        label = "add_item_input_border"
    )
    val inputContainerColor by animateColorAsState(
        targetValue = if (isInputFocused) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        label = "add_item_input_bg"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding()
            .testTag("shopping_list_builder_screen")
    ) {
        // Top Header Bar: Circular Back + "Shopping List" + Circular Share
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("shopping_list_builder_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = stringResource(R.string.shopping_list_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = {
                        val allLines = buildList {
                            if (itemInput.isNotBlank()) add(itemInput.trim())
                            items.forEach { add(it.text) }
                        }
                        if (allLines.isEmpty()) {
                            onListSavedFeedback("Add at least one item before sharing your list")
                        } else {
                            val body = buildString {
                                append("My Metl quick Shopping List:\n")
                                allLines.forEachIndexed { idx, term ->
                                    append("${idx + 1}. $term\n")
                                }
                            }.trim()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Metl quick Shopping List")
                                putExtra(Intent.EXTRA_TEXT, body)
                            }
                            runCatching {
                                val chooser = Intent.createChooser(sendIntent, "Share shopping list")
                                if (context !is android.app.Activity) {
                                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(chooser)
                            }.onFailure {
                                onListSavedFeedback("No compatible app found to share your shopping list")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("shopping_list_builder_share")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.shopping_list_share_content_desc),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // "Add items" Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(R.string.shopping_list_add_items_label),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Input Box with green focus ring + optional voice dictation icon
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = inputContainerColor,
                    border = BorderStroke(if (isInputFocused) 1.6.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clickable { inputFocusRequester.requestFocus() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (itemInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.shopping_list_add_items_placeholder),
                                    fontSize = 15.sp,
                                    color = QuickMuted
                                )
                            }
                            BasicTextField(
                                value = itemInput,
                                onValueChange = { updated ->
                                    if (updated.contains('\n')) {
                                        onAddItems(updated)
                                        itemInput = ""
                                    } else {
                                        itemInput = updated
                                    }
                                },
                                singleLine = true,
                                interactionSource = inputInteractionSource,
                                textStyle = TextStyle(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(QuickGreen),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = { commitCurrentInput() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(inputFocusRequester)
                                    .testTag("shopping_list_add_item_input")
                            )
                        }

                        IconButton(
                            onClick = voiceController.onToggleMic,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("shopping_list_builder_voice_btn")
                        ) {
                            Icon(
                                imageVector = if (voiceController.isListening) {
                                    Icons.Rounded.GraphicEq
                                } else {
                                    Icons.Rounded.Mic
                                },
                                contentDescription = if (voiceController.isListening) {
                                    "Stop voice dictation"
                                } else {
                                    "Dictate item by voice"
                                },
                                tint = if (voiceController.isListening) QuickGreen else QuickMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // Circular soft-mint "+" button matching screenshots
                Surface(
                    shape = CircleShape,
                    color = if (itemInput.isNotBlank()) QuickGreenContainer else Color(0xFFE6F4EA),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { commitCurrentInput() },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("shopping_list_add_item_plus_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.shopping_list_add_plus_desc),
                            tint = QuickGreenDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.shopping_list_add_items_helper),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = QuickSlateSecondary
            )
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)

        // "List" Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.shopping_list_section_label),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${items.size} ${if (items.size == 1) "item" else "items"}",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("shopping_list_item_count")
            )
        }

        // Scrollable List Items + Saved Monthly Lists & Quick Starter Templates
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (items.isEmpty()) {
                item(key = "empty_staples_prompt") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Text(
                            text = "Type an item above and tap +, or quick-add popular essentials:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickSuggestionStaples.forEach { staple ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAddItems(staple)
                                        }
                                        .testTag("shopping_list_quick_chip_$staple")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = QuickGreen,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = staple,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(items, key = { it.id }) { item ->
                    ShoppingListDraftRow(
                        item = item,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleItem(item.id)
                        },
                        onRemove = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRemoveItem(item.id)
                        }
                    )
                }
            }

            // Saved Monthly Lists Section
            if (savedLists.isNotEmpty()) {
                item(key = "saved_monthly_lists_header") {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Saved Monthly Lists (${savedLists.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                items(savedLists, key = { "saved_${it.id}" }) { saved ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("saved_monthly_list_${saved.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onReplaceItems(saved.rawText)
                                    onListSavedFeedback("Loaded \"${saved.name}\"")
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = saved.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${saved.itemCount} items • Saved ${saved.createdAtLabel}",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onReplaceItems(saved.rawText)
                                    onListSavedFeedback("Loaded \"${saved.name}\"")
                                }
                            ) {
                                Text("Load", color = QuickGreen, fontWeight = FontWeight.Bold)
                            }
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    savedLists = SavedPantryListStore.deleteList(context, saved.id)
                                    onListSavedFeedback("Removed saved list \"${saved.name}\"")
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete saved list",
                                    tint = QuickMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Curated Monthly Starter Templates (1-tap load)
            item(key = "monthly_templates_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "One-Tap Monthly Starter Lists",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(monthlyListTemplates, key = { it.id }) { tpl ->
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onReplaceItems(tpl.rawText)
                                    onListSavedFeedback("Loaded \"${tpl.title}\"")
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .width(214.dp)
                                    .testTag("shopping_list_template_${tpl.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tpl.title,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tpl.subtitle,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Tap to load list →",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuickGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Pinned Action Bar: [Save List]  [Proceed]
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            commitCurrentInput()
                            saveListTitle = "My List (${items.size.coerceAtLeast(1)} items)"
                            showSaveDialog = true
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE6F4EA),
                            contentColor = QuickGreenDark,
                            disabledContainerColor = Color(0xFFF3F4F6),
                            disabledContentColor = QuickMuted
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("shopping_list_save_btn")
                    ) {
                        Text(
                            text = stringResource(R.string.shopping_list_save_list),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            if (itemInput.isNotBlank()) {
                                onAddItems(itemInput.trim())
                                itemInput = ""
                            }
                            keyboardController?.hide()
                            onProceed()
                        },
                        enabled = canProceed,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuickGreen,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFCBD5E1),
                            disabledContentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("shopping_list_proceed_btn")
                    ) {
                        Text(
                            text = stringResource(R.string.shopping_list_proceed),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Save Shopping List",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Give this list a name so you can reorder it anytime from Saved Monthly Lists.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = saveListTitle,
                        onValueChange = { saveListTitle = it },
                        singleLine = true,
                        placeholder = { Text("e.g. Monthly Kitchen Ration") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = QuickGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            cursorColor = QuickGreen
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shopping_list_save_dialog_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val rawText = items.joinToString("\n") { it.text }
                        val finalName = saveListTitle.trim().ifBlank { "My Pantry List" }
                        savedLists = SavedPantryListStore.saveList(
                            context = context,
                            name = finalName,
                            rawText = rawText,
                            itemCount = items.size
                        )
                        showSaveDialog = false
                        onListSavedFeedback("Saved \"$finalName\" to your monthly lists")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("shopping_list_save_dialog_confirm")
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ShoppingListDraftRow(
    item: ShoppingListDraftItem,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shopping_list_row_${item.text.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rounded square green checkbox (44.dp touch target)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggle)
                .testTag("shopping_list_checkbox_${item.text.lowercase()}"),
            contentAlignment = Alignment.CenterStart
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (item.isChecked) QuickGreen else Color.White,
                border = if (item.isChecked) null else BorderStroke(1.6.dp, Color(0xFF94A3B8)),
                modifier = Modifier.size(24.dp)
            ) {
                if (item.isChecked) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Light-gray item pill matching Screenshot 1 & 2
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isChecked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = if (item.isChecked) TextDecoration.None else TextDecoration.LineThrough,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("shopping_list_remove_${item.text.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${item.text}",
                        tint = QuickMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
