package es.ullr.finetryx.di

import es.ullr.finetryx.data.local.room.FineTryxDB
import es.ullr.finetryx.data.local.room.getRoomDatabase
import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.repository.TransactionRepositoryImpl
import es.ullr.finetryx.domain.repository.TransactionRepository
import org.koin.dsl.module

val dataModule = module {
    single { getRoomDatabase(get()) }
    single<TransactionDao> { get<FineTryxDB>().transactionDao() }
    single<TransactionRepository> { TransactionRepositoryImpl(get()) }
}
