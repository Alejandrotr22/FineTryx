package es.ullr.finetryx.data.mapper

import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType

fun TransactionEntity.toDomain(): TransactionModel = TransactionModel(
    id = id,
    name = name,
    amount = amount,
    date = date,
    tag = tag,
    sectionId = sectionId,
    type = TransactionType.valueOf(type),
)

fun TransactionModel.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    name = name,
    amount = amount,
    date = date,
    tag = tag,
    sectionId = sectionId,
    type = type.name,
)
