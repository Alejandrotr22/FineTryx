package es.ullr.finetryx.ui.home

import es.ullr.finetryx.domain.model.TransactionModel

data class HomeState(
    val isLoading: Boolean = false,
    val transactions: List<TransactionModel> = emptyList(),
    val homeText: String = "Hola"
)
