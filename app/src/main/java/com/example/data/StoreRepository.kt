package com.example.data

import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.StoreDao
import com.example.data.local.WishlistEntity
import com.example.model.ColorVariant
import com.example.model.Garment
import kotlinx.coroutines.flow.Flow

class StoreRepository(private val storeDao: StoreDao) {

    val cartItems: Flow<List<CartItemEntity>> = storeDao.observeCartItems()
    val wishlistIds: Flow<List<String>> = storeDao.observeWishlistIds()
    val orders: Flow<List<OrderEntity>> = storeDao.observeOrders()

    suspend fun addOrIncrementCartItem(
        garment: Garment,
        size: String,
        color: ColorVariant,
        quantityDelta: Int = 1
    ) {
        val existing = storeDao.findCartItem(garment.id, size, color.name)
        if (existing != null) {
            storeDao.updateCartQuantity(existing.id, (existing.quantity + quantityDelta).coerceAtMost(10))
        } else {
            storeDao.upsertCartItem(
                CartItemEntity(
                    garmentId = garment.id,
                    name = garment.name,
                    subtitle = garment.subtitle,
                    imageRes = garment.imageRes,
                    priceInr = garment.priceInr,
                    selectedSize = size,
                    colorName = color.name,
                    colorHex = color.swatchHex,
                    tintHex = color.tintHex,
                    tintAlpha = color.tintAlpha,
                    quantity = quantityDelta.coerceIn(1, 10)
                )
            )
        }
    }

    suspend fun updateCartQuantity(itemId: Int, newQuantity: Int) {
        if (newQuantity <= 0) {
            storeDao.deleteCartItem(itemId)
        } else {
            storeDao.updateCartQuantity(itemId, newQuantity.coerceAtMost(10))
        }
    }

    suspend fun removeCartItem(itemId: Int) {
        storeDao.deleteCartItem(itemId)
    }

    suspend fun toggleWishlist(garmentId: String, currentlyWishlisted: Boolean) {
        if (currentlyWishlisted) {
            storeDao.removeFromWishlist(garmentId)
        } else {
            storeDao.addToWishlist(WishlistEntity(garmentId = garmentId))
        }
    }

    suspend fun placeOrder(order: OrderEntity, clearBag: Boolean): OrderEntity {
        val rowId = storeDao.insertOrder(order)
        if (clearBag) {
            storeDao.clearCart()
        }
        return order.copy(id = rowId.toInt())
    }
}
