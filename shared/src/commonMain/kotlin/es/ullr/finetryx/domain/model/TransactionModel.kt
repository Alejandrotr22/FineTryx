package es.ullr.finetryx.domain.model

data class TransactionModel(
    val id: Long = 0,
    val name: String,
    val amount: Float,
    val date: Long,
    val tag: String? = null,
    val section: String? = null,
    val type: TransactionType,
)
