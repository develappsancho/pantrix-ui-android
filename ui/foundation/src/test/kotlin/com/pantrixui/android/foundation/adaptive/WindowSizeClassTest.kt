package com.pantrixui.android.foundation.adaptive

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A window is of the highest class whose lower bound its size has reached: 600dp is Medium, a hair less is still
 * Compact. The default bounds are Android's window size classes: 600, 840, 1200 and 1600dp wide, 480 and 900dp tall.
 */
class WindowSizeClassTest {
    private val breakpoints = PantrixBreakpoints.Default

    @Test
    fun a_width_is_of_the_class_whose_lower_bound_it_has_reached() {
        assertEquals(WindowWidthClass.Compact, breakpoints.widthClassOf(599.9.dp))
        assertEquals(WindowWidthClass.Medium, breakpoints.widthClassOf(600.dp))
        assertEquals(WindowWidthClass.Medium, breakpoints.widthClassOf(839.9.dp))
        assertEquals(WindowWidthClass.Expanded, breakpoints.widthClassOf(840.dp))
        assertEquals(WindowWidthClass.Expanded, breakpoints.widthClassOf(1199.9.dp))
        assertEquals(WindowWidthClass.Large, breakpoints.widthClassOf(1200.dp))
        assertEquals(WindowWidthClass.Large, breakpoints.widthClassOf(1599.9.dp))
        assertEquals(WindowWidthClass.ExtraLarge, breakpoints.widthClassOf(1600.dp))
        assertEquals(WindowWidthClass.ExtraLarge, breakpoints.widthClassOf(3840.dp))
    }

    @Test
    fun a_height_is_of_the_class_whose_lower_bound_it_has_reached() {
        assertEquals(WindowHeightClass.Compact, breakpoints.heightClassOf(479.9.dp))
        assertEquals(WindowHeightClass.Medium, breakpoints.heightClassOf(480.dp))
        assertEquals(WindowHeightClass.Medium, breakpoints.heightClassOf(899.9.dp))
        assertEquals(WindowHeightClass.Expanded, breakpoints.heightClassOf(900.dp))
        assertEquals(WindowHeightClass.Expanded, breakpoints.heightClassOf(2160.dp))
    }

    /** A rule that holds from a class on is written as a comparison, so the order of the classes is part of the API. */
    @Test
    fun the_classes_are_in_rising_order() {
        assertEquals(
            listOf(
                WindowWidthClass.Compact,
                WindowWidthClass.Medium,
                WindowWidthClass.Expanded,
                WindowWidthClass.Large,
                WindowWidthClass.ExtraLarge
            ),
            WindowWidthClass.entries.sorted()
        )
        assertTrue(WindowWidthClass.Large >= WindowWidthClass.Expanded)
        assertTrue(WindowWidthClass.Medium < WindowWidthClass.Expanded)
        assertEquals(
            listOf(WindowHeightClass.Compact, WindowHeightClass.Medium, WindowHeightClass.Expanded),
            WindowHeightClass.entries.sorted()
        )
    }

    /**
     * Before a window is measured, Compose reports no size or zero: the narrowest layout. An
     * unspecified length is NaN, which `Dp` compares as equal to every bound: it reaches each of them unless it is
     * asked about first.
     */
    @Test
    fun a_size_not_known_yet_is_compact() {
        assertEquals(WindowWidthClass.Compact, breakpoints.widthClassOf(0.dp))
        assertEquals(WindowWidthClass.Compact, breakpoints.widthClassOf(Dp.Unspecified))
        assertEquals(WindowHeightClass.Compact, breakpoints.heightClassOf(0.dp))
        assertEquals(WindowHeightClass.Compact, breakpoints.heightClassOf(Dp.Unspecified))
    }

    @Test
    fun breakpoints_of_a_products_own_move_the_classes() {
        val own = PantrixBreakpoints(medium = 640.dp, heightMedium = 400.dp)
        assertEquals(WindowWidthClass.Compact, own.widthClassOf(620.dp))
        assertEquals(WindowWidthClass.Medium, own.widthClassOf(640.dp))
        assertEquals(WindowWidthClass.Expanded, own.widthClassOf(840.dp))
        assertEquals(WindowHeightClass.Medium, own.heightClassOf(402.dp))
    }

    @Test
    fun breakpoints_that_do_not_rise_are_refused() {
        assertFailsWith<IllegalArgumentException> { PantrixBreakpoints(medium = 840.dp) }
        assertFailsWith<IllegalArgumentException> { PantrixBreakpoints(expanded = 1200.dp) }
        assertFailsWith<IllegalArgumentException> { PantrixBreakpoints(large = 1600.dp) }
        assertFailsWith<IllegalArgumentException> { PantrixBreakpoints(extraLarge = 1000.dp) }
        assertFailsWith<IllegalArgumentException> { PantrixBreakpoints(heightMedium = 900.dp) }
    }
}
