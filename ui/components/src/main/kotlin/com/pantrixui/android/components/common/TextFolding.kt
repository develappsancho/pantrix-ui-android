package com.pantrixui.android.components.common

/**
 * This text as a search compares it, a letter for a letter, so that what is found in it is found at the same places
 * in the text as written: each letter in its small form, the dotted and the dotless I as [language] has them.
 */
internal fun String.folded(language: String): String {
    val turkic = language == "tr" || language == "az"
    return buildString(length) { this@folded.forEach { append(it.folded(turkic)) } }
}

/** This letter as a search compares it: its small form, the dotless I's in a Turkic language. */
internal fun Char.folded(turkic: Boolean): Char = when {
    this == 'I' && turkic -> 'ı'
    this == 'İ' -> 'i'
    else -> lowercaseChar()
}
