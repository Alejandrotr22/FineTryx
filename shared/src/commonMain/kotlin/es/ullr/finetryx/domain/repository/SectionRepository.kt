package es.ullr.finetryx.domain.repository

import es.ullr.finetryx.data.local.room.sections.SectionEntity
import es.ullr.finetryx.domain.model.SectionModel
import kotlinx.coroutines.flow.Flow

interface SectionRepository {
    fun observeSections(): Flow<List<SectionModel>>
    suspend fun upsertSection(section: SectionModel): SectionModel
    suspend fun deleteSection(section: SectionEntity): Int
}
