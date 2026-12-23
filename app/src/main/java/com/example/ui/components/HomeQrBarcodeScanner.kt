package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickSlate
import com.example.util.SafeImageDecodeHelper
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

sealed interface QrBarcodeLookupResult {
    data class ExactProduct(val product: Product, val rawCode: String) : QrBarcodeLookupResult
    data class SearchQuery(val query: String, val rawCode: String) : QrBarcodeLookupResult
}

object QrBarcodeProductMatcher {
    fun resolve(rawValue: String, products: List<Product>): QrBarcodeLookupResult {
        val trimmed = rawValue.trim()
        val extracted = extractCandidateToken(trimmed)
        val normalized = extracted.lowercase()

        val exactProduct = products.firstOrNull { product ->
            val idMatch = product.id.equals(extracted, ignoreCase = true)
            val articleMatch = product.articleNo.isNotBlank() &&
                (product.articleNo.equals(extracted, ignoreCase = true) ||
                    extracted.endsWith(product.articleNo, ignoreCase = true))
            val hsnMatch = product.hsnCode.isNotBlank() &&
                product.hsnCode.equals(extracted, ignoreCase = true)
            val nameExact = product.name.equals(extracted, ignoreCase = true)
            idMatch || articleMatch || hsnMatch || nameExact
        }

        if (exactProduct != null) {
            return QrBarcodeLookupResult.ExactProduct(exactProduct, trimmed)
        }

        val partialArticleMatch = if (normalized.length >= 4) {
            products.firstOrNull { product ->
                product.articleNo.isNotBlank() && product.articleNo.lowercase().contains(normalized)
            }
        } else {
            null
        }

        return if (partialArticleMatch != null) {
            QrBarcodeLookupResult.ExactProduct(partialArticleMatch, trimmed)
        } else {
            QrBarcodeLookupResult.SearchQuery(
                query = extracted.ifBlank { trimmed },
                rawCode = trimmed
            )
        }
    }

    private fun extractCandidateToken(raw: String): String {
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        if (uri != null && !uri.scheme.isNullOrBlank() && (uri.scheme == "http" || uri.scheme == "https" || uri.scheme == "quickkart")) {
            val queryCandidate = uri.getQueryParameter("q")
                ?: uri.getQueryParameter("query")
                ?: uri.getQueryParameter("sku")
                ?: uri.getQueryParameter("article")
                ?: uri.getQueryParameter("product")
            if (!queryCandidate.isNullOrBlank()) return queryCandidate.trim()
            val lastSegment = uri.lastPathSegment
            if (!lastSegment.isNullOrBlank()) return lastSegment.trim()
        }
        val prefixes = listOf("SKU:", "ART:", "BARCODE:", "PRODUCT:", "ITEM:")
        val upper = raw.uppercase()
        val matchedPrefix = prefixes.firstOrNull { upper.startsWith(it) }
        return if (matchedPrefix != null) raw.drop(matchedPrefix.length).trim() else raw
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
fun HomeQrBarcodeScannerDialog(
    onCodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val noCodeInPhotoMsg = stringResource(R.string.qr_scan_photo_no_code)

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var manualCodeInput by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf(false) }
    val scanDispatched = remember { AtomicBoolean(false) }
    val isDisposed = remember { AtomicBoolean(false) }
    val cameraProviderRef = remember { AtomicReference<ProcessCameraProvider?>(null) }

    val barcodeScanner = remember {
        runCatching {
            val options = BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_ITF
                )
                .build()
            BarcodeScanning.getClient(options)
        }.getOrNull()
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null || isDisposed.get()) return@rememberLauncherForActivityResult
        statusMessage = null
        coroutineScope.launch {
            val bitmap = SafeImageDecodeHelper.decodeDownsampledBitmap(context, uri, maxDimension = 1600)
            if (bitmap == null || isDisposed.get()) {
                bitmap?.recycle()
                if (!isDisposed.get()) {
                    statusMessage = noCodeInPhotoMsg
                }
                return@launch
            }
            val scanner = barcodeScanner
            if (scanner == null) {
                if (!bitmap.isRecycled) bitmap.recycle()
                if (!isDisposed.get()) {
                    statusMessage = "Barcode scanner is unavailable on this device. Enter code below."
                }
                return@launch
            }
            runCatching {
                val image = InputImage.fromBitmap(bitmap, 0)
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        if (isDisposed.get()) return@addOnSuccessListener
                        val decoded = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                        if (!decoded.isNullOrBlank()) {
                            if (scanDispatched.compareAndSet(false, true)) {
                                onCodeScanned(decoded)
                            }
                        } else {
                            statusMessage = noCodeInPhotoMsg
                        }
                    }
                    .addOnFailureListener {
                        if (!isDisposed.get()) {
                            statusMessage = noCodeInPhotoMsg
                        }
                    }
                    .addOnCompleteListener {
                        if (!bitmap.isRecycled) {
                            bitmap.recycle()
                        }
                    }
            }.onFailure {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
                if (!isDisposed.get()) {
                    statusMessage = noCodeInPhotoMsg
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequestedOnce) {
            permissionRequestedOnce = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed.set(true)
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
            runCatching { cameraProviderRef.getAndSet(null)?.unbindAll() }
            boundCamera = null
            runCatching { analysisExecutor.shutdown() }
            runCatching { barcodeScanner?.close() }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF090E14))
                .testTag("qr_scanner_dialog")
        ) {
            if (hasCameraPermission && !cameraError) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        val previewView = PreviewView(viewContext).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        runCatching {
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(viewContext)
                            cameraProviderFuture.addListener(
                                {
                                    if (isDisposed.get()) return@addListener
                                    runCatching {
                                        val cameraProvider = cameraProviderFuture.get()
                                        if (isDisposed.get()) {
                                            runCatching { cameraProvider.unbindAll() }
                                            return@runCatching
                                        }
                                        cameraProviderRef.set(cameraProvider)
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        val imageAnalysis = ImageAnalysis.Builder()
                                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                            .build()
                                            .also { analysis ->
                                                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                                    val mediaImage = imageProxy.image
                                                    val scanner = barcodeScanner
                                                    if (mediaImage != null && scanner != null && !isDisposed.get() && !scanDispatched.get()) {
                                                        try {
                                                            val inputImage = InputImage.fromMediaImage(
                                                                mediaImage,
                                                                imageProxy.imageInfo.rotationDegrees
                                                            )
                                                            scanner.process(inputImage)
                                                            .addOnSuccessListener { barcodes ->
                                                                if (isDisposed.get()) return@addOnSuccessListener
                                                                val raw = barcodes
                                                                    .firstOrNull { !it.rawValue.isNullOrBlank() }
                                                                    ?.rawValue
                                                                if (!raw.isNullOrBlank() && scanDispatched.compareAndSet(false, true)) {
                                                                    ContextCompat.getMainExecutor(viewContext).execute {
                                                                        if (!isDisposed.get()) {
                                                                            onCodeScanned(raw)
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                            .addOnCompleteListener {
                                                                imageProxy.close()
                                                            }
                                                    } catch (_: Exception) {
                                                        imageProxy.close()
                                                    }
                                                } else {
                                                    imageProxy.close()
                                                }
                                            }
                                        }

                                    cameraProvider.unbindAll()
                                    boundCamera = cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageAnalysis
                                    )
                                }.onFailure {
                                    if (!isDisposed.get()) {
                                        cameraError = true
                                    }
                                }
                                },
                                ContextCompat.getMainExecutor(viewContext)
                            )
                        }.onFailure {
                            if (!isDisposed.get()) {
                                cameraError = true
                            }
                        }
                        previewView
                    }
                )

                ScannerViewfinderOverlay(modifier = Modifier.fillMaxSize())
            } else {
                CameraUnavailableContent(
                    hasPermission = hasCameraPermission,
                    onRequestPermission = {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onScanFromGallery = {
                        runCatching {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }.onFailure {
                            statusMessage = "Photo picker unavailable on this device. Enter code below."
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                )
            }

            // Top Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = CircleShape
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("qr_scanner_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close scanner",
                            tint = Color.White
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.qr_scan_title),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "QR • EAN • UPC • Article Code",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasCameraPermission && !cameraError && boundCamera?.cameraInfo?.hasFlashUnit() == true) {
                        Surface(
                            color = if (isTorchEnabled) QuickGreen else Color.Black.copy(alpha = 0.52f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = {
                                    val next = !isTorchEnabled
                                    isTorchEnabled = next
                                    boundCamera?.cameraControl?.enableTorch(next)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("qr_scanner_torch_button")
                            ) {
                                Icon(
                                    imageVector = if (isTorchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                    contentDescription = if (isTorchEnabled) "Turn off flashlight" else "Turn on flashlight",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.52f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = {
                                runCatching {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }.onFailure {
                                    statusMessage = "Photo picker unavailable on this device. Enter code below."
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("qr_scanner_gallery_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Scan QR or barcode from gallery photo",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom Hint, Gallery Status & Manual Barcode Entry
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (statusMessage != null) {
                    Surface(
                        color = Color(0xFF7F1D1D).copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = statusMessage.orEmpty(),
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                } else if (hasCameraPermission && !cameraError) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = stringResource(R.string.qr_scan_hint),
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                // Manual Barcode / Article Code Lookup Bar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(start = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (manualCodeInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.qr_scan_manual_hint),
                                    fontSize = 13.5.sp,
                                    color = QuickMuted
                                )
                            }
                            BasicTextField(
                                value = manualCodeInput,
                                onValueChange = { manualCodeInput = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = QuickSlate
                                ),
                                cursorBrush = SolidColor(QuickGreen),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        val code = manualCodeInput.trim()
                                        if (code.isNotEmpty() && scanDispatched.compareAndSet(false, true)) {
                                            onCodeScanned(code)
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_scanner_manual_input")
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val code = manualCodeInput.trim()
                                if (code.isNotEmpty() && scanDispatched.compareAndSet(false, true)) {
                                    onCodeScanned(code)
                                }
                            },
                            enabled = manualCodeInput.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("qr_scanner_manual_submit")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Lookup code",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Find",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerViewfinderOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "qr_laser_loop")
    val laserProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "qr_laser_progress"
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val frameSize = (size.minDimension * 0.68f).coerceAtMost(290.dp.toPx())
        val left = (size.width - frameSize) / 2f
        val top = (size.height - frameSize) / 2f - 28.dp.toPx()
        val cornerRadiusPx = 22.dp.toPx()

        // Dim outer area
        drawRect(color = Color.Black.copy(alpha = 0.56f))

        // Cut out transparent viewfinder window
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
            blendMode = BlendMode.Clear
        )

        // Draw crisp emerald corner brackets
        val strokePx = 4.dp.toPx()
        val bracketLen = 30.dp.toPx()
        val bracketColor = QuickGreen
        val right = left + frameSize
        val bottom = top + frameSize

        // Top-left
        drawLine(bracketColor, Offset(left, top + bracketLen), Offset(left, top + 6.dp.toPx()), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + 6.dp.toPx(), top), Offset(left + bracketLen, top), strokePx, StrokeCap.Round)
        // Top-right
        drawLine(bracketColor, Offset(right - bracketLen, top), Offset(right - 6.dp.toPx(), top), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(right, top + 6.dp.toPx()), Offset(right, top + bracketLen), strokePx, StrokeCap.Round)
        // Bottom-left
        drawLine(bracketColor, Offset(left, bottom - bracketLen), Offset(left, bottom - 6.dp.toPx()), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + 6.dp.toPx(), bottom), Offset(left + bracketLen, bottom), strokePx, StrokeCap.Round)
        // Bottom-right
        drawLine(bracketColor, Offset(right - bracketLen, bottom), Offset(right - 6.dp.toPx(), bottom), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(right, bottom - bracketLen), Offset(right, bottom - 6.dp.toPx()), strokePx, StrokeCap.Round)

        // Animated laser line
        val laserY = top + 16.dp.toPx() + (frameSize - 32.dp.toPx()) * laserProgress
        drawLine(
            color = QuickGreen.copy(alpha = 0.92f),
            start = Offset(left + 14.dp.toPx(), laserY),
            end = Offset(right - 14.dp.toPx(), laserY),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun CameraUnavailableContent(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onScanFromGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF141B24),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = QuickGreen.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = if (!hasPermission) {
                    stringResource(R.string.qr_scan_camera_permission_title)
                } else {
                    "Camera Preview Unavailable"
                },
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (!hasPermission) {
                    stringResource(R.string.qr_scan_camera_permission_desc)
                } else {
                    "Pick a photo containing a QR code or product barcode, or type the code below."
                },
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!hasPermission) {
                    Button(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        modifier = Modifier.testTag("qr_scanner_grant_camera")
                    ) {
                        Text("Allow Camera", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onScanFromGallery,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, QuickGreen),
                    modifier = Modifier.testTag("qr_scanner_pick_photo")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Scan Photo", color = QuickGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
