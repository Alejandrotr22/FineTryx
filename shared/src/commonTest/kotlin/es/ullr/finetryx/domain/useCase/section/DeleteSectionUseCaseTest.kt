package es.ullr.finetryx.domain.useCase.section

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
import es.ullr.finetryx.domain.repository.SectionRepository
import es.ullr.finetryx.domain.repository.TransactionRepository
import es.ullr.finetryx.domain.usecase.section.DeleteSectionUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeleteSectionUseCaseTest {

    lateinit var deleteSectionUseCase: DeleteSectionUseCase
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

        deleteSectionUseCase = DeleteSectionUseCase(sectionRepository, transactionRepository)
    }


    @Test
    fun testDeleteSectionWithNoTransactions() = runTest {
        val section1 = sectionRepository.upsertSection(
            SectionModel(
                name = "Test Section",
                color = "#FFFFFF",
                type = TransactionType.INCOME,
                active = true
            )
        )
        val section2 = sectionRepository.upsertSection(
            SectionModel(
                name = "Test Section 2",
                color = "#000000",
                type = TransactionType.EXPENSE,
                active = true
            )
        )
        val transaction1 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "test",
                amount = 100f,
                date = LocalDate(2024, 6, 1),
                sectionId = section2.id,
                type = TransactionType.EXPENSE
            )
        )

        val result = deleteSectionUseCase(section1.id)
        assertTrue(result)
        assertFails { sectionRepository.getSectionById(section1.id) }

    }

    @Test
    fun deleteSectionWithTransactions() = runTest {
        val section1 = sectionRepository.upsertSection(
            SectionModel(
                name = "Test Section",
                color = "#FFFFFF",
                type = TransactionType.INCOME,
                active = true
            )
        )
        val transaction1 = transactionRepository.upsertTransaction(
            TransactionModel(
                name = "test",
                amount = 100f,
                date = LocalDate(2024, 6, 1),
                sectionId = section1.id,
                type = TransactionType.INCOME
            )
        )

        val result = deleteSectionUseCase(section1.id)
        assertFalse(result)
        val updatedSection1 = sectionRepository.getSectionById(section1.id)
        assertFalse(updatedSection1.active)
    }

}