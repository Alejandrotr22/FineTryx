package es.ullr.finetryx.domain.usecase

import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class ObserveTransactionsUseCase(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(): Flow<List<TransactionModel>> = transactionRepository.observeTransactions()
}
