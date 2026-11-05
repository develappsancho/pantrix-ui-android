package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalWithComputedDefaultOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize

/**
 * The window the content is drawn in, as a layout needs to know it: how wide and how tall it is, and how its device is
 * folded. `PantrixTheme` provides it, and `PantrixTheme.window` reads it: nothing is set up for it.
 *
 * It is the window, not the device and not the screen: an app in half of a split screen, or in a window of its own
 * on a tablet, is as wide as that. A layout asks the class rather than the size:
 * ```
 * val window = PantrixTheme.window
 * val columns = window.byWidth(compact = 2, medium = 4)
 * if (window.widthClass >= WindowWidthClass.Expanded) ListBesideDetail() else ListAlone()
 * ```
 * The window is one object for as long as the theme stands, and its values are read when asked. Whoever reads
 * [widthClass] or [heightClass] is composed again when the class changes and not before; whoever reads [size] follows
 * every change, each frame of a rotation and each pixel of a resized window.
 *
 * A component that is a pane of its own, a scaffold or a sheet, measures the room it is given rather than asking the
 * window: inside a narrow pane the window is still wide. [BoxWithPantrixWindow] tells a component that room as a
 * window.
 */
@Stable
public interface PantrixWindow {
    /** The window's size, with its system bars: what Compose tells of the window from the first composition. */
    public val size: DpSize

    /** The class of the window's width: what the layout is chosen by. */
    public val widthClass: WindowWidthClass

    /** The class of the window's height: [WindowHeightClass.Compact] is a phone on its side. */
    public val heightClass: WindowHeightClass

    /** How the window's device is folded; [WindowPosture.Flat] where there is no fold. */
    public val posture: WindowPosture

    /**
     * Where this window's classes begin: the bounds it is classed by. A size classed by hand goes by the same
     * bounds, as [BoxWithPantrixWindow] classes the room a component is given:
     * ```
     * val pane = PantrixWindow(paneSize, breakpoints = PantrixTheme.window.breakpoints)
     * ```
     */
    public val breakpoints: PantrixBreakpoints
}

/**
 * A window of fixed values, for where the real one is not the answer: a test or a preview of a layout at a size, and
 * Compose embedded in a part of a screen of views, where the room is that part's.
 * ```
 * PantrixTheme(window = PantrixWindow(DpSize(700.dp, 900.dp))) { … }
 * ```
 *
 * @param size the window's size, which its width and height classes come from.
 * @param posture how the window's device is folded: flat, as every device with no fold is, unless a fold is given.
 * @param breakpoints the widths and heights each class starts at: Android's window size classes unless the product has
 *   its own.
 */
public fun PantrixWindow(
    size: DpSize,
    posture: WindowPosture = WindowPosture.Flat,
    breakpoints: PantrixBreakpoints = PantrixBreakpoints.Default
): PantrixWindow = FixedWindow(size = size, posture = posture, breakpoints = breakpoints)

/**
 * The value of this window's width class. A class left out takes the value of the class below it, so a layout names
 * only the widths it changes at:
 * ```
 * val columns = PantrixTheme.window.byWidth(compact = 2, medium = 4)
 * ```
 *
 * @param compact the value in a Compact window, the narrowest class.
 * @param medium the value in a Medium window; [compact]'s where it is left out.
 * @param expanded the value in an Expanded window; [medium]'s where it is left out.
 * @param large the value in a Large window; [expanded]'s where it is left out.
 * @param extraLarge the value in an ExtraLarge window, the widest class; [large]'s where it is left out.
 */
public fun <T> PantrixWindow.byWidth(
    compact: T,
    medium: T = compact,
    expanded: T = medium,
    large: T = expanded,
    extraLarge: T = large
): T = when (widthClass) {
    WindowWidthClass.Compact -> compact
    WindowWidthClass.Medium -> medium
    WindowWidthClass.Expanded -> expanded
    WindowWidthClass.Large -> large
    WindowWidthClass.ExtraLarge -> extraLarge
}

/**
 * The value of this window's height class. A class left out takes the value of the class below it:
 * ```
 * val barHeight = PantrixTheme.window.byHeight(compact = 44.dp, medium = 56.dp)
 * ```
 *
 * @param compact the value in a Compact window, the shortest class: a phone held sideways.
 * @param medium the value in a Medium window; [compact]'s where it is left out.
 * @param expanded the value in an Expanded window, the tallest class; [medium]'s where it is left out.
 */
public fun <T> PantrixWindow.byHeight(
    compact: T,
    medium: T = compact,
    expanded: T = medium
): T = when (heightClass) {
    WindowHeightClass.Compact -> compact
    WindowHeightClass.Medium -> medium
    WindowHeightClass.Expanded -> expanded
}

/**
 * The value of this window's posture: [book] while the device is held half open like a book, its fold upright;
 * [tabletop] while it is held like a laptop on a table, its fold lying across; [flat] the rest of the time, which is
 * every device with no fold and a foldable opened flat. A posture left out takes [flat]'s value, so a layout names
 * only the postures it changes in:
 * ```
 * // Two panes side by side in a book, one above the other on a table, and one pane otherwise.
 * val panes = PantrixTheme.window.byPosture(flat = Panes.One, book = Panes.SideBySide, tabletop = Panes.Stacked)
 * ```
 * A device folded both ways at once is taken as a book. The third of a family with [byWidth] and [byHeight].
 */
public fun <T> PantrixWindow.byPosture(
    flat: T,
    book: T = flat,
    tabletop: T = flat
): T = when {
    posture.isBook -> book
    posture.isTabletop -> tabletop
    else -> flat
}

/**
 * Whether the window is narrow: its width class is [WindowWidthClass.Compact], as a phone held upright is. The layout
 * of one pane, with its navigation along the bottom.
 *
 * A name for `widthClass == WindowWidthClass.Compact`, for code that reads as the rule it follows:
 * `if (window.isNarrow) BottomBar()`. For "from this width on", compare the class: `widthClass >= Expanded`.
 */
public val PantrixWindow.isNarrow: Boolean
    get() = widthClass == WindowWidthClass.Compact

/**
 * Whether the window is short: its height class is [WindowHeightClass.Compact], as a phone on its side is. Such a
 * window is often wide, Medium or Expanded by its width, and has no height to stack bars in: the main action goes to
 * the header and not to a bar along the bottom, and nothing opens from the bottom edge.
 *
 * A name for `heightClass == WindowHeightClass.Compact`:
 * ```
 * if (window.isShort) HeaderAction() else StickyBottomBar()
 * ```
 */
public val PantrixWindow.isShort: Boolean
    get() = heightClass == WindowHeightClass.Compact

/**
 * The window Compose reports, classed by [breakpoints] and folded as [posture] says: what `PantrixTheme` provides when
 * it is given none.
 *
 * Give it to the theme to class by breakpoints of the product's own, or to tell a fold the system does not:
 * ```
 * PantrixTheme(window = rememberPantrixWindow(breakpoints = PantrixBreakpoints(medium = 640.dp))) { … }
 * ```
 * The window stays the same object while [posture] changes; it is replaced when [breakpoints] are.
 */
@Composable
public fun rememberPantrixWindow(
    breakpoints: PantrixBreakpoints = PantrixBreakpoints.Default,
    posture: WindowPosture = systemWindowPosture()
): PantrixWindow {
    val info = LocalWindowInfo.current
    val currentPosture = rememberUpdatedState(posture)
    return remember(info, breakpoints) { SystemWindow(info, breakpoints, currentPosture) }
}

/**
 * The value of the width class of the window in effect: [byWidth] of `PantrixTheme.window` in one word, for a
 * composable that needs a value and not the window. A class left out takes the value of the class below it:
 * ```
 * val columns = responsive(compact = 2, medium = 4)
 * val cardPadding = responsive(compact = 12.dp, medium = 16.dp, large = 20.dp)
 * ```
 * The page's margin and the gutter between its columns need no picking: `PantrixTheme.layout` has them by class.
 * The caller is composed again when the class changes and not as the window is resized within it. It goes by the
 * width alone; for the height, and outside a composable, ask the window: [byHeight], [byWidth].
 *
 * @param compact the value in a Compact window, the narrowest class.
 * @param medium the value in a Medium window; [compact]'s where it is left out.
 * @param expanded the value in an Expanded window; [medium]'s where it is left out.
 * @param large the value in a Large window; [expanded]'s where it is left out.
 * @param extraLarge the value in an ExtraLarge window, the widest class; [large]'s where it is left out.
 */
@Composable
@ReadOnlyComposable
public fun <T> responsive(
    compact: T,
    medium: T = compact,
    expanded: T = medium,
    large: T = expanded,
    extraLarge: T = large
): T = LocalPantrixWindow.current.byWidth(compact, medium, expanded, large, extraLarge)

/**
 * Whether the window in effect is at least [width] wide: for a layout that changes at a width none of the classes
 * begins at.
 * ```
 * // A third column from 1000dp on, which is neither Expanded's 840 nor Large's 1200.
 * val threeColumns = rememberWindowIsAtLeast(1000.dp)
 * ```
 * The caller is composed again when the window crosses [width], either way, and not while it is resized on one side
 * of it. `PantrixTheme.window.size.width >= width` asks the same, and its reader is composed again at every size: each
 * frame of a rotation, each pixel of a resized window.
 *
 * A width that is not known counts as zero, so the answer is false. Where every layout of a product changes at the
 * same widths, give the window those instead: [PantrixBreakpoints].
 */
@Composable
public fun rememberWindowIsAtLeast(width: Dp): Boolean {
    val window = LocalPantrixWindow.current
    return remember(window, width) { derivedStateOf { window.size.width.orZero() >= width } }.value
}

/**
 * The window in effect: the one the nearest `PantrixTheme` provides. With no theme around, the one Compose reports,
 * classed by the default breakpoints and flat.
 *
 * `PantrixTheme.window` reads it. Provide it to give a part of the screen a window of its own without a second theme:
 * a pane whose content is to answer to the pane's width.
 */
public val LocalPantrixWindow: ProvidableCompositionLocal<PantrixWindow> =
    compositionLocalWithComputedDefaultOf { UnthemedWindow(LocalWindowInfo.currentValue) }

/**
 * The window a theme or a provider around this call has given, or null when there is none: what a theme inside
 * another takes when it is given no window of its own, so that a window pinned by a test is not lost in it.
 */
@Composable
@ReadOnlyComposable
internal fun inheritedPantrixWindow(): PantrixWindow? = LocalPantrixWindow.current.takeUnless { it is UnthemedWindow }

/** A window that is what it was given. */
private data class FixedWindow(
    override val size: DpSize,
    override val posture: WindowPosture,
    override val breakpoints: PantrixBreakpoints
) : PantrixWindow {
    override val widthClass: WindowWidthClass = breakpoints.widthClassOf(size.width)

    override val heightClass: WindowHeightClass = breakpoints.heightClassOf(size.height)

    override fun toString(): String = describe()
}

/**
 * The window Compose reports, read when asked. The classes are derived state: a size that changes within a class
 * tells their readers nothing.
 */
private class SystemWindow(
    private val info: WindowInfo,
    override val breakpoints: PantrixBreakpoints,
    private val currentPosture: State<WindowPosture>
) : PantrixWindow {
    override val size: DpSize get() = info.containerDpSize

    override val widthClass: WindowWidthClass by derivedStateOf {
        breakpoints.widthClassOf(info.containerDpSize.width)
    }

    override val heightClass: WindowHeightClass by derivedStateOf {
        breakpoints.heightClassOf(info.containerDpSize.height)
    }

    override val posture: WindowPosture get() = currentPosture.value

    override fun toString(): String = describe()
}

/**
 * The window read with no theme around: Compose's, by the default breakpoints. It is made anew at each read, so it
 * keeps no derived state and its reader follows every change of the size. Two of the same window are equal, so what
 * is remembered by the window stays remembered from one read to the next.
 */
private data class UnthemedWindow(private val info: WindowInfo) : PantrixWindow {
    override val size: DpSize get() = info.containerDpSize

    override val widthClass: WindowWidthClass get() = PantrixBreakpoints.Default.widthClassOf(size.width)

    override val heightClass: WindowHeightClass get() = PantrixBreakpoints.Default.heightClassOf(size.height)

    override val posture: WindowPosture get() = WindowPosture.Flat

    override val breakpoints: PantrixBreakpoints get() = PantrixBreakpoints.Default
}

/** The window as a test's failure tells of it: its size, its classes and its posture. */
internal fun PantrixWindow.describe(): String =
    "PantrixWindow(size=$size, widthClass=$widthClass, heightClass=$heightClass, posture=$posture)"
