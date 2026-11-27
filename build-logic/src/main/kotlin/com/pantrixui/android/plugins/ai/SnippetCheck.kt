package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.KotlinSource

/**
 * Reads the code of a component's `@PantrixExample`, or a block of a skill, against the library. The compiler never
 * reads it: a parameter renamed or taken away would stay in an example nobody runs, and the example is what a coding
 * assistant copies.
 *
 * Every argument given by its name to a call the library declares has to be a parameter of one of its forms. What a
 * call names is asked of [formsOf] as it is written: `PantrixButton` for a function or a class, `Rules.minLength` for
 * a member of a type, `.field` for a call after any other dot, an extension's or a member's. A call [formsOf] knows
 * nothing of, `form.submit { … }` or one of Compose's, is left alone.
 *
 * @param formsOf the parameters of each form of what a call names, by their names, or null for what is none of the
 *   library's or whose parameters it does not know.
 */
internal class SnippetCheck(private val formsOf: (String) -> List<List<String>>?) {
    /** What is wrong with [code]: each argument given by a name that no form of what it is given to has. */
    fun problemsIn(code: String): List<String> = findingsIn(code).map { it.second }

    /** What is wrong with [code], as [problemsIn] says it, each with the index in [code] of the call it is in. */
    fun findingsIn(code: String): List<Pair<Int, String>> {
        val source = KotlinSource("", code)
        val masked = source.code
        return CALL.findAll(masked).flatMap { call ->
            val name = call.groupValues[1]
            val callee = calleeOf(masked, call.range.first, name)
            val forms = formsOf(callee) ?: return@flatMap emptyList()
            val open = call.range.last
            val close = source.closing(open)
            if (close < 0) return@flatMap listOf(call.range.first to "`$name(` is never closed")
            argumentsOf(masked, open + 1, close)
                .mapNotNull { NAMED.find(it)?.groupValues?.get(1) }
                .filter { argument -> forms.none { argument in it } }
                .map { argument ->
                    val given = callee.removePrefix(".")
                    call.range.first to
                        "`$argument` is given to $given, and no form of $given has a parameter of that name"
                }
        }.toList()
    }

    /**
     * What the call of [name] at [start] names: the name alone where no dot stands before it, the type and the name
     * where a type's name does, `Rules.minLength`, and the name after a dot where anything else does.
     */
    private fun calleeOf(
        code: String,
        start: Int,
        name: String
    ): String {
        var index = start - 1
        while (index >= 0 && code[index].isWhitespace()) index--
        if (index < 0 || code[index] != '.') return name
        val before = BEFORE_DOT.find(code.substring(0, index))
        val owner = before?.groupValues?.get(1)
        return if (owner != null && owner.first().isUpperCase()) "$owner.$name" else ".$name"
    }

    /** The arguments of [code] from [from] to [to], as commas outside every bracket part them. */
    private fun argumentsOf(
        code: String,
        from: Int,
        to: Int
    ): List<String> {
        val arguments = mutableListOf<String>()
        var depth = 0
        var start = from
        for (index in from until to) {
            when (code[index]) {
                '(', '[', '{' -> depth++

                ')', ']', '}' -> depth--

                ',' -> if (depth == 0) {
                    arguments += code.substring(start, index)
                    start = index + 1
                }
            }
        }
        arguments += code.substring(start, to)
        return arguments.filter { it.isNotBlank() }
    }

    private companion object {
        /** A call by its name, past the types it may be given between angle brackets. */
        val CALL = Regex("""(?<![\w$])([A-Za-z_]\w*)\s*(?:<[^()]*>)?\s*\(""")

        /** The name that stands right before a dot, and no dot before it: a type's, where it starts in capitals. */
        val BEFORE_DOT = Regex("""(?<![\w.$])([A-Za-z_]\w*)\s*$""")

        /** An argument given by its name: the name, then a single `=`. */
        val NAMED = Regex("""^\s*([A-Za-z_]\w*)\s*=(?!=)""")
    }
}
