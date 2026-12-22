package com.pantrixui.android.components.container.page

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isFinite
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixComponentPart
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.common.scrollAboveTheKeyboard
import com.pantrixui.android.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.android.foundation.a11y.scrollPadding

/**
 * A screen inside an app's shell: its title and what it can do at its top, and under them what it shows, kept clear
 * of the shell's bars, of the keyboard and of the window's edges. An app lays its shell out once with a
 * `PantrixScaffold`, its navigation along the bottom of a narrow window and down the side of a wide one, and each of
 * its screens with this.
 *
 * - **The bar.** The page draws its own `PantrixTopBar`, the scaffold none: as one page slides over another, the
 *   title goes with its page. The bar has the page's [title] and [subtitle], a back button where [onBack] is given,
 *   and the [actions]. Its title starts where the content does, at the page's margin. Where the content is scrolled
 *   under it the bar draws a line along its bottom edge.
 * - **The title in a wide page.** With [PageTitlePlacement.Adaptive], from Expanded on, the page has no bar: its title
 *   is a heading at the top of its content, in a large type, the subtitle under it and the actions after it as
 *   buttons with their labels, and it scrolls with the content. Narrower, it is in the bar. The page goes by its own
 *   width, not the window's, as a scaffold does: a page in a part of a window lays itself out for the room it has.
 *   With [PageTitlePlacement.Content] the title is that heading at every width, and the page has no bar at all: a
 *   page inside a shell that draws its own bar.
 * - **A large title.** With [largeTitle], the bar's title stands under it in a large type, and goes up into the bar
 *   as the content scrolls.
 * - **Overline.** [overline] stands over the title where the title is a heading in the page's content, as far from it
 *   as the subtitle under it, the style's `headingGap`: the way back to where the page was opened, a breadcrumb, or
 *   what the page belongs to. Where the title is in the bar, it leads the content, over the header. It scrolls with
 *   the page.
 * - **A heading of the page's own.** [heading] stands in the place of the title and the subtitle where the title is a
 *   heading in the page's content: what a page writes about itself in more than words, such as a project's mark
 *   before its name, its status beside it and lines of its details under it. The overline stays over it, the back
 *   button before it and the actions after it. [title] still names the page, for TalkBack and the event; the heading
 *   marks its own title as the page's heading, with `TextRole.Heading`. Where the title is in the bar, the bar writes
 *   [title] and the heading is not drawn.
 * - **A head of its own ground.** [colors]' `head` is the ground of what stands still at the top of a page with no bar,
 *   from the page's edge to its edge: the heading and the header over content that scrolls itself, with
 *   [PageScroll.None], and a sticky header. A page's ground otherwise.
 * - **Header.** [header] stands under the title and over the content, and scrolls with them: a line of what the page
 *   is for, a notice. [stickyHeader] stands under the bar and stays there: tabs, a search, filters. The line of a
 *   scrolled page is then under the sticky header.
 * - **Actions.** [actions] are laid out by the room: in a wide page each a button with its label, the primary one
 *   filled; in a Compact one each its icon, its label in a tooltip and for TalkBack. What there is no room for, and
 *   in a Compact page what has no icon, is in a menu behind a "…" button, in the order given. [onAction] is told the
 *   key of the one pressed. [trailing] stands after them all the time: the app's own buttons, an account.
 * - **Scroll.** With [PageScroll.Page] the heading, its overline, the header and the content scroll together. With
 *   [PageScroll.None] the content fills the room under the bar and scrolls itself, a table or a map, and is given the
 *   room to keep as `contentPadding`; the bar's line and a large title follow its scroll. A list's page is a
 *   [PantrixLazyPageScaffold].
 * - **Width.** With [PageWidth.Full], the default, what the page shows takes the page's width, in a wide window too.
 *   With [PageWidth.Content] it is no wider than the theme's content width, `PantrixTheme.layout.maxContentWidth`,
 *   and stands at the start, under the title: a page that is read. With [PageWidth.Centered] it is as wide, in the
 *   middle of the page with its heading: a start screen. A page whose design draws a column of its own width, as a
 *   form's, gives it as the style's `maxContentWidth`, in place of the theme's.
 * - **Room.** The page keeps clear of what [padding] says, the enclosing `PantrixScaffold`'s by default: its bars
 *   and the window's insets, the bar's room at the top and a bar's along the bottom. At its sides it keeps the
 *   theme's page margin, which grows with the window's class, and above and below its content the style's room. What
 *   it holds is handed none of the scaffold's padding: a page inside it keeps clear of none of it again.
 * - **Keyboard and focus.** The page ends above the keyboard, and a field that takes the focus near the bottom is
 *   brought up into view over a bar along the bottom, not behind it. The page does not jump as the keyboard shows.
 * - **TalkBack.** The title is the page's heading, and the page's name, which TalkBack says as it comes into view.
 * - **Reported shown.** A page with a [tagKey] reports a `show` event to the theme's analytics each time it comes
 *   into the composition: an app counts its screens' views by it. An activity built anew, as on a turn of the
 *   device, comes into the composition again. The title is never in the event.
 * - **Automation.** The page is tagged `PageScaffold_<tagKey>`, its bar `TopBar_<tagKey>`, an action
 *   `PageScaffold_<tagKey>.Action_<key>` and the "…" button `PageScaffold_<tagKey>.More_actions`, whose menu is
 *   `Menu_<tagKey>_actions`. What the app puts in the page, its overline, its header, its sticky header, its content
 *   and [trailing], stands in `TestScope(tagKey)`: a button tagged `save` there is `orders.Button_save`, and an event
 *   it reports is on the screen `orders`. While one page gives way to another, and while a back gesture is held,
 *   the two pages stand together: a button both show, as one in every page's [trailing], is tagged twice unless
 *   each page has a [tagKey] of its own.
 * - **Reading direction.** The page is laid out from the start: on the right where the language is read from right
 *   to left.
 *
 * The page takes the room it is given, which is to be bounded both ways: a scaffold's content, or
 * `Modifier.fillMaxSize()`.
 *
 * @param title what the page is called: in its bar or its heading, and its name for TalkBack.
 * @param modifier the page's modifier.
 * @param subtitle a line under the title, a count or a state, or null for none.
 * @param onBack where the page goes back to, as its bar's back button; null where there is nowhere to go back to.
 *   The system's back, a gesture or a key, is the app's navigation's to hear.
 * @param actions what the page can do, the most used first: laid out by the room, the rest in a menu. Each has a key
 *   of its own among them.
 * @param onAction told the key of the action pressed.
 * @param trailing what stands after the actions all the time, in a row: the app's own buttons.
 * @param header what stands under the title and over the content, and scrolls with them.
 * @param stickyHeader what stands under the bar and stays there as the page scrolls.
 * @param titlePlacement whether the title is in the bar at every width, in the content of a wide page, or in the
 *   content at every width.
 * @param largeTitle whether the bar's title stands in a large type under it, and goes up into it as the page scrolls.
 * @param width how wide what the page shows is: the page's, or the content width at the start or in the middle,
 *   the style's `maxContentWidth` where it sets one and the theme's otherwise.
 * @param scroll whether the page scrolls, or its content scrolls itself.
 * @param padding what the page keeps clear of at its edges: the enclosing scaffold's padding by default.
 * @param style the page's geometry, over the theme's.
 * @param titleStyle the type of the title where it is a heading in the page's content, or null for the theme's
 *   headline: a start screen's large title. The bar's title keeps the bar's type.
 * @param subtitleStyle the type of the line under that heading, or null for the theme's body. The line is in the
 *   theme's secondary text unless this sets a colour of its own.
 * @param overline what stands over the title where it is a heading in the page's content, and leads the content where
 *   the title is in the bar: the way back to where the page was opened, as a breadcrumb.
 * @param heading what stands in the place of the title and the subtitle where the title is a heading in the page's
 *   content, or null for them: a heading the page draws itself. It is not drawn where the title is in the bar.
 * @param colors the page's own colours, or null for the theme's: the ground of a head that stands still.
 * @param tagKey the page's automation key, the same in every language: what the page and its parts are tagged by,
 *   the [TestScope][com.pantrixui.android.foundation.testing.TestScope] of what it holds, and the page its `show`
 *   event is of.
 * @param content what the page shows, in a column; with [PageScroll.None] it is given the room to keep as
 *   [PageScaffoldScope.contentPadding].
 */
@PantrixComponent(
    name = "PageScaffold",
    category = "container",
    description = "A screen inside the app's shell: its title and actions at the top, a header, and its content " +
        "kept clear of the bars and the keyboard, as wide as reads well.",
    keywords = ["screen", "page layout", "page header", "app bar", "toolbar", "screen frame"]
)
@PantrixExample(
    title = "A page of the app's admin",
    code = """
PantrixPageScaffold(
    title = stringResource(R.string.orders),
    subtitle = stringResource(R.string.orders_open, openCount),
    actions = listOf(
        PageAction(key = "new", label = stringResource(R.string.new_order), icon = PantrixIcons.Plus, primary = true),
        PageAction(key = "export", label = stringResource(R.string.export), icon = PantrixIcons.Download)
    ),
    onAction = { key -> if (key == "new") onNewOrder() else onExport() },
    titlePlacement = PageTitlePlacement.Adaptive,
    tagKey = "orders"
) {
    OrdersSummary(orders)
}
"""
)
@PantrixExample(
    title = "Tabs that stay under the bar, and a table that scrolls itself",
    code = """
PantrixPageScaffold(
    title = stringResource(R.string.products),
    onBack = onBack,
    stickyHeader = { ProductTabs(tab, onTabChange = { tab = it }) },
    scroll = PageScroll.None,
    tagKey = "products"
) {
    ProductsTable(products, contentPadding = contentPadding)
}
"""
)
@PantrixExample(
    title = "A form opened from a list, with the way back over its title",
    code = """
PantrixPageScaffold(
    title = stringResource(R.string.new_order),
    titlePlacement = PageTitlePlacement.Content,
    width = PageWidth.Centered,
    overline = {
        PantrixBreadcrumb(
            items = listOf(
                BreadcrumbItem(key = "orders", label = stringResource(R.string.orders)),
                BreadcrumbItem(key = "new", label = stringResource(R.string.new_order))
            ),
            onSelect = { onBack() },
            style = BreadcrumbStyle(minHeight = 20.dp, separator = BreadcrumbSeparator.Slash),
            tagKey = "trail"
        )
    },
    tagKey = "new_order"
) {
    OrderForm(form)
}
"""
)
@Composable
public fun PantrixPageScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<PageAction> = emptyList(),
    onAction: (key: String) -> Unit = {},
    trailing: (@Composable RowScope.() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    stickyHeader: (@Composable () -> Unit)? = null,
    titlePlacement: PageTitlePlacement = PageTitlePlacement.Bar,
    largeTitle: Boolean = false,
    width: PageWidth = PageWidth.Full,
    scroll: PageScroll = PageScroll.Page,
    padding: PaddingValues = LocalPantrixScaffoldPadding.current,
    style: PageScaffoldStyle? = null,
    titleStyle: TextStyle? = null,
    subtitleStyle: TextStyle? = null,
    overline: (@Composable () -> Unit)? = null,
    heading: (@Composable () -> Unit)? = null,
    colors: PageScaffoldColors? = null,
    tagKey: String? = null,
    content: @Composable PageScaffoldScope.() -> Unit
) {
    val parts = PageParts(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        actions = actions,
        onAction = onAction,
        trailing = trailing,
        header = header,
        stickyHeader = stickyHeader,
        titlePlacement = titlePlacement,
        largeTitle = largeTitle,
        width = width,
        padding = padding,
        style = style,
        titleStyle = titleStyle,
        subtitleStyle = subtitleStyle,
        overline = overline,
        heading = heading,
        colors = colors,
        tagKey = tagKey
    )
    when (scroll) {
        PageScroll.Page -> {
            val state = rememberScrollState()
            PageFrame(parts, scrolled = state.canScrollBackward, modifier = modifier) { room ->
                ScrollingBody(room, state, content)
            }
        }

        PageScroll.None -> {
            val scrolled = remember { ScrollFromTheTop() }
            PageFrame(parts, scrolled = scrolled.scrolled, modifier = modifier) { room ->
                StillBody(room, scrolled, content)
            }
        }
    }
}

/**
 * A [PantrixPageScaffold] whose content is a list: its rows are composed as they come into view, and its heading and
 * its header are the list's first rows, which scroll with it. Everything else is the page's: the bar, the actions,
 * the sticky header, the room it keeps, the keyboard, the event and the tags. A row that takes the focus is shown
 * above a bar along the bottom where it says the list's room, [LazyPageScope.contentPadding], with
 * `Modifier.scrollPadding`: the page's own rows do.
 *
 * @param title what the page is called: in its bar or its heading, and its name for TalkBack.
 * @param modifier the page's modifier.
 * @param subtitle a line under the title, a count or a state, or null for none.
 * @param onBack where the page goes back to, as its bar's back button; null where there is nowhere to go back to.
 * @param actions what the page can do, the most used first: laid out by the room, the rest in a menu.
 * @param onAction told the key of the action pressed.
 * @param trailing what stands after the actions all the time, in a row: the app's own buttons.
 * @param header what stands under the title as the list's first row, and scrolls with it.
 * @param stickyHeader what stands under the bar and stays there as the list scrolls.
 * @param titlePlacement whether the title is in the bar at every width, in the content of a wide page, or in the
 *   content at every width.
 * @param largeTitle whether the bar's title stands in a large type under it, and goes up into it as the list scrolls.
 * @param width how wide the rows are: the page's, or the content width, from the start or in the middle, the style's
 *   `maxContentWidth` where it sets one and the theme's otherwise. The list scrolls across the page's whole width
 *   either way.
 * @param state the list's scroll: kept with `rememberLazyListState`, and read for where the list is.
 * @param verticalArrangement how the rows stand along the list: one under another by default.
 * @param padding what the page keeps clear of at its edges: the enclosing scaffold's padding by default.
 * @param style the page's geometry, over the theme's.
 * @param titleStyle the type of the title where it is a heading in the page's content, or null for the theme's
 *   headline: a start screen's large title. The bar's title keeps the bar's type.
 * @param subtitleStyle the type of the line under that heading, or null for the theme's body. The line is in the
 *   theme's secondary text unless this sets a colour of its own.
 * @param overline what stands over the title where it is a heading in the list, and is the list's first row where the
 *   title is in the bar.
 * @param heading what stands in the place of the title and the subtitle where the title is a heading in the list, or
 *   null for them, as [PantrixPageScaffold]'s.
 * @param colors the page's own colours, or null for the theme's, as [PantrixPageScaffold]'s.
 * @param tagKey the page's automation key, as [PantrixPageScaffold]'s.
 * @param content the list's rows, as a `LazyColumn`'s, given the room the list keeps at its ends: each row says it
 *   with `Modifier.scrollPadding`, read before the rows ([LazyPageScope.contentPadding]).
 */
@PantrixComponentPart(of = "PageScaffold")
@Composable
public fun PantrixLazyPageScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<PageAction> = emptyList(),
    onAction: (key: String) -> Unit = {},
    trailing: (@Composable RowScope.() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    stickyHeader: (@Composable () -> Unit)? = null,
    titlePlacement: PageTitlePlacement = PageTitlePlacement.Bar,
    largeTitle: Boolean = false,
    width: PageWidth = PageWidth.Full,
    state: LazyListState = rememberLazyListState(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    padding: PaddingValues = LocalPantrixScaffoldPadding.current,
    style: PageScaffoldStyle? = null,
    titleStyle: TextStyle? = null,
    subtitleStyle: TextStyle? = null,
    overline: (@Composable () -> Unit)? = null,
    heading: (@Composable () -> Unit)? = null,
    colors: PageScaffoldColors? = null,
    tagKey: String? = null,
    content: LazyPageScope.() -> Unit
) {
    val parts = PageParts(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        actions = actions,
        onAction = onAction,
        trailing = trailing,
        header = header,
        stickyHeader = stickyHeader,
        titlePlacement = titlePlacement,
        largeTitle = largeTitle,
        width = width,
        padding = padding,
        style = style,
        titleStyle = titleStyle,
        subtitleStyle = subtitleStyle,
        overline = overline,
        heading = heading,
        colors = colors,
        tagKey = tagKey
    )
    PageFrame(parts, scrolled = state.canScrollBackward, modifier = modifier) { room ->
        ListBody(room, state, verticalArrangement, content)
    }
}

/**
 * The body of a page that scrolls: its heading, its header and its content in one column. The column ends above the
 * keyboard; at its bottom it keeps the room of a bar along the bottom, under which it scrolls, and a field that takes
 * the focus is brought into view over that bar.
 */
@Composable
private fun ColumnScope.ScrollingBody(
    room: PageRoom,
    state: ScrollState,
    content: @Composable PageScaffoldScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(room.barScroll)
            // The scroll ends above the keyboard. The room along the bottom is inside the scroll, not taken here: a
            // bar along the bottom is behind the keyboard while it is up.
            .scrollAboveTheKeyboard(state, foot = room.foot)
            .padding(start = room.start, top = room.top, end = room.end, bottom = room.bottom)
    ) {
        Column(
            modifier = Modifier.pageWidth(room.width, room.widest),
            verticalArrangement = Arrangement.spacedBy(room.gap)
        ) {
            room.heading?.invoke()
            room.header?.invoke()
            Column {
                val scope = remember(this) { PageScope(this, NoPadding) }
                scope.content()
            }
        }
    }
}

/**
 * The body of a page whose content scrolls itself: its heading and its header stand at the top, and the content
 * fills the rest, given the room it is to keep. What it scrolls is followed for the bar's line and a large title.
 */
@Composable
private fun ColumnScope.StillBody(
    room: PageRoom,
    scrolled: ScrollFromTheTop,
    content: @Composable PageScaffoldScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(room.barScroll)
            .nestedScroll(scrolled)
            .imePadding()
            .padding(start = room.sideStart, end = room.sideEnd)
    ) {
        val above = room.heading != null || room.header != null
        if (above) {
            Column(
                modifier = Modifier
                    .then(if (room.head.isSpecified) Modifier.fillMaxWidth().background(room.head) else Modifier)
                    .padding(start = room.margin, top = room.top, end = room.margin)
                    .pageWidth(room.width, room.widest),
                verticalArrangement = Arrangement.spacedBy(room.gap)
            ) {
                room.heading?.invoke()
                room.header?.invoke()
            }
        }
        val keep = PaddingValues(
            start = room.margin,
            top = if (above) room.gap else room.top,
            end = room.margin,
            bottom = room.bottom
        )
        Column(modifier = Modifier.weight(1f).pageWidth(room.width, room.widest)) {
            val scope = remember(this, keep) { PageScope(this, keep) }
            scope.content()
        }
    }
}

/**
 * The body of a list's page: one list across the page's width, its heading and its header its first rows. The rows
 * are kept to the content's width by the list's own room at the end, so that the list scrolls wherever the finger is.
 * Each row says that room with `Modifier.scrollPadding`, between it and the list that scrolls it: on the list itself
 * it would stand outside the list's scroll, and a row that takes the focus would stay behind a bar along the bottom.
 */
@Composable
private fun ColumnScope.ListBody(
    room: PageRoom,
    state: LazyListState,
    verticalArrangement: Arrangement.Vertical,
    content: LazyPageScope.() -> Unit
) {
    val widest = room.widest
    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val past = if (room.width != PageWidth.Full && widest.isSpecified && widest.isFinite) {
            (maxWidth - room.start - room.end - widest).coerceAtLeast(0.dp)
        } else {
            0.dp
        }
        // A centred list keeps half of what is past its width at each side; one at the start keeps it all at the end.
        val before = if (room.width == PageWidth.Centered) past / 2 else 0.dp
        val kept = PaddingValues(
            start = room.start + before,
            top = room.top,
            end = room.end + past - before,
            bottom = room.bottom
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().then(room.barScroll).imePadding(),
            state = state,
            contentPadding = kept,
            verticalArrangement = verticalArrangement
        ) {
            val shown = Modifier.scrollPadding(kept)
            room.heading?.let { heading ->
                item(key = HEADING_ROW, contentType = HEADING_ROW) {
                    Box(modifier = shown.padding(bottom = room.gap)) { heading() }
                }
            }
            room.header?.let { header ->
                item(key = HEADER_ROW, contentType = HEADER_ROW) {
                    Box(modifier = shown.padding(bottom = room.gap)) { header() }
                }
            }
            ListPageScope(this, kept).content()
        }
    }
}

/** What a list's page's content is given: the list it adds its rows to, and the room the list keeps at its ends. */
private class ListPageScope(
    list: LazyListScope,
    override val contentPadding: PaddingValues
) : LazyPageScope,
    LazyListScope by list

/** What a page's content is given: the column it is in, and the room it keeps. */
private class PageScope(
    column: ColumnScope,
    override val contentPadding: PaddingValues
) : PageScaffoldScope,
    ColumnScope by column

/** The keys of a list's page's own rows: the app's rows have keys of their own, or their places. */
private const val HEADING_ROW = "com.pantrixui.page.heading"
private const val HEADER_ROW = "com.pantrixui.page.header"
