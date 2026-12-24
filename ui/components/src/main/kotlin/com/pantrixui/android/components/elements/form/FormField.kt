package com.pantrixui.android.components.elements.form

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester

/**
 * One field in a form: its value, its rules, and whether it is currently in error.
 *
 * [id] doubles as the component's automation tag, so a form-bound component needs no `tagKey` —
 * the field already carries a stable, locale-independent name.
 *
 * `@Stable` for the same reason as [FormState]: [value], [error] and [touched] are snapshot
 * state, and `isAttached` is bookkeeping that composition never reads.
 *
 * @property id The field's name in its form, and the automation tag of the component bound to it.
 * @param initial The value the field starts with, and the one [FormState.reset] puts back.
 * @param rules What the value is checked against, in order: the first to fail gives the [error]. They are the ones of
 *   the latest composition of the [FormState.field] that declared the field.
 */
@Stable
public class FormField<T> internal constructor(
    public val id: String,
    private val initial: T,
    rules: List<Rule<T>>
) {
    /**
     * What the value is checked against now: the rules of the latest composition, whose messages a screen may build
     * from the theme's language.
     */
    private var rules: List<Rule<T>> = rules

    /** What the field holds now: its first value until the user gives another, and that value again after a reset. */
    public var value: T by mutableStateOf(initial)
        internal set

    /**
     * The message to show, or null.
     *
     * Stays null until the field has been [touched] or the form has been submitted. Showing
     * "Required" the instant a form opens tells the user they have done something wrong before
     * they have done anything at all.
     */
    public var error: String? by mutableStateOf(null)
        private set

    /** True once the user has interacted with this field. */
    public var touched: Boolean by mutableStateOf(false)
        internal set

    /**
     * What the field is focused by: the component bound to it attaches it, and a submit that finds the field in error
     * moves the focus there.
     */
    public val focusRequester: FocusRequester = FocusRequester()

    /**
     * True while the [FormState.field] call that declared this field is composed. Guards [FormState.focusFirstError],
     * and tells [FormState] a field that has left the screen from one still on it.
     */
    internal var isAttached: Boolean = false

    /** Where the component bound to the field stands, while one is on the screen: what a submit brings into view. */
    internal var place: BoundFieldNode? = null

    /**
     * A rule the component bound to the field brings of its own, checked after [rules]: a text area's limit, which
     * its text may pass while it is typed and a submit may not. Null where the component brings none.
     */
    internal var componentRule: Rule<T>? = null

    /**
     * Called by components on change. Re-validates only once the field has been touched.
     *
     * @param newValue the value the user has given the field.
     */
    public fun onValueChange(newValue: T) {
        value = newValue
        if (touched) {
            validate()
        }
    }

    /** Called by components on blur. Marks touched and validates, which is the usual moment to show an error. */
    public fun onFocusLost() {
        touched = true
        validate()
    }

    /**
     * Takes the rules of a new composition. A message already shown is written again in their words, as after a change
     * of language, and a field that shows none stays as it is: the user has not earned one yet.
     */
    internal fun takeRules(rules: List<Rule<T>>) {
        this.rules = rules
        if (error != null) validate()
    }

    /** Runs every rule and publishes the first failure. Returns true when the field is valid. */
    public fun validate(): Boolean {
        error = rules.firstNotNullOfOrNull { it.check(value) } ?: componentRule?.check(value)
        return error == null
    }

    /** Whether the field would pass, without publishing an error the user has not earned yet. */
    public fun isValid(): Boolean = rules.all { it.check(value) == null } && componentRule?.check(value) == null

    /**
     * Puts the field back as it was before the user touched it: [newValue] as its value, and no error.
     *
     * @param newValue the value the field holds from now on.
     */
    public fun reset(newValue: T) {
        value = newValue
        touched = false
        error = null
    }

    /** [reset] to the value the field started with. */
    internal fun reset() {
        reset(initial)
    }
}
