package com.pantrixui.android.foundation.token.shape

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** Every step of the brand's shapes has a role, and a role gives the step it names. */
@RunWith(RobolectricTestRunner::class)
class ShapeRoleTest {
    @Test
    fun a_role_is_its_step_of_the_brand_s_shapes() {
        val shapes = PantrixShapes()
        val steps = listOf(shapes.xs, shapes.sm, shapes.md, shapes.lg, shapes.xl, shapes.full)
        assertEquals(steps, ShapeRole.entries.map { it.resolve(shapes) })
        assertEquals(steps.size, steps.toSet().size, "two steps are one shape, and the test could not tell them apart")
    }
}
