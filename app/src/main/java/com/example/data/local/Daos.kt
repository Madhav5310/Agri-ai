package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MandiPriceDao {
    @Query("SELECT * FROM mandi_prices ORDER BY lastUpdated DESC")
    fun getAllMandiPrices(): Flow<List<MandiPrice>>

    @Query("SELECT * FROM mandi_prices WHERE id = :id LIMIT 1")
    suspend fun getMandiPriceById(id: String): MandiPrice?

    @Query("SELECT * FROM mandi_prices WHERE cropName LIKE '%' || :query || '%' OR mandiName LIKE '%' || :query || '%' OR state LIKE '%' || :query || '%' ORDER BY lastUpdated DESC")
    fun searchMandiPrices(query: String): Flow<List<MandiPrice>>

    @Query("SELECT * FROM mandi_prices WHERE state = :state ORDER BY lastUpdated DESC")
    fun getMandiPricesByState(state: String): Flow<List<MandiPrice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMandiPrice(price: MandiPrice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMandiPrices(prices: List<MandiPrice>)

    @Query("DELETE FROM mandi_prices WHERE id = :id")
    suspend fun deleteMandiPriceById(id: String)

    @Query("DELETE FROM mandi_prices")
    suspend fun clearMandiPrices()
}

@Dao
interface CropDiseaseScanDao {
    @Query("SELECT * FROM crop_disease_scans ORDER BY scanDate DESC")
    fun getAllScans(): Flow<List<CropDiseaseScan>>

    @Query("SELECT * FROM crop_disease_scans WHERE isSynced = 0")
    suspend fun getUnsyncedScans(): List<CropDiseaseScan>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: CropDiseaseScan): Long

    @Query("DELETE FROM crop_disease_scans WHERE id = :id")
    suspend fun deleteScanById(id: Long)

    @Query("DELETE FROM crop_disease_scans")
    suspend fun clearAllScans()
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}

@Dao
interface HyperlocalAlertDao {
    @Query("SELECT * FROM hyperlocal_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<HyperlocalAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: HyperlocalAlert): Long

    @Query("UPDATE hyperlocal_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE hyperlocal_alerts SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM hyperlocal_alerts WHERE id = :id")
    suspend fun deleteAlertById(id: Long)

    @Query("DELETE FROM hyperlocal_alerts")
    suspend fun clearAllAlerts()
}

@Dao
interface PestManagementDao {
    @Query("SELECT * FROM pest_counts ORDER BY date DESC")
    fun getAllPestCounts(): Flow<List<PestCount>>

    @Query("SELECT * FROM pest_counts WHERE isSynced = 0")
    suspend fun getUnsyncedPestCounts(): List<PestCount>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPestCount(count: PestCount): Long

    @Query("DELETE FROM pest_counts WHERE id = :id")
    suspend fun deletePestCountById(id: Long)

    @Query("SELECT * FROM pest_lures ORDER BY installationDate DESC")
    fun getAllPestLures(): Flow<List<PestLure>>

    @Query("SELECT * FROM pest_lures WHERE isSynced = 0")
    suspend fun getUnsyncedPestLures(): List<PestLure>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPestLure(lure: PestLure): Long

    @Query("DELETE FROM pest_lures WHERE id = :id")
    suspend fun deletePestLureById(id: Long)

    @Query("UPDATE pest_lures SET status = :status WHERE id = :id")
    suspend fun updatePestLureStatus(id: Long, status: String)

    @Query("SELECT * FROM agrochemical_treatments ORDER BY dateApplied DESC")
    fun getAllTreatments(): Flow<List<AgrochemicalTreatment>>

    @Query("SELECT * FROM agrochemical_treatments WHERE isSynced = 0")
    suspend fun getUnsyncedTreatments(): List<AgrochemicalTreatment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatment(treatment: AgrochemicalTreatment): Long

    @Query("DELETE FROM agrochemical_treatments WHERE id = :id")
    suspend fun deleteTreatmentById(id: Long)
}

@Dao
interface SoilHealthDao {
    @Query("SELECT * FROM soil_health_logs ORDER BY timestamp DESC")
    fun getAllSoilLogs(): Flow<List<SoilHealthLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoilLog(log: SoilHealthLog): Long

    @Query("DELETE FROM soil_health_logs WHERE id = :id")
    suspend fun deleteSoilLogById(id: Long)

    @Query("DELETE FROM soil_health_logs")
    suspend fun clearAllSoilLogs()
}

@Dao
interface PriceTargetAlertDao {
    @Query("SELECT * FROM price_target_alerts ORDER BY createdTimestamp DESC")
    fun getAllPriceTargetAlerts(): Flow<List<PriceTargetAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceTargetAlert(alert: PriceTargetAlert): Long

    @Query("DELETE FROM price_target_alerts WHERE id = :id")
    suspend fun deletePriceTargetAlertById(id: Long)

    @Query("UPDATE price_target_alerts SET isTriggered = :triggered, lastTriggeredTimestamp = :timestamp WHERE id = :id")
    suspend fun markTriggered(id: Long, triggered: Boolean, timestamp: Long)

    @Query("DELETE FROM price_target_alerts")
    suspend fun clearAllPriceTargetAlerts()
}

@Dao
interface AgriNewsPostDao {
    @Query("SELECT * FROM agri_news_posts ORDER BY timestamp DESC")
    fun getAllNewsPosts(): Flow<List<AgriNewsPost>>

    @Query("SELECT * FROM agri_news_posts WHERE isSaved = 1 ORDER BY timestamp DESC")
    fun getSavedNewsPosts(): Flow<List<AgriNewsPost>>

    @Query("SELECT * FROM agri_news_posts WHERE category = :category ORDER BY timestamp DESC")
    fun getNewsPostsByCategory(category: String): Flow<List<AgriNewsPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: AgriNewsPost): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<AgriNewsPost>)

    @Query("UPDATE agri_news_posts SET isLiked = :isLiked, likesCount = :likesCount WHERE id = :id")
    suspend fun updateLikeStatus(id: Long, isLiked: Boolean, likesCount: Int)

    @Query("UPDATE agri_news_posts SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Long, isSaved: Boolean)

    @Query("UPDATE agri_news_posts SET commentsCount = :count WHERE id = :id")
    suspend fun updateCommentsCount(id: Long, count: Int)

    @Query("DELETE FROM agri_news_posts WHERE id = :id")
    suspend fun deletePostById(id: Long)
}

@Dao
interface FarmerUserProfileDao {
    @Query("SELECT * FROM farmer_user_profiles WHERE uid = :uid LIMIT 1")
    fun getProfileByUid(uid: String): Flow<FarmerUserProfile?>

    @Query("SELECT * FROM farmer_user_profiles WHERE uid = :uid LIMIT 1")
    suspend fun getProfileByUidDirect(uid: String): FarmerUserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: FarmerUserProfile)

    @Query("DELETE FROM farmer_user_profiles WHERE uid = :uid")
    suspend fun deleteProfile(uid: String)
}

@Dao
interface FarmLedgerDao {
    @Query("SELECT * FROM farm_ledger_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<FarmLedgerRecord>>

    @Query("SELECT * FROM farm_ledger_records WHERE cropName = :cropName ORDER BY timestamp DESC")
    fun getRecordsByCrop(cropName: String): Flow<List<FarmLedgerRecord>>

    @Query("SELECT * FROM farm_ledger_records WHERE season = :season ORDER BY timestamp DESC")
    fun getRecordsBySeason(season: String): Flow<List<FarmLedgerRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FarmLedgerRecord): Long

    @Query("DELETE FROM farm_ledger_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)

    @Query("DELETE FROM farm_ledger_records")
    suspend fun clearAllRecords()
}

@Dao
interface CropDiaryDao {
    @Query("SELECT * FROM crop_diary_notes ORDER BY timestamp DESC")
    fun getAllDiaryNotes(): Flow<List<CropDiaryNote>>

    @Query("SELECT * FROM crop_diary_notes WHERE cropName = :cropName ORDER BY timestamp DESC")
    fun getNotesByCrop(cropName: String): Flow<List<CropDiaryNote>>

    @Query("SELECT * FROM crop_diary_notes WHERE isImportant = 1 ORDER BY timestamp DESC")
    fun getImportantNotes(): Flow<List<CropDiaryNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CropDiaryNote): Long

    @Query("UPDATE crop_diary_notes SET title = :title, content = :content, cropName = :cropName, activityType = :activityType, isImportant = :isImportant WHERE id = :id")
    suspend fun updateNote(id: Long, title: String, content: String, cropName: String, activityType: String, isImportant: Boolean)

    @Query("DELETE FROM crop_diary_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM crop_diary_notes")
    suspend fun clearAllNotes()
}

@Dao
interface NewsPostCommentDao {
    @Query("SELECT * FROM news_post_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: Long): Flow<List<NewsPostComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: NewsPostComment): Long

    @Query("DELETE FROM news_post_comments WHERE id = :id")
    suspend fun deleteCommentById(id: Long)

    @Query("SELECT COUNT(*) FROM news_post_comments WHERE postId = :postId")
    suspend fun getCommentCountForPost(postId: Long): Int
}

@Dao
interface FarmInventoryDao {
    @Query("SELECT * FROM farm_inventory_items ORDER BY timestamp DESC")
    fun getAllInventoryItems(): Flow<List<FarmInventoryItem>>

    @Query("SELECT * FROM farm_inventory_items WHERE category = :category ORDER BY timestamp DESC")
    fun getItemsByCategory(category: String): Flow<List<FarmInventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: FarmInventoryItem): Long

    @Update
    suspend fun updateItem(item: FarmInventoryItem)

    @Query("UPDATE farm_inventory_items SET quantity = :newQuantity WHERE id = :id")
    suspend fun updateQuantity(id: Long, newQuantity: Double)

    @Query("DELETE FROM farm_inventory_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM farm_inventory_items")
    suspend fun clearAll()
}






