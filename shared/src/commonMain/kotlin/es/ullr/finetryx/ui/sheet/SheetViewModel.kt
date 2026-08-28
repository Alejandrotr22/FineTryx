package es.ullr.finetryx.ui.sheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType
import es.ullr.finetryx.domain.repository.TransactionRepository
import es.ullr.finetryx.domain.usecase.ObserveTransactionsWithDatesUseCase
import es.ullr.finetryx.domain.usecase.section.GetSectionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class SheetViewModel(
    private val getSectionsUseCase: GetSectionsUseCase,
    private val observeTransactionsWithDatesUseCase: ObserveTransactionsWithDatesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<SheetState>(SheetState())
    val state: StateFlow<SheetState> = _state.asStateFlow()


    init {
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date

        val (from, to) = today.monthRange()
        getTransactions(from, to)
        getSections()
    }

    fun getTransactions(startDate: LocalDate, endDate: LocalDate) {
        viewModelScope.launch {
            observeTransactionsWithDatesUseCase(startDate, endDate).collect {
                _state.value = _state.value.copy(transactions = it)
            }
        }
    }
    fun getSections() {
        viewModelScope.launch {
            getSectionsUseCase().collect {
                _state.value = _state.value.copy(sections = it)
            }
        }
    }

    fun LocalDate.monthRange(): Pair<LocalDate, LocalDate> {
        val firstDay = LocalDate(year, month, 1)
        val lastDay = firstDay.plus(1, DateTimeUnit.MONTH)
            .minus(1, DateTimeUnit.DAY)

        return firstDay to lastDay
    }
}