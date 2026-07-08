package com.fachriyabdul.httpinspector.core

import com.fachriyabdul.httpinspector.core.model.HttpHeader

internal object HeaderCapture {
    private const val REDACTED = "██"

    fun capture(headers: List<HttpHeader>, redactedHeaderNames: Set<String>): List<HttpHeader> =
        headers.map { header ->
            if (header.name.lowercase() in redactedHeaderNames) {
                header.copy(value = REDACTED)
            } else {
                header
            }
        }
}
