package com.fachriyabdul.httpinterceptor.buildlogic.convention

import com.android.build.api.dsl.CommonExtension
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.androidTestImplementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.coreLibraryDesugaring
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.getLibrary
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.implementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.testImplementation
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.DependencyHandlerScope
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

internal fun Project.kotlin(
    configure: KotlinAndroidExtension.() -> Unit,
) {
    extensions.configure<KotlinAndroidExtension>("kotlin") {
        configure()
    }
}

internal fun Project.android(
    configure: CommonExtension.() -> Unit,
) {
    extensions.configure<CommonExtension>("android") {
        configure()
    }
}

internal fun Project.configureKotlinAndroid() {
    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            languageVersion.set(KotlinVersion.KOTLIN_2_3)
        }
    }
}

internal fun Project.configureAndroidCommon() {
    android {
        compileSdk = ApplicationConfig.COMPILE_SDK

        defaultConfig.apply {
            minSdk = ApplicationConfig.MIN_SDK

            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        compileOptions.apply {
            isCoreLibraryDesugaringEnabled = true
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }

        dependencies {
            implementation(getLibrary("androidx-core-ktx"))
            implementation(getLibrary("kotlinx-coroutines-android"))

            implementTest(this)

            coreLibraryDesugaring(getLibrary("android-desugarJdkLibs"))
        }
    }
}

internal fun Project.implementTest(
    scope: DependencyHandlerScope,
) {
    scope.testImplementation(getLibrary("junit"))
    scope.androidTestImplementation(getLibrary("androidx-junit"))

    scope.androidTestImplementation(getLibrary("androidx-espresso-core"))

    scope.testImplementation(getLibrary("kotlinx-coroutines-test"))
    scope.androidTestImplementation(getLibrary("kotlinx-coroutines-test"))
}