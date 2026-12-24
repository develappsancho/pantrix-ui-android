package com.pantrixui.android.components.container.card

import androidx.compose.foundation.Indication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.WrittenOn
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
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
import com.pantrixui.android.foundation.token.shadow.PantrixShadow
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.pantrixShadow
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/** How a [PantrixCard] stands off what it sits on. */
public enum class CardVariant {
    /** Lifted off the page by a shadow, on the surface colour. The default. */
    Elevated,

    /** Tinted rather than lifted, in the neutral role's container: for a card on a surface that is already raised. */
    Filled,

    /** Edged by a hairline in the divider colour: for dense lists of cards, where many shadows become noise. */
    Outlined
}

/**
 * A container for one subject: a header, a body and actions on a surface of their own, with media edge to edge above
 * them.
 *
 * Given [onClick], the whole card is one button. That is the accessible way to build a card that opens something: a
 * screen reader announces one target, with the card's text or its [contentDescription], rather than leaving the user
 * to find which of the card's children is the real link. A button in the [footer] keeps its own press.
 *
 * On the theme's surface, where an elevated and an outlined card stand, the card gives what it holds no colour: each
 * child draws in its own default, a text in `textPrimary`. A [CardVariant.Filled] card, and one given a role's colour
 * as its fill, gives the colour that reads on that fill. A card that cannot be pressed, one with [onClick] and
 * [enabled] false, gives its content the disabled colour instead, so its text and icons say that it cannot; a child
 * that sets a colour of its own keeps it.
 *
 * A card is as wide as its widest part, whether or not it has a footer. Given a width, usually with `fillMaxWidth()`,
 * its media spans it and its footer reaches its end edge. Given a height, as the cards of a row are given the height of
 * the tallest with `fillMaxHeight()`, its body fills it: the footer stands at the card's foot, and a child of the body
 * given `Modifier.weight(1f)` takes the room between, with what follows it at the bottom.
 *
 * @param modifier the card's modifier.
 * @param variant how the card stands off what it sits on: its fill, its shadow and its edge.
 * @param onClick when given, the whole card becomes one button, and a click is reported as a `Card` event that carries
 *   the variant.
 * @param enabled whether a card with [onClick] can be pressed. A card without one ignores it.
 * @param style this call's own style: over every enclosing one. Only the fields it sets change. A card's corners and
 *   depth are not scaled by the density.
 * @param shape the card's corners: by default the resolved style's. Given here, it wins over [style]'s.
 * @param colors this card's own colours: the ones it sets, with the variant's for the rest.
 * @param contentPadding the room around the header, the body and the footer. The media takes none.
 * @param header drawn above the body: usually the card's title.
 * @param media drawn edge to edge above the padded content, because a picture inset by the card's padding reads as a
 *   mistake.
 * @param footer the card's actions in a row at the end edge, the main one last: closest to the thumb, and where the
 *   eye finishes on a wide card. In a card taller than what it holds, they stand at its foot.
 * @param contentDescription what a screen reader says for the card. For a card with [onClick], name what it opens.
 * @param interactionSource the card's interactions, hoisted. The card keeps a source of its own when this is null.
 * @param tagKey the card's automation key: the card is `Card_<tagKey>`.
 * @param content the card's body, in a column whose children stand `spacing.sm` apart. A child given a weight takes
 *   the room a card's height leaves. A text in it that is given no style is set in the theme's `body`.
 */
@PantrixComponent(
    name = "Card",
    category = "container",
    description = "A container for one subject, with header, media and footer slots; one button when it has an " +
        "onClick.",
    keywords = ["panel", "tile", "container", "content card", "clickable card"]
)
@PantrixExample(
    title = "Header, body and actions",
    code = """
PantrixCard(
    modifier = Modifier.fillMaxWidth(),
    header = {
        PantrixText(text = order.title, style = PantrixTheme.typography.title, role = TextRole.Heading(level = 3))
    },
    footer = {
        PantrixButton(
            text = stringResource(R.string.cancel),
            onClick = onCancel,
            variant = ButtonVariant.Text,
            tagKey = "cancel"
        )
        PantrixButton(text = stringResource(R.string.save), onClick = onSave, tagKey = "save")
    }
) {
    PantrixText(text = order.summary)
}
"""
)
@PantrixExample(
    title = "The whole card as one target",
    code = """
PantrixCard(
    variant = CardVariant.Outlined,
    onClick = { openOrder(order.id) },
    contentDescription = stringResource(R.string.open_order, order.number),
    tagKey = "order"
) {
    PantrixText(text = order.title, style = PantrixTheme.typography.title)
    PantrixText(text = order.status, color = PantrixTheme.colors.textSecondary)
}
"""
)
@PantrixExample(
    title = "Media edge to edge",
    code = """
PantrixCard(
    modifier = Modifier.fillMaxWidth(),
    media = {
        PantrixImage(
            painter = painterResource(R.drawable.article_cover),
            modifier = Modifier.height(160.dp),
            contentScale = ContentScale.Crop
        )
    }
) {
    PantrixText(text = article.title, style = PantrixTheme.typography.title)
    PantrixText(text = article.summary, maxLines = 3)
}
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
val info = PantrixTheme.colors.info
PantrixCard(
    modifier = Modifier.fillMaxWidth(),
    variant = CardVariant.Filled,
    colors = CardColors(container = info.container, content = info.onContainer)
) {
    PantrixText(text = stringResource(R.string.new_feature), style = PantrixTheme.typography.title)
    PantrixText(text = stringResource(R.string.new_feature_summary))
}
"""
)
@PantrixExample(
    title = "Cards of one height in a row",
    code = """
Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
    plans.forEach { plan ->
        PantrixCard(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            footer = {
                PantrixButton(text = stringResource(R.string.choose), onClick = { choose(plan) }, tagKey = plan.id)
            }
        ) {
            PantrixText(text = plan.name, style = PantrixTheme.typography.title)
            PantrixText(text = plan.summary)
        }
    }
}
"""
)
@Composable
public fun PantrixCard(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Elevated,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    style: CardStyle? = null,
    shape: Shape = PantrixTheme.style(CardStyle, style).shape.toShape(),
    colors: CardColors? = null,
    contentPadding: PaddingValues = PaddingValues(PantrixTheme.spacing.lg),
    header: (@Composable () -> Unit)? = null,
    media: (@Composable () -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = PantrixTheme.colors
    val look = PantrixTheme.style(CardStyle, style)
    val own = colors.orTheme(variant, hairline = look.hairline == true)
    val platform = PantrixTheme.platform
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val tag = rememberPantrixTestTag("Card", tagKey = tagKey)
    val click = if (onClick == null) null else rememberCardClick(onClick, tag, variant)
    // A card with an action it cannot run says so in the colour of what it holds, whatever its own colours are.
    val contentColor = if (click != null && !enabled) theme.disabledContent else own.content
    // On the theme's surface the card gives its content no colour, and the press is drawn in the surface's own.
    val pressColor = contentColor.takeOrElse { theme.onSurface }
    val tagged = modifier
        .pantrixTestTag(tag)
        .checkName("Card", contentDescription)
        .checkContrast("Card") {
            if (click != null && !enabled) return@checkContrast emptyList()
            listOf(ContrastPair("content on container", own.content, own.container, ContrastNeed.Text))
        }
    // The ring comes before the shadow's layer and the clip, so that neither cuts off what is drawn outside the card.
    // A card that is no button never has focus, and has no ring to draw.
    val ringed = if (click == null) {
        tagged
    } else {
        tagged.focusRing(source, shape, focusRingWhereItStands(), platform.focusRingWidth)
    }

    CardParts(
        modifier = ringed
            .cardContainer(variant, look, shape, own)
            .thenIf(click != null) { underAPointer(source, pressColor) }
            .cardClick(click, enabled, source, pantrixPressIndicationWithColor(pressColor))
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription }
    ) {
        WrittenOn(fill = own.container, written = contentColor) {
            media?.invoke()
            CardBody(contentPadding = contentPadding, header = header, footer = footer, content = content)
        }
    }
}

/** The card's padded column: the header, the body's own children and the footer, `spacing.sm` apart. */
@Composable
private fun CardBody(
    contentPadding: PaddingValues,
    header: (@Composable () -> Unit)?,
    footer: (@Composable RowScope.() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier.padding(contentPadding),
        verticalArrangement = if (footer != null) FooterAtFoot(spacing.sm) else Arrangement.spacedBy(spacing.sm)
    ) {
        header?.invoke()
        ProvidePantrixTextStyle(PantrixTheme.typography.body) { content() }
        if (footer != null) {
            // Aligned to the end, not stretched to it: a row that filled the width would make every card with a
            // footer as wide as the space it is in, whatever it holds.
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                content = footer
            )
        }
    }
}

/**
 * The body's children [space] apart from the top, and the last of them, the footer, at the foot of a body taller than
 * they are: in a card given a height, the actions stand at its bottom.
 */
internal data class FooterAtFoot(private val space: Dp) : Arrangement.Vertical {
    override val spacing: Dp get() = space

    override fun Density.arrange(
        totalSize: Int,
        sizes: IntArray,
        outPositions: IntArray
    ) {
        val gap = space.roundToPx()
        var y = 0
        sizes.forEachIndexed { index, size ->
            outPositions[index] = y
            y += size + gap
        }
        if (sizes.isNotEmpty()) {
            val last = sizes.lastIndex
            outPositions[last] = maxOf(outPositions[last], totalSize - sizes[last])
        }
    }
}

/**
 * A card's parts, one under the other: the media, then the padded body.
 *
 * Each part is at least as wide as the card was told to be, which a column would not ask of its children: in a card
 * given a width the media spans it and the body reaches its end edge, where the footer goes. A card told no width is
 * as wide as its widest part, and no wider. The body, the last part, is at least as tall as the card's height leaves
 * it, so that a card given a height is filled by it; a card told no height is as tall as its parts.
 */
@Composable
internal fun CardParts(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        var heightLeft = constraints.maxHeight
        var heightUsed = 0
        val placeables = measurables.mapIndexed { index, measurable ->
            val body = index == measurables.lastIndex
            val least = if (body) (constraints.minHeight - heightUsed).coerceIn(0, heightLeft) else 0
            val placeable = measurable.measure(constraints.copy(minHeight = least, maxHeight = heightLeft))
            heightUsed += placeable.height
            if (heightLeft != Constraints.Infinity) heightLeft = (heightLeft - placeable.height).coerceAtLeast(0)
            placeable
        }
        val width = constraints.constrainWidth(placeables.maxOfOrNull { it.width } ?: 0)
        val height = constraints.constrainHeight(placeables.sumOf { it.height })
        layout(width, height) {
            var y = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x = 0, y = y)
                y += placeable.height
            }
        }
    }
}

/**
 * The card's own surface: the shadow of an elevated card, or the style's page shadow under an elevated or an outlined
 * one, the clip to [shape], the fill, and the hairline of a card that has one, which an outlined card does. The
 * shadow comes first, so the clip under it cannot cut the shadow off. [colors] are the resolved ones.
 */
@Composable
internal fun Modifier.cardContainer(
    variant: CardVariant,
    style: CardStyle,
    shape: Shape,
    colors: CardColors
): Modifier {
    val pageShadow = style.shadow != ShadowSpec.Unspecified && variant != CardVariant.Filled
    val elevation = if (variant == CardVariant.Elevated && !pageShadow) style.elevation else 0.dp
    val shadow = if (pageShadow) style.shadow.toShadow() else PantrixShadow.None
    return this
        .pantrixShadow(shadow, shape)
        .shadow(elevation, shape, clip = false)
        .clip(shape)
        .background(colors.container, shape)
        .thenIf(colors.border.isSpecified) { border(HAIRLINE, colors.border, shape) }
}

/** The whole card as one button, when it has a [click]: its children's text is read as the card's own. */
private fun Modifier.cardClick(
    click: (() -> Unit)?,
    enabled: Boolean,
    source: MutableInteractionSource,
    indication: Indication
): Modifier = if (click == null) {
    this
} else {
    clickable(
        interactionSource = source,
        indication = indication,
        enabled = enabled,
        role = Role.Button,
        onClick = click
    )
}

/** What a click on the card does: it is reported by the card's identity, never its content, and then runs [onClick]. */
@Composable
private fun rememberCardClick(
    onClick: () -> Unit,
    tag: String?,
    variant: CardVariant
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(tag, screen, variant, analytics) {
        {
            analytics.track(
                PantrixUiEvent(
                    component = "Card",
                    action = "click",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("variant" to variant.name)
                )
            )
            currentOnClick()
        }
    }
}

private val HAIRLINE: Dp = 1.dp
