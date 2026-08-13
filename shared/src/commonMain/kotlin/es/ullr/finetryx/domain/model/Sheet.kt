package es.ullr.finetryx.domain.model

import kotlinx.datetime.LocalDate

data class Sheet(
    val date: LocalDate,
) {
    val name: String
        get() = date.toString()
}
