package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MandiPrice::class,
        CropDiseaseScan::class,
        ChatMessage::class,
        HyperlocalAlert::class,
        PestCount::class,
        PestLure::class,
        AgrochemicalTreatment::class,
        SoilHealthLog::class,
        PriceTargetAlert::class,
        AgriNewsPost::class,
        FarmerUserProfile::class,
        FarmLedgerRecord::class,
        CropDiaryNote::class,
        NewsPostComment::class,
        FarmInventoryItem::class
    ],
    version = 10,
    exportSchema = false
)
abstract class AgriDatabase : RoomDatabase() {
    abstract fun mandiPriceDao(): MandiPriceDao
    abstract fun cropDiseaseScanDao(): CropDiseaseScanDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun hyperlocalAlertDao(): HyperlocalAlertDao
    abstract fun pestManagementDao(): PestManagementDao
    abstract fun soilHealthDao(): SoilHealthDao
    abstract fun priceTargetAlertDao(): PriceTargetAlertDao
    abstract fun agriNewsPostDao(): AgriNewsPostDao
    abstract fun farmerUserProfileDao(): FarmerUserProfileDao
    abstract fun farmLedgerDao(): FarmLedgerDao
    abstract fun cropDiaryDao(): CropDiaryDao
    abstract fun newsPostCommentDao(): NewsPostCommentDao
    abstract fun farmInventoryDao(): FarmInventoryDao





    companion object {
        @Volatile
        private var INSTANCE: AgriDatabase? = null

        fun getDatabase(context: Context): AgriDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgriDatabase::class.java,
                    "agri_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
