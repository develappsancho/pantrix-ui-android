package com.pantrixui.android.plugins.parity

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Compares the module's ABI dump with the Compose Multiplatform library's at the commit the version catalogue pins
 * ([Parity]), writes what it found into [report], and fails where [ParityReport.fails] says so. What is still to write
 * is said in a line and listed in the report: it is the work list, not a failure.
 */
@CacheableTask
abstract class CheckParityTask : DefaultTask() {
    /** The module's own dump, `api/<module>.api`, which `checkKotlinAbi` keeps true to its code. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val actualDump: RegularFileProperty

    /** The Compose Multiplatform library's dump at the pinned commit, as it is written there. */
    @get:Input
    abstract val expectedDump: Property<String>

    /** Where that dump comes from, for the messages: the commit and the path. */
    @get:Input
    abstract val expectedSource: Property<String>

    /** The module's known differences and complete packages, where it has them. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val knownDifferences: ConfigurableFileCollection

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val completePackages: ConfigurableFileCollection

    /** The module's path, for the messages. */
    @get:Input
    abstract val modulePath: Property<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val known = KnownDifferences.parse(knownDifferences.files.filter { it.isFile }.joinToString("\n") { it.readText() })
        val complete = CompletePackages.parse(completePackages.files.filter { it.isFile }.joinToString("\n") { it.readText() })
        val expected = AbiDump.parse(Parity.toAndroidPackages(expectedDump.get()))
        val actual = AbiDump.parse(actualDump.get().asFile.readText())
        val result = Parity.compare(expected, actual, known, complete)
        val module = modulePath.get()
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.writeText(result.text(module))

        logger.lifecycle(
            "$module: ${result.written} of ${result.total} declarations of ${expectedSource.get()} written, " +
                "${result.missing.size} still to write (${reportFile.path})"
        )
        if (result.fails) {
            throw GradleException(
                "$module parts from Pantrix UI's Compose Multiplatform library: ${result.extra.size} extra, " +
                    "${result.stale.size} stale known differences, ${result.missingWhereComplete.size} missing in a " +
                    "package declared complete. See ${reportFile.path}"
            )
        }
    }
}
