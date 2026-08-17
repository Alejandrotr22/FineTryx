package es.ullr.finetryx.data.local.room.sections

import androidx.room3.Room
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SectionDaoTest {

    private lateinit var database: FineTryxDB
    private lateinit var dao: SectionDao
    private lateinit var transactionDao: TransactionDao

    @BeforeTest
    fun setUp() {
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<FineTryxDB>(),
        )
        dao = database.sectionDao()
        transactionDao = database.transactionDao()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertSection() = runTest {
        val section = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        dao.upsert(section)
        val sections = dao.observeAll().first()
        assertTrue(sections.any { it.name == "Test Section" })
    }

    @Test
    fun getSectionById() = runTest {
        val section = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val id = dao.upsert(section)
        val retrievedSection = dao.getById(id)
        assertEquals(section.name, retrievedSection?.name)
        assertEquals(section.color, retrievedSection?.color)
        assertEquals(section.type, retrievedSection?.type)
    }

    @Test
    fun getNonExistentSectionById() = runTest {
        val retrievedSection = dao.getById(999L)
        assertEquals(null, retrievedSection)
    }

    @Test
    fun deleteSection() = runTest {
        val section = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val id = dao.upsert(section)
        val insertedSection = dao.getById(id)
        val deleteCount = dao.delete(insertedSection!!)
        val sections = dao.observeAll().first()
        assertTrue(
            deleteCount > 0,
            "Expected delete count to be greater than 0, but was $deleteCount"
        )
        assertTrue(sections.none { it.name == "Test Section" })
    }

    @Test
    fun deleteNonExistentSection() = runTest {
        val section = SectionEntity(
            id = 999L,
            name = "Non-existent Section",
            color = "#FFFFFF",
            type = "INCOME"
        )
        val deleteCount = dao.delete(section)
        assertEquals(
            deleteCount,
            0,
            "Expected delete count to be 0 for non-existent section, but was $deleteCount"
        )
    }

    @Test
    fun observeAllSortedByName() = runTest {
        val section1 = SectionEntity(
            name = "B Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val section2 = SectionEntity(
            name = "A Section",
            color = "#000000",
            type = "EXPENSE",
        )
        dao.upsert(section1)
        dao.upsert(section2)

        val sections = dao.observeAll().first()
        assertEquals(2, sections.size)
        assertEquals("A Section", sections[0].name)
        assertEquals("B Section", sections[1].name)
    }

    @Test
    fun observeAllWithTransactions() = runTest {
        val section = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val sectionId = dao.upsert(section)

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
        transactionDao.upsert(transaction1)
        transactionDao.upsert(transaction2)

        val sectionsWithTransactions = dao.observeAllWithTransactions().first()
        assertEquals(1, sectionsWithTransactions.size)
        val sectionWithTransactions = sectionsWithTransactions[0]
        assertEquals(sectionId, sectionWithTransactions.section.id)
        assertEquals(2, sectionWithTransactions.transactions.size)
        assertTrue(sectionWithTransactions.transactions.any { it.name == "Transaction 1" })
    }

    @Test
    fun updateManySections() = runTest {
        val section1 = SectionEntity(
            name = "Section 1",
            color = "#FFFFFF",
            type = "INCOME",
        )
        val section2 = SectionEntity(
            name = "Section 2",
            color = "#000000",
            type = "EXPENSE",
        )

        val ids = dao.upsertMany(listOf(section1, section2))
        dao.upsertMany(
            listOf(section1.copy(id = ids[0],active = false),
                section2.copy(id = ids[1],active = false))
        )
        val sections = dao.observeAll().first()
        assertEquals(2, sections.size)
        assertTrue(sections.all { !it.active })
    }


}