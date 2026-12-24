package com.pantrixui.android.foundation.token.shape

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape

/**
 * The shape a component style asks for: a step of the brand's shape scale, or a fixed shape.
 *
 * A component's preset uses a [ShapeRole], because a preset serves every brand and the brand decides how
 * round each step is. An app that wants a shape off the scale, such as a 10dp corner on its buttons
 * only, gives [Fixed].
 */
@Immutable
public sealed interface ShapeSpec {
    /** The concrete shape on [shapes], the active brand's scale. */
    public fun resolve(shapes: PantrixShapes): Shape

    /**
     * A shape that does not follow the brand's scale.
     *
     * @property shape The shape, the same on every brand.
     */
    @Immutable
    public class Fixed(public val shape: Shape) : ShapeSpec {
        override fun resolve(shapes: PantrixShapes): Shape = shape

        override fun equals(other: Any?): Boolean = this === other || (other is Fixed && shape == other.shape)

        override fun hashCode(): Int = shape.hashCode()

        override fun toString(): String = "ShapeSpec.Fixed($shape)"
    }

    /**
     * No shape. In a style used as an override it leaves the field to the style underneath. Presets
     * never use it; resolved on its own it gives square corners.
     */
    public data object Unspecified : ShapeSpec {
        override fun resolve(shapes: PantrixShapes): Shape = RectangleShape
    }
}

/** This shape, or [block]'s when this one is [ShapeSpec.Unspecified]. */
public inline fun ShapeSpec.takeOrElse(block: () -> ShapeSpec): ShapeSpec = if (this == ShapeSpec.Unspecified) {
    block()
} else {
    this
}

/**
 * A step of [PantrixShapes], the brand's shape scale.
 *
 * A component preset stores the step rather than a concrete `Shape`, so one preset serves every
 * brand: Pantrix's `lg` is its own, and so is the neutral brand's.
 */
public enum class ShapeRole : ShapeSpec {
    /** The brand's smallest rounding, `xs`: 2dp on Pantrix's own scale. */
    ExtraSmall,

    /** The brand's `sm`: 4dp on Pantrix's own scale. */
    Small,

    /** The brand's `md`: 8dp on Pantrix's own scale. */
    Medium,

    /** The brand's `lg`: 12dp on Pantrix's own scale. */
    Large,

    /** The brand's largest rounding, `xl`: 16dp on Pantrix's own scale. */
    ExtraLarge,

    /** Fully round ends, `full`, the same on every brand. */
    Full;

    override fun resolve(shapes: PantrixShapes): Shape = when (this) {
        ExtraSmall -> shapes.xs
        Small -> shapes.sm
        Medium -> shapes.md
        Large -> shapes.lg
        ExtraLarge -> shapes.xl
        Full -> shapes.full
    }
}
