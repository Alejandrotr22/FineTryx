package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.sections.SectionDao
import es.ullr.finetryx.data.local.room.sections.SectionEntity
import es.ullr.finetryx.data.mapper.toDomain
import es.ullr.finetryx.data.mapper.toEntity
import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.repository.SectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SectionRepositoryImpl(
    private val sectionDao: SectionDao,
) : SectionRepository {
    override fun observeSections(): Flow<List<SectionModel>> =
        sectionDao.observeAll().map { sections ->
            sections.map(SectionEntity::toDomain)
        }

    override suspend fun upsertSection(section: SectionModel): SectionModel {
        val upsertedId = sectionDao.upsert(section.toEntity())
        sectionDao.getById(upsertedId)?.let { return it.toDomain() }
        throw IllegalStateException()
    }

    override suspend fun deleteSection(section: SectionEntity): Int =
        sectionDao.delete(section)
}
