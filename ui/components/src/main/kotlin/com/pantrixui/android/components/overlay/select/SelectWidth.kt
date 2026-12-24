package com.pantrixui.android.components.overlay.select

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import com.pantrixui.android.components.elements.checkbox.CheckboxStyle
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.components.overlay.menu.Hairline
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * What a select's options need of its width, in pixels, asked at the density the select is measured at: the longest
 * of them in the box, where it stands before the chevron, and in a row of the list, with the row's icon before it and
 * the mark of a chosen row beside it, whichever is more. It is no less than the placeholder needs in the box, and
 * the label over it.
 *
 * It is what a select answers when it is asked how wide it would be. By itself a select is as wide as a text field,
 * many times a short option's width, and its box grows with a choice longer than that. A list is as wide as its
 * box, and a row holds more around its label than the box does, in another type: a box that only held its options
 * would open a list whose chosen row had no room for its label beside the tick.
 *
 * @param box the style the box is drawn with, and [list] the one the list is.
 */
@Composable
internal fun <T> widthOfOptions(
    kind: SelectKind,
    options: List<SelectOption<T>>,
    words: SelectWords,
    box: TextFieldStyle,
    list: SelectStyle
): Density.() -> Int {
    // Each option is measured twice, in the box's type and in a row's; the placeholder, the label and the line of a
    // list with no options once each.
    val measurer = rememberTextMeasurer(cacheSize = options.size * 2 + WORDS_AROUND)
    val inTheBox = box.typed()
    val inARow = PantrixTheme.typography.label
    val tickBox = PantrixTheme.style(CheckboxStyle).size
    val nothing = PantrixTheme.strings.noOptions
    val listIcon = list.iconSize.toDp()
    val boxIcon = box.iconSize.toDp()
    return remember(
        kind.several,
        options,
        words,
        box,
        list,
        measurer,
        inTheBox,
        inARow,
        tickBox,
        nothing,
        listIcon,
        boxIcon
    ) {
        {
            val written = Written(measurer, this)
            // A mark of an option's own stands before it in the box as well, and counts as an icon: how wide it is
            // cannot be told before it is composed. A line under a label goes on in a second, and asks for nothing.
            val shown = options.map { option ->
                written.width(option.label, inTheBox) + if (option.leading == null) 0 else beforeALabel(listIcon, list)
            } + listOfNotNull(words.placeholder?.let { written.width(it, inTheBox) })
            val boxNeeds = (shown.maxOrNull() ?: 0) + aroundAChoice(box, boxIcon)
            val rows = options.maxOfOrNull { option ->
                val marked = option.icon != null || option.leading != null
                written.width(option.label, inARow) + if (marked) beforeALabel(listIcon, list) else 0
            }
            // A list of several has a box to tick before each label, and a list of one a tick after the chosen one.
            val mark = beforeALabel(if (kind.several) tickBox else listIcon, list)
            val rowNeeds = (rows?.plus(mark) ?: written.width(nothing, inARow)) + atARowsEdges(list)
            val labelNeeds = words.label?.let { written.width(it, inARow) } ?: 0
            maxOf(boxNeeds, rowNeeds, labelNeeds)
        }
    }
}

/**
 * Answers how wide a select would be with what its options need, and lays it out as it is told to be. A select that
 * is only measured is as wide as a text field; one that is asked first, as `Modifier.width(IntrinsicSize.Max)` asks,
 * is as wide as its options, whichever of them is chosen.
 */
internal data class AsksForItsOptions(
    val needs: Density.() -> Int
) : LayoutModifier {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = needs()

    /** No narrower: a select narrower than its options need cuts one of them. */
    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = needs()
}

/** How wide a text is on one line, measured at the density it is drawn at. */
private class Written(
    private val measurer: TextMeasurer,
    private val density: Density
) {
    fun width(
        text: String,
        style: TextStyle
    ): Int = measurer.measure(text = text, style = style, softWrap = false, maxLines = 1, density = density).size.width
}

/**
 * What a select's box holds beside its choice, in pixels: the padding before it, the room between it and the
 * chevron's slot, and the slot. Each is counted as the box lays it out, a whole number of pixels by itself.
 */
private fun Density.aroundAChoice(box: TextFieldStyle, icon: Dp): Int {
    val besideTheSlot = (box.horizontalPadding - box.iconPadding).coerceAtLeast(Dp.Hairline)
    val slot = icon + box.iconPadding * 2
    return box.horizontalPadding.roundToPx() + besideTheSlot.roundToPx() + slot.roundToPx()
}

/** What a row holds at its two ends, in pixels: the hairline at each edge of the panel and the padding inside it. */
private fun Density.atARowsEdges(list: SelectStyle): Int =
    (Hairline.roundToPx() + (list.horizontalPadding - Hairline).roundToPx()) * 2

/** A part of a row that stands beside its label, [size] wide, with the gap that parts the two, in pixels. */
private fun Density.beforeALabel(
    size: Dp,
    list: SelectStyle
): Int = size.roundToPx() + list.iconGap.roundToPx()

/** The texts a select measures beside its options: its placeholder, its label, and what an empty list says. */
private const val WORDS_AROUND = 3
