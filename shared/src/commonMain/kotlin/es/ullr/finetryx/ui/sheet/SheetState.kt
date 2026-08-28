package es.ullr.finetryx.ui.sheet

import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.model.TransactionModel

data class SheetState (
    val isLoading: Boolean = false,
    val sections: List<SectionModel> = emptyList(),
    val transactions: List<TransactionModel> = emptyList(),
)