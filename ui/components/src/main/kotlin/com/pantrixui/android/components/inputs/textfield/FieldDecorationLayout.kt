package com.pantrixui.android.components.inputs.textfield

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.takeOrElse

/** What a field's decoration lays out: the label, the box and what is under the box. */
internal class DecorationParts(
    val label: Measurable?,
    val box: Measurable,
    val supporting: Measurable?
)

/** The label over the box, and what is under the box under it, all as wide as the box. */
internal fun MeasureScope.layOver(
    parts: DecorationParts,
    constraints: Constraints,
    style: TextFieldStyle,
    gap: Int,
    labelGap: Int
): MeasureResult {
    val leastWidth = leastBoxWidth(style.minWidth, constraints)
    val boxConstraints = constraints.forTheBoxBetween(parts.label, parts.supporting, leastWidth, gap, labelGap)
    val box = parts.box.measure(boxConstraints)
    val width = box.width
    val label = parts.label?.measure(Constraints(maxWidth = width))
    val supporting = parts.supporting?.measure(Constraints.fixedWidth(width))
    val boxTop = label?.let { it.height + labelGap } ?: 0
    val supportingTop = boxTop + box.height + gap
    val bottom = supporting?.let { supportingTop + it.height } ?: (boxTop + box.height)
    return layout(width, bottom.coerceIn(constraints.minHeight, constraints.maxHeight)) {
        label?.placeRelative(0, 0)
        box.placeRelative(0, boxTop)
        supporting?.placeRelative(0, supportingTop)
    }
}

/**
 * The label in a column [labelWidth] wide at the box's start, [labelGap] from it, and what is under the box under the
 * box alone. The label stands in the middle of the box's first line, as tall as the style's box, where it is no
 * taller than that; a taller one starts at the box's top.
 */
@Suppress("LongParameterList") // The decoration's measures, each its own.
internal fun MeasureScope.layBeside(
    parts: DecorationParts,
    constraints: Constraints,
    style: TextFieldStyle,
    gap: Int,
    labelGap: Int,
    labelWidth: Int
): MeasureResult {
    val side = (labelWidth + labelGap).coerceAtMost(constraints.maxWidth)
    val room = constraints.offset(horizontal = -side)
    val leastWidth = leastBoxWidth(style.minWidth, room)
    val box = parts.box.measure(room.forTheBoxBetween(null, parts.supporting, leastWidth, gap))
    val label = parts.label?.measure(Constraints(maxWidth = labelWidth))
    val supporting = parts.supporting?.measure(Constraints.fixedWidth(box.width))
    // The box's first line: as tall as the style's box, or the whole box where it is lower or has no height of its own.
    val line = style.height.takeOrElse { 0.dp }.roundToPx().let { if (it in 1..box.height) it else box.height }
    val labelTop = label?.let { ((line - it.height) / 2).coerceAtLeast(0) } ?: 0
    val supportingTop = box.height + gap
    val bottom = maxOf(supporting?.let { supportingTop + it.height } ?: box.height, labelTop + (label?.height ?: 0))
    return layout(side + box.width, bottom.coerceIn(constraints.minHeight, constraints.maxHeight)) {
        label?.placeRelative(0, labelTop)
        box.placeRelative(side, 0)
        supporting?.placeRelative(side, supportingTop)
    }
}
