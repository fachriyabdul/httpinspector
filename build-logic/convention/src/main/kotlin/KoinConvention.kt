import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.getLibrary
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.implementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.kotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class KoinConvention: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("io.insert-koin.compiler.plugin")
            }

            kotlin {
                dependencies {
                    implementation(platform(getLibrary("koin-bom")))
                    implementation(getLibrary("koin-core"))
                    implementation(getLibrary("koin-android"))
                    implementation(getLibrary("koin-annotations"))

                    implementation(getLibrary("koin-compose"))
                    implementation(getLibrary("koin-compose-viewmodel"))
                    implementation(getLibrary("koin-navigation"))
                    implementation(getLibrary("koin-navigation3"))
                    implementation(getLibrary("koin-androidx-compose"))
                }
            }
        }
    }
}