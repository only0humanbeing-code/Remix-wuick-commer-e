package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SupportDepartment
import com.example.model.SupportMessage
import com.example.model.SupportStaffMember
import com.example.model.SupportTicket
import com.example.model.SupportTicketStatus
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSupportChatsTab(
    tickets: List<SupportTicket>,
    staffRoster: List<SupportStaffMember>,
    onToggleStaffOnline: (String) -> Unit,
    onAddStaffMember: (name: String, department: SupportDepartment, roleLabel: String) -> Unit,
    onAssignStaff: (ticketId: String, staff: SupportStaffMember) -> Unit,
    onSendStaffReply: (ticketId: String, staffName: String, text: String) -> Unit,
    onResolveTicket: (ticketId: String, resolverName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    var filterStatus by remember { mutableStateOf<SupportTicketStatus?>(null) }
    var showAddStaffDialog by remember { mutableStateOf(false) }

    val selectedTicket = tickets.firstOrNull { it.id == selectedTicketId }
    if (selectedTicket != null) {
        AdminTicketChatView(
            ticket = selectedTicket,
            staffRoster = staffRoster,
            onBack = { selectedTicketId = null },
            onAssignStaff = { staff -> onAssignStaff(selectedTicket.id, staff) },
            onSendReply = { text ->
                val sender = selectedTicket.assignedStaffName ?: staffRoster.firstOrNull { it.isOnline }?.name ?: "Support Desk"
                onSendStaffReply(selectedTicket.id, sender, text)
            },
            onResolve = {
                val resolver = selectedTicket.assignedStaffName ?: "Support Desk"
                onResolveTicket(selectedTicket.id, resolver)
            },
            modifier = modifier
        )
        return
    }

    val filteredTickets = remember(tickets, filterStatus) {
        val base = if (filterStatus == null) tickets else tickets.filter { it.status == filterStatus }
        base.sortedByDescending { it.updatedAtMillis }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Staff roster bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Support Staff Desk",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val onlineCount = staffRoster.count { it.isOnline }
                            Text(
                                text = "$onlineCount of ${staffRoster.size} online • Tap a chip to toggle",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { showAddStaffDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Staff")
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        staffRoster.forEach { member ->
                            FilterChip(
                                selected = member.isOnline,
                                onClick = { onToggleStaffOnline(member.id) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (member.isOnline) Color(0xFF16A34A) else Color(0xFF94A3B8),
                                                CircleShape
                                            )
                                    )
                                },
                                label = { Text("${member.name} • ${member.department.label.substringBefore(" ")}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuickGreen.copy(alpha = 0.14f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Queue status filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterStatus == null,
                        onClick = { filterStatus = null },
                        label = { Text("All (${tickets.size})") }
                    )
                }
                items(SupportTicketStatus.entries) { status ->
                    val count = tickets.count { it.status == status }
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text("${status.label} ($count)") }
                    )
                }
            }
        }

        if (filteredTickets.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No escalated chats yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "When a customer requests human help inside Concierge, their ticket and AI summary appear right here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredTickets, key = { it.id }) { ticket ->
                TicketQueueCard(
                    ticket = ticket,
                    onClick = { selectedTicketId = ticket.id }
                )
            }
        }
    }

    if (showAddStaffDialog) {
        AddStaffDialog(
            onDismiss = { showAddStaffDialog = false },
            onAdd = { name, dept, role ->
                onAddStaffMember(name, dept, role)
                showAddStaffDialog = false
            }
        )
    }
}

@Composable
private fun TicketQueueCard(
    ticket: SupportTicket,
    onClick: () -> Unit
) {
    val timeText = remember(ticket.updatedAtMillis) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(ticket.updatedAtMillis))
    }
    val statusColor = when (ticket.status) {
        SupportTicketStatus.WAITING_STAFF -> Color(0xFFD97706)
        SupportTicketStatus.CONNECTED -> QuickGreen
        SupportTicketStatus.RESOLVED -> Color(0xFF64748B)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("admin_support_ticket_${ticket.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ticket.customerName} • ${ticket.id}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = ticket.status.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ticket.department.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                if (!ticket.orderId.isNullOrBlank()) {
                    Text(
                        text = "• Order ${ticket.orderId}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!ticket.assignedStaffName.isNullOrBlank()) {
                    Text(
                        text = "• ${ticket.assignedStaffName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "AI Summary: ${ticket.aiSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ticket.messages.size} messages • $timeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (ticket.rating != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = QuickAmber, modifier = Modifier.size(14.dp))
                        Text("${ticket.rating}/5", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTicketChatView(
    ticket: SupportTicket,
    staffRoster: List<SupportStaffMember>,
    onBack: () -> Unit,
    onAssignStaff: (SupportStaffMember) -> Unit,
    onSendReply: (String) -> Unit,
    onResolve: () -> Unit,
    modifier: Modifier = Modifier
) {
    var replyText by remember { mutableStateOf("") }
    var showAssignDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(ticket.messages.size) {
        if (ticket.messages.isNotEmpty()) {
            listState.animateScrollToItem(ticket.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Queue")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ticket.customerName} (${ticket.id})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${ticket.department.label} • ${ticket.assignedStaffName ?: "Unassigned"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (ticket.status != SupportTicketStatus.RESOLVED) {
                        OutlinedButton(
                            onClick = { showAssignDialog = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Assign", fontSize = 12.sp)
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = onResolve,
                            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_resolve_ticket_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resolve", fontSize = 12.sp)
                        }
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "AI Summary: ${ticket.aiSummary}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ticket.messages, key = { it.id }) { msg ->
                AdminMessageBubble(msg)
            }
        }

        if (ticket.status != SupportTicketStatus.RESOLVED) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Reply as ${ticket.assignedStaffName ?: "Staff"}...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_support_reply_input")
                    )
                    IconButton(
                        onClick = {
                            val clean = replyText.trim()
                            if (clean.isNotEmpty()) {
                                replyText = ""
                                onSendReply(clean)
                            }
                        },
                        enabled = replyText.isNotBlank(),
                        modifier = Modifier.testTag("admin_support_reply_send")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (replyText.isNotBlank()) QuickGreen else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send reply",
                                tint = if (replyText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAssignDialog) {
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            title = { Text("Assign Support Specialist", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    staffRoster.forEach { member ->
                        Surface(
                            onClick = {
                                onAssignStaff(member)
                                showAssignDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(if (member.isOnline) Color(0xFF16A34A) else Color(0xFF94A3B8), CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${member.roleLabel} • ${if (member.isOnline) "Online" else "Offline"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAssignDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AdminMessageBubble(msg: SupportMessage) {
    when (msg.senderType) {
        "system" -> {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                ) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
        else -> {
            val isStaff = msg.senderType == "staff"
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isStaff) Alignment.End else Alignment.Start
            ) {
                Text(
                    text = msg.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Surface(
                    color = if (isStaff) QuickGreen else MaterialTheme.colorScheme.surface,
                    border = if (!isStaff) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(
                        start = if (isStaff) 48.dp else 0.dp,
                        end = if (isStaff) 0.dp else 48.dp
                    )
                ) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isStaff) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddStaffDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, department: SupportDepartment, roleLabel: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf(SupportDepartment.GENERAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Staff Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Staff Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role (e.g. Delivery Lead)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Department", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SupportDepartment.entries.forEach { d ->
                        FilterChip(
                            selected = dept == d,
                            onClick = { dept = d },
                            label = { Text(d.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, dept, role) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
