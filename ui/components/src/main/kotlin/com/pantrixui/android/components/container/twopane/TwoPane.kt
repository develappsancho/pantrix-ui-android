package com.pantrixui.android.components.container.twopane

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.common.FirstPane
import com.pantrixui.android.components.container.common.HANDLE_LAYER
import com.pantrixui.android.components.container.common.HandleLook
import com.pantrixui.android.components.container.common.PaneHandle
import com.pantrixui.android.components.container.common.PaneHandleColors
import com.pantrixui.android.components.container.common.PaneSpans
import com.pantrixui.android.components.container.common.Span
import com.pantrixui.android.components.container.common.clearStrip
import com.pantrixui.android.components.container.common.orTheme
import com.pantrixui.android.components.container.common.paneSpan
import com.pantrixui.android.components.container.common.twoPaneSpans
import com.pantrixui.android.components.container.listdetail.ListDetailScaffoldStyle
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.FoldsInNode
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowHeightClass
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** Which way two panes stand: beside each other, or one above the other. */
public enum class TwoPaneOrientation {
    /** The first pane at the start, the second at the end: a list and what is chosen in it. */
    SideBySide,

    /** The first pane above, the second below: what is looked at, and the controls under it. */
    Stacked
}

/**
 * How much of the room the first pane takes, where no fold says where the panes meet. The second pane takes the rest,
 * past the gap.
 */
@Immutable
public sealed interface PaneSize {
    /**
     * A share of the room the panes have between them, the gap left out: `0.5f` is half each.
     *
     * @property fraction The first pane's share, from 0 to 1.
     */
    @Immutable
    public data class Fraction(public val fraction: Float) : PaneSize {
        init {
            require(fraction in 0f..1f) { "A pane takes a share between 0 and 1 of the room: $fraction" }
        }
    }

    /**
     * A size of its own: a list as wide as 360dp, whatever the window. A room smaller than it and the gap gives the
     * first pane all there is.
     *
     * @property size The first pane's width beside the second, or its height above it.
     */
    @Immutable
    public data class Fixed(public val size: Dp) : PaneSize
}

/**
 * Two panes in one room: beside each other or one above the other, split at the window's fold where one divides the
 * room.
 *
 * - **Where they meet.** A fold that divides the room the way the panes stand, upright for panes beside each other and
 *   lying across for panes one above the other, is where they meet: each pane is on one side of it, and the strip it
 *   covers, the fold's `bounds`, is the gap: a hinge's width between two screens, and none for a fold in one screen.
 *   Elsewhere [firstSize] says how much the first pane takes and [gap] stands between them.
 * - **Which fold.** The fold is the window's where it crosses this room, so a pair of panes in part of a window splits
 *   at the fold only where the fold runs through it. A foldable held like a book splits panes beside each other; one
 *   on a table, panes one above the other.
 * - **Reading direction.** Beside each other, the first pane is at the start: on the right where the language is read
 *   from right to left. A fold stays where it is on the screen, and the first pane is on its start side.
 * - **Room.** The panes take the whole room across: beside each other, as tall as the room, or as tall as the taller
 *   of them where the room's height is not bounded. Along the split the room is to be bounded.
 * - **Each pane a window.** What a pane holds is told the pane as its window: `PantrixTheme.window`, its classes and
 *   `PantrixTheme.layout` answer for the pane's room, so that a list in a narrow pane lays itself out as on a phone.
 *   The posture stays the window's, and a fold is found where it crosses a pane. A pair that fills the window tells
 *   its panes their rooms at once; in one that takes a part of it, a pane is told its room a frame after it is laid
 *   out.
 * - **Both, always.** The two panes are always shown. A layout that shows one where there is no room for two asks the
 *   window first: `PantrixTheme.window.paneCount()`.
 * - **A handle.** Given [onFirstSizeChange], a handle stands in the gap, by which a finger, a mouse and a keyboard
 *   make the first pane larger and smaller: upright between panes beside each other, lying across between panes one
 *   above the other. It reports the first pane's size in the kind [firstSize] is given in, a share or a size of its
 *   own, and the caller keeps it: the panes move once [firstSize] is the size reported. A drag keeps each pane at
 *   least 120dp along the split. TalkBack is told the first pane's share of the room, as a value it can set. Where a
 *   fold divides the room there is no handle: the fold places the panes. The handle is as large as a list's handle
 *   in a `PantrixListDetailScaffold`, by `ListDetailScaffoldStyle`, and is drawn in [handleColors]. It is caught by a
 *   strip a finger wide, which lies over the panes' edges where the gap is narrower: a touch on it reaches the pane
 *   under it too, so that a tap there is the pane's and only a drag along the split moves the handle. A mouse on the
 *   strip is the handle's alone.
 * - **Automation.** The pair is tagged `TwoPane_<tagKey>` and its handle `TwoPaneHandle_<tagKey>`.
 *
 * @param first the first pane: at the start beside the second, or above it.
 * @param second the second pane.
 * @param modifier the room the two panes have.
 * @param orientation which way the panes stand.
 * @param firstSize how much the first pane takes where no fold divides the room: half by default.
 * @param gap the room between the panes where no fold divides it: the layout's gutter by default.
 * @param onFirstSizeChange called with the first pane's size as a drag or a key of the handle makes it, or `null` for
 *   no handle: the panes stay as [firstSize] says.
 * @param handleColors the colours of the handle's bar, each one left out the theme's.
 * @param tagKey the key of the pair's automation tag.
 */
@PantrixComponent(
    name = "TwoPane",
    category = "container",
    description = "Two panes beside or above each other, meeting at the window's fold where one divides the room.",
    keywords = ["split view", "dual pane", "foldable", "side by side", "split screen"]
)
@PantrixExample(
    title = "A list beside what is chosen in it",
    code = """
PantrixTwoPane(
    first = { Inbox(onOpen = { opened = it }) },
    second = { Message(opened) },
    modifier = Modifier.fillMaxSize(),
    firstSize = PaneSize.Fixed(360.dp)
)
"""
)
@PantrixExample(
    title = "The text above, the tree below, the handle between them",
    code = """
var split by remember { mutableStateOf<PaneSize>(PaneSize.Fraction(0.5f)) }
PantrixTwoPane(
    first = { Text(document) },
    second = { Tree(document) },
    modifier = Modifier.fillMaxSize(),
    orientation = TwoPaneOrientation.Stacked,
    firstSize = split,
    tagKey = "workspace",
    onFirstSizeChange = { split = it },
    handleColors = PaneHandleColors(bar = PantrixTheme.colors.borderStrong)
)
"""
)
@PantrixExample(
    title = "On a table: the photo above the fold, the tools below",
    code = """
PantrixTwoPane(
    first = { Photo(photo) },
    second = { EditingTools(photo) },
    modifier = Modifier.fillMaxSize(),
    orientation = TwoPaneOrientation.Stacked,
    firstSize = PaneSize.Fraction(0.6f)
)
"""
)
@Composable
public fun PantrixTwoPane(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    orientation: TwoPaneOrientation = TwoPaneOrientation.SideBySide,
    firstSize: PaneSize = PaneSize.Fraction(HALF),
    gap: Dp = PantrixTheme.layout.gutter,
    onFirstSizeChange: ((PaneSize) -> Unit)? = null,
    handleColors: PaneHandleColors? = null,
    tagKey: String? = null
) {
    val folds = rememberFoldsInNode()
    val tag = rememberPantrixTestTag(component = "TwoPane", tagKey = tagKey)
    val handleTag = rememberPantrixTestTag(component = "TwoPaneHandle", tagKey = tagKey)
    // A fold that divides the room the way the panes stand places them itself: there is no handle then.
    val folded = folds.folds.any { it.isSeparating && it.orientation == orientation.foldOrientation }
    val change by rememberUpdatedState(onFirstSizeChange)
    val resizable = onFirstSizeChange != null && !folded
    val room = remember { RoomAlong() }
    val density = LocalDensity.current
    val sideBySide = orientation == TwoPaneOrientation.SideBySide
    val split = remember(folds, orientation, firstSize, gap) { PaneSplit(folds, orientation, firstSize, gap) }
    val windows = rememberPaneWindows(split)
    val policy = remember(split, windows) { TwoPaneMeasurePolicy(split, windows) }
    val handle: @Composable () -> Unit = {
        TwoPaneHandle(
            orientation = orientation,
            firstSize = firstSize,
            gap = gap,
            room = room,
            onFirstSizeChange = { change?.invoke(it) },
            tag = handleTag,
            colors = handleColors
        )
    }
    val panes = listOf(first, second).zip(windows) { pane, window ->
        @Composable { CompositionLocalProvider(LocalPantrixWindow provides window, content = pane) }
    }
    Layout(
        contents = if (resizable) panes + handle else panes,
        modifier = modifier
            .then(folds.modifier)
            .onSizeChanged { size ->
                room.length = with(density) { (if (sideBySide) size.width else size.height).toDp().value }
            }
            .pantrixTestTag(tag),
        measurePolicy = policy
    )
}

/**
 * The handle in the gap of a pair of panes, by which the first is made larger and smaller: its size is reported in
 * the kind [firstSize] is given in, and each pane is kept at least [LEAST_PANE] along the split.
 */
@Composable
private fun TwoPaneHandle(
    orientation: TwoPaneOrientation,
    firstSize: PaneSize,
    gap: Dp,
    room: RoomAlong,
    onFirstSizeChange: (PaneSize) -> Unit,
    tag: String?,
    colors: PaneHandleColors?
) {
    // A pane's handle has one look in a theme: a list's in a list and detail scaffold.
    val style = PantrixTheme.style(ListDetailScaffoldStyle)
    val asked by rememberUpdatedState(firstSize)
    val hold = remember { HandleHold() }
    PaneHandle(
        span = {
            val length = room.length
            val wanted = hold.wanted(asked, own = asked.along(length, gap.value))
            paneSpan(length, wanted, gap.value, LEAST_PANE.value, LEAST_PANE.value, extra = 0f)
        },
        onWidth = { width ->
            val size = asked.like(width, room.length - gap.value)
            hold.moved(width, size)
            onFirstSizeChange(size)
        },
        room = { room.length },
        growsTowardsEnd = true,
        name = PantrixTheme.strings.paneSize,
        look = HandleLook(width = style.handleWidth, height = style.handleHeight, target = style.handleTarget),
        tag = tag,
        colors = colors.orTheme(),
        stacked = orientation == TwoPaneOrientation.Stacked
    )
}

/**
 * The windows the two panes are told, each its pane's room. The panes are composed with the pair, and not while they
 * are measured as in a box that tells its room: such a box cannot answer how tall it would be, which a pair is asked
 * where `Modifier.height(IntrinsicSize.Min)` stands around it. So the rooms are first those of a pair that fills the
 * window, by the same [split] the panes are measured by, and where the panes are laid out in others, those.
 */
@Composable
private fun rememberPaneWindows(split: PaneSplit): List<PaneWindow> {
    val window = rememberUpdatedState(LocalPantrixWindow.current)
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val rooms by rememberUpdatedState { split.roomsIn(window.value.size, density, direction) }
    return remember { List(PANES) { index -> PaneWindow(window) { rooms()[index] } } }
}

/**
 * A pane's room told as a window, with the posture of the [window] the pair is in. A width or a height of the pane that
 * is as [expected] in a pair that fills the window follows the window, and is right in the frame the window changes in;
 * one that is not is what it was when the pane was last laid out. All of it is derived: a room that changes within a
 * class tells the readers of the class nothing.
 */
@Stable
private class PaneWindow(
    window: State<PantrixWindow>,
    private val expected: () -> DpSize
) : PantrixWindow {
    private val window: PantrixWindow by window
    private var ownWidth: Dp? by mutableStateOf(null)
    private var ownHeight: Dp? by mutableStateOf(null)

    /** Tells the pane the [room] it is laid out in. */
    fun laidOut(room: DpSize) {
        val foreseen = expected()
        ownWidth = room.width.takeIf { it != foreseen.width }
        ownHeight = room.height.takeIf { it != foreseen.height }
    }

    override val size: DpSize by derivedStateOf {
        DpSize(width = ownWidth ?: expected().width, height = ownHeight ?: expected().height)
    }
    override val widthClass: WindowWidthClass by derivedStateOf { breakpoints.widthClassOf(size.width) }
    override val heightClass: WindowHeightClass by derivedStateOf { breakpoints.heightClassOf(size.height) }
    override val posture: WindowPosture get() = window.posture
    override val breakpoints: PantrixBreakpoints get() = window.breakpoints

    override fun toString(): String =
        "PantrixWindow(size=$size, widthClass=$widthClass, heightClass=$heightClass, posture=$posture)"
}

/** How long the room of a pair of panes is along the split, in dp, as it was last laid out. */
@Stable
private class RoomAlong {
    var length: Float by mutableFloatStateOf(0f)
}

/**
 * The size the handle last reported, kept for the moves that come before the caller has given it back as the first
 * pane's size: moves that come faster than the frames add up. Once the caller gives a size of another, the hold
 * lets go of its own.
 */
private class HandleHold {
    private var width = Float.NaN
    private var reported: PaneSize? = null

    /** The size the caller had when the hold was taken, or last gave back. */
    private var from: PaneSize? = null

    /** The first pane's width along the split to go on from: the hold's, or [own], the one [asked] makes. */
    fun wanted(
        asked: PaneSize,
        own: Float
    ): Float {
        if (asked == reported) from = asked
        val held = reported != null && (asked == reported || asked == from)
        if (!held) {
            reported = null
            from = asked
        }
        return if (held) width else own
    }

    fun moved(
        to: Float,
        size: PaneSize
    ) {
        width = to
        reported = size
    }
}

/** The first pane's width along a split [length] dp long, past a [gap] dp wide, as this size makes it. */
private fun PaneSize.along(
    length: Float,
    gap: Float
): Float = when (this) {
    is PaneSize.Fraction -> fraction * (length - gap).coerceAtLeast(0f)
    is PaneSize.Fixed -> size.value
}

/** A size of the same kind as this one for a first pane [width] dp long, in a room [past] dp long past the gap. */
private fun PaneSize.like(
    width: Float,
    past: Float
): PaneSize = when (this) {
    is PaneSize.Fraction -> PaneSize.Fraction(if (past > 0f) (width / past).coerceIn(0f, 1f) else 0f)
    is PaneSize.Fixed -> PaneSize.Fixed(width.dp)
}

/** How a pair of panes shares a room: at the fold that divides it, or else by the first pane's size and the gap. */
private class PaneSplit(
    private val folds: FoldsInNode,
    private val orientation: TwoPaneOrientation,
    private val firstSize: PaneSize,
    private val gap: Dp
) {
    val axis = SplitAxis(sideBySide = orientation == TwoPaneOrientation.SideBySide)

    /** Where the panes are along a room [length] pixels long. */
    fun spans(
        length: Int,
        density: Density,
        direction: LayoutDirection
    ): PaneSpans = with(density) {
        val fold = folds.folds.firstOrNull { it.isSeparating && it.orientation == orientation.foldOrientation }
        twoPaneSpans(
            length = length,
            firstSize = when (firstSize) {
                is PaneSize.Fraction -> FirstPane.Share(firstSize.fraction)
                is PaneSize.Fixed -> FirstPane.Pixels(firstSize.size.roundToPx())
            },
            gap = gap.roundToPx(),
            fold = fold?.let { axis.stripOf(it) },
            reversed = axis.sideBySide && direction == LayoutDirection.Rtl
        )
    }

    /** The rooms of panes that are at [spans], in a room [across] pixels long across the split. */
    fun rooms(
        spans: PaneSpans,
        across: Int,
        density: Density
    ): List<DpSize> = listOf(spans.first, spans.second).map { span ->
        val room = axis.size(along = span.length, across = across)
        DpSize(width = density.lengthOf(room.width), height = density.lengthOf(room.height))
    }

    /** The panes' rooms in a pair that fills a window of this [size]; none where the size is not known. */
    fun roomsIn(
        size: DpSize,
        density: Density,
        direction: LayoutDirection
    ): List<DpSize> {
        val window = size.takeOrElse { DpSize.Zero }
        val width = with(density) { window.width.roundToPx() }
        val height = with(density) { window.height.roundToPx() }
        val (along, across) = if (axis.sideBySide) width to height else height to width
        return rooms(spans(along, density, direction), across, density)
    }

    /** This many [pixels] in dp, without an end where the room has none, as in a page that scrolls. */
    private fun Density.lengthOf(pixels: Int): Dp =
        if (pixels == Constraints.Infinity) Dp.Infinity else pixels.toDp()
}

/**
 * Measures two panes to their spans along the split and to all the room across it, and places each where its span is
 * on the screen: the reading direction is already in the spans. As it is placed, a pane's window is told its room.
 */
private class TwoPaneMeasurePolicy(
    private val split: PaneSplit,
    private val windows: List<PaneWindow>
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        val axis = split.axis
        val length = axis.along(constraints)
        check(length != Constraints.Infinity) {
            "PantrixTwoPane splits a room bounded along the split: give it a ${axis.lengthName}"
        }
        val spans = split.spans(length, density = this, direction = layoutDirection)
        val across = axis.across(constraints)
        val (firstPane, secondPane) = measurables
        val firstPlaced = firstPane.map { it.measure(axis.constraints(spans.first.length, across)) }
        val secondPlaced = secondPane.map { it.measure(axis.constraints(spans.second.length, across)) }
        val acrossSize = if (across == Constraints.Infinity) {
            (firstPlaced + secondPlaced).maxOfOrNull { axis.acrossOf(it) } ?: 0
        } else {
            across
        }
        val size = axis.size(along = length, across = acrossSize)
        // The handle, where there is one: as thick as it is itself, as long as the panes across the split.
        val handle = measurables.getOrNull(HANDLE).orEmpty().map {
            it.measure(axis.constraints(0, acrossSize, loose = true))
        }
        val middle = (minOf(spans.first.end, spans.second.end) + maxOf(spans.first.start, spans.second.start)) / 2
        val rooms = split.rooms(spans, across, density = this)
        return layout(size.width, size.height) {
            // Not while measuring: a pair that is asked how tall it would be is measured too, in a room it is not in.
            windows.zip(rooms) { window, room -> window.laidOut(room) }
            firstPlaced.forEach { it.place(axis.offset(spans.first.start)) }
            secondPlaced.forEach { it.place(axis.offset(spans.second.start)) }
            handle.forEach { it.place(axis.offset(middle - axis.alongOf(it) / 2), zIndex = HANDLE_LAYER) }
        }
    }
}

/** The fold a pair of panes standing this way meets at: upright for panes beside each other. */
private val TwoPaneOrientation.foldOrientation: FoldOrientation
    get() = if (this == TwoPaneOrientation.SideBySide) FoldOrientation.Vertical else FoldOrientation.Horizontal

/**
 * The way two panes are split: across the width for panes beside each other, across the height for panes one above
 * the other. Along the split is where the spans are; across it, both panes take all the room.
 */
private class SplitAxis(val sideBySide: Boolean) {
    /** What a room bounded along the split is to be given. */
    val lengthName: String get() = if (sideBySide) "width" else "height"

    /** How long the room is along the split. */
    fun along(constraints: Constraints): Int = if (sideBySide) constraints.maxWidth else constraints.maxHeight

    /** How long the room is across the split. */
    fun across(constraints: Constraints): Int = if (sideBySide) constraints.maxHeight else constraints.maxWidth

    /** How long a measured pane is across the split. */
    fun acrossOf(placeable: Placeable): Int = if (sideBySide) placeable.height else placeable.width

    /** How long a measured part is along the split. */
    fun alongOf(placeable: Placeable): Int = if (sideBySide) placeable.width else placeable.height

    /** The strip a fold covers along the split, from where it starts to where it ends. */
    fun stripOf(fold: WindowFold): Span = if (sideBySide) {
        clearStrip(fold.bounds.left, fold.bounds.right)
    } else {
        clearStrip(fold.bounds.top, fold.bounds.bottom)
    }

    /**
     * A pane's constraints: exactly [along] along the split, and all the room across it where that is bounded. A
     * [loose] part, the handle, is as long along the split as it is itself.
     */
    fun constraints(
        along: Int,
        across: Int,
        loose: Boolean = false
    ): Constraints {
        val least = if (across == Constraints.Infinity) 0 else across
        val most = if (loose) Constraints.Infinity else along
        return if (sideBySide) {
            Constraints(minWidth = along, maxWidth = most, minHeight = least, maxHeight = across)
        } else {
            Constraints(minWidth = least, maxWidth = across, minHeight = along, maxHeight = most)
        }
    }

    /** The pair's size, [along] the split and [across] it. */
    fun size(
        along: Int,
        across: Int
    ): IntSize = if (sideBySide) IntSize(along, across) else IntSize(across, along)

    /** Where a pane that starts at [start] along the split is, at the room's edge across it. */
    fun offset(start: Int): IntOffset = if (sideBySide) IntOffset(start, 0) else IntOffset(0, start)
}

/** Half the room for each pane. */
private const val HALF = 0.5f

/** How many panes a pair has. */
private const val PANES = 2

/** Where the handle is among the pair's contents, after the two panes. */
private const val HANDLE = 2

/** The least a drag of the handle leaves either pane along the split: a few lines of a list, or a few words. */
private val LEAST_PANE = 120.dp
