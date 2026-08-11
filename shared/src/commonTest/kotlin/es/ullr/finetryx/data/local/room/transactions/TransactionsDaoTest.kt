package es.ullr.finetryx.data.local.room.transactions

import androidx.room3.Room
import app.cash.turbine.test
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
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
                date = 1L,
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
            date = 1L,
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
            date = 1L,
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
             date = 1L,
             type = "INCOME",
         )
         val upsertedId = dao.upsert(transaction)
         val retrievedTransaction = dao.getById(upsertedId)
         assertEquals(upsertedId, retrievedTransaction?.id ?: -1, "Retrieved transaction ID should match the upserted ID")
     }

    @Test
    fun deleteTransaction() = runTest {
        val transaction = TransactionEntity(
            name = "Salary",
            amount = 1000f,
            date = 1L,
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
            date = 1L,
            type = "INCOME",
        )
        val deleteResult = dao.delete(transaction)
        assertEquals(deleteResult, 0, "Delete operation should return 0")
    }
}