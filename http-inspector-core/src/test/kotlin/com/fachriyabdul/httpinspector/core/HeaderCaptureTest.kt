package com.fachriyabdul.httpinspector.core

import com.fachriyabdul.httpinspector.core.model.HttpHeader
import org.junit.Assert.assertEquals
import org.junit.Test

class HeaderCaptureTest {
    @Test
    fun `redacts configured headers case insensitively`() {
        val headers = listOf(
            HttpHeader("Authorization", "Bearer token"),
            HttpHeader("x-api-key", "secret"),
            HttpHeader("Accept", "application/json"),
        )

        val captured = HeaderCapture.capture(
            headers = headers,
            redactedHeaderNames = setOf("authorization", "x-api-key"),
        )

        assertEquals("██", captured[0].value)
        assertEquals("██", captured[1].value)
        assertEquals("application/json", captured[2].value)
    }
}
