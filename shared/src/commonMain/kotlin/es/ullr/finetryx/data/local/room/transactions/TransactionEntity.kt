package es.ullr.finetryx.data.local.room.transactions

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import es.ullr.finetryx.data.local.room.sections.SectionEntity
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = SectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [Index("sectionId")],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val amount: Float,
    val date: LocalDate,
    val tag: String? = null,
    val sectionId: Long? = null,
    val type: String,
)
