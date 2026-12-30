package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val garmentId: String,
    val name: String,
    val subtitle: String,
    val imageRes: Int,
    val priceInr: Int,
    val selectedSize: String,
    val colorName: String,
    val colorHex: Long,
    val tintHex: Long,
    val tintAlpha: Float,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val garmentId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderCode: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String,
    val itemCount: Int,
    val primaryImageRes: Int,
    val itemsSummary: String,
    val customerName: String,
    val phone: String,
    val shippingAddress: String,
    val paymentMethod: String,
    val subtotalInr: Int,
    val discountInr: Int,
    val deliveryFeeInr: Int,
    val totalInr: Int,
    val promoCode: String?
)
