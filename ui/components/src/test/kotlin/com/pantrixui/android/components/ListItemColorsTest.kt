package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.listitem.ListItemColors
import com.pantrixui.android.components.data.listitem.ListItemDivider
import com.pantrixui.android.components.data.listitem.ListItemPaint
import com.pantrixui.android.components.data.listitem.PantrixListItem
import com.pantrixui.android.components.data.listitem.orTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a list's row is drawn in, in [TOLD_APART], where every role the row reads has a colour of its own: the theme's
 * texts on its grounds, the primary role's pair where it is selected, the disabled text where it cannot be pressed,
 * what a fill around it writes in, and its own colours where it is given them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ListItemColorsTest {
    /** On the theme's ground the row has no fill, its title in the primary text and the rest in the secondary. */
    @Test
    fun on_the_theme_s_ground_a_row_is_written_in_its_texts_and_draws_no_fill() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Rows() } }
        assertEquals(TOLD_APART.textPrimary, inkOf("Plain"))
        assertEquals(TOLD_APART.textSecondary, inkOf("Under plain"))
        assertEquals(TOLD_APART.textSecondary, inkOf("Over plain"))
        assertEquals(TOLD_APART.textSecondary, inkOf("12:40"))
        val row = drawnAs("ListItem_plain")
        assertEquals(COLOR_PAGE, row[2, 2], "no fill of its own")
        assertTrue(row.shows(TOLD_APART.textSecondary), "the chevron")
        assertEquals(TOLD_APART.divider, row[row.width / 2, row.height - 1], "the line under it")
    }

    @Test
    fun a_selected_row_is_the_primary_role_s_container_written_in_its_pair() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Rows() } }
        val primary = TOLD_APART.primary
        assertEquals(primary.onContainer, inkOf("Chosen"))
        assertEquals(primary.onContainer, inkOf("Under chosen"))
        assertEquals(primary.container, drawnAs("ListItem_chosen")[2, 2], "its fill")
    }

    @Test
    fun a_row_that_cannot_be_pressed_is_written_in_the_disabled_text() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Rows() } }
        assertEquals(TOLD_APART.textDisabled, inkOf("Off"))
        assertEquals(TOLD_APART.textDisabled, inkOf("Under off"))
    }

    /** What leads the supporting text is given the colour the text is written in: at rest, chosen and closed. */
    @Test
    fun what_leads_the_supporting_text_is_given_the_text_s_colour() = runComposeUiTest {
        val given = mutableMapOf<String, Color>()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Column(Modifier.width(200.dp)) {
                    PantrixListItem(
                        "Plain",
                        supportingText = "a",
                        supportingLeading = { given["plain"] = givenColor() }
                    )
                    PantrixListItem(
                        "Chosen",
                        supportingText = "b",
                        selected = true,
                        supportingLeading = { given["chosen"] = givenColor() }
                    )
                    PantrixListItem(
                        "Off",
                        supportingText = "c",
                        enabled = false,
                        supportingLeading = { given["off"] = givenColor() }
                    )
                }
            }
        }
        waitForIdle()
        val texts = mapOf(
            "plain" to TOLD_APART.textSecondary,
            "chosen" to TOLD_APART.primary.onContainer,
            "off" to TOLD_APART.textDisabled
        )
        assertEquals(texts, given.toMap())
    }

    /** The colour what stands here is given to be drawn in. */
    @Composable
    private fun givenColor(): Color = LocalPantrixContentColor.current

    /** A press is drawn in the row's own ink, over what it stands on. */
    @Test
    fun a_press_is_drawn_in_the_row_s_ink() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Rows() } }
        onNodeWithTag("ListItem_plain").performTouchInput { down(center) }
        advanceTimeBy(PRESS_SHOWN_MILLIS)
        // Inside the focus ring's room at the row's edge, and clear of its text and its chevron.
        val row = drawnAs("ListItem_plain")
        val pressed = row[row.width - CLEAR_OF_THE_EDGE, row.height / 2]
        val ink = TOLD_APART.textPrimary
        assertTrue(distance(pressed, ink) < distance(COLOR_PAGE, ink), "toward the ink: $pressed")
    }

    /** On a fill a row is written in what is written there, its line a share of it. */
    @Test
    fun on_a_fill_a_row_is_written_in_what_is_written_there() = runComposeUiTest {
        val fill = TOLD_APART.success
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSurface(color = fill.container) {
                    PantrixListItem(
                        "On a fill",
                        supportingText = "Under it",
                        divider = ListItemDivider.Full,
                        modifier = Modifier.width(ROW),
                        tagKey = "filled"
                    )
                }
            }
        }
        assertEquals(fill.onContainer, inkOf("On a fill"))
        assertEquals(fill.onContainer, inkOf("Under it"))
        val row = drawnAs("ListItem_filled")
        val line = fill.onContainer.copy(alpha = LINE_ON_A_FILL).compositeOver(fill.container)
        assertClose(line, row[row.width / 2, row.height - 1], "the line under it")
    }

    @Test
    fun a_colour_given_is_the_row_s() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Column(Modifier.width(ROW)) {
                    PantrixListItem(
                        "Own",
                        supportingText = "Own under",
                        divider = ListItemDivider.Full,
                        colors = OWN,
                        tagKey = "own"
                    )
                    PantrixListItem("Own chosen", selected = true, onClick = {}, colors = OWN, tagKey = "chosen")
                }
            }
        }
        assertEquals(OWN.content, inkOf("Own"))
        assertEquals(OWN.supportingContent, inkOf("Own under"))
        val row = drawnAs("ListItem_own")
        assertEquals(OWN.container, row[2, 2], "its fill")
        assertEquals(OWN.divider, row[row.width / 2, row.height - 1], "its line")
        assertEquals(OWN.selectedContent, inkOf("Own chosen"))
        assertEquals(OWN.selectedContainer, drawnAs("ListItem_chosen")[2, 2])
        assertFalse(drawnAs("ListItem_own").shows(TOLD_APART.textPrimary), "the theme's text")
    }

    /** A colour left out stays the theme's; the ring is the theme's on its grounds and on its own selected fill. */
    @Test
    fun a_colour_left_out_stays_the_theme_s() = runComposeUiTest {
        val paints = mutableListOf<ListItemPaint>()
        setContent {
            TestTheme(colors = TOLD_APART) {
                paints += ListItemColors(content = OWN.content).orTheme()
                paints += ListItemColors(selectedContainer = OWN.selectedContainer).orTheme()
            }
        }
        waitForIdle()
        val content = paints[0]
        assertEquals(OWN.content, content.content)
        assertEquals(TOLD_APART.textSecondary, content.supporting)
        assertEquals(TOLD_APART.primary.container, content.selectedContainer)
        assertEquals(TOLD_APART.primary.onContainer, content.selectedContent)
        assertEquals(TOLD_APART.divider, content.divider)
        assertEquals(TOLD_APART.focusRing, content.ring)
        assertEquals(TOLD_APART.focusRing, content.selectedRing)
        val own = paints[1]
        assertEquals(Color.Unspecified, own.selectedRing, "a fill of the caller's: the row's ink")
    }

    private fun distance(
        a: Color,
        b: Color
    ): Float = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)
}

/**
 * A plain row with an overline, a trailing text, a chevron and a line, a selected row and one that cannot be pressed.
 */
@Composable
private fun Rows() {
    Column(Modifier.width(ROW)) {
        PantrixListItem(
            "Plain",
            supportingText = "Under plain",
            overline = "Over plain",
            trailingText = "12:40",
            chevron = true,
            onClick = {},
            divider = ListItemDivider.Full,
            tagKey = "plain"
        )
        PantrixListItem("Chosen", supportingText = "Under chosen", selected = true, onClick = {}, tagKey = "chosen")
        PantrixListItem("Off", supportingText = "Under off", enabled = false, onClick = {}, tagKey = "off")
    }
}

/** A colour for each part of a row, every one unlike the others and unlike the theme's. */
private val OWN = ListItemColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    supportingContent = OWN_TEAL,
    selectedContainer = OWN_BROWN,
    selectedContent = OWN_PINK,
    divider = OWN_ORANGE
)

private val ROW = 120.dp
private const val LINE_ON_A_FILL = 0.3f
private const val PRESS_SHOWN_MILLIS = 300L
private const val CLEAR_OF_THE_EDGE = 20
