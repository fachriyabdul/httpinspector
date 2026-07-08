import com.android.build.api.dsl.ApplicationExtension
import com.fachriyabdul.httpinterceptor.buildlogic.convention.ApplicationConfig
import com.fachriyabdul.httpinterceptor.buildlogic.convention.configureAndroidCommon
import com.fachriyabdul.httpinterceptor.buildlogic.convention.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.internal.Actions.with
import org.gradle.kotlin.dsl.configure

class KotlinApplicationConvention: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
            }

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid()
                configureAndroidCommon()

                defaultConfig {
                    applicationId = ApplicationConfig.APPLICATION_ID
                    targetSdk = ApplicationConfig.TARGET_SDK
                    versionCode = ApplicationConfig.VERSION_CODE
                    versionName = ApplicationConfig.VERSION_NAME
                }
            }
        }
    }
}