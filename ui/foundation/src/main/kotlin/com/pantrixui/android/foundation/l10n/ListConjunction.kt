package com.pantrixui.android.foundation.l10n

/**
 * How [PantrixStrings.list] joins the last name of a list to those before it: whether the sentence means all of the
 * names or one of them.
 */
public enum class ListConjunction {
    /** All of the names: `a, b, and c` in English, `a, b ve c` in Turkish. */
    And,

    /** One of the names: `a, b, or c` in English, `a, b veya c` in Turkish. */
    Or
}
