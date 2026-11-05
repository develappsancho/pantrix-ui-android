package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** WCAG 2.2's contrast ratio, as the theme's tests and its diagnostics measure a colour on another. */
class ContrastRatioTest {
    @Test
    fun black_on_white_is_21_and_a_colour_on_itself_is_1() {
        assertNear(21f, contrastRatio(Color.Black, Color.White))
        assertNear(1f, contrastRatio(Color.White, Color.White))
        assertNear(1f, contrastRatio(GREY, GREY))
    }

    @Test
    fun it_is_the_same_whichever_of_the_two_is_drawn_on_the_other() {
        assertNear(contrastRatio(GREY, Color.White), contrastRatio(Color.White, GREY))
        assertTrue(contrastRatio(GREY, Color.White) in 3f..5f, "a middle grey on white")
    }

    @Test
    fun a_colour_that_lets_the_background_through_is_measured_as_it_is_drawn() {
        val halfBlack = Color.Black.copy(alpha = 0.5f)
        val drawn = halfBlack.compositeOver(Color.White)
        assertNear(contrastRatio(drawn, Color.White), contrastRatio(halfBlack, Color.White))
        assertNear(1f, contrastRatio(Color.Transparent, Color.White))
    }

    @Test
    fun an_unspecified_colour_has_no_contrast() {
        assertFailsWith<IllegalArgumentException> { contrastRatio(Color.Unspecified, Color.White) }
        assertFailsWith<IllegalArgumentException> { contrastRatio(Color.Black, Color.Unspecified) }
    }

    private fun assertNear(
        expected: Float,
        actual: Float
    ) {
        assertTrue(abs(expected - actual) < CLOSE, "$actual, not $expected")
    }

    private companion object {
        const val CLOSE = 0.01f
        val GREY = Color(0xFF777777)
    }
}
