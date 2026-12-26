package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.CartItemDetailed
import com.example.model.Product
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max

private const val TAG = "QuickKartAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class RawMealKitResponse(
    val recipeName: String,
    val tagline: String,
    val cuisine: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val proteinGrams: Int,
    val difficulty: String,
    val estimatedBudgetInr: Int,
    val chefTip: String,
    val ingredients: List<RawIngredient>,
    val steps: List<String>
)

data class RawIngredient(
    val searchQuery: String,
    val displayName: String,
    val neededQuantity: String,
    val reason: String,
    val isOptional: Boolean
)

data class RawVisionResponse(
    val sceneTitle: String,
    val summary: String,
    val detectedItems: List<String>,
    val itemsToOrder: List<RawIngredient>,
    val mealIdea: String
)

data class RawCartDoctorResponse(
    val balanceScore: Int,
    val headline: String,
    val mealInspiration: String,
    val savingsTip: String,
    val missingPairings: List<RawCartSuggestion>,
    val smartWarnings: List<String>
)

data class RawCartSuggestion(
    val searchQuery: String,
    val reason: String,
    val tag: String
)

class QuickKartAiService {

    // --- Schemas (Schema.obj strictly) ---

    private val ingredientSchema = Schema.obj(
        properties = mapOf(
            "searchQuery" to Schema.string(description = "Short 1-2 word Indian grocery search term matching a store catalog e.g. 'atta', 'paneer', 'ghee', 'basmati rice', 'biscuits', 'mustard oil'"),
            "displayName" to Schema.string(description = "Human-friendly ingredient name"),
            "neededQuantity" to Schema.string(description = "Practical quantity needed e.g. '250 g' or '1 tbsp'"),
            "reason" to Schema.string(description = "Short phrase on why it is needed"),
            "isOptional" to Schema.boolean(description = "True if garnish/optional")
        ),
        optionalProperties = listOf("isOptional")
    )

    private val mealKitSchema = Schema.obj(
        properties = mapOf(
            "recipeName" to Schema.string(description = "Appetizing dish title"),
            "tagline" to Schema.string(description = "Short punchy subtitle under 10 words"),
            "cuisine" to Schema.string(description = "Cuisine style e.g. North Indian, South Indian, Quick Fusion"),
            "prepTimeMinutes" to Schema.integer(description = "Prep time in minutes"),
            "cookTimeMinutes" to Schema.integer(description = "Cooking time in minutes"),
            "servings" to Schema.integer(description = "Number of servings"),
            "caloriesPerServing" to Schema.integer(description = "Estimated calories per serving"),
            "proteinGrams" to Schema.integer(description = "Estimated protein grams per serving"),
            "difficulty" to Schema.enumeration(listOf("Easy", "Medium", "Chef")),
            "estimatedBudgetInr" to Schema.integer(description = "Rough cost in INR for ingredients"),
            "chefTip" to Schema.string(description = "One genuinely helpful cooking hack"),
            "ingredients" to Schema.array(items = ingredientSchema, description = "6 to 10 grocery ingredients"),
            "steps" to Schema.array(items = Schema.string(), description = "5 to 7 concise sequential cooking steps")
        )
    )

    private val visionSchema = Schema.obj(
        properties = mapOf(
            "sceneTitle" to Schema.string(description = "Short title of what is in the photo"),
            "summary" to Schema.string(description = "Concise 1-2 sentence analysis"),
            "detectedItems" to Schema.array(items = Schema.string(), description = "Items visibly spotted in the photo"),
            "itemsToOrder" to Schema.array(items = ingredientSchema, description = "Up to 10 grocery items to add to cart"),
            "mealIdea" to Schema.string(description = "One quick meal or restock tip based on the photo")
        )
    )

    private val cartDoctorSchema = Schema.obj(
        properties = mapOf(
            "balanceScore" to Schema.integer(description = "Basket balance & smartness score from 0 to 100"),
            "headline" to Schema.string(description = "Punchy 5-8 word verdict on the current basket"),
            "mealInspiration" to Schema.string(description = "One creative meal or snack you can make with the current basket"),
            "savingsTip" to Schema.string(description = "Actionable tip on free delivery threshold, bulk value, or smart combo"),
            "missingPairings" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "searchQuery" to Schema.string(description = "1-2 word Indian grocery search term to add"),
                        "reason" to Schema.string(description = "Why this complements the current basket"),
                        "tag" to Schema.enumeration(listOf("Pairing", "Essential", "Protein Boost", "Savings"))
                    )
                ),
                description = "Up to 4 smart missing items"
            ),
            "smartWarnings" to Schema.array(items = Schema.string(), description = "0 to 2 friendly nutrition/balance notes")
        )
    )

    private val productInsightSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short benefit headline under 9 words"),
            "healthNote" to Schema.string(description = "1-2 line honest nutrition or quality highlight"),
            "storageHack" to Schema.string(description = "1 practical Indian kitchen storage tip"),
            "bestPairing" to Schema.string(description = "Best everyday food pairing"),
            "quickRecipeTitle" to Schema.string(description = "Creative 10-min snack or meal title using this item"),
            "quickRecipeLine" to Schema.string(description = "1-2 sentence quick method"),
            "pairingQueries" to Schema.array(items = Schema.string(), description = "2 to 3 short 1-2 word grocery search terms that pair with this product")
        )
    )

    // --- Lazy Models with Split Timeout Failover ---

    private fun structuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        systemText: String,
        maxTokens: Int = 4096
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
        systemInstruction = content { text(systemText) }
    )

    private val mealKitSystem =
        "You are Metl Chef, an expert Indian quick-commerce meal planner. Always return practical recipes using everyday Indian grocery items available in a 10-minute supermarket. Keep searchQuery short (1-2 simple words like 'atta', 'dal', 'ghee', 'oil', 'paneer', 'tea', 'masala', 'biscuits', 'noodles', 'sauce') so store catalog search matches accurately."

    private val primaryMealKitModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, mealKitSchema, mealKitSystem, maxTokens = 8192)
    }
    private val fallbackMealKitModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, mealKitSchema, mealKitSystem, maxTokens = 8192)
    }

    private val visionSystem =
        "You are Metl Lens, an expert multimodal grocery scanner for an Indian 10-minute delivery app. Read photos of fridges, pantries, dishes, or handwritten Hindi/English/Hinglish shopping slips with high precision. Output short 1-2 word searchQuery values so our store catalog finds exact SKUs."

    private val primaryVisionModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, visionSchema, visionSystem, maxTokens = 8192)
    }
    private val fallbackVisionModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, visionSchema, visionSystem, maxTokens = 8192)
    }

    private val cartDoctorSystem =
        "You are Metl Cart Doctor, a sharp Indian nutritionist and smart-savings assistant. Analyze the shopper's live cart, score balance 0-100, suggest missing kitchen pairings with short 1-2 word searchQuery strings, and keep copy crisp, warm, and genuinely useful."

    private val primaryCartDoctorModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, cartDoctorSchema, cartDoctorSystem, maxTokens = 4096)
    }
    private val fallbackCartDoctorModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, cartDoctorSchema, cartDoctorSystem, maxTokens = 4096)
    }

    private val productInsightSystem =
        "You are a concise Indian grocery & nutrition specialist. Give practical, authentic insights tailored to the exact product and brand. Keep each line crisp and scannable."

    private val primaryProductInsightModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, productInsightSchema, productInsightSystem, maxTokens = 4096)
    }
    private val fallbackProductInsightModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, productInsightSchema, productInsightSystem, maxTokens = 4096)
    }

    private val conciergeSystem = """
        You are Metl AI, the ultra-smart, friendly shopping & customer-support concierge inside Metl quick.
        You understand English and Hinglish effortlessly (e.g. atta, dal, doodh, tel, cheeni, chai, nashta, tiffin, refund, order late).
        You help with:
        1) Finding products, meal ideas, budgets, and shopping lists.
        2) Customer support using the provided [Store & Order Context]: order tracking, delivery ETA, free delivery threshold, payment modes (UPI, Cards, Razorpay, Wallet, COD), and general store policies.
        Keep responses crisp, well-structured, practical, and warm (under 140 words unless asked for a detailed plan).
        Whenever you recommend a concrete grocery item that can be bought in the app, wrap its short searchable product name in double brackets like [[Fortune Chakki Atta]] or [[Haldiram Bhujia]] (up to 4 items per reply) so the app turns them into instant Add-to-Cart cards!
        Whenever the customer asks to talk to a human/staff/agent, reports a damaged/missing/wrong item, asks for a refund/cancellation override, or has a complaint/payment failure that AI cannot fix directly, apologize warmly and append one exact marker at the very end:
        [[HANDOFF:ORDER_DELIVERY]] or [[HANDOFF:PAYMENT_REFUND]] or [[HANDOFF:COMPLAINT]] or [[HANDOFF:GENERAL]].
        Never invent fake discounts, fake refunds, or claim an item is guaranteed in stock unless confirmed in context.
    """.trimIndent()

    private val primaryConciergeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content { text(conciergeSystem) }
        )
    }

    private val fallbackConciergeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content { text(conciergeSystem) }
        )
    }

    // --- Failover Engine ---

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    // --- 1. AI Chef & One-Tap Meal Kit ---

    suspend fun generateMealKit(
        craving: String,
        servings: Int,
        diet: String,
        budgetInr: Int
    ): RawMealKitResponse {
        val prompt = buildString {
            appendLine("Create a complete quick-commerce meal kit recipe:")
            appendLine("- Request/Craving: $craving")
            appendLine("- Servings: $servings")
            appendLine("- Diet preference: $diet")
            appendLine("- Target grocery budget: approx ₹$budgetInr")
            appendLine("Prioritize ingredients commonly stocked in Indian grocery & FMCG stores.")
        }
        val jsonText = runWithFallback(primaryMealKitModel, fallbackMealKitModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        check(jsonText.isNotBlank()) { "AI Chef returned an empty response. Please try again." }
        return parseMealKitJson(jsonText, servings)
    }

    private fun parseMealKitJson(raw: String, fallbackServings: Int): RawMealKitResponse {
        val obj = JSONObject(raw)
        val ingredientsArr = obj.optJSONArray("ingredients")
        val ingredients = buildList {
            if (ingredientsArr != null) {
                for (i in 0 until ingredientsArr.length()) {
                    val item = ingredientsArr.optJSONObject(i) ?: continue
                    add(
                        RawIngredient(
                            searchQuery = item.optString("searchQuery", item.optString("displayName")),
                            displayName = item.optString("displayName"),
                            neededQuantity = item.optString("neededQuantity", "1 pack"),
                            reason = item.optString("reason", ""),
                            isOptional = item.optBoolean("isOptional", false)
                        )
                    )
                }
            }
        }
        val stepsArr = obj.optJSONArray("steps")
        val steps = buildList {
            if (stepsArr != null) {
                for (i in 0 until stepsArr.length()) {
                    val s = stepsArr.optString(i).trim()
                    if (s.isNotEmpty()) add(s)
                }
            }
        }
        return RawMealKitResponse(
            recipeName = obj.optString("recipeName", "Chef Special"),
            tagline = obj.optString("tagline", "Freshly planned for your kitchen"),
            cuisine = obj.optString("cuisine", "Indian"),
            prepTimeMinutes = obj.optInt("prepTimeMinutes", 10),
            cookTimeMinutes = obj.optInt("cookTimeMinutes", 20),
            servings = obj.optInt("servings", fallbackServings),
            caloriesPerServing = obj.optInt("caloriesPerServing", 380),
            proteinGrams = obj.optInt("proteinGrams", 14),
            difficulty = obj.optString("difficulty", "Easy"),
            estimatedBudgetInr = obj.optInt("estimatedBudgetInr", 250),
            chefTip = obj.optString("chefTip", "Prep spices before heating oil for deeper aroma."),
            ingredients = ingredients,
            steps = steps
        )
    }

    // --- 2. Multimodal Vision Pantry / Dish / Slip Scanner ---

    suspend fun scanImage(
        bitmap: Bitmap,
        mode: AiVisionMode,
        extraNote: String
    ): RawVisionResponse {
        val scaledBitmap = downscaleBitmap(bitmap, maxDim = 1024)
        val promptContent = content {
            image(scaledBitmap)
            text(
                buildString {
                    appendLine(mode.promptHint)
                    if (extraNote.isNotBlank()) {
                        appendLine("User note: $extraNote")
                    }
                    appendLine("Respond using the requested JSON schema.")
                }
            )
        }
        val jsonText = runWithFallback(primaryVisionModel, fallbackVisionModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        check(jsonText.isNotBlank()) { "Scanner returned an empty response." }
        return parseVisionJson(jsonText)
    }

    private fun parseVisionJson(raw: String): RawVisionResponse {
        val obj = JSONObject(raw)
        val detectedArr = obj.optJSONArray("detectedItems")
        val detected = buildList {
            if (detectedArr != null) {
                for (i in 0 until detectedArr.length()) {
                    val s = detectedArr.optString(i).trim()
                    if (s.isNotEmpty()) add(s)
                }
            }
        }
        val orderArr = obj.optJSONArray("itemsToOrder")
        val items = buildList {
            if (orderArr != null) {
                for (i in 0 until orderArr.length()) {
                    val item = orderArr.optJSONObject(i) ?: continue
                    add(
                        RawIngredient(
                            searchQuery = item.optString("searchQuery", item.optString("displayName")),
                            displayName = item.optString("displayName"),
                            neededQuantity = item.optString("neededQuantity", "1 pack"),
                            reason = item.optString("reason", ""),
                            isOptional = item.optBoolean("isOptional", false)
                        )
                    )
                }
            }
        }
        return RawVisionResponse(
            sceneTitle = obj.optString("sceneTitle", "Scanned Grocery View"),
            summary = obj.optString("summary", "Analyzed photo for instant grocery restock."),
            detectedItems = detected,
            itemsToOrder = items,
            mealIdea = obj.optString("mealIdea", "Add the essentials below to get them delivered in minutes.")
        )
    }

    // --- 3. Cart Doctor ---

    suspend fun analyzeCart(
        items: List<CartItemDetailed>,
        itemTotal: Double,
        freeDeliveryThreshold: Double,
        etaMinutes: Int
    ): RawCartDoctorResponse {
        val itemLines = items.take(20).joinToString("\n") { line ->
            "- ${line.product.name} (${line.variant.label}) x${line.quantity} — ₹${line.lineSellingTotal.toInt()}"
        }
        val remainingForFree = (freeDeliveryThreshold - itemTotal).coerceAtLeast(0.0).toInt()
        val prompt = buildString {
            appendLine("Current basket ($etaMinutes-min delivery, subtotal ₹${itemTotal.toInt()}, ₹$remainingForFree away from free delivery at ₹${freeDeliveryThreshold.toInt()}):")
            appendLine(itemLines)
            appendLine("Analyze this basket and suggest smart missing pairings and savings tips.")
        }
        val jsonText = runWithFallback(primaryCartDoctorModel, fallbackCartDoctorModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        check(jsonText.isNotBlank()) { "Cart Doctor returned an empty response." }
        val obj = JSONObject(jsonText)
        val pairingsArr = obj.optJSONArray("missingPairings")
        val pairings = buildList {
            if (pairingsArr != null) {
                for (i in 0 until pairingsArr.length()) {
                    val p = pairingsArr.optJSONObject(i) ?: continue
                    add(
                        RawCartSuggestion(
                            searchQuery = p.optString("searchQuery"),
                            reason = p.optString("reason"),
                            tag = p.optString("tag", "Pairing")
                        )
                    )
                }
            }
        }
        val warningsArr = obj.optJSONArray("smartWarnings")
        val warnings = buildList {
            if (warningsArr != null) {
                for (i in 0 until warningsArr.length()) {
                    val w = warningsArr.optString(i).trim()
                    if (w.isNotEmpty()) add(w)
                }
            }
        }
        return RawCartDoctorResponse(
            balanceScore = obj.optInt("balanceScore", 72).coerceIn(0, 100),
            headline = obj.optString("headline", "Smart basket taking shape"),
            mealInspiration = obj.optString("mealInspiration", ""),
            savingsTip = obj.optString("savingsTip", ""),
            missingPairings = pairings,
            smartWarnings = warnings
        )
    }

    // --- 4. Product Detail AI Quick Insight ---

    suspend fun generateProductInsight(
        product: Product,
        brandName: String
    ): AiProductInsight {
        val prompt = buildString {
            appendLine("Product: ${product.name}")
            if (brandName.isNotBlank()) appendLine("Brand: $brandName")
            if (product.subCategory.isNotBlank()) appendLine("Category: ${product.shopCategory} / ${product.subCategory}")
            appendLine("Pack: ${product.defaultVariant.label}, MRP ₹${product.defaultVariant.mrp.toInt()}")
            appendLine("Dietary: ${if (product.isVeg) "Vegetarian" else "Non-Vegetarian"}")
            if (product.description.isNotBlank()) appendLine("Details: ${product.description.take(280)}")
            appendLine("Generate crisp, practical Indian shopper insights for this item.")
        }
        val jsonText = runWithFallback(primaryProductInsightModel, fallbackProductInsightModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        check(jsonText.isNotBlank()) { "Product insight returned empty response." }
        val obj = JSONObject(jsonText)
        val queriesArr = obj.optJSONArray("pairingQueries")
        val queries = buildList {
            if (queriesArr != null) {
                for (i in 0 until queriesArr.length()) {
                    val q = queriesArr.optString(i).trim()
                    if (q.isNotEmpty()) add(q)
                }
            }
        }
        return AiProductInsight(
            headline = obj.optString("headline", "Everyday kitchen favorite"),
            healthNote = obj.optString("healthNote", ""),
            storageHack = obj.optString("storageHack", ""),
            bestPairing = obj.optString("bestPairing", ""),
            quickRecipeTitle = obj.optString("quickRecipeTitle", ""),
            quickRecipeLine = obj.optString("quickRecipeLine", ""),
            pairingQueries = queries
        )
    }

    // --- 5. Multi-turn Streaming Concierge Chat ---

    suspend fun streamConciergeReply(
        history: List<Content>,
        userMessage: String,
        cartContext: String,
        supportContext: String = "",
        onDelta: (String) -> Unit
    ): String {
        val enrichedMessage = buildString {
            if (supportContext.isNotBlank()) {
                appendLine("[Store & Order Context: $supportContext]")
            }
            if (cartContext.isNotBlank()) {
                appendLine("[Live Cart Context: $cartContext]")
            }
            append(userMessage)
        }
        return runWithFallback(primaryConciergeModel, fallbackConciergeModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    private fun downscaleBitmap(source: Bitmap, maxDim: Int): Bitmap {
        val w = source.width
        val h = source.height
        val largest = max(w, h)
        if (largest <= maxDim) return source
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }
}
