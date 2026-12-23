package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.Brand
import com.example.model.Category
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.util.SafeImageDecodeHelper
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

private enum class ShoppingListStep {
    LANDING,
    WRITE,
    REVIEW,
    SAVED_LISTS
}

@Composable
fun HomeSmartShoppingListSheet(
    products: List<Product>,
    brandsById: Map<String, Brand>,
    categoriesById: Map<String, Category>,
    onAddBatchToCart: (List<Pair<Product, Int>>) -> Unit,
    onSearchUnmatchedQuery: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenWriteListPage: ((String?) -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val ocrEmptyMsg = stringResource(R.string.shopping_list_ocr_empty)

    var step by remember { mutableStateOf(ShoppingListStep.LANDING) }
    var draftListText by remember { mutableStateOf("") }
    var matchedItems by remember { mutableStateOf<List<MatchedListItem>>(emptyList()) }
    var savedLists by remember { mutableStateOf(SavedPantryListStore.loadAll(context)) }
    var isScanningOcr by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    val isDisposed = remember { AtomicBoolean(false) }

    val textRecognizer = remember {
        runCatching {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        }.getOrNull()
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed.set(true)
            runCatching { textRecognizer?.close() }
            runCatching { pendingCaptureFile?.delete() }
            pendingCaptureFile = null
            pendingCaptureUri = null
        }
    }

    val runMatcherOnText: (String) -> Unit = { rawText ->
        val parsed = SmartShoppingListParser.parseLines(rawText)
        if (parsed.isEmpty()) {
            statusNotice = ocrEmptyMsg
            draftListText = rawText
            step = ShoppingListStep.WRITE
        } else {
            statusNotice = null
            draftListText = rawText
            matchedItems = SmartShoppingListMatcher.matchLines(
                lines = parsed,
                products = products,
                brandsById = brandsById,
                categoriesById = categoriesById
            )
            step = ShoppingListStep.REVIEW
        }
    }

    val runOcrOnBitmap: (Bitmap) -> Unit = { bitmap ->
        if (isDisposed.get()) {
            if (!bitmap.isRecycled) bitmap.recycle()
        } else {
            val recognizer = textRecognizer
            if (recognizer == null) {
                if (!bitmap.isRecycled) bitmap.recycle()
                isScanningOcr = false
                statusNotice = "Text scanning is unavailable on this device. Tap Write your list instead."
            } else {
                isScanningOcr = true
                statusNotice = null
                runCatching {
                    val inputImage = InputImage.fromBitmap(bitmap, 0)
                    recognizer.process(inputImage)
                    .addOnSuccessListener { visionText ->
                        if (isDisposed.get()) return@addOnSuccessListener
                        isScanningOcr = false
                        val recognized = visionText.text.trim()
                        if (recognized.isBlank()) {
                            statusNotice = ocrEmptyMsg
                        } else if (onOpenWriteListPage != null) {
                            val parsed = SmartShoppingListParser.parseLines(recognized)
                            val normalizedText = if (parsed.isNotEmpty()) {
                                parsed.joinToString("\n") { it.query }
                            } else {
                                recognized
                            }
                            onOpenWriteListPage(normalizedText)
                        } else {
                            runMatcherOnText(recognized)
                        }
                    }
                    .addOnFailureListener {
                        if (!isDisposed.get()) {
                            isScanningOcr = false
                            statusNotice = ocrEmptyMsg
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
                    isScanningOcr = false
                    statusNotice = ocrEmptyMsg
                }
            }
            }
        }
    }

    val runOcrOnUri: (Uri, File?) -> Unit = { uri, tempFileToDelete ->
        isScanningOcr = true
        statusNotice = null
        coroutineScope.launch {
            val bitmap = try {
                SafeImageDecodeHelper.decodeDownsampledBitmap(context, uri, maxDimension = 1800)
            } finally {
                if (tempFileToDelete != null) {
                    runCatching { tempFileToDelete.delete() }
                }
            }
            if (isDisposed.get()) {
                bitmap?.recycle()
                return@launch
            }
            if (bitmap != null) {
                runOcrOnBitmap(bitmap)
            } else {
                isScanningOcr = false
                statusNotice = ocrEmptyMsg
            }
        }
    }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val file = pendingCaptureFile
        val uri = pendingCaptureUri
        pendingCaptureFile = null
        pendingCaptureUri = null
        if (saved && uri != null) {
            runOcrOnUri(uri, file)
        } else if (file != null) {
            runCatching { file.delete() }
        }
    }

    val startFullResCameraCapture: () -> Unit = {
        runCatching {
            val (file, uri) = SafeImageDecodeHelper.createTempScanImage(context)
            pendingCaptureFile = file
            pendingCaptureUri = uri
            cameraCaptureLauncher.launch(uri)
        }.onFailure {
            runCatching { pendingCaptureFile?.delete() }
            pendingCaptureFile = null
            pendingCaptureUri = null
            statusNotice = "Camera unavailable right now. Try uploading a photo or writing your list."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startFullResCameraCapture()
        } else {
            statusNotice = "Camera permission is needed to snap a list photo. You can also upload from gallery."
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runOcrOnUri(uri, null)
        }
    }

    val voiceListController = rememberGroceryVoiceSearchController(
        onPartialQuery = {},
        onFinalQuery = { spoken ->
            if (spoken.isNotBlank()) {
                draftListText = if (draftListText.isBlank()) spoken else "${draftListText.trimEnd()}\n$spoken"
            }
        }
    )

    val launchCameraScan: () -> Unit = {
        val hasCamera = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCamera) {
            startFullResCameraCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val launchGalleryUpload: () -> Unit = {
        runCatching {
            galleryPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }.onFailure {
            statusNotice = "Photo picker unavailable right now. Try writing your list instead."
        }
    }

    Dialog(
        onDismissRequest = {
            when {
                isScanningOcr -> onDismiss()
                step == ShoppingListStep.REVIEW -> step = ShoppingListStep.WRITE
                step == ShoppingListStep.WRITE || step == ShoppingListStep.SAVED_LISTS -> step = ShoppingListStep.LANDING
                else -> onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.52f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .clickable(enabled = false, onClick = {}),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Floating dark circular dismiss button directly above the sheet (BigBasket polish)
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF334155).copy(alpha = 0.92f),
                    shadowElevation = 6.dp,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("shopping_list_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Shopping List",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = Color.White,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("shopping_list_sheet")
                ) {
                    if (isScanningOcr) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = QuickGreen)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Reading items from your list…",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuickSlate
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Matching products across all 16 categories",
                                fontSize = 12.5.sp,
                                color = QuickSlateSecondary
                            )
                        }
                    } else {
                        when (step) {
                            ShoppingListStep.LANDING -> {
                                ShoppingListLandingView(
                                    savedCount = savedLists.size,
                                    statusNotice = statusNotice,
                                    onScanListClick = launchCameraScan,
                                    onUploadImageClick = launchGalleryUpload,
                                    onWriteListClick = {
                                        statusNotice = null
                                        if (onOpenWriteListPage != null) {
                                            onOpenWriteListPage(null)
                                        } else {
                                            step = ShoppingListStep.WRITE
                                        }
                                    },
                                    onSavedListsClick = {
                                        statusNotice = null
                                        step = ShoppingListStep.SAVED_LISTS
                                    }
                                )
                            }

                            ShoppingListStep.WRITE -> {
                                ShoppingListWriteStep(
                                    draftText = draftListText,
                                    onDraftChange = { draftListText = it },
                                    isVoiceListening = voiceListController.isListening,
                                    onVoiceDictateClick = voiceListController.onToggleMic,
                                    onBack = { step = ShoppingListStep.LANDING },
                                    onMatchList = { runMatcherOnText(draftListText) }
                                )
                            }

                            ShoppingListStep.REVIEW -> {
                                ShoppingListReviewStep(
                                    items = matchedItems,
                                    onToggleSelect = { id ->
                                        matchedItems = matchedItems.map { item ->
                                            if (item.id == id) item.copy(isSelected = !item.isSelected) else item
                                        }
                                    },
                                    onQuantityChange = { id, qty ->
                                        matchedItems = matchedItems.map { item ->
                                            if (item.id == id) item.copy(quantity = qty) else item
                                        }
                                    },
                                    onSwapProduct = { id, replacement ->
                                        matchedItems = matchedItems.map { item ->
                                            if (item.id == id) {
                                                item.copy(
                                                    matchedProduct = replacement,
                                                    isSelected = replacement.anyVariantInStock
                                                )
                                            } else item
                                        }
                                    },
                                    onEditListClick = { step = ShoppingListStep.WRITE },
                                    onSaveList = { name ->
                                        savedLists = SavedPantryListStore.saveList(
                                            context = context,
                                            name = name,
                                            rawText = draftListText,
                                            itemCount = matchedItems.size
                                        )
                                    },
                                    onSearchUnmatched = { query ->
                                        onDismiss()
                                        onSearchUnmatchedQuery(query)
                                    },
                                    onAddSelectedToCart = {
                                        val batch = matchedItems.mapNotNull { item ->
                                            val matched = item.matchedProduct
                                            if (item.isSelected && matched != null) {
                                                matched to item.quantity
                                            } else {
                                                null
                                            }
                                        }
                                        if (batch.isNotEmpty()) {
                                            onAddBatchToCart(batch)
                                            onDismiss()
                                        }
                                    }
                                )
                            }

                            ShoppingListStep.SAVED_LISTS -> {
                                ShoppingListSavedView(
                                    savedLists = savedLists,
                                    onBack = { step = ShoppingListStep.LANDING },
                                    onCreateNewList = {
                                        if (onOpenWriteListPage != null) {
                                            onOpenWriteListPage(null)
                                        } else {
                                            step = ShoppingListStep.WRITE
                                        }
                                    },
                                    onOpenSavedList = { saved ->
                                        if (onOpenWriteListPage != null) {
                                            onOpenWriteListPage(saved.rawText)
                                        } else {
                                            runMatcherOnText(saved.rawText)
                                        }
                                    },
                                    onDeleteSavedList = { id ->
                                        savedLists = SavedPantryListStore.deleteList(context, id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoppingListLandingView(
    savedCount: Int,
    statusNotice: String?,
    onScanListClick: () -> Unit,
    onUploadImageClick: () -> Unit,
    onWriteListClick: () -> Unit,
    onSavedListsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 18.dp)
            .testTag("shopping_list_landing_view")
    ) {
        // Illustrated Hero Banner ("From your list to basket in a click")
        ShoppingListHeroBanner()

        Spacer(Modifier.height(14.dp))

        // Header Row: "Shopping List" + "Saved lists >"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.shopping_list_title),
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuickSlate
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSavedListsClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("shopping_list_saved_link")
            ) {
                Text(
                    text = if (savedCount > 0) "Saved lists ($savedCount)" else "Saved lists",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuickGreenDark
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open saved pantry lists",
                    tint = QuickGreenDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(3.dp))
        Text(
            text = stringResource(R.string.shopping_list_subtitle),
            fontSize = 13.5.sp,
            color = QuickSlateSecondary
        )

        Spacer(Modifier.height(12.dp))

        // Compact 3-Step Guide (LOTS Smart Cart inspiration)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, QuickOutline.copy(alpha = 0.8f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepBadge(icon = Icons.Rounded.UploadFile, label = "1. Scan / Write", modifier = Modifier.weight(1f))
                StepBadge(icon = Icons.Rounded.CheckCircle, label = "2. Review Qty", modifier = Modifier.weight(1f))
                StepBadge(icon = Icons.Rounded.ShoppingCart, label = "3. 1-Tap Cart", modifier = Modifier.weight(1f))
            }
        }

        if (statusNotice != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusNotice,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF92400E),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Three Vibrant Pastel Action Cards (Scan list | Upload image | Write your list)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShoppingListActionTile(
                title = "Scan list",
                icon = Icons.Outlined.CameraAlt,
                containerColor = Color(0xFFEFF6FF),
                iconTint = Color(0xFF0284C7),
                onClick = onScanListClick,
                tag = "shopping_list_scan_btn",
                modifier = Modifier.weight(1f)
            )
            ShoppingListActionTile(
                title = "Upload\nimage",
                icon = Icons.Outlined.Image,
                containerColor = Color(0xFFFFF7ED),
                iconTint = Color(0xFFD97706),
                onClick = onUploadImageClick,
                tag = "shopping_list_upload_btn",
                modifier = Modifier.weight(1f)
            )
            ShoppingListActionTile(
                title = "Write your\nlist",
                icon = Icons.Outlined.EditNote,
                containerColor = Color(0xFFFAF5FF),
                iconTint = Color(0xFF9333EA),
                onClick = onWriteListClick,
                tag = "shopping_list_write_btn",
                modifier = Modifier.weight(1f)
            )
        }

        if (savedCount > 0) {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = QuickGreenContainer,
                border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSavedListsClick)
                    .testTag("shopping_list_view_previous_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = QuickGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "View Previous Pantry Lists ($savedCount)",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickGreenDark
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Lightbulb Tip Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFAFCF8))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Lightbulb,
                contentDescription = null,
                tint = QuickGreenDark,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(19.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.shopping_list_tip),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = QuickSlateSecondary
            )
        }
    }
}

@Composable
private fun ShoppingListHeroBanner() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF15803D), Color(0xFF4B8B0C), Color(0xFFECFCCB))
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Stylized tilted grocery notepad card
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFEF9C3),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .width(118.dp)
                    .rotate(-4f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text("• Milk 1L", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = QuickGreenDark)
                    Text("• Atta 5kg", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = QuickGreenDark)
                    Text("• Paneer", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = QuickGreenDark)
                    Text("• Hand wash", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = QuickGreenDark)
                }
            }

            // Right: Stylized emerald phone card with tagline
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF84CC16),
                border = BorderStroke(2.dp, QuickGreenDark),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .width(142.dp)
                    .rotate(4f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Write.\nSnap.\nShop.",
                        fontSize = 14.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickGreenDark,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun StepBadge(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = QuickGreen,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = QuickSlate,
            maxLines = 1
        )
    }
}

@Composable
private fun ShoppingListActionTile(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, iconTint.copy(alpha = 0.16f)),
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = QuickSlate,
                textAlign = TextAlign.Center
            )
        }
    }
}
