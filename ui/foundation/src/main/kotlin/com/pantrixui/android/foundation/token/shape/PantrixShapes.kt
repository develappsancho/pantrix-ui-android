package com.pantrixui.android.foundation.token.shape

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * The brand's corner radii, from square to fully round. A component style names a step through a [ShapeRole], so the
 * brand decides how round that step is: [Sharp] squares every step off, and [Pill] makes every step fully round.
 *
 * The two ends of the scale, [none] and [full], are the same on every brand. They are not parameters, so neither a
 * brand nor `copy` can move them.
 *
 * @property xs The smallest rounding, 2dp by default: [ShapeRole.ExtraSmall].
 * @property sm 4dp by default: [ShapeRole.Small].
 * @property md 8dp by default: [ShapeRole.Medium].
 * @property lg 12dp by default: [ShapeRole.Large].
 * @property xl 16dp by default: [ShapeRole.ExtraLarge].
 */
@Immutable
public data class PantrixShapes(
    val xs: Shape = RoundedCornerShape(2.dp),
    val sm: Shape = RoundedCornerShape(4.dp),
    val md: Shape = RoundedCornerShape(8.dp),
    val lg: Shape = RoundedCornerShape(12.dp),
    val xl: Shape = RoundedCornerShape(16.dp)
) {
    /** Square corners, on every brand. */
    public val none: Shape
        get() = RectangleShape

    /** Fully round ends, on every brand: [ShapeRole.Full], a button's shape. */
    public val full: Shape
        get() = CircleShape

    /** The radius presets, from squared off to fully round. */
    public companion object {
        /** Every step squared off. [full] stays round, as it does on every brand. */
        public val Sharp: PantrixShapes = PantrixShapes(
            xs = RectangleShape,
            sm = RectangleShape,
            md = RectangleShape,
            lg = RectangleShape,
            xl = RectangleShape
        )

        /** Every step fully round — pill buttons, circular avatars. */
        public val Pill: PantrixShapes = PantrixShapes(
            xs = CircleShape,
            sm = CircleShape,
            md = CircleShape,
            lg = CircleShape,
            xl = CircleShape
        )
    }
}

/**
 * The corner radii in effect, which `PantrixTheme` provides: what `PantrixTheme.shapes` reads. Outside a theme,
 * Pantrix's own.
 */
public val LocalPantrixShapes: ProvidableCompositionLocal<PantrixShapes> =
    staticCompositionLocalOf { PantrixShapes() }

/** Pantrix's own shape scale, [PantrixShapes] with its defaults. */
@Composable
public fun rememberPantrixShapes(): PantrixShapes {
    return remember { PantrixShapes() }
}
