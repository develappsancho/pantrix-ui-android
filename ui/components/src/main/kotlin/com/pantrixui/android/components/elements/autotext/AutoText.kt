package com.pantrixui.android.components.elements.autotext

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.text.SizedText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle

/**
 * Text that gets smaller to stay in view: an amount, a title or a name that is read whole in the room it has.
 *
 * The text is as large as its [style] says while it fits. A text too long for its room is set in a smaller size, the
 * largest in which all of it is in view: no wider than the width it is given, no taller than the height, and on no
 * more than [maxLines] lines. It is one line unless told. With more lines the text wraps first, and is set smaller
 * when its lines run out. At [minFontSize] it stops shrinking, and what still does not fit is cut as [overflow] says.
 *
 * It needs a room to fit: a width from its parent or its [modifier], and a height too where it may take any number of
 * lines. A text that is offered all the width there is has room for any line, and is never set smaller.
 *
 * The lines of a text that is set smaller are as much closer: the style's line height follows the size. So do the
 * sizes its spans give in em, and one given in sp is kept. In everything else it is
 * [com.pantrixui.android.components.elements.text.PantrixText]: the theme's type, the colour of where it sits, and
 * what a screen reader is told of it. The size is found while the text is laid out, so the first frame shows it
 * fitted, and so does every frame in which its room gets narrower, wider or lower. A room that only gets taller is
 * followed a frame later.
 *
 * @param text the text.
 * @param modifier the text's modifier: `fillMaxWidth()`, a `weight` or a size gives it the room it is fitted to.
 * @param style the style of the text at its largest: a role of the theme's typography, and the base text unless
 *   given, `LocalPantrixTextStyle`, as a `PantrixText`'s is. A style whose size is not in sp has no smaller size to be
 *   set in, and its text is not shrunk.
 * @param minFontSize the smallest the text gets: a size in sp, or one in em, which is a share of the style's own. It
 *   is the theme's footnote size unless told. At the style's own size or above it the text never shrinks, and at
 *   zero it shrinks until it fits, as far as a 256th of the style's size.
 * @param color the text's colour. Unset, it is the style's, or the content colour of where the text sits, or the
 *   primary text colour.
 * @param textAlign how the lines are aligned in the text's width.
 * @param maxLines the most lines the text takes: one unless told. `Int.MAX_VALUE` leaves the lines to the height the
 *   text is given.
 * @param minLines the least lines the text is tall, at its largest size.
 * @param overflow how a text that does not fit at its smallest size is cut.
 * @param softWrap whether the text wraps where its width ends. A text that does not is fitted to its longest line.
 * @param role what the text is, for a screen reader: prose, a heading, a label or decoration.
 * @param selectable whether the user can select the text and copy it.
 * @param onTextLayout called with the text as it is laid out, in the size it is set in.
 * @param tagKey the text's automation key: the text is `AutoText_<tagKey>`. Without one it has no tag.
 */
@PantrixComponent(
    name = "AutoText",
    category = "elements",
    description = "Text that shrinks to fit the width, the height and the lines it is given and grows back as it " +
        "is shortened, on one line or several, down to a smallest size.",
    keywords = ["auto size", "autosize", "shrink to fit", "fit text", "responsive text", "amount"]
)
@PantrixExample(
    title = "A balance on one line",
    code = """
PantrixAutoText(
    text = balance,
    modifier = Modifier.fillMaxWidth(),
    style = PantrixTheme.typography.display,
    tagKey = "balance"
)
"""
)
@PantrixExample(
    title = "A title on two lines at the most",
    code = """
PantrixAutoText(
    text = article.title,
    modifier = Modifier.fillMaxWidth(),
    style = PantrixTheme.typography.headline,
    minFontSize = PantrixTheme.typography.body.fontSize,
    maxLines = 2,
    role = TextRole.Heading(level = 2)
)
"""
)
@PantrixExample(
    title = "As large as its box lets it be",
    code = """
PantrixAutoText(
    text = stringResource(R.string.quote),
    modifier = Modifier.size(width = 240.dp, height = 120.dp),
    style = PantrixTheme.typography.title,
    maxLines = Int.MAX_VALUE
)
"""
)
@Composable
public fun PantrixAutoText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPantrixTextStyle.current,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    role: TextRole = TextRole.Paragraph,
    selectable: Boolean = false,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    tagKey: String? = null
) {
    val sizing = rememberSizing(style, minFontSize, maxLines)
    SizedText(
        text = text,
        autoSize = sizing.size,
        modifier = modifier.then(sizing.place).pantrixTestTag(rememberAutoTextTag(tagKey)),
        style = sizing.style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        minLines = minLines,
        overflow = overflow,
        softWrap = softWrap,
        role = role,
        selectable = selectable,
        onTextLayout = rememberTold(sizing.size, onTextLayout)
    )
}

/**
 * [PantrixAutoText] for an [AnnotatedString], with its spans and links, and [inlineContent] for the placeholders it
 * names. A span's size in em follows the text's, and one in sp is kept as it is.
 *
 * @param text the text, with its spans and links.
 * @param modifier the text's modifier: `fillMaxWidth()`, a `weight` or a size gives it the room it is fitted to.
 * @param style the style of the text at its largest: a role of the theme's typography, and the base text unless given,
 *   `LocalPantrixTextStyle`, as a `PantrixText`'s is. A style whose size is not in sp has no smaller size to be set in,
 *   and its text is not shrunk.
 * @param minFontSize the smallest the text gets: a size in sp, or one in em, which is a share of the style's own. It is
 *   the theme's footnote size unless told. At the style's own size or above it the text never shrinks, and at zero
 *   it shrinks until it fits, as far as a 256th of the style's size.
 * @param color the text's colour. Unset, it is the style's, or the content colour of where the text sits, or the
 *   primary text colour.
 * @param textAlign how the lines are aligned in the text's width.
 * @param maxLines the most lines the text takes: one unless told. `Int.MAX_VALUE` leaves the lines to the height the
 *   text is given.
 * @param minLines the least lines the text is tall, at its largest size.
 * @param overflow how a text that does not fit at its smallest size is cut.
 * @param softWrap whether the text wraps where its width ends. A text that does not is fitted to its longest line.
 * @param role what the text is, for a screen reader: prose, a heading, a label or decoration.
 * @param selectable whether the user can select the text and copy it.
 * @param inlineContent what stands in each placeholder [text] names, by its id.
 * @param onTextLayout called with the text as it is laid out, in the size it is set in.
 * @param tagKey the text's automation key: the text is `AutoText_<tagKey>`. Without one it has no tag.
 */
@Composable
public fun PantrixAutoText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalPantrixTextStyle.current,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    role: TextRole = TextRole.Paragraph,
    selectable: Boolean = false,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    tagKey: String? = null
) {
    val sizing = rememberSizing(style, minFontSize, maxLines)
    SizedText(
        text = text,
        autoSize = sizing.size,
        modifier = modifier.then(sizing.place).pantrixTestTag(rememberAutoTextTag(tagKey)),
        style = sizing.style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        minLines = minLines,
        overflow = overflow,
        softWrap = softWrap,
        role = role,
        selectable = selectable,
        inlineContent = inlineContent,
        onTextLayout = rememberTold(sizing.size, onTextLayout)
    )
}

/**
 * What a text that shrinks is laid out with: its style, the rule that finds its size, and its place.
 *
 * @property style The style the text is given: the caller's, with a line that follows the size where the text may
 *   take more lines than one.
 * @property size The rule that sets the text in the largest size that fits, or null for a text that is not shrunk.
 * @property place The modifier that watches the room the text is given.
 */
private class Sizing(
    val style: TextStyle,
    val size: TextAutoSize?,
    val place: Modifier
)

/**
 * What a text in [style] that gets no smaller than [minFontSize] and takes no more than [maxLines] lines is laid out
 * with, worked out again when one of them changes, when a pixel does, and when the text's room got taller.
 */
@Composable
private fun rememberSizing(
    style: TextStyle,
    minFontSize: TextUnit,
    maxLines: Int
): Sizing {
    val density = LocalDensity.current
    val room = remember { TallerRoom() }
    val taller = room.times
    return remember(style, minFontSize, maxLines, density, taller) {
        val largest = style.fontSize
        Sizing(
            // One line is as tall as its font makes it, whatever its style's line height.
            style = if (maxLines > 1) density.withALineOfItsSize(style) else style,
            // There is no share to take of a size that is not in sp.
            size = if (largest.isSp) FitsItsRoom(largest, smallestShare(minFontSize, largest), taller) else null,
            place = room.modifier
        )
    }
}

/**
 * Counts the times a text's room got taller.
 *
 * Foundation lays a text out again where its room gets narrower, wider or lower, and not where it only gets taller:
 * the text it has still fits. A text that was set smaller for want of height would then stay small in a room that has
 * grown. Each time the room gets taller the text is given a rule that is not the one it has, in the next frame, and
 * that has it laid out again.
 */
@Stable
private class TallerRoom {
    private var height = UNMEASURED

    /** How many times the room got taller since it was first measured. */
    var times: Int by mutableIntStateOf(0)
        private set

    /**
     * Watches the height the text is offered, around the text. It is taken where the text is placed and not where it
     * is measured: a parent that only asks how large the text would be offers it no room, and places nothing.
     */
    val modifier: Modifier = Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            if (height != UNMEASURED && constraints.maxHeight > height) times++
            height = constraints.maxHeight
            placeable.place(0, 0)
        }
    }
}

/**
 * What a text with the rule [size] is told of its layout through: [onTextLayout], by a callback that is another one
 * whenever the rule is.
 *
 * Foundation does not look at a text's rule when it asks whether the text has changed, so a text given another rule
 * and nothing else keeps the one it had: a smallest size that changed, or a room that got taller, would never show.
 * It does look at the callback, and a text that is given another one is laid out again, with the rule it was given.
 */
@Composable
private fun rememberTold(
    size: TextAutoSize?,
    onTextLayout: ((TextLayoutResult) -> Unit)?
): ((TextLayoutResult) -> Unit)? =
    if (size == null) onTextLayout else remember(size, onTextLayout) { { layout -> onTextLayout?.invoke(layout) } }

/** A text is not tagged unless given a key, as [com.pantrixui.android.components.elements.text.PantrixText] is not. */
@Composable
private fun rememberAutoTextTag(tagKey: String?): String? =
    if (tagKey != null) rememberPantrixTestTag(component = COMPONENT, tagKey = tagKey) else null

/**
 * Sets a text in the largest size, from [largest] down to [minScale] of it, in which none of it is out of view: no
 * wider and no taller than it is given, and on no more lines than it may take.
 *
 * It asks only whether the text was cut, in its width, its height and its lines at once, and finds the size by
 * halving: one rule for a text of one line and of several.
 *
 * @property again Tells this rule from the one a text had before, where nothing else does: a text is laid out again
 *   when its rule is another.
 */
internal data class FitsItsRoom(
    val largest: TextUnit,
    val minScale: Float,
    val again: Int = 0
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString
    ): TextUnit = largestThatFits(largest, minScale) { size ->
        !performLayout(constraints, text, size).hasVisualOverflow
    }
}

/**
 * The largest size, from [largest] down to [minScale] of it, that [fits]: a text that fits in a size fits in every
 * smaller one, so the sizes between the two are halved until the largest that fits is near enough.
 *
 * A text that does not fit at its smallest size is set in the smallest. Where it has no smallest size and nothing
 * that was tried fits, it is set in the smallest size that was tried.
 */
internal fun largestThatFits(
    largest: TextUnit,
    minScale: Float,
    fits: (TextUnit) -> Boolean
): TextUnit {
    if (minScale >= 1f || fits(largest)) return largest
    var fitting = minScale.coerceAtLeast(0f)
    var tooLarge = 1f
    repeat(HALVINGS) {
        val middle = (fitting + tooLarge) / 2
        if (fits(largest * middle)) fitting = middle else tooLarge = middle
    }
    return largest * if (fitting > 0f) fitting else tooLarge
}

/**
 * How small a text gets, as a share of its [largest] size: a [minFontSize] in em is that share already, and one in sp
 * is taken against the largest size, which has to be in sp too. Against a size in any other unit there is no share to
 * take, and the text does not shrink. A share of nothing, or of less, leaves the end to how far [largestThatFits]
 * looks.
 */
internal fun smallestShare(
    minFontSize: TextUnit,
    largest: TextUnit
): Float {
    val share = when {
        minFontSize.isEm -> minFontSize.value
        minFontSize.isSp && largest.isSp -> minFontSize.value / largest.value
        else -> 1f
    }
    return share.coerceAtMost(1f)
}

/**
 * [style] with its line's height as a share of its size, where the two are in sp: a text set in a smaller size then
 * has its lines as much closer, which a line height in sp does not do. At its own size the style's line is as tall
 * as it was.
 */
internal fun Density.withALineOfItsSize(style: TextStyle): TextStyle {
    val size = if (style.fontSize.isSp) style.fontSize.toPx() else 0f
    val line = if (style.lineHeight.isSp) style.lineHeight.toPx() else 0f
    return if (size > 0f && line > 0f) style.copy(lineHeight = lineShare(style.lineHeight, line, size).em) else style
}

/**
 * The share of a size of [size] pixels that a line of [lineHeight] is, which is [line] pixels tall.
 *
 * Where fonts are scaled up, Android does not take a line height in sp at the height its scale gives it: it keeps the
 * share of the size that the style says, and works it out as it is worked out here. Where they are not, the share is
 * the one that makes the line as tall as its pixels.
 */
private fun Density.lineShare(
    lineHeight: TextUnit,
    line: Float,
    size: Float
): Float = if (fontScale > SCALED_UP) lineHeight.value / size.toSp().value else lineShare(line, size)

/**
 * The largest share of [size] that is no more than [line], both in pixels.
 *
 * The plain quotient can come out a hair over it, and Android rounds a line's height up to a whole pixel: a line of 30
 * pixels would then be 31 at the style's own size. With this share a text is as tall at its largest as the same text
 * with its line height in sp.
 */
internal fun lineShare(
    line: Float,
    size: Float
): Float {
    var share = line / size
    while (share * size > line) share = Float.fromBits(share.toRawBits() - 1)
    return share
}

/** The name the text's tag carries. */
private const val COMPONENT = "AutoText"

/**
 * The font scale past which Android scales its fonts by a table and no longer by a factor, as Compose's own text
 * reads it.
 */
private const val SCALED_UP = 1.05f

/** The height of a room that was not measured yet. */
private const val UNMEASURED = -1

/**
 * How many times the sizes between the smallest and the largest are halved: the size found is within a 256th of what
 * lies between the two, which is an eighth of an sp between the theme's largest role and its footnote.
 */
private const val HALVINGS = 8
