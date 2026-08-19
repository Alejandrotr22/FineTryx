package es.ullr.finetryx.data.repository

import es.ullr.finetryx.data.local.room.sections.SectionDao
import es.ullr.finetryx.data.local.room.sections.SectionEntity
import es.ullr.finetryx.data.local.room.sections.SectionWithTransactions
import es.ullr.finetryx.data.mapper.toDomain
import es.ullr.finetryx.data.mapper.toEntity
import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.model.SectionWithTransactionsModel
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

    override suspend fun getSectionById(sectionId: Long): SectionModel {
        return sectionDao.getById(sectionId)?.toDomain()
            ?: throw IllegalStateException("Section with id $sectionId not found")
    }

    override fun observeSectionsWithTransactions(): Flow<List<SectionWithTransactionsModel>> {
        return sectionDao.observeAllWithTransactions().map { sectionsWithTransactions ->
            sectionsWithTransactions.map(SectionWithTransactions::toDomain)
        }
    }

    override suspend fun upsertSection(section: SectionModel): SectionModel {
        val upsertedId = sectionDao.upsert(section.toEntity())
        sectionDao.getById(upsertedId)?.let { return it.toDomain() }
        throw IllegalStateException()
    }

    override suspend fun upsertMany(sections: List<SectionModel>): List<SectionModel> {
        val upsertedIds = sectionDao.upsertMany(sections.map(SectionModel::toEntity))
        return upsertedIds.mapNotNull { id ->
            sectionDao.getById(id)?.toDomain()
        }
    }

    override suspend fun deleteSection(section: SectionModel): Int =
        sectionDao.delete(section.toEntity())
}
