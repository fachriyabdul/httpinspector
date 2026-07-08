package com.fachriyabdul.httpinspector.core.persistence

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface HttpTransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HttpTransactionEntity): Long

    @Query("SELECT * FROM http_transactions ORDER BY requestStartedAt DESC")
    fun observeAll(): Flow<List<HttpTransactionEntity>>

    @Query("SELECT * FROM http_transactions WHERE id = :id")
    fun observeById(id: Long): Flow<HttpTransactionEntity?>

    @Query("DELETE FROM http_transactions")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM http_transactions")
    suspend fun count(): Int

    @Query("DELETE FROM http_transactions WHERE id IN (SELECT id FROM http_transactions ORDER BY requestStartedAt ASC LIMIT :limit)")
    suspend fun deleteOldest(limit: Int)

    @Query("DELETE FROM http_transactions WHERE requestStartedAt < :threshold")
    suspend fun deleteOlderThan(threshold: Long)
}
