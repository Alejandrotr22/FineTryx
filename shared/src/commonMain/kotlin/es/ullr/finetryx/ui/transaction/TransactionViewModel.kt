package es.ullr.finetryx.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.usecase.SaveTransactionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TransactionState(
    val isSaving: Boolean = false,
    val error: String? = null,
)

class TransactionViewModel(
    private val saveTransactionUseCase: SaveTransactionUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(TransactionState())
    val state: StateFlow<TransactionState> = _state

    fun saveTransaction(transaction: TransactionModel) {
        if (_state.value.isSaving) return

        viewModelScope.launch {
            _state.value = TransactionState(isSaving = true)
            try {
                saveTransactionUseCase(transaction)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                _state.value = TransactionState(error = error.message ?: "No se pudo guardar la transacción")
            }
        }
    }
}
