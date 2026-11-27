package com.pantrixui.android.plugins.democatalog

/**
 * How many components the library has: each component's primary overload carries `@PantrixComponent`, and the marks
 * in [sources] are counted. What a comment or a string says of the annotation, a KDoc that names it or an example's
 * code, is not a mark: it is read from each source's [KotlinSource.code], where both are blank.
 */
internal fun componentCountOf(sources: List<KotlinSource>): Int = sources.sumOf { MARK.findAll(it.code).count() }

/** The annotation where it marks a declaration, and not a longer name that starts with it. */
private val MARK = Regex("""@PantrixComponent\b""")
