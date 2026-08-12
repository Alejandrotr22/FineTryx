package es.ullr.finetryx.domain.usecase

import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.repository.TransactionRepository

class SaveTransactionUseCase(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transaction: TransactionModel): TransactionModel =
        transactionRepository.upsertTransaction(transaction)
}
