package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.AnnotationArguments
import com.pantrixui.android.plugins.democatalog.Declaration
import com.pantrixui.android.plugins.democatalog.KotlinSource
import org.gradle.api.GradleException

/**
 * The sample app's pages and their groups as its menu has them, read from the two enums that declare them: the
 * pages from `DemoComponent`, each with its title, its English title where it has one and its group, and the groups
 * from `DemoCategory`, each with its title and its summary in both languages.
 *
 * @param samples the sample app's sources, which declare both enums.
 */
internal class DemoNavigation(samples: List<KotlinSource>) {
    /** The pages, in the menu's order. */
    val pages: List<DemoPageEntry>

    /** The groups, in the menu's order. */
    val categories: List<AiCategory>

    init {
        val declarations = samples.flatMap { it.declarations }
        val component = declarations.firstOrNull { it.name == COMPONENT && "enum" in it.modifiers }
            ?: throw GradleException("The sample app declares no enum $COMPONENT")
        val category = declarations.firstOrNull { it.name == CATEGORY && "enum" in it.modifiers }
            ?: throw GradleException("The sample app declares no enum $CATEGORY")
        categories = entriesOf(category).map { (name, arguments) ->
            AiCategory(
                key = name.lowercase(),
                title = englishOf(arguments, "title") ?: throw GradleException("$CATEGORY.$name has no English title"),
                summary = englishOf(arguments, "summary").orEmpty()
            )
        }
        pages = entriesOf(component).map { (name, arguments) ->
            val read = AnnotationArguments.read(arguments)
            val title = read.string("title", 0) ?: throw GradleException("$COMPONENT.$name has no title")
            DemoPageEntry(
                name = name,
                key = pageKeyOf(name),
                title = read.string("english", 2) ?: title,
                turkishTitle = title,
                category = read.entry("category", 1)?.lowercase()
                    ?: throw GradleException("$COMPONENT.$name has no category")
            )
        }
    }

    /** The entries of [enum], each by its name and with what stands between its brackets. */
    private fun entriesOf(enum: Declaration): List<Pair<String, String>> {
        val body = enum.body ?: return emptyList()
        val source = KotlinSource(enum.source.path, body)
        val code = source.code
        val entries = mutableListOf<Pair<String, String>>()
        var at = 0
        while (at < code.length) {
            val entry = ENTRY.matchAt(code, at) ?: break
            val name = entry.groupValues[1]
            at = entry.range.last + 1
            var arguments = ""
            if (code.getOrNull(at) == '(') {
                val close = source.closing(at)
                arguments = body.substring(at + 1, close)
                at = close + 1
            }
            entries += name to arguments
            while (at < code.length && code[at].isWhitespace()) at++
            if (code.getOrNull(at) != ',') break
            at++
        }
        return entries
    }

    /** What an argument of [arguments] written as `name = Bilingual(tr = …, en = …)` says in English. */
    private fun englishOf(
        arguments: String,
        name: String
    ): String? {
        val start = Regex("""\b$name\s*=\s*Bilingual\(""").find(arguments) ?: return null
        val open = start.range.last
        val source = KotlinSource("", arguments)
        val close = source.closing(open)
        if (close < 0) return null
        return AnnotationArguments.read(arguments.substring(open + 1, close)).string("en", 1)
    }

    private companion object {
        const val COMPONENT = "DemoComponent"
        const val CATEGORY = "DemoCategory"

        /** An entry of an enum, past what stands before it: its name. */
        val ENTRY = Regex("""\s*([A-Z]\w*)""")
    }
}

/**
 * The key of the page of the sample app named [name], as the app writes it: the words of the name in lower case, a
 * hyphen between them, `date-picker` for `DatePicker`.
 */
internal fun pageKeyOf(name: String): String = buildString {
    name.forEachIndexed { index, letter ->
        if (letter.isUpperCase() && index > 0) append('-')
        append(letter.lowercaseChar())
    }
}

/**
 * A page of the sample app as its menu has it.
 *
 * @property name the entry of `DemoComponent` it is.
 * @property key its key, the end of the page's link, `pantrixui-android://page/<key>`.
 * @property title its English title.
 * @property category the key of its group.
 * @property turkishTitle its title as the app writes it, in Turkish.
 */
internal class DemoPageEntry(
    val name: String,
    val key: String,
    val title: String,
    val category: String,
    val turkishTitle: String = title
)
