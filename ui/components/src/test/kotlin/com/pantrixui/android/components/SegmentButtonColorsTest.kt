package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonColors
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.segmentbutton.orTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A segment button's own colours. One that is set is drawn on its part of the control and on no other, one that is
 * left out stays the theme's role, and a disabled control's track and a segment that cannot be chosen are drawn in the
 * theme's disabled colours whatever the control is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SegmentButtonColorsTest {
    /**
     * In [TOLD_APART], where the surface and the secondary text are each a colour no other role has. The light theme
     * gives each of them another role's colour, and a control that took that role would be the same control there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: SegmentButtonColors
        lateinit var changed: List<SegmentButtonColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SegmentButtonColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(SegmentButtonColors()).orTheme() }
            }
        }
        val themes = SegmentButtonColors(
            track = TOLD_APART.neutral.container,
            pill = TOLD_APART.surface,
            selectedContent = TOLD_APART.primary.color,
            unselectedContent = TOLD_APART.textSecondary,
            border = TOLD_APART.border
        )
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size, "every change shows")
    }

    /**
     * A pill or a track that is one of the theme's own colours brings the label the theme pairs with it. The fills the
     * control has anyway, given again, change nothing: their labels are not their pairs, and stay.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_label_paired_with_it() = runComposeUiTest {
        lateinit var paired: SegmentButtonColors
        lateinit var usual: SegmentButtonColors
        lateinit var none: SegmentButtonColors
        val fills = SegmentButtonColors(track = TOLD_APART.primary.container, pill = TOLD_APART.primary.color)
        val again = SegmentButtonColors(track = TOLD_APART.neutral.container, pill = TOLD_APART.surface)
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SegmentButtonColors? = null
                paired = fills.orTheme()
                usual = again.orTheme()
                none = nothing.orTheme()
            }
        }
        assertEquals(TOLD_APART.primary.onColor, paired.selectedContent)
        assertEquals(TOLD_APART.primary.onContainer, paired.unselectedContent)
        assertEquals(none, usual)
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_control() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.width(CONTROL)) {
                    PantrixSegmentButton(SORTS, selected = "newest", onSelect = {}, colors = OWN, tagKey = "sort")
                }
            }
        }
        val control = drawnAs("SegmentButton_sort")
        assertTrue(control.shows(OWN.track) && control.shows(OWN.pill), "the track and the pill")
        assertFalse(control.shows(LIGHT_THEME.neutral.container) || control.shows(LIGHT_THEME.surface), "the theme's")
        assertEquals(OWN.selectedContent, inkOf("Newest"))
        assertEquals(OWN.unselectedContent, inkOf("Cheapest"))
        // A segment that cannot be chosen says so in the theme's colour, whatever the control's own are.
        assertEquals(LIGHT_THEME.disabledContent, inkOf("Nearest"))
    }

    /** The pill keeps its colour, so that the choice of a control that cannot be changed can still be read. */
    @Test
    fun a_disabled_control_keeps_the_theme_s_track_and_its_own_pill() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CONTROL)) {
                    PantrixSegmentButton(SORTS, "newest", onSelect = {}, enabled = false, colors = OWN, tagKey = "sort")
                }
            }
        }
        val control = drawnAs("SegmentButton_sort")
        assertTrue(control.shows(TOLD_APART.disabledContainer), "the theme's disabled track")
        assertTrue(control.shows(OWN.pill), "the pill")
        assertFalse(control.shows(OWN.track), "the control's own track")
        assertEquals(TOLD_APART.disabledContent, inkOf("Newest"))
    }
}

private val OWN = SegmentButtonColors(
    track = OWN_BROWN,
    pill = OWN_AMBER,
    selectedContent = OWN_PURPLE,
    unselectedContent = OWN_TEAL
)

private val CHANGES: List<(SegmentButtonColors) -> SegmentButtonColors> = listOf(
    { it.copy(track = OWN_BROWN) },
    { it.copy(pill = OWN_AMBER) },
    { it.copy(selectedContent = OWN_PURPLE) },
    { it.copy(unselectedContent = OWN_TEAL) },
    { it.copy(border = OWN_PURPLE.copy(alpha = 0.5f)) }
)

private val SORTS = listOf(
    SegmentOption("newest", "Newest"),
    SegmentOption("cheapest", "Cheapest"),
    SegmentOption("nearest", "Nearest", enabled = false)
)
private val CONTROL = 220.dp
