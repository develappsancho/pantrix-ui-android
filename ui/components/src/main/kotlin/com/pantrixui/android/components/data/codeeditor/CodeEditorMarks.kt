package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.key
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import kotlin.math.roundToInt

/**
 * What is said about a stretch of an editor's text: a wavy line under it in the colour of the [mark]'s tone and a dot
 * before its line, or a fill behind it, as its [style] says, and the mark's message, shown while the caret is in the
 * stretch or a pointer is over it.
 *
 * ```
 * // A finding of the app's own check, from where the text stopped being JSON to the line's end:
 * CodeRangeMark(start = fault.offset, end = state.lineStart(fault.line) + state.line(fault.line).length,
 *     mark = CodeMark(CodeTone.Danger, message = fault.message))
 * // The value a comparison found changed, on its line's band:
 * CodeRangeMark(value.start, value.end, CodeMark(CodeTone.Warning), style = CodeRangeStyle.Highlight)
 * ```
 *
 * The places are those of the text the editor shows. A mark is drawn where it is told, and an edit does not move it:
 * an app that checks the text after each change gives the marks of the new text.
 *
 * @property start The place of the first character of the stretch, counted from nought.
 * @property end The place after its last character. A stretch of nothing is marked as wide as a character, where
 *   something is missing.
 * @property mark What the stretch is said to be: its tone, its message and what said so.
 * @property style How the stretch is marked: a wavy line under it by default.
 */
@Immutable
public data class CodeRangeMark(
    public val start: Int,
    public val end: Int,
    public val mark: CodeMark,
    public val style: CodeRangeStyle = CodeRangeStyle.Underline
)

/** How a [CodeRangeMark] marks its stretch of the text. */
public enum class CodeRangeStyle {
    /**
     * A wavy line under the stretch in the colour of its mark's tone, and a dot before its line: what a check found,
     * which the eye is to find in a long text.
     */
    Underline,

    /**
     * A fill behind the stretch, a share of the colour of its mark's tone with its corners rounded, which the code
     * reads through, and no dot: the part of a line that is meant, as the value a comparison found changed.
     */
    Highlight,

    /**
     * The fill of [Highlight] with a frame around it in the colour of its mark's tone: the one stretch among several
     * highlighted alike that the app is at, as the match of a search it has moved to.
     */
    Current
}

/**
 * The marks of an editor, by line: the marks of whole lines, and the stretches that lie on each line, kept inside
 * the text they were given for.
 */
@Immutable
internal class EditorMarks private constructor(
    val lines: Map<Int, CodeMark>,
    private val ranges: Map<Int, List<CodeRangeMark>>
) {
    /** The stretches that lie on the line at [line], in part or whole. */
    fun rangesOn(line: Int): List<CodeRangeMark> = ranges[line].orEmpty()

    /** The tone of the gravest underlined stretch on the line at [line], or nothing where none lies on it. */
    fun dotOn(line: Int): CodeTone? = rangesOn(line)
        .filter { it.style == CodeRangeStyle.Underline }
        .minByOrNull { it.mark.tone.gravity }
        ?.mark
        ?.tone

    /**
     * What a screen reader is told of the line at [line] beside its words: the [CodeMark.description] of its own
     * mark, then of each stretch on it, from its start; nothing where none has one.
     */
    fun descriptionsOn(line: Int): List<String> = (
        listOfNotNull(lines[line]?.description) +
            rangesOn(line).sortedBy { it.start }.mapNotNull { it.mark.description }
    ).distinct()

    /**
     * What a screen reader is told of the place at [offset], where the caret is: the description of the gravest
     * stretch that holds it and has one, else the description of its line's own mark, or nothing.
     */
    fun describedAt(
        document: CodeDocument,
        offset: Int
    ): String? {
        val at = offset.coerceIn(0, document.length)
        val line = document.lineOf(at)
        return rangesOn(line)
            .filter { at in it.start..it.end && it.mark.description != null }
            .minByOrNull { it.mark.tone.gravity }
            ?.mark
            ?.description
            ?: lines[line]?.description
    }

    /** The gravest stretch that holds [offset], its ends included, or nothing. */
    fun at(
        document: CodeDocument,
        offset: Int
    ): CodeRangeMark? = rangesOn(document.lineOf(offset.coerceIn(0, document.length)))
        .filter { offset in it.start..it.end }
        .minByOrNull { it.mark.tone.gravity }

    internal companion object {
        /** No marks at all. */
        val None: EditorMarks = EditorMarks(emptyMap(), emptyMap())

        /** [lines] and [ranges] over [document]: lines it does not have are left out, and stretches cut to its text. */
        fun of(
            lines: Map<Int, CodeMark>,
            ranges: List<CodeRangeMark>,
            document: CodeDocument
        ): EditorMarks {
            if (lines.isEmpty() && ranges.isEmpty()) return None
            val byLine = mutableMapOf<Int, MutableList<CodeRangeMark>>()
            for (range in ranges) {
                val start = range.start.coerceIn(0, document.length)
                val end = range.end.coerceIn(start, document.length)
                val kept = if (start == range.start && end == range.end) range else range.copy(start = start, end = end)
                for (line in document.lineOf(start)..document.lineOf(end)) {
                    byLine.getOrPut(line) { mutableListOf() } += kept
                }
            }
            return EditorMarks(lines.filterKeys { it in 0 until document.lineCount }, byLine)
        }
    }
}

/** How grave a tone is: the gravest comes first, and is the one a line's dot and a message show. */
private val CodeTone.gravity: Int get() = GRAVITY.indexOf(this)

/** The tones from the gravest to the lightest. */
private val GRAVITY = listOf(
    CodeTone.Danger,
    CodeTone.Warning,
    CodeTone.Info,
    CodeTone.Success,
    CodeTone.Primary,
    CodeTone.Neutral
)

/**
 * Draws what [marks] say about the line [row] holds: the band of a line's mark and its bar, where it shows one, the
 * dot before a line an underlined stretch lies on, and a wavy line under each such stretch or a fill behind each
 * highlighted one.
 *
 * @param layout the line's own text, or the field's.
 * @param scroll how far the code is scrolled sideways.
 */
internal fun DrawScope.drawMarks(
    marks: EditorMarks,
    row: MarkedRow,
    layout: TextLayoutResult?,
    look: EditorLook,
    theme: PantrixColors,
    scroll: Float
) {
    val line = row.line
    val top = row.top
    val height = row.height
    val rowHeight = look.rowPx.toFloat()
    marks.lines[line]?.let { mark ->
        drawRect(mark.tone.of(theme).container, Offset(0f, top), Size(size.width, height))
        if (mark.showBar) {
            val bar = (mark.bar ?: mark.tone).of(theme)
            drawRect(bar.color, Offset(0f, top), Size(look.style.barWidth.toPx(), height))
        }
    }
    marks.dotOn(line)?.let { tone ->
        // In the gap between the numbers, or the signs, and the code; without either, in the room before the code.
        val gap = look.style.gutterGap.toPx() / 2
        val x = when {
            look.numbered -> (look.style.horizontalPadding + look.signRoom + look.digits).toPx() + gap
            look.signs > 0.dp -> (look.style.horizontalPadding + look.signs).toPx() + gap
            else -> look.style.horizontalPadding.toPx() / 2
        }
        // Beside the line's first row, where its number stands.
        drawCircle(tone.of(theme).color, radius = DOT_RADIUS.toPx(), center = Offset(x, top + rowHeight / 2))
    }
    if (layout == null) return
    val origin = look.codeStart.toPx() - scroll
    for (range in marks.rangesOn(line)) {
        val from = row.fieldStart + (range.start - row.lineStart).coerceAtLeast(0)
        val to = row.fieldStart + range.end - row.lineStart
        val role = range.mark.tone.of(theme)
        // A stretch over a line that wraps is marked on each row it lies on.
        layout.forEachRowOf(row, from, to) { along, until, y ->
            val left = origin + along
            val right = left + maxOf(origin + until - left, NOTHING_WIDE.toPx())
            // What lies under the line numbers is not drawn.
            val start = maxOf(left, look.codeStart.toPx())
            if (range.style == CodeRangeStyle.Underline) {
                drawWave(start, right, y + rowHeight - WAVE_HEIGHT.toPx(), role)
            } else {
                val over = look.style.linePadding.toPx()
                val framed = range.style == CodeRangeStyle.Current
                drawHighlight(start, right, y + over, y + rowHeight - over, role, framed)
            }
        }
    }
}

/**
 * A fill from [from] to [to] and from [top] to [bottom], a share of [role]'s colour with its corners rounded: what a
 * highlighted stretch is drawn on; and where it is [framed], a frame around it in the role's colour, inside its edges.
 */
private fun DrawScope.drawHighlight(
    from: Float,
    to: Float,
    top: Float,
    bottom: Float,
    role: PantrixColor,
    framed: Boolean
) {
    if (to <= from || bottom <= top) return
    val corner = HIGHLIGHT_CORNER.toPx()
    drawRoundRect(
        color = role.color.copy(alpha = role.color.alpha * HIGHLIGHT_SHARE),
        topLeft = Offset(from, top),
        size = Size(to - from, bottom - top),
        cornerRadius = CornerRadius(corner, corner)
    )
    if (framed) {
        val stroke = FRAME_STROKE.toPx()
        drawRoundRect(
            color = role.color,
            topLeft = Offset(from + stroke / 2, top + stroke / 2),
            size = Size(to - from - stroke, bottom - top - stroke),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = stroke)
        )
    }
}

/** A wavy line from [from] to [to] at the height [y], in [role]'s colour: what a marked stretch is underlined by. */
private fun DrawScope.drawWave(
    from: Float,
    to: Float,
    y: Float,
    role: PantrixColor
) {
    if (to <= from) return
    val half = WAVE_LENGTH.toPx() / 2
    val height = WAVE_HEIGHT.toPx() / 2
    val path = Path().apply { moveTo(from, y) }
    var x = from
    var up = true
    while (x < to) {
        val next = minOf(x + half, to)
        path.quadraticTo((x + next) / 2, if (up) y - height * 2 else y + height * 2, next, y)
        up = !up
        x = next
    }
    drawPath(path, role.color, style = Stroke(width = WAVE_STROKE.toPx()))
}

/**
 * The mark whose message the editor shows, and where: the stretch a pointer is over, else the one the caret is in
 * while the editor has the focus, else the mark of the caret's line. Only a mark with a message is shown.
 *
 * Two are equal when they show the same mark at the same place, so that the note stays the one a mouse or the focus
 * is in while the editor draws itself again.
 *
 * @property anchor The place in the text the message stands under: the stretch's start, or the line's.
 */
@Immutable
internal data class ShownNote(
    val mark: CodeMark,
    val line: Int,
    val anchor: Int
)

/** The note to show for [hover], the place a pointer is over, and the caret, or nothing. */
internal fun EditorMarks.noteFor(
    state: CodeEditorState,
    hover: Int?,
    focused: Boolean
): ShownNote? {
    val document = state.document
    val caret = state.selection.end
    val range = hover?.let { at(document, it) } ?: if (focused) at(document, caret) else null
    if (range?.mark?.message != null) return ShownNote(range.mark, document.lineOf(range.start), range.start)
    val line = document.lineOf(caret)
    val own = lines[line]?.takeIf { focused && it.message != null && hover == null }
    return own?.let { ShownNote(it, line, document.lineStart(line)) }
}

/**
 * The place in the text a pointer at [position] is over, in the lines' own room, or nothing: over the line numbers,
 * past a line's end, or under the last line.
 *
 * @param codeStart how far from the lines' left side the code starts, in pixels.
 */
internal fun CodeEditorEngine.offsetAt(
    position: Offset,
    codeStart: Float
): Int? {
    val info = list.layoutInfo
    val y = position.y.roundToInt() + info.viewportStartOffset
    val item = info.visibleItemsInfo.firstOrNull { y >= it.offset && y < it.offset + it.size }
    val x = position.x - codeStart + sideways.value
    return when {
        item == null || x < 0 || rowPx <= 0 -> {
            null
        }

        item.key == WINDOW_ITEM -> {
            offsetInTheWindow(x, (y - item.offset) / rowPx)
        }

        else -> {
            val window = window
            val line = if (item.index < window.first) item.index else window.last + item.index - window.first - 1
            rows[line]?.layout?.let { layout -> offsetOnTheLine(line, layout, x, (y - item.offset).toFloat()) }
        }
    }
}

/**
 * The place in the text at [x] along the drawn line at [line], laid out in [layout], and [y] down it: on the row
 * there, where the line wraps. Nothing past the row's end.
 */
private fun CodeEditorEngine.offsetOnTheLine(
    line: Int,
    layout: TextLayoutResult,
    x: Float,
    y: Float
): Int? {
    val wraps = layout.lineCount > 1
    val row = if (wraps) layout.getLineForVerticalPosition(y) else 0
    val reaches = if (wraps) x <= layout.getLineRight(row) else x <= layout.size.width
    val middle = if (wraps) (layout.getLineTop(row) + layout.getLineBottom(row)) / 2 else rowPx / 2f
    if (!reaches) return null
    return state.lineStart(line) + layout.getOffsetForPosition(Offset(x, middle)).coerceAtMost(LONG_LINE)
}

/** The place in the text at [x] along the window's line [row], counted from its first: nothing past the line's end. */
private fun CodeEditorEngine.offsetInTheWindow(
    x: Float,
    row: Int
): Int? {
    val layout = windowLaid?.layout
    val middle = row * rowPx + rowPx / 2f
    val reaches = layout != null && x <= layout.getLineRight(layout.getLineForVerticalPosition(middle))
    return if (layout != null && reaches) window.toDocument(layout.getOffsetForPosition(Offset(x, middle))) else null
}

/**
 * Where [note]'s line stands in the lines' own room, its row's top, and where along it the place the note is about
 * is drawn; nothing while that line is off the screen.
 */
internal fun CodeEditorEngine.notePlace(
    note: ShownNote,
    codeStart: Float,
    wraps: Boolean
): Offset? {
    val window = window
    val line = note.line
    val inWindow = window.holds(line)
    val layout = if (inWindow) windowLaid?.layout else rows[line]?.layout
    val shown = layout?.layoutInput?.text?.length ?: 0
    val at = ((if (inWindow) window.fieldStartOf(line) else 0) + note.anchor - state.lineStart(line)).coerceIn(0, shown)
    // Where lines wrap, the note stands under the row the place it is about is on.
    val wrapped = layout?.takeIf { wraps && (!inWindow || window.laysOut(it)) }
    val top = noteTop(line, wrapped?.let { it.getLineTop(it.getLineForOffset(at)).roundToInt() }) ?: return null
    val along = layout?.getHorizontalPosition(at, true) ?: 0f
    return Offset(codeStart + along - sideways.value, top.toFloat())
}

/**
 * Where the row of the line at [line] that a note stands under starts, from the screen's top: [down] pixels into
 * the line where lines wrap, and its one row where they do not. Nothing while the line is off the screen.
 */
private fun CodeEditorEngine.noteTop(
    line: Int,
    down: Int?
): Int? {
    val info = list.layoutInfo
    val window = window
    val (index, inner) = when {
        line < window.first -> line to (down ?: 0)
        line < window.last -> window.first to (down ?: ((line - window.first) * rowPx))
        else -> window.first + 1 + line - window.last to (down ?: 0)
    }
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return null
    return item.offset + inner - info.viewportStartOffset
}

/** The radius of the dot before a line a stretch with a mark lies on. */
private val DOT_RADIUS = 3.dp

/** How long one wave of a stretch's wavy line is, how tall, and how thick its stroke. */
private val WAVE_LENGTH = 4.dp
private val WAVE_HEIGHT = 2.dp
private val WAVE_STROKE = 1.dp

/** How wide a stretch of nothing is marked. */
private val NOTHING_WIDE = 6.dp

/** How round the corners of a highlighted stretch's fill are, and how strong the fill is: a share of its colour. */
private val HIGHLIGHT_CORNER = 2.dp
private const val HIGHLIGHT_SHARE = 0.28f

/** How thick the frame around the current stretch is. */
private val FRAME_STROKE = 1.5.dp
