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

/**
 * The number Android orders an app's versions by, from the library's [version]: two places for each of its parts, so
 * that 1.2.3 is 10203 and every later version has a larger one. A version being built, `1.2.3-SNAPSHOT`, has the number
 * of the release it becomes.
 */
internal fun versionCodeOf(version: String): Int {
    val parts = version.substringBefore('-').split('.').map { it.toInt() }
    require(parts.size == PARTS && parts.drop(1).all { it < PLACES }) { "$version is not major.minor.patch" }
    return parts.fold(0) { code, part -> code * PLACES + part }
}

/** The account the repository is under. */
private const val OWNER = "develappsancho"

/** The library's repository: its sources, its releases with their notes, and its packages. */
private const val REPOSITORY = "pantrix-ui-android"

/** The library's repository on GitHub, where a reader finds a file of it. */
internal const val PANTRIX_PROJECT_URL = "https://github.com/$OWNER/$REPOSITORY"

/** The Maven registry of GitHub Packages that belongs to that repository. */
internal const val PANTRIX_MAVEN_URL = "https://maven.pkg.github.com/$OWNER/$REPOSITORY"

private const val PARTS = 3
private const val PLACES = 100

private const val VERSION_FILE = "version.properties"
private const val VERSION_KEY = "version"
private const val VERSION_PROPERTY = "PANTRIX_VERSION"
