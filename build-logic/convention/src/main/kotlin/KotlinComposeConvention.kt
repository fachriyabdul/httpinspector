import com.fachriyabdul.httpinterceptor.buildlogic.convention.android
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.androidTestImplementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.debugImplementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.getLibrary
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.implementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.kotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class KotlinComposeConvention: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            kotlin {
                android {
                    buildFeatures.apply {
                        compose = true
                    }
                }

                dependencies {
                    implementation(getLibrary("androidx-activity-compose"))

                    implementation(platform(getLibrary("androidx-compose-bom")))
                    androidTestImplementation(platform(getLibrary("androidx-compose-bom")))

                    implementation(getLibrary("androidx-compose-ui"))
                    implementation(getLibrary("androidx-compose-ui-graphics"))

//                    implementation(getLibrary("compose-foundation"))
//                    implementation(getLibrary("compose-foundation-layout"))
//
//                    implementation(getLibrary("compose-runtime"))
//
//                    implementation(getLibrary("compose-animation"))
//                    implementation(getLibrary("compose-animation-graphics"))

                    implementation(getLibrary("androidx-compose-material3"))

                    implementation(getLibrary("androidx-compose-ui-tooling-preview"))
                    debugImplementation(getLibrary("androidx-compose-ui-tooling"))
                    debugImplementation(getLibrary("androidx-compose-ui-test-manifest"))

                    androidTestImplementation(getLibrary("androidx-compose-ui-test-junit4"))
                }
            }
        }
    }
}