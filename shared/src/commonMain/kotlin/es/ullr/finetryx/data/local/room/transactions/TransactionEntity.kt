package es.ullr.finetryx.data.local.room.transactions

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val amount: Float,
    val date: Long,
    val tag: String? = null,
    val section: String? = null,
    val type: String,
)
