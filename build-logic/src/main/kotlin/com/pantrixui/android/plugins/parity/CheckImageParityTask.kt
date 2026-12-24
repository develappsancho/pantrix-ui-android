package com.pantrixui.android.plugins.parity

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.ByteArrayInputStream
import java.io.File
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO

/**
 * Lays each of the module's screenshots beside the Android image of the same scene in Pantrix UI's Compose
 * Multiplatform library, at the commit the version catalogue pins ([ImageParity]), writes what it found into [report],
 * and fails where [ImageParityReport.fails] says so.
 *
 * The other library's images are read by `git show` from its checkout, as its ABI dump is ([cmpFile]): neither its
 * working tree nor a branch moved in it changes what is compared, only a new pin does.
 */
@CacheableTask
abstract class CheckImageParityTask : DefaultTask() {
    /** The module's screenshots, the PNG images in `screenshots`, which `verifyRoborazziDebug` keeps true to its code. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val images: ConfigurableFileCollection

    /** Where the other library is checked out. */
    @get:Input
    abstract val checkout: Property<String>

    /** The commit of it that the images are compared with. */
    @get:Input
    abstract val commit: Property<String>

    /** The directory of its Android images, from its root: `ui/<module>/screenshots/androidHostTest`. */
    @get:Input
    abstract val imagesPath: Property<String>

    /** The module's known image differences, where it has them. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val knownDifferences: ConfigurableFileCollection

    /** The module's path, for the messages. */
    @get:Input
    abstract val modulePath: Property<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val text = knownDifferences.files.filter { it.isFile }.joinToString("\n") { it.readText() }
        val known = KnownImageDifferences.parse(text)
        val compared = images.files.sortedBy { it.name }.associate { image ->
            val other = otherImage(image.name)
            image.name to if (other == null) {
                ImageDifference.Missing
            } else {
                ImageParity.compare(ImageIO.read(image), ImageIO.read(ByteArrayInputStream(other)))
            }
        } + (otherImages() - images.files.map { it.name }.toSet()).associateWith { ImageDifference.NotHere }
        val result = ImageParity.report(compared, known)
        val module = modulePath.get()
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.writeText(result.text(module))

        logger.lifecycle(
            "$module: ${result.same} of ${compared.size} images the same as ${commit.get()}'s, " +
                "${result.known.size} different as known (${reportFile.path})"
        )
        if (result.fails) {
            throw GradleException(
                "$module images against Pantrix UI's Compose Multiplatform library's: ${result.unknown.size} " +
                    "different and not known, ${result.stale.size} stale known differences. See ${reportFile.path}"
            )
        }
    }

    /** The other library's image [name] at the pinned commit, or null where it has none. */
    private fun otherImage(name: String): ByteArray? = git("show", "${commit.get()}:${imagesPath.get()}/$name")

    /** The names of the other library's images at the pinned commit: none where it has no such directory. */
    private fun otherImages(): Set<String> =
        git("ls-tree", "-r", "--name-only", commit.get(), "--", imagesPath.get())?.decodeToString().orEmpty().lines()
            .filter { it.endsWith(IMAGE) }.map { it.substringAfterLast('/') }.toSet()

    /** What git says in the other library's checkout to [command], or null where it fails. */
    private fun git(vararg command: String): ByteArray? {
        val process = ProcessBuilder("git", "-C", checkout.get(), *command)
            .redirectError(ProcessBuilder.Redirect.DISCARD)
            .start()
        val bytes = process.inputStream.use { it.readBytes() }
        if (!process.waitFor(GIT_SECONDS, TimeUnit.SECONDS)) {
            process.destroy()
            throw GradleException("git ${command.joinToString(" ")} in ${File(checkout.get())} did not end")
        }
        return bytes.takeIf { process.exitValue() == 0 }
    }

    private companion object {
        const val IMAGE = ".png"

        /** Longer than `git show` of any image takes. */
        const val GIT_SECONDS = 30L
    }
}
