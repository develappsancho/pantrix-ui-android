package com.pantrixui.android.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.components.elements.filedrop.DropLook
import com.pantrixui.android.components.elements.filedrop.FileDropColors
import com.pantrixui.android.components.elements.filedrop.FileDropStyle
import com.pantrixui.android.components.elements.filedrop.FileDropZone
import com.pantrixui.android.components.elements.filedrop.PantrixFileDrop
import com.pantrixui.android.components.elements.filedrop.PantrixFileItem
import com.pantrixui.android.components.elements.filedrop.dropWordsOf
import com.pantrixui.android.components.elements.filedrop.orTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a drop zone and a file's row are drawn in, in colours told apart: the zone's fill, edge and two lines, as
 * something is over it, as it shows an error, under a pointer and taking nothing; colours of its own and a role's
 * fill with its pair; the row's edge and words, and its error.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FileDropColorsTest {
    /** The zone is the surface, its edge the border, its first line the text, its second the primary role's. */
    @Test
    fun the_zone_is_the_surface_with_the_border_s_edge() = runComposeUiTest {
        setContent { Zone(supportingText = HINT) }
        assertClose(TOLD_APART.surface, fillOf(ZONE), "the fill")
        assertTrue(edgeShows(ZONE, TOLD_APART.border), "the edge")
        assertEquals(TOLD_APART.textPrimary, inkOf(CHOOSE_FILES))
        assertEquals(TOLD_APART.primary.color, inkOf(OR_DROP_HERE))
        assertEquals(TOLD_APART.textSecondary, inkOf(HINT))
    }

    /** Something over the zone: the primary role's pale fill, its full colour on the edge, and its pair written. */
    @Test
    fun a_zone_something_is_over_is_the_primary_role_s() = runComposeUiTest {
        setContent { Over() }
        assertClose(TOLD_APART.primary.container, fillOf(OVER), "the fill")
        assertTrue(edgeShows(OVER, TOLD_APART.primary.color), "the edge")
        assertFalse(edgeShows(OVER, TOLD_APART.border), "and not the border")
        assertEquals(TOLD_APART.primary.onContainer, inkOf("Drop to add"))
    }

    /** An error turns the edge and the supporting text the danger role's colour. */
    @Test
    fun an_error_is_the_danger_role_s_colour() = runComposeUiTest {
        setContent { Zone(error = true, supportingText = HINT) }
        assertTrue(edgeShows(ZONE, TOLD_APART.danger.color), "the edge")
        assertFalse(edgeShows(ZONE, TOLD_APART.border), "and not the border")
        assertEquals(TOLD_APART.danger.color, inkOf(HINT))
        assertEquals(TOLD_APART.textPrimary, inkOf(CHOOSE_FILES), "the words stay")
    }

    /** Under a pointer the edge is the theme's border for hovering. */
    @Test
    fun under_a_pointer_the_edge_is_the_hover_border() = runComposeUiTest {
        setContent { Zone() }
        onNodeWithTag(ZONE).performMouseInput { moveTo(center) }
        waitForIdle()
        // The two are near each other: the edge is told by which of them most of its pixels are.
        assertTrue(edgeCount(ZONE, TOLD_APART.borderHover) > edgeCount(ZONE, TOLD_APART.border), "the edge")
    }

    /** A zone that takes nothing is written and edged in the disabled text's colour. */
    @Test
    fun a_zone_that_takes_nothing_is_the_disabled_text_s_colour() = runComposeUiTest {
        setContent { Zone(enabled = false) }
        assertEquals(TOLD_APART.textDisabled, inkOf(CHOOSE_FILES))
        assertEquals(TOLD_APART.textDisabled, inkOf(OR_DROP_HERE))
        assertTrue(edgeShows(ZONE, TOLD_APART.textDisabled), "the edge")
    }

    /** Colours given are the zone's, each for its own part. */
    @Test
    fun colours_given_are_the_zone_s() = runComposeUiTest {
        val own = FileDropColors(
            container = OWN_PURPLE,
            content = OWN_AMBER,
            action = OWN_TEAL,
            border = OWN_ORANGE,
            error = OWN_PINK,
            supporting = OWN_BROWN
        )
        setContent { Zone(colors = own, supportingText = HINT) }
        assertClose(OWN_PURPLE, fillOf(ZONE), "the fill")
        assertTrue(edgeShows(ZONE, OWN_ORANGE), "the edge")
        assertEquals(OWN_AMBER, inkOf(CHOOSE_FILES))
        assertEquals(OWN_TEAL, inkOf(OR_DROP_HERE))
        assertEquals(OWN_BROWN, inkOf(HINT))
    }

    /** Colours given for something over the zone are its, then. */
    @Test
    fun colours_given_for_something_over_it_are_the_zone_s() = runComposeUiTest {
        setContent { Over(FileDropColors(overContainer = OWN_PURPLE, overContent = OWN_AMBER, overBorder = OWN_TEAL)) }
        assertClose(OWN_PURPLE, fillOf(OVER), "the fill")
        assertTrue(edgeShows(OVER, OWN_TEAL), "the edge")
        assertEquals(OWN_AMBER, inkOf("Drop to add"))
    }

    /**
     * A role's fill given for the zone brings the colour the theme pairs with it, for both lines, a share of it for
     * the edge, and less of it for a zone that takes nothing.
     */
    @Test
    fun a_role_s_fill_given_brings_its_pair() = runComposeUiTest {
        val fill = TOLD_APART.success
        setContent {
            Column {
                Zone(colors = FileDropColors(container = fill.container))
                Zone(colors = FileDropColors(container = fill.container), enabled = false, key = "off")
            }
        }
        assertEquals(fill.onContainer, inkOf(CHOOSE_FILES, within = ZONE))
        assertEquals(fill.onContainer, inkOf(OR_DROP_HERE, within = ZONE), "the second line is no link on a fill")
        val line = fill.onContainer.asLineOnAFill().compositeOver(fill.container)
        assertTrue(edgeShows(ZONE, line), "the edge, a share of what is written")
        val faint = fill.onContainer.copy(alpha = fill.onContainer.alpha * 0.38f)
        assertEquals(faint, inkOf(CHOOSE_FILES, within = "FileDrop_off"))
    }

    /** A zone that has the focus is ringed in the theme's focus ring. */
    @Test
    fun a_zone_with_the_focus_is_ringed() = runComposeUiTest {
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                Box(Modifier.testTag(STAND).padding(RING_ROOM)) {
                    PantrixFileDrop(onFiles = {}, picker = FakePicker(), tagKey = KEY)
                }
            }
        }
        val rings = listOf(TOLD_APART.focusRing, TOLD_APART.primary.color, TOLD_APART.textPrimary)
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(STAND, ZONE, among = rings))
    }

    /** A row is filled with the surface, and its icon is the second text, or the danger role's beside an error. */
    @Test
    fun a_row_is_the_surface_and_its_icon_the_second_text() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixFileItem(name = "a.pdf", tagKey = "a")
                PantrixFileItem(name = "b.pdf", error = "Too large", tagKey = "b")
            }
        }
        val row = drawnAs("FileItem_a")
        assertClose(TOLD_APART.surface, row[row.width - INSIDE * 4, row.height / 2], "the fill")
        assertTrue(iconShows(row, TOLD_APART.textSecondary), "the icon")
        assertTrue(iconShows(drawnAs("FileItem_b"), TOLD_APART.danger.color), "the icon beside an error")
    }

    /** Whether the start of [row], where its icon is, shows [color]. */
    private fun iconShows(
        row: PixelMap,
        color: Color
    ): Boolean = (INSIDE * 4 until row.width / ICON_SHARE).any { x ->
        (INSIDE * 4 until row.height - INSIDE * 4).any { y -> row[x, y].isCloseTo(color) }
    }

    /** A file's row: the border's edge, its name in the text, its size in the second text. */
    @Test
    fun a_row_is_edged_with_the_border_and_written_in_the_texts() = runComposeUiTest {
        setContent { TestTheme(colors = TOLD_APART) { PantrixFileItem(name = "a.pdf", size = 2_000, tagKey = "a") } }
        assertTrue(edgeShows("FileItem_a", TOLD_APART.border), "the edge")
        assertEquals(TOLD_APART.textPrimary, drawnInkOf("a.pdf"))
        assertEquals(TOLD_APART.textSecondary, inkOf("2 KB"))
    }

    /** A row with an error: the edge and the error in the danger role's colour, the name as it was. */
    @Test
    fun a_row_with_an_error_is_the_danger_role_s() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) { PantrixFileItem(name = "a.pdf", error = "Too large", tagKey = "a") }
        }
        assertTrue(edgeShows("FileItem_a", TOLD_APART.danger.color), "the edge")
        assertEquals(TOLD_APART.danger.color, inkOf("Too large"))
        assertEquals(TOLD_APART.textPrimary, drawnInkOf("a.pdf"))
    }

    /** A row that is not enabled is written in the disabled text. */
    @Test
    fun a_row_that_is_not_enabled_is_the_disabled_text_s() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixFileItem(name = "a.pdf", size = 2_000, onRemove = {}, enabled = false, tagKey = "a")
            }
        }
        assertEquals(TOLD_APART.textDisabled, drawnInkOf("a.pdf"))
        assertEquals(TOLD_APART.textDisabled, inkOf("2 KB"))
    }

    @Composable
    private fun Zone(
        colors: FileDropColors? = null,
        enabled: Boolean = true,
        error: Boolean = false,
        supportingText: String? = null,
        key: String = KEY
    ) {
        TestTheme(colors = TOLD_APART) {
            PantrixFileDrop(
                onFiles = {},
                supportingText = supportingText,
                enabled = enabled,
                error = error,
                colors = colors,
                picker = FakePicker(),
                tagKey = key
            )
        }
    }

    /** The zone alone, something over it. */
    @Composable
    private fun Over(colors: FileDropColors? = null) {
        TestTheme(colors = TOLD_APART) {
            FileDropZone(
                look = DropLook(PantrixTheme.style(FileDropStyle), colors.orTheme(), OVER),
                words = dropWordsOf(null),
                over = true,
                enabled = true,
                errorWords = null,
                source = remember { MutableInteractionSource() },
                onBrowse = {},
                onOver = {},
                onDropped = {}
            )
        }
    }

    /**
     * The colour the text [text] is drawn in, where a node over it says it whole and the one drawn is cut: the drawn
     * one is the node that lays the text out.
     */
    private fun ComposeUiTest.drawnInkOf(text: String): Color = onNode(
        hasText(text) and SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true
    ).textLayout().layoutInput.style.color

    /** What the node tagged [tag] is filled with, inside its edge, at the middle of its height. */
    private fun ComposeUiTest.fillOf(tag: String): Color {
        val drawn = drawnAs(tag)
        return drawn[INSIDE * 4, drawn.height / 2]
    }

    /** Whether the top edge of the node tagged [tag], a dashed one or a solid one, shows [color] anywhere. */
    private fun ComposeUiTest.edgeShows(
        tag: String,
        color: Color
    ): Boolean = edgeCount(tag, color) > 0

    /** How many pixels of the top edge of the node tagged [tag] are [color]. */
    private fun ComposeUiTest.edgeCount(
        tag: String,
        color: Color
    ): Int {
        val drawn = drawnAs(tag)
        return (0 until drawn.width).sumOf { x -> (0 until INSIDE).count { y -> drawn[x, y].isCloseTo(color) } }
    }
}

private const val KEY = "zone"
private const val ZONE = "FileDrop_zone"
private const val OVER = "over"
private const val CHOOSE_FILES = "Choose files"
private const val OR_DROP_HERE = "or drop them here"
private const val HINT = "PDF, up to 10 MB"

private const val STAND = "stand"
private val RING_ROOM = 8.dp

/** The share of a row's width the icon is in, at its start. */
private const val ICON_SHARE = 6

/** As many pixels from the top as a dashed edge takes, and a little more. */
private const val INSIDE = 3
