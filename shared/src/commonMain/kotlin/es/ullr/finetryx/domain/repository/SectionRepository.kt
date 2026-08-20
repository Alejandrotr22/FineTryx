package es.ullr.finetryx.domain.repository

import es.ullr.finetryx.data.local.room.sections.SectionEntity
import es.ullr.finetryx.data.local.room.sections.SectionWithTransactions
import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.model.SectionWithTransactionsModel
import kotlinx.coroutines.flow.Flow

interface SectionRepository {
    fun observeSections(): Flow<List<SectionModel>>
    suspend fun getSectionById(sectionId: Long): SectionModel
    fun observeSectionsWithTransactions(): Flow<List<SectionWithTransactionsModel>>
    suspend fun upsertSection(section: SectionModel): SectionModel
    suspend fun upsertMany(sections:List<SectionModel>): List<SectionModel>
    suspend fun deleteSection(section: SectionModel): Int

}
