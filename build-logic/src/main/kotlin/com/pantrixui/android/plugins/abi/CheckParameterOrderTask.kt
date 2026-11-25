package com.pantrixui.android.plugins.abi

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Checks, before `updateKotlinAbi` writes the new ABI dump, that every function of the dump it replaces still has one
 * that starts with its parameters, or takes them with more right before its `tagKey`: a new public parameter goes
 * right before the key in what takes one, and last in what does not, so that a call that gives its arguments by
 * position keeps working.
 *
 * It reads the module's sources for where each function takes its `tagKey`, since a dump names no parameter. A break
 * that is meant, such as a parameter or a function that goes away, is accepted with
 * `-Ppantrix.abi.acceptBreakingSignatures=true`, and is then only listed.
 */
abstract class CheckParameterOrderTask : DefaultTask() {
    /**
     * The dump the change starts from, the one committed in the module's `api/`. It is what `updateKotlinAbi` writes
     * over, so it is no input of this task: it is read as it is when the task runs.
     */
    @get:Internal
    abstract val reference: RegularFileProperty

    /** The dump of the code as it is now. */
    @get:InputFile
    abstract val current: RegularFileProperty

    /** The module's own Kotlin sources: where what takes a `tagKey` is declared. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    /** Whether a break is accepted: listed, but not stopping the update. */
    @get:Input
    abstract val acceptBreaking: Property<Boolean>

    @TaskAction
    fun check() {
        val before = reference.get().asFile.takeIf { it.exists() } ?: return
        val tags = tagPlacesOf(sources.files.sorted().map { it.readText() })
        val broken = brokenCalls(functionsOf(before.readText()), functionsOf(current.get().asFile.readText()), tags)
        if (broken.isEmpty()) return
        val list = broken.joinToString("\n") { "  ${it.written}" }
        val message = "A call that gives its arguments by position breaks: no function starts with the parameters " +
            "of these any more, or takes them with more right before its tagKey.\n$list\nA new public parameter " +
            "goes right before tagKey, or last in what takes no key. If the break is meant, run the update with " +
            "-P$ACCEPT_PROPERTY=true."
        if (acceptBreaking.get()) logger.warn(message) else throw GradleException(message)
    }

    internal companion object {
        const val ACCEPT_PROPERTY: String = "pantrix.abi.acceptBreakingSignatures"
    }
}
