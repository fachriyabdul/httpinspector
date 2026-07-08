package com.fachriyabdul.httpinspector.core

import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HttpInspectorInterceptorTest {
    @Test
    fun `records successful response without consuming response body`() {
        val repo = RecordingRepository()
        val scope = TestScope(UnconfinedTestDispatcher())
        val server = MockWebServer()
        server.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setHeader("Set-Cookie", "session=secret")
                .setBody("""{"ok":true}"""),
        )

        try {
            val client = newClient(repo = repo, scope = scope)
            val response = client.newCall(
                Request.Builder()
                    .url(server.url("/items?sort=desc"))
                    .header("Authorization", "Bearer secret")
                    .build(),
            ).execute()

            assertEquals("""{"ok":true}""", response.body!!.string())
            scope.advanceUntilIdle()

            val transaction = repo.recorded.single()
            assertEquals("GET", transaction.method)
            assertEquals(201, transaction.statusCode)
            assertEquals("/items", transaction.path)
            assertEquals("""{"ok":true}""", transaction.responseBody)
            assertEquals("██", transaction.requestHeaders.single { it.name == "Authorization" }.value)
            assertEquals("██", transaction.responseHeaders.single { it.name == "Set-Cookie" }.value)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `records failed request then rethrows exception`() {
        val repo = RecordingRepository()
        val scope = TestScope(UnconfinedTestDispatcher())
        val server = MockWebServer()
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        try {
            val client = newClient(repo = repo, scope = scope)
            val result = runCatching {
                client.newCall(Request.Builder().url(server.url("/fails")).build()).execute()
            }

            assertTrue(result.exceptionOrNull() is IOException)
            scope.advanceUntilIdle()
            val transaction = repo.recorded.single()
            assertEquals("GET", transaction.method)
            assertNotNull(transaction.error)
            assertNull(transaction.statusCode)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `enabled false bypasses persistence`() {
        val repo = RecordingRepository()
        val scope = TestScope(UnconfinedTestDispatcher())
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("ok"))

        try {
            val client = newClient(
                repo = repo,
                scope = scope,
                config = HttpInspectorConfig(enabled = false),
            )

            client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()
            scope.advanceUntilIdle()

            assertTrue(repo.recorded.isEmpty())
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `request body over limit is marked truncated and omitted`() {
        val repo = RecordingRepository()
        val scope = TestScope(UnconfinedTestDispatcher())
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("ok"))

        try {
            val client = newClient(
                repo = repo,
                scope = scope,
                config = HttpInspectorConfig(maxBodyBytes = 3L),
            )
            val body = "abcdef".toRequestBody("text/plain".toMediaType())

            client.newCall(
                Request.Builder()
                    .url(server.url("/post"))
                    .post(body)
                    .build(),
            ).execute().close()
            scope.advanceUntilIdle()

            val transaction = repo.recorded.single()
            assertEquals(true, transaction.requestBodyTruncated)
            assertEquals("too-large", transaction.requestBodyOmittedReason)
            assertNull(transaction.requestBody)
        } finally {
            server.shutdown()
        }
    }

    private fun newClient(
        repo: RecordingRepository,
        scope: TestScope,
        config: HttpInspectorConfig = HttpInspectorConfig(),
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpInspectorInterceptor(config, repo, scope))
        .build()

    private class RecordingRepository : HttpTransactionRepository {
        val recorded = mutableListOf<HttpTransaction>()
        private val transactions = MutableStateFlow<List<HttpTransaction>>(emptyList())

        override fun observeTransactions(): Flow<List<HttpTransaction>> = transactions

        override fun observeTransaction(id: Long): Flow<HttpTransaction?> = MutableStateFlow(
            transactions.value.firstOrNull { it.id == id },
        )

        override suspend fun record(transaction: HttpTransaction) {
            recorded += transaction
            transactions.value = recorded.toList()
        }

        override suspend fun clear() {
            recorded.clear()
            transactions.value = emptyList()
        }
    }
}
