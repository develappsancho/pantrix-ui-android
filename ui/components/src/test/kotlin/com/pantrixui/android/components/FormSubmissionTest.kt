package com.pantrixui.android.components

import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A form's submission: it validates first and runs nothing for an invalid form, owns [FormState.isSubmitting] around
 * the call, even when the call fails, and ignores a second submission while one is running.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class FormSubmissionTest {
    @Test
    fun is_valid_answers_without_touching_any_field() {
        val (form, name) = formWithName()
        assertFalse(form.isValid)
        assertFalse(name.touched)
        assertNull(name.error)
        name.onValueChange("Ada")
        assertTrue(form.isValid)
    }

    @Test
    fun with_no_error_on_screen_there_is_nothing_to_focus() {
        val (form, name) = formWithName()
        assertFalse(form.focusFirstError(), "focused a field that has no error yet")
        form.validateAll()
        assertEquals(REQUIRED, name.error)
        assertFalse(form.focusFirstError(), "focused a field that is not on screen")
    }

    @Test
    fun an_invalid_form_runs_nothing_and_shows_its_errors() = runTest {
        val (form, name) = formWithName()
        var runs = 0
        form.submit { runs++ }
        assertEquals(0, runs)
        assertTrue(name.touched)
        assertEquals(REQUIRED, name.error)
        assertFalse(form.isSubmitting)
    }

    @Test
    fun a_valid_form_is_submitting_while_the_call_runs() = runTest {
        val (form, name) = formWithName()
        name.onValueChange("Ada")
        val release = CompletableDeferred<Unit>()
        val submission = launch { form.submit { release.await() } }
        runCurrent()
        assertTrue(form.isSubmitting)
        release.complete(Unit)
        submission.join()
        assertFalse(form.isSubmitting)
    }

    @Test
    fun a_second_submission_while_one_runs_is_ignored() = runTest {
        val form = FormState()
        val release = CompletableDeferred<Unit>()
        var runs = 0
        val first = launch {
            form.submit {
                runs++
                release.await()
            }
        }
        runCurrent()
        form.submit { runs++ }
        release.complete(Unit)
        first.join()
        assertEquals(1, runs)
    }

    @Test
    fun a_failing_call_does_not_leave_the_form_submitting() = runTest {
        val form = FormState()
        val result = runCatching { form.submit { error("The server said no") } }
        assertTrue(result.isFailure)
        assertFalse(form.isSubmitting)
    }

    @Test
    fun enter_with_no_submit_action_does_nothing() {
        FormState().requestSubmit()
    }

    /** A form holding one required field, registered as its `field` call would, but not on screen. */
    private fun formWithName(): Pair<FormState, FormField<String>> {
        val form = FormState()
        val name = FormField(id = "name", initial = "", rules = listOf(Rules.notBlank(REQUIRED)))
        form.register(name)
        return form to name
    }

    private companion object {
        const val REQUIRED = "Required"
    }
}
