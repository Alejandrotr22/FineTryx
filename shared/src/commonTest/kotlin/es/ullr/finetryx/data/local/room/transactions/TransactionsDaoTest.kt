package es.ullr.finetryx.data.local.room.transactions

import androidx.room3.Room
import app.cash.turbine.test
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TransactionDaoTest {
    private lateinit var database: FineTryxDB
    private lateinit var dao: TransactionDao

    @BeforeTest
    fun setUp() {
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<FineTryxDB>(),
        )
        dao = database.transactionDao()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertGeneratesAnId() = runTest {
        dao.upsert(
            TransactionEntity(
                name = "Salary",
                amount = 1000f,
                 date = LocalDate(1970, 1, 1),
                type = "INCOME",
            ),
        )
        val transactions = dao.observeAll().first()
        assertTrue(transactions.single().id > 0)
    }

    @Test
    fun deleteRemovesTransaction() = runTest {
        val transaction = TransactionEntity(
            name = "Salary",
            amount = 1000f,
            date = LocalDate(1970, 1, 1),
            type = "INCOME",
        )
        dao.upsert(transaction)
        val insertedTransaction = dao.observeAll().first().single()
        dao.delete(insertedTransaction)
        val transactionsAfterDelete = dao.observeAll().first()
        assertTrue(transactionsAfterDelete.isEmpty())
    }

    @Test
    fun flowEmitsAfterInsert() = runTest {

        val transaction = TransactionEntity(
            name = "Salary",
            amount = 1000f,
            date = LocalDate(1970, 1, 1),
            type = "INCOME",
        )
        dao.observeAll().test {
            assertEquals(emptyList(), awaitItem())
            dao.upsert(transaction)
            assertEquals(1, awaitItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun getTransactionByIdReturnsCorrectTransaction() = runTest {
        val transaction = TransactionEntity(
            name = "Salary",
            amount = 1000f,
            date = LocalDate(1970, 1, 1),
            type = "INCOME",
        )
        val upsertedId = dao.upsert(transaction)
        val retrievedTransaction = dao.getById(upsertedId)
        assertEquals(
            upsertedId,
            retrievedTransaction?.id ?: -1,
            "Retrieved transaction ID should match the upserted ID"
        )
    }

    @Test
    fun getTransactionByIdReturnsNullForUnknownId() = runTest {
        assertEquals(null, dao.getById(999L))
    }

    @Test
    fun observeAllSortsTransactionsByDateDescending() = runTest {
        dao.upsert(TransactionEntity(name = "Older", amount = 10f, date = LocalDate(1970, 1, 1), type = "INCOME"))
        dao.upsert(TransactionEntity(name = "Newer", amount = 20f, date = LocalDate(1970, 1, 2), type = "EXPENSE"))

        val transactions = dao.observeAll().first()

        assertEquals(listOf("Newer", "Older"), transactions.map { it.name })
    }

    @Test
    fun upsertReplacesTransactionWithSameId() = runTest {
        val id = dao.upsert(
            TransactionEntity(name = "Salary", amount = 1000f, date = LocalDate(1970, 1, 1), type = "INCOME"),
        )
        val newData = TransactionEntity(
            id = id,
            name = "Updated salary",
            amount = 1200f,
            date = LocalDate(1970, 1, 2),
            tag = "work",
            sectionId = null,
            type = "INCOME",
        )

        dao.upsert(newData)

        assertEquals(newData, dao.getById(id))
    }

    @Test
    fun deleteTransaction() = runTest {
        val transaction = TransactionEntity(
            name = "Salary",
            amount = 1000f,
            date = LocalDate(1970, 1, 1),
            type = "INCOME",
        )
        val upsertedId = dao.upsert(transaction)
        val insertedTransaction = dao.getById(upsertedId)!!
        val deleteResult = dao.delete(insertedTransaction)
        assertTrue(deleteResult > 0, "Delete operation should return 1")
    }

    @Test
    fun deleteNonExistingTransaction() = runTest {
        val transaction = TransactionEntity(
            id = Long.MAX_VALUE,
            name = "Salary",
            amount = 1000f,
            date = LocalDate(1970, 1, 1),
            type = "INCOME",
        )
        val deleteResult = dao.delete(transaction)
        assertEquals(deleteResult, 0, "Delete operation should return 0")
    }
}

