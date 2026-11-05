package com.pantrixui.android.plugins.utils

import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.api.plugins.PluginManager
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.accessors.runtime.extensionOf
import org.gradle.plugin.use.PluginDependency

/** Applies the plugin a version catalogue's alias names. */
internal fun PluginManager.alias(notation: Provider<PluginDependency>) {
    apply(notation.get().pluginId)
}

/** The version catalogue, `gradle/libs.versions.toml`, as the build scripts see it. */
internal val Project.libs: LibrariesForLibs
    get() = extensionOf(this, "libs") as LibrariesForLibs
