package com.fachriyabdul.httpinspector.core.persistence

import com.fachriyabdul.httpinspector.core.model.HttpHeader
import com.fachriyabdul.httpinspector.core.model.HttpTransaction
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

internal object EntityMappers {
    private val json = Json { ignoreUnknownKeys = true }
    private val headerListSerializer = ListSerializer(HttpHeader.serializer())

    fun HttpTransactionEntity.toDomain(): HttpTransaction = HttpTransaction(
        id = id,
        requestStartedAt = requestStartedAt,
        responseFinishedAt = responseFinishedAt,
        durationMs = durationMs,
        method = method,
        url = url,
        host = host,
        path = path,
        protocol = protocol,
        statusCode = statusCode,
        statusMessage = statusMessage,
        requestHeaders = json.decodeFromString(headerListSerializer, requestHeaders),
        responseHeaders = json.decodeFromString(headerListSerializer, responseHeaders),
        requestBody = requestBody,
        responseBody = responseBody,
        requestContentType = requestContentType,
        responseContentType = responseContentType,
        requestContentLength = requestContentLength,
        responseContentLength = responseContentLength,
        requestBodyTruncated = requestBodyTruncated,
        responseBodyTruncated = responseBodyTruncated,
        requestBodyOmittedReason = requestBodyOmittedReason,
        responseBodyOmittedReason = responseBodyOmittedReason,
        error = error,
    )

    fun HttpTransaction.toEntity(): HttpTransactionEntity = HttpTransactionEntity(
        id = id,
        requestStartedAt = requestStartedAt,
        responseFinishedAt = responseFinishedAt,
        durationMs = durationMs,
        method = method,
        url = url,
        host = host,
        path = path,
        protocol = protocol,
        statusCode = statusCode,
        statusMessage = statusMessage,
        requestHeaders = json.encodeToString(headerListSerializer, requestHeaders),
        responseHeaders = json.encodeToString(headerListSerializer, responseHeaders),
        requestBody = requestBody,
        responseBody = responseBody,
        requestContentType = requestContentType,
        responseContentType = responseContentType,
        requestContentLength = requestContentLength,
        responseContentLength = responseContentLength,
        requestBodyTruncated = requestBodyTruncated,
        responseBodyTruncated = responseBodyTruncated,
        requestBodyOmittedReason = requestBodyOmittedReason,
        responseBodyOmittedReason = responseBodyOmittedReason,
        error = error,
    )
}
