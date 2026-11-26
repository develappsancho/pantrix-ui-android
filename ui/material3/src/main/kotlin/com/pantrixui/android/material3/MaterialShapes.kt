package com.pantrixui.android.material3

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import com.pantrixui.android.foundation.token.shape.PantrixShapes

/**
 * Pantrix's corner radii from Material's shape scale, each step from the Material step of its radius: extra small,
 * small, medium and large become `sm`, `md`, `lg` and `xl`, so that Material's own scale, 4, 8, 12 and 16dp, gives
 * Pantrix's own, and a Pantrix component is as round in a Material app as in its own theme. Pantrix's `xs`, less
 * round than any Material step, comes from [base]; Material's extra large, rounder than any Pantrix step, has no
 * Pantrix step. Square and fully round are the same in both.
 *
 * @param base the shapes Material has no step for: Pantrix's own by default.
 */
public fun Shapes.toPantrixShapes(base: PantrixShapes = PantrixShapes()): PantrixShapes =
    PantrixShapes(xs = base.xs, sm = extraSmall, md = small, lg = medium, xl = large)

/**
 * Material's shape scale from Pantrix's corner radii, each step from the Pantrix step of its radius: `sm`, `md`, `lg`
 * and `xl` become extra small, small, medium and large, so that Pantrix's own scale gives Material's own from extra
 * small to large. Material's extra large, rounder than any Pantrix step, takes `xl`, the roundest.
 *
 * Material takes shapes made of corners only. A Pantrix step of another shape, a brand's own outline, takes
 * [fallback]'s shape for that step.
 *
 * @param fallback the shapes for the steps whose Pantrix shape is not made of corners: Material's own by default.
 */
public fun PantrixShapes.toMaterialShapes(fallback: Shapes = Shapes()): Shapes =
    Shapes(
        extraSmall = sm.cornersOr(fallback.extraSmall),
        small = md.cornersOr(fallback.small),
        medium = lg.cornersOr(fallback.medium),
        large = xl.cornersOr(fallback.large),
        extraLarge = xl.cornersOr(fallback.extraLarge)
    )

/** This shape where it is made of corners, and [fallback] where it is not. */
private fun Shape.cornersOr(fallback: CornerBasedShape): CornerBasedShape = this as? CornerBasedShape ?: fallback
