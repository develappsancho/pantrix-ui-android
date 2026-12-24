package com.pantrixui.android.foundation.token.opacity

/**
 * How much of a colour the library's components lay over or under themselves for a state, and on a fill: what a
 * control of an app's own takes to answer a pointer and a press as Pantrix's do.
 *
 * ```
 * drawBehind { if (hovered) drawRect(content.copy(alpha = content.alpha * PantrixOpacity.Hover)) }
 * ```
 *
 * Each is a share of the colour's own alpha, from 0 to 1. They are the same in every theme: what a theme changes is
 * the colours they are taken of.
 */
@Suppress("MayBeConst") // A constant is written into the code that reads it, and would stay there as the token changes.
public object PantrixOpacity {
    /** What is laid over a control while a pointer is over it: its own content colour, in its shape. */
    public val Hover: Float = 0.08f

    /** What is laid over a control while it is pressed, in place of a ripple. */
    public val Press: Float = 0.1f

    /** The track of a switch that is off, of the colour its edge and its thumb are drawn in. */
    public val SwitchOff: Float = 0.18f

    /** A line on a fill, of what is written there: a divider in a filled card, a subtle button's edge. */
    public val LineOnFill: Float = 0.3f

    /** A control on a fill that cannot be pressed, of what is written there. */
    public val DisabledOnFill: Float = 0.38f

    /** What stands back on a fill, of what is written there: the tabs that are not selected. */
    public val QuietOnFill: Float = 0.6f
}
