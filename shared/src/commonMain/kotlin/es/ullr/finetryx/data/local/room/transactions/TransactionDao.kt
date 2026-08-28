package es.ullr.finetryx.data.local.room.transactions

import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverter
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions " +
                "WHERE sectionId = :sectionId AND date >= :startDate AND date <= :endDate " +
                "ORDER BY date DESC"
    )
    fun observeBySectionIdAndDateRange(
        sectionId: Long, startDate: Long, endDate: Long
    ): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions " +
                "WHERE date >= :startDate AND date <= :endDate " +
                "ORDER BY date DESC"
    )
    fun observeByDateRange(
        startDate: Long, endDate: Long
    ): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE sectionId = :sectionId ORDER BY date DESC")
    fun observeAllBySectionId(sectionId: Long): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity): Long

    @Delete
    suspend fun delete(transaction: TransactionEntity): Int
}
