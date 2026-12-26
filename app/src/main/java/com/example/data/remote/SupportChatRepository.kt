package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.SupportDepartment
import com.example.model.SupportMessage
import com.example.model.SupportStaffMember
import com.example.model.SupportTicket
import com.example.model.SupportTicketStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Manages live AI-to-human support chat tickets, messages, and staff desk roster.
 * Persists locally so handoff and Admin Support Inbox work immediately on-device,
 * and mirrors tickets/messages to Cloud Firestore when signed in with Google.
 */
class SupportChatRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val firestore: FirebaseFirestore? by lazy {
        runCatching {
            val dbId = appContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        }.getOrNull()
    }

    private val _staffRoster = MutableStateFlow(loadStaffRoster())
    val staffRoster: StateFlow<List<SupportStaffMember>> = _staffRoster.asStateFlow()

    private val _tickets = MutableStateFlow(loadTickets())
    val tickets: StateFlow<List<SupportTicket>> = _tickets.asStateFlow()

    fun getActiveTicket(): SupportTicket? =
        _tickets.value.firstOrNull { it.status != SupportTicketStatus.RESOLVED }

    fun getLatestTicket(): SupportTicket? =
        _tickets.value.maxByOrNull { it.updatedAtMillis }

    fun createOrReuseTicket(
        customerName: String,
        orderId: String?,
        department: SupportDepartment,
        aiSummary: String,
        initialCustomerNote: String? = null
    ): SupportTicket {
        getActiveTicket()?.let { existing -> return existing }

        val now = System.currentTimeMillis()
        val uid = currentAuthUid() ?: "local_customer"
        val ticketId = "SUP-${now.toString().takeLast(6)}"
        val assigned = pickStaffForDepartment(department)
        val status = if (assigned != null) SupportTicketStatus.CONNECTED else SupportTicketStatus.WAITING_STAFF

        val systemText = if (assigned != null) {
            "AI Concierge assigned this chat to ${assigned.name} (${assigned.roleLabel}). Full chat context has been shared so you won't need to repeat yourself."
        } else {
            "All support specialists are currently offline. Ticket $ticketId is queued and our next available team member will reply shortly."
        }

        val seedMessages = buildList {
            add(
                SupportMessage(
                    id = "sys_${UUID.randomUUID()}",
                    senderType = "system",
                    senderName = "Metl Support Desk",
                    text = systemText,
                    timestampMillis = now
                )
            )
            val note = initialCustomerNote?.trim().orEmpty()
            if (note.isNotEmpty()) {
                add(
                    SupportMessage(
                        id = "cust_${UUID.randomUUID()}",
                        senderType = "customer",
                        senderName = customerName.ifBlank { "Customer" },
                        text = note,
                        timestampMillis = now + 10L
                    )
                )
            }
        }

        val ticket = SupportTicket(
            id = ticketId,
            userId = uid,
            customerName = customerName.ifBlank { "Customer" },
            orderId = orderId?.takeIf { it.isNotBlank() },
            department = department,
            status = status,
            assignedStaffId = assigned?.id,
            assignedStaffName = assigned?.name,
            aiSummary = aiSummary.trim().ifBlank { "Customer requested human support via Concierge." }.take(600),
            messages = seedMessages,
            createdAtMillis = now,
            updatedAtMillis = now
        )

        val updated = listOf(ticket) + _tickets.value
        _tickets.value = updated
        persistTickets(updated)
        syncTicketToCloud(ticket)
        seedMessages.forEach { msg -> syncMessageToCloud(ticket, msg) }
        return ticket
    }

    fun sendCustomerMessage(ticketId: String, customerName: String, text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val msg = SupportMessage(
            id = "cust_${UUID.randomUUID()}",
            senderType = "customer",
            senderName = customerName.ifBlank { "Customer" },
            text = cleaned.take(1000),
            timestampMillis = System.currentTimeMillis()
        )
        appendMessage(ticketId, msg)
    }

    fun sendStaffMessage(ticketId: String, staffName: String, text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val now = System.currentTimeMillis()
        val msg = SupportMessage(
            id = "staff_${UUID.randomUUID()}",
            senderType = "staff",
            senderName = staffName.ifBlank { "Support Specialist" },
            text = cleaned.take(1000),
            timestampMillis = now
        )
        var target: SupportTicket? = null
        val updated = _tickets.value.map { ticket ->
            if (ticket.id == ticketId) {
                val next = ticket.copy(
                    status = if (ticket.status == SupportTicketStatus.WAITING_STAFF) SupportTicketStatus.CONNECTED else ticket.status,
                    assignedStaffName = ticket.assignedStaffName ?: staffName.ifBlank { "Support Specialist" },
                    messages = ticket.messages + msg,
                    updatedAtMillis = now
                )
                target = next
                next
            } else ticket
        }
        _tickets.value = updated
        persistTickets(updated)
        target?.let {
            syncTicketToCloud(it)
            syncMessageToCloud(it, msg)
        }
    }

    fun assignTicketToStaff(ticketId: String, staff: SupportStaffMember) {
        val now = System.currentTimeMillis()
        val sysMsg = SupportMessage(
            id = "sys_${UUID.randomUUID()}",
            senderType = "system",
            senderName = "Metl Support Desk",
            text = "${staff.name} (${staff.roleLabel}) joined the chat.",
            timestampMillis = now
        )
        var target: SupportTicket? = null
        val updated = _tickets.value.map { ticket ->
            if (ticket.id == ticketId) {
                val next = ticket.copy(
                    status = SupportTicketStatus.CONNECTED,
                    assignedStaffId = staff.id,
                    assignedStaffName = staff.name,
                    messages = ticket.messages + sysMsg,
                    updatedAtMillis = now
                )
                target = next
                next
            } else ticket
        }
        _tickets.value = updated
        persistTickets(updated)
        target?.let {
            syncTicketToCloud(it)
            syncMessageToCloud(it, sysMsg)
        }
    }

    fun resolveTicket(ticketId: String, resolverName: String = "Support Desk") {
        val now = System.currentTimeMillis()
        val sysMsg = SupportMessage(
            id = "sys_${UUID.randomUUID()}",
            senderType = "system",
            senderName = "Metl Support Desk",
            text = "Chat marked resolved by $resolverName. Please rate your experience or return to Metl AI anytime.",
            timestampMillis = now
        )
        var target: SupportTicket? = null
        val updated = _tickets.value.map { ticket ->
            if (ticket.id == ticketId) {
                val next = ticket.copy(
                    status = SupportTicketStatus.RESOLVED,
                    messages = ticket.messages + sysMsg,
                    updatedAtMillis = now
                )
                target = next
                next
            } else ticket
        }
        _tickets.value = updated
        persistTickets(updated)
        target?.let {
            syncTicketToCloud(it)
            syncMessageToCloud(it, sysMsg)
        }
    }

    fun rateTicket(ticketId: String, stars: Int, feedback: String = "") {
        val clamped = stars.coerceIn(1, 5)
        val now = System.currentTimeMillis()
        var target: SupportTicket? = null
        val updated = _tickets.value.map { ticket ->
            if (ticket.id == ticketId) {
                val next = ticket.copy(
                    rating = clamped,
                    ratingFeedback = feedback.trim().take(300),
                    updatedAtMillis = now
                )
                target = next
                next
            } else ticket
        }
        _tickets.value = updated
        persistTickets(updated)
        target?.let { syncTicketToCloud(it) }
    }

    fun toggleStaffOnline(staffId: String) {
        val updated = _staffRoster.value.map { member ->
            if (member.id == staffId) member.copy(isOnline = !member.isOnline) else member
        }
        _staffRoster.value = updated
        persistStaffRoster(updated)
    }

    fun addStaffMember(name: String, department: SupportDepartment, roleLabel: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        val newMember = SupportStaffMember(
            id = "staff_${UUID.randomUUID().toString().take(8)}",
            name = cleaned,
            department = department,
            roleLabel = roleLabel.trim().ifBlank { department.label },
            isOnline = true
        )
        val updated = _staffRoster.value + newMember
        _staffRoster.value = updated
        persistStaffRoster(updated)
    }

    private fun appendMessage(ticketId: String, msg: SupportMessage) {
        val now = msg.timestampMillis
        var target: SupportTicket? = null
        val updated = _tickets.value.map { ticket ->
            if (ticket.id == ticketId) {
                val next = ticket.copy(
                    messages = ticket.messages + msg,
                    updatedAtMillis = now
                )
                target = next
                next
            } else ticket
        }
        _tickets.value = updated
        persistTickets(updated)
        target?.let {
            syncTicketToCloud(it)
            syncMessageToCloud(it, msg)
        }
    }

    private fun pickStaffForDepartment(department: SupportDepartment): SupportStaffMember? {
        val online = _staffRoster.value.filter { it.isOnline }
        return online.firstOrNull { it.department == department } ?: online.firstOrNull()
    }

    private fun currentAuthUid(): String? =
        runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    private fun syncTicketToCloud(ticket: SupportTicket) {
        val uid = currentAuthUid() ?: return
        val db = firestore ?: return
        val path = "users/$uid/support_tickets/${ticket.id}"
        scope.launch {
            try {
                val payload = hashMapOf<String, Any?>(
                    "userId" to uid,
                    "customerName" to ticket.customerName.take(80),
                    "department" to ticket.department.name,
                    "status" to ticket.status.name,
                    "aiSummary" to ticket.aiSummary.take(600),
                    "createdAtMillis" to ticket.createdAtMillis,
                    "updatedAtMillis" to ticket.updatedAtMillis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ticket.orderId?.let { payload["orderId"] = it.take(64) }
                ticket.assignedStaffName?.let { payload["assignedStaffName"] = it.take(80) }
                ticket.rating?.let { payload["rating"] = it }
                if (ticket.ratingFeedback.isNotBlank()) {
                    payload["ratingFeedback"] = ticket.ratingFeedback.take(300)
                }
                db.collection("users")
                    .document(uid)
                    .collection("support_tickets")
                    .document(ticket.id)
                    .set(payload.filterValues { it != null })
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Support ticket cloud sync skipped: ${e.message}")
                runCatching {
                    handleFirestoreError(e, OperationType.WRITE, path)
                }
            }
        }
    }

    private fun syncMessageToCloud(ticket: SupportTicket, message: SupportMessage) {
        val uid = currentAuthUid() ?: return
        val db = firestore ?: return
        val path = "users/$uid/support_tickets/${ticket.id}/messages/${message.id}"
        scope.launch {
            try {
                val payload = mapOf(
                    "senderType" to message.senderType,
                    "senderName" to message.senderName.take(80),
                    "text" to message.text.take(1000),
                    "timestampMillis" to message.timestampMillis,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users")
                    .document(uid)
                    .collection("support_tickets")
                    .document(ticket.id)
                    .collection("messages")
                    .document(message.id)
                    .set(payload)
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Support message cloud sync skipped: ${e.message}")
                runCatching {
                    handleFirestoreError(e, OperationType.CREATE, path)
                }
            }
        }
    }

    private fun loadStaffRoster(): List<SupportStaffMember> {
        val raw = prefs.getString(KEY_STAFF_JSON, null)
        if (raw.isNullOrBlank()) return defaultStaffRoster
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        SupportStaffMember(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            department = SupportDepartment.fromName(o.optString("department")),
                            roleLabel = o.optString("roleLabel"),
                            isOnline = o.optBoolean("isOnline", true)
                        )
                    )
                }
            }.ifEmpty { defaultStaffRoster }
        }.getOrDefault(defaultStaffRoster)
    }

    private fun persistStaffRoster(list: List<SupportStaffMember>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("department", m.department.name)
                    put("roleLabel", m.roleLabel)
                    put("isOnline", m.isOnline)
                }
            )
        }
        prefs.edit().putString(KEY_STAFF_JSON, arr.toString()).apply()
    }

    private fun loadTickets(): List<SupportTicket> {
        val raw = prefs.getString(KEY_TICKETS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val msgsArr = o.optJSONArray("messages") ?: JSONArray()
                    val msgs = buildList {
                        for (j in 0 until msgsArr.length()) {
                            val m = msgsArr.getJSONObject(j)
                            add(
                                SupportMessage(
                                    id = m.optString("id"),
                                    senderType = m.optString("senderType"),
                                    senderName = m.optString("senderName"),
                                    text = m.optString("text"),
                                    timestampMillis = m.optLong("timestampMillis")
                                )
                            )
                        }
                    }
                    val hasRating = o.has("rating") && !o.isNull("rating")
                    add(
                        SupportTicket(
                            id = o.optString("id"),
                            userId = o.optString("userId"),
                            customerName = o.optString("customerName"),
                            orderId = o.optString("orderId").ifBlank { null },
                            department = SupportDepartment.fromName(o.optString("department")),
                            status = SupportTicketStatus.fromName(o.optString("status")),
                            assignedStaffId = o.optString("assignedStaffId").ifBlank { null },
                            assignedStaffName = o.optString("assignedStaffName").ifBlank { null },
                            aiSummary = o.optString("aiSummary"),
                            messages = msgs,
                            rating = if (hasRating) o.optInt("rating") else null,
                            ratingFeedback = o.optString("ratingFeedback"),
                            createdAtMillis = o.optLong("createdAtMillis"),
                            updatedAtMillis = o.optLong("updatedAtMillis")
                        )
                    )
                }
            }.sortedByDescending { it.updatedAtMillis }
        }.getOrDefault(emptyList())
    }

    private fun persistTickets(list: List<SupportTicket>) {
        val arr = JSONArray()
        list.take(30).forEach { t ->
            val msgsArr = JSONArray()
            t.messages.takeLast(120).forEach { m ->
                msgsArr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("senderType", m.senderType)
                        put("senderName", m.senderName)
                        put("text", m.text)
                        put("timestampMillis", m.timestampMillis)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("userId", t.userId)
                    put("customerName", t.customerName)
                    t.orderId?.let { put("orderId", it) }
                    put("department", t.department.name)
                    put("status", t.status.name)
                    t.assignedStaffId?.let { put("assignedStaffId", it) }
                    t.assignedStaffName?.let { put("assignedStaffName", it) }
                    put("aiSummary", t.aiSummary)
                    put("messages", msgsArr)
                    t.rating?.let { put("rating", it) }
                    put("ratingFeedback", t.ratingFeedback)
                    put("createdAtMillis", t.createdAtMillis)
                    put("updatedAtMillis", t.updatedAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_TICKETS_JSON, arr.toString()).apply()
    }

    companion object {
        private const val TAG = "SupportChatRepo"
        private const val PREFS_NAME = "quickkart_support_desk"
        private const val KEY_STAFF_JSON = "staff_roster_v1"
        private const val KEY_TICKETS_JSON = "support_tickets_v1"

        private val defaultStaffRoster = listOf(
            SupportStaffMember("staff_ravi", "Ravi Verma", SupportDepartment.ORDER_DELIVERY, "Delivery Desk Lead", true),
            SupportStaffMember("staff_priya", "Priya Singh", SupportDepartment.PAYMENT_REFUND, "Payments Specialist", true),
            SupportStaffMember("staff_amit", "Amit Kumar", SupportDepartment.COMPLAINT, "Quality & Escalations", true),
            SupportStaffMember("staff_neha", "Neha Joshi", SupportDepartment.GENERAL, "Customer Care Desk", true)
        )
    }
}
