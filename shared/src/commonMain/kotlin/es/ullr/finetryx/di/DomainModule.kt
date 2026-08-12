package es.ullr.finetryx.di

import es.ullr.finetryx.domain.usecase.ObserveTransactionsUseCase
import es.ullr.finetryx.domain.usecase.SaveTransactionUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::ObserveTransactionsUseCase)
    factoryOf(::SaveTransactionUseCase)
}
