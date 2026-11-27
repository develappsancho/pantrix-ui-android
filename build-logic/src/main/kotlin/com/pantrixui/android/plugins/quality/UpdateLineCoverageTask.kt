package com.pantrixui.android.plugins.quality

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * Writes the library's line coverage, as Kover's report of the merged modules counts it, into [LineCoverage.FILE_NAME]
 * at the root, where the demo's overview reads it.
 *
 * An explicit step, like `updateKotlinAbi`, and never a side effect of `check`: measuring runs every test on
 * Robolectric, and a figure that moved by itself would arrive in a diff nobody asked for.
 */
@DisableCachingByDefault(because = "It writes a file that is committed, not a build output")
abstract class UpdateLineCoverageTask : DefaultTask() {
    /** Kover's report of the merged modules, in its XML form. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val report: RegularFileProperty

    @get:OutputFile
    abstract val summary: RegularFileProperty

    @TaskAction
    fun update() {
        val coverage = LineCoverage.ofReport(report.get().asFile.readText())
        summary.get().asFile.writeText(coverage.written())
        logger.lifecycle(
            "Line coverage: ${coverage.percent}, ${coverage.covered} of ${coverage.total} lines, written to " +
                LineCoverage.FILE_NAME
        )
    }
}
