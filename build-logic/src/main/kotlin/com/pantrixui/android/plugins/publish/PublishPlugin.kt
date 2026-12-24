package com.pantrixui.android.plugins.publish

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.credentials.PasswordCredentials
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPom
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType

/**
 * Publishes a module as `com.pantrixui.android:<its name>`, under the version of [pantrixVersion]: an Android library
 * as its release AAR, a module of the JVM alone, the detekt rules and the MCP server, as its jar. Its sources go with
 * either.
 *
 * It is published to three places (docs/guide/publishing/PUBLISHING_GUIDE.md):
 *
 * - **The local Maven repository,** `./gradlew publishToMavenLocal`, for an app on the same machine.
 * - **GitHub Packages,** the Maven registry of the library's own repository ([PANTRIX_MAVEN_URL]),
 *   `./gradlew publishAllPublicationsToGitHubPackagesRepository`. It takes a personal access token: the Gradle
 *   properties `GitHubPackagesUsername` and `GitHubPackagesPassword`, which stand in the user's own
 *   `~/.gradle/gradle.properties` and never in the repository. Only a build that publishes there asks for them.
 *
 * - **The repository's GitHub Pages,** a plain Maven repository that anyone reads without a token
 *   (`https://develappsancho.github.io/pantrix-ui-android/maven`): `publishAllPublicationsToPagesRepository` with
 *   `-Ppantrix.release.pages=<folder>` adds the version to the copy of it in that folder, which
 *   `tooling/release/release.sh` makes and sends out.
 *
 * Compose comes to the library at the versions of its bill of materials, which an app may not have: a dependency is
 * published with the version it was resolved to here, so that an app needs no bill of materials to use the library.
 */
class PublishPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("maven-publish")
        group = GROUP
        version = pantrixVersion().get()

        extensions.configure<PublishingExtension> {
            repositories.maven {
                name = GITHUB_PACKAGES
                url = uri(PANTRIX_MAVEN_URL)
                credentials(PasswordCredentials::class.java)
            }
            val pages = providers.gradleProperty(PAGES_FOLDER).orNull
            if (pages != null) {
                repositories.maven {
                    name = PAGES
                    url = rootProject.file(pages).toURI()
                }
            }
            publications.withType<MavenPublication>().configureEach {
                pom { describe(target) }
            }
        }
        pluginManager.withPlugin(ANDROID_LIBRARY) { publishTheAar() }
        pluginManager.withPlugin(KOTLIN_JVM) { publishTheJar() }
    }

    private fun Project.publishTheAar() {
        extensions.configure<LibraryExtension> {
            publishing { singleVariant(RELEASE) { withSourcesJar() } }
        }
        extensions.configure<PublishingExtension> {
            publications.register<MavenPublication>(PUBLICATION) {
                versionMapping { allVariants { fromResolutionOf(RELEASE_CLASSPATH) } }
                // The Android plugin makes the component once the build file has been read.
                afterEvaluate { from(components.getByName(RELEASE)) }
            }
        }
    }

    private fun Project.publishTheJar() {
        extensions.configure<JavaPluginExtension> { withSourcesJar() }
        extensions.configure<PublishingExtension> {
            publications.register<MavenPublication>(PUBLICATION) { from(components.getByName(JAVA)) }
        }
    }

    private fun MavenPom.describe(project: Project) {
        name.set("Pantrix UI Android ${project.name}")
        description.set(project.provider { project.description })
        url.set(PANTRIX_PROJECT_URL)
        inceptionYear.set(INCEPTION_YEAR)
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set(DEVELOPER)
                name.set(DEVELOPER)
                url.set("https://github.com/$DEVELOPER")
            }
        }
        scm {
            url.set(PANTRIX_PROJECT_URL)
            connection.set("scm:git:$PANTRIX_PROJECT_URL.git")
            developerConnection.set("scm:git:$PANTRIX_PROJECT_URL.git")
        }
    }

    private companion object {
        const val GROUP = "com.pantrixui.android"
        const val DEVELOPER = "developersancho"
        const val INCEPTION_YEAR = "2026"
        const val GITHUB_PACKAGES = "GitHubPackages"
        const val PAGES = "Pages"
        const val PAGES_FOLDER = "pantrix.release.pages"

        const val ANDROID_LIBRARY = "com.android.library"
        const val KOTLIN_JVM = "org.jetbrains.kotlin.jvm"
        const val PUBLICATION = "maven"
        const val RELEASE = "release"
        const val RELEASE_CLASSPATH = "releaseRuntimeClasspath"
        const val JAVA = "java"
    }
}
