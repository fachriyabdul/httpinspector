plugins {
    alias(libs.plugins.fachriyabdul.application)
    alias(libs.plugins.fachriyabdul.compose)
    alias(libs.plugins.fachriyabdul.koin)
}

android {
    namespace = "com.fachriyabdul.httpinterceptor"

    defaultConfig {
        applicationId = "com.fachriyabdul.httpinterceptor"
        versionCode = libs.versions.versionCode.get().toInt()
        versionName = libs.versions.versionName.get()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":http-inspector-core"))
    implementation(project(":http-inspector-view"))
    implementation(project(":http-inspector-compose"))
    implementation(libs.okhttp)
    implementation(libs.kotlinx.coroutines.android)
}
