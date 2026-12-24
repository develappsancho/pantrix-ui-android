package com.pantrixui.android.components.container.card

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixCard]'s geometry: its corners, and the shadow of its elevated variant.
 *
 * Neither value follows the density: a corner and a shadow are not air. A card's colours are not part of its style:
 * they come from its [CardVariant], and from [CardColors] where a card has its own.
 *
 * @property shape The card's corners: medium.
 * @property elevation The shadow under [CardVariant.Elevated]: 2dp. The other variants draw none.
 * @property shadow A shadow drawn as a page draws one, under an elevated card and under an outlined one, in place of
 *   [elevation]: unspecified in the preset, which keeps the elevation. A filled card draws none.
 * @property hairline Whether an elevated card has the hairline an outlined one has, the theme's `divider`: unspecified
 *   in the preset, which draws none. A design whose cards are set apart by their edge and lifted by their shadow gives
 *   true.
 */
@Immutable
public class CardStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val elevation: Dp = Dp.Unspecified,
    public val shadow: ShadowSpec = ShadowSpec.Unspecified,
    public val hairline: Boolean? = null
) : PantrixStyle<CardStyle> {
    override fun merge(other: CardStyle?): CardStyle {
        return if (other == null) {
            this
        } else {
            CardStyle(
                shape = other.shape.takeOrElse { shape },
                elevation = other.elevation.takeOrElse { elevation },
                shadow = other.shadow.takeOrElse { shadow },
                hairline = other.hairline ?: hairline
            )
        }
    }

    /** Nothing here is air: the corners and the shadow stay as they are. */
    override fun scaled(scale: Float): CardStyle = this

    override fun equals(other: Any?): Boolean = this === other ||
        (
            other is CardStyle && shape == other.shape && elevation == other.elevation && shadow == other.shadow &&
                hairline == other.hairline
        )

    override fun hashCode(): Int = arrayOf(shape, elevation, shadow, hairline).contentHashCode()

    override fun toString(): String =
        "CardStyle(shape=$shape, elevation=$elevation, shadow=$shadow, hairline=$hairline)"

    /** The card's style key: `PantrixTheme.style(CardStyle)`. */
    public companion object : PantrixStyleKey<CardStyle>("card") {
        override val preset: CardStyle = CardStyle(shape = ShapeRole.Medium, elevation = 2.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): CardStyle? {
            return if (overrides.hasOverridesFor(name)) {
                CardStyle(
                    shape = overrides.shape("card.shape"),
                    elevation = overrides.dimension("card.elevation"),
                    hairline = overrides.flag("card.hairline")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixCard] is painted with, for a card that does not take its variant's colours: a colour that is set is
 * used, and one that is left out stays the variant's.
 *
 * ```
 * PantrixCard(colors = CardColors(container = brand.container, content = brand.onContainer)) {
 *     PantrixText(text = stringResource(R.string.new_feature))
 * }
 * ```
 *
 * A card with an action it cannot run, one with `onClick` and `enabled` false, still gives its content the theme's
 * disabled colour, whatever [content] is.
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The card's fill. The theme's `surface`, or the neutral role's `container` in a
 *   [CardVariant.Filled] card.
 * @property content What the card holds is drawn in, where a child sets no colour of its own. Unless given, it is
 *   the colour that reads on [container]: none on the theme's `surface`, where each child draws in its own default, a
 *   text in `textPrimary`; the neutral role's `onContainer` in a filled card; `textPrimary` on the theme's
 *   `background`; on a role's colour the one the theme pairs with it; and `textPrimary` on a fill no role has, of which
 *   a line in the card is then a share, as the card's own edge is.
 * @property border The hairline around the card. The theme's `divider` on a [CardVariant.Outlined] card, and where
 *   that card is given a fill that is no ground of the theme's, on which that line would not read, a share of what is
 *   written there: the edge a subtle button has. The other variants have none unless one is given here.
 */
@Immutable
public data class CardColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified
)

/**
 * These colours with [variant]'s where one is not set: what a card is drawn in. The border can stay unset, which
 * draws none, and so can the content, which gives what the card holds no colour.
 *
 * The card names the pair of its fill and its content itself. Looked up by the fill's colour, the content's would be
 * wrong wherever a theme uses that colour for something else too: the dark theme fills a disabled control with the
 * colour of its neutral container.
 */
@Composable
@ReadOnlyComposable
internal fun CardColors?.orTheme(variant: CardVariant, hairline: Boolean = false): CardColors {
    val theme = PantrixTheme.colors
    val own = this ?: CardColors()
    val filled = variant == CardVariant.Filled
    val container = if (filled) theme.neutral.container else theme.surface
    // On the theme's surface a card gives what it holds no colour: each child draws in its own default there, a text
    // in `textPrimary`. A filled card is the neutral role's container, and gives the colour that reads on that.
    val content = if (filled) theme.neutral.onContainer else Color.Unspecified
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    // On a fill no role has, a text's own colour, in which the card's edge is drawn as well.
    val otherwise = if (onAGround || filled) content else theme.textPrimary
    val written = own.content.takeOrElse { theme.contentOn(own.container, usual = container, otherwise = otherwise) }
    return CardColors(
        container = own.container.takeOrElse { container },
        content = written,
        border = own.border.takeOrElse {
            when {
                variant == CardVariant.Filled || (variant == CardVariant.Elevated && !hairline) -> Color.Unspecified

                // The divider, not the border colour: a card's edge is decoration around content, not a control's.
                onAGround -> theme.divider

                // The theme draws that line for its own grounds. On a fill it is told by what is written there.
                else -> written.takeOrElse { theme.textPrimary }.asLineOnAFill()
            }
        }
    )
}
