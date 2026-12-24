package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeletonText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A skeleton says it is loading, once for all its lines, unless its parent already does; its text has the lines asked
 * for, the last one shorter; and its shimmer moves only while motion is on.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SkeletonTest {
    @Test
    fun a_skeleton_says_it_is_loading() = runComposeUiTest {
        setContent { TestTheme { PantrixSkeleton(modifier = Modifier.size(40.dp).testTag("block")) } }
        onNodeWithTag("block").assertContentDescriptionEquals("Loading")
    }

    @Test
    fun inside_a_parent_that_says_so_it_says_nothing() = runComposeUiTest {
        setContent {
            TestTheme { PantrixSkeleton(modifier = Modifier.size(40.dp).testTag("block"), contentDescription = null) }
        }
        onNodeWithTag("block").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    /** A test waits for what is loading by the skeleton's tag: it is there while the content is not. */
    @Test
    fun a_skeleton_and_skeleton_text_carry_the_tags_of_their_keys_and_none_without_one() = runComposeUiTest {
        var loading by mutableStateOf(true)
        setContent {
            TestTheme {
                if (loading) {
                    PantrixSkeleton(modifier = Modifier.size(40.dp), tagKey = "avatar")
                    PantrixSkeletonText(lines = 2, modifier = Modifier.width(120.dp), tagKey = "name")
                }
            }
        }
        onNodeWithTag("Skeleton_avatar").assertContentDescriptionEquals("Loading")
        onNodeWithTag("SkeletonText_name").assertContentDescriptionEquals("Loading")
        // The text's lines are skeletons of their own and stay untagged: one tag stands for the paragraph.
        val skeletonTags = SemanticsMatcher("tagged as a skeleton") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("Skeleton") == true
        }
        onAllNodes(skeletonTags, useUnmergedTree = true).assertCountEquals(2)
        loading = false
        onNodeWithTag("Skeleton_avatar").assertDoesNotExist()
        onNodeWithTag("SkeletonText_name").assertDoesNotExist()
    }

    @Test
    fun skeleton_text_is_one_announcement_for_all_its_lines() = runComposeUiTest {
        setContent { TestTheme { PantrixSkeletonText(lines = 3, modifier = Modifier.testTag("text")) } }
        onNodeWithTag("text").assertContentDescriptionEquals("Loading")
        onAllNodesWithContentDescription("Loading").assertCountEquals(1)
    }

    @Test
    fun skeleton_text_draws_the_lines_asked_for_the_last_one_shorter() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Box(Modifier.width(200.dp).background(Color.White).testTag("frame")) {
                    PantrixSkeletonText(lines = 3, lineHeight = 8.dp)
                }
            }
        }
        val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
        val widths = pixels.lineWidths(colors.disabledContent)
        assertEquals(3, widths.size, "lines of widths $widths")
        assertEquals(widths[0], widths[1])
        assertEquals(LAST_LINE_SHARE, widths[2].toFloat() / widths[0], SHARE_TOLERANCE)
    }

    /** A placeholder of no lines would draw nothing and still say that something loads. */
    @Test
    fun skeleton_text_asks_for_a_line_at_least() = runComposeUiTest {
        assertFailsWith<IllegalArgumentException> { setContent { TestTheme { PantrixSkeletonText(lines = 0) } } }
    }

    @Test
    fun the_shimmer_keeps_still_under_reduced_motion_and_moves_otherwise() = runComposeUiTest {
        mainClock.autoAdvance = false
        var reduced by mutableStateOf(true)
        setContent {
            PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = reduced)) {
                PantrixSkeleton(modifier = Modifier.size(width = 120.dp, height = 24.dp).testTag("block"))
            }
        }
        advanceTimeByFrame()
        assertTrue(looksTheSameAfter(SHIMMER_STEP_MILLIS), "the shimmer moved under reduced motion")
        reduced = false
        advanceTimeByFrame()
        assertFalse(looksTheSameAfter(SHIMMER_STEP_MILLIS), "the shimmer stood still with motion on")
    }

    /**
     * The shimmer is a matter of drawing. A block that read its place in composition was composed again for every one
     * of its frames, and a list of loading rows composed all of them sixty times a second.
     */
    @Test
    fun the_shimmer_moves_without_the_block_being_composed_again() = runComposeUiTest {
        mainClock.autoAdvance = false
        var compared = 0
        val probe = CountsComparisons { compared++ }
        setContent {
            PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = false)) {
                PantrixSkeleton(modifier = Modifier.size(width = 120.dp, height = 24.dp).testTag("block").then(probe))
            }
        }
        advanceTimeByFrame()
        val before = compared
        assertFalse(looksTheSameAfter(SHIMMER_STEP_MILLIS), "the shimmer stood still with motion on")
        assertEquals(before, compared, "the block was composed again while its shimmer moved")
    }

    /** Whether the skeleton draws the same pixels now and [millis] later. */
    private fun ComposeUiTest.looksTheSameAfter(millis: Long): Boolean {
        val before = onNodeWithTag("block").captureToImage().toPixelMap().buffer.copyOf()
        advanceTimeBy(millis)
        val after = onNodeWithTag("block").captureToImage().toPixelMap().buffer
        return before.contentEquals(after)
    }

    /**
     * How wide each line in [colour] is, top to bottom: a line is a band of rows painted in that colour a quarter of
     * the way across, and its width is counted along its middle row.
     */
    private fun PixelMap.lineWidths(colour: Color): List<Int> {
        val painted = (0 until height).map { y -> this[width / 4, y].isNear(colour) }
        val bands = mutableListOf<IntRange>()
        var start = -1
        painted.forEachIndexed { y, isPainted ->
            if (isPainted && start < 0) start = y
            if (!isPainted && start >= 0) {
                bands += start until y
                start = -1
            }
        }
        if (start >= 0) bands += start until height
        return bands.map { band ->
            val middle = (band.first + band.last) / 2
            (0 until width).count { x -> this[x, middle].isNear(colour) }
        }
    }

    private fun Color.isNear(other: Color): Boolean =
        abs(red - other.red) <= NEAR && abs(green - other.green) <= NEAR && abs(blue - other.blue) <= NEAR

    /**
     * A modifier that counts how often it is compared with another. A composable that is composed again hands its node
     * a new chain of modifiers, which is compared with the chain before it, element by element: the count stands still
     * for as long as the composable is left alone.
     */
    private class CountsComparisons(private val onCompared: () -> Unit) : Modifier.Element {
        override fun equals(other: Any?): Boolean {
            onCompared()
            return other is CountsComparisons
        }

        override fun hashCode(): Int = 0
    }

    private companion object {
        /** The last line of skeleton text is this share of the others' width. */
        const val LAST_LINE_SHARE = 0.6f
        const val SHARE_TOLERANCE = 0.02f
        const val NEAR = 0.02f
        const val SHIMMER_STEP_MILLIS = 300L
    }
}
