package com.pantrixui.android.components.data.carousel

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/** The parts a carousel lays out: its slides, and what stands under them or over them. */
internal enum class CarouselPart {
    Slides,
    Previous,
    Middle,
    Next
}

/**
 * Lays a carousel out: its slides, and its two buttons and what stands between them, [spacing] from the slides.
 * Under the slides those are a row of their own. Where the style has them [overlaid] they stand over the slides and
 * take no room.
 */
internal fun carouselLayout(
    spacing: Dp,
    overlaid: Boolean
): MeasurePolicy = MeasurePolicy { measurables, constraints ->
    val slides = measurables.first { it.layoutId == CarouselPart.Slides }
    val foot = listOf(CarouselPart.Previous, CarouselPart.Middle, CarouselPart.Next).map { part ->
        measurables.firstOrNull { it.layoutId == part }
    }
    val room = spacing.roundToPx()
    if (overlaid) overTheSlides(slides, foot, constraints, room) else underTheSlides(slides, foot, constraints, room)
}

/**
 * What is under the slides is measured first, and the slides have what is left of a height the carousel is told:
 * all of a height it is to have, so that what is under them stands at its foot, and no more than they ask for of a
 * height it may have. Told no height, as on a page that scrolls, the slides are as tall as they ask to be: a column
 * gives a child that takes what is left of no height nothing at all, and the slides were not seen there.
 *
 * The two buttons stand at the row's ends and what is between them in its middle, each half way up the row.
 */
private fun MeasureScope.underTheSlides(
    slides: Measurable,
    foot: List<Measurable?>,
    constraints: Constraints,
    spacing: Int
): MeasureResult {
    val loose = constraints.copy(minWidth = 0, minHeight = 0)
    val previous = foot[0]?.measure(loose)
    val next = foot[2]?.measure(loose)
    // What is between the buttons has the room they leave, and is not written over them where it is long.
    val between = (constraints.maxWidth - (previous?.width ?: 0) - (next?.width ?: 0)).coerceAtLeast(0)
    val middle = foot[1]?.measure(loose.copy(maxWidth = between))
    val row = listOfNotNull(previous, middle, next).maxOfOrNull { it.height }
    val under = if (row == null) 0 else row + spacing
    val least = (constraints.minHeight - under).coerceAtLeast(0)
    val told = constraints.hasBoundedHeight
    val left = if (told) (constraints.maxHeight - under).coerceAtLeast(0) else Constraints.Infinity
    val over = slides.measure(loose.copy(minHeight = least, maxHeight = left))
    // The slides are as wide as the carousel: a pager takes all the width it is given.
    return layout(over.width, over.height + under) {
        over.placeRelative(0, 0)

        // Each half way up the row, which is as tall as the tallest of them.
        fun Placeable.placeAt(x: Int) = placeRelative(x, over.height + spacing + ((row ?: 0) - height) / 2)
        previous?.placeAt(0)
        middle?.placeAt((over.width - middle.width) / 2)
        next?.placeAt(over.width - next.width)
    }
}

/**
 * The slides have all of the carousel, and the rest stands on them, [spacing] from their edges: the two buttons at
 * the sides, half way up, and what is between them at the foot, in the middle.
 */
private fun MeasureScope.overTheSlides(
    slides: Measurable,
    foot: List<Measurable?>,
    constraints: Constraints,
    spacing: Int
): MeasureResult {
    val under = slides.measure(constraints.copy(minWidth = 0))
    val within = Constraints(maxWidth = under.width, maxHeight = under.height)
    val (previous, middle, next) = foot.map { it?.measure(within) }
    return layout(under.width, under.height) {
        under.placeRelative(0, 0)
        previous?.placeRelative(spacing, (under.height - previous.height) / 2)
        next?.placeRelative(under.width - spacing - next.width, (under.height - next.height) / 2)
        middle?.placeRelative((under.width - middle.width) / 2, under.height - spacing - middle.height)
    }
}
