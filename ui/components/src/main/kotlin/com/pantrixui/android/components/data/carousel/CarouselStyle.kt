package com.pantrixui.android.components.data.carousel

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
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** What says where a carousel is, under its slides. */
public enum class CarouselIndicator {
    /**
     * A dot for each slide, the current one in the brand's colour. A press before the dots' middle asks for the slide
     * before, and one after it for the slide after. More slides than a row of dots tells at a glance, more than ten,
     * are counted instead, as [Count] counts them.
     */
    Dots,

    /** The slide's number and how many there are, as `3 / 12`. */
    Count,

    /** Nothing. The slides say where they are themselves, or what the caller puts beside them does. */
    None
}

/** Where a carousel shows its two buttons, which turn it back a slide and on a slide. */
public enum class CarouselControls {
    /** Always, beside what says where the carousel is. */
    Always,

    /**
     * While the carousel is not used by touch, the default: with a mouse, which has no swipe, the buttons are how the
     * slides are turned. A phone or a tablet shows them while a mouse points at the carousel, or while a keyboard that
     * is connected to it is what was used last.
     */
    WithoutTouch,

    /** Nowhere: the slides are turned by a swipe, by the arrow keys, and by what the caller puts beside them. */
    Never
}

/** Where what says where a carousel is, and its buttons, stand. */
public enum class CarouselPlacement {
    /** Under the slides, in a row of their own. */
    Below,

    /**
     * Over the slides, as on a gallery of pictures: the two buttons at the slides' sides, half way up, and what says
     * where the carousel is at their foot. Each stands on a fill of the carousel's own, so that it reads on whatever
     * the slide shows, and takes no room of its own: the carousel is as tall as its slides.
     */
    Overlaid
}

/**
 * [PantrixCarousel]'s geometry and what it shows under its slides. The rooms follow the density; a dot does not.
 *
 * @property pageSpacing Between two slides, seen while one gives way to the next and beside a slide whose
 *   neighbours [peek].
 * @property peek How much room is kept at each side of the current slide, in which its neighbours show.
 * @property indicatorSize A dot of the indicator.
 * @property indicatorGap Between two dots.
 * @property indicatorSpacing Between the slides and what is under them. Where that stands over the slides, between
 *   it and the slides' edges.
 * @property indicator What says where the carousel is.
 * @property controls Where the two buttons are shown: while the carousel is not used by touch, unless told otherwise.
 * @property placement Whether those stand under the slides or over them.
 */
@Immutable
public class CarouselStyle(
    public val pageSpacing: Dp = Dp.Unspecified,
    public val peek: Dp = Dp.Unspecified,
    public val indicatorSize: Dp = Dp.Unspecified,
    public val indicatorGap: Dp = Dp.Unspecified,
    public val indicatorSpacing: Dp = Dp.Unspecified,
    public val indicator: CarouselIndicator? = null,
    public val controls: CarouselControls? = null,
    public val placement: CarouselPlacement? = null
) : PantrixStyle<CarouselStyle> {
    override fun merge(other: CarouselStyle?): CarouselStyle = if (other == null) {
        this
    } else {
        CarouselStyle(
            pageSpacing = other.pageSpacing.takeOrElse { pageSpacing },
            peek = other.peek.takeOrElse { peek },
            indicatorSize = other.indicatorSize.takeOrElse { indicatorSize },
            indicatorGap = other.indicatorGap.takeOrElse { indicatorGap },
            indicatorSpacing = other.indicatorSpacing.takeOrElse { indicatorSpacing },
            indicator = other.indicator ?: indicator,
            controls = other.controls ?: controls,
            placement = other.placement ?: placement
        )
    }

    override fun scaled(scale: Float): CarouselStyle = if (scale == 1f) {
        this
    } else {
        CarouselStyle(
            pageSpacing = pageSpacing.scaledForDensity(scale),
            peek = peek.scaledForDensity(scale),
            indicatorSize = indicatorSize,
            indicatorGap = indicatorGap.scaledForDensity(scale),
            indicatorSpacing = indicatorSpacing.scaledForDensity(scale),
            indicator = indicator,
            controls = controls,
            placement = placement
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is CarouselStyle && pageSpacing == other.pageSpacing && peek == other.peek &&
            indicatorSize == other.indicatorSize && indicatorGap == other.indicatorGap &&
            indicatorSpacing == other.indicatorSpacing && indicator == other.indicator &&
            controls == other.controls && placement == other.placement
    }

    override fun hashCode(): Int = arrayOf(
        pageSpacing,
        peek,
        indicatorSize,
        indicatorGap,
        indicatorSpacing,
        indicator,
        controls,
        placement
    ).contentHashCode()

    override fun toString(): String = "CarouselStyle(pageSpacing=$pageSpacing, peek=$peek, " +
        "indicatorSize=$indicatorSize, indicatorGap=$indicatorGap, indicatorSpacing=$indicatorSpacing, " +
        "indicator=$indicator, controls=$controls, placement=$placement)"

    /** The carousel's style key: `PantrixTheme.style(CarouselStyle)`. */
    public companion object : PantrixStyleKey<CarouselStyle>("carousel") {
        override val preset: CarouselStyle = CarouselStyle(
            pageSpacing = 8.dp,
            peek = 0.dp,
            indicatorSize = 8.dp,
            indicatorGap = 8.dp,
            indicatorSpacing = 12.dp,
            indicator = CarouselIndicator.Dots,
            controls = CarouselControls.WithoutTouch,
            placement = CarouselPlacement.Below
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): CarouselStyle? {
            return if (overrides.hasOverridesFor(name)) {
                CarouselStyle(
                    pageSpacing = overrides.dimension("carousel.pageSpacing"),
                    peek = overrides.dimension("carousel.peek"),
                    indicatorSize = overrides.dimension("carousel.indicatorSize"),
                    indicatorGap = overrides.dimension("carousel.indicatorGap"),
                    indicatorSpacing = overrides.dimension("carousel.indicatorSpacing")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixCarousel] is painted with under its slides, for a carousel that does not take the theme's colours:
 * a colour that is set is used, and one that is left out stays the theme's. The slides are the caller's own.
 *
 * ```
 * PantrixCarousel(…, colors = CarouselColors(indicator = PantrixTheme.colors.success.color))
 * ```
 *
 * A carousel has no fill of its own and stands on what is behind it. On a fill, which says what is written on it,
 * the current dot and the buttons are written in that, and the other dots in a share of it: the brand's colour and
 * the theme's border are colours for the theme's own grounds. So is the theme's disabled colour: a button at the end
 * it would turn past is drawn in that on the theme's grounds, and in a share of the buttons' colour on a fill and
 * where the buttons are given a colour.
 *
 * Over the slides, where a style puts them, the dots and the buttons do have a fill of their own, [overlay], and are
 * written in what reads on it, as on any other fill.
 *
 * @property indicator The dot of the current slide. The primary role's `color`.
 * @property indicatorTrack The dots of the other slides. The theme's `borderStrong`, which is told from a ground as
 *   a control's own mark is.
 * @property control The buttons. The theme's `onSurface`, an icon's colour.
 * @property overlay The fill behind the dots and behind each button where they stand over the slides. The theme's
 *   `onSurface`, the tone opposite the theme's grounds, thinned so that the slide shows through it. One of the
 *   theme's role colours given here brings the colour the theme pairs with it for what is written on it.
 */
@Immutable
public data class CarouselColors(
    public val indicator: Color = Color.Unspecified,
    public val indicatorTrack: Color = Color.Unspecified,
    public val control: Color = Color.Unspecified,
    public val overlay: Color = Color.Unspecified
)

/**
 * What is under a carousel's slides, or over them, is painted with: every colour resolved, and with them the one of
 * a button that cannot be pressed, which a caller does not choose. Over the slides, [overlay] is the fill the
 * carousel's parts stand on and [written] what is written on it, which a text there and a focus ring take; under
 * them there is no fill, and what is written is what the carousel stands on says, or nothing on a ground.
 */
@Immutable
internal data class CarouselPaint(
    val indicator: Color,
    val indicatorTrack: Color,
    val control: Color,
    val disabledControl: Color,
    val overlay: Color,
    val written: Color
)

/**
 * These colours with the theme's where one is not set: what is under a carousel's slides, where it stands, or over
 * them where it is [overlaid]. Over the slides it stands on the carousel's own fill, and is written in what reads on
 * that; under them it has no fill, and the paint's is none.
 */
@Composable
@ReadOnlyComposable
internal fun CarouselColors?.orTheme(overlaid: Boolean): CarouselPaint {
    val theme = PantrixTheme.colors
    val own = this ?: CarouselColors()
    // What is written on the fill the carousel's parts stand on: their own fill over the slides, the fill the
    // carousel stands on under them, or nothing on the theme's own grounds.
    val around = if (overlaid) {
        theme.contentOn(own.overlay, usual = theme.onSurface, otherwise = theme.textInverse)
    } else {
        LocalPantrixContentColor.current
    }
    val overlay = own.overlay.takeOrElse { theme.onSurface.copy(alpha = theme.onSurface.alpha * OVERLAY_SHARE) }
    val control = own.control.takeOrElse { around.takeOrElse { theme.onSurface } }
    // The theme's disabled colour is one for its own grounds, as its other colours are. On a fill, and where the
    // caller chose the buttons' colour, a button that cannot be pressed keeps a share of that colour.
    val themes = !own.control.isSpecified && !around.isSpecified
    return CarouselPaint(
        indicator = own.indicator.takeOrElse { around.takeOrElse { theme.primary.color } },
        indicatorTrack = own.indicatorTrack.takeOrElse {
            if (around.isSpecified) around.asLineOnAFill() else theme.borderStrong
        },
        control = control,
        disabledControl = if (themes) theme.disabledContent else control.copy(alpha = control.alpha * DISABLED_SHARE),
        overlay = if (overlaid) overlay else Color.Transparent,
        written = around
    )
}

/** How much of the tone opposite the theme's grounds the fill over the slides keeps: the slide shows through it. */
private const val OVERLAY_SHARE = 0.6f

/** How much of the buttons' colour one that cannot be pressed keeps on a fill, as a sidebar's row does. */
private const val DISABLED_SHARE = 0.38f
