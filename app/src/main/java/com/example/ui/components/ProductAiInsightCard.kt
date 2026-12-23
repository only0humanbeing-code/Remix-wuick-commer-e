package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.util.FormatUtils
import com.example.viewmodel.AiProductInsightUiState

@Composable
fun ProductAiInsightCard(
    productId: String,
    state: AiProductInsightUiState,
    onGenerateClick: () -> Unit,
    onPairingClick: (Product) -> Unit,
    onAddPairing: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeState = when (state) {
        is AiProductInsightUiState.Success -> if (state.productId == productId) state else AiProductInsightUiState.Idle
        is AiProductInsightUiState.Error -> if (state.productId == productId) state else AiProductInsightUiState.Idle
        AiProductInsightUiState.Loading -> AiProductInsightUiState.Loading
        AiProductInsightUiState.Idle -> AiProductInsightUiState.Idle
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("product_ai_insight_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF143612), Color(0xFF3E7716)))
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(QuickAmber.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI Quick Insight",
                            tint = QuickAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "AI Quick Insight • Nutrition, Storage & Recipe",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            AnimatedContent(targetState = activeState, label = "product_ai_insight") { current ->
                when (current) {
                    AiProductInsightUiState.Idle -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Get instant nutrition notes, storage hacks, pairings & a 10-min idea.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = onGenerateClick,
                                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("product_ai_insight_btn")
                            ) {
                                Text("Ask AI", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    AiProductInsightUiState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = QuickGreen,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Generating smart insights...",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    is AiProductInsightUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = QuickRedContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = current.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = QuickRed,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            OutlinedButton(onClick = onGenerateClick, shape = RoundedCornerShape(10.dp)) {
                                Text("Retry", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is AiProductInsightUiState.Success -> {
                        val ins = current.insight
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = ins.headline,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (ins.healthNote.isNotBlank()) {
                                InsightRow(Icons.Rounded.Favorite, "Nutrition", ins.healthNote)
                            }
                            if (ins.storageHack.isNotBlank()) {
                                InsightRow(Icons.Rounded.Kitchen, "Storage Hack", ins.storageHack)
                            }
                            if (ins.quickRecipeTitle.isNotBlank()) {
                                Surface(
                                    color = QuickGreenContainer.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RestaurantMenu,
                                            contentDescription = null,
                                            tint = QuickGreenDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = ins.quickRecipeTitle,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = QuickGreenDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = ins.quickRecipeLine,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1F2937)
                                            )
                                        }
                                    }
                                }
                            }
                            if (ins.matchedPairings.isNotEmpty()) {
                                Text(
                                    text = "Pairs Great With",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(end = 4.dp)
                                ) {
                                    items(ins.matchedPairings, key = { it.id }) { prod ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .width(176.dp)
                                                .clickable { onPairingClick(prod) }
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
                                                    modifier = Modifier.size(38.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = prod.name,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = FormatUtils.inr(prod.defaultVariant.sellingPrice),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = QuickGreenDark,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                androidx.compose.material3.IconButton(
                                                    onClick = { onAddPairing(prod) },
                                                    modifier = Modifier.testTag("ai_pairing_add_${prod.id}")
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(32.dp)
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
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightRow(
    icon: ImageVector,
    label: String,
    text: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = QuickGreen,
            modifier = Modifier
                .size(16.dp)
                .padding(top = 2.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = QuickMuted,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
