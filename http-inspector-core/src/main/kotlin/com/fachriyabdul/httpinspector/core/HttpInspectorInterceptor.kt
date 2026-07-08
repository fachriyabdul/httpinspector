package com.fachriyabdul.httpinspector.core

import com.fachriyabdul.httpinspector.core.model.HttpHeader
import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer

internal class HttpInspectorInterceptor(
    private val config: HttpInspectorConfig,
    private val repository: HttpTransactionRepository,
    private val scope: CoroutineScope,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!config.enabled) {
            return chain.proceed(request)
        }

        val startedAt = System.currentTimeMillis()
        val requestBody = captureRequestBody(request)

        return try {
            val response = chain.proceed(request)
            val finishedAt = System.currentTimeMillis()
            persist(buildTransaction(request, response, startedAt, finishedAt, requestBody, error = null))
            response
        } catch (exception: IOException) {
            val finishedAt = System.currentTimeMillis()
            persist(buildTransaction(request, response = null, startedAt, finishedAt, requestBody, error = exception.toInspectorMessage()))
            throw exception
        }
    }

    private fun persist(transaction: HttpTransaction) {
        scope.launch {
            repository.record(transaction)
        }
    }

    private fun buildTransaction(
        request: Request,
        response: Response?,
        startedAt: Long,
        finishedAt: Long,
        requestBody: BodyCapture,
        error: String?,
    ): HttpTransaction {
        val responseBody = response?.let { captureResponseBody(it) } ?: BodyCapture.Empty
        return HttpTransaction(
            id = 0L,
            requestStartedAt = startedAt,
            responseFinishedAt = finishedAt,
            durationMs = finishedAt - startedAt,
            method = request.method,
            url = request.url.toString(),
            host = request.url.host,
            path = request.url.encodedPath,
            protocol = response?.protocol?.toString(),
            statusCode = response?.code,
            statusMessage = response?.message,
            requestHeaders = HeaderCapture.capture(request.headers.toHttpHeaders(), config.redactHeadersLower),
            responseHeaders = HeaderCapture.capture(response?.headers?.toHttpHeaders().orEmpty(), config.redactHeadersLower),
            requestBody = requestBody.body,
            responseBody = responseBody.body,
            requestContentType = request.body?.contentType()?.toString(),
            responseContentType = response?.body?.contentType()?.toString(),
            requestContentLength = requestBody.contentLength,
            responseContentLength = responseBody.contentLength,
            requestBodyTruncated = requestBody.truncated,
            responseBodyTruncated = responseBody.truncated,
            requestBodyOmittedReason = requestBody.omittedReason,
            responseBodyOmittedReason = responseBody.omittedReason,
            error = error,
        )
    }

    private fun captureRequestBody(request: Request): BodyCapture {
        val body = request.body ?: return BodyCapture.Empty
        val contentLength = body.safeContentLength()
        if (!config.captureRequestBody) {
            return BodyCapture(body = null, truncated = false, omittedReason = "capture-disabled", contentLength = contentLength)
        }
        if (request.hasEncodedBody()) {
            return BodyCapture(body = null, truncated = false, omittedReason = "encoded", contentLength = contentLength)
        }
        if (body.isDuplex() || body.isOneShot()) {
            return BodyCapture(body = null, truncated = false, omittedReason = "streamed", contentLength = contentLength)
        }
        if (contentLength != null && contentLength > config.maxBodyBytes) {
            return BodyCapture(body = null, truncated = true, omittedReason = "too-large", contentLength = contentLength)
        }
        if (isBinary(body.contentType())) {
            return BodyCapture(body = null, truncated = false, omittedReason = "binary", contentLength = contentLength)
        }

        return try {
            val buffer = Buffer()
            body.writeTo(buffer)
            val bytes = buffer.readByteArray()
            if (bytes.size.toLong() > config.maxBodyBytes) {
                BodyCapture(body = null, truncated = true, omittedReason = "too-large", contentLength = contentLength)
            } else if (bytes.looksBinary()) {
                BodyCapture(body = null, truncated = false, omittedReason = "binary", contentLength = contentLength)
            } else {
                BodyCapture(body = bytes.toString(Charsets.UTF_8), truncated = false, omittedReason = null, contentLength = contentLength)
            }
        } catch (throwable: Throwable) {
            BodyCapture(body = null, truncated = false, omittedReason = "unreadable:${throwable.javaClass.simpleName}", contentLength = contentLength)
        }
    }

    private fun captureResponseBody(response: Response): BodyCapture {
        val body = response.body ?: return BodyCapture.Empty
        val contentLength = body.contentLength().takeIf { it >= 0L }
        if (!config.captureResponseBody) {
            return BodyCapture(body = null, truncated = false, omittedReason = "capture-disabled", contentLength = contentLength)
        }
        if (response.hasEncodedBody()) {
            return BodyCapture(body = null, truncated = false, omittedReason = "encoded", contentLength = contentLength)
        }
        if (isBinary(body.contentType())) {
            return BodyCapture(body = null, truncated = false, omittedReason = "binary", contentLength = contentLength)
        }

        return try {
            val peeked = response.peekBody(config.maxBodyBytes)
            val peekedLength = peeked.contentLength()
            val bytes = peeked.bytes()
            val truncated = when {
                contentLength != null -> contentLength > config.maxBodyBytes
                peekedLength >= 0L -> peekedLength >= config.maxBodyBytes
                else -> false
            }
            if (bytes.looksBinary()) {
                BodyCapture(body = null, truncated = truncated, omittedReason = "binary", contentLength = contentLength)
            } else {
                BodyCapture(body = bytes.toString(Charsets.UTF_8), truncated = truncated, omittedReason = null, contentLength = contentLength)
            }
        } catch (throwable: Throwable) {
            BodyCapture(body = null, truncated = false, omittedReason = "unreadable:${throwable.javaClass.simpleName}", contentLength = contentLength)
        }
    }

    private fun isBinary(contentType: MediaType?): Boolean {
        if (contentType == null) return false
        val type = contentType.type.lowercase()
        val subtype = contentType.subtype.lowercase()
        return type == "image" ||
            type == "audio" ||
            type == "video" ||
            subtype == "octet-stream" ||
            subtype.endsWith("+octet-stream")
    }

    private fun Request.hasEncodedBody(): Boolean = header("Content-Encoding")
        ?.let { !it.equals("identity", ignoreCase = true) }
        ?: false

    private fun Response.hasEncodedBody(): Boolean = header("Content-Encoding")
        ?.let { !it.equals("identity", ignoreCase = true) }
        ?: false

    private fun RequestBody.safeContentLength(): Long? =
        runCatching { contentLength().takeIf { it >= 0L } }.getOrNull()

    private fun Headers.toHttpHeaders(): List<HttpHeader> =
        names().flatMap { name -> values(name).map { value -> HttpHeader(name, value) } }

    private fun IOException.toInspectorMessage(): String = "${javaClass.simpleName}: ${message.orEmpty()}"

    private fun ByteArray.looksBinary(): Boolean =
        any { byte ->
            val value = byte.toInt() and 0xff
            value < 0x20 && value != '\t'.code && value != '\n'.code && value != '\r'.code
        }

    private data class BodyCapture(
        val body: String?,
        val truncated: Boolean,
        val omittedReason: String?,
        val contentLength: Long?,
    ) {
        companion object {
            val Empty = BodyCapture(body = null, truncated = false, omittedReason = null, contentLength = null)
        }
    }
}
