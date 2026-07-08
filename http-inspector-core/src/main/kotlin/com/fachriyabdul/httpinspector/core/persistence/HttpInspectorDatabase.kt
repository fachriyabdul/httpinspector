package com.fachriyabdul.httpinspector.core.persistence

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [HttpTransactionEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class HttpInspectorDatabase : RoomDatabase() {
    abstract fun httpTransactionDao(): HttpTransactionDao
}
