package com.fachriyabdul.httpinterceptor.buildlogic.convention.extensions

import org.gradle.api.artifacts.MinimalExternalModuleDependency

fun MinimalExternalModuleDependency.toArtifactNotation(): String {
    val version = versionConstraint.requiredVersion
        .ifBlank { versionConstraint.preferredVersion }
        .ifBlank { versionConstraint.strictVersion }

    check(version.isNotBlank()) {
        "Missing version for ${module.group}:${module.name}"
    }

    return "${module.group}:${module.name}:$version"
}