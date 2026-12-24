package com.pantrixui.android.plugins.democatalog

/**
 * A file of the sample app's examples as it reads in English: the same code in a package of its own, with the words
 * a person reads in it, in its strings and its line comments, in English.
 *
 * The examples are written once, in Turkish, and nothing in them asks which language the app is in: a string in an
 * example is a string, as it would be in an app. The app shows them in English too, so the build writes this twin
 * and compiles it beside the original; a page draws the one of its language and shows that one's code. What an
 * example shows is still the code that draws it, in either language.
 *
 * Which strings are words is not written anywhere, so every string with a letter in it is asked for, and the
 * translations say which stay as they are. A string that names something is not a word and is never asked for: a
 * tag, a field's id, a row's key have to be the same in both languages, and one translated by mistake would change
 * in English only. It is known by where it stands ([isKey]): given to a parameter that names something, to
 * `testTag(…)`, or between the brackets of an index. The same text elsewhere in its file is not asked for either: a key
 * compared with itself has to stay itself. One text has one translation in a file, wherever it stands: a text that is
 * compared, `status == "Delivered"`, is translated with the data it is compared with, and one that stands in no other
 * place is a key.
 *
 * A text of no letters is asked for where it is written as a language writes a number: a percentage, `"%72"`, and a
 * decimal, `"2,4"`.
 *
 * @param source the file as it is written.
 * @param english the English of the app's own words.
 * @param parametersOf the parameters, by their names and in their order, of everything outside the file that is
 *   called by a name: each overload of a function, each constructor of that name. What the file declares itself is
 *   read from it.
 */
internal class SampleTwin(
    val source: KotlinSource,
    private val english: Translations,
    private val parametersOf: (String) -> List<List<String>> = { emptyList() }
) {
    /** The package the twin is in: its source's, with `en` after it. */
    val packageName: String = if (source.packageName.isEmpty()) SUFFIX else "${source.packageName}.$SUFFIX"

    /** The strings of the source that are asked for: with a letter or a number's marks, in no annotation, and no key. */
    private val said: List<IntRange> by lazy {
        val candidates = source.strings.filter(::isWritten)
        val keys = textsOf(candidates.filter(::isKey))
        val (compared, elsewhere) = candidates.partition(::isCompared).let { (one, other) -> textsOf(one) to textsOf(other) }
        candidates.filter { range ->
            val text = source.text.substring(range)
            val named = text in keys || (text in compared && text !in elsewhere)
            !named && !isInAnnotation(range) && !isTemplateAlone(range)
        }
    }

    private fun textsOf(ranges: List<IntRange>): Set<String> = ranges.map(source.text::substring).toSet()

    /** Whether the string at [range] says anything in a language: a word, or a number as one writes it. */
    private fun isWritten(range: IntRange): Boolean = saysSomething(source.text.substring(range))

    private fun saysSomething(text: String): Boolean = text.any(Char::isLetter) || NUMBER.containsMatchIn(text)

    /** Whether the string at [range] stands beside a `==` or a `!=`. */
    private fun isCompared(range: IntRange): Boolean {
        val code = source.code
        val before = code.substring(code.lastIndexOf('\n', range.first) + 1, range.first)
        val lineEnd = code.indexOf('\n', range.last).let { if (it < 0) code.length else it }
        return COMPARED_BEFORE.containsMatchIn(before) ||
            COMPARED_AFTER.containsMatchIn(code.substring(range.last + 1, lineEnd))
    }

    /** The twin's text: the source's, in its own package and with its words in English. */
    val text: String by lazy {
        val changes = mutableListOf<Pair<IntRange, String>>()
        PACKAGE.find(source.code)?.groups?.get(1)?.let { changes += it.range to packageName }
        said.forEach { range -> changes += range to english.ofLine(source.path, source.text.substring(range)) }
        source.lineComments
            .filter { range -> source.text.substring(range).any(Char::isLetter) }
            .forEach { range -> changes += range to english.ofLine(source.path, source.text.substring(range)) }
        // From the end, so that a change leaves the places before it where they are.
        changes.sortedByDescending { it.first.first }.fold(source.text) { text, (range, with) ->
            text.replaceRange(range, with)
        }
    }

    /** The twin read as its source is: what an example's code is in English is read from it. */
    val read: KotlinSource by lazy { KotlinSource(source.path, text) }

    /**
     * Whether the string at [range] names something and says nothing to a reader:
     * - it is given to a parameter that names something, by the parameter's name, `tagKey = "save"`, or by its place,
     *   `form.field("email", …)` where the first parameter of `field` is `id`, or it is what such a parameter is
     *   where nothing is given, `tagKey: String = "orders"`;
     * - it is a test tag, `testTag("row")`, or the key of an index, `props["external"]`.
     */
    private fun isKey(range: IntRange): Boolean {
        val code = source.code
        val lineStart = code.lastIndexOf('\n', range.first) + 1
        val before = code.substring(lineStart, range.first)
        return NAMED.containsMatchIn(before) ||
            DECLARED.containsMatchIn(before) ||
            TAGGED.containsMatchIn(before) ||
            isGivenToAKeyByItsPlace(range)
    }

    /**
     * Whether the string at [range] is an argument on its own, given by its place to a parameter that names
     * something: every declaration of the name it is called by is asked, in the file and outside it.
     */
    private fun isGivenToAKeyByItsPlace(range: IntRange): Boolean {
        val (callee, index) = placeOf(range) ?: return false
        val inTheFile = source.declarations.filter { it.name == callee }.map { declaration ->
            declaration.parameters.map { it.name }
        }
        return (inTheFile + parametersOf(callee)).any { names ->
            names.getOrNull(index)?.let(KEY_NAME::matches) == true
        }
    }

    /**
     * What the string at [range] is an argument of and which one it is, counted from nothing: `field` and 0 for
     * `form.field<String>("email", …)`. Null where it is no argument on its own: one given by name, a part of an
     * expression, or no argument at all.
     */
    private fun placeOf(range: IntRange): Pair<String, Int>? {
        val code = source.code
        var after = range.last + 1
        while (after < code.length && code[after].isWhitespace()) after++
        if (after >= code.length || code[after] !in ",)") return null
        var at = range.first - 1
        while (at >= 0 && code[at].isWhitespace()) at--
        if (at < 0 || code[at] !in "(,") return null
        var depth = 0
        var index = 0
        while (at >= 0) {
            val char = code[at]
            if (char in CLOSING) depth++
            if (char in OPENING) {
                if (depth == 0) break
                depth--
            }
            if (char == ',' && depth == 0) index++
            at--
        }
        if (at < 0 || code[at] != '(') return null
        // What is called: the name before the bracket, past the types a call may be given between angle brackets.
        var end = at
        if (end > 0 && code[end - 1] == '>') {
            var angles = 0
            end--
            while (end >= 0) {
                if (code[end] == '>') angles++
                if (code[end] == '<' && --angles == 0) break
                end--
            }
        }
        val start = generateSequence(end - 1) { it - 1 }.takeWhile { it >= 0 && isNamePart(code[it]) }.lastOrNull()
        return start?.let { code.substring(it, end) to index }
    }

    private fun isNamePart(char: Char): Boolean = char.isLetterOrDigit() || char == '_'

    /** Whether the string at [range] is an argument of an annotation of a top-level declaration: no code runs it. */
    private fun isInAnnotation(range: IntRange): Boolean =
        source.declarations.any { range.first >= it.start && range.last < it.head }

    /** Whether the string at [range] is nothing but values put in: `"$count"`, `"${a.b}"`. Its letters are code's. */
    private fun isTemplateAlone(range: IntRange): Boolean =
        !saysSomething(source.text.substring(range.first + 1, range.last).replace(TEMPLATE, ""))

    private companion object {
        const val SUFFIX = "en"
        val PACKAGE = Regex("""^package\s+([\w.]+)""", RegexOption.MULTILINE)

        /** The name of a parameter that names something: `key`, `id`, `tag`, and one that ends as they do. */
        val KEY_NAME = Regex("""key|id|tag|\w+Key|\w+Id|\w+Tag""")

        /** Up to a string given by name to such a parameter: `tagKey = `. */
        val NAMED = Regex("""\b(?:key|id|tag|\w+Key|\w+Id|\w+Tag)\s*=\s*$""")

        /** Up to a string that is what such a parameter is where nothing is given: `tagKey: String = `. */
        val DECLARED = Regex("""\b(?:key|id|tag|\w+Key|\w+Id|\w+Tag)\s*:\s*[\w.<>?, ]+=\s*$""")

        /** Up to a string that is a test tag or the key of an index: `testTag(`, `props[`. */
        val TAGGED = Regex("""(?:\btestTag\(|\[)\s*$""")

        /** A number as a language writes it: a percentage, and a decimal after a comma. */
        val NUMBER = Regex("""%|\d,\d""")

        /** Up to a string that is compared, and on from one: `language == `, ` != other`. */
        val COMPARED_BEFORE = Regex("""[=!]=\s*$""")
        val COMPARED_AFTER = Regex("""^\s*[=!]=""")

        /** The brackets a call's arguments are counted past. */
        const val OPENING = "([{"
        const val CLOSING = ")]}"

        /** A value put in a string: `$name`, `${…}` with no brace inside. */
        val TEMPLATE = Regex("""\$\{[^{}]*}|\$[A-Za-z_]\w*""")
    }
}
