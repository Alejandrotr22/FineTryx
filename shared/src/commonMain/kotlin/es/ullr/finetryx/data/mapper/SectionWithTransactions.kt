package es.ullr.finetryx.data.mapper

import es.ullr.finetryx.data.local.room.sections.SectionWithTransactions
import es.ullr.finetryx.domain.model.SectionWithTransactionsModel

fun SectionWithTransactionsModel.toEntity(): SectionWithTransactions = SectionWithTransactions(
    section = section.toEntity(),
    transactions = transactions.map { it.toEntity() }
)

fun SectionWithTransactions.toDomain(): SectionWithTransactionsModel = SectionWithTransactionsModel(
    section = section.toDomain(),
    transactions = transactions.map { it.toDomain() }
)