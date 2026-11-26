package com.pantrixui.android.components.data.carousel

import androidx.compose.runtime.Immutable

/**
 * How a carousel's [count] slides stand in its pager. In a row, a slide is the pager's page of its own number. In a
 * ring, where the last slide goes on to the first, the pager has pages without end and the slides stand in them
 * over and over: a slide is every page that leaves the slide's number when it is divided by how many slides there
 * are.
 *
 * A ring of one slide, or of none, has nowhere to go round to, and is a row.
 */
@Immutable
internal data class CarouselRing(
    val count: Int,
    val loop: Boolean
) {
    /** Whether the slides go round. */
    val turns: Boolean
        get() = loop && count > 1

    /** How many pages the pager has. */
    val pages: Int
        get() = if (turns) RING_PAGES else count

    /** The slide that stands in [page]. */
    fun slideOf(page: Int): Int = if (turns) page.mod(count) else page

    /** The page a carousel begins on for [slide]: in a ring, far from either end of the pages there are. */
    fun pageOf(slide: Int): Int = if (turns) RING_PAGES / 2 / count * count + slide else slide

    /**
     * The page to turn to for [slide] from the page [from]. In a row there is one. In a ring it is the nearest one,
     * and the one ahead where two are as near; or the nearest ahead or behind where the carousel was asked for the
     * slide by a step [towards] the end or the start, so that the slides go the way the reader sent them even where
     * the other way is as short.
     */
    fun pageOf(
        slide: Int,
        from: Int,
        towards: Int
    ): Int {
        if (!turns) return slide
        val ahead = (slide - slideOf(from)).mod(count)
        val steps = when {
            ahead == 0 -> 0
            towards > 0 -> ahead
            towards < 0 -> ahead - count
            ahead * 2 <= count -> ahead
            else -> ahead - count
        }
        return from + steps
    }

    /**
     * The slide [steps] on from [slide], or back from it where they are fewer than none: round the ring, and no
     * further than an end of a row.
     */
    fun beside(
        slide: Int,
        steps: Int
    ): Int = if (turns) (slide + steps).mod(count) else (slide + steps).coerceIn(0, (count - 1).coerceAtLeast(0))
}

/**
 * How many pages the pager of a ring has: more than a reader turns in a lifetime from the middle of them, and few
 * enough for a pager to count.
 */
internal const val RING_PAGES = 1_000_000_000
