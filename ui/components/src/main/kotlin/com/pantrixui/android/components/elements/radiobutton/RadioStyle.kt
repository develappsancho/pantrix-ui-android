package com.pantrixui.android.components.elements.radiobutton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixRadioButton]'s ring and the dot in it: how large each is, and how thick the ring.
 *
 * The ring is 20dp around a 10dp dot, as Android's own radio button has it.
 *
 * None of the three follows the density: a ring, its dot and its line are not air. The space between the ring and its
 * label does, since it comes from the theme's spacing. A radio button's colours are not part of its style: they come
 * from its state, and from [RadioColors] where a radio button has its own.
 *
 * @property size The ring's width and height, its line included.
 * @property dotSize The width and height of the dot in a selected ring.
 * @property strokeWidth How thick the ring's line is.
 */
@Immutable
public class RadioStyle(
    public val size: Dp = Dp.Unspecified,
    public val dotSize: Dp = Dp.Unspecified,
    public val strokeWidth: Dp = Dp.Unspecified
) : PantrixStyle<RadioStyle> {
    override fun merge(other: RadioStyle?): RadioStyle = if (other == null) {
        this
    } else {
        RadioStyle(
            size = other.size.takeOrElse { size },
            dotSize = other.dotSize.takeOrElse { dotSize },
            strokeWidth = other.strokeWidth.takeOrElse { strokeWidth }
        )
    }

    /** Nothing here is air: the ring, its dot and its line stay as they are. */
    override fun scaled(scale: Float): RadioStyle = this

    override fun equals(other: Any?): Boolean = this === other ||
        (other is RadioStyle && size == other.size && dotSize == other.dotSize && strokeWidth == other.strokeWidth)

    override fun hashCode(): Int = arrayOf(size, dotSize, strokeWidth).contentHashCode()

    override fun toString(): String = "RadioStyle(size=$size, dotSize=$dotSize, strokeWidth=$strokeWidth)"

    /** The radio button's style key: `PantrixTheme.style(RadioStyle)`. */
    public companion object : PantrixStyleKey<RadioStyle>("radio") {
        override val preset: RadioStyle = RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 2.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): RadioStyle? {
            return if (overrides.hasOverridesFor(name)) {
                RadioStyle(
                    size = overrides.dimension("radio.size"),
                    dotSize = overrides.dimension("radio.dotSize"),
                    strokeWidth = overrides.dimension("radio.strokeWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixRadioButton] and the options of [PantrixRadioGroup] are painted with, for ones that do not take the
 * theme's: a colour that is set is used, and one that is left out stays the theme's role.
 *
 * ```
 * PantrixRadioGroup(
 *     options = plans,
 *     selected = plan,
 *     onSelect = { plan = it },
 *     colors = RadioColors(selected = brand)
 * )
 * ```
 *
 * They are the colours of a radio button that can be selected and is not in error. A disabled one is drawn in the
 * theme's disabled role and one in error in its danger role, whatever is given here.
 *
 * @property selected The ring and the dot of the option that is chosen. The theme's `primary`.
 * @property unselected The ring of an option that is not. The theme's `borderStrong`: an empty ring is nothing but
 *   its line.
 */
@Immutable
public data class RadioColors(
    public val selected: Color = Color.Unspecified,
    public val unselected: Color = Color.Unspecified
)

/** These colours with the theme's roles where one is not set: what a radio button is drawn in. */
@Composable
@ReadOnlyComposable
internal fun RadioColors?.orTheme(): RadioColors {
    val theme = PantrixTheme.colors
    val own = this ?: RadioColors()
    return RadioColors(
        selected = own.selected.takeOrElse { theme.primary.color },
        unselected = own.unselected.takeOrElse { theme.borderStrong }
    )
}
