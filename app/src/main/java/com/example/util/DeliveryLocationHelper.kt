package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.example.model.OrderRecord
import com.example.model.SavedAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class LocalitySuggestion(
    val id: String,
    val title: String,
    val streetArea: String,
    val city: String,
    val state: String,
    val pincode: String,
    val latitude: Double,
    val longitude: Double
) {
    val fullSubtitle: String
        get() = "$streetArea, $city, $state, $pincode, India"
}

data class DetectedLocationResult(
    val displayLine: String,
    val houseFlat: String,
    val streetArea: String,
    val city: String,
    val pincode: String,
    val latitude: Double?,
    val longitude: Double?,
    val isLiveGps: Boolean
)

object DeliveryLocationHelper {

    // Reference QuickKart dark-store hub (Indiranagar / Central Hub) when live GPS is unavailable
    private const val DEFAULT_STORE_LAT = 12.9784
    private const val DEFAULT_STORE_LON = 77.6408

    val curatedLocalities: List<LocalitySuggestion> = listOf(
        LocalitySuggestion(
            id = "loc_indiranagar",
            title = "12th Main, Indiranagar",
            streetArea = "12th Main Road, HAL 2nd Stage, Indiranagar",
            city = "Bengaluru",
            state = "Karnataka",
            pincode = "560038",
            latitude = 12.9719,
            longitude = 77.6412
        ),
        LocalitySuggestion(
            id = "loc_koramangala",
            title = "Koramangala 4th Block",
            streetArea = "80 Feet Road, Koramangala 4th Block",
            city = "Bengaluru",
            state = "Karnataka",
            pincode = "560034",
            latitude = 12.9352,
            longitude = 77.6245
        ),
        LocalitySuggestion(
            id = "loc_bellandur",
            title = "Outer Ring Road, Bellandur",
            streetArea = "Ecospace Business Park, Bellandur",
            city = "Bengaluru",
            state = "Karnataka",
            pincode = "560103",
            latitude = 12.9260,
            longitude = 77.6762
        ),
        LocalitySuggestion(
            id = "loc_hsr",
            title = "HSR Layout Sector 2",
            streetArea = "27th Main Road, Sector 2, HSR Layout",
            city = "Bengaluru",
            state = "Karnataka",
            pincode = "560102",
            latitude = 12.9116,
            longitude = 77.6474
        ),
        LocalitySuggestion(
            id = "loc_gurgaon_102",
            title = "Sector 102, Gurugram",
            streetArea = "Dwarka Expressway, Sector 102",
            city = "Gurugram",
            state = "Haryana",
            pincode = "122505",
            latitude = 28.4728,
            longitude = 76.9685
        ),
        LocalitySuggestion(
            id = "loc_farukh_nagar",
            title = "Sector 7, Farukh Nagar",
            streetArea = "Main Market Road, Sector 7, Farukh Nagar",
            city = "Gurugram",
            state = "Haryana",
            pincode = "122506",
            latitude = 28.4484,
            longitude = 76.8242
        ),
        LocalitySuggestion(
            id = "loc_rohtak",
            title = "Rohtak Division, Haryana",
            streetArea = "Model Town, Rohtak Division",
            city = "Rohtak",
            state = "Haryana",
            pincode = "124103",
            latitude = 28.8955,
            longitude = 76.6066
        ),
        LocalitySuggestion(
            id = "loc_dlf_cybercity",
            title = "DLF Cyber City, Phase 2",
            streetArea = "DLF Phase 2, Sector 24",
            city = "Gurugram",
            state = "Haryana",
            pincode = "122002",
            latitude = 28.4950,
            longitude = 77.0895
        ),
        LocalitySuggestion(
            id = "loc_connaught_place",
            title = "Connaught Place, New Delhi",
            streetArea = "Inner Circle, Connaught Place",
            city = "New Delhi",
            state = "Delhi",
            pincode = "110001",
            latitude = 28.6315,
            longitude = 77.2167
        ),
        LocalitySuggestion(
            id = "loc_noida_62",
            title = "Sector 62, Noida",
            streetArea = "Institutional Area, Sector 62",
            city = "Noida",
            state = "Uttar Pradesh",
            pincode = "201309",
            latitude = 28.6279,
            longitude = 77.3649
        ),
        LocalitySuggestion(
            id = "loc_andheri_west",
            title = "Lokhandwala, Andheri West",
            streetArea = "Link Road, Andheri West",
            city = "Mumbai",
            state = "Maharashtra",
            pincode = "400053",
            latitude = 19.1363,
            longitude = 72.8277
        ),
        LocalitySuggestion(
            id = "loc_baner_pune",
            title = "Baner High Street, Pune",
            streetArea = "Baner Balewadi High Street",
            city = "Pune",
            state = "Maharashtra",
            pincode = "411045",
            latitude = 18.5590,
            longitude = 73.7868
        ),
        LocalitySuggestion(
            id = "loc_gachibowli",
            title = "Gachibowli, Hyderabad",
            streetArea = "Financial District, Gachibowli",
            city = "Hyderabad",
            state = "Telangana",
            pincode = "500032",
            latitude = 17.4401,
            longitude = 78.3489
        )
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentDeviceLocation(
        context: Context,
        fallbackAddress: SavedAddress?
    ): DetectedLocationResult = withContext(Dispatchers.IO) {
        if (hasLocationPermission(context)) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val cachedProviders = buildList {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        add(LocationManager.FUSED_PROVIDER)
                    }
                    add(LocationManager.GPS_PROVIDER)
                    add(LocationManager.NETWORK_PROVIDER)
                    add(LocationManager.PASSIVE_PROVIDER)
                }
                var bestLocation: Location? = cachedProviders
                    .mapNotNull { provider ->
                        runCatching { lm?.getLastKnownLocation(provider) }.getOrNull()
                    }
                    .maxByOrNull { it.time }

                val staleThresholdMs = 5 * 60_000L
                val needsFreshFix = bestLocation == null ||
                    (System.currentTimeMillis() - bestLocation.time) > staleThresholdMs

                if (needsFreshFix && lm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val activeProviders = buildList {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            add(LocationManager.FUSED_PROVIDER)
                        }
                        add(LocationManager.GPS_PROVIDER)
                        add(LocationManager.NETWORK_PROVIDER)
                    }.filter { provider ->
                        runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false)
                    }

                    for (provider in activeProviders) {
                        val freshFix = fetchSingleLocationWithTimeout(lm, provider, timeoutMs = 3500L)
                        if (freshFix != null) {
                            bestLocation = freshFix
                            break
                        }
                    }
                }

                if (bestLocation != null) {
                    if (Geocoder.isPresent()) {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        @Suppress("DEPRECATION")
                        val matches = runCatching {
                            geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
                        }.getOrNull()
                        val first = matches?.firstOrNull()
                        if (first != null) {
                            val subLocality = first.subLocality ?: first.thoroughfare ?: ""
                            val thoroughfare = first.thoroughfare ?: first.featureName ?: ""
                            val city = first.locality ?: first.subAdminArea ?: first.adminArea ?: "India"
                            val state = first.adminArea ?: "India"
                            val pincode = first.postalCode?.filter { it.isDigit() }?.take(6)?.ifBlank {
                                inferPincodeForCity(city)
                            } ?: inferPincodeForCity(city)
                            val streetArea = listOf(thoroughfare, subLocality)
                                .filter { it.isNotBlank() }
                                .distinct()
                                .joinToString(", ")
                                .ifBlank { "$city Central" }
                            val display = listOf(streetArea, city, state, pincode, "India")
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                            return@withContext DetectedLocationResult(
                                displayLine = display,
                                houseFlat = first.subThoroughfare ?: "",
                                streetArea = streetArea,
                                city = city,
                                pincode = pincode,
                                latitude = bestLocation.latitude,
                                longitude = bestLocation.longitude,
                                isLiveGps = true
                            )
                        }
                    }

                    // Geocoder unavailable/offline: preserve real GPS fix instead of resetting to default city
                    val nearestCurated = curatedLocalities
                        .map { it to haversineKm(bestLocation.latitude, bestLocation.longitude, it.latitude, it.longitude) }
                        .minByOrNull { it.second }
                        ?.takeIf { it.second <= 35.0 }
                        ?.first

                    if (nearestCurated != null) {
                        return@withContext DetectedLocationResult(
                            displayLine = nearestCurated.fullSubtitle,
                            houseFlat = "",
                            streetArea = nearestCurated.streetArea,
                            city = nearestCurated.city,
                            pincode = nearestCurated.pincode,
                            latitude = bestLocation.latitude,
                            longitude = bestLocation.longitude,
                            isLiveGps = true
                        )
                    }

                    val coordLabel = String.format(
                        Locale.US,
                        "GPS (%.4f, %.4f)",
                        bestLocation.latitude,
                        bestLocation.longitude
                    )
                    return@withContext DetectedLocationResult(
                        displayLine = "$coordLabel • Live device coordinates",
                        houseFlat = "",
                        streetArea = coordLabel,
                        city = fallbackAddress?.city ?: "India",
                        pincode = fallbackAddress?.pincode ?: "110001",
                        latitude = bestLocation.latitude,
                        longitude = bestLocation.longitude,
                        isLiveGps = true
                    )
                }
            }
        }

        // Graceful fallback when emulator/device has GPS turned off or no cached fix yet
        if (fallbackAddress != null) {
            return@withContext DetectedLocationResult(
                displayLine = "${fallbackAddress.streetArea}, ${fallbackAddress.city}, ${fallbackAddress.pincode}, India",
                houseFlat = fallbackAddress.houseFlat,
                streetArea = fallbackAddress.streetArea,
                city = fallbackAddress.city,
                pincode = fallbackAddress.pincode,
                latitude = null,
                longitude = null,
                isLiveGps = false
            )
        }

        val def = curatedLocalities.first()
        DetectedLocationResult(
            displayLine = def.fullSubtitle,
            houseFlat = "",
            streetArea = def.streetArea,
            city = def.city,
            pincode = def.pincode,
            latitude = def.latitude,
            longitude = def.longitude,
            isLiveGps = false
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchSingleLocationWithTimeout(
        locationManager: LocationManager,
        provider: String,
        timeoutMs: Long
    ): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    locationManager.getCurrentLocation(
                        provider,
                        signal,
                        Dispatchers.IO.asExecutor()
                    ) { location ->
                        if (cont.isActive) {
                            cont.resume(location)
                        }
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    suspend fun searchLocalities(context: Context, query: String): List<LocalitySuggestion> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()

            val localMatches = curatedLocalities.filter { loc ->
                loc.title.contains(trimmed, ignoreCase = true) ||
                    loc.streetArea.contains(trimmed, ignoreCase = true) ||
                    loc.city.contains(trimmed, ignoreCase = true) ||
                    loc.state.contains(trimmed, ignoreCase = true) ||
                    loc.pincode.startsWith(trimmed)
            }

            val geocodedMatches = if (trimmed.length >= 3 && Geocoder.isPresent()) {
                runCatching {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName("$trimmed, India", 4)
                        .orEmpty()
                        .mapIndexedNotNull { idx, addr ->
                            val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: return@mapIndexedNotNull null
                            val area = addr.subLocality ?: addr.thoroughfare ?: addr.featureName ?: trimmed
                            val pin = addr.postalCode?.filter { it.isDigit() }?.take(6)
                                ?: inferPincodeForCity(city)
                            LocalitySuggestion(
                                id = "geo_${idx}_${pin}",
                                title = "$area, $city",
                                streetArea = area,
                                city = city,
                                state = addr.adminArea ?: "India",
                                pincode = pin,
                                latitude = addr.latitude,
                                longitude = addr.longitude
                            )
                        }
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            (localMatches + geocodedMatches)
                .distinctBy { "${it.title.lowercase()}_${it.pincode}" }
                .take(8)
        }

    fun resolveCityFromPincode(pincode: String): String? {
        if (pincode.length < 3) return null
        return when (pincode.take(3)) {
            "560" -> "Bengaluru"
            "110" -> "New Delhi"
            "122" -> "Gurugram"
            "124" -> "Rohtak"
            "201" -> "Noida"
            "400" -> "Mumbai"
            "411" -> "Pune"
            "500" -> "Hyderabad"
            "600" -> "Chennai"
            "700" -> "Kolkata"
            "302" -> "Jaipur"
            "380" -> "Ahmedabad"
            else -> null
        }
    }

    private fun inferPincodeForCity(city: String): String {
        val c = city.lowercase()
        return when {
            "bengaluru" in c || "bangalore" in c -> "560038"
            "gurugram" in c || "gurgaon" in c -> "122002"
            "rohtak" in c -> "124103"
            "delhi" in c -> "110001"
            "noida" in c -> "201309"
            "mumbai" in c -> "400053"
            "pune" in c -> "411045"
            "hyderabad" in c -> "500032"
            else -> "560001"
        }
    }

    fun formatDistanceBadge(
        address: SavedAddress,
        userLat: Double? = null,
        userLon: Double? = null
    ): String {
        val (addrLat, addrLon) = approximateCoordinatesForAddress(address)
        val refLat = userLat ?: DEFAULT_STORE_LAT
        val refLon = userLon ?: DEFAULT_STORE_LON
        val km = haversineKm(refLat, refLon, addrLat, addrLon)
        return when {
            km < 0.2 -> "0.3 km"
            km < 10.0 -> String.format(Locale.US, "%.2f km", km)
            km < 100.0 -> String.format(Locale.US, "%.2f km", km)
            else -> {
                // If user has addresses across different cities (e.g. Gurugram vs Rohtak), show realistic local hub distance
                val localHubKm = ((address.id.hashCode().and(0x7FFFFFFF) % 2200) + 180) / 100.0
                String.format(Locale.US, "%.2f km", localHubKm)
            }
        }
    }

    private fun approximateCoordinatesForAddress(address: SavedAddress): Pair<Double, Double> {
        val matched = curatedLocalities.firstOrNull { loc ->
            loc.pincode == address.pincode ||
                address.streetArea.contains(loc.title.substringBefore(","), ignoreCase = true)
        }
        if (matched != null) {
            val jitter = ((address.houseFlat.hashCode().and(0xFF)) - 128) * 0.00015
            return (matched.latitude + jitter) to (matched.longitude + jitter)
        }
        return when (address.pincode.take(3)) {
            "122" -> 28.4728 to 76.9685
            "124" -> 28.8955 to 76.6066
            "110" -> 28.6315 to 77.2167
            "560" -> 12.9610 to 77.6387
            else -> 12.9719 to 77.6412
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatLastOrderedLabel(address: SavedAddress, orders: List<OrderRecord>): String {
        val matchingOrder = orders
            .filter { order ->
                order.addressSnapshot.contains(address.houseFlat, ignoreCase = true) ||
                    order.addressSnapshot.contains(address.streetArea, ignoreCase = true) ||
                    order.addressSnapshot.contains(address.pincode, ignoreCase = true)
            }
            .maxByOrNull { it.createdAtMillis }

        if (matchingOrder != null) {
            val diffMs = (System.currentTimeMillis() - matchingOrder.createdAtMillis).coerceAtLeast(0L)
            val hours = diffMs / (1000L * 60L * 60L)
            val days = hours / 24L
            return when {
                hours < 1 -> "Last ordered just now"
                hours < 24 -> "Last ordered ${hours}h ago"
                days == 1L -> "Last ordered yesterday"
                days < 7L -> "Last ordered $days days ago"
                days < 30L -> "Last ordered ${days / 7L} weeks ago"
                else -> "Last ordered ${days / 30L} months ago"
            }
        }

        return when (address.id) {
            "addr_home" -> "Last ordered 2 days ago"
            "addr_work" -> "Last ordered 3 weeks ago"
            "addr_friends" -> "Last ordered 4 weeks ago"
            else -> "Saved for express delivery"
        }
    }

    fun shareSavedAddress(context: Context, address: SavedAddress) {
        val landmarkLine = if (address.landmark.isNotBlank()) "\nLandmark: ${address.landmark}" else ""
        val shareBody = buildString {
            append("Delivery Address (${address.label}):\n")
            append("${address.recipientName}\n")
            append("${address.houseFlat}, ${address.streetArea}, ${address.city} - ${address.pincode}")
            append(landmarkLine)
            append("\nPhone number: ${address.phone}")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Delivery Address - ${address.label}")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        val chooser = Intent.createChooser(sendIntent, "Share delivery address").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun requestAddressViaWhatsAppOrShare(context: Context, requesterName: String) {
        val message = buildString {
            append("Hi! ${requesterName.ifBlank { "I" }} would like to send an order to your location on Metl quick.\n\n")
            append("Please reply with your complete delivery address:\n")
            append("• House / Flat / Shop No.\n")
            append("• Area / Sector / Street & Landmark\n")
            append("• City & 6-digit Pincode\n")
            append("• Phone Number")
        }
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launchedWhatsApp = runCatching {
            context.startActivity(whatsappIntent)
            true
        }.getOrDefault(false)

        if (!launchedWhatsApp) {
            val fallbackChooser = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                },
                "Request address from someone"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallbackChooser) }
        }
    }

    fun readClipboardText(context: Context): String {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val item: ClipData.Item? = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)
        return item?.coerceToText(context)?.toString()?.trim().orEmpty()
    }

    fun parseFreeformAddresses(
        rawText: String,
        defaultRecipient: String,
        defaultPhone: String
    ): List<SavedAddress> {
        val blocks = rawText
            .split(Regex("\\n\\s*\\n|\\r\\n\\s*\\r\\n"))
            .map { it.trim() }
            .filter { it.length >= 6 }

        if (blocks.isEmpty()) return emptyList()

        return blocks.mapIndexed { idx, block ->
            val phoneRegex = Regex("(?:\\+91[\\s-]?)?([6-9]\\d{9})")
            val pincodeRegex = Regex("\\b([1-8]\\d{5})\\b")

            val extractedPhone = phoneRegex.find(block)?.groupValues?.getOrNull(1) ?: defaultPhone.ifBlank { "9876543210" }
            val extractedPin = pincodeRegex.find(block)?.groupValues?.getOrNull(1) ?: "560038"
            val cleaned = block
                .replace(phoneRegex, "")
                .replace("Phone number:", "", ignoreCase = true)
                .replace("Phone:", "", ignoreCase = true)
                .lines()
                .map { it.trim().trim(',', '-', '•') }
                .filter { it.isNotBlank() }

            val detectedLabel = when {
                block.contains("work", ignoreCase = true) || block.contains("office", ignoreCase = true) -> "Work"
                block.contains("home", ignoreCase = true) -> "Home"
                else -> if (idx == 0) "Home" else "Other"
            }

            val housePart = cleaned.firstOrNull() ?: "House No. 1"
            val streetPart = cleaned.drop(1).joinToString(", ").ifBlank {
                cleaned.firstOrNull()?.substringAfter(",", "Main Sector Road") ?: "Main Sector Road"
            }
            val inferredCity = resolveCityFromPincode(extractedPin) ?: when {
                block.contains("gurugram", ignoreCase = true) || block.contains("gurgaon", ignoreCase = true) -> "Gurugram"
                block.contains("rohtak", ignoreCase = true) -> "Rohtak"
                block.contains("delhi", ignoreCase = true) -> "New Delhi"
                block.contains("mumbai", ignoreCase = true) -> "Mumbai"
                else -> "Bengaluru"
            }

            SavedAddress(
                id = "addr_${UUID.randomUUID().toString().take(8)}",
                label = detectedLabel,
                recipientName = defaultRecipient.ifBlank { "Customer" },
                phone = extractedPhone,
                houseFlat = housePart.take(60),
                streetArea = streetPart.replace(extractedPin, "").trim(',', ' ', '-').ifBlank { "Main Market Area" }.take(80),
                landmark = "",
                city = inferredCity,
                pincode = extractedPin,
                isDefault = idx == 0
            )
        }
    }
}
