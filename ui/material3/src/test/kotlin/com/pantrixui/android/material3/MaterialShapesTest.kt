package com.pantrixui.android.material3

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/** The shapes, each step from the other scale's step of its radius both ways, and a step not made of corners. */
@RunWith(RobolectricTestRunner::class)
class MaterialShapesTest {
    /** Material's scale is Pantrix's from `sm` up: Pantrix's components are as round as in their own theme. */
    @Test
    fun material_s_own_scale_gives_pantrix_s_own() {
        assertEquals(PantrixShapes(), Shapes().toPantrixShapes())
    }

    @Test
    fun each_material_step_is_the_pantrix_step_of_its_radius_and_xs_comes_from_the_base() {
        val material = Shapes()
        val base = PantrixShapes(xs = RoundedCornerShape(1.dp))
        val pantrix = material.toPantrixShapes(base)
        assertSame(base.xs, pantrix.xs)
        assertSame(material.extraSmall, pantrix.sm)
        assertSame(material.small, pantrix.md)
        assertSame(material.medium, pantrix.lg)
        assertSame(material.large, pantrix.xl)
    }

    /** Material's extra large is rounder than any Pantrix step: it takes the roundest, `xl`. */
    @Test
    fun each_pantrix_step_is_the_material_step_of_its_radius_and_extra_large_takes_xl() {
        val pantrix = PantrixShapes()
        val material = pantrix.toMaterialShapes()
        assertSame(pantrix.sm, material.extraSmall)
        assertSame(pantrix.md, material.small)
        assertSame(pantrix.lg, material.medium)
        assertSame(pantrix.xl, material.large)
        assertSame(pantrix.xl, material.extraLarge)
    }

    /** Material takes shapes of corners only: a brand's own outline at a step takes the fallback's shape there. */
    @Test
    fun a_step_not_made_of_corners_takes_the_fallback_s_shape() {
        val wave = GenericShape { size, _ ->
            lineTo(size.width, 0f)
            lineTo(0f, size.height)
        }
        val pantrix = PantrixShapes(md = wave)
        val fallback = Shapes()
        val material = pantrix.toMaterialShapes(fallback)
        assertSame(fallback.small, material.small)
        assertSame(pantrix.lg, material.medium)
    }

    /** A brand's own scale, cut corners too, comes back the same, with itself as the base. */
    @Test
    fun pantrix_s_shapes_there_and_back_are_the_same_shapes() {
        val pantrix = PantrixShapes(
            xs = RoundedCornerShape(1.dp),
            sm = CutCornerShape(3.dp),
            md = RoundedCornerShape(6.dp),
            lg = RoundedCornerShape(10.dp),
            xl = RoundedCornerShape(20.dp)
        )
        assertEquals(pantrix, pantrix.toMaterialShapes().toPantrixShapes(base = pantrix))
    }
}
