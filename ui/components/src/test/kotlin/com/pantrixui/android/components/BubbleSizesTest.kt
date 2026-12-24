package com.pantrixui.android.components

import com.pantrixui.android.components.chart.scatter.BubbleSizes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** What a scatter chart's bubbles measure is a value: a screen that makes it anew gives the chart nothing new. */
@RunWith(RobolectricTestRunner::class)
class BubbleSizesTest {
    @Test
    fun two_that_say_the_same_are_one() {
        val written = { value: Double -> "$value kg" }
        val weights = BubbleSizes(title = "Weight", format = written, max = 100.0)
        assertEquals(BubbleSizes(title = "Weight", format = written, max = 100.0), weights)
        assertEquals(BubbleSizes(title = "Weight", format = written, max = 100.0).hashCode(), weights.hashCode())
        val others = listOf(
            BubbleSizes(title = "Height", format = written, max = 100.0),
            BubbleSizes(title = "Weight", max = 100.0),
            BubbleSizes(title = "Weight", format = written),
            BubbleSizes()
        )
        others.forEach { assertNotEquals(it, weights) }
        assertEquals("BubbleSizes(title=null, format=null, max=null)", BubbleSizes().toString())
    }
}
