package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuickGreen

@Composable
fun AccountHelpDeskSection(
    activeTicketCount: Int,
    onOpenConcierge: () -> Unit,
    onOpenOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSupportFaq by remember { mutableStateOf(false) }
    var showPaymentsGuide by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section header with prominent Help Desk icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(QuickGreen.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = "Help Desk",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Help Desk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "AI Concierge, live human staff & support",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            // Primary highlighted row: Concierge Chatbot & Live Staff Handoff
            HelpDeskRow(
                icon = Icons.Rounded.Forum,
                iconTint = QuickGreen,
                title = "Ask Concierge (Chatbot)",
                subtitle = if (activeTicketCount > 0) {
                    "Live support chat active ($activeTicketCount)"
                } else {
                    "Orders, shopping list & human staff handoff"
                },
                badgeText = if (activeTicketCount > 0) "LIVE" else "AI",
                onClick = onOpenConcierge,
                modifier = Modifier.testTag("account_help_desk_concierge_row")
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            HelpDeskRow(
                icon = Icons.Rounded.ReceiptLong,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "My Orders",
                subtitle = "Track deliveries, reorder & invoices",
                onClick = onOpenOrders,
                modifier = Modifier.testTag("account_help_desk_orders_row")
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            HelpDeskRow(
                icon = Icons.Rounded.HelpOutline,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "Support Center & FAQs",
                subtitle = "Delivery time, refunds & escalations",
                onClick = { showSupportFaq = true },
                modifier = Modifier.testTag("account_help_desk_faq_row")
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            HelpDeskRow(
                icon = Icons.Rounded.CreditCard,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "How to Make Payments",
                subtitle = "UPI, Cards, Razorpay, Wallet & COD",
                onClick = { showPaymentsGuide = true },
                modifier = Modifier.testTag("account_help_desk_payments_row")
            )
        }
    }

    if (showSupportFaq) {
        AlertDialog(
            onDismissRequest = { showSupportFaq = false },
            title = { Text("Support Center & FAQs", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HelpInfoBlock(
                        "How fast is delivery?",
                        "Orders are picked by category sequence at the dark store and delivered express in your active ETA window."
                    )
                    HelpInfoBlock(
                        "What if AI cannot solve my issue?",
                        "Open Ask Concierge and tap Talk to Human Staff — our AI forwards your chat summary and connects you to an online specialist."
                    )
                    HelpInfoBlock(
                        "Damaged, expired, or missing items?",
                        "Share the order ID inside Concierge and choose Complaint / Quality to reach our resolution desk immediately."
                    )
                    HelpInfoBlock(
                        "Can I order from a handwritten list?",
                        "Yes! Inside Concierge tap the Shopping List attach icon to scan a photo or paste a WhatsApp list and add items in one tap."
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSupportFaq = false
                        onOpenConcierge()
                    }
                ) {
                    Text("Open Concierge", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupportFaq = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showPaymentsGuide) {
        AlertDialog(
            onDismissRequest = { showPaymentsGuide = false },
            title = { Text("How to Make Payments", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HelpInfoBlock("UPI (GPay, PhonePe, Paytm)", "Instant checkout with zero extra fee.")
                    HelpInfoBlock("Cards & Razorpay", "Debit cards, credit cards, and netbanking supported securely at checkout.")
                    HelpInfoBlock("Metl Wallet", "Top up from Account for 1-tap grocery payments.")
                    HelpInfoBlock("Cash on Delivery", "Pay directly to the delivery partner when your order arrives.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showPaymentsGuide = false }) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun HelpDeskRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (badgeText == "LIVE") Color(0xFFDC2626).copy(alpha = 0.14f) else QuickGreen.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (badgeText == "LIVE") Color(0xFFDC2626) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HelpInfoBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
    }
}
