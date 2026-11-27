package com.pantrixui.android.plugins.licenses

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.util.zip.ZipFile

/**
 * Gathers the licences of the other projects' code that a jar that runs by itself bundles, for the jar to carry: the
 * MCP server's `mcp-<version>-all.jar` (`ai/mcp`). Each bundled jar names its licence `META-INF/LICENSE` or the like,
 * so that a jar made of them would keep one and drop the others; here each goes to a place of its own instead, and
 * the jar takes the bundled jars without theirs ([LICENSE_FILES]).
 *
 * It writes into [output], for the jar to take whole:
 * - `META-INF/THIRD-PARTY.md`: the [notice] written by hand, with each module bundled and its version after it
 *   ([ThirdPartyNotice]);
 * - `META-INF/licenses/<group>/<artifact>/<file>`: each licence or notice file a bundled jar holds;
 * - `META-INF/licenses/<group>/<name>/<file>`: the [texts] written by hand for a library whose jar holds none.
 *
 * The notice is read against what is bundled first, and the build stops where the two part: a module bundled that no
 * row names, a row's module that is not bundled, a text the notice names that the jar would not hold.
 */
@CacheableTask
abstract class BundleLicensesTask : DefaultTask() {
    /** The modules the jar bundles, `group:artifact:version`, in the order of [jars]. */
    @get:Input
    abstract val modules: ListProperty<String>

    /** The jars of [modules], in their order. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val jars: ConfigurableFileCollection

    /** The notice, written by hand: what the jar bundles, library by library, and under which licence. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val notice: RegularFileProperty

    /**
     * The licences' texts written by hand, for a library whose jar holds none, each where it stands under
     * [textsRoot]: `io.modelcontextprotocol/kotlin-sdk/LICENSE` is `META-INF/licenses/io.modelcontextprotocol/…`.
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val texts: ConfigurableFileCollection

    /** The folder [texts] stand under. */
    @get:Internal
    abstract val textsRoot: DirectoryProperty

    /** The root of the repository, which the notice's problems name it from. */
    @get:Internal
    abstract val root: DirectoryProperty

    /** Where the files are written: the folder is emptied first, so that nothing of an earlier build stays. */
    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun bundle() {
        val folder = output.get().asFile
        folder.deleteRecursively()
        folder.mkdirs()
        val modules = modules.get()
        val held = mutableSetOf<String>()
        modules.zip(jars.files.toList()).forEach { (module, jar) ->
            if (jar.isFile) held += licensesOf(module, jar, folder)
        }
        val textsRoot = textsRoot.get().asFile
        texts.files.forEach { file ->
            val place = ThirdPartyNotice.LICENSES + file.relativeTo(textsRoot).invariantSeparatorsPath
            file.copyTo(File(folder, place), overwrite = true)
            held += place
        }
        val noticeFile = notice.get().asFile
        val notice = ThirdPartyNotice(
            noticeFile.relativeTo(root.get().asFile).invariantSeparatorsPath,
            noticeFile.readText()
        )
        val problems = notice.problems(modules, held)
        if (problems.isNotEmpty()) {
            throw GradleException(
                "The jar's notice of what it bundles is not what it bundles:\n" + problems.joinToString("\n")
            )
        }
        File(folder, ThirdPartyNotice.NOTICE).apply { parentFile.mkdirs() }.writeText(notice.written(modules))
    }

    /** Writes [jar]'s licences and notices, the jar of [module], into [folder], and gives their paths in the jar. */
    private fun licensesOf(
        module: String,
        jar: File,
        folder: File
    ): List<String> = ZipFile(jar).use { zip ->
        zip.entries().asSequence()
            .filter { !it.isDirectory && ThirdPartyNotice.isLicense(it.name) }
            .map { entry ->
                val place = ThirdPartyNotice.placeOf(module, entry.name)
                File(folder, place).apply { parentFile.mkdirs() }.outputStream().use { out ->
                    zip.getInputStream(entry).use { it.copyTo(out) }
                }
                place
            }
            .toList()
    }

    companion object {
        /**
         * The licences and notices of a bundled jar, at its root or in its `META-INF`, as patterns of a copy: a jar
         * made of others takes theirs from this task, and leaves these out of what it copies of them.
         */
        val LICENSE_FILES: List<String> = listOf("LICENSE*", "LICENCE*", "NOTICE*", "COPYING*")
            .flatMap { listOf(it, "META-INF/$it") }
    }
}
