package com.example.ui.b2b.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.FormatUtils

private val PartyGreen = Color(0xFF059669)
private val PartyRed = Color(0xFFDC2626)
private val PartyBlue = Color(0xFF1D4ED8)

@Composable
fun MyBusinessPartiesTab(
    company: BusinessCompany,
    parties: List<BusinessParty>,
    txns: List<BusinessTxn>,
    metrics: BusinessSummaryMetrics,
    onAddPartyClick: () -> Unit,
    onRecordPayment: (party: BusinessParty, isPaymentIn: Boolean) -> Unit,
    onAddSaleForParty: (BusinessParty) -> Unit,
    onTxnClick: (BusinessTxn) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterKey by rememberSaveable { mutableStateOf("ALL") }
    var selectedPartyId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedParty = parties.firstOrNull { it.id == selectedPartyId }
    if (selectedParty != null) {
        val balance = metrics.partyBalances[selectedParty.id] ?: selectedParty.openingBalance
        val partyTxns = remember(txns, selectedParty.id) {
            txns.filter { it.partyId == selectedParty.id }.sortedByDescending { it.createdAtMillis }
        }
        Column(modifier = modifier.fillMaxSize()) {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { selectedPartyId = null }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to parties"
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedParty.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(selectedParty.partyType.label)
                                    if (selectedParty.phone.isNotBlank()) append(" • ${selectedParty.phone}")
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (kotlin.math.abs(balance) > 0.01) {
                            IconButton(
                                onClick = {
                                    val text = MyBusinessCalculator.buildPartyReminderText(company, selectedParty, balance)
                                    MyBusinessCalculator.sharePlainText(context, "Balance Reminder", text)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share payment reminder",
                                    tint = PartyBlue
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            balance > 0.01 -> PartyGreen.copy(alpha = 0.12f)
                            balance < -0.01 -> PartyRed.copy(alpha = 0.12f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = when {
                                        balance > 0.01 -> "You'll Get"
                                        balance < -0.01 -> "You'll Pay"
                                        else -> "Settled"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        balance > 0.01 -> PartyGreen
                                        balance < -0.01 -> PartyRed
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = FormatUtils.inr(kotlin.math.abs(balance)),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        balance > 0.01 -> PartyGreen
                                        balance < -0.01 -> PartyRed
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                            if (selectedParty.gstin.isNotBlank()) {
                                Text(
                                    text = "GST: ${selectedParty.gstin}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onRecordPayment(selectedParty, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = PartyGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("You Got ₹", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onRecordPayment(selectedParty, false) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PartyRed),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("You Paid ₹", color = PartyRed, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    HorizontalDivider()
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp, 12.dp, 14.dp, 92.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = { onAddSaleForParty(selectedParty) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create Sale Invoice for ${selectedParty.name}")
                    }
                }
                if (partyTxns.isEmpty()) {
                    item {
                        Text(
                            text = "No entries recorded for this party yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                } else {
                    items(partyTxns, key = { it.id }) { txn ->
                        BusinessTxnRowCard(txn = txn, onClick = { onTxnClick(txn) })
                    }
                }
            }
        }
        return
    }

    val filteredParties = remember(parties, metrics.partyBalances, searchQuery, filterKey) {
        val q = searchQuery.trim()
        parties.filter { party ->
            val matchesQuery = q.isEmpty() ||
                party.name.contains(q, ignoreCase = true) ||
                party.phone.contains(q, ignoreCase = true)
            val bal = metrics.partyBalances[party.id] ?: party.openingBalance
            val matchesFilter = when (filterKey) {
                "GET" -> bal > 0.01
                "PAY" -> bal < -0.01
                "CUSTOMER" -> party.partyType == BusinessPartyType.CUSTOMER
                "SUPPLIER" -> party.partyType == BusinessPartyType.SUPPLIER
                else -> true
            }
            matchesQuery && matchesFilter
        }.sortedByDescending { kotlin.math.abs(metrics.partyBalances[it.id] ?: it.openingBalance) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_business_parties_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PartyGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, PartyGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("You'll Get", fontSize = 11.5.sp, color = PartyGreen, fontWeight = FontWeight.SemiBold)
                        Text(
                            FormatUtils.inr(metrics.youWillGet),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PartyGreen
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PartyRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, PartyRed.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("You'll Pay", fontSize = 11.5.sp, color = PartyRed, fontWeight = FontWeight.SemiBold)
                        Text(
                            FormatUtils.inr(metrics.youWillPay),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PartyRed
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search party...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAddPartyClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PartyBlue),
                    modifier = Modifier.testTag("biz_add_party_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New Party", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Party", color = Color.White)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "ALL" to "All (${parties.size})",
                    "GET" to "You'll Get",
                    "PAY" to "You'll Pay",
                    "CUSTOMER" to "Customers",
                    "SUPPLIER" to "Suppliers"
                ).forEach { (key, label) ->
                    item(key = "party_filter_$key") {
                        FilterChip(
                            selected = filterKey == key,
                            onClick = { filterKey = key },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        if (filteredParties.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No parties added yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Add regular customers, hotel/restaurant clients, or suppliers to track credit balances (You'll Get / You'll Pay).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredParties, key = { it.id }) { party ->
                val balance = metrics.partyBalances[party.id] ?: party.openingBalance
                Surface(
                    onClick = { selectedPartyId = party.id },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(PartyBlue.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = party.name.take(1).uppercase(),
                                fontWeight = FontWeight.ExtraBold,
                                color = PartyBlue
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = party.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (party.phone.isNotBlank()) "${party.partyType.label} • ${party.phone}" else party.partyType.label,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = FormatUtils.inr(kotlin.math.abs(balance)),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    balance > 0.01 -> PartyGreen
                                    balance < -0.01 -> PartyRed
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = when {
                                    balance > 0.01 -> "You'll Get"
                                    balance < -0.01 -> "You'll Pay"
                                    else -> "Settled"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    balance > 0.01 -> PartyGreen
                                    balance < -0.01 -> PartyRed
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
