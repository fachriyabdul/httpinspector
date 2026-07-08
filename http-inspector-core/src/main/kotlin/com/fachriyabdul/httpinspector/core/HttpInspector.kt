package com.fachriyabdul.httpinspector.core

import android.content.Context
import androidx.room.Room
import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import com.fachriyabdul.httpinspector.core.persistence.HttpInspectorDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import okhttp3.Interceptor

public class HttpInspector private constructor(
    private val repository: HttpTransactionRepository,
    private val scope: CoroutineScope,
    private val database: HttpInspectorDatabase,
    private val inspectorInterceptor: HttpInspectorInterceptor,
) {
    public val interceptor: Interceptor
        get() = inspectorInterceptor

    public fun observeTransactions(): Flow<List<HttpTransaction>> = repository.observeTransactions()

    public fun observeTransaction(id: Long): Flow<HttpTransaction?> = repository.observeTransaction(id)

    public suspend fun clear() {
        repository.clear()
    }

    public fun shutdown() {
        scope.cancel()
        database.close()
    }

    public class Builder(private val context: Context) {
        private var enabled: Boolean = true
        private var maxTransactions: Int = HttpInspectorConfig.DEFAULT_MAX_TRANSACTIONS
        private var maxAgeMillis: Long? = null
        private var maxBodyBytes: Long = HttpInspectorConfig.DEFAULT_MAX_BODY_BYTES
        private var redactHeaders: Set<String> = HttpInspectorConfig.DEFAULT_REDACT_HEADERS
        private var captureRequestBody: Boolean = true
        private var captureResponseBody: Boolean = true

        public fun enabled(value: Boolean): Builder = apply { enabled = value }

        public fun maxTransactions(value: Int): Builder = apply { maxTransactions = value.coerceAtLeast(1) }

        public fun maxAgeMillis(value: Long?): Builder = apply { maxAgeMillis = value }

        public fun maxBodyBytes(value: Long): Builder = apply { maxBodyBytes = value.coerceAtLeast(0L) }

        public fun redactHeaders(value: Set<String>): Builder = apply { redactHeaders = value }

        public fun captureRequestBody(value: Boolean): Builder = apply { captureRequestBody = value }

        public fun captureResponseBody(value: Boolean): Builder = apply { captureResponseBody = value }

        public fun build(): HttpInspector {
            val config = HttpInspectorConfig(
                enabled = enabled,
                maxTransactions = maxTransactions,
                maxAgeMillis = maxAgeMillis,
                maxBodyBytes = maxBodyBytes,
                redactHeaders = redactHeaders,
                captureRequestBody = captureRequestBody,
                captureResponseBody = captureResponseBody,
            )
            val database = Room.databaseBuilder(
                context.applicationContext,
                HttpInspectorDatabase::class.java,
                "http_inspector.db",
            ).build()
            val repository = RoomHttpTransactionRepository(database.httpTransactionDao(), config)
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val interceptor = HttpInspectorInterceptor(config, repository, scope)
            return HttpInspector(repository, scope, database, interceptor)
        }
    }
}
