package com.pantrixui.android.plugins.release

import com.pantrixui.android.plugins.publish.PANTRIX_PROJECT_URL
import com.pantrixui.android.plugins.publish.pantrixVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

/**
 * What a release of the library needs of the build, on the root project (docs/guide/publishing/PUBLISHING_GUIDE.md):
 * `changeVersion` changes the version in the repository's files, and `releaseNotes` writes a release's notes from the
 * changelog. `tooling/release/release.sh` runs both.
 */
class ReleasePlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val folder = layout.projectDirectory
        tasks.register<ChangeVersionTask>("changeVersion") {
            group = GROUP
            description = "Changes the library's version in the repository's files: -Ppantrix.release.to=<version>"
            to.set(providers.gradleProperty("pantrix.release.to"))
            date.set(providers.gradleProperty("pantrix.release.date"))
            properties.set(folder.file("version.properties"))
            changelog.set(folder.file(CHANGELOG))
            changelogTurkish.set(folder.file("CHANGELOG.tr.md"))
            documents.from(folder.files("README.md", "README.tr.md"))
            documents.from(folder.dir("docs/guide").asFileTree.matching { include("**/*.md") })
            documents.from(folder.dir("ai/skills").asFileTree.matching { include("**/*.md") })
        }
        tasks.register<ReleaseNotesTask>("releaseNotes") {
            group = GROUP
            description = "Writes the notes of the version being released, from CHANGELOG.md"
            version.set(pantrixVersion())
            filesUrl.set("$PANTRIX_PROJECT_URL/blob")
            changelog.set(folder.file(CHANGELOG))
            notes.set(layout.buildDirectory.file("release/RELEASE_NOTES.md"))
        }
    }

    private companion object {
        const val GROUP = "release"
        const val CHANGELOG = "CHANGELOG.md"
    }
}
