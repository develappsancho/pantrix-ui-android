package com.pantrixui.android.components.data.pagination

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The sizes a [PantrixPageSize] offers where it is given none of its own: ten, twenty-five, fifty and a hundred rows
 * to a page.
 */
public val DefaultPageSizes: List<Int> = listOf(SMALL_PAGE, MEDIUM_PAGE, LARGE_PAGE, LARGEST_PAGE)

/**
 * Chooses how many rows a page of a list shows: the words "Per page" and, beside them, a select of sizes.
 *
 * It stands beside a [PantrixPagination] in a table's foot. What is chosen is its caller's and not the control's: it
 * is given [pageSize] and asks for another with [onPageSizeChange]. Choosing the size that is chosen already asks
 * for nothing. A [pageSize] that is none of [pageSizes], as one kept from an earlier visit may be, is shown as the
 * choice all the same, and is listed with the sizes, before the first of them that is larger.
 *
 * The sizes are written in the digits of the theme's language. The words stand before the select, where the row
 * starts: at the right in a language that is read from the right. They are for the eye. A screen reader is given
 * one control, the select, which is named by the words, and not a text and after it a control without a name.
 *
 * The select is as wide as the longest of its sizes needs, in its box and in the rows of its list, so that the row
 * stands still as the choice changes and no size is cut in the list. The row is one line, as tall as the select, and
 * as wide as its words and its select. In a place wider than itself it starts where the place does. In one too
 * narrow for it the words give way and the select does not.
 *
 * @param pageSize how many rows a page shows now.
 * @param onPageSizeChange told the size that was chosen, where it is another than [pageSize]. The select shows it
 *   once [pageSize] says so.
 * @param modifier applied to the row.
 * @param pageSizes the sizes to choose from, in the order they are listed: [DefaultPageSizes] unless given. A size
 *   given twice is listed once. There is one at the least, and each is a row or more: a list that is empty or holds
 *   a number under one is refused.
 * @param label the words before the select, and the select's name for a screen reader: the theme's "Per page"
 *   unless given.
 * @param enabled whether a size can be chosen: a row that cannot be used has its words in the disabled text colour
 *   and a select that is disabled, which takes no focus and says so.
 * @param tagKey a locale-independent key for automation: the row's tag is `PageSize_<tagKey>` and its words are
 *   `PageSize_<tagKey>.Text_label`. The select in it has the key `<tagKey>_page_size`, and is tagged as a select
 *   is: `Select_<tagKey>_page_size`, its list `SelectList_<tagKey>_page_size`, and a size in the list
 *   `Select_<tagKey>_page_size.SelectOption_<size>`. A key too long for a tag is cut, and `_page_size` is kept
 *   whole. A choice is reported as `PageSize`, with the size. That the list of sizes opened is reported as
 *   `PageSize` too, with the row's tag: the row is one component, and reports under one name.
 */
@PantrixComponent(
    name = "PageSize",
    category = "data",
    description = "Chooses how many rows a page of a list shows, from a select of sizes beside the words that name " +
        "it: a pagination's companion in a table's foot.",
    keywords = ["rows per page", "items per page", "page size select", "per page"]
)
@PantrixExample(
    title = "In a table's foot, beside the pagination",
    code = """
Row(verticalAlignment = Alignment.CenterVertically) {
    PantrixPageSize(
        pageSize = orders.pageSize,
        onPageSizeChange = { size -> onPageSizeChange(size) },
        tagKey = "orders"
    )
    Spacer(Modifier.weight(1f))
    PantrixPagination(
        page = orders.page,
        pageCount = orders.pageCount,
        onPageChange = onPageChange,
        tagKey = "orders"
    )
}
"""
)
@PantrixExample(
    title = "Sizes and words of its own, while the list is loading",
    code = """
PantrixPageSize(
    pageSize = pageSize,
    onPageSizeChange = { pageSize = it },
    pageSizes = listOf(12, 24, 48),
    label = stringResource(R.string.cards_per_page),
    enabled = !loading,
    tagKey = "gallery"
)
"""
)
@Composable
public fun PantrixPageSize(
    pageSize: Int,
    onPageSizeChange: (pageSize: Int) -> Unit,
    modifier: Modifier = Modifier,
    pageSizes: List<Int> = DefaultPageSizes,
    label: String = PantrixTheme.strings.perPage,
    enabled: Boolean = true,
    tagKey: String? = null
) {
    requireSizesOfPages(pageSizes)
    val strings = PantrixTheme.strings
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    // An option is known by its size as it is counted, which is the same in every language; its label is the size as
    // the language writes it.
    val options = remember(pageSizes, pageSize, strings) {
        listedSizes(pageSizes, pageSize).map { size ->
            SelectOption(value = size, label = strings.number(size), tagKey = size.toString())
        }
    }
    val change = reported(onPageSizeChange, tag)
    WordsBesideAControl(words = label, enabled = enabled, tag = tag, tagKey = tagKey, modifier = modifier) {
        ReportedAs(COMPONENT, tag, itself = CHOSEN) {
            PantrixSelect(
                options = options,
                selected = pageSize,
                // A select asks for the chosen option again too: that is no change, and nothing is told of it.
                onSelect = { size -> if (size != pageSize) change(size) },
                // Asked how wide it would be, a select answers with what its options need: no wider than its
                // sizes, and as wide whichever of them is chosen.
                modifier = Modifier.width(IntrinsicSize.Max),
                enabled = enabled,
                contentDescription = label,
                tagKey = tagKey?.let { key -> derivedTagKey(key, "page_size") }
            )
        }
    }
}

/**
 * What choosing a size does: it is reported and given to the app. It is made anew with the row, so it reports to
 * who listens now and calls what the caller asks for now.
 */
@Composable
private fun reported(
    onPageSizeChange: (Int) -> Unit,
    tag: String?
): (size: Int) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return { size ->
        analytics.track(
            PantrixUiEvent(
                component = COMPONENT,
                action = CHOSEN,
                testTag = tag,
                screen = screen,
                props = mapOf("size" to size.toString())
            )
        )
        onPageSizeChange(size)
    }
}

/**
 * The sizes a select of [pageSizes] lists while [pageSize] is chosen: each of them once, in the order they are
 * given, and [pageSize] where it is none of them, before the first that is larger or after them all. A select shows
 * no choice that is not one of its options, and the size a page has now is a choice whatever the sizes are.
 */
internal fun listedSizes(
    pageSizes: List<Int>,
    pageSize: Int
): List<Int> {
    val sizes = pageSizes.distinct()
    if (pageSize in sizes) return sizes
    val larger = sizes.indexOfFirst { it > pageSize }
    val place = if (larger < 0) sizes.size else larger
    return sizes.subList(0, place) + pageSize + sizes.subList(place, sizes.size)
}

/** Refuses sizes that are no sizes of a page: none to choose from, or a page of less than a row. */
private fun requireSizesOfPages(pageSizes: List<Int>) {
    require(pageSizes.isNotEmpty() && pageSizes.all { it >= 1 }) {
        "A page size is chosen from one size at the least, each of one row or more: pageSizes was $pageSizes"
    }
}

/** The name the row's tags and reports carry, and the action it reports a choice of size as. */
private const val COMPONENT = "PageSize"
private const val CHOSEN = "select"

/** The rows to a page that [DefaultPageSizes] offers, from the fewest to the most. */
private const val SMALL_PAGE = 10
private const val MEDIUM_PAGE = 25
private const val LARGE_PAGE = 50
private const val LARGEST_PAGE = 100
