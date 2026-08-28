package es.ullr.finetryx.domain.repository

import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import es.ullr.finetryx.domain.model.TransactionModel
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactions(): Flow<List<TransactionModel>>

    fun observeAllBySectionId(sectionId: Long): Flow<List<TransactionModel>>

    fun observeAllByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionModel>>

    suspend fun upsertTransaction(transaction: TransactionModel): TransactionModel

    suspend fun deleteTransaction(transaction: TransactionEntity): Int
}
