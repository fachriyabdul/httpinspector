package com.fachriyabdul.httpinspector.view

import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fachriyabdul.httpinspector.core.HttpInspector
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

class HttpInspectorViewTestActivity : FragmentActivity()

@RunWith(AndroidJUnit4::class)
class HttpInspectorViewSmokeTest {
    @Test
    fun showAddsBottomSheetFragment() {
        ActivityScenario.launch(HttpInspectorViewTestActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val inspector = HttpInspector.Builder(activity).enabled(false).build()

                HttpInspectorView.show(activity, inspector)
                activity.supportFragmentManager.executePendingTransactions()

                assertNotNull(activity.supportFragmentManager.findFragmentByTag("http_inspector"))
                inspector.shutdown()
            }
        }
    }
}
