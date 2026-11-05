package com.pantrixui.android.components

import com.pantrixui.android.components.elements.form.Rules
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The rules nearly every form needs: each returns its message for a value it rejects, and null for one it accepts. */
@RunWith(RobolectricTestRunner::class)
class RulesTest {
    @Test
    fun not_blank_rejects_empty_and_whitespace_only_text() {
        val rule = Rules.notBlank("Required")
        assertEquals("Required", rule.check(""))
        assertEquals("Required", rule.check("   "))
        assertNull(rule.check("Ada"))
    }

    @Test
    fun required_rejects_nothing_chosen() {
        val rule = Rules.required<Int>("Pick one")
        assertEquals("Pick one", rule.check(null))
        assertNull(rule.check(3))
    }

    @Test
    fun must_be_true_rejects_an_unticked_box() {
        val rule = Rules.mustBeTrue("Accept the terms")
        assertEquals("Accept the terms", rule.check(false))
        assertNull(rule.check(true))
    }

    @Test
    fun min_length_does_not_count_leading_and_trailing_whitespace() {
        val rule = Rules.minLength(3, "Too short")
        assertEquals("Too short", rule.check(" ab "))
        assertNull(rule.check("abc"))
    }

    @Test
    fun max_length_counts_whitespace_too() {
        val rule = Rules.maxLength(3, "Too long")
        assertNull(rule.check("ab "))
        assertEquals("Too long", rule.check(" abc"))
    }

    @Test
    fun matches_needs_the_whole_value_to_match() {
        val rule = Rules.matches(Regex("[0-9]{3}"), "Three digits")
        assertNull(rule.check("123"))
        assertEquals("Three digits", rule.check("1234"))
        assertEquals("Three digits", rule.check("12a"))
    }

    @Test
    fun satisfies_takes_any_condition() {
        val rule = Rules.satisfies<String>("Passwords do not match") { it == "secret" }
        assertNull(rule.check("secret"))
        assertEquals("Passwords do not match", rule.check("other"))
    }
}
