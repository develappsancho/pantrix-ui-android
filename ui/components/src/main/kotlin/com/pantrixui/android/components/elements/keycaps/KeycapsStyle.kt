package com.pantrixui.android.components.elements.keycaps

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * One [KeycapsSize]'s room in a keycap: how narrow the cap is at the least, and the room around its key.
 *
 * @property minWidth The cap's least width: a key of one character sits in a cap as wide as it is tall, or wider.
 * @property horizontalPadding The room on each side of the key's name, which a longer name grows the cap by.
 * @property verticalPadding The room over and under the key's name.
 */
@Immutable
public class KeycapSizeStyle(
    public val minWidth: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified
) : PantrixStyle<KeycapSizeStyle> {
    override fun merge(other: KeycapSizeStyle?): KeycapSizeStyle = if (other == null) {
        this
    } else {
        KeycapSizeStyle(
            minWidth = other.minWidth.takeOrElse { minWidth },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding }
        )
    }

    override fun scaled(scale: Float): KeycapSizeStyle = if (scale == 1f) {
        this
    } else {
        KeycapSizeStyle(
            minWidth = minWidth.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is KeycapSizeStyle && minWidth == other.minWidth &&
            horizontalPadding == other.horizontalPadding && verticalPadding == other.verticalPadding
    }

    override fun hashCode(): Int = arrayOf(minWidth, horizontalPadding, verticalPadding).contentHashCode()

    override fun toString(): String = "KeycapSizeStyle(minWidth=$minWidth, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding)"
}

/**
 * [PantrixKeycaps]' geometry: the shape of a cap, its edge, the room between two caps, and a cap's room for each
 * [KeycapsSize].
 *
 * @property shape A cap's shape: [ShapeRole.Small], a key's slight rounding.
 * @property borderWidth How wide the edge around a cap is.
 * @property gap The room between two caps.
 * @property small [KeycapsSize.Small]'s room in a cap.
 * @property medium [KeycapsSize.Medium]'s room in a cap.
 */
@Immutable
public class KeycapsStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val small: KeycapSizeStyle = KeycapSizeStyle(),
    public val medium: KeycapSizeStyle = KeycapSizeStyle()
) : PantrixStyle<KeycapsStyle> {
    override fun merge(other: KeycapsStyle?): KeycapsStyle = if (other == null) {
        this
    } else {
        KeycapsStyle(
            shape = other.shape.takeOrElse { shape },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            gap = other.gap.takeOrElse { gap },
            small = small.merge(other.small),
            medium = medium.merge(other.medium)
        )
    }

    // The edge stays a hairline: it is a key's outline, which a denser screen does not need thinner.
    override fun scaled(scale: Float): KeycapsStyle = if (scale == 1f) {
        this
    } else {
        KeycapsStyle(
            shape = shape,
            borderWidth = borderWidth,
            gap = gap.scaledForDensity(scale),
            small = small.scaled(scale),
            medium = medium.scaled(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is KeycapsStyle && shape == other.shape && borderWidth == other.borderWidth &&
            gap == other.gap && small == other.small && medium == other.medium
    }

    override fun hashCode(): Int = arrayOf(shape, borderWidth, gap, small, medium).contentHashCode()

    override fun toString(): String =
        "KeycapsStyle(shape=$shape, borderWidth=$borderWidth, gap=$gap, small=$small, medium=$medium)"

    /** The keycaps' style key: `PantrixTheme.style(KeycapsStyle)`. */
    public companion object : PantrixStyleKey<KeycapsStyle>("keycaps") {
        override val preset: KeycapsStyle = KeycapsStyle(
            shape = ShapeRole.Small,
            borderWidth = 1.dp,
            gap = 4.dp,
            small = KeycapSizeStyle(minWidth = 18.dp, horizontalPadding = 5.dp, verticalPadding = 1.dp),
            medium = KeycapSizeStyle(minWidth = 22.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): KeycapsStyle? = if (overrides.hasOverridesFor(name)) {
            KeycapsStyle(
                shape = overrides.shape("keycaps.shape"),
                borderWidth = overrides.dimension("keycaps.borderWidth"),
                gap = overrides.dimension("keycaps.gap"),
                small = overrides.keycapSize("small"),
                medium = overrides.keycapSize("medium")
            )
        } else {
            null
        }

        private fun ComponentTokenOverrides.keycapSize(size: String) = KeycapSizeStyle(
            minWidth = dimension("keycaps.size.$size.minWidth"),
            horizontalPadding = dimension("keycaps.size.$size.horizontalPadding"),
            verticalPadding = dimension("keycaps.size.$size.verticalPadding")
        )
    }
}

/** This style's room in a cap for [size]. */
internal fun KeycapsStyle.forSize(size: KeycapsSize): KeycapSizeStyle = when (size) {
    KeycapsSize.Small -> small
    KeycapsSize.Medium -> medium
}
