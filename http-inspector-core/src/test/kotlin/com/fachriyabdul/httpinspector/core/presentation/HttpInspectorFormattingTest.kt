package com.fachriyabdul.httpinspector.core.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class HttpInspectorFormattingTest {
    @Test
    fun `formats duration and bytes compactly`() {
        assertEquals("120 ms", HttpInspectorFormatting.formatDuration(120L))
        assertEquals("2.5 s", HttpInspectorFormatting.formatDuration(2_500L))
        assertEquals("512 B", HttpInspectorFormatting.formatBytes(512L))
        assertEquals("1.0 KiB", HttpInspectorFormatting.formatBytes(1024L))
        assertEquals("1.5 MiB", HttpInspectorFormatting.formatBytes(1_572_864L))
    }

    @Test
    fun `formats timestamp in stable utc form`() {
        assertEquals("1970-01-01 00:00:00.000", HttpInspectorFormatting.formatTimestamp(0L))
    }
}
