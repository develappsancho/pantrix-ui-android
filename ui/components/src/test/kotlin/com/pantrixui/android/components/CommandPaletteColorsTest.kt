package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.overlay.commandpalette.CommandPaletteColors
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a command palette is drawn in, in colours told apart: the panel, the highlighted row and what is written on
 * it, the other rows, the headings, a command that cannot be run, and colours of its own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CommandPaletteColorsTest {
    /**
     * The panel is the theme's surface; the highlighted row the primary role's pale fill, written in its pair; the
     * other rows in the theme's text, the headings and the shortcuts in its second text, and a command that cannot be
     * run in its disabled text.
     */
    @Test
    fun the_panel_is_the_surface_and_the_highlight_the_primary_role_s_pale_fill() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        assertClose(TOLD_APART.surface, panelFill(), "the panel")
        assertClose(TOLD_APART.primary.container, fillOf(rowOf("new")), "the highlighted row")
        assertClose(TOLD_APART.surface, fillOf(rowOf("open")), "a row that is not highlighted")
        assertEquals(TOLD_APART.primary.onContainer, inkOf("New file", within = rowOf("new")))
        assertTrue(keycapsShow(rowOf("new"), TOLD_APART.primary.onContainer), "its shortcut")
        assertEquals(TOLD_APART.textPrimary, inkOf("Open file", within = rowOf("open")))
        assertTrue(keycapsShow(rowOf("open"), TOLD_APART.textSecondary), "a shortcut")
        assertEquals(TOLD_APART.textSecondary, inkOf("File"), "a heading")
        assertEquals(TOLD_APART.textDisabled, inkOf("Delete", within = rowOf("delete")))
        assertTrue(keycapsShow(rowOf("delete"), TOLD_APART.textDisabled), "and its shortcut")
    }

    /** The words for nothing found are in the theme's second text. */
    @Test
    fun the_words_for_nothing_found_are_the_second_text() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithTag("$PALETTE.TextField_query").performTextInput("zzz")
        waitForIdle()
        assertEquals(TOLD_APART.textSecondary, inkOf("No matches"))
    }

    /** Colours given are the palette's. */
    @Test
    fun colours_given_are_the_palette_s() = runComposeUiTest {
        val own = CommandPaletteColors(
            container = OWN_PURPLE,
            content = OWN_AMBER,
            highlightedContainer = OWN_TEAL,
            highlightedContent = OWN_ORANGE,
            heading = OWN_BROWN,
            scrim = OWN_PINK
        )
        setContent { Palette(colors = own) }
        untilShown()
        assertClose(OWN_PURPLE, panelFill(), "the panel")
        assertClose(OWN_TEAL, fillOf(rowOf("new")), "the highlight")
        assertEquals(OWN_ORANGE, inkOf("New file", within = rowOf("new")))
        assertEquals(OWN_AMBER, inkOf("Open file", within = rowOf("open")))
        assertEquals(OWN_BROWN, inkOf("File"))
        assertTrue(keycapsShow(rowOf("open"), OWN_BROWN), "a shortcut in the headings' colour")
    }

    /**
     * A role's fill given for the panel brings the colour the theme pairs with it, for the rows, the headings and,
     * as a share of it, a command that cannot be run; one given for the highlight brings its own pair.
     */
    @Test
    fun a_role_s_fill_given_brings_its_pair() = runComposeUiTest {
        val fill = TOLD_APART.success
        setContent {
            val given = CommandPaletteColors(container = fill.container, highlightedContainer = TOLD_APART.info.color)
            Palette(colors = given)
        }
        untilShown()
        assertEquals(fill.onContainer, inkOf("Open file", within = rowOf("open")))
        assertEquals(fill.onContainer, inkOf("File"), "a heading, on a fill that is not the theme's ground")
        val faint = fill.onContainer.copy(alpha = fill.onContainer.alpha * 0.38f)
        assertEquals(faint, inkOf("Delete", within = rowOf("delete")))
        assertEquals(TOLD_APART.info.onColor, inkOf("New file", within = rowOf("new")))
    }

    @Composable
    private fun Palette(colors: CommandPaletteColors? = null) {
        TestTheme(colors = TOLD_APART) {
            PantrixCommandPalette(
                visible = true,
                onDismissRequest = {},
                commands = COMMANDS,
                onRun = {},
                colors = colors,
                tagKey = KEY
            )
        }
    }

    /** Whether the end of the row tagged [tag], where its shortcut's keycaps are, shows [color] anywhere. */
    private fun ComposeUiTest.keycapsShow(
        tag: String,
        color: Color
    ): Boolean {
        val drawn = drawnAs(tag)
        return (drawn.width - KEYCAPS until drawn.width).any { x ->
            (0 until drawn.height).any { y -> drawn[x, y].isCloseTo(color) }
        }
    }

    /** What the panel is filled with, above its field, in the middle across. */
    private fun ComposeUiTest.panelFill(): Color {
        val drawn = drawnAs(PALETTE)
        return drawn[drawn.width / 2, INSIDE]
    }

    /** What the node tagged [tag] is filled with, at the middle of its height, inside its end. */
    private fun ComposeUiTest.fillOf(tag: String): Color {
        val drawn = drawnAs(tag)
        return drawn[drawn.width - INSIDE, drawn.height / 2]
    }
}

private const val KEY = "c"
private const val PALETTE = "CommandPalette_c"
private const val INSIDE = 3

/** As much of a row's end, in pixels, as two keycaps take. */
private const val KEYCAPS = 64

private fun rowOf(key: String): String = "$PALETTE.Command_$key"

private val COMMANDS = listOf(
    PantrixCommand(key = "new", label = "New file", group = "File", shortcut = PantrixShortcut(Key.N, ctrl = true)),
    PantrixCommand(
        key = "open",
        label = "Open file",
        group = "File",
        shortcut = PantrixShortcut(Key.O, ctrl = true)
    ),
    PantrixCommand(
        key = "delete",
        label = "Delete",
        group = "File",
        shortcut = PantrixShortcut(Key.D, ctrl = true),
        enabled = false
    )
)
