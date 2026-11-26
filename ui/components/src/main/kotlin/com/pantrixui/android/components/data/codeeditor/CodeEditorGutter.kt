package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor

/**
 * The numbers before the lines, one under another and ending where the widest ends. They say nothing to a screen
 * reader, which is told the lines themselves.
 */
@Composable
internal fun LineNumbers(
    numbers: String,
    look: EditorLook
) {
    PantrixText(
        text = numbers,
        modifier = Modifier.layoutId(NUMBERS),
        style = look.type.copy(textAlign = TextAlign.End),
        color = look.paint.code.lineNumber,
        role = TextRole.Decorative
    )
}

/**
 * The signs the marks of the window's lines put before their numbers, a line to a line, each written in what the
 * theme pairs with its mark's band.
 */
@Composable
internal fun WindowSigns(
    window: CodeWindow,
    marks: EditorMarks,
    look: EditorLook
) {
    val theme = PantrixTheme.colors
    val signs = remember(window, marks, theme) {
        buildAnnotatedString {
            for (line in window.first until window.last) {
                if (line > window.first) append('\n')
                val mark = marks.lines[line]
                val sign = mark?.gutter ?: continue
                withStyle(SpanStyle(color = mark.tone.of(theme).onContainer)) { append(sign) }
            }
        }
    }
    Signs(signs, band = null, look)
}

/**
 * Signs of the marks before the line numbers, in [band]'s colour for what is written on it where they are one line's,
 * or in the colours they carry. A screen reader does not read them, as it does not read the numbers.
 */
@Composable
internal fun Signs(
    signs: AnnotatedString,
    band: PantrixColor?,
    look: EditorLook
) {
    PantrixText(
        text = signs,
        modifier = Modifier.layoutId(SIGNS),
        style = look.type,
        color = band?.onContainer ?: look.paint.code.lineNumber,
        role = TextRole.Decorative
    )
}

/**
 * The numbers and the signs of the window's lines where long lines wrap: a number and a sign for each line, by its
 * first row, written as the window's are where lines do not wrap.
 */
@Composable
internal fun WrappedGutter(
    window: CodeWindow,
    marks: EditorMarks,
    look: EditorLook
) {
    val theme = PantrixTheme.colors
    for (line in window.first until window.last) {
        if (look.numbered) {
            PantrixText(
                text = (line + 1).toString(),
                modifier = Modifier.layoutId(GutterPart(NUMBERS, line)),
                style = look.type.copy(textAlign = TextAlign.End),
                color = look.paint.code.lineNumber,
                role = TextRole.Decorative
            )
        }
        val mark = marks.lines[line]
        mark?.gutter?.let { sign ->
            PantrixText(
                text = sign,
                modifier = Modifier.layoutId(GutterPart(SIGNS, line)),
                style = look.type,
                color = mark.tone.of(theme).onContainer,
                role = TextRole.Decorative
            )
        }
    }
}

/** The layout id of a line's number or sign, [part], by the first row of the line at [line]. */
private data class GutterPart(
    val part: String,
    val line: Int
)

/**
 * The numbers and the signs among the [measurables] of a drawn line or of the window's lines, measured as wide as
 * they are, and where they stand: the signs at the start of the room before the code, the numbers ending where the
 * widest one does, past the signs' room.
 */
internal class Gutter(
    measurables: List<Measurable>,
    look: EditorLook,
    density: Density
) {
    private val numbers: Placeable? = measurables.firstOrNull { it.layoutId == NUMBERS }?.measure(Constraints())
    private val signs: Placeable? = measurables.firstOrNull { it.layoutId == SIGNS }?.measure(Constraints())
    private val parts: List<Pair<GutterPart, Placeable>> = measurables.mapNotNull { measurable ->
        (measurable.layoutId as? GutterPart)?.let { it to measurable.measure(Constraints()) }
    }
    private val side: Int = with(density) { look.style.horizontalPadding.roundToPx() }
    private val numbersEnd: Int = with(density) { side + look.signRoom.roundToPx() + look.digits.roundToPx() }

    /**
     * Places the signs and the numbers in [scope], the line's or the window's: each line's own, where lines wrap, at
     * the top [topOf] gives for its line.
     */
    fun place(
        scope: Placeable.PlacementScope,
        topOf: (Int) -> Int = { 0 }
    ) {
        with(scope) {
            signs?.place(side, 0)
            numbers?.let { it.place(numbersEnd - it.width, 0) }
            for ((part, placeable) in parts) {
                val x = if (part.part == SIGNS) side else numbersEnd - placeable.width
                placeable.place(x, topOf(part.line))
            }
        }
    }
}

private const val NUMBERS = "numbers"
private const val SIGNS = "signs"
