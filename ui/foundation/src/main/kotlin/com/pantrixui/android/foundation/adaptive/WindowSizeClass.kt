package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified

/**
 * How wide a window is, as one of five classes a layout chooses by: the shape of its navigation, the number of its
 * panes, the columns of a grid.
 *
 * The classes are in order, so a rule that holds from a width on is a comparison:
 * `widthClass >= WindowWidthClass.Expanded`. [PantrixBreakpoints] says where each begins.
 */
public enum class WindowWidthClass {
    /** Narrower than 600dp: a phone held upright, a foldable's cover screen, a narrow window of a split screen. */
    Compact,

    /** From 600dp: an open foldable, a tablet held upright, a split screen. */
    Medium,

    /** From 840dp: a tablet on its side, and most phones on theirs (see [WindowHeightClass.Compact]). */
    Expanded,

    /** From 1200dp: a large tablet on its side, a window of a desktop mode. */
    Large,

    /** From 1600dp: an external display. */
    ExtraLarge
}

/**
 * How tall a window is, as one of three classes.
 *
 * A layout follows the width first. The height says when there is no room to stack things: a [Compact] window is a
 * phone on its side, as wide as a tablet and less than half as tall, where each bar laid across the screen takes a
 * seventh of it.
 */
public enum class WindowHeightClass {
    /** Shorter than 480dp: a phone on its side. */
    Compact,

    /** From 480dp: most phones held upright, a tablet on its side. */
    Medium,

    /** From 900dp: a tablet held upright, and a tall phone held upright. */
    Expanded
}

/**
 * Where each window class begins: the least width of a Medium, Expanded, Large and ExtraLarge window, and the least
 * height of a Medium and an Expanded one. A window narrower than [medium] is Compact, as is one shorter than
 * [heightMedium].
 *
 * The defaults are Android's window size classes. A product whose layouts change elsewhere gives its own to
 * [rememberPantrixWindow].
 *
 * @property medium The least width of a [WindowWidthClass.Medium] window.
 * @property expanded The least width of a [WindowWidthClass.Expanded] window.
 * @property large The least width of a [WindowWidthClass.Large] window.
 * @property extraLarge The least width of a [WindowWidthClass.ExtraLarge] window.
 * @property heightMedium The least height of a [WindowHeightClass.Medium] window.
 * @property heightExpanded The least height of a [WindowHeightClass.Expanded] window.
 * @throws IllegalArgumentException when the widths, or the heights, do not rise from each to the next.
 */
@Immutable
public data class PantrixBreakpoints(
    public val medium: Dp = 600.dp,
    public val expanded: Dp = 840.dp,
    public val large: Dp = 1200.dp,
    public val extraLarge: Dp = 1600.dp,
    public val heightMedium: Dp = 480.dp,
    public val heightExpanded: Dp = 900.dp
) {
    init {
        require(medium < expanded && expanded < large && large < extraLarge) {
            "The widths must rise: medium $medium, expanded $expanded, large $large, extraLarge $extraLarge"
        }
        require(heightMedium < heightExpanded) {
            "The heights must rise: heightMedium $heightMedium, heightExpanded $heightExpanded"
        }
    }

    /**
     * The class of a window [width] wide: the highest one whose least width it has reached. A width not known yet,
     * zero or unspecified, is Compact.
     */
    public fun widthClassOf(width: Dp): WindowWidthClass {
        val known = width.orZero()
        return when {
            known >= extraLarge -> WindowWidthClass.ExtraLarge
            known >= large -> WindowWidthClass.Large
            known >= expanded -> WindowWidthClass.Expanded
            known >= medium -> WindowWidthClass.Medium
            else -> WindowWidthClass.Compact
        }
    }

    /**
     * The class of a window [height] tall: the highest one whose least height it has reached. A height not known
     * yet, zero or unspecified, is Compact.
     */
    public fun heightClassOf(height: Dp): WindowHeightClass {
        val known = height.orZero()
        return when {
            known >= heightExpanded -> WindowHeightClass.Expanded
            known >= heightMedium -> WindowHeightClass.Medium
            else -> WindowHeightClass.Compact
        }
    }

    /** Holds [Default], Android's window size classes. */
    public companion object {
        /** 600, 840, 1200 and 1600dp wide; 480 and 900dp tall. */
        public val Default: PantrixBreakpoints = PantrixBreakpoints()
    }
}

/**
 * Zero in place of a length that is not known. An unspecified `Dp` is NaN, which `Dp` compares as equal to every
 * length: `>=` holds against each bound, and left as it is, a window of no known size would be the widest there is.
 */
internal fun Dp.orZero(): Dp = if (isUnspecified) 0.dp else this
