package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiCartDoctorResult
import com.example.data.ai.AiCartRecommendation
import com.example.data.ai.AiCatalogMatcher
import com.example.data.ai.AiChatMessage
import com.example.data.ai.AiMatchedIngredient
import com.example.data.ai.AiMealKit
import com.example.data.ai.AiProductInsight
import com.example.data.ai.AiVisionMode
import com.example.data.ai.AiVisionScanResult
import com.example.data.ai.QuickKartAiService
import com.example.model.Brand
import com.example.model.CartItemDetailed
import com.example.model.Category
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.model.StoreConfig
import com.example.model.SupportDepartment
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface AiChefUiState {
    data object Idle : AiChefUiState
    data object Loading : AiChefUiState
    data class Success(val kit: AiMealKit) : AiChefUiState
    data class Error(val message: String) : AiChefUiState
}

sealed interface AiVisionUiState {
    data object Idle : AiVisionUiState
    data object Loading : AiVisionUiState
    data class Success(val result: AiVisionScanResult) : AiVisionUiState
    data class Error(val message: String) : AiVisionUiState
}

sealed interface AiCartDoctorUiState {
    data object Idle : AiCartDoctorUiState
    data object Loading : AiCartDoctorUiState
    data class Success(val result: AiCartDoctorResult) : AiCartDoctorUiState
    data class Error(val message: String) : AiCartDoctorUiState
}

sealed interface AiProductInsightUiState {
    data object Idle : AiProductInsightUiState
    data object Loading : AiProductInsightUiState
    data class Success(val productId: String, val insight: AiProductInsight) : AiProductInsightUiState
    data class Error(val productId: String, val message: String) : AiProductInsightUiState
}

class AiAssistantViewModel(
    private val aiService: QuickKartAiService = QuickKartAiService()
) : ViewModel() {

    private val _chefState = MutableStateFlow<AiChefUiState>(AiChefUiState.Idle)
    val chefState: StateFlow<AiChefUiState> = _chefState.asStateFlow()

    private val _visionState = MutableStateFlow<AiVisionUiState>(AiVisionUiState.Idle)
    val visionState: StateFlow<AiVisionUiState> = _visionState.asStateFlow()

    private val _cartDoctorState = MutableStateFlow<AiCartDoctorUiState>(AiCartDoctorUiState.Idle)
    val cartDoctorState: StateFlow<AiCartDoctorUiState> = _cartDoctorState.asStateFlow()

    private val _productInsightState = MutableStateFlow<AiProductInsightUiState>(AiProductInsightUiState.Idle)
    val productInsightState: StateFlow<AiProductInsightUiState> = _productInsightState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(
        listOf(
            AiChatMessage(
                id = "welcome",
                isUser = false,
                text = "Namaste! I'm Metl AI, your 10-minute smart kitchen concierge. Tell me what you're cooking, your budget, or paste any Hinglish list — I'll find real items right from the store."
            )
        )
    )
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val chatHistory = mutableListOf<Content>()
    private var lastAnalyzedCartSignature: String = ""

    fun generateMealKit(
        craving: String,
        servings: Int,
        diet: String,
        budgetInr: Int,
        products: List<Product>,
        brands: List<Brand>,
        categories: List<Category>
    ) {
        val cleaned = craving.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            _chefState.value = AiChefUiState.Loading
            try {
                val raw = aiService.generateMealKit(cleaned, servings, diet, budgetInr)
                val kit = withContext(Dispatchers.Default) {
                    val brandMap = brands.associateBy { it.id }
                    val catMap = categories.associateBy { it.id }
                    val usedIds = mutableSetOf<String>()
                    val matched = raw.ingredients.map { ing ->
                        val candidates = AiCatalogMatcher.matchQueryToProducts(
                            query = ing.searchQuery,
                            products = products,
                            brandsById = brandMap,
                            categoriesById = catMap,
                            excludeIds = usedIds,
                            limit = 3
                        )
                        val primary = candidates.firstOrNull()
                        if (primary != null) usedIds += primary.id
                        AiMatchedIngredient(
                            ingredientName = ing.displayName.ifBlank { ing.searchQuery },
                            neededQuantity = ing.neededQuantity,
                            reason = ing.reason,
                            isOptional = ing.isOptional,
                            matchedProduct = primary,
                            alternateProducts = candidates.drop(1)
                        )
                    }
                    AiMealKit(
                        recipeName = raw.recipeName,
                        tagline = raw.tagline,
                        cuisine = raw.cuisine,
                        prepTimeMinutes = raw.prepTimeMinutes,
                        cookTimeMinutes = raw.cookTimeMinutes,
                        servings = raw.servings,
                        caloriesPerServing = raw.caloriesPerServing,
                        proteinGrams = raw.proteinGrams,
                        difficulty = raw.difficulty,
                        estimatedBudgetInr = raw.estimatedBudgetInr,
                        chefTip = raw.chefTip,
                        ingredients = matched,
                        steps = raw.steps
                    )
                }
                _chefState.value = AiChefUiState.Success(kit)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Chef timed out", e)
                _chefState.value = AiChefUiState.Error("AI Chef took too long to respond. Please tap retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Chef failed", e)
                _chefState.value = AiChefUiState.Error(formatFriendlyError(e))
            }
        }
    }

    fun scanPhoto(
        bitmap: Bitmap,
        mode: AiVisionMode,
        note: String,
        products: List<Product>,
        brands: List<Brand>,
        categories: List<Category>
    ) {
        viewModelScope.launch {
            _visionState.value = AiVisionUiState.Loading
            try {
                val raw = aiService.scanImage(bitmap, mode, note.trim())
                val result = withContext(Dispatchers.Default) {
                    val brandMap = brands.associateBy { it.id }
                    val catMap = categories.associateBy { it.id }
                    val usedIds = mutableSetOf<String>()
                    val matched = raw.itemsToOrder.map { ing ->
                        val candidates = AiCatalogMatcher.matchQueryToProducts(
                            query = ing.searchQuery,
                            products = products,
                            brandsById = brandMap,
                            categoriesById = catMap,
                            excludeIds = usedIds,
                            limit = 3
                        )
                        val primary = candidates.firstOrNull()
                        if (primary != null) usedIds += primary.id
                        AiMatchedIngredient(
                            ingredientName = ing.displayName.ifBlank { ing.searchQuery },
                            neededQuantity = ing.neededQuantity,
                            reason = ing.reason,
                            isOptional = ing.isOptional,
                            matchedProduct = primary,
                            alternateProducts = candidates.drop(1)
                        )
                    }
                    AiVisionScanResult(
                        sceneTitle = raw.sceneTitle,
                        summary = raw.summary,
                        detectedItems = raw.detectedItems,
                        suggestedToOrder = matched,
                        mealIdea = raw.mealIdea
                    )
                }
                _visionState.value = AiVisionUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Vision scan timed out", e)
                _visionState.value = AiVisionUiState.Error("Image analysis timed out. Try a clearer photo or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Vision scan failed", e)
                _visionState.value = AiVisionUiState.Error(formatFriendlyError(e))
            }
        }
    }

    fun analyzeCart(
        cartItems: List<CartItemDetailed>,
        itemTotal: Double,
        freeDeliveryThreshold: Double,
        etaMinutes: Int,
        products: List<Product>,
        brands: List<Brand>,
        categories: List<Category>,
        forceRefresh: Boolean = false
    ) {
        if (cartItems.isEmpty()) {
            _cartDoctorState.value = AiCartDoctorUiState.Idle
            return
        }
        val sig = cartItems.sortedBy { it.product.id }
            .joinToString("|") { "${it.product.id}:${it.quantity}" }
        if (!forceRefresh && sig == lastAnalyzedCartSignature && _cartDoctorState.value is AiCartDoctorUiState.Success) {
            return
        }
        lastAnalyzedCartSignature = sig
        viewModelScope.launch {
            _cartDoctorState.value = AiCartDoctorUiState.Loading
            try {
                val raw = aiService.analyzeCart(cartItems, itemTotal, freeDeliveryThreshold, etaMinutes)
                val result = withContext(Dispatchers.Default) {
                    val brandMap = brands.associateBy { it.id }
                    val catMap = categories.associateBy { it.id }
                    val inCartIds = cartItems.map { it.product.id }.toMutableSet()
                    val mapped = raw.missingPairings.map { suggestion ->
                        val match = AiCatalogMatcher.matchQueryToProducts(
                            query = suggestion.searchQuery,
                            products = products,
                            brandsById = brandMap,
                            categoriesById = catMap,
                            excludeIds = inCartIds,
                            limit = 1
                        ).firstOrNull()
                        if (match != null) inCartIds += match.id
                        AiCartRecommendation(
                            query = suggestion.searchQuery,
                            reason = suggestion.reason,
                            tag = suggestion.tag,
                            matchedProduct = match
                        )
                    }
                    AiCartDoctorResult(
                        balanceScore = raw.balanceScore,
                        headline = raw.headline,
                        mealInspiration = raw.mealInspiration,
                        savingsTip = raw.savingsTip,
                        missingPairings = mapped,
                        smartWarnings = raw.smartWarnings
                    )
                }
                _cartDoctorState.value = AiCartDoctorUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Cart Doctor timed out", e)
                _cartDoctorState.value = AiCartDoctorUiState.Error("Cart Doctor timed out. Tap to retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Cart Doctor failed", e)
                _cartDoctorState.value = AiCartDoctorUiState.Error(formatFriendlyError(e))
            }
        }
    }

    fun loadProductInsight(
        product: Product,
        brandName: String,
        products: List<Product>,
        brands: List<Brand>,
        categories: List<Category>,
        forceRefresh: Boolean = false
    ) {
        val current = _productInsightState.value
        if (!forceRefresh && current is AiProductInsightUiState.Success && current.productId == product.id) {
            return
        }
        viewModelScope.launch {
            _productInsightState.value = AiProductInsightUiState.Loading
            try {
                val insight = aiService.generateProductInsight(product, brandName)
                val paired = withContext(Dispatchers.Default) {
                    val brandMap = brands.associateBy { it.id }
                    val catMap = categories.associateBy { it.id }
                    val exclude = mutableSetOf(product.id)
                    insight.pairingQueries.mapNotNull { q ->
                        val hit = AiCatalogMatcher.matchQueryToProducts(
                            query = q,
                            products = products,
                            brandsById = brandMap,
                            categoriesById = catMap,
                            excludeIds = exclude,
                            limit = 1
                        ).firstOrNull()
                        if (hit != null) exclude += hit.id
                        hit
                    }
                }
                _productInsightState.value = AiProductInsightUiState.Success(
                    productId = product.id,
                    insight = insight.copy(matchedPairings = paired)
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Product insight timed out", e)
                _productInsightState.value = AiProductInsightUiState.Error(
                    product.id,
                    "AI Insight timed out. Tap to retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Product insight failed", e)
                _productInsightState.value = AiProductInsightUiState.Error(
                    product.id,
                    formatFriendlyError(e)
                )
            }
        }
    }

    private var currentCustomerName: String = "there"

    fun syncCustomerName(name: String) {
        val first = name.trim().substringBefore(" ").ifBlank { return }
        if (first == currentCustomerName) return
        currentCustomerName = first
        _chatMessages.update { list ->
            if (list.size == 1 && list.first().id == "welcome") {
                listOf(
                    list.first().copy(
                        text = "Hi $first! Welcome back to Metl quick. I can help with your orders, payments, store details, shopping lists (scan, upload, or paste), or connect you directly to human support staff."
                    )
                )
            } else list
        }
    }

    fun buildConversationSummary(): String {
        val recentUserMsgs = _chatMessages.value
            .filter { it.isUser }
            .takeLast(3)
            .map { it.text.trim() }
            .filter { it.isNotEmpty() }
        return if (recentUserMsgs.isEmpty()) {
            "Customer requested direct assistance from a human support specialist."
        } else {
            "Recent customer query: " + recentUserMsgs.joinToString(" | ").take(520)
        }
    }

    fun addMatchedShoppingListMessage(
        rawListText: String,
        matchedProducts: List<Product>,
        unmatchedCount: Int
    ) {
        val userBubble = AiChatMessage(
            id = "u_list_${UUID.randomUUID()}",
            isUser = true,
            text = "Shopping List:\n${rawListText.trim()}"
        )
        val replyText = when {
            matchedProducts.isEmpty() ->
                "I couldn't find exact in-stock matches for that list. Try simpler item names (like \"atta 5kg, milk, tea\") or connect to our support staff."
            unmatchedCount > 0 ->
                "Found ${matchedProducts.size} matching items from your list ($unmatchedCount item(s) not matched). Tap + or use Add All below — your cart auto-sequences items by category!"
            else ->
                "Found all ${matchedProducts.size} items from your shopping list! Tap any item or add everything to your cart in one tap."
        }
        val aiBubble = AiChatMessage(
            id = "a_list_${UUID.randomUUID()}",
            isUser = false,
            text = replyText,
            recommendedProducts = matchedProducts
        )
        _chatMessages.update { it + userBubble + aiBubble }
    }

    fun sendChatMessage(
        userText: String,
        cartItems: List<CartItemDetailed>,
        products: List<Product>,
        brands: List<Brand>,
        categories: List<Category>,
        orders: List<OrderRecord> = emptyList(),
        storeConfig: StoreConfig = StoreConfig(),
        customerName: String = ""
    ) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isChatSending.value) return
        if (customerName.isNotBlank()) syncCustomerName(customerName)

        val userMsg = AiChatMessage(
            id = "u_${UUID.randomUUID()}",
            isUser = true,
            text = trimmed
        )
        val assistantMsgId = "a_${UUID.randomUUID()}"
        _chatMessages.update {
            it + userMsg + AiChatMessage(
                id = assistantMsgId,
                isUser = false,
                text = "",
                isStreaming = true
            )
        }
        _isChatSending.value = true

        val cartContext = if (cartItems.isEmpty()) {
            "Cart is empty"
        } else {
            cartItems.take(8).joinToString(", ") { "${it.product.name} x${it.quantity}" }
        }
        val latestOrder = orders.maxByOrNull { it.createdAtMillis }
        val supportContext = buildString {
            if (customerName.isNotBlank()) append("Customer=${customerName.trim()}. ")
            append("DeliveryETA=${storeConfig.etaMinutes}min, FreeDeliveryAbove=₹${storeConfig.freeDeliveryThreshold.toInt()}, BaseFee=₹${storeConfig.baseDeliveryFee.toInt()}. ")
            if (latestOrder != null) {
                append("LatestOrder=${latestOrder.id} status=${latestOrder.status.displayName} total=₹${latestOrder.grandTotal.toInt()} payment=${latestOrder.paymentMethodLabel}.")
            } else {
                append("No past orders yet.")
            }
        }
        val lower = trimmed.lowercase()
        val heuristicHandoff = when {
            listOf("human", "agent", "staff", "real person", "executive", "manager", "call me", "talk to someone")
                .any { it in lower } -> SupportDepartment.GENERAL
            listOf("refund", "double charge", "money deducted", "payment fail", "upi fail")
                .any { it in lower } -> SupportDepartment.PAYMENT_REFUND
            listOf("damaged", "broken", "expired", "wrong item", "missing item", "rotten", "complaint")
                .any { it in lower } -> SupportDepartment.COMPLAINT
            listOf("order late", "not delivered", "cancel order", "delivery delay")
                .any { it in lower } -> SupportDepartment.ORDER_DELIVERY
            else -> null
        }

        viewModelScope.launch {
            try {
                val reply = aiService.streamConciergeReply(
                    history = chatHistory.toList(),
                    userMessage = trimmed,
                    cartContext = cartContext,
                    supportContext = supportContext
                ) { partial ->
                    val displayPartial = AiCatalogMatcher.stripProductMarkers(partial)
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = displayPartial, isStreaming = true)
                            } else msg
                        }
                    }
                }
                if (reply.isNotBlank()) {
                    chatHistory.add(content("user") { text(trimmed) })
                    chatHistory.add(content("model") { text(reply) })
                    while (chatHistory.size > 16) {
                        chatHistory.removeAt(0)
                    }
                    val matchedProducts = withContext(Dispatchers.Default) {
                        val brandMap = brands.associateBy { it.id }
                        val catMap = categories.associateBy { it.id }
                        AiCatalogMatcher.extractChatProductMatches(reply, products, brandMap, catMap)
                    }
                    val detectedDept = AiCatalogMatcher.extractHandoffDepartment(reply) ?: heuristicHandoff
                    val cleanReply = AiCatalogMatcher.stripProductMarkers(reply)
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(
                                    text = cleanReply,
                                    recommendedProducts = matchedProducts,
                                    isStreaming = false,
                                    shouldOfferHumanHandoff = detectedDept != null,
                                    suggestedDepartment = detectedDept
                                )
                            } else msg
                        }
                    }
                } else {
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(
                                    text = "Received an empty response. Please try asking again.",
                                    isStreaming = false,
                                    isError = true
                                )
                            } else msg
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Concierge chat timed out", e)
                _chatMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == assistantMsgId) {
                            msg.copy(
                                text = "Metl AI took too long to answer. Please try again.",
                                isStreaming = false,
                                isError = true
                            )
                        } else msg
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Concierge chat failed", e)
                val msgText = formatFriendlyError(e)
                _chatMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == assistantMsgId) {
                            msg.copy(text = msgText, isStreaming = false, isError = true)
                        } else msg
                    }
                }
            } finally {
                _isChatSending.value = false
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        val greet = if (currentCustomerName == "there") "Hi there!" else "Hi $currentCustomerName!"
        _chatMessages.value = listOf(
            AiChatMessage(
                id = "welcome_${UUID.randomUUID()}",
                isUser = false,
                text = "$greet Fresh chat started — ask about orders, payments, recipes, attach a shopping list, or connect with human support anytime."
            )
        )
    }

    fun resetVision() {
        _visionState.value = AiVisionUiState.Idle
    }

    private fun formatFriendlyError(e: Exception): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        return if (raw.isNotBlank()) raw else "Could not reach Metl AI right now. Check your connection and try again."
    }

    private companion object {
        const val TAG = "AiAssistantVM"
    }
}
