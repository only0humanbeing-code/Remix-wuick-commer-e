package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.remote.CloudOrderRecord
import com.example.data.remote.FirestoreOrderHistoryRepository
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.data.remote.onGoogleSignInClicked
import com.example.data.remote.signOutGoogle
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickGreenOnContainer
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.ui.theme.QuickSurfaceVariant
import com.example.util.FormatUtils
import com.example.viewmodel.OrderHistoryUiState
import com.example.viewmodel.OrderHistoryViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Auth-gated Order History component that fetches and displays a user's past orders
 * from Cloud Firestore (/users/{uid}/orders), showing date, total amount, and summary of items.
 */
@Composable
fun OrderHistoryComponent(
    localOrders: List<OrderRecord>,
    onOpenOrderDetail: (String) -> Unit,
    onReorderLocalOrder: (OrderRecord) -> Unit,
    onBrowseGroceries: () -> Unit,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    onViewFullHistoryClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isFirebaseReady = remember(context) {
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
    }

    if (!isFirebaseReady) {
        OrderHistorySignInCard(
            isLoading = false,
            errorMessage = null,
            onSignInClick = {},
            compactMode = compactMode,
            modifier = modifier
        )
        return
    }

    val firebaseAuth = remember(context) {
        runCatching { Firebase.auth }.getOrNull()
    }
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    if (firebaseAuth == null || credentialManager == null) {
        OrderHistorySignInCard(
            isLoading = false,
            errorMessage = "Cloud order sync requires Google Play Services on this device.",
            onSignInClick = {},
            compactMode = compactMode,
            modifier = modifier
        )
        return
    }

    val currentUser by firebaseAuth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (firebaseAuth.currentUser == null) {
            runCatching {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = { authError = null },
                    onUnauthenticated = {},
                    scope = scope
                )
            }
        }
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        OrderHistorySignInCard(
            isLoading = isSigningIn,
            errorMessage = authError,
            onSignInClick = {
                isSigningIn = true
                authError = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isSigningIn = false
                        authError = null
                    },
                    onAuthError = { msg ->
                        isSigningIn = false
                        authError = msg
                    },
                    scope = scope,
                    onAuthCancelled = {
                        isSigningIn = false
                    }
                )
            },
            compactMode = compactMode,
            modifier = modifier
        )
    } else {
        val uid = signedInUser.uid
        val firestoreInstance = remember(context) {
            runCatching {
                val databaseId = context.getString(R.string.firestore_database_id).trim()
                if (databaseId.isNotEmpty()) {
                    FirebaseFirestore.getInstance(databaseId)
                } else {
                    null
                }
            }.getOrNull()
        }
        if (firestoreInstance == null) {
            OrderHistorySignInCard(
                isLoading = false,
                errorMessage = "Cloud order database is temporarily unavailable on this device.",
                onSignInClick = {},
                compactMode = compactMode,
                modifier = modifier
            )
            return
        }
        // Key composition & ViewModel strictly by authenticated UID so account switches tear down old listeners
        key(uid) {
            val historyViewModel: OrderHistoryViewModel = viewModel(
                key = "order_history_$uid",
                factory = viewModelFactory {
                    initializer {
                        OrderHistoryViewModel(
                            repository = FirestoreOrderHistoryRepository(firestoreInstance),
                            currentUserId = uid
                        )
                    }
                }
            )

            AuthenticatedOrderHistoryContent(
                viewModel = historyViewModel,
                userDisplayName = signedInUser.displayName?.takeIf { it.isNotBlank() }
                    ?: signedInUser.email?.substringBefore("@")
                    ?: "Metl quick Member",
                userEmail = signedInUser.email.orEmpty(),
                localOrders = localOrders,
                onOpenOrderDetail = onOpenOrderDetail,
                onReorderLocalOrder = onReorderLocalOrder,
                onBrowseGroceries = onBrowseGroceries,
                onSignOutClick = {
                    signOutGoogle(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                },
                compactMode = compactMode,
                onViewFullHistoryClick = onViewFullHistoryClick,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun OrderHistorySignInCard(
    isLoading: Boolean,
    errorMessage: String?,
    onSignInClick: () -> Unit,
    compactMode: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(if (!compactMode) Modifier.padding(14.dp) else Modifier)
            .testTag("order_history_signin_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(QuickGreenDark, QuickGreen)))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Order History",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Order History",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Cloud-backed receipts, dates, totals & item summaries",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sign in with Google to fetch and sync your past orders securely from the Metl quick backend.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = QuickSlateSecondary,
                    textAlign = TextAlign.Center
                )

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = QuickRedContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = onSignInClick,
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("order_history_google_signin_btn")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Signing in...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Sign in with Google",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedOrderHistoryContent(
    viewModel: OrderHistoryViewModel,
    userDisplayName: String,
    userEmail: String,
    localOrders: List<OrderRecord>,
    onOpenOrderDetail: (String) -> Unit,
    onReorderLocalOrder: (OrderRecord) -> Unit,
    onBrowseGroceries: () -> Unit,
    onSignOutClick: () -> Unit,
    compactMode: Boolean,
    onViewFullHistoryClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val localById = remember(localOrders) { localOrders.associateBy { it.id } }

    if (compactMode) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .testTag("order_history_compact_section"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OrderHistoryHeaderCard(
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                isRefreshing = (uiState as? OrderHistoryUiState.Success)?.isRefreshing == true,
                orderCount = (uiState as? OrderHistoryUiState.Success)?.orders?.size ?: 0,
                totalSpent = (uiState as? OrderHistoryUiState.Success)?.orders
                    ?.filter { it.parsedStatus() != OrderStatus.CANCELLED }
                    ?.sumOf { it.totalAmount } ?: 0.0,
                onRefreshClick = viewModel::refreshFromBackend,
                onSignOutClick = onSignOutClick
            )

            val activeBanner = bannerMessage
            if (!activeBanner.isNullOrBlank()) {
                SyncNoticePill(message = activeBanner, onDismiss = viewModel::dismissBannerMessage)
            }

            when (val state = uiState) {
                OrderHistoryUiState.Loading -> OrderHistoryLoadingCard()
                is OrderHistoryUiState.Error -> OrderHistoryErrorCard(
                    message = state.message,
                    onRetry = viewModel::refreshFromBackend
                )
                is OrderHistoryUiState.Success -> {
                    if (state.orders.isEmpty()) {
                        OrderHistoryEmptyCard(
                            localOrderCount = localOrders.size,
                            isSyncing = state.isRefreshing,
                            onSyncLocalOrders = { viewModel.syncLocalPastOrders(localOrders) },
                            onBrowseGroceries = onBrowseGroceries
                        )
                    } else {
                        state.orders.take(3).forEach { cloudOrder ->
                            val matchedLocal = localById[cloudOrder.orderNumber]
                            OrderHistoryItemCard(
                                order = cloudOrder,
                                onOpenDetails = matchedLocal?.let { { onOpenOrderDetail(it.id) } },
                                onReorder = matchedLocal?.let { { onReorderLocalOrder(it) } }
                            )
                        }
                        if (onViewFullHistoryClick != null) {
                            OutlinedButton(
                                onClick = onViewFullHistoryClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, QuickGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("order_history_view_all_btn")
                            ) {
                                Text(
                                    text = "View All Order History (${state.orders.size})",
                                    color = QuickGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = QuickGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .testTag("order_history_list"),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "history_header") {
                OrderHistoryHeaderCard(
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    isRefreshing = (uiState as? OrderHistoryUiState.Success)?.isRefreshing == true,
                    orderCount = (uiState as? OrderHistoryUiState.Success)?.orders?.size ?: 0,
                    totalSpent = (uiState as? OrderHistoryUiState.Success)?.orders
                        ?.filter { it.parsedStatus() != OrderStatus.CANCELLED }
                        ?.sumOf { it.totalAmount } ?: 0.0,
                    onRefreshClick = viewModel::refreshFromBackend,
                    onSignOutClick = onSignOutClick
                )
            }

            val activeBanner = bannerMessage
            if (!activeBanner.isNullOrBlank()) {
                item(key = "history_banner") {
                    SyncNoticePill(
                        message = activeBanner,
                        onDismiss = viewModel::dismissBannerMessage
                    )
                }
            }

            when (val state = uiState) {
                OrderHistoryUiState.Loading -> {
                    item(key = "history_loading") {
                        OrderHistoryLoadingCard()
                    }
                }

                is OrderHistoryUiState.Error -> {
                    item(key = "history_error") {
                        OrderHistoryErrorCard(
                            message = state.message,
                            onRetry = viewModel::refreshFromBackend
                        )
                    }
                }

                is OrderHistoryUiState.Success -> {
                    val cloudOrderNumbers = state.orders.map { it.orderNumber }.toSet()
                    val unsyncedLocalCount = localOrders.count { it.id !in cloudOrderNumbers }

                    if (state.orders.isEmpty()) {
                        item(key = "history_empty") {
                            OrderHistoryEmptyCard(
                                localOrderCount = localOrders.size,
                                isSyncing = state.isRefreshing,
                                onSyncLocalOrders = { viewModel.syncLocalPastOrders(localOrders) },
                                onBrowseGroceries = onBrowseGroceries
                            )
                        }
                    } else {
                        if (unsyncedLocalCount > 0) {
                            item(key = "history_sync_prompt") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = QuickGreenContainer,
                                    border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$unsyncedLocalCount past order(s) ready to back up",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = QuickGreenOnContainer,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = { viewModel.syncLocalPastOrders(localOrders) },
                                            enabled = !state.isRefreshing,
                                            modifier = Modifier.testTag("order_history_sync_local_btn")
                                        ) {
                                            Text(
                                                text = "Sync Now",
                                                color = QuickGreenDark,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(
                            items = state.orders,
                            key = { it.id.ifBlank { "${it.orderNumber}_${it.orderDateMillis}" } }
                        ) { cloudOrder ->
                            val matchedLocal = localById[cloudOrder.orderNumber]
                            OrderHistoryItemCard(
                                order = cloudOrder,
                                onOpenDetails = matchedLocal?.let { { onOpenOrderDetail(it.id) } },
                                onReorder = matchedLocal?.let { { onReorderLocalOrder(it) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryHeaderCard(
    userDisplayName: String,
    userEmail: String,
    isRefreshing: Boolean,
    orderCount: Int,
    totalSpent: Double,
    onRefreshClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_history_header_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(QuickGreenDark, QuickGreen)))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = "Connected to backend",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Order History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (userEmail.isNotBlank()) userEmail else userDisplayName,
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefreshClick,
                            enabled = !isRefreshing,
                            modifier = Modifier.testTag("order_history_refresh_btn")
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh order history",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier.testTag("order_history_sign_out_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign out of cloud order history",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PAST ORDERS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickMuted
                    )
                    Text(
                        text = "$orderCount order(s)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TOTAL SPENT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickMuted
                    )
                    Text(
                        text = FormatUtils.inrExact(totalSpent),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickGreenDark
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryItemCard(
    order: CloudOrderRecord,
    onOpenDetails: (() -> Unit)?,
    onReorder: (() -> Unit)?
) {
    var expanded by remember(order.id) { mutableStateOf(false) }
    val status = order.parsedStatus()
    val formattedDate = remember(order.orderDateMillis, order.createdAt) {
        FormatUtils.formatDateTime(order.effectiveDateMillis())
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onOpenDetails != null) {
                    Modifier.clickable(onClick = onOpenDetails)
                } else {
                    Modifier
                }
            )
            .testTag("order_history_card_${order.orderNumber}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: Order Number + Date & Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Order #${order.orderNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Order date",
                            tint = QuickMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OrderStatusPill(status = status)
            }

            // Row 2: Total Amount + Savings + Item Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = FormatUtils.inrExact(order.totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate
                    )
                    if (order.totalSavings > 0.0 && status != OrderStatus.CANCELLED) {
                        Surface(
                            color = QuickGreenContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Saved ${FormatUtils.inr(order.totalSavings)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickGreenOnContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${order.itemCount} item(s) • ${order.totalUnits} qty",
                    style = MaterialTheme.typography.labelMedium,
                    color = QuickSlateSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Row 3: Summary of Items Ordered (expandable for full line breakdown)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = QuickSurfaceVariant,
                border = BorderStroke(1.dp, QuickOutline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = order.itemLabels.isNotEmpty()) { expanded = !expanded }
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = null,
                                tint = QuickGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Items Ordered",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = QuickSlate
                            )
                        }
                        if (order.itemLabels.isNotEmpty()) {
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (expanded) "Hide item breakdown" else "Show item breakdown",
                                tint = QuickMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = order.itemsSummary.ifBlank { order.itemLabels.joinToString(", ") },
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickSlateSecondary,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    AnimatedVisibility(visible = expanded && order.itemLabels.isNotEmpty()) {
                        Column(
                            modifier = Modifier.padding(top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HorizontalDivider(color = QuickOutline)
                            Spacer(Modifier.height(2.dp))
                            order.itemLabels.forEach { lineLabel ->
                                Text(
                                    text = "• $lineLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QuickSlate
                                )
                            }
                        }
                    }
                }
            }

            // Metadata Footer
            Text(
                text = "${order.paymentMethodLabel} • ${order.deliverySlotLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = QuickMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Action Buttons (when linked to local order details/reorder)
            if (onOpenDetails != null || onReorder != null) {
                HorizontalDivider(color = QuickOutline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onOpenDetails != null) {
                        OutlinedButton(
                            onClick = onOpenDetails,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, QuickOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = QuickSlate,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Receipt", color = QuickSlate, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onReorder != null) {
                        Button(
                            onClick = onReorder,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Reorder", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncNoticePill(
    message: String,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = QuickGreenContainer,
        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = QuickGreenOnContainer,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun OrderHistoryLoadingCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(
                color = QuickGreen,
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp
            )
            Text(
                text = "Fetching past orders from backend...",
                style = MaterialTheme.typography.bodyMedium,
                color = QuickSlateSecondary
            )
        }
    }
}

@Composable
private fun OrderHistoryErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = QuickRedContainer,
        border = BorderStroke(1.dp, QuickRed.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = QuickRed,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = QuickSlate,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = QuickRed),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Retry Fetch", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OrderHistoryEmptyCard(
    localOrderCount: Int,
    isSyncing: Boolean,
    onSyncLocalOrders: () -> Unit,
    onBrowseGroceries: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = QuickGreenContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = "No Cloud Order History Yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = QuickSlate
            )
            Text(
                text = "Orders you place while signed in are automatically saved here with dates, totals, and item summaries.",
                style = MaterialTheme.typography.bodySmall,
                color = QuickMuted,
                textAlign = TextAlign.Center
            )
            if (localOrderCount > 0) {
                Button(
                    onClick = onSyncLocalOrders,
                    enabled = !isSyncing,
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("order_history_sync_existing_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudSync,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSyncing) "Syncing..." else "Sync $localOrderCount Past Order(s) to Cloud",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            OutlinedButton(
                onClick = onBrowseGroceries,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, QuickOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Browse Groceries", color = QuickSlate, fontWeight = FontWeight.Bold)
            }
        }
    }
}
