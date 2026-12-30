package com.pantrixui.android.components.data.datatable

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.checkbox.PantrixTriStateCheckbox
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The header of a table: a box that chooses every row where many can be chosen, and each column's name over it.
 *
 * @param all how many of the rows are chosen, or null for a table that has no box to choose them all with.
 * @param hasRows whether there is a row to choose.
 * @param resizing how a column is made wider: told its key and how much wider its end was made, in pixels, by a drag,
 *   by the keyboard, or by a screen reader.
 */
@Composable
internal fun <T> HeaderRow(
    frame: TableFrame<T>,
    sort: List<DataTableSort>,
    all: ToggleableState?,
    hasRows: Boolean,
    actions: TableActions<T>,
    resizing: Resizing
) {
    val look = frame.look
    val density = LocalDensity.current
    TableRow(
        frame = frame,
        minHeight = look.headerMinHeight,
        modifier = Modifier.background(look.paint.header).lineAlong(look, top = false),
        boxes = {
            if (look.selects != null) {
                if (all == null) Spacer(Modifier) else SelectAll(look, all, hasRows, actions.selectAll)
            }
            if (look.opens && !look.opensAtEnd) Spacer(Modifier)
        },
        endBoxes = { if (look.opensAtEnd) Spacer(Modifier) },
        cell = { placed ->
            val column = frame.column(placed)
            Box(propagateMinConstraints = true) {
                HeaderLabel(
                    look = look,
                    column = column,
                    sort = sort,
                    onSort = actions.sort,
                    modifier = Modifier.pantrixTestTag(look.tagOf("Header", column.key))
                )
                if (column.resizable) {
                    val least = column.minWidth.takeOrElse { look.style.columnMinWidth }
                    val span = with(density) {
                        val width = placed.width.toDp()
                        GripSpan(width.value, least.value, max(max(width, frame.geometry.viewport.toDp()), least).value)
                    }
                    Grip(look, column, span, resizing, Modifier.matchParentSize())
                }
            }
        }
    )
}

/**
 * A column's name, and the arrow of the order where the rows are in this column's: it points up where the smallest
 * comes first. A column that sorts is a button, which says how the rows are ordered by it now, and among how many
 * columns where there are several. The name and the arrow of a column the rows are in the order of are written in
 * the sorting header's colour and type.
 *
 * In a table the arrow stands after the name, and before it in a column that ends at its end, so that the name stays
 * over the values, unless the style places it after the name in every column. Its place is kept while there is no
 * arrow in it: a name does not move when its column is sorted. Under a pointer and with the focus it shows faintly
 * which way a press would order the rows; where the style marks every column that sorts, a mark of both ways stands
 * in its place.
 *
 * Over the list a name stands over no value and the strip is short of room: the arrow is there only while the
 * records are in the column's order, always after the name, and no place is kept for one that is not there.
 *
 * A column's subtitle stands under its name in a table, in the caption's type and the name's colour: the header's
 * name is quiet already, and a fainter one would not read on a tone's fill. Over the list it is left out.
 *
 * The header of a column with a tone lies on the soft fill of the tone's role, and is written in the colour the
 * theme pairs with that fill.
 *
 * @param fitted whether this is a column's header in a table: it is cut to the width the header is given, and a
 *   screen reader is told that it is a heading, which is the nearest thing to a column's header it knows. Over the
 *   list the names stand in a strip that scrolls, where each is as wide as it is written and is a button that
 *   orders the records, and no more.
 */
@Composable
internal fun HeaderLabel(
    look: TableLook,
    column: DataTableColumn<*>,
    sort: List<DataTableSort>,
    onSort: ((columnKey: String) -> Unit)?,
    modifier: Modifier = Modifier,
    fitted: Boolean = true
) {
    val tone = column.tone?.of(PantrixTheme.colors)
    val band = tone?.container ?: Color.Unspecified
    val place = sort.indexOfFirst { it.columnKey == column.key }
    val sorted = sort.getOrNull(place)
    val ink = tone?.onContainer ?: if (sorted != null) look.paint.sortedHeaderInk else look.paint.headerInk
    val type = if (sorted != null) look.sortedHeaderType else look.headerType
    val among = place.takeIf { sorted != null && sort.size > 1 }
    val source = remember { MutableInteractionSource() }
    val sorts = onSort != null && column.sorts
    val arrow = arrowOf(column, sorted, fitted, look.style.sortArrowPlace)
    Row(
        modifier = modifier
            .thenIf(band.isSpecified) { background(band) }
            .thenIf(sorts) {
                val paint = HeaderInk(ink, ring = tone?.onContainer ?: look.paint.headerRing)
                sortsAtAPress(source, paint, sorted, among, heading = fitted) { onSort?.invoke(column.key) }
            }
            .padding(horizontal = look.style.cellPadding, vertical = look.style.cellVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(ARROW_GAP, column.alignment),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (arrow == ArrowPlace.Before) SortArrow(look, sorted, among, source, ink)
        val subtitle = column.subtitle?.takeIf { fitted }
        val name = Modifier
            .thenIf(fitted) { weight(1f, fill = false) }
            // A name that is no button is the heading itself, read with its subtitle where it has one.
            .thenIf(fitted && !sorts) { semantics(mergeDescendants = subtitle != null) { heading() } }
        val align = column.alignment.asTextAlign()
        if (subtitle == null) {
            PantrixText(
                text = column.header,
                modifier = name,
                style = type,
                color = ink,
                textAlign = align,
                maxLines = 1
            )
        } else {
            Column(modifier = name, horizontalAlignment = column.alignment) {
                PantrixText(text = column.header, style = type, color = ink, textAlign = align, maxLines = 1)
                PantrixText(
                    text = subtitle,
                    style = PantrixTheme.typography.caption,
                    color = ink,
                    textAlign = align,
                    maxLines = 1
                )
            }
        }
        if (arrow == ArrowPlace.After) SortArrow(look, sorted, among, source, ink)
    }
}

/** Where a header's arrow stands by its name. */
private enum class ArrowPlace {
    /** The header has no arrow, and keeps no place for one. */
    None,

    /** Before the name: in a table's column that ends at its end, where the style keeps the arrow inside. */
    Before,

    /** After the name. */
    After
}

/**
 * Where the arrow of [column] stands. In a table, where the header is [fitted] to its column, every column that
 * sorts has one, shown or not: after the name, and before it where the column ends at its end unless the style's
 * [place] is after the name. Over the list only a column the records are [sorted] by has one, after its name.
 */
private fun arrowOf(
    column: DataTableColumn<*>,
    sorted: DataTableSort?,
    fitted: Boolean,
    place: DataTableSortArrowPlace?
): ArrowPlace = when {
    !column.sorts -> ArrowPlace.None
    !fitted -> if (sorted == null) ArrowPlace.None else ArrowPlace.After
    column.alignment == Alignment.End && place != DataTableSortArrowPlace.AfterName -> ArrowPlace.Before
    else -> ArrowPlace.After
}

/**
 * What a header that sorts is written and ringed in.
 *
 * @property ink Its name, its arrow and the mark of a pointer and of a press.
 * @property ring The focus ring inside it.
 */
@Immutable
private data class HeaderInk(
    val ink: Color,
    val ring: Color
)

/**
 * Makes a header the button that orders the rows by its column. It says how the rows are ordered by the column now,
 * and its place among the columns of the order where there are [among] several, and that it is a [heading] where it
 * is a column's header in a table.
 */
@Composable
private fun Modifier.sortsAtAPress(
    source: MutableInteractionSource,
    paint: HeaderInk,
    sorted: DataTableSort?,
    among: Int?,
    heading: Boolean,
    onSort: () -> Unit
): Modifier {
    val strings = PantrixTheme.strings
    val state = when {
        sorted == null -> strings.notSorted
        sorted.descending -> strings.sortedDescending
        else -> strings.sortedAscending
    }
    val said = if (among == null) state else state + strings.listSeparator + strings.sortOrder(among + 1)
    return focusRing(source, RectangleShape, paint.ring, PantrixTheme.platform.focusRingWidth, inset = true)
        .underAPointer(source, paint.ink)
        .clickable(
            interactionSource = source,
            indication = pantrixPressIndicationWithColor(paint.ink),
            role = Role.Button,
            onClick = onSort
        )
        .semantics {
            stateDescription = said
            if (heading) heading()
        }
}

/**
 * The arrow of a column's order, and after it the column's place in the order where several columns make it: it
 * points up where the smallest comes first and down where the largest does, whichever way the row is read. Where the
 * rows are not in the column's order and the style marks every column that sorts, a mark of both ways stands in its
 * place. It is a picture of what the header says in words, and is passed over by a screen reader.
 */
@Composable
private fun SortArrow(
    look: TableLook,
    sorted: DataTableSort?,
    among: Int?,
    source: MutableInteractionSource,
    ink: Color
) {
    val motion = PantrixTheme.motion
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val turn by animateFloatAsState(
        targetValue = if (sorted?.descending == true) QUARTER_TURN else -QUARTER_TURN,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "DataTableSortArrow"
    )
    val strength = when {
        sorted != null -> 1f
        hovered || focused -> HINT
        else -> 0f
    }
    val bothWays = sorted == null && look.style.sortMark == DataTableSortMark.Always
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (bothWays) {
            PantrixIcon(
                imageVector = BothWays,
                contentDescription = null,
                size = look.style.sortIconSize.toDp(),
                tint = ink
            )
        } else {
            // The arrow is one that points along the row and turns with the row's direction: drawn as a row read
            // from the left has it, a quarter turn stands it up the same way everywhere.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                PantrixIcon(
                    imageVector = PantrixIcons.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.rotate(turn),
                    size = look.style.sortIconSize.toDp(),
                    tint = ink.copy(alpha = ink.alpha * strength)
                )
            }
        }
        if (among != null) {
            PantrixText(
                text = PantrixTheme.strings.number(among + 1),
                style = PantrixTheme.typography.footnote,
                color = ink,
                maxLines = 1
            )
        }
    }
}

/**
 * How a column is made wider or narrower.
 *
 * @property byPointer Whether a mouse leads, which drags the end of a header.
 * @property by Makes a column wider by so many pixels, or narrower.
 */
internal class Resizing(
    val byPointer: Boolean,
    val by: (columnKey: String, by: Float) -> Unit
)

/**
 * How wide a column is and may be made, in dp: what the end of its header tells a screen reader.
 *
 * @property least The column's least width.
 * @property most As wide as the table, or as the column is where that is wider.
 */
@Immutable
private data class GripSpan(
    val width: Float,
    val least: Float,
    val most: Float
)

/**
 * The end of a header, by which its column is made wider or narrower. It lies over the room at the cell's end and
 * not over the name.
 *
 * A mouse drags it: it shows a short mark that darkens under the pointer and in its grip. Under a finger there
 * is no mark and nothing to drag, since a strip this narrow is not a finger's to catch.
 *
 * A keyboard comes to it after the column's name, and the arrow keys along the row make the column a step wider or
 * narrower: the mark is then as tall as the header, in the focus ring's colour. A screen reader is told the
 * column's width as a value that can be set, so that it offers its own way of changing one.
 */
@Composable
private fun Grip(
    look: TableLook,
    column: DataTableColumn<*>,
    span: GripSpan,
    resizing: Resizing,
    modifier: Modifier
) {
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val pointer = resizing.byPointer
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val dragged by source.collectIsDraggedAsState()
    val focused by source.collectIsFocusedAsState()
    val resize by rememberUpdatedState(resizing.by)
    // A column grows towards the row's end, which is the left where the row is read from the right.
    val grip = rememberDraggableState { moved -> resize(column.key, if (rightToLeft) -moved else moved) }
    val name = PantrixTheme.strings.columnWidth(column.header)
    val said = PantrixTheme.strings.number(span.width.roundToInt())
    val color = look.paint.gripMark(focused = focused, held = hovered || dragged, pointer = pointer)
    Box(modifier = modifier, contentAlignment = Alignment.CenterEnd) {
        Box(
            modifier = Modifier
                .pantrixTestTag(look.tagOf("Resize", column.key))
                .width(GRIP_WIDTH)
                .fillMaxHeight()
                .thenIf(pointer) {
                    hoverable(source)
                        .pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)
                        .draggable(state = grip, orientation = Orientation.Horizontal, interactionSource = source)
                }
                .onKeyEvent { event ->
                    val wider = event.widens(rightToLeft)
                    if (wider != null && event.type == KeyEventType.KeyDown) {
                        val step = with(density) { GRIP_STEP.toPx() }
                        resize(column.key, if (wider) step else -step)
                    }
                    wider != null
                }
                .focusable(interactionSource = source)
                .semantics {
                    contentDescription = name
                    stateDescription = said
                    progressBarRangeInfo = ProgressBarRangeInfo(span.width, span.least..span.most)
                    setProgress { to ->
                        resize(column.key, (to - span.width) * density.density)
                        true
                    }
                }
                .drawBehind {
                    val tall = if (focused) size.height else min(GRIP_MARK_HEIGHT.toPx(), size.height)
                    val mark = Size(GRIP_MARK.toPx(), tall)
                    drawRect(color, Offset((size.width - mark.width) / 2, (size.height - mark.height) / 2), mark)
                }
        )
    }
}

/**
 * What the mark at a header's end is drawn in: the focus ring's colour with the focus, the header's own under a
 * pointer and in its grip, the line's at rest where a pointer leads, and nothing under a finger.
 */
private fun DataTablePaint.gripMark(
    focused: Boolean,
    held: Boolean,
    pointer: Boolean
): Color = when {
    focused -> headerRing
    held -> headerInk
    pointer -> divider
    else -> Color.Transparent
}

/**
 * Whether this key makes a column wider, or narrower, or is no key of the grip's: the arrow that points to the
 * row's end widens, which is the left one where the row is read [rightToLeft].
 */
private fun KeyEvent.widens(rightToLeft: Boolean): Boolean? = when (key) {
    Key.DirectionRight -> !rightToLeft
    Key.DirectionLeft -> rightToLeft
    else -> null
}

/**
 * The box in the header that chooses every row the table shows, or lets them all go: checked while all of them are
 * chosen, and with a dash while some are.
 */
@Composable
internal fun SelectAll(
    look: TableLook,
    state: ToggleableState,
    enabled: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Unreported {
            PantrixTriStateCheckbox(
                state = state,
                onClick = onClick,
                modifier = Modifier.pantrixTestTag(look.tagOf("SelectAll", "rows")),
                enabled = enabled,
                contentDescription = PantrixTheme.strings.selectAllRows
            )
        }
    }
}

/**
 * Draws a control the table is built on without what it reports of itself: a press on a row's checkbox is the
 * table's `select`, and heard beside a checkbox's `toggle` one choice would be counted twice.
 */
@Composable
internal fun Unreported(control: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPantrixAnalytics provides PantrixAnalytics.NoOp, content = control)
}

/** The room between a header's name and its arrow. */
private val ARROW_GAP = 4.dp

/** How wide the end of a header is that a pointer catches, and the mark drawn in it. */
private val GRIP_WIDTH = 8.dp
private val GRIP_MARK_HEIGHT = 16.dp
private val GRIP_MARK = 2.dp

/** How much wider or narrower one press of an arrow key makes a column. */
private val GRIP_STEP = 16.dp

/** How strongly the arrow of a column that is not sorted is drawn under a pointer. */
private const val HINT = 0.4f

/** What stands the arrow up: a quarter turn one way points it down, and the other way up. */
private const val QUARTER_TURN = 90f

/** The grid the mark of both ways is drawn on, and its stroke: the library's icons'. */
private const val MARK_GRID = 24f
private const val MARK_STROKE = 2f

/**
 * The mark of a column that sorts while the rows are not in its order: a chevron up over a chevron down, drawn as the
 * library's icons are, on a 24-unit grid in a stroke 2 units wide and round at its ends. Each straight line is drawn
 * on its own, so that where two meet their round ends make a round corner: Skia draws the join of a vector's stroke
 * mitred whatever it is asked for (see `PantrixIcons`). Up and down read the same in every language: it never mirrors.
 */
@Suppress("MagicNumber") // An icon's points on its grid are its drawing.
private val BothWays: ImageVector = ImageVector.Builder(
    name = "DataTableSortBothWays",
    defaultWidth = MARK_GRID.dp,
    defaultHeight = MARK_GRID.dp,
    viewportWidth = MARK_GRID,
    viewportHeight = MARK_GRID
).addPath(
    pathData = PathBuilder().apply {
        moveTo(7f, 9f)
        lineTo(12f, 4f)
        moveTo(12f, 4f)
        lineTo(17f, 9f)
        moveTo(7f, 15f)
        lineTo(12f, 20f)
        moveTo(12f, 20f)
        lineTo(17f, 15f)
    }.nodes,
    stroke = SolidColor(Color.Black),
    strokeLineWidth = MARK_STROKE,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round
).build()
