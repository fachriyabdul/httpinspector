import com.vanniktech.maven.publish.AndroidSingleVariantLibrary

plugins {
    alias(libs.plugins.fachriyabdul.library)
    alias(libs.plugins.vanniktech.publish)
}

android {
    namespace = "com.fachriyabdul.httpinspector.view"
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
        artifactId = "http-inspector-view",
        version = "0.1.0",
    )
    pom {
        name.set("HTTP Inspector View")
        description.set("Material View bottom sheet UI for HTTP Inspector.")
    }
    publishToMavenCentral()
    if (providers.gradleProperty("signingInMemoryKey").isPresent || providers.gradleProperty("signing.keyId").isPresent) {
        signAllPublications()
    }
}

dependencies {
    api(project(":http-inspector-core"))
    api(libs.androidx.appcompat)
    api(libs.androidx.fragment.ktx)
    api(libs.androidx.recyclerview)
    api(libs.material)
}
