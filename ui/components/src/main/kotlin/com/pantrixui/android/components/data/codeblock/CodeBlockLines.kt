package com.pantrixui.android.components.data.codeblock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.AsTallAsItsLines
import com.pantrixui.android.components.data.common.CodeWidth
import com.pantrixui.android.components.data.common.MANY_LINES
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.data.common.TALLEST
import com.pantrixui.android.components.data.common.scrollsSideways
import com.pantrixui.android.components.data.common.windowRoom
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.scrollbar.ScrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.SelectableIf
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * What every line of a code block is drawn with.
 *
 * @property type The theme's code type as the lines set it: each line of text as tall as the type's line height.
 * @property softWrap Whether a line too long for the block goes on under itself.
 * @property digits How wide the widest line number is, or nothing where the lines carry no numbers.
 * @property first The number of the first line.
 * @property signs How wide the widest sign a mark puts before its line's number is, or nothing where no mark has one.
 */
@Immutable
@Suppress("LongParameterList") // Everything the lines are drawn with, gathered once for every line.
internal class CodeLook(
    val style: CodeBlockStyle,
    val paint: CodeBlockPaint,
    val type: TextStyle,
    val tag: String?,
    val tagKey: String?,
    val softWrap: Boolean,
    val digits: Dp,
    val first: Int,
    val signs: Dp = 0.dp
) {
    /** Whether the lines carry their numbers. */
    val numbered: Boolean get() = digits != 0.dp

    /** The room the marks' signs take before the line numbers: the widest sign and the gap after it, or nothing. */
    val signRoom: Dp get() = if (signs != 0.dp) signs + style.gutterGap else 0.dp

    /** The room before the code: the signs of the marks, the line numbers and the gap after each, or nothing. */
    val gutter: Dp get() = signRoom + if (numbered) digits + style.gutterGap else 0.dp

    /** How far from the block's left side the code starts: past the side's room and the line numbers. */
    val codeStart: Dp get() = style.horizontalPadding + gutter

    /** The tag of a part of the block: a line and the message under it, by the line's number. */
    @Composable
    fun tagOf(
        part: String,
        key: String
    ): String? = rememberPartTestTag(tag, tagKey, part = part, key = key)
}

/**
 * The lines of a code block one under another, each with the message of its mark under it. Only the lines on the
 * screen are built.
 *
 * The lines are laid out from the left, as code is written in every language.
 *
 * @param reading the direction the app is written in. A message under a line is the app's own words and is laid out
 *   as they are, in a block that is laid out from the left.
 * @param over the room over the first line: the style's, or nothing under the strip of a button that stands alone.
 */
@Composable
internal fun CodeLines(
    lines: List<CodeLine>,
    look: CodeLook,
    selectable: Boolean,
    reading: LayoutDirection,
    over: Dp
) {
    val state = rememberLazyListState()
    val scroll = remember { SidewaysScroll() }
    val width = rememberCodeWidth(lines, look)
    val bars = rememberCodeScrollBars(state, scroll)
    // A list with nothing to scroll takes no drag and no wheel: in a page that scrolls they are the page's.
    val scrolls by remember(state) { derivedStateOf { state.canScrollForward || state.canScrollBackward } }
    // A text of many lines is not built whole where it is told no height: it is no taller than the window, and
    // scrolls.
    val room = if (lines.size > MANY_LINES) windowRoom(look.style.borderWidth) else TALLEST
    val density = LocalDensity.current
    val asksFor = remember(lines, look, over, density) { askedHeight(lines, look, over, density) }
    Box(
        modifier = Modifier
            .scrollBars(bars.first, bars.second, look.paint.lineNumber, topRoom = 0.dp, direction = LayoutDirection.Ltr)
            // The code stops at its ends: its numbers and the bands of its marks are not pulled along with it.
            .scrollsSideways(scroll, pastItsEnds = false)
            .limiting(scroll, width, look)
    ) {
        SelectableIf(selectable) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().then(AsTallAsItsLines(room, asksFor)),
                state = state,
                contentPadding = PaddingValues(top = over, bottom = look.style.verticalPadding),
                userScrollEnabled = scrolls
            ) {
                itemsIndexed(
                    items = lines,
                    key = { index, _ -> index },
                    contentType = { _, line -> line.mark?.message != null }
                ) { index, line ->
                    Line(line, number = look.first + index, look, scroll, width, reading)
                }
            }
        }
    }
}

/**
 * How tall the lines of a block are, in pixels, told before they are built, for a parent that sizes its children by
 * what they ask for: each line is its type's line high and its padding over and under, with the room [over] the first
 * and the block's room under the last. Only where it can be told so: a document of no more lines than are built at
 * once, whose lines do not go on under themselves and carry no message under them, each of which is as tall as its
 * words wrap to. Zero for any other, which takes the height it is given.
 */
private fun askedHeight(
    lines: List<CodeLine>,
    look: CodeLook,
    over: Dp,
    density: Density
): Int {
    val oneLineEach = !look.softWrap && lines.none { it.mark?.message != null } && look.type.lineHeight.isSp
    if (lines.size > MANY_LINES || !oneLineEach) return 0
    return with(density) {
        val line = ceil(look.type.lineHeight.toPx()).toInt() + look.style.linePadding.roundToPx() * 2
        line * lines.size + over.roundToPx() + look.style.verticalPadding.roundToPx()
    }
}

/**
 * The width of the code, started from the width of the line of the most letters: in a type whose letters are all
 * one width that line is the widest, and in any other it is near it. It starts again with other lines and with
 * whatever else makes a line of the same words another width.
 */
@Composable
private fun rememberCodeWidth(
    lines: List<CodeLine>,
    look: CodeLook
): CodeWidth {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    return remember(lines, look.type, look.softWrap, measurer) {
        // Lines that go on under themselves are as wide as the block, and nothing scrolls sideways.
        val longest = if (look.softWrap) null else lines.maxByOrNull { it.text.length }
        CodeWidth(least = longest?.let { measurer.measure(AnnotatedString(it.text), look.type).size.width } ?: 0)
    }
}

/** The two bars of a block: the one down its side, which follows the list, and the one along its foot. */
@Composable
private fun rememberCodeScrollBars(
    state: LazyListState,
    scroll: SidewaysScroll
): Pair<ScrollBar, ScrollBar> = remember(state, scroll) {
    val down = state.scrollBar()
    val across = ScrollBar(
        span = { scroll.span(fromTheRight = false) },
        scrollBy = { scroll.moveBy(it) },
        moving = { scroll.scrollable.isScrollInProgress }
    )
    down to across
}

/**
 * Tells [scroll] how far the code can go sideways, each time the lines are measured: as far as brings the end of
 * the widest line the side's room away from the block's right edge. Code that goes on under itself goes nowhere.
 *
 * It is one place that reads how far the code is, and not every line: the lines are placed again when the code
 * moves, and none is measured again.
 */
private fun Modifier.limiting(
    scroll: SidewaysScroll,
    width: CodeWidth,
    look: CodeLook
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val window = (placeable.width - look.codeStart.roundToPx()).coerceAtLeast(0)
    val range = if (look.softWrap) 0 else width.pixels + look.style.horizontalPadding.roundToPx() - window
    scroll.limitTo(range = range.coerceAtLeast(0), window = window)
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * One line of the code: its number, where the lines are numbered, and its words, which pass under the numbers when
 * the code is scrolled sideways. A line with a mark is drawn on the mark's band, with the mark's message under it.
 */
@Composable
private fun Line(
    line: CodeLine,
    number: Int,
    look: CodeLook,
    scroll: SidewaysScroll,
    width: CodeWidth,
    reading: LayoutDirection
) {
    val mark = line.mark
    val theme = PantrixTheme.colors
    val role = mark?.tone?.of(theme)
    val bar = if (mark?.showBar == false) null else mark?.bar?.of(theme) ?: role
    val paint = remember(look.paint, role) { if (role == null) look.paint else look.paint.on(role) }
    val words = remember(line.text, line.tokens, paint) { line.written(paint) }
    val measure = remember(look, width) { LineMeasurePolicy(look, width) }
    Column(modifier = Modifier.fillMaxWidth().marked(role, bar, look.style.barWidth)) {
        Layout(
            content = {
                PantrixText(
                    text = words,
                    modifier = Modifier.layoutId(WORDS).clipToBounds().sliding(scroll, width, look),
                    style = look.type,
                    // Whether the words go on under themselves is in the room they are measured in: all they
                    // ask for, or the block's. They are never short of it, and never cut short.
                    color = paint.text
                )
                if (look.numbered) LineNumber(number, look, paint)
                mark?.gutter?.let { sign -> Sign(sign, look, paint) }
            },
            modifier = Modifier
                .pantrixTestTag(look.tagOf("Line", number.toString()))
                // What the mark says of the line where nothing on the screen says it, read with its words.
                .thenIf(mark?.description != null) {
                    semantics(mergeDescendants = true) { stateDescription = mark?.description.orEmpty() }
                },
            measurePolicy = measure
        )
        val message = mark?.message
        if (role != null && message != null) Note(mark, message, number, role, look, reading)
    }
}

/**
 * The band of a mark behind a line and what is under it, in the soft fill of the mark's [role], and the bar down
 * its left edge in the colour of [barRole], where the mark shows one: at the left in every language, where a line
 * of code starts.
 */
private fun Modifier.marked(
    role: PantrixColor?,
    barRole: PantrixColor?,
    bar: Dp
): Modifier = if (role == null) {
    this
} else {
    drawBehind {
        drawRect(role.container)
        if (barRole != null) drawRect(barRole.color, size = Size(bar.toPx(), size.height))
    }
}

/**
 * The number before a line. It says nothing to a screen reader, which reads the code a line at a time and is told
 * nothing by a count before each, and a selection leaves it out.
 */
@Composable
private fun LineNumber(
    number: Int,
    look: CodeLook,
    paint: CodeBlockPaint
) {
    DisableSelection {
        PantrixText(
            text = number.toString(),
            modifier = Modifier.layoutId(NUMBER),
            style = look.type,
            color = paint.lineNumber,
            role = TextRole.Decorative
        )
    }
}

/**
 * The sign a mark puts before its line's number, written as the number is. A screen reader does not read it, and a
 * selection leaves it out: what the line is stands in the mark's message.
 */
@Composable
private fun Sign(
    sign: String,
    look: CodeLook,
    paint: CodeBlockPaint
) {
    DisableSelection {
        PantrixText(
            text = sign,
            modifier = Modifier.layoutId(SIGN),
            style = look.type,
            color = paint.lineNumber,
            role = TextRole.Decorative
        )
    }
}

/**
 * The message of a mark, under its line: the tone's icon, the message, and what said so at its end. It starts
 * where the code starts, on the mark's band, and is written in what the theme pairs with that band.
 *
 * It is one thing to a screen reader, which comes to it after the line. A selection leaves it out: it is said
 * about the code, and is no part of it.
 */
@Composable
private fun Note(
    mark: CodeMark,
    message: String,
    number: Int,
    role: PantrixColor,
    look: CodeLook,
    reading: LayoutDirection
) {
    val style = look.style
    DisableSelection {
        Row(
            modifier = Modifier
                .pantrixTestTag(look.tagOf("Note", number.toString()))
                .semantics(mergeDescendants = true) {}
                // Close under the line it is about, and further from the line after it.
                .padding(
                    start = look.codeStart,
                    top = style.verticalPadding / 2,
                    end = style.horizontalPadding,
                    bottom = style.verticalPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(NOTE_GAP),
            verticalAlignment = Alignment.CenterVertically
        ) {
            mark.tone.icon()?.let { icon ->
                PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize, tint = role.color)
            }
            // The message is the app's own words, and is read in the app's direction: only its place is the code's.
            CompositionLocalProvider(LocalLayoutDirection provides reading) {
                PantrixText(
                    text = message,
                    modifier = Modifier.weight(1f),
                    style = PantrixTheme.typography.footnote,
                    color = role.onContainer
                )
            }
            mark.source?.let { source ->
                PantrixText(
                    text = source,
                    style = PantrixTheme.typography.caption,
                    color = role.onContainer,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * This line as it is written: its text, with each token's colour over the letters it holds. What no token holds
 * keeps the colour the text is given.
 *
 * The text goes in once and the colours go over it in the tokens' order, so that where two lie over the same letters
 * the later one colours them. A token that reaches past the line's end is cut there.
 */
internal fun CodeLine.written(paint: CodeBlockPaint): AnnotatedString {
    if (tokens.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        tokens.forEach { token ->
            val start = token.start.coerceIn(0, text.length)
            val end = token.end.coerceIn(start, text.length)
            if (start < end) {
                // A comment's colour is a quiet one, which alone does not tell it from the code: it is slanted too.
                // The upright is said and not left out, so that a later token over a part of a comment is upright.
                val slant = if (token.kind == CodeTokenKind.Comment) FontStyle.Italic else FontStyle.Normal
                addStyle(SpanStyle(color = paint.of(token.kind), fontStyle = slant), start, end)
            }
        }
    }
}

/**
 * Places a line's sign, its number and its words. The sign stands at the start of the room before the code, the
 * number ends where the widest number ends, and the words start after the gap, in a window that reaches to the
 * block's right edge.
 *
 * Told no width, a line is as wide as the widest line of the code, so that the band of a mark on a short line
 * reaches as far as one on a long line.
 */
private class LineMeasurePolicy(
    private val look: CodeLook,
    private val widest: CodeWidth
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val style = look.style
        val side = style.horizontalPadding.roundToPx()
        val over = style.linePadding.roundToPx()
        val start = look.codeStart.roundToPx()
        val window = if (constraints.hasBoundedWidth) {
            Constraints(maxWidth = (constraints.maxWidth - start).coerceAtLeast(0))
        } else {
            Constraints()
        }
        val words = measurables.first { it.layoutId == WORDS }.measure(window)
        val number = measurables.firstOrNull { it.layoutId == NUMBER }?.measure(Constraints())
        val sign = measurables.firstOrNull { it.layoutId == SIGN }?.measure(Constraints())
        // The widest line has been seen by now, this one among them.
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else start + widest.pixels + side
        return layout(width, words.height + over * 2) {
            sign?.place(side, over)
            number?.place(side + look.signRoom.roundToPx() + look.digits.roundToPx() - number.width, over)
            words.place(start, over)
        }
    }
}

/**
 * A line's words in their window: measured as wide as they are and placed as far back as the code is scrolled, in a
 * window as wide as the room after the line numbers, or as the words themselves where the block is told no width.
 * Words that go on under themselves are measured in that room, less the room at the block's side, and stay where
 * they are.
 *
 * How far the code is scrolled is read where the words are placed: a scroll places the lines again and measures none.
 */
private fun Modifier.sliding(
    scroll: SidewaysScroll,
    width: CodeWidth,
    look: CodeLook
): Modifier = layout { measurable, constraints ->
    val side = look.style.horizontalPadding.roundToPx()
    val wraps = look.softWrap && constraints.hasBoundedWidth
    val told = if (wraps) Constraints(maxWidth = (constraints.maxWidth - side).coerceAtLeast(0)) else Constraints()
    val placeable = measurable.measure(told)
    // Words that go on under themselves are no wider than the block, and their width is asked for by nothing.
    width.seen(placeable.width)
    val window = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
    layout(window, placeable.height) { placeable.place(-scroll.value.roundToInt(), 0) }
}

private const val WORDS = "words"
private const val NUMBER = "number"
private const val SIGN = "sign"

/** Between the icon, the message and what said so, in the message under a line. */
private val NOTE_GAP = 8.dp
