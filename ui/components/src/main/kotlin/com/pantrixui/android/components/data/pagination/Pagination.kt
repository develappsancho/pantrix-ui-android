package com.pantrixui.android.components.data.pagination

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.focused
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Moves between the pages of a long list or a table.
 *
 * A row of numbers has previous, the first and the last [boundaryCount] pages, [siblingCount] pages on each side of
 * the page on screen with the pages between folded into gaps, and next. It has as many items whichever page is on
 * screen, each in the same room, so the row stands still as the page moves; only a number of three digits or more
 * makes its own item wider.
 *
 * The row fits itself to the room it is given, and not to the window. Where the numbers do not fit as they are asked
 * for, it shows fewer pages beside the page on screen, as many as fit, and then fewer at its ends, down to one. Where
 * no row of numbers fits it is laid out as previous, "Page 3 of 10" and next: the same row on a phone held upright and
 * in a table's narrow foot, and the row of numbers again where there is room. The room is asked for the row as it is
 * on its widest page, so the row is the same on every page. `PaginationStyle.layout` asks for the short row
 * everywhere. In a place narrower than its buttons the short row is drawn smaller, and keeps both whole.
 *
 * A page's number is a button a screen reader calls by what it opens, "Page 4". The page on screen is no button and
 * offers no press: it is said to be the current page. It keeps the focus a keyboard put on it, and is a stop for
 * Tab, so that the row is entered where it is. A button that has taken the row to its end can no longer be pressed,
 * and gives its focus to the page on screen, or to a button of the other side in the short row. A row that stops
 * being [enabled] while a keyboard is on one of its items leaves the focus there, on an item that does nothing,
 * until the row can be pressed again. The gaps say nothing. The row is one group, named a pagination in the theme's
 * language.
 *
 * Numbers are written in the digits of the theme's language. The row is as wide as its items and one line, as tall
 * as Android's touch target at the least. In a place wider than itself it starts where the place does. What
 * starts there is its first button, the room a press on it has: the arrow stands in the middle of that room, a
 * little inside the edge a text over the row starts at, as an icon does in any button. Drawn at that edge, the
 * button's fill, its ring and half of what a finger presses would lie outside the row.
 *
 * @param page the page on screen, counted from one, as it is written on the row: a pager's or a carousel's index
 *   counts from nought, and is this less one. A number outside the pages is taken as the nearest page.
 * @param pageCount how many pages there are. A list with nothing in it has one page, an empty one: a count under one
 *   is taken as one.
 * @param onPageChange told the page that was asked for, by its number or by a button. The row shows it once [page]
 *   says so.
 * @param modifier applied to the row.
 * @param siblingCount in a row of numbers, how many pages are shown on each side of the page on screen where there
 *   is room for them: none or more. More than there are pages is all of them.
 * @param boundaryCount in a row of numbers, how many pages are always shown at each end where there is room for
 *   them: none or more.
 * @param firstAndLast whether the row has, outside previous and next, the two buttons that go to the first page and
 *   to the last.
 * @param enabled whether the row can be pressed: one that cannot is drawn in the theme's disabled colours.
 * @param textStyle the type the numbers and the words are set in: the theme's `label` unless given. An item that is
 *   made larger by the style is not written larger by itself.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param tagKey a locale-independent key for automation: the row's tag is `Pagination_<tagKey>`, and its parts are
 *   named inside it, `Pagination_<tagKey>.Page_<number>`, `Pagination_<tagKey>.Step_previous`,
 *   `Pagination_<tagKey>.Step_next`, `Pagination_<tagKey>.Step_first`, `Pagination_<tagKey>.Step_last`, and
 *   `Pagination_<tagKey>.Text_position` for the words of a row without numbers.
 */
@PantrixComponent(
    name = "Pagination",
    category = "data",
    description = "Moves between the pages of a long list: previous, the pages by their numbers with the far ones " +
        "folded into gaps, and next; fewer numbers, and then previous, \"Page 3 of 10\" and next, where the row is " +
        "too narrow.",
    keywords = ["pager", "page numbers", "paging", "previous next", "page navigation"]
)
@PantrixExample(
    title = "Under the results of a search",
    code = """
PantrixPagination(
    page = results.page,
    pageCount = results.pageCount,
    onPageChange = { page -> onOpenPage(page) },
    tagKey = "results"
)
"""
)
@PantrixExample(
    title = "An archive, with two pages on each side of the one on screen and buttons to its two ends",
    code = """
PantrixPagination(
    page = page,
    pageCount = archive.pageCount,
    onPageChange = onPageChange,
    siblingCount = 2,
    firstAndLast = true,
    tagKey = "archive"
)
"""
)
@PantrixExample(
    title = "In the foot of a table, always as previous, the page's place and next",
    code = """
PantrixPagination(
    page = page,
    pageCount = pageCount,
    onPageChange = onPageChange,
    enabled = !loading,
    style = PaginationStyle(layout = PaginationLayout.Compact),
    tagKey = "orders"
)
"""
)
@PantrixExample(
    title = "The short row in every pagination of an app, given by its theme",
    code = """
PantrixTheme(
    styles = pantrixStyles(PaginationStyle.override(PaginationStyle(layout = PaginationLayout.Compact)))
) {
    PantrixPagination(page = page, pageCount = pageCount, onPageChange = onPageChange, tagKey = "orders")
}
"""
)
@Composable
public fun PantrixPagination(
    page: Int,
    pageCount: Int,
    onPageChange: (page: Int) -> Unit,
    modifier: Modifier = Modifier,
    siblingCount: Int = 1,
    boundaryCount: Int = 1,
    firstAndLast: Boolean = false,
    enabled: Boolean = true,
    textStyle: TextStyle = PantrixTheme.typography.label,
    style: PaginationStyle? = null,
    colors: PaginationColors? = null,
    tagKey: String? = null
) {
    requireCountsOfPages(siblingCount, boundaryCount)
    // What a list of nothing has is one empty page: the row is there, and none of its buttons has anywhere to go.
    val pages = pageCount.coerceAtLeast(1)
    val current = page.coerceIn(1, pages)
    val resolved = PantrixTheme.style(PaginationStyle, style)
    val strings = PantrixTheme.strings
    val tag = rememberPantrixTestTag("Pagination", tagKey = tagKey)
    val look = PaginationLook(
        style = resolved,
        paint = colors.orTheme(),
        shape = resolved.itemShape.toShape(),
        textStyle = textStyle,
        room = PaginationRoom(
            touch = PantrixTheme.platform.minTouchTarget,
            besideNumber = PantrixTheme.spacing.xs,
            besideWords = PantrixTheme.spacing.sm
        ),
        enabled = enabled,
        firstAndLast = firstAndLast,
        tag = tag,
        tagKey = tagKey
    )
    // A group's own name, which a screen reader reads before what the group holds.
    val named = strings.pagination
    val place = PagePlace(current = current, count = pages, change = reported(onPageChange, tag))
    // More pages to show than there are is all of them: a count however large is no larger than the row.
    val asked = PaginationFold(siblings = minOf(siblingCount, pages), boundaries = minOf(boundaryCount, pages))
    PagesRow(
        pages = PaginationPages(count = pages, asked = asked, buttons = if (firstAndLast) FOUR_BUTTONS else 2),
        lastNumber = strings.number(pages),
        longestWords = strings.pageOf(pages, pages),
        look = look,
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("Pagination") {
                val paint = look.paint
                listOf(
                    ContrastPair("content on its ground", paint.content, Color.Transparent, ContrastNeed.Text),
                    ContrastPair("control on its ground", paint.control, Color.Transparent, ContrastNeed.Mark),
                    ContrastPair(
                        "selectedContent on selectedContainer",
                        paint.selectedContent,
                        paint.selectedContainer,
                        ContrastNeed.Text
                    )
                )
            }
            // The row is one group with a name, read in its own order.
            .semantics {
                isTraversalGroup = true
                contentDescription = named
            }
    ) { fold, wordsWidth ->
        if (fold != null) NumberedRow(place, fold, look) else CompactRow(place, wordsWidth, look)
    }
}

/**
 * What every part of a row is drawn with and named by.
 *
 * @property firstAndLast Whether the row has the buttons that go to its two ends.
 * @property tag The row's own tag, which its parts are named inside where the row has a [tagKey].
 */
@Immutable
private data class PaginationLook(
    val style: PaginationStyle,
    val paint: PaginationPaint,
    val shape: Shape,
    val textStyle: TextStyle,
    val room: PaginationRoom,
    val enabled: Boolean,
    val firstAndLast: Boolean,
    val tag: String?,
    val tagKey: String?
) {
    /** The icon of a button and of a gap: half an item and 4dp, as a button's icon is to its height. */
    val iconSize: Dp get() = style.itemSize / 2 + ICON_OVER_HALF
}

/**
 * Where a row is among its pages, and what asking for another does.
 *
 * @property change Told the page that is asked for and what asked for it.
 */
private class PagePlace(
    val current: Int,
    val count: Int,
    val change: (page: Int, via: String) -> Unit
)

/**
 * The row, laid out by the room it is given: [content] is told how far the row of numbers is folded there, or null
 * where it is the row without numbers, and how wide that row's words are at their longest. It is composed as it is
 * measured, since only then is the room known. A row that has not the room even for its buttons is drawn smaller,
 * from the side it starts at: nothing of it is cut.
 */
@Composable
private fun PagesRow(
    pages: PaginationPages,
    lastNumber: String,
    longestWords: String,
    look: PaginationLook,
    modifier: Modifier,
    content: @Composable (fold: PaginationFold?, wordsWidth: Dp) -> Unit
) {
    val measurer = rememberTextMeasurer(cacheSize = MEASURED_TEXTS)
    val asks = remember(pages, lastNumber, longestWords, look, measurer) {
        PaginationAsks(pages, lastNumber, longestWords, look.style, look.textStyle, look.room, measurer)
    }
    SubcomposeLayout(modifier = modifier.then(PaginationAsksForItself(asks))) { constraints ->
        val fold = asks.fold(this, constraints.maxWidth)
        val words = asks.words(this).toDp()
        val room = when {
            // No narrower than its buttons: a row that has not even that room is drawn smaller, and is not cut.
            constraints.hasBoundedWidth -> maxOf(constraints.maxWidth, asks.buttons(this))

            // The short row's words share what its buttons leave of a width, and a place that scrolls sideways has
            // no width to leave any of: there the row is given what it asks for.
            fold == null -> asks.compact(this)

            else -> Constraints.Infinity
        }
        // One place for both rows of numbers, however folded: a page keeps what it is as the fold changes.
        val loose = constraints.copy(minWidth = 0, maxWidth = room, minHeight = 0)
        val row = subcompose(fold != null) { content(fold, words) }.first().measure(loose)
        // The row is as wide as its items in a place that asks it to be wider, and starts where that place does.
        val width = constraints.constrainWidth(row.width)
        val height = constraints.constrainHeight(row.height)
        val scale = if (row.width > width) width.toFloat() / row.width else 1f
        val start = if (layoutDirection == LayoutDirection.Rtl) 1f else 0f
        layout(width, height) {
            val top = (height - row.height) / 2
            if (scale < 1f) {
                row.placeRelativeWithLayer(0, top) {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(start, MIDDLE)
                }
            } else {
                row.placeRelative(0, top)
            }
        }
    }
}

/** The buttons, the pages by their numbers with gaps where pages are folded away as [fold] says, and the buttons. */
@Composable
private fun NumberedRow(
    place: PagePlace,
    fold: PaginationFold,
    look: PaginationLook
) {
    // Where the focus of a button goes when the row has come to its end: the page on screen.
    val onScreen = remember { FocusRequester() }
    val items = remember(place.current, place.count, fold) {
        paginationItems(place.current, place.count, fold.siblings, fold.boundaries)
    }
    val at = items.indexOf(place.current)
    Row(
        horizontalArrangement = Arrangement.spacedBy(look.style.itemGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepsBack(place, look, focus = null, fallback = onScreen)
        items.forEachIndexed { index, number ->
            // A page keeps what it is as the row moves under it, and with that the focus it has: each item is known
            // by its number, and a gap by the side of the page on screen it is on, of which there is one at the most.
            // The key is around all that an item is, so that an item is looked for among all the others of the row.
            key(number ?: if (index < at) GAP_BEFORE else GAP_AFTER) {
                if (number == null) {
                    Gap(look)
                } else {
                    PageNumber(number, current = number == place.current, look = look, onScreen = onScreen) {
                        place.change(number, VIA_PAGE)
                    }
                }
            }
        }
        StepsForward(place, look, focus = null, fallback = onScreen)
    }
}

/** The buttons, where the row is among its pages in words, as wide as [wordsWidth] at the least, and the buttons. */
@Composable
private fun CompactRow(
    place: PagePlace,
    wordsWidth: Dp,
    look: PaginationLook
) {
    // Where the focus of a button goes when the row has come to its end: the button beside the words on the other
    // side, which has somewhere to go there.
    val previous = remember { FocusRequester() }
    val next = remember { FocusRequester() }
    Row(
        horizontalArrangement = Arrangement.spacedBy(look.style.itemGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepsBack(place, look, focus = previous, fallback = next)
        PantrixText(
            text = PantrixTheme.strings.pageOf(place.current, place.count),
            modifier = Modifier
                // The words give way where the row is too narrow even for them: the buttons do not.
                .weight(1f, fill = false)
                .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Text", key = "position"))
                .padding(horizontal = look.room.besideWords)
                // As wide as they are on the last page, where they are longest: next stands still as the page moves.
                .widthIn(min = wordsWidth)
                // The words are all that changes with the page here: a screen reader is told the new ones.
                .semantics { liveRegion = LiveRegionMode.Polite },
            style = look.textStyle,
            color = look.paint.words(look.enabled),
            textAlign = TextAlign.Center,
            maxLines = 1,
            role = TextRole.Label
        )
        StepsForward(place, look, focus = next, fallback = previous)
    }
}

/**
 * The buttons before the pages: to the first page, where the row has that one, and previous. Neither has anywhere to
 * go on the first page. [focus] is what asks previous for the focus, where something does.
 */
@Composable
private fun StepsBack(
    place: PagePlace,
    look: PaginationLook,
    focus: FocusRequester?,
    fallback: FocusRequester
) {
    val strings = PantrixTheme.strings
    val goes = place.current > 1
    if (look.firstAndLast) {
        PageStep(PantrixIcons.FirstPage, strings.firstPage, FIRST, goes, look, null, fallback) {
            place.change(1, FIRST)
        }
    }
    PageStep(PantrixIcons.ChevronBack, strings.previousPage, PREVIOUS, goes, look, focus, fallback) {
        place.change(place.current - 1, PREVIOUS)
    }
}

/** The buttons after the pages: next, and to the last page where the row has that one. */
@Composable
private fun StepsForward(
    place: PagePlace,
    look: PaginationLook,
    focus: FocusRequester?,
    fallback: FocusRequester
) {
    val strings = PantrixTheme.strings
    val goes = place.current < place.count
    PageStep(PantrixIcons.ChevronForward, strings.nextPage, NEXT, goes, look, focus, fallback) {
        place.change(place.current + 1, NEXT)
    }
    if (look.firstAndLast) {
        PageStep(PantrixIcons.LastPage, strings.lastPage, LAST, goes, look, null, fallback) {
            place.change(place.count, LAST)
        }
    }
}

/**
 * A page's number: a button named by the page it opens, or the page on screen, which is no button and says that it
 * is the current page. It is one thing in both, so the focus a keyboard put on a page stays there when the page is
 * opened; the page on screen is what [onScreen] asks the focus for.
 */
@Composable
private fun PageNumber(
    number: Int,
    current: Boolean,
    look: PaginationLook,
    onScreen: FocusRequester,
    onClick: () -> Unit
) {
    val strings = PantrixTheme.strings
    val source = remember { MutableInteractionSource() }
    val own = remember { FocusRequester() }
    val requester = if (current) onScreen else own
    var focused by remember { mutableStateOf(false) }
    val (fill, ink) = look.paint.page(current, look.enabled)
    val named = strings.page(number)
    val state = strings.currentPage
    // Only another page of a row that can be pressed answers a press.
    val opens = look.enabled && !current
    Box(
        modifier = Modifier
            .minTouchTarget(look.room.touch)
            .sizeIn(minWidth = look.style.itemSize, minHeight = look.style.itemSize)
            // Inside the room kept around the item: what is tagged, and said to a screen reader, is the item that
            // is drawn, as a button's is.
            .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Page", key = number.toString()))
            .focusRequester(requester)
            .onFocusChanged { focused = it.isFocused }
            // Before the clip, which would cut off the ring drawn outside the item.
            .focusRing(source, look.shape, look.paint.ring, PantrixTheme.platform.focusRingWidth)
            .clip(look.shape)
            .background(fill)
            // What a screen reader is given is said here, in place of what a thing that is pressed says of itself:
            // the page on screen is pressed by nothing, and would be offered as a button all the same.
            .clearAndSetSemantics {
                contentDescription = named
                this.focused = focused
                requestFocus { requester.requestFocus() }
                if (!look.enabled) disabled()
                if (current) {
                    selected = true
                    stateDescription = state
                } else {
                    role = Role.Button
                    onClick {
                        if (opens) onClick()
                        opens
                    }
                }
            }
            .thenIf(opens) { underAPointer(source, ink) }
            .clickable(
                interactionSource = source,
                // None on the page on screen: pressing it does nothing, and a press drawn over it would say it did.
                indication = if (opens) pantrixPressIndicationWithColor(ink) else null,
                // A row that cannot be pressed has no stops for Tab; an item that has the focus as the row becomes
                // one keeps it, and does nothing, so that the focus is where it was when the row can be pressed again.
                enabled = look.enabled || focused,
                onClick = { if (opens) onClick() }
            )
            .padding(horizontal = look.room.besideNumber),
        contentAlignment = Alignment.Center
    ) {
        // The item says what the number means; the digits themselves are for the eye.
        PantrixText(
            text = strings.number(number),
            style = look.textStyle,
            color = ink,
            maxLines = 1,
            role = TextRole.Decorative
        )
    }
}

/**
 * A button of the row: one of the pages' size with an arrow in it, named [name] and tagged by its [key]. One that
 * can no longer be pressed, at the row's end, would drop the focus it has: [fallback] is asked to take it.
 */
@Composable
private fun PageStep(
    icon: ImageVector,
    name: String,
    key: String,
    enabled: Boolean,
    look: PaginationLook,
    focus: FocusRequester?,
    fallback: FocusRequester,
    onClick: () -> Unit
) {
    val active = enabled && look.enabled
    val source = remember { MutableInteractionSource() }
    val own = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    if (!enabled && focused && look.enabled) SideEffect { fallback.requestFocus() }
    val ink = look.paint.control(active)
    Box(
        modifier = Modifier
            .pantrixTestTag(rememberPartTestTag(look.tag, look.tagKey, part = "Step", key = key))
            .minTouchTarget(look.room.touch)
            .size(look.style.itemSize)
            .focusRequester(focus ?: own)
            .onFocusChanged { focused = it.isFocused }
            // Before the clip, which would cut off the ring drawn outside the item.
            .focusRing(source, look.shape, look.paint.ring, PantrixTheme.platform.focusRingWidth)
            .clip(look.shape)
            .thenIf(active) { underAPointer(source, ink) }
            .clickable(
                interactionSource = source,
                indication = if (active) pantrixPressIndicationWithColor(ink) else null,
                // As a page's number: in a row that stops being pressed, the button that has the focus keeps it.
                enabled = active || (focused && !look.enabled),
                role = Role.Button,
                onClick = { if (active) onClick() }
            )
            .semantics {
                contentDescription = name
                if (!active) disabled()
            },
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(imageVector = icon, contentDescription = null, size = look.iconSize, tint = ink)
    }
}

/** The pages folded away between the ones shown: a mark that is not pressed, and says nothing to a screen reader. */
@Composable
private fun Gap(look: PaginationLook) {
    // In the room of an item, though nothing in it is pressed: the row is then as wide with one gap as with two.
    val room = Modifier.minTouchTarget(look.room.touch).size(look.style.itemSize)
    Box(modifier = room, contentAlignment = Alignment.Center) {
        PantrixIcon(
            imageVector = PantrixIcons.MoreHorizontal,
            contentDescription = null,
            size = look.iconSize,
            tint = look.paint.control(look.enabled)
        )
    }
}

/**
 * What asking for a page does: it is reported, with what asked for it, and given to the app. It is made anew with
 * the row, so it reports to who listens now and calls what the caller asks for now.
 */
@Composable
private fun reported(
    onPageChange: (Int) -> Unit,
    tag: String?
): (page: Int, via: String) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return { page, via ->
        analytics.track(
            PantrixUiEvent(
                component = "Pagination",
                action = "select",
                testTag = tag,
                screen = screen,
                props = mapOf("page" to page.toString(), "via" to via)
            )
        )
        onPageChange(page)
    }
}

/** How much larger than half an item the icon in it is: a 32dp item has a 20dp icon. */
private val ICON_OVER_HALF = 4.dp

/** How many texts' measures are kept from one pass of the row to the next: its numbers and its words. */
private const val MEASURED_TEXTS = 16

/** The buttons of a row that goes to its two ends as well: first, previous, next and last. */
private const val FOUR_BUTTONS = 4

/** Half way down the row: where a row drawn smaller is drawn from. */
private const val MIDDLE = 0.5f

/** What the two gaps of a row are known by among its pages, whose numbers start at one. */
private const val GAP_BEFORE = -1
private const val GAP_AFTER = -2

/** What asked for a page, as it is reported: the keys of the buttons are their tags' too. */
private const val FIRST = "first"
private const val PREVIOUS = "previous"
private const val NEXT = "next"
private const val LAST = "last"
private const val VIA_PAGE = "page"
