package com.fachriyabdul.httpinspector.compose

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fachriyabdul.httpinspector.core.HttpInspector
import android.os.Bundle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

internal object HttpInspectorComposeTestContent {
    var content: (@Composable () -> Unit)? = null
}

class HttpInspectorComposeTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HttpInspectorComposeTestContent.content?.invoke()
        }
    }
}

@RunWith(AndroidJUnit4::class)
class HttpInspectorBottomSheetTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun bottomSheetShowsEmptyState() {
        val inspector = HttpInspector.Builder(ApplicationProvider.getApplicationContext()).enabled(false).build()
        try {
            HttpInspectorComposeTestContent.content = {
                MaterialTheme {
                    HttpInspectorBottomSheet(
                        inspector = inspector,
                        visible = true,
                        onDismissRequest = {},
                    )
                }
            }

            ActivityScenario.launch(HttpInspectorComposeTestActivity::class.java).use {
                composeRule.waitForIdle()
                composeRule.onNodeWithText("HTTP Inspector").assertIsDisplayed()
                composeRule.onNodeWithText("No requests captured yet.").assertIsDisplayed()
            }
        } finally {
            HttpInspectorComposeTestContent.content = null
            inspector.shutdown()
        }
    }
}
