package com.pantrixui.android.components

import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.Rule
import com.pantrixui.android.components.elements.form.Rules
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * One field: it shows no error before the user has left it, checks every change after, gives the first failing rule's
 * message, and goes back to untouched on a reset.
 */
@RunWith(RobolectricTestRunner::class)
class FormFieldTest {
    @Test
    fun a_field_shows_no_error_before_it_is_touched() {
        val field = nameField()
        field.onValueChange("  ")
        assertEquals("  ", field.value)
        assertFalse(field.touched)
        assertNull(field.error)
    }

    @Test
    fun leaving_a_field_touches_it_and_shows_its_error() {
        val field = nameField()
        field.onFocusLost()
        assertTrue(field.touched)
        assertEquals(REQUIRED, field.error)
    }

    @Test
    fun once_touched_every_change_is_checked() {
        val field = nameField()
        field.onFocusLost()
        field.onValueChange("Ada")
        assertNull(field.error)
        field.onValueChange("")
        assertEquals(REQUIRED, field.error)
    }

    @Test
    fun the_first_rule_that_fails_gives_the_error() {
        val field = nameField(Rules.notBlank(REQUIRED), Rules.minLength(3, TOO_SHORT))
        field.onValueChange("ab")
        assertFalse(field.validate())
        assertEquals(TOO_SHORT, field.error)
        field.onValueChange("")
        field.validate()
        assertEquals(REQUIRED, field.error)
    }

    @Test
    fun is_valid_answers_without_showing_an_error() {
        val field = nameField()
        assertFalse(field.isValid())
        assertNull(field.error)
        field.onValueChange("Ada")
        assertTrue(field.isValid())
    }

    @Test
    fun a_reset_puts_the_field_back_untouched_with_the_value_given() {
        val field = nameField()
        field.onFocusLost()
        field.reset("Ada")
        assertEquals("Ada", field.value)
        assertFalse(field.touched)
        assertNull(field.error)
    }

    private fun nameField(vararg rules: Rule<String> = arrayOf(Rules.notBlank(REQUIRED))): FormField<String> =
        FormField(id = "name", initial = "", rules = rules.toList())

    private companion object {
        const val REQUIRED = "Required"
        const val TOO_SHORT = "Too short"
    }
}
