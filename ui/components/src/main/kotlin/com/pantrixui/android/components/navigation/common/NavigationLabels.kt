package com.pantrixui.android.components.navigation.common

/**
 * Which destinations of a navigation bar or a rail write their label under their icon.
 *
 * A destination that does not write its label is still named by it: a screen reader says it, and a tooltip shows it
 * while a pointer rests on the icon, while the keyboard's focus is on it and after a long press.
 */
public enum class NavigationLabels {
    /** Every destination writes its label: what a bar along the bottom and a rail do unless told otherwise. */
    Always,

    /**
     * Only the destination the app is at writes its label, which comes in as its icon moves up to make room for it.
     * Every destination keeps the room of a label, so that none of them grows and nothing beside them moves.
     */
    Selected,

    /** No destination writes its label: the icons alone. */
    Never
}
