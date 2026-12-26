package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiChatMessage
import com.example.data.ai.AiVisionMode
import com.example.model.Product
import com.example.model.SupportDepartment
import com.example.model.SupportTicket
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreenDark
import com.example.viewmodel.AiChefUiState
import com.example.viewmodel.AiVisionUiState

private enum class AiStudioTab(val key: String, val label: String, val icon: ImageVector) {
    CHEF("chef", "Chef Kits", Icons.Rounded.RestaurantMenu),
    SNAP("snap", "Snap & Shop", Icons.Rounded.CameraAlt),
    CHAT("chat", "Concierge", Icons.Rounded.Forum)
}

@Composable
fun AiStudioScreen(
    initialTab: String,
    initialPresetPrompt: String?,
    chefState: AiChefUiState,
    visionState: AiVisionUiState,
    chatMessages: List<AiChatMessage>,
    isChatSending: Boolean,
    onGenerateMealKit: (craving: String, servings: Int, diet: String, budgetInr: Int) -> Unit,
    onScanBitmap: (bitmap: Bitmap, mode: AiVisionMode, note: String) -> Unit,
    onResetVision: () -> Unit,
    onSendChatMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onAddProduct: (Product) -> Unit,
    onAddAllProducts: (List<Product>) -> Unit,
    onProductClick: (Product) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onMatchShoppingListText: (String) -> Unit = {},
    activeTicket: SupportTicket? = null,
    onlineStaffCount: Int = 0,
    latestOrderId: String? = null,
    aiConversationSummary: () -> String = { "Customer requested human support." },
    onEscalateToHuman: (SupportDepartment, String) -> Unit = { _, _ -> },
    onSendLiveSupportMessage: (ticketId: String, text: String) -> Unit = { _, _ -> },
    onRateResolvedTicket: (ticketId: String, stars: Int, feedback: String) -> Unit = { _, _, _ -> }
) {
    BackHandler(onBack = onBack)

    var selectedTabKey by rememberSaveable(initialTab) {
        mutableStateOf(
            AiStudioTab.entries.firstOrNull { it.key == initialTab }?.key ?: AiStudioTab.CHEF.key
        )
    }
    val activeTab = AiStudioTab.entries.firstOrNull { it.key == selectedTabKey } ?: AiStudioTab.CHEF

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF0E260E), Color(0xFF285917), Color(0xFF437416))))
                .statusBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ai_studio_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = QuickAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Metl AI Kitchen",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Real-time AI chef, vision scanner & Hinglish concierge",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
                }

                // Segmented tab bar
                Surface(
                    color = Color.Black.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AiStudioTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            Surface(
                                color = if (selected) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedTabKey = tab.key }
                                    .testTag("ai_studio_tab_${tab.key}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        tint = if (selected) QuickGreenDark else Color.White.copy(alpha = 0.82f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = " ${tab.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (selected) QuickGreenDark else Color.White.copy(alpha = 0.88f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "ai_studio_tab_switch",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                AiStudioTab.CHEF -> AiChefTab(
                    state = chefState,
                    initialPresetPrompt = initialPresetPrompt,
                    onGenerateKit = onGenerateMealKit,
                    onAddProduct = onAddProduct,
                    onAddAllKitProducts = onAddAllProducts,
                    onProductClick = onProductClick
                )

                AiStudioTab.SNAP -> AiVisionTab(
                    state = visionState,
                    onScanBitmap = onScanBitmap,
                    onReset = onResetVision,
                    onAddProduct = onAddProduct,
                    onAddAllProducts = onAddAllProducts,
                    onProductClick = onProductClick
                )

                AiStudioTab.CHAT -> AiConciergeTab(
                    messages = chatMessages,
                    isSending = isChatSending,
                    onSendMessage = onSendChatMessage,
                    onClearChat = onClearChat,
                    onAddProduct = onAddProduct,
                    onAddAllProducts = onAddAllProducts,
                    onProductClick = onProductClick,
                    onSwitchToScanTab = { selectedTabKey = AiStudioTab.SNAP.key },
                    onMatchShoppingListText = onMatchShoppingListText,
                    activeTicket = activeTicket,
                    onlineStaffCount = onlineStaffCount,
                    latestOrderId = latestOrderId,
                    aiConversationSummary = aiConversationSummary,
                    onEscalateToHuman = onEscalateToHuman,
                    onSendLiveSupportMessage = onSendLiveSupportMessage,
                    onRateResolvedTicket = onRateResolvedTicket
                )
            }
        }
    }
}
