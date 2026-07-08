import com.vanniktech.maven.publish.AndroidSingleVariantLibrary

plugins {
    alias(libs.plugins.fachriyabdul.library)
    alias(libs.plugins.fachriyabdul.compose)
    alias(libs.plugins.vanniktech.publish)
}

android {
    namespace = "com.fachriyabdul.httpinspector.compose"
}

mavenPublishing {
    configure(
        AndroidSingleVariantLibrary(
            variant = "release",
            sourcesJar = true,
            publishJavadocJar = true,
        ),
    )
    coordinates(
        groupId = "com.fachriyabdul.httpinspector",
        artifactId = "http-inspector-compose",
        version = "0.1.0",
    )
    pom {
        name.set("HTTP Inspector Compose")
        description.set("Material3 Compose bottom sheet UI for HTTP Inspector.")
    }
    publishToMavenCentral()
    if (providers.gradleProperty("signingInMemoryKey").isPresent || providers.gradleProperty("signing.keyId").isPresent) {
        signAllPublications()
    }
}

dependencies {
    api(project(":http-inspector-core"))
}
