import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.getLibrary
import com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions.implementation
import com.fachriyabdul.httpinterceptor.buildlogic.convention.kotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class SerializationConvention: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            kotlin {
                dependencies {
                    implementation(getLibrary("kotlinx-serialization-json"))
                }
            }
        }
    }
}