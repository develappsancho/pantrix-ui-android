package com.pantrixui.android.plugins.abi

import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.SetProperty
import org.gradle.workers.WorkAction
import org.gradle.workers.WorkParameters
import org.jetbrains.kotlin.abi.tools.AbiFilters
import org.jetbrains.kotlin.abi.tools.AbiToolsFactory
import java.util.ServiceLoader

/** Prints the dump of [Parameters.classFiles] with Kotlin's ABI tools, found in the class loader the work runs in. */
abstract class PrintAbiDump : WorkAction<PrintAbiDump.Parameters> {
    /**
     * What a dump is printed from.
     *
     * @property classFiles the compiled classes.
     * @property excludedClasses the classes left out, by the tools' patterns.
     * @property dump where the dump is written.
     */
    interface Parameters : WorkParameters {
        val classFiles: ConfigurableFileCollection
        val excludedClasses: SetProperty<String>
        val dump: RegularFileProperty
    }

    override fun execute() {
        val tools = ServiceLoader.load(AbiToolsFactory::class.java, javaClass.classLoader).first().get()
        val filters = AbiFilters(emptySet(), parameters.excludedClasses.get(), emptySet(), emptySet())
        val text = StringBuilder()
        tools.printJvmDump(text, parameters.classFiles.files.sorted(), filters)
        parameters.dump.get().asFile.apply { parentFile.mkdirs() }.writeText(text.toString())
    }
}
