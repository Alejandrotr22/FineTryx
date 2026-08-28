package es.ullr.finetryx.domain.useCase.transactions

import androidx.room3.Room
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import es.ullr.finetryx.data.local.room.sections.SectionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.repository.SectionRepositoryImpl
import es.ullr.finetryx.data.repository.TransactionRepositoryImpl
import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType
import es.ullr.finetryx.domain.usecase.ObserveTransactionsWithDatesUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveTransactionsWithDatesUseCaseTest {

    private lateinit var sectionRepository: SectionRepositoryImpl
    private lateinit var sectionDao: SectionDao
    private lateinit var observeTransactionWithDatesUseCase: ObserveTransactionsWithDatesUseCase
    private lateinit var transactionRepository: TransactionRepositoryImpl
    private lateinit var transactionDao: TransactionDao
    private lateinit var database: FineTryxDB

    @BeforeTest
    fun setUp() {


        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<FineTryxDB>(),
        )
        transactionDao = database.transactionDao()
        sectionDao = database.sectionDao()
        transactionRepository = TransactionRepositoryImpl(transactionDao)
        sectionRepository = SectionRepositoryImpl(sectionDao)
        observeTransactionWithDatesUseCase =
            ObserveTransactionsWithDatesUseCase(transactionRepository)

    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun testObserveTransactionsWithDates() = runTest {
        val section1 = SectionModel(
            name = "Ingresos",
            color = "#00FF00",
            type = TransactionType.INCOME
        )
        val section2 = SectionModel(
            name = "Gastos",
            color = "#FF0000",
            type = TransactionType.EXPENSE
        )
        val section3 = SectionModel(
            name = "Deudas",
            color = "#0000FF",
            type = TransactionType.DEBT
        )
        sectionRepository.upsertMany(listOf(section1, section2, section3))

        val transactions = listOf(
            TransactionModel(
                name = "Nómina",
                amount = 2200.00f,
                date = LocalDate(2026, 8, 1),
                tag = "Salario",
                sectionId = 1,
                type = TransactionType.INCOME
            ),
            TransactionModel(
                name = "Compra supermercado",
                amount = 86.45f,
                date = LocalDate(2026, 8, 3),
                tag = "Comida",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Restaurante",
                amount = 32.90f,
                date = LocalDate(2026, 8, 5),
                tag = "Ocio",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Factura electricidad",
                amount = 74.30f,
                date = LocalDate(2026, 8, 8),
                tag = "Casa",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Pago deuda coche",
                amount = 250.00f,
                date = LocalDate(2026, 8, 10),
                tag = "Coche",
                sectionId = 3,
                type = TransactionType.DEBT
            ),
            TransactionModel(
                name = "Freelance",
                amount = 450.00f,
                date = LocalDate(2026, 8, 12),
                tag = "Trabajo",
                sectionId = 1,
                type = TransactionType.INCOME
            ),
            TransactionModel(
                name = "Gasolina",
                amount = 58.20f,
                date = LocalDate(2026, 8, 15),
                tag = "Coche",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Netflix",
                amount = 17.99f,
                date = LocalDate(2026, 8, 18),
                tag = "Suscripciones",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Venta de segunda mano",
                amount = 120.00f,
                date = LocalDate(2026, 8, 21),
                tag = "Ventas",
                sectionId = 1,
                type = TransactionType.INCOME
            ),
            TransactionModel(
                name = "Pago préstamo",
                amount = 180.00f,
                date = LocalDate(2026, 8, 24),
                tag = "Préstamo",
                sectionId = 3,
                type = TransactionType.DEBT
            ),
            TransactionModel(
                name = "Supermercado",
                amount = 64.75f,
                date = LocalDate(2026, 8, 26),
                tag = "Comida",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Cena",
                amount = 42.50f,
                date = LocalDate(2026, 8, 28),
                tag = "Ocio",
                sectionId = 2,
                type = TransactionType.EXPENSE
            ),
            TransactionModel(
                name = "Transporte",
                amount = 25.00f,
                date = LocalDate(2026, 8, 30),
                tag = "Transporte",
                sectionId = 2,
                type = TransactionType.EXPENSE
            )
        )

        transactions.forEach {
            transactionRepository.upsertTransaction(it)
        }

        val observedTransactions = observeTransactionWithDatesUseCase(
            startDate = LocalDate(2026, 8, 1),
            endDate = LocalDate(2026, 8, 31)
        ).first()

        assertEquals(transactions.size, observedTransactions.size)

    }

}