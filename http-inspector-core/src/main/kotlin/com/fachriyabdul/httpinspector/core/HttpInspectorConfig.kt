package com.fachriyabdul.httpinspector.core

internal data class HttpInspectorConfig(
    val enabled: Boolean = true,
    val maxTransactions: Int = DEFAULT_MAX_TRANSACTIONS,
    val maxAgeMillis: Long? = null,
    val maxBodyBytes: Long = DEFAULT_MAX_BODY_BYTES,
    val redactHeaders: Set<String> = DEFAULT_REDACT_HEADERS,
    val captureRequestBody: Boolean = true,
    val captureResponseBody: Boolean = true,
) {
    val redactHeadersLower: Set<String> = redactHeaders.mapTo(HashSet()) { it.lowercase() }

    companion object {
        val DEFAULT_REDACT_HEADERS: Set<String> = setOf(
            "Authorization",
            "Cookie",
            "Set-Cookie",
            "X-Api-Key",
        )
        const val DEFAULT_MAX_BODY_BYTES: Long = 1_048_576L
        const val DEFAULT_MAX_TRANSACTIONS: Int = 500
    }
}
