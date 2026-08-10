package es.ullr.finetryx.data.local.room


import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import es.ullr.finetryx.data.local.room.transactions.TransactionDao
import es.ullr.finetryx.data.local.room.transactions.TransactionEntity
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class FineTryxDB : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}

// The Room compiler generates the `actual` implementations.
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<FineTryxDB> {
    override fun initialize(): FineTryxDB
}


fun getRoomDatabase(
    builder: RoomDatabase.Builder<FineTryxDB>
): FineTryxDB {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}