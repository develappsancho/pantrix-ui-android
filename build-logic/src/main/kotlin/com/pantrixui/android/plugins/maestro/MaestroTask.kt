package com.pantrixui.android.plugins.maestro

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.process.ExecOperations
import org.gradle.work.DisableCachingByDefault
import java.io.File
import javax.inject.Inject

/**
 * What the demo's Maestro task is told: the flows, which of them run, the device, the program and where the report
 * goes. A run on a device is never up to date: the device is not an input Gradle can see.
 */
@DisableCachingByDefault(because = "It runs flows on a device")
abstract class MaestroTask : DefaultTask() {
    /** The flows' directory, with its `config.yaml`. */
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val flows: DirectoryProperty

    /**
     * The flows that run in place of all of them: files or folders of [flows], by their paths in it, such as
     * `flows/form` or `flows/form/checkbox.yaml`. A folder brings every flow under it. Empty runs the whole
     * workspace, as its `config.yaml` lists it.
     */
    @get:Input
    abstract val only: ListProperty<String>

    /** The tags a flow must carry one of to run. Empty runs a flow whatever its tags. */
    @get:Input
    abstract val includeTags: ListProperty<String>

    /** The tags that keep a flow from running. */
    @get:Input
    abstract val excludeTags: ListProperty<String>

    /** The device the flows run on, or none for the one Maestro finds. */
    @get:Input
    @get:Optional
    abstract val device: Property<String>

    /** The Maestro program. */
    @get:Input
    abstract val executable: Property<String>

    /**
     * Where a run writes what it found, emptied before it starts: the JUnit report, `report.xml`, and in `debug` each
     * flow's commands and logs, with the screenshot and the view hierarchy of the screen where a flow failed, in
     * `debug/<flow>/screenshots` and `debug/<flow>/screen-hierarchy`.
     */
    @get:Internal
    abstract val reports: DirectoryProperty

    @get:Inject
    protected abstract val exec: ExecOperations

    init {
        outputs.upToDateWhen { false }
    }

    /**
     * Runs the flows on [device] for the app [appId], with the environment [variables] beside the build's own and the
     * flows' own [values] beside `APP_ID`. The report names its suite [platform].
     */
    protected fun runFlows(
        device: String?,
        appId: String,
        platform: String,
        variables: Map<String, String> = emptyMap(),
        values: Map<String, String> = emptyMap()
    ) {
        val reports = reports.get().asFile.apply { deleteRecursively() }
        val chosen = chosenFlows()
        val run = exec.exec {
            executable(this@MaestroTask.executable.get())
            args(
                buildList {
                    add("test")
                    if (device != null) addAll(listOf("--device", device))
                    addAll(listOf("-e", "$APP_ID=$appId"))
                    values.forEach { (name, value) -> addAll(listOf("-e", "$name=$value")) }
                    addAll(listOf("--format", JUNIT, "--output", reports.resolve(REPORT).absolutePath))
                    addAll(listOf("--test-suite-name", platform))
                    addAll(listOf("--debug-output", reports.resolve(DEBUG).absolutePath, "--flatten-debug-output"))
                    includeTags.get().takeIf { it.isNotEmpty() }?.let { addAll(listOf("--include-tags", it.joined())) }
                    excludeTags.get().takeIf { it.isNotEmpty() }?.let { addAll(listOf("--exclude-tags", it.joined())) }
                    addAll(chosen.map { it.absolutePath })
                }
            )
            environment(variables)
            isIgnoreExitValue = true
        }
        if (run.exitValue != 0) {
            throw GradleException(
                "Maestro's flows failed on $platform: the report is ${reports.resolve(REPORT)}, and the screen where " +
                    "each flow failed is in ${reports.resolve(DEBUG)}/<flow>/screenshots"
            )
        }
    }

    /** The workspace, or the flows [only] names: a folder is opened into the flows under it, in their paths' order. */
    private fun chosenFlows(): List<File> {
        val root = flows.get().asFile
        if (only.get().isEmpty()) return listOf(root)
        return only.get().flatMap { path ->
            val named = root.resolve(path)
            when {
                named.isDirectory -> named.walkTopDown().filter { it.isFile && it.extension == YAML }.sorted().toList()
                named.isFile -> listOf(named)
                else -> throw GradleException("No flow or folder of flows at $named")
            }
        }.distinct().ifEmpty { throw GradleException("No flows in ${only.get()}") }
    }

    private fun List<String>.joined(): String = joinToString(",")

    private companion object {
        const val APP_ID = "APP_ID"
        const val JUNIT = "JUNIT"
        const val REPORT = "report.xml"
        const val DEBUG = "debug"
        const val YAML = "yaml"
    }
}
