package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.CATALOGUED_MODULES
import com.pantrixui.android.plugins.democatalog.KotlinSource
import com.pantrixui.android.plugins.democatalog.Translations
import com.pantrixui.android.plugins.utils.text
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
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
 * Writes Pantrix UI Android's documents for coding assistants, from the sources of the library and of the sample app,
 * at every build:
 *
 * - `pantrix-ui-android.json`, the library as data: its modules, the sample app's pages with their examples, the
 *   components, and every public declaration with its parameters. `pantrix-ui-android.schema.json` beside it says what
 *   it holds, and of `tr/pantrix-ui-android.json` too: the same in Turkish, the pages as the sample app writes them,
 *   the components' descriptions and keywords, and the library's documentation in its Turkish where it has one. The
 *   library's own description stays the README's English.
 * - `pages/<key>.md`, each page of the sample app for an assistant to read: its summary, its features, its examples
 *   with all their code, and the API it documents; and `tr/pages/<key>.md`, the same page in Turkish, as the sample
 *   app writes it, with the library's documentation in its Turkish where it has one.
 * - `api/<module>.md`, each module's public API, by package, and `tr/api/<module>.md`, the same in Turkish.
 * - `guides/<key>.md`, each guide in `docs/guide` that is written for apps, in its English ([AiGuides]), and
 *   `tr/guides/<key>.md`, the same guide in Turkish, for a reader in Turkish. The two languages of every guide are
 *   read against each other first ([GuideCheck]).
 * - `llms.txt`, the index an assistant reads first, and `llms-full.txt`, all of it in one file ([AiLlms]).
 * - `CHANGELOG.md` and `tr/CHANGELOG.md`: what changed in each version, in English and in Turkish, copied as they
 *   are written.
 * - `skills/<name>/`: the skills an assistant installs, as they are written and with the references written from the
 *   catalogue ([AiSkill]). What a skill teaches, and the README's first example, are read against the library first
 *   ([SkillCheck]).
 * - `files.txt`, every one of these, a path a line: what a reader that cannot list a jar's resources copies them by.
 *
 * Nothing of it is typed in, and nothing of it is kept in the repository: what the sources say at a build is what
 * the documents say. [output] holds them as a site would serve them, and a jar carries them under [FOLDER].
 */
@CacheableTask
abstract class GenerateAiDocsTask : DefaultTask() {
    /** The library's sources: every Kotlin file of every module's `main` source set. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val library: ConfigurableFileCollection

    /** The library's modules, by the names of their folders under `ui`, in the order the documents list them. */
    @get:Input
    abstract val modules: ListProperty<String>

    /** What each module is for, as its build says, by the module's name. */
    @get:Input
    abstract val moduleDescriptions: MapProperty<String, String>

    /** The sample app's sources, where its pages and its examples are. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val samples: ConfigurableFileCollection

    /** The English of the sample app's own words, a file for each of its sources ([Translations]). */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val translations: ConfigurableFileCollection

    /** The folder [translations] stand under: a file's place under it says which source it is the translation of. */
    @get:Internal
    abstract val translationsRoot: DirectoryProperty

    /**
     * The README at the root of the repository: its first paragraph says what the library is, and its first block of
     * Kotlin is the smallest app there is.
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val readme: RegularFileProperty

    /** The changelog at the root of the repository, which an assistant reads for what changed in a version. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelog: RegularFileProperty

    /** The changelog's Turkish copy beside it, for a reader in Turkish. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelogTurkish: RegularFileProperty

    /** The skills for coding assistants, written by hand: a folder each, with its `SKILL.md` and its references. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val skills: ConfigurableFileCollection

    /** The folder [skills] stand under: a skill's place under it is its place under `skills/` among the documents. */
    @get:Internal
    abstract val skillsRoot: DirectoryProperty

    /**
     * The guides, a Markdown file each, in both languages, each in the folder of its key under `docs/guide`:
     * `docs/guide/date-time/DATE_TIME_GUIDE.md` and `DATE_TIME_GUIDE.en.md` beside it.
     * What a guide for apps says in English is written among the documents.
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val guides: ConfigurableFileCollection

    /**
     * The files of the repository a guide may lead to besides the guides: the Markdown at the root, everything in
     * `docs`, the samples' READMEs and `config`. A guide's links are read against them where they stand, so that a
     * file or a heading that a link leads to and that is renamed stops the next build, as a changed guide would.
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val linkTargets: ConfigurableFileCollection

    /** The guides for the repository's own work, by their names, `ROBORAZZI_GUIDE`: they stay Turkish. */
    @get:Input
    abstract val repositoryGuides: SetProperty<String>

    /**
     * Where a file of the repository is read, ending in a slash, `https://github.com/…/blob/main/`: a guide's link to
     * a file that the documents do not hold leads there.
     */
    @get:Input
    abstract val repositoryUrl: Property<String>

    /** The JSON Schema of `pantrix-ui-android.json`, written by hand, which is put beside it. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val schema: RegularFileProperty

    /** The version the library is published under. */
    @get:Input
    abstract val version: Property<String>

    /** What is published, `com.pantrixui.android:components`: the artifacts a skill may tell an app to depend on. */
    @get:Input
    abstract val artifacts: ListProperty<String>

    /**
     * The artifacts published for an app's tools beside the library's modules, `com.pantrixui.android:detekt-rules`,
     * with what each is for as its build says: `llms.txt` lists them under the modules.
     */
    @get:Input
    abstract val tools: MapProperty<String, String>

    /**
     * Where the documents will be served from, ending in a slash, `https://…/`, or empty: their links to each other
     * are then relative, and `pantrix-ui-android.json` names its schema by its file alone. The plugin adds the slash
     * to an address given without one.
     */
    @get:Input
    abstract val baseUrl: Property<String>

    /** The root of the repository, which the paths the documents give are written from. */
    @get:Internal
    abstract val root: DirectoryProperty

    /** Where the documents are written: the folder is emptied first, so that nothing of an earlier build stays. */
    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        val root = root.get().asFile
        val modules = modules.get()
        val sources = library.files.sortedBy(File::getPath).map { file ->
            val path = file.relativeTo(root).invariantSeparatorsPath
            val module = LIBRARY_PATH.find(path)?.groupValues?.get(1)
                ?: throw GradleException("$path is no source of a module of the library")
            module to KotlinSource(path, file.readText())
        }
        val moduleSources = modules.map { module ->
            ModuleSources(
                name = module,
                description = moduleDescriptions.get()[module].orEmpty(),
                sources = sources.filter { it.first == module }.map { it.second }
            )
        }
        val sampleSources = samples.files.sortedBy(File::getPath).map { file ->
            KotlinSource(file.relativeTo(root).invariantSeparatorsPath, file.readText())
        }

        fun readIn(language: AiLanguage): AiCatalog = AiCatalogReader(
            version = version.get(),
            modules = moduleSources,
            samples = sampleSources,
            english = Translations(translationsIn(ENGLISH), under = Translations.DEMO),
            catalogued = CATALOGUED_MODULES.toSet(),
            language = language,
            turkish = Translations(translationsIn(TURKISH), under = Translations.LIBRARY)
        ).read()
        val catalog = readIn(AiLanguage.English)
        val readme = readme.get().asFile.readText()
        val example = firstKotlinOf(readme)
        val skillsRoot = skillsRoot.get().asFile
        val skillFiles = skills.files.sortedBy(File::getPath).groupBy {
            it.relativeTo(skillsRoot).invariantSeparatorsPath.substringBefore('/')
        }
        val generated = AiSkill(catalog).references()
        val guideTexts = guides.files.associate { it.relativeTo(root).invariantSeparatorsPath to it.readText() }
        check(catalog, example, skillFiles, generated, skillsRoot.relativeTo(root).invariantSeparatorsPath, guideTexts)
        val folder = output.get().asFile
        folder.deleteRecursively()
        folder.mkdirs()
        val base = baseUrl.get()
        val schemaFile = schema.get().asFile
        val description = firstParagraphOf(readme)
        val json = AiJson(description = description, schema = base + schemaFile.name)
        File(folder, AiJson.FILE).writeText(json.of(catalog).text())
        schemaFile.copyTo(File(folder, schemaFile.name))
        val repository = repositoryUrl.get()
        val written = AiGuides(guideTexts.filterKeys { it.endsWith(AiGuides.ENGLISH) }, repository, base)
        // The Turkish of each guide for apps: the guides for the repository's own work have no English and stay out.
        val turkish = AiGuides(
            guideTexts.filterKeys { source ->
                !source.endsWith(AiGuides.ENGLISH) && source.removeSuffix(".$MARKDOWN") + AiGuides.ENGLISH in guideTexts
            },
            repository,
            base,
            GuideLanguage.Turkish
        )
        val markdown = AiMarkdown(catalog, base, guides = written.titles(), repositoryUrl = repository)
        catalog.pages.forEach { page ->
            File(folder, "${AiMarkdown.PAGES}/${page.key}.md").apply { parentFile.mkdirs() }
                .writeText(markdown.page(page))
        }
        catalog.modules.forEach { module ->
            File(folder, "${AiMarkdown.API}/${module.name}.md").apply { parentFile.mkdirs() }
                .writeText(markdown.module(module))
        }
        // The catalogue in Turkish: the sample app's pages as it writes them, the components' words and the library's
        // documentation in their Turkish, as data and as the same documents as the English.
        val turkishCatalog = readIn(AiLanguage.Turkish)
        val turkishJson = AiJson(description = description, schema = base + schemaFile.name, folder = "$TURKISH/")
        File(folder, "$TURKISH/${AiJson.FILE}").apply { parentFile.mkdirs() }
            .writeText(turkishJson.of(turkishCatalog).text())
        val turkishMarkdown = AiMarkdown(turkishCatalog, base, AiLanguage.Turkish, turkish.titles(), repository)
        turkishCatalog.pages.forEach { page ->
            File(folder, "$TURKISH/${AiMarkdown.PAGES}/${page.key}.md").apply { parentFile.mkdirs() }
                .writeText(turkishMarkdown.page(page))
        }
        turkishCatalog.modules.forEach { module ->
            File(folder, "$TURKISH/${AiMarkdown.API}/${module.name}.md").apply { parentFile.mkdirs() }
                .writeText(turkishMarkdown.module(module))
        }
        val rules = skillFiles[AiSkill.NAME]
            ?.firstOrNull { it.relativeTo(skillsRoot).invariantSeparatorsPath == "${AiSkill.NAME}/${AiSkill.FILE}" }
            ?.let { AiSkill.coreRulesOf(it.readText()) }
        val skill = "$SKILLS/${AiSkill.NAME}/${AiSkill.FILE}".takeIf { rules != null }
        written.guides.forEach { guide ->
            File(folder, guide.path).apply { parentFile.mkdirs() }.writeText(written.document(guide))
        }
        turkish.guides.forEach { guide ->
            File(folder, guide.path).apply { parentFile.mkdirs() }.writeText(turkish.document(guide))
        }
        val llms = AiLlms(
            catalog = catalog,
            markdown = markdown,
            description = description,
            example = example,
            schema = schemaFile.name,
            baseUrl = base,
            rules = rules,
            skill = skill,
            guides = written,
            tools = tools.get()
        )
        File(folder, AiLlms.INDEX).writeText(llms.index())
        File(folder, AiLlms.FULL).writeText(llms.full())
        changelog.get().asFile.copyTo(File(folder, AiLlms.CHANGELOG))
        changelogTurkish.get().asFile.copyTo(File(folder, "$TURKISH/${AiLlms.CHANGELOG}"))
        skills.files.forEach { file ->
            file.copyTo(File(folder, "$SKILLS/${file.relativeTo(skillsRoot).invariantSeparatorsPath}"))
        }
        if (AiSkill.NAME in skillFiles) {
            generated.forEach { (path, text) ->
                File(folder, "$SKILLS/${AiSkill.NAME}/$path").apply { parentFile.mkdirs() }.writeText(text)
            }
        }
        val files = folder.walk().filter { it.isFile }.map { it.relativeTo(folder).invariantSeparatorsPath }.sorted()
        File(folder, FILES).writeText(files.joinToString("\n", postfix = "\n"))
        logger.info(
            "Documents for coding assistants: ${catalog.pages.size} pages, ${catalog.components.size} components, " +
                "${catalog.declarations.size} declarations"
        )
    }

    /**
     * Stops the build where what an assistant is taught is not the library as it is: the README's first [example],
     * which the index shows, and each skill of [skillFiles], read with the references [generated] for the library's
     * own skill ([SkillCheck]). [skills] is where the skills are, from the root of the repository. It stops it, too,
     * where the two languages of a guide of [guideTexts] part ([GuideCheck]).
     */
    private fun check(
        catalog: AiCatalog,
        example: String?,
        skillFiles: Map<String, List<File>>,
        generated: Map<String, String>,
        skills: String,
        guideTexts: Map<String, String>
    ) {
        val check = SkillCheck(catalog, artifacts.get().toSet())
        val problems = mutableListOf<String>()
        example?.let { code ->
            problems += check.problemsInKotlin(code).map { (line, problem) ->
                "README.md, its first block of Kotlin, line $line: $problem"
            }
        }
        skillFiles.forEach { (name, files) ->
            val written = files.filter { it.extension == MARKDOWN }
                .associate { file ->
                    file.relativeTo(File(skillsRoot.get().asFile, name)).invariantSeparatorsPath to file.readText()
                }
            val own = if (name == AiSkill.NAME) generated else emptyMap()
            own.keys.filter { it in written }.forEach { path ->
                problems += "$skills/$name/$path: the generator writes this reference; it is not written by hand"
            }
            problems += check.problemsOf(name, written + own).map { "$skills/$it" }
        }
        problems += GuideCheck(guideTexts, repositoryGuides.get(), ::textInRepository).problems()
        if (problems.isNotEmpty()) {
            throw GradleException(
                "The documents for coding assistants are not written, since what they are written from is not as " +
                    "they need it:\n" + problems.joinToString("\n")
            )
        }
    }

    /** The text of the file at [path] from the root of the repository: empty for a folder, and null for neither. */
    private fun textInRepository(path: String): String? {
        val file = File(root.get().asFile, path)
        return when {
            file.isFile -> file.readText()
            file.isDirectory -> ""
            else -> null
        }
    }

    /** The files of the translations into [language], by where each stands under that language's folder. */
    private fun translationsIn(language: String): Map<String, String> {
        val folder = File(translationsRoot.get().asFile, language)
        return translations.files
            .filter { it.startsWith(folder) }
            .associate { it.relativeTo(folder).invariantSeparatorsPath to it.readText() }
    }

    /**
     * The first paragraph of a Markdown document after its title and the line that leads to its other language, on
     * one line.
     */
    private fun firstParagraphOf(markdown: String): String = markdown.lines()
        .dropWhile { it.isBlank() || it.startsWith("#") || it.startsWith(AiGuides.TURKISH) }
        .takeWhile { it.isNotBlank() }
        .joinToString(" ") { it.trim() }

    /** The code of the first block of Kotlin of a Markdown document, or null for a document that has none. */
    private fun firstKotlinOf(markdown: String): String? {
        val lines = markdown.lines()
        val open = lines.indexOfFirst { it.trim() == KOTLIN_FENCE }
        if (open < 0) return null
        val close = lines.drop(open + 1).indexOfFirst { it.trim() == FENCE }
        if (close < 0) return null
        return lines.subList(open + 1, open + 1 + close).joinToString("\n")
    }

    companion object {
        /** The folder a jar carries the documents in, the path a reader of its resources asks for. */
        const val FOLDER = "pantrix-ui-android"

        /** The folder the skills are copied into, and the list of every document. */
        const val SKILLS = "skills"
        const val FILES = "files.txt"

        private const val ENGLISH = "en"

        /** The folder of the documents in Turkish: the pages', the guides' and the changelog's. */
        private const val TURKISH = "tr"
        private const val MARKDOWN = "md"
        private const val FENCE = "```"
        private const val KOTLIN_FENCE = "```kotlin"

        /** Where a source of the library is: its module's folder under `ui`, and its `main` source set. */
        private val LIBRARY_PATH = Regex("""^ui/([^/]+)/src/main/kotlin/""")
    }
}
