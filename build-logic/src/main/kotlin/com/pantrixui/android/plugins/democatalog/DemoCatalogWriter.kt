package com.pantrixui.android.plugins.democatalog

import java.io.File

/**
 * Writes the catalogue as Kotlin the sample app compiles: a file for each page, which builds the page's content, one
 * that knows them all by their component, and the English twin of each file of examples ([SampleTwin]).
 *
 * A page has a file of its own so that no file grows with the app: a composable lambda is a field of its file's
 * class, and one class has room for so many.
 */
internal class DemoCatalogWriter(
    private val packageName: String,
    private val componentType: String
) {
    /**
     * Writes [pages] under [directory], and with them [twins], each in its own package, and [untranslated]: what the
     * app shows that is not there in both languages yet, each as the file its translation belongs in and how it
     * starts. [componentCount] is how many components the library has, and [lineCoverage] the line coverage of its
     * tests in tenths of a percent, which the app's overview says.
     */
    fun write(
        pages: List<PageSpec>,
        twins: List<SampleTwin>,
        untranslated: List<String>,
        componentCount: Int,
        lineCoverage: Int,
        directory: File
    ) {
        val folder = File(directory, packageName.replace('.', '/')).apply { mkdirs() }
        pages.forEach { page -> File(folder, "Generated${page.component}Page.kt").writeText(pageFile(page)) }
        File(folder, "GeneratedCatalog.kt").writeText(indexFile(pages, untranslated, componentCount, lineCoverage))
        twins.forEach { twin ->
            val twinFolder = File(directory, twin.packageName.replace('.', '/')).apply { mkdirs() }
            File(twinFolder, File(twin.source.path).name).writeText(TWIN_HEADER + twin.text)
        }
    }

    private fun indexFile(
        pages: List<PageSpec>,
        untranslated: List<String>,
        componentCount: Int,
        lineCoverage: Int
    ): String = buildString {
        appendLine(HEADER)
        appendLine("package $packageName")
        appendLine()
        appendLine("import $componentType")
        appendLine()
        appendLine("/** What each component's page holds, built when the page is first opened. */")
        val component = componentType.substringAfterLast('.')
        appendLine("internal val generatedPages: Map<$component, () -> PageContent> = mapOf(")
        pages.sortedBy { it.component }.forEach { page ->
            appendLine("    $component.${page.component} to ::generated${page.component}Page,")
        }
        appendLine(")")
        appendLine()
        appendLine("/**")
        appendLine(" * What the pages show that is not there in both of the app's languages yet: the file its")
        appendLine(" * translation belongs in, and how the entry starts. Empty when everything is.")
        appendLine(" */")
        // A method of the JVM holds 64 KB of code, and each entry of a list costs some of it: a list longer than a
        // part is built from parts, each a function of its own, so that a fresh copy of the translations compiles.
        val parts = untranslated.chunked(UNTRANSLATED_PART)
        if (parts.size <= 1) {
            appendLine("internal val generatedUntranslated: List<String> = listOf(")
            untranslated.forEach { appendLine("    ${literal(it)},") }
            appendLine(")")
        } else {
            val sum = parts.indices.joinToString(" + ") { "untranslatedPart$it()" }
            appendLine("internal val generatedUntranslated: List<String> = $sum")
            parts.forEachIndexed { index, part ->
                appendLine()
                appendLine("private fun untranslatedPart$index(): List<String> = listOf(")
                part.forEach { appendLine("    ${literal(it)},") }
                appendLine(")")
            }
        }
        appendLine()
        appendLine("/** How many components the library has: its composables marked `@PantrixComponent`. */")
        appendLine("internal const val generatedComponentCount: Int = $componentCount")
        appendLine()
        appendLine("/**")
        appendLine(" * The line coverage of the library's tests in tenths of a percent, 843 for 84.3 percent: what")
        appendLine(" * Kover counts of the tests that run on Robolectric, as `./gradlew :updateLineCoverage` last wrote it.")
        appendLine(" */")
        appendLine("internal const val generatedLineCoverage: Int = $lineCoverage")
    }

    private fun pageFile(page: PageSpec): String = buildString {
        appendLine(HEADER)
        appendLine("package $packageName")
        appendLine()
        appendLine("internal fun generated${page.component}Page(): PageContent = PageContent(")
        appendLine("    summary = ${bilingual(page.summary)},")
        appendLine("    features = listOf(")
        page.features.forEach { appendLine("        ${bilingual(it)},") }
        appendLine("    ),")
        appendLine("    examples = listOf(")
        page.examples.forEach { example ->
            appendLine("        ExampleContent(")
            appendLine("            key = ${literal(example.name)},")
            appendLine("            title = ${bilingual(example.title)},")
            appendLine("            description = ${bilingual(example.description)},")
            appendLine("            code = ${bilingual(example.code)},")
            appendLine("            events = ${example.events},")
            appendLine("            windowed = ${example.windowed},")
            appendLine("            folds = ${example.folds},")
            appendLine("            appNames = listOf(")
            example.appNames.forEach { own ->
                appendLine("                AppName(${literal(own.name)}, ${bilingual(own.description)}),")
            }
            appendLine("            ),")
            appendLine("            content = { ${example.function}() },")
            appendLine("            english = { ${example.english}() }")
            appendLine("        ),")
        }
        appendLine("    ),")
        appendLine("    api = listOf(")
        page.api.forEach { api ->
            appendLine("        ApiContent(")
            appendLine("            name = ${literal(api.name)},")
            appendLine("            kind = ${literal(api.kind)},")
            appendLine("            description = ${bilingual(api.description)},")
            appendLine("            signature = ${literal(api.signature)},")
            appendLine("            parameters = listOf(")
            api.parameters.forEach { parameter ->
                val default = parameter.default?.let(::literal) ?: "null"
                append("                ApiParameter(${literal(parameter.name)}, ${literal(parameter.type)}, ")
                append("$default, ${bilingual(parameter.description)}")
                if (!parameter.defaultNote.isEmpty) append(", ${bilingual(parameter.defaultNote)}")
                // Given by its name: a function of a type says what it gives back, and has no default to note.
                if (!parameter.returns.isEmpty) append(", returns = ${bilingual(parameter.returns)}")
                appendLine("),")
            }
            // What a function gives back is written where its documentation says it, which few do.
            appendLine(if (api.returns.isEmpty) "            )" else "            ),")
            if (!api.returns.isEmpty) appendLine("            returns = ${bilingual(api.returns)}")
            appendLine("        ),")
        }
        appendLine("    )")
        appendLine(")")
    }

    /** [text] in both its languages as the app holds it; a text that says nothing is the app's own empty one. */
    private fun bilingual(text: Bilingual): String =
        if (text.isEmpty) "Bilingual.None" else "Bilingual(tr = ${literal(text.tr)}, en = ${literal(text.en)})"

    /** [text] as a Kotlin string: what a string would read as an escape or a template is written out. */
    private fun literal(text: String): String = buildString {
        append('"')
        text.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '$' -> append("\\$")
                '\n' -> append("\\n")
                '\r' -> Unit
                '\t' -> append("\\t")
                else -> append(char)
            }
        }
        append('"')
    }

    private companion object {
        /** How many entries of what is left to translate one function builds: well under a method's 64 KB. */
        const val UNTRANSLATED_PART = 1_000

        const val TWIN_HEADER =
            "// Written by the generateDemoCatalog task: the file of the same name among the sample app's examples,\n" +
                "// with its words in English. It is written again at every build: change that file, and the\n" +
                "// English of its words beside the app, not this one.\n"
        const val HEADER =
            "// Written by the generateDemoCatalog task from the sample app's examples and the library's sources.\n" +
                "// It is written again at every build: change what it is written from, not this file.\n"
    }
}
