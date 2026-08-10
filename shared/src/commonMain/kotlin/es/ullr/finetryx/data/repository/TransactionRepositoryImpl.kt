package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType
import es.ullr.finetryx.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao,
) : TransactionRepository {
    override fun observeTransactions(): Flow<List<TransactionModel>> =
        transactionDao.observeAll().map { transactions ->
            transactions.map(TransactionEntity::toDomain)
        }
}

private fun TransactionEntity.toDomain(): TransactionModel = TransactionModel(
    id = id,
    name = name,
    amount = amount,
    date = date,
    tag = tag,
    section = section,
    type = TransactionType.valueOf(type),
)
