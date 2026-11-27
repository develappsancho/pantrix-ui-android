package com.pantrixui.android.plugins.ai

/**
 * The forms of what code calls of the library, by how the code names it, as [SnippetCheck] asks for them: the
 * parameters of each form, by their names. A component's short examples and a skill's code are read against them.
 *
 * @param declarations the library's top-level declarations.
 */
internal class LibraryForms(declarations: List<AiDeclaration>) {
    /** The library's functions and classes, by their names. */
    private val called: Map<String, List<AiDeclaration>> = declarations
        .filter { it.receiver == null && it.kind in CALLED }
        .groupBy { it.name }

    /** The library's types, by their names. */
    private val types: Map<String, AiDeclaration> = declarations
        .filter { it.receiver == null && it.kind in TYPES }
        .groupBy { it.name }
        .mapValues { (_, named) -> named.first() }

    /** The library's extension functions, by their names. */
    private val extensions: Map<String, List<AiDeclaration>> = declarations
        .filter { it.receiver != null && it.kind == FUNCTION }
        .groupBy { it.name }

    /**
     * The parameters of each form of what [callee] names, by their names: `PantrixButton` a function's or a class's
     * constructors', `Rules.minLength` a member's of a type, `.field` an extension's. Null for what the library does
     * not declare, or does not say the parameters of.
     */
    fun of(callee: String): List<List<String>>? {
        val forms = when {
            callee.startsWith(".") -> {
                extensions[callee.drop(1)].orEmpty().map { it.parameterNames() }
            }

            '.' in callee -> {
                val type = types[callee.substringBefore('.')] ?: return null
                (type.members + type.companion)
                    .filter { it.name == callee.substringAfter('.') && it.kind == FUNCTION }
                    .map { it.parameterNames() }
            }

            else -> {
                called[callee].orEmpty().flatMap { declaration ->
                    listOf(declaration.parameterNames()) +
                        declaration.constructors.map { constructor -> constructor.parameters.map { it.name } }
                }
            }
        }
        return forms.ifEmpty { null }
    }

    private fun AiDeclaration.parameterNames(): List<String> = parameters.map { it.name }

    private companion object {
        const val FUNCTION = "function"
        val CALLED = setOf(FUNCTION, "class")
        val TYPES = setOf("class", "interface", "object", "enum", "annotation")
    }
}
