package com.pantrixui.android.components.elements.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * A form's fields and its submission lifecycle.
 *
 * Holds three things components would otherwise each reinvent, differently: which field to focus
 * when validation fails, whether a submission is in flight, and what Enter does.
 *
 * `@Stable` is a claim the compiler cannot prove but the class honours: everything a composable
 * reads is snapshot state, and the one plain field — the submit handler — is never read during
 * composition. Without it the compiler reports the class unstable, and every component that takes a
 * `form` would be composed again with nothing changed.
 */
@Stable
public class FormState internal constructor() {
    private val registeredFields: SnapshotStateList<FormField<*>> = mutableStateListOf()

    /** The form's fields, in the order they were declared: the first one in error takes the focus on a submit. */
    public val fields: List<FormField<*>> get() = registeredFields

    /**
     * True while [submit] is running.
     *
     * `PantrixButton(form = ...)` reads this for its loading state, so a form cannot be submitted
     * twice by an impatient second tap — the disabled state comes from the same source of truth
     * as the spinner rather than from a separate flag someone has to remember to set.
     */
    public var isSubmitting: Boolean by mutableStateOf(false)
        private set

    /** Whether every field currently passes, without marking anything touched. */
    public val isValid: Boolean get() = registeredFields.all { it.isValid() }

    private var submitHandler: (() -> Unit)? = null

    internal fun register(field: FormField<*>) {
        val index = registeredFields.indexOfFirst { it.id == field.id }
        if (index == -1) {
            registeredFields += field
        } else if (!registeredFields[index].isAttached) {
            // The same field composed again: it left the screen and came back as a new instance. The new one takes
            // the old one's place, so the fields keep the order they first appeared in.
            registeredFields[index] = field
        }
    }

    /**
     * Validates everything and marks every field touched, so errors become visible.
     *
     * Touching on submit is what makes "press submit on an empty form" show all the errors at
     * once rather than one per attempt.
     *
     * A field that has left the screen is validated too, with the value it had, until [reset] forgets it: the fields of
     * a step that went before count. One that is in error there cannot take the focus.
     */
    public fun validateAll(): Boolean {
        var allValid = true
        registeredFields.forEach { field ->
            field.touched = true
            if (!field.validate()) {
                allValid = false
            }
        }
        return allValid
    }

    /**
     * Moves focus to the first field in error and brings it into view. Returns false when there is nothing to focus.
     *
     * Scrolling a long form to the problem is the difference between a fixable error and a user
     * staring at a submit button that does nothing. A control that takes no focus where the app is used by touch, a
     * select or a check box, is brought into view all the same. Skips fields whose component is not currently
     * composed — requesting focus on a detached FocusRequester throws.
     */
    public fun focusFirstError(): Boolean {
        val target = registeredFields.firstOrNull { it.error != null && it.isAttached }
            ?: return false
        target.focusRequester.requestFocus()
        target.place?.show()
        return true
    }

    /**
     * Validates, then runs [block] if everything passed.
     *
     * Owns [isSubmitting] around the call so the flag cannot be left stuck on by an early return
     * or an exception — the single most common bug in hand-written form submission.
     */
    public suspend fun submit(block: suspend () -> Unit) {
        if (isSubmitting) return
        if (!validateAll()) {
            focusFirstError()
            return
        }
        isSubmitting = true
        try {
            block()
        } finally {
            isSubmitting = false
        }
    }

    /**
     * Starts the form over. Every field on screen goes back to its initial value, untouched and without an error, and
     * is still validated. Fields that have left the screen are forgotten; one that comes back registers again.
     */
    public fun reset() {
        registeredFields.retainAll { it.isAttached }
        registeredFields.forEach { it.reset() }
    }

    internal fun setSubmitHandler(handler: (() -> Unit)?) {
        submitHandler = handler
    }

    /** Invoked when a field reports that Enter was pressed. */
    public fun requestSubmit() {
        submitHandler?.invoke()
    }
}

/** A [FormState] kept across recompositions; it is not saved state. Declare its fields with [field]. */
@Composable
public fun rememberFormState(): FormState = remember { FormState() }

/**
 * Declares a field.
 *
 * Remembered by [id], so the value survives recomposition but a genuinely different field — a
 * different row of a dynamic list — gets its own state. Its [rules] are taken again at each composition, its value and
 * whether it was touched kept: a message a screen builds from the theme's language follows the language, and one the
 * field shows is written again in the new words.
 *
 * @param id the field's name in the form, and the automation tag of the component bound to it.
 * @param initial the value the field starts with, and goes back to when it is reset.
 * @param rules the rules the value is checked against, in their order: the first one that fails gives the field's
 *   message.
 */
@Composable
public fun <T> FormState.field(
    id: String,
    initial: T,
    vararg rules: Rule<T>
): FormField<T> {
    val field = remember(id) { FormField(id, initial, rules.toList()) }
    val current = rules.toList()
    SideEffect { field.takeRules(current) }
    DisposableEffect(field) {
        field.isAttached = true
        register(field)
        onDispose { field.isAttached = false }
    }
    return field
}

/**
 * Points Enter at a submit action.
 *
 * The last registration wins, which matches what a user expects on a form with both "Save" and
 * "Save and add another": Enter triggers the primary action, and the primary action is the one
 * declared last in the footer.
 *
 * @param onSubmit what Enter in a field of the form does: the form's primary action.
 */
@Composable
public fun FormState.RegisterSubmit(onSubmit: () -> Unit) {
    DisposableEffect(this, onSubmit) {
        setSubmitHandler(onSubmit)
        onDispose { setSubmitHandler(null) }
    }
}
