package com.pantrixui.android.components.navigation.breadcrumb

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.laidOutAsItsIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * One page of a [PantrixBreadcrumb]'s trail.
 *
 * @property key What the trail's `onSelect` reports when the page is pressed. It is the same in every language, so a
 *   translated screen still knows which page was asked for.
 * @property label The page's name, as it is written and as TalkBack says it.
 * @property icon A picture of the page before its name, as a house before the first page of a trail.
 * @property iconOnly Whether the page is shown by its [icon] alone. Its [label] is then what TalkBack says of it, and
 *   what the menu of folded pages writes beside the icon. A page without an icon is written whatever this says.
 * @property tagKey The page's automation key, the same in every language, where it is to be another than [key]: the
 *   page is `Item_<tagKey>`, inside the tag of a trail that has a key, as `Breadcrumb_docs.Item_components`.
 */
@Immutable
public class BreadcrumbItem(
    public val key: String,
    public val label: String,
    public val icon: ImageVector? = null,
    public val iconOnly: Boolean = false,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is BreadcrumbItem && key == other.key && label == other.label && icon == other.icon &&
            iconOnly == other.iconOnly && tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(key, label, icon, iconOnly, tagKey).contentHashCode()

    override fun toString(): String =
        "BreadcrumbItem(key=$key, label=$label, icon=${icon?.name}, iconOnly=$iconOnly, tagKey=$tagKey)"
}

/**
 * The trail of pages above the one on screen, each a link back to it, ending in the page on screen.
 *
 * The pages above are links, underlined and announced as links; the last one is the page on screen, a text whose
 * state TalkBack says is the current page. A page may have an icon before its name, or in its place: a page shown by
 * its icon alone is a button named by the page. The marks between the pages point the way the trail is read, and say
 * nothing to TalkBack: arrows, or slashes where the style's `separator` chooses them. The row is one group, named a
 * breadcrumb in the theme's language.
 *
 * A trail is one line, as tall as Android's touch target at the least, and as wide as its pages: it starts where
 * the text under it starts. It never wraps. Where the row is too narrow for all of it, the pages after the first
 * fold away, as few of them as it takes, into a button that opens them as a menu: the trail keeps its first page,
 * where it began, and its last ones, where it is. Where the first page and the last do not fit beside that button
 * either, the longest names are cut to one width, and a short one keeps all of its own. The trail asks for that
 * folded form as its least width; where a parent gives it less even so, as a row does to a child it weighs, the
 * names give way first and the trail is cut at its own end: it never draws over what stands beside it.
 *
 * [maxItems] folds a trail that would fit, too: a row never shows more pages than that. A page chosen in the menu is
 * reported as one pressed in the row is.
 *
 * @param items the trail from its top, ending in the page on screen.
 * @param onSelect told the key of a page that is pressed, in the row or in the menu: never the last one's, which is
 *   where the app is.
 * @param modifier applied to the row.
 * @param maxItems the most pages the row shows, whatever room it has: at least two.
 * @param textStyle the type the pages are set in: the theme's `label` unless given.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param tagKey a locale-independent key for automation: the row's tag is `Breadcrumb_<tagKey>`, and its pages and
 *   the button that shows the folded ones are named inside it, `Breadcrumb_<tagKey>.Item_<page's key>` and
 *   `Breadcrumb_<tagKey>.More_pages`. The menu is `Menu_<tagKey>_more`, with a row for each folded page.
 */
@PantrixComponent(
    name = "Breadcrumb",
    category = "navigation",
    description = "The trail of pages above the one on screen, each a link back to it, ending in the page on screen; " +
        "a trail too long for its row folds its middle into a menu.",
    keywords = ["breadcrumbs", "trail", "path", "location", "hierarchy navigation", "crumbs"]
)
@PantrixExample(
    title = "Over a page of the documentation",
    code = """
PantrixBreadcrumb(
    items = listOf(
        BreadcrumbItem(key = "home", label = stringResource(R.string.home)),
        BreadcrumbItem(key = "components", label = stringResource(R.string.components)),
        BreadcrumbItem(key = "breadcrumb", label = stringResource(R.string.breadcrumb))
    ),
    onSelect = { key -> onOpen(key) },
    tagKey = "docs"
)
"""
)
@PantrixExample(
    title = "Folders, the first shown by its icon alone and never more than four in the row",
    code = """
PantrixBreadcrumb(
    items = listOf(BreadcrumbItem(key = "root", label = rootName, icon = PantrixIcons.Folder, iconOnly = true)) +
        folders.map { BreadcrumbItem(key = it.id, label = it.name) },
    onSelect = onOpenFolder,
    maxItems = 4,
    tagKey = "folders"
)
"""
)
@Composable
public fun PantrixBreadcrumb(
    items: List<BreadcrumbItem>,
    onSelect: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    maxItems: Int = Int.MAX_VALUE,
    textStyle: TextStyle = PantrixTheme.typography.label,
    style: BreadcrumbStyle? = null,
    colors: BreadcrumbColors? = null,
    tagKey: String? = null
) {
    requireARowOfTwo(maxItems)
    requireOneKeyEach(items)
    val look = BreadcrumbLook(PantrixTheme.style(BreadcrumbStyle, style), colors.orTheme(), textStyle)
    val named = PantrixTheme.strings.breadcrumb
    val tag = rememberPantrixTestTag("Breadcrumb", tagKey = tagKey)
    val report = reported(onSelect, tag)
    TrailRow(
        items = items,
        maxItems = maxItems,
        look = look,
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("Breadcrumb") {
                listOf(
                    ContrastPair("link on its ground", look.colors.link, Color.Transparent, ContrastNeed.Text),
                    ContrastPair("current on its ground", look.colors.current, Color.Transparent, ContrastNeed.Text)
                )
            }
            // The trail is one group with a name, read in its own order.
            .semantics {
                isTraversalGroup = true
                contentDescription = named
            }
    ) { trail ->
        trail.shown.forEachIndexed { place, item ->
            if (place > 0) Separator(look)
            if (place == 1 && trail.folded.isNotEmpty()) {
                FoldedPages(
                    pages = trail.folded,
                    look = look,
                    tag = rememberPartTestTag(tag, tagKey, part = "More", key = "pages"),
                    menuKey = tagKey?.let { key -> derivedTagKey(key, "more") },
                    onSelect = { key -> report(key, true) }
                )
                Separator(look)
            }
            val itemTag = rememberPartTestTag(tag, tagKey, part = "Item", key = item.tagKey ?: item.key)
            if (place == trail.shown.lastIndex) {
                CurrentPage(item, look, itemTag)
            } else {
                PageLink(item, look, itemTag) { report(item.key, false) }
            }
        }
    }
}

/** What a trail is drawn with: its style, its colours and the type of its pages. */
@Immutable
private data class BreadcrumbLook(
    val style: BreadcrumbStyle,
    val colors: BreadcrumbColors,
    val textStyle: TextStyle
)

/** A trail as its row shows it: the pages that are [shown], and those [folded] away after the first of them. */
@Immutable
internal data class FoldedTrail(
    val shown: List<BreadcrumbItem>,
    val folded: List<BreadcrumbItem>
)

/**
 * This trail in a row of [most] pages at the most: all of it where it fits, and otherwise its first page and its
 * last ones, with those between them folded away. A row shows two pages at the least, the first and the last.
 */
internal fun List<BreadcrumbItem>.foldedTo(most: Int): FoldedTrail {
    requireARowOfTwo(most)
    val kept = size - (most - 1)
    return if (size <= most) {
        FoldedTrail(shown = this, folded = emptyList())
    } else {
        FoldedTrail(shown = take(1) + drop(kept), folded = subList(1, kept))
    }
}

/** Refuses a row of fewer than two pages: a trail shows its first page and its last at the least. */
internal fun requireARowOfTwo(most: Int) {
    require(most >= MIN_ITEMS) { "A trail shows its first page and its last at the least: maxItems was $most" }
}

/** Refuses pages that share a key: the trail could not say which of them was pressed. */
internal fun requireOneKeyEach(items: List<BreadcrumbItem>) {
    val twice = items.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "A page's key is its own in a trail: $twice" }
}

/**
 * The most pages a row of [room] shows of a trail whose pages ask for [widths], each as it is written: all of them
 * where they fit, with a mark of [mark] between two pages and [gap] between two neighbours, and otherwise as many
 * as fit beside the button that stands for the others, which is as wide as a mark. Never fewer than two, the first
 * and the last: where those do not fit either, it is their names that give way.
 */
internal fun mostThatFit(
    widths: List<Int>,
    room: Int,
    mark: Int,
    gap: Int
): Int {
    val all = widths.size
    // All of the trail: a mark between two pages, with a gap on each side of it.
    if (all <= MIN_ITEMS || widths.sum() + (all - 1) * (mark + 2 * gap) <= room) return maxOf(all, MIN_ITEMS)
    // Folded to some pages: the first, the button, and the last ones, each of those with a mark before it. The
    // first and the last alone are what is left where no more fit, whether those two fit or not.
    val folded = (all - 1 downTo MIN_ITEMS + 1).firstOrNull { most ->
        val pages = widths.first() + widths.takeLast(most - 1).sum()
        pages + (most + 1) * mark + 2 * most * gap <= room
    }
    return folded ?: MIN_ITEMS
}

/**
 * The widths that names of the [wanted] widths are given in [room]: all they ask for where that is enough, and
 * otherwise the longest are cut to one width, so that a short name keeps all of its own.
 */
internal fun sharedOut(
    wanted: List<Int>,
    room: Int
): List<Int> {
    if (wanted.sum() <= room) return wanted
    // From the shortest: a name either fits in an equal share of what is left, or it is where the cut is.
    var left = room.coerceAtLeast(0)
    var cut = 0
    val shortestFirst = wanted.sorted()
    for ((place, width) in shortestFirst.withIndex()) {
        cut = left / (shortestFirst.size - place)
        if (width > cut) break
        left -= width
    }
    return wanted.map { minOf(it, cut) }
}

/**
 * What a trail's pages ask for as the row writes them, worked out without composing them. The row is composed as it
 * is measured, since only then is the room known that says how much of the trail is folded: it has to know what the
 * pages ask for before it composes any of them.
 */
private class TrailAsks(
    private val items: List<BreadcrumbItem>,
    private val textStyle: TextStyle,
    private val style: BreadcrumbStyle,
    private val measurer: TextMeasurer,
    private val iconSize: Dp
) {
    /** The width each page asks for, in pixels: its name's, its icon's, and the room between the two. */
    fun widths(density: Density): List<Int> {
        val icon = with(density) { iconSize.roundToPx() }
        val gap = with(density) { style.itemGap.roundToPx() }
        return items.map { page ->
            when {
                page.icon == null -> written(page, density).width
                page.iconOnly -> icon
                else -> icon + gap + written(page, density).width
            }
        }
    }

    /** The width of a mark between two pages, and of the button that stands for the folded ones. */
    fun mark(density: Density): Int = with(density) { style.separatorSize.roundToPx() }

    /** The width of the trail in a row that shows [most] of its pages at the most, with every name whole. */
    fun width(
        density: Density,
        most: Int
    ): Int {
        val all = widths(density)
        val whole = all.size <= most
        val pages = if (whole) all else all.take(1) + all.takeLast(most - 1)
        val marks = if (whole) (all.size - 1).coerceAtLeast(0) else most + 1
        val gap = with(density) { style.itemGap.roundToPx() }
        return pages.sum() + marks * mark(density) + (pages.size + marks - 1).coerceAtLeast(0) * gap
    }

    /** The height of the trail's row, which is never lower than [least]: a name's line, a mark or an icon. */
    fun height(
        density: Density,
        least: Dp
    ): Int {
        val written = items.filterNot { page -> page.icon != null && page.iconOnly }
        val line = written.maxOfOrNull { page -> written(page, density).height } ?: 0
        val marks = with(density) { maxOf(style.separatorSize.roundToPx(), iconSize.roundToPx()) }
        return maxOf(with(density) { least.roundToPx() }, line, marks)
    }

    /** A page's name as a text of the trail's type lays it out on one line: what the row's own text will ask for. */
    private fun written(
        page: BreadcrumbItem,
        density: Density
    ) = measurer.measure(text = page.label, style = textStyle, softWrap = false, maxLines = 1, density = density).size
}

/**
 * Answers what the row asks for by itself, from [asks] and without composing the row. A layout that is composed as
 * it is measured cannot be asked: with this before it, a parent that sizes its children by what they ask for, as a
 * row as tall as its tallest child does, is answered here.
 */
private data class AsksForItself(
    val asks: TrailAsks,
    val maxItems: Int,
    val minHeight: Dp
) : LayoutModifier {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    /** All of the trail, folded no further than the caller asks. */
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = asks.width(this, maxItems)

    /** The trail folded as far as it goes, its first page and its last still whole. */
    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = asks.width(this, MIN_ITEMS)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = asks.height(this, minHeight)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = asks.height(this, minHeight)
}

/**
 * The trail's row: everything on one line, in the middle of a row as tall as Android's touch target at the
 * least, with the style's gap between two neighbours.
 *
 * It is composed as it is measured: the room says how many of [items] the row shows, never more than [maxItems], and
 * [content] is given the trail folded to that. The marks and the buttons take the room they ask for, and the names
 * share what is left: see [sharedOut]. Where that is less than nothing, the row is cut at its bounds.
 */
@Composable
private fun TrailRow(
    items: List<BreadcrumbItem>,
    maxItems: Int,
    look: BreadcrumbLook,
    modifier: Modifier,
    content: @Composable (FoldedTrail) -> Unit
) {
    val measurer = rememberTextMeasurer(cacheSize = MEASURED_NAMES)
    val iconSize = look.style.iconSize.toDp()
    val asks = remember(items, look, measurer, iconSize) {
        TrailAsks(
            items,
            look.textStyle,
            look.style,
            measurer,
            iconSize
        )
    }
    val minHeight = look.style.minHeight.takeOrElse { PantrixTheme.platform.minTouchTarget }
    val over = remember { mutableStateOf(false) }
    SubcomposeLayout(modifier = modifier.then(AsksForItself(asks, maxItems, minHeight)).cutWhen(over)) { constraints ->
        val between = look.style.itemGap.roundToPx()
        val fitting = mostThatFit(asks.widths(this), constraints.maxWidth, asks.mark(this), between)
        val measurables = subcompose(Unit) { content(items.foldedTo(minOf(maxItems, fitting))) }
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gaps = between * (measurables.size - 1).coerceAtLeast(0)
        val marks = measurables.map { if (it.layoutId == NAME) null else it.measure(loose) }
        val wanted = measurables.map { if (it.layoutId == NAME) it.maxIntrinsicWidth(loose.maxHeight) else 0 }
        val widths = sharedOut(wanted, room = constraints.maxWidth - gaps - marks.sumOf { it?.width ?: 0 })
        val placeables = measurables.mapIndexed { place, measurable ->
            marks[place] ?: measurable.measure(loose.copy(maxWidth = widths[place]))
        }
        val width = constraints.constrainWidth(placeables.sumOf { it.width } + gaps)
        // Only drawing reads it, so a measure that changes it draws the row again and measures nothing anew.
        over.value = placeables.sumOf { it.width } + gaps > width
        val tallest = placeables.maxOfOrNull { it.height } ?: 0
        val height = constraints.constrainHeight(maxOf(tallest, minHeight.roundToPx()))
        layout(width, height) {
            var x = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x, (height - placeable.height) / 2)
                x += placeable.width + between
            }
        }
    }
}

/**
 * Draws what this holds cut at its bounds while [over] says it does not fit in them, and whole otherwise: a page's
 * focus ring stands a little past the page, and is cut only where the trail is cut anyway.
 */
private fun Modifier.cutWhen(over: State<Boolean>): Modifier = drawWithContent {
    if (over.value) clipRect { this@drawWithContent.drawContent() } else drawContent()
}

/**
 * A page above the one on screen: a link on one line, as wide as its name, with its icon before it; or its icon
 * alone, as a button named by the page. The touch target is Android's, which a touch beside the page still reaches:
 * the row is as tall as that target, so nothing else is under it, unless the style's `minHeight` sets it lower.
 */
@Composable
private fun PageLink(
    item: BreadcrumbItem,
    look: BreadcrumbLook,
    tag: String?,
    onFollow: () -> Unit
) {
    val icon = item.icon
    if (icon != null && item.iconOnly) {
        IconOnlyButton(
            imageVector = icon,
            contentDescription = item.label,
            onClick = onFollow,
            modifier = Modifier.laidOutAsItsIcon(look.style.iconSize.toDp()),
            variant = ButtonVariant.Text,
            size = ButtonSize.ExtraSmall,
            enabled = true,
            shape = PantrixTheme.shapes.full,
            colors = ButtonColors(container = Color.Transparent, content = look.colors.link),
            tag = tag,
            touchTarget = 0.dp,
            interactionSource = null,
            insetRing = true,
            style = smallestButtonWith(look.style.iconSize.toDp())
        )
    } else {
        NamedLink(item, look, tag, onFollow)
    }
}

/** A link written by its page's name, with the page's icon before it where it has one. */
@Composable
private fun NamedLink(
    item: BreadcrumbItem,
    look: BreadcrumbLook,
    tag: String?,
    onFollow: () -> Unit
) {
    val styles = pantrixTextLinkStyles(look.colors.link)
    val follow by rememberUpdatedState(onFollow)
    val listener = remember { LinkInteractionListener { follow() } }
    val link = remember(item.label, styles) {
        buildAnnotatedString {
            withLink(LinkAnnotation.Clickable(LINK_TAG, styles = styles, linkInteractionListener = listener)) {
                append(item.label)
            }
        }
    }
    WithItsIcon(item.icon, look.colors.link, look.style, onPress = { follow() }) { modifier ->
        PantrixText(
            text = link,
            modifier = modifier.pantrixTestTag(tag).checkName("BreadcrumbItem", item.label),
            style = look.textStyle,
            maxLines = 1
        )
    }
}

/**
 * The page on screen: a text, whose state TalkBack says is the current page, with its icon before it; or its icon
 * alone, named by the page.
 */
@Composable
private fun CurrentPage(
    item: BreadcrumbItem,
    look: BreadcrumbLook,
    tag: String?
) {
    val current = PantrixTheme.strings.currentPage
    val icon = item.icon
    if (icon != null && item.iconOnly) {
        PantrixIcon(
            imageVector = icon,
            contentDescription = item.label,
            modifier = Modifier.pantrixTestTag(tag).semantics { stateDescription = current },
            size = look.style.iconSize.toDp(),
            tint = look.colors.current
        )
    } else {
        WithItsIcon(icon, look.colors.current, look.style, onPress = null) { modifier ->
            PantrixText(
                text = item.label,
                modifier = modifier
                    .pantrixTestTag(tag)
                    .checkName("BreadcrumbItem", item.label)
                    .semantics { stateDescription = current },
                style = look.textStyle,
                color = look.colors.current,
                maxLines = 1
            )
        }
    }
}

/**
 * A page's [name], which gives way where the row is narrow, and its [icon] before it in [tint], which does not: the
 * two are one name of the row's. A press on the icon is a press on the name, where [onPress] says what that does:
 * the icon is a picture of the link beside it, no second stop for the keyboard and no second thing to read.
 */
@Composable
private fun WithItsIcon(
    icon: ImageVector?,
    tint: Color,
    style: BreadcrumbStyle,
    onPress: (() -> Unit)?,
    name: @Composable (Modifier) -> Unit
) {
    if (icon == null) {
        name(Modifier.layoutId(NAME))
    } else {
        Row(
            modifier = Modifier.layoutId(NAME),
            horizontalArrangement = Arrangement.spacedBy(style.itemGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pressed = if (onPress == null) {
                Modifier
            } else {
                Modifier
                    .clearAndSetSemantics { }
                    .focusProperties { canFocus = false }
                    .clickable(interactionSource = null, indication = null, onClick = onPress)
            }
            PantrixIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = pressed,
                size = style.iconSize.toDp(),
                tint = tint
            )
            name(Modifier)
        }
    }
}

/**
 * The pages a trail has folded away: a button in their place, which opens them as a menu, in the order of the
 * trail and each with its icon. One that is chosen closes the menu and is given to [onSelect].
 *
 * The button takes a mark's room in the row, so the trail is spaced evenly: what is around its icon, the room a
 * mouse and a press are shown in and its touch target, hangs over the marks beside it. It is named inside the
 * trail's tag, [tag], and a press on it is reported under that name.
 */
@Composable
private fun FoldedPages(
    pages: List<BreadcrumbItem>,
    look: BreadcrumbLook,
    tag: String?,
    menuKey: String?,
    onSelect: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val size = look.style.separatorSize
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            IconOnlyButton(
                imageVector = PantrixIcons.MoreHorizontal,
                contentDescription = PantrixTheme.strings.showFullPath,
                onClick = { open = true },
                modifier = Modifier.laidOutAsItsIcon(size),
                variant = ButtonVariant.Text,
                size = ButtonSize.ExtraSmall,
                enabled = true,
                shape = PantrixTheme.shapes.full,
                colors = ButtonColors(container = Color.Transparent, content = look.colors.separator),
                tag = tag,
                // No room is kept around it: the row is as tall as a touch target, and its width is a mark's.
                touchTarget = 0.dp,
                interactionSource = null,
                // The button hangs over the room between it and the marks: a ring around it would run into them.
                insetRing = true,
                style = smallestButtonWith(size)
            )
        },
        tagKey = menuKey
    ) {
        pages.forEach { page ->
            PantrixMenuItem(
                text = page.label,
                onClick = { onSelect(page.key) },
                icon = page.icon,
                tagKey = page.tagKey ?: page.key
            )
        }
    }
}

/**
 * The theme's icon button style with the smallest button's icon as large as [icon]: a mark's size, or a page's icon's.
 */
@Composable
private fun smallestButtonWith(icon: Dp): IconButtonStyle = PantrixTheme.style(
    IconButtonStyle,
    IconButtonStyle(extraSmall = IconButtonSizeStyle(iconSize = IconSizeSpec.Fixed(icon)))
)

/**
 * The mark between two pages: it points the way the trail is read, and TalkBack passes over it. An arrow is an icon of
 * the mark's size; a slash is written in the trail's type, in the middle of a mark's room, which is what the row works
 * out its fit by.
 */
@Composable
private fun Separator(look: BreadcrumbLook) {
    if (look.style.separator == BreadcrumbSeparator.Slash) {
        Box(
            modifier = Modifier.width(look.style.separatorSize).clearAndSetSemantics { },
            contentAlignment = Alignment.Center
        ) {
            PantrixText(
                text = SLASH,
                modifier = Modifier.wrapContentWidth(unbounded = true),
                style = look.textStyle,
                color = look.colors.separator,
                maxLines = 1
            )
        }
    } else {
        PantrixIcon(
            imageVector = PantrixIcons.ChevronForward,
            contentDescription = null,
            size = look.style.separatorSize,
            tint = look.colors.separator
        )
    }
}

/**
 * What pressing a page does: the press is reported, with whether the page was one the trail had folded away, and
 * given to the app. It is made anew with the trail, so it reports to who listens now and calls what the caller asks
 * for now.
 */
@Composable
private fun reported(
    onSelect: (String) -> Unit,
    tag: String?
): (key: String, folded: Boolean) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return { key, folded ->
        analytics.track(
            PantrixUiEvent(
                component = "Breadcrumb",
                action = "select",
                testTag = tag,
                screen = screen,
                props = mapOf("page" to key, "folded" to folded.toString())
            )
        )
        onSelect(key)
    }
}

/** A trail shows its first page and its last at the least. */
private const val MIN_ITEMS = 2

/** How many names' measures are kept from one pass of the row to the next: a trail is seldom longer. */
private const val MEASURED_NAMES = 16

/** What marks a name in the row: a page's, which gives way where the row is narrow. A mark or a button does not. */
private const val NAME = "name"

/** The mark of a trail marked by slashes, as a path is written. */
private const val SLASH = "/"

/** The link annotation's tag. It names the kind of annotation for Compose; it is never shown or announced. */
private const val LINK_TAG = "PantrixBreadcrumb"
