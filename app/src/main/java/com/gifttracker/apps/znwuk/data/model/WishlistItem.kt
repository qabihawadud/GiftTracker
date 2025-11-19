package com.gifttracker.apps.znwuk.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val description: String,
    val targetDate: Long? = null,
    val imagePath: String? = null,
    val isReceived: Boolean = false
)

