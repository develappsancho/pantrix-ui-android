package com.pantrixui.android.components.data.datatable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import kotlin.math.roundToInt

/**
 * A row among the others, and how it is now.
 *
 * @property key What tells the row from the others: the caller's, or its place where the caller names none.
 * @property label What a screen reader calls the row by, where the caller says.
 * @property index Its place among the rows shown, from nought.
 * @property enabled Whether the row can be chosen and pressed. One that cannot is drawn fainter.
 * @property tone What the row means, or null for a row like the others.
 * @property chosenColumn The key of the row's column whose cell is the chosen one, or null where none of its is.
 * @property quiet Whether the row is drawn fainter, as one that is not enabled is, and pressed all the same.
 * @property fill The fill of the caller's own the row lies on, or unspecified for the table's.
 * @property accent What the mark at the row's start edge means, or null for a row without one.
 * @property lined Whether the row draws a line over itself: the first one does only under its group's heading.
 */
@Immutable
internal data class RowAt(
    val key: String,
    val label: String?,
    val index: Int,
    val selected: Boolean,
    val open: Boolean,
    val enabled: Boolean = true,
    val tone: DataTableTone? = null,
    val chosenColumn: String? = null,
    val quiet: Boolean = false,
    val fill: Color = Color.Unspecified,
    val accent: DataTableTone? = null,
    val lined: Boolean = index > 0
) {
    /** Whether what the row shows is drawn fainter: it is closed, or quiet. */
    val faint: Boolean get() = !enabled || quiet
}

/**
 * What one row is drawn in: the table's own colours, or the pair of the row's tone.
 *
 * @property fill What lies behind the row, under the tint of a chosen one.
 * @property ink The row's own marks: the mark of a pointer and of a press.
 * @property quiet Its chevron, and a record's labels in the list.
 * @property slots What the row's cells are given for what they show.
 * @property ring The focus ring inside the row.
 * @property accent The mark at the row's start edge, or unspecified for a row without one.
 */
@Immutable
internal data class RowPaint(
    val fill: Color,
    val ink: Color,
    val quiet: Color,
    val slots: Color,
    val ring: Color,
    val accent: Color = Color.Unspecified
)

/**
 * What the row at [at] is drawn in. A row with a tone lies on the soft fill of the tone's role, over the stripe a
 * striped table would give it, and all of it is written in the colour the theme pairs with that fill. A row with a
 * fill of the caller's own lies on that in place of the stripe, and is written as the table is. The mark at its start
 * is drawn in its accent's role colour, whatever the row lies on.
 */
@Composable
@ReadOnlyComposable
internal fun TableLook.paintOf(at: RowAt): RowPaint {
    val theme = PantrixTheme.colors
    val tone = at.tone?.of(theme)
    val accent = at.accent?.of(theme)?.color ?: Color.Unspecified
    return if (tone == null) {
        val stripe = if (striped && at.index % 2 == 1) paint.stripe else Color.Transparent
        RowPaint(
            fill = at.fill.takeOrElse { stripe },
            ink = paint.ink,
            quiet = paint.quiet,
            slots = paint.slots,
            ring = paint.ring,
            accent = accent
        )
    } else {
        val written = tone.onContainer
        RowPaint(
            fill = tone.container,
            ink = written,
            quiet = written,
            slots = written,
            ring = written,
            accent = accent
        )
    }
}

/**
 * What a press on a table asks of the caller, each after telling the theme's analytics. One that is null is a thing
 * the table does not do: its rows are not chosen, or not pressed.
 *
 * @property sort A press on the header of the column with this key.
 * @property select A press on the box of the row with this key.
 * @property selectAll A press on the box in the header.
 * @property toggle A press on the button that opens the row with this key.
 * @property open A press on a row itself.
 */
@Stable
internal class TableActions<T>(
    val sort: ((columnKey: String) -> Unit)?,
    val select: ((rowKey: String) -> Unit)?,
    val selectAll: (() -> Unit)?,
    val toggle: ((rowKey: String) -> Unit)?,
    val open: ((row: T, rowKey: String) -> Unit)?
)

/**
 * One row of a table and, under it, what the row opens.
 */
@Composable
internal fun <T> BodyRow(
    frame: TableFrame<T>,
    row: T,
    at: RowAt,
    actions: TableActions<T>,
    detail: (@Composable (row: T) -> Unit)?
) {
    val look = frame.look
    val open = actions.open
    val paint = look.paintOf(at)
    val spans = frame.spansOf(row)
    val own = remember(frame, spans) { frame.spanned(spans) }
    Column(modifier = Modifier.thenIf(at.lined) { lineAlong(look, top = true, between = true) }) {
        TableRow(
            frame = own,
            minHeight = look.rowMinHeight,
            modifier = Modifier
                .pantrixTestTag(look.tagAsWritten("Row", at.key))
                .asARow(look, at, paint, onPress = open?.let { press -> { press(row, at.key) } }),
            boxes = {
                if (look.selects != null) SelectBox(look, at, actions.select)
                if (look.opens && !look.opensAtEnd) Expander(look, at, paint, actions.toggle)
            },
            endBoxes = { if (look.opensAtEnd) Expander(look, at, paint, actions.toggle) },
            cell = { placed -> BodyCell(own, placed, row, at, paint, merged = open != null) }
        )
        // What the row opens starts under its first column: after the boxes that stand before that.
        if (detail != null) Detail(look, at, indent = look.edge + look.boxWidth * look.startBoxes) { detail(row) }
    }
}

/**
 * What a row of the table and a record of the list are alike in. It lies on its own fill, a stripe's or a tone's,
 * and a chosen one has the table's tint over that. Under a pointer it is marked, so that the eye keeps its line
 * across a wide table. One that can be pressed is a button as wide as the table, with the focus ring inside its
 * edges, and says whether it is chosen.
 *
 * A row that is not enabled is neither marked nor pressed, and where the others are buttons it says that it is one
 * that cannot be pressed.
 *
 * A row with an accent has its mark at its start edge, over all it shows: before the boxes, in the room the row
 * leaves there, and at the right where it is read from there. The mark is only drawn: what it means is the row's
 * cells to say, and a screen reader is told nothing of it.
 */
@Composable
internal fun Modifier.asARow(
    look: TableLook,
    at: RowAt,
    paint: RowPaint,
    onPress: (() -> Unit)?
): Modifier {
    val source = remember { MutableInteractionSource() }
    val chosen = if (at.selected) look.paint.selected else Color.Transparent
    val pressed = when {
        onPress != null -> {
            Modifier
                .focusRing(source, RectangleShape, paint.ring, PantrixTheme.platform.focusRingWidth, inset = true)
                .clickable(
                    interactionSource = source,
                    indication = pantrixPressIndicationWithColor(paint.ink),
                    enabled = at.enabled,
                    role = Role.Button,
                    onClick = onPress
                )
                .thenIf(look.selects != null) { semantics { selected = at.selected } }
        }

        at.enabled -> {
            Modifier.hoverable(source)
        }

        else -> {
            Modifier
        }
    }
    return markedAtTheStart(look.style, paint.accent)
        .background(paint.fill)
        .background(chosen)
        .underAPointer(source, paint.ink)
        .then(pressed)
}

/**
 * Draws a row's mark in [color] at its start edge, over all the row shows: the style's `accentWidth` wide, the style's
 * `accentInset` from the row's top and foot, its corners away from the edge as round as `accentCorner`. Nothing where
 * the row has no mark.
 */
private fun Modifier.markedAtTheStart(
    style: DataTableStyle,
    color: Color
): Modifier = if (!color.isSpecified) {
    this
} else {
    drawWithContent {
        drawContent()
        val wide = style.accentWidth.takeOrElse { 0.dp }.toPx()
        val inset = style.accentInset.takeOrElse { 0.dp }.toPx()
        val tall = size.height - inset * 2
        if (wide > 0f && tall > 0f) {
            val corner = style.accentCorner.takeOrElse { 0.dp }.toPx()
            val round = CornerRadius(corner.coerceIn(0f, minOf(wide, tall / 2)))
            val square = CornerRadius.Zero
            val fromLeft = layoutDirection == LayoutDirection.Ltr
            val left = if (fromLeft) 0f else size.width - wide
            val outer = if (fromLeft) round else square
            val inner = if (fromLeft) square else round
            val mark = RoundRect(
                left = left,
                top = inset,
                right = left + wide,
                bottom = inset + tall,
                topLeftCornerRadius = inner,
                topRightCornerRadius = outer,
                bottomRightCornerRadius = outer,
                bottomLeftCornerRadius = inner
            )
            drawPath(Path().apply { addRoundRect(mark) }, color)
        }
    }
}

/**
 * What a row shows in one column, with the cell's room around it and at the column's side. A screen reader reads it as
 * one thing and is told which row and which column it is in, unless the row is one button: that is read as one thing,
 * the cells in it. One node for a cell, and not one for each text in it, keeps the tree of a table of many rows small.
 * The chosen cell is told as chosen, and in a row that is one button it is read on its own, right after the rest of
 * the row, so that the row's choice does not take its place. It has a frame round the whole of it, as tall as its
 * row. What a row that is not enabled or is quiet shows is drawn fainter, whatever it is.
 */
@Composable
private fun <T> BodyCell(
    frame: TableFrame<T>,
    placed: PlacedColumn,
    row: T,
    at: RowAt,
    paint: RowPaint,
    merged: Boolean
) {
    val look = frame.look
    val column = frame.column(placed)
    val place = frame.indexOf(placed)
    val chosen = at.chosenColumn == column.key
    Box(
        modifier = Modifier
            .pantrixTestTag(look.tagAsWritten("Cell", "${at.key}/${column.key}"))
            .thenIf(!merged) {
                semantics(mergeDescendants = true) {
                    collectionItemInfo = CollectionItemInfo(at.index, 1, place, 1)
                    if (chosen) selected = true
                }
            }
            .thenIf(merged && chosen) { semantics(mergeDescendants = true) { selected = true } }
            .thenIf(chosen) {
                // A row's line over its top is drawn after what the row holds: the frame stands under it.
                framedInItsRow(look.paint.cellFrame, under = if (at.lined) look.style.borderWidth else 0.dp)
            }
            .thenIf(at.faint) { alpha(CLOSED_SHARE) }
            .padding(horizontal = look.style.cellPadding, vertical = look.style.cellVerticalPadding),
        contentAlignment = column.alignment.inACell()
    ) {
        ProvidePantrixContentColor(paint.slots) { column.cell(row) }
    }
}

/**
 * The box that chooses a row: a checkbox, or a radio button where one row is chosen at a time. It is named by the
 * row, where the caller says what the row is called, so that a screen reader does not read twenty boxes alike. The
 * box of a row that is not enabled cannot be pressed.
 */
@Composable
internal fun SelectBox(
    look: TableLook,
    at: RowAt,
    onSelect: ((rowKey: String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val name = PantrixTheme.strings.selectRow(at.label)
    val tag = look.tagAsWritten("Select", at.key)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Unreported {
            if (look.selects == DataTableSelection.Single) {
                PantrixRadioButton(
                    selected = at.selected,
                    onClick = onSelect?.let { select -> { select(at.key) } },
                    modifier = Modifier.pantrixTestTag(tag),
                    enabled = at.enabled,
                    contentDescription = name
                )
            } else {
                PantrixCheckbox(
                    checked = at.selected,
                    onCheckedChange = onSelect?.let { select -> { select(at.key) } },
                    modifier = Modifier.pantrixTestTag(tag),
                    enabled = at.enabled,
                    contentDescription = name
                )
            }
        }
    }
}

/**
 * The button that opens what belongs to a row: a chevron that turns half way round as the row opens, from down to up,
 * or where the style points it along the row a quarter of the way, from the row's end to down. A screen reader is
 * offered what a press does, to expand or to collapse, and is told which row's details these are. It opens a row that
 * is not enabled too: reading what a row holds changes nothing of it.
 */
@Composable
internal fun Expander(
    look: TableLook,
    at: RowAt,
    paint: RowPaint,
    onToggle: ((rowKey: String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val motion = PantrixTheme.motion
    val name = PantrixTheme.strings.rowDetails(at.label)
    val source = remember { MutableInteractionSource() }
    val press: () -> Unit = { onToggle?.invoke(at.key) }
    val along = look.style.expanderChevron == DataTableChevron.Along
    // A chevron that points to the row's end turns towards the bottom: clockwise read from the left, and the other
    // way read from the right, where it points left.
    val down = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -QUARTER_TURN else QUARTER_TURN
    val turn by animateFloatAsState(
        targetValue = when {
            !at.open -> 0f
            along -> down
            else -> HALF_TURN
        },
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "DataTableExpander"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .pantrixTestTag(look.tagAsWritten("Toggle", at.key))
                .size(min(look.boxWidth, max(EXPANDER, PantrixTheme.platform.minTouchTarget)))
                .focusRing(source, CircleShape, paint.ring, PantrixTheme.platform.focusRingWidth, inset = true)
                .clip(CircleShape)
                .underAPointer(source, paint.ink)
                .clickable(
                    interactionSource = source,
                    indication = pantrixPressIndicationWithColor(paint.ink),
                    enabled = onToggle != null,
                    role = Role.Button,
                    onClick = press
                )
                .semantics { contentDescription = name }
                .disclosure(open = at.open, enabled = onToggle != null, onExpand = press),
            contentAlignment = Alignment.Center
        ) {
            PantrixIcon(
                imageVector = if (along) PantrixIcons.ChevronForward else PantrixIcons.ChevronDown,
                contentDescription = null,
                modifier = Modifier.rotate(turn),
                size = EXPANDER_ICON,
                tint = paint.quiet
            )
        }
    }
}

/**
 * What an open row shows under itself, as wide as the table and not scrolled with the columns: it starts [indent]
 * in, under the row's first column, on the table's stripe, so that it reads as the row's own. It comes and goes
 * with the theme's motion, and a closed row composes none of it.
 */
@Composable
internal fun Detail(
    look: TableLook,
    at: RowAt,
    indent: Dp,
    content: @Composable () -> Unit
) {
    val motion = PantrixTheme.motion
    val millis = motion.duration(motion.normal)
    val easing = motion.standardEasing.curve
    val room = look.style.cellPadding
    AnimatedVisibility(
        visible = at.open,
        enter = expandVertically(tween(millis, easing = easing)) + fadeIn(tween(millis, easing = easing)),
        exit = shrinkVertically(tween(millis, easing = easing)) + fadeOut(tween(millis, easing = easing))
    ) {
        ProvidePantrixContentColor(look.paint.slots) {
            Box(
                modifier = Modifier
                    .pantrixTestTag(look.tagAsWritten("Detail", at.key))
                    .fillMaxWidth()
                    .background(look.paint.stripe)
                    .padding(
                        start = room + indent,
                        end = room,
                        top = look.style.cellVerticalPadding,
                        bottom = room
                    )
            ) {
                content()
            }
        }
    }
}

/**
 * The rows of a table that is waiting for its own: blocks where the values will be, in the table's columns, so that
 * the page does not jump when they come. They say once, together, that the table is loading.
 */
@Composable
internal fun LoadingRows(
    frame: TableFrame<*>,
    count: Int,
    modifier: Modifier = Modifier
) {
    val look = frame.look
    val loading = PantrixTheme.strings.loading
    Column(
        modifier = modifier
            .pantrixTestTag(look.tagOf("State", "loading"))
            .semantics { contentDescription = loading }
    ) {
        repeat(count) { row ->
            TableRow(
                frame = frame,
                minHeight = look.rowMinHeight,
                modifier = Modifier.thenIf(row > 0) { lineAlong(look, top = true, between = true) },
                boxes = { repeat(look.startBoxes) { Spacer(Modifier) } },
                endBoxes = { repeat(look.endBoxes) { Spacer(Modifier) } },
                cell = { placed ->
                    Box(
                        modifier = Modifier.padding(horizontal = look.style.cellPadding),
                        contentAlignment = frame.column(placed).alignment.inACell()
                    ) {
                        val share = BLOCK_LEAST + BLOCK_STEP * ((row + frame.indexOf(placed)) % BLOCK_STEPS)
                        PantrixSkeleton(
                            modifier = Modifier.fillMaxWidth(share).height(BLOCK_HEIGHT),
                            contentDescription = null
                        )
                    }
                }
            )
        }
    }
}

/**
 * What a table without rows shows in their place: the caller's own, or the theme's words for it. It is as tall as a
 * few rows, so that a table that has just been emptied by a filter does not fold to its header.
 */
@Composable
internal fun NoRows(
    look: TableLook,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)?
) {
    Box(
        modifier = modifier
            .pantrixTestTag(look.tagOf("State", "empty"))
            .fillMaxWidth()
            .heightIn(min = look.rowMinHeight * EMPTY_ROWS)
            .padding(look.style.cellPadding),
        contentAlignment = Alignment.Center
    ) {
        ProvidePantrixContentColor(look.paint.slots) {
            if (content == null) {
                PantrixText(
                    text = PantrixTheme.strings.noRows,
                    style = PantrixTheme.typography.body,
                    color = look.paint.quiet
                )
            } else {
                content()
            }
        }
    }
}

/**
 * The least width of the button that opens a row, which the touch target raises, and the chevron in it.
 */
private val EXPANDER = 32.dp
private val EXPANDER_ICON = 18.dp

/**
 * How tall a block is that stands for a value still to come, and how much of its column one takes: the least, and a
 * step more for each of the next few, so that the blocks do not end in one line as no values would.
 */
private val BLOCK_HEIGHT = 12.dp
private const val BLOCK_LEAST = 0.45f
private const val BLOCK_STEP = 0.15f
private const val BLOCK_STEPS = 4

/**
 * How strongly what a row that is not enabled shows is drawn: faint enough to tell it from the others at a glance,
 * and strong enough to read. It is still a record.
 */
internal const val CLOSED_SHARE = 0.5f

/** How many rows tall the place of a table without rows is. */
private const val EMPTY_ROWS = 3

private const val HALF_TURN = 180f
private const val QUARTER_TURN = 90f

/**
 * A frame round the whole of a cell, inside its edges and as tall as the row it stands in, however much shorter what
 * the cell holds is: the row places a lower cell in its middle. It starts [under] the row's top, below the line the row
 * draws there over what it holds, so that the line covers none of it.
 */
@Composable
internal fun Modifier.framedInItsRow(
    color: Color,
    under: Dp
): Modifier {
    var reach by remember { mutableStateOf(IntRange.EMPTY) }
    return onPlaced { placed ->
        val row = placed.parentLayoutCoordinates?.size?.height ?: placed.size.height
        val top = placed.positionInParent().y.roundToInt()
        reach = -top until row - top
    }.drawWithContent {
        drawContent()
        val stroke = CELL_FRAME.toPx()
        val top = (if (reach.isEmpty()) 0f else reach.first.toFloat()) + under.roundToPx()
        val bottom = if (reach.isEmpty()) size.height else reach.last + 1f
        drawRect(
            color = color,
            topLeft = Offset(stroke / 2, top + stroke / 2),
            size = Size(size.width - stroke, bottom - top - stroke),
            style = Stroke(width = stroke)
        )
    }
}

/**
 * A frame round what this is, over what lies there: [beside] it at its two sides, and [over] and under it. It is for
 * a record's line in the list, which stands between two others of the record.
 */
internal fun Modifier.framedAround(
    color: Color,
    beside: Dp,
    over: Dp
): Modifier = drawWithContent {
    drawContent()
    val stroke = CELL_FRAME.toPx()
    val left = stroke / 2 - beside.toPx()
    val top = stroke / 2 - over.toPx()
    drawRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(size.width - left * 2, size.height - top * 2),
        style = Stroke(width = stroke)
    )
}

/** How wide the frame round the chosen cell is drawn. */
private val CELL_FRAME = 2.dp
