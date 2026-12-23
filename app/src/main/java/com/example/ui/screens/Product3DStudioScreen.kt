package com.example.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Product
import com.example.ui.components.ProductVisual
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickGreen
import com.example.util.FormatUtils
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private enum class StudioThemePreset(val jsKey: String, val label: String) {
    EMERALD("emerald", "Emerald"),
    DAYLIGHT("daylight", "Daylight"),
    PANTRY("pantry", "Warm")
}

private class StudioJsBridge(
    private val onReady: () -> Unit,
    private val onSelectIndex: (Int) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onStudioReady() {
        mainHandler.post { onReady() }
    }

    @JavascriptInterface
    fun onSelectProduct(index: Int) {
        mainHandler.post { onSelectIndex(index) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Product3DStudioScreen(
    title: String,
    studioProducts: List<Product>,
    brands: List<Brand>,
    cartItems: List<CartItem>,
    totalCartCount: Int,
    onAddProduct: (Product) -> Unit,
    onDecrementProduct: (Product) -> Unit,
    onOpenCart: () -> Unit,
    onOpenProductDetail: (Product) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brandsById = remember(brands) { brands.associateBy { it.id } }

    val safeProducts = remember(studioProducts) {
        studioProducts.take(6)
    }

    var activeIndex by remember(safeProducts) { mutableIntStateOf(0) }
    var activeTheme by remember { mutableStateOf(StudioThemePreset.EMERALD) }
    var autoSpin by remember { mutableStateOf(true) }
    var dockExpanded by remember { mutableStateOf(true) }
    var isEngineReady by remember { mutableStateOf(false) }
    var webViewFallbackMode by remember { mutableStateOf(false) }
    var webViewRetryNonce by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(webViewRetryNonce, isEngineReady, webViewFallbackMode) {
        if (!isEngineReady && !webViewFallbackMode) {
            delay(8500L)
            if (!isEngineReady) {
                webViewFallbackMode = true
            }
        }
    }

    val studioHtml = remember {
        runCatching {
            context.assets.open("threejs/studio.html").bufferedReader().use { it.readText() }
        }.getOrElse {
            "<html><body style='background:#0b1a13;color:#fff;display:flex;align-items:center;justify-content:center;height:100vh;font-family:sans-serif;'>3D Studio asset unavailable</body></html>"
        }
    }

    val scenePayloadJson = remember(safeProducts, brandsById) {
        buildStudioPayloadJson(
            products = safeProducts,
            brandsById = brandsById,
            activeIndex = 0,
            themeKey = activeTheme.jsKey
        )
    }

    // Push live QuickKart product catalog into the Three.js scene once ready
    LaunchedEffect(isEngineReady, scenePayloadJson) {
        if (isEngineReady && safeProducts.isNotEmpty()) {
            val quoted = JSONObject.quote(scenePayloadJson)
            webViewRef?.evaluateJavascript("window.loadStudioScene($quoted);", null)
        }
    }

    // Sync lighting preset changes smoothly without re-mounting WebGL
    LaunchedEffect(isEngineReady, activeTheme) {
        if (isEngineReady) {
            webViewRef?.evaluateJavascript("window.setStudioTheme('${activeTheme.jsKey}');", null)
        }
    }

    // Sync auto-spin toggle
    LaunchedEffect(isEngineReady, autoSpin) {
        if (isEngineReady) {
            webViewRef?.evaluateJavascript("window.setAutoSpin($autoSpin);", null)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.let { wv ->
                runCatching {
                    wv.removeJavascriptInterface("AndroidBridge")
                    wv.stopLoading()
                    wv.onPause()
                    wv.destroy()
                }
            }
            webViewRef = null
        }
    }

    val activeProduct = safeProducts.getOrNull(activeIndex.coerceIn(0, (safeProducts.lastIndex).coerceAtLeast(0)))
    val activeQty = activeProduct?.let { prod ->
        cartItems.firstOrNull { it.productId == prod.id && it.variantId == prod.defaultVariant.id }?.quantity ?: 0
    } ?: 0

    val isLightStage = activeTheme != StudioThemePreset.EMERALD
    val dockSurfaceColor = if (isLightStage) Color(0xECFFFFFF) else Color(0xE8102019)
    val dockBorderColor = if (isLightStage) Color(0xFFD6E0D9) else Color(0xFF234234)
    val dockPrimaryText = if (isLightStage) Color(0xFF0F172A) else Color(0xFFF3FAF6)
    val dockSecondaryText = if (isLightStage) Color(0xFF475569) else Color(0xFF9AC2AE)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isLightStage) Color(0xFFEBF1EC) else Color(0xFF0B1A13))
            .testTag("product_3d_studio_screen")
    ) {
        // Full-bleed 100vw x 100vh Three.js WebGL Viewport with crash-safe smartphone fallback
        if (!webViewFallbackMode) {
            androidx.compose.runtime.key(webViewRetryNonce) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("product_3d_studio_webview"),
                    factory = { ctx ->
                        runCatching {
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                setBackgroundColor(android.graphics.Color.parseColor("#0B1A13"))
                                setLayerType(View.LAYER_TYPE_HARDWARE, null)

                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    cacheMode = WebSettings.LOAD_DEFAULT
                                    allowFileAccess = true
                                    allowContentAccess = true
                                    mediaPlaybackRequiresUserGesture = false
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                }

                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        super.onReceivedError(view, request, error)
                                        if (request?.isForMainFrame == true) {
                                            webViewFallbackMode = true
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            runCatching {
                                                view?.removeJavascriptInterface("AndroidBridge")
                                                (view?.parent as? ViewGroup)?.removeView(view)
                                                view?.destroy()
                                            }
                                            webViewRef = null
                                            isEngineReady = false
                                            webViewFallbackMode = true
                                        }
                                        return true
                                    }
                                }

                                addJavascriptInterface(
                                    StudioJsBridge(
                                        onReady = { isEngineReady = true },
                                        onSelectIndex = { idx ->
                                            if (idx in safeProducts.indices) {
                                                activeIndex = idx
                                            }
                                        }
                                    ),
                                    "AndroidBridge"
                                )

                                loadDataWithBaseURL(
                                    "https://quickkart.app/",
                                    studioHtml,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                                webViewRef = this
                            }
                        }.getOrElse {
                            webViewFallbackMode = true
                            View(ctx)
                        }
                    }
                )
            }
        } else {
            // Native Compose Stage Fallback when WebGL/WebView or CDN is unavailable on a smartphone
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 96.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (activeProduct != null) {
                        val activeBrand = brandsById[activeProduct.brandId]
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = if (isLightStage) Color.White else Color(0xFF142A20),
                            border = BorderStroke(1.5.dp, dockBorderColor),
                            shadowElevation = 10.dp,
                            modifier = Modifier.size(230.dp)
                        ) {
                            ProductVisual(
                                imageKey = activeProduct.imageKey,
                                colorHex = activeProduct.colorHex,
                                iconSize = 84.dp,
                                imageUrl = activeProduct.imageUrl,
                                brandName = activeProduct.subBrand.ifBlank { activeBrand?.name.orEmpty() },
                                brandLogoUrl = resolveSubBrandLogoUrl(
                                    activeProduct.subBrand,
                                    activeBrand?.logoUrl.orEmpty()
                                ),
                                brandColorHex = activeBrand?.colorHex ?: 0xFF0C831FL,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            isEngineReady = false
                            webViewFallbackMode = false
                            webViewRetryNonce++
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = dockSurfaceColor,
                        border = BorderStroke(1.dp, dockBorderColor)
                    ) {
                        Text(
                            text = "Retry Interactive 3D",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuickGreen,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Compact Top Floating Chrome (Back + Title Badge + Cart Pill)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = dockSurfaceColor,
                border = BorderStroke(1.dp, dockBorderColor),
                shadowElevation = 4.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("studio_3d_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.studio_3d_back_desc),
                        tint = dockPrimaryText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = dockSurfaceColor,
                border = BorderStroke(1.dp, dockBorderColor),
                shadowElevation = 4.dp,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = dockPrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.studio_3d_gesture_hint),
                            fontSize = 10.sp,
                            color = dockSecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (totalCartCount > 0) {
                Surface(
                    onClick = onOpenCart,
                    shape = RoundedCornerShape(999.dp),
                    color = QuickGreen,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("studio_3d_cart_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = stringResource(R.string.studio_3d_cart_desc),
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "$totalCartCount",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Compact Collapsible Floating Control Dock (<= 15% Viewport Footprint)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Collapse / Expand Handle Pill
            Surface(
                onClick = { dockExpanded = !dockExpanded },
                shape = RoundedCornerShape(999.dp),
                color = dockSurfaceColor,
                border = BorderStroke(1.dp, dockBorderColor),
                shadowElevation = 4.dp,
                modifier = Modifier.testTag("studio_3d_dock_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (dockExpanded) "Hide Controls" else "3D Controls",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = dockPrimaryText
                    )
                    Icon(
                        imageVector = if (dockExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                        contentDescription = if (dockExpanded) "Collapse 3D controls" else "Expand 3D controls",
                        tint = dockSecondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = dockExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = dockSurfaceColor,
                    border = BorderStroke(1.dp, dockBorderColor),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Product Switcher Strip (only when displaying multiple products)
                        if (safeProducts.size > 1) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                itemsIndexed(safeProducts, key = { _, p -> p.id }) { idx, prod ->
                                    val selected = idx == activeIndex
                                    Surface(
                                        onClick = {
                                            activeIndex = idx
                                            webViewRef?.evaluateJavascript("window.focusProduct($idx);", null)
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) QuickGreen else Color.Transparent,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) QuickGreen else dockBorderColor
                                        ),
                                        modifier = Modifier.testTag("studio_3d_product_chip_$idx")
                                    ) {
                                        Text(
                                            text = prod.name.split(" ").take(2).joinToString(" "),
                                            fontSize = 11.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else dockPrimaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Active Product Info + Controls Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (activeProduct != null) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onOpenProductDetail(activeProduct) }
                                ) {
                                    Text(
                                        text = activeProduct.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = dockPrimaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${activeProduct.defaultVariant.label} • ${FormatUtils.inr(activeProduct.defaultVariant.sellingPrice)}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isLightStage) QuickGreen else Color(0xFF4ADE80),
                                        maxLines = 1
                                    )
                                }
                            }

                            // Lighting Preset Cycle Pill
                            Surface(
                                onClick = {
                                    val all = StudioThemePreset.entries
                                    activeTheme = all[(activeTheme.ordinal + 1) % all.size]
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isLightStage) Color(0xFFF1F5F2) else Color(0xFF173025),
                                border = BorderStroke(1.dp, dockBorderColor),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("studio_3d_theme_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (activeTheme == StudioThemePreset.EMERALD) Icons.Rounded.AutoAwesome else Icons.Rounded.WbSunny,
                                        contentDescription = stringResource(R.string.studio_3d_lighting_desc),
                                        tint = if (isLightStage) QuickGreen else Color(0xFF4ADE80),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = activeTheme.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = dockPrimaryText
                                    )
                                }
                            }

                            // Auto-Spin Toggle
                            Surface(
                                onClick = { autoSpin = !autoSpin },
                                shape = RoundedCornerShape(12.dp),
                                color = if (autoSpin) QuickGreen.copy(alpha = 0.20f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (autoSpin) QuickGreen else dockBorderColor),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("studio_3d_spin_toggle")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (autoSpin) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.studio_3d_spin_desc),
                                        tint = if (autoSpin) QuickGreen else dockPrimaryText,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            // Camera Reset Button
                            Surface(
                                onClick = {
                                    webViewRef?.evaluateJavascript("window.resetCameraView();", null)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, dockBorderColor),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("studio_3d_reset_camera")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.CenterFocusStrong,
                                        contentDescription = stringResource(R.string.studio_3d_reset_desc),
                                        tint = dockPrimaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Live Add / Qty Control for Active 3D Product
                            if (activeProduct != null) {
                                if (activeQty <= 0) {
                                    Surface(
                                        onClick = {
                                            onAddProduct(activeProduct)
                                            webViewRef?.evaluateJavascript("window.triggerCartPulse();", null)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = QuickGreen,
                                        modifier = Modifier
                                            .height(40.dp)
                                            .testTag("studio_3d_add_to_cart")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Add",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = QuickGreen,
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        ) {
                                            IconButton(
                                                onClick = { onDecrementProduct(activeProduct) },
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("studio_3d_qty_dec")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Remove,
                                                    contentDescription = "Decrease quantity",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = "$activeQty",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            IconButton(
                                                onClick = {
                                                    onAddProduct(activeProduct)
                                                    webViewRef?.evaluateJavascript("window.triggerCartPulse();", null)
                                                },
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("studio_3d_qty_inc")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Increase quantity",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildStudioPayloadJson(
    products: List<Product>,
    brandsById: Map<String, Brand>,
    activeIndex: Int,
    themeKey: String
): String {
    val itemsArray = JSONArray()
    products.forEach { product ->
        val brandName = product.subBrand.ifBlank {
            brandsById[product.brandId]?.name.orEmpty().ifBlank { "Metl quick Select" }
        }
        val variant = product.defaultVariant
        val obj = JSONObject().apply {
            put("id", product.id)
            put("name", product.name)
            put("brand", brandName)
            put("category", product.subCategory.ifBlank { product.shopCategory.ifBlank { "Grocery" } })
            put("variantLabel", variant.label)
            put("priceText", FormatUtils.inr(variant.sellingPrice))
            put("mrpText", FormatUtils.inr(variant.mrp))
            put("discountPercent", variant.discountPercent)
            put("isVeg", product.isVeg)
            put("color", (product.colorHex and 0x00FFFFFFL).toInt())
            put("packType", resolvePackagingArchetype(product))
        }
        itemsArray.put(obj)
    }

    return JSONObject().apply {
        put("theme", themeKey)
        put("activeIndex", activeIndex)
        put("items", itemsArray)
    }.toString()
}

private fun resolvePackagingArchetype(product: Product): String {
    val text = "${product.name} ${product.imageKey} ${product.subCategory} ${product.shopCategory}".lowercase()
    return when {
        listOf("ghee", "honey", "jam", "coffee", "spread", "peanut butter", "pickle", "chutney", "cream", "jar", "balm").any { it in text } -> "jar"
        listOf("oil", "mustard", "sunflower", "olive", "coke", "pepsi", "sprite", "cola", "thums", "fanta", "drink", "soda", "water", "shampoo", "conditioner", "handwash", "body wash", "ketchup", "sauce", "vinegar", "harpic", "lizol", "vim liquid", "syrup").any { it in text } -> "bottle"
        listOf("milk", "dairy", "lassi", "buttermilk", "chaas", "curd", "dahi", "juice", "real ", "tropicana", "tetrapak", "butter", "paneer", "cream").any { it in text } -> "carton"
        listOf("atta", "flour", "maida", "sooji", "suji", "rava", "besan", "rice", "basmati", "dal", "lentil", "pulses", "sugar", "salt", "poha", "daliya", "chips", "lays", "kurkure", "namkeen", "bhujia", "mixture", "noodle", "maggi", "pasta", "detergent", "surf", "ariel", "tide", "rin", "wheel", "pouch", "bag").any { it in text } -> "pouch"
        else -> "box"
    }
}
