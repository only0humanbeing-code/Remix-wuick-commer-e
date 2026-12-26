package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SupportDepartment
import com.example.model.SupportMessage
import com.example.model.SupportTicket
import com.example.model.SupportTicketStatus
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreen

@Composable
fun LiveSupportStatusBanner(
    ticket: SupportTicket,
    onReturnToAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConnected = ticket.status == SupportTicketStatus.CONNECTED
    val isResolved = ticket.status == SupportTicketStatus.RESOLVED
    val accent = when (ticket.status) {
        SupportTicketStatus.CONNECTED -> QuickGreen
        SupportTicketStatus.WAITING_STAFF -> Color(0xFFD97706)
        SupportTicketStatus.RESOLVED -> Color(0xFF64748B)
    }

    Surface(
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        isConnected -> "Connected to ${ticket.assignedStaffName ?: "Support Specialist"}"
                        isResolved -> "Ticket ${ticket.id} Resolved"
                        else -> "Finding next available staff..."
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${ticket.id} • ${ticket.department.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onReturnToAi,
                modifier = Modifier.testTag("concierge_return_to_ai_btn")
            ) {
                Text(
                    text = if (isResolved) "Done" else "AI Chat",
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
fun SupportMessageRow(message: SupportMessage) {
    when (message.senderType) {
        "system" -> {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
        else -> {
            val isCustomer = message.senderType == "customer"
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isCustomer) Alignment.End else Alignment.Start
            ) {
                if (!isCustomer) {
                    Text(
                        text = "${message.senderName} • Support Staff",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
                    )
                }
                Surface(
                    color = if (isCustomer) QuickGreen else MaterialTheme.colorScheme.surface,
                    border = if (!isCustomer) BorderStroke(1.dp, QuickGreen.copy(alpha = 0.45f)) else null,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isCustomer) 18.dp else 4.dp,
                        bottomEnd = if (isCustomer) 4.dp else 18.dp
                    ),
                    modifier = Modifier.padding(
                        start = if (isCustomer) 48.dp else 0.dp,
                        end = if (isCustomer) 0.dp else 32.dp
                    )
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isCustomer) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SupportRatingCard(
    ticket: SupportTicket,
    onSubmitRating: (stars: Int, feedback: String) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(ticket.rating ?: 5) }
    var feedback by remember { mutableStateOf(ticket.ratingFeedback) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (ticket.rating != null) "Thank you for rating!" else "How was your support experience?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (i in 1..5) {
                    IconButton(
                        onClick = { if (ticket.rating == null) selectedStars = i },
                        enabled = ticket.rating == null
                    ) {
                        Icon(
                            imageVector = if (i <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "$i stars",
                            tint = if (i <= selectedStars) QuickAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            if (ticket.rating == null) {
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    placeholder = { Text("Optional comment...") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSubmitRating(selectedStars, feedback) },
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit Rating", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EscalateToHumanDialog(
    defaultDepartment: SupportDepartment,
    latestOrderId: String?,
    aiSummary: String,
    onlineCount: Int,
    onConfirm: (SupportDepartment, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDept by remember { mutableStateOf(defaultDepartment) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = QuickGreen)
                Text("Connect to Human Staff", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (onlineCount > 0) {
                        "$onlineCount support specialist(s) online right now. We'll share your chat context automatically."
                    } else {
                        "No staff online right now — we'll create a priority ticket and reply shortly."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!latestOrderId.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "Linked Order: $latestOrderId",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                SupportDepartment.entries.forEach { dept ->
                    val chosen = dept == selectedDept
                    Surface(
                        onClick = { selectedDept = dept },
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) QuickGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            width = if (chosen) 1.5.dp else 0.8.dp,
                            color = if (chosen) QuickGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = dept.label,
                                fontWeight = FontWeight.SemiBold,
                                color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = dept.tagline,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Extra detail (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "AI summary shared: $aiSummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedDept, note) },
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                modifier = Modifier.testTag("confirm_human_handoff_btn")
            ) {
                Text("Connect Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConciergeShoppingListSheet(
    onScanListClick: () -> Unit,
    onPasteListSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPasteBox by remember { mutableStateOf(false) }
    var rawList by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Shopping List in Chat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Write, paste, or scan a photo — Concierge matches real store items for 1-tap add to cart.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!showPasteBox) {
                Surface(
                    onClick = {
                        onDismiss()
                        onScanListClick()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concierge_list_scan_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Scan / Upload Handwritten List", fontWeight = FontWeight.Bold)
                            Text("Opens Snap & Shop scanner", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Surface(
                    onClick = { showPasteBox = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concierge_list_paste_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, tint = QuickGreen, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Type or Paste Shopping List", fontWeight = FontWeight.Bold)
                            Text("e.g. Atta 5kg, Doodh, Tea, Sugar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = rawList,
                    onValueChange = { rawList = it },
                    label = { Text("Paste WhatsApp / grocery list") },
                    placeholder = { Text("Atta 5kg\nMilk 1L\nFortune Oil\nSugar") },
                    minLines = 4,
                    maxLines = 7,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concierge_list_paste_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(
                        onClick = { showPasteBox = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Back")
                    }
                    Button(
                        onClick = {
                            if (rawList.isNotBlank()) {
                                onPasteListSubmit(rawList)
                                onDismiss()
                            }
                        },
                        enabled = rawList.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("concierge_list_match_btn")
                    ) {
                        Text("Find Items in Chat", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
