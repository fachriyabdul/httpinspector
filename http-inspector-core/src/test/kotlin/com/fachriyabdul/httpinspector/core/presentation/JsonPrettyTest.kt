package com.fachriyabdul.httpinspector.core.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonPrettyTest {
    @Test
    fun `pretty prints valid json and leaves invalid input unchanged`() {
        assertEquals(
            """
            {
                "a": 1,
                "b": [
                    2,
                    3
                ]
            }
            """.trimIndent(),
            JsonPretty.pretty("""{"a":1,"b":[2,3]}"""),
        )
        assertEquals("hello", JsonPretty.pretty("hello"))
    }

    @Test
    fun `detects json content types`() {
        assertEquals(true, JsonPretty.looksLikeJson("application/json"))
        assertEquals(true, JsonPretty.looksLikeJson("application/vnd.api+json"))
        assertEquals(false, JsonPretty.looksLikeJson("text/html"))
    }
}
