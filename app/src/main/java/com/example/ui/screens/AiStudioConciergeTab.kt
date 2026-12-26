package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.data.ai.AiChatMessage
import com.example.model.Product
import com.example.model.SupportDepartment
import com.example.model.SupportTicket
import com.example.model.SupportTicketStatus
import com.example.ui.components.ProductVisual
import com.example.ui.components.VoiceSearchUiState
import com.example.ui.components.rememberGroceryVoiceSearchController
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.util.FormatUtils

private val conciergeQuickPrompts = listOf(
    "Track my order",
    "Payment help",
    "Report an issue",
    "Aaj dinner mein kya banaun?",
    "Monthly kitchen staples list"
)

@Composable
fun AiConciergeTab(
    messages: List<AiChatMessage>,
    isSending: Boolean,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onAddProduct: (Product) -> Unit,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
    onAddAllProducts: (List<Product>) -> Unit = { list -> list.forEach(onAddProduct) },
    onSwitchToScanTab: () -> Unit = {},
    onMatchShoppingListText: (String) -> Unit = {},
    activeTicket: SupportTicket? = null,
    onlineStaffCount: Int = 0,
    latestOrderId: String? = null,
    aiConversationSummary: () -> String = { "Customer requested human support." },
    onEscalateToHuman: (SupportDepartment, String) -> Unit = { _, _ -> },
    onSendLiveSupportMessage: (ticketId: String, text: String) -> Unit = { _, _ -> },
    onRateResolvedTicket: (ticketId: String, stars: Int, feedback: String) -> Unit = { _, _, _ -> }
) {
    var input by rememberSaveable { mutableStateOf("") }
    var isInLiveSupportMode by rememberSaveable(activeTicket?.id) {
        mutableStateOf(activeTicket != null && activeTicket.status != SupportTicketStatus.RESOLVED)
    }
    var showShoppingListSheet by rememberSaveable { mutableStateOf(false) }
    var showEscalateDialog by rememberSaveable { mutableStateOf(false) }
    var pendingEscalateDept by remember { mutableStateOf(SupportDepartment.GENERAL) }

    val voiceController = rememberGroceryVoiceSearchController(
        onPartialQuery = { partial -> input = partial },
        onFinalQuery = { finalQuery -> if (finalQuery.isNotBlank()) input = finalQuery }
    )
    val isVoiceListening = voiceController.uiState is VoiceSearchUiState.Listening

    val listState = rememberLazyListState()
    val liveMessagesCount = activeTicket?.messages?.size ?: 0

    LaunchedEffect(
        isInLiveSupportMode,
        messages.size,
        messages.lastOrNull()?.text?.length,
        liveMessagesCount
    ) {
        if (isInLiveSupportMode && liveMessagesCount > 0) {
            listState.animateScrollToItem(liveMessagesCount - 1)
        } else if (!isInLiveSupportMode && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Active Live Support status banner OR subtle human-support shortcut strip
        if (activeTicket != null && isInLiveSupportMode) {
            LiveSupportStatusBanner(
                ticket = activeTicket,
                onReturnToAi = { isInLiveSupportMode = false }
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activeTicket != null && activeTicket.status != SupportTicketStatus.RESOLVED) {
                            "Live chat active • ${activeTicket.assignedStaffName ?: "Queued"}"
                        } else {
                            "Metl AI • English & Hinglish"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = {
                            if (activeTicket != null && activeTicket.status != SupportTicketStatus.RESOLVED) {
                                isInLiveSupportMode = true
                            } else {
                                pendingEscalateDept = SupportDepartment.GENERAL
                                showEscalateDialog = true
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = QuickGreen.copy(alpha = 0.14f),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("concierge_human_handoff_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = "Talk to Human Staff",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (activeTicket != null && activeTicket.status != SupportTicketStatus.RESOLVED) {
                                    "Open Live Chat"
                                } else {
                                    "Human Staff"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Conversation feed (switches seamlessly between AI Concierge and Live Human Staff thread)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isInLiveSupportMode && activeTicket != null) {
                items(activeTicket.messages, key = { it.id }) { supMsg ->
                    SupportMessageRow(supMsg)
                }
                if (activeTicket.status == SupportTicketStatus.RESOLVED) {
                    item(key = "rating_${activeTicket.id}") {
                        SupportRatingCard(
                            ticket = activeTicket,
                            onSubmitRating = { stars, fb ->
                                onRateResolvedTicket(activeTicket.id, stars, fb)
                            }
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        onAddProduct = onAddProduct,
                        onAddAllProducts = onAddAllProducts,
                        onProductClick = onProductClick,
                        onEscalateClick = { dept ->
                            pendingEscalateDept = dept
                            showEscalateDialog = true
                        }
                    )
                }
            }
        }

        // Quick-help chips (shown in AI mode)
        if (!isInLiveSupportMode) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = QuickGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
                        onClick = { showShoppingListSheet = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ai_chat_quick_shopping_list")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Shopping List",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                items(conciergeQuickPrompts) { prompt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        onClick = { onSendMessage(prompt) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ai_chat_quick_${prompt.hashCode()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Composer bar (Clear/Attach + Input + Voice Mic + Send)
        val inputDisabled = isInLiveSupportMode && activeTicket?.status == SupportTicketStatus.RESOLVED
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!isInLiveSupportMode) {
                    IconButton(
                        onClick = { showShoppingListSheet = true },
                        modifier = Modifier.testTag("ai_chat_attach_list_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = "Attach shopping list",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("ai_chat_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear chat",
                            tint = QuickMuted
                        )
                    }
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    enabled = !inputDisabled,
                    placeholder = {
                        Text(
                            text = when {
                                inputDisabled -> "Chat resolved"
                                isVoiceListening -> "Listening..."
                                isInLiveSupportMode -> "Message support staff..."
                                else -> "Ask in English or Hinglish..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )

                IconButton(
                    onClick = { voiceController.onToggleMic() },
                    enabled = !inputDisabled,
                    modifier = Modifier.testTag("ai_chat_mic_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice input",
                        tint = if (isVoiceListening) QuickRed else MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = {
                        val text = input.trim()
                        if (text.isNotEmpty() && !inputDisabled) {
                            input = ""
                            if (isInLiveSupportMode && activeTicket != null) {
                                onSendLiveSupportMessage(activeTicket.id, text)
                            } else if (!isSending) {
                                onSendMessage(text)
                            }
                        }
                    },
                    enabled = input.isNotBlank() && !inputDisabled && (isInLiveSupportMode || !isSending),
                    modifier = Modifier.testTag("ai_chat_send_btn")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (input.isNotBlank() && !inputDisabled && (isInLiveSupportMode || !isSending)) QuickGreen
                                else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    ) {
                        if (!isInLiveSupportMode && isSending) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send message",
                                tint = if (input.isNotBlank() && !inputDisabled) Color.White else QuickMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showShoppingListSheet) {
        ConciergeShoppingListSheet(
            onScanListClick = onSwitchToScanTab,
            onPasteListSubmit = onMatchShoppingListText,
            onDismiss = { showShoppingListSheet = false }
        )
    }

    if (showEscalateDialog) {
        EscalateToHumanDialog(
            defaultDepartment = pendingEscalateDept,
            latestOrderId = latestOrderId,
            aiSummary = aiConversationSummary(),
            onlineCount = onlineStaffCount,
            onConfirm = { dept, note ->
                showEscalateDialog = false
                onEscalateToHuman(dept, note)
                isInLiveSupportMode = true
            },
            onDismiss = { showEscalateDialog = false }
        )
    }
}

@Composable
private fun ChatBubble(
    message: AiChatMessage,
    onAddProduct: (Product) -> Unit,
    onAddAllProducts: (List<Product>) -> Unit,
    onProductClick: (Product) -> Unit,
    onEscalateClick: (SupportDepartment) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = when {
                message.isError -> QuickRedContainer
                message.isUser -> QuickGreen
                else -> MaterialTheme.colorScheme.surface
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            border = if (!message.isUser && !message.isError) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            } else null,
            tonalElevation = if (message.isUser) 0.dp else 1.dp,
            modifier = Modifier.padding(
                start = if (message.isUser) 48.dp else 0.dp,
                end = if (message.isUser) 0.dp else 32.dp
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!message.isUser) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (message.isError) QuickRed else QuickAmber,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                }
                val displayText = if (message.text.isEmpty() && message.isStreaming) {
                    "Thinking..."
                } else if (message.isStreaming) {
                    "${message.text} ▍"
                } else {
                    message.text
                }
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when {
                        message.isError -> QuickRed
                        message.isUser -> Color.White
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        if (message.recommendedProducts.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(message.recommendedProducts, key = { "${message.id}_${it.id}" }) { prod ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .width(205.dp)
                            .clickable { onProductClick(prod) }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProductVisual(
                                imageKey = prod.imageKey,
                                colorHex = prod.colorHex,
                                iconSize = 24.dp,
                                imageUrl = prod.imageUrl,
                                modifier = Modifier.size(40.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${prod.defaultVariant.label} • ${FormatUtils.inr(prod.defaultVariant.sellingPrice)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { onAddProduct(prod) },
                                modifier = Modifier.testTag("ai_chat_add_${prod.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(QuickGreen, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${prod.name}",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (message.recommendedProducts.size > 1) {
                OutlinedButton(
                    onClick = { onAddAllProducts(message.recommendedProducts) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add All ${message.recommendedProducts.size} to Cart", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Inline Human-Staff escalation prompt when AI flags an unresolved issue
        if (message.shouldOfferHumanHandoff && !message.isStreaming) {
            val dept = message.suggestedDepartment ?: SupportDepartment.GENERAL
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.45f)),
                modifier = Modifier.padding(end = 32.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(QuickGreen.copy(alpha = 0.14f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Need a human specialist?",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Connect directly to ${dept.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onEscalateClick(dept) },
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ai_chat_escalate_inline_btn")
                    ) {
                        Text("Connect", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
