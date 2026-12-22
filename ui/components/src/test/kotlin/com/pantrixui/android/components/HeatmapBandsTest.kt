package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.heatmap.HeatmapBand
import com.pantrixui.android.components.chart.heatmap.HeatmapParts
import com.pantrixui.android.components.chart.heatmap.HeatmapScale
import com.pantrixui.android.components.chart.heatmap.HeatmapWords
import com.pantrixui.android.components.chart.heatmap.heatmapModel
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A heatmap's scale cut into named bands, each value in the colour of its band; and columns whose cells are not shaded,
 * their figures written and left out of the scale.
 */
@RunWith(RobolectricTestRunner::class)
class HeatmapBandsTest {
    /**
     * A value takes the colour of the last band it reaches, and of the first where it reaches none.
     */
    @Test
    fun a_value_takes_its_bands_colour() {
        val parts = parts(scale = HeatmapScale(bands = BANDS))
        val shades = parts.shades
        val ground = PLAIN_LOOK.paint.ground
        assertEquals(GREEN.compositeOver(ground), shades.shadeOf(0.5))
        assertEquals(AMBER.compositeOver(ground), shades.shadeOf(0.95))
        assertEquals(RED.compositeOver(ground), shades.shadeOf(1.0))
        assertEquals(GREEN.compositeOver(ground), shades.shadeOf(-3.0))
    }

    /** Bands go up from one to the next, and a scale's bands are part of what it is. */
    @Test
    fun bands_go_up_and_are_part_of_the_scale() {
        assertFailsWith<IllegalArgumentException> { HeatmapScale(bands = BANDS.reversed()) }
        assertEquals(HeatmapScale(bands = BANDS), HeatmapScale(bands = BANDS))
        assertNotEquals(HeatmapScale(), HeatmapScale(bands = BANDS))
        assertEquals("HeatmapBand(from=0.25, color=$GREEN, name=On target)", BANDS.first().toString())
    }

    /**
     * A plain column's cells stand on the chart's ground with their figures written, though the chart writes no value,
     * and their values are left out of the scale's least and most.
     */
    @Test
    fun a_plain_column_is_not_shaded_and_not_on_the_scale() {
        val parts = parts(plain = setOf("size"))
        assertEquals(0.2, parts.shades.least)
        assertEquals(0.6, parts.shades.most)
        val geometry = parts.lay(IntSize(300, 100), TileRoom({ IntSize(it.length * 6, 10) }, 2f, 4f, 3f, false))
        val size = geometry.tiles.first { it.index == 0 }
        assertEquals(PLAIN_LOOK.paint.ground, size.color)
        assertEquals(listOf("1.2K"), size.lines)
        assertTrue(geometry.tiles.filter { it.index != 0 }.all { it.lines.isEmpty() }, "no values in the shaded cells")
    }

    private fun parts(
        scale: HeatmapScale = HeatmapScale(),
        plain: Set<Any> = emptySet()
    ): HeatmapParts {
        val model = heatmapModel(COHORT, x = { it.first }, y = { "March" }, value = { it.second })
        return HeatmapParts(model, scale, PLAIN_LOOK, HeatmapWords(PantrixStrings(), null, null, null, null), plain)
    }

    private companion object {
        val GREEN = Color(0xFF2E7D32)
        val AMBER = Color(0xFFF9A825)
        val RED = Color(0xFFC62828)
        val BANDS = listOf(
            HeatmapBand(from = 0.25, color = GREEN, name = "On target"),
            HeatmapBand(from = 0.95, color = AMBER, name = "Watch"),
            HeatmapBand(from = 0.99, color = RED, name = "Breach")
        )

        /** A cohort of a retention grid: how large it was, and how much of it came back each week. */
        val COHORT = listOf("size" to 1200.0, "w1" to 0.6, "w2" to 0.4, "w3" to 0.2)
    }
}
