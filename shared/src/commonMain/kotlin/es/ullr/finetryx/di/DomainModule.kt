package es.ullr.finetryx.di

import es.ullr.finetryx.domain.usecase.ObserveTransactionsUseCase
import es.ullr.finetryx.domain.usecase.ObserveTransactionsWithDatesUseCase
import es.ullr.finetryx.domain.usecase.SaveTransactionUseCase
import es.ullr.finetryx.domain.usecase.section.GetSectionsUseCase
import es.ullr.finetryx.domain.usecase.sheet.GetMonthSheetsUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::ObserveTransactionsUseCase)
    factoryOf(::SaveTransactionUseCase)
    factoryOf(::GetMonthSheetsUseCase)
    factoryOf(::GetSectionsUseCase)
    factoryOf(::ObserveTransactionsWithDatesUseCase)
}
