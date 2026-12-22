package com.pantrixui.android.components.container.supportingpane

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.common.BackWithSlide
import com.pantrixui.android.components.container.common.CloseOnBack
import com.pantrixui.android.components.container.common.FirstPane
import com.pantrixui.android.components.container.common.HANDLE_LAYER
import com.pantrixui.android.components.container.common.HandleLook
import com.pantrixui.android.components.container.common.PaneHandle
import com.pantrixui.android.components.container.common.PaneHandleColors
import com.pantrixui.android.components.container.common.PaneSpan
import com.pantrixui.android.components.container.common.PaneSpans
import com.pantrixui.android.components.container.common.ScaffoldPane
import com.pantrixui.android.components.container.common.ScaffoldSheet
import com.pantrixui.android.components.container.common.SheetFocus
import com.pantrixui.android.components.container.common.SheetPane
import com.pantrixui.android.components.container.common.SheetRoom
import com.pantrixui.android.components.container.common.SheetScrim
import com.pantrixui.android.components.container.common.ShownPane
import com.pantrixui.android.components.container.common.Span
import com.pantrixui.android.components.container.common.clearStrip
import com.pantrixui.android.components.container.common.clipWhileSliding
import com.pantrixui.android.components.container.common.orTheme
import com.pantrixui.android.components.container.common.paneSpan
import com.pantrixui.android.components.container.common.rememberScaffoldSheet
import com.pantrixui.android.components.container.common.rememberShownPane
import com.pantrixui.android.components.container.common.sheetOver
import com.pantrixui.android.components.container.common.slidingGround
import com.pantrixui.android.components.container.common.twoPaneSpans
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.foundation.adaptive.BoxWithPantrixWindow
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.FoldsInNode
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.paneCount
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/** How a [PantrixSupportingPaneScaffold] shows its supporting pane where there is no room beside the main content. */
public enum class SupportingPanePresentation {
    /**
     * In a sheet the scaffold draws over the main content, under the supporting pane's title and a close button:
     * from the bottom in a Compact room, where a drag of its handle pulls it closed, and from the pane's side in a
     * wider one.
     */
    Sheet,

    /**
     * In the main content's place, sliding in from the end over it: back brings the main content back, and the
     * supporting pane's own bar has a back button that calls [SupportingPaneState.hide].
     */
    Pane
}

/** Where a [PantrixSupportingPaneScaffold]'s supporting pane is, as the scaffold's room stands. */
public enum class SupportingPanePlace {
    /**
     * Beside the main content, or under it at the fold of a foldable laid on a table: a pane of its own, that the
     * app hides and shows with a button of its own.
     */
    Beside,

    /** Over the main content, in the scaffold's sheet under its title and close button: it draws no header itself. */
    Sheet,

    /** In the main content's place: its own bar has a back button that calls [SupportingPaneState.hide]. */
    InPlaceOfMain
}

/** What each pane of a [PantrixSupportingPaneScaffold] is told of the scaffold it is in. */
@Stable
public interface SupportingPaneScope {
    /** The scaffold's state: what a pane shows and hides the supporting pane with. */
    public val state: SupportingPaneState

    /** Where the supporting pane is as the room stands: beside the main content, in a sheet over it, or instead. */
    public val supportingPlace: SupportingPanePlace

    /** Whether the supporting pane is in view where it is: what a button that shows and hides it says. */
    public val isSupportingShown: Boolean
}

/**
 * A screen's main content and a pane that supports it: a document and its comments, a chart and its filters, a map
 * and its results. Side by side where the room has space for both; over the main content, or in its place, where it
 * has not.
 *
 * - **Beside.** The scaffold counts its own room, not the window's: from the style's `besideFrom` on, Expanded unless
 *   told, and where the main content keeps the style's `minMainWidth`, the supporting pane is the style's
 *   `supportingWidth` wide at its `side`, the end unless told, the main content takes the rest past the gap, and back
 *   is the app's. The supporting pane stands there from the start;
 *   [SupportingPaneState.hide] puts it away, and the main content takes the whole room.
 * - **Narrow room.** Where there is no room beside, the supporting pane is closed until [SupportingPaneState.show].
 *   With [SupportingPanePresentation.Sheet] it opens in a sheet drawn in the scaffold's own room, over a scrim that a
 *   press closes: from the bottom in a Compact room, where a drag of its handle pulls it closed, and from its side in a
 *   wider one, under [supportingTitle] and a close button. A keyboard's focus moves into it and stays there until it
 *   closes. With [SupportingPanePresentation.Pane] it slides in from its side in the main content's place, following
 *   the back gesture's progress as the finger moves. The back button, the back gesture and Escape close it in both.
 * - **The room changes.** A window made narrower does not open the supporting pane over the main content; a supporting
 *   pane open over it stays in view, beside, as the window is made wider.
 * - **Resizable.** With [resizable] a handle stands in the gap: a drag, the arrow keys and TalkBack's adjusting make
 *   the supporting pane wider and narrower, between the style's `minSupportingWidth` and where the main content would
 *   be narrower than `minMainWidth`. A mouse over it shows a pointer that resizes
 *   (`PantrixPointerIcons.ResizeHorizontal`). The width is kept in [SupportingPaneState.supportingWidth]. The
 *   handle's bar is drawn in [handleColors]. Its strip is a finger wide and lies over the panes' edges where the gap
 *   is narrower: a touch on it reaches the pane under it too, so that a tap there is the pane's and only a drag moves
 *   the handle. A mouse on the strip is the handle's alone.
 * - **Folds.** A foldable held like a book shows both at any width, meeting at the fold; one laid on a table shows the
 *   main content above the fold and the supporting pane below it. A fold places the panes itself, and there is no
 *   handle then.
 * - **Each pane a window.** What a pane holds is told the pane as its window: `PantrixTheme.window`, its classes and
 *   `PantrixTheme.layout` answer for the pane's room. The posture stays the window's.
 * - **TalkBack.** Each pane is read as one group. [mainTitle] and [supportingTitle] name the panes, which TalkBack
 *   says as they come into view. The scrim is not read: the sheet's close button closes it.
 * - **Kept state.** Both panes stay where they are in the composition as the room changes, and the supporting pane
 *   while it is hidden: what they remember is kept. A pane that is not shown is not placed, so a keyboard and
 *   TalkBack skip it.
 * - **Reduced motion.** The supporting pane appears and leaves at once.
 * - **Reading direction.** The supporting pane at the end is on the left where the language is read from right to
 *   left, and slides in from the left there; one at the start is on the right there.
 * - **Automation.** The scaffold is tagged `SupportingPaneScaffold_<tagKey>`, its panes `SupportingPaneMain_<tagKey>`
 *   and `SupportingPaneSupporting_<tagKey>`, the handle `SupportingPaneHandle_<tagKey>`, and the sheet's scrim and
 *   close button `SupportingPaneScrim_<tagKey>` and `SupportingPaneClose_<tagKey>`.
 *
 * The scaffold takes the room it is given, which is to be bounded both ways: `Modifier.fillMaxSize()` on a screen.
 *
 * @param state whether the supporting pane is shown, and its width: [rememberSupportingPaneState] keeps it across a
 *   change of configuration.
 * @param main the screen's main content.
 * @param supporting what supports it.
 * @param modifier the room the panes have.
 * @param mainTitle what the main content is called, for TalkBack as it comes into view: "Report".
 * @param supportingTitle what the supporting pane is called: the title of the sheet it is shown in, and for TalkBack
 *   as it comes into view: "Comments".
 * @param presentation how the supporting pane is shown where there is no room beside the main content.
 * @param resizable whether a handle between the main content and the supporting pane makes the supporting pane wider
 *   and narrower.
 * @param style the scaffold's widths, on top of the theme's.
 * @param handleColors the colours of the handle's bar where the scaffold is [resizable], each one left out the theme's.
 * @param tagKey the key of the scaffold's automation tags.
 */
@PantrixComponent(
    name = "SupportingPaneScaffold",
    category = "container",
    description = "Main content and a pane that supports it: side by side where there is room, over it where not.",
    keywords = ["side panel", "secondary pane", "inspector panel", "comments panel", "split view"]
)
@PantrixExample(
    title = "A document and its comments",
    code = """
val comments = rememberSupportingPaneState()
PantrixSupportingPaneScaffold(
    state = comments,
    main = { Document(onComments = { comments.show() }) },
    supporting = { Comments(showHeader = supportingPlace == SupportingPanePlace.Beside) },
    modifier = Modifier.fillMaxSize(),
    mainTitle = "Report",
    supportingTitle = "Comments"
)
"""
)
@PantrixExample(
    title = "A map and its results, in its place on a phone",
    code = """
val results = rememberSupportingPaneState()
PantrixSupportingPaneScaffold(
    state = results,
    main = { Map(onList = { results.show() }) },
    supporting = {
        Results(onBack = if (supportingPlace == SupportingPanePlace.InPlaceOfMain) ({ results.hide() }) else null)
    },
    modifier = Modifier.fillMaxSize(),
    presentation = SupportingPanePresentation.Pane,
    resizable = true
)
"""
)
@Composable
public fun PantrixSupportingPaneScaffold(
    state: SupportingPaneState,
    main: @Composable SupportingPaneScope.() -> Unit,
    supporting: @Composable SupportingPaneScope.() -> Unit,
    modifier: Modifier = Modifier,
    mainTitle: String? = null,
    supportingTitle: String? = null,
    presentation: SupportingPanePresentation = SupportingPanePresentation.Sheet,
    resizable: Boolean = false,
    style: SupportingPaneScaffoldStyle? = null,
    handleColors: PaneHandleColors? = null,
    tagKey: String? = null
) {
    val resolved = PantrixTheme.style(SupportingPaneScaffoldStyle, style)
    val tags = SupportingTags(
        main = rememberPantrixTestTag("SupportingPaneMain", tagKey),
        supporting = rememberPantrixTestTag("SupportingPaneSupporting", tagKey),
        handle = rememberPantrixTestTag("SupportingPaneHandle", tagKey),
        scrim = rememberPantrixTestTag("SupportingPaneScrim", tagKey),
        close = rememberPantrixTestTag("SupportingPaneClose", tagKey)
    )
    val tag = rememberPantrixTestTag("SupportingPaneScaffold", tagKey)
    val folds = rememberFoldsInNode()
    BoxWithPantrixWindow(modifier = modifier.then(folds.modifier).pantrixTestTag(tag)) { box ->
        val rules = SupportingRules(
            wanted = state.supportingWidth.takeOrElse { resolved.supportingWidth },
            gap = resolved.gap.takeOrElse { PantrixTheme.layout.gutter },
            style = resolved
        )
        val arrangement = arrangementOf(box, folds, rules, presentation)
        SupportingPanes(
            state = state,
            arrangement = arrangement,
            box = box,
            folds = folds,
            rules = rules,
            tags = tags,
            main = main,
            supporting = supporting,
            titles = SupportingTitles(main = mainTitle, supporting = supportingTitle),
            resizable = resizable && arrangement == Arrangement.SideBySide && folds.separatingFold == null,
            handleColors = handleColors.orTheme()
        )
    }
}

/**
 * How the panes stand in the room [box]: side by side, or one above the other at a fold laid flat, where the room has
 * space for both; otherwise the supporting pane over the main content in a sheet, from the bottom in a Compact room,
 * or in the main content's place, as [presentation] says.
 */
private fun arrangementOf(
    box: PantrixWindow,
    folds: FoldsInNode,
    rules: SupportingRules,
    presentation: SupportingPanePresentation
): Arrangement {
    val fold = folds.separatingFold
    return when {
        fold?.orientation == FoldOrientation.Vertical -> Arrangement.SideBySide
        fold?.orientation == FoldOrientation.Horizontal -> Arrangement.Stacked
        rules.besideIn(box) && rules.fitsBeside(box.size.width) -> Arrangement.SideBySide
        presentation == SupportingPanePresentation.Pane -> Arrangement.InPlace
        box.widthClass == WindowWidthClass.Compact -> Arrangement.BottomSheet
        else -> Arrangement.SideSheet
    }
}

/**
 * The panes laid out as [arrangement] has them, the back handlers of the supporting pane over the main content, and
 * the moves of a keyboard's focus as it opens and closes.
 */
@Composable
private fun SupportingPanes(
    state: SupportingPaneState,
    arrangement: Arrangement,
    box: PantrixWindow,
    folds: FoldsInNode,
    rules: SupportingRules,
    tags: SupportingTags,
    main: @Composable SupportingPaneScope.() -> Unit,
    supporting: @Composable SupportingPaneScope.() -> Unit,
    titles: SupportingTitles,
    resizable: Boolean,
    handleColors: PaneHandleColors
) {
    val beside = arrangement.isBeside
    SideEffect { state.isBeside = beside }
    // A supporting pane open over the main content stays in view as the room grows to have space beside it.
    LaunchedEffect(state, beside) { if (beside) state.cameBeside() }
    val focus = remember { SupportingFocus() }
    val placing = SupportingPlacing(
        arrangement,
        shownBeside = state.isShownBeside,
        openOver = state.isOpenOver,
        atStart = rules.atStart
    )
    val scope = SupportingScope(state, placing.place, placing.supportingPlaced)
    val shown = rememberShownPane(
        selected = if (placing.inPlace && state.isOpenOver) SUPPORTING_KEY else null,
        single = placing.inPlace,
        onOpened = { if (focus.inMain) focus.supporting.requestFocus() },
        onClosed = { if (focus.inSupporting) focus.main.requestFocus() }
    )
    val sheet = rememberScaffoldSheet(placing.sheetOpen, shown = null, inSheet = placing.inSheet, focus = focus)
    BackAndFocus(state, placing, shown, focus)
    val sheetStyle = PantrixTheme.style(SheetStyle)
    val policy = remember(placing, shown.opening, shown.key != null, shown.slide, folds, rules, resizable, sheet) {
        SupportingMeasurePolicy(
            placing = placing,
            shown = shown,
            folds = folds,
            rules = rules,
            handle = resizable,
            sheet = placing.sheetEdge?.let { SheetRoom(sheet, it, sheetStyle.margin) }
        )
    }
    val parts = SupportingParts(state, scope, focus, shown, sheet, tags, titles, placing)
    Layout(
        contents = listOf(
            { MainSlot(parts, main) },
            { if (resizable && placing.shownBeside) SupportingHandle(state, box, rules, tags.handle, handleColors) },
            { SupportingSlot(parts, sheetStyle, supporting) },
            { if (placing.inSheet && sheet.isComposed) SheetScrim(sheet, tags.scrim, onClose = state::hide) }
        ),
        modifier = Modifier.clipWhileSliding(shown.slide),
        measurePolicy = policy
    )
}

/**
 * Back while the supporting pane is over the main content: in its place, following a gesture's progress, or in the
 * sheet. Each handler is registered again as the pane opens, so that of several scaffolds on a screen, back closes
 * what was opened last. And the focus a keyboard had in the supporting pane, put away beside the main content, given
 * to the main content.
 */
@Composable
private fun BackAndFocus(
    state: SupportingPaneState,
    placing: SupportingPlacing,
    shown: ShownPane,
    focus: SupportingFocus
) {
    key(state.isOpenOver) {
        BackWithSlide(slide = shown.slide, enabled = placing.inPlace && state.isOpenOver, onBack = state::hide)
    }
    key(placing.sheetOpen) { CloseOnBack(enabled = placing.sheetOpen, onBack = state::hide) }
    val putAway = placing.arrangement.isBeside && !placing.supportingPlaced
    LaunchedEffect(focus, putAway) { if (putAway && focus.inSupporting) focus.main.requestFocus() }
}

/** The main content's slot: the main content, in a pane named by its title. */
@Composable
private fun MainSlot(
    parts: SupportingParts,
    main: @Composable SupportingPaneScope.() -> Unit
) {
    val focus = parts.focus
    ScaffoldPane(
        tag = parts.tags.main,
        requester = focus.main,
        onFocus = { focus.inMain = it },
        title = parts.titles.main,
        behind = parts.placing.sheetOpen,
        sheetRequester = focus.supporting
    ) {
        parts.scope.main()
    }
}

/**
 * The supporting pane's slot: one composition wherever it is, beside the main content, in the sheet over it or in its
 * place, and while it is hidden. In the main content's place it is drawn on the screen's ground while it slides over
 * the main content, and only then.
 */
@Composable
private fun SupportingSlot(
    parts: SupportingParts,
    style: SheetStyle,
    supporting: @Composable SupportingPaneScope.() -> Unit
) {
    val placing = parts.placing
    val ground = PantrixTheme.colors.background
    SheetPane(
        inSheet = placing.inSheet,
        edge = placing.sheetEdge ?: SheetEdge.End,
        title = parts.titles.supporting,
        style = style,
        sheet = parts.sheet,
        tag = parts.tags.supporting,
        closeTag = parts.tags.close,
        requester = parts.focus.supporting,
        onFocus = { parts.focus.inSupporting = it },
        trap = placing.sheetOpen,
        onClose = parts.state::hide,
        modifier = if (placing.inPlace) Modifier.slidingGround(parts.shown.slide, ground) else Modifier
    ) {
        parts.scope.supporting()
    }
}

/** The handle in the gap between the main content and the supporting pane, by which the supporting pane is resized. */
@Composable
private fun SupportingHandle(
    state: SupportingPaneState,
    box: PantrixWindow,
    rules: SupportingRules,
    tag: String?,
    colors: PaneHandleColors
) {
    val style = rules.style
    PaneHandle(
        span = { rules.supportingSpan(box.size.width) },
        onWidth = { state.supportingWidth = it.dp },
        room = { box.size.width.value },
        growsTowardsEnd = false,
        name = PantrixTheme.strings.supportingPaneWidth,
        look = HandleLook(width = style.handleWidth, height = style.handleHeight, target = style.handleTarget),
        tag = tag,
        colors = colors
    )
}

/** How the panes stand in the room. */
private enum class Arrangement(val isBeside: Boolean) {
    /** Side by side: the main content at the start, the supporting pane at the end. */
    SideBySide(isBeside = true),

    /** One above the other, at a fold laid flat: the main content above it, the supporting pane below. */
    Stacked(isBeside = true),

    /** The supporting pane in a sheet over the main content, from the bottom. */
    BottomSheet(isBeside = false),

    /** The supporting pane in a sheet over the main content, from the end. */
    SideSheet(isBeside = false),

    /** The supporting pane in the main content's place. */
    InPlace(isBeside = false)
}

/**
 * Where the supporting pane is for [arrangement], and whether it is in view: beside the main content while
 * [shownBeside], over it or in its place while [openOver].
 */
private data class SupportingPlacing(
    val arrangement: Arrangement,
    val shownBeside: Boolean,
    val openOver: Boolean,
    val atStart: Boolean = false
) {
    val inSheet: Boolean get() = arrangement == Arrangement.BottomSheet || arrangement == Arrangement.SideSheet
    val inPlace: Boolean get() = arrangement == Arrangement.InPlace
    val sheetOpen: Boolean get() = inSheet && openOver

    /** The edge the sheet lies along, where the supporting pane is in one. */
    val sheetEdge: SheetEdge?
        get() = when (arrangement) {
            Arrangement.BottomSheet -> SheetEdge.Bottom
            Arrangement.SideSheet -> if (atStart) SheetEdge.Start else SheetEdge.End
            else -> null
        }

    /** Whether the supporting pane is in view: beside the main content, or below it at a fold, or over it. */
    val supportingPlaced: Boolean get() = if (arrangement.isBeside) shownBeside else openOver

    val place: SupportingPanePlace
        get() = when {
            arrangement.isBeside -> SupportingPanePlace.Beside
            inSheet -> SupportingPanePlace.Sheet
            else -> SupportingPanePlace.InPlaceOfMain
        }
}

/** The scope each pane is told: the state, and where the supporting pane is. */
private class SupportingScope(
    override val state: SupportingPaneState,
    override val supportingPlace: SupportingPanePlace,
    override val isSupportingShown: Boolean
) : SupportingPaneScope

/** What the panes' slots are drawn from: the scaffold's state, what the panes are told and named, and the sheet. */
private class SupportingParts(
    val state: SupportingPaneState,
    val scope: SupportingScope,
    val focus: SupportingFocus,
    val shown: ShownPane,
    val sheet: ScaffoldSheet,
    val tags: SupportingTags,
    val titles: SupportingTitles,
    val placing: SupportingPlacing
)

/** The automation tags of the panes, the handle, and the sheet's scrim and close button. */
private class SupportingTags(
    val main: String?,
    val supporting: String?,
    val handle: String?,
    val scrim: String?,
    val close: String?
)

/** What each pane is called: for TalkBack, and the supporting pane's in its sheet's header. */
private class SupportingTitles(
    val main: String?,
    val supporting: String?
)

/**
 * Which pane has the focus, and the requesters that move it into a pane: into the supporting pane as it opens over
 * the main content, and back to the main content as it closes.
 */
private class SupportingFocus : SheetFocus {
    val main = FocusRequester()
    val supporting = FocusRequester()
    var inMain = false
    var inSupporting = false
    override val inPanes: Boolean get() = inMain
    override val inSheet: Boolean get() = inSupporting

    override fun intoSheet() {
        supporting.requestFocus()
    }

    override fun backToPanes() {
        main.requestFocus()
    }
}

/** The widths the supporting pane is kept between, and the gap: in dp. */
private data class SupportingRules(
    val wanted: Dp,
    val gap: Dp,
    val style: SupportingPaneScaffoldStyle
) {
    /** The supporting pane's width in a room [room] wide, and the least and most a drag may make it, in dp. */
    fun supportingSpan(room: Dp): PaneSpan = paneSpan(
        room = room.value,
        wanted = wanted.value,
        gap = gap.value,
        least = style.minSupportingWidth.value,
        otherLeast = style.minMainWidth.value,
        extra = 0f
    )

    /** Whether a room [room] wide has space for both panes at their narrowest. */
    fun fitsBeside(room: Dp): Boolean =
        room.value - gap.value - style.minSupportingWidth.value >= style.minMainWidth.value

    /** Whether the supporting pane stands at the main content's start. */
    val atStart: Boolean get() = style.side == SupportingPaneSide.Start

    /**
     * Whether [box] has room for two panes by its width class, the style's `besideFrom` or wider, or by an upright fold
     * that parts it.
     */
    fun besideIn(box: PantrixWindow): Boolean {
        val from = style.besideFrom ?: WindowWidthClass.Expanded
        return box.paneCount(2) > 1 || box.widthClass.ordinal >= from.ordinal
    }
}

/**
 * Measures the panes for the room: side by side, or one above the other at a fold, where the supporting pane is
 * shown beside; the main content alone where it is hidden, with the sheet over it where it is shown in one; and in
 * the main content's place, each as large as the room and one placed at a time but while the supporting pane slides.
 */
private class SupportingMeasurePolicy(
    private val placing: SupportingPlacing,
    private val shown: ShownPane,
    private val folds: FoldsInNode,
    private val rules: SupportingRules,
    private val handle: Boolean,
    private val sheet: SheetRoom?
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        check(constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            "PantrixSupportingPaneScaffold lays out a bounded room: give it a width and a height"
        }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val arrangement = placing.arrangement
        return when {
            arrangement == Arrangement.InPlace -> inPlace(measurables, width, height)
            arrangement.isBeside && placing.shownBeside -> twoPanes(measurables, width, height)
            else -> alone(measurables, width, height)
        }
    }

    /** The main content alone, as large as the room, and the sheet over it where the supporting pane is in one. */
    private fun MeasureScope.alone(
        measurables: List<List<Measurable>>,
        width: Int,
        height: Int
    ): MeasureResult {
        val side = rules.style.supportingWidth
        val pane = measurables[SUPPORTING]
        val over = sheet?.let { sheetOver(it, measurables[SCRIM], pane, width, height, side) } ?: {}
        val main = measurables[MAIN].map { it.measure(Constraints.fixed(width, height)) }
        return layout(width, height) {
            main.forEach { it.place(0, 0) }
            over()
        }
    }

    /**
     * The supporting pane in the main content's place: each as large as the room. The supporting pane is placed where
     * it has slid to, and the main content under it while it is off its place or not shown.
     */
    private fun MeasureScope.inPlace(
        measurables: List<List<Measurable>>,
        width: Int,
        height: Int
    ): MeasureResult {
        val whole = Constraints.fixed(width, height)
        val main = measurables[MAIN].map { it.measure(whole) }
        val supporting = measurables[SUPPORTING].map { it.measure(whole) }
        return layout(width, height) {
            val open = shown.key != null
            val moved = if (shown.opening) 1f else shown.slide.offset.value
            if (!open || moved > 0f) main.forEach { it.place(0, 0) }
            val towards = if (rules.atStart) -1f else 1f
            if (open) supporting.forEach { it.placeRelative((towards * moved * width).roundToInt(), 0) }
        }
    }

    /** Both panes, side by side or one above the other, and the handle in the middle of the gap. */
    private fun MeasureScope.twoPanes(
        measurables: List<List<Measurable>>,
        width: Int,
        height: Int
    ): MeasureResult {
        val stacked = placing.arrangement == Arrangement.Stacked
        val spans = if (stacked) stackedSpans(height) else sideSpans(width)

        fun measured(
            pane: Int,
            span: Span
        ) = measurables[pane].map {
            it.measure(if (stacked) Constraints.fixed(width, span.length) else Constraints.fixed(span.length, height))
        }
        val main = measured(MAIN, spans.first)
        val supporting = measured(SUPPORTING, spans.second)
        val target = rules.style.handleTarget.roundToPx()
        val grip = if (handle && !stacked) {
            measurables[HANDLE].map { it.measure(Constraints.fixed(target, height)) }
        } else {
            emptyList()
        }
        return layout(width, height) {
            if (stacked) {
                main.forEach { it.place(0, spans.first.start) }
                supporting.forEach { it.place(0, spans.second.start) }
            } else {
                main.forEach { it.place(spans.first.start, 0) }
                supporting.forEach { it.place(spans.second.start, 0) }
                val middle = spans.middle
                grip.forEach { it.place(middle - target / 2, 0, zIndex = HANDLE_LAYER) }
            }
        }
    }

    /**
     * Where the panes are side by side in a room [width] pixels wide, on the screen: the supporting pane as wide as
     * the rules keep it at the end, the main content in the rest past the gap, or each on its side of an upright fold.
     */
    private fun MeasureScope.sideSpans(width: Int): PaneSpans {
        val gap = rules.gap.roundToPx()
        val span = paneSpan(
            room = width.toFloat(),
            wanted = if (rules.wanted.value.isNaN()) Float.NaN else rules.wanted.toPx(),
            gap = gap.toFloat(),
            least = rules.style.minSupportingWidth.toPx(),
            otherLeast = rules.style.minMainWidth.toPx(),
            extra = 0f
        )
        val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Vertical }
        return twoPaneSpans(
            length = width,
            firstSize = FirstPane.Pixels(width - gap - span.width.roundToInt()),
            gap = gap,
            fold = fold?.let { clearStrip(it.bounds.left, it.bounds.right) },
            // The main content is the first pane: it is drawn after the supporting one where that stands at the start.
            reversed = (layoutDirection == LayoutDirection.Rtl) != rules.atStart
        )
    }

    /** Where the panes are one above the other in a room [height] pixels tall: on each side of the fold laid flat. */
    private fun MeasureScope.stackedSpans(height: Int): PaneSpans {
        val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Horizontal }
        return twoPaneSpans(
            length = height,
            firstSize = FirstPane.Share(HALF),
            gap = rules.gap.roundToPx(),
            fold = fold?.let { clearStrip(it.bounds.top, it.bounds.bottom) },
            reversed = false
        )
    }
}

/** The middle of the gap between the two panes side by side, where the handle stands. */
private val PaneSpans.middle: Int
    get() = if (first.start < second.start) (first.end + second.start) / 2 else (second.end + first.start) / 2

/** Where each pane's content is in the layout's contents, in the order of the focus and of TalkBack. */
private const val MAIN = 0
private const val HANDLE = 1
private const val SUPPORTING = 2
private const val SCRIM = 3

/** The key the supporting pane is shown under while it slides into the main content's place. */
private const val SUPPORTING_KEY = "supporting"

/** Half the room for each pane, where no fold says otherwise. */
private const val HALF = 0.5f
