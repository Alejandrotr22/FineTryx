package es.ullr.finetryx.domain.usecase.sheet

import es.ullr.finetryx.domain.model.Sheet
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType
import es.ullr.finetryx.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlin.math.abs

class GetMonthSheetsUseCase(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(): List<Sheet> {
        val transactions = transactionRepository.observeTransactions().first()
        return transactions.groupBy { it.date.year to it.date.month }
            .map { (month, transactions) ->

                val expenses = getExpenses(transactions)
                val incomes = getIncomes(transactions)
                Sheet(
                    date = LocalDate(
                        year = transactions.first().date.year,
                        month = month.second,
                        day = 1
                    ),
                    expenses = expenses,
                    incomes = incomes,
                    extraBalance = incomes - expenses

                )
            }.sortedByDescending { it.date }

    }

    private fun getExpenses(transactions: List<TransactionModel>): Float =
        transactions
            .filter { it.type == TransactionType.EXPENSE || (it.type == TransactionType.DEBT && it.amount > 0) }
            .sumOf { abs(it.amount.toDouble()) }.toFloat()

    private fun getIncomes(transactions: List<TransactionModel>): Float =
        transactions
            .filter { it.type == TransactionType.INCOME || (it.type == TransactionType.DEBT && it.amount < 0) }
            .sumOf { abs(it.amount.toDouble()) }
            .toFloat()
}