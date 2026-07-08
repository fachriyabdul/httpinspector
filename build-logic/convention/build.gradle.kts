plugins {
    `kotlin-dsl`
}

group = "com.fachriyabdul.httpinterceptor.buildlogic.convention"

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.ksp.gradle.plugin)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("application") {
            id = "com.fachriyabdul.httpinterceptor.application"
            implementationClass = "KotlinApplicationConvention"
        }
        register("library") {
            id = "com.fachriyabdul.httpinterceptor.library"
            implementationClass = "KotlinLibraryConvention"
        }
        register("compose") {
            id = "com.fachriyabdul.httpinterceptor.compose"
            implementationClass = "KotlinComposeConvention"
        }
        register("koin") {
            id = "com.fachriyabdul.httpinterceptor.koin"
            implementationClass = "KoinConvention"
        }
        register("serialization") {
            id = "com.fachriyabdul.httpinterceptor.serialization"
            implementationClass = "SerializationConvention"
        }
    }
}