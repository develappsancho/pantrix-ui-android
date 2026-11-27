package com.pantrixui.android.plugins.democatalog

import com.pantrixui.android.plugins.quality.LineCoverage
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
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

/**
 * Writes the sample app's catalogue: for every component's page, its summary, its examples with the code they are
 * made of, and the signatures and the documentation of what it shows of the library.
 *
 * The app shows code it does not hold a copy of. An example's code is read from the composable the app draws, and a
 * component's parameters from the component's own source, so neither can say something the build does not.
 */
@CacheableTask
abstract class GenerateDemoCatalogTask : DefaultTask() {
    /** The sample app's sources, where the pages and the examples are annotated. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val samples: ConfigurableFileCollection

    /** The library's sources, where what a page documents is declared. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val library: ConfigurableFileCollection

    /**
     * The other language of what the app shows from sources: under `tr`, the Turkish of the library's documentation,
     * a file for each of the library's sources, and under `en`, the English of the app's own pages and examples, a
     * file for each of theirs. The folder need not exist: a catalogue without it shows every word as it is written.
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val translations: ConfigurableFileCollection

    /** The folder [translations] stand under: a file's place under it says which source it is the translation of. */
    @get:Internal
    abstract val translationsRoot: DirectoryProperty

    /** The library's line coverage, kept at the root by `updateLineCoverage` ([LineCoverage]), for the overview. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val lineCoverage: RegularFileProperty

    /** The package the catalogue is written in. */
    @get:Input
    abstract val packageName: Property<String>

    /** The enum of the app's components, by its full name. */
    @get:Input
    abstract val componentType: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    /**
     * Where the task says what is left to translate: each file of [translations] as it is to be, with the
     * translations there are and an empty place under every entry that has none.
     */
    @get:OutputDirectory
    abstract val report: DirectoryProperty

    @TaskAction
    fun generate() {
        val directory = output.get().asFile
        directory.deleteRecursively()
        directory.mkdirs()
        val turkish = Translations(translationsIn(TURKISH), under = Translations.LIBRARY)
        val english = Translations(translationsIn(ENGLISH), under = Translations.DEMO)
        val librarySources = sourcesOf(library)
        val reader = DemoCatalogReader(sourcesOf(samples), librarySources, turkish, english)
        val pages = reader.read()
        // The twins are written out before what is left is counted: writing one asks for its words.
        val twins = reader.twins.onEach { it.text }
        val untranslated = leftIn(TURKISH, turkish) + leftIn(ENGLISH, english)
        val components = componentCountOf(librarySources)
        val coverage = LineCoverage.read(lineCoverage.get().asFile.readText())
        DemoCatalogWriter(packageName.get(), componentType.get())
            .write(pages, twins, untranslated, components, coverage.tenths, directory)
        report.get().asFile.deleteRecursively()
        writeReport(TURKISH, turkish)
        writeReport(ENGLISH, english)
        logger.info(
            "Demo catalogue: ${pages.size} pages, ${pages.sumOf { it.examples.size }} examples, $components components"
        )
        val unused = turkish.unused + english.unused
        if (untranslated.isNotEmpty() || unused > 0) {
            logger.lifecycle(
                "Demo catalogue: ${untranslated.size} entries the app shows are not there in both languages, and " +
                    "$unused pairs are of entries no source has any more. The files as they are to be: " +
                    "${report.get().asFile}"
            )
        }
    }

    /** The files of the translations into [language], by where each stands under that language's folder. */
    private fun translationsIn(language: String): Map<String, String> {
        val root = File(translationsRoot.get().asFile, language)
        return translations.files
            .filter { it.startsWith(root) }
            .associate { it.relativeTo(root).invariantSeparatorsPath to it.readText() }
    }

    /** What [translations] has no [language] for, each as its file under the folder and how it starts. */
    private fun leftIn(
        language: String,
        translations: Translations
    ): List<String> = translations.untranslated.flatMap { (file, entries) ->
        entries.map { "$language/$file: ${it.take(UNTRANSLATED_START)}" }
    }

    private fun writeReport(
        language: String,
        translations: Translations
    ) {
        val folder = File(report.get().asFile, language)
        translations.asIsWanted().forEach { (file, text) ->
            File(folder, file).apply { parentFile.mkdirs() }.writeText(text)
        }
    }

    /** The files in one order whatever the file system's, so that the examples of a page keep theirs. */
    private fun sourcesOf(files: ConfigurableFileCollection): List<KotlinSource> = files.files
        .sortedBy(File::getPath)
        .map { KotlinSource(it.path, it.readText()) }

    private companion object {
        /** How much of an entry says which one it is. */
        const val UNTRANSLATED_START = 60

        /** The folders of the two languages under the folder of the translations. */
        const val TURKISH = "tr"
        const val ENGLISH = "en"
    }
}
