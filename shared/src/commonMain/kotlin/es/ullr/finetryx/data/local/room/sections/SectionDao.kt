package es.ullr.finetryx.data.local.room.sections

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SectionDao {
    @Query("SELECT * FROM sections WHERE id = :id")
    suspend fun getById(id: Long): SectionEntity?

    @Query("SELECT * FROM sections ORDER BY name")
    fun observeAll(): Flow<List<SectionEntity>>

    @Transaction
    @Query("SELECT * FROM sections ORDER BY name")
    fun observeAllWithTransactions(): Flow<List<SectionWithTransactions>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(section: SectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMany(sections: List<SectionEntity>): List<Long>

    @Delete
    suspend fun delete(section: SectionEntity): Int
}
