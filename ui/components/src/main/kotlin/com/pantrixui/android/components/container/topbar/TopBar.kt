package com.pantrixui.android.components.container.topbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.menu.Hairline
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import kotlin.math.roundToInt

/**
 * The bar at the top of a screen: the screen's title, with a navigation icon before it and actions after it.
 *
 * Where the title stands is the style's ([TopBarStyle.titleAlignment]): at the start, as Android's bars have it, or
 * in the middle of the bar. A title in the middle is in the middle of the bar, whatever is beside it, while it fits
 * there; one too wide for that moves over, away from the wider side. Neither kind runs under the navigation icon or
 * the actions: a title that is too long for the room between them is cut short, and so is the [subtitle] under it.
 * The title is the screen's heading for TalkBack.
 *
 * The bar is as wide as what holds it, and as tall as its style says under the [insets] it keeps clear. It is taller
 * only where what it holds needs it, as a title in a larger type does: the title's lines keep a little clear of its
 * top and its bottom.
 *
 * ```
 * val list = rememberLazyListState()
 * PantrixScaffold(
 *     topBar = { insets ->
 *         PantrixTopBar(
 *             title = stringResource(R.string.conversation),
 *             navigationIcon = { PantrixBackButton(onClick = onBack, tagKey = "back") },
 *             scrolled = list.canScrollBackward,
 *             insets = insets,
 *             tagKey = "conversation"
 *         )
 *     }
 * ) { padding -> Messages(list, padding) }
 * ```
 *
 * With a [state] the bar has a collapsing title. It starts [TopBarStyle.expandedHeight] tall, with the title in a
 * large type, and the subtitle under it, in a band of their own under the navigation icon and the actions, at the
 * bar's start. As the content under the bar scrolls up the band closes and the bar comes down to
 * [TopBarStyle.height], the title in the row coming in as the one in the band goes. The content hands the bar its
 * scroll with `Modifier.topBarScroll(state)`. TalkBack reads the title in the row, which is there all the time, and
 * never meets the title twice.
 *
 * TalkBack and the Tab key go through the bar in the order it reads: the navigation icon, the title and the subtitle
 * under it, the actions.
 *
 * @param title the screen's name, on one line.
 * @param modifier the bar's modifier.
 * @param subtitle a line under the title in a smaller type, a count or a state, or null for none.
 * @param titleStyle the type the title is set in, in the row: the theme's `title` unless given. A larger one makes
 *   the bar as tall as its line needs. Its colour is the bar's unless the style has one of its own. The large title
 *   of a collapsing bar is set in [expandedTitleStyle], whatever this is.
 * @param subtitleStyle the type the subtitle is set in, in the row and in a collapsing bar's band: the theme's
 *   `footnote` unless given. Its colour is the bar's unless the style has one of its own.
 * @param navigationIcon what stands before the title: a [PantrixBackButton], or a button that opens a drawer. Null
 *   for none, and the title then starts at the bar's own inset.
 * @param actions what stands after the title, in a row: icon buttons for what the screen can do, the most used
 *   first. A button draws in its own colours, the brand's unless it is given others: on a bar with a fill of its
 *   own, give each the colour that reads there.
 * @param scrolled whether a line is drawn along the bar's bottom edge, to part it from what is scrolled under it:
 *   pass whether the content can scroll back, as `listState.canScrollBackward`. The line is inside the bar's height,
 *   and nothing moves as it comes and goes.
 * @param state gives the bar a collapsing title: kept with [rememberPantrixTopBarState], and handed the content's
 *   scroll with `Modifier.topBarScroll`. Null is a bar of one height.
 * @param style this bar's own geometry, which a [PantrixBackButton] in [navigationIcon] draws with too. Only the
 *   fields it sets change.
 * @param colors this bar's own colours, or null for the theme's: its `surface`, with the title in `textPrimary` and
 *   the subtitle in `textSecondary`.
 * @param insets the room the bar keeps clear at its edges, the status bar's and a cutout's, as a `PantrixScaffold`
 *   hands its top bar. The bar's fill runs behind them.
 * @param expandedTitleStyle the type the large title of a collapsing bar is set in, in the band under the row: the
 *   theme's `headline` unless given. The band is as tall as its line needs, and its colour is the bar's unless the
 *   style has one of its own. A bar without a [state] has no such title.
 * @param tagKey the bar's automation key, the same in every language: the bar is tagged `TopBar_<tagKey>`, and the
 *   large title of a collapsing one `TopBar_<tagKey>.Title_large`.
 */
@PantrixComponent(
    name = "TopBar",
    category = "container",
    description = "The bar at the top of a screen: its title, with a navigation icon before it and actions after " +
        "it; the title at the start or in the middle, as its style has it.",
    keywords = ["app bar", "toolbar", "header", "title bar", "action bar", "large title"]
)
@PantrixExample(
    title = "A screen with a back button and an action",
    code = """
val list = rememberLazyListState()
PantrixScaffold(
    topBar = { insets ->
        PantrixTopBar(
            title = stringResource(R.string.conversation),
            navigationIcon = { PantrixBackButton(onClick = onBack, tagKey = "back") },
            actions = {
                PantrixIconButton(
                    imageVector = PantrixIcons.Search,
                    contentDescription = PantrixTheme.strings.search,
                    onClick = onSearch,
                    tagKey = "search"
                )
            },
            scrolled = list.canScrollBackward,
            insets = insets,
            tagKey = "conversation"
        )
    }
) { padding ->
    LazyColumn(state = list, contentPadding = padding) {
        items(messages, key = { it.id }) { MessageRow(it) }
    }
}
"""
)
@PantrixExample(
    title = "A title that collapses as the list scrolls",
    code = """
val topBar = rememberPantrixTopBarState()
val list = rememberLazyListState()
PantrixScaffold(
    topBar = { insets ->
        PantrixTopBar(
            title = stringResource(R.string.inbox),
            navigationIcon = { PantrixBackButton(onClick = onBack, tagKey = "back") },
            scrolled = list.canScrollBackward,
            state = topBar,
            insets = insets,
            tagKey = "inbox"
        )
    }
) { padding ->
    LazyColumn(modifier = Modifier.topBarScroll(topBar), state = list, contentPadding = padding) {
        items(conversations, key = { it.id }) { ConversationRow(it) }
    }
}
"""
)
@PantrixExample(
    title = "A title and a subtitle in types of their own",
    code = """
PantrixTopBar(
    title = stringResource(R.string.projects),
    subtitle = stringResource(R.string.open_projects, open),
    titleStyle = PantrixTheme.typography.callout,
    subtitleStyle = PantrixTheme.typography.caption,
    tagKey = "projects"
)
"""
)
@PantrixExample(
    title = "A title with a subtitle, in the brand's colour",
    code = """
PantrixTopBar(
    title = stringResource(R.string.inbox),
    subtitle = stringResource(R.string.unread, unread),
    colors = TopBarColors(container = PantrixTheme.colors.primary.color),
    tagKey = "inbox"
)
"""
)
@Composable
public fun PantrixTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleStyle: TextStyle = PantrixTheme.typography.title,
    subtitleStyle: TextStyle = PantrixTheme.typography.footnote,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    scrolled: Boolean = false,
    state: PantrixTopBarState? = null,
    style: TopBarStyle? = null,
    colors: TopBarColors? = null,
    insets: PaddingValues = PaddingValues(),
    expandedTitleStyle: TextStyle = PantrixTheme.typography.headline,
    tagKey: String? = null
) {
    val paint = colors.orTheme()
    val lines = titleLines(title, subtitle, titleStyle, subtitleStyle, paint)
    TopBarFrame(
        style = style,
        paint = paint,
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        scrolled = scrolled,
        insets = insets,
        tagKey = tagKey,
        words = {
            listOfNotNull(
                ContrastPair("title on container", paint.title, paint.container, ContrastNeed.Text),
                ContrastPair("subtitle on container", paint.subtitle, paint.container, ContrastNeed.Text)
                    .takeIf { subtitle != null }
            )
        },
        title = { resolved, place ->
            Titles(
                lines = lines,
                centred = resolved.titleAlignment == TopBarTitleAlignment.Center,
                modifier = place.comingInWith(state)
            )
        },
        band = state?.let { collapsing ->
            { resolved, tag, place ->
                TitleBand(
                    lines = lines,
                    titleStyle = expandedTitleStyle,
                    style = resolved,
                    state = collapsing,
                    tag = tag,
                    modifier = place
                )
            }
        }
    )
}

/**
 * The bar with something of the app's own in its title's place: a logo where a screen's name would stand, a search
 * that opens a command palette, a picker of the workspace. It stands where the title does, between the navigation
 * icon and the actions, at the start or in the middle as its style has it, and is cut short where it is wider than
 * the room between them; the bar keeps its height, its insets, its line and its colours.
 *
 * What [title] shows says itself to a screen reader: a logo its description, a search field its name. It is drawn in
 * the bar's title colour where it gives none of its own. A bar with a title of its own has no collapsing band: a
 * large title is words.
 *
 * ```
 * PantrixTopBar(
 *     title = { PantrixImage(painter = painterResource(R.drawable.logo), contentDescription = appName) },
 *     actions = { Notifications() },
 *     tagKey = "home"
 * )
 * ```
 *
 * @param title what stands in the title's place.
 * @param modifier the bar's modifier.
 * @param navigationIcon what stands before the title: a [PantrixBackButton], or a button that opens a drawer. Null
 *   for none, and the title then starts at the bar's own inset.
 * @param actions what stands after the title, in a row: icon buttons for what the screen can do, the most used
 *   first.
 * @param scrolled whether a line is drawn along the bar's bottom edge, to part it from what is under it.
 * @param style this bar's own geometry. Only the fields it sets change.
 * @param colors this bar's own colours, or null for the theme's.
 * @param insets the room the bar keeps clear at its edges, the status bar's and a cutout's.
 * @param tagKey the bar's automation key, the same in every language: the bar is tagged `TopBar_<tagKey>`.
 */
@Composable
public fun PantrixTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    scrolled: Boolean = false,
    style: TopBarStyle? = null,
    colors: TopBarColors? = null,
    insets: PaddingValues = PaddingValues(),
    tagKey: String? = null
) {
    val paint = colors.orTheme()
    TopBarFrame(
        style = style,
        paint = paint,
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        scrolled = scrolled,
        insets = insets,
        tagKey = tagKey,
        words = { emptyList() },
        title = { _, place ->
            Box(modifier = place.padding(vertical = TITLE_ROOM), propagateMinConstraints = false) {
                ProvidePantrixContentColor(paint.title) { title() }
            }
        },
        band = null
    )
}

/**
 * What both bars are: the fill, the line, the insets and the order a screen reader goes in, the navigation icon and
 * the actions, and [title] between them, with [band] under them for a collapsing one. [words] are the pairs of colours
 * the bar writes words in, which its contrast is checked on beside its buttons'.
 */
@Composable
private fun TopBarFrame(
    style: TopBarStyle?,
    paint: TopBarPaint,
    modifier: Modifier,
    navigationIcon: (@Composable () -> Unit)?,
    actions: (@Composable RowScope.() -> Unit)?,
    scrolled: Boolean,
    insets: PaddingValues,
    tagKey: String?,
    words: () -> List<ContrastPair>,
    title: @Composable (resolved: TopBarStyle, place: Modifier) -> Unit,
    band: (@Composable (resolved: TopBarStyle, tag: String?, place: Modifier) -> Unit)?
) {
    val resolved = PantrixTheme.style(TopBarStyle, style)
    val tag = rememberPantrixTestTag("TopBar", tagKey = tagKey)
    Box(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("TopBar") {
                words() + listOfNotNull(
                    ContrastPair("slots on container", paint.slots, paint.container, ContrastNeed.Mark)
                        .takeIf { navigationIcon != null || actions != null }
                )
            }
            .background(paint.container)
            .lineAlongTheBottom(color = if (scrolled) paint.divider else Color.Transparent)
            .padding(insets)
            // The bar is read as one, in its own order, whatever stands around it.
            .semantics { isTraversalGroup = true },
        // A bar that is told to be wider or taller than what it holds lays that out in all of its room.
        propagateMinConstraints = true
    ) {
        ProvidePantrixContentColor(paint.slots) {
            TopBarLayout(
                style = resolved,
                hasNavigationIcon = navigationIcon != null,
                hasActions = actions != null
            ) {
                Box(modifier = Modifier.layoutId(TopBarSlot.Navigation)) {
                    // A back button here draws the icon this bar's own style says, where it has one.
                    CompositionLocalProvider(LocalTopBarCallStyle provides style) { navigationIcon?.invoke() }
                }
                title(resolved, Modifier.layoutId(TopBarSlot.Title))
                Row(modifier = Modifier.layoutId(TopBarSlot.Actions), verticalAlignment = Alignment.CenterVertically) {
                    actions?.invoke(this)
                }
                band?.invoke(
                    resolved,
                    rememberPartTestTag(control = tag, controlKey = tagKey, part = "Title", key = "large"),
                    Modifier.layoutId(TopBarSlot.Band)
                )
            }
        }
    }
}

/**
 * A button that goes back to the screen before, for a [PantrixTopBar]'s navigation icon: an icon button TalkBack
 * calls "Back" in the theme's language.
 *
 * It draws the icon its style says ([TopBarStyle.backIcon]): Android's arrow, unless a style asks for a chevron. Both
 * turn round in a right-to-left layout. In a top bar's `navigationIcon` it takes the style that bar was given.
 *
 * It is a [PantrixIconButton], and on the theme's grounds it is drawn as one: in the brand's colour. On a fill, and
 * in a bar that was given a colour for what it holds, it is drawn in that colour. It is tagged `IconButton_<tagKey>`
 * and reports an `IconButton` `click`.
 *
 * @param onClick called at a press: go back to the screen before.
 * @param modifier the button's modifier.
 * @param enabled whether the button can be pressed.
 * @param tagKey the button's automation key, the same in every language.
 */
@PantrixComponent(
    name = "BackButton",
    category = "container",
    description = "The button that goes back to the screen before, for a top bar's navigation icon: an arrow, or the " +
        "chevron a style asks for, named \"Back\" in the theme's language.",
    keywords = ["back", "navigate up", "up button", "return", "previous screen", "back arrow"]
)
@PantrixExample(
    title = "In a top bar",
    code = """
PantrixTopBar(
    title = stringResource(R.string.settings),
    navigationIcon = { PantrixBackButton(onClick = onBack, tagKey = "back") },
    tagKey = "settings"
)
"""
)
@PantrixExample(
    title = "On the first screen of a flow, where there is nowhere to go back to",
    code = """
PantrixBackButton(onClick = onBack, enabled = step > 0, tagKey = "back")
"""
)
@Composable
public fun PantrixBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tagKey: String? = null
) {
    val icon = when (PantrixTheme.style(TopBarStyle, LocalTopBarCallStyle.current).backIcon) {
        BackButtonIcon.Chevron -> PantrixIcons.ChevronBack
        BackButtonIcon.Arrow, null -> PantrixIcons.ArrowBack
    }
    val around = LocalPantrixContentColor.current
    PantrixIconButton(
        imageVector = icon,
        contentDescription = PantrixTheme.strings.back,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = if (around.isSpecified) {
            ButtonColors(container = Color.Transparent, content = around)
        } else {
            ButtonVariant.Text.colors()
        },
        tagKey = tagKey
    )
}

/**
 * A bar's title and its subtitle, each with the type it is set in in the row and the colour it is drawn in. They
 * are compared by what they hold: lines told the same again are not composed again, and nothing is kept of lines
 * told otherwise.
 */
@Immutable
private data class TitleLines(
    val title: String,
    val subtitle: String?,
    val titleStyle: TextStyle,
    val subtitleStyle: TextStyle,
    val titleColor: Color,
    val subtitleColor: Color
)

/** The two lines as a bar is told them: each in the bar's colour, unless its type has a colour of its own. */
private fun titleLines(
    title: String,
    subtitle: String?,
    titleStyle: TextStyle,
    subtitleStyle: TextStyle,
    paint: TopBarPaint
): TitleLines = TitleLines(
    title = title,
    subtitle = subtitle,
    titleStyle = titleStyle,
    subtitleStyle = subtitleStyle,
    titleColor = titleStyle.color.takeOrElse { paint.title },
    subtitleColor = subtitleStyle.color.takeOrElse { paint.subtitle }
)

/** The title, and the subtitle under it where there is one: each on one line, and in the middle of each other. */
@Composable
private fun Titles(
    lines: TitleLines,
    centred: Boolean,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            // Two lines in a low bar, and one in a large type, would stand on the bar's edges without it.
            .padding(vertical = TITLE_ROOM)
            // The two lines are read one after the other: without it TalkBack goes along the row, and comes to the
            // subtitle after the actions.
            .semantics { isTraversalGroup = true },
        horizontalAlignment = if (centred) Alignment.CenterHorizontally else Alignment.Start
    ) {
        PantrixText(
            text = lines.title,
            style = lines.titleStyle,
            color = lines.titleColor,
            maxLines = 1,
            role = TextRole.Heading(level = 1)
        )
        lines.subtitle?.let { PantrixText(it, style = lines.subtitleStyle, color = lines.subtitleColor, maxLines = 1) }
    }
}

/**
 * The band of a collapsing bar: the title in a large type, and the subtitle under it, at the bar's start. The band is
 * as tall as the style leaves under the row, and as its lines need. It closes as the bar collapses: the lines keep
 * their place over its bottom edge, go up under the row with it, and fade as they go.
 *
 * What TalkBack reads is the title in the row, which is there all the time. The lines here say nothing and are hidden
 * from it, or it would meet the title twice.
 *
 * The large title is set in [titleStyle], whatever type the row's title was given: it is the band's own. The subtitle
 * is the row's, in the type and the colour it has there.
 */
@Composable
private fun TitleBand(
    lines: TitleLines,
    titleStyle: TextStyle,
    style: TopBarStyle,
    state: PantrixTopBarState,
    tag: String?,
    modifier: Modifier
) {
    val color = titleStyle.color.takeOrElse { lines.titleColor }
    Layout(
        content = {
            Column(
                modifier = Modifier
                    .pantrixTestTag(tag)
                    .graphicsLayer { alpha = state.bandTitleAlpha() }
                    .clearAndSetSemantics { hideFromAccessibility() }
            ) {
                PantrixText(text = lines.title, style = titleStyle, color = color, maxLines = 1)
                lines.subtitle?.let {
                    PantrixText(text = it, style = lines.subtitleStyle, color = lines.subtitleColor, maxLines = 1)
                }
            }
        },
        modifier = modifier.clipToBounds()
    ) { measurables, constraints ->
        val inset = titleInsetIn(style)
        val room = Constraints(maxWidth = (constraints.maxWidth - 2 * inset).coerceAtLeast(0))
        val lines = measurables.first().measure(room)
        val least = (style.expandedHeight.roundToPx() - style.height.roundToPx()).coerceAtLeast(0)
        // A style that leaves no room under the row has no band, and its bar is of one height.
        val open = if (least == 0) 0 else maxOf(least, lines.height + 2 * TITLE_ROOM.roundToPx())
        state.collapseRange = open.toFloat()
        val height = (open * (1f - state.collapsedFraction)).roundToInt()
        layout(constraints.maxWidth, height) {
            lines.placeRelative(x = inset, y = height - (open + lines.height) / 2)
        }
    }
}

/** The title in the row comes in as the one in the band goes. A bar of one height has no layer for it. */
private fun Modifier.comingInWith(state: PantrixTopBarState?): Modifier =
    if (state == null) this else graphicsLayer { alpha = state.rowTitleAlpha() }

/**
 * How solid the title in the row is. Whole in a bar that has no band. In one that has, it is not there while the band
 * holds the title, and comes in over the second half of the collapse.
 */
internal fun PantrixTopBarState.rowTitleAlpha(): Float = if (collapseRange == 0f) {
    1f
} else {
    ((collapsedFraction - ROW_TITLE_FROM) / (1f - ROW_TITLE_FROM)).coerceIn(0f, 1f)
}

/** How solid the title in the band is: whole until the collapse is under way, and gone before the row's is all in. */
internal fun PantrixTopBarState.bandTitleAlpha(): Float =
    (1f - (collapsedFraction - BAND_TITLE_FROM) / (BAND_TITLE_TO - BAND_TITLE_FROM)).coerceIn(0f, 1f)

/** How far in from the edges of a layout that is inside the bar's padding the title's inset is. */
private fun Density.titleInsetIn(style: TopBarStyle): Int =
    (style.titleInset.roundToPx() - style.horizontalPadding.roundToPx()).coerceAtLeast(0)

/**
 * Lays the navigation icon at the start, the actions at the end and the title between them, at the start or in the
 * middle. The title is measured last, in the width the other two leave, so it is cut short before it reaches them.
 * A title in the middle is in the middle of the bar while it fits there, and as near it as the wider side lets it
 * where it does not. A collapsing bar's band is under the three, as wide as the bar and as tall as it is open.
 */
@Composable
private fun TopBarLayout(
    style: TopBarStyle,
    hasNavigationIcon: Boolean,
    hasActions: Boolean,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = Modifier.padding(horizontal = style.horizontalPadding)
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val navigation = measurables.first { it.layoutId == TopBarSlot.Navigation }.measure(loose)
        val actions = measurables.first { it.layoutId == TopBarSlot.Actions }.measure(loose)
        val gap = style.titleGap.roundToPx()
        // The inset is from the bar's edge, and this layout is inside the bar's padding already.
        val inset = titleInsetIn(style)
        val start = if (hasNavigationIcon) navigation.width + gap else inset
        val end = if (hasActions) actions.width + gap else inset
        val centred = style.titleAlignment == TopBarTitleAlignment.Center
        val bounded = constraints.hasBoundedWidth
        val room = if (bounded) loose.copy(maxWidth = (constraints.maxWidth - start - end).coerceAtLeast(0)) else loose
        val title = measurables.first { it.layoutId == TopBarSlot.Title }.measure(room)
        // The bar is as wide as it is let be. Where the width has no end, in what scrolls sideways, it is as wide as
        // what it holds: with a title in the middle, as wide as keeps it there.
        val beside = if (centred) 2 * maxOf(start, end) else start + end
        val width = if (bounded) constraints.maxWidth else maxOf(constraints.minWidth, title.width + beside)
        val band = measurables.firstOrNull { it.layoutId == TopBarSlot.Band }?.measure(Constraints.fixedWidth(width))
        val below = band?.height ?: 0
        val row = maxOf(style.height.roundToPx(), navigation.height, title.height, actions.height)
        // A bar that is told to be taller than its row and its band gives the room to the row.
        val height = maxOf(constraints.minHeight, row + below)
        val over = height - below
        // The last place a title can start at and still end before the actions.
        val last = (width - end - title.width).coerceAtLeast(start)
        layout(width, height) {
            navigation.placeRelative(x = 0, y = (over - navigation.height) / 2)
            title.placeRelative(
                x = if (centred) ((width - title.width) / 2).coerceIn(start, last) else start,
                y = (over - title.height) / 2
            )
            actions.placeRelative(x = width - actions.width, y = (over - actions.height) / 2)
            band?.placeRelative(x = 0, y = over)
        }
    }
}

/**
 * A hairline along the bottom edge, over what is drawn here and inside its height: what is under the bar does not
 * move as the line comes and goes.
 */
private fun Modifier.lineAlongTheBottom(color: Color): Modifier = drawWithContent {
    drawContent()
    val stroke = Hairline.toPx()
    drawRect(color = color, topLeft = Offset(x = 0f, y = size.height - stroke), size = Size(size.width, stroke))
}

private enum class TopBarSlot { Navigation, Title, Actions, Band }

/** How far the title's lines keep from the bar's top and its bottom, where they make the bar as tall as they are. */
private val TITLE_ROOM = 4.dp

/** The title in the row is not there for the first half of a collapse, and comes in over the second. */
private const val ROW_TITLE_FROM = 0.5f

/** The title in the band is whole for the first third of a collapse, and gone before the last. */
private const val BAND_TITLE_FROM = 0.3f
private const val BAND_TITLE_TO = 0.7f

/** The style a [PantrixTopBar] was called with, for a [PantrixBackButton] in its navigation icon. */
private val LocalTopBarCallStyle: ProvidableCompositionLocal<TopBarStyle?> = staticCompositionLocalOf { null }
