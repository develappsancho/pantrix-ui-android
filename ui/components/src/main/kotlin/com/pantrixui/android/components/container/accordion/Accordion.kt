package com.pantrixui.android.components.container.accordion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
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
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Sections whose content folds away under their headers, so that a long page can be read a part at a time.
 *
 * Which sections are open is the caller's state, as a sidebar's is: give [expanded] and act on [onExpandedChange].
 * That is what lets a screen open the section a link points at, keep what was open across a rotation, or close
 * everything from a button of its own.
 *
 * A header is a button and a heading that carries its section's name. A screen reader is offered what a press does,
 * to expand the section or to collapse it, and is told by that action whether the section is open. The chevron is a
 * picture of that, and is passed over. A header is never lower than Android's touch target, and grows with a longer
 * title and a larger type.
 *
 * What a section shows is composed only while the section is open. What it kept with `rememberSaveable` is there
 * again when the section is opened again. The accordion fills the width it is given and does not scroll: it stands in
 * a page that does.
 *
 * ```
 * var open by remember { mutableStateOf(setOf("delivery")) }
 * PantrixAccordion(
 *     sections = listOf(
 *         AccordionSection(key = "delivery", title = stringResource(R.string.when_will_it_arrive)) {
 *             PantrixText(stringResource(R.string.delivery_answer))
 *         },
 *         AccordionSection(key = "returns", title = stringResource(R.string.how_do_i_return)) {
 *             PantrixText(stringResource(R.string.returns_answer))
 *         }
 *     ),
 *     expanded = open,
 *     onExpandedChange = { open = it },
 *     tagKey = "faq"
 * )
 * ```
 *
 * @param sections the sections, in the order they are shown. No two of them have one key.
 * @param expanded the keys of the sections that are open.
 * @param onExpandedChange called with the keys that are to be open after a header was pressed. The accordion changes
 *   nothing by itself.
 * @param modifier the accordion's modifier. The accordion is as wide as the room it is given and as tall as its
 *   headers and what the open ones show.
 * @param variant how the sections are told apart: by a line between them, by an edge around the set, or each as a
 *   card of its own.
 * @param singleExpanded whether opening a section closes whichever was open: for a page where two open sections
 *   would push the rest off the screen.
 * @param enabled whether the headers can be pressed. False holds every section as it is, and a section says the same
 *   of itself alone.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this accordion's own colours, where they are not the theme's: the ones set here, with the theme's
 *   for the rest.
 * @param tagKey the accordion's automation key: the accordion is `Accordion_<tagKey>`, a header in it
 *   `Accordion_<tagKey>.Header_<key>` and what it opens `Accordion_<tagKey>.Content_<key>`. A press is reported as
 *   an `Accordion` event: `expand` and `collapse`, with the section's key.
 */
@PantrixComponent(
    name = "Accordion",
    category = "container",
    description = "Sections whose content folds away under their headers: three ways of telling them apart, one or " +
        "many open at a time.",
    keywords = ["collapse", "expandable", "disclosure", "expansion panel", "faq", "collapsible section"]
)
@PantrixExample(
    title = "Questions and answers",
    code = """
var open by remember { mutableStateOf(emptySet<String>()) }
PantrixAccordion(
    sections = listOf(
        AccordionSection(key = "delivery", title = stringResource(R.string.when_will_it_arrive)) {
            PantrixText(stringResource(R.string.delivery_answer))
        },
        AccordionSection(key = "returns", title = stringResource(R.string.how_do_i_return)) {
            PantrixText(stringResource(R.string.returns_answer))
        }
    ),
    expanded = open,
    onExpandedChange = { open = it },
    tagKey = "faq"
)
"""
)
@PantrixExample(
    title = "One open at a time, each a card of its own",
    code = """
PantrixAccordion(
    sections = listOf(
        AccordionSection(
            key = "account",
            title = stringResource(R.string.account),
            subtitle = stringResource(R.string.account_summary),
            icon = PantrixIcons.Person
        ) { AccountSettings() },
        AccordionSection(key = "billing", title = stringResource(R.string.billing), icon = PantrixIcons.Folder) {
            BillingSettings()
        }
    ),
    expanded = open,
    onExpandedChange = { open = it },
    variant = AccordionVariant.Separated,
    singleExpanded = true,
    tagKey = "settings"
)
"""
)
@PantrixExample(
    title = "Inside one edge, with a count at a header's end",
    code = """
PantrixAccordion(
    sections = listOf(
        AccordionSection(
            key = "open",
            title = stringResource(R.string.open_orders),
            trailing = { PantrixText(text = orders.size.toString(), style = PantrixTheme.typography.footnote) }
        ) { Orders(orders) }
    ),
    expanded = open,
    onExpandedChange = { open = it },
    variant = AccordionVariant.Bordered,
    tagKey = "orders"
)
"""
)
@Composable
public fun PantrixAccordion(
    sections: List<AccordionSection>,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    variant: AccordionVariant = AccordionVariant.Plain,
    singleExpanded: Boolean = false,
    enabled: Boolean = true,
    style: AccordionStyle? = null,
    colors: AccordionColors? = null,
    tagKey: String? = null
) {
    requireOneKeyEach(sections)
    val resolved = PantrixTheme.style(AccordionStyle, style)
    val paint = colors.orTheme(variant)
    val tag = rememberPantrixTestTag("Accordion", tagKey = tagKey)
    val edge = resolved.shape.toShape()
    val look = remember(resolved, paint, variant, edge, tag, tagKey) {
        AccordionLook(resolved, paint, variant, edge, tag, tagKey)
    }
    val toggle = rememberToggle(expanded, singleExpanded, onExpandedChange, tag)
    val kept = rememberSaveableStateHolder()
    val separated = variant == AccordionVariant.Separated
    Column(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("Accordion") {
                listOf(
                    ContrastPair("title on container", paint.title, paint.container, ContrastNeed.Text),
                    ContrastPair("quiet text on container", paint.quiet, paint.container, ContrastNeed.Text),
                    ContrastPair("slots on container", paint.slots, paint.container, ContrastNeed.Mark)
                )
            }
            .fillMaxWidth()
            .thenIf(variant == AccordionVariant.Plain) { background(paint.container) }
            .thenIf(variant == AccordionVariant.Bordered) { edged(look) },
        verticalArrangement = Arrangement.spacedBy(if (separated) resolved.sectionGap else 0.dp)
    ) {
        sections.forEachIndexed { index, section ->
            // By its key and not by its place: a section keeps how far its chevron has turned where the list changes.
            key(section.key) {
                if (!separated && index > 0) {
                    PantrixHorizontalDivider(color = paint.divider, thickness = resolved.borderWidth)
                }
                val place = SectionPlace(
                    open = section.key in expanded,
                    enabled = enabled && section.enabled,
                    first = index == 0,
                    last = index == sections.lastIndex
                )
                Section(section, place, look, kept, onToggle = { toggle(section.key) })
            }
        }
    }
}

/**
 * What every section of an accordion is drawn with.
 *
 * @property edge The style's shape on this brand: the corners of the edge around the set or around a section.
 */
@Immutable
internal class AccordionLook(
    val style: AccordionStyle,
    val paint: AccordionPaint,
    val variant: AccordionVariant,
    val edge: Shape,
    val tag: String?,
    val tagKey: String?
) {
    /** The tag of [section]'s [part]: the part's name and the section's key, inside the tag of an accordion's own. */
    @Composable
    fun tagOf(
        part: String,
        section: AccordionSection
    ): String? = rememberPartTestTag(tag, tagKey, part = part, key = section.tagKey ?: section.key)

    /**
     * A header's own corners, which its focus ring is drawn in: the edge's where the header lies along the edge,
     * and square where another section or what the header opens is beside it. A press and a pointer's mark are
     * drawn to the header's sides, where the edge cuts them to its own corners.
     */
    fun headerShape(place: SectionPlace): Shape {
        val separated = variant == AccordionVariant.Separated
        val bordered = variant == AccordionVariant.Bordered
        val top = separated || (bordered && place.first)
        val bottom = !place.open && (separated || (bordered && place.last))
        return when {
            top && bottom -> edge
            edge !is CornerBasedShape || !(top || bottom) -> RectangleShape
            top -> edge.copy(bottomEnd = ZeroCornerSize, bottomStart = ZeroCornerSize)
            else -> edge.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
        }
    }
}

/** Where a section is among the others and how it is: what its header is drawn by. */
@Immutable
internal data class SectionPlace(
    val open: Boolean,
    val enabled: Boolean,
    val first: Boolean,
    val last: Boolean
)

/**
 * What a press on a header asks of the caller, after telling the theme's analytics. It reads which sections are open
 * now and calls what the caller asks for now: a header is not built again when either changes.
 */
@Composable
private fun rememberToggle(
    expanded: Set<String>,
    singleExpanded: Boolean,
    onExpandedChange: (Set<String>) -> Unit,
    tag: String?
): (String) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val open by rememberUpdatedState(expanded)
    val single by rememberUpdatedState(singleExpanded)
    val change by rememberUpdatedState(onExpandedChange)
    return remember(analytics, screen, tag) {
        { key ->
            val wasOpen = key in open
            val action = if (wasOpen) "collapse" else "expand"
            analytics.track(PantrixUiEvent("Accordion", action, tag, screen, mapOf("section" to key)))
            change(
                when {
                    wasOpen -> open - key
                    single -> setOf(key)
                    else -> open + key
                }
            )
        }
    }
}

/** A section: its header, and under it what the header opens. In [AccordionVariant.Separated] it is a card. */
@Composable
private fun Section(
    section: AccordionSection,
    place: SectionPlace,
    look: AccordionLook,
    kept: SaveableStateHolder,
    onToggle: () -> Unit
) {
    val card = look.variant == AccordionVariant.Separated
    Column(modifier = Modifier.fillMaxWidth().thenIf(card) { edged(look) }) {
        Header(section, place, look, onToggle)
        Content(section, place.open, look, kept)
    }
}

/**
 * A section's header: its icon, its title over its subtitle, what it has at its end and a chevron that turns as the
 * section opens. It is a button and a heading, offers a screen reader what a press does, to expand the section or
 * to collapse it, and says whether the section is open.
 *
 * The focus ring is inside the header's own edges: the headers stand one under another, and inside an edge that cuts
 * off what is drawn outside it.
 */
@Composable
private fun Header(
    section: AccordionSection,
    place: SectionPlace,
    look: AccordionLook,
    onToggle: () -> Unit
) {
    val style = look.style
    val paint = look.paint
    val platform = PantrixTheme.platform
    val ink = if (place.enabled) paint.title else paint.disabled
    val quiet = if (place.enabled) paint.quiet else paint.disabled
    val shape = look.headerShape(place)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pantrixTestTag(look.tagOf("Header", section))
            .heightIn(min = max(style.headerMinHeight, platform.minTouchTarget))
            .focusRing(source, shape, paint.ring, platform.focusRingWidth, inset = true)
            .underAPointer(source, ink)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(ink),
                enabled = place.enabled,
                role = Role.Button,
                onClick = onToggle
            )
            .semantics { heading() }
            .disclosure(open = place.open, enabled = place.enabled, onExpand = onToggle)
            .padding(horizontal = style.horizontalPadding, vertical = style.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        section.icon?.let { icon ->
            PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize.toDp(), tint = ink)
        }
        Titles(section, ink, quiet, Modifier.weight(1f))
        section.trailing?.let { end ->
            ProvidePantrixContentColor(if (place.enabled) paint.slots else paint.disabled) { end() }
        }
        Chevron(place.open, style.iconSize.toDp(), quiet)
    }
}

/** A header's title, heavier than the text a section shows, and its subtitle under it where it has one. */
@Composable
private fun Titles(
    section: AccordionSection,
    ink: Color,
    quiet: Color,
    modifier: Modifier
) {
    val typography = PantrixTheme.typography
    Column(modifier = modifier) {
        PantrixText(
            text = section.title,
            style = typography.body.copy(fontWeight = FontWeight.SemiBold),
            color = ink,
            role = TextRole.Label
        )
        section.subtitle?.let { PantrixText(text = it, style = typography.footnote, color = quiet) }
    }
}

/** The chevron at a header's end: it points down while the section is closed, and turns half way round as it opens. */
@Composable
private fun Chevron(
    open: Boolean,
    size: Dp,
    tint: Color
) {
    val motion = PantrixTheme.motion
    val turn by animateFloatAsState(
        targetValue = if (open) HALF_TURN else 0f,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "AccordionChevron"
    )
    // Decorative: the header offers what a press does.
    PantrixIcon(
        imageVector = PantrixIcons.ChevronDown,
        contentDescription = null,
        modifier = Modifier.rotate(turn),
        size = size,
        tint = tint
    )
}

/**
 * What an open section shows, under its header. It comes and goes with the theme's motion, and a closed section
 * composes none of it. What it kept with `rememberSaveable` is [kept] for it while it is closed.
 */
@Composable
private fun Content(
    section: AccordionSection,
    open: Boolean,
    look: AccordionLook,
    kept: SaveableStateHolder
) {
    val motion = PantrixTheme.motion
    val millis = motion.duration(motion.normal)
    val easing = motion.standardEasing.curve
    val room = look.style.contentPadding
    AnimatedVisibility(
        visible = open,
        enter = expandVertically(tween(millis, easing = easing)) + fadeIn(tween(millis, easing = easing)),
        exit = shrinkVertically(tween(millis, easing = easing)) + fadeOut(tween(millis, easing = easing))
    ) {
        kept.SaveableStateProvider(section.key) {
            ProvidePantrixContentColor(look.paint.slots) {
                Column(
                    modifier = Modifier
                        .pantrixTestTag(look.tagOf("Content", section))
                        .fillMaxWidth()
                        .padding(start = room, end = room, bottom = room),
                    // A little apart, as what a card holds is: two lines of text are no one paragraph.
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
                    content = section.content
                )
            }
        }
    }
}

/**
 * The fill, the edge and the clip of what has an edge of its own: the set in [AccordionVariant.Bordered], and each
 * section in [AccordionVariant.Separated]. What it holds starts inside the edge, so that a header's focus ring is
 * not drawn under it.
 */
private fun Modifier.edged(look: AccordionLook): Modifier = clip(look.edge)
    .background(look.paint.container)
    // A border of no width is drawn a hairline wide.
    .thenIf(look.style.borderWidth > 0.dp) { border(look.style.borderWidth, look.paint.divider, look.edge) }
    .padding(look.style.borderWidth)

private const val HALF_TURN = 180f
