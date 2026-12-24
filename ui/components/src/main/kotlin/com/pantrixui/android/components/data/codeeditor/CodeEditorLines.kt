package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeLine
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.data.codeblock.written
import com.pantrixui.android.components.data.common.CodeWidth
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.data.common.TabRoom
import com.pantrixui.android.components.data.common.scrollsSideways
import com.pantrixui.android.components.data.common.withTabs
import com.pantrixui.android.components.elements.scrollbar.ScrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * What every line of an editor is drawn with.
 *
 * @property type The code type as the lines set it: every line exactly [rowPx] pixels tall, in the field and out of
 *   it, so that the lines the field holds stand where the drawn ones would.
 * @property rowPx How tall a line is, in pixels.
 * @property digits How wide the widest line number is, or nothing where the lines carry no numbers.
 * @property tabs How a tab is laid out, four spaces wide ([rememberTabRoom]).
 * @property signs How wide the widest sign a line's mark puts before its number is, or nothing where no mark has one.
 * @property softWrap Whether a line too long for the editor goes on under itself, a row at a time, rather than
 *   scrolling sideways.
 */
@Immutable
@Suppress("LongParameterList") // Everything the lines are drawn with, gathered once for every line.
internal class EditorLook(
    val style: CodeEditorStyle,
    val paint: CodeEditorPaint,
    val type: TextStyle,
    val rowPx: Int,
    val digits: Dp,
    val tag: String?,
    val tagKey: String?,
    val tabs: TabRoom = TabRoom.Own,
    val signs: Dp = 0.dp,
    val softWrap: Boolean = false
) {
    /** Whether the lines carry their numbers. */
    val numbered: Boolean get() = digits != 0.dp

    /** The room the marks' signs take before the line numbers: the widest sign and the gap after it, or nothing. */
    val signRoom: Dp get() = if (signs != 0.dp) signs + style.gutterGap else 0.dp

    /** The room before the code: the marks' signs, the line numbers and the gap after each, or nothing. */
    val gutter: Dp get() = signRoom + if (numbered) digits + style.gutterGap else 0.dp

    /** How far from the editor's left side the code starts: past the side's room, the signs and the line numbers. */
    val codeStart: Dp get() = style.horizontalPadding + gutter
}

/**
 * What the field over the window is told by the editor's call.
 *
 * @property spoken What a screen reader says of the field: the editor's name.
 */
@Immutable
internal class FieldSettings(
    val enabled: Boolean,
    val readOnly: Boolean,
    val focusRequester: FocusRequester,
    val interactionSource: MutableInteractionSource,
    val spoken: String
)

/**
 * The lines of an editor one under another: a line drawn for each line outside the window, and the window's text
 * field, all of them as tall as one another. Only the lines on the screen are built.
 *
 * Code is laid out from the left, as it is written in every language.
 */
@Composable
internal fun CodeEditorLines(
    engine: CodeEditorEngine,
    highlights: CodeHighlights<Any>?,
    marks: EditorMarks,
    look: EditorLook,
    field: FieldSettings,
    focused: Boolean,
    modifier: Modifier
) {
    val width = remember(engine) { CodeWidth(least = 0) }
    val measurer = rememberTextMeasurer()
    val bars = remember(engine) {
        val down = ScrollBar(
            span = { engine.span() },
            scrollBy = { engine.list.dispatchRawDelta(it) },
            moving = { engine.list.isScrollInProgress },
            jumpTo = { engine.jumpTo(it) }
        )
        val across = ScrollBar(
            span = { engine.sideways.span(fromTheRight = false) },
            scrollBy = { engine.sideways.moveBy(it) },
            moving = { engine.sideways.scrollable.isScrollInProgress }
        )
        down to across
    }
    val window = engine.window
    val lineCount = engine.state.lineCount
    // A note a mouse or the focus is in stays as it was, whatever the caret and the mouse say of the text now.
    val note = engine.heldNote ?: marks.noteFor(engine.state, engine.hover, focused)
    SideEffect { engine.shownNote = note }
    val room = engine.wrapRoom
    val lineRows = remember(measurer, look, room) { if (look.softWrap) LineRows(measurer, look, room) else null }
    SideEffect { engine.lineRows = lineRows }
    Box(
        modifier = modifier
            .scrollBars(bars.first, bars.second, look.paint.code.lineNumber, topRoom = 0.dp)
            .matchTicks(engine, look)
            .scrollsSideways(engine.sideways, pastItsEnds = false)
            .limiting(engine, width, look)
            .pointerInput(engine, look) { followsTheMouse(engine, look) }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Lines", key = "window")),
            state = engine.list,
            contentPadding = PaddingValues(vertical = look.style.verticalPadding)
        ) {
            items(count = window.first) { line ->
                DrawnLine(line, engine, highlights, marks, look, width, measurer, field)
            }
            item(key = WINDOW_ITEM) { WindowLines(engine, highlights, marks, look, width, field) }
            items(count = lineCount - window.last) { index ->
                DrawnLine(window.last + index, engine, highlights, marks, look, width, measurer, field)
            }
        }
        note?.let { shown ->
            MarkNote(shown, look, engine, backToText = { field.focusRequester.requestFocus() }) {
                engine.notePlace(shown, look.codeStart.toPx(), look.softWrap)
            }
        }
    }
}

/**
 * Follows a mouse over the lines: the place in the text it is over, for a stretch with a mark to show its message.
 * A finger that moves over the lines scrolls them, and is not followed.
 */
private suspend fun PointerInputScope.followsTheMouse(
    engine: CodeEditorEngine,
    look: EditorLook
) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull()?.takeIf { it.type == PointerType.Mouse } ?: continue
            engine.hover = if (event.type == PointerEventType.Exit) {
                null
            } else {
                engine.offsetAt(change.position, look.codeStart.toPx())
            }
        }
    }
}

/**
 * A line outside the window: its number and its words, coloured by the highlighter, which pass under the numbers
 * when the code is scrolled sideways. A press on it puts the caret there and the window round it, and a drag from it
 * selects as far as the pointer goes.
 */
@Composable
private fun DrawnLine(
    index: Int,
    engine: CodeEditorEngine,
    highlights: CodeHighlights<Any>?,
    marks: EditorMarks,
    look: EditorLook,
    width: CodeWidth,
    measurer: TextMeasurer,
    field: FieldSettings
) {
    val state = engine.state
    val text = state.line(index)
    val before = highlights?.stateBefore(index)
    val theme = PantrixTheme.colors
    // A line with a mark of its own is written in the one colour the theme pairs with the mark's band, and stays on
    // that band with the caret on it.
    val band = marks.lines[index]?.tone?.of(theme)
    val written = remember(text, before, look.paint, band, look.tabs) {
        val shown = text.take(LONG_LINE)
        // A line too long to show whole is read as far as it is shown: a minified file is one line of megabytes.
        val tokens = highlights?.tokensOf(index, shown).orEmpty()
        CodeLine(shown, tokens).written(if (band == null) look.paint.code else look.paint.code.on(band))
            .withTabs(look.tabs)
    }
    val laid = remember { LaidOut() }
    DisposableEffect(engine, index) {
        engine.rows[index] = laid
        onDispose { if (engine.rows[index] === laid) engine.rows.remove(index) }
    }
    val current by remember(state, index) { derivedStateOf { state.lineOf(state.selection.end) == index } }
    val descriptions = marks.descriptionsOn(index)
    val described = if (descriptions.isEmpty()) null else PantrixTheme.strings.list(descriptions)
    Layout(
        content = {
            PantrixText(
                text = written,
                // Where long lines wrap, the words go on under themselves and nothing scrolls sideways.
                modifier = Modifier.layoutId(WORDS).clipToBounds().thenIf(!look.softWrap) {
                    sliding(engine.sideways, width)
                },
                style = look.type,
                color = band?.onContainer ?: look.paint.code.text,
                onTextLayout = { laid.layout = it }
            )
            if (look.numbered) LineNumbers((index + 1).toString(), look)
            marks.lines[index]?.gutter?.let { sign -> Signs(AnnotatedString(sign), band, look) }
            if (text.length > LONG_LINE) CutMark(text.length - LONG_LINE, look, Modifier.layoutId(CUT))
        },
        modifier = Modifier
            .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Line", key = (index + 1).toString()))
            .drawBehind {
                val scroll = engine.sideways.value
                val row = MarkedRow(index, state.lineStart(index), 0, text.length, 0f, size.height)
                // The caret's band is under the marks, and only while the caret can be seen: with the focus.
                if (current && band == null && engine.focused) drawRect(look.paint.currentLine)
                drawMarks(marks, row, laid.layout, look, theme, scroll)
                drawFound(engine.matches, row, laid.layout, look, scroll)
                drawSelection(state, row, laid.layout, look, engine.sideways)
                drawMatch(engine.match, row, laid.layout, look, scroll)
            }
            .pointerInput(engine, index) { pressesOn(index, engine, laid, look, measurer, field) }
            .readAsOne(engine, index, field.enabled, described),
        measurePolicy = remember(engine, look, laid) { DrawnLineMeasure(engine, look, laid) }
    )
}

/**
 * Places a drawn line's number, its sign and its words, in the room after the numbers: wrapped in it, where long
 * lines wrap, and sliding in it where they do not. The mark of a line too long to show whole stands after its last
 * row, its only one where lines do not wrap.
 */
private class DrawnLineMeasure(
    private val engine: CodeEditorEngine,
    private val look: EditorLook,
    private val laid: LaidOut
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val start = look.codeStart.roundToPx()
        val window = (constraints.maxWidth - start).coerceAtLeast(0)
        val room = if (look.softWrap) wrapRoomOf(window, look) else window
        val words = measurables.first { it.layoutId == WORDS }.measure(Constraints(maxWidth = room))
        val gutter = Gutter(measurables, look, this)
        val mark = measurables.firstOrNull { it.layoutId == CUT }?.measure(Constraints())
        return layout(constraints.maxWidth, maxOf(look.rowPx, words.height)) {
            gutter.place(this)
            words.place(start, 0)
            val laidOut = laid.layout
            val last = (laidOut?.lineCount ?: 1) - 1
            val end = when {
                laidOut == null -> 0
                look.softWrap -> laidOut.getLineRight(last).roundToInt()
                else -> laidOut.size.width
            }
            val top = if (look.softWrap && laidOut != null) laidOut.getLineTop(last).roundToInt() else 0
            mark?.place(start + end + CUT_GAP.roundToPx() - engine.sideways.value.roundToInt(), top)
        }
    }
}

/**
 * The text layout a line or the field was last laid out in: what a press on it, its selection and the mark after a
 * line too long to show whole are placed by. A state, read where they are placed, so that they are placed again
 * once the text has been laid out.
 */
@Stable
internal class LaidOut {
    var layout: TextLayoutResult? by mutableStateOf(null, referentialEqualityPolicy())
}

/**
 * The part of the state's selection on the line [row] holds, behind its words: the field draws the selection it
 * holds, and the editor the rest, on the lines it draws, on each row the selection lies on where they wrap. A
 * selected line feed is a sliver at the line's end.
 */
private fun DrawScope.drawSelection(
    state: CodeEditorState,
    row: MarkedRow,
    layout: TextLayoutResult?,
    look: EditorLook,
    scroll: SidewaysScroll
) {
    val selection = state.selection
    if (selection.collapsed || layout == null) return
    val start = row.lineStart
    val end = start + state.line(row.line).length
    if (selection.max < start || selection.min > end) return
    val origin = look.codeStart.toPx() - scroll.value
    val feed = if (selection.max > end) FEED_WIDTH.toPx() else 0f
    val last = layout.getLineForOffset(layout.layoutInput.text.length)
    layout.forEachRowOf(row, selection.min - start, selection.max - start) { along, until, top ->
        val left = origin + along
        val right = origin + until + if (layout.getLineForVerticalPosition(top + 1) == last) feed else 0f
        // What lies under the line numbers is not drawn.
        val from = maxOf(left, look.codeStart.toPx())
        if (right > from) drawRect(look.paint.selection, Offset(from, top), Size(right - from, look.rowPx.toFloat()))
    }
}

/**
 * Answers a press on the drawn line at [index]: the caret goes where it was, or the selection is taken there with
 * Shift held, and the field takes the focus. A drag from it takes the selection to the line and the column the
 * pointer is over, by the rows' one height, and the window comes round the caret once the pointer is up.
 */
private suspend fun PointerInputScope.pressesOn(
    index: Int,
    engine: CodeEditorEngine,
    laid: LaidOut,
    look: EditorLook,
    measurer: TextMeasurer,
    field: FieldSettings
) {
    awaitEachGesture {
        val down = awaitFirstDown(pass = PointerEventPass.Main)
        val layout = laid.layout ?: return@awaitEachGesture
        down.consume()
        engine.pointerDown = true
        val codeX = { x: Float -> x - look.codeStart.toPx() + engine.sideways.value }
        // Where lines wrap, on the row the press is on.
        val y = if (look.softWrap) down.position.y else 0f
        val column = layout.getOffsetForPosition(Offset(codeX(down.position.x), y)).coerceAtMost(LONG_LINE)
        val start = engine.state.lineStart(index) + column
        engine.pressAt(start, extend = currentEvent.keyboardModifiers.isShiftPressed)
        if (field.enabled) engine.focusWanted = true
        try {
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed) break
                change.consume()
                val place = if (look.softWrap) {
                    // Over lines that wrap, on the row and the line the pointer is over, as the list has them.
                    engine.dragPlace(index, change.position, look.codeStart.toPx())
                } else {
                    val rows = floor(change.position.y / look.rowPx).toInt()
                    val line = (index + rows).coerceIn(0, engine.state.lineCount - 1)
                    val text = AnnotatedString(engine.state.line(line).take(LONG_LINE)).withTabs(look.tabs)
                    val at = Offset(codeX(change.position.x), 0f)
                    engine.state.lineStart(line) + measurer.measure(text, look.type).getOffsetForPosition(at)
                }
                place?.let { engine.pressAt(it, extend = true) }
            }
        } finally {
            engine.pointerDown = false
            engine.follow()
        }
    }
}

/**
 * The lines the window holds: their numbers, and the text field over their text, which passes under the numbers
 * when the code is scrolled sideways. The band of the caret's line is drawn behind the field.
 */
@Composable
private fun WindowLines(
    engine: CodeEditorEngine,
    highlights: CodeHighlights<Any>?,
    marks: EditorMarks,
    look: EditorLook,
    width: CodeWidth,
    field: FieldSettings
) {
    val window = engine.window
    val state = engine.state
    val theme = PantrixTheme.colors
    val laid = remember { LaidOut() }
    engine.windowLaid = laid
    val cut = remember(window) { (window.first until window.last).filter(window::cuts) }
    Layout(
        content = {
            if (look.softWrap) {
                // Each line's number and sign by its first row, which only the field's layout knows.
                WrappedGutter(window, marks, look)
            } else {
                if (look.numbered) {
                    LineNumbers(((window.first + 1)..window.last).joinToString(separator = "\n"), look)
                }
                if (look.signs > 0.dp) WindowSigns(window, marks, look)
            }
            WindowField(engine, highlights, marks, look, width, field, laid, Modifier.layoutId(WORDS))
            cut.forEach { line ->
                CutMark(window.document.line(line).length - LONG_LINE, look, Modifier.layoutId(CUT + line))
            }
        },
        modifier = Modifier.drawBehind { drawWindowBehind(engine, window, marks, look, theme, laid) },
        measurePolicy = { measurables, constraints ->
            val start = look.codeStart.roundToPx()
            val area = (constraints.maxWidth - start).coerceAtLeast(0)
            val words = if (look.softWrap) {
                // As wide as the room the drawn lines wrap in, and as tall as the rows the window's lines take.
                val room = wrapRoomOf(area, look)
                measurables.first { it.layoutId == WORDS }.measure(Constraints(minWidth = room, maxWidth = room))
            } else {
                val height = window.lineCount * look.rowPx
                measurables.first { it.layoutId == WORDS }
                    .measure(Constraints(maxWidth = area, minHeight = height, maxHeight = height))
            }
            val gutter = Gutter(measurables, look, this)
            val marks = cut.map { line ->
                line to measurables.first { it.layoutId == CUT + line }.measure(Constraints())
            }
            layout(constraints.maxWidth, words.height) {
                val fieldLayout = if (look.softWrap) laid.layout?.takeIf { window.laysOut(it) } else laid.layout
                gutter.place(this) { line -> window.placeOf(line, look, fieldLayout).top.roundToInt() }
                words.place(start, 0)
                fieldLayout ?: return@layout
                val back = engine.sideways.value.roundToInt() - start - CUT_GAP.roundToPx()
                for ((line, mark) in marks) {
                    // After the line's last row: its only one where lines do not wrap.
                    val end = window.fieldStartOf(line) + if (look.softWrap) window.shownOf(line) else 0
                    val inField = fieldLayout.getLineForOffset(end)
                    val x = fieldLayout.getLineRight(inField).roundToInt() - back
                    val y = if (look.softWrap) {
                        fieldLayout.getLineTop(inField).roundToInt()
                    } else {
                        (line - window.first) * look.rowPx
                    }
                    mark.place(x, y)
                }
            }
        }
    )
}

/**
 * What is drawn behind the field over [window], the window it was laid out for: the band of the caret's line where
 * the line has no mark of its own and the editor has the focus, the marks of its lines over it, and the edges round
 * the bracket by the caret and the one it pairs with.
 */
private fun DrawScope.drawWindowBehind(
    engine: CodeEditorEngine,
    window: CodeWindow,
    marks: EditorMarks,
    look: EditorLook,
    theme: PantrixColors,
    laid: LaidOut
) {
    val state = engine.state
    val document = window.document
    // Where lines wrap, the window's lines are placed by the field's layout of its text, and drawn on once it has one.
    val fresh = if (look.softWrap) laid.layout?.takeIf { window.laysOut(it) } else null
    if (look.softWrap && fresh == null) return

    fun rowOf(line: Int): MarkedRow {
        val place = window.placeOf(line, look, fresh)
        val start = window.fieldStartOf(line)
        return MarkedRow(line, document.lineStart(line), start, start + window.shownOf(line), place.top, place.height)
    }
    val caretLine = state.lineOf(state.selection.end)
    // A line with a mark of its own is on the mark's band, the caret's too. Without the focus no caret is drawn, and
    // its band would mark one line of a text being read for nothing.
    if (engine.focused && window.holds(caretLine) && marks.lines[caretLine] == null) {
        val place = window.placeOf(caretLine, look, fresh)
        drawRect(look.paint.currentLine, Offset(0f, place.top), Size(size.width, place.height))
    }
    // Over the caret's band: a stretch's wavy line and its line's dot stay where the caret is.
    for (line in window.first until window.last) {
        drawMarks(marks, rowOf(line), laid.layout, look, theme, engine.sideways.value)
    }
    val matches = engine.matches?.takeIf { it.document === document }
    if (matches != null) {
        for (line in window.first until window.last) {
            drawFound(matches, rowOf(line), laid.layout, look, engine.sideways.value)
        }
    }
    val match = engine.match
    for (line in listOfNotNull(match?.near?.line, match?.far?.line).distinct().filter(window::holds)) {
        drawMatch(match, rowOf(line), laid.layout, look, engine.sideways.value)
    }
}

/**
 * What stands after a line too long to show whole: how many more characters it holds, as a list says how many more
 * rows it has.
 */
@Composable
private fun CutMark(
    more: Int,
    look: EditorLook,
    modifier: Modifier
) {
    PantrixText(
        text = PantrixTheme.strings.more(more),
        modifier = modifier,
        style = look.type,
        color = look.paint.code.lineNumber
    )
}

/**
 * Words in their window: measured as wide as they are and placed as far back as the code is scrolled, in a window as
 * wide as the room after the line numbers. How far the code is scrolled is read where the words are placed.
 *
 * @param fieldWidth how wide the field's widest line is, where these are the field's words: the field is at least as
 *   wide as what is on the screen, so that a press beside a short line reaches it, and that width is not its words'.
 */
internal fun Modifier.sliding(
    scroll: SidewaysScroll,
    width: CodeWidth,
    fieldWidth: (() -> Int)? = null
): Modifier = layout { measurable, constraints ->
    val window = constraints.maxWidth
    val least = if (fieldWidth != null) window + scroll.value.roundToInt() else 0
    val placeable = measurable.measure(
        Constraints(minWidth = least, minHeight = constraints.minHeight, maxHeight = constraints.maxHeight)
    )
    width.seen(fieldWidth?.invoke() ?: placeable.width)
    layout(window, placeable.height) { placeable.place(-scroll.value.roundToInt(), 0) }
}

/**
 * Tells the [engine]'s sideways scroll how far the code can go, each time the lines are measured: as far as brings
 * the end of the widest line the side's room away from the editor's right edge. Where lines wrap nothing scrolls
 * sideways, and the engine is told the room the lines wrap in instead.
 */
private fun Modifier.limiting(
    engine: CodeEditorEngine,
    width: CodeWidth,
    look: EditorLook
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val window = (placeable.width - look.codeStart.roundToPx()).coerceAtLeast(0)
    val range = width.pixels + look.style.horizontalPadding.roundToPx() + CARET_ROOM.roundToPx() - window
    engine.sideways.limitTo(range = if (look.softWrap) 0 else range.coerceAtLeast(0), window = window)
    if (look.softWrap) engine.wrapRoom = wrapRoomOf(window, look)
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * Scrolls the code sideways so that the caret at [caret], a place in the field's text laid out in [layout], is on
 * the screen, with a little room on its side.
 */
internal fun CodeEditorEngine.keepCaretInView(
    layout: TextLayoutResult,
    caret: Int
) {
    val rect: Rect = layout.getCursorRect(caret.coerceIn(0, layout.layoutInput.text.length))
    val window = sideways.window
    if (window <= 0) return
    val room = minOf(window / CARET_ROOM_SHARE, CARET_MARGIN_PX).toFloat()
    when {
        rect.left < sideways.value + room -> sideways.moveBy(rect.left - room - sideways.value)
        rect.right > sideways.value + window - room -> sideways.moveBy(rect.right + room - window - sideways.value)
    }
}

/**
 * A drawn line as a screen reader reads it: as one, its words and the mark of a line too long to show whole, with
 * what its marks are [described] by; and, in an editor that is [enabled], as one it can press, which puts the caret
 * at the line's start as a press there does.
 */
private fun Modifier.readAsOne(
    engine: CodeEditorEngine,
    index: Int,
    enabled: Boolean,
    described: String?
): Modifier = semantics(mergeDescendants = true) {
    described?.let { stateDescription = it }
    if (enabled) {
        onClick {
            engine.pressAt(engine.state.lineStart(index), extend = false)
            engine.focusWanted = true
            true
        }
    }
}

/**
 * Places the caret at [offset], a place in the text, as a press there does, or takes the selection there where
 * [extend] is: a press with Shift held.
 */
private fun CodeEditorEngine.pressAt(
    offset: Int,
    extend: Boolean
) {
    val held = state.selection
    state.selection = if (extend) TextRange(held.start, offset) else TextRange(offset)
}

internal const val WORDS = "words"
private const val CUT = "cut"
internal const val WINDOW_ITEM = "window"

/** Between the end of a line too long to show whole and the mark after it. */
private val CUT_GAP = 8.dp

/** How wide a selected line feed is drawn at a line's end. */
private val FEED_WIDTH = 6.dp

/** The room after the widest line, for the caret at its end. */
private val CARET_ROOM = 4.dp

/** The share of the window's width, and the most pixels, kept beside the caret as the code scrolls to it. */
private const val CARET_ROOM_SHARE = 8
private const val CARET_MARGIN_PX = 48
