package com.pantrixui.android.plugins.abi

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

/**
 * Checks, before `updateKotlinAbi` writes the new ABI dump, that every function of the dump it replaces still has one
 * that starts with its parameters: a new public parameter goes last, so that a call that gives its arguments by
 * position keeps working.
 *
 * A break that is meant, such as a parameter or a function that goes away, is accepted with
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

    /** Whether a break is accepted: listed, but not stopping the update. */
    @get:Input
    abstract val acceptBreaking: Property<Boolean>

    @TaskAction
    fun check() {
        val before = reference.get().asFile.takeIf { it.exists() } ?: return
        val broken = brokenCalls(functionsOf(before.readText()), functionsOf(current.get().asFile.readText()))
        if (broken.isEmpty()) return
        val list = broken.joinToString("\n") { "  ${it.written}" }
        val message = "A call that gives its arguments by position breaks: no function starts with the parameters " +
            "of these any more.\n$list\nA new public parameter goes last. If the break is meant, run the update " +
            "with -P$ACCEPT_PROPERTY=true."
        if (acceptBreaking.get()) logger.warn(message) else throw GradleException(message)
    }

    internal companion object {
        const val ACCEPT_PROPERTY: String = "pantrix.abi.acceptBreakingSignatures"
    }
}
