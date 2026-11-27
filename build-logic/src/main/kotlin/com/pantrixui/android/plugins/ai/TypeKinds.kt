package com.pantrixui.android.plugins.ai

/**
 * What a type, as a signature writes it, asks of a caller, in one word: data that a text can carry, a string, a
 * number, a colour, an entry of an enum, or code that only a program can give, a modifier, a composable slot, a
 * lambda. A tool that writes a call from a description, or a screen from a server's answer, can tell from it which
 * parameters it can fill and which it has to leave to code.
 *
 * - `string`, `boolean`, `integer`, `number`, `color` and `dimension`: a value written out, `"Save"`, `true`, `3`,
 *   `0.5f`, `Color(0xFF6750A4)`, `16.dp`.
 * - `enum`: an entry of one of the library's enums, which `ref` names.
 * - `type`: a value of one of the library's other types, which `ref` names.
 * - `list` and `map`: a collection; `ref` names the library's type of what it holds, where it is one.
 * - `modifier`: a `Modifier`.
 * - `composable`: a composable lambda, a slot the caller draws into.
 * - `function`: any other lambda, a callback.
 * - `generic`: a type parameter of the declaration.
 * - `external`: a type of Compose, of Android or of Kotlin that is none of these: `TextStyle`, `ImageVector`,
 *   `FocusRequester`.
 *
 * @param resolve the id of the library's type a name written in a signature stands for, or null for a name that is
 *   none of the library's.
 * @param isEnum whether the type of an id is an enum.
 */
internal class TypeKinds(
    private val resolve: (String) -> String?,
    private val isEnum: (String) -> Boolean
) {
    /**
     * What [written] asks of a caller.
     *
     * @param written a type as a signature writes it.
     * @param typeParameters the type parameters of the declaration it is written in, `T`.
     */
    fun of(
        written: String,
        typeParameters: Set<String> = emptySet()
    ): TypeKind {
        var type = written.trim()
        var nullable = false
        while (true) {
            if (type.endsWith("?")) {
                nullable = true
                type = type.dropLast(1).trim()
            } else if (type.startsWith("(") && closingOf(type, 0) == type.lastIndex) {
                type = type.substring(1, type.lastIndex).trim()
            } else {
                break
            }
        }
        var composable = false
        while (type.startsWith("@")) {
            val annotation = ANNOTATION.find(type)?.value ?: break
            if (annotation.removePrefix("@").substringAfterLast('.') == COMPOSABLE) composable = true
            type = type.removePrefix(annotation).trim()
        }
        if (type.startsWith(SUSPEND)) type = type.removePrefix(SUSPEND).trim()
        if (isFunction(type)) return TypeKind(if (composable) "composable" else "function", nullable, ref = null)
        val name = type.substringBefore('<').trim()
        if (name in typeParameters) return TypeKind("generic", nullable, ref = null)
        WORDS[name.substringAfterLast('.')]?.let { word ->
            // What a list or a map holds is what a caller builds a value of: a map's values, not its keys.
            val held = argumentsOf(type).let { if (word == "map") it.getOrNull(1) else it.firstOrNull() }
            return TypeKind(word, nullable, ref = held?.let(::refOf))
        }
        val ref = resolve(name)
        return when {
            ref == null -> TypeKind("external", nullable, ref = null)
            isEnum(ref) -> TypeKind("enum", nullable, ref)
            else -> TypeKind("type", nullable, ref)
        }
    }

    /** The library's type [argument], a type argument as written, names: what a list or a map of it holds. */
    private fun refOf(argument: String): String? {
        val type = argument.trim().removePrefix("out ").removePrefix("in ").trim().removeSuffix("?")
        if (isFunction(type) || type.startsWith("(")) return null
        return resolve(type.substringBefore('<').trim())
    }

    /** Whether [type] is a function type: an arrow stands in it outside every bracket. */
    private fun isFunction(type: String): Boolean {
        var depth = 0
        type.forEachIndexed { index, char ->
            when (char) {
                '(', '<', '[' -> depth++

                ')', ']' -> depth--

                '>' -> if (type.getOrNull(index - 1) == '-') {
                    if (depth == 0) return true
                } else {
                    depth--
                }
            }
        }
        return false
    }

    /** The type arguments of [type], each as written: `String` and `Int` of `Map<String, Int>`. */
    private fun argumentsOf(type: String): List<String> {
        val open = type.indexOf('<')
        if (open < 0) return emptyList()
        val arguments = mutableListOf<String>()
        var depth = 0
        var start = open + 1
        for (index in open until type.length) {
            when (type[index]) {
                '<', '(', '[' -> {
                    depth++
                }

                ')', ']' -> {
                    depth--
                }

                '>' -> {
                    if (type.getOrNull(index - 1) != '-') {
                        depth--
                        if (depth == 0) {
                            arguments += type.substring(start, index).trim()
                            break
                        }
                    }
                }

                ',' -> {
                    if (depth == 1) {
                        arguments += type.substring(start, index).trim()
                        start = index + 1
                    }
                }
            }
        }
        return arguments.filter { it.isNotEmpty() }
    }

    /** The index of the bracket that closes the one at [open] of [text], or -1. */
    private fun closingOf(
        text: String,
        open: Int
    ): Int {
        var depth = 0
        for (index in open until text.length) {
            when (text[index]) {
                '(' -> {
                    depth++
                }

                ')' -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return -1
    }

    private companion object {
        const val COMPOSABLE = "Composable"
        const val SUSPEND = "suspend "
        val ANNOTATION = Regex("""^@[\w.]+(?:\([^)]*\))?""")
        val STRINGS = setOf("String", "CharSequence")
        val INTEGERS = setOf("Int", "Long", "Short", "Byte", "UInt", "ULong", "UShort", "UByte")
        val NUMBERS = setOf("Float", "Double", "Number")
        val DIMENSIONS = setOf("Dp", "TextUnit", "DpSize", "DpOffset")
        val LISTS = setOf(
            "List",
            "MutableList",
            "Set",
            "MutableSet",
            "Collection",
            "Iterable",
            "Sequence",
            "Array",
            "ImmutableList",
            "PersistentList",
            "SnapshotStateList",
            "IntArray",
            "LongArray",
            "FloatArray",
            "DoubleArray",
            "BooleanArray",
            "CharArray"
        )
        val MAPS = setOf("Map", "MutableMap", "ImmutableMap", "PersistentMap", "SnapshotStateMap")

        /** The word for each type of Kotlin and Compose a word says all of, by the type's name. */
        val WORDS: Map<String, String> = mapOf("Modifier" to "modifier", "Boolean" to "boolean", "Color" to "color") +
            STRINGS.associateWith { "string" } +
            INTEGERS.associateWith { "integer" } +
            NUMBERS.associateWith { "number" } +
            DIMENSIONS.associateWith { "dimension" } +
            LISTS.associateWith { "list" } +
            MAPS.associateWith { "map" }
    }
}

/**
 * What a type asks of a caller ([TypeKinds]).
 *
 * @property kind the word for it.
 * @property nullable whether it takes `null`.
 * @property ref the id of the library's type a caller builds a value of for it, where it names one.
 */
internal class TypeKind(
    val kind: String,
    val nullable: Boolean,
    val ref: String?
)
