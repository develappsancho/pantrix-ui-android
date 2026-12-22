package com.pantrixui.android.components.data.tag

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpSize
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.common.pressReach
import com.pantrixui.android.components.common.pulsing
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.checkTouchTarget
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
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
 * What a tag means: one of the theme's colour roles, so a brand changes every tag at once.
 *
 * The tone chooses the role, and [TagVariant] how much of it the tag wears. A tone says nothing by itself: a screen
 * reader hears the tag's words and not its colour, so what the colour means has to be in the words.
 */
public enum class TagTone {
    /** The brand's colour: the tag that matters most in a row of them. */
    Primary,

    /** Something worth knowing that is neither good nor bad: a type, a channel. */
    Info,

    /** Something that worked or is well: paid, in stock, passing. */
    Success,

    /** Something to look at before it becomes a problem: expiring, low stock. */
    Warning,

    /** Something that failed or cannot be undone: overdue, rejected. */
    Danger,

    /** A category with no judgement in it: a topic, a version. The default. */
    Neutral
}

/** How much of the page a tag takes: its weight, not its meaning. */
public enum class TagVariant {
    /** The role's pale fill, written in the colour the theme pairs with it. The default: read without shouting. */
    Soft,

    /** The role's full colour, written in its pair: for the one state a row is about. */
    Solid,

    /**
     * No fill, and an edge and the words in the role's full colour: for a page that has colour in it already. On a
     * fill that is not the theme's ground, the edge and the words are what is written there.
     */
    Outline
}

/**
 * A short label on a piece of data: a status, a category, a version.
 *
 * A tag is read. Something that is removed or chosen is a chip, and a count or a dot on another element is a badge.
 * Pressed by nothing, a tag takes no focus, has no touch target and is lower than a chip: it stands inside a row
 * without taking it over. Given [onClick], a tag that says how something stands also opens what changes it, a menu of
 * the choices, with a chevron as its [trailingIcon]: it is a button then, a stop for the keys, and its press is
 * reported as a `Tag` event. It keeps its own size in the layout, so that a tight row keeps its height, and a press
 * around it is its press too, as far as Android's touch target.
 *
 * The words carry the meaning, not the colour: "Overdue" in the danger tone says the same to someone who cannot see
 * that it is red. A tag whose words are a colour's name has nothing to say.
 *
 * A tag comes in four [size]s: [TagSize.Medium] in a row or a cell, [TagSize.ExtraSmall] and [TagSize.Small] beside a
 * name, a count or a role, and [TagSize.Large] alone over a pane. Each size has its height, its room, its icon and its
 * dot, and the type its words are set in, in [TagStyle].
 *
 * The words are one line, set in their size's type, the theme's footnote at [TagSize.Medium], with [textStyle] over it,
 * and are cut where the room ends. A larger type makes the tag taller. An [icon] or a [dot] stands before them, at the
 * start of the line, which is the right in a right-to-left layout, and so does a [leading] mark of the app's own. A
 * screen reader hears the tag as one thing, its words, or [contentDescription] in their place.
 *
 * ```
 * PantrixTag(text = stringResource(R.string.overdue), tone = TagTone.Danger, dot = true, tagKey = "state")
 * ```
 *
 * @param text what the tag says: a word or two.
 * @param modifier the tag's modifier.
 * @param tone the colour role the tag is drawn in.
 * @param variant how much of the role the tag wears.
 * @param icon drawn before the words, in their colour. It says nothing to a screen reader.
 * @param dot whether a small disc in the role's full colour stands before the words, where there is no [icon]: a
 *   status a row is in.
 * @param contentDescription what a screen reader says for the tag in place of its words, or null for the words.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this tag's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
 * @param textStyle the type the words are set in, over their size's: the fields it sets take the place of the size's
 *   [TagSizeStyle.textRole] and [TagSizeStyle.textWeight], as a type of the app's own in capitals does. Their colour
 *   is the tag's.
 * @param trailingIcon drawn after the words, in their colour: the chevron of a tag that opens a menu. It says nothing
 *   to a screen reader.
 * @param onClick called when the tag is pressed, which makes it a button; null for a tag that is only read.
 * @param size how large the tag is: its height, its room, its icon and dot, and its words' type.
 * @param leading what stands before the words in place of [icon] and [dot]: a mark of the app's own, as a workspace's
 *   initials or logo on a small tile. It is given the words' colour as its content colour, and is laid out as it is,
 *   at its own size: the tag grows to hold it. It says nothing to a screen reader unless it says something of its own.
 * @param pulse whether a ring grows out of the [dot] and fades, again and again: the mark of something live, as a
 *   stream that is being received. The ring takes no room. It is not drawn where the system asks for less motion, nor
 *   without a dot.
 * @param tagKey the tag's automation key: it is `Tag_<tagKey>`, and is tagged only when given one.
 */
@PantrixComponent(
    name = "Tag",
    category = "data",
    description = "A short label on a piece of data, a status, a category or a version, in a role's colour: " +
        "read, never pressed.",
    keywords = ["label", "status", "pill", "lozenge", "category", "version"]
)
@PantrixExample(
    title = "The state of a row",
    code = """
PantrixTag(text = stringResource(R.string.overdue), tone = TagTone.Danger, dot = true, tagKey = "state")
"""
)
@PantrixExample(
    title = "Topics beside a title",
    code = """
FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    PantrixText(text = article.title)
    article.topics.forEach { PantrixTag(text = it.name, variant = TagVariant.Outline) }
}
"""
)
@Composable
public fun PantrixTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: TagTone = TagTone.Neutral,
    variant: TagVariant = TagVariant.Soft,
    icon: ImageVector? = null,
    dot: Boolean = false,
    contentDescription: String? = null,
    style: TagStyle? = null,
    colors: TagColors? = null,
    textStyle: TextStyle = TextStyle.Default,
    trailingIcon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    size: TagSize = TagSize.Medium,
    leading: (@Composable () -> Unit)? = null,
    pulse: Boolean = false,
    tagKey: String? = null
) {
    val look = PantrixTheme.style(TagStyle, style)
    val resolved = look.forSize(size)
    val paint = colors.orToneOf(tone, variant)
    val shape = look.shape.toShape()
    // Not tagged without a key, as a badge is not: a tag in a row is found through the row.
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "Tag", tagKey = tagKey) else null
    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            .thenIf(onClick != null) { pressedAsAButton(shape, paint.content, tag, onClick ?: {}) }
            .checkName("Tag", contentDescription ?: text)
            .checkContrast("Tag") {
                listOf(ContrastPair("content on container", paint.content, paint.container, ContrastNeed.Text))
            }
            // One thing to hear: the words, or what is said in their place. Before the room around the words, which a
            // node's bounds would otherwise leave out, and a screen reader's frame with them.
            .semantics(mergeDescendants = true) {
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .defaultMinSize(minHeight = resolved.height)
            .background(paint.container, shape)
            .thenIf(paint.border.isSpecified) { edge(look.borderWidth, paint.border, shape, look.borderDash) }
            .padding(horizontal = resolved.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(resolved.iconPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leading != null -> ProvidePantrixContentColor(paint.content, leading)

            icon != null -> PantrixIcon(
                imageVector = icon,
                contentDescription = null,
                size = resolved.iconSize.toDp(),
                tint = paint.content
            )

            // Drawn, not filled with a shape: a shape is told to a screen reader, and a dot would be a node of its own.
            dot -> Box(
                Modifier.size(resolved.dotSize).pulsing(paint.dot, pulse).drawBehind { drawCircle(paint.dot) }
            )
        }
        PantrixText(
            text = text,
            style = resolved.type().merge(textStyle),
            color = paint.content,
            maxLines = 1,
            role = if (contentDescription != null) TextRole.Decorative else TextRole.Label
        )
        trailingIcon?.let { icon ->
            PantrixIcon(
                imageVector = icon,
                contentDescription = null,
                size = resolved.iconSize.toDp(),
                tint = paint.content
            )
        }
    }
}

/**
 * A tag that is pressed: a press around it as far as Android's touch target, with no room taken for that in the
 * layout, a focus ring where it stands, what a pointer over it and a press draw in its [content] colour within its
 * [shape], and a button's role. The press is reported as a `Tag` event by its [tag] before [onClick] runs.
 */
private fun Modifier.pressedAsAButton(
    shape: Shape,
    content: Color,
    tag: String?,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val platform = PantrixTheme.platform
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val click = {
        analytics.track(PantrixUiEvent("Tag", "click", tag, screen))
        onClick()
    }
    val min = platform.minTouchTarget
    // As far as the target each way: a tag has no neighbours of its own to share the room with.
    val beyond = DpSize(min / 2, min / 2)
    this
        // Outermost, so that the reach is around the whole tag and not cut by the shape below.
        .pressReach(min, beyond, enabled = true, interactionSource = source, onClick = click)
        .checkTouchTarget(min, beyond)
        .focusRing(source, shape, focusRingWhereItStands(), platform.focusRingWidth)
        .clip(shape)
        .underAPointer(source, content)
        .clickable(source, pantrixPressIndicationWithColor(content), role = Role.Button, onClick = click)
}
