package com.pantrixui.android.components.data.jsonview

/** A value of a JSON text, as it was read. */
internal sealed interface JsonNode {
    /**
     * How many lines the value is written on when all of it is open: one for a value that holds no other and for an
     * object or an array of nothing, and for what holds something a line for each of its brackets around the lines
     * of what it holds. Counted once, when the text is read: a view asks on every fold.
     */
    val lineCount: Int
}

/**
 * An object: its members in the order they were written. A name that was written twice is there twice, as the text
 * has it.
 */
internal data class JsonObject(val members: List<JsonMember>) : JsonNode {
    override val lineCount: Int = if (members.isEmpty()) 1 else members.sumOf { it.value.lineCount } + 2
}

/**
 * A member of an object.
 *
 * @property name The member's name as it is: what the text wrote between quotes, with its escapes read.
 */
internal data class JsonMember(
    val name: String,
    val value: JsonNode
) {
    /** The name as JSON writes it, in its quotes. Written once, when the text is read: a view asks on every fold. */
    val written: String = name.asJsonString()

    /**
     * The name as a step of a path: its tildes and its slashes written so that a slash stays the separator, as RFC
     * 6901 writes them.
     */
    val step: String = name.replace("~", "~0").replace("/", "~1")
}

/** An array: its items in the order they were written. */
internal data class JsonArray(val items: List<JsonNode>) : JsonNode {
    override val lineCount: Int = if (items.isEmpty()) 1 else items.sumOf { it.lineCount } + 2
}

/**
 * A value that holds no other: a string, a number, or one of `true`, `false` and `null`.
 *
 * @property text The value as a view writes it. A string is in its quotes, with only the escapes it needs to be
 *   one line of JSON. A number is as the text wrote it, to its last digit: `1.0` stays `1.0`, and a number no `Double`
 *   holds stays whole.
 */
internal data class JsonScalar(
    val kind: JsonKind,
    val text: String
) : JsonNode {
    override val lineCount: Int get() = 1
}

/** What a [JsonScalar] is, which is what it is coloured by. */
internal enum class JsonKind {
    String,
    Number,
    Literal
}

/**
 * A JSON text that was read, or where the reading stopped.
 *
 * @property root The text's value, or null when the text is not JSON.
 * @property fault Where the reading stopped, or null when the text was read to its end.
 */
internal data class JsonDocument(
    val root: JsonNode?,
    val fault: JsonFault?
)

/**
 * Where a text stopped being JSON: the character that could not be there, or the end of a text that ends too soon.
 * Both count from one, the column in the characters of a Kotlin string.
 */
internal data class JsonFault(
    val line: Int,
    val column: Int
)

/**
 * Reads [text] as JSON, as RFC 8259 writes it and no looser: no comment, no comma after a last item, no name
 * without quotes. A byte order mark before the text is passed over, since files carry one.
 *
 * A text that nests deeper than [MAX_DEPTH] is refused where it goes deeper, as a text that is not JSON is: its
 * lines could not be told apart by their indent, and every level makes each path under it longer.
 */
internal fun parseJson(text: String): JsonDocument = try {
    JsonDocument(root = JsonReader(text).document(), fault = null)
} catch (stopped: JsonStop) {
    JsonDocument(root = null, fault = text.faultAt(stopped.at))
}

/** The line and the column of the character at [offset], or of the end of the text. */
private fun String.faultAt(offset: Int): JsonFault {
    val at = offset.coerceIn(0, length)
    val lineStart = lastIndexOf('\n', startIndex = at - 1) + 1
    return JsonFault(line = (0 until at).count { this[it] == '\n' } + 1, column = at - lineStart + 1)
}

/** The reading stopped at [at]: the character there cannot be there. */
private class JsonStop(val at: Int) : Exception()

/**
 * Reads one JSON text from its start to its end.
 *
 * The objects and arrays that are being read are kept in a list, the innermost last, and not in calls that call
 * themselves: how deep a text nests is the text's to say, and a call stack has an end.
 */
private class JsonReader(text: String) {
    private val cursor = JsonCursor(text)

    fun document(): JsonNode {
        val open = ArrayList<Frame>()
        var read = valueOrNull(open)
        while (true) {
            read = when {
                read == null -> valueOrNull(open)
                open.isEmpty() -> return read.also { end() }
                else -> placed(read, open)
            }
        }
    }

    /**
     * Puts [value] into the innermost of [open], which holds it. What comes back is that one itself where it ends
     * here, to be put into what holds it in turn, and null where a comma says that another value follows.
     */
    private fun placed(
        value: JsonNode,
        open: MutableList<Frame>
    ): JsonNode? {
        val frame = open.last()
        frame.add(value)
        cursor.skipSpace()
        val next = cursor.peek()
        cursor.at++
        return when (next) {
            ',' -> null.also { if (frame.isObject) frame.name = name() }
            frame.closer -> frame.build().also { open.removeAt(open.lastIndex) }
            else -> cursor.stop(cursor.at - 1)
        }
    }

    /**
     * The value that starts here, or null where what starts here is an object or an array that holds something: it
     * is then the innermost of [open], and its first value is what is read next.
     */
    private fun valueOrNull(open: MutableList<Frame>): JsonNode? {
        cursor.skipSpace()
        return when (cursor.peek()) {
            '{' -> opened(open, isObject = true)
            '[' -> opened(open, isObject = false)
            '"' -> JsonScalar(JsonKind.String, cursor.string().asJsonString())
            't' -> cursor.literal("true")
            'f' -> cursor.literal("false")
            'n' -> cursor.literal("null")
            else -> cursor.number()
        }
    }

    /** An object or an array that opens here: the empty one itself, or null with the one that was opened in [open]. */
    private fun opened(
        open: MutableList<Frame>,
        isObject: Boolean
    ): JsonNode? {
        if (open.size == MAX_DEPTH) cursor.stop()
        val frame = Frame(isObject)
        cursor.at++
        cursor.skipSpace()
        if (cursor.peek() == frame.closer) {
            cursor.at++
            return frame.build()
        }
        if (isObject) frame.name = name()
        open += frame
        return null
    }

    /** A member's name and the colon after it. */
    private fun name(): String {
        cursor.skipSpace()
        if (cursor.peek() != '"') cursor.stop()
        val name = cursor.string()
        cursor.skipSpace()
        if (cursor.peek() != ':') cursor.stop()
        cursor.at++
        return name
    }

    /** Nothing but space is left after the text's value. */
    private fun end() {
        cursor.skipSpace()
        if (cursor.at < cursor.length) cursor.stop()
    }
}

/**
 * A place in a JSON text, and what is read from it without a look at what holds it: a string, a number, a word.
 *
 * @property at Where the reading is: the next character to be read.
 */
private class JsonCursor(private val text: String) {
    var at = if (text.startsWith(BYTE_ORDER_MARK)) 1 else 0

    val length: Int get() = text.length

    /** The character here, or [END] at the end of the text: no JSON text holds that one unescaped. */
    fun peek(): Char = if (at < text.length) text[at] else END

    fun skipSpace() {
        while (peek() in SPACE) at++
    }

    fun stop(where: Int = at): Nothing = throw JsonStop(where)

    /**
     * The string that starts at the quote here, with its escapes read. The end of the text stops the reading, and so
     * does a line break or a tab written as it is: a string holds those escaped.
     */
    fun string(): String {
        at++
        val read = StringBuilder()
        while (true) {
            val char = peek()
            at++
            when {
                char == '"' -> return read.toString()
                char == '\\' -> read.append(escaped())
                char < ' ' -> stop(at - 1)
                else -> read.append(char)
            }
        }
    }

    /** The character the escape here stands for: the one after the backslash, which is already read. */
    private fun escaped(): Char {
        val char = peek()
        at++
        return when (char) {
            '"', '\\', '/' -> char
            'b' -> '\b'
            'f' -> FORM_FEED
            'n' -> '\n'
            'r' -> '\r'
            't' -> '\t'
            'u' -> hex()
            else -> stop(at - 1)
        }
    }

    /** The character the four hex digits here are the code of. */
    private fun hex(): Char {
        var code = 0
        repeat(HEX_DIGITS) {
            code = code * HEX + (peek().hexValueOrNull() ?: stop())
            at++
        }
        return code.toChar()
    }

    /** [word], which starts here: `true`, `false` or `null`, and nothing that only starts as one of them does. */
    fun literal(word: String): JsonNode {
        for (letter in word) {
            if (peek() != letter) stop()
            at++
        }
        return JsonScalar(JsonKind.Literal, word)
    }

    /** A number as the text writes it: a sign, digits with no zero before them, a fraction, an exponent. */
    fun number(): JsonNode {
        val start = at
        if (peek() == '-') at++
        if (peek() == '0') at++ else digits()
        if (peek() == '.') {
            at++
            digits()
        }
        if (peek() == 'e' || peek() == 'E') {
            at++
            if (peek() == '+' || peek() == '-') at++
            digits()
        }
        return JsonScalar(JsonKind.Number, text.substring(start, at))
    }

    /** One digit or more. */
    private fun digits() {
        if (peek() !in '0'..'9') stop()
        while (peek() in '0'..'9') at++
    }
}

/** An object or an array that is being read: what it holds so far. */
private class Frame(val isObject: Boolean) {
    val closer: Char = if (isObject) '}' else ']'

    /** The name of the member whose value is read next. */
    var name: String = ""
    private val members = ArrayList<JsonMember>()
    private val items = ArrayList<JsonNode>()

    fun add(value: JsonNode) {
        if (isObject) members += JsonMember(name, value) else items += value
    }

    fun build(): JsonNode = if (isObject) JsonObject(members) else JsonArray(items)
}

/**
 * This string as JSON writes it on one line: in quotes, with a quote, a backslash and whatever would break the line
 * or cannot be seen escaped, and every other character as it is. `Türkçe` is written out, whichever way the text
 * that was read spelled it.
 */
internal fun String.asJsonString(): String = buildString {
    append('"')
    for (char in this@asJsonString) {
        when (char) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            '\b' -> append("\\b")
            FORM_FEED -> append("\\f")
            else -> if (char.isWrittenAsItsCode()) append(char.asItsCode()) else append(char)
        }
    }
    append('"')
}

/**
 * Whether a string writes this character as its code: a control character, the delete character, and the two that
 * end a line wherever they stand, the line separator and the paragraph separator.
 */
private fun Char.isWrittenAsItsCode(): Boolean = this < ' ' || this in UNSEEN

/**
 * What this hex digit counts for, or null where it is none. The digits and the letters of ASCII alone: JSON knows no
 * other digit, and Kotlin's own reading takes the digits of every script.
 */
private fun Char.hexValueOrNull(): Int? = when (this) {
    in '0'..'9' -> this - '0'
    in 'a'..'f' -> this - 'a' + TEN
    in 'A'..'F' -> this - 'A' + TEN
    else -> null
}

/** `\u` and this character's code in four hex digits. */
private fun Char.asItsCode(): String = "\\u" + code.toString(HEX).padStart(HEX_DIGITS, '0')

/**
 * How many objects and arrays a text may open one inside another. No text written to be read comes near it, and one
 * that passes it is refused where it does.
 */
internal const val MAX_DEPTH: Int = 256

private const val BYTE_ORDER_MARK = '\uFEFF'
private const val END = '\u0000'
private const val FORM_FEED = '\u000C'

/** The delete character, the line separator and the paragraph separator. */
private const val UNSEEN = "\u007F\u2028\u2029"

/** The four characters JSON passes over between the parts of a text. */
private const val SPACE = " \n\r\t"
private const val HEX = 16
private const val TEN = 10
private const val HEX_DIGITS = 4
