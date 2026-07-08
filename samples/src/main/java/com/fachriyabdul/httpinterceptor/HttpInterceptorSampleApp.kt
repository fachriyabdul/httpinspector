package com.fachriyabdul.httpinterceptor

import android.app.Application
import com.fachriyabdul.httpinspector.core.HttpInspector

class HttpInterceptorSampleApp : Application() {
    val inspector: HttpInspector by lazy {
        HttpInspector.Builder(this)
            .enabled(BuildConfig.DEBUG)
            .build()
    }
}
