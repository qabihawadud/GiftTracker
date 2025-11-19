package com.gifttracker.apps.znwuk.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "gifts")
data class Gift(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val giftType: GiftType,
    val from: String,
    val description: String,
    val imagePath: String? = null
)

enum class GiftType {
    RECEIVED,
    GAVE,
    WON
}

