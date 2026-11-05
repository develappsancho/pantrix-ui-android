package com.pantrixui.android.components.elements.form

/**
 * A validation rule. Returns the error message, or null when the value is acceptable.
 *
 * Rules carry their own message rather than an error code because the message has to be
 * translated by whoever wrote the form — the library cannot know that a field called `code`
 * wants "Enter the 6-digit code" rather than "Invalid input".
 */
public fun interface Rule<in T> {
    /** The error message for [value], or null when [value] is acceptable. */
    public fun check(value: T): String?
}

/** The rules that come up in nearly every form. */
public object Rules {
    /**
     * For non-null text. Rejects whitespace-only input, which `isEmpty` would let through.
     *
     * @param message what the field says while its text is blank.
     */
    public fun notBlank(message: String): Rule<String> = Rule { value -> message.takeIf { value.isBlank() } }

    /**
     * For nullable values — a select with nothing chosen, an unset date.
     *
     * @param message what the field says while nothing is chosen.
     */
    public fun <T : Any> required(message: String): Rule<T?> = Rule { value -> message.takeIf { value == null } }

    /**
     * Consent checkboxes: "accept the terms" is not satisfied by merely having a value.
     *
     * @param message what the field says while it is not ticked.
     */
    public fun mustBeTrue(message: String): Rule<Boolean> = Rule { value -> message.takeIf { !value } }

    /**
     * At least [length] characters, not counting leading and trailing whitespace.
     *
     * @param message what the field says while its text is shorter than [length].
     */
    public fun minLength(
        length: Int,
        message: String
    ): Rule<String> = Rule { value -> message.takeIf { value.trim().length < length } }

    /**
     * At most [length] characters, whitespace included.
     *
     * @param message what the field says while its text is longer than [length].
     */
    public fun maxLength(
        length: Int,
        message: String
    ): Rule<String> = Rule { value -> message.takeIf { value.length > length } }

    /**
     * The whole value matches [pattern]; matching part of it is not enough.
     *
     * @param message what the field says while its text does not match [pattern].
     */
    public fun matches(
        pattern: Regex,
        message: String
    ): Rule<String> = Rule { value -> message.takeIf { !pattern.matches(value) } }

    /**
     * Escape hatch for rules that depend on something outside the field — a password
     * confirmation, a date range, a server-side uniqueness check already performed.
     *
     * @param message what the field says while [predicate] does not accept its value.
     * @param predicate whether a value is accepted.
     */
    public fun <T> satisfies(
        message: String,
        predicate: (T) -> Boolean
    ): Rule<T> = Rule { value -> message.takeIf { !predicate(value) } }
}
