package com.pantrixui.android.components.data.diffview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.data.codeblock.CodeBlockPaint
import com.pantrixui.android.components.data.codeblock.CodeLine
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.data.codeblock.written
import com.pantrixui.android.components.data.common.CodeNote
import com.pantrixui.android.components.data.common.CodeWidth
import com.pantrixui.android.components.data.common.NotePlace
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.data.common.withTabs
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import kotlin.math.roundToInt

/**
 * One column's part of a row: a side of a line, its numbers, its sign, and how it is painted.
 *
 * @property numbers The numbers the part carries, a text's each: one side by side, the two texts' in one column, a
 *   null where a text has no such line.
 * @property paint The side of a change it is painted as, or null for an unchanged line, drawn as code is.
 * @property said What a screen reader is told of it beside its words: which side of a change it is, and its line.
 * @property mark What is said about the side the part shows, or nothing.
 * @property noteKey What names the part's [mark] among the view's parts: the line's place and its side.
 */
@Immutable
internal data class DiffCell(
    val text: String,
    val tokens: List<CodeToken>,
    val marks: List<TextRange>,
    val numbers: List<Int?>,
    val sign: String?,
    val paint: DiffSidePaint?,
    val said: String?,
    val mark: CodeMark? = null,
    val noteKey: String = ""
)

/**
 * A row of lines: side by side the line of the text before and the line across from it, crossed where one text alone
 * has a line; in one column one side of it. A change is drawn on its fill from side to side, and the change shown has
 * a bar down the row's start.
 */
@Composable
internal fun LineRow(
    row: DiffRow.Line,
    content: DiffContent,
    look: DiffLook,
    scroll: SidewaysScroll,
    width: CodeWidth,
    shown: Boolean
) {
    val line = row.line
    val key = when (row.side) {
        DiffSide.Both -> "${row.at}"
        DiffSide.Before -> "${row.at}_before"
        DiffSide.After -> "${row.at}_after"
    }
    val strings = PantrixTheme.strings
    val before = line.before?.let { beforeCell(it, row, content, look, strings.diffRemoved(line.beforeNumber ?: 0)) }
    val after = line.after?.let { afterCell(it, row, content, look, strings.diffAdded(line.afterNumber ?: 0)) }
    val tag = look.tagOf("Row", key)
    if (look.unified) {
        val cell = if (row.side == DiffSide.Before) before else after
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pantrixTestTag(tag)
                .drawBehind { unifiedFills(cell?.paint?.fill, shown, look) }
        ) {
            if (cell != null) Cell(cell, look, scroll, width, hidden = false)
        }
    } else {
        Layout(
            content = {
                if (before != null) Cell(before, look, scroll, width, hidden = false) else Box(Modifier)
                // An unchanged line says the same on both sides, and is read once.
                val twice = before != null && after?.paint == null
                if (after != null) Cell(after, look, scroll, width, hidden = twice) else Box(Modifier)
            },
            modifier = Modifier
                .fillMaxWidth()
                .pantrixTestTag(tag)
                .drawBehind { sideBySideFills(before, after, shown, look) },
            measurePolicy = remember(look) { TwoColumns(look) }
        )
    }
}

/**
 * The part of [row] the text before has: its line, its number, and for a change its sign, its side's colours and
 * what a screen reader is told of it, [said].
 */
private fun beforeCell(
    text: String,
    row: DiffRow.Line,
    content: DiffContent,
    look: DiffLook,
    said: String
): DiffCell {
    val line = row.line
    val changed = line.kind != DiffKind.Unchanged
    return DiffCell(
        text = text,
        tokens = content.before[row.at],
        marks = line.beforeMarks,
        numbers = if (look.unified) listOf(line.beforeNumber, null) else listOf(line.beforeNumber),
        sign = REMOVED_SIGN.takeIf { changed },
        paint = look.paint.removed.takeIf { changed },
        said = said.takeIf { changed },
        mark = line.beforeMark,
        noteKey = "${row.at}_before"
    )
}

/**
 * The part of [row] the text after has. In one column an unchanged line carries both numbers, and the side a change
 * put in its own alone; an unchanged line shown once carries its mark of the text after, or of the text before where
 * it has no other.
 */
private fun afterCell(
    text: String,
    row: DiffRow.Line,
    content: DiffContent,
    look: DiffLook,
    said: String
): DiffCell {
    val line = row.line
    val changed = line.kind != DiffKind.Unchanged
    val once = look.unified && !changed && line.afterMark == null && line.beforeMark != null
    return DiffCell(
        text = text,
        tokens = content.after[row.at],
        marks = line.afterMarks,
        numbers = when {
            !look.unified -> listOf(line.afterNumber)
            changed -> listOf(null, line.afterNumber)
            else -> listOf(line.beforeNumber, line.afterNumber)
        },
        sign = ADDED_SIGN.takeIf { changed },
        paint = look.paint.added.takeIf { changed },
        said = said.takeIf { changed },
        mark = if (once) line.beforeMark else line.afterMark,
        noteKey = if (once) "${row.at}_before" else "${row.at}_after"
    )
}

/** The fill of a row of one column: its side's, where it is a change's, and the bar of the change shown. */
private fun DrawScope.unifiedFills(
    fill: Color?,
    shown: Boolean,
    look: DiffLook
) {
    if (fill != null) drawRect(fill)
    if (shown) drawRect(look.paint.shown, size = Size(look.style.barWidth.toPx(), size.height))
}

/**
 * The fills of a row side by side: each side's where it is a change's, crossed lines where it has no line, the line
 * between the two columns, and the bar of the change shown at the row's start.
 */
private fun DrawScope.sideBySideFills(
    before: DiffCell?,
    after: DiffCell?,
    shown: Boolean,
    look: DiffLook
) {
    val middle = look.style.borderWidth.toPx()
    val first = columnWidth(size.width.toInt(), middle.roundToInt()).toFloat()
    val second = first + middle
    before?.paint?.fill?.let { drawRect(it, size = Size(first, size.height)) }
    after?.paint?.fill?.let { fill ->
        drawRect(fill, topLeft = Offset(second, 0f), size = Size(size.width - second, size.height))
    }
    if (before == null) crossed(0f, first, look)
    if (after == null) crossed(second, size.width, look)
    if (middle > 0f) drawRect(look.paint.border, topLeft = Offset(first, 0f), size = Size(middle, size.height))
    if (shown) drawRect(look.paint.shown, size = Size(look.style.barWidth.toPx(), size.height))
}

/** Thin lines across the room from [left] to [right], where one text has no line across from the other's. */
private fun DrawScope.crossed(
    left: Float,
    right: Float,
    look: DiffLook
) {
    val step = HATCH_STEP.toPx()
    val stroke = HATCH_WIDTH.toPx()
    val height = size.height
    clipRect(left = left, top = 0f, right = right, bottom = height) {
        var x = left - height
        while (x < right) {
            drawLine(look.paint.gap, Offset(x, height), Offset(x + height, 0f), stroke)
            x += step
        }
    }
}

/** Sets two columns out, side by side, each half of the row less the line between them, as tall as the taller. */
private class TwoColumns(private val look: DiffLook) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val total = constraints.maxWidth
        val middle = look.style.borderWidth.roundToPx()
        val first = columnWidth(total, middle)
        val second = (total - first - middle).coerceAtLeast(0)
        val left = measurables[0].measure(Constraints.fixedWidth(first))
        val right = measurables[1].measure(Constraints.fixedWidth(second))
        return layout(total, maxOf(left.height, right.height)) {
            left.place(0, 0)
            right.place(first + middle, 0)
        }
    }
}

/**
 * One column's part of a row: its numbers, its sign and its words, which pass under the numbers when the code is
 * scrolled sideways. A screen reader reads it as one thing, its words with which side of a change it is and what its
 * mark tells it; the numbers and the sign it does not read, and a selection leaves them out.
 *
 * A part with a mark carries the mark's bar down its start, and its message and actions under it. An unchanged line
 * is drawn on the mark's band, in the code's colours made to read on it; a change keeps its side's fill. In one column
 * the message starts where the code does, as in a code block; side by side, where a column is half the view, it
 * starts at the column's side and what said so stands under it.
 */
@Composable
private fun Cell(
    cell: DiffCell,
    look: DiffLook,
    scroll: SidewaysScroll,
    width: CodeWidth,
    hidden: Boolean
) {
    val mark = cell.mark
    val theme = PantrixTheme.colors
    val role = mark?.tone?.of(theme)
    val bar = if (mark?.showBar == false) null else mark?.bar?.of(theme) ?: role
    val band = role.takeIf { cell.paint == null }
    val code = remember(look.paint.code, band) { if (band == null) look.paint.code else look.paint.code.on(band) }
    val words = remember(cell, code, look.tabs) { cell.written(code).withTabs(look.tabs) }
    val ink = cell.paint?.content ?: code.text
    val quiet = cell.paint?.content ?: code.lineNumber
    val said = listOfNotNull(cell.said, mark?.description)
        .joinToString(PantrixTheme.strings.listSeparator).ifEmpty { null }
    Column(modifier = Modifier.fillMaxWidth().marked(band, bar, look.style.barWidth)) {
        Layout(
            content = {
                PantrixText(
                    text = words,
                    modifier = Modifier.layoutId(WORDS).clipToBounds().sliding(scroll, width, look),
                    style = look.type,
                    color = ink
                )
                if (look.numbers > 0) {
                    cell.numbers.forEachIndexed { at, number ->
                        Gutter(number?.toString().orEmpty(), NUMBERS[at], quiet, look)
                    }
                }
                cell.sign?.let { Gutter(it, SIGN, quiet, look) }
            },
            modifier = Modifier.semantics(mergeDescendants = true) {
                if (hidden) hideFromAccessibility()
                said?.let { stateDescription = it }
            },
            measurePolicy = remember(look, width) { CellMeasurePolicy(look, width) }
        )
        val message = mark?.message
        if (role != null && message != null) {
            val style = look.style
            CodeNote(
                mark = mark,
                message = message,
                role = role,
                place = NotePlace(
                    start = if (look.unified) look.codeStart else style.horizontalPadding,
                    end = style.horizontalPadding,
                    room = style.verticalPadding,
                    iconSize = style.iconSize.toDp(),
                    stacked = !look.unified
                ),
                reading = look.reading,
                tag = look.tagOf("Note", cell.noteKey),
                actions = mark.actions,
                actionTag = { at -> look.tagOf("NoteAction", "${cell.noteKey}_${at + 1}") }
            )
        }
    }
}

/**
 * The band of a mark behind a part and what is under it, in the soft fill of [band], and the bar down its start in
 * the colour of [bar], where the mark shows one: at the left, where a line of code starts.
 */
private fun Modifier.marked(
    band: PantrixColor?,
    bar: PantrixColor?,
    width: Dp
): Modifier = if (band == null && bar == null) {
    this
} else {
    drawBehind {
        band?.let { drawRect(it.container) }
        bar?.let { drawRect(it.color, size = Size(width.toPx(), size.height)) }
    }
}

/** A number or a sign before a line's words: not read by a screen reader, and left out of a selection. */
@Composable
private fun Gutter(
    text: String,
    id: String,
    color: Color,
    look: DiffLook
) {
    DisableSelection {
        PantrixText(
            text = text,
            modifier = Modifier.layoutId(id),
            style = look.type,
            color = color,
            role = TextRole.Decorative
        )
    }
}

/**
 * This part's words as they are drawn: an unchanged line's tokens in the colours of [code], as a code block colours
 * them, and a change's words in the colour of its side, its changed words on the side's stronger fill.
 */
private fun DiffCell.written(code: CodeBlockPaint): AnnotatedString {
    val side = paint ?: return CodeLine(text, tokens).written(code)
    return buildAnnotatedString {
        append(text)
        marks.forEach { mark ->
            val start = mark.min.coerceIn(0, text.length)
            val end = mark.max.coerceIn(start, text.length)
            if (start < end) addStyle(SpanStyle(background = side.word), start, end)
        }
    }
}

/**
 * Places a part's numbers, each ending where the widest ends, its sign after them and its words after the gap, in a
 * window that reaches to the column's right edge.
 */
private class CellMeasurePolicy(
    private val look: DiffLook,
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
        val digits = look.digits.roundToPx()
        val gap = style.gutterGap.roundToPx()
        val window = Constraints(maxWidth = (constraints.maxWidth - start).coerceAtLeast(0))
        val words = measurables.first { it.layoutId == WORDS }.measure(window)
        val numbers = NUMBERS.map { id -> measurables.firstOrNull { it.layoutId == id }?.measure(Constraints()) }
        val sign = measurables.firstOrNull { it.layoutId == SIGN }?.measure(Constraints())
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else start + widest.pixels + side
        return layout(width, words.height + over * 2) {
            numbers.forEachIndexed { at, number ->
                number?.place(side + at * (digits + gap) + digits - number.width, over)
            }
            sign?.place(side + look.numbers * (digits + gap), over)
            words.place(start, over)
        }
    }
}

/**
 * A part's words in their window: measured as wide as they are and placed as far back as the code is scrolled, or
 * measured in the window, less the room at the column's side, where they go on under themselves.
 *
 * How far the code is scrolled is read where the words are placed: a scroll places the rows again and measures none.
 */
private fun Modifier.sliding(
    scroll: SidewaysScroll,
    width: CodeWidth,
    look: DiffLook
): Modifier = layout { measurable, constraints ->
    val side = look.style.horizontalPadding.roundToPx()
    val wraps = look.softWrap && constraints.hasBoundedWidth
    val told = if (wraps) Constraints(maxWidth = (constraints.maxWidth - side).coerceAtLeast(0)) else Constraints()
    val placeable = measurable.measure(told)
    width.seen(placeable.width)
    val window = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
    layout(window, placeable.height) { placeable.place(-scroll.value.roundToInt(), 0) }
}

/**
 * A row of unchanged lines folded away: an icon and how many lines it holds, in the app's words, on a step of fill
 * from the view's. It is a button, which opens it, as tall as the touch target.
 */
@Composable
internal fun FoldRow(
    row: DiffRow.Fold,
    look: DiffLook,
    onOpen: () -> Unit
) {
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    val paint = look.paint
    val style = look.style
    // The row's words are the app's own, and are laid out as they are, in a view laid out from the left.
    CompositionLocalProvider(LocalLayoutDirection provides look.reading) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pantrixTestTag(look.tagOf("Fold", row.from.toString()))
                .heightIn(min = platform.minTouchTarget)
                .background(paint.fold)
                .focusRing(source, RectangleShape, paint.ring, platform.focusRingWidth, inset = true)
                .underAPointer(source, paint.foldContent)
                .clickable(
                    interactionSource = source,
                    indication = pantrixPressIndicationWithColor(paint.foldContent),
                    role = Role.Button,
                    onClick = onOpen
                )
                .padding(horizontal = style.horizontalPadding, vertical = style.linePadding + FOLD_ROOM),
            horizontalArrangement = Arrangement.spacedBy(style.gutterGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(
                imageVector = PantrixIcons.MoreHorizontal,
                contentDescription = null,
                size = style.iconSize.toDp(),
                tint = paint.foldContent
            )
            DisableSelection {
                PantrixText(
                    text = PantrixTheme.strings.diffUnchangedLines(row.count),
                    style = PantrixTheme.typography.footnote,
                    color = paint.foldContent
                )
            }
        }
    }
}

/**
 * The row of titles over the rows: the two texts' names over their columns, or both in one column with an arrow
 * between them, and at its end how many lines the changes put in and took out, which a screen reader reads in the
 * theme's words, or that there are none.
 */
@Composable
internal fun Titles(
    content: DiffContent,
    options: DiffOptions,
    look: DiffLook
) {
    val strings = PantrixTheme.strings
    val added = content.changes.sumOf { it.added }
    val removed = content.changes.sumOf { it.removed }
    val summary = if (content.changes.isEmpty()) strings.diffNoChanges else "+$added $REMOVED_SIGN$removed"
    val said = if (content.changes.isEmpty()) strings.diffNoChanges else strings.diffSummary(added, removed)
    val paint = look.paint
    val style = look.style
    val type = PantrixTheme.typography.label
    // The titles stand over the columns, which are laid out from the left; each title is written as its words are.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pantrixTestTag(look.tagOf("Header", "titles"))
                .drawBehind {
                    val line = style.borderWidth.toPx()
                    if (line > 0f) drawRect(paint.border, Offset(0f, size.height - line), Size(size.width, line))
                }
                .padding(horizontal = style.horizontalPadding, vertical = style.verticalPadding),
            horizontalArrangement = Arrangement.spacedBy(style.gutterGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val names = listOfNotNull(options.beforeTitle, options.afterTitle)
            if (look.unified) {
                PantrixText(text = names.joinToString(TITLE_ARROW), modifier = Modifier.weight(1f), style = type)
            } else {
                PantrixText(text = options.beforeTitle.orEmpty(), modifier = Modifier.weight(1f), style = type)
                PantrixText(text = options.afterTitle.orEmpty(), modifier = Modifier.weight(1f), style = type)
            }
            PantrixText(
                text = summary,
                modifier = Modifier.semantics { contentDescription = said },
                style = PantrixTheme.typography.footnote,
                color = paint.code.lineNumber
            )
        }
    }
}

/**
 * Where a screen reader hears which change is shown as it changes: the theme's word for a change and its place among
 * them, said politely. Nothing is drawn.
 */
@Composable
internal fun ShownChange(
    state: DiffViewState,
    count: Int
) {
    val shown = state.shownChange?.takeIf { it in 0 until count } ?: return
    val strings = PantrixTheme.strings
    val said = strings.diffChange + strings.listSeparator + strings.itemPosition(shown + 1, count)
    Box(
        Modifier.size(0.dp).semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = said
        }
    )
}

private const val WORDS = "words"
private const val SIGN = "sign"
private val NUMBERS = listOf("number0", "number1")

/** Between the two names over a view of one column. */
private const val TITLE_ARROW = " → "

/** How far apart the lines across a side that has no line are, and how wide each is. */
private val HATCH_STEP = 6.dp
private val HATCH_WIDTH = 1.dp

/** The room a row of folded lines has over and under its words beyond a line's: it is pressed. */
private val FOLD_ROOM = 2.dp
