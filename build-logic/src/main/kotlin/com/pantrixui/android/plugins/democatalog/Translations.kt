package com.pantrixui.android.plugins.democatalog

/** A text of the catalogue in the two languages the sample app speaks. */
internal class Bilingual(
    val en: String,
    val tr: String
) {
    val isEmpty: Boolean get() = en.isEmpty() && tr.isEmpty()

    companion object {
        val None = Bilingual(en = "", tr = "")
    }
}

/**
 * What a set of sources says, in the other language of the sample app.
 *
 * The app shows words it does not hold a copy of: the library's documentation beside each parameter, and its own
 * pages' texts from the comments above its examples. Each is written in one language, English in the library and
 * Turkish in the app, and the app speaks both: the other language is kept beside the app, in one file for each
 * source, entry by entry. A file is pairs: a line that starts with `> ` is an entry as its source has it, and the
 * lines under it, up to a blank one, are the same in the other language.
 *
 * An entry is a paragraph of a comment or, for the app's examples, a string or a line comment of the code, as it is
 * written. It is found by its own words, and nothing has to say where it stands: the same sentence under three
 * overloads is written once, and one its source changes has no translation any more and is shown as the source has
 * it until someone writes it again. [untranslated] says which those are, and [asIsWanted] writes each file as it is
 * to be: the entries the sources have now, with the translations there are, and without the pairs nothing asks for.
 *
 * @param files the text of each file, by where it stands under the folder of the translations.
 * @param under what a source's path holds before its own place: a file of the translations stands where its source
 *   stands after that, `components/elements/badge/Badge.md` for the library's badge.
 */
internal class Translations(
    files: Map<String, String>,
    private val under: String = LIBRARY
) {
    private val memories: Map<String, Map<String, String>> = files.mapValues { parse(it.value) }

    /** The entries asked for of each file, in the order they were first asked for. */
    private val asked = sortedMapOf<String, LinkedHashSet<String>>()

    /**
     * [text], which the source at [path] says in a comment, in the other language: block by block, and as the source
     * has it where a block has no translation.
     */
    fun of(
        path: String,
        text: String
    ): String {
        if (text.isEmpty()) return text
        val file = fileOf(path)
        return text.split(Documentation.BLOCK_GAP).joinToString(Documentation.BLOCK_GAP) { block ->
            when {
                // Code is the same in every language.
                block.startsWith(Documentation.FENCE) -> {
                    block
                }

                // An item's mark is no part of what it says: the same sentence may stand elsewhere without one.
                block.startsWith(Documentation.BULLET) -> {
                    Documentation.BULLET + entry(file, block.removePrefix(Documentation.BULLET))
                }

                else -> {
                    entry(file, block)
                }
            }
        }
    }

    /**
     * [line], one line the source at [path] has as it is written, a string with its quotes or a line comment, in the
     * other language, and as the source has it where there is no translation.
     */
    fun ofLine(
        path: String,
        line: String
    ): String = entry(fileOf(path), line)

    /**
     * [text], which the source at [path] says as it is written, in the other language, or null where the file has no
     * translation of it: for a text that is to be there in both languages, which the caller then names.
     */
    fun find(
        path: String,
        text: String
    ): String? {
        val file = fileOf(path)
        asked.getOrPut(file) { linkedSetOf() } += text
        return translationOf(file, text)
    }

    /** The entries that have no translation, by the file theirs belongs in. */
    val untranslated: Map<String, List<String>>
        get() = asked
            .mapValues { (file, entries) -> entries.filter { translationOf(file, it) == null } }
            .filterValues { it.isNotEmpty() }

    /** How many pairs the files hold that no source asks for any more. */
    val unused: Int
        get() = memories.entries.sumOf { (file, pairs) -> pairs.keys.count { it !in asked[file].orEmpty() } }

    /** Each file as it is to be, by where it stands: what to copy over the file there is, and then fill in. */
    fun asIsWanted(): Map<String, String> = asked.mapValues { (file, entries) ->
        buildString {
            appendLine("# ${file.removeSuffix(EXTENSION)}.kt")
            inTheOrderOf(memories[file]?.keys.orEmpty(), entries).forEach { source ->
                appendLine()
                appendLine("$SOURCE$source")
                translationOf(file, source)?.let(::appendLine)
            }
        }
    }

    /** Where the translations of the source at [path] are kept, under the folder of the translations. */
    fun fileOf(path: String): String = path.substringAfter(under).removeSuffix(".kt") + EXTENSION

    /**
     * [entries] in the order their file, which holds [written], has them already, and each that is new to it after the
     * one it was asked for after. What asks first changes as a page comes: a file nobody changed stays as it is.
     */
    private fun inTheOrderOf(
        written: Set<String>,
        entries: Set<String>
    ): List<String> {
        val ordered = written.filterTo(mutableListOf()) { it in entries }
        var before: String? = null
        entries.forEach { entry ->
            if (entry !in written) ordered.add(before?.let(ordered::indexOf)?.plus(1) ?: 0, entry)
            before = entry
        }
        return ordered
    }

    private fun entry(
        file: String,
        source: String
    ): String {
        asked.getOrPut(file) { linkedSetOf() } += source
        return translationOf(file, source) ?: source
    }

    private fun translationOf(
        file: String,
        source: String
    ): String? = memories[file]?.get(source)?.takeIf { it.isNotBlank() }

    companion object {
        const val EXTENSION = ".md"
        private const val SOURCE = "> "

        /** The folder the library's sources stand under, and the one the app's own do. */
        const val LIBRARY = "/com/pantrixui/android/"
        const val DEMO = "/com/pantrixui/android/demo/"

        /**
         * The pairs a file holds. A translation may be written over several lines, which are one entry; a line that
         * is neither an entry of a source nor under one, a heading, is a note for who reads the file.
         */
        fun parse(text: String): Map<String, String> {
            val pairs = linkedMapOf<String, String>()
            var source: String? = null
            val translation = mutableListOf<String>()

            fun close() {
                source?.let { pairs[it] = translation.joinToString(" ") { line -> line.trim() } }
                source = null
                translation.clear()
            }
            text.lines().forEach { line ->
                when {
                    line.startsWith(SOURCE) -> {
                        close()
                        source = line.removePrefix(SOURCE).trim()
                    }

                    line.isBlank() -> {
                        close()
                    }

                    source != null -> {
                        translation += line
                    }
                }
            }
            close()
            return pairs
        }
    }
}
