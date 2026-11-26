package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Immutable
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp

/**
 * The items of a row of numbers, in order: a page's number, and null where pages are folded into a gap.
 *
 * The first and the last [boundaryCount] pages are always there, and [siblingCount] pages on each side of [page]. A
 * gap stands for two pages or more: a single page between the ones shown is shown itself. Once there are enough
 * pages to fold, the list is as long whichever page is on screen, so the row does not change its width as the page
 * moves.
 *
 * More pages to show than there are is all of them, and it is counted so: a count however large is worked with as
 * the number of pages, and the sums are done in numbers that hold any count of pages twice over.
 */
internal fun paginationItems(
    page: Int,
    pageCount: Int,
    siblingCount: Int,
    boundaryCount: Int
): List<Int?> {
    val pages = pageCount.toLong()
    val siblings = minOf(siblingCount, pageCount).toLong()
    val boundaries = minOf(boundaryCount, pageCount).toLong()
    val firstOfTheEnd = maxOf(pages - boundaries + 1, boundaries + 1)
    val endPages = if (firstOfTheEnd > pages) emptyList() else (firstOfTheEnd.toInt()..pageCount).toList()
    // The pages around the one on screen, held away from both ends by the pages kept there, and as many near an end
    // as in the middle.
    val siblingsStart = maxOf(minOf(page - siblings, pages - boundaries - siblings * 2 - 1), boundaries + 2)
    val siblingsEnd = minOf(
        maxOf(page + siblings, boundaries + siblings * 2 + 2),
        if (endPages.isNotEmpty()) firstOfTheEnd - 2 else pages - 1
    )
    return buildList {
        addAll(1..boundaries.toInt())
        if (siblingsStart > boundaries + 2) {
            add(null)
        } else if (boundaries + 1 < pages - boundaries) {
            add((boundaries + 1).toInt())
        }
        if (siblingsStart <= siblingsEnd) addAll(siblingsStart.toInt()..siblingsEnd.toInt())
        if (siblingsEnd < pages - boundaries - 1) {
            add(null)
        } else if (pages - boundaries > boundaries) {
            add((pages - boundaries).toInt())
        }
        addAll(endPages)
    }
}

/** Refuses counts of pages to show that are less than none: they are the caller's own, and no list's. */
internal fun requireCountsOfPages(
    siblingCount: Int,
    boundaryCount: Int
) {
    require(siblingCount >= 0 && boundaryCount >= 0) {
        "A pagination shows no fewer than no pages: siblingCount was $siblingCount and boundaryCount $boundaryCount"
    }
}

/**
 * The room a row keeps beside what it holds.
 *
 * @property touch Kept free around an item that is pressed: an item is no smaller than it where it is larger.
 * @property besideNumber Beside a page's number, inside its item: what a number too long for an item widens it by.
 * @property besideWords Beside the words of a row without numbers.
 */
@Immutable
internal data class PaginationRoom(
    val touch: Dp,
    val besideNumber: Dp,
    val besideWords: Dp
)

/**
 * How many pages a row of numbers shows beside the page on screen and at each of its ends.
 *
 * @property siblings On each side of the page on screen.
 * @property boundaries At each end of the row.
 */
@Immutable
internal data class PaginationFold(
    val siblings: Int,
    val boundaries: Int
) {
    /**
     * How many items a row of [pages] pages has when it is folded so: all of its pages, or the pages at its two
     * ends, the ones beside the page on screen, that page and two gaps. As many on every page.
     */
    fun items(pages: Int): Long = minOf(pages.toLong(), boundaries * 2L + siblings * 2L + UNFOLDED)
}

/**
 * What a row is of: how many pages, how far the caller asked for them to be folded, and how many buttons stand
 * around them.
 *
 * @property count How many pages there are: the number of the last, and the longest a page's number is.
 * @property asked The pages the caller asked to be shown beside the page on screen and at the ends, neither more
 *   than there are pages.
 * @property buttons Previous and next, and with them the two that go to the first page and to the last.
 */
@Immutable
internal data class PaginationPages(
    val count: Int,
    val asked: PaginationFold,
    val buttons: Int
)

/**
 * What a row asks for in each of its layouts, worked out without composing it. The row is composed as it is
 * measured, since only then is the room known that says how much of the numbers fits: it has to know what they ask
 * for before it composes any of them.
 *
 * @property lastNumber The number of the last page as the row writes it: the longest a page's number is.
 * @property longestWords The words of the row without numbers at their longest: on the last page.
 */
internal class PaginationAsks(
    private val pages: PaginationPages,
    private val lastNumber: String,
    private val longestWords: String,
    private val style: PaginationStyle,
    private val textStyle: TextStyle,
    private val room: PaginationRoom,
    private val measurer: TextMeasurer
) {
    /** Whether the row is one of numbers where it has all the room it asks for. */
    val asksForNumbers: Boolean get() = style.layout == PaginationLayout.Numbered

    /**
     * How far the row of numbers is folded in [room], or null where it is the row without numbers: where the style
     * asks for that one, and where no row of numbers fits.
     *
     * As the caller asked where that fits. Otherwise with fewer pages beside the page on screen, as many as fit; and
     * with none of them, with fewer pages at the ends, down to one. A row is measured as wide as it is on its widest
     * page, every item a number as long as the last page's: a row that has the room on one page has it on all of
     * them, and is not folded one way on some pages and another way on others.
     */
    fun fold(
        density: Density,
        room: Int
    ): PaginationFold? {
        val each = item(density) + gap(density)
        // How many items there is room for between the buttons.
        val most = (room.toLong() - buttons(density) + gap(density)) / each
        val asked = pages.asked
        val ends = asked.boundaries * 2L + UNFOLDED
        return when {
            !asksForNumbers -> null
            asked.items(pages.count) <= most -> asked
            most >= ends -> asked.copy(siblings = ((most - ends) / 2).toInt())
            asked.boundaries > 1 && most >= UNFOLDED + 2 -> PaginationFold(0, ((most - UNFOLDED) / 2).toInt())
            else -> null
        }
    }

    /**
     * The width of the row of numbers as the caller asked for it, were every item of it a number as long as the last
     * page's: no page's row is wider.
     */
    fun widest(density: Density): Int {
        val items = pages.asked.items(pages.count)
        return (buttons(density) - gap(density) + items * (item(density) + gap(density))).coerceAtMost(FAR).toInt()
    }

    /** The width of the words of the row without numbers at their longest, in pixels. */
    fun words(density: Density): Int = written(longestWords, density)

    /** The width of the row without numbers with all of its words, in pixels. */
    fun compact(density: Density): Int {
        val padding = with(density) { room.besideWords.roundToPx() }
        return buttons(density) + words(density) + padding * 2
    }

    /**
     * The width of the row's buttons with what parts them and nothing between the two halves: the least the row
     * without numbers is, its words given up.
     */
    fun buttons(density: Density): Int = pages.buttons * (slot(density) + gap(density))

    /** The height of either row: an item's, with the room kept around it. */
    fun height(density: Density): Int = slot(density)

    /** The room of an item whose number is as long as the last page's: an item's, or what that number needs. */
    private fun item(density: Density): Int {
        val beside = with(density) { room.besideNumber.roundToPx() }
        return maxOf(slot(density), written(lastNumber, density) + beside * 2)
    }

    /** The room of an item that holds no long number: its own size, or the room kept around it if that is larger. */
    private fun slot(density: Density): Int =
        with(density) { maxOf(style.itemSize.roundToPx(), room.touch.roundToPx()) }

    private fun gap(density: Density): Int = with(density) { style.itemGap.roundToPx() }

    /** How wide a text of the row's type is on one line: what the row's own text will ask for. */
    private fun written(
        text: String,
        density: Density
    ): Int = measurer
        .measure(text = text, style = textStyle, softWrap = false, maxLines = 1, density = density)
        .size
        .width
}

/**
 * Answers what the row asks for by itself, from [asks] and without composing the row. A layout that is composed as
 * it is measured cannot be asked: with this before it, a parent that sizes its children by what they ask for, as a
 * row as tall as its tallest child does, is answered here.
 */
internal data class PaginationAsksForItself(
    val asks: PaginationAsks
) : LayoutModifier {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    /** The row of numbers where the style asks for one, as wide as it is on any page: the row at its widest. */
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = if (asks.asksForNumbers) asks.widest(this) else asks.compact(this)

    /** The row without numbers, its words still whole: the narrowest the row is with nothing cut. */
    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = asks.compact(this)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = asks.height(this)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = asks.height(this)
}

/** What a row that folds its pages holds beside its ends and the pages around the page on screen: it and two gaps. */
private const val UNFOLDED = 3L

/** Wider than any place a row is laid out in: what a width that no number holds is cut to. */
private const val FAR = Int.MAX_VALUE.toLong()
