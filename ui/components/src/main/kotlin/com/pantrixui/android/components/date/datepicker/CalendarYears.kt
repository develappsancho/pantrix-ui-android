package com.pantrixui.android.components.date.datepicker

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.selection.rememberPartTestTagAsWritten
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The years to choose from, in place of the days and as tall as they are, three to a row: the year on show chosen,
 * and scrolled to. Choosing one turns the calendar to the same month of that year, or to the nearest the calendar
 * takes, and shows the days again; Escape shows them without choosing.
 *
 * The years are one stop for Tab, on the year on show or the one the focus was last on, and the arrows walk them:
 * across a year, up and down a row.
 */
@Composable
internal fun CalendarYears(
    look: CalendarLook,
    walk: CalendarWalk,
    month: Long,
    bounds: DayBounds,
    title: FocusRequester
) {
    val strings = PantrixTheme.strings
    val shown = firstDayOf(month)
    val years = remember(bounds, look.today, shown.year) { yearsOf(bounds, look.today, shown.year) }
    val count = (years.last.toLong() - years.first + 1).toInt()
    val placeOfShown = shown.year - years.first
    val state = rememberLazyGridState(
        initialFirstVisibleItemIndex = ((placeOfShown / YEAR_COLUMNS - ROWS_ABOVE) * YEAR_COLUMNS).coerceAtLeast(0)
    )
    var focused by remember { mutableStateOf(false) }
    // The year the focus was last on: Tab comes back to it, and it keeps the focus once a key has sent it there.
    var lastYear by remember { mutableStateOf<Int?>(null) }
    // A key sent the focus to a year that is not built: the grid scrolls to it, and it takes the focus once built.
    LaunchedEffect(walk.wantedYear) {
        val place = (walk.wantedYear ?: return@LaunchedEffect) - years.first
        if (state.layoutInfo.visibleItemsInfo.none { it.index == place }) {
            state.scrollToItem(((place / YEAR_COLUMNS - ROWS_ABOVE) * YEAR_COLUMNS).coerceAtLeast(0))
        }
    }
    val choose = { year: Int ->
        val to = bounds.clampMonth(year * MONTHS_IN_A_YEAR + (shown.month - 1))
        walk.turnTo(to, strings.monthOf(to))
        walk.years = false
        // A year chosen by a key leaves the focus on the days, where it was going.
        if (focused) walk.toStop = true
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(YEAR_COLUMNS),
        modifier = Modifier
            .calendarRow(look.style.cellSize, share = WEEKDAYS_SHARE + WEEKS)
            .onFocusChanged { focused = it.hasFocus },
        state = state
    ) {
        items(count, key = { years.first + it }) { place ->
            val year = years.first + place
            YearCell(
                year = year,
                chosen = year == shown.year,
                stop = year == (lastYear ?: shown.year),
                onFocused = { lastYear = year },
                look = look,
                walk = walk,
                walkTo = { year -> walk.wantedYear = year.coerceIn(years) },
                close = {
                    walk.years = false
                    title.requestFocus()
                },
                choose = choose
            )
        }
    }
}

/**
 * One year: its room, which a press anywhere in chooses it, and the pill in the middle of it, filled where it is the
 * year on show and ringed where it is this year.
 */
@Composable
private fun YearCell(
    year: Int,
    chosen: Boolean,
    stop: Boolean,
    onFocused: () -> Unit,
    look: CalendarLook,
    walk: CalendarWalk,
    walkTo: (Int) -> Unit,
    close: () -> Unit,
    choose: (Int) -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val hovered by source.collectIsHoveredAsState()
    val wanted = walk.wantedYear == year
    LaunchedEffect(wanted) {
        if (wanted) {
            requester.requestFocus()
            walk.wantedYear = null
        }
    }
    val ink = look.paint.yearInk(
        chosen = chosen,
        state = DayState(look.enabled, choosable = look.enabled, today = year == look.today.year, hovered = hovered),
        disabledContainer = PantrixTheme.colors.disabledContainer
    )
    Box(
        modifier = Modifier
            .roomOf(look.style.cellSize, columns = DAYS_IN_A_WEEK / YEAR_COLUMNS.toFloat())
            .pantrixTestTag(rememberPartTestTagAsWritten(look.tag, look.tagKey, part = "Year", key = "$year"))
            .walkingShowsTheFocus()
            // A key before the focus came to the year the last one sent it to walks on from there.
            .onKeyEvent { event -> yearKeyed(event, walk.wantedYear ?: year, look.rtl, walkTo, close) }
            .focusRequester(requester)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .focusProperties { canFocus = look.enabled && (stop || wanted) }
            .selectable(
                selected = chosen,
                interactionSource = source,
                indication = null,
                enabled = look.enabled,
                role = Role.Button,
                onClick = { choose(year) }
            ),
        contentAlignment = Alignment.Center
    ) {
        YearPill(year, ink, source, look.style)
    }
}

/**
 * The pill in the middle of a year's room, as tall as a day's mark and most of the room wide, and the year in it. In a
 * calendar given more width it keeps the width it has at the calendar's own.
 */
@Composable
private fun YearPill(
    year: Int,
    ink: DayInk,
    source: MutableInteractionSource,
    style: DatePickerStyle
) {
    val shape = PantrixTheme.shapes.full
    Box(
        modifier = Modifier
            .fillMaxHeight(style.daySize / style.cellSize)
            .fillMaxWidth(YEAR_PILL)
            .widthIn(max = style.cellSize * (DAYS_IN_A_WEEK * YEAR_PILL / YEAR_COLUMNS))
            .focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth)
            .clip(shape)
            .drawBehind {
                drawRect(ink.fill)
                val width = YEAR_RING.toPx()
                val outline = shape.createOutline(size, layoutDirection, this)
                drawOutline(outline, ink.ring, style = Stroke(width * 2))
            }
            .indication(source, pantrixPressIndicationWithColor(ink.number)),
        contentAlignment = Alignment.Center
    ) {
        PantrixText(
            text = PantrixTheme.strings.number(year),
            style = PantrixTheme.typography.label,
            color = ink.number,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * What a year is drawn in: the year on show, [chosen], in the chosen fill, the one under a pointer in the hover colour,
 * this year ringed; in a calendar that takes no choice, [disabledContainer] and the disabled colour.
 */
internal fun DatePickerPaint.yearInk(
    chosen: Boolean,
    state: DayState,
    disabledContainer: Color
): DayInk = DayInk(
    fill = when {
        chosen -> if (state.enabled) selectedContainer else disabledContainer
        state.hovered && state.enabled -> hover
        else -> Color.Transparent
    },
    number = when {
        !state.enabled -> disabled
        chosen -> selectedContent
        state.today -> today
        else -> content
    },
    ring = if (state.today && !chosen && state.enabled) today else Color.Transparent,
    band = Color.Transparent
)

/**
 * Walks the focus from the year [from] by the key of [event]: across a year, the other way round right to left, and
 * up and down a row; Escape closes the years. True where the key was the years'.
 */
private fun yearKeyed(
    event: KeyEvent,
    from: Int,
    rtl: Boolean,
    walkTo: (Int) -> Unit,
    close: () -> Unit
): Boolean {
    val forward = if (rtl) -1 else 1
    val to = when (event.key) {
        Key.DirectionRight -> from + forward
        Key.DirectionLeft -> from - forward
        Key.DirectionDown -> from + YEAR_COLUMNS
        Key.DirectionUp -> from - YEAR_COLUMNS
        else -> null
    }
    val down = event.type == KeyEventType.KeyDown
    if (down && to != null) walkTo(to)
    if (down && event.key == Key.Escape) close()
    return down && (to != null || event.key == Key.Escape)
}

/** The years in a row of the grid of years. */
private const val YEAR_COLUMNS = 3

/** The rows of years over the year on show, when the grid opens or scrolls to a year. */
private const val ROWS_ABOVE = 2

/** How much of a year's room its pill is wide. */
private const val YEAR_PILL = 0.8f

private const val MONTHS_IN_A_YEAR = 12L
private val YEAR_RING = 1.dp
