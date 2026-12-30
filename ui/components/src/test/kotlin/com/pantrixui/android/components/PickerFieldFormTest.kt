package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.components.date.datefilledtextfield.PantrixDateFilledTextField
import com.pantrixui.android.components.date.datetextfield.PantrixDateTextField
import com.pantrixui.android.components.date.timefilledtextfield.PantrixTimeFilledTextField
import com.pantrixui.android.components.date.timetextfield.PantrixTimeTextField
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rule
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a date or a time field in a form holds is what the form goes by: digits that make no value the field takes are
 * no empty field, and a form is not sent past them, though the field's value is null and may be null.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PickerFieldFormTest {
    private lateinit var form: FormState
    private lateinit var end: FormField<PantrixDate?>
    private lateinit var scope: CoroutineScope
    private val elsewhere = FocusRequester()
    private var sent = 0

    @Test
    fun a_form_is_not_sent_past_half_a_date_that_may_be_left_out() = runComposeUiTest {
        showTheEnd()
        assertEquals(true, form.isValid, "a date that may be left out is left out")
        node().performTextInput("2026")
        waitForIdle()
        assertEquals(false, form.isValid, "half a date")
        submit()
        assertEquals(0, sent)
        assertEquals("Enter the date as YYYY-MM-DD", error())
        node().assertIsFocused()

        node().performTextReplacement("")
        waitForIdle()
        assertEquals(null, error(), "nothing typed is nothing wrong")
        submit()
        assertEquals(1 to null, sent to end.value)
    }

    @Test
    fun a_day_the_field_does_not_take_holds_the_form_as_well() = runComposeUiTest {
        showTheEnd(maxDate = PantrixDate(2026, 12, 31))
        for ((typed, said) in listOf("20260231" to "There is no such day", "20270101" to OUTSIDE)) {
            node().performTextReplacement(typed)
            submit()
            assertEquals(0 to said, sent to error())
        }
        node().performTextReplacement("20261224")
        submit()
        assertEquals(1 to PantrixDate(2026, 12, 24), sent to end.value)
        assertEquals(null, error())
    }

    /** The message waits for the user to leave, in a field left before too: no part is wrong as it is typed. */
    @Test
    fun a_field_that_was_left_says_nothing_of_a_part_until_it_is_left_again() = runComposeUiTest {
        showTheEnd()
        node().performTextInput("20261224")
        leave()
        assertEquals(null, error())
        node().requestFocus()
        node().performTextReplacement("202612")
        waitForIdle()
        assertEquals(null, error(), "being typed")
        leave()
        assertEquals("Enter the date as YYYY-MM-DD", error())
        node().requestFocus()
        node().performTextInput("2")
        waitForIdle()
        assertEquals(null, error(), "typed on")
    }

    @Test
    fun a_reset_takes_what_was_typed_away() = runComposeUiTest {
        showTheEnd()
        node().performTextInput("2026")
        submit()
        runOnIdle { form.reset() }
        waitForIdle()
        assertEquals("" to null, typed() to error())
        assertEquals(true, form.isValid)
    }

    /** The form's own rule is asked first, and it says its own words of a date that has to be there. */
    @Test
    fun the_form_s_own_rule_comes_first() = runComposeUiTest {
        showTheEnd(rules = arrayOf(Rules.required("An end is needed")))
        node().performTextInput("2026")
        submit()
        assertEquals(0 to "An end is needed", sent to error())
    }

    /** What the field takes may change while it holds a day: a day it no longer takes holds the form from then on. */
    @Test
    fun a_day_out_of_new_bounds_holds_the_form() = runComposeUiTest {
        var last by mutableStateOf<PantrixDate?>(null)
        show { EndField(maxDate = last) }
        node().performTextInput("20270101")
        waitForIdle()
        assertEquals(true, form.isValid)
        last = PantrixDate(2026, 12, 31)
        waitForIdle()
        assertEquals(false, form.isValid)
    }

    /** A day the user cannot change holds nothing: the form could not be sent at all. */
    @Test
    fun a_field_that_is_not_enabled_holds_no_form() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        show {
            end = form.field("end", initial = PantrixDate(2027, 1, 1))
            PantrixDateTextField(field = end, enabled = enabled, maxDate = PantrixDate(2026, 12, 31))
        }
        assertEquals(false, form.isValid)
        submit()
        assertEquals(OUTSIDE, end.error)
        enabled = false
        waitForIdle()
        assertEquals(true to null, form.isValid to end.error, "its error goes with its rule")
        submit()
        assertEquals(1, sent)
    }

    /** A field that has left the screen takes what it knew with it: the form is not held by digits nobody sees. */
    @Test
    fun a_field_off_the_screen_holds_no_form() = runComposeUiTest {
        var shown by mutableStateOf(true)
        show {
            end = form.field("end", initial = null)
            if (shown) PantrixDateTextField(field = end, format = DateFieldFormat.Iso)
        }
        node().performTextInput("2026")
        waitForIdle()
        assertEquals(false, form.isValid)
        shown = false
        waitForIdle()
        assertEquals(true, form.isValid)
    }

    @Test
    fun the_four_fields_hold_a_form_the_same() = runComposeUiTest {
        show {
            PantrixDateTextField(field = form.field<PantrixDate?>("a", initial = null))
            PantrixDateFilledTextField(field = form.field<PantrixDate?>("b", initial = null))
            PantrixTimeTextField(field = form.field<PantrixTime?>("c", initial = null))
            PantrixTimeFilledTextField(field = form.field<PantrixTime?>("d", initial = null))
        }
        listOf("DateTextField_a", "DateFilledTextField_b", "TimeTextField_c", "TimeFilledTextField_d").forEach { tag ->
            onNodeWithTag(tag).performTextInput("1")
            waitForIdle()
            assertEquals(false, form.isValid, tag)
            submit()
            assertEquals(true, error(tag) != null, "$tag says what is wrong")
            onNodeWithTag(tag).performTextReplacement("")
            waitForIdle()
            assertEquals(true to null, form.isValid to error(tag), tag)
        }
        assertEquals(0, sent)
    }

    private fun ComposeUiTest.showTheEnd(
        maxDate: PantrixDate? = null,
        rules: Array<Rule<PantrixDate?>> = emptyArray()
    ) = show { EndField(maxDate, rules) }

    @Composable
    private fun EndField(
        maxDate: PantrixDate?,
        rules: Array<Rule<PantrixDate?>> = emptyArray()
    ) {
        end = form.field("end", initial = null, *rules)
        PantrixDateTextField(field = end, form = form, label = "End", format = DateFieldFormat.Iso, maxDate = maxDate)
    }

    private fun ComposeUiTest.show(fields: @Composable () -> Unit) {
        setContent {
            TestTheme {
                scope = rememberCoroutineScope()
                form = rememberFormState()
                Column {
                    fields()
                    PantrixDateTextField(
                        value = null,
                        onValueChange = {},
                        modifier = Modifier.focusRequester(elsewhere)
                    )
                }
            }
        }
        waitForIdle()
    }

    private fun ComposeUiTest.submit() {
        runOnIdle { scope.launch { form.submit { sent++ } } }
        waitForIdle()
    }

    private fun ComposeUiTest.leave() {
        runOnIdle { elsewhere.requestFocus() }
        waitForIdle()
    }

    private fun ComposeUiTest.node() = onNodeWithTag("DateTextField_end")

    private fun ComposeUiTest.error(tag: String = "DateTextField_end"): String? =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Error)

    private fun ComposeUiTest.typed(): String =
        node().fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    private companion object {
        const val OUTSIDE = "Choose Dec 31, 2026 or an earlier day"
    }
}
