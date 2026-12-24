package com.pantrixui.android.components.date.datepicker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.rememberPartTestTagAsWritten
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The calendar's title, the month and the year on show, between the arrows that turn it back and on. The title is a
 * button that shows the years in place of the days and back, where the calendar takes days of more than one year. An
 * arrow past the calendar's first or last month cannot be pressed; while the years are on show the arrows are hidden,
 * from the eye and from a screen reader.
 *
 * The row is as tall as the style's day, whatever the calendar's width: in a calendar narrower than seven of them the
 * days get smaller with it, and the arrows keep the room a finger needs.
 */
@Composable
internal fun CalendarTitle(
    look: CalendarLook,
    walk: CalendarWalk,
    month: Long,
    bounds: DayBounds,
    title: FocusRequester,
    acts: CalendarActs
) {
    val strings = PantrixTheme.strings
    val canTurn = look.enabled && !walk.years
    Row(
        modifier = Modifier.fillMaxWidth().height(look.style.cellSize),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MonthArrow(
            look = look,
            icon = PantrixIcons.ChevronBack,
            name = strings.previousMonth,
            key = PREVIOUS,
            enabled = canTurn && bounds.clampMonth(month - 1) != month,
            hidden = walk.years,
            lost = { walk.toStop = true }
        ) { walk.turnTo(month - 1, strings.monthOf(month - 1)) }
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            val years = yearsOf(bounds, look.today, firstDayOf(month).year)
            TitleButton(look, walk, month, opens = years.first != years.last, title, acts)
        }
        MonthArrow(
            look = look,
            icon = PantrixIcons.ChevronForward,
            name = strings.nextMonth,
            key = NEXT,
            enabled = canTurn && bounds.clampMonth(month + 1) != month,
            hidden = walk.years,
            lost = { walk.toStop = true }
        ) { walk.turnTo(month + 1, strings.monthOf(month + 1)) }
    }
}

/** The month [month], with its year, as a calendar's title says it: `October 2026`. */
internal fun PantrixStrings.monthOf(month: Long): String = firstDayOf(month).let { longMonthYear(it.month, it.year) }

/**
 * An arrow that turns the calendar a month. One that can no longer be pressed while it has the focus has [lost] it:
 * the last month the arrow reached leaves the focus to go on to its days.
 */
@Composable
private fun MonthArrow(
    look: CalendarLook,
    icon: ImageVector,
    name: String,
    key: String,
    enabled: Boolean,
    hidden: Boolean,
    lost: () -> Unit,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    if (!enabled && focused) SideEffect { lost() }
    Box(Modifier.thenIf(hidden) { alpha(0f).clearAndSetSemantics { hideFromAccessibility() } }) {
        IconOnlyButton(
            imageVector = icon,
            contentDescription = name,
            onClick = onClick,
            modifier = Modifier.onFocusChanged { focused = it.isFocused },
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            enabled = enabled,
            shape = PantrixTheme.shapes.full,
            colors = ButtonColors(container = Color.Transparent, content = look.paint.content),
            tag = rememberPartTestTag(look.tag, look.tagKey, part = "IconButton", key = key),
            touchTarget = PantrixTheme.platform.minTouchTarget,
            interactionSource = null,
            insetRing = false,
            style = PantrixTheme.style(IconButtonStyle),
            disabledContent = look.paint.disabled
        )
    }
}

/**
 * The title: the month and the year on show, and the turned chevron of a press that shows the years and hides them.
 * Where it [opens] nothing, a calendar of days of one year, it is the words alone.
 */
@Composable
private fun TitleButton(
    look: CalendarLook,
    walk: CalendarWalk,
    month: Long,
    opens: Boolean,
    title: FocusRequester,
    acts: CalendarActs
) {
    val strings = PantrixTheme.strings
    val source = remember { MutableInteractionSource() }
    val shape = PantrixTheme.shapes.full
    val colour = if (look.enabled) look.paint.content else look.paint.disabled
    val toggle = {
        walk.years = !walk.years
        if (walk.years) acts.openedYears()
    }
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Button", key = YEARS_KEY))
            .focusRequester(title)
            .thenIf(opens) {
                focusRing(source, shape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth)
                    .clip(shape)
                    .clickable(
                        interactionSource = source,
                        indication = pantrixPressIndicationWithColor(colour),
                        enabled = look.enabled,
                        onClickLabel = if (walk.years) null else strings.chooseYear,
                        role = Role.Button,
                        onClick = toggle
                    )
                    .disclosure(open = walk.years, enabled = look.enabled, onExpand = toggle)
            }
            .padding(horizontal = PantrixTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            text = strings.monthOf(month),
            // Shrinks before the chevron does: what is left of the title is cut with an ellipsis.
            modifier = Modifier.weight(1f, fill = false),
            style = PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
            color = colour,
            maxLines = 1,
            softWrap = false
        )
        if (opens) {
            PantrixIcon(
                imageVector = PantrixIcons.ChevronDown,
                contentDescription = null,
                modifier = Modifier.rotate(if (walk.years) HALF_TURN else 0f),
                size = TITLE_ICON,
                tint = colour
            )
        }
    }
}

/** The days of the week over the month's columns, from the day its weeks start on, by their short names. */
@Composable
internal fun Weekdays(look: CalendarLook) {
    val strings = PantrixTheme.strings
    // A day's whole name is said with each day: the heads over the columns are for the eye.
    Row(Modifier.calendarRow(look.style.cellSize, share = WEEKDAYS_SHARE)) {
        weekFrom(look.firstDayOfWeek).forEach { dayOfWeek ->
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                PantrixText(
                    text = strings.shortWeekday(dayOfWeek),
                    modifier = Modifier.wrapContentWidth(unbounded = true),
                    style = PantrixTheme.typography.footnote,
                    color = if (look.enabled) look.paint.weekday else look.paint.disabled,
                    maxLines = 1,
                    overflow = TextOverflow.Visible,
                    softWrap = false,
                    role = TextRole.Decorative
                )
            }
        }
    }
}

/**
 * The month's six weeks: a day in each place of the month, and nothing in the places before its first day and after
 * its last. A screen reader is told the grid's rows and columns, and reads it a week at a time.
 */
@Composable
internal fun CalendarDays(
    look: CalendarLook,
    walk: CalendarWalk,
    month: Long,
    bounds: DayBounds,
    choosing: Choosing,
    stop: PantrixDate?,
    acts: CalendarActs
) {
    val places = remember(month, look.firstDayOfWeek) { placesOf(month, look.firstDayOfWeek) }
    val chosen = when (choosing) {
        is Choosing.OneDay -> Chosen.day(choosing.selected)

        is Choosing.Stretch -> Chosen.stretch(
            selected = choosing.selected,
            first = walk.first,
            pointed = walk.pointed ?: walk.focused?.takeIf { walk.inDays }
        )
    }
    Column(
        Modifier
            .fillMaxWidth()
            .onFocusChanged { walk.inDays = it.hasFocus }
            .semantics { collectionInfo = CollectionInfo(rowCount = WEEKS, columnCount = DAYS_IN_A_WEEK) }
    ) {
        places.chunked(DAYS_IN_A_WEEK).forEachIndexed { row, week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEachIndexed { column, day ->
                    val place = Modifier.weight(1f).roomOf(look.style.cellSize)
                    if (day == null) {
                        Spacer(place)
                    } else {
                        key(day) {
                            DayCell(
                                day = day,
                                at = CollectionItemInfo(row, 1, column, 1),
                                marks = chosen.marksOf(day, column),
                                look = look,
                                walk = walk,
                                bounds = bounds,
                                stop = stop,
                                acts = acts,
                                modifier = place
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * One day: its room, which a press anywhere in chooses it, and the round mark in the middle of it, which shows it
 * chosen, under a pointer, today or holding the focus. A band of a stretch runs under its room.
 *
 * A day between the calendar's ends that cannot be chosen holds the focus all the same, as the keys walk over it, and
 * is said to be one that cannot be pressed. A day past the ends is never walked to.
 */
@Composable
private fun DayCell(
    day: PantrixDate,
    at: CollectionItemInfo,
    marks: DayMarks,
    look: CalendarLook,
    walk: CalendarWalk,
    bounds: DayBounds,
    stop: PantrixDate?,
    acts: CalendarActs,
    modifier: Modifier
) {
    val strings = PantrixTheme.strings
    val reachable = look.enabled && bounds.reaches(day)
    val choosable = look.enabled && bounds.takes(day)
    val today = day == look.today
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val hovered by source.collectIsHoveredAsState()
    LaunchedEffect(hovered) {
        if (hovered) {
            walk.pointed = day
        } else if (walk.pointed == day) {
            walk.pointed = null
        }
    }
    val wanted = walk.wanted == day || (walk.toStop && day == stop)
    // A key on another day sent the focus here, or a year chosen by a key did: the day takes it as it is built.
    LaunchedEffect(wanted) {
        if (wanted) {
            requester.requestFocus()
            walk.wanted = null
            walk.toStop = false
        }
    }
    val ink = look.paint.inkOf(
        marks = marks,
        state = DayState(enabled = look.enabled, choosable = choosable, today = today, hovered = hovered),
        disabledContainer = PantrixTheme.colors.disabledContainer
    )
    val fraction = look.style.daySize / look.style.cellSize
    Box(
        modifier = modifier
            .pantrixTestTag(rememberPartTestTagAsWritten(look.tag, look.tagKey, part = "Day", key = keyOf(day)))
            .drawBehind { if (marks.banded) drawBand(marks, ink.band, fraction) }
            .walkingShowsTheFocus()
            .onKeyEvent { event -> walk.walked(event, day, look, bounds, strings) }
            .focusRequester(requester)
            .thenIf(condition = day == stop && look.stopFocus != null) { focusRequester(look.stopFocus!!) }
            .onFocusChanged { if (it.isFocused) walk.focused = day }
            // One stop for Tab in the whole month; the other days take the focus when a key sends it.
            .focusProperties { canFocus = reachable && (day == stop || wanted) }
            .selectable(
                selected = marks.chosen,
                interactionSource = source,
                indication = null,
                enabled = choosable,
                role = Role.Button,
                onClick = { acts.press(day) }
            )
            .focusable(enabled = reachable && !choosable, interactionSource = source)
            .daySaid(day, marks.places, today, at, strings),
        contentAlignment = Alignment.Center
    ) {
        DayMark(day, ink, source, fraction)
    }
}

/**
 * What a screen reader is told of [day]: the day in full, its [places] in a stretch and whether it is [today], as its
 * state, and where it stands [at] in the month's grid.
 */
private fun Modifier.daySaid(
    day: PantrixDate,
    places: List<StretchPlace>,
    today: Boolean,
    at: CollectionItemInfo,
    strings: PantrixStrings
): Modifier = semantics {
    contentDescription = strings.longDate(day.day, day.month, day.year)
    val said = places.map(strings::placeWords) + listOfNotNull(strings.today.takeIf { today })
    if (said.isNotEmpty()) stateDescription = said.joinToString(strings.listSeparator)
    collectionItemInfo = at
}

/**
 * What a day is, besides its place in what is chosen: whether the calendar takes a choice, whether this day can be
 * chosen, whether it is today and whether a pointer is over it.
 */
internal class DayState(
    val enabled: Boolean,
    val choosable: Boolean,
    val today: Boolean,
    val hovered: Boolean
)

/** What a day is drawn in: its mark's fill, its number, the ring around it and the band under its room. */
internal class DayInk(
    val fill: Color,
    val number: Color,
    val ring: Color,
    val band: Color
)

/**
 * What a day of [marks] and [state] is drawn in, in these colours: a chosen day in the chosen fill, the day under a
 * pointer in the hover colour, today ringed; the number written to read on what is under it; and in a calendar that
 * takes no choice, [disabledContainer] and the disabled colour for all of it.
 */
internal fun DatePickerPaint.inkOf(
    marks: DayMarks,
    state: DayState,
    disabledContainer: Color
): DayInk = DayInk(
    fill = fillOf(marks, state, disabledContainer),
    number = numberOf(marks, state),
    ring = when {
        !state.today || marks.chosen -> Color.Transparent
        state.enabled -> today
        else -> disabled
    },
    band = when {
        // Fainter than its two ends, which are in the whole of that colour.
        !state.enabled -> disabledContainer.copy(alpha = disabledContainer.alpha * DISABLED_BAND_SHARE)

        marks.preview -> previewContainer

        else -> rangeContainer
    }
)

/** How much of the disabled fill the days between a range's two ends take in a calendar that takes no choice. */
private const val DISABLED_BAND_SHARE = 0.5f

private fun DatePickerPaint.fillOf(
    marks: DayMarks,
    state: DayState,
    disabledContainer: Color
): Color = when {
    marks.chosen -> if (state.enabled) selectedContainer else disabledContainer
    state.hovered && state.choosable -> hover
    else -> Color.Transparent
}

private fun DatePickerPaint.numberOf(
    marks: DayMarks,
    state: DayState
): Color = when {
    !state.enabled -> disabled
    marks.chosen -> selectedContent
    !state.choosable -> disabled
    marks.banded && !marks.preview -> rangeContent
    state.today -> today
    else -> content
}

/**
 * The round mark in the middle of a day's room, and the day's number over it. The number is laid out by itself, not
 * in the mark: in a room too narrow for it, it runs past the mark rather than be cut or left out.
 */
@Composable
private fun DayMark(
    day: PantrixDate,
    ink: DayInk,
    source: MutableInteractionSource,
    fraction: Float
) {
    Box(
        modifier = Modifier
            // Round in a room as wide as a column, which a calendar given more width has wider than it is tall.
            .fillMaxHeight(fraction)
            .aspectRatio(1f, matchHeightConstraintsFirst = true)
            .focusRing(source, CircleShape, focusRingWhereItStands(), PantrixTheme.platform.focusRingWidth)
            .clip(CircleShape)
            .drawBehind {
                drawCircle(ink.fill)
                val width = TODAY_RING.toPx()
                drawCircle(ink.ring, radius = (size.minDimension - width) / 2, style = Stroke(width))
            }
            .indication(source, pantrixPressIndicationWithColor(ink.number))
    )
    PantrixText(
        text = PantrixTheme.strings.number(day.day),
        modifier = Modifier.wrapContentWidth(unbounded = true),
        style = PantrixTheme.typography.label,
        color = ink.number,
        maxLines = 1,
        overflow = TextOverflow.Visible,
        softWrap = false,
        role = TextRole.Decorative
    )
}

/**
 * The band of a stretch under a day's room, [fraction] of its height: round where it ends at the day, and running on
 * to the room's edge towards the day before and the day after where it goes on in the same row. Right to left, the
 * day before is to the right.
 */
private fun DrawScope.drawBand(
    marks: DayMarks,
    colour: Color,
    fraction: Float
) {
    val height = size.minDimension * fraction
    val top = (size.height - height) / 2
    val middle = size.width / 2
    val rtl = layoutDirection == LayoutDirection.Rtl
    drawCircle(colour, radius = height / 2)
    if (marks.before) drawRect(colour, Offset(if (rtl) middle else 0f, top), Size(size.width - middle, height))
    if (marks.after) drawRect(colour, Offset(if (rtl) 0f else middle, top), Size(size.width - middle, height))
}

/**
 * Walks the focus from [day] by the key of [event], where it is one of a calendar's: to the day it walks to, within
 * the calendar's ends, turning to its month and telling a screen reader of it where that is another. True where the
 * key was the calendar's.
 *
 * A key pressed before the focus has come to the day the last one sent it to walks on from that day: the focus moves
 * a frame after the key, and keys held down or typed fast come quicker.
 */
private fun CalendarWalk.walked(
    event: KeyEvent,
    day: PantrixDate,
    look: CalendarLook,
    bounds: DayBounds,
    strings: PantrixStrings
): Boolean {
    val from = wanted ?: day
    val to = if (event.type == KeyEventType.KeyDown) {
        dayFor(event.key, event.isShiftPressed, from, look.rtl, look.firstDayOfWeek)
    } else {
        null
    }
    if (to == null) return false
    val target = bounds.clamp(to)
    turnTo(monthOf(target), strings.monthOf(monthOf(target)))
    wanted = target
    return true
}

/** What a screen reader is told of a day's [place] in a stretch. */
private fun PantrixStrings.placeWords(place: StretchPlace): String = when (place) {
    StretchPlace.Start -> rangeStart
    StretchPlace.Within -> inRange
    StretchPlace.End -> rangeEnd
}

/** A day's own key among a calendar's parts: `2026_10_17`, whatever month is on show. */
internal fun keyOf(day: PantrixDate): String = day.toString().replace('-', '_')

private const val PREVIOUS = "previous"
private const val NEXT = "next"
private const val YEARS_KEY = "years"
private const val HALF_TURN = 180f
private val TITLE_ICON = 16.dp
private val TODAY_RING = 1.dp
