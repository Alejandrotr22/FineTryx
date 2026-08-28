package es.ullr.finetryx.ui.sheetsList

import es.ullr.finetryx.domain.model.Sheet

data class SheetListState(
    val isLoading: Boolean = false,
    val sheets: List<Sheet> = emptyList()
)