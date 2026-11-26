package com.pantrixui.android.components.data.jsonview

import com.pantrixui.android.components.common.folded

/**
 * One line of a JSON view.
 *
 * @property number The line's number in the document when all of it is open, from one. It tells the line from every
 *   other whichever of them are folded: a folded value is the line it opens with, and keeps that line's number.
 * @property level How many objects and arrays the value is inside: what the line is indented by.
 * @property name The member's name as JSON writes it, in its quotes, or null for an item of an array and for the
 *   text's own value.
 * @property value What stands after the name: a value that holds no other, a bracket, or both brackets of what is
 *   folded or holds nothing.
 * @property scalar What [value] is where it holds no other value, and null where it is a bracket: what it is
 *   coloured by.
 * @property count How many things what is folded here holds. Zero on every other line.
 * @property comma Whether a comma ends the line: another value follows in what holds this one.
 * @property holdsMatch Whether what is folded here holds something a search looks for.
 * @property above The path of what holds the line's value, or the value's own path where [step] and [index] say
 *   nothing: the text's own value, and a line of a text that is not JSON.
 * @property step The value's name as the last step of its path, where it is a member.
 * @property index The value's place as the last step of its path, where it is an item of an array.
 */
internal data class JsonLine(
    val number: Int,
    val level: Int,
    val kind: JsonLineKind,
    val name: String?,
    val value: String,
    val scalar: JsonKind? = null,
    val count: Int = 0,
    val comma: Boolean = false,
    val holdsMatch: Boolean = false,
    private val above: String = ROOT_PATH,
    private val step: String? = null,
    private val index: Int = NO_INDEX
) {
    /**
     * The path of the value the line belongs to, as [jsonViewPaths] writes one. Put together when it is asked for:
     * most lines of a long document are never asked.
     */
    val path: String get() = pathOf(above, step, index)

    /**
     * The member's name as it is, without the quotes and the escapes JSON writes it in: what a screen reader is told
     * of the line. Null for an item of an array and for the text's own value, which have none.
     */
    val said: String? get() = step?.replace(SLASH_STEP, PATH_SEPARATOR)?.replace(TILDE_STEP, TILDE)

    /** Whether a press on the line folds what it opens, or unfolds what it holds. */
    val folds: Boolean get() = kind == JsonLineKind.Open || kind == JsonLineKind.Folded

    /**
     * Whether the focus can stand on the line: where a value starts. Not on the bracket that closes a value, which
     * says nothing of its own, and not on a line of a text that is not JSON.
     */
    val walked: Boolean get() = folds || kind == JsonLineKind.Leaf

    /** The line as a pretty-printer writes it: set in by two spaces a level, without what a view adds to it. */
    fun asText(): String =
        TEXT_INDENT.repeat(level) + (name?.let { it + NAME_END } ?: "") + value + (if (comma) COMMA else "")

    /**
     * Whether the line shows something [search] looks for: in its name, in its value, or folded away in it. Letters
     * are compared as [language] writes them small: in Turkish a dotless ı is I's.
     */
    fun matches(
        search: String,
        language: String = ""
    ): Boolean {
        val searched = scalar != null || kind == JsonLineKind.Raw
        return holdsMatch || name?.holds(search, language) == true || (searched && value.holds(search, language))
    }
}

/** What a line of a JSON view is of its value. */
internal enum class JsonLineKind {
    /** The whole of a value that cannot be folded: one that holds no other, and an object or an array of nothing. */
    Leaf,

    /** The line an open object or array starts with: its name and its opening bracket. */
    Open,

    /** The whole of an object or an array that is folded: its name, both brackets and how many things it holds. */
    Folded,

    /** The line an open object or array ends with: its closing bracket. */
    Close,

    /** A line of a text that is not JSON, as it is. */
    Raw
}

/**
 * The lines this value is written on, one value to a line as a pretty-printer writes it, with what [isOpen] refuses
 * folded onto one line.
 *
 * @param holds the paths of the objects and arrays that hold something a search looks for: a folded one of them
 *   says so on its line.
 * @param isOpen whether the object or the array at a path and a level is open. It is not asked about one that holds
 *   nothing, which has nothing to fold.
 */
internal fun JsonNode.lines(
    holds: Set<String> = emptySet(),
    isOpen: (path: String, level: Int) -> Boolean
): List<JsonLine> = LineWriter(isOpen, holds).also { it.write(this, name = null, step = null, index = NO_INDEX) }.lines

/**
 * The lines of [text], which is not JSON, each as it is: what a view shows under the note that says so, so that
 * nothing of the text is kept from its reader.
 */
internal fun rawLines(text: String): List<JsonLine> = text.lines().mapIndexed { index, line ->
    JsonLine(number = index + 1, level = 0, kind = JsonLineKind.Raw, name = null, value = line)
}

/** This value as a pretty-printer writes it: every line of it, open, one under another. */
internal fun JsonNode.asText(): String = lines { _, _ -> true }.joinToString(LINE_BREAK) { it.asText() }

/** The paths of the objects and arrays under and at this value that hold something, down to [depth] levels. */
internal fun JsonNode.foldingPaths(depth: Int): Set<String> = lines { _, level -> level < depth }
    .filter { it.kind == JsonLineKind.Open }
    .mapTo(LinkedHashSet()) { it.path }

/**
 * The paths of the objects and arrays that hold something [search] looks for, in a name or in a value, however deep
 * inside them: the values a view opens to show what was found. None for a search of nothing. Letters are compared as
 * [language] writes them small.
 */
internal fun JsonNode.pathsHolding(
    search: String,
    language: String = ""
): Set<String> {
    val found = LinkedHashSet<String>()
    if (search.isNotBlank()) holds(search, language, ROOT_PATH, found)
    return found
}

/**
 * The paths of the objects and arrays that hold the value at [path], from this value in: what is opened to show that
 * value's line. None for this value itself, and null where [path] leads to nothing in it. An item of an array is
 * found by its place as a view writes it, `/tags/0`, and of two members of one name the first is the one a path leads
 * to.
 */
internal fun JsonNode.wayTo(path: String): Set<String>? {
    if (path == ROOT_PATH) return emptySet()
    val steps = path.takeIf { it.startsWith(PATH_SEPARATOR) }?.substring(PATH_SEPARATOR.length)?.split(PATH_SEPARATOR)
    // What each step leads to and the path to it, from this value: the last leads to nothing where the path does.
    val held = steps?.runningFold(this as JsonNode? to ROOT_PATH) { (node, at), step ->
        node?.under(step) to at + PATH_SEPARATOR + step
    }
    return held?.takeIf { it.last().first != null }?.dropLast(1)?.mapTo(LinkedHashSet()) { it.second }
}

/** What this value holds one [step] in: a member by its name as a path writes it, an item by its place. */
private fun JsonNode.under(step: String): JsonNode? = when (this) {
    is JsonObject -> members.firstOrNull { it.step == step }?.value
    is JsonArray -> step.toIntOrNull()?.takeIf { it.toString() == step }?.let { items.getOrNull(it) }
    is JsonScalar -> null
}

/**
 * Whether this text holds what [search] looks for, in capitals or in small letters as [language] writes them: in
 * Turkish "i" finds "İstanbul" and not "Irmak". A search of nothing finds none.
 */
internal fun String.holds(
    search: String,
    language: String = ""
): Boolean = search.isNotBlank() && folded(language).contains(search.folded(language))

/**
 * Whether something under this value, which is at [path], is what [search] looks for; the paths of the objects and
 * arrays for which that is so are put in [found]. A value that holds no other answers for itself, and a member's
 * name counts for what holds the member: that is where its line is.
 *
 * Every value is asked, also after one beside it has answered yes: what holds a match further in is put in [found]
 * as it is met.
 */
private fun JsonNode.holds(
    search: String,
    language: String,
    path: String,
    found: MutableSet<String>
): Boolean {
    val inside = when (this) {
        is JsonScalar -> return text.holds(search, language)

        is JsonObject -> members.map { member ->
            member.value.holds(search, language, pathOf(path, member.step), found) ||
                member.written.holds(search, language)
        }

        is JsonArray -> items.mapIndexed { at, item -> item.holds(search, language, pathOf(path, null, at), found) }
    }.any { it }
    if (inside) found += path
    return inside
}

/**
 * The path of what is one step under [above]: by its name where it is a member, by its place where it is an item of
 * an array, and [above] itself where it is neither.
 */
private fun pathOf(
    above: String,
    step: String?,
    index: Int = NO_INDEX
): String = when {
    step != null -> above + PATH_SEPARATOR + step
    index != NO_INDEX -> above + PATH_SEPARATOR + index
    else -> above
}

/**
 * Writes a document's lines, a value at a time and what it holds after it. It calls itself for what a value holds:
 * the reader lets a text nest no deeper than [MAX_DEPTH], which no call stack is too short for.
 *
 * Where it is in the document is kept here and not handed down: [above] is the path of what holds the value that is
 * written, [level] how deep that value is, and [next] the number of the line that is written next.
 */
private class LineWriter(
    private val isOpen: (path: String, level: Int) -> Boolean,
    private val holds: Set<String>
) {
    val lines = ArrayList<JsonLine>()
    private var above = ROOT_PATH
    private var level = 0
    private var next = 1

    fun write(
        node: JsonNode,
        name: String?,
        step: String?,
        index: Int,
        comma: Boolean = false
    ) {
        // The value on one line, as most values are written: one that holds no other, and one that holds nothing.
        val whole = JsonLine(
            number = next,
            level = level,
            kind = JsonLineKind.Leaf,
            name = name,
            value = node.whole,
            scalar = (node as? JsonScalar)?.kind,
            comma = comma,
            above = above,
            step = step,
            index = index
        )
        when {
            node is JsonScalar || node.size == 0 -> lines += whole
            !isOpen(whole.path, level) -> lines += whole.folded(node)
            else -> writeOpen(node, whole)
        }
        next = whole.number + node.lineCount
    }

    /** [node], open: the line it opens with, what it holds a level in, and the line that closes it. */
    private fun writeOpen(
        node: JsonNode,
        whole: JsonLine
    ) {
        lines += whole.copy(kind = JsonLineKind.Open, value = node.brackets.open, comma = false)
        val outside = above
        above = whole.path
        level++
        next++
        val last = node.size - 1
        (node as? JsonObject)?.members?.forEachIndexed { at, member ->
            write(member.value, member.written, member.step, NO_INDEX, comma = at < last)
        }
        (node as? JsonArray)?.items?.forEachIndexed { at, item -> write(item, null, null, at, comma = at < last) }
        level--
        above = outside
        lines += whole.copy(number = next, kind = JsonLineKind.Close, name = null, value = node.brackets.close)
    }

    /** This line as the whole of [node], folded: both brackets, and how many things they hold. */
    private fun JsonLine.folded(node: JsonNode): JsonLine =
        copy(kind = JsonLineKind.Folded, value = node.brackets.folded, count = node.size, holdsMatch = path in holds)
}

/** This value written whole on one line: what it says where it holds no other, and both its brackets where it does. */
private val JsonNode.whole: String get() = if (this is JsonScalar) text else brackets.empty

/** How many values this one holds. A value that holds no other holds none. */
private val JsonNode.size: Int
    get() = when (this) {
        is JsonObject -> members.size
        is JsonArray -> items.size
        is JsonScalar -> 0
    }

/** The brackets this value is written in: an array's, or an object's. */
private val JsonNode.brackets: Brackets get() = if (this is JsonArray) Brackets.Square else Brackets.Curly

/** The brackets of an object, or of an array, in the ways a view writes them. */
private enum class Brackets(
    val open: String,
    val close: String
) {
    /** An object's. */
    Curly("{", "}"),

    /** An array's. */
    Square("[", "]");

    /** Both brackets of what holds nothing. */
    val empty: String = open + close

    /** Both brackets of what is folded, with an ellipsis for what it holds. */
    val folded: String = "$open $ELLIPSIS $close"
}

/** The path of the text's own value. */
internal const val ROOT_PATH: String = ""

/** What stands between a name and its value. */
internal const val NAME_END: String = ": "

/** What ends a line that another value follows. */
internal const val COMMA: String = ","

private const val NO_INDEX = -1
private const val PATH_SEPARATOR = "/"

// How a path writes a slash and a tilde that are part of a name (RFC 6901).
private const val SLASH_STEP = "~1"
private const val TILDE_STEP = "~0"
private const val TILDE = "~"
private const val ELLIPSIS = "…"
private const val TEXT_INDENT = "  "
private const val LINE_BREAK = "\n"
