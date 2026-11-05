package com.pantrixui.android.plugins.abi

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.Directory
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.workers.WorkerExecutor
import javax.inject.Inject

/**
 * Writes the module's ABI dump, `<module>.api`, from the classes of its release variant, with Kotlin's own ABI tools:
 * the format of Kotlin's ABI validation, and of Pantrix UI's Compose Multiplatform library's Android dumps.
 *
 * The classes come from AGP ([directories]: the Kotlin and Java compilers' output); the jars AGP adds to them, such as
 * the module's `R`, are no API of the library's and are left out ([jars]). The tools run in a class loader of their own
 * ([toolsClasspath]), apart from AGP's and Kotlin's Gradle plugins.
 */
@CacheableTask
abstract class DumpKotlinAbiTask : DefaultTask() {
    /** The release variant's class directories, as AGP gives them. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val directories: ListProperty<Directory>

    /** The jars AGP gives beside them; taken so that AGP can wire the task, and not read. */
    @get:Internal
    abstract val jars: ListProperty<RegularFile>

    /** Kotlin's ABI tools. */
    @get:Classpath
    abstract val toolsClasspath: ConfigurableFileCollection

    /** The classes left out of the dump, as Kotlin's ABI validation writes their patterns: a `$` as a period. */
    @get:Input
    abstract val excludedClasses: SetProperty<String>

    @get:OutputFile
    abstract val dump: RegularFileProperty

    @get:Inject
    protected abstract val workers: WorkerExecutor

    @TaskAction
    fun write() {
        val queue = workers.classLoaderIsolation { classpath.from(toolsClasspath) }
        queue.submit(PrintAbiDump::class.java) {
            classFiles.from(directories.get().map { it.asFileTree.matching { include("**/*.class") } })
            excludedClasses.set(this@DumpKotlinAbiTask.excludedClasses)
            dump.set(this@DumpKotlinAbiTask.dump)
        }
    }
}
