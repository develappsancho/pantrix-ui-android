package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A form validates the fields on screen: after [FormState.reset], and after a field leaves the screen and comes back.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FormStateTest {
    @Test
    fun a_reset_form_puts_its_fields_back_and_still_validates_them() = runComposeUiTest {
        lateinit var form: FormState
        lateinit var name: FormField<String>
        setContent {
            form = rememberFormState()
            name = form.field("name", "", Rules.notBlank(REQUIRED))
        }
        name.onValueChange("Ada")
        name.onFocusLost()

        form.reset()

        assertEquals("", name.value)
        assertFalse(name.touched)
        assertNull(name.error)
        assertFalse(form.validateAll())
        assertEquals(REQUIRED, name.error)
    }

    /**
     * A field takes its rules at each composition: the message it shows is written again in the new words, as after a
     * change of language, and its value and its touch are kept. One that shows none stays without.
     */
    @Test
    fun a_field_s_message_follows_the_words_its_rules_are_given_now() = runComposeUiTest {
        var message by mutableStateOf(REQUIRED)
        lateinit var name: FormField<String>
        lateinit var city: FormField<String>
        setContent {
            val form = rememberFormState()
            name = form.field("name", "", Rules.notBlank(message))
            city = form.field("city", "", Rules.notBlank(message))
        }
        name.onFocusLost()
        assertEquals(REQUIRED, name.error)

        message = ZORUNLU
        waitForIdle()

        assertEquals(ZORUNLU, name.error)
        assertTrue(name.touched)
        assertNull(city.error, "a field the user has not touched earns no message")
        assertEquals(
            ZORUNLU,
            city.let {
                it.validate()
                it.error
            }
        )
    }

    @Test
    fun a_field_that_comes_back_is_the_one_validated() = runComposeUiTest {
        lateinit var form: FormState
        var shown by mutableStateOf(true)
        var name: FormField<String>? = null
        setContent {
            form = rememberFormState()
            if (shown) {
                name = form.field("name", "", Rules.notBlank(REQUIRED))
            }
        }
        name?.onValueChange("Ada")

        shown = false
        waitForIdle()
        shown = true
        waitForIdle()

        // The field on screen now is a new one, still empty; the one that held "Ada" left with the screen.
        assertSame<FormField<*>?>(name, form.fields.single())
        assertFalse(form.validateAll())
    }

    @Test
    fun a_reset_form_forgets_the_fields_that_left_the_screen() = runComposeUiTest {
        lateinit var form: FormState
        var shown by mutableStateOf(true)
        setContent {
            form = rememberFormState()
            if (shown) {
                form.field("name", "", Rules.notBlank(REQUIRED))
            }
        }
        shown = false
        waitForIdle()

        form.reset()

        assertTrue(form.fields.isEmpty())
        assertTrue(form.validateAll())
    }

    private companion object {
        const val REQUIRED = "Required"
        const val ZORUNLU = "Zorunlu"
    }
}
