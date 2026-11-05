package com.pantrixui.android.foundation.l10n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.pantrixui.android.foundation.theme.PantrixTheme
import java.text.Collator
import java.util.Locale

/**
 * How two texts compare in this language: the order a reader of it looks a name up in.
 *
 * ```
 * names.sortedWith(PantrixLocale.Turkish.textOrder()) // cam, Çay, çilek, ılık, iğne, şeker, zeytin
 * names.sorted()                                      // cam, iğne, zeytin, Çay, çilek, ılık, şeker
 * ```
 *
 * Kotlin compares two texts by the numbers Unicode gives their letters. That is the alphabet of no language: every
 * capital comes before every small letter, and `ç`, `ö` and `ş` come after `z`. This is `java.text.Collator` in its
 * place, which on Android is ICU's under another name, with the rules of every language the system knows.
 *
 * Letters that differ only in case are held equal, so that `ada` and `Ada` stand together and a sort that keeps
 * equal things as they were, as `sortedWith` does, leaves them in the order they came in. A letter with an accent
 * is told from the one without. Digits are compared as letters are: `10` comes before `9`, and a text of numbers is
 * ordered by its numbers and not by this.
 *
 * The order is the system's, and systems do not agree on every letter of every language: a list ordered here and one
 * ordered by a server may differ at a letter or two. A list that has to be in the very order a server has it in is
 * ordered by the server.
 *
 * Keep what this returns: making one is not free, and a sort asks it thousands of times. In a composition,
 * [rememberTextOrder] keeps it.
 */
public fun PantrixLocale.textOrder(): Comparator<String> {
    // At the strength that tells an accent and not a capital.
    val collator = Collator.getInstance(Locale.forLanguageTag(languageTag))
    collator.strength = Collator.SECONDARY
    return Comparator { first, second -> collator.compare(first, second) }
}

/**
 * The [textOrder] of [locale], kept for as long as the language is the same: the theme's own language unless told.
 *
 * ```
 * val order = rememberTextOrder()
 * val sorted = remember(names, order) { names.sortedWith(order) }
 * ```
 */
@Composable
public fun rememberTextOrder(locale: PantrixLocale = PantrixTheme.locale): Comparator<String> =
    remember(locale) { locale.textOrder() }
