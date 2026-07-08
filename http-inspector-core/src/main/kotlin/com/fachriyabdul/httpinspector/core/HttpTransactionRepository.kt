package com.fachriyabdul.httpinspector.core

import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import kotlinx.coroutines.flow.Flow

internal interface HttpTransactionRepository {
    fun observeTransactions(): Flow<List<HttpTransaction>>
    fun observeTransaction(id: Long): Flow<HttpTransaction?>
    suspend fun record(transaction: HttpTransaction)
    suspend fun clear()
}
