package com.fachriyabdul.httpinspector.core.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class HttpStatusCategoryTest {
    @Test
    fun `classifies status codes and failures`() {
        assertEquals(HttpStatusCategory.SUCCESS, HttpStatusCategory.from(statusCode = 200, hasError = false))
        assertEquals(HttpStatusCategory.REDIRECT, HttpStatusCategory.from(statusCode = 302, hasError = false))
        assertEquals(HttpStatusCategory.CLIENT_ERROR, HttpStatusCategory.from(statusCode = 404, hasError = false))
        assertEquals(HttpStatusCategory.SERVER_ERROR, HttpStatusCategory.from(statusCode = 500, hasError = false))
        assertEquals(HttpStatusCategory.FAILED, HttpStatusCategory.from(statusCode = null, hasError = true))
        assertEquals(HttpStatusCategory.PENDING, HttpStatusCategory.from(statusCode = null, hasError = false))
    }
}
