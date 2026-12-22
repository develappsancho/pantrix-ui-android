package com.pantrixui.android.components.container.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.labelStyle
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeletonText
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A [PantrixCard] whose content has not arrived: the card's own surface, with bars where its header, its body and its
 * actions will be.
 *
 * It is built from the card's own shape, fill, shadow, padding and spacing rather than drawn to look like one, so the
 * frame the data arrives in is already there. Its bars take the room of what they stand for: the header's of a line of
 * the theme's title, the body's of [lines] lines of text in the type a `PantrixText` has by itself, the theme's
 * label, the footer's of medium buttons. A card with that content is as tall as its skeleton, and nothing below it
 * moves when the data arrives. The skeleton cannot know what a card holds: match [showHeader], [lines],
 * [footerButtons] and [mediaHeight] to the card it replaces.
 *
 * It is announced once, for the whole card. A dozen bars that each said they were loading would make a loading list
 * unusable with a screen reader. It fills the width it is given: a bar has no width of its own.
 *
 * @param modifier the skeleton's modifier.
 * @param variant the variant of the card it replaces: the same fill, shadow and edge.
 * @param style this call's own [CardStyle]: over every enclosing one and under the density. The footer's bars keep
 *   the theme's button shape.
 * @param shape the card's corners: by default the resolved style's. Given here, it wins over [style]'s.
 * @param colors the colours of the card it replaces, where that card has its own: the same fill and edge.
 * @param skeletonColors the bars' own colours, where they are not the theme's.
 * @param contentPadding the room around the bars, as around a card's content.
 * @param showHeader whether a bar stands in for the header: a line of the theme's title.
 * @param lines how many lines of text the bars stand in for, in the type a `PantrixText` has by itself.
 * @param footerButtons how many buttons the footer's bars stand in for.
 * @param mediaHeight the height of the media the card will show above its content, or null for a card without any.
 * @param contentDescription what a screen reader says for the whole skeleton, or null inside something that already
 *   says it is loading.
 * @param tagKey the skeleton's automation key: it is `CardSkeleton_<tagKey>`, and its bars have no tags of their own.
 *   Without one it has no tag.
 */
@PantrixComponent(
    name = "CardSkeleton",
    category = "container",
    description = "A card whose content has not arrived: the card's own surface with bars in place of its header, " +
        "body and actions, announced once.",
    keywords = ["card placeholder", "loading card", "shimmer card", "skeleton card"]
)
@PantrixExample(
    title = "In place of the card until its data arrives",
    code = """
if (order == null) {
    PantrixCardSkeleton(modifier = Modifier.fillMaxWidth(), lines = 2, footerButtons = 2)
} else {
    OrderCard(order, modifier = Modifier.fillMaxWidth())
}
"""
)
@PantrixExample(
    title = "A loading list, announced once",
    code = """
val loading = PantrixTheme.strings.loading
LazyColumn(Modifier.semantics { contentDescription = loading }) {
    items(count = 3, contentType = { "skeleton" }) {
        PantrixCardSkeleton(variant = CardVariant.Outlined, contentDescription = null)
    }
}
"""
)
@PantrixExample(
    title = "In the colours of the card it stands in for",
    code = """
val info = PantrixTheme.colors.info
PantrixCardSkeleton(
    modifier = Modifier.fillMaxWidth(),
    variant = CardVariant.Filled,
    colors = CardColors(container = info.container),
    skeletonColors = SkeletonColors(base = info.onContainer.copy(alpha = 0.3f), highlight = info.container),
    lines = 1
)
"""
)
@Composable
public fun PantrixCardSkeleton(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Elevated,
    style: CardStyle? = null,
    shape: Shape = PantrixTheme.style(CardStyle, style).shape.toShape(),
    colors: CardColors? = null,
    skeletonColors: SkeletonColors? = null,
    contentPadding: PaddingValues = PaddingValues(PantrixTheme.spacing.lg),
    showHeader: Boolean = true,
    lines: Int = DEFAULT_LINES,
    footerButtons: Int = 0,
    mediaHeight: Dp? = null,
    contentDescription: String? = PantrixTheme.strings.loading,
    tagKey: String? = null
) {
    val spacing = PantrixTheme.spacing
    val typography = PantrixTheme.typography
    val look = PantrixTheme.style(CardStyle, style)
    val tag = if (tagKey != null) rememberPantrixTestTag(component = "CardSkeleton", tagKey = tagKey) else null
    CardParts(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("CardSkeleton", contentDescription)
            .cardContainer(variant, look, shape, colors.orTheme(variant, hairline = look.hairline == true))
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription }
    ) {
        if (mediaHeight != null) {
            // Square: the card's own clip rounds the corners the media reaches.
            PantrixSkeleton(
                modifier = Modifier.fillMaxWidth().height(mediaHeight),
                shape = RectangleShape,
                colors = skeletonColors,
                contentDescription = null
            )
        }
        Column(
            modifier = Modifier.padding(contentPadding),
            // The footer's bars where the card's actions will be: at its foot, in a skeleton given a height.
            verticalArrangement = if (footerButtons > 0) FooterAtFoot(spacing.sm) else Arrangement.spacedBy(spacing.sm)
        ) {
            if (showHeader) {
                TextRoom(style = typography.title, lines = 1) {
                    PantrixSkeleton(
                        modifier = Modifier.fillMaxWidth(HEADER_WIDTH_FRACTION).height(spacing.lg),
                        colors = skeletonColors,
                        contentDescription = null
                    )
                }
            }
            if (lines > 0) {
                // The type a text is set in where it is given none: what a card's own lines are written in.
                TextRoom(style = typography.label, lines = lines) {
                    PantrixSkeletonText(lines = lines, colors = skeletonColors, contentDescription = null)
                }
            }
            if (footerButtons > 0) SkeletonFooter(buttons = footerButtons, colors = skeletonColors)
        }
    }
}

/**
 * [bars] in the room [lines] lines of [style] take, centred in it.
 *
 * A bar is thinner than the line of text it stands for. A card as tall as its bars grows when its text arrives, and
 * moves everything below it. So the type itself makes the room: a paragraph of blank lines, hidden from a screen
 * reader, which comes out as tall as the text will, in whatever font the theme draws and at the reader's text size.
 */
@Composable
private fun TextRoom(
    style: TextStyle,
    lines: Int,
    bars: @Composable () -> Unit
) {
    Box(contentAlignment = Alignment.CenterStart) {
        PantrixText(
            // A space on each line, so that each is laid out as a line of text is.
            text = remember(lines) { List(lines) { " " }.joinToString(separator = "\n") },
            style = style,
            role = TextRole.Decorative
        )
        bars()
    }
}

/**
 * Bars where the footer's buttons will be, at the end edge. Each takes the room a medium button takes, which is
 * Android's touch target where that is taller than the button, so the card is no taller once the buttons are there.
 *
 * A button is as tall as its label where a reader's larger type outgrows the height of its style. So the bar holds a
 * blank line of that label, hidden from a screen reader, and is as tall as the button will be at that type too.
 */
@Composable
private fun ColumnScope.SkeletonFooter(
    buttons: Int,
    colors: SkeletonColors?
) {
    val button = PantrixTheme.style(ButtonStyle)
    val height = button.medium.height
    Row(
        modifier = Modifier.align(Alignment.End),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        repeat(buttons) {
            Box(
                modifier = Modifier.heightIn(min = PantrixTheme.platform.minTouchTarget),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.width(FOOTER_BUTTON_WIDTH).heightIn(min = height)) {
                    PantrixText(text = " ", style = ButtonSize.Medium.labelStyle(), role = TextRole.Decorative)
                    PantrixSkeleton(
                        modifier = Modifier.matchParentSize(),
                        shape = button.shape.toShape(),
                        colors = colors,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

private const val DEFAULT_LINES = 3
private const val HEADER_WIDTH_FRACTION = 0.5f

/** A stand-in for a short button, whose real width is its label's: no style holds it. */
private val FOOTER_BUTTON_WIDTH: Dp = 88.dp
