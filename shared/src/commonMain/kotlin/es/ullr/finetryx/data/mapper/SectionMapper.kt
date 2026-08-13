package es.ullr.finetryx.data.mapper

import es.ullr.finetryx.data.local.room.sections.SectionEntity
import es.ullr.finetryx.domain.model.SectionModel
import es.ullr.finetryx.domain.model.TransactionType

fun SectionEntity.toDomain(): SectionModel = SectionModel(
    id = id,
    name = name,
    color = color,
    type = TransactionType.valueOf(type),
    active = active,
)

fun SectionModel.toEntity(): SectionEntity = SectionEntity(
    id = id,
    name = name,
    color = color,
    type = type.name,
    active = active,
)
