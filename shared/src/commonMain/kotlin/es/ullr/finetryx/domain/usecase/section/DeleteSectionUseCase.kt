package es.ullr.finetryx.domain.usecase.section

import es.ullr.finetryx.domain.repository.SectionRepository
import es.ullr.finetryx.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.first

class DeleteSectionUseCase(
    private val sectionRepository: SectionRepository,
    private val transactionRepository: TransactionRepository
) {

    suspend operator fun invoke(sectionId: Long): Boolean {
        val section = sectionRepository.getSectionById(sectionId)
        val transactions = transactionRepository.observeAllBySectionId(sectionId).first()
        if (transactions.isNotEmpty()) {
            sectionRepository.upsertSection(section.copy(active = false))
            return false
        }
        sectionRepository.deleteSection(section)
        return true

    }
}