package com.pantrixui.android.plugins.utils

import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.dsl.DependencyHandler

internal fun DependencyHandler.implementation(dependency: Any) {
    add("implementation", dependency)
}

internal fun DependencyHandler.debugImplementation(dependency: Any) {
    add("debugImplementation", dependency)
}

internal fun DependencyHandler.testImplementation(dependency: Any) {
    add("testImplementation", dependency)
}

internal fun DependencyHandler.ksp(dependency: Any) {
    add("ksp", dependency)
}

internal fun DependencyHandler.compileOnly(dependency: Any) {
    add("compileOnly", dependency)
}

internal fun DependencyHandler.coreLibraryDesugaring(dependency: Any) {
    add("coreLibraryDesugaring", dependency)
}

internal fun DependencyHandler.detektPlugins(dependency: Any) {
    add("detektPlugins", dependency)
}

internal fun DependencyHandler.project(
    path: String,
    configuration: String? = null
): Dependency {
    return project(
        mapOf(
            "path" to path,
            "configuration" to configuration
        ).filterValues { it != null }
    )
}
