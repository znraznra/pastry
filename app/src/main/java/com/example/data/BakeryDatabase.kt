package com.example.data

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

@Entity(tableName = "cake_collection")
data class CakeCollectionEntity(
    @PrimaryKey val flavorId: Int,
    val unlocked: Boolean,
    val bakedCount: Int
)

@Entity(tableName = "board_saves")
data class BoardSaveEntity(
    @PrimaryKey val modeKey: String,
    val encodedSnapshot: String,
    val updatedAtMillis: Long
)

@Dao
interface BakeryDao {
    @Query("SELECT * FROM cake_collection ORDER BY flavorId ASC")
    fun observeCollection(): Flow<List<CakeCollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollection(items: List<CakeCollectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCake(item: CakeCollectionEntity)

    @Query("SELECT * FROM cake_collection WHERE flavorId = :flavorId LIMIT 1")
    suspend fun getCake(flavorId: Int): CakeCollectionEntity?

    @Query("SELECT * FROM board_saves WHERE modeKey = :modeKey LIMIT 1")
    suspend fun getSavedBoard(modeKey: String): BoardSaveEntity?

    @Query("SELECT modeKey FROM board_saves")
    fun observeSavedModeKeys(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBoard(entity: BoardSaveEntity)

    @Query("DELETE FROM board_saves WHERE modeKey = :modeKey")
    suspend fun clearSavedBoard(modeKey: String)
}

@Database(
    entities = [CakeCollectionEntity::class, BoardSaveEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BakeryDatabase : RoomDatabase() {
    abstract fun bakeryDao(): BakeryDao

    companion object {
        @Volatile
        private var instance: BakeryDatabase? = null

        fun getInstance(context: Context): BakeryDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BakeryDatabase::class.java,
                    "cake_sort_bakery.db"
                ).build().also { instance = it }
            }
        }
    }
}
