package com.pantrixui.android.plugins.democatalog

/**
 * The arguments of an annotation, read from how they are written: strings, which may be joined with `+` where a
 * line would be too long, lists of them between square brackets, and names such as an enum's entry.
 */
internal class AnnotationArguments private constructor(
    private val positional: List<Any>,
    private val named: Map<String, Any>
) {
    /** The string given as [name], or without a name as the argument at [position]. Null where there is none. */
    fun string(
        name: String,
        position: Int
    ): String? = value(name, position) as? String

    /** The strings given as [name] between square brackets, or none. */
    fun strings(
        name: String,
        position: Int
    ): List<String> = (value(name, position) as? List<*>).orEmpty().filterIsInstance<String>()

    /** Whether [name] is given as `true`; an argument that is not given is false. */
    fun flag(
        name: String,
        position: Int
    ): Boolean = (value(name, position) as? Name)?.path == "true"

    /** The last part of the name given as [name]: `Badge` of `DemoComponent.Badge`. Null where there is none. */
    fun entry(
        name: String,
        position: Int
    ): String? = (value(name, position) as? Name)?.path?.substringAfterLast('.')

    private fun value(
        name: String,
        position: Int
    ): Any? = named[name] ?: positional.getOrNull(position)

    private class Name(val path: String)

    private class Reader(private val text: String) {
        private var at = 0

        fun arguments(): AnnotationArguments {
            val positional = mutableListOf<Any>()
            val named = linkedMapOf<String, Any>()
            skipRoom()
            while (at < text.length) {
                val mark = at
                val name = Regex("""[A-Za-z_]\w*""").matchAt(text, at)?.value
                if (name != null) at += name.length
                skipRoom()
                if (name != null && peek() == '=') {
                    at++
                    named[name] = value()
                } else {
                    at = mark
                    positional += value()
                }
                skipRoom()
                if (peek() != ',') break
                at++
                skipRoom()
            }
            return AnnotationArguments(positional, named)
        }

        private fun value(): Any {
            skipRoom()
            return when (peek()) {
                '[' -> {
                    list()
                }

                '"' -> {
                    joinedStrings()
                }

                else -> {
                    val path = Regex("""[\w.]+""").matchAt(text, at)?.value.orEmpty()
                    at += path.length.coerceAtLeast(1)
                    Name(path)
                }
            }
        }

        private fun list(): List<Any> {
            val values = mutableListOf<Any>()
            at++
            skipRoom()
            while (at < text.length && peek() != ']') {
                values += value()
                skipRoom()
                if (peek() == ',') at++
                skipRoom()
            }
            at++
            return values
        }

        private fun joinedStrings(): String {
            val joined = StringBuilder()
            while (peek() == '"') {
                joined.append(if (text.startsWith(RAW, at)) rawString() else string())
                skipRoom()
                if (peek() != '+') break
                at++
                skipRoom()
            }
            return joined.toString()
        }

        private fun rawString(): String {
            val close = text.indexOf(RAW, at + RAW.length).let { if (it < 0) text.length else it }
            return text.substring(at + RAW.length, close).also { at = close + RAW.length }
        }

        private fun string(): String {
            val value = StringBuilder()
            at++
            while (at < text.length && text[at] != '"') {
                if (text[at] != '\\') {
                    value.append(text[at++])
                    continue
                }
                val escaped = text.getOrElse(at + 1) { '\\' }
                at += 2
                when (escaped) {
                    'n' -> {
                        value.append('\n')
                    }

                    't' -> {
                        value.append('\t')
                    }

                    'u' -> {
                        value.append(text.substring(at, at + UNICODE_DIGITS).toInt(HEX).toChar())
                        at += UNICODE_DIGITS
                    }

                    else -> {
                        value.append(escaped)
                    }
                }
            }
            at++
            return value.toString()
        }

        private fun peek(): Char? = text.getOrNull(at)

        /** Passes blank room, and a line comment's line with it. */
        private fun skipRoom() {
            while (at < text.length) {
                when {
                    text[at].isWhitespace() -> at++
                    text.startsWith("//", at) -> at = text.indexOf('\n', at).let { if (it < 0) text.length else it }
                    else -> return
                }
            }
        }
    }

    companion object {
        private const val RAW = "\"\"\""
        private const val UNICODE_DIGITS = 4
        private const val HEX = 16

        /** The arguments written as [text], between an annotation's brackets; none for an annotation without any. */
        fun read(text: String?): AnnotationArguments = Reader(text.orEmpty()).arguments()
    }
}
