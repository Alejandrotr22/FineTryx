package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import es.ullr.finetryx.data.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue


class TransactionRepositoryTest {
    val transaction1 = TransactionEntity(
        id = 1L,
        name = "Salary",
        amount = 1000f,
        date = 123L,
        type = "INCOME",
    )
    val transaction2 = TransactionEntity(
        id = 2L,
        name = "Rent",
        amount = 500f,
        date = 124L,
        type = "EXPENSE",
    )

    val dao = object : TransactionDao {
        override suspend fun getById(id: Long): TransactionEntity? {
            return when (id) {
                transaction1.id -> transaction1
                transaction2.id -> transaction2
                else -> null
            }
        }

        override fun observeAll(): Flow<List<TransactionEntity>> =
            flowOf(listOf(transaction1))

        override suspend fun upsert(transaction: TransactionEntity) = transaction2.id

        override suspend fun delete(transaction: TransactionEntity) = 1
    }
    lateinit var repository: TransactionRepositoryImpl

    @BeforeTest
    fun setUp() {
        repository = TransactionRepositoryImpl(dao)
    }

    @Test
    fun observeTransactionsConvertsToDomain() = runTest {
        val flow = repository.observeTransactions()
        assertEquals(listOf(transaction1.toDomain()), flow.first())
    }

    @Test
    fun upsertTransactionReturnsInsertedTransaction() = runTest {
        val result = repository.upsertTransaction(transaction2.toDomain())
        assertEquals(transaction2.toDomain(), result)
    }

    @Test
    fun upsertTransactionThrowsWithNonExistingType() = runTest {
        val transactionNotInDao = TransactionEntity(
            id = 3L,
            name = "Groceries",
            amount = 200f,
            date = 125L,
            type = "Unknown",
        )
        assertFailsWith<IllegalArgumentException> { repository.upsertTransaction(transactionNotInDao.toDomain()) }
    }

    @Test
    fun deleteTransaction() = runTest {
        val res = repository.deleteTransaction(transaction1)
        assertEquals(1, res)
    }
}