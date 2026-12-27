package com.northfield.saponilab.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_batches")
data class SavedBatchEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mode: String,
    val payloadJson: String,
    val primarySummary: String,
    val totalBatchGrams: Double,
    val lyeOrWaxGrams: Double,
    val waterOrFragranceGrams: Double,
    val superfatOrLoadPct: Double,
    val unitCount: Int,
    val unitCogs: Double,
    val cureStartEpochMs: Long,
    val cureDays: Int,
    val notes: String,
    val inciCsv: String,
    val updatedAtEpochMs: Long,
    val syncDirty: Boolean = true,
)

@Entity(tableName = "custom_materials")
data class CustomMaterialEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String,
    val inciOrFamily: String,
    val sapOrMaxFo: Double,
    val costPerKg: Double,
    val ifraMaxPct: Double,
    val flashPointC: Int,
    val supplierName: String,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "ai_parse_history")
data class AiParseHistoryEntity(
    @PrimaryKey val id: String,
    val supplierOrFragranceName: String,
    val ifraCategory5aMaxPct: Double,
    val candleMaxPct: Double,
    val flashPointC: Int,
    val costPerGram: Double,
    val notes: String,
    val sourceLabel: String,
    val createdAtEpochMs: Long,
)

@Dao
interface SavedBatchDao {
    @Query("SELECT * FROM saved_batches ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<SavedBatchEntity>>

    @Query("SELECT * FROM saved_batches ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<SavedBatchEntity>

    @Query("SELECT * FROM saved_batches WHERE cureDays > 0 ORDER BY (cureStartEpochMs + cureDays * 86400000) ASC LIMIT 5")
    suspend fun getActiveCureBatches(): List<SavedBatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(batch: SavedBatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(batches: List<SavedBatchEntity>)

    @Query("DELETE FROM saved_batches WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE saved_batches SET syncDirty = 0 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}

@Dao
interface CustomMaterialDao {
    @Query("SELECT * FROM custom_materials ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<CustomMaterialEntity>>

    @Query("SELECT * FROM custom_materials ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<CustomMaterialEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CustomMaterialEntity)

    @Query("DELETE FROM custom_materials WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AiParseHistoryDao {
    @Query("SELECT * FROM ai_parse_history ORDER BY createdAtEpochMs DESC LIMIT 30")
    fun observeRecent(): Flow<List<AiParseHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AiParseHistoryEntity)
}

@Database(
    entities = [
        SavedBatchEntity::class,
        CustomMaterialEntity::class,
        AiParseHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SaponiDatabase : RoomDatabase() {
    abstract fun savedBatchDao(): SavedBatchDao
    abstract fun customMaterialDao(): CustomMaterialDao
    abstract fun aiParseHistoryDao(): AiParseHistoryDao

    companion object {
        @Volatile
        private var instance: SaponiDatabase? = null

        fun getInstance(context: Context): SaponiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaponiDatabase::class.java,
                    "saponilab_atelier.db",
                ).build().also { instance = it }
            }
    }
}
