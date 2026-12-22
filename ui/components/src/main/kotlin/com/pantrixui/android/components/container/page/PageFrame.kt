package com.pantrixui.android.components.container.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.container.common.Scoped
import com.pantrixui.android.components.container.common.ScreenShown
import com.pantrixui.android.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.android.components.container.topbar.PantrixBackButton
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.container.topbar.PantrixTopBarState
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.components.container.topbar.rememberPantrixTopBarState
import com.pantrixui.android.components.container.topbar.topBarScroll
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.menu.Hairline
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** The component's name, in its tags and its events. */
internal const val PAGE_COMPONENT = "PageScaffold"

/**
 * What a page is given, as its caller wrote it: the same for a page that scrolls and for one that is a list. The
 * parameters of [PantrixPageScaffold] say what each is.
 */
@Suppress("LongParameterList") // One field for each parameter the page's public functions were given.
internal class PageParts(
    val title: String,
    val subtitle: String?,
    val onBack: (() -> Unit)?,
    val actions: List<PageAction>,
    val onAction: (String) -> Unit,
    val trailing: (@Composable RowScope.() -> Unit)?,
    val header: (@Composable () -> Unit)?,
    val stickyHeader: (@Composable () -> Unit)?,
    val titlePlacement: PageTitlePlacement,
    val largeTitle: Boolean,
    val width: PageWidth,
    val padding: PaddingValues,
    val style: PageScaffoldStyle?,
    val titleStyle: TextStyle?,
    val subtitleStyle: TextStyle?,
    val overline: (@Composable () -> Unit)?,
    val heading: (@Composable () -> Unit)?,
    val colors: PageScaffoldColors?,
    val tagKey: String?
)

/**
 * The room a page's body has, as the frame works it out from the scaffold's padding, the page's style and where its
 * title is: what both pages lay their bodies out by.
 *
 * @property sideStart the scaffold's padding at the start alone, without the page's margin.
 * @property sideEnd the scaffold's padding at the end alone.
 * @property margin the room at the page's sides, inside the scaffold's padding.
 * @property top the room above the body: the page's room above, and the status bar's where there is no bar.
 * @property bottom the room below the body: the page's room below, and the scaffold's padding along the bottom.
 * @property foot the scaffold's padding along the bottom alone: what a bar there covers.
 * @property gap the room between the heading, the header and the content.
 * @property widest how wide the body's column runs at most where [width] bounds it: the style's, or the theme's.
 * @property barScroll what hands the body's scroll to a bar with a large title, or nothing.
 * @property heading the page's own heading with its overline, where its title is in the content; the overline alone,
 *   which leads the content, where the title is in the bar; or null.
 * @property header the app's header that scrolls, or null.
 * @property head the ground of the heading and the header where they stand still over the content, or unspecified for
 *   the page's.
 */
@Suppress("LongParameterList") // One field for each part of the room, which both pages read it by.
internal class PageRoom(
    val sideStart: Dp,
    val sideEnd: Dp,
    val margin: Dp,
    val top: Dp,
    val bottom: Dp,
    val foot: Dp,
    val gap: Dp,
    val width: PageWidth,
    val widest: Dp,
    val barScroll: Modifier,
    val heading: (@Composable () -> Unit)?,
    val header: (@Composable () -> Unit)?,
    val head: Color
) {
    /** The room at the start of what the body holds: the scaffold's and the page's. */
    val start: Dp get() = sideStart + margin

    /** The room at the end of what the body holds. */
    val end: Dp get() = sideEnd + margin
}

/**
 * A page: its bar, or a heading in its content; its sticky header; its [body]. The frame reports the page shown, and
 * puts the app's slots inside the page's [TestScope].
 *
 * @param parts what the page was given.
 * @param scrolled whether the body is scrolled from its top: a line then parts the bar, or the sticky header, from
 *   what goes under it.
 * @param modifier the page's modifier.
 * @param body the page's scrolling part, laid out in the [PageRoom] it is given, inside the page's [TestScope].
 */
@Composable
internal fun PageFrame(
    parts: PageParts,
    scrolled: Boolean,
    modifier: Modifier,
    body: @Composable ColumnScope.(PageRoom) -> Unit
) {
    requireOneKeyEach(parts.actions)
    val tag = rememberPantrixTestTag(PAGE_COMPONENT, tagKey = parts.tagKey)
    val outer = LocalTestScope.current
    ScreenShown(PAGE_COMPONENT, tagKey = parts.tagKey, tag = tag, outer = outer)
    val resolved = PantrixTheme.style(PageScaffoldStyle, parts.style)
    val margin = resolved.horizontalPadding.takeOrElse { PantrixTheme.layout.margin }
    val widest = resolved.maxContentWidth.takeOrElse { PantrixTheme.layout.maxContentWidth }
    val breakpoints = PantrixTheme.window.breakpoints
    // The page decides by its own width, not the window's, as a scaffold does: a page in a part of a window lays its
    // title and its actions out for the room it has.
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthClass = breakpoints.widthClassOf(maxWidth)
        val inContent = when (parts.titlePlacement) {
            PageTitlePlacement.Bar -> false
            PageTitlePlacement.Adaptive -> widthClass >= WindowWidthClass.Expanded
            PageTitlePlacement.Content -> true
        }
        val barState = if (parts.largeTitle && !inContent) rememberPantrixTopBarState() else null
        val sticky = parts.stickyHeader
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PantrixTheme.colors.background)
                .pantrixTestTag(tag)
                .checkName(PAGE_COMPONENT, parts.title)
                .semantics { paneTitle = parts.title }
        ) {
            // The page keeps clear of the scaffold's padding itself: what it holds keeps clear of none of it again.
            CompositionLocalProvider(LocalPantrixScaffoldPadding provides NoPadding) {
                if (!inContent) {
                    val compact = widthClass == WindowWidthClass.Compact
                    PageBar(parts, resolved, margin, barState, scrolled = scrolled && sticky == null, compact, tag)
                }
                if (sticky != null) StickyHeader(parts, sticky, margin, widest, onTheBar = !inContent, scrolled)
                // Where the title is in the bar, the overline leads the content, in the page's scope as the body is.
                val heading: (@Composable () -> Unit)? = if (inContent) {
                    { CompositionLocalProvider(LocalTestScope provides outer) { PageHeading(parts, resolved, tag) } }
                } else {
                    parts.overline
                }
                val pinned = !inContent || sticky != null
                val room = roomOf(parts, resolved, margin, widest, pinned, barState, heading)
                Scoped(parts.tagKey) { body(room) }
            }
        }
    }
}

/**
 * The header that stays at the top of the page: on the bar's surface under the bar, or on the page's ground where
 * there is no bar, and then clear of the status bar itself. A line parts it from what is scrolled under it.
 */
@Composable
private fun StickyHeader(
    parts: PageParts,
    sticky: @Composable () -> Unit,
    margin: Dp,
    widest: Dp,
    onTheBar: Boolean,
    scrolled: Boolean
) {
    val direction = LocalLayoutDirection.current
    // The sticky header stands on the theme's own ground: its line is the theme's divider.
    val line = if (scrolled) PantrixTheme.colors.divider else Color.Transparent
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (onTheBar) PantrixTheme.colors.surface else parts.colors?.head.orPage())
            .lineAlongTheBottom(line)
            .padding(
                start = parts.padding.calculateStartPadding(direction) + margin,
                top = if (onTheBar) 0.dp else parts.padding.calculateTopPadding(),
                end = parts.padding.calculateEndPadding(direction) + margin
            )
    ) {
        Box(Modifier.pageWidth(parts.width, widest)) { Scoped(parts.tagKey) { sticky() } }
    }
}

/**
 * The room the page's body has: the scaffold's padding at its sides and along its bottom, the page's margin and its
 * style's rooms, and the status bar's where nothing is [pinned] above the body to keep clear of it.
 */
@Composable
private fun roomOf(
    parts: PageParts,
    resolved: PageScaffoldStyle,
    margin: Dp,
    widest: Dp,
    pinned: Boolean,
    barState: PantrixTopBarState?,
    heading: (@Composable () -> Unit)?
): PageRoom {
    val direction = LocalLayoutDirection.current
    val foot = parts.padding.calculateBottomPadding()
    return PageRoom(
        sideStart = parts.padding.calculateStartPadding(direction),
        sideEnd = parts.padding.calculateEndPadding(direction),
        margin = margin,
        top = resolved.verticalPadding + if (pinned) 0.dp else parts.padding.calculateTopPadding(),
        bottom = resolved.verticalPadding + foot,
        foot = foot,
        gap = resolved.sectionGap,
        width = parts.width,
        widest = widest,
        barScroll = if (barState != null) Modifier.topBarScroll(barState) else Modifier,
        heading = heading,
        header = parts.header,
        head = parts.colors?.head ?: Color.Unspecified
    )
}

/** The page's bar: its title and subtitle, a back button where there is somewhere to go back to, its actions. */
@Composable
private fun PageBar(
    parts: PageParts,
    resolved: PageScaffoldStyle,
    margin: Dp,
    state: PantrixTopBarState?,
    scrolled: Boolean,
    compact: Boolean,
    pageTag: String?
) {
    val direction = LocalLayoutDirection.current
    val back = parts.onBack
    val hasActions = parts.actions.isNotEmpty() || parts.trailing != null
    PantrixTopBar(
        title = parts.title,
        subtitle = parts.subtitle,
        navigationIcon = back?.let { onBack ->
            { PantrixBackButton(onClick = onBack, tagKey = parts.tagKey?.let { derivedTagKey(it, "back") }) }
        },
        actions = if (hasActions) {
            {
                PageActionRow(
                    actions = parts.actions,
                    onAction = parts.onAction,
                    form = if (compact) ActionForm.Icon else ActionForm.Labelled,
                    heading = false,
                    trailing = parts.trailing?.let { row -> { Scoped(parts.tagKey) { Row(content = row) } } },
                    gap = resolved.actionGap,
                    pageTag = pageTag,
                    pageKey = parts.tagKey
                )
            }
        } else {
            null
        },
        scrolled = scrolled,
        state = state,
        // The bar's title starts where the page's content does.
        style = TopBarStyle(titleInset = margin).merge(resolved.topBar),
        insets = PaddingValues(
            start = parts.padding.calculateStartPadding(direction),
            top = parts.padding.calculateTopPadding(),
            end = parts.padding.calculateEndPadding(direction)
        ),
        tagKey = parts.tagKey
    )
}

/**
 * The page's title in its content, where [PageTitlePlacement.Adaptive] puts it in a wide page and
 * [PageTitlePlacement.Content] at every width: in a large type, the overline over it and the subtitle under it, a back
 * button before it and the actions after it as buttons with their labels. The overline is the app's, and stands in
 * the page's scope.
 */
@Composable
private fun PageHeading(
    parts: PageParts,
    resolved: PageScaffoldStyle,
    pageTag: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(resolved.actionGap)
    ) {
        parts.onBack?.let { onBack ->
            PantrixBackButton(onClick = onBack, tagKey = parts.tagKey?.let { derivedTagKey(it, "back") })
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(resolved.headingGap.takeOrElse { 0.dp })
        ) {
            parts.overline?.let { overline -> Scoped(parts.tagKey) { overline() } }
            // A heading of the page's own takes the place of the title and the subtitle, in the page's scope as the
            // overline is.
            val heading = parts.heading
            if (heading != null) {
                Scoped(parts.tagKey) { heading() }
                return@Column
            }
            PantrixText(
                text = parts.title,
                style = parts.titleStyle ?: PantrixTheme.typography.headline,
                role = TextRole.Heading(level = 1)
            )
            parts.subtitle?.let { subtitle ->
                PantrixText(
                    text = subtitle,
                    modifier = Modifier.widthIn(max = resolved.subtitleMaxWidth.takeOrElse { Dp.Infinity }),
                    style = parts.subtitleStyle ?: PantrixTheme.typography.body,
                    // The theme's secondary text, unless the type the app gives the line has a colour of its own.
                    color = parts.subtitleStyle?.color?.takeOrElse { PantrixTheme.colors.textSecondary }
                        ?: PantrixTheme.colors.textSecondary
                )
            }
        }
        if (parts.actions.isNotEmpty() || parts.trailing != null) {
            PageActionRow(
                actions = parts.actions,
                onAction = parts.onAction,
                form = ActionForm.Labelled,
                heading = true,
                trailing = parts.trailing?.let { row -> { Scoped(parts.tagKey) { Row(content = row) } } },
                gap = resolved.actionGap,
                pageTag = pageTag,
                pageKey = parts.tagKey,
                modifier = Modifier.align(resolved.headingActionsAlignment ?: Alignment.CenterVertically)
            )
        }
    }
}

/** As wide as [width] says: at most [widest] from the start or in the middle, or the whole room. */
internal fun Modifier.pageWidth(width: PageWidth, widest: Dp): Modifier = when (width) {
    PageWidth.Content -> atMost(widest, Alignment.Start).fillMaxWidth()
    PageWidth.Full -> fillMaxWidth()
    PageWidth.Centered -> atMost(widest, Alignment.CenterHorizontally).fillMaxWidth()
}

/**
 * Measures the content no wider than [widest], and lays it by [alignment] in the room it takes, as the foundation's
 * `maxContentWidth` does with the theme's width; an unbounded room, or [widest] unspecified or infinite, measures it
 * as it is.
 */
private fun Modifier.atMost(widest: Dp, alignment: Alignment.Horizontal): Modifier = layout { measurable, constraints ->
    val bound = if (widest.isSpecified && widest != Dp.Infinity) widest.roundToPx() else Constraints.Infinity
    if (!constraints.hasBoundedWidth || bound >= constraints.maxWidth) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    } else {
        val bounded = constraints.copy(minWidth = minOf(constraints.minWidth, bound), maxWidth = bound)
        val placeable = measurable.measure(bounded)
        layout(constraints.maxWidth, placeable.height) {
            placeable.place(alignment.align(placeable.width, constraints.maxWidth, layoutDirection), 0)
        }
    }
}

/** What a page's content scrolled by itself tells it: how far from its top it has gone, as its scroll went. */
internal class ScrollFromTheTop : NestedScrollConnection {
    private var gone by mutableFloatStateOf(0f)

    /** Whether the content has gone from its top. */
    val scrolled: Boolean get() = gone > 0f

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ): Offset {
        gone = (gone - consumed.y).coerceAtLeast(0f)
        return Offset.Zero
    }
}

/**
 * What a page hands what it holds of the scaffold's padding, none, since the page keeps clear of it itself; and the
 * room a page that scrolls hands its content to keep.
 */
internal val NoPadding = PaddingValues(0.dp)

/**
 * A hairline along the bottom edge, over what is drawn here and inside its height: what is under it does not move as
 * the line comes and goes.
 */
private fun Modifier.lineAlongTheBottom(color: Color): Modifier = drawWithContent {
    drawContent()
    val stroke = Hairline.toPx()
    drawRect(color = color, topLeft = Offset(x = 0f, y = size.height - stroke), size = Size(size.width, stroke))
}

/** The ground of what stands still at the top of a page with no bar: [this] where it is set, the page's otherwise. */
@Composable
@ReadOnlyComposable
private fun Color?.orPage(): Color {
    val page = PantrixTheme.colors.background
    return this?.takeOrElse { page } ?: page
}
