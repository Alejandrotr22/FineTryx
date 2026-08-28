package es.ullr.finetryx.domain.usecase

import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

class ObserveTransactionsWithDatesUseCase(
    private val transactionRepository: TransactionRepository,
) {

    operator fun invoke(startDate: LocalDate, endDate: LocalDate): Flow<List<TransactionModel>> {
        val startDateEpoch = startDate.toEpochMillis()
        val endDateEpoch = endDate.toEpochMillis()

        return transactionRepository.observeAllByDateRange(startDateEpoch, endDateEpoch)

    }


    fun LocalDate.toEpochMillis(
        timeZone: TimeZone = TimeZone.UTC
    ): Long {
        return atStartOfDayIn(timeZone).toEpochMilliseconds()
    }
}