package es.ullr.finetryx.data.local.room.transactions

import androidx.room3.Room
import app.cash.turbine.test
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import es.ullr.finetryx.data.local.room.sections.SectionDao
import es.ullr.finetryx.data.local.room.sections.SectionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TransactionDaoTest {
    private lateinit var database: FineTryxDB
    private lateinit var dao: TransactionDao

    private lateinit var sectionDao: SectionDao

    @BeforeTest
    fun setUp() {
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<FineTryxDB>(),
        )
        dao = database.transactionDao()
        sectionDao = database.sectionDao()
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

    @Test
    fun getTransactionsBySectionAndDateRange() = runTest {
        val section = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val section2 = SectionEntity(
            name = "Test Section 2",
            color = "#000000",
            type = "EXPENSE",
        )
        val sectionId = sectionDao.upsert(section)
        val sectionId2 = sectionDao.upsert(section2)

        val transaction1 = TransactionEntity(
            name = "Transaction 1",
            amount = 100f,
            date = LocalDate(2024, 1, 1),
            type = "INCOME",
            sectionId = sectionId
        )
        val transaction2 = TransactionEntity(
            name = "Transaction 2",
            amount = 200f,
            date = LocalDate(2024, 1, 2),
            type = "EXPENSE",
            sectionId = sectionId
        )
        val transaction3 = TransactionEntity(
            name = "Transaction 3",
            amount = 200f,
            date = LocalDate(2024, 3, 2),
            type = "EXPENSE",
            sectionId = sectionId
        )
        val transaction4 = TransactionEntity(
            name = "Transaction 4",
            amount = 200f,
            date = LocalDate(2024, 1, 2),
            type = "EXPENSE",
            sectionId = sectionId2
        )
        dao.upsert(transaction1)
        dao.upsert(transaction2)
        dao.upsert(transaction3)
        dao.upsert(transaction4)

        val startDate = LocalDate(2024, 1, 1)
        val startInstant = startDate.atStartOfDayIn(TimeZone.UTC)
        val startMillis = startInstant.toEpochMilliseconds()

        val endDate = LocalDate(2024, 1, 31)
        val endInstant = endDate.atStartOfDayIn(TimeZone.UTC)
        val endMillis = endInstant.toEpochMilliseconds()

        val transactions = dao.observeBySectionIdAndDateRange(
            sectionId,
            startMillis,
            endMillis
        ).first()

        assertEquals(transactions.size, 2)
        assertEquals(transactions[0].name, transaction2.name)

    }

    @Test
    fun observeAllBySection() = runTest {
        val section1 = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val section2 = SectionEntity(
            name = "Test Section 2",
            color = "#000000",
            type = "EXPENSE",
        )
        val sectionId = sectionDao.upsert(section1)
        val section2Id = sectionDao.upsert(section2)

        val transaction1 = TransactionEntity(
            name = "Transaction 1",
            amount = 100f,
            date = LocalDate(2024, 1, 1),
            type = "INCOME",
            sectionId = sectionId
        )
        val transaction2 = TransactionEntity(
            name = "Transaction 2",
            amount = 200f,
            date = LocalDate(2024, 1, 2),
            type = "EXPENSE",
            sectionId = section2Id
        )
        val transaction3 = TransactionEntity(
            name = "Transaction 3",
            amount = 200f,
            date = LocalDate(2024, 1, 2),
            type = "EXPENSE",
            sectionId = sectionId
        )
        dao.upsert(transaction1)
        dao.upsert(transaction2)
        dao.upsert(transaction3)

        val transactions = dao.observeAllBySectionId(sectionId).first()
        assertEquals(transactions.size, 2)
        assertEquals(transactions[0].name, transaction3.name)
        assertEquals(transactions[1].name, transaction1.name)
    }
}

