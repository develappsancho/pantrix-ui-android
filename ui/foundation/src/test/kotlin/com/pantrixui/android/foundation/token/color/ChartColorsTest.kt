package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * The colours a chart tells its series apart by: seen on the theme's grounds, the same hues in the light set and in
 * the dark, and told from each other by an eye that does not tell red from green, or blue from yellow.
 */
class ChartColorsTest {
    private val schemes = mapOf("Light" to PantrixColors.Light, "Dark" to PantrixColors.Dark)

    /** A line or a bar is a mark and no text: 3:1 against what it is drawn on (WCAG 1.4.11), on both grounds. */
    @Test
    fun a_chart_s_colours_are_seen_on_the_background_and_on_a_surface() {
        val failures = schemes.flatMap { (mode, colors) ->
            colors.chart.flatMapIndexed { place, color ->
                listOf("background" to colors.background, "surface" to colors.surface).mapNotNull { (name, ground) ->
                    val ratio = contrastRatio(color, ground).toDouble()
                    "$mode chart[$place] on $name: ${rounded(ratio)}, needs $NON_TEXT".takeIf { ratio < NON_TEXT }
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * The colours, in the order a chart hands them out. Each set has ten, and the dark one has the light one's hues
     * in its order: a series keeps its hue when the theme turns.
     */
    @Test
    fun the_two_sets_have_the_same_hues_in_the_same_order() {
        val palette = PantrixPalette
        assertEquals(
            listOf(
                palette.Blue.shade600,
                palette.Orange.shade600,
                palette.Emerald.shade600,
                palette.Red.shade700,
                palette.Pink.shade500,
                palette.Teal.shade700,
                palette.Indigo.shade700,
                palette.Rose.shade600,
                palette.Amber.shade700,
                palette.Sky.shade600
            ),
            PantrixColors.Light.chart
        )
        assertEquals(
            listOf(
                palette.Blue.shade400,
                palette.Orange.shade500,
                palette.Emerald.shade300,
                palette.Red.shade500,
                palette.Pink.shade300,
                palette.Teal.shade500,
                palette.Indigo.shade300,
                palette.Rose.shade400,
                palette.Amber.shade300,
                palette.Sky.shade300
            ),
            PantrixColors.Dark.chart
        )
    }

    /**
     * Two colours are told apart by how far they are from each other as an eye sees them, and not every eye sees
     * them alike: red and green are one colour to some, blue and yellow to others. Every two of a set's colours stay
     * apart for each kind of eye, the two next to each other in the order further than any two, and the first six
     * further than the ten: a chart of a few series is the common one.
     */
    @Test
    fun the_colours_are_told_apart_with_every_kind_of_colour_vision() {
        schemes.forEach { (mode, colors) ->
            val chart = colors.chart
            val pairs = chart.indices.flatMap { first -> (first + 1 until chart.size).map { first to it } }
            val nearest = pairs.minOf { (first, second) -> apart(chart[first], chart[second]) }
            assertTrue(nearest >= ANY_TWO, "$mode: two colours are $nearest apart, and are to be $ANY_TWO")
            val neighbours = chart.zipWithNext().minOf { (first, second) -> apart(first, second) }
            assertTrue(neighbours >= NEIGHBOURS, "$mode: two neighbours are $neighbours apart, to be $NEIGHBOURS")
            val few = pairs.filter { it.second < FEW }.minOf { (first, second) -> apart(chart[first], chart[second]) }
            assertTrue(few >= AMONG_FEW, "$mode: two of the first $FEW are $few apart, and are to be $AMONG_FEW")
        }
    }

    /**
     * The measure itself tells a pair an eye confuses from one it does not. A blue and a violet of one lightness are
     * two colours to an eye that sees every colour, and one to an eye with no green in it: nearer than the nearest
     * two a chart has. That is why a chart's order has no violet next to its blue. A blue and an orange are far
     * apart to every eye.
     */
    @Test
    fun what_measures_the_colours_tells_a_pair_an_eye_confuses_from_one_it_does_not() {
        val palette = PantrixPalette
        val blue = palette.Blue.shade600
        val violet = palette.Violet.shade600
        assertEquals(0f, apart(blue, blue))
        assertTrue(distance(blue, violet) > CLEAR, "a blue and a violet, to a full eye: ${distance(blue, violet)}")
        assertTrue(apart(blue, violet) < ANY_TWO, "a blue and a violet, to every eye: ${apart(blue, violet)}")
        assertTrue(apart(blue, palette.Orange.shade600) > FAR, "a blue and an orange")
    }

    @Test
    fun a_chart_of_more_series_than_colours_starts_again_at_the_first() {
        schemes.values.forEach { colors ->
            val chart = colors.chart
            assertEquals(chart, chart.indices.map(colors::chartColor))
            assertEquals(chart.first(), colors.chartColor(chart.size))
            assertEquals(chart[2], colors.chartColor(chart.size * 3 + 2))
        }
        val two = PantrixColors.Light.copy(chart = listOf(Color.Red, Color.Blue))
        assertEquals(listOf(Color.Red, Color.Blue, Color.Red), (0..2).map(two::chartColor))
    }

    /** A chart draws its first series in the first colour, and a set with none has nothing to give it. */
    @Test
    fun a_set_with_no_chart_colours_is_refused() {
        val refused = assertFailsWith<IllegalArgumentException> { PantrixColors.Light.copy(chart = emptyList()) }
        assertTrue("first" in refused.message.orEmpty(), "the refusal says what is missing: ${refused.message}")
    }

    /** How far [first] is from [second] to the eye that tells them apart least. */
    private fun apart(
        first: Color,
        second: Color
    ): Float = Vision.entries.minOf { vision -> distance(vision.sees(first), vision.sees(second)) }

    /** The distance between two colours where equal steps are equal differences to the eye: in CIE L*a*b*. */
    private fun distance(
        first: Color,
        second: Color
    ): Float {
        val a = first.convert(ColorSpaces.CieLab)
        val b = second.convert(ColorSpaces.CieLab)
        val lightness = a.component1() - b.component1()
        val greenToRed = a.component2() - b.component2()
        val blueToYellow = a.component3() - b.component3()
        return sqrt(lightness * lightness + greenToRed * greenToRed + blueToYellow * blueToYellow)
    }

    private fun rounded(ratio: Double): Double = (ratio * 100).roundToInt() / 100.0

    /**
     * A kind of colour vision, as what it makes of the light's red, green and blue: each row is what one of the
     * three becomes. The three that lack a kind of cone are Machado, Oliveira and Fernandes' (2009), at their full
     * strength.
     */
    private enum class Vision(
        private val rows: List<List<Float>>
    ) {
        Full(
            listOf(
                listOf(1f, 0f, 0f),
                listOf(0f, 1f, 0f),
                listOf(0f, 0f, 1f)
            )
        ),
        NoRed(
            listOf(
                listOf(0.152286f, 1.052583f, -0.204868f),
                listOf(0.114503f, 0.786281f, 0.099216f),
                listOf(-0.003882f, -0.048116f, 1.051998f)
            )
        ),
        NoGreen(
            listOf(
                listOf(0.367322f, 0.860646f, -0.227968f),
                listOf(0.280085f, 0.672501f, 0.047413f),
                listOf(-0.011820f, 0.042940f, 0.968881f)
            )
        ),
        NoBlue(
            listOf(
                listOf(1.255528f, -0.076749f, -0.178779f),
                listOf(-0.078411f, 0.930809f, 0.147602f),
                listOf(0.004733f, 0.691367f, 0.303900f)
            )
        );

        /** [color] as this kind of vision sees it. */
        fun sees(color: Color): Color {
            val light = color.convert(ColorSpaces.LinearSrgb)
            val mixed = rows.map { (red, green, blue) ->
                (red * light.red + green * light.green + blue * light.blue).coerceIn(0f, 1f)
            }
            return Color(mixed[0], mixed[1], mixed[2], 1f, ColorSpaces.LinearSrgb)
        }
    }

    private companion object {
        const val NON_TEXT = 3.0

        /** How far apart any two of a set's colours are at the least, as the eye that tells them apart least sees. */
        const val ANY_TWO = 8f

        /** The same of two colours next to each other in the order. */
        const val NEIGHBOURS = 12f

        /** The same of any two among the first [FEW]. */
        const val AMONG_FEW = 11f
        const val FEW = 6

        /** Further than any two colours that could be taken for each other. */
        const val FAR = 60f

        /** As far as two colours that an eye seeing every colour tells apart at a glance. */
        const val CLEAR = 25f
    }
}
