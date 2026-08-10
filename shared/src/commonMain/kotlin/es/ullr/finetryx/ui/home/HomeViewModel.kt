package es.ullr.finetryx.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ullr.finetryx.domain.usecase.ObserveTransactionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeTransactionsUseCase().collect { transactions ->
                _state.value = _state.value.copy(transactions = transactions)
            }
        }
    }
}
