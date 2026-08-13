package es.ullr.finetryx.data.local.room

import androidx.room3.ColumnTypeConverter
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

object Converters {
    @ColumnTypeConverter
    fun fromLocalDate(value: LocalDate): Long =
        value.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    @ColumnTypeConverter
    fun toLocalDate(value: Long): LocalDate =
        Instant.fromEpochMilliseconds(value)
            .toLocalDateTime(TimeZone.UTC)
            .date
}
