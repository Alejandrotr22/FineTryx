package es.ullr.finetryx.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import es.ullr.finetryx.data.local.room.FineTryxDB
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidDataModule = module {
    single<RoomDatabase.Builder<FineTryxDB>> {
        val context = androidContext()

        Room.databaseBuilder<FineTryxDB>(
            context = context,
            name = context.getDatabasePath("finetryx.db").absolutePath,
        )
    }
}
