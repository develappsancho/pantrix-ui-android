package com.pantrixui.android.components.date.timepicker

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.relocation.BringIntoViewModifierNode
import androidx.compose.ui.relocation.bringIntoView
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/**
 * A column of a picker: its name over it, and its values, five rows of them on show and the rest a scroll away, with
 * a row's room above the first and below the last so that each can stand in the middle. The chosen value is scrolled
 * to the middle row when the picker is shown and whenever it changes.
 *
 * The column is one stop for Tab: on the chosen value, or the one the focus was last on, or the one it stands around
 * while nothing is chosen, or the first that can be chosen. A screen reader is told how many values it holds.
 */
@Composable
internal fun TimeColumn(
    part: TimePart,
    columns: TimeColumns,
    look: ClockLook,
    walk: TimeWalk,
    acts: TimeActs
) {
    val strings = PantrixTheme.strings
    val values = columns.valuesOf(part)
    val chosen = columns.chosenIn(part)
    // Where the column stands while nothing is chosen: the time it was given to stand around, as a field's now.
    val around = columns.aroundIn(part)
    val open = values.filter { columns.takes(part, it) }
    val stop = listOfNotNull(chosen, walk.focused[part], around).firstOrNull { it in open } ?: open.firstOrNull()
    val row = with(LocalDensity.current) { look.style.cellSize.roundToPx() }
    val scroll = rememberColumnScroll(
        place = (chosen ?: around)?.let(values::indexOf) ?: -1,
        first = open.firstOrNull()?.let(values::indexOf) ?: 0,
        row = row
    )
    ForgetsTypedDigits(walk, part)
    val height = with(LocalDensity.current) { (row * ROWS).toDp() }
    Column(Modifier.width(look.style.columnWidth)) {
        ColumnName(strings.nameOf(part), look)
        Spacer(Modifier.height(look.style.gap))
        Column(
            Modifier
                .height(height)
                .verticalScroll(scroll)
                .then(CentringElement(row))
                .selectableGroup()
                .semantics { collectionInfo = CollectionInfo(rowCount = values.size, columnCount = 1) }
        ) {
            Spacer(Modifier.height(with(LocalDensity.current) { (row * ROWS_AROUND).toDp() }))
            values.forEachIndexed { index, value ->
                ValueCell(
                    part = part,
                    value = value,
                    at = CollectionItemInfo(index, 1, 0, 1),
                    chosen = value == chosen,
                    choosable = look.enabled && value in open,
                    stop = look.enabled && value == stop,
                    columns = columns,
                    look = look,
                    walk = walk,
                    acts = acts
                )
            }
            Spacer(Modifier.height(with(LocalDensity.current) { (row * ROWS_AROUND).toDp() }))
        }
    }
}

/**
 * The scroll of a column: at first the chosen value, or the one it stands around, at [place] among its values, in the
 * middle row, or with neither the first value that can be chosen, at [first], in the top one, or as near it as the
 * column's end lets it; a value chosen after that, by a press, a key or the caller, is scrolled to the middle. The
 * column alone scrolls: what it stands in does not. The focus a key sends with a value brings it into view too, to the
 * same middle row (see [CentringElement]).
 *
 * The first place is the scroll's own from the start, and not a scroll after the column is laid out: the window of a
 * popover that opens out of touch mode gives the focus to the stop nearest its top as it is first laid out, and a
 * column not yet scrolled there would hold its stop lower or higher than the others hold theirs.
 */
@Composable
private fun rememberColumnScroll(
    place: Int,
    first: Int,
    row: Int
): ScrollState {
    val scroll = rememberScrollState(initial = if (place >= 0) place * row else (ROWS_AROUND + first) * row)
    var placed by remember { mutableStateOf(false) }
    LaunchedEffect(place) {
        if (!placed) {
            placed = true
        } else if (place >= 0) {
            scroll.animateScrollTo(place * row)
        }
    }
    return scroll
}

/** Digits typed into the column [part] a while ago start nothing: the next one is read alone. */
@Composable
private fun ForgetsTypedDigits(
    walk: TimeWalk,
    part: TimePart
) {
    val typed = walk.typed[part].orEmpty()
    LaunchedEffect(typed) {
        if (typed.isNotEmpty()) {
            delay(TYPED_FOR)
            walk.typed.remove(part)
        }
    }
}

/** A column's name over its values, in the room the names of the other columns have. */
@Composable
private fun ColumnName(
    name: String,
    look: ClockLook
) {
    Box(Modifier.fillMaxWidth().height(look.style.cellSize * NAME_SHARE), contentAlignment = Alignment.Center) {
        PantrixText(
            text = name,
            modifier = Modifier.wrapContentWidth(unbounded = true),
            style = PantrixTheme.typography.footnote,
            color = if (look.enabled) look.paint.heading else look.paint.disabled,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            softWrap = false,
            role = TextRole.Label
        )
    }
}

/** The mark between the hours and the minutes, beside the middle row, where a chosen value stands. */
@Composable
internal fun HourMark(look: ClockLook) {
    val row = with(LocalDensity.current) { look.style.cellSize.roundToPx() }
    Column {
        Spacer(Modifier.height(look.style.cellSize * NAME_SHARE + look.style.gap))
        Box(
            modifier = Modifier
                .height(with(LocalDensity.current) { (row * ROWS).toDp() })
                .padding(horizontal = PantrixTheme.spacing.xs),
            contentAlignment = Alignment.Center
        ) {
            PantrixText(
                text = ":",
                style = PantrixTheme.typography.label,
                color = if (look.enabled) look.paint.content else look.paint.disabled,
                maxLines = 1,
                softWrap = false,
                role = TextRole.Decorative
            )
        }
    }
}

/**
 * One value of a column: its room, which a press anywhere in chooses it, and the pill in the middle of it, which shows
 * it chosen, under a pointer or holding the focus.
 */
@Composable
private fun ValueCell(
    part: TimePart,
    value: Int,
    at: CollectionItemInfo,
    chosen: Boolean,
    choosable: Boolean,
    stop: Boolean,
    columns: TimeColumns,
    look: ClockLook,
    walk: TimeWalk,
    acts: TimeActs
) {
    val strings = PantrixTheme.strings
    val focus = LocalFocusManager.current
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val hovered by source.collectIsHoveredAsState()
    val wanted = walk.wanted[part] == value
    // A key on another value of the column sent the focus here: the value takes it.
    LaunchedEffect(wanted) {
        if (wanted) {
            requester.requestFocus()
            walk.wanted.remove(part)
        }
    }
    val ink = look.paint.inkOf(
        chosen = chosen,
        enabled = look.enabled,
        choosable = choosable,
        hovered = hovered,
        disabledContainer = PantrixTheme.colors.disabledContainer
    )
    val said = strings.saidIn(part, value, look.is24Hour)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(look.style.cellSize)
            .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = part.tagPart, key = keyOf(part, value)))
            .walkingShowsTheFocus()
            // A key before the focus came to the value the last one sent it to walks on from there.
            .onKeyEvent { event ->
                keyed(event, part, walk.wanted[part] ?: value, columns, walk, acts) || besideKeyed(event, focus)
            }
            .focusRequester(requester)
            .onFocusChanged { if (it.isFocused) walk.focused[part] = value }
            // One stop for Tab in the column; the other values take the focus when a key sends it.
            .focusProperties { canFocus = choosable && (stop || wanted) }
            .selectable(
                selected = chosen,
                interactionSource = source,
                indication = null,
                enabled = choosable,
                role = Role.Button,
                onClick = { columns.pressed(part, value)?.let { acts.choose(part, it) } }
            )
            .semantics {
                contentDescription = said
                collectionItemInfo = at
            },
        contentAlignment = Alignment.Center
    ) {
        ValuePill(strings.writtenIn(part, value, look.is24Hour), ink, source, look.style)
    }
}

/** The pill in the middle of a value's room, a mark tall and most of the column wide, and the value in it. */
@Composable
private fun ValuePill(
    text: String,
    ink: ValueInk,
    source: MutableInteractionSource,
    style: TimePickerStyle
) {
    val shape = PantrixTheme.shapes.full
    Box(
        modifier = Modifier
            .fillMaxHeight(style.markHeight / style.cellSize)
            .fillMaxWidth(PILL)
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth)
            .clip(shape)
            .drawBehind { drawRect(ink.fill) }
            .indication(source, pantrixPressIndicationWithColor(ink.number)),
        contentAlignment = Alignment.Center
    ) {
        PantrixText(
            text = text,
            modifier = Modifier.wrapContentWidth(unbounded = true),
            style = PantrixTheme.typography.label,
            color = ink.number,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            softWrap = false,
            role = TextRole.Decorative
        )
    }
}

/** What a value is drawn in: its pill's fill and its number. */
internal class ValueInk(
    val fill: Color,
    val number: Color
)

/**
 * What a value is drawn in, in these colours: a [chosen] one in the chosen fill, the one under a pointer in the hover
 * colour where it can be chosen; the number written to read on what is under it, and faint where the value cannot be
 * chosen; and in a picker that takes no choice, [disabledContainer] and the disabled colour for all of it.
 */
internal fun TimePickerPaint.inkOf(
    chosen: Boolean,
    enabled: Boolean,
    choosable: Boolean,
    hovered: Boolean,
    disabledContainer: Color
): ValueInk = ValueInk(
    fill = when {
        chosen -> if (enabled) selectedContainer else disabledContainer
        hovered && choosable -> hover
        else -> Color.Transparent
    },
    number = when {
        !enabled -> disabled
        chosen -> selectedContent
        !choosable -> disabled
        else -> content
    }
)

/**
 * Chooses the value of the column [part] a key walks to from [from], or the one typed digits write, and sends the
 * focus to it. True where the key was the column's, at its first or last value too, so that the focus does not leave
 * the column by the arrow that walks it.
 */
private fun keyed(
    event: KeyEvent,
    part: TimePart,
    from: Int,
    columns: TimeColumns,
    walk: TimeWalk,
    acts: TimeActs
): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    // A digit typed is the column's, even where it writes none of its values; the halves of the day are not typed.
    val digit = digitOf(event.key)?.takeIf { part != TimePart.Period }
    val to = if (digit != null) typedTo(part, digit, columns, walk) else columns.walked(part, from, event.key)
    if (to != null && to != from) {
        columns.pressed(part, to)?.let { acts.choose(part, it) }
        walk.wanted[part] = to
    }
    return digit != null || to != null
}

/**
 * Sends the focus to the column beside this one, on the side the arrow points to as it is seen: the minutes to the
 * right of the hours in every language, and the half of the day after them in the language's own direction. True where
 * there was one.
 */
private fun besideKeyed(
    event: KeyEvent,
    focus: FocusManager
): Boolean {
    val direction = when (event.key) {
        Key.DirectionLeft -> FocusDirection.Left
        Key.DirectionRight -> FocusDirection.Right
        else -> null
    }
    return event.type == KeyEventType.KeyDown && direction != null && focus.moveFocus(direction)
}

/**
 * The value [digit] types in the column [part], read after the digit typed just before it where the two write one of
 * the column's values, and alone where they do not: `1` then `4` is fourteen, and `2` then `5` is five.
 */
private fun typedTo(
    part: TimePart,
    digit: Char,
    columns: TimeColumns,
    walk: TimeWalk
): Int? {
    val before = walk.typed[part].orEmpty()
    val both = before + digit
    val withBefore = if (before.length == 1) columns.typed(part, both) else null
    walk.typed[part] = if (before.length == 1 && withBefore != null) both else "$digit"
    return withBefore ?: columns.typed(part, "$digit")
}

/** A column's values are tagged by its part: `Hour_14`, `Minute_30`, `Period_pm`. */
private val TimePart.tagPart: String
    get() = when (this) {
        TimePart.Hour -> "Hour"
        TimePart.Minute -> "Minute"
        TimePart.Period -> "Period"
    }

/**
 * Widens what a value asks to be brought into view to the rows either side of it a column shows, so that the column
 * scrolls the value to its middle row: the one the focus is on, which a key sends there with the value it chooses.
 */
private data class CentringElement(
    val row: Int
) : ModifierNodeElement<CentringNode>() {
    override fun create(): CentringNode = CentringNode(row)

    override fun update(node: CentringNode) {
        node.row = row
    }
}

private class CentringNode(
    var row: Int
) : Modifier.Node(),
    BringIntoViewModifierNode {
    override suspend fun bringIntoView(
        childCoordinates: LayoutCoordinates,
        boundsProvider: () -> Rect?
    ) {
        bringIntoView {
            val own = requireLayoutCoordinates()
            val asked = boundsProvider() ?: return@bringIntoView null
            if (!childCoordinates.isAttached) return@bringIntoView null
            val top = own.localPositionOf(childCoordinates, asked.topLeft)
            val middle = top.y + asked.height / 2
            // As tall as the column, and no taller: a scroller asked for more than it shows does not move.
            Rect(top.x, middle - row * ROWS / 2f, top.x + asked.width, middle + row * ROWS / 2f)
        }
    }
}

/** The rows of a column on show. */
private const val ROWS = 5

/** The rows of room above the first value and below the last, so that each can stand in the middle row. */
private const val ROWS_AROUND = 2

/** How tall a column's name is, as a share of a row: a calendar's days of the week are as tall. */
private const val NAME_SHARE = 0.75f

/** How much of a column's width a pill is. */
private const val PILL = 0.8f

/** How long digits typed into a column wait for the next one. */
private val TYPED_FOR = 1.seconds
