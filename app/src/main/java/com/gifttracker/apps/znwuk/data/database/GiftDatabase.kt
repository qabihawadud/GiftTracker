package com.gifttracker.apps.znwuk.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.gifttracker.apps.znwuk.data.dao.GiftDao
import com.gifttracker.apps.znwuk.data.dao.WishlistDao
import com.gifttracker.apps.znwuk.data.model.Gift
import com.gifttracker.apps.znwuk.data.model.WishlistItem

@Database(
    entities = [Gift::class, WishlistItem::class],
    version = 2,
    exportSchema = false
)
abstract class GiftDatabase : RoomDatabase() {
    abstract fun giftDao(): GiftDao
    abstract fun wishlistDao(): WishlistDao
    
    companion object {
        @Volatile
        private var INSTANCE: GiftDatabase? = null
        
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE wishlist ADD COLUMN isReceived INTEGER NOT NULL DEFAULT 0")
            }
        }
        
        fun getDatabase(context: Context): GiftDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GiftDatabase::class.java,
                    "gift_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

