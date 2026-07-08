package com.fachriyabdul.httpinspector.core.persistence

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "http_transactions")
internal data class HttpTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val requestStartedAt: Long,
    val responseFinishedAt: Long?,
    val durationMs: Long?,
    val method: String,
    val url: String,
    val host: String,
    val path: String,
    val protocol: String?,
    val statusCode: Int?,
    val statusMessage: String?,
    val requestHeaders: String,
    val responseHeaders: String,
    val requestBody: String?,
    val responseBody: String?,
    val requestContentType: String?,
    val responseContentType: String?,
    val requestContentLength: Long?,
    val responseContentLength: Long?,
    val requestBodyTruncated: Boolean,
    val responseBodyTruncated: Boolean,
    val requestBodyOmittedReason: String?,
    val responseBodyOmittedReason: String?,
    val error: String?,
)
