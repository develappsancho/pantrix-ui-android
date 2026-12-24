package com.pantrixui.android.plugins.release

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.io.File
import java.time.LocalDate

/**
 * Changes the library's version in the repository's own files, for the owner to read and commit: `version.properties`,
 * the head of both changelogs and every document whose code takes the library. To a release's version before it goes
 * out, `-Ppantrix.release.to=1.0.0`, and to the next one being built after it, `-Ppantrix.release.to=1.1.0-SNAPSHOT`.
 *
 * The repository is public, and an app that follows its README takes a version that is out: the README and the guides
 * name the last release until the next one, and a version being built is named by the skill alone, which goes out with
 * the version it is written for.
 */
@DisableCachingByDefault(because = "It rewrites the repository's own files")
abstract class ChangeVersionTask : DefaultTask() {
    /** The version to change to. */
    @get:Input
    abstract val to: Property<String>

    /** The day a release goes out, `YYYY-MM-DD`: today where none is given. */
    @get:Input
    @get:Optional
    abstract val date: Property<String>

    /** `version.properties`. */
    @get:Internal
    abstract val properties: RegularFileProperty

    /** `CHANGELOG.md`. */
    @get:Internal
    abstract val changelog: RegularFileProperty

    /** `CHANGELOG.tr.md`. */
    @get:Internal
    abstract val changelogTurkish: RegularFileProperty

    /** The documents that name the last release: the README and the guides. */
    @get:Internal
    abstract val documents: ConfigurableFileCollection

    /** The skill's documents, which name the version they are written for. */
    @get:Internal
    abstract val skill: ConfigurableFileCollection

    init {
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun change() {
        val to = to.get()
        val propertiesFile = properties.get().asFile
        val from = ReleaseText.versionIn(propertiesFile.readText())
            ?: throw GradleException("${propertiesFile.name} has no line `version=…`")
        if (from == to) throw GradleException("The version is $to already")
        val day = date.orNull ?: LocalDate.now().toString()

        // Everything is worked out before anything is written: a changelog that is not as it should be changes no file.
        val files = buildMap {
            put(propertiesFile, ReleaseText.properties(propertiesFile.readText(), to))
            put(changelog.get().asFile, changelog.get().asFile.headed(UNRELEASED, to, day))
            put(changelogTurkish.get().asFile, changelogTurkish.get().asFile.headed(UNRELEASED_TURKISH, to, day))
            val naming = if (ReleaseText.isSnapshot(to)) skill.files else skill.files + documents.files
            naming.forEach { put(it, ReleaseText.coordinates(it.readText(), to)) }
        }.filter { (file, text) -> file.readText() != text }
        files.forEach { (file, text) -> file.writeText(text) }
        logger.quiet("The version is $to, and was $from. Changed, for the owner to read and commit:")
        files.keys.sorted().forEach { logger.quiet("  ${it.relativeTo(propertiesFile.parentFile).path}") }
    }

    private fun File.headed(
        unreleased: String,
        to: String,
        day: String
    ): String = try {
        if (ReleaseText.isSnapshot(to)) {
            ReleaseText.reopened(readText(), unreleased)
        } else {
            ReleaseText.released(readText(), unreleased, to, day)
        }
    } catch (problem: IllegalArgumentException) {
        throw GradleException("$name: ${problem.message}", problem)
    }

    private companion object {
        const val UNRELEASED = "Unreleased"
        const val UNRELEASED_TURKISH = "Yayınlanmamış"
    }
}

/** Writes a release's notes, what `CHANGELOG.md` says under its version, as the release's page on GitHub shows them. */
@DisableCachingByDefault(because = "It is as quick as its cache would be")
abstract class ReleaseNotesTask : DefaultTask() {
    /** The version whose notes they are. */
    @get:Input
    abstract val version: Property<String>

    /** Where the repository's files are read, without the release's tag: `https://github.com/…/blob`. */
    @get:Input
    abstract val filesUrl: Property<String>

    /** `CHANGELOG.md`. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelog: RegularFileProperty

    /** Where the notes are written. */
    @get:OutputFile
    abstract val notes: RegularFileProperty

    @TaskAction
    fun write() {
        val version = version.get()
        val part = ReleaseText.partOf(changelog.get().asFile.readText(), version)
            ?: throw GradleException("CHANGELOG.md has no part headed $version")
        notes.get().asFile.writeText(ReleaseText.ledTo(part, "${filesUrl.get()}/v$version") + "\n")
    }
}
