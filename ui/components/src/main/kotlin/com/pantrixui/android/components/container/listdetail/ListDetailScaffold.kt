package com.pantrixui.android.components.container.listdetail

import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.Placeable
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

/** What each pane of a [PantrixListDetailScaffold] is told of the scaffold it is in. */
@Stable
public interface ListDetailScope {
    /** The scaffold's state: what a pane opens an item, shows the extra pane and goes back with. */
    public val state: ListDetailState

    /**
     * How many panes the scaffold has room for side by side: one, two, or three where it was given an extra pane and
     * its room is Large or wider.
     */
    public val paneCount: Int

    /**
     * Whether the scaffold shows one pane at a time, the detail in the list's place: then the detail's own bar shows a
     * back button that calls [ListDetailState.back].
     */
    public val isSinglePane: Boolean

    /**
     * Whether the extra pane is shown over the detail, in the scaffold's side sheet with a title and a close button of
     * its own, and not beside it: an extra pane that draws its own header leaves it out then.
     */
    public val isExtraInSheet: Boolean
}

/**
 * A list and the detail of the item opened in it: side by side where the room has space for both, the detail in the
 * list's place where it has not, and an extra pane beside the detail, or over it in a side sheet of the scaffold's.
 *
 * - **How many panes.** The scaffold counts its own room, not the window's: one pane in a Compact or Medium room, two
 *   from Expanded on, three from Large on where an [extra] pane is given. The style's `besideFrom` starts the two from
 *   another class: a narrower one, where each has its least width, or a wider one, up to which there is one pane. A
 *   fold that divides the room upright, a foldable held like a book, makes two panes at any width, and the list and
 *   the detail meet at the fold. One that lies flat, a foldable opened all the way, makes two where each has its least
 *   width, the style's `minListWidth` and `minDetailWidth`: beside a rail such a screen leaves the scaffold less than
 *   an Expanded room.
 * - **One pane.** No item open shows the list; [ListDetailState.select] opens the detail in its place, sliding in from
 *   the end. The back button, the back gesture and Escape call [ListDetailState.back]: the detail slides away,
 *   following the back gesture's progress as the finger moves, and the list comes back. Of several scaffolds on one
 *   screen, back closes the detail opened last. A keyboard's focus goes with the pane shown: into the detail an item
 *   opened from the list, and back to that item. While the detail slides it is drawn on the theme's background, so
 *   that it covers the list under it.
 * - **Two panes.** The list is the style's `listWidth` wide at the start, the detail takes the rest past the gap, and
 *   back is the app's: the scaffold leaves it alone. With no item open the detail pane shows [emptyDetail].
 * - **Resizable.** With [resizable] a handle stands in the gap: a drag, the arrow keys and TalkBack's adjusting make
 *   the list wider and narrower, between the style's `minListWidth` and where the detail would be narrower than
 *   `minDetailWidth`. A mouse over it shows a pointer that resizes (`PantrixPointerIcons.ResizeHorizontal`). The
 *   width is kept in [ListDetailState.listWidth]. A fold places the panes itself, and there is no handle then. The
 *   handle's bar is drawn in [handleColors]. Its strip is a finger wide and lies over the panes' edges where the gap
 *   is narrower: a touch on it reaches the pane under it too, so that a tap there is the pane's and only a drag moves
 *   the handle. A mouse on the strip is the handle's alone.
 * - **Extra pane.** [ListDetailState.showExtra] shows [extra] beside the detail where there is room for three panes.
 *   Elsewhere it slides in from the end over the detail, in a side sheet drawn in the scaffold's own room: under
 *   [extraTitle] and a close button, over a scrim that a press closes, as back and Escape do. A keyboard's focus
 *   moves into it and stays there until it closes. In both places it is given a bounded height and scrolls what it
 *   holds itself, and it is one composition: what it remembers is kept as the room changes from one to the other.
 * - **Each pane a window.** What a pane holds is told the pane as its window: `PantrixTheme.window`, its classes and
 *   `PantrixTheme.layout` answer for the pane's room, so that a list in a narrow pane lays itself out as on a phone.
 *   The posture stays the window's, and a fold is found where it crosses a pane.
 * - **TalkBack.** Each pane is read as one group. [listTitle], [detailTitle] and [extraTitle] name the panes, which
 *   TalkBack says as they come into view.
 * - **Kept state.** The list and the detail stay where they are in the composition as the room changes between one
 *   pane and two: a list's scroll and a detail's text are kept. A pane that is not shown is not placed, so a keyboard
 *   and TalkBack skip it.
 * - **Reduced motion.** The detail appears and leaves at once.
 * - **Reading direction.** The list is at the start, on the right where the language is read from right to left, and
 *   the detail slides in from the left there.
 * - **Automation.** The scaffold is tagged `ListDetailScaffold_<tagKey>`, its panes `ListDetailList_<tagKey>`,
 *   `ListDetailDetail_<tagKey>` and `ListDetailExtra_<tagKey>`, the handle `ListDetailHandle_<tagKey>`, and the side
 *   sheet's scrim and close button `ListDetailScrim_<tagKey>` and `ListDetailClose_<tagKey>`.
 *
 * The scaffold takes the room it is given, which is to be bounded both ways: `Modifier.fillMaxSize()` on a screen.
 *
 * @param state what is open: [rememberListDetailState] keeps it across a change of configuration.
 * @param list the list. It opens an item with [ListDetailState.select].
 * @param detail the detail of the item whose key it is given. A new key composes it anew.
 * @param modifier the room the panes have.
 * @param emptyDetail shown in the detail pane beside the list while no item is open: "Choose a message". Nothing is
 *   shown there without it.
 * @param extra a third pane for the open item, beside its detail: the contact's history, a file's properties. Shown
 *   once [ListDetailState.showExtra] is called.
 * @param listTitle what the list is called, for TalkBack as it comes into view: "Inbox".
 * @param detailTitle what the detail of the item whose key it is given is called, for TalkBack as it comes into view:
 *   the message's subject.
 * @param extraTitle what the extra pane is called: the title of the side sheet it is shown in over the detail, and for
 *   TalkBack as it comes into view.
 * @param resizable whether a handle between the list and the detail makes the list wider and narrower.
 * @param style the scaffold's widths, on top of the theme's.
 * @param handleColors the colours of the handle's bar where the scaffold is [resizable], each one left out the theme's.
 * @param tagKey the key of the scaffold's automation tags.
 */
@PantrixComponent(
    name = "ListDetailScaffold",
    category = "container",
    description = "A list and the detail of its open item: side by side where there is room, one at a time where not.",
    keywords = ["master detail", "split view", "list and detail", "two pane", "inbox layout"]
)
@PantrixExample(
    title = "An inbox",
    code = """
val inbox = rememberListDetailState()
PantrixListDetailScaffold(
    state = inbox,
    list = { Messages(onOpen = { id -> inbox.select(id) }) },
    detail = { id ->
        Message(id, onBack = if (isSinglePane) ({ inbox.back() }) else null)
    },
    modifier = Modifier.fillMaxSize(),
    emptyDetail = { PantrixText("Choose a message") }
)
"""
)
@PantrixExample(
    title = "Contacts with their history beside them, and a list that can be resized",
    code = """
val contacts = rememberListDetailState()
PantrixListDetailScaffold(
    state = contacts,
    list = { ContactList(onOpen = { id -> contacts.select(id) }) },
    detail = { id -> Contact(id, onHistory = { contacts.showExtra() }) },
    modifier = Modifier.fillMaxSize(),
    extra = { id -> History(id, showHeader = !isExtraInSheet) },
    extraTitle = "History",
    resizable = true
)
"""
)
@Composable
public fun PantrixListDetailScaffold(
    state: ListDetailState,
    list: @Composable ListDetailScope.() -> Unit,
    detail: @Composable ListDetailScope.(key: String) -> Unit,
    modifier: Modifier = Modifier,
    emptyDetail: (@Composable ListDetailScope.() -> Unit)? = null,
    extra: (@Composable ListDetailScope.(key: String) -> Unit)? = null,
    listTitle: String? = null,
    detailTitle: ((key: String) -> String)? = null,
    extraTitle: String? = null,
    resizable: Boolean = false,
    style: ListDetailScaffoldStyle? = null,
    handleColors: PaneHandleColors? = null,
    tagKey: String? = null
) {
    val resolved = PantrixTheme.style(ListDetailScaffoldStyle, style)
    val tags = ScaffoldTags(
        list = rememberPantrixTestTag("ListDetailList", tagKey),
        detail = rememberPantrixTestTag("ListDetailDetail", tagKey),
        extra = rememberPantrixTestTag("ListDetailExtra", tagKey),
        handle = rememberPantrixTestTag("ListDetailHandle", tagKey),
        scrim = rememberPantrixTestTag("ListDetailScrim", tagKey),
        close = rememberPantrixTestTag("ListDetailClose", tagKey)
    )
    val tag = rememberPantrixTestTag("ListDetailScaffold", tagKey)
    val folds = rememberFoldsInNode()
    BoxWithPantrixWindow(modifier = modifier.then(folds.modifier).pantrixTestTag(tag)) { box ->
        val upright = folds.separatingFold?.orientation == FoldOrientation.Vertical
        val gap = resolved.gap.takeOrElse { PantrixTheme.layout.gutter }
        // Where each of the two has its least width.
        val roomy = box.size.width >= resolved.minListWidth + gap + resolved.minDetailWidth
        ScaffoldPanes(
            state = state,
            panes = panesIn(box, folds, resolved, roomy, most = if (extra != null) THREE_PANES else 2),
            box = box,
            folds = folds,
            style = resolved,
            tags = tags,
            list = list,
            detail = detail,
            emptyDetail = emptyDetail,
            extra = extra,
            titles = PaneTitles(list = listTitle, detail = detailTitle, extra = extraTitle),
            resizable = resizable && !upright,
            handleColors = handleColors.orTheme()
        )
    }
}

/**
 * How many panes stand side by side in [box], [most] at the most: one up to the style's `besideFrom`, and from there on
 * as many as its class says, and two at the least where it is [roomy]. An upright fold makes two at the least whatever
 * the class: one that divides the room, at any width; one that lies flat and divides nothing, where it is [roomy].
 */
private fun panesIn(
    box: PantrixWindow,
    folds: FoldsInNode,
    style: ListDetailScaffoldStyle,
    roomy: Boolean,
    most: Int
): Int {
    val from = style.besideFrom ?: WindowWidthClass.Expanded
    val wide = box.widthClass.ordinal >= from.ordinal
    val folded = folds.folds.any { it.orientation == FoldOrientation.Vertical && (it.isSeparating || roomy) }
    val byClass = if (wide) box.paneCount(most) else 1
    return if (folded || (wide && roomy)) maxOf(byClass, 2) else byClass
}

/**
 * The panes laid out for [panes] side by side, the back handlers of one pane at a time and of the side sheet, and the
 * extra pane beside the detail or in the sheet.
 */
@Composable
private fun ScaffoldPanes(
    state: ListDetailState,
    panes: Int,
    box: PantrixWindow,
    folds: FoldsInNode,
    style: ListDetailScaffoldStyle,
    tags: ScaffoldTags,
    list: @Composable ListDetailScope.() -> Unit,
    detail: @Composable ListDetailScope.(key: String) -> Unit,
    emptyDetail: (@Composable ListDetailScope.() -> Unit)?,
    extra: (@Composable ListDetailScope.(key: String) -> Unit)?,
    titles: PaneTitles,
    resizable: Boolean,
    handleColors: PaneHandleColors
) {
    val scope = remember(state, panes) { ScaffoldScope(state, panes) }
    val focus = remember { PaneFocus() }
    val shown = rememberShownPane(
        selected = state.selectedKey,
        single = panes == 1,
        onOpened = { if (focus.inList) focus.detail.requestFocus() },
        onClosed = { if (focus.inDetail) focus.list.requestFocus() }
    )
    // Registered again for each item opened: of several scaffolds on a screen, back closes the detail opened last.
    key(state.selectedKey) {
        BackWithSlide(slide = shown.slide, enabled = panes == 1 && state.selectedKey != null, onBack = state::back)
    }
    val placing = PanePlacement(panes, extra != null, shown.key != null, state.isExtraVisible)
    val sheet = rememberScaffoldSheet(placing.sheetOpen, shown = shown.key, inSheet = placing.inSheet, focus = focus)
    // After the list's, and again as the sheet opens, so that back closes the sheet before the detail.
    key(placing.sheetOpen) { CloseOnBack(enabled = placing.behind, onBack = state::hideExtra) }
    val room = RoomRules(
        wanted = state.listWidth.takeOrElse { style.listWidth },
        gap = style.gap.takeOrElse { PantrixTheme.layout.gutter },
        style = style
    )
    val sheetStyle = PantrixTheme.style(SheetStyle)
    val policy = rememberMeasurePolicy(panes, shown, placing, folds, room, resizable, sheet, sheetStyle.margin)
    val parts = PaneParts(state, scope, focus, shown, sheet, tags, titles, placing)
    Layout(
        contents = listOf(
            { ListSlot(parts, list) },
            {
                if (resizable && panes > 1) {
                    ListHandle(state, box, room, placing.extraBeside, style, tags.handle, handleColors)
                }
            },
            { DetailSlot(parts, detail, emptyDetail) },
            { if (extra != null) ExtraSlot(parts, sheetStyle, extra) },
            { if (placing.inSheet && sheet.isComposed) SheetScrim(sheet, tags.scrim, onClose = state::hideExtra) }
        ),
        modifier = Modifier.clipWhileSliding(shown.slide),
        measurePolicy = policy
    )
}

/** The measure policy for the panes as they stand, made again when what it measures by changes. */
@Composable
private fun rememberMeasurePolicy(
    panes: Int,
    shown: ShownPane,
    placing: PanePlacement,
    folds: FoldsInNode,
    room: RoomRules,
    handle: Boolean,
    sheet: ScaffoldSheet,
    sheetMargin: Dp
): ScaffoldMeasurePolicy = remember(
    panes,
    shown.opening,
    shown.key != null,
    shown.slide,
    placing.extraBeside,
    placing.inSheet,
    folds,
    room,
    handle,
    sheet,
    sheetMargin
) {
    ScaffoldMeasurePolicy(
        panes = panes,
        shown = shown,
        extraBeside = placing.extraBeside,
        folds = folds,
        room = room,
        handle = handle,
        sheet = if (placing.inSheet) SheetRoom(sheet, SheetEdge.End, sheetMargin) else null
    )
}

/** The list's slot: the list, in a pane named by the list's title. */
@Composable
private fun ListSlot(
    parts: PaneParts,
    list: @Composable ListDetailScope.() -> Unit
) {
    val focus = parts.focus
    ScaffoldPane(
        tag = parts.tags.list,
        requester = focus.list,
        onFocus = { focus.inList = it },
        title = parts.titles.list,
        behind = parts.placing.behind,
        sheetRequester = focus.extra
    ) {
        parts.scope.list()
    }
}

/**
 * The detail's slot: the open item's detail, composed anew for another item, or beside the list with none open the
 * empty detail. In one pane it is drawn on the screen's ground while it slides over the list, and only then.
 */
@Composable
private fun DetailSlot(
    parts: PaneParts,
    detail: @Composable ListDetailScope.(key: String) -> Unit,
    emptyDetail: (@Composable ListDetailScope.() -> Unit)?
) {
    val key = parts.shown.key
    val single = parts.placing.single
    val ground = PantrixTheme.colors.background
    ScaffoldPane(
        tag = parts.tags.detail,
        requester = parts.focus.detail,
        onFocus = { parts.focus.inDetail = it },
        title = key?.let { parts.titles.detail?.invoke(it) },
        behind = parts.placing.behind,
        sheetRequester = parts.focus.extra,
        modifier = if (single) Modifier.slidingGround(parts.shown.slide, ground) else Modifier
    ) {
        when {
            key != null -> key(key) { parts.scope.detail(key) }
            !single -> emptyDetail?.invoke(parts.scope)
        }
    }
}

/**
 * The extra pane's slot: one composition, beside the detail or in the side sheet over it, for the item the sheet was
 * last shown for, while it is beside the detail or the sheet is composed.
 */
@Composable
private fun ExtraSlot(
    parts: PaneParts,
    style: SheetStyle,
    extra: @Composable ListDetailScope.(key: String) -> Unit
) {
    val key = parts.sheet.key ?: return
    val placing = parts.placing
    if (!placing.extraBeside && !(placing.inSheet && parts.sheet.isComposed)) return
    SheetPane(
        inSheet = placing.inSheet,
        edge = SheetEdge.End,
        title = parts.titles.extra,
        style = style,
        sheet = parts.sheet,
        tag = parts.tags.extra,
        closeTag = parts.tags.close,
        requester = parts.focus.extra,
        onFocus = { parts.focus.inExtra = it },
        trap = placing.behind,
        onClose = parts.state::hideExtra
    ) {
        key(key) { parts.scope.extra(key) }
    }
}

/** The handle in the gap between the list and the detail, by which the list is made wider and narrower. */
@Composable
private fun ListHandle(
    state: ListDetailState,
    box: PantrixWindow,
    room: RoomRules,
    extraBeside: Boolean,
    style: ListDetailScaffoldStyle,
    tag: String?,
    colors: PaneHandleColors
) {
    PaneHandle(
        span = { room.listSpan(box.size.width, extraBeside) },
        onWidth = { state.listWidth = it.dp },
        room = { box.size.width.value },
        growsTowardsEnd = true,
        name = PantrixTheme.strings.listWidth,
        look = HandleLook(width = style.handleWidth, height = style.handleHeight, target = style.handleTarget),
        tag = tag,
        colors = colors
    )
}

/** The scope each pane is told: the state, and how many panes there is room for. */
private class ScaffoldScope(
    override val state: ListDetailState,
    override val paneCount: Int
) : ListDetailScope {
    override val isSinglePane: Boolean get() = paneCount == 1
    override val isExtraInSheet: Boolean get() = paneCount < THREE_PANES
}

/**
 * Where the panes stand for [panes] side by side: one at a time or not, the extra pane beside the detail or in the
 * side sheet, and whether the sheet is open over the list and the detail, which are then [behind] it.
 */
private class PanePlacement(
    panes: Int,
    hasExtra: Boolean,
    hasDetail: Boolean,
    extraVisible: Boolean
) {
    val single = panes == 1
    val inSheet = hasExtra && panes < THREE_PANES
    val sheetOpen = extraVisible && hasDetail
    val extraBeside = hasExtra && panes == THREE_PANES && sheetOpen
    val behind = inSheet && sheetOpen
}

/** What the panes' slots are drawn from: the scaffold's state, what the panes are told and named, and the sheet. */
private class PaneParts(
    val state: ListDetailState,
    val scope: ScaffoldScope,
    val focus: PaneFocus,
    val shown: ShownPane,
    val sheet: ScaffoldSheet,
    val tags: ScaffoldTags,
    val titles: PaneTitles,
    val placing: PanePlacement
)

/** The automation tags of the panes, the handle, and the side sheet's scrim and close button. */
private class ScaffoldTags(
    val list: String?,
    val detail: String?,
    val extra: String?,
    val handle: String?,
    val scrim: String?,
    val close: String?
)

/** What each pane is called: for TalkBack, and the extra pane's in its side sheet's header. */
private class PaneTitles(
    val list: String?,
    val detail: ((key: String) -> String)?,
    val extra: String?
)

/**
 * Which pane has the focus, and the requesters that move it into a pane: into the extra pane's side sheet as it opens
 * over the list or the detail, and back to the detail as it closes.
 */
private class PaneFocus : SheetFocus {
    val list = FocusRequester()
    val detail = FocusRequester()
    val extra = FocusRequester()
    var inList = false
    var inDetail = false
    var inExtra = false
    override val inPanes: Boolean get() = inList || inDetail
    override val inSheet: Boolean get() = inExtra

    override fun intoSheet() {
        extra.requestFocus()
    }

    override fun backToPanes() {
        detail.requestFocus()
    }
}

/** The widths the list is kept between, and the gap: in dp. */
private data class RoomRules(
    val wanted: Dp,
    val gap: Dp,
    val style: ListDetailScaffoldStyle
) {
    /** The list's width in a room [room] wide, and the least and most a drag may make it, in dp. */
    fun listSpan(
        room: Dp,
        extraBeside: Boolean
    ): PaneSpan = paneSpan(
        room = room.value,
        wanted = wanted.value,
        gap = gap.value,
        least = style.minListWidth.value,
        otherLeast = style.minDetailWidth.value,
        extra = if (extraBeside) style.extraWidth.value + gap.value else 0f
    )
}

/**
 * Measures the panes for the room: in one pane, the list and the detail each as large as the room, one placed at a
 * time but while the detail slides; in two or three, side by side, at the fold where one divides the room.
 */
private class ScaffoldMeasurePolicy(
    private val panes: Int,
    private val shown: ShownPane,
    private val extraBeside: Boolean,
    private val folds: FoldsInNode,
    private val room: RoomRules,
    private val handle: Boolean,
    private val sheet: SheetRoom?
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        check(constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            "PantrixListDetailScaffold lays out a bounded room: give it a width and a height"
        }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val over = sheetOf(measurables, width, height)
        return if (panes == 1) {
            onePane(measurables[LIST], measurables[DETAIL], width, height, over)
        } else {
            sideBySide(measurables, width, height, over)
        }
    }

    /**
     * The side sheet over the panes, where the extra pane is shown in one: as wide as the style's `extraWidth` and no
     * wider than leaves the sheet's margin of scrim at the start. Nothing where there is no sheet.
     */
    private fun MeasureScope.sheetOf(
        measurables: List<List<Measurable>>,
        width: Int,
        height: Int
    ): Placeable.PlacementScope.() -> Unit {
        val sheet = sheet ?: return {}
        return sheetOver(sheet, measurables[SCRIM], measurables[EXTRA], width, height, room.style.extraWidth)
    }

    /**
     * One pane: the list and the detail each as large as the room. The detail is placed where it has slid to, and the
     * list under it while the detail is off its place or there is none.
     */
    private fun MeasureScope.onePane(
        listPane: List<Measurable>,
        detailPane: List<Measurable>,
        width: Int,
        height: Int,
        over: Placeable.PlacementScope.() -> Unit
    ): MeasureResult {
        val whole = Constraints.fixed(width, height)
        val list = listPane.map { it.measure(whole) }
        val detail = detailPane.map { it.measure(whole) }
        return layout(width, height) {
            val hasDetail = shown.key != null
            val moved = if (shown.opening) 1f else shown.slide.offset.value
            if (!hasDetail || moved > 0f) list.forEach { it.place(0, 0) }
            if (hasDetail) detail.forEach { it.placeRelative((moved * width).roundToInt(), 0) }
            over()
        }
    }

    /** Two or three panes, side by side, where [spansOf] puts them, and the handle in the middle of the gap. */
    private fun MeasureScope.sideBySide(
        measurables: List<List<Measurable>>,
        width: Int,
        height: Int,
        over: Placeable.PlacementScope.() -> Unit
    ): MeasureResult {
        val spans = spansOf(width)

        fun measured(
            pane: Int,
            span: Span?
        ) = span?.let { at -> measurables[pane].map { it.measure(Constraints.fixed(at.length, height)) } }.orEmpty()
        val list = measured(LIST, spans.list)
        val detail = measured(DETAIL, spans.detail)
        val extra = measured(EXTRA, spans.extra)
        val target = room.style.handleTarget.roundToPx()
        val grip = if (spans.withHandle) measured(HANDLE, Span(0, target)) else emptyList()
        return layout(width, height) {
            list.forEach { it.place(spans.list.start, 0) }
            detail.forEach { it.place(spans.detail.start, 0) }
            extra.forEach { it.place(spans.extra?.start ?: 0, 0) }
            grip.forEach { it.place(spans.middle - target / 2, 0, zIndex = HANDLE_LAYER) }
            over()
        }
    }

    /**
     * Where the panes are in a room [width] pixels wide, on the screen: the list as wide as the rules keep it, or as
     * the fold that divides the room leaves it, the detail past the gap, and the extra pane at the end where it is
     * shown beside the detail.
     */
    private fun MeasureScope.spansOf(width: Int): SideSpans {
        val gap = room.gap.roundToPx()
        val extraWidth = if (extraBeside) room.style.extraWidth.roundToPx() else 0
        val span = paneSpan(
            room = width.toFloat(),
            wanted = if (room.wanted.value.isNaN()) Float.NaN else room.wanted.toPx(),
            gap = gap.toFloat(),
            least = room.style.minListWidth.toPx(),
            otherLeast = room.style.minDetailWidth.toPx(),
            extra = if (extraBeside) (extraWidth + gap).toFloat() else 0f
        )
        val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Vertical }
        val rightToLeft = layoutDirection == LayoutDirection.Rtl
        val two = twoPaneSpans(
            length = width,
            firstSize = FirstPane.Pixels(span.width.roundToInt()),
            gap = gap,
            fold = fold?.let { clearStrip(it.bounds.left, it.bounds.right) },
            reversed = rightToLeft
        )
        val (detail, extra) = if (extraBeside) two.second.split(extraWidth, gap, rightToLeft) else two.second to null
        return SideSpans(list = two.first, detail = detail, extra = extra, withHandle = handle && fold == null)
    }
}

/**
 * Where the panes stand side by side, on the screen. [withHandle] says whether the handle stands between them: not
 * where a fold places the panes, nor where the list is not resizable.
 */
private class SideSpans(
    val list: Span,
    val detail: Span,
    val extra: Span?,
    val withHandle: Boolean
) {
    /** The middle of the gap between the list and the detail, where the handle stands. */
    val middle: Int
        get() = if (list.start < detail.start) (list.end + detail.start) / 2 else (detail.end + list.start) / 2
}

/**
 * This stretch split into the detail's and the extra pane's, the extra pane [extra] pixels wide at the end past
 * [gap]: on the left where the row is read [rightToLeft].
 */
private fun Span.split(
    extra: Int,
    gap: Int,
    rightToLeft: Boolean
): Pair<Span, Span> {
    val wide = extra.coerceIn(0, (length - gap).coerceAtLeast(0))
    return if (rightToLeft) {
        val side = Span(start, start + wide)
        Span(side.end + gap, end) to side
    } else {
        val side = Span(end - wide, end)
        Span(start, side.start - gap) to side
    }
}

/** Where each pane's content is in the layout's contents, in the order of the focus and of TalkBack. */
private const val LIST = 0
private const val HANDLE = 1
private const val DETAIL = 2
private const val EXTRA = 3
private const val SCRIM = 4

/** The most panes the scaffold lays side by side: the list, the detail and the extra pane. */
private const val THREE_PANES = 3
