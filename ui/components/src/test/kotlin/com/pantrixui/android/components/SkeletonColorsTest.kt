package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.android.components.elements.skeleton.PantrixSkeletonText
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.elements.skeleton.orTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A skeleton's own colours. One that is set is drawn where the theme's would be, and one that is left out stays the
 * theme's role: the block's own colour all over it while it keeps still, and the lighter band across it while it
 * moves.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SkeletonColorsTest {
    /**
     * In [TOLD_APART], where the disabled content and the divider are each a colour no other role has. The light
     * theme gives each of them another role's colour, and a placeholder that took that role would be the same
     * placeholder there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: SkeletonColors
        lateinit var changed: List<SkeletonColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SkeletonColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(SkeletonColors()).orTheme() }
            }
        }
        val themes = SkeletonColors(base = TOLD_APART.disabledContent, highlight = TOLD_APART.divider)
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
    }

    @Test
    fun a_block_that_keeps_still_is_its_own_colour_all_over() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixSkeleton(modifier = Modifier.size(BLOCK).testTag("own"), shape = RectangleShape, colors = OWN)
                PantrixSkeleton(modifier = Modifier.size(BLOCK).testTag("themes"), shape = RectangleShape)
            }
        }
        val own = drawnAs("own")
        val themes = drawnAs("themes")
        val whole = IntRect(0, 0, own.width, own.height)
        assertEquals(whole, own.boundsOf(OWN.base), "the block's own colour")
        assertFalse(own.shows(OWN.highlight) || own.shows(LIGHT_THEME.disabledContent), "the band, or the theme's")
        assertEquals(whole, themes.boundsOf(LIGHT_THEME.disabledContent), "the theme's colour")
    }

    /** With motion the band is somewhere in the block, and the block's own colour at both of its ends. */
    @Test
    fun a_block_that_moves_has_the_band_in_its_own_colour_across_it() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            ColorPage(motion = PantrixMotion(reduceMotion = false)) {
                PantrixSkeleton(modifier = Modifier.size(BLOCK).testTag("own"), shape = RectangleShape, colors = OWN)
                PantrixSkeleton(modifier = Modifier.size(BLOCK).testTag("themes"), shape = RectangleShape)
            }
        }
        advanceTimeByFrame()
        val own = drawnAs("own")
        val themes = drawnAs("themes")
        val middle = own.height / 2
        assertTrue(own.shows(OWN.highlight), "the band in its own colour")
        assertFalse(own.shows(LIGHT_THEME.divider), "the theme's band")
        assertClose(OWN.base, own[0, middle], "the start of the block")
        assertClose(OWN.base, own[own.width - 1, middle], "the end of the block")
        assertTrue(themes.shows(LIGHT_THEME.divider), "the theme's band")
    }

    @Test
    fun every_line_of_a_paragraph_takes_the_colours() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.width(BLOCK.width)) {
                    PantrixSkeletonText(lines = LINES, modifier = Modifier.testTag("text"), colors = OWN)
                }
            }
        }
        val text = drawnAs("text")
        assertTrue(text.shows(OWN.base), "the lines")
        assertFalse(text.shows(LIGHT_THEME.disabledContent), "a line in the theme's colour")
    }
}

private val OWN = SkeletonColors(base = OWN_PURPLE, highlight = OWN_AMBER)

private val CHANGES: List<(SkeletonColors) -> SkeletonColors> = listOf(
    { it.copy(base = OWN_PURPLE) },
    { it.copy(highlight = OWN_AMBER) }
)

private val BLOCK = DpSize(120.dp, 24.dp)
private const val LINES = 3
