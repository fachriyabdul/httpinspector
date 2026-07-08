package com.fachriyabdul.httpinspector.core.model

import kotlinx.serialization.Serializable

@Serializable
public data class HttpTransaction(
    public val id: Long,
    public val requestStartedAt: Long,
    public val responseFinishedAt: Long?,
    public val durationMs: Long?,
    public val method: String,
    public val url: String,
    public val host: String,
    public val path: String,
    public val protocol: String?,
    public val statusCode: Int?,
    public val statusMessage: String?,
    public val requestHeaders: List<HttpHeader>,
    public val responseHeaders: List<HttpHeader>,
    public val requestBody: String?,
    public val responseBody: String?,
    public val requestContentType: String?,
    public val responseContentType: String?,
    public val requestContentLength: Long?,
    public val responseContentLength: Long?,
    public val requestBodyTruncated: Boolean,
    public val responseBodyTruncated: Boolean,
    public val requestBodyOmittedReason: String?,
    public val responseBodyOmittedReason: String?,
    public val error: String?,
)
