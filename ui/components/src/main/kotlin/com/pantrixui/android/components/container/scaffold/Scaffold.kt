package com.pantrixui.android.components.container.scaffold

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.onConsumedWindowInsetsChanged
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/** Where a [PantrixScaffold] with adaptive navigation puts it. */
public enum class ScaffoldNavigationPlacement {
    /**
     * Along the bottom edge, below the content: a navigation bar. Where the scaffold is narrow, and on a foldable held
     * like a laptop on a table.
     */
    Bottom,

    /**
     * Along the start edge, the scaffold's full height: a navigation rail or a sidebar. The right edge in a
     * right-to-left layout.
     */
    Start
}

/**
 * The padding the enclosing [PantrixScaffold] gives its content, as its `content` is handed it: what keeps a screen
 * clear of the bars and the insets. A screen deep inside the scaffold, a `PantrixPageScaffold` among them, reads it
 * here rather than being handed it down. Zero outside a scaffold.
 */
public val LocalPantrixScaffoldPadding: ProvidableCompositionLocal<PaddingValues> =
    compositionLocalOf { PaddingValues(0.dp) }

/**
 * The layout of a screen: a top bar, a bottom bar and a side bar around the content, and the app's snackbars over the
 * content.
 *
 * The side bar runs the scaffold's full height along the start edge, the right edge in a right-to-left layout, and
 * the top bar and the bottom bar span the rest. The content fills that rest too, under the bars, so a list scrolls
 * beneath them: pass [content]'s padding to the list as its content padding. The scaffold draws [containerColor]
 * edge to edge, behind the window's system bars.
 *
 * **Insets.** Each slot is given, as padding, the insets of the window edges it touches: the side bar its start, top
 * and bottom insets; the top bar its top inset and the bottom bar its bottom inset, each with the end inset, and the
 * start inset too when there is no side bar. A bar that pads its content by them draws its background behind the
 * system bar and keeps its content in the safe area. A bar can apply the insets itself instead, with
 * `Modifier.windowInsetsPadding`: the scaffold consumes the insets of the edges a slot does not touch, so the bar
 * gets only its own. The [content]'s padding is each bar's height, or the inset of an edge without a bar, whichever
 * is larger. Insets a parent has already consumed, with `consumeWindowInsets` or a `windowInsetsPadding`, are left
 * out. The scaffold does not consume them for its content, as Material's does not: content that holds another
 * scaffold, a snackbar host or anything else that pads by the window's insets consumes what it is given, with
 * `Modifier.padding(padding).consumeWindowInsets(padding)`, or those insets are added again inside it.
 *
 * **Snackbars.** Given [snackbars], the scaffold shows them in a [PantrixSnackbarHost] over the content and inside
 * the padding the content is given: between the bars, beside the side bar and clear of the window's insets. It also
 * provides them to everything inside it as [LocalPantrixSnackbars], so a screen shows a snackbar without the state
 * being passed down to it. [snackbarHost] puts the app's own host in that place instead.
 *
 * **Colour.** On the theme's own grounds, its background, which is the default, and its surface, the scaffold
 * provides no content colour: there each component draws in its own default, text in `textPrimary` and a spinner in
 * the brand's colour. On a role's fill it provides the colour paired with that fill.
 *
 * **Order.** A keyboard user moves, and TalkBack reads, from the side bar to the top bar, the content, the bottom bar
 * and the snackbars. The bars and the snackbars are drawn over the content.
 *
 * **Focus.** A list that scrolls beneath a bar brings what takes the focus to its own edge, and that edge is behind
 * the bar. The list's content says what it keeps free at its ends with `Modifier.scrollPadding`, on a column's
 * content or on each item of a lazy list, and what takes the focus is shown between the bars.
 *
 * The scaffold fills a bounded space, usually the window: a scrolling parent has no height to give it.
 *
 * @param modifier the scaffold's modifier. The scaffold fills the space it is given.
 * @param topBar the bar above the content, given the insets of the edges it touches.
 * @param bottomBar the bar below the content, given the insets of the edges it touches.
 * @param sideBar the bar along the start edge, the scaffold's full height, given the insets of the edges it touches.
 * @param snackbars the app's snackbars: shown over the content, and provided to everything inside as
 *   [LocalPantrixSnackbars]. Without them, a scaffold shows no snackbars of its own and keeps the
 *   [LocalPantrixSnackbars] of the layout around it.
 * @param snackbarHost what shows the snackbars over the content: by default a [PantrixSnackbarHost] of [snackbars].
 * @param containerColor drawn behind everything, the window's system bars included.
 * @param contentColor the colour of text and icons that set none. By default the one paired with [containerColor]
 *   when that is a role's fill, and none on the theme's background, on its surface or on a colour the theme does not
 *   know: pass one with such a colour when the components' own defaults do not read on it.
 * @param windowInsets the insets the scaffold hands to its slots and keeps the content and the snackbars clear of,
 *   by default the system bars and the display cutout; any a parent has already consumed are left out. The keyboard
 *   is not among them: a screen with text fields adds `Modifier.consumeWindowInsets(padding).imePadding()` to its
 *   content.
 * @param content the screen, given the padding that keeps it clear of the bars and the insets.
 */
@PantrixComponent(
    name = "Scaffold",
    category = "container",
    description = "The layout of a screen: bars around the content, navigation that can move with the width, and " +
        "the app's snackbars over the content.",
    keywords = ["screen layout", "page layout", "app shell", "frame", "app structure"]
)
@PantrixExample(
    title = "Bars drawn behind the system bars",
    code = """
PantrixScaffold(
    topBar = { insets ->
        InboxTopBar(Modifier.background(PantrixTheme.colors.surface).padding(insets))
    },
    bottomBar = { insets ->
        InboxTabs(Modifier.background(PantrixTheme.colors.surface).padding(insets))
    }
) { padding ->
    LazyColumn(contentPadding = padding) {
        items(conversations, key = { it.id }) { ConversationRow(it, Modifier.scrollPadding(padding)) }
    }
}
"""
)
@PantrixExample(
    title = "Bars that apply the insets themselves",
    code = """
PantrixScaffold(
    topBar = { MailToolbar(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) },
    sideBar = { MailFolders(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) }
) { padding ->
    Mailbox(Modifier.padding(padding))
}
"""
)
@PantrixExample(
    title = "Navigation that moves with the width",
    code = """
PantrixScaffold(
    navigation = { placement, insets ->
        when (placement) {
            ScaffoldNavigationPlacement.Bottom -> AppTabs(destination, onNavigate, Modifier.padding(insets))
            ScaffoldNavigationPlacement.Start -> AppSidebar(destination, onNavigate, Modifier.padding(insets))
        }
    },
    topBar = { insets -> AppTopBar(destination, Modifier.padding(insets)) }
) { padding ->
    DestinationScreen(destination, Modifier.padding(padding))
}
"""
)
@PantrixExample(
    title = "Snackbars from any screen",
    code = """
val snackbars = rememberPantrixSnackbarState()
PantrixScaffold(snackbars = snackbars) { padding ->
    Inbox(Modifier.padding(padding))
}

// Anywhere inside Inbox:
val snackbars = LocalPantrixSnackbars.current
val scope = rememberCoroutineScope()
PantrixButton(
    text = stringResource(R.string.archive),
    onClick = {
        archive(conversation)
        scope.launch {
            snackbars?.show(message = getString(R.string.conversation_archived), tagKey = "archived")
        }
    },
    tagKey = "archive"
)
"""
)
@Composable
public fun PantrixScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable (insets: PaddingValues) -> Unit)? = null,
    bottomBar: (@Composable (insets: PaddingValues) -> Unit)? = null,
    sideBar: (@Composable (insets: PaddingValues) -> Unit)? = null,
    snackbars: PantrixSnackbarState? = null,
    snackbarHost: @Composable () -> Unit = { if (snackbars != null) PantrixSnackbarHost(snackbars) },
    containerColor: Color = PantrixTheme.colors.background,
    contentColor: Color = Color.Unspecified,
    windowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    content: @Composable (padding: PaddingValues) -> Unit
) {
    ScaffoldLayout(
        slots = ScaffoldSlots(
            topBar = topBar,
            bottomBar = bottomBar,
            sideBar = sideBar,
            navigation = null,
            snackbarHost = { snackbarHost() },
            content = content
        ),
        modifier = modifier,
        style = null,
        snackbars = snackbars,
        containerColor = containerColor,
        contentColor = contentColor,
        windowInsets = windowInsets
    )
}

/**
 * The layout of a screen whose navigation moves with its width: along the bottom edge while the scaffold is narrower
 * than [ScaffoldStyle.sideNavigationMinWidth], 600dp by default, and along the start edge from that width on.
 *
 * [navigation] is told where it is, so it can draw the same destinations as a navigation bar at the bottom and as a
 * rail or a sidebar at the start. At the start it runs the scaffold's full height and [topBar] spans the rest; at the
 * bottom it spans the width below the content. The width is the scaffold's own, not the window's, so a scaffold in
 * part of a window decides by the space it has. The navigation stays one composition as it moves, and so does the
 * content: what they remember, a selection or a scroll position, is still there after the window is resized, and
 * what they save comes back where a turned device builds the screen anew.
 *
 * **On a table.** A foldable held half open with its fold lying across, like a laptop on a table, keeps the
 * navigation along the bottom edge whatever the width: the lower half is where the hands are, and a column along the
 * start edge would run across the fold. The posture is the window's, `PantrixTheme.window`. A scaffold short enough to
 * fit in one half of that window is taken to be a pane there, and follows its width.
 *
 * Insets, snackbars, colour and order work as in the [PantrixScaffold] with separate bars: the navigation is given
 * the insets of the edges it touches where it is, and is read and reached where it is, first at the start and after
 * the content at the bottom.
 *
 * @param navigation the app's destinations, given where they are and the insets of the edges they touch there.
 * @param modifier the scaffold's modifier. The scaffold fills the space it is given.
 * @param topBar the bar above the content, given the insets of the edges it touches.
 * @param snackbars the app's snackbars: shown over the content, and provided to everything inside as
 *   [LocalPantrixSnackbars]. Without them, a scaffold shows no snackbars of its own and keeps the
 *   [LocalPantrixSnackbars] of the layout around it.
 * @param snackbarHost what shows the snackbars over the content: by default a [PantrixSnackbarHost] of [snackbars].
 * @param containerColor drawn behind everything, the window's system bars included.
 * @param contentColor the colour of text and icons that set none. By default the one paired with [containerColor]
 *   when that is a role's fill, and none on the theme's background, on its surface or on a colour the theme does not
 *   know.
 * @param windowInsets the insets the scaffold hands to its slots and keeps the content and the snackbars clear of,
 *   by default the system bars and the display cutout, without the keyboard; any a parent has already consumed are
 *   left out.
 * @param style this call's own style, which says from what width the navigation moves to the start edge: over every
 *   enclosing one. Only the fields it sets change.
 * @param content the screen, given the padding that keeps it clear of the bars and the insets.
 */
@Composable
public fun PantrixScaffold(
    navigation: @Composable (placement: ScaffoldNavigationPlacement, insets: PaddingValues) -> Unit,
    modifier: Modifier = Modifier,
    topBar: (@Composable (insets: PaddingValues) -> Unit)? = null,
    snackbars: PantrixSnackbarState? = null,
    snackbarHost: @Composable () -> Unit = { if (snackbars != null) PantrixSnackbarHost(snackbars) },
    containerColor: Color = PantrixTheme.colors.background,
    contentColor: Color = Color.Unspecified,
    windowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    style: ScaffoldStyle? = null,
    content: @Composable (padding: PaddingValues) -> Unit
) {
    ScaffoldLayout(
        slots = ScaffoldSlots(
            topBar = topBar,
            bottomBar = null,
            sideBar = null,
            navigation = navigation,
            snackbarHost = { snackbarHost() },
            content = content
        ),
        modifier = modifier,
        style = style,
        snackbars = snackbars,
        containerColor = containerColor,
        contentColor = contentColor,
        windowInsets = windowInsets
    )
}

@Composable
private fun ScaffoldLayout(
    slots: ScaffoldSlots,
    modifier: Modifier,
    style: ScaffoldStyle?,
    snackbars: PantrixSnackbarState?,
    containerColor: Color,
    contentColor: Color,
    windowInsets: WindowInsets
) {
    val colors = PantrixTheme.colors
    val sideNavigationMinWidth = PantrixTheme.style(ScaffoldStyle, style).sideNavigationMinWidth
    // The window, whose fold is read while measuring: a device folded or opened measures the scaffold again without
    // composing it again.
    val window = PantrixTheme.window
    // Whatever insets a slot might apply itself, a gesture area included: the scaffold consumes them on the edges
    // the slot does not touch.
    val slotInsets = WindowInsets.safeContent.union(windowInsets)
    // What a parent has consumed: written as it changes and read while measuring, so a change measures the scaffold
    // again without composing it again.
    val consumedByParent = remember { ConsumedWindowInsets() }

    CompositionLocalProvider(
        // None on the theme's own grounds, and on a colour the theme does not have: each component draws in its own
        // default there. It is still provided: a scaffold paints over what is around it, whose colour stops here.
        LocalPantrixContentColor provides contentColor.takeOrElse { colors.contentColorFor(containerColor) },
        LocalPantrixSnackbars provides (snackbars ?: LocalPantrixSnackbars.current)
    ) {
        SubcomposeLayout(
            modifier
                .onConsumedWindowInsetsChanged { consumed -> consumedByParent.insets = consumed }
                .background(containerColor)
        ) { constraints ->
            check(constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
                "PantrixScaffold fills a bounded space, such as the window; a scrolling parent has no size to give it."
            }
            val frame = ScaffoldFrame(
                width = constraints.maxWidth,
                height = constraints.maxHeight,
                insets = windowInsets.exclude(consumedByParent),
                slotInsets = slotInsets
            )
            // Asked in this order: a scaffold with no navigation of this kind, or too narrow for the start edge, reads
            // no fold.
            val atStart = {
                frame.width >= sideNavigationMinWidth.roundToPx() && !frame.isAcrossTableFold(window, density = this)
            }
            val placement = when {
                slots.navigation == null -> null
                atStart() -> ScaffoldNavigationPlacement.Start
                else -> ScaffoldNavigationPlacement.Bottom
            }
            measureScaffold(frame, slots, placement)
        }
    }
}

/** The scaffold's slots as its caller filled them: any bar may be missing. */
private class ScaffoldSlots(
    val topBar: (@Composable (PaddingValues) -> Unit)?,
    val bottomBar: (@Composable (PaddingValues) -> Unit)?,
    val sideBar: (@Composable (PaddingValues) -> Unit)?,
    val navigation: (@Composable (ScaffoldNavigationPlacement, PaddingValues) -> Unit)?,
    val snackbarHost: @Composable (PaddingValues) -> Unit,
    val content: @Composable (PaddingValues) -> Unit
)

/** A bar as one pass lays it out: the slot it is composed in, and what draws it from the insets it is given. */
private class ScaffoldBar(
    val slot: ScaffoldSlot,
    val content: @Composable (PaddingValues) -> Unit
)

/** The bars of one pass: adaptive navigation is the side bar or the bottom bar it is drawn as. */
private class ScaffoldBars(
    val side: ScaffoldBar?,
    val top: ScaffoldBar?,
    val bottom: ScaffoldBar?
)

/**
 * The bars for this [placement] of the navigation. Adaptive navigation becomes the side bar or the bottom bar, in a
 * slot and from a lambda that are the same wherever it goes: that is what keeps it one composition, with all it
 * remembers, as it moves.
 */
private fun ScaffoldSlots.bars(placement: ScaffoldNavigationPlacement?): ScaffoldBars {
    val navigationBar = navigation?.let { navigation ->
        placement?.let { ScaffoldBar(ScaffoldSlot.Navigation) { insets -> navigation(it, insets) } }
    }
    return ScaffoldBars(
        side = sideBar?.let { ScaffoldBar(ScaffoldSlot.SideBar, it) }
            ?: navigationBar.takeIf { placement == ScaffoldNavigationPlacement.Start },
        top = topBar?.let { ScaffoldBar(ScaffoldSlot.TopBar, it) },
        bottom = bottomBar?.let { ScaffoldBar(ScaffoldSlot.BottomBar, it) }
            ?: navigationBar.takeIf { placement == ScaffoldNavigationPlacement.Bottom }
    )
}

/**
 * What one pass measures in: the scaffold's size and its two sets of insets.
 *
 * @property width The scaffold's width, in pixels.
 * @property height The scaffold's height, in pixels.
 * @property insets The scaffold's insets, less what a parent has consumed: what the regions are handed.
 * @property slotInsets Whatever insets a slot might apply itself: consumed for a region on the edges it does not
 *   touch.
 */
private class ScaffoldFrame(
    val width: Int,
    val height: Int,
    val insets: WindowInsets,
    val slotInsets: WindowInsets
) {
    /**
     * Whether [window] is held half open with its fold lying across, like a laptop on a table, and the fold runs
     * through this frame.
     *
     * A frame taller than either half of the window cannot lie within one, so the fold runs through it. One that fits
     * in a half is taken to be a pane there. Where the scaffold is in the window is not known while it is measured;
     * its height is, and tells the two apart with no pass to wait for. A window that does not say its size is taken
     * whole.
     */
    fun isAcrossTableFold(
        window: PantrixWindow,
        density: Density
    ): Boolean {
        val fold = window.posture.folds.firstOrNull { it.isHalfOpened && it.orientation == FoldOrientation.Horizontal }
        val size = window.size
        return when {
            fold == null -> false
            size.isUnspecified -> true
            else -> height > maxOf(fold.bounds.top, with(density) { size.height.toPx() } - fold.bounds.bottom)
        }
    }
}

/** What the content is kept clear of, in pixels: each bar's size, or the inset of an edge without a bar. */
private class ScaffoldPadding(
    val start: Int,
    val top: Int,
    val end: Int,
    val bottom: Int
)

/** Measures the regions from the edges inwards, and places them. */
private fun SubcomposeMeasureScope.measureScaffold(
    frame: ScaffoldFrame,
    slots: ScaffoldSlots,
    placement: ScaffoldNavigationPlacement?
): MeasureResult {
    val bars = slots.bars(placement)
    val side = bars.side?.let { measureSideBar(frame, it) }
    val sideWidth = side?.width ?: 0
    val top = bars.top?.let { bar ->
        measureBar(frame, bar, TOP_ORDER, edge = WindowInsetsSides.Top, across = WindowInsetsSides.Bottom, side)
    }
    val bottom = bars.bottom?.let { bar ->
        measureBar(frame, bar, BOTTOM_ORDER, edge = WindowInsetsSides.Bottom, across = WindowInsetsSides.Top, side)
    }
    val padding = contentPadding(
        frame = frame,
        hasSide = side != null,
        topHeight = top?.height ?: 0,
        bottomHeight = bottom?.height ?: 0
    )
    val content = measureContent(frame, slots.content, padding, side)
    val snackbars = measureSnackbars(frame, slots.snackbarHost, padding, sideWidth)

    return layout(frame.width, frame.height) {
        // Placed in the order a keyboard moves through them; the bars and the snackbars are drawn over the content.
        side?.placeRelative(0, 0, zIndex = BARS_Z)
        top?.placeRelative(sideWidth, 0, zIndex = BARS_Z)
        content.placeRelative(sideWidth, 0)
        bottom?.placeRelative(sideWidth, frame.height - bottom.height, zIndex = BARS_Z)
        snackbars.placeRelative(sideWidth + padding.start, padding.top, zIndex = SNACKBARS_Z)
    }
}

/** The side bar: the scaffold's full height, as wide as it draws itself, given its start, top and bottom insets. */
private fun SubcomposeMeasureScope.measureSideBar(
    frame: ScaffoldFrame,
    bar: ScaffoldBar
): Placeable = measureRegion(
    slot = bar.slot,
    order = SIDE_ORDER,
    consumed = Modifier.consumeWindowInsets(frame.slotInsets.only(WindowInsetsSides.End)),
    constraints = Constraints(maxWidth = frame.width, minHeight = frame.height, maxHeight = frame.height),
    given = frame.insets.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical).asPaddingValues(this),
    content = bar.content
)

/**
 * A bar across the column beside the side bar, along its top or its bottom [edge]: as tall as it draws itself. It is
 * given the insets of that edge and of the sides it reaches, and the edge [across] from it is consumed for it.
 */
private fun SubcomposeMeasureScope.measureBar(
    frame: ScaffoldFrame,
    bar: ScaffoldBar,
    order: Float,
    edge: WindowInsetsSides,
    across: WindowInsetsSides,
    side: Placeable?
): Placeable {
    val columnWidth = frame.columnWidth(side)
    // Beside a side bar, a bar no longer touches the start edge: the side bar has its inset.
    val reached = if (side == null) WindowInsetsSides.Horizontal else WindowInsetsSides.End
    val untouched = if (side == null) across else across + WindowInsetsSides.Start
    return measureRegion(
        slot = bar.slot,
        order = order,
        consumed = Modifier.consumeWindowInsets(frame.slotInsets.only(untouched)),
        constraints = Constraints(minWidth = columnWidth, maxWidth = columnWidth, maxHeight = frame.height),
        given = frame.insets.only(edge + reached).asPaddingValues(this),
        content = bar.content
    )
}

/** Each bar's size, or the inset of an edge without a bar, whichever is larger. */
private fun SubcomposeMeasureScope.contentPadding(
    frame: ScaffoldFrame,
    hasSide: Boolean,
    topHeight: Int,
    bottomHeight: Int
): ScaffoldPadding {
    val left = frame.insets.getLeft(this, layoutDirection)
    val right = frame.insets.getRight(this, layoutDirection)
    val leftToRight = layoutDirection == LayoutDirection.Ltr
    val start = if (leftToRight) left else right
    return ScaffoldPadding(
        // Beside a side bar, the content no longer touches the start edge: the side bar has its inset.
        start = if (hasSide) 0 else start,
        top = maxOf(topHeight, frame.insets.getTop(this)),
        end = if (leftToRight) right else left,
        bottom = maxOf(bottomHeight, frame.insets.getBottom(this))
    )
}

/** The content: the whole column beside the side bar, under both bars, given the padding that clears them. */
private fun SubcomposeMeasureScope.measureContent(
    frame: ScaffoldFrame,
    content: @Composable (PaddingValues) -> Unit,
    padding: ScaffoldPadding,
    side: Placeable?
): Placeable = measureRegion(
    slot = ScaffoldSlot.Content,
    order = CONTENT_ORDER,
    consumed = if (side == null) {
        Modifier
    } else {
        Modifier.consumeWindowInsets(frame.slotInsets.only(WindowInsetsSides.Start))
    },
    constraints = Constraints.fixed(frame.columnWidth(side), frame.height),
    given = PaddingValues(
        start = padding.start.toDp(),
        top = padding.top.toDp(),
        end = padding.end.toDp(),
        bottom = padding.bottom.toDp()
    ),
    content = content,
    shared = true
)

/**
 * The snackbars' region: the content's space inside its padding. What the bars and the scaffold's insets already
 * keep clear is consumed for it, so a host that pads by the window's safe area adds only what reaches past them, such
 * as the keyboard.
 */
private fun SubcomposeMeasureScope.measureSnackbars(
    frame: ScaffoldFrame,
    host: @Composable (PaddingValues) -> Unit,
    padding: ScaffoldPadding,
    sideWidth: Int
): Placeable {
    val covered = PaddingValues(
        start = (sideWidth + padding.start).toDp(),
        top = padding.top.toDp(),
        end = padding.end.toDp(),
        bottom = padding.bottom.toDp()
    )
    return measureRegion(
        slot = ScaffoldSlot.Snackbars,
        order = SNACKBARS_ORDER,
        consumed = Modifier.consumeWindowInsets(covered),
        constraints = Constraints.fixed(
            width = (frame.width - sideWidth - padding.start - padding.end).coerceAtLeast(0),
            height = (frame.height - padding.top - padding.bottom).coerceAtLeast(0)
        ),
        given = NoPadding,
        content = host
    )
}

/**
 * Composes one region in its [slot] and measures it. [consumed] takes off its insets what does not reach it, and
 * [given] is what its [content] is handed, and what everything inside it reads as [LocalPantrixScaffoldPadding] where
 * it is [shared].
 */
private fun SubcomposeMeasureScope.measureRegion(
    slot: ScaffoldSlot,
    order: Float,
    consumed: Modifier,
    constraints: Constraints,
    given: PaddingValues,
    content: @Composable (PaddingValues) -> Unit,
    shared: Boolean = false
): Placeable = subcompose(slot) { ScaffoldRegion(order, consumed, given, shared, content) }
    .single()
    .measure(constraints)

/** The width beside the side bar: what the bars span and the content fills. */
private fun ScaffoldFrame.columnWidth(side: Placeable?): Int = (width - (side?.width ?: 0)).coerceAtLeast(0)

/**
 * One region of the scaffold: a group TalkBack reads in the scaffold's [order], whatever its position. What it holds
 * fills it, and reads [given] as [LocalPantrixScaffoldPadding] where it is [shared]: the content.
 */
@Composable
private fun ScaffoldRegion(
    order: Float,
    modifier: Modifier,
    given: PaddingValues,
    shared: Boolean,
    content: @Composable (PaddingValues) -> Unit
) {
    Box(
        modifier = modifier.semantics {
            isTraversalGroup = true
            traversalIndex = order
        },
        propagateMinConstraints = true
    ) {
        if (shared) {
            CompositionLocalProvider(LocalPantrixScaffoldPadding provides given) { content(given) }
        } else {
            content(given)
        }
    }
}

/**
 * The insets a parent has consumed, in one instance while they change: the scaffold writes them as the parent's
 * consumption changes and reads them while measuring.
 */
@Stable
private class ConsumedWindowInsets : WindowInsets {
    var insets: WindowInsets by mutableStateOf(WindowInsets(0, 0, 0, 0))

    override fun getLeft(
        density: Density,
        layoutDirection: LayoutDirection
    ): Int = insets.getLeft(density, layoutDirection)

    override fun getTop(density: Density): Int = insets.getTop(density)

    override fun getRight(
        density: Density,
        layoutDirection: LayoutDirection
    ): Int = insets.getRight(density, layoutDirection)

    override fun getBottom(density: Density): Int = insets.getBottom(density)
}

/** Each region's composition. Adaptive navigation has one of its own, wherever it is drawn. */
private enum class ScaffoldSlot { SideBar, TopBar, BottomBar, Navigation, Content, Snackbars }

/** What the snackbars' host is handed: it takes its insets from the window. */
private val NoPadding = PaddingValues(0.dp)

private const val SIDE_ORDER = 0f
private const val TOP_ORDER = 1f
private const val CONTENT_ORDER = 2f
private const val BOTTOM_ORDER = 3f
private const val SNACKBARS_ORDER = 4f
private const val BARS_Z = 1f
private const val SNACKBARS_Z = 2f
