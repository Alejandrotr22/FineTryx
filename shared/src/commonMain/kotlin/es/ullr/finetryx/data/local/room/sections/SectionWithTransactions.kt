package es.ullr.finetryx.data.local.room.sections

import androidx.room3.Embedded
import androidx.room3.Relation
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity

data class SectionWithTransactions(
    @Embedded
    val section: SectionEntity,
    @Relation(
        parentColumns= ["id"],
        entityColumns = ["sectionId"],
    )
    val transactions: List<TransactionEntity>,
)
