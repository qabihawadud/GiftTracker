package com.gifttracker.apps.znwuk.data.repository

import com.gifttracker.apps.znwuk.data.dao.GiftDao
import com.gifttracker.apps.znwuk.data.dao.WishlistDao
import com.gifttracker.apps.znwuk.data.model.Gift
import com.gifttracker.apps.znwuk.data.model.WishlistItem
import kotlinx.coroutines.flow.Flow

class GiftRepository(
    private val giftDao: GiftDao,
    private val wishlistDao: WishlistDao
) {
    fun getAllGifts(): Flow<List<Gift>> = giftDao.getAllGifts()
    
    suspend fun getGiftById(id: Long): Gift? = giftDao.getGiftById(id)
    
    suspend fun insertGift(gift: Gift): Long = giftDao.insertGift(gift)
    
    suspend fun updateGift(gift: Gift) = giftDao.updateGift(gift)
    
    suspend fun deleteGift(gift: Gift) = giftDao.deleteGift(gift)
    
    fun getAllWishlistItems(): Flow<List<WishlistItem>> = wishlistDao.getAllWishlistItems()
    
    suspend fun getWishlistItemById(id: Long): WishlistItem? = wishlistDao.getWishlistItemById(id)
    
    suspend fun insertWishlistItem(item: WishlistItem): Long = wishlistDao.insertWishlistItem(item)
    
    suspend fun updateWishlistItem(item: WishlistItem) = wishlistDao.updateWishlistItem(item)
    
    suspend fun deleteWishlistItem(item: WishlistItem) = wishlistDao.deleteWishlistItem(item)
    
    suspend fun deleteAllGifts() = giftDao.deleteAllGifts()
    
    suspend fun deleteAllWishlistItems() = wishlistDao.deleteAllWishlistItems()
}

