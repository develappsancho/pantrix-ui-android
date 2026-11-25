package com.pantrixui.android.plugins.abi

/**
 * Where the public functions and constructors of a module take their `tagKey`, read from its sources, since a dump
 * names no parameter. Each is known by the name a dump gives it, a constructor's and a data class's `copy` after their
 * class's (`TabItem.<init>`), and by how many parameters it takes there.
 */
internal class TagPlaces(private val places: Map<Pair<String, Int>, Set<Int>>) {
    /** Where [function] takes its `tagKey`, counted from its first parameter: none where it takes no key. */
    fun of(function: DumpedFunction): Set<Int> = places[function.key to function.parameters.size].orEmpty()

    companion object {
        val NONE: TagPlaces = TagPlaces(emptyMap())
    }
}

/**
 * Where the public functions and constructors of [sources], the texts of a module's Kotlin files, take their `tagKey`.
 * An extension's receiver is its first parameter in a dump, and is counted among them. Only what is declared `public`
 * is read: the library is built in explicit API mode, and what it keeps to itself is in no dump.
 */
internal fun tagPlacesOf(sources: List<String>): TagPlaces {
    val places = mutableMapOf<Pair<String, Int>, MutableSet<Int>>()
    sources.forEach { source ->
        val code = withoutCommentsAndStrings(source)
        DECLARATION.findAll(code).forEach { found ->
            val open = found.range.last
            val names = parameterNames(code, open)
            val tag = names.indexOf(TAG_KEY)
            if (tag < 0) return@forEach
            val (modifiers, kind, receiver, name) = found.destructured
            if (kind == "fun") {
                val extension = if (receiver.isNotEmpty()) 1 else 0
                places.getOrPut(name to names.size + extension) { mutableSetOf() } += tag + extension
            } else {
                places.getOrPut("$name.$CONSTRUCTOR" to names.size) { mutableSetOf() } += tag
                if (Regex("""\bdata\b""").containsMatchIn(modifiers)) {
                    places.getOrPut("$name.$COPY" to names.size) { mutableSetOf() } += tag
                }
            }
        }
    }
    return TagPlaces(places)
}

/**
 * The names of the parameters in the list that opens at [open] in [code]: each the word before its type's colon, past
 * its annotations and modifiers. The list is split at its commas that stand outside brackets, braces and type
 * arguments.
 */
private fun parameterNames(
    code: String,
    open: Int
): List<String> {
    val parts = mutableListOf<String>()
    var depth = 0
    var start = open + 1
    var index = open + 1
    while (index < code.length) {
        val char = code[index]
        when {
            char == '(' || char == '[' || char == '{' -> {
                depth++
            }

            char == '<' && index > 0 && code[index - 1].isLetterOrDigit() -> {
                depth++
            }

            char == '>' && code[index - 1] != '-' && depth > 0 -> {
                depth--
            }

            char == ')' || char == ']' || char == '}' -> {
                if (depth == 0) {
                    parts += code.substring(start, index)
                    break
                } else {
                    depth--
                }
            }

            char == ',' && depth == 0 -> {
                parts += code.substring(start, index)
                start = index + 1
            }
        }
        index++
    }
    return parts.filter { it.isNotBlank() }.mapNotNull { NAME.find(it)?.groupValues?.get(1) }
}

/**
 * [source] with the text of its comments and its string and character literals blanked out, as long as it was: what
 * is written in them, a KDoc's example or a default value's words, is no declaration and holds no bracket.
 */
internal fun withoutCommentsAndStrings(source: String): String {
    val out = StringBuilder(source)
    var index = 0

    fun blank(
        from: Int,
        to: Int
    ) {
        for (at in from until minOf(to, source.length)) if (source[at] != '\n') out.setCharAt(at, ' ')
    }

    while (index < source.length) {
        val rest = source.length - index
        index = when {
            source.startsWith("//", index) -> {
                val end = source.indexOf('\n', index).let { if (it < 0) source.length else it }
                blank(index, end)
                end
            }

            source.startsWith("/*", index) -> {
                val end = source.indexOf("*/", index + 2).let { if (it < 0) source.length else it + 2 }
                blank(index, end)
                end
            }

            rest >= RAW_QUOTES.length && source.startsWith(RAW_QUOTES, index) -> {
                var end = source.indexOf(RAW_QUOTES, index + RAW_QUOTES.length)
                end = if (end < 0) source.length else end + RAW_QUOTES.length
                while (end < source.length && source[end] == '"') end++
                blank(index, end)
                end
            }

            source[index] == '"' || source[index] == '\'' -> {
                val quote = source[index]
                var end = index + 1
                while (end < source.length && source[end] != quote && source[end] != '\n') {
                    end += if (source[end] == '\\') 2 else 1
                }
                blank(index, end + 1)
                end + 1
            }

            else -> {
                index + 1
            }
        }
    }
    return out.toString()
}

/** The name [TagPlaces] knows this function by: a constructor's and a `copy`'s after their class's. */
private val DumpedFunction.key: String
    get() {
        val type = owner.substringAfterLast('/').substringAfterLast('$')
        return if (name == CONSTRUCTOR || name == COPY) "$type.$name" else name
    }

/**
 * A public function or class, up to the bracket its parameters open with: its modifiers, `fun` or `class`, a function's
 * receiver and its name. A class's constructor follows its name and its type parameters.
 */
private val DECLARATION = Regex(
    """\bpublic\s+((?:(?:data|inline|value|abstract|open|final|sealed|override|suspend|operator|infix|tailrec)\s+)*)""" +
        """(fun|class)\s+(?:<[^>]*>\s*)?((?:[\w.]+(?:<[^>]*>)?\??\.)?)(\w+)(?:<[^>()]*>)?\s*\("""
)

/** A parameter's name: the word before the colon its type follows, past its annotations and its modifiers. */
private val NAME = Regex("""(\w+)\s*:""")

private const val RAW_QUOTES = "\"\"\""
private const val CONSTRUCTOR = "<init>"
private const val COPY = "copy"
private const val TAG_KEY = "tagKey"
