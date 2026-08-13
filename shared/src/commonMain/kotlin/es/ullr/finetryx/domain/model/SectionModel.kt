package es.ullr.finetryx.domain.model

data class SectionModel(
    val id: Long = 0,
    val name: String,
    val color: String,
    val type: TransactionType,
    val active: Boolean = true,
)
