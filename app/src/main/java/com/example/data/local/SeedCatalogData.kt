package com.example.data.local

import com.example.model.Brand
import com.example.model.Category
import com.example.model.DeliverySlot
import com.example.model.OrderLineItem
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.SavedAddress
import com.example.model.StoreConfig
import com.example.model.UserProfile

/**
 * Clean source of wholesale seed data for QuickKart.
 * All 1,309 SKUs come strictly from the 63 CP Wholesale India (LOTS) purchase bills,
 * priced at MRP (sellingPrice = mrp, 0% discount) while retaining invoice purchase
 * costs (excl. and incl. GST) for store reference.
 */
object SeedCatalogData {

    val categories: List<Category> by lazy {
        listOf(
            Category("cat_veg", "Fresh Vegetables", "Farm-picked daily", "veg", 0xFFE8F7EA, 1),
            Category("cat_fruits", "Fresh Fruits", "Seasonal & sweet", "fruits", 0xFFFFF1E6, 2),
            Category("cat_dairy", "Dairy & Bread", "Milk, curd, eggs", "dairy", 0xFFE8F3FF, 3),
            Category("cat_staples", "Atta, Rice & Dal", "Kitchen staples", "staples", 0xFFFEF6E4, 4),
            Category("cat_oil", "Masala & Oil", "Spices & ghee", "spices", 0xFFFFEBEB, 5),
            Category("cat_snacks", "Snacks & Namkeen", "Chips & bhujia", "snacks", 0xFFFFF4DE, 6),
            Category("cat_drinks", "Tea, Coffee & Juice", "Chai & coolers", "drinks", 0xFFEAF7F5, 7),
            Category("cat_bakery", "Biscuits & Cakes", "Cookies & rusks", "bakery", 0xFFFCEEF5, 8),
            Category("cat_breakfast", "Breakfast & Oats", "Cereals & spreads", "breakfast", 0xFFF0F4FF, 9),
            Category("cat_frozen", "Ice Cream & Frozen", "Tubs & momos", "frozen", 0xFFECF8FF, 10),
            Category("cat_cleaning", "Home & Cleaning", "Detergents & wipes", "cleaning", 0xFFECFDF5, 11),
            Category("cat_personal", "Personal Care", "Bath, hair & oral", "personal", 0xFFF5EEFF, 12)
        )
    }

    val brands: List<Brand> by lazy { SeedManufacturerData.brands }

    val products: List<Product> by lazy {
        InvoiceCatalogPart1.items +
            InvoiceCatalogPart2.items +
            InvoiceCatalogPart3.items +
            InvoiceCatalogPart4.items +
            InvoiceCatalogPart5.items +
            InvoiceCatalogPart6.items +
            InvoiceCatalogPart7.items +
            InvoiceCatalogPart8.items
    }

    val defaultAddresses: List<SavedAddress> = listOf(
        SavedAddress(
            id = "addr_home",
            label = "Home",
            recipientName = "Ankit",
            phone = "9876543210",
            houseFlat = "Flat 402, Greenview Residency",
            streetArea = "12th Main, Indiranagar",
            landmark = "Near Metro Station",
            city = "Bengaluru",
            pincode = "560038",
            isDefault = true
        ),
        SavedAddress(
            id = "addr_work",
            label = "Work",
            recipientName = "Ankit",
            phone = "9876543210",
            houseFlat = "Floor 6, Horizon Tech Park",
            streetArea = "Outer Ring Road, Bellandur",
            landmark = "Opposite EcoSpace",
            city = "Bengaluru",
            pincode = "560103",
            isDefault = false
        ),
        SavedAddress(
            id = "addr_friends",
            label = "Mahendra",
            recipientName = "Mahendra",
            phone = "8607704884",
            houseFlat = "Shop no. 2",
            streetArea = "Sector 7, Farukh Nagar",
            landmark = "Main Market",
            city = "Gurugram",
            pincode = "122506",
            isDefault = false
        )
    )

    val defaultDeliverySlots: List<DeliverySlot> = listOf(
        DeliverySlot("slot_express", "Express 10-Min", "Arrives in 10–15 mins", 0.0, isExpress = true, isEnabled = true),
        DeliverySlot("slot_evening", "Today Evening", "6:00 PM – 8:00 PM", 0.0, isExpress = false, isEnabled = true),
        DeliverySlot("slot_morning", "Tomorrow Morning", "7:00 AM – 9:00 AM", 0.0, isExpress = false, isEnabled = true),
        DeliverySlot("slot_afternoon", "Tomorrow Afternoon", "12:00 PM – 2:00 PM", 0.0, isExpress = false, isEnabled = true)
    )

    val defaultStoreConfig = StoreConfig(
        baseDeliveryFee = 25.0,
        freeDeliveryThreshold = 199.0,
        etaMinutes = 10,
        promoBannerText = "Free delivery on orders ₹199+"
    )

    val defaultUserProfile = UserProfile(
        phone = "9876543210",
        name = "Ankit",
        email = "ankit@example.in",
        walletBalance = 450.0,
        notificationsEnabled = true,
        isLoggedIn = true
    )

    val sampleOrders: List<OrderRecord> by lazy {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        val hour = 3_600_000L
        listOf(
            OrderRecord(
                id = "QK-84958",
                createdAtMillis = now - hour * 3,
                status = OrderStatus.OUT_FOR_DELIVERY,
                addressSnapshot = "Flat 402, Greenview Residency, 12th Main, Indiranagar, Bengaluru - 560038",
                deliverySlotLabel = "Express 10-Min (10–15 mins)",
                paymentMethodLabel = "Metl quick Wallet",
                paymentRef = "DEMO_WALLET_318022",
                items = listOf(
                    OrderLineItem("art_104540356", "Coca-Cola Classic Can 330 ml (Pack of 24)", "art_104540356_v1", "330 ml PK24", 960.0, 930.41, 1, "juice", 0xFFFFE4E6, "ACTIVE"),
                    OrderLineItem("art_103683696", "Dove Cream Beauty Bathing Soap 75 g (Pack of 3)", "art_103683696_v1", "75 g PK3", 150.0, 127.18, 2, "soap", 0xFFF5EEFF, "ACTIVE")
                ),
                itemTotal = 1184.77,
                deliveryFee = 0.0,
                totalSavings = 75.23,
                grandTotal = 1184.77,
                expectedDeliveryMillis = now + 900_000L
            ),
            OrderRecord(
                id = "QK-84942",
                createdAtMillis = now - hour * 8,
                status = OrderStatus.PACKING,
                addressSnapshot = "Flat 402, Greenview Residency, 12th Main, Indiranagar, Bengaluru - 560038",
                deliverySlotLabel = "Evening Slot (06:00 PM – 09:00 PM)",
                paymentMethodLabel = "Cash on Delivery",
                paymentRef = "COD_84942",
                items = listOf(
                    OrderLineItem("art_103669056", "Aashirvaad Atta Multigrains PP 5 kg", "art_103669056_v1", "5 kg", 360.0, 320.60, 2, "atta", 0xFFFEF6E4, "ACTIVE"),
                    OrderLineItem("art_103676321", "Brooke Bond Red Label Tea 1 kg", "art_103676321_v1", "1 kg", 440.0, 378.12, 1, "tea", 0xFFFFF3E0, "ACTIVE"),
                    OrderLineItem("art_103676096", "Bisleri Mineral Water 1 L (Pack of 12)", "art_103676096_v1", "1 L PK12", 240.0, 122.82, 2, "beverages", 0xFFE0F2FE, "ACTIVE")
                ),
                itemTotal = 1264.96,
                deliveryFee = 0.0,
                totalSavings = 375.04,
                grandTotal = 1264.96,
                expectedDeliveryMillis = now + hour * 4
            ),
            OrderRecord(
                id = "QK-84921",
                createdAtMillis = now - day * 2,
                status = OrderStatus.DELIVERED,
                addressSnapshot = "Flat 402, Greenview Residency, 12th Main, Indiranagar, Bengaluru - 560038",
                deliverySlotLabel = "Morning Slot (08:00 AM – 11:00 AM)",
                paymentMethodLabel = "UPI (GPay / PhonePe)",
                paymentRef = "DEMO_UPI_992841",
                items = listOf(
                    OrderLineItem("art_104451753", "Haldiram Bhujia 400 g", "art_104451753_v1", "400 g", 125.0, 103.61, 2, "namkeen", 0xFFFFF4DE, "DELIVERED"),
                    OrderLineItem("art_103686263", "Fortune Chakki Fresh Atta PP 10 kg", "art_103686263_v1", "10 kg", 470.0, 394.16, 1, "atta", 0xFFFEF6E4, "DELIVERED"),
                    OrderLineItem("art_103720807", "Haldiram Chips Pudina Treat 60 g", "art_103720807_v1", "60 g", 20.0, 16.94, 2, "snacks", 0xFFFFF4DE, "DELIVERED"),
                    OrderLineItem("art_103675503", "Brooke Bond Taj Mahal Tea 250 g", "art_103675503_v1", "250 g", 195.0, 165.24, 1, "tea", 0xFFFFF3E0, "DELIVERED")
                ),
                itemTotal = 800.50,
                deliveryFee = 0.0,
                totalSavings = 154.50,
                grandTotal = 800.50,
                expectedDeliveryMillis = now - day * 2 + hour * 2,
                deliveredAtMillis = now - day * 2 + hour * 2
            ),
            OrderRecord(
                id = "QK-84877",
                createdAtMillis = now - day * 5,
                status = OrderStatus.CANCELLED,
                addressSnapshot = "Flat 402, Greenview Residency, 12th Main, Indiranagar, Bengaluru - 560038",
                deliverySlotLabel = "Express 10-Min (10–15 mins)",
                paymentMethodLabel = "UPI (GPay / PhonePe)",
                paymentRef = "DEMO_UPI_884210",
                items = listOf(
                    OrderLineItem("art_104519187", "Haldiram Gupshup Peanut 38 g (Pack of 12)", "art_104519187_v1", "38 g PK12", 120.0, 100.25, 2, "namkeen", 0xFFFFF4DE, "CANCELLED"),
                    OrderLineItem("art_103667426", "Haldiram Aloo Bhujia 420 g (400 g + 20 g)", "art_103667426_v1", "420 g", 110.0, 92.22, 2, "namkeen", 0xFFFFF4DE, "CANCELLED")
                ),
                itemTotal = 384.94,
                deliveryFee = 0.0,
                totalSavings = 75.06,
                grandTotal = 384.94,
                expectedDeliveryMillis = now - day * 5 + 900_000L
            ),
            OrderRecord(
                id = "QK-84852",
                createdAtMillis = now - day * 7,
                status = OrderStatus.RETURNED,
                addressSnapshot = "Flat 402, Greenview Residency, 12th Main, Indiranagar, Bengaluru - 560038",
                deliverySlotLabel = "Morning Slot (08:00 AM – 11:00 AM)",
                paymentMethodLabel = "Cash on Delivery",
                paymentRef = "COD_84852",
                items = listOf(
                    OrderLineItem("art_103675503", "Brooke Bond Taj Mahal Tea 250 g", "art_103675503_v1", "250 g", 195.0, 165.24, 2, "tea", 0xFFFFF3E0, "RETURNED"),
                    OrderLineItem("art_103720807", "Haldiram Chips Pudina Treat 60 g", "art_103720807_v1", "60 g", 20.0, 16.94, 3, "snacks", 0xFFFFF4DE, "RETURNED")
                ),
                itemTotal = 381.30,
                deliveryFee = 0.0,
                totalSavings = 68.70,
                grandTotal = 381.30,
                expectedDeliveryMillis = now - day * 7 + hour * 3,
                deliveredAtMillis = now - day * 7 + hour * 3,
                returnReason = "Outer seal damaged in transit"
            )
        )
    }
}
