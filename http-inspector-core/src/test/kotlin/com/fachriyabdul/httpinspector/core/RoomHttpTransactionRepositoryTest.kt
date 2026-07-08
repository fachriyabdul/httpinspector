package com.fachriyabdul.httpinspector.core

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import com.fachriyabdul.httpinspector.core.persistence.HttpInspectorDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class RoomHttpTransactionRepositoryTest {
    private lateinit var database: HttpInspectorDatabase

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            HttpInspectorDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `record emits newest transactions and clear removes them`() = runTest {
        val repo = RoomHttpTransactionRepository(database.httpTransactionDao(), HttpInspectorConfig())

        repo.record(transaction(id = 0, startedAt = 1L, url = "https://example.com/one"))
        repo.record(transaction(id = 0, startedAt = 2L, url = "https://example.com/two"))

        val transactions = repo.observeTransactions().first()
        assertEquals(listOf("https://example.com/two", "https://example.com/one"), transactions.map { it.url })

        repo.clear()
        assertEquals(emptyList<HttpTransaction>(), repo.observeTransactions().first())
    }

    @Test
    fun `retention caps max transaction count`() = runTest {
        val repo = RoomHttpTransactionRepository(
            database.httpTransactionDao(),
            HttpInspectorConfig(maxTransactions = 1),
        )

        repo.record(transaction(id = 0, startedAt = 1L, url = "https://example.com/old"))
        repo.record(transaction(id = 0, startedAt = 2L, url = "https://example.com/new"))

        assertEquals(listOf("https://example.com/new"), repo.observeTransactions().first().map { it.url })
    }

    @Test
    fun `retention removes transactions older than max age`() = runTest {
        val repo = RoomHttpTransactionRepository(
            database.httpTransactionDao(),
            HttpInspectorConfig(maxAgeMillis = 1_000L),
        )

        repo.record(transaction(id = 0, startedAt = System.currentTimeMillis() - 10_000L, url = "https://example.com/old"))
        repo.record(transaction(id = 0, startedAt = System.currentTimeMillis(), url = "https://example.com/new"))

        assertEquals(listOf("https://example.com/new"), repo.observeTransactions().first().map { it.url })
    }

    private fun transaction(id: Long, startedAt: Long, url: String): HttpTransaction =
        HttpTransaction(
            id = id,
            requestStartedAt = startedAt,
            responseFinishedAt = startedAt + 10L,
            durationMs = 10L,
            method = "GET",
            url = url,
            host = "example.com",
            path = "/",
            protocol = "http/1.1",
            statusCode = 200,
            statusMessage = "OK",
            requestHeaders = emptyList(),
            responseHeaders = emptyList(),
            requestBody = null,
            responseBody = null,
            requestContentType = null,
            responseContentType = null,
            requestContentLength = null,
            responseContentLength = null,
            requestBodyTruncated = false,
            responseBodyTruncated = false,
            requestBodyOmittedReason = null,
            responseBodyOmittedReason = null,
            error = null,
        )
}
