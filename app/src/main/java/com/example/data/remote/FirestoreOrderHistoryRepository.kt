package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.util.FormatUtils
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudOrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val status: String = OrderStatus.PLACED.name,
    val totalAmount: Double = 0.0,
    val itemTotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val totalSavings: Double = 0.0,
    val itemCount: Long = 1L,
    val totalUnits: Long = 1L,
    val itemsSummary: String = "",
    val itemLabels: List<String> = emptyList(),
    val deliverySlotLabel: String = "",
    val paymentMethodLabel: String = "",
    val addressSnapshot: String = "",
    val orderDateMillis: Long = 0L,
    val rating: Long? = null,
    val ratingFeedback: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedStatus(): OrderStatus =
        OrderStatus.entries.firstOrNull { it.name == status } ?: OrderStatus.PLACED

    fun effectiveDateMillis(): Long =
        if (orderDateMillis > 0L) {
            orderDateMillis
        } else {
            (createdAt ?: updatedAt ?: Timestamp.now()).toDate().time
        }
}

class FirestoreOrderHistoryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "User must be signed in with Google before accessing Cloud Order History."
        }
        return uid
    }

    /**
     * Real-time stream of a user's past orders ordered newest first from /users/{userId}/orders.
     */
    fun observeOrderHistory(userId: String): Flow<List<CloudOrderRecord>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required." }
        val path = "users/$userId/orders"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("orders")
                .orderBy("orderDateMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudOrderRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.effectiveDateMillis() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Explicit one-shot fetch of past orders from Firestore backend.
     */
    suspend fun fetchOrderHistoryOnce(userId: String): Result<List<CloudOrderRecord>> {
        val path = "users/$userId/orders"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch for order history fetch." }
            val snapshot = db.collection("users")
                .document(uid)
                .collection("orders")
                .orderBy("orderDateMillis", Query.Direction.DESCENDING)
                .get()
                .await()
            val orders = snapshot.toObjects(
                CloudOrderRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedByDescending { it.effectiveDateMillis() }
            Result.success(orders)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    /**
     * Persists a placed or historical OrderRecord to /users/{uid}/orders/{orderId}.
     */
    suspend fun saveOrderToCloud(order: OrderRecord): Result<Unit> {
        val safeDocId = sanitizeOrderDocId(order.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/$safeDocId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users")
                .document(uid)
                .collection("orders")
                .document(safeDocId)
            docPath = docRef.path

            val payload = buildCreateOrderPayload(uid, order)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Syncs local past orders that are not yet stored in Firestore into /users/{uid}/orders.
     */
    suspend fun syncMissingOrdersToCloud(localOrders: List<OrderRecord>): Result<Int> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/orders"
        return try {
            val verifiedUid = requireUserId()
            val colRef = db.collection("users").document(verifiedUid).collection("orders")
            val existingIds = colRef.get().await().documents.map { it.id }.toSet()
            var uploaded = 0
            for (order in localOrders) {
                val docId = sanitizeOrderDocId(order.id)
                if (docId !in existingIds) {
                    val payload = buildCreateOrderPayload(verifiedUid, order)
                    colRef.document(docId).set(payload).await()
                    uploaded++
                }
            }
            Result.success(uploaded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Partial update for an active order's status in Firestore.
     */
    suspend fun updateCloudOrderStatus(orderId: String, status: OrderStatus): Result<Unit> {
        val safeDocId = sanitizeOrderDocId(orderId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/$safeDocId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("orders").document(safeDocId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Partial update for rating a delivered order in Firestore.
     */
    suspend fun rateCloudOrder(orderId: String, rating: Int, feedback: String): Result<Unit> {
        val safeDocId = sanitizeOrderDocId(orderId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/$safeDocId"
        return try {
            val uid = requireUserId()
            val boundedRating = rating.coerceIn(1, 5)
            val boundedFeedback = feedback.trim().take(500)
            val docRef = db.collection("users").document(uid).collection("orders").document(safeDocId)
            docPath = docRef.path
            val payload = mapOf(
                "rating" to boundedRating,
                "ratingFeedback" to boundedFeedback,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        fun sanitizeOrderDocId(rawId: String): String {
            val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            return cleaned.ifBlank { "order_${System.currentTimeMillis()}" }
        }

        fun buildItemsSummary(order: OrderRecord): String {
            if (order.items.isEmpty()) return "1 grocery item"
            val firstTwo = order.items.take(2).joinToString(", ") { line ->
                "${line.productName} ×${line.quantity}"
            }
            val remaining = order.items.size - 2
            val raw = if (remaining > 0) "$firstTwo + $remaining more" else firstTwo
            return raw.take(500).ifBlank { "Grocery order" }
        }

        fun buildItemLabels(order: OrderRecord): List<String> {
            val labels = order.items.take(50).map { line ->
                val lineTotal = FormatUtils.inrExact(line.unitPrice * line.quantity)
                "${line.productName} (${line.variantLabel} ×${line.quantity}) — $lineTotal".take(200)
            }
            return labels.ifEmpty { listOf("Grocery items") }
        }

        fun buildCreateOrderPayload(userId: String, order: OrderRecord): Map<String, Any> {
            val totalUnits = order.items.sumOf { it.quantity }.coerceIn(1, 5000)
            val itemCount = order.items.size.coerceIn(1, 500)
            val rawMap = mutableMapOf<String, Any?>(
                "userId" to userId.take(128),
                "orderNumber" to order.id.ifBlank { "QK-ORDER" }.take(64),
                "status" to order.status.name,
                "totalAmount" to order.grandTotal.coerceIn(0.0, 10_000_000.0),
                "itemTotal" to order.itemTotal.coerceIn(0.0, 10_000_000.0),
                "deliveryFee" to order.deliveryFee.coerceIn(0.0, 100_000.0),
                "totalSavings" to order.totalSavings.coerceIn(0.0, 10_000_000.0),
                "itemCount" to itemCount,
                "totalUnits" to totalUnits,
                "itemsSummary" to buildItemsSummary(order),
                "itemLabels" to buildItemLabels(order),
                "deliverySlotLabel" to order.deliverySlotLabel.ifBlank { "Express 10-Min" }.take(160),
                "paymentMethodLabel" to order.paymentMethodLabel.ifBlank { "Digital Payment" }.take(160),
                "addressSnapshot" to order.addressSnapshot.ifBlank { "Saved Delivery Address" }.take(400),
                "orderDateMillis" to order.createdAtMillis.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            order.rating?.let { rawMap["rating"] = it.coerceIn(1, 5) }
            if (order.ratingFeedback.isNotBlank()) {
                rawMap["ratingFeedback"] = order.ratingFeedback.trim().take(500)
            }
            @Suppress("UNCHECKED_CAST")
            return rawMap.filterValues { it != null } as Map<String, Any>
        }
    }
}
