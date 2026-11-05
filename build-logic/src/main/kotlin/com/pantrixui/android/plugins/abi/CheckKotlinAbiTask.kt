package com.pantrixui.android.plugins.abi

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails when the module's ABI, as [DumpKotlinAbiTask] writes it, is not the dump committed in its `api/`: a public
 * declaration changed. Where the change is meant, `updateKotlinAbi` writes the new dump, which goes into the same change.
 */
@CacheableTask
abstract class CheckKotlinAbiTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val actual: RegularFileProperty

    /** The committed dump; none where the module has not written one yet. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val reference: ConfigurableFileCollection

    @get:Input
    abstract val modulePath: Property<String>

    @TaskAction
    fun check() {
        val module = modulePath.get()
        val committed = reference.files.singleOrNull()?.takeIf { it.isFile }
            ?: throw GradleException("$module has no ABI dump: run ./gradlew $module:updateKotlinAbi and commit api/.")
        val wanted = committed.readLines()
        val have = actual.get().asFile.readLines()
        if (wanted == have) return
        val gone = (wanted - have.toSet()).filter { it.isNotBlank() }.map { "- $it" }
        val new = (have - wanted.toSet()).filter { it.isNotBlank() }.map { "+ $it" }
        throw GradleException(
            "$module's ABI is not its committed dump (${committed.name}). If the change is meant, run " +
                "./gradlew $module:updateKotlinAbi and commit it.\n" + (gone + new).take(SHOWN).joinToString("\n")
        )
    }

    private companion object {
        const val SHOWN = 40
    }
}
