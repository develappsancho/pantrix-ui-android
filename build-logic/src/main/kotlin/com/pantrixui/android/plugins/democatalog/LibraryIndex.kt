package com.pantrixui.android.plugins.democatalog

/**
 * The library's declarations by name, as its sources have them: what a caller can see, and what only the library can,
 * which a signature or a default may still name. The sample app's catalogue and the documents written for coding
 * assistants both show the library through it, so that the two say the same of a signature and of a default.
 *
 * @param library the library's sources.
 */
internal class LibraryIndex(library: List<KotlinSource>) {
    /** The library's public declarations by name; one name has several where a function is overloaded. */
    val api: Map<String, List<Declaration>> = library
        .flatMap { it.declarations }
        .filter { it.isPublic }
        .groupBy { it.name }

    /** The library's declarations a caller cannot see, by name: what a default may name and a reader cannot find. */
    private val hidden: Map<String, List<Declaration>> = library
        .flatMap { it.declarations }
        .filterNot { it.isPublic }
        .groupBy { it.name }

    /**
     * [written], a default or a signature, with the value of every constant a caller cannot see in the constant's
     * place: `maxCount: Int = 99` says what `maxCount: Int = DEFAULT_MAX_COUNT` keeps to itself. A constant is
     * named with a capital, which a parameter is not; a name that stands after a dot is a member's and is left
     * alone, and so is a constant that is given by more than a value written out.
     */
    fun withValues(
        written: String,
        from: Declaration
    ): String = NAME.replace(written) { found ->
        val member = written.getOrNull(found.range.first - 1) == '.'
        val value = if (member) null else hiddenBy(found.value, from, kind = "val")?.body?.takeIf(LITERAL::matches)
        value ?: found.value
    }

    /**
     * The functions [default] calls that a caller cannot see, each with the name it is called by: what the library
     * says of them is the only account there is of a default such as `tone.icon()`. None for a default that calls
     * none.
     *
     * A name may have a form a caller can see beside one it cannot. Which of them a call means only a compiler
     * knows; a call that a public form could take, by the number of its arguments, is read as that one, since a
     * note under the wrong function says something false and a missing one says nothing.
     */
    fun hiddenCalls(
        default: String,
        from: Declaration
    ): List<Pair<String, Declaration>> {
        val written = default.replace(STRING, "\"\"")
        return CALL.findAll(written)
            .filterNot { call -> publicFormTakes(call.groupValues[1], argumentsAt(written, call.range.last)) }
            .map { it.groupValues[1] }
            .distinct()
            .mapNotNull { name -> hiddenBy(name, from, kind = "fun")?.let { name to it } }
            .toList()
    }

    /** Whether a public function named [name] can be called with [given] arguments. */
    private fun publicFormTakes(
        name: String,
        given: Int
    ): Boolean = api[name].orEmpty().any { form ->
        form.kind == "fun" && given in form.parameters.count { it.default == null }..form.parameters.size
    }

    /**
     * How many arguments the call whose bracket opens at [open] of [written] gives, a lambda after its brackets
     * among them.
     */
    private fun argumentsAt(
        written: String,
        open: Int
    ): Int {
        var depth = 0
        var commas = 0
        var close = written.length
        for (index in open until written.length) {
            when (written[index]) {
                '(', '[', '{' -> depth++
                ')', ']', '}' -> depth--
                ',' -> if (depth == 1) commas++
            }
            if (depth == 0) {
                close = index
                break
            }
        }
        val between = if (written.substring(open + 1, close).isBlank()) 0 else commas + 1
        val after = written.substring((close + 1).coerceAtMost(written.length)).trimStart()
        return if (after.startsWith("{")) between + 1 else between
    }

    /**
     * The declaration named [name] that a caller cannot see and [from] can: one in its own file, or one of another
     * file that is internal. Null where there is none, and where [name] is public.
     */
    private fun hiddenBy(
        name: String,
        from: Declaration,
        kind: String
    ): Declaration? {
        val named = hidden[name].orEmpty().filter { it.kind == kind }
        return named.firstOrNull { it.source === from.source } ?: named.firstOrNull { "internal" in it.modifiers }
    }

    private companion object {
        /** A name that may be a constant's, and a name that is called. */
        val NAME = Regex("""\b[A-Z]\w*""")
        val CALL = Regex("""\b([a-z]\w*)\s*\(""")

        /** A text between quotes: a bracket or a comma inside one is no part of the call around it. */
        val STRING = Regex(""""[^"]*"""")

        /** A value written out: a number with what follows one, a text, a truth. */
        val LITERAL = Regex("""-?[\d_]+(\.\d+)?[fFL]?(\.(dp|sp|em))?|"[^"$]*"|true|false""")
    }
}
