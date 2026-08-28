package es.ullr.finetryx.domain.usecase.section

import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.repository.SectionRepository
import kotlinx.coroutines.flow.Flow

class GetSectionsUseCase(
    private val sectionRepository: SectionRepository
) {
    suspend operator fun invoke(): Flow<List<SectionModel>> {
        return sectionRepository.observeSections()
    }

}