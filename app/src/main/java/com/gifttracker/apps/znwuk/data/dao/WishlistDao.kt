package com.gifttracker.apps.znwuk.data.dao

import androidx.room.*
import com.gifttracker.apps.znwuk.data.model.WishlistItem
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist ORDER BY targetDate ASC")
    fun getAllWishlistItems(): Flow<List<WishlistItem>>
    
    @Query("SELECT * FROM wishlist WHERE id = :id")
    suspend fun getWishlistItemById(id: Long): WishlistItem?
    
    @Insert
    suspend fun insertWishlistItem(item: WishlistItem): Long
    
    @Update
    suspend fun updateWishlistItem(item: WishlistItem)
    
    @Delete
    suspend fun deleteWishlistItem(item: WishlistItem)
    
    @Query("DELETE FROM wishlist")
    suspend fun deleteAllWishlistItems()
}

