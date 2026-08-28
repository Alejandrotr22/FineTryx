package es.ullr.finetryx.domain.model

import kotlinx.datetime.LocalDate

data class Sheet(
    val date: LocalDate,
    val incomes: Float,
    val expenses: Float,
    val extraBalance: Float
) {
    val name: String
        get() = "${date.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${date.year}"
}
