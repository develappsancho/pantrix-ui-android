package com.pantrixui.android.components.overlay.sheet

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.offset
import kotlin.math.roundToInt

/**
 * How many pixels of the status bar a sheet that fills the whole window lies under, [offset] pixels below its fully
 * open place. Fully open, its top is the window's, under all [topInset] pixels of the bar; [topInset] or more below,
 * it lies under none of it.
 */
internal fun statusBarOverlap(
    offset: Float,
    topInset: Int
): Int = if (topInset <= 0) 0 else (topInset - offset).roundToInt().coerceIn(0, topInset)

/**
 * How much of their size the top corners of a sheet that fills the whole window keep, [offset] pixels below its fully
 * open place: all of it until the sheet reaches the status bar, none once it lies under all [topInset] pixels of the
 * bar. In between the size changes in steps, so that a drag composes the sheet again a few times and not on every
 * frame. Without a status bar the corners square off only at the top.
 */
internal fun topCornerScale(
    offset: Float,
    topInset: Int
): Float {
    if (topInset <= 0) return if (offset > 0f) 1f else 0f
    val scale = (offset / topInset).coerceIn(0f, 1f)
    return (scale * TOP_CORNER_STEPS).roundToInt() / TOP_CORNER_STEPS.toFloat()
}

/**
 * Keeps [clearance] pixels free above this content, for the part of the status bar the sheet lies under. It is read
 * while laying out, so a drag moves the content down without composing it again.
 */
internal fun Modifier.statusBarClearance(clearance: () -> Int): Modifier = layout { measurable, constraints ->
    val top = clearance()
    val placeable = measurable.measure(constraints.offset(vertical = -top))
    layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height + top)) {
        placeable.place(0, top)
    }
}

/**
 * This shape with square bottom corners, for a sheet that meets the bottom edge; a shape without corners stays as it
 * is.
 */
internal fun Shape.withSquareBottom(): Shape =
    if (this is CornerBasedShape) copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize) else this

/** This shape with square end corners, for a sheet that meets the end edge; a shape without corners stays as it is. */
internal fun Shape.withSquareEnd(): Shape =
    if (this is CornerBasedShape) copy(topEnd = ZeroCornerSize, bottomEnd = ZeroCornerSize) else this

/**
 * This shape with square start corners, for a sheet that meets the start edge; a shape without corners stays as it
 * is.
 */
internal fun Shape.withSquareStart(): Shape =
    if (this is CornerBasedShape) copy(topStart = ZeroCornerSize, bottomStart = ZeroCornerSize) else this

/**
 * This shape as a sheet along [edge] is drawn in, square where it meets the window's edge: at the bottom with its top
 * corners at [cornerScale] of their size, as the status bar's strip takes them in.
 */
internal fun Shape.forSheetAlong(edge: SheetEdge, cornerScale: Float): Shape = when (edge) {
    SheetEdge.Bottom -> withSquareBottom().withTopCornersScaled(cornerScale)
    SheetEdge.Start -> withSquareStart()
    else -> withSquareEnd()
}

/** This shape with its top corners at [scale] of their size; a shape without corners stays as it is. */
internal fun Shape.withTopCornersScaled(scale: Float): Shape = when {
    this !is CornerBasedShape || scale == 1f -> this
    scale == 0f -> copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
    else -> copy(topStart = ScaledCornerSize(topStart, scale), topEnd = ScaledCornerSize(topEnd, scale))
}

private data class ScaledCornerSize(
    private val size: CornerSize,
    private val scale: Float
) : CornerSize {
    override fun toPx(
        shapeSize: Size,
        density: Density
    ): Float = size.toPx(shapeSize, density) * scale
}

/** The steps a sheet's top corners take between round and square as it slides under the status bar. */
private const val TOP_CORNER_STEPS = 16
