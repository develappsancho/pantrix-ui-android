package com.pantrixui.android.plugins.democatalog

/**
 * What a component's `@PantrixComponent` says in words: its description, and the keywords a search finds it by. A
 * reader in the other language reads both in its own, and they are translated as the library's documentation is
 * ([Translations]): the description as one entry of its source's file, and the keywords as another, on one line with
 * a comma between them, so that the other language's list may hold more words than the English, or fewer.
 *
 * @property description what the component is for.
 * @property keywords the words someone looking for it would use that its name does not say.
 */
internal class ComponentWords(
    val description: String,
    val keywords: List<String>
) {
    /** The keywords as one entry of a file of translations: `toast, notification, undo`. */
    val keywordLine: String get() = keywords.joinToString(KEYWORD_GAP)

    companion object {
        /** The annotation a component's primary overload carries. */
        const val ANNOTATION = "PantrixComponent"

        private const val KEYWORD_GAP = ", "

        /** What the `@PantrixComponent` of [declaration] says, or null for a declaration that carries none. */
        fun of(declaration: Declaration): ComponentWords? {
            val annotation = declaration.annotation(ANNOTATION) ?: return null
            val arguments = AnnotationArguments.read(annotation.arguments)
            return ComponentWords(
                description = arguments.string("description", 2).orEmpty(),
                keywords = arguments.strings("keywords", 3)
            )
        }

        /** The keywords a translation of [keywordLine] holds, in its order. */
        fun keywordsOf(line: String): List<String> = line.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    }
}
