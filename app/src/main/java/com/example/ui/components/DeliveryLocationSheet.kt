package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.OrderRecord
import com.example.model.SavedAddress
import com.example.model.UserProfile
import com.example.util.DeliveryLocationHelper
import com.example.util.DetectedLocationResult
import com.example.util.LocalitySuggestion
import kotlinx.coroutines.launch

private val LocationSheetBg = Color(0xFF13151B)
private val LocationCardBg = Color(0xFF1C1F28)
private val LocationSearchBg = Color(0xFF1F232E)
private val LocationDividerColor = Color(0xFF2B2F3C)
private val LocationBadgeBg = Color(0xFF14171F)
private val LocationBadgeBorder = Color(0xFF3A3F4E)
private val LocationAccentGreen = Color(0xFF2DBE60)
private val LocationTitleWhite = Color(0xFFF9FAFB)
private val LocationMutedGray = Color(0xFF9CA3AF)
private val LocationIconGold = Color(0xFFEAB308)

@Composable
fun SelectDeliveryLocationModal(
    addresses: List<SavedAddress>,
    orders: List<OrderRecord>,
    userProfile: UserProfile,
    onSelectAddress: (SavedAddress) -> Unit,
    onPinDefaultAddress: (String) -> Unit,
    onSaveAddress: (SavedAddress) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val activeAddress = remember(addresses) {
        addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
    }

    var searchQuery by remember { mutableStateOf("") }
    var areaSuggestions by remember { mutableStateOf<List<LocalitySuggestion>>(emptyList()) }
    var detectedCurrent by remember { mutableStateOf<DetectedLocationResult?>(null) }
    var isFetchingCurrentLocation by remember { mutableStateOf(false) }
    var locationPermissionHint by remember { mutableStateOf<String?>(null) }

    // Sub-modals
    var showAddOrEditModal by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<SavedAddress?>(null) }
    var prefillStreet by remember { mutableStateOf("") }
    var prefillCity by remember { mutableStateOf("") }
    var prefillPincode by remember { mutableStateOf("") }
    var showRequestModal by remember { mutableStateOf(false) }
    var showImportZomatoModal by remember { mutableStateOf(false) }

    // Preload current/nearest location subtitle on open
    LaunchedEffect(activeAddress?.id) {
        detectedCurrent = DeliveryLocationHelper.detectCurrentDeviceLocation(context, activeAddress)
    }

    // Live locality search when typing
    LaunchedEffect(searchQuery) {
        areaSuggestions = if (searchQuery.trim().isNotEmpty()) {
            DeliveryLocationHelper.searchLocalities(context, searchQuery)
        } else {
            emptyList()
        }
    }

    val handleUseCurrentLocationAfterPermission: () -> Unit = {
        scope.launch {
            isFetchingCurrentLocation = true
            val resolved = DeliveryLocationHelper.detectCurrentDeviceLocation(context, activeAddress)
            detectedCurrent = resolved
            isFetchingCurrentLocation = false

            // Check if an existing saved address already matches this street + pincode
            val existingMatch = addresses.firstOrNull {
                it.pincode == resolved.pincode &&
                    it.streetArea.contains(resolved.streetArea.substringBefore(","), ignoreCase = true)
            }
            if (existingMatch != null && resolved.isLiveGps) {
                onSelectAddress(existingMatch)
            } else {
                editingAddress = null
                prefillStreet = resolved.streetArea
                prefillCity = resolved.city
                prefillPincode = resolved.pincode
                showAddOrEditModal = true
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants.values.any { it } || DeliveryLocationHelper.hasLocationPermission(context)
        if (granted) {
            locationPermissionHint = null
            handleUseCurrentLocationAfterPermission()
        } else {
            locationPermissionHint = "Location permission denied — search area or select a saved address"
        }
    }

    val filteredSavedAddresses = remember(addresses, searchQuery) {
        val sorted = addresses.sortedByDescending { it.isDefault }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            sorted
        } else {
            sorted.filter { addr ->
                addr.label.contains(q, ignoreCase = true) ||
                    addr.recipientName.contains(q, ignoreCase = true) ||
                    addr.houseFlat.contains(q, ignoreCase = true) ||
                    addr.streetArea.contains(q, ignoreCase = true) ||
                    addr.city.contains(q, ignoreCase = true) ||
                    addr.pincode.contains(q, ignoreCase = true) ||
                    addr.phone.contains(q)
            }
        }
    }

    if (showAddOrEditModal) {
        AddressFormModal(
            initial = editingAddress,
            defaultPhone = userProfile.phone.ifEmpty { "9876543210" },
            defaultName = userProfile.name.ifEmpty { "Ankit" },
            prefillStreetArea = prefillStreet,
            prefillCity = prefillCity,
            prefillPincode = prefillPincode,
            onDismiss = {
                showAddOrEditModal = false
                editingAddress = null
            },
            onSave = { savedAddr ->
                onSaveAddress(savedAddr)
                showAddOrEditModal = false
                editingAddress = null
                onDismiss()
            }
        )
        return
    }

    if (showRequestModal) {
        RequestAddressModal(
            requesterName = userProfile.name,
            defaultPhone = userProfile.phone.ifEmpty { "9876543210" },
            onDismiss = { showRequestModal = false },
            onAddressParsedAndSaved = { newAddr ->
                onSaveAddress(newAddr)
                showRequestModal = false
                onDismiss()
            }
        )
        return
    }

    if (showImportZomatoModal) {
        ImportZomatoAddressesModal(
            defaultName = userProfile.name.ifEmpty { "Ankit" },
            defaultPhone = userProfile.phone.ifEmpty { "9876543210" },
            existingAddresses = addresses,
            onDismiss = { showImportZomatoModal = false },
            onImportAddresses = { importedList ->
                importedList.forEachIndexed { idx, addr ->
                    onSaveAddress(addr.copy(isDefault = idx == importedList.lastIndex))
                }
                showImportZomatoModal = false
                onDismiss()
            }
        )
        return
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
                .testTag("select_delivery_location_modal"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                // Floating Circular X Close Button centered above sheet (exact match to screenshot)
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF222632),
                    border = BorderStroke(1.dp, LocationBadgeBorder.copy(alpha = 0.7f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .testTag("delivery_location_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Select delivery location",
                            tint = LocationTitleWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Main Dark-Slate Rounded Bottom Sheet
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = LocationSheetBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 480.dp, max = 740.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .testTag("delivery_location_list"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Title: Select delivery location
                        item {
                            Text(
                                text = "Select delivery location",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LocationTitleWhite
                            )
                        }

                        // Search Bar: Search for area, street name...
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = LocationSearchBg,
                                border = BorderStroke(1.dp, LocationDividerColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search area or street",
                                        tint = LocationTitleWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Search for area, street name...",
                                                fontSize = 15.sp,
                                                color = LocationMutedGray
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                color = LocationTitleWhite,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            cursorBrush = SolidColor(LocationAccentGreen),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("delivery_location_search_input")
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = LocationMutedGray,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { searchQuery = "" }
                                        )
                                    }
                                }
                            }
                        }

                        // Live Area / Street Suggestions when customer types in search bar
                        if (areaSuggestions.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = LocationCardBg,
                                    border = BorderStroke(1.dp, LocationAccentGreen.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Matching areas & streets",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = LocationAccentGreen,
                                            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 4.dp)
                                        )
                                        areaSuggestions.forEachIndexed { idx, suggestion ->
                                            if (idx > 0) {
                                                HorizontalDivider(color = LocationDividerColor, thickness = 0.8.dp)
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        editingAddress = null
                                                        prefillStreet = suggestion.streetArea
                                                        prefillCity = suggestion.city
                                                        prefillPincode = suggestion.pincode
                                                        showAddOrEditModal = true
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                                    .testTag("locality_suggestion_${suggestion.id}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.LocationOn,
                                                    contentDescription = null,
                                                    tint = LocationAccentGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = suggestion.title,
                                                        fontSize = 14.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = LocationTitleWhite
                                                    )
                                                    Text(
                                                        text = suggestion.fullSubtitle,
                                                        fontSize = 12.sp,
                                                        color = LocationMutedGray,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = LocationMutedGray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Grouped 3-Action Card: Use current location + Add new address + Request address from someone else
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LocationCardBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // 1. Use current location
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (DeliveryLocationHelper.hasLocationPermission(context)) {
                                                    handleUseCurrentLocationAfterPermission()
                                                } else {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                            .testTag("delivery_use_current_location"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isFetchingCurrentLocation) {
                                            CircularProgressIndicator(
                                                color = LocationAccentGreen,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.MyLocation,
                                                contentDescription = "Use current location",
                                                tint = LocationAccentGreen,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Use current location",
                                                fontSize = 15.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = LocationAccentGreen
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = locationPermissionHint
                                                    ?: detectedCurrent?.displayLine
                                                    ?: activeAddress?.let { "${it.streetArea}, ${it.city}, ${it.pincode}, India" }
                                                    ?: "Tap to detect GPS delivery location",
                                                fontSize = 12.5.sp,
                                                color = if (locationPermissionHint != null) Color(0xFFFBBF24) else LocationMutedGray,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = LocationMutedGray,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    HorizontalDivider(
                                        color = LocationDividerColor,
                                        thickness = 0.8.dp,
                                        modifier = Modifier.padding(start = 52.dp)
                                    )

                                    // 2. Add new address
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                editingAddress = null
                                                prefillStreet = ""
                                                prefillCity = activeAddress?.city ?: "Bengaluru"
                                                prefillPincode = activeAddress?.pincode ?: "560038"
                                                showAddOrEditModal = true
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                            .testTag("delivery_add_new_address"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add new address",
                                            tint = LocationAccentGreen,
                                            modifier = Modifier.size(23.dp)
                                        )
                                        Spacer(Modifier.width(13.dp))
                                        Text(
                                            text = "Add new address",
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LocationAccentGreen,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = LocationMutedGray,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    HorizontalDivider(
                                        color = LocationDividerColor,
                                        thickness = 0.8.dp,
                                        modifier = Modifier.padding(start = 52.dp)
                                    )

                                    // 3. Request address from someone else
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showRequestModal = true }
                                            .padding(horizontal = 14.dp, vertical = 13.dp)
                                            .testTag("delivery_request_address"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        WhatsAppIconBadge(modifier = Modifier.size(30.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = "Request address from someone else",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LocationTitleWhite,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = LocationMutedGray,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Separate Card: Import your addresses from Zomato
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LocationCardBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showImportZomatoModal = true }
                                    .testTag("delivery_import_zomato")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ZomatoBrandBadge(modifier = Modifier.size(30.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "Import your addresses from Zomato",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LocationTitleWhite,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = LocationMutedGray,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        // Section Header: Your saved addresses
                        item {
                            Text(
                                text = "Your saved addresses",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD1D5DB),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        if (filteredSavedAddresses.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = LocationCardBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No saved addresses match \"$searchQuery\". Tap a matching area above or tap '+ Add new address'.",
                                        fontSize = 13.5.sp,
                                        color = LocationMutedGray,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(filteredSavedAddresses, key = { it.id }) { addr ->
                                SavedAddressRichCard(
                                    address = addr,
                                    distanceLabel = DeliveryLocationHelper.formatDistanceBadge(
                                        address = addr,
                                        userLat = detectedCurrent?.latitude,
                                        userLon = detectedCurrent?.longitude
                                    ),
                                    lastOrderedLabel = DeliveryLocationHelper.formatLastOrderedLabel(addr, orders),
                                    canDelete = addresses.size > 1,
                                    onSelect = { onSelectAddress(addr) },
                                    onPinClick = { onPinDefaultAddress(addr.id) },
                                    onEditClick = {
                                        editingAddress = addr
                                        prefillStreet = addr.streetArea
                                        prefillCity = addr.city
                                        prefillPincode = addr.pincode
                                        showAddOrEditModal = true
                                    },
                                    onDeleteClick = { onDeleteAddress(addr.id) },
                                    onShareClick = { DeliveryLocationHelper.shareSavedAddress(context, addr) }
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
private fun SavedAddressRichCard(
    address: SavedAddress,
    distanceLabel: String,
    lastOrderedLabel: String,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onPinClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val categoryIcon = remember(address.label) {
        when (address.label.lowercase()) {
            "home" -> Icons.Outlined.Home
            "work", "office" -> Icons.Outlined.WorkOutline
            else -> Icons.Outlined.Group
        }
    }

    val fullAddressLine = remember(address) {
        buildString {
            append(address.houseFlat)
            if (address.streetArea.isNotBlank()) append(", ${address.streetArea}")
            if (address.landmark.isNotBlank()) append(", ${address.landmark}")
            if (address.city.isNotBlank()) append(", ${address.city}")
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = LocationCardBg,
        border = BorderStroke(
            width = if (address.isDefault) 1.2.dp else 0.8.dp,
            color = if (address.isDefault) LocationAccentGreen.copy(alpha = 0.65f) else LocationDividerColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("saved_address_card_${address.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Left Outlined Badge Box: Gold Category Icon + Distance in km
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LocationBadgeBg,
                    border = BorderStroke(1.dp, LocationBadgeBorder),
                    modifier = Modifier.width(58.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = address.label,
                            tint = LocationIconGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = distanceLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocationTitleWhite,
                            maxLines = 1
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Middle Title + Street + Phone Number
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = address.label,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LocationTitleWhite
                        )
                        if (address.isDefault) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LocationAccentGreen.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "SELECTED",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LocationAccentGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = fullAddressLine,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        color = LocationMutedGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = LocationMutedGray, fontWeight = FontWeight.Normal)) {
                                append("Phone number: ")
                            }
                            withStyle(SpanStyle(color = Color(0xFFE5E7EB), fontWeight = FontWeight.Bold)) {
                                append(address.phone)
                            }
                        },
                        fontSize = 13.5.sp
                    )
                }

                Spacer(Modifier.width(8.dp))

                // Top-Right Circular Pushpin Button
                Surface(
                    shape = CircleShape,
                    color = if (address.isDefault) LocationAccentGreen.copy(alpha = 0.18f) else Color(0xFF252936),
                    border = BorderStroke(
                        0.8.dp,
                        if (address.isDefault) LocationAccentGreen else LocationBadgeBorder
                    ),
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPinClick)
                        .testTag("pin_address_${address.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (address.isDefault) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin address",
                            tint = if (address.isDefault) LocationAccentGreen else LocationTitleWhite,
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(35f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Bottom Action Row: [...] + [Share] on left (aligned with text column), "Last ordered ..." on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 70.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = LocationBadgeBg,
                            border = BorderStroke(1.dp, LocationBadgeBorder),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { showMenu = true }
                                .testTag("more_address_options_${address.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreHoriz,
                                    contentDescription = "Address options",
                                    tint = LocationAccentGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = Color(0xFF252936)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Deliver to this address", color = LocationTitleWhite) },
                                onClick = {
                                    showMenu = false
                                    onSelect()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Edit address", color = LocationTitleWhite) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = LocationAccentGreen)
                                },
                                onClick = {
                                    showMenu = false
                                    onEditClick()
                                }
                            )
                            if (canDelete) {
                                DropdownMenuItem(
                                    text = { Text("Delete address", color = Color(0xFFF87171)) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = Color(0xFFF87171)
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        onDeleteClick()
                                    }
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = LocationBadgeBg,
                        border = BorderStroke(1.dp, LocationBadgeBorder),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onShareClick)
                            .testTag("share_address_${address.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.IosShare,
                                contentDescription = "Share address",
                                tint = LocationAccentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Text(
                    text = lastOrderedLabel,
                    fontSize = 11.5.sp,
                    color = LocationMutedGray,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WhatsAppIconBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF25D366),
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.48f)
            val radius = w * 0.38f

            // White speech bubble circle
            drawCircle(
                color = Color.White,
                radius = radius,
                center = center,
                style = Stroke(width = w * 0.11f)
            )
            // Speech bubble tail bottom-left
            val tail = Path().apply {
                moveTo(w * 0.22f, h * 0.68f)
                lineTo(w * 0.12f, h * 0.88f)
                lineTo(w * 0.36f, h * 0.78f)
                close()
            }
            drawPath(tail, color = Color.White)

            // Handset curve inside bubble
            drawLine(
                color = Color.White,
                start = Offset(w * 0.40f, h * 0.37f),
                end = Offset(w * 0.60f, h * 0.58f),
                strokeWidth = w * 0.12f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ZomatoBrandBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFE23744),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "zomato",
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
