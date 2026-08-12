package es.ullr.finetryx.di

import es.ullr.finetryx.ui.home.HomeViewModel
import es.ullr.finetryx.ui.transaction.TransactionViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::TransactionViewModel)
}
