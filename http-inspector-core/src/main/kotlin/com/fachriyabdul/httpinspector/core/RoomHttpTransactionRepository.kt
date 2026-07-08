package com.fachriyabdul.httpinspector.core

import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import com.fachriyabdul.httpinspector.core.persistence.EntityMappers.toDomain
import com.fachriyabdul.httpinspector.core.persistence.EntityMappers.toEntity
import com.fachriyabdul.httpinspector.core.persistence.HttpTransactionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomHttpTransactionRepository(
    private val dao: HttpTransactionDao,
    private val config: HttpInspectorConfig,
) : HttpTransactionRepository {
    override fun observeTransactions(): Flow<List<HttpTransaction>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeTransaction(id: Long): Flow<HttpTransaction?> =
        dao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun record(transaction: HttpTransaction) {
        dao.insert(transaction.toEntity())
        applyRetention()
    }

    override suspend fun clear() {
        dao.clear()
    }

    private suspend fun applyRetention() {
        val overflow = dao.count() - config.maxTransactions
        if (overflow > 0) {
            dao.deleteOldest(overflow)
        }

        val maxAge = config.maxAgeMillis
        if (maxAge != null) {
            dao.deleteOlderThan(System.currentTimeMillis() - maxAge)
        }
    }
}
