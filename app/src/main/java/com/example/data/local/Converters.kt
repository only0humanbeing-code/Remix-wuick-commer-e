package com.example.data.local

import androidx.room.TypeConverter
import com.example.model.OrderLineItem
import com.example.model.OrderStatus
import com.example.model.ProductReview
import com.example.model.ProductVariant
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class Converters {
    private companion object {
        // All serialized models declare @JsonClass(generateAdapter = true), so KSP generates
        // compile-time adapters with zero kotlin-reflect overhead or metadata incompatibilities.
        val moshi: Moshi = Moshi.Builder().build()

        val variantAdapter = moshi.adapter<List<ProductVariant>>(
            Types.newParameterizedType(List::class.java, ProductVariant::class.java)
        )
        val reviewAdapter = moshi.adapter<List<ProductReview>>(
            Types.newParameterizedType(List::class.java, ProductReview::class.java)
        )
        val orderItemAdapter = moshi.adapter<List<OrderLineItem>>(
            Types.newParameterizedType(List::class.java, OrderLineItem::class.java)
        )
    }

    @TypeConverter
    fun fromVariantList(value: List<ProductVariant>): String = variantAdapter.toJson(value)

    @TypeConverter
    fun toVariantList(json: String): List<ProductVariant> =
        runCatching { variantAdapter.fromJson(json) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromReviewList(value: List<ProductReview>): String = reviewAdapter.toJson(value)

    @TypeConverter
    fun toReviewList(json: String): List<ProductReview> =
        runCatching { reviewAdapter.fromJson(json) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromOrderItemList(value: List<OrderLineItem>): String = orderItemAdapter.toJson(value)

    @TypeConverter
    fun toOrderItemList(json: String): List<OrderLineItem> =
        runCatching { orderItemAdapter.fromJson(json) }.getOrNull() ?: emptyList()

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(name: String): OrderStatus =
        runCatching { OrderStatus.valueOf(name) }.getOrDefault(OrderStatus.PLACED)
}
