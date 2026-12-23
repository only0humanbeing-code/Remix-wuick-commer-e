package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.SavedAddress
import com.example.util.DeliveryLocationHelper
import kotlinx.coroutines.launch
import java.util.UUID

private val SheetDarkBg = Color(0xFF14161D)
private val SheetCardBg = Color(0xFF1E212B)
private val SheetOutline = Color(0xFF2E3342)
private val SheetGreen = Color(0xFF2DBE60)
private val SheetTextPrimary = Color(0xFFF9FAFB)
private val SheetTextSecondary = Color(0xFF9CA3AF)
private val SheetGold = Color(0xFFEAB308)

private enum class AddressCategoryOption(val tag: String, val icon: ImageVector) {
    HOME("Home", Icons.Outlined.Home),
    WORK("Work", Icons.Outlined.WorkOutline),
    FRIENDS("Friends & Family", Icons.Outlined.Group),
    OTHER("Other", Icons.Outlined.LocationOn)
}

@Composable
fun AddressFormModal(
    initial: SavedAddress?,
    defaultPhone: String,
    defaultName: String,
    prefillStreetArea: String = "",
    prefillCity: String = "",
    prefillPincode: String = "",
    onDismiss: () -> Unit,
    onSave: (SavedAddress) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val initialCategory = remember(initial) {
        when (initial?.label?.lowercase()) {
            null, "home" -> AddressCategoryOption.HOME
            "work", "office" -> AddressCategoryOption.WORK
            "other" -> AddressCategoryOption.OTHER
            else -> AddressCategoryOption.FRIENDS
        }
    }

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var customTitle by remember {
        mutableStateOf(
            if (initial != null && initialCategory == AddressCategoryOption.FRIENDS &&
                !initial.label.equals("Friends & Family", ignoreCase = true)
            ) {
                initial.label
            } else {
                ""
            }
        )
    }
    var recipient by remember { mutableStateOf(initial?.recipientName ?: defaultName) }
    var phone by remember { mutableStateOf(initial?.phone ?: defaultPhone) }
    var house by remember { mutableStateOf(initial?.houseFlat ?: "") }
    var street by remember {
        mutableStateOf(
            initial?.streetArea?.ifBlank { prefillStreetArea } ?: prefillStreetArea
        )
    }
    var landmark by remember { mutableStateOf(initial?.landmark ?: "") }
    var city by remember {
        mutableStateOf(
            initial?.city?.ifBlank { prefillCity.ifBlank { "Bengaluru" } }
                ?: prefillCity.ifBlank { "Bengaluru" }
        )
    }
    var pincode by remember {
        mutableStateOf(
            initial?.pincode?.ifBlank { prefillPincode.ifBlank { "560038" } }
                ?: prefillPincode.ifBlank { "560038" }
        )
    }
    var isDetectingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
    var showValidationHint by remember { mutableStateOf(false) }

    val applyDetectedLocation: () -> Unit = {
        scope.launch {
            isDetectingGps = true
            val detected = DeliveryLocationHelper.detectCurrentDeviceLocation(context, initial)
            if (detected.houseFlat.isNotBlank() && house.isBlank()) {
                house = detected.houseFlat
            }
            street = detected.streetArea
            city = detected.city
            pincode = detected.pincode
            gpsStatusMessage = if (detected.isLiveGps) {
                "Auto-filled from live GPS: ${detected.displayLine}"
            } else {
                "Filled nearest serviceable area: ${detected.displayLine}"
            }
            isDetectingGps = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants.values.any { it } || DeliveryLocationHelper.hasLocationPermission(context)
        if (granted) {
            applyDetectedLocation()
        } else {
            gpsStatusMessage = "Location permission denied — please enter your address manually"
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = SheetTextPrimary,
        unfocusedTextColor = SheetTextPrimary,
        focusedContainerColor = SheetCardBg,
        unfocusedContainerColor = SheetCardBg,
        focusedBorderColor = SheetGreen,
        unfocusedBorderColor = SheetOutline,
        focusedLabelColor = SheetGreen,
        unfocusedLabelColor = SheetTextSecondary,
        cursorColor = SheetGreen
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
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
                // Floating X Close Button above Sheet
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF242834),
                    border = BorderStroke(1.dp, SheetOutline),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .testTag("address_form_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close address form",
                            tint = SheetTextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = SheetDarkBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 680.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (initial == null) "Enter complete address" else "Edit delivery address",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SheetTextPrimary
                        )
                        Text(
                            text = "Accurate house, floor & landmark details ensure 10-minute doorstep delivery",
                            fontSize = 12.5.sp,
                            color = SheetTextSecondary
                        )

                        // GPS Auto-Fill Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SheetGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SheetGreen.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (DeliveryLocationHelper.hasLocationPermission(context)) {
                                        applyDetectedLocation()
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                }
                                .testTag("address_form_use_gps_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isDetectingGps) {
                                    CircularProgressIndicator(
                                        color = SheetGreen,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = "Detect current location",
                                        tint = SheetGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Use current location to auto-fill",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SheetGreen
                                    )
                                    gpsStatusMessage?.let { statusMsg ->
                                        Text(
                                            text = statusMsg,
                                            fontSize = 11.5.sp,
                                            color = SheetTextSecondary,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        // Save Address As Category Selector
                        Text(
                            text = "Save address as *",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SheetTextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AddressCategoryOption.entries.forEach { option ->
                                val selected = selectedCategory == option
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) SheetGreen.copy(alpha = 0.18f) else SheetCardBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) SheetGreen else SheetOutline
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedCategory = option }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = option.icon,
                                            contentDescription = null,
                                            tint = if (selected) SheetGold else SheetTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if (option == AddressCategoryOption.FRIENDS) "Friends" else option.tag,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) SheetTextPrimary else SheetTextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedCategory == AddressCategoryOption.FRIENDS || selectedCategory == AddressCategoryOption.OTHER) {
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = {
                                    Text(
                                        if (selectedCategory == AddressCategoryOption.FRIENDS) {
                                            "Person's Name / Title (e.g. Mahendra, Parents)"
                                        } else {
                                            "Custom Label (e.g. Hostel, Gym, Shop)"
                                        }
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = house,
                            onValueChange = {
                                house = it
                                showValidationHint = false
                            },
                            label = { Text("Flat / House no. / Floor / Building *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("address_house_input")
                        )

                        OutlinedTextField(
                            value = street,
                            onValueChange = {
                                street = it
                                showValidationHint = false
                            },
                            label = { Text("Area / Sector / Street / Locality *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("address_street_input")
                        )

                        OutlinedTextField(
                            value = landmark,
                            onValueChange = { landmark = it },
                            label = { Text("Nearby Landmark (Optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = pincode,
                                onValueChange = { raw ->
                                    val cleanPin = raw.filter { it.isDigit() }.take(6)
                                    pincode = cleanPin
                                    DeliveryLocationHelper.resolveCityFromPincode(cleanPin)?.let { autoCity ->
                                        city = autoCity
                                    }
                                },
                                label = { Text("Pincode *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                modifier = Modifier.weight(1.2f)
                            )
                        }

                        Text(
                            text = "Receiver's details for delivery update",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SheetTextSecondary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = recipient,
                                onValueChange = { recipient = it },
                                label = { Text("Receiver's Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                                label = { Text("Phone (10 digits)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                modifier = Modifier.weight(1.1f)
                            )
                        }

                        if (showValidationHint) {
                            Text(
                                text = "Please enter your House/Flat number and Area/Sector so our partner can find you.",
                                fontSize = 12.sp,
                                color = Color(0xFFF87171)
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Button(
                            onClick = {
                                if (house.isBlank() && street.isBlank()) {
                                    showValidationHint = true
                                    return@Button
                                }
                                val resolvedLabel = when (selectedCategory) {
                                    AddressCategoryOption.HOME -> "Home"
                                    AddressCategoryOption.WORK -> "Work"
                                    AddressCategoryOption.FRIENDS -> customTitle.trim().ifBlank {
                                        recipient.trim().ifBlank { "Friends & Family" }
                                    }
                                    AddressCategoryOption.OTHER -> customTitle.trim().ifBlank { "Other" }
                                }
                                val saved = SavedAddress(
                                    id = initial?.id ?: "addr_${UUID.randomUUID().toString().take(8)}",
                                    label = resolvedLabel,
                                    recipientName = recipient.trim().ifBlank { defaultName.ifBlank { "Customer" } },
                                    phone = phone.trim().ifBlank { defaultPhone.ifBlank { "9876543210" } },
                                    houseFlat = house.trim().ifBlank { "House No. 1" },
                                    streetArea = street.trim().ifBlank { "Main Sector Road" },
                                    landmark = landmark.trim(),
                                    city = city.trim().ifBlank { "Bengaluru" },
                                    pincode = pincode.trim().ifBlank { "560038" },
                                    isDefault = true
                                )
                                onSave(saved)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SheetGreen),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_address_submit_button")
                        ) {
                            Text(
                                text = "Save Address",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RequestAddressModal(
    requesterName: String,
    defaultPhone: String,
    onDismiss: () -> Unit,
    onAddressParsedAndSaved: (SavedAddress) -> Unit
) {
    val context = LocalContext.current
    var pastedAddressText by remember { mutableStateOf("") }
    var parseFeedback by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = SheetDarkBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Request address from someone",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SheetTextPrimary
                        )
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = SheetTextSecondary)
                        }
                    }

                    Text(
                        text = "Ordering for a friend or family member? Ask them on WhatsApp, or paste the address message they sent you below.",
                        fontSize = 13.sp,
                        color = SheetTextSecondary
                    )

                    Button(
                        onClick = {
                            DeliveryLocationHelper.requestAddressViaWhatsAppOrShare(context, requesterName)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("send_whatsapp_address_request_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Ask via WhatsApp / Share Link",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Received their reply? Paste it here:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SheetTextPrimary
                        )
                        TextButton(
                            onClick = {
                                val clip = DeliveryLocationHelper.readClipboardText(context)
                                if (clip.isNotBlank()) {
                                    pastedAddressText = clip
                                    parseFeedback = "Pasted from clipboard"
                                } else {
                                    parseFeedback = "Clipboard is empty — type or paste below"
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = null,
                                tint = SheetGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Paste Clipboard", color = SheetGreen, fontSize = 12.5.sp)
                        }
                    }

                    OutlinedTextField(
                        value = pastedAddressText,
                        onValueChange = { pastedAddressText = it },
                        placeholder = {
                            Text(
                                "e.g. Shop no. 2, Sector 7, Farukh Nagar, Gurugram 122506, Phone 8607704884",
                                fontSize = 12.5.sp,
                                color = SheetTextSecondary
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SheetTextPrimary,
                            unfocusedTextColor = SheetTextPrimary,
                            focusedContainerColor = SheetCardBg,
                            unfocusedContainerColor = SheetCardBg,
                            focusedBorderColor = SheetGreen,
                            unfocusedBorderColor = SheetOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paste_shared_address_input")
                    )

                    parseFeedback?.let { feedback ->
                        Text(text = feedback, fontSize = 12.sp, color = SheetGreen)
                    }

                    Button(
                        onClick = {
                            val parsed = DeliveryLocationHelper.parseFreeformAddresses(
                                rawText = pastedAddressText,
                                defaultRecipient = "Friend",
                                defaultPhone = defaultPhone
                            ).firstOrNull()
                            if (parsed != null) {
                                onAddressParsedAndSaved(parsed.copy(label = "Friends & Family", isDefault = true))
                            } else {
                                parseFeedback = "Please paste a valid street/house address first."
                            }
                        },
                        enabled = pastedAddressText.trim().length >= 6,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SheetGreen),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_pasted_address_button")
                    ) {
                        Text("Save Shared Address & Deliver Here", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ImportZomatoAddressesModal(
    defaultName: String,
    defaultPhone: String,
    existingAddresses: List<SavedAddress>,
    onDismiss: () -> Unit,
    onImportAddresses: (List<SavedAddress>) -> Unit
) {
    val context = LocalContext.current
    var clipboardRaw by remember { mutableStateOf("") }

    val readyCandidates = remember(defaultName, defaultPhone, existingAddresses) {
        val presets = listOf(
            SavedAddress(
                id = "addr_zomato_home1",
                label = "Home",
                recipientName = defaultName.ifBlank { "Ankit" },
                phone = defaultPhone.ifBlank { "9050872666" },
                houseFlat = "Zudio Entry Gate No. 1",
                streetArea = "Sector 102",
                landmark = "Near Dwarka Expressway",
                city = "Gurugram",
                pincode = "122505",
                isDefault = false
            ),
            SavedAddress(
                id = "addr_zomato_home2",
                label = "Home",
                recipientName = defaultName.ifBlank { "Ankit" },
                phone = defaultPhone.ifBlank { "9050872666" },
                houseFlat = "House No. 1",
                streetArea = "Sector 102",
                landmark = "Main Sector Road",
                city = "Gurugram",
                pincode = "122505",
                isDefault = false
            )
        )
        presets.filter { candidate ->
            existingAddresses.none {
                it.houseFlat.equals(candidate.houseFlat, ignoreCase = true) &&
                    it.streetArea.equals(candidate.streetArea, ignoreCase = true)
            }
        }
    }

    val selectedIds = remember(readyCandidates) {
        mutableStateListOf<String>().apply { addAll(readyCandidates.map { it.id }) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = SheetDarkBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Import your addresses from Zomato",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SheetTextPrimary
                        )
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = SheetTextSecondary)
                        }
                    }

                    Text(
                        text = "Select linked addresses saved with +91 ${defaultPhone.ifBlank { "9876543210" }} or paste copied address text below:",
                        fontSize = 12.5.sp,
                        color = SheetTextSecondary
                    )

                    readyCandidates.forEach { addr ->
                        val checked = addr.id in selectedIds
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SheetCardBg,
                            border = BorderStroke(1.dp, if (checked) SheetGreen else SheetOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (checked) selectedIds.remove(addr.id) else selectedIds.add(addr.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) selectedIds.add(addr.id) else selectedIds.remove(addr.id)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = SheetGreen)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(addr.label, fontWeight = FontWeight.Bold, color = SheetTextPrimary)
                                    Text(
                                        "${addr.houseFlat}, ${addr.streetArea}, ${addr.city}",
                                        fontSize = 12.5.sp,
                                        color = SheetTextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (checked) SheetGreen else SheetOutline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Or paste copied Zomato address:",
                            fontSize = 12.5.sp,
                            color = SheetTextSecondary
                        )
                        TextButton(onClick = {
                            clipboardRaw = DeliveryLocationHelper.readClipboardText(context)
                        }) {
                            Text("Paste Clipboard", color = SheetGreen, fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = clipboardRaw,
                        onValueChange = { clipboardRaw = it },
                        placeholder = {
                            Text("Paste copied address lines (optional)", fontSize = 12.5.sp, color = SheetTextSecondary)
                        },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SheetTextPrimary,
                            unfocusedTextColor = SheetTextPrimary,
                            focusedContainerColor = SheetCardBg,
                            unfocusedContainerColor = SheetCardBg,
                            focusedBorderColor = SheetGreen,
                            unfocusedBorderColor = SheetOutline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val chosenPresets = readyCandidates.filter { it.id in selectedIds }
                            val parsedClipboard = DeliveryLocationHelper.parseFreeformAddresses(
                                rawText = clipboardRaw,
                                defaultRecipient = defaultName,
                                defaultPhone = defaultPhone
                            )
                            val combined = chosenPresets + parsedClipboard
                            if (combined.isNotEmpty()) {
                                onImportAddresses(combined)
                            } else {
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE23744)),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_import_zomato_button")
                    ) {
                        Text(
                            text = "Import Selected Addresses",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
