package es.ullr.finetryx.domain.useCase.sheet

import androidx.room3.Room
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import es.ullr.finetryx.data.local.room.sections.SectionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.repository.SectionRepositoryImpl
import es.ullr.finetryx.data.repository.TransactionRepositoryImpl
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType
import es.ullr.finetryx.domain.repository.SectionRepository
import es.ullr.finetryx.domain.repository.TransactionRepository
import es.ullr.finetryx.domain.usecase.sheet.GetMonthSheetsUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetMonthSheetsUseCaseTest {

    lateinit var getMonthSheetsUseCase: GetMonthSheetsUseCase
    private lateinit var database: FineTryxDB
    private lateinit var sectionDao: SectionDao
    private lateinit var transactionDao: TransactionDao
    private lateinit var sectionRepository: SectionRepository
    private lateinit var transactionRepository: TransactionRepository

    @BeforeTest
    fun setUp() {
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<FineTryxDB>(),
        )
        sectionDao = database.sectionDao()
        transactionDao = database.transactionDao()
        sectionRepository = SectionRepositoryImpl(sectionDao)
        transactionRepository = TransactionRepositoryImpl(transactionDao)

        getMonthSheetsUseCase = GetMonthSheetsUseCase(transactionRepository)
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun testGetMonthSheetsWithNoTransactions() = runTest {
        val sheets = getMonthSheetsUseCase()
        assertEquals(sheets.size, 0)
    }

    @Test
    fun testGetMonthSheets() = runTest {
        val transaction1 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 1",
                sectionId = null,
                amount = 100.0f,
                date = LocalDate(2024, 6, 15),
                type = TransactionType.EXPENSE
            )
        )
        val transaction2 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 2",
                sectionId = null,
                amount = 50.0f,
                date = LocalDate(2024, 6, 20),
                type = TransactionType.EXPENSE
            )
        )
        val transaction3 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 3",
                sectionId = null,
                amount = 200.0f,
                date = LocalDate(2024, 6, 25),
                type = TransactionType.INCOME
            )
        )
        val transaction4 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 4",
                sectionId = null,
                amount = 150.0f,
                date = LocalDate(2024, 7, 5),
                type = TransactionType.INCOME
            )
        )

        val sheets = getMonthSheetsUseCase()
        assertEquals(sheets.size, 2)
        assertEquals(150.0f ,sheets[1].expenses)
        assertEquals(200.0f, sheets[1].incomes)
        assertEquals(50f, sheets[1].extraBalance)
    }


    @Test
    fun testGetMonthSheetsWithDebts() = runTest {
        val transaction1 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 1",
                sectionId = null,
                amount = -100.0f,
                date = LocalDate(2024, 6, 15),
                type = TransactionType.DEBT
            )
        )
        val transaction2 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 2",
                sectionId = null,
                amount = 50.0f,
                date = LocalDate(2024, 6, 20),
                type = TransactionType.DEBT
            )
        )

        val sheets = getMonthSheetsUseCase()
        assertEquals(sheets.size, 1)
        assertEquals(50.0f ,sheets[0].expenses)
        assertEquals(100.0f, sheets[0].incomes)
        assertEquals(50f, sheets[0].extraBalance)
    }

    @Test
    fun getMonthSheetsWithMultipleYears() = runTest {
        val transaction1 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 1",
                sectionId = null,
                amount = 100.0f,
                date = LocalDate(2024, 6, 15),
                type = TransactionType.EXPENSE
            )
        )
        val transaction2 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "Test Transaction 2",
                sectionId = null,
                amount = 200.0f,
                date = LocalDate(2025, 6, 20),
                type = TransactionType.INCOME
            )
        )

        val sheets = getMonthSheetsUseCase()
        assertEquals(sheets.size, 2)
        assertEquals(100.0f ,sheets[1].expenses)
        assertEquals(0.0f, sheets[1].incomes)
        assertEquals(-100f, sheets[1].extraBalance)

        assertEquals(0.0f ,sheets[0].expenses)
        assertEquals(200.0f, sheets[0].incomes)
        assertEquals(200f, sheets[0].extraBalance)
    }

}