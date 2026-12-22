package com.pantrixui.android.components.container.tab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.DEFAULT_MAX_COUNT
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.FocusGoesWithTheStop
import com.pantrixui.android.components.elements.selection.NO_PART
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.step
import com.pantrixui.android.components.elements.selection.stopFor
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIfElse
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * A badge on a tab of [PantrixTabs]: a count, or a dot where there is nothing to count.
 *
 * The badge comes after the tab's label, and takes its room from the label where the tab is narrow: a long label is
 * cut, and the badge is whole. It is a [PantrixBadge], as large as that is and in its colours, on a tab of any state.
 *
 * A screen reader hears [contentDescription] after the tab's label, as a part of the tab: "Inbox, 3 unread". A number
 * alone would say nothing of what it counts, so the badge is silent without one, which is right only where the label
 * says it already. It has no default for that reason: null is a decision.
 *
 * @property contentDescription What a screen reader says of the badge, after the tab's label, or null to say nothing.
 * @property count The number to show, or null for a dot. Above [maxCount] it reads that number and a plus, as a
 *   badge's does: `99+` unless told. A Long, as a log's entries can pass what an Int holds; the constructor that takes
 *   an Int makes the same badge. A count below zero is drawn as `0`.
 * @property tone The colour role the badge is filled from.
 * @property colors The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
 * @property maxCount The largest number that is written out, as [PantrixBadge]'s: a tab whose count runs into the
 *   hundreds, as a log's entries, raises it to `999` and reads `186` where `99+` would hide how many. It has to be
 *   positive, and a [compact] badge has none.
 * @property compact Whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and
 *   `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it
 *   is written whole, and [maxCount] does not cut it. A screen reader still hears [contentDescription].
 */
@Immutable
public class TabBadge(
    public val contentDescription: String?,
    public val count: Long? = null,
    public val tone: BadgeTone = BadgeTone.Danger,
    public val colors: BadgeColors? = null,
    public val maxCount: Int = DEFAULT_MAX_COUNT,
    public val compact: Boolean = false
) {
    init {
        require(maxCount > 0) { "maxCount must be positive, was $maxCount" }
    }

    /**
     * The badge of a count that is an Int, as most are: the same badge as the one of that count as a Long.
     *
     * @param contentDescription what a screen reader says of the badge, as [TabBadge.contentDescription].
     * @param count the number to show, or null for a dot, as [TabBadge.count].
     * @param tone the colour role the badge is filled from.
     * @param colors the badge's own colours, in place of its tone's.
     * @param maxCount the largest number that is written out, as [TabBadge.maxCount].
     * @param compact whether the count is written short, by the thousand, as [TabBadge.compact].
     */
    public constructor(
        contentDescription: String?,
        count: Int?,
        tone: BadgeTone = BadgeTone.Danger,
        colors: BadgeColors? = null,
        maxCount: Int = DEFAULT_MAX_COUNT,
        compact: Boolean = false
    ) : this(contentDescription, count?.toLong(), tone, colors, maxCount, compact)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TabBadge &&
            contentDescription == other.contentDescription && count == other.count && tone == other.tone &&
            colors == other.colors && maxCount == other.maxCount && compact == other.compact
    }

    override fun hashCode(): Int =
        arrayOf(contentDescription, count, tone, colors, maxCount, compact).contentHashCode()

    override fun toString(): String = "TabBadge(contentDescription=$contentDescription, count=$count, tone=$tone, " +
        "colors=$colors, maxCount=$maxCount, compact=$compact)"
}

/**
 * One tab of [PantrixTabs]: its label, an icon before it, a badge after it, and a key for automation.
 *
 * @property label The visible text, and the tab's name for a screen reader.
 * @property icon Drawn before the label, in the label's colour, or null for none.
 * @property enabled Whether the tab can be selected. A press does nothing on one that cannot, and the arrow keys skip
 *   it.
 * @property badge A count or a dot after the label, or null for none.
 * @property onClose Called to close the tab, as a document's: a cross at the tab's end, which takes no focus and is not
 *   read apart from the tab. A screen reader is offered closing among the tab's actions, and Delete closes the tab that
 *   has the focus. Null for a tab that cannot be closed.
 * @property unsaved Whether the tab's document has changes that are not saved: a dot at the tab's end, where its
 *   cross is, as an editor shows it. The cross takes the dot's place under a pointer and while the tab has the focus,
 *   and a press on the dot closes the tab as one on the cross does. A screen reader hears that the tab is unsaved,
 *   after its label.
 * @property tagKey The tab's automation key, the same in every language: the tab is `Tab_<tagKey>`, or `Tab_<index>`
 *   without one, inside the tag of a row that has a key: `Tabs_mail.Tab_inbox`.
 */
@Immutable
public class TabItem(
    public val label: String,
    public val icon: ImageVector? = null,
    public val enabled: Boolean = true,
    public val badge: TabBadge? = null,
    public val onClose: (() -> Unit)? = null,
    public val unsaved: Boolean = false,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TabItem &&
            label == other.label && icon == other.icon && enabled == other.enabled &&
            badge == other.badge && onClose == other.onClose && unsaved == other.unsaved && tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(label, icon, enabled, badge, onClose, unsaved, tagKey).contentHashCode()

    override fun toString(): String = "TabItem(label=$label, icon=$icon, enabled=$enabled, badge=$badge, " +
        "closes=${onClose != null}, unsaved=$unsaved, tagKey=$tagKey)"
}

/**
 * A row of tabs that switches between views of the same content: one is selected, and a mark slides to the one
 * selected next.
 *
 * What marks the selected tab is the style's [TabsStyle.indicator]: a line under it, a line over it, a pill behind it,
 * or its colour alone. The mark is where its tab is. It follows the tab when the row changes size, and slides only
 * when the selection changes: at once under reduced motion.
 *
 * The row is one stop for Tab, on the selected tab, as the WAI-ARIA tabs pattern has it. The arrow keys select the next
 * or the previous tab, the other way round in a right-to-left layout, and Home and End the first and the last; a tab
 * that is disabled is skipped. While a tab has the focus, the focus goes with the selection, whoever makes it: a key, a
 * press, or the app, as when a pager is swiped to the next view. A press on a tab asks for it, and the focus goes to
 * the row's one stop, the selected tab, where a press can take the focus. For a screen reader each tab is a tab that
 * says whether it is selected, in one group.
 *
 * A tab may carry a badge after its label, a count or a dot: [TabItem.badge]. A screen reader hears the badge's
 * description after the label, as a part of the tab.
 *
 * With [scrollable], each tab is as wide as its label and the row scrolls sideways. It opens on the selected tab, and
 * brings the one selected next to its middle, so that the tabs on both sides of it can be seen and pressed.
 *
 * A tab is at least as tall as Android's touch target, whatever the style's height and the density say. The row
 * has no fill of its own: it sits on the page or on a surface, and its labels read on both. The tabs are only the row:
 * the view that [selectedIndex] stands for is the app's, below it.
 *
 * @param tabs the tabs, in order.
 * @param selectedIndex the selected tab's index. Outside [tabs], no tab is selected and no mark is drawn.
 * @param onSelect called with the index of the tab the user chose, by a press or by the keys, whether or not it is
 *   selected already. The row selects nothing by itself: a tab is selected when [selectedIndex] says so.
 * @param modifier the row's modifier. The row fills the width it is given.
 * @param scrollable false shares the row's width between the tabs. True makes each as wide as its label, at least the
 *   style's `minTabWidth`, in a row that scrolls sideways and keeps the selected tab in its middle.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this row's own colours: the ones it sets, with the theme's for the rest. A disabled tab keeps the
 *   theme's.
 * @param trailing what stands right after the last tab, in the row and scrolled with it: a button that opens a new
 *   tab. Null for nothing.
 * @param tagKey the row's automation key: the row is `Tabs_<tagKey>`, and its tabs are named inside it,
 *   `Tabs_<tagKey>.Tab_<key>`, so that two rows with the same tabs are told apart. A selection is reported as a `Tabs`
 *   event that carries the tab's index and whether a press or a key chose it, and never its label.
 */
@PantrixComponent(
    name = "Tabs",
    category = "container",
    description = "A row of tabs that switches between views of the same content, one selected; the arrow keys move " +
        "the selection.",
    keywords = ["tab row", "tab strip", "tabbed view", "tab layout", "page tabs", "top tabs"]
)
@PantrixExample(
    title = "Views of one account",
    code = """
var tab by rememberSaveable { mutableIntStateOf(0) }
Column {
    PantrixTabs(
        tabs = listOf(
            TabItem(stringResource(R.string.overview), tagKey = "overview"),
            TabItem(stringResource(R.string.activity), tagKey = "activity"),
            TabItem(stringResource(R.string.settings), tagKey = "settings")
        ),
        selectedIndex = tab,
        onSelect = { tab = it },
        tagKey = "account"
    )
    when (tab) {
        0 -> AccountOverview()
        1 -> AccountActivity()
        else -> AccountSettings()
    }
}
"""
)
@PantrixExample(
    title = "Many categories in a row that scrolls",
    code = """
PantrixTabs(
    tabs = categories.map { TabItem(it.name, icon = it.icon, tagKey = it.id) },
    selectedIndex = categories.indexOf(current),
    onSelect = { current = categories[it] },
    scrollable = true,
    tagKey = "categories"
)
"""
)
@PantrixExample(
    title = "A count on a tab, which a screen reader hears after its label",
    code = """
PantrixTabs(
    tabs = listOf(
        TabItem(stringResource(R.string.all), tagKey = "all"),
        TabItem(
            label = stringResource(R.string.unread),
            tagKey = "unread",
            badge = TabBadge(
                contentDescription = pluralStringResource(R.plurals.unread_messages, unread, unread),
                count = unread
            )
        )
    ),
    selectedIndex = tab,
    onSelect = { tab = it },
    tagKey = "inbox"
)
"""
)
@PantrixExample(
    title = "A pill for the selected tab, as a segmented control has",
    code = """
PantrixTabs(
    tabs = listOf(
        TabItem(stringResource(R.string.day), tagKey = "day"),
        TabItem(stringResource(R.string.week), tagKey = "week"),
        TabItem(stringResource(R.string.month), tagKey = "month")
    ),
    selectedIndex = period.ordinal,
    onSelect = { period = Period.entries[it] },
    style = TabsStyle(indicator = TabIndicator.Pill),
    tagKey = "period"
)
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
val success = PantrixTheme.colors.success
PantrixTabs(
    tabs = views,
    selectedIndex = view,
    onSelect = { view = it },
    colors = TabsColors(selectedContent = success.color, indicator = success.color),
    tagKey = "account"
)
"""
)
@Composable
public fun PantrixTabs(
    tabs: List<TabItem>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    style: TabsStyle? = null,
    colors: TabsColors? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    tagKey: String? = null
) {
    PantrixTabs(
        tabs = tabs,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        modifier = modifier,
        scrollable = scrollable,
        style = style,
        colors = colors,
        tagKey = tagKey,
        trailing = trailing,
        touchTarget = PantrixTheme.platform.minTouchTarget
    )
}

/**
 * [PantrixTabs], with tabs no lower than [touchTarget] whatever their style says: Android's touch target, or none
 * where a control lays its tabs out lower and leaves a touch beside a tab to Compose, which reaches the nearest one.
 */
@Composable
internal fun PantrixTabs(
    tabs: List<TabItem>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier,
    scrollable: Boolean,
    style: TabsStyle?,
    colors: TabsColors?,
    tagKey: String?,
    touchTarget: Dp,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val resolved = PantrixTheme.style(TabsStyle, style)
    val indicator = resolved.indicator ?: TabIndicator.Underline
    // A pill is filled with the primary role's container, which the label then sits on; a line is the role's colour.
    val own = colors.orTheme(pill = indicator == TabIndicator.Pill)
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val tag = rememberPantrixTestTag("Tabs", tagKey = tagKey)
    val focusRequesters = remember(tabs.size) { List(tabs.size) { FocusRequester() } }
    val bounds = remember(tabs.size) { List<TabBounds?>(tabs.size) { null }.toMutableStateList() }
    val slide = remember { MarkSlide() }
    val scroll = rememberScrollState()
    var focused by remember { mutableStateOf(false) }
    val tabStop = tabs.stopFor(selectedIndex) { it.enabled }
    // A tab that is not the stop cannot take the focus by itself: the stop takes it, and the focus goes on from there
    // with the selection.
    val select = rememberTabSelect(onSelect, tag) {
        if (focusRequesters.getOrNull(tabStop)?.requestFocus() == true) focused = true
    }

    FocusGoesWithTheStop(focusRequesters, tabStop, focused)
    MarkSlidesToTheSelection(slide, selectedIndex)
    if (scrollable) SelectedTabInTheMiddle(scroll, bounds, selectedIndex, resolved.edgePadding)

    Box(
        modifier = modifier
            .pantrixTestTag(tag).checkContrast("Tabs") { own.readablePairs(pill = indicator == TabIndicator.Pill) }
            .fillMaxWidth()
            .onFocusChanged { focused = it.hasFocus }
            // Under the whole row, and under the mark. A row of pills is a control of its own, and draws none.
            .hairline(own.divider, resolved.dividerWidth, visible = indicator != TabIndicator.Pill)
    ) {
        Row(
            modifier = Modifier
                .thenIfElse(
                    condition = scrollable,
                    ifTrue = { horizontalScroll(scroll).padding(horizontal = resolved.edgePadding) },
                    ifFalse = { fillMaxWidth() }
                )
                .selectableGroup()
                // After the padding, so that the mark is drawn where the tabs are placed.
                .mark(slide, bounds, selectedIndex, indicator, resolved, own.indicator),
            horizontalArrangement = Arrangement.spacedBy(resolved.gap.takeOrElse { 0.dp }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    tab = tab,
                    tag = rememberPartTestTag(tag, tagKey, "Tab", tab.tagKey ?: index.toString()),
                    selected = index == selectedIndex,
                    tabStop = index == tabStop,
                    scrollable = scrollable,
                    style = resolved,
                    colors = own,
                    touchTarget = touchTarget,
                    focusRequester = focusRequesters[index],
                    onPlaced = { placed -> if (bounds[index] != placed) bounds[index] = placed },
                    onClick = { select(index, VIA_CLICK) },
                    onKey = { key -> tabs.keyed(key, from = index, ltr = ltr) { select(it, VIA_KEY) } }
                )
            }
            trailing?.invoke(this)
        }
    }
}

/**
 * One tab: a selectable area as tall as the style says and no shorter than [touchTarget], with the icon, the label
 * and the badge in its middle, the first two in the colour of what the tab is.
 *
 * The tab is one node for a screen reader, which reads what is in it in order: the label, and then the badge's
 * description. The icon says nothing, and neither does a badge without a description.
 *
 * @param scrollable whether the tab is as wide as what is in it, in a row that scrolls, or shares the row's width
 *   with the others.
 */
@Composable
private fun RowScope.Tab(
    tab: TabItem,
    tag: String?,
    selected: Boolean,
    tabStop: Boolean,
    scrollable: Boolean,
    style: TabsStyle,
    colors: TabsColors,
    touchTarget: Dp,
    focusRequester: FocusRequester,
    onPlaced: (TabBounds) -> Unit,
    onClick: () -> Unit,
    onKey: (Key) -> Boolean
) {
    val source = remember { MutableInteractionSource() }
    val theme = PantrixTheme.colors
    val platform = PantrixTheme.platform
    // A tab has no fill of its own: the label of one that cannot be chosen is a disabled text on whatever the tabs
    // stand on, and its icon is drawn with it.
    val content = when {
        !tab.enabled -> theme.textDisabled
        selected -> colors.selectedContent
        else -> colors.unselectedContent
    }
    val width = if (scrollable) Modifier.widthIn(min = style.minTabWidth) else Modifier.weight(1f)
    val place = remember { TabPlace() }
    // A pill is behind the whole tab whatever the style says: it is the tab's fill.
    val byContent = style.indicatorWidth == TabIndicatorWidth.Content && style.indicator != TabIndicator.Pill

    Row(
        modifier = width
            .pantrixTestTag(tag)
            .checkName("Tab", tab.label)
            .onPlaced { coordinates ->
                place.tab = TabBounds(coordinates.positionInParent().x, coordinates.size.width.toFloat())
                place.tabCoordinates = coordinates
                onPlaced(place.marked(byContent))
            }
            // The style's height is the least a tab is tall, and the touch target a floor under it: a compact
            // density, or a style of the app's own, makes the row tighter and never harder to hit.
            .heightIn(min = maxOf(style.height, touchTarget))
            .focusRequester(focusRequester)
            // One stop for Tab: the arrow keys reach the others.
            .focusProperties { canFocus = tabStop }
            .tabKeys(tab.onClose, onKey)
            .closedByAScreenReader(tab.onClose)
            .unsavedForAScreenReader(tab.unsaved)
            // Inside the tab: tabs sit edge to edge, and a ring outside one would run over its neighbours.
            .focusRing(source, RectangleShape, focusRingWhereItStands(), platform.focusRingWidth, inset = true)
            .underAPointer(source, content)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(content),
                enabled = tab.enabled,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = style.horizontalPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // What the tab holds, in a row of its own, so that a line as wide as it knows where it is.
        val placed = Modifier.onPlaced { coordinates ->
            // From the tab's own edge, its padding with it: where the content sits in the row the tab is placed in.
            val inTab = place.tabCoordinates?.takeIf { it.isAttached }?.localPositionOf(coordinates, Offset.Zero)?.x
            place.content = TabBounds(inTab ?: coordinates.positionInParent().x, coordinates.size.width.toFloat())
            onPlaced(place.marked(byContent))
        }
        TabWords(tab, selected, scrollable, style, content, source, placed)
    }
}

/**
 * What a tab holds, in [content]'s colour: its icon, its label in the style's type for a tab [selected] or not, its
 * badge and its end, in a row of their own that tells where it is by its [modifier].
 */
@Composable
@Suppress("LongParameterList") // The tab, its state, its look, and where what it holds is told.
private fun RowScope.TabWords(
    tab: TabItem,
    selected: Boolean,
    scrollable: Boolean,
    style: TabsStyle,
    content: Color,
    source: MutableInteractionSource,
    modifier: Modifier
) {
    Row(
        modifier = (if (scrollable) Modifier else Modifier.weight(1f, fill = false)).then(modifier),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tab.icon?.let { icon ->
            PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize.toDp(), tint = content)
        }
        PantrixText(
            text = tab.label,
            // In a tab that shares the row's width the label is measured last and takes what the badge leaves: too
            // long for its tab, it is the label that is cut. A tab that scrolls is as wide as what is in it, and a
            // weight there would hold the label to the least the tab is wide.
            modifier = if (scrollable) Modifier else Modifier.weight(1f, fill = false),
            style = style.label(selected),
            color = content,
            maxLines = 1,
            role = TextRole.Label
        )
        tab.badge?.let { TabBadgeMark(it) }
        TabEnd(tab, source, style, content)
    }
}

/**
 * Where a tab is in its row and where what it holds is in the tab, as each was placed last: the place its mark is
 * drawn at.
 */
private class TabPlace {
    var tab: TabBounds? = null
    var content: TabBounds? = null

    /** The tab's own coordinates, outside its padding: what the content's place is told from. */
    var tabCoordinates: LayoutCoordinates? = null

    /** The tab's place, or what it holds where the mark is [byContent], once both are known. */
    fun marked(byContent: Boolean): TabBounds {
        val whole = tab ?: TabBounds(0f, 0f)
        val inside = content
        return if (byContent && inside != null) TabBounds(whole.left + inside.left, inside.width) else whole
    }
}

/** A tab's badge, after its label: the [PantrixBadge] [badge] describes, its count written as the badge says. */
@Composable
private fun TabBadgeMark(badge: TabBadge) {
    PantrixBadge(
        count = badge.count,
        maxCount = badge.maxCount,
        tone = badge.tone,
        colors = badge.colors,
        contentDescription = badge.contentDescription,
        compact = badge.compact
    )
}

/**
 * What stands at a tab's end: its cross where it can be closed, and the dot of a tab that is unsaved, in the cross's
 * place until a pointer is over the tab or the tab has the focus.
 */
@Composable
private fun TabEnd(
    tab: TabItem,
    source: MutableInteractionSource,
    style: TabsStyle,
    content: Color
) {
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val close = tab.onClose
    when {
        close != null -> CloseCross(close, style, content, tab.enabled, dot = tab.unsaved && !hovered && !focused)

        tab.unsaved -> Box(modifier = Modifier.size(style.iconSize.toDp()), contentAlignment = Alignment.Center) {
            UnsavedDot(style, content)
        }
    }
}

/** The dot of a tab that is unsaved, in its [content] colour: drawn, so that it is no node of its own. */
@Composable
private fun UnsavedDot(
    style: TabsStyle,
    content: Color
) {
    Box(Modifier.size(style.iconSize.toDp() * DOT_SHARE).drawBehind { drawCircle(content) })
}

/**
 * The cross that closes a tab, at its end: its icon in the tab's colour, a circle lit under a pointer and a press. It
 * takes no focus and is not read apart from the tab: the tab offers closing among its actions, and Delete runs it.
 *
 * @param dot whether an unsaved tab's dot stands in the cross's place, and is pressed as the cross is.
 */
@Composable
private fun CloseCross(
    onClose: () -> Unit,
    style: TabsStyle,
    content: Color,
    enabled: Boolean,
    dot: Boolean
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(style.iconSize.toDp())
            .clip(CircleShape)
            .underAPointer(source, content)
            .focusProperties { canFocus = false }
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(content),
                enabled = enabled,
                role = Role.Button,
                onClick = onClose
            )
            .semantics { hideFromAccessibility() },
        contentAlignment = Alignment.Center
    ) {
        if (dot) {
            UnsavedDot(style, content)
        } else {
            PantrixIcon(
                imageVector = PantrixIcons.Close,
                contentDescription = null,
                size = style.iconSize.toDp() * CROSS_SHARE,
                tint = content
            )
        }
    }
}

/**
 * What a key pressed on a tab does: Delete closes a tab given [onClose], and the arrows, Home and End are [onKey]'s,
 * which says whether it took the key.
 */
private fun Modifier.tabKeys(
    onClose: (() -> Unit)?,
    onKey: (Key) -> Boolean
): Modifier = onPreviewKeyEvent { event ->
    val down = event.type == KeyEventType.KeyDown
    val close = onClose?.takeIf { down && event.key == Key.Delete }
    close?.invoke()
    close != null || (down && onKey(event.key))
}

/**
 * Whether [key], pressed on the tab at [from], goes to a tab: the one it goes to is chosen by [select] where it is
 * another.
 */
private fun List<TabItem>.keyed(
    key: Key,
    from: Int,
    ltr: Boolean,
    select: (Int) -> Unit
): Boolean {
    val target = keyTarget(key, from = from, ltr = ltr)
    if (target != NO_PART && target != from) select(target)
    return target != NO_PART
}

/** Tells a screen reader, after the tab's label, that the tab is unsaved, in the theme's word for it. */
@Composable
private fun Modifier.unsavedForAScreenReader(unsaved: Boolean): Modifier {
    if (!unsaved) return this
    val word = PantrixTheme.strings.unsaved
    return semantics { stateDescription = word }
}

/** Offers a screen reader closing the tab, under the theme's word for it, where the tab can be closed. */
@Composable
private fun Modifier.closedByAScreenReader(onClose: (() -> Unit)?): Modifier {
    if (onClose == null) return this
    val close = PantrixTheme.strings.close
    return semantics {
        customActions = listOf(
            CustomAccessibilityAction(close) {
                onClose()
                true
            }
        )
    }
}

/** How large a tab's cross is drawn, as a share of its icon's room: a cross reads smaller than an icon. */
private const val CROSS_SHARE = 0.75f

/** How large an unsaved tab's dot is, as a share of its icon's room: a mark, smaller than the cross. */
private const val DOT_SHARE = 0.4f

/**
 * What choosing a tab does: the choice is reported, by the tab's place and how it was chosen, and given to the app.
 *
 * A press first takes the focus to the row, through [takeFocus], where a tab can take the focus: while a keyboard is
 * in use. The arrow keys then carry on from the tab the pointer chose, and not from wherever the focus was left.
 */
@Composable
private fun rememberTabSelect(
    onSelect: (index: Int) -> Unit,
    tag: String?,
    takeFocus: () -> Unit
): (index: Int, via: String) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentTakeFocus by rememberUpdatedState(takeFocus)
    return remember(tag, screen, analytics) {
        { index, via ->
            if (via == VIA_CLICK) currentTakeFocus()
            analytics.track(
                PantrixUiEvent(
                    component = "Tabs",
                    action = "select",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("index" to index.toString(), "via" to via)
                )
            )
            currentOnSelect(index)
        }
    }
}

/** Starts the mark's slide whenever the selection changes: at once where the theme has no motion. */
@Composable
private fun MarkSlidesToTheSelection(
    slide: MarkSlide,
    selectedIndex: Int
) {
    val motion = PantrixTheme.motion
    LaunchedEffect(selectedIndex) {
        val millis = motion.duration(motion.normal)
        slide.slideTo(selectedIndex, if (millis > 0) tween(millis, easing = motion.standardEasing.curve) else null)
    }
}

/**
 * Keeps the selected tab of a row that scrolls in the row's middle, as far as the row's ends allow.
 *
 * A tab brought only just into view sits at the row's edge with the next one hidden, and nothing says there is a next
 * one. In the middle it shows its neighbours on both sides. The row opens there without moving, and glides to each
 * tab selected after that: at once where the theme has no motion.
 */
@Composable
private fun SelectedTabInTheMiddle(
    scroll: ScrollState,
    bounds: List<TabBounds?>,
    selectedIndex: Int,
    edgePadding: Dp
) {
    val motion = PantrixTheme.motion
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val edge = with(LocalDensity.current) { edgePadding.toPx() }
    val opened = remember { booleanArrayOf(false) }
    LaunchedEffect(selectedIndex, bounds, rtl, edge) {
        // Both are known once the row has been laid out. A selection outside the tabs has no place to wait for.
        val tab = snapshotFlow { bounds.getOrNull(selectedIndex) }.filterNotNull().first()
        val viewport = snapshotFlow { scroll.viewportSize }.first { it > 0 }
        // The row scrolls from where its lines start: its right end, in a right-to-left layout.
        val middle = edge + tab.left + tab.width / 2
        val fromStart = if (rtl) scroll.maxValue + viewport - middle else middle
        val target = (fromStart - viewport / 2f).roundToInt().coerceIn(0, scroll.maxValue)
        val millis = motion.duration(motion.normal)
        val glide = opened[0] && millis > 0
        scroll.moveTo(target, if (glide) tween(millis, easing = motion.standardEasing.curve) else null)
        opened[0] = true
    }
}

/**
 * Scrolls to [target]: gliding as [spec] says, or at once without one.
 *
 * It scrolls with the priority of the user's own scrolling. A tab that takes the focus is brought into view by the
 * focus as well, only just and at the default priority, and at that priority the two would stop each other half way:
 * a tab reached with End would end against the row's edge. A drag by the user still takes the row over.
 */
private suspend fun ScrollState.moveTo(
    target: Int,
    spec: AnimationSpec<Float>?
) {
    scroll(MutatePriority.UserInput) {
        val distance = (target - value).toFloat()
        if (spec == null) {
            scrollBy(distance)
        } else {
            var done = 0f
            animate(initialValue = 0f, targetValue = distance, animationSpec = spec) { now, _ ->
                done += scrollBy(now - done)
            }
        }
    }
}

/**
 * Where the mark of the selected tab is, frame by frame.
 *
 * The mark is drawn at its tab's place as that place is in the frame being drawn, so it is there from the first frame
 * and stays on its tab while the row changes size. When the selection changes, it slides from where it was drawn last
 * to the new tab's place; a selection that changes again on the way starts the next slide from where the mark has got
 * to.
 */
@Stable
private class MarkSlide {
    /** The selection the slide has caught up with. Until it has caught up, the mark holds where it was drawn last. */
    private var selection by mutableIntStateOf(UNSEEN)

    /** Where the slide under way started, or null when there is none. */
    private var from by mutableStateOf<TabBounds?>(null)
    private val progress = Animatable(1f)

    /** Where the mark was drawn last, or null when none was. Written while drawing, and read when a slide starts. */
    private var drawn: TabBounds? = null

    /** Where to draw the mark in this frame, given the place of the tab [selected] now, or null to draw none. */
    fun markAt(
        selected: Int,
        target: TabBounds?
    ): TabBounds? {
        val start = from
        // Between the frame that changes the selection and the one that starts the slide, the mark waits where it is.
        val waiting = selection != selected
        val mark = when {
            target == null -> null
            waiting -> drawn ?: target
            start == null -> target
            else -> start.towards(target, progress.value)
        }
        drawn = mark
        return mark
    }

    /** Slides the mark to the tab [selected] as [spec] says: at once without one, or when no mark is drawn yet. */
    suspend fun slideTo(
        selected: Int,
        spec: AnimationSpec<Float>?
    ) {
        if (spec == null || selection == UNSEEN || drawn == null) {
            progress.snapTo(1f)
            from = null
            selection = selected
        } else {
            // Set back before the selection is taken up: taken up first, the mark would be drawn for a frame at the
            // end of a slide that has not begun.
            progress.snapTo(0f)
            from = drawn
            selection = selected
            progress.animateTo(1f, spec)
            from = null
        }
    }
}

/** Draws the mark of the selected tab with the row: a pill behind the tabs, a line over them. */
private fun Modifier.mark(
    slide: MarkSlide,
    bounds: List<TabBounds?>,
    selectedIndex: Int,
    indicator: TabIndicator,
    style: TabsStyle,
    color: Color
): Modifier = drawWithContent {
    val mark = slide.markAt(selectedIndex, bounds.getOrNull(selectedIndex))
    val behind = indicator == TabIndicator.Pill
    if (mark != null && behind) drawMark(indicator, mark, style, color)
    drawContent()
    if (mark != null && !behind) drawMark(indicator, mark, style, color)
}

/** Draws the mark at [at], as [indicator] has it. */
private fun DrawScope.drawMark(
    indicator: TabIndicator,
    at: TabBounds,
    style: TabsStyle,
    color: Color
) {
    when (indicator) {
        TabIndicator.Underline -> drawMarkLine(at, style.indicatorHeight.toPx(), color, under = true)
        TabIndicator.Top -> drawMarkLine(at, style.indicatorHeight.toPx(), color, under = false)
        TabIndicator.Pill -> drawMarkPill(at, style.indicatorPadding.toPx(), color)
        TabIndicator.None -> Unit
    }
}

/** A line along the row's bottom edge when [under], and its top edge otherwise, rounded where it faces the tabs. */
private fun DrawScope.drawMarkLine(
    at: TabBounds,
    thickness: Float,
    color: Color,
    under: Boolean
) {
    val top = if (under) size.height - thickness else 0f
    val round = CornerRadius(thickness)
    val line = RoundRect(
        left = at.left,
        top = top,
        right = at.left + at.width,
        bottom = top + thickness,
        topLeftCornerRadius = if (under) round else CornerRadius.Zero,
        topRightCornerRadius = if (under) round else CornerRadius.Zero,
        bottomLeftCornerRadius = if (under) CornerRadius.Zero else round,
        bottomRightCornerRadius = if (under) CornerRadius.Zero else round
    )
    drawPath(Path().apply { addRoundRect(line) }, color)
}

/** A pill over the tab's place, [inset] from it on every side and as round as it is tall. */
private fun DrawScope.drawMarkPill(
    at: TabBounds,
    inset: Float,
    color: Color
) {
    val height = (size.height - 2 * inset).coerceAtLeast(0f)
    drawRoundRect(
        color = color,
        topLeft = Offset(at.left + inset, inset),
        size = Size((at.width - 2 * inset).coerceAtLeast(0f), height),
        cornerRadius = CornerRadius(height / 2)
    )
}

/** A hairline [width] thick along the bottom edge, as a divider is drawn, when [visible]: none of no width. */
private fun Modifier.hairline(
    color: Color,
    width: Dp,
    visible: Boolean
): Modifier = drawBehind {
    val stroke = width.toPx()
    if (visible && stroke > 0f && size.height >= stroke) {
        drawRect(color, topLeft = Offset(0f, size.height - stroke), size = Size(size.width, stroke))
    }
}

/**
 * The tab a [key] pressed on the tab at [from] selects, or [NO_PART] for a key the tabs do not use. The arrows run with
 * the reading direction, so the right arrow is the previous tab right to left.
 */
private fun List<TabItem>.keyTarget(
    key: Key,
    from: Int,
    ltr: Boolean
): Int = when (key) {
    Key.DirectionRight -> step(from, if (ltr) 1 else -1) { it.enabled }
    Key.DirectionLeft -> step(from, if (ltr) -1 else 1) { it.enabled }
    Key.MoveHome -> indexOfFirst { it.enabled }
    Key.MoveEnd -> indexOfLast { it.enabled }
    else -> NO_PART
}

/** Where a tab is placed in its row, in pixels. */
private data class TabBounds(
    val left: Float,
    val width: Float
) {
    /** This place moved [fraction] of the way to [stop]. */
    fun towards(
        stop: TabBounds,
        fraction: Float
    ): TabBounds = TabBounds(
        left = left + (stop.left - left) * fraction,
        width = width + (stop.width - width) * fraction
    )
}

/** The selection a slide has caught up with before it has seen any: an index no row has. */
private const val UNSEEN = Int.MIN_VALUE

private const val VIA_CLICK = "click"
private const val VIA_KEY = "key"

/**
 * What tabs in these colours are read by: the labels on what the tabs stand on, and the chosen tab's label on its pill
 * where the mark is a pill, or the label and the mark on the ground where the mark is a line.
 */
private fun TabsColors.readablePairs(pill: Boolean): List<ContrastPair> {
    val ground = Color.Transparent
    val chosen = if (pill) {
        listOf(ContrastPair("selectedContent on indicator", selectedContent, indicator, ContrastNeed.Text))
    } else {
        listOf(
            ContrastPair("selectedContent on its ground", selectedContent, ground, ContrastNeed.Text),
            ContrastPair("indicator on its ground", indicator, ground, ContrastNeed.Mark)
        )
    }
    return chosen + ContrastPair("unselectedContent on its ground", unselectedContent, ground, ContrastNeed.Text)
}
