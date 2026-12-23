package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.CloudOrderRecord
import com.example.data.remote.FirestoreOrderHistoryRepository
import com.example.model.OrderRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OrderHistoryUiState {
    data object Loading : OrderHistoryUiState
    data class Success(
        val orders: List<CloudOrderRecord>,
        val isRefreshing: Boolean = false,
        val lastSyncedMillis: Long = System.currentTimeMillis()
    ) : OrderHistoryUiState
    data class Error(val message: String) : OrderHistoryUiState
}

class OrderHistoryViewModel(
    private val repository: FirestoreOrderHistoryRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _lastSyncedMillis = MutableStateFlow(System.currentTimeMillis())
    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _manualRetryTick = MutableStateFlow(0)

    private val streamState: StateFlow<OrderHistoryUiState> =
        repository.observeOrderHistory(currentUserId)
            .map<List<CloudOrderRecord>, OrderHistoryUiState> { orders ->
                _lastSyncedMillis.value = System.currentTimeMillis()
                OrderHistoryUiState.Success(
                    orders = orders,
                    isRefreshing = false,
                    lastSyncedMillis = _lastSyncedMillis.value
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing cloud order history", rootError)
                emit(
                    OrderHistoryUiState.Error(
                        rootError.localizedMessage ?: "Failed to fetch order history from backend."
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = OrderHistoryUiState.Loading
            )

    private val _refetchedOrders = MutableStateFlow<List<CloudOrderRecord>?>(null)

    val uiState: StateFlow<OrderHistoryUiState> = combine(
        streamState,
        _isRefreshing,
        _lastSyncedMillis,
        _refetchedOrders,
        _manualRetryTick
    ) { stream, refreshing, syncedAt, refetched, _ ->
        when (stream) {
            is OrderHistoryUiState.Success -> stream.copy(
                isRefreshing = refreshing,
                lastSyncedMillis = syncedAt
            )
            is OrderHistoryUiState.Error -> {
                if (refetched != null) {
                    OrderHistoryUiState.Success(
                        orders = refetched,
                        isRefreshing = refreshing,
                        lastSyncedMillis = syncedAt
                    )
                } else {
                    stream
                }
            }
            OrderHistoryUiState.Loading -> {
                if (refetched != null) {
                    OrderHistoryUiState.Success(
                        orders = refetched,
                        isRefreshing = refreshing,
                        lastSyncedMillis = syncedAt
                    )
                } else {
                    OrderHistoryUiState.Loading
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = OrderHistoryUiState.Loading
    )

    fun refreshFromBackend() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _statusBannerMessage.value = null
            val result = repository.fetchOrderHistoryOnce(currentUserId)
            result.onSuccess { fetched ->
                _refetchedOrders.value = fetched
                _lastSyncedMillis.value = System.currentTimeMillis()
                _manualRetryTick.value++
                _statusBannerMessage.value = "Synced ${fetched.size} order(s) from backend"
            }.onFailure { error ->
                _statusBannerMessage.value = error.localizedMessage ?: "Could not refresh orders from backend"
            }
            _isRefreshing.value = false
        }
    }

    fun syncLocalPastOrders(localOrders: List<OrderRecord>) {
        if (localOrders.isEmpty() || _isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _statusBannerMessage.value = null
            val result = repository.syncMissingOrdersToCloud(localOrders)
            result.onSuccess { count ->
                _lastSyncedMillis.value = System.currentTimeMillis()
                _statusBannerMessage.value = if (count > 0) {
                    "Backed up $count past order(s) to Cloud Order History"
                } else {
                    "All past orders are already synced"
                }
            }.onFailure { error ->
                _statusBannerMessage.value = error.localizedMessage ?: "Failed to sync past orders to backend"
            }
            _isRefreshing.value = false
        }
    }

    fun dismissBannerMessage() {
        _statusBannerMessage.value = null
    }

    private companion object {
        const val TAG = "OrderHistoryVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
