package com.pantrixui.android.components

import com.pantrixui.android.components.data.pagination.paginationItems
import com.pantrixui.android.components.data.pagination.requireCountsOfPages
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Which pages a row of numbers shows and where it folds the others into a gap: the pages at both ends, the ones
 * around the page on screen, and a gap only where two pages or more are left out. Worked out with no screen.
 */
@RunWith(RobolectricTestRunner::class)
class PaginationItemsTest {
    @Test
    fun a_few_pages_are_all_shown() {
        assertEquals("1", row(page = 1, pages = 1))
        assertEquals("1 2", row(page = 2, pages = 2))
        // Seven is what a row with a page at each end and one beside the page on screen holds with its two gaps.
        (1..7).forEach { page -> assertEquals("1 2 3 4 5 6 7", row(page, pages = 7), "on page $page") }
    }

    @Test
    fun the_pages_far_from_the_one_on_screen_fold_into_gaps() {
        assertEquals("1 2 3 4 5 … 20", row(page = 1, pages = 20))
        assertEquals("1 2 3 4 5 … 20", row(page = 3, pages = 20))
        assertEquals("1 … 4 5 6 … 20", row(page = 5, pages = 20))
        assertEquals("1 … 9 10 11 … 20", row(page = 10, pages = 20))
        assertEquals("1 … 15 16 17 … 20", row(page = 16, pages = 20))
        assertEquals("1 … 16 17 18 19 20", row(page = 18, pages = 20))
        assertEquals("1 … 16 17 18 19 20", row(page = 20, pages = 20))
        assertEquals("1 2 3 4 5 … 8", row(page = 1, pages = 8))
        assertEquals("1 … 4 5 6 7 8", row(page = 8, pages = 8))
    }

    /** One page between two that are shown is shown itself: a gap that stood for it would take as much room. */
    @Test
    fun a_gap_stands_for_two_pages_or_more() {
        assertEquals("1 2 3 4 5 … 20", row(page = 4, pages = 20), "the second page, and no gap for it")
        assertEquals("1 … 16 17 18 19 20", row(page = 17, pages = 20), "the nineteenth")
        assertEquals("1 … 4 5 6 … 20", row(page = 5, pages = 20), "the second and the third are a gap")
    }

    @Test
    fun more_pages_beside_the_one_on_screen_and_more_at_the_ends_are_shown_when_asked_for() {
        assertEquals("1 … 8 9 10 11 12 … 20", row(page = 10, pages = 20, siblings = 2))
        assertEquals("1 2 3 4 5 6 7 … 20", row(page = 5, pages = 20, siblings = 2))
        assertEquals("1 2 … 9 10 11 … 19 20", row(page = 10, pages = 20, boundaries = 2))
        assertEquals("1 2 3 4 5 6 … 19 20", row(page = 1, pages = 20, boundaries = 2))
        assertEquals("1 2 … 15 16 17 18 19 20", row(page = 20, pages = 20, boundaries = 2))
        assertEquals("1 2 3 … 7 8 9 10 11 12 13 … 28 29 30", row(page = 10, pages = 30, siblings = 3, boundaries = 3))
        // More beside the page than there are pages: all of them.
        assertEquals("1 2 3 4 5 6 7 8 9 10", row(page = 5, pages = 10, siblings = 9))
    }

    @Test
    fun a_row_can_show_no_page_beside_the_one_on_screen_and_none_at_its_ends() {
        assertEquals("1 … 10 … 20", row(page = 10, pages = 20, siblings = 0))
        assertEquals("1 2 3 … 20", row(page = 1, pages = 20, siblings = 0))
        assertEquals("1 … 18 19 20", row(page = 20, pages = 20, siblings = 0))
        assertEquals("… 9 10 11 …", row(page = 10, pages = 20, boundaries = 0))
        assertEquals("1 2 3 4 …", row(page = 1, pages = 20, boundaries = 0))
        assertEquals("… 17 18 19 20", row(page = 20, pages = 20, boundaries = 0))
        assertEquals("… 10 …", row(page = 10, pages = 20, siblings = 0, boundaries = 0))
        assertEquals("1 2 …", row(page = 1, pages = 20, siblings = 0, boundaries = 0))
    }

    /** What makes the row stand still under a pointer: the page moves, and the row keeps its number of items. */
    @Test
    fun the_row_has_as_many_items_whichever_page_is_on_screen() {
        everyRow { pages, siblings, boundaries ->
            val whole = boundaries * 2 + siblings * 2 + GAPS_AND_THE_PAGE
            val sizes = (1..pages).map { page -> paginationItems(page, pages, siblings, boundaries).size }
            val said = "$pages pages, $siblings beside, $boundaries at an end"
            assertEquals(List(pages) { minOf(pages, whole) }, sizes, said)
        }
    }

    @Test
    fun every_row_holds_its_page_its_ends_and_the_pages_beside_it_in_order() {
        everyRow { pages, siblings, boundaries ->
            (1..pages).forEach { page ->
                val items = paginationItems(page, pages, siblings, boundaries)
                val said = "page $page of $pages, $siblings beside, $boundaries at an end: $items"
                val numbers = items.filterNotNull()
                assertEquals(numbers.sorted().distinct(), numbers, "in order and once each, $said")
                assertTrue(numbers.all { it in 1..pages }, "pages there are, $said")
                val beside = (page - siblings..page + siblings).filter { it in 1..pages }
                val ends = (1..boundaries) + (pages - boundaries + 1..pages)
                assertTrue(numbers.containsAll(beside + ends.filter { it in 1..pages }), "the page and the ends, $said")
                // What a gap stands for: the pages between its two neighbours, or between one and the row's end.
                val folded = items.indices.filter { items[it] == null }.map { at ->
                    val before = items.getOrNull(at - 1) ?: 0
                    val after = items.getOrNull(at + 1) ?: (pages + 1)
                    after - before - 1
                }
                assertTrue(folded.all { it >= 2 }, "a gap for $folded pages, $said")
                assertTrue(folded.size <= 2, "more than two gaps, $said")
            }
        }
    }

    /** A count however large is worked with as the number of pages: no sum runs over, and no list is built of it. */
    @Test
    fun counts_larger_than_any_row_show_all_the_pages() {
        val all = (1..20).joinToString(" ")
        (1..20).forEach { page ->
            assertEquals(all, row(page, pages = 20, siblings = Int.MAX_VALUE), "every page beside page $page")
            assertEquals(all, row(page, pages = 20, boundaries = Int.MAX_VALUE), "every page at an end, on $page")
        }
        assertEquals(all, row(page = 7, pages = 20, siblings = Int.MAX_VALUE, boundaries = Int.MAX_VALUE))
        assertEquals("1 2 3", row(page = 2, pages = 3, siblings = 3, boundaries = 3))
    }

    @Test
    fun a_list_of_as_many_pages_as_a_number_holds_still_has_its_page_in_the_row() {
        val most = Int.MAX_VALUE
        assertEquals("1 … ${most - 4} ${most - 3} ${most - 2} ${most - 1} $most", row(page = most, pages = most))
        assertEquals("1 2 3 4 5 … $most", row(page = 1, pages = most))
        val middle = most / 2
        assertEquals("1 … ${middle - 1} $middle ${middle + 1} … $most", row(page = middle, pages = most))
        assertEquals("… ${most - 1} $most", row(page = most, pages = most, siblings = 0, boundaries = 0))
    }

    @Test
    fun counts_of_pages_to_show_under_nought_are_refused() {
        requireCountsOfPages(siblingCount = 0, boundaryCount = 0)
        val beside = assertFailsWith<IllegalArgumentException> { requireCountsOfPages(-1, 2) }
        assertEquals(
            "A pagination shows no fewer than no pages: siblingCount was -1 and boundaryCount 2",
            beside.message
        )
        assertFailsWith<IllegalArgumentException> { requireCountsOfPages(1, -1) }
    }

    /** The row as it reads: its numbers, and a mark for a gap. */
    private fun row(
        page: Int,
        pages: Int,
        siblings: Int = 1,
        boundaries: Int = 1
    ): String = paginationItems(page, pages, siblings, boundaries).joinToString(" ") { it?.toString() ?: "…" }

    /** Every row from one page to forty, with up to three pages beside the one on screen and at each end. */
    private fun everyRow(
        check: (
            pages: Int,
            siblings: Int,
            boundaries: Int
        ) -> Unit
    ) {
        (1..MOST_PAGES).forEach { pages ->
            (0..MOST_BESIDE).forEach { siblings ->
                (0..MOST_BESIDE).forEach { boundaries -> check(pages, siblings, boundaries) }
            }
        }
    }

    private companion object {
        /** Two gaps and the page on screen: what a row holds beside its ends and the pages around the page. */
        const val GAPS_AND_THE_PAGE = 3
        const val MOST_PAGES = 40
        const val MOST_BESIDE = 3
    }
}
