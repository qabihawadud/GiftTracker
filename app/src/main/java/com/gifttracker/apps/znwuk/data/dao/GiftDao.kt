package com.gifttracker.apps.znwuk.data.dao

import androidx.room.*
import com.gifttracker.apps.znwuk.data.model.Gift
import kotlinx.coroutines.flow.Flow

@Dao
interface GiftDao {
    @Query("SELECT * FROM gifts ORDER BY date DESC")
    fun getAllGifts(): Flow<List<Gift>>
    
    @Query("SELECT * FROM gifts WHERE id = :id")
    suspend fun getGiftById(id: Long): Gift?
    
    @Insert
    suspend fun insertGift(gift: Gift): Long
    
    @Update
    suspend fun updateGift(gift: Gift)
    
    @Delete
    suspend fun deleteGift(gift: Gift)
    
    @Query("DELETE FROM gifts")
    suspend fun deleteAllGifts()
}

