package com.pantrixui.android.components.elements.badge

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.constrain
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.fastMaxOfOrNull
import androidx.compose.ui.util.fastRoundToInt
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.pulsing
import com.pantrixui.android.components.elements.text.HALF_A_CAPITAL
import com.pantrixui.android.components.elements.text.drawnBaseline
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentOn
import kotlin.math.hypot

/**
 * How a badge is coloured: one of the theme's colour roles, so a brand changes every badge at once.
 *
 * A badge is filled in every tone, from the role's `color` and `onColor`. It is a mark a few millimetres across with
 * no room to be subtle: on the role's pale `container` a number reads as a stray digit and not as a badge, and a dot
 * has nothing on it to hold a contrast with at all.
 */
public enum class BadgeTone {
    /** The brand's colour: a count that is good news, or one to notice without alarm. */
    Primary,

    /** Something worth knowing: a count of items, a new entry. */
    Info,

    /** Something that worked or is well: a finished job, someone who is online. */
    Success,

    /** Something to look at before it becomes a problem. */
    Warning,

    /** Something that needs attention: unread messages, failures. The default, as Android's own badge is. */
    Danger,

    /** A count with no urgency at all. */
    Neutral
}

/** How a badge lies on what it is the badge of, in a [PantrixBadgedBox]. */
public enum class BadgeOverlap {
    /** On the box around it: its corner or its edge. For an icon, a label, a picture with corners. The default. */
    Rectangular,

    /**
     * On the circle inside that box. For a round avatar, whose own edge is well inside the corners of its box: a
     * badge on the corner would hang beside it and not on it.
     */
    Circular
}

/**
 * A count or a status dot, usually put on another element with [PantrixBadgedBox].
 *
 * Without a [count] the badge is a dot. With one it is a pill that grows with its number, and a circle around one
 * digit. Above [maxCount] it reads that number and a plus, `99+` by default, and stops growing. Zero is drawn as `0`:
 * taking a badge away when there is nothing to count is the caller's to do. A count below zero is drawn as `0` too: a
 * number a server got wrong is no reason to bring an app down. A [compact] badge writes its count short instead, by the
 * thousand, and a count past what an Int holds is given to the overload that takes a Long.
 *
 * The number is set in the theme's caption type and grows with the font scale, and the pill with it. It is always at
 * least as wide as it is tall.
 *
 * Without a [contentDescription] the badge is hidden from screen readers. A lone "3" read out after an icon says
 * nothing, so what the badge sits on should say it, "Inbox, 3 unread", and a badge says something of its own only
 * where it stands alone. A badge is not pressed, and has no touch target.
 *
 * @param modifier the badge's modifier.
 * @param count the number to show, or null for a dot.
 * @param maxCount the largest number that is written out. It has to be positive.
 * @param tone the colour role the badge is filled from.
 * @param colors this badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param contentDescription what a screen reader says for the badge, or null to hide the badge from it.
 * @param compact whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and
 *   `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it is
 *   written whole, and [maxCount] does not cut it. A screen reader still hears [contentDescription].
 * @param pulse whether a ring grows out of a dot and fades, again and again: the mark of something live, as a stream
 *   that is being received. The ring takes no room. It is not drawn where the system asks for less motion, nor around
 *   a badge with a count.
 * @param tagKey the badge's automation key: it is `Badge_<tagKey>`, and is tagged only when given one.
 */
@PantrixComponent(
    name = "Badge",
    category = "elements",
    description = "A count or a status dot for another element, hidden from screen readers unless it is described.",
    keywords = ["count", "notification dot", "status dot", "indicator", "unread", "counter"]
)
@PantrixExample(
    title = "An unread count on an icon, which the icon says",
    code = """
PantrixBadgedBox(badge = { PantrixBadge(count = unread, tagKey = "unread") }) {
    PantrixIcon(
        imageVector = PantrixIcons.Inbox,
        contentDescription = pluralStringResource(R.plurals.inbox_unread, unread, unread)
    )
}
"""
)
@PantrixExample(
    title = "A status dot that says what it means",
    code = """PantrixBadge(tone = BadgeTone.Success, contentDescription = stringResource(R.string.online))"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
PantrixBadge(
    count = offers,
    colors = BadgeColors(container = campaign.color, content = campaign.onColor),
    contentDescription = stringResource(R.string.new_offers, offers)
)
"""
)
@Composable
public fun PantrixBadge(
    modifier: Modifier = Modifier,
    count: Int? = null,
    maxCount: Int = DEFAULT_MAX_COUNT,
    tone: BadgeTone = BadgeTone.Danger,
    colors: BadgeColors? = null,
    style: BadgeStyle? = null,
    contentDescription: String? = null,
    compact: Boolean = false,
    pulse: Boolean = false,
    tagKey: String? = null
) {
    PantrixBadge(count?.toLong(), modifier, maxCount, tone, colors, style, contentDescription, compact, pulse, tagKey)
}

/**
 * A badge of a count that is a Long, as a log's entries or a page's views can pass what an Int holds: the same badge
 * as [PantrixBadge] of an Int, which says what each part of it does. Given as the first argument, the count chooses
 * this overload: `PantrixBadge(count = requests, compact = true)`.
 *
 * @param count the number to show, or null for a dot.
 * @param modifier the badge's modifier.
 * @param maxCount the largest number that is written out, unless the badge is [compact]. It has to be positive.
 * @param tone the colour role the badge is filled from.
 * @param colors this badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
 * @param style this call's own style: over every enclosing one and under the density.
 * @param contentDescription what a screen reader says for the badge, or null to hide the badge from it.
 * @param compact whether the count is written short, by the thousand, in the theme's language: `884.4K`.
 * @param pulse whether a ring grows out of a dot and fades, again and again: the mark of something live, as a stream
 *   that is being received. The ring takes no room. It is not drawn where the system asks for less motion, nor around
 *   a badge with a count.
 * @param tagKey the badge's automation key: it is `Badge_<tagKey>`, and is tagged only when given one.
 */
@Composable
public fun PantrixBadge(
    count: Long?,
    modifier: Modifier = Modifier,
    maxCount: Int = DEFAULT_MAX_COUNT,
    tone: BadgeTone = BadgeTone.Danger,
    colors: BadgeColors? = null,
    style: BadgeStyle? = null,
    contentDescription: String? = null,
    compact: Boolean = false,
    pulse: Boolean = false,
    tagKey: String? = null
) {
    val strings = PantrixTheme.strings
    val label = remember(count, maxCount, compact, strings) { badgeLabel(count, maxCount, compact, strings) }
    BadgeMark(label, modifier, tone, colors, style, contentDescription, tagKey, pulse)
}

/** A badge that reads [label] as it is given, written already, or a dot without one: what [PantrixBadge] draws. */
@Composable
private fun BadgeMark(
    label: String?,
    modifier: Modifier = Modifier,
    tone: BadgeTone = BadgeTone.Danger,
    colors: BadgeColors? = null,
    style: BadgeStyle? = null,
    contentDescription: String? = null,
    tagKey: String? = null,
    pulse: Boolean = false
) {
    val resolved = PantrixTheme.style(BadgeStyle, style)
    val own = colors.orToneOf(tone)
    // Made anew when the density, the font scale, the layout's direction or the fonts change: the number is laid out
    // by it here, where the badge's size is worked out from it, and is kept until one of them changes.
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val type = PantrixTheme.typography.caption
    val number = remember(label, type, measurer) {
        label?.let { BadgeNumber(measurer.measure(it, type.copy(lineHeight = TextUnit.Unspecified))) }
    }
    // Not tagged without a key: a badge on its own is rarely what a test binds to.
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "Badge", tagKey = tagKey) else null

    Layout(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("Badge", contentDescription)
            .checkContrast("Badge") {
                // A count is read on the badge; a dot is a mark of its colour on what it stands on.
                val pair = if (number != null) {
                    ContrastPair("content on container", own.content, own.container, ContrastNeed.Text)
                } else {
                    ContrastPair("container on its ground", own.container, Color.Transparent, ContrastNeed.Mark)
                }
                listOf(pair)
            }
            .badgeSemantics(contentDescription, label)
            .pulsing(own.container, pulse && number == null)
            .drawBehind { drawBadge(own, number) }
    ) { _, constraints ->
        val size = constraints.constrain(sizeOfABadge(resolved, number))
        layout(size.width, size.height) {}
    }
}

/**
 * Puts [badge] on [content], with its middle on a corner of it, and takes no room for it.
 *
 * The box is as large as [content]. The badge hangs over its edge and pushes nothing aside, so a badge that comes
 * and goes moves nothing around it. A parent that clips cuts what hangs over. The badge is as large as its number,
 * whatever it sits on, and a baseline of [content] is the box's, so a badged label lines up with the text beside it.
 * A badge wider than it is tall has its round end on the corner and grows away from the content, as the badge of a
 * tab does: three digits cover no more of an icon than one.
 *
 * [alignment] says which corner, or which edge: the top corner where lines end by default, which is the top left in a
 * right-to-left layout. [overlap] says what the corners are corners of. Put the box around the icon itself: the corner
 * of something larger, such as a button with its touch target, is far from what is drawn.
 *
 * @param badge what is put on the content: usually a [PantrixBadge]. Nothing, where there is nothing to show.
 * @param modifier the box's modifier.
 * @param alignment where on [content] the middle of the badge is.
 * @param overlap whether that is on the box around [content], or on the circle in it.
 * @param content what the badge belongs to.
 */
@PantrixComponent(
    name = "BadgedBox",
    category = "elements",
    description = "Puts a badge on a corner of its content, on the box around it or on the circle in it, without " +
        "changing the content's size.",
    keywords = ["badge on icon", "notification badge", "icon with count", "corner badge", "overlay badge"]
)
@PantrixExample(
    title = "A count on a tab's icon",
    code = """
PantrixBadgedBox(badge = { if (unread > 0) PantrixBadge(count = unread) }) {
    PantrixIcon(imageVector = PantrixIcons.Inbox, contentDescription = null)
}
"""
)
@PantrixExample(
    title = "A status dot on a round avatar, at the bottom where lines end",
    code = """
PantrixBadgedBox(
    badge = { PantrixBadge(tone = BadgeTone.Success, contentDescription = stringResource(R.string.online)) },
    alignment = Alignment.BottomEnd,
    overlap = BadgeOverlap.Circular
) {
    PantrixAvatar(contentDescription = member.name, initials = member.initials)
}
"""
)
@Composable
public fun PantrixBadgedBox(
    badge: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopEnd,
    overlap: BadgeOverlap = BadgeOverlap.Rectangular,
    content: @Composable () -> Unit
) {
    Layout(contents = listOf(content, badge), modifier = modifier) { (contents, badges), constraints ->
        val anchors = contents.fastMap { it.measure(constraints) }
        val box = IntSize(
            width = anchors.fastMaxOfOrNull { it.width } ?: constraints.minWidth,
            height = anchors.fastMaxOfOrNull { it.height } ?: constraints.minHeight
        )
        // As large as it wants to be: a number squeezed into what it is the badge of could not be read.
        val marks = badges.fastMap { it.measure(Constraints()) }
        layout(box.width, box.height, anchors.firstOrNull().baselines()) {
            anchors.fastForEach { it.placeRelative(0, 0) }
            val point = overlap.pointOn(box, alignment, layoutDirection)
            marks.fastForEach { it.place(it.leftOn(point, box), point.y - it.height / 2) }
        }
    }
}

/**
 * What a badge with [count] reads in the language of [strings]: nothing for a dot; where it is [compact], the count
 * written short by the thousand; otherwise the number, or [maxCount] and a plus above it. A count below zero reads
 * `0`. What every badge writes its count with: a tab's and a destination's too.
 */
internal fun badgeLabel(
    count: Long?,
    maxCount: Int,
    compact: Boolean = false,
    strings: PantrixStrings = PantrixStrings.English
): String? {
    require(maxCount > 0) { "maxCount must be positive, was $maxCount" }
    val counted = count?.coerceAtLeast(0) ?: return null
    return when {
        compact -> strings.compact(counted)
        counted > maxCount -> "${strings.number(maxCount)}+"
        else -> strings.number(counted.toInt())
    }
}

/**
 * A badge's number as it is laid out: its line, where the line's digits start and end in it, and how far under its
 * top they stand.
 */
private class BadgeNumber(val line: TextLayoutResult) {
    val isOneDigit: Boolean = line.layoutInput.text.length == 1
    val left: Float = line.getLineLeft(0)
    val right: Float = line.getLineRight(0)
    val baseline: Int = line.drawnBaseline()
}

/**
 * A dot as large as the style says, or a pill for [number]: as tall as the style says, or as its number's line where
 * that is taller, and as wide as the number and the room on its two sides, and never narrower than it is tall.
 */
private fun Density.sizeOfABadge(
    style: BadgeStyle,
    number: BadgeNumber?
): IntSize {
    if (number == null) return IntSize(style.dotSize.roundToPx(), style.dotSize.roundToPx())
    val height = maxOf(style.height.roundToPx(), number.line.size.height)
    // One digit sits in a circle, however wide its face draws it: a zero a hair wider than the padding leaves room
    // for would make an oval of it. A digit is narrower than its line is tall, so it always has room in one.
    val padded = if (number.isOneDigit) 0 else number.line.size.width + style.horizontalPadding.roundToPx() * 2
    return IntSize(width = maxOf(style.minWidth.roundToPx(), height, padded), height = height)
}

/**
 * The pill, round at its two ends, or the dot, and the number in the middle of it.
 *
 * The number is set by its digits and not by its line: the middle of a digit is put on the middle of the pill. A line
 * has more room above its digits than below them, and in a pill a few pixels taller than a digit that shows.
 */
private fun DrawScope.drawBadge(
    colors: BadgeColors,
    number: BadgeNumber?
) {
    drawRoundRect(color = colors.container, cornerRadius = CornerRadius(size.minDimension / 2f))
    if (number == null) return
    val set = number.line.layoutInput.style.fontSize.toPx()
    val baseline = (size.height / 2f + set * HALF_A_CAPITAL).fastRoundToInt()
    // By where the line's digits are and not by the line's box. The box is wider than its digits, and a line that
    // reads from the right keeps what is over at its left. The digits start on a whole pixel either way.
    val start = ((size.width - (number.right - number.left)) / 2f).fastRoundToInt()
    val topLeft = Offset(start - number.left, (baseline - number.baseline).toFloat())
    drawText(textLayoutResult = number.line, color = colors.content, topLeft = topLeft)
}

/**
 * What a screen reader is told of a badge: its description, or nothing.
 *
 * Where it is described the number is its text, which a test can read and a screen reader does not, since a
 * description goes before a text. A hidden badge says nothing at all, not even its number: what it sits in, a tab or a
 * row that is pressed as one, takes in what its children say, and with its number for its text a hidden badge on a
 * tab would be read as "Inbox, 3".
 */
private fun Modifier.badgeSemantics(
    contentDescription: String?,
    label: String?
): Modifier = semantics {
    if (contentDescription != null) {
        this.contentDescription = contentDescription
        if (label != null) text = AnnotatedString(label)
    } else {
        hideFromAccessibility()
    }
}

/**
 * The baselines of what a badge sits on, for the box to give as its own. A box that says nothing takes its
 * children's, the badge's among them: so it says where its content's are, and that there are none where its content
 * has none.
 */
private fun Placeable?.baselines(): Map<AlignmentLine, Int> {
    val anchor = this ?: return emptyMap()
    return mapOf(FirstBaseline to anchor[FirstBaseline], LastBaseline to anchor[LastBaseline])
}

/**
 * Where the left edge of a badge goes for it to lie on [point] of a [box]. A badge as wide as it is tall has its
 * middle there. A wider one has the middle of its round end there, the end nearer the middle of the box, and the rest
 * of it beyond: a count that grows leaves what it sits on as much in view as one digit does.
 */
private fun Placeable.leftOn(
    point: IntOffset,
    box: IntSize
): Int {
    val end = minOf(width, height)
    return when {
        point.x * 2 > box.width -> point.x - end / 2
        point.x * 2 < box.width -> point.x + end / 2 - width
        else -> point.x - width / 2
    }
}

/**
 * The point of a box of [space] that [alignment] names, from its left edge: a corner, the middle of an edge. For
 * [BadgeOverlap.Circular] a corner is drawn in to the circle, or the ellipse, that the box holds: the point of it
 * that lies towards that corner.
 */
private fun BadgeOverlap.pointOn(
    space: IntSize,
    alignment: Alignment,
    direction: LayoutDirection
): IntOffset {
    val point = alignment.align(IntSize.Zero, space, direction)
    if (this == BadgeOverlap.Rectangular) return point
    val middle = Offset(space.width / 2f, space.height / 2f)
    // How far towards each edge the point is: one at the edge, nothing in the middle. A corner is one both ways,
    // which is past the circle.
    val across = if (middle.x > 0f) (point.x - middle.x) / middle.x else 0f
    val down = if (middle.y > 0f) (point.y - middle.y) / middle.y else 0f
    val reach = maxOf(1f, hypot(across, down))
    return IntOffset(
        x = (middle.x + across / reach * middle.x).fastRoundToInt(),
        y = (middle.y + down / reach * middle.y).fastRoundToInt()
    )
}

/**
 * These colours with the colours of [tone]'s role where one is not set: what a badge is drawn in. A badge is filled
 * in every tone, from the role's `color` and `onColor`.
 */
@Composable
@ReadOnlyComposable
internal fun BadgeColors?.orToneOf(tone: BadgeTone): BadgeColors {
    val theme = PantrixTheme.colors
    val role = tone.role(theme)
    val own = this ?: BadgeColors()
    return BadgeColors(
        container = own.container.takeOrElse { role.color },
        content = own.content.takeOrElse {
            theme.contentOn(own.container, usual = role.color, otherwise = role.onColor)
        }
    )
}

/** The theme's role this tone names. */
private fun BadgeTone.role(colors: PantrixColors): PantrixColor = when (this) {
    BadgeTone.Primary -> colors.primary
    BadgeTone.Info -> colors.info
    BadgeTone.Success -> colors.success
    BadgeTone.Warning -> colors.warning
    BadgeTone.Danger -> colors.danger
    BadgeTone.Neutral -> colors.neutral
}

/**
 * The largest count that is written out unless the caller says otherwise: two digits. A tab's badge and a
 * destination's have it too.
 */
internal const val DEFAULT_MAX_COUNT = 99
