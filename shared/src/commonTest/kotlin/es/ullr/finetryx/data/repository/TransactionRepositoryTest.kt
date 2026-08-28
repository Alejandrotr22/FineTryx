package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import es.ullr.finetryx.data.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith


class TransactionRepositoryTest {
    val transaction1 = TransactionEntity(
        id = 1L,
        name = "Salary",
        amount = 1000f,
        date = LocalDate(1970, 1, 1),
        type = "INCOME",
    )
    val transaction2 = TransactionEntity(
        id = 2L,
        name = "Rent",
        amount = 500f,
        date = LocalDate(1970, 1, 1),
        type = "EXPENSE",
    )

    private var upsertResult = transaction2.id
    private var upsertedTransaction: TransactionEntity? = null
    private var transactionReturnedByGet: TransactionEntity? = transaction2
    private var deleteResult = 1
    private var deletedTransaction: TransactionEntity? = null

    private val dao = object : TransactionDao {
        override suspend fun getById(id: Long): TransactionEntity? {
            return if (id == upsertResult) {
                transactionReturnedByGet
            } else when (id) {
                transaction1.id -> transaction1
                transaction2.id -> transaction2
                else -> null
            }
        }

        override fun observeAll(): Flow<List<TransactionEntity>> = flowOf(listOf(transaction1))
        override fun observeBySectionIdAndDateRange(
            sectionId: Long,
            startDate: Long,
            endDate: Long
        ): Flow<List<TransactionEntity>> {
            TODO("Not yet implemented")
        }

        override fun observeByDateRange(
            startDate: Long,
            endDate: Long
        ): Flow<List<TransactionEntity>> {
            TODO("Not yet implemented")
        }

        override fun observeAllBySectionId(sectionId: Long): Flow<List<TransactionEntity>> {
            TODO("Not yet implemented")
        }

        override suspend fun upsert(transaction: TransactionEntity): Long {
            upsertedTransaction = transaction
            return upsertResult
        }

        override suspend fun delete(transaction: TransactionEntity): Int {
            deletedTransaction = transaction
            return deleteResult
        }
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
        assertEquals(transaction2, upsertedTransaction)
    }

    @Test
    fun upsertTransactionThrowsWhenInsertedTransactionCannotBeRead() = runTest {
        upsertResult = 3L
        transactionReturnedByGet = null

        assertFailsWith<IllegalStateException> {
            repository.upsertTransaction(transaction2.toDomain())
        }
    }

    @Test
    fun observeTransactionsThrowsForUnknownStoredType() = runTest {
        val invalidTypeDao = object : TransactionDao by dao {
            override fun observeAll(): Flow<List<TransactionEntity>> = flowOf(
                listOf(transaction1.copy(type = "Unknown")),
            )
        }

        val invalidTypeRepository = TransactionRepositoryImpl(invalidTypeDao)

        assertFailsWith<IllegalArgumentException> {
            invalidTypeRepository.observeTransactions().first()
        }
    }

    @Test
    fun deleteTransaction() = runTest {
        val res = repository.deleteTransaction(transaction1)

        assertEquals(1, res)
        assertEquals(transaction1, deletedTransaction)
    }

    @Test
    fun deleteTransactionPropagatesZeroResult() = runTest {
        deleteResult = 0

        assertEquals(0, repository.deleteTransaction(transaction1))
    }
}
