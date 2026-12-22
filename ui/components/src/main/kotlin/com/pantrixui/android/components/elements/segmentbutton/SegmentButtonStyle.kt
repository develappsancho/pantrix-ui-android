package com.pantrixui.android.components.elements.segmentbutton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * [PantrixSegmentButton]'s geometry: the track, the pill that slides inside it, and the room each segment gives its
 * label.
 *
 * The pill has no shape of its own: it is the track's shape with each corner smaller by [trackPadding], so the two
 * curve around the same centres on every brand's shape scale. A pill as round as the track would look rounder than
 * the room it is in.
 *
 * The control is Android's segmented button: 40dp tall, a pill throughout, its icon the icon size scale's `lg`, as the
 * pill is as tall as a small button.
 *
 * The height, the two paddings and the gap follow the density, since they are the room around the labels. The icon's
 * size and the shape do not.
 *
 * @property shape The track's shape: a step of the brand's shape scale, or a fixed shape.
 * @property height The track's height. A label set larger than it has room for, at a large font scale, makes the
 *   track taller.
 * @property trackPadding The room between the track's edge and the pill.
 * @property segmentPadding The room on each side of a segment's label.
 * @property iconGap Between a segment's icon and its label.
 * @property iconSize The width and height of a segment's icon.
 * @property borderWidth The width of the edge drawn inside the track, in [SegmentButtonColors.border]: none unless
 *   given. [trackPadding] is measured from the track's outer edge, the edge's width in it.
 * @property segmentGap The room between two segments: none unless given.
 * @property pillShadow The shadow under the pill, drawn as a page draws one: none unless given.
 * @property labelRole The role of the type scale the labels are set in: the label's role unless given. A call's own
 *   `labelStyle` goes over it.
 * @property labelWeight The labels' weight: their role's own unless given, as a design whose controls are bold gives
 *   it.
 */
@Immutable
public class SegmentButtonStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val height: Dp = Dp.Unspecified,
    public val trackPadding: Dp = Dp.Unspecified,
    public val segmentPadding: Dp = Dp.Unspecified,
    public val iconGap: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val segmentGap: Dp = Dp.Unspecified,
    public val pillShadow: ShadowSpec = ShadowSpec.Unspecified,
    public val labelRole: TypeRole? = null,
    public val labelWeight: FontWeight? = null
) : PantrixStyle<SegmentButtonStyle> {
    override fun merge(other: SegmentButtonStyle?): SegmentButtonStyle = if (other == null) {
        this
    } else {
        SegmentButtonStyle(
            shape = other.shape.takeOrElse { shape },
            height = other.height.takeOrElse { height },
            trackPadding = other.trackPadding.takeOrElse { trackPadding },
            segmentPadding = other.segmentPadding.takeOrElse { segmentPadding },
            iconGap = other.iconGap.takeOrElse { iconGap },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            segmentGap = other.segmentGap.takeOrElse { segmentGap },
            pillShadow = other.pillShadow.takeOrElse { pillShadow },
            labelRole = other.labelRole ?: labelRole,
            labelWeight = other.labelWeight ?: labelWeight
        )
    }

    override fun scaled(scale: Float): SegmentButtonStyle = if (scale == 1f) {
        this
    } else {
        SegmentButtonStyle(
            shape = shape,
            height = height.scaledForDensity(scale),
            trackPadding = trackPadding.scaledForDensity(scale),
            segmentPadding = segmentPadding.scaledForDensity(scale),
            iconGap = iconGap.scaledForDensity(scale),
            iconSize = iconSize,
            borderWidth = borderWidth,
            segmentGap = segmentGap.scaledForDensity(scale),
            pillShadow = pillShadow,
            labelRole = labelRole,
            labelWeight = labelWeight
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SegmentButtonStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    override fun toString(): String = "SegmentButtonStyle(shape=$shape, height=$height, trackPadding=$trackPadding, " +
        "segmentPadding=$segmentPadding, iconGap=$iconGap, iconSize=$iconSize, borderWidth=$borderWidth, " +
        "segmentGap=$segmentGap, pillShadow=$pillShadow, labelRole=$labelRole, labelWeight=$labelWeight)"

    private fun fields(): Array<Any?> = arrayOf(
        shape,
        height,
        trackPadding,
        segmentPadding,
        iconGap,
        iconSize,
        borderWidth,
        segmentGap,
        pillShadow,
        labelRole,
        labelWeight
    )

    /** The control's style key: `PantrixTheme.style(SegmentButtonStyle)`. */
    public companion object : PantrixStyleKey<SegmentButtonStyle>("segmentButton") {
        override val preset: SegmentButtonStyle = SegmentButtonStyle(
            shape = ShapeRole.Full,
            height = 40.dp,
            trackPadding = 4.dp,
            segmentPadding = 12.dp,
            iconGap = 8.dp,
            iconSize = IconSizeRole.Large
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): SegmentButtonStyle? {
            return if (overrides.hasOverridesFor(name)) {
                SegmentButtonStyle(
                    shape = overrides.shape("segmentButton.shape"),
                    height = overrides.dimension("segmentButton.height"),
                    trackPadding = overrides.dimension("segmentButton.trackPadding"),
                    segmentPadding = overrides.dimension("segmentButton.segmentPadding"),
                    iconGap = overrides.dimension("segmentButton.iconGap"),
                    iconSize = overrides.iconSize("segmentButton.iconSize")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixSegmentButton] is painted with, for a control that does not take the theme's: a colour that is set is
 * used, and one that is left out stays the theme's role.
 *
 * ```
 * PantrixSegmentButton(
 *     options = sorts,
 *     selected = sort,
 *     onSelect = { sort = it },
 *     colors = SegmentButtonColors(pill = brand, selectedContent = onBrand)
 * )
 * ```
 *
 * They are the colours of segments that can be chosen. A disabled control's track and a segment that cannot be chosen
 * are drawn in the theme's disabled roles whatever is given here; the pill keeps its colour, so that the choice can
 * still be read.
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property track The track the segments stand on. The neutral role's `container`.
 * @property pill The pill under the chosen segment. The theme's `surface`.
 * @property selectedContent The label and the icon of the chosen segment: the colour that reads on [pill]. The
 *   theme's `primary`.
 * @property unselectedContent The label and the icon of the other segments: the colour that reads on [track]. The
 *   theme's `textSecondary`.
 * @property border The edge inside the track, where its style gives the edge a width. The theme's `border`.
 */
@Immutable
public data class SegmentButtonColors(
    public val track: Color = Color.Unspecified,
    public val pill: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val unselectedContent: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified
)

/** These colours with the theme's roles where one is not set: what a segment button is drawn in. */
@Composable
@ReadOnlyComposable
internal fun SegmentButtonColors?.orTheme(): SegmentButtonColors {
    val theme = PantrixTheme.colors
    val own = this ?: SegmentButtonColors()
    return SegmentButtonColors(
        track = own.track.takeOrElse { theme.neutral.container },
        pill = own.pill.takeOrElse { theme.surface },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.pill, usual = theme.surface, otherwise = theme.primary.color)
        },
        unselectedContent = own.unselectedContent.takeOrElse {
            theme.contentOn(own.track, usual = theme.neutral.container, otherwise = theme.textSecondary)
        },
        border = own.border.takeOrElse { theme.border }
    )
}

/** The labels' type: the style's role, the label's unless it gives one, at the style's weight if it gives one. */
@Composable
@ReadOnlyComposable
internal fun SegmentButtonStyle.labelled(): TextStyle {
    val type = PantrixTheme.typography[labelRole ?: TypeRole.Label]
    return if (labelWeight == null) type else type.copy(fontWeight = labelWeight)
}
