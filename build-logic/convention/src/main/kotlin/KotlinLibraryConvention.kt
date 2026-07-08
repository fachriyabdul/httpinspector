import com.android.build.api.dsl.LibraryExtension
import com.fachriyabdul.httpinterceptor.buildlogic.convention.configureAndroidCommon
import com.fachriyabdul.httpinterceptor.buildlogic.convention.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class KotlinLibraryConvention: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
            }

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid()
                configureAndroidCommon()
            }
        }
    }
}