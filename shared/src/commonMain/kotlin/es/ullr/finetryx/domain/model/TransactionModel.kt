package es.ullr.finetryx.domain.model

import kotlinx.datetime.LocalDate

data class TransactionModel(
    val id: Long = 0,
    val name: String,
    val amount: Float,
    val date: LocalDate,
    val tag: String? = null,
    val sectionId: Long? = null,
    val type: TransactionType,
)
