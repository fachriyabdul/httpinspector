package com.fachriyabdul.httpinspector.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HttpInspectorConfigTest {
    @Test
    fun `defaults favor debug usability with privacy redaction`() {
        val config = HttpInspectorConfig()

        assertTrue(config.enabled)
        assertEquals(500, config.maxTransactions)
        assertEquals(null, config.maxAgeMillis)
        assertEquals(1_048_576L, config.maxBodyBytes)
        assertTrue(config.captureRequestBody)
        assertTrue(config.captureResponseBody)
        assertTrue("authorization" in config.redactHeadersLower)
        assertTrue("cookie" in config.redactHeadersLower)
        assertTrue("set-cookie" in config.redactHeadersLower)
        assertTrue("x-api-key" in config.redactHeadersLower)
    }
}
