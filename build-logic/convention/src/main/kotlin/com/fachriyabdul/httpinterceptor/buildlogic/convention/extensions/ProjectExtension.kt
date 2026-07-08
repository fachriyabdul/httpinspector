package com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

val Project.libs
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

private fun VersionCatalog.getLibrary(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow {
        IllegalArgumentException(
            "Library alias '$alias' was not found in libs.versions.toml"
        )
    }

fun Project.getLibrary(alias: String): Provider<MinimalExternalModuleDependency> =
    libs.getLibrary(alias)