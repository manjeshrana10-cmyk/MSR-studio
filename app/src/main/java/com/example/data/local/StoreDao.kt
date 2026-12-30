package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    // Cart
    @Query("SELECT * FROM cart_items ORDER BY id DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query(
        "SELECT * FROM cart_items WHERE garmentId = :garmentId AND selectedSize = :size AND colorName = :colorName LIMIT 1"
    )
    suspend fun findCartItem(garmentId: String, size: String, colorName: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateCartQuantity(id: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItem(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Wishlist
    @Query("SELECT garmentId FROM wishlist_items ORDER BY addedAt DESC")
    fun observeWishlistIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWishlist(entry: WishlistEntity)

    @Query("DELETE FROM wishlist_items WHERE garmentId = :garmentId")
    suspend fun removeFromWishlist(garmentId: String)

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long
}
