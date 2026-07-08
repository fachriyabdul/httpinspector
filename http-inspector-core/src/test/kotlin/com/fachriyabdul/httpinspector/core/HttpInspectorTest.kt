package com.fachriyabdul.httpinspector.core

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class HttpInspectorTest {
    @Test
    fun `builder exposes interceptor and observable repository`() {
        val inspector = HttpInspector.Builder(ApplicationProvider.getApplicationContext())
            .enabled(false)
            .build()

        assertNotNull(inspector.interceptor)
        assertNotNull(inspector.observeTransactions())

        inspector.shutdown()
    }
}
