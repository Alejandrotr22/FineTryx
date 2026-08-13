package es.ullr.finetryx.data.local.room.sections

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "sections")
data class SectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: String,
    val type: String,
    val active: Boolean = true,
)
