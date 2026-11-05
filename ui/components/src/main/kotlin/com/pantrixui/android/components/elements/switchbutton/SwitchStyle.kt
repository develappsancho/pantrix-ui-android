package com.pantrixui.android.components.elements.switchbutton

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
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixSwitchButton]'s track and its thumb: how large each is, the track's edge, and what the thumb looks like.
 *
 * The thumb has three sizes. It grows from off to on, and further while it is held, as Android's own switch has it:
 * that change is the switch's own motion. A style that gives the three one size keeps the thumb as it is.
 *
 * The thumb sits in the middle of the track's round end, as far from the end as from the sides, at every size: the
 * room around it is what the track's height leaves, and no value of its own.
 *
 * [strokeWidth] is the edge of a track that is off, in the border colour, which marks where the control is at 3:1
 * against what it sits on, as Android's own switch draws it.
 *
 * None of it follows the density: a track, its thumb and its edge are not air. The space between the track and its
 * label does, since it comes from the theme's spacing. A switch's colours are not part of its style: they come from
 * its state, and from [SwitchColors] where a switch has its own.
 *
 * @property trackWidth The track's width, its edge included.
 * @property trackHeight The track's height, its edge included. The track's ends are as round as it is tall.
 * @property thumbSizeOff The thumb's width and height while the switch is off.
 * @property thumbSizeOn The thumb's width and height while the switch is on.
 * @property thumbSizePressed The thumb's width and height while it is pressed or dragged.
 * @property strokeWidth How thick the edge of a track that is off is. Zero draws none.
 * @property thumbAlwaysLight True keeps the thumb white whatever the theme and the state, standing out from its track
 *   by its shadow. False draws it in the border colour when off and in the colour paired with the track's fill when
 *   on, as Android's own switch has it. Null is unspecified.
 * @property thumbShadow How far the thumb stands above the track: the size of the shadow under it. Zero draws none.
 */
@Immutable
public class SwitchStyle(
    public val trackWidth: Dp = Dp.Unspecified,
    public val trackHeight: Dp = Dp.Unspecified,
    public val thumbSizeOff: Dp = Dp.Unspecified,
    public val thumbSizeOn: Dp = Dp.Unspecified,
    public val thumbSizePressed: Dp = Dp.Unspecified,
    public val strokeWidth: Dp = Dp.Unspecified,
    public val thumbAlwaysLight: Boolean? = null,
    public val thumbShadow: Dp = Dp.Unspecified
) : PantrixStyle<SwitchStyle> {
    override fun merge(other: SwitchStyle?): SwitchStyle = if (other == null) {
        this
    } else {
        SwitchStyle(
            trackWidth = other.trackWidth.takeOrElse { trackWidth },
            trackHeight = other.trackHeight.takeOrElse { trackHeight },
            thumbSizeOff = other.thumbSizeOff.takeOrElse { thumbSizeOff },
            thumbSizeOn = other.thumbSizeOn.takeOrElse { thumbSizeOn },
            thumbSizePressed = other.thumbSizePressed.takeOrElse { thumbSizePressed },
            strokeWidth = other.strokeWidth.takeOrElse { strokeWidth },
            thumbAlwaysLight = other.thumbAlwaysLight ?: thumbAlwaysLight,
            thumbShadow = other.thumbShadow.takeOrElse { thumbShadow }
        )
    }

    /** Nothing here is air: the track, its thumb and its edge stay as they are. */
    override fun scaled(scale: Float): SwitchStyle = this

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SwitchStyle &&
            trackWidth == other.trackWidth &&
            trackHeight == other.trackHeight &&
            thumbSizeOff == other.thumbSizeOff &&
            thumbSizeOn == other.thumbSizeOn &&
            thumbSizePressed == other.thumbSizePressed &&
            strokeWidth == other.strokeWidth &&
            thumbAlwaysLight == other.thumbAlwaysLight &&
            thumbShadow == other.thumbShadow
    }

    override fun hashCode(): Int = arrayOf(
        trackWidth,
        trackHeight,
        thumbSizeOff,
        thumbSizeOn,
        thumbSizePressed,
        strokeWidth,
        thumbAlwaysLight,
        thumbShadow
    ).contentHashCode()

    override fun toString(): String = "SwitchStyle(trackWidth=$trackWidth, trackHeight=$trackHeight, " +
        "thumbSizeOff=$thumbSizeOff, thumbSizeOn=$thumbSizeOn, thumbSizePressed=$thumbSizePressed, " +
        "strokeWidth=$strokeWidth, thumbAlwaysLight=$thumbAlwaysLight, thumbShadow=$thumbShadow)"

    /** The switch's style key: `PantrixTheme.style(SwitchStyle)`. */
    public companion object : PantrixStyleKey<SwitchStyle>("switch") {
        override val preset: SwitchStyle = SwitchStyle(
            trackWidth = 52.dp,
            trackHeight = 32.dp,
            thumbSizeOff = 16.dp,
            thumbSizeOn = 24.dp,
            thumbSizePressed = 28.dp,
            strokeWidth = 2.dp,
            thumbAlwaysLight = false,
            thumbShadow = 0.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): SwitchStyle? {
            return if (overrides.hasOverridesFor(name)) {
                SwitchStyle(
                    trackWidth = overrides.dimension("switch.trackWidth"),
                    trackHeight = overrides.dimension("switch.trackHeight"),
                    thumbSizeOff = overrides.dimension("switch.thumbSizeOff"),
                    thumbSizeOn = overrides.dimension("switch.thumbSizeOn"),
                    thumbSizePressed = overrides.dimension("switch.thumbSizePressed"),
                    strokeWidth = overrides.dimension("switch.strokeWidth"),
                    thumbShadow = overrides.dimension("switch.thumbShadow")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixSwitchButton] is painted with, for a switch that does not take the theme's: a colour that is set is
 * used, and one that is left out stays the theme's role.
 *
 * ```
 * PantrixSwitchButton(
 *     checked = notifications,
 *     onCheckedChange = { notifications = it },
 *     label = stringResource(R.string.notifications),
 *     colors = SwitchColors(checkedTrack = brand)
 * )
 * ```
 *
 * They are the colours of a switch that can be turned. A disabled one is drawn in the theme's disabled roles whatever
 * is given here. Between off and on the track and the thumb turn from one colour to the other as the thumb moves.
 *
 * A track given here that is one of the theme's own colours brings the thumb the theme pairs with it, unless the thumb
 * is given too or the style keeps it light. A track no role has does not: the thumb on it is the caller's to give.
 *
 * @property checkedTrack The track's fill when the switch is on. The theme's `primary`.
 * @property checkedThumb The thumb when the switch is on: the colour that stands out on [checkedTrack]. The primary
 *   role's `onColor`, or white where the style keeps the thumb light.
 * @property uncheckedTrack The track's fill when the switch is off. A tint of the theme's `borderStrong`.
 * @property uncheckedThumb The thumb when the switch is off: the colour that stands out on [uncheckedTrack]. The
 *   theme's `borderStrong`, or white where the style keeps the thumb light.
 * @property border The edge of a track that is off, where the style draws one. The theme's `borderStrong`: a switch
 *   that is off is seen by its edge and its thumb.
 */
@Immutable
public data class SwitchColors(
    public val checkedTrack: Color = Color.Unspecified,
    public val checkedThumb: Color = Color.Unspecified,
    public val uncheckedTrack: Color = Color.Unspecified,
    public val uncheckedThumb: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified
)

/**
 * These colours with the theme's roles where one is not set: what a switch is drawn in. With [thumbAlwaysLight] the
 * thumb is white at both ends unless it is given a colour.
 */
@Composable
@ReadOnlyComposable
internal fun SwitchColors?.orTheme(thumbAlwaysLight: Boolean): SwitchColors {
    val theme = PantrixTheme.colors
    val own = this ?: SwitchColors()
    // The strong edge, and not a box's soft one: a switch that is off has to be seen before it is turned on.
    val mark = theme.borderStrong
    val off = mark.copy(alpha = OFF_TINT)
    return SwitchColors(
        checkedTrack = own.checkedTrack.takeOrElse { theme.primary.color },
        checkedThumb = own.checkedThumb.takeOrElse {
            if (thumbAlwaysLight) {
                Color.White
            } else {
                theme.contentOn(own.checkedTrack, usual = theme.primary.color, otherwise = theme.primary.onColor)
            }
        },
        uncheckedTrack = own.uncheckedTrack.takeOrElse { off },
        uncheckedThumb = own.uncheckedThumb.takeOrElse {
            if (thumbAlwaysLight) {
                Color.White
            } else {
                theme.contentOn(own.uncheckedTrack, usual = off, otherwise = mark)
            }
        },
        border = own.border.takeOrElse { mark }
    )
}

/**
 * How much of the border colour fills a track that is off: enough to see the track where it has no edge, and little
 * enough for a thumb of that colour to stand out from it at 3:1 in both themes.
 */
private const val OFF_TINT = 0.18f
