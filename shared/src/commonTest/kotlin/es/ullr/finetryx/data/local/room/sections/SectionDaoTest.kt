package es.ullr.finetryx.data.local.room.sections

import androidx.room3.Room
import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import es.ullr.finetryx.data.local.room.sections.SectionDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

class SectionDaoTest {

    private lateinit var database: FineTryxDB
    private lateinit var dao: SectionDao

    @BeforeTest
    fun setUp() {
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<FineTryxDB>(),
        )
        dao = database.sectionDao()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInsertSection() = runTest {
        val section = SectionEntity(
            name = "Test Section",
            color = "#FFFFFF",
            type = "INCOME",
        )
        dao.upsert(section)
        val sections = dao.observeAll().first()
        assertTrue(sections.any { it.name == "Test Section" })
    }



}