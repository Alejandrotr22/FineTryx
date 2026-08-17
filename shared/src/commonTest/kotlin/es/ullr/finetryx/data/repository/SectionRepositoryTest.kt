package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.sections.SectionDao
import es.ullr.finetryx.data.local.room.sections.SectionEntity
import es.ullr.finetryx.data.local.room.sections.SectionWithTransactions
import es.ullr.finetryx.data.mapper.toDomain
import es.ullr.finetryx.domain.repository.SectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.BeforeTest
import kotlin.test.assertEquals
import kotlin.test.assertFails

class SectionRepositoryTest {

    val section1 = SectionEntity(
        id = 1L,
        name = "Salary",
        color = "#FFFFFF",
        type = "INCOME",
    )
    val section2 = SectionEntity(
        id = 2L,
        name = "Rent",
        color = "#000000",
        type = "EXPENSE",
    )
    private var upsertResult = section2.id
    private var upsertedSection: SectionEntity? = null
    private var sectionReturnedByGet: SectionEntity? = section2
    private var deleteResult = 1
    private var deletedSection: SectionEntity? = null

    private val dao = object : SectionDao {
        override suspend fun getById(id: Long): SectionEntity? {
            return if (id == upsertResult) {
                sectionReturnedByGet
            } else when (id) {
                section1.id -> section1
                section2.id -> section2
                else -> null
            }
        }

        override fun observeAll(): Flow<List<SectionEntity>> = flowOf(listOf(section1))

        override fun observeAllWithTransactions(): Flow<List<SectionWithTransactions>> {
            TODO("Not yet implemented")
        }

        override suspend fun upsert(section: SectionEntity): Long {
            upsertedSection = section
            return upsertResult
        }

        override suspend fun upsertMany(sections: List<SectionEntity>): List<Long> {
            TODO("Not yet implemented")
        }

        override suspend fun delete(section: SectionEntity): Int {
            deletedSection = section
            return deleteResult
        }
    }

    lateinit var repository: SectionRepository

    @BeforeTest
    fun setUp() {
        repository = SectionRepositoryImpl(dao)
    }

    @Test
    fun observeSections() = runTest {
        val flow = repository.observeSections().first()
        assertEquals(flow.size, 1)
        assertEquals(flow[0], section1.toDomain())

    }

    @Test
    fun upsertSection() = runTest {
        val result = repository.upsertSection(section2.toDomain())
        assertEquals(result, section2.toDomain())
        assertEquals(upsertedSection, section2)
    }

    @Test
    fun upsertSectionThrowsWhenInsertedSectionCannotBeRead() = runTest {
        upsertResult = 3L
        sectionReturnedByGet = null
        assertFails { repository.upsertSection(section2.toDomain()) }

    }

}