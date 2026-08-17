package es.ullr.finetryx.domain.model

data class SectionWithTransactionsModel(
    val section: SectionModel,
    val transactions: List<TransactionModel>
)