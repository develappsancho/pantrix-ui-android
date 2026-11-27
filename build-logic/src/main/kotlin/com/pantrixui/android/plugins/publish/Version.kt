package com.pantrixui.android.plugins.publish

import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.util.Properties

/**
 * The version the library is published under: `-PPANTRIX_VERSION=<version>` where a build gives one, and else the
 * `version` of `version.properties` at the root of the repository. The documents for coding assistants say it, and a
 * skill that names another stops their build.
 */
internal fun Project.pantrixVersion(): Provider<String> = providers.gradleProperty(VERSION_PROPERTY).orElse(
    providers.fileContents(layout.settingsDirectory.file(VERSION_FILE)).asText.map { text ->
        val properties = Properties().apply { load(text.reader()) }
        checkNotNull(properties.getProperty(VERSION_KEY)) { "$VERSION_FILE says no $VERSION_KEY" }.trim()
    }
)

/** The account the repository is under. */
private const val OWNER = "develappsancho"

/** The repository of the library's sources. */
private const val REPOSITORY = "pantrix-ui-android"

/** The library's repository on GitHub, where a reader finds a file of it. */
internal const val PANTRIX_PROJECT_URL = "https://github.com/$OWNER/$REPOSITORY"

private const val VERSION_FILE = "version.properties"
private const val VERSION_KEY = "version"
private const val VERSION_PROPERTY = "PANTRIX_VERSION"
