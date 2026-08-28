package es.ullr.finetryx.ui.sheetsList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ullr.finetryx.domain.usecase.sheet.GetMonthSheetsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SheetListViewModel(
    private val getMonthSheets: GetMonthSheetsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SheetListState())
    val state: StateFlow<SheetListState> = _state

    init {
        getSheets()
    }


    fun getSheets() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val sheets = getMonthSheets()
            _state.value = _state.value.copy(isLoading = false, sheets = sheets)
        }
    }

}