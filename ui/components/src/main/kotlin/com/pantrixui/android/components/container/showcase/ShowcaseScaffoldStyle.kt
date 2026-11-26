package com.pantrixui.android.components.container.showcase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixShowcaseScaffold]'s geometry: how the room is shared between the showcase and the form, how wide the form is,
 * the rooms inside each side, and the card it stands as in a wide window.
 *
 * The rooms follow the density; the widths, the corners and the shadow do not. Its colours are not part of its
 * style: they are [ShowcaseScaffoldColors].
 *
 * @property showcaseShare How much of the room the showcase takes beside the form, more than nought and less than one:
 *   half. A fold that divides the room shares it instead.
 * @property formMaxWidth How wide the form, its header and its footer are at the most, in the middle of their side:
 *   440dp.
 * @property formPadding The room between the edges of the form's side and what it holds: 24dp.
 * @property sectionGap The room between the header, the form and the footer: 24dp.
 * @property showcasePadding The room between the edges of the showcase and what it holds: 24dp. The showcase's
 *   background runs to its edges.
 * @property showcaseInset The room around the showcase, inside its side, where it stands as a panel of its own: none,
 *   so that it reaches its side's edges.
 * @property showcaseShape The showcase's corners where it is inset: large. Not inset, it has the corners of what it
 *   stands in.
 * @property cardMaxWidth How wide the card the scaffold stands as in a wide window is at the most: 1120dp.
 * @property cardMaxHeight How tall that card is at the most: 760dp. A card with no showcase is as tall as its form.
 * @property cardMargin The room between that card and the window's edges, past the system's bars: 32dp.
 * @property cardShape That card's corners: large.
 * @property cardElevation The shadow under that card: 2dp.
 * @property barPadding The room above and below what a bar of the form's side holds: 12dp.
 */
@Immutable
public class ShowcaseScaffoldStyle(
    public val showcaseShare: Float = Float.NaN,
    public val formMaxWidth: Dp = Dp.Unspecified,
    public val formPadding: Dp = Dp.Unspecified,
    public val sectionGap: Dp = Dp.Unspecified,
    public val showcasePadding: Dp = Dp.Unspecified,
    public val showcaseInset: Dp = Dp.Unspecified,
    public val showcaseShape: ShapeSpec = ShapeSpec.Unspecified,
    public val cardMaxWidth: Dp = Dp.Unspecified,
    public val cardMaxHeight: Dp = Dp.Unspecified,
    public val cardMargin: Dp = Dp.Unspecified,
    public val cardShape: ShapeSpec = ShapeSpec.Unspecified,
    public val cardElevation: Dp = Dp.Unspecified,
    public val barPadding: Dp = Dp.Unspecified
) : PantrixStyle<ShowcaseScaffoldStyle> {
    init {
        require(showcaseShare.isNaN() || (showcaseShare > 0f && showcaseShare < 1f)) {
            "The showcase takes more than nought of the room and less than all of it: $showcaseShare"
        }
    }

    override fun merge(other: ShowcaseScaffoldStyle?): ShowcaseScaffoldStyle {
        return if (other == null) {
            this
        } else {
            ShowcaseScaffoldStyle(
                showcaseShare = if (other.showcaseShare.isNaN()) showcaseShare else other.showcaseShare,
                formMaxWidth = other.formMaxWidth.takeOrElse { formMaxWidth },
                formPadding = other.formPadding.takeOrElse { formPadding },
                sectionGap = other.sectionGap.takeOrElse { sectionGap },
                showcasePadding = other.showcasePadding.takeOrElse { showcasePadding },
                showcaseInset = other.showcaseInset.takeOrElse { showcaseInset },
                showcaseShape = other.showcaseShape.takeOrElse { showcaseShape },
                cardMaxWidth = other.cardMaxWidth.takeOrElse { cardMaxWidth },
                cardMaxHeight = other.cardMaxHeight.takeOrElse { cardMaxHeight },
                cardMargin = other.cardMargin.takeOrElse { cardMargin },
                cardShape = other.cardShape.takeOrElse { cardShape },
                cardElevation = other.cardElevation.takeOrElse { cardElevation },
                barPadding = other.barPadding.takeOrElse { barPadding }
            )
        }
    }

    /** The rooms are air, and follow the density; the widths, the corners and the shadow stay as they are. */
    override fun scaled(scale: Float): ShowcaseScaffoldStyle = if (scale == 1f) {
        this
    } else {
        ShowcaseScaffoldStyle(
            showcaseShare = showcaseShare,
            formMaxWidth = formMaxWidth,
            formPadding = formPadding.scaledForDensity(scale),
            sectionGap = sectionGap.scaledForDensity(scale),
            showcasePadding = showcasePadding.scaledForDensity(scale),
            showcaseInset = showcaseInset.scaledForDensity(scale),
            showcaseShape = showcaseShape,
            cardMaxWidth = cardMaxWidth,
            cardMaxHeight = cardMaxHeight,
            cardMargin = cardMargin.scaledForDensity(scale),
            cardShape = cardShape,
            cardElevation = cardElevation,
            barPadding = barPadding.scaledForDensity(scale)
        )
    }

    private val fields: List<Any>
        get() = listOf(
            showcaseShare,
            formMaxWidth,
            formPadding,
            sectionGap,
            showcasePadding,
            showcaseInset,
            showcaseShape,
            cardMaxWidth,
            cardMaxHeight,
            cardMargin,
            cardShape,
            cardElevation,
            barPadding
        )

    override fun equals(other: Any?): Boolean =
        this === other || (other is ShowcaseScaffoldStyle && fields == other.fields)

    override fun hashCode(): Int = fields.hashCode()

    override fun toString(): String = "ShowcaseScaffoldStyle(showcaseShare=$showcaseShare, " +
        "formMaxWidth=$formMaxWidth, formPadding=$formPadding, sectionGap=$sectionGap, " +
        "showcasePadding=$showcasePadding, showcaseInset=$showcaseInset, showcaseShape=$showcaseShape, " +
        "cardMaxWidth=$cardMaxWidth, cardMaxHeight=$cardMaxHeight, cardMargin=$cardMargin, cardShape=$cardShape, " +
        "cardElevation=$cardElevation, barPadding=$barPadding)"

    /** The showcase scaffold's style key: `PantrixTheme.style(ShowcaseScaffoldStyle)`. */
    public companion object : PantrixStyleKey<ShowcaseScaffoldStyle>("showcaseScaffold") {
        override val preset: ShowcaseScaffoldStyle = ShowcaseScaffoldStyle(
            showcaseShare = HALF,
            formMaxWidth = 440.dp,
            formPadding = 24.dp,
            sectionGap = 24.dp,
            showcasePadding = 24.dp,
            showcaseInset = 0.dp,
            showcaseShape = ShapeRole.Large,
            cardMaxWidth = 1120.dp,
            cardMaxHeight = 760.dp,
            cardMargin = 32.dp,
            cardShape = ShapeRole.Large,
            cardElevation = 2.dp,
            barPadding = 12.dp
        )
    }
}

/** Half of the room: the showcase's share beside the form. */
private const val HALF = 0.5f

/**
 * What [PantrixShowcaseScaffold] is painted with: a colour that is set is used, and one that is left out is the
 * theme's.
 *
 * ```
 * PantrixShowcaseScaffold(
 *     showcase = { Testimonial() },
 *     colors = ShowcaseScaffoldColors(showcase = brand.navy, showcaseContent = Color.White)
 * ) {
 *     SignInForm(form)
 * }
 * ```
 *
 * @property showcase The showcase's fill, under its background: the theme's primary colour.
 * @property showcaseContent What the showcase holds is drawn in, unless a child sets a colour of its own: the colour
 *   the theme pairs with [showcase] where that is one of its own, and the one on its primary colour otherwise. A fill
 *   the theme does not have is to be given its content too.
 * @property form The form's side: the theme's surface, as a card's.
 * @property backdrop What the card stands on in a wide window, under the backdrop the scaffold is given: the theme's
 *   background.
 * @property scrim The shade laid over the showcase's background with a [ShowcaseScrim]: the theme's scrim.
 */
@Immutable
public data class ShowcaseScaffoldColors(
    public val showcase: Color = Color.Unspecified,
    public val showcaseContent: Color = Color.Unspecified,
    public val form: Color = Color.Unspecified,
    public val backdrop: Color = Color.Unspecified,
    public val scrim: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what the scaffold is drawn in. */
@Composable
@ReadOnlyComposable
internal fun ShowcaseScaffoldColors?.orTheme(): ShowcaseScaffoldColors {
    val theme = PantrixTheme.colors
    val own = this ?: ShowcaseScaffoldColors()
    val showcase = own.showcase.takeOrElse { theme.primary.color }
    return ShowcaseScaffoldColors(
        showcase = showcase,
        showcaseContent = own.showcaseContent.takeOrElse {
            theme.contentOn(own.showcase, usual = theme.primary.color, otherwise = theme.primary.onColor)
        },
        form = own.form.takeOrElse { theme.surface },
        backdrop = own.backdrop.takeOrElse { theme.background },
        scrim = own.scrim.takeOrElse { theme.scrim }
    )
}
