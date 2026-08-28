package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import es.ullr.finetryx.data.mapper.toDomain
import es.ullr.finetryx.data.mapper.toEntity
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao
) : TransactionRepository {
    override fun observeTransactions(): Flow<List<TransactionModel>> =
        transactionDao.observeAll().map { transactions ->
            transactions.map(TransactionEntity::toDomain)
        }

    override fun observeAllBySectionId(sectionId: Long): Flow<List<TransactionModel>> {
        return transactionDao.observeAllBySectionId(sectionId).map { transactions ->
            transactions.map(TransactionEntity::toDomain)
        }
    }

    override fun observeAllByDateRange(
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionModel>> {
        return transactionDao.observeByDateRange(startDate, endDate).map { transactions ->
            transactions.map(TransactionEntity::toDomain)
        }
    }

    override suspend fun upsertTransaction(transaction: TransactionModel): TransactionModel {
        val upsertedId = transactionDao.upsert(transaction.toEntity())
        transactionDao.getById(upsertedId)?.let { return it.toDomain() }
        throw IllegalStateException()
    }

    override suspend fun deleteTransaction(transaction: TransactionEntity): Int {
        return transactionDao.delete(transaction)
    }

}
