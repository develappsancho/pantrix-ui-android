package com.pantrixui.android.components.inputs.textfield

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.toTextFieldBuffer
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import com.pantrixui.android.components.elements.autotext.FitsItsRoom
import com.pantrixui.android.components.elements.autotext.largestThatFits
import com.pantrixui.android.components.elements.autotext.smallestShare
import com.pantrixui.android.components.elements.autotext.withALineOfItsSize
import kotlin.math.ceil

/**
 * How many lines the place of a text that shrinks to fit holds.
 *
 * One line never wraps, and is fitted to the width of its place. Several lines wrap: their place grows with them from
 * the least of its lines to the most, counted at the text's largest size, and from there it keeps its height and the
 * text is fitted to that.
 *
 * A height the field is given comes before its lines: a place that may be no taller than less than its most lines
 * has its text fitted to that height, and one that is told to be taller than them has its text fitted to the height
 * it is told.
 *
 * @property single Whether the text is one line.
 * @property min The least lines the place is tall.
 * @property max The most lines the place grows to before its text is set smaller. `Int.MAX_VALUE` is a place that
 *   grows with its text for as long as it may: its text is set smaller only where the field is given a height.
 */
@Immutable
internal data class FitLines(
    val single: Boolean,
    val min: Int,
    val max: Int
) {
    /**
     * The limits Foundation's text field on a state is told of. It counts its lines in the size its text is set in,
     * so a field of several is told of no limit: its place keeps the heights, in the text's largest size.
     */
    val limits: TextFieldLineLimits
        get() = if (single) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine()

    companion object {
        /** One line. */
        val One: FitLines = FitLines(single = true, min = 1, max = 1)

        /** The lines of a field on a state, as its caller gives them. */
        fun of(limits: TextFieldLineLimits): FitLines = when (limits) {
            is TextFieldLineLimits.MultiLine -> FitLines(false, limits.minHeightInLines, limits.maxHeightInLines)
            else -> One
        }

        /** The lines of a field of a value and a callback, as its caller gives them. */
        fun of(
            singleLine: Boolean,
            minLines: Int,
            maxLines: Int
        ): FitLines {
            require(singleLine || minLines in 1..maxLines) {
                "minLines has to be from 1 to maxLines, was $minLines with maxLines $maxLines"
            }
            return if (singleLine) One else FitLines(single = false, min = minLines, max = maxLines)
        }
    }
}

/**
 * What the layout knows of the place a field's text stands in, and tells the text's fit. It is the box's and not the
 * style's: a field whose style changes is fitted to the room it already has.
 */
@Stable
internal class TextPlace {
    /**
     * The room the text has from one end to the other, in pixels, or [UNKNOWN_ROOM] before its place is laid out. A
     * place that is offered any width has a room with no end, in which every line fits.
     */
    var room: Int by mutableIntStateOf(UNKNOWN_ROOM)

    /**
     * The most the text may be tall, in pixels: what the lines of its place come to, or what the height the field is
     * given leaves the place where that says otherwise. `Constraints.Infinity` is a place that grows with its text.
     */
    var height: Int by mutableIntStateOf(Constraints.Infinity)

    /**
     * Whether the placeholder was last laid out in a smaller size than its largest. It is written while the
     * placeholder is measured and read by the placeholder's place in the same pass, so it is no state: nothing waits
     * to be told of it.
     */
    var placeholderIsSmaller: Boolean = false

    /** What the place is laid out with: the width the text has, and the most it may be tall. */
    fun tell(
        room: Int,
        height: Int
    ) {
        this.room = room
        this.height = height
    }
}

/**
 * How a text that shrinks to fit its box is set, for the decoration around it: the box does not grow wider with such
 * a text, the text's place is as tall as its largest size makes it whatever size the text is set in, and the
 * placeholder is set in the text's size.
 *
 * The size a text is set in is worked out before the text is laid out, from the text at its largest and the room the
 * box last gave it, its width and the most it may be tall, which the text's [place] is told as it is laid out. A room
 * that changes is followed a frame later.
 *
 * @property textStyle The style of the text at its largest, without its colour. Where the text holds several lines
 *   its line height is a share of its size, so that the lines of a text set smaller are as much closer.
 * @property placeholderStyle The style of the placeholder at its largest: the text's, without what a field adds to
 *   the style of what is typed, as a filled field's weight.
 * @property minScale How small the text gets, as a share of its largest size. A text too long for that scrolls.
 * @property lines How many lines the text's place holds.
 * @property place What the layout tells of the text's place.
 */
@Stable
internal class TextFit(
    val textStyle: TextStyle,
    val placeholderStyle: TextStyle,
    val minScale: Float,
    val lines: FitLines,
    val place: TextPlace,
    private val measurer: TextMeasurer
) {
    /**
     * How tall a line of the text is at its largest, in pixels. A line with nothing on it is as tall as one with
     * letters: it is what an empty field is tall.
     */
    val lineHeight: Int = measurer.measure("", textStyle).size.height

    /**
     * How tall the first of several lines is at the text's largest, and how much taller each line after it makes the
     * text, in pixels. They are measured as Foundation's text field measures its own lines, with letters on each: a
     * last line with nothing on it is not always as tall as the lines before it.
     */
    private val firstLine: Int = measurer.measure(A_LINE, textStyle).size.height
    private val linePitch: Int = measurer.measure("$A_LINE\n$A_LINE", textStyle).size.height - firstLine

    /** The least and the most the place of several lines is tall, in pixels: its lines at the text's largest. */
    val leastHeight: Int = heightOf(lines.min)
    val mostHeight: Int = heightOf(lines.max)

    /** Sets a placeholder in the largest size that fits its place, as a text is set, while it is laid out. */
    val placeholderSize: TextAutoSize = placeholderStyle.fontSize.let { largest ->
        if (lines.single) SizedToTheRoom(largest, minScale) else FitsItsRoom(largest, minScale)
    }

    /**
     * Told of each layout of the placeholder, for its place to know the size it is set in.
     *
     * It is this fit's own, and another fit has another: a placeholder is laid out again when it is given another
     * callback, and not when it is given another rule for its size and nothing else, so it is by this that a
     * placeholder follows a smallest size or lines that change.
     */
    val onPlaceholderLayout: (TextLayoutResult) -> Unit = { layout ->
        place.placeholderIsSmaller = layout.layoutInput.style.fontSize != placeholderStyle.fontSize
    }

    /**
     * [text] in the size that fits the room the place last had, its width and the most it may be tall, in [style],
     * the style the field types in at its largest. With no room to go by yet, it is the largest size.
     */
    fun fitted(
        text: String,
        style: TextStyle
    ): FittedText {
        val room = place.room
        val height = place.height
        val size = when {
            room == UNKNOWN_ROOM -> style.fontSize
            lines.single -> onOneLine(text, style, room, height)
            else -> onSeveralLines(text, style, room, height)
        }
        return FittedText(size, forARoom = room != UNKNOWN_ROOM)
    }

    private fun onOneLine(
        text: String,
        style: TextStyle,
        room: Int,
        height: Int
    ): TextUnit {
        // A field of one line shows a line break as a space.
        val line = text.onOneLine()
        val widthAt = { size: TextUnit ->
            val sized = style.copy(fontSize = size)
            measurer.measure(line, sized, softWrap = false, maxLines = 1).multiParagraph.maxIntrinsicWidth
        }
        val largest = style.fontSize
        val wide = fittedSize(largest, minScale, room, widthAt(largest), widthAt)
        return lowEnough(wide, largest, minScale, height) { size ->
            measurer.measure("", style.copy(fontSize = size)).size.height
        }
    }

    private fun onSeveralLines(
        text: String,
        style: TextStyle,
        room: Int,
        height: Int
    ): TextUnit {
        val wrapped = Constraints(maxWidth = room)
        // A place that grows with its text has room for the text in any size.
        val fits = { size: TextUnit ->
            height == Constraints.Infinity ||
                measurer.measure(text, style.copy(fontSize = size), constraints = wrapped).size.height <= height
        }
        return largestThatFits(style.fontSize, minScale, fits)
    }

    /**
     * How tall [count] lines of the text are at its largest, in pixels. A count with no end has a height with none,
     * and so has one whose height is more than a layout can be told of.
     */
    private fun heightOf(count: Int): Int {
        val height = firstLine + linePitch.toLong() * (count - 1)
        return if (height < MOST_PIXELS) height.toInt() else Constraints.Infinity
    }
}

/**
 * A text as it is set to fit.
 *
 * @property size The size the text is set in.
 * @property forARoom Whether the size was worked out for a room. One that was not is the text's largest, worked out
 *   before the text's place was first measured.
 */
internal data class FittedText(
    val size: TextUnit,
    val forARoom: Boolean
)

/**
 * How the text of a field that shrinks it is set: at its largest in [textStyle] over [base], the style a field of
 * this kind types in, no smaller than [minFontSize], and on [lines]. Its placeholder is in [textStyle] over [base] as
 * well.
 */
@Composable
internal fun rememberTextFit(
    textStyle: TextStyle?,
    minFontSize: TextUnit,
    lines: FitLines,
    base: TextStyle
): TextFit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val place = remember { TextPlace() }
    return remember(textStyle, minFontSize, lines, base, measurer, density) {
        // One line is as tall as its font makes it, whatever its style's line height.
        val lined = { style: TextStyle -> if (lines.single) style else density.withALineOfItsSize(style) }
        val largest = lined(base.merge(textStyle))
        TextFit(
            textStyle = largest,
            placeholderStyle = lined(base.merge(textStyle)),
            minScale = smallestShare(minFontSize, largest.fontSize),
            lines = lines,
            place = place,
            measurer = measurer
        )
    }
}

/**
 * The text of a field on a state as [fit] sets it: in the size that fits its room, worked out again when the text,
 * what is done to it on its way out, or the room changes.
 *
 * @param style the style the field types in at its largest, as the field is given it.
 * @param shown how the text is shown, without changing it: the text is fitted as it is shown.
 */
@Composable
internal fun rememberFittedText(
    fit: TextFit,
    style: TextStyle,
    state: TextFieldState,
    shown: OutputTransformation?
): State<FittedText> = remember(fit, style, state, shown) {
    derivedStateOf { fit.fitted(state.shownBy(shown), style) }
}

/**
 * The text of a field of a value as [fit] sets it: in the size that fits its room, worked out again when the value,
 * how it is shown, or the room changes.
 *
 * @param style the style the field types in at its largest, as the field is given it.
 * @param shown how the text is shown, without changing it: the text is fitted as it is shown.
 */
@Composable
internal fun rememberFittedText(
    fit: TextFit,
    style: TextStyle,
    value: String,
    shown: VisualTransformation
): State<FittedText> = remember(fit, style, value, shown) {
    val text = shown.filter(AnnotatedString(value)).text.text
    derivedStateOf { fit.fitted(text, style) }
}

/**
 * The inner text field of a field that shrinks its text, in its place, and telling [fit] how much room it has.
 *
 * One line stands in the middle of a line as tall as the text's largest size, whatever size [fitted] sets it in.
 * Several lines start at the top of a place as tall as their lines at the largest size, from the least of them to the
 * most, which stays as tall as the most while the text is set smaller.
 *
 * @param fitted the size the text is set in, as the field was composed with it and as the room calls for it now.
 */
@Composable
internal fun FittedTextField(
    fit: TextFit,
    fitted: State<FittedText>,
    innerTextField: @Composable () -> Unit
) {
    val composed = fitted.value
    val settled = Modifier.drawWithContent {
        // A text composed before its place was measured is in its largest size. Where the room turns out to call for
        // a smaller one, the text is fitted in the next frame, and this one shows none rather than one too large.
        if (composed.forARoom || fitted.value.size == composed.size) drawContent()
    }
    val smaller = composed.size != fit.textStyle.fontSize
    Box(Modifier.inThePlaceOf(fit, tellsTheRoom = true) { smaller }.then(settled)) { innerTextField() }
}

/**
 * Puts a text that stands in the place of a field's own, its placeholder, where [fit] has the field's text: on a line
 * as tall as the text's largest size, or within the lines the text may take. Without a fit it is left as it is.
 */
internal fun Modifier.inThePlaceOf(fit: TextFit?): Modifier =
    if (fit == null) this else inThePlaceOf(fit, tellsTheRoom = false) { fit.place.placeholderIsSmaller }

/**
 * The place of [fit]'s text, around what stands in it. The room the place is given is the text's: [tellsTheRoom] has
 * it written to [fit], for the text to be set to. It is written where the place is laid out and not where it is
 * measured: a parent that only asks how large the field would be gives it no room.
 *
 * @param smaller whether what stands in the place is set in a smaller size than its largest, asked once that is
 *   measured.
 */
private fun Modifier.inThePlaceOf(
    fit: TextFit,
    tellsTheRoom: Boolean,
    smaller: () -> Boolean
): Modifier = if (fit.lines.single) onTheLineOf(fit, tellsTheRoom) else withinTheLinesOf(fit, tellsTheRoom, smaller)

/**
 * A line as tall as the largest size of [fit]'s text, and no taller than it is let be, with what it holds in its
 * middle. A line that is let be lower than the text's largest size has its text set in a size that is as low.
 */
private fun Modifier.onTheLineOf(
    fit: TextFit,
    tellsTheRoom: Boolean
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val height = maxOf(placeable.height, fit.lineHeight).coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(placeable.width, height) {
        if (tellsTheRoom) fit.place.tell(room = constraints.maxWidth, height = constraints.maxHeight)
        placeable.placeRelative(0, (height - placeable.height) / 2)
    }
}

/**
 * A place from the least to the most of the lines of [fit]'s text at its largest size, with what it holds at its
 * top. It is no taller than it is let be and no lower than it is told to be, whatever its lines come to: the most it
 * gets tall is what the text is fitted to.
 *
 * Lines that are set smaller fill their place to within a line of theirs, and it does not follow them: while what it
 * holds is [smaller], the place is as tall as it gets.
 */
private fun Modifier.withinTheLinesOf(
    fit: TextFit,
    tellsTheRoom: Boolean,
    smaller: () -> Boolean
): Modifier = layout { measurable, constraints ->
    val most = minOf(constraints.maxHeight, fit.mostHeight).coerceAtLeast(constraints.minHeight)
    val least = fit.leastHeight.coerceIn(constraints.minHeight, most)
    val placeable = measurable.measure(constraints.copy(minHeight = least, maxHeight = most))
    // A place with no end to its height cannot be as tall as it gets, whatever was last said of what it holds.
    val height = if (smaller() && most != Constraints.Infinity) most else placeable.height
    layout(placeable.width, height) {
        if (tellsTheRoom) fit.place.tell(room = constraints.maxWidth, height = most)
        placeable.placeRelative(0, 0)
    }
}

/**
 * The text of this state as [transformation] shows it: the transformation is run on a buffer of the state's text, as
 * the text field runs it on its own, and nothing of it is kept in the state.
 */
private fun TextFieldState.shownBy(transformation: OutputTransformation?): String {
    if (transformation == null) return text.toString()
    val buffer = toTextFieldBuffer()
    with(transformation) { buffer.transformOutput() }
    return buffer.asCharSequence().toString()
}

/**
 * The largest size, from [largest] down to [minScale] of it, in which a text fits [room] pixels on one line.
 *
 * A text is not exactly as much narrower as its letters are smaller, so the size the widths call for is tried, and
 * taken down by as much as it is still too wide, a few times over. A text too long at the smallest size is set in
 * the smallest, and with no room to go by, in the largest.
 *
 * @param widthAtLargest how wide the text is in the largest size.
 * @param widthAt how wide the text is in a size.
 */
internal fun fittedSize(
    largest: TextUnit,
    minScale: Float,
    room: Int,
    widthAtLargest: Float,
    widthAt: (TextUnit) -> Float
): TextUnit {
    if (room <= 0 || widthAtLargest <= room) return largest
    var scale = room / widthAtLargest
    var attempts = ATTEMPTS
    while (attempts > 0 && scale > minScale) {
        val width = widthAt(largest * scale)
        if (width <= room) break
        scale *= room / width
        attempts--
    }
    return largest * scale.coerceAtLeast(minScale)
}

/**
 * Sets a text in the largest size, from [largest] down to [minScale] of it, in which it fits the width it is given on
 * one line, and in which that line is no taller than it may be: the fit of a field's text, for a text that is laid
 * out on its own.
 *
 * Each size is tried within the constraints the text is given. The last layout that is tried is the one the text is
 * drawn from when its size is the one that was found, so a layout tried in any width would leave the text narrower
 * than it is told to be at the least, and standing in the middle of its own place.
 */
private data class SizedToTheRoom(
    val largest: TextUnit,
    val minScale: Float
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString
    ): TextUnit {
        val widthAt = { size: TextUnit -> performLayout(constraints, text, size).multiParagraph.maxIntrinsicWidth }
        val wide = fittedSize(largest, minScale, constraints.maxWidth, widthAt(largest), widthAt)
        return lowEnough(wide, largest, minScale, constraints.maxHeight) { size ->
            ceil(performLayout(constraints, text, size).multiParagraph.height).toInt()
        }
    }
}

/**
 * [size], or the largest size under it in which a line is no taller than [height] pixels, down to [minScale] of
 * [largest]: a line that fits its width is set smaller still where its place is lower than it. A place with no end
 * to its height asks nothing.
 *
 * @param lineAt how tall a line is in a size, in pixels.
 */
internal fun lowEnough(
    size: TextUnit,
    largest: TextUnit,
    minScale: Float,
    height: Int,
    lineAt: (TextUnit) -> Int
): TextUnit {
    if (height == Constraints.Infinity) return size
    // The smallest size the text gets, as a share of the size its width called for, which is never under it.
    val share = if (size.value > 0f) largest.value * minScale / size.value else 1f
    return largestThatFits(size, share) { lineAt(it) <= height }
}

/** The room of a text whose place has not been laid out. */
internal const val UNKNOWN_ROOM = -1

/** The letters a line is measured with, where the height of several is worked out. */
private const val A_LINE = "H"

/** How many sizes are tried for a text that is still too wide in the size its width called for. */
private const val ATTEMPTS = 4

/** The height from which a place is said to have no end: what a layout's constraints hold beside any width. */
private const val MOST_PIXELS = 32_767L
