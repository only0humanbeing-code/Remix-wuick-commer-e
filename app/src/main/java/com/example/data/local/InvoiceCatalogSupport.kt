package com.example.data.local

import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.ProductVariant
import kotlin.math.ceil

internal object InvoiceCatalogSupport {

    fun reviewsFor(name: String, baseRating: Double): List<ProductReview> = listOf(
        ProductReview(
            id = "rev_${name.hashCode()}_1",
            authorName = "Priya Nair",
            rating = (baseRating + 0.2).coerceAtMost(5.0),
            comment = "Authentic $name delivered fresh and sealed from store.",
            dateLabel = "2 days ago",
            isVerified = true
        ),
        ProductReview(
            id = "rev_${name.hashCode()}_2",
            authorName = "Rohan Kulkarni",
            rating = baseRating.coerceAtLeast(3.8),
            comment = "Genuine wholesale pack quality and quick doorstep delivery.",
            dateLabel = "5 days ago",
            isVerified = true
        )
    )

    fun smartMrp(costIncTax: Double, packLabel: String): Double {
        if (costIncTax <= 0.0) return 0.0
        val upper = packLabel.uppercase()
        if ("PK12" in upper && costIncTax in 40.0..110.0) return 120.0
        if ("PK24" in upper && costIncTax in 200.0..235.0) return 240.0
        if ("PK48" in upper && costIncTax in 190.0..235.0) return 240.0
        if ("PK24" in upper && costIncTax in 850.0..950.0) return 960.0
        if (costIncTax in 15.0..18.5) return 20.0
        if (costIncTax in 21.0..26.5) return 30.0
        if (costIncTax in 27.0..33.0) return 35.0
        if (costIncTax in 34.0..41.5) return 45.0
        if (costIncTax in 42.0..51.0) return 55.0
        val raw = ceil(costIncTax * 1.18)
        return when {
            raw <= 25.0 -> raw
            raw <= 100.0 -> (ceil(raw / 5.0) * 5.0)
            else -> (ceil(raw / 10.0) * 10.0)
        }.coerceAtLeast(ceil(costIncTax))
    }

    @Suppress("LongParameterList")
    fun inv(
        articleNo: String,
        name: String,
        hsnCode: String,
        packLabel: String,
        qty: Int,
        costExclTax: Double,
        costIncTax: Double,
        gstPercent: Double,
        lastInvoiceNo: String,
        lastInvoiceDate: String,
        categoryId: String,
        brandId: String,
        subBrand: String,
        shopCategory: String,
        subCategory: String,
        imageKey: String,
        colorHex: Long = 0xFFFFF4DE,
        mrpOverride: Double? = null,
        isFeatured: Boolean = false,
        uom: String = "EA",
        cessPercent: Double = 0.0,
        description: String = "",
        isVeg: Boolean = true
    ): Product {
        val pid = "art_$articleNo"
        val mrp = (mrpOverride ?: smartMrp(costIncTax, packLabel)).coerceAtLeast(costIncTax)
        val taxLabel = if (cessPercent > 0.0) {
            "${gstPercent.toInt()}% GST + ${cessPercent.toInt()}% Cess"
        } else {
            "${gstPercent.toInt()}% GST"
        }
        val desc = description.ifBlank {
            "$name • Art #$articleNo • HSN $hsnCode ($taxLabel). Stocked from bill $lastInvoiceNo."
        }
        return Product(
            id = pid,
            name = name,
            description = desc,
            categoryId = categoryId,
            brandId = brandId,
            subBrand = subBrand,
            shopCategory = shopCategory,
            subCategory = subCategory,
            isVeg = isVeg,
            imageKey = imageKey,
            imageUrl = "",
            colorHex = colorHex,
            rating = 4.5 + ((articleNo.hashCode().and(0x3)) * 0.1),
            reviewCount = 45 + (articleNo.hashCode().and(0x7F)),
            isFeatured = isFeatured,
            variants = listOf(
                ProductVariant(
                    id = "${pid}_v1",
                    label = packLabel,
                    mrp = mrp,
                    sellingPrice = mrp,
                    marginPercent = 0.0,
                    stock = qty,
                    purchasePriceExclTax = costExclTax,
                    purchasePriceIncTax = costIncTax
                )
            ),
            reviews = reviewsFor(name, 4.6),
            articleNo = articleNo,
            hsnCode = hsnCode,
            gstPercent = gstPercent,
            cessPercent = cessPercent,
            lastInvoiceNo = lastInvoiceNo,
            lastInvoiceDate = lastInvoiceDate,
            uom = uom
        )
    }
}
