package com.pantrixui.android.foundation.token.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec

/**
 * A brand's changes to component styles, by path: the first segment names the style and the rest the field, as in
 * `"button.shape"` or `"icon.size"`. Each style reads its own in [PantrixStyleKey.brandOverride], and a path no style
 * reads changes nothing.
 *
 * @property shapes The shapes the brand sets, as steps of its shape scale.
 * @property dimensions The sizes the brand sets: heights, paddings, icon sizes.
 */
@Immutable
public class ComponentTokenOverrides(
    public val shapes: Map<String, ShapeRole> = emptyMap(),
    public val dimensions: Map<String, Dp> = emptyMap()
) {
    private val components: Set<String> =
        (shapes.keys + dimensions.keys).mapTo(HashSet()) { it.substringBefore('.') }

    /** Whether any path belongs to [component], a style's name such as `"button"`. */
    public fun hasOverridesFor(component: String): Boolean = component in components

    /** The shape set at [path], or [ShapeSpec.Unspecified], which leaves the preset's. */
    public fun shape(path: String): ShapeSpec = shapes[path] ?: ShapeSpec.Unspecified

    /** The dimension set at [path], or `Dp.Unspecified`, which leaves the preset's. */
    public fun dimension(path: String): Dp = dimensions[path] ?: Dp.Unspecified

    /**
     * The icon size set at [path], a fixed size, or [IconSizeSpec.Unspecified], which leaves the preset's.
     *
     * @param path the style's name and the field, as in `"button.size.small.iconSize"`.
     */
    public fun iconSize(path: String): IconSizeSpec = dimensions[path]?.let { IconSizeSpec.Fixed(it) }
        ?: IconSizeSpec.Unspecified

    override fun equals(other: Any?): Boolean = this === other ||
        (other is ComponentTokenOverrides && shapes == other.shapes && dimensions == other.dimensions)

    override fun hashCode(): Int = 31 * shapes.hashCode() + dimensions.hashCode()

    override fun toString(): String = "ComponentTokenOverrides(shapes=$shapes, dimensions=$dimensions)"

    /** Holds [None], the overrides that change nothing. */
    public companion object {
        /** No overrides: every style keeps its preset. */
        public val None: ComponentTokenOverrides = ComponentTokenOverrides()
    }
}
