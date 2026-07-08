package com.fachriyabdul.httpinterceptor

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.fachriyabdul.httpinspector.compose.HttpInspectorBottomSheet
import com.fachriyabdul.httpinspector.core.HttpInspector
import com.fachriyabdul.httpinspector.view.HttpInspectorView
import com.fachriyabdul.httpinterceptor.ui.theme.FachriyabdulTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val inspector = (application as HttpInterceptorSampleApp).inspector
        enableEdgeToEdge()
        setContent {
            FachriyabdulTheme {
                Scaffold { innerPadding ->
                    InspectorSampleScreen(
                        inspector = inspector,
                        onOpenViewSheet = { HttpInspectorView.show(this@MainActivity, inspector) },
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectorSampleScreen(
    inspector: HttpInspector,
    onOpenViewSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val client = remember(inspector) {
        OkHttpClient.Builder()
            .addInterceptor(inspector.interceptor)
            .build()
    }
    var composeSheetVisible by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Ready") }

    fun runRequest(request: Request) {
        status = "Running ${request.method}..."
        scope.launch {
            status = withContext(Dispatchers.IO) {
                runCatching {
                    client.newCall(request).execute().use { response ->
                        "${request.method} ${response.code}"
                    }
                }.getOrElse { throwable ->
                    "${request.method} failed: ${throwable.javaClass.simpleName}"
                }
            }
        }
    }

    Column(
        modifier = modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "HTTP Inspector Sample",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = status,
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    runRequest(
                        Request.Builder()
                            .url("https://httpbin.org/get")
                            .get()
                            .build(),
                    )
                },
            ) {
                Text("GET")
            }
            Button(
                onClick = {
                    val body = """{"hello":"inspector"}"""
                        .toRequestBody("application/json".toMediaType())
                    runRequest(
                        Request.Builder()
                            .url("https://httpbin.org/post")
                            .post(body)
                            .build(),
                    )
                },
            ) {
                Text("POST")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { composeSheetVisible = true }) {
                Text("Open Compose")
            }
            Button(onClick = onOpenViewSheet) {
                Text("Open View")
            }
        }
    }

    HttpInspectorBottomSheet(
        inspector = inspector,
        visible = composeSheetVisible,
        onDismissRequest = { composeSheetVisible = false },
    )
}

@Preview(showBackground = true)
@Composable
private fun InspectorSamplePreview() {
    FachriyabdulTheme {
        Text("HTTP Inspector Sample")
    }
}
