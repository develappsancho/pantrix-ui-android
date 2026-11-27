package com.pantrixui.android.mcp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/**
 * A language the documents are written in: the library's own, English, and the sample app's, Turkish, in which the
 * build writes the same documents under `tr/`. A tool's `language` picks the one its answer is in.
 *
 * @property code what a call names it by.
 * @property folder the folder its documents are in, which their paths start with.
 */
internal enum class Language(
    val code: String,
    val folder: String
) {
    English("en", ""),
    Turkish("tr", "tr/");

    companion object {
        /** The codes a call names a language by, in the order a tool lists them. */
        val CODES: List<String> = entries.map { it.code }

        /** The language [code] names, or English for none. */
        fun of(code: String?): Language = entries.firstOrNull { it.code == code?.trim()?.lowercase() } ?: English
    }
}

/**
 * The documents the build writes for coding assistants, as the server reads them: `pantrix-ui-android.json` and the
 * Markdown beside it, under `pantrix-ui-android/` among the jar's resources (docs/guide/ai/AI_GUIDE.md), and the same
 * in Turkish under `tr/`. Each is read once, the first time it is asked for, so that a server that is only started
 * answers at once.
 *
 * @param read the text of a document by its path among the documents, `pages/button.md`, or null for none.
 */
internal class PantrixDocuments(private val read: (String) -> String?) {
    private val trees = HashMap<Language, JsonObject>()
    private val datas = HashMap<Language, Document>()

    /** `pantrix-ui-android.json` as it is written, every field of it: what the server gives as data is taken from here. */
    val tree: JsonObject get() = tree(Language.English)

    /** `pantrix-ui-android.json` as much as the server answers from. */
    val data: Document get() = data(Language.English)

    /**
     * The document of the library as data in [language], every field of it: `tr/pantrix-ui-android.json` in Turkish,
     * and the English where the documents have none in that language.
     */
    @Synchronized
    fun tree(language: Language): JsonObject = trees.getOrPut(language) {
        JSON.parseToJsonElement(textOrNull(language.folder + DATA) ?: text(DATA)).jsonObject
    }

    /** The document of the library as data in [language], as much as the server answers from. */
    @Synchronized
    fun data(language: Language): Document = datas.getOrPut(language) {
        JSON.decodeFromJsonElement(Document.serializer(), tree(language))
    }

    private val texts = HashMap<String, String?>()

    /** The text of the document at [path], or null where there is none. */
    @Synchronized
    fun textOrNull(path: String): String? = texts.getOrPut(path) { read(path) }

    /** The text of the document at [path], which the jar has. */
    fun text(path: String): String = textOrNull(path) ?: error("The documents have no $path")

    /** Every document's path, as `files.txt` lists them. */
    val files: List<String> by lazy { text(FILES).lines().filter { it.isNotBlank() } }

    /** The references of the skill `pantrix-ui-android`, in the order of their paths. */
    val references: List<Reference> by lazy {
        files.filter { it.startsWith(REFERENCES) && it.endsWith(MARKDOWN) }.map { path ->
            val (title, summary) = headingOf(path)
            Reference(name = path.removePrefix(REFERENCES).removeSuffix(MARKDOWN), path, title, summary)
        }
    }

    /** The guides for apps, in the order of their keys: how a part of the library is used across an app. */
    val guides: List<Guide> get() = guides(Language.English)

    private val guidesIn = HashMap<Language, List<Guide>>()

    /** The guides for apps in [language], in the order of their keys: each English guide has its Turkish. */
    @Synchronized
    fun guides(language: Language): List<Guide> = guidesIn.getOrPut(language) {
        val folder = language.folder + GUIDES
        files.filter { it.startsWith(folder) && it.endsWith(MARKDOWN) }.map { path ->
            val (title, summary) = headingOf(path)
            Guide(name = path.removePrefix(folder).removeSuffix(MARKDOWN), path, title, summary)
        }
    }

    /**
     * The reference that [key] names, or null: `skill/theming`, `references/theming.md`, the path a link of the skill
     * writes, or `theming.md`. A bare name, `theming`, is no reference's here: a page's key is written so.
     */
    fun referenceNamed(key: String): Reference? {
        val written = key.trim()
        val name = written.removePrefix(SKILL_FOLDER).removePrefix(SKILL_KEY).removePrefix(REFERENCES_FOLDER)
            .removeSuffix(MARKDOWN)
        if (name == written) return null
        return references.firstOrNull { it.name == name }
    }

    /**
     * The guide that [key] names, or null: `guide/testing`, or its path among the documents, `guides/testing.md`. A
     * bare name, `testing`, is no guide's here, as it is no reference's.
     */
    fun guideNamed(key: String): Guide? {
        val written = key.trim()
        val name = written.removePrefix(GUIDES).removePrefix(GUIDE_KEY).removeSuffix(MARKDOWN)
        if (name == written) return null
        return guides.firstOrNull { it.name == name }
    }

    /** The heading of the Markdown document at [path], and the paragraph after it on one line: what it holds. */
    private fun headingOf(path: String): Pair<String, String> {
        val lines = text(path).lines()
        val heading = lines.indexOfFirst { it.startsWith("# ") }
        val title = lines.getOrNull(heading)?.removePrefix("# ")?.trim().orEmpty()
        val summary = lines.drop(heading + 1).dropWhile { it.isBlank() }.takeWhile { it.isNotBlank() }
            .joinToString(" ") { it.trim() }
        return title to summary
    }

    companion object {
        const val DATA = "pantrix-ui-android.json"
        const val FILES = "files.txt"
        const val CHANGELOG = "CHANGELOG.md"
        const val INDEX = "llms.txt"
        const val FULL = "llms-full.txt"
        const val SKILL = "skills/pantrix-ui-android/SKILL.md"

        /** The skill's folder among the documents, and its references' folder in it and among the documents. */
        const val SKILL_FOLDER = "skills/pantrix-ui-android/"
        const val REFERENCES_FOLDER = "references/"
        const val REFERENCES = SKILL_FOLDER + REFERENCES_FOLDER

        /** The guides' folder among the documents, and what a guide's key starts with, `guide/testing`. */
        const val GUIDES = "guides/"
        const val GUIDE_KEY = "guide/"

        /** What a reference's key starts with, `skill/theming`, and the key of the skill itself. */
        const val SKILL_KEY = "skill/"
        const val SKILL_NAME = "skill"

        private const val MARKDOWN = ".md"

        /** The folder the documents are in among the jar's resources. */
        private const val FOLDER = "pantrix-ui-android"

        private val JSON = Json { ignoreUnknownKeys = true }

        /** The documents this jar carries. */
        fun fromJar(): PantrixDocuments = PantrixDocuments { path ->
            PantrixDocuments::class.java.getResourceAsStream("/$FOLDER/$path")?.use { it.readBytes().decodeToString() }
        }
    }
}

/**
 * A reference of the skill `pantrix-ui-android`: how a part of the library fits with the rest, setting up an app, its
 * theme, its forms, its tests.
 *
 * @property name its name, its file's without `.md`: `theming`.
 * @property path its path among the documents.
 * @property title its heading.
 * @property summary its first paragraph, which says what it holds.
 */
internal class Reference(
    val name: String,
    val path: String,
    val title: String,
    val summary: String
) {
    /** How a tool names it: `skill/theming`. */
    val key: String get() = PantrixDocuments.SKILL_KEY + name
}

/**
 * A guide for apps, in English or in Turkish: how a part of the library is used across an app, the problem every
 * Android app with Jetpack Compose has there, the library's answer, its pitfalls and how it is tested.
 *
 * @property name its name, its file's without `.md`: `testing`.
 * @property path its path among the documents.
 * @property title its heading.
 * @property summary its first paragraph, which says what it is about.
 */
internal class Guide(
    val name: String,
    val path: String,
    val title: String,
    val summary: String
) {
    /** How a tool names it: `guide/testing`. */
    val key: String get() = PantrixDocuments.GUIDE_KEY + name
}

/** `pantrix-ui-android.json`, as much of it as the server answers from; its schema says what every field is. */
@Serializable
internal class Document(
    val library: Library,
    val categories: List<Category>,
    val pages: List<Page>,
    val components: List<Component>,
    val declarations: List<Declaration>,
    val icons: List<Icon>
)

@Serializable
internal class Library(
    val name: String,
    val version: String,
    val description: String,
    val modules: List<Module>
)

@Serializable
internal class Module(
    val name: String,
    val artifact: String,
    val description: String
)

@Serializable
internal class Category(
    val key: String,
    val title: String
)

@Serializable
internal class Page(
    val key: String,
    val title: String,
    val category: String,
    val path: String,
    val summary: String,
    val features: List<String> = emptyList(),
    val components: List<String> = emptyList(),
    val api: List<String> = emptyList(),
    val examples: List<Example> = emptyList()
)

@Serializable
internal class Example(
    val name: String,
    val title: String,
    val description: String = "",
    val imports: List<String>,
    val code: String,
    val appNames: List<AppName> = emptyList()
)

@Serializable
internal class AppName(
    val name: String,
    val description: String
)

@Serializable
internal class Component(
    val name: String,
    val function: String,
    val category: String,
    val description: String,
    val keywords: List<String>,
    val module: String,
    @SerialName("package") val packageName: String,
    val declaration: String,
    val overloads: List<String>,
    val parts: List<String> = emptyList(),
    val page: String,
    val tags: List<String> = emptyList()
)

@Serializable
internal class Declaration(
    val id: String? = null,
    val name: String,
    val kind: String,
    val module: String? = null,
    @SerialName("package") val packageName: String? = null,
    val composable: Boolean = false,
    val receiver: String? = null,
    val signature: String,
    val type: String? = null,
    val description: String,
    val returns: String? = null,
    val deprecated: String? = null,
    val parameters: List<Parameter> = emptyList(),
    val entries: List<Entry> = emptyList(),
    val members: List<Declaration> = emptyList(),
    val companion: List<Declaration> = emptyList(),
    val pages: List<String> = emptyList()
) {
    /** What a reader calls it by: an extension by its type and its name, `ButtonVariant.colors`. */
    val title: String get() = receiver?.let { "$it.$name" } ?: name
}

@Serializable
internal class Parameter(
    val name: String,
    val type: String,
    val kind: String,
    val nullable: Boolean = false,
    val vararg: Boolean = false,
    val default: String? = null,
    val ref: String? = null,
    val description: String
)

@Serializable
internal class Entry(
    val name: String,
    val description: String
)

@Serializable
internal class Icon(
    val name: String,
    val description: String,
    val mirrored: Boolean = false
)
