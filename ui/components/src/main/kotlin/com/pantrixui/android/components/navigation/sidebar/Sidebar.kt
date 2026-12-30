package com.pantrixui.android.components.navigation.sidebar

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.scrollbar.pantrixVerticalScroll
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.navigation.common.walkedByArrows
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.adaptive.BoxWithPantrixWindow
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import java.util.Locale

/**
 * The column of destinations down the side of an app, with the sections of the app it holds.
 *
 * A sidebar is two levels deep and no more: sections, and the destinations inside them. A section opens and closes
 * in place, and by default opening one closes whichever was open ([singleExpanded]), so a sidebar of six sections
 * stays the height of six rows and not of everything the app can show. The rows between the header and the pinned
 * destinations scroll when there are more than fit.
 *
 * [collapsed], it is a rail of icons. A destination's icon then carries its name, which a tooltip shows, and a
 * section opens what it holds beside the rail ([flyout]): a card, as a mouse rests on the section and at a press
 * without one, or a column of its own that moves the page over. Either goes once a destination in it is chosen, and
 * it is where a row's [SidebarItem.detail] is written. A top-level row without an icon stands on the rail as the first
 * letter of its label: an icon says more.
 *
 * By default the sidebar takes the rail by itself where its column would crowd the page ([adaptive]): an unfolded
 * foldable, a tablet held upright and a narrow window get the rail, a wide window the column. The header and the
 * footer are told which it is, through [SidebarSlotScope.collapsed].
 *
 * Which destination is current and which sections are open are both the caller's state: navigation belongs to the
 * app, and a sidebar that kept its own would fight the back button, a deep link and a restored process.
 *
 * ```
 * var where by rememberSaveable { mutableStateOf("crashes") }
 * var open by rememberSaveable { mutableStateOf(setOf("quality")) }
 * PantrixScaffold(
 *     sideBar = { insets ->
 *         PantrixSidebar(
 *             groups = groups,
 *             selected = where,
 *             onSelect = { where = it },
 *             expanded = open,
 *             onExpandedChange = { open = it },
 *             insets = insets,
 *             tagKey = "main"
 *         )
 *     }
 * ) { padding -> Page(where, padding) }
 * ```
 *
 * The current destination is told three ways: its fill, a label a step heavier than the others, and its selected
 * state for TalkBack. The section that holds it is written heavier too, and on the rail it has the fill and the bar on
 * the rail's edge: a closed section still says where the app is. A section says to TalkBack whether it is open, and a
 * closed one composes nothing of what it holds. A row is never lower than Android's touch target, and grows with a
 * larger type. Rows that do not fit scroll, with Pantrix's scroll bar along the sidebar's end while they move.
 *
 * Each row is a stop of Tab's, and the up and the down arrow take the focus from one row to the next, the pinned
 * ones after the rest, without choosing it: Enter or Space does. What a section of the rail opens is walked the same.
 *
 * @param groups the rows, in groups, in order. A line is drawn between one group and the next.
 * @param selected the key of the destination the app is showing, or null where it shows none of them.
 * @param onSelect called with the key of a destination that was pressed. The sidebar changes nothing by itself.
 * @param expanded the keys of the sections that are open in the column. The rail opens a section beside itself and
 *   keeps which by itself: nothing of it is the app's to restore.
 * @param onExpandedChange called with the keys that are to be open after a section of the column was pressed.
 * @param modifier the sidebar's modifier. The sidebar is as wide as its style says, and wider by the [insets] at
 *   its sides, and as tall as the room it is given: its rows take what the header, the pinned destinations and the
 *   footer leave, and scroll inside it. Where the room has no end, inside a page that scrolls, it needs a height of
 *   its own.
 * @param collapsed whether the sidebar is drawn as its rail, at any width. The shape changes at once, and the
 *   sidebar's width follows it over the theme's motion, the page beside it moving with it.
 * @param adaptive whether the sidebar takes the rail by itself where the column would crowd the page: where the width
 *   it is offered, less the column's, is under the window's expanded breakpoint, 840dp unless the window's breakpoints
 *   say otherwise, below which a page has no room for two panes. False leaves the shape to [collapsed] alone: for a
 *   sidebar in a drawer, which covers the page and crowds nothing, or for an app that lets its user pin the column. It
 *   measures what it is offered, so it cannot be asked its intrinsic size: turn it off under a parent that is sized by
 *   `IntrinsicSize`.
 * @param flyout what a section of the rail opens: [SidebarFlyout.Popup], a card beside the section, or
 *   [SidebarFlyout.Panel], a column beside the rail that moves the page over. The column opens its sections in
 *   place either way.
 * @param singleExpanded whether opening a section of the column closes whichever was open.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this sidebar's own colours, where they are not the theme's: the ones set here, with the theme's for
 *   the rest. What a rail's section opens is drawn in them too.
 * @param header what stands above the rows and does not scroll: the app's mark, a workspace switcher. A line sets it
 *   off, unless the style's `headerDivider` says no. It lays itself out for the width it has, by
 *   [SidebarSlotScope.collapsed].
 * @param footerItems destinations pinned under the rows, below a line: settings, help. They are no sections: one
 *   that has children is refused.
 * @param footer what stands at the very bottom and does not scroll, below [footerItems] and a line: an account, a
 *   plan. It lays itself out for the width it has, as the header does.
 * @param insets the room the sidebar keeps clear at its edges while its fill runs behind it: what a scaffold gives
 *   its side bar, so that the rows stand clear of the system bars.
 * @param textStyle the type a row's name is set in, in the column, in a section's and in what a rail's section
 *   opens: the theme's `label` unless given. The current destination and the section that holds it are set a step
 *   heavier than it. A colour in it is not a row's, which is the row's state's.
 * @param titleTextStyle the type a group's title is set in, in capitals: the theme's `caption`, bold, unless given.
 *   It is written in the sidebar's quiet colour whatever colour it holds.
 * @param tagKey the sidebar's automation key: the sidebar is `Sidebar_<tagKey>`, a destination in it
 *   `Sidebar_<tagKey>.Item_<key>` wherever it is shown, and a section `Sidebar_<tagKey>.Section_<key>`; what a
 *   rail's section opens is `Sidebar_<tagKey>.Flyout_<key>` or `Sidebar_<tagKey>.Panel_<key>`. A press is reported
 *   as a `Sidebar` event: `select` with the destination's key and whether the sidebar was its rail, `expand` and
 *   `collapse` with the section's.
 */
@PantrixComponent(
    name = "Sidebar",
    category = "navigation",
    description = "The column of destinations down the side of an app: groups, sections two levels deep that open " +
        "in place, a rail of icons it collapses to, by itself where the page is narrow, and what the rail opens.",
    keywords = ["drawer", "navigation drawer", "side menu", "side navigation", "collapsible menu", "sidenav"]
)
@PantrixExample(
    title = "A sidebar with sections",
    code = """
PantrixSidebar(
    groups = listOf(
        SidebarGroup(overview, projects),
        SidebarGroup(analytics, quality)
    ),
    selected = where,
    onSelect = { where = it },
    expanded = open,
    onExpandedChange = { open = it },
    tagKey = "main"
)
"""
)
@PantrixExample(
    title = "Collapsed to a rail, its sections opening a column beside it",
    code = """
PantrixSidebar(
    groups = groups,
    selected = where,
    onSelect = { where = it },
    expanded = open,
    onExpandedChange = { open = it },
    collapsed = true,
    flyout = SidebarFlyout.Panel,
    tagKey = "main"
)
"""
)
@PantrixExample(
    title = "With a header, pinned destinations and a footer",
    code = """
PantrixSidebar(
    groups = groups,
    selected = where,
    onSelect = { where = it },
    expanded = open,
    onExpandedChange = { open = it },
    header = { WorkspaceSwitcher(compact = collapsed) },
    footerItems = listOf(settings, help),
    // The avatar alone on the rail, the name beside it in the column.
    footer = { AccountCard(compact = collapsed) },
    tagKey = "main"
)
"""
)
@PantrixExample(
    title = "A dark sidebar in a light app",
    code = """
PantrixSidebar(
    groups = groups,
    selected = where,
    onSelect = { where = it },
    expanded = open,
    onExpandedChange = { open = it },
    colors = SidebarColors(
        container = Navy,
        content = Color.White,
        selectedContainer = NavyLight,
        selectedContent = Color.White,
        divider = NavyLine,
        marker = Sky
    ),
    tagKey = "main"
)
"""
)
@Composable
public fun PantrixSidebar(
    groups: List<SidebarGroup>,
    selected: String?,
    onSelect: (String) -> Unit,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    collapsed: Boolean = false,
    adaptive: Boolean = true,
    flyout: SidebarFlyout = SidebarFlyout.Popup,
    singleExpanded: Boolean = true,
    style: SidebarStyle? = null,
    colors: SidebarColors? = null,
    header: (@Composable SidebarSlotScope.() -> Unit)? = null,
    footerItems: List<SidebarItem> = emptyList(),
    footer: (@Composable SidebarSlotScope.() -> Unit)? = null,
    insets: PaddingValues = PaddingValues(),
    textStyle: TextStyle = PantrixTheme.typography.label,
    titleTextStyle: TextStyle = PantrixTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
    tagKey: String? = null
) {
    requireNoSections(footerItems)
    val resolved = PantrixTheme.style(SidebarStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag("Sidebar", tagKey = tagKey)
    val look = remember(resolved, paint, tag, tagKey, textStyle, titleTextStyle) {
        SidebarLook(resolved, paint, tag, tagKey, textStyle, titleTextStyle)
    }
    val parts = SidebarParts(groups, footerItems, header, footer, insets)
    val state = SidebarState(selected, expanded, singleExpanded, flyout, onSelect, onExpandedChange)
    if (adaptive) {
        // The caller's modifier is on the outside, where a row's weight or a box's alignment in it reaches its parent.
        BoxWithPantrixWindow(modifier) { box ->
            // Read as a state of its own: the sidebar is composed again as the answer changes, and not at every size.
            val crowds by remember(box, resolved.width) {
                derivedStateOf { adaptiveSidebarCollapses(box.size.width, resolved.width, box.breakpoints.expanded) }
            }
            SidebarLayout(parts, state, collapsed || crowds, look, Modifier)
        }
    } else {
        SidebarLayout(parts, state, collapsed, look, modifier)
    }
}

/**
 * Whether an adaptive sidebar is drawn as its rail: where its [column] would leave what stands beside it narrower
 * than [contentMinimum], the expanded breakpoint, below which a page has no room for two panes. Room without an end,
 * inside something that scrolls sideways, leaves any amount: less a column, it has no end still.
 */
internal fun adaptiveSidebarCollapses(
    offered: Dp,
    column: Dp,
    contentMinimum: Dp
): Boolean = offered - column < contentMinimum

/** What a section of a collapsed [PantrixSidebar], its rail, opens to show its destinations. */
public enum class SidebarFlyout {
    /**
     * A card beside the section, as tall as what it holds. Where there is a mouse it is up while the pointer rests on
     * the section or on the card, so that moving down the rail reads each section in turn; a press without a pointer,
     * a finger's, the keyboard's or TalkBack's, opens it with the keyboard in it, until it is dismissed.
     */
    Popup,

    /**
     * The section's destinations in a column of their own against the rail, the column's width and the rail's
     * height: a part of the sidebar, which is wider by it, so that the page beside it moves over and is not
     * covered. It opens at a press, and not as a pointer passes. Choosing a destination, pressing the section again
     * and Escape close it, and pressing another section shows that one's.
     */
    Panel
}

/**
 * What a sidebar's header and its footer are laid out in: a column as wide as the sidebar, which knows the shape the
 * sidebar is drawn in.
 *
 * A header lays itself out for the width it has, a mark alone on the rail and the mark with a name beside it in the
 * column, and a footer does the same with an avatar.
 */
@Stable
public interface SidebarSlotScope : ColumnScope {
    /**
     * Whether the sidebar is drawn as its rail: because the caller said so, or because an adaptive sidebar took the
     * rail by itself.
     */
    public val collapsed: Boolean
}

private class SlotScope(
    column: ColumnScope,
    override val collapsed: Boolean
) : SidebarSlotScope,
    ColumnScope by column

/** What a sidebar holds, from its caller: its rows, and what stands above and below them. */
@Immutable
private class SidebarParts(
    val groups: List<SidebarGroup>,
    val pinned: List<SidebarItem>,
    val header: (@Composable SidebarSlotScope.() -> Unit)?,
    val footer: (@Composable SidebarSlotScope.() -> Unit)?,
    val insets: PaddingValues
)

/** Where the app is and what is open, as the caller says, and what it asks to be told. */
@Immutable
private class SidebarState(
    val selected: String?,
    val expanded: Set<String>,
    val singleExpanded: Boolean,
    val flyout: SidebarFlyout,
    val onSelect: (String) -> Unit,
    val onExpandedChange: (Set<String>) -> Unit
)

/**
 * The sidebar in the shape that was chosen for it: the column or the rail, and beside the rail the column of the
 * section that was pressed, where sections open one.
 */
@Composable
private fun SidebarLayout(
    parts: SidebarParts,
    state: SidebarState,
    collapsed: Boolean,
    look: SidebarLook,
    modifier: Modifier
) {
    // The section whose column stands beside the rail. It is the rail's alone: remembered anew when the rail goes or
    // comes, and with the flyout that asks for it, so that no column outlives either.
    val panels = collapsed && state.flyout == SidebarFlyout.Panel
    var panel by remember(panels) { mutableStateOf<String?>(null) }
    val place = SidebarPlace(
        selected = state.selected,
        holding = parts.groups.sectionOf(state.selected),
        expanded = state.expanded,
        collapsed = collapsed,
        flyout = state.flyout,
        panel = panel
    )
    val actions = rememberSidebarActions(state, collapsed, look.tag) { key -> panel = key.takeIf { it != panel } }
    val paint = look.paint
    val shape = if (collapsed) look.style.collapsedWidth else look.style.width
    val width by animatedWidth(shape)
    // One thing to walk through, whatever the rows' depth does to their bounds: the rows, and after them the column
    // a section of the rail has open.
    Row(modifier = modifier.pantrixTestTag(look.tag).semantics { isTraversalGroup = true }) {
        Column(
            modifier = Modifier
                .background(paint.container)
                // The rows keep the style's width beside an inset, a cutout at the window's start: the fill is wider
                // by it.
                .padding(parts.insets)
                // The shape changes at once and the width follows it over the theme's time. What the sidebar holds
                // is laid out as wide as it is going to be, from the start edge, and cut where the width has not
                // come yet: nothing in it is laid out again at every width on the way.
                .width(width)
                .clipToBounds()
                .wrapContentWidth(align = Alignment.Start, unbounded = true)
                .width(shape)
        ) {
            parts.header?.let { header ->
                val scope = remember(this, collapsed) { SlotScope(this, collapsed) }
                ProvidePantrixContentColor(paint.slots) { scope.header() }
                if (look.style.headerDivider != false) PantrixDivider(color = paint.divider)
            }
            // The rows that scroll and the pinned ones under them are walked as one by the arrow keys.
            Column(modifier = Modifier.weight(1f).walkedByArrows(Orientation.Vertical)) {
                Rows(parts.groups, place, look, actions, Modifier.weight(1f))
                if (parts.pinned.isNotEmpty()) {
                    PantrixDivider(color = paint.divider)
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = PantrixTheme.spacing.sm)) {
                        parts.pinned.forEach { item -> key(item.key) { TopLevelRow(item, place, look, actions) } }
                    }
                }
            }
            parts.footer?.let { footer ->
                PantrixDivider(color = paint.divider)
                val scope = remember(this, collapsed) { SlotScope(this, collapsed) }
                ProvidePantrixContentColor(paint.slots) { scope.footer() }
            }
        }
        SectionPanel(
            section = parts.groups.firstNotNullOfOrNull { group -> group.items.firstOrNull { it.key == panel } },
            selected = state.selected,
            look = look,
            insets = parts.insets,
            onClose = { panel = null },
            onSelect = { key ->
                panel = null
                actions.select(key)
            }
        )
    }
}

/** The sidebar's width on its way to [shape]: there over the theme's time, and at once with reduced motion. */
@Composable
private fun animatedWidth(shape: Dp): State<Dp> {
    val motion = PantrixTheme.motion
    return animateDpAsState(
        targetValue = shape,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.emphasizedEasing.curve),
        label = "SidebarWidth"
    )
}

/**
 * What every row of a sidebar is drawn by: its style, its colours, the tag its rows are named inside, and the types a
 * row's name and a group's title are set in.
 */
@Immutable
internal class SidebarLook(
    val style: SidebarStyle,
    val paint: SidebarPaint,
    val tag: String?,
    val tagKey: String?,
    val text: TextStyle,
    val title: TextStyle
) {
    /** The tag of [item]'s [part]: the part's name and the item's key, inside the tag of a sidebar that has a key. */
    @Composable
    fun tagOf(
        part: String,
        item: SidebarItem
    ): String? = rememberPartTestTag(control = tag, controlKey = tagKey, part = part, key = item.tagKey ?: item.key)
}

/**
 * Where the app is and what of the sidebar is open, as every row is told.
 *
 * @property holding The key of the section that holds the current destination, or null where none does.
 * @property panel The key of the section whose column stands beside the rail, or null where none does.
 */
@Immutable
internal data class SidebarPlace(
    val selected: String?,
    val holding: String?,
    val expanded: Set<String>,
    val collapsed: Boolean,
    val flyout: SidebarFlyout,
    val panel: String?
)

/**
 * What a press on a row asks for: of the caller, after telling the theme's analytics, and of the sidebar itself for
 * the column a rail's section opens. [told] tells the analytics alone, of a rail's section that opened or closed.
 */
@Stable
internal class SidebarActions(
    val toggle: (SidebarItem) -> Unit,
    val select: (String) -> Unit,
    val panel: (String) -> Unit,
    val told: (section: String, open: Boolean) -> Unit
)

/**
 * The sidebar's actions, which always call what the caller asks for now and read which sections are open now: a row
 * is not built again when either changes.
 */
@Composable
private fun rememberSidebarActions(
    state: SidebarState,
    collapsed: Boolean,
    tag: String?,
    onPanel: (String) -> Unit
): SidebarActions {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val now by rememberUpdatedState(state)
    val rail by rememberUpdatedState(collapsed)
    val panel by rememberUpdatedState(onPanel)
    return remember(analytics, screen, tag) {
        val report: (String, Map<String, String>) -> Unit = { action, props ->
            analytics.track(PantrixUiEvent("Sidebar", action, testTag = tag, screen = screen, props = props))
        }
        SidebarActions(
            toggle = { section ->
                val open = now.expanded
                val wasOpen = section.key in open
                report(if (wasOpen) "collapse" else "expand", mapOf("section" to section.key))
                now.onExpandedChange(
                    when {
                        wasOpen -> open - section.key
                        now.singleExpanded -> setOf(section.key)
                        else -> open + section.key
                    }
                )
            },
            select = { key ->
                report("select", mapOf("destination" to key, "collapsed" to rail.toString()))
                now.onSelect(key)
            },
            panel = { key -> panel(key) },
            told = { section, open -> report(if (open) "expand" else "collapse", mapOf("section" to section)) }
        )
    }
}

/**
 * The groups' rows, one group under another with a line between them, or a group's title over it, in a column that
 * scrolls. A rail draws a line where the column draws a title.
 */
@Composable
private fun Rows(
    groups: List<SidebarGroup>,
    place: SidebarPlace,
    look: SidebarLook,
    actions: SidebarActions,
    modifier: Modifier
) {
    val spacing = PantrixTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pantrixVerticalScroll(rememberScrollState(), color = look.paint.quiet)
            .padding(vertical = spacing.sm)
    ) {
        groups.filter { it.items.isNotEmpty() }.forEachIndexed { index, group ->
            val title = group.title.takeIf { !place.collapsed }
            when {
                title != null -> GroupTitle(title, look, first = index == 0)
                index > 0 -> PantrixDivider(Modifier.padding(vertical = spacing.sm), color = look.paint.divider)
            }
            // By its key and not by its place: a row keeps what it remembers, how far its chevron has turned and
            // what it has open, when the rows above it change.
            group.items.forEach { item -> key(item.key) { TopLevelRow(item, place, look, actions) } }
        }
    }
}

/**
 * A group's title over its rows: in capitals by the rules of the theme's language, in the quiet colour, where a row's
 * content starts inside its fill. The first group's stands at the top of the column; a later one's has a step of room
 * over it.
 */
@Composable
private fun GroupTitle(
    title: String,
    look: SidebarLook,
    first: Boolean
) {
    val spacing = PantrixTheme.spacing
    val language = PantrixTheme.locale.languageTag
    val shown = remember(title, language) { title.uppercase(Locale.forLanguageTag(language)) }
    PantrixText(
        text = shown,
        style = look.title,
        color = look.paint.quiet,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .padding(
                start = look.style.horizontalPadding * 2,
                end = look.style.horizontalPadding * 2,
                top = if (first) spacing.xs else spacing.lg,
                bottom = spacing.xs
            )
            .semantics { heading() }
    )
}

/** A top-level row in the shape the sidebar is drawn in: a destination or a section, of the column or of the rail. */
@Composable
private fun TopLevelRow(
    item: SidebarItem,
    place: SidebarPlace,
    look: SidebarLook,
    actions: SidebarActions
) {
    val current = item.key == place.selected
    when {
        item.children.isEmpty() && place.collapsed -> RailDestination(item, current, look, actions.select)
        item.children.isEmpty() -> Destination(item, current, look, actions.select)
        place.collapsed -> RailSection(item, place, look, actions)
        else -> ColumnSection(item, place, look, actions)
    }
}

/** A section of the column: its own row, and under it its destinations while it is open. */
@Composable
private fun ColumnSection(
    item: SidebarItem,
    place: SidebarPlace,
    look: SidebarLook,
    actions: SidebarActions
) {
    val open = item.key in place.expanded
    Section(item, open, holds = item.key == place.holding, look, onToggle = { actions.toggle(item) })
    SectionsDestinations(item, place.selected, open, look, actions.select)
}

/**
 * A section's own row: its icon, its name and a chevron that turns as it opens. It is a button that says whether it
 * is open, and no destination: a press opens and closes it. While it [holds] the current destination its name is
 * written heavier, as the destination's is: closed, it still says where the app is.
 */
@Composable
private fun Section(
    item: SidebarItem,
    open: Boolean,
    holds: Boolean,
    look: SidebarLook,
    onToggle: () -> Unit
) {
    val paint = look.paint
    val ink = if (item.enabled) paint.content else paint.disabled
    val motion = PantrixTheme.motion
    val turn by animateFloatAsState(
        targetValue = if (open) HALF_TURN else 0f,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "SidebarChevron"
    )
    val source = remember { MutableInteractionSource() }
    val pressed = Modifier
        .clickable(source, pantrixPressIndicationWithColor(ink), item.enabled, role = Role.Button, onClick = onToggle)
        .disclosure(open = open, enabled = item.enabled, onExpand = onToggle)
    RowFrame(look.tagOf("Section", item), look, source, ink, pressed) {
        Label(item, ink, look, heavier = holds)
        SidebarBadge(item.badge)
        // Decorative: the row says whether it is open.
        PantrixIcon(
            imageVector = PantrixIcons.ChevronDown,
            contentDescription = null,
            modifier = Modifier.rotate(turn),
            size = look.style.iconSize.toDp(),
            tint = if (item.enabled) paint.quiet else paint.disabled
        )
    }
}

/**
 * An open section's destinations, under its row, each indented and with a tick from the line that runs down them.
 * They come and go with the theme's motion, and a closed section composes none of them.
 */
@Composable
private fun SectionsDestinations(
    section: SidebarItem,
    selected: String?,
    open: Boolean,
    look: SidebarLook,
    onSelect: (String) -> Unit
) {
    val motion = PantrixTheme.motion
    val millis = motion.duration(motion.normal)
    val easing = motion.standardEasing.curve
    AnimatedVisibility(
        visible = open,
        enter = expandVertically(tween(millis, easing = easing)) + fadeIn(tween(millis, easing = easing)),
        exit = shrinkVertically(tween(millis, easing = easing)) + fadeOut(tween(millis, easing = easing))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().guide(
                look.style,
                look.paint.divider,
                ticks = false,
                icon = look.style.iconSize.toDp()
            )
        ) {
            section.children.forEach { child ->
                Destination(child, child.key == selected, look, onSelect, inside = true)
            }
        }
    }
}

/**
 * A destination: a top-level one, or one [inside] a section, which starts further in and stands on the section's
 * line. The current one is filled, written heavier and selected for TalkBack. Beside a rail there is room for its
 * [detail], after its name.
 */
@Composable
internal fun Destination(
    item: SidebarItem,
    current: Boolean,
    look: SidebarLook,
    onSelect: (String) -> Unit,
    inside: Boolean = false,
    detail: Boolean = false
) {
    val (fill, ink) = look.paint.destination(current, item.enabled)
    val source = remember { MutableInteractionSource() }
    val pressed = Modifier.selectable(
        selected = current,
        interactionSource = source,
        indication = pantrixPressIndicationWithColor(ink),
        enabled = item.enabled,
        role = Role.Tab,
        onClick = { onSelect(item.key) }
    )
    val tick = if (inside) {
        Modifier.guide(
            look.style,
            look.paint.divider,
            ticks = true,
            icon = look.style.iconSize.toDp()
        )
    } else {
        Modifier
    }
    // The column's bar on its edge, where the style asks for it, as the rail draws its own.
    val marked = current && look.style.columnMarker == true
    val bar = if (marked) {
        Modifier.marker(look.paint.marker, look.style).checkContrast("Sidebar") {
            listOf(ContrastPair("marker on container", look.paint.marker, look.paint.container, ContrastNeed.Mark))
        }
    } else {
        Modifier
    }
    RowFrame(look.tagOf("Item", item), look, source, ink, pressed, tick.then(bar), fill, inside) {
        Label(item, ink, look, heavier = current)
        if (detail) Detail(item.detail, ink)
        SidebarBadge(item.badge)
    }
}

/** A row's number or state, after its name, where it has one. */
@Composable
internal fun Detail(
    text: String?,
    ink: Color
) {
    if (text != null) PantrixText(text = text, style = PantrixTheme.typography.footnote, color = ink, maxLines = 1)
}

/**
 * A row's frame: its fill inside the sidebar's padding, as tall as its level's rows are and never lower than
 * Android's touch target, with the focus ring, the pointer's mark and the press's inside it. The ring is inside the
 * fill's own edges: the rows stand one under another, and a ring around one would go under the fill of the next and
 * be cut where the rows scroll.
 *
 * The fill spans the sidebar whatever the row's level is; only what the row holds moves in. A fill as narrow as an
 * indented label would read as a second, smaller kind of row.
 */
@SuppressLint("ModifierParameter") // What a press on the row does, and what stands behind it.
@Composable
private fun RowFrame(
    tag: String?,
    look: SidebarLook,
    source: MutableInteractionSource,
    ink: Color,
    pressed: Modifier,
    behind: Modifier = Modifier,
    fill: Color = Color.Transparent,
    inside: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val style = look.style
    val platform = PantrixTheme.platform
    val shape = style.shape.toShape()
    val height = if (inside) style.childRowHeight else style.rowHeight
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(behind)
            .padding(horizontal = style.horizontalPadding)
            .pantrixTestTag(tag)
            .checkContrast("Sidebar") {
                // A row that cannot be pressed is drawn in the disabled colour, which no one is asked to read.
                if (ink == look.paint.disabled) return@checkContrast emptyList()
                val ground = if (fill.alpha > 0f) fill.compositeOver(look.paint.container) else look.paint.container
                listOf(ContrastPair("content on its fill", ink, ground, ContrastNeed.Text))
            }
            .heightIn(min = max(height, platform.minTouchTarget))
            .focusRing(source, shape, look.paint.ringOn(fill, ink), platform.focusRingWidth, inset = true)
            .clip(shape)
            .background(fill, shape)
            .underAPointer(source, ink)
            .then(pressed)
            .padding(start = style.horizontalPadding + style.indentOf(inside), end = style.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * A row's icon and its name, the name in the room the row has left: one line, cut where the room ends. A [heavier]
 * name is set a step heavier than the sidebar's type.
 */
@Composable
private fun RowScope.Label(
    item: SidebarItem,
    ink: Color,
    look: SidebarLook,
    heavier: Boolean = false
) {
    val style = look.style
    item.icon?.let {
        PantrixIcon(
            imageVector = it,
            contentDescription = null,
            size = style.iconSize.toDp(),
            tint = ink
        )
    }
    val type = look.text
    PantrixText(
        text = item.label,
        modifier = Modifier.weight(1f),
        style = if (heavier) type.copy(fontWeight = type.stepHeavier()) else type,
        color = ink,
        maxLines = 1,
        role = TextRole.Label
    )
}

/** The weight a step heavier than this type's: a weight of no type is the normal one. */
internal fun TextStyle.stepHeavier(): FontWeight =
    FontWeight(((fontWeight ?: FontWeight.Normal).weight + WEIGHT_STEP).coerceAtMost(FontWeight.Black.weight))

/** A step between two weights of a typeface: from medium to semibold, from semibold to bold. */
private const val WEIGHT_STEP = 100

/** How far what a row holds starts in from where a top-level row's does. */
private fun SidebarStyle.indentOf(inside: Boolean): Dp = if (inside) childIndent else 0.dp

/**
 * The line that says an open section's destinations are inside it, at the middle of where the section's icon is: the
 * line itself down the destinations' column, or, with [ticks], the tick from it to one destination, at the middle of
 * the destination's row. Both are drawn behind the rows, so the current destination's fill covers its piece of them.
 */
private fun Modifier.guide(
    style: SidebarStyle,
    color: Color,
    ticks: Boolean,
    icon: Dp
): Modifier = drawBehind {
    val fromStart = (style.horizontalPadding * 2 + icon / 2).toPx()
    val rtl = layoutDirection == LayoutDirection.Rtl
    val x = if (rtl) size.width - fromStart else fromStart
    val width = style.guideWidth.toPx()
    // A guide of no width is none: Compose would draw it a hairline wide.
    if (width <= 0f) return@drawBehind
    if (ticks) {
        val reach = style.iconGap.toPx()
        val middle = size.height / 2
        drawLine(color, Offset(x, middle), Offset(if (rtl) x - reach else x + reach, middle), width)
    } else {
        drawLine(color, Offset(x, 0f), Offset(x, size.height), width)
    }
}

private const val HALF_TURN = 180f
