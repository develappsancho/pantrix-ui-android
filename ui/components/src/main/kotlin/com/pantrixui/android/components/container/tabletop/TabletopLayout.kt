package com.pantrixui.android.components.container.tabletop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.common.FirstPane
import com.pantrixui.android.components.container.common.PaneRoom
import com.pantrixui.android.components.container.common.PaneSpans
import com.pantrixui.android.components.container.common.clearStrip
import com.pantrixui.android.components.container.common.twoPaneSpans
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.FoldsInNode
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag

/** Where a [PantrixTabletopLayout]'s controls are while no fold divides its room. */
public enum class TabletopControls {
    /** Under the content, as tall as they are: the content takes the rest of the room. */
    Below,

    /** Over the content, at its bottom, as tall as they are: the content takes the whole room, as a video's does. */
    Overlay
}

/** How a [PantrixTabletopLayout] lays out its two parts, as the fold of its room has it. */
public enum class TabletopArrangement {
    /** No fold divides the room: the controls are below the content, or over it. */
    Flat,

    /** A foldable laid on a table: the content fills the half above the fold, the controls the half below. */
    Tabletop,

    /** A foldable held like a book: the content at the start of the fold, the controls past it. */
    Book
}

/** What both parts of a [PantrixTabletopLayout] are told of the layout they are in. */
@Stable
public interface TabletopScope {
    /**
     * How the layout lays its parts out: controls drawn larger on a table, where they have half the screen, or a
     * video that knows the controls are over it.
     */
    public val arrangement: TabletopArrangement
}

/**
 * Content that is looked at and the controls that are touched, laid out for how a foldable is held: on a table, half
 * open with the fold lying across, the content fills the half above the fold and the controls the half below, where
 * the hands are; held like a book, the two stand at each side of the fold; and on a screen that does not fold, the
 * controls are below the content or over it, as [flatControls] says. A video and its player's buttons, a video call
 * and its buttons, a camera's view and its shutter.
 *
 * - **Its own room.** The layout looks for the fold where it crosses its own room, not the window: a layout that
 *   lies wholly on one side of the fold is laid out flat.
 * - **The fold's strip.** On a table and like a book, nothing is laid on the strip the fold covers, a hinge's width
 *   between two screens, and a strip in the middle of the room leaves both halves as large as each other.
 * - **Kept state.** The two parts stay where they are in the composition as the posture changes, at once and with no
 *   motion: a video goes on playing, and what the controls remember is kept.
 * - **Each part a window.** What a part holds is told the part's room as its window: `PantrixTheme.window`, its
 *   classes and `PantrixTheme.layout` answer for the part. The posture stays the window's.
 * - **TalkBack.** Each part is read as one group, the content first and the controls after it.
 * - **Reading direction.** Held like a book, the content is at the start of the fold: on the right where the
 *   language is read from right to left.
 * - **Automation.** The layout is tagged `TabletopLayout_<tagKey>`, its parts `TabletopContent_<tagKey>` and
 *   `TabletopControls_<tagKey>`.
 *
 * The layout takes the room it is given, which is to be bounded both ways: `Modifier.fillMaxSize()` on a screen.
 *
 * @param content what is looked at: a video, the people of a call, a camera's view.
 * @param controls what is touched: a player's buttons and its progress, a call's buttons, a shutter.
 * @param modifier the room the two parts have.
 * @param flatControls where the controls are while no fold divides the room.
 * @param tagKey the key of the layout's automation tags.
 */
@PantrixComponent(
    name = "TabletopLayout",
    category = "container",
    description = "Content and its controls: halves at a fold laid on a table, the controls below or over it flat.",
    keywords = ["foldable", "tabletop posture", "half folded", "flex mode", "laptop posture"]
)
@PantrixExample(
    title = "A video and its player",
    code = """
PantrixTabletopLayout(
    content = { Video(player) },
    controls = { PlayerControls(player, large = arrangement == TabletopArrangement.Tabletop) },
    modifier = Modifier.fillMaxSize()
)
"""
)
@PantrixExample(
    title = "Controls over the video while the screen is flat",
    code = """
PantrixTabletopLayout(
    content = { Video(player) },
    controls = { PlayerControls(player, onVideo = arrangement == TabletopArrangement.Flat) },
    modifier = Modifier.fillMaxSize(),
    flatControls = TabletopControls.Overlay
)
"""
)
@Composable
public fun PantrixTabletopLayout(
    content: @Composable TabletopScope.() -> Unit,
    controls: @Composable TabletopScope.() -> Unit,
    modifier: Modifier = Modifier,
    flatControls: TabletopControls = TabletopControls.Below,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("TabletopLayout", tagKey)
    val contentTag = rememberPantrixTestTag("TabletopContent", tagKey)
    val controlsTag = rememberPantrixTestTag("TabletopControls", tagKey)
    val folds = rememberFoldsInNode()
    val arrangement = arrangementOf(folds)
    val scope = remember(arrangement) { LayoutScope(arrangement) }
    val policy = remember(arrangement, flatControls, folds) { TabletopMeasurePolicy(arrangement, flatControls, folds) }
    Layout(
        contents = listOf(
            { Part(contentTag) { scope.content() } },
            { Part(controlsTag) { scope.controls() } }
        ),
        modifier = modifier.then(folds.modifier).pantrixTestTag(tag),
        measurePolicy = policy
    )
}

/** How the parts are laid out for the fold that divides the layout's room, or for none. */
private fun arrangementOf(folds: FoldsInNode): TabletopArrangement = when (folds.separatingFold?.orientation) {
    FoldOrientation.Horizontal -> TabletopArrangement.Tabletop
    FoldOrientation.Vertical -> TabletopArrangement.Book
    null -> TabletopArrangement.Flat
}

/** One of the layout's parts: read as one group, and told its room as its window. */
@Composable
private fun Part(
    tag: String?,
    content: @Composable () -> Unit
) {
    PaneRoom(
        modifier = Modifier.pantrixTestTag(tag).semantics { isTraversalGroup = true },
        content = content
    )
}

/** The scope both parts are told. */
private class LayoutScope(override val arrangement: TabletopArrangement) : TabletopScope

/**
 * Measures the two parts for [arrangement]: flat, the controls at their own height under the content or over it;
 * on a table, one above the fold and one below it; like a book, one at each side of it.
 */
private class TabletopMeasurePolicy(
    private val arrangement: TabletopArrangement,
    private val flatControls: TabletopControls,
    private val folds: FoldsInNode
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        check(constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            "PantrixTabletopLayout lays out a bounded room: give it a width and a height"
        }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val (content, controls) = measurables
        return when (arrangement) {
            TabletopArrangement.Flat -> flat(content, controls, width, height)
            TabletopArrangement.Tabletop -> halves(content, controls, width, height, spansAcross(height), across = true)
            TabletopArrangement.Book -> halves(content, controls, width, height, spansAlong(width), across = false)
        }
    }

    /**
     * No fold: the controls as tall as they are, and no taller than the room, at its bottom; the content above them,
     * or under them where they are over it.
     */
    private fun MeasureScope.flat(
        content: List<Measurable>,
        controls: List<Measurable>,
        width: Int,
        height: Int
    ): MeasureResult {
        val asTallAsTheyAre = Constraints(minWidth = width, maxWidth = width, maxHeight = height)
        val placedControls = controls.map { it.measure(asTallAsTheyAre) }
        val controlsHeight = placedControls.maxOfOrNull { it.height } ?: 0
        val below = flatControls == TabletopControls.Below
        val contentHeight = if (below) height - controlsHeight else height
        val placedContent = content.map { it.measure(Constraints.fixed(width, contentHeight.coerceAtLeast(0))) }
        return layout(width, height) {
            placedContent.forEach { it.place(0, 0) }
            placedControls.forEach { it.place(0, height - it.height, zIndex = if (below) 0f else OVER) }
        }
    }

    /** One part on each side of the fold, along [spans]: one above the other [across] it, or side by side. */
    private fun MeasureScope.halves(
        content: List<Measurable>,
        controls: List<Measurable>,
        width: Int,
        height: Int,
        spans: PaneSpans,
        across: Boolean
    ): MeasureResult {
        fun fixed(length: Int) = if (across) Constraints.fixed(width, length) else Constraints.fixed(length, height)
        val placedContent = content.map { it.measure(fixed(spans.first.length)) }
        val placedControls = controls.map { it.measure(fixed(spans.second.length)) }
        return layout(width, height) {
            placedContent.forEach { if (across) it.place(0, spans.first.start) else it.place(spans.first.start, 0) }
            placedControls.forEach { if (across) it.place(0, spans.second.start) else it.place(spans.second.start, 0) }
        }
    }

    /** The content above the fold that lies across the room, [height] pixels tall, and the controls below it. */
    private fun spansAcross(height: Int): PaneSpans {
        val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Horizontal }
        return twoPaneSpans(
            length = height,
            firstSize = FirstPane.Share(HALF),
            gap = 0,
            fold = fold?.let { clearStrip(it.bounds.top, it.bounds.bottom) },
            reversed = false
        )
    }

    /** The content at the start of the upright fold, in a room [width] pixels wide, and the controls past it. */
    private fun MeasureScope.spansAlong(width: Int): PaneSpans {
        val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Vertical }
        return twoPaneSpans(
            length = width,
            firstSize = FirstPane.Share(HALF),
            gap = 0,
            fold = fold?.let { clearStrip(it.bounds.left, it.bounds.right) },
            reversed = layoutDirection == LayoutDirection.Rtl
        )
    }
}

/** Where the controls are drawn over the content, while they are. */
private const val OVER = 1f

/** Half the room each, where the fold has gone between two measures. */
private const val HALF = 0.5f
