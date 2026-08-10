package es.ullr.finetryx.domain.repository

import es.ullr.finetryx.domain.model.TransactionModel
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactions(): Flow<List<TransactionModel>>
}
