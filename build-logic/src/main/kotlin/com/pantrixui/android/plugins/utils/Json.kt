package com.pantrixui.android.plugins.utils

/**
 * A JSON value as the build writes one. The build has no JSON library, and needs little of one: the documents for
 * coding assistants are only written. Fields are written in the order they were built, so that the same sources give
 * the same file.
 */
internal sealed interface Json

/** An object, its fields in the order they were put. */
internal class JsonObject(val fields: List<Pair<String, Json>>) : Json

internal class JsonArray(val items: List<Json>) : Json

internal class JsonString(val value: String) : Json

internal class JsonNumber(val value: Long) : Json

internal class JsonBoolean(val value: Boolean) : Json

internal data object JsonNull : Json

/**
 * Builds a [JsonObject] field by field. A field that would say nothing, an empty text or list or a `false`, is left out
 * by the functions that end in `IfAny`: the schema says what each one is where it is missing.
 */
internal class JsonObjectBuilder {
    private val fields = mutableListOf<Pair<String, Json>>()

    fun put(
        name: String,
        value: Json
    ) {
        fields += name to value
    }

    fun put(
        name: String,
        value: String
    ): Unit = put(name, JsonString(value))

    fun put(
        name: String,
        value: Boolean
    ): Unit = put(name, JsonBoolean(value))

    fun put(
        name: String,
        value: Int
    ): Unit = put(name, JsonNumber(value.toLong()))

    fun put(
        name: String,
        value: Long
    ): Unit = put(name, JsonNumber(value))

    fun putStrings(
        name: String,
        values: List<String>
    ): Unit = put(name, JsonArray(values.map(::JsonString)))

    fun putIfAny(
        name: String,
        value: String?
    ) {
        if (!value.isNullOrEmpty()) put(name, value)
    }

    fun putIfAny(
        name: String,
        value: Boolean
    ) {
        if (value) put(name, true)
    }

    fun putStringsIfAny(
        name: String,
        values: List<String>
    ) {
        if (values.isNotEmpty()) putStrings(name, values)
    }

    fun <T> putObjectsIfAny(
        name: String,
        values: List<T>,
        of: (T) -> JsonObject
    ) {
        if (values.isNotEmpty()) put(name, JsonArray(values.map(of)))
    }

    fun build(): JsonObject = JsonObject(fields.toList())
}

internal fun jsonObject(build: JsonObjectBuilder.() -> Unit): JsonObject = JsonObjectBuilder().apply(build).build()

/** The value as JSON text: two spaces of indent for each level, each field and each item on a line of its own. */
internal fun Json.text(): String = buildString {
    write(this@text, indent = 0)
    append('\n')
}

private fun StringBuilder.write(
    value: Json,
    indent: Int
) {
    when (value) {
        is JsonObject -> {
            writeAll(value.fields, indent, "{", "}") { (name, field) ->
                writeString(name)
                append(": ")
                write(field, indent + 1)
            }
        }

        is JsonArray -> {
            writeAll(value.items, indent, "[", "]") { write(it, indent + 1) }
        }

        is JsonString -> {
            writeString(value.value)
        }

        is JsonNumber -> {
            append(value.value)
        }

        is JsonBoolean -> {
            append(value.value)
        }

        JsonNull -> {
            append("null")
        }
    }
}

private fun <T> StringBuilder.writeAll(
    items: List<T>,
    indent: Int,
    open: String,
    close: String,
    each: StringBuilder.(T) -> Unit
) {
    if (items.isEmpty()) {
        append(open).append(close)
        return
    }
    append(open).append('\n')
    items.forEachIndexed { index, item ->
        append(INDENT.repeat(indent + 1))
        each(item)
        if (index < items.lastIndex) append(',')
        append('\n')
    }
    append(INDENT.repeat(indent)).append(close)
}

/** [text] between quotes, with what JSON escapes escaped: the quote, the backslash and every control character. */
private fun StringBuilder.writeString(text: String) {
    append('"')
    text.forEach { char ->
        when (char) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            else -> if (char < ' ') append("\\u%04x".format(char.code)) else append(char)
        }
    }
    append('"')
}

private const val INDENT = "  "
