package com.pantrixui.android.foundation.l10n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The order of a language's texts: what Kotlin's own comparison of two texts does not give, since it goes by the
 * numbers Unicode gives the letters. `java.text.Collator` gives it, which on a device is ICU's; the tests run it on
 * the host's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextOrderTest {
    /**
     * Turkish has `ç` after `c`, `ı` before `i`, `ö` after `o` and `ş` after `s`. Kotlin's own order puts every
     * capital first and each of those letters after `z`.
     */
    @Test
    fun turkish_texts_are_in_the_order_of_the_turkish_alphabet() {
        val words = listOf("zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam")
        val alphabet = listOf("cam", "Çay", "çilek", "ılık", "iğne", "öğle", "şeker", "zeytin")
        assertEquals(alphabet, words.sortedWith(PantrixLocale.Turkish.textOrder()))
        assertEquals(alphabet, words.reversed().sortedWith(PantrixLocale.Turkish.textOrder()), "whatever they came in")
        // What the order is there for: by the letters' numbers alone the same words stand otherwise.
        assertEquals(listOf("cam", "iğne", "zeytin", "Çay", "çilek", "öğle", "ılık", "şeker"), words.sorted())
    }

    /** Each letter of the Turkish alphabet stands before the next, and the letters English lacks among them. */
    @Test
    fun every_letter_of_the_turkish_alphabet_stands_before_the_next() {
        val order = PantrixLocale.Turkish.textOrder()
        val letters = "abcçdefgğhıijklmnoöprsştuüvyz".map { it.toString() }
        letters.zipWithNext().forEach { (first, next) ->
            assertTrue(order.compare(first, next) < 0, "$first before $next")
            assertTrue(order.compare(next, first) > 0, "$next after $first")
        }
        assertEquals(letters, letters.shuffled().sortedWith(order))
    }

    /** A capital and its small letter are one letter to the order: the words stand together, as they came in. */
    @Test
    fun letters_that_differ_only_in_case_are_held_equal() {
        val order = PantrixLocale.English.textOrder()
        assertEquals(0, order.compare("ada", "Ada"))
        assertEquals(0, order.compare("APPLE", "apple"))
        assertEquals(0, order.compare("", ""))
        assertEquals(listOf("apple", "Banana", "cherry"), listOf("cherry", "Banana", "apple").sortedWith(order))
        // A sort that keeps equal things as they were leaves the two spellings in the order they came in.
        assertEquals(listOf("Ada", "ada", "Bob"), listOf("Bob", "Ada", "ada").sortedWith(order))
        assertEquals(listOf("ada", "Ada", "Bob"), listOf("Bob", "ada", "Ada").sortedWith(order))
        assertEquals(0, PantrixLocale.Turkish.textOrder().compare("Çay", "çay"))
    }

    /** A letter with an accent is told from the letter without, and stands after it. */
    @Test
    fun a_letter_with_an_accent_stands_after_the_one_without() {
        val order = PantrixLocale.English.textOrder()
        assertTrue(order.compare("resume", "résumé") < 0, "the plain word first")
        assertTrue(order.compare("résumé", "resume") > 0)
        assertEquals(listOf("cafe", "café", "cage"), listOf("cage", "café", "cafe").sortedWith(order))
    }

    /** A shorter text stands before a longer one that starts with it, and an empty one before every other. */
    @Test
    fun a_text_stands_before_a_longer_one_that_starts_with_it() {
        val order = PantrixLocale.English.textOrder()
        assertTrue(order.compare("an", "ant") < 0)
        assertTrue(order.compare("", "a") < 0)
        assertTrue(order.compare("a", "") > 0)
    }

    /** A language the system has no rules for is ordered all the same: nothing is thrown at a sort. */
    @Test
    fun a_tag_nothing_is_known_of_still_gives_an_order() {
        listOf("zz", "x-nothing", "tr-TR", "en-GB").forEach { tag ->
            val order = PantrixLocale.forLanguageTag(tag).textOrder()
            assertEquals(listOf("a", "b", "c"), listOf("c", "a", "b").sortedWith(order), "in $tag")
            assertEquals(0, order.compare("a", "a"), "in $tag")
        }
    }

    /** In a composition the order is the theme's language's, kept while the language is the same. */
    @Test
    fun the_theme_s_order_is_kept_while_the_language_is_the_same() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.Turkish)
        var turn by mutableStateOf(0)
        val orders = mutableListOf<Comparator<String>>()
        setContent {
            PantrixTheme(locale = locale) {
                // Read, so that a change of it composes this again.
                check(turn >= 0)
                orders += rememberTextOrder()
            }
        }
        val words = listOf("iğne", "ılık")
        assertEquals(listOf("ılık", "iğne"), words.sortedWith(orders.last()), "the theme is Turkish")
        turn++
        waitForIdle()
        assertEquals(2, orders.size, "it was composed again")
        assertSame(orders.first(), orders.last(), "the order was made again for the same language")
        locale = PantrixLocale.English
        waitForIdle()
        assertNotEquals(orders.first(), orders.last(), "another language, another order")
    }
}
