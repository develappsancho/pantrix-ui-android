package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerColors
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerUpdateButton
import com.pantrixui.android.components.date.elasticdatepicker.ElasticOptions
import com.pantrixui.android.components.date.elasticdatepicker.ElasticQuickPanel
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * What an elastic date picker's field is drawn in, in colours told apart: its ground, edge, words and icons, the edge
 * of the end that is open, the success colour of an edit that waits and the danger colour of ends out of order, a
 * field that takes no choice, colours of its own, and the ring of the focus.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ElasticDatePickerColorsTest {
    /** The field is a text field's: the surface with the border, its words the theme's text and its icons quieter. */
    @Test
    fun the_field_is_the_surface_with_its_edge() = runComposeUiTest {
        setContent { Page { Picker() } }
        val field = drawnAs(ROOT)
        assertTrue(drawnAs("$ROOT.Button_end").shows(TOLD_APART.surface), "the ground")
        assertTrue(field.shows(TOLD_APART.border), "the edge")
        assertTrue(field[1, 1].isCloseTo(COLOR_PAGE), "a rounded corner: the page shows at it")
        val root = onNodeWithTag(ROOT).fetchSemanticsNode().boundsInRoot
        val quick = onNodeWithTag("$ROOT.Button_quick_menu").fetchSemanticsNode().boundsInRoot
        val line = (quick.right - root.left).toInt()
        assertTrue(field[line, field.height / 2].isCloseTo(TOLD_APART.border), "the line after the quick menu's button")
        assertTrue(drawnAs("$ROOT.Button_start").shows(TOLD_APART.textPrimary), "the words")
        assertTrue(drawnAs("$ROOT.Button_quick_menu").shows(TOLD_APART.textSecondary), "the icons")
        assertFalse(field.shows(TOLD_APART.success.container), "no edit waits")
        assertFalse(field.shows(TOLD_APART.danger.container))
        assertFalse(drawnAs("$ROOT.Button_start").shows(TOLD_APART.primary.color), "no end is open")
    }

    /** The end whose panel is open is edged in the primary role's colour. */
    @Test
    fun the_open_end_is_edged() = runComposeUiTest {
        setContent { Page { Picker() } }
        onNodeWithTag("$ROOT.Button_start").performClick()
        waitForIdle()
        assertTrue(drawnAs("$ROOT.Button_start").shows(TOLD_APART.primary.color))
        assertFalse(drawnAs("$ROOT.Button_end").shows(TOLD_APART.primary.color))
    }

    /**
     * While an edit waits, the field is the success role's container, its words and mark the colour that goes on it.
     */
    @Test
    fun an_edit_that_waits_paints_the_field_in_the_success_colour() = runComposeUiTest {
        setContent { Page { Picker() } }
        edit("start", "100")
        val field = drawnAs(ROOT)
        assertTrue(field.shows(TOLD_APART.success.container), "the ground")
        assertTrue(drawnAs("$ROOT.Button_end").shows(TOLD_APART.success.onContainer), "the words")
        // The surface is white in these colours, as the button's words are: the end shows the field's ground alone.
        assertFalse(drawnAs("$ROOT.Button_end").shows(TOLD_APART.surface))
        assertTrue(drawnAs("Button_${KEY}_update").shows(TOLD_APART.success.color), "the button beside it")
    }

    /** Ends out of order paint the field in the danger role's container, the words in the colour that goes on it. */
    @Test
    fun ends_out_of_order_paint_the_field_in_the_danger_colour() = runComposeUiTest {
        setContent { Page { Picker() } }
        edit("end", "120")
        val field = drawnAs(ROOT)
        assertTrue(field.shows(TOLD_APART.danger.container), "the ground")
        assertTrue(drawnAs("$ROOT.Button_start").shows(TOLD_APART.danger.onContainer), "the words")
        assertFalse(field.shows(TOLD_APART.success.container))
    }

    /** A field that takes no choice is the disabled container with faint words and icons, and no surface. */
    @Test
    fun a_field_that_takes_no_choice_is_faint() = runComposeUiTest {
        setContent { Page { Picker(enabled = false) } }
        for (part in listOf("Button_quick_menu", "Button_start", "Button_end")) {
            val drawn = drawnAs("$ROOT.$part")
            assertTrue(drawn.shows(TOLD_APART.disabledContainer) && drawn.shows(TOLD_APART.textDisabled), part)
            assertFalse(drawn.shows(TOLD_APART.surface) || drawn.shows(TOLD_APART.textPrimary), part)
        }
    }

    @Test
    fun colours_of_its_own_go_over_the_theme_s() = runComposeUiTest {
        val own = ElasticDatePickerColors(
            container = OWN_PURPLE,
            border = OWN_AMBER,
            content = OWN_TEAL,
            icon = OWN_ORANGE,
            active = OWN_BROWN
        )
        setContent { Page { Picker(colors = own) } }
        val field = drawnAs(ROOT)
        assertTrue(field.shows(OWN_PURPLE) && field.shows(OWN_AMBER), "the ground and the edge")
        assertTrue(drawnAs("$ROOT.Button_end").shows(OWN_TEAL), "the words")
        assertTrue(drawnAs("$ROOT.Button_quick_menu").shows(OWN_ORANGE), "the icons")
        val end = drawnAs("$ROOT.Button_end")
        assertFalse(end.shows(TOLD_APART.surface) || end.shows(TOLD_APART.textPrimary), "nothing of the theme's")
        onNodeWithTag("$ROOT.Button_start").performClick()
        waitForIdle()
        assertTrue(drawnAs("$ROOT.Button_start").shows(OWN_BROWN), "the open end's edge")
    }

    /** Its own colours for an edit that waits, for ends out of order and for a field that takes no choice. */
    @Test
    fun its_own_state_colours_go_over_the_theme_s() = runComposeUiTest {
        val own = ElasticDatePickerColors(
            pendingContainer = OWN_PURPLE,
            pendingContent = OWN_AMBER,
            invalidContainer = OWN_TEAL,
            invalidContent = OWN_ORANGE
        )
        setContent { Page { Picker(colors = own) } }
        edit("start", "100")
        assertTrue(drawnAs(ROOT).let { it.shows(OWN_PURPLE) && it.shows(OWN_AMBER) }, "waits")
        // Ten minutes ago is after the end, half an hour ago.
        onNodeWithTag("TextField_${KEY}_start_amount").performTextReplacement("10")
        waitForIdle()
        assertTrue(drawnAs(ROOT).let { it.shows(OWN_TEAL) && it.shows(OWN_ORANGE) }, "out of order")
    }

    /** Its own faint colour for a field that takes no choice. */
    @Test
    fun its_own_faint_colour_goes_over_the_theme_s() = runComposeUiTest {
        setContent { Page { Picker(enabled = false, colors = ElasticDatePickerColors(disabled = OWN_BROWN)) } }
        for (part in listOf("Button_quick_menu", "Button_start", "Button_end")) {
            assertTrue(drawnAs("$ROOT.$part").shows(OWN_BROWN), part)
            assertFalse(drawnAs("$ROOT.$part").shows(TOLD_APART.textDisabled), part)
        }
    }

    /** The words of a picker that takes no choice are faint, as the rest of it is. */
    @Test
    fun the_disabled_words_are_faint() = runComposeUiTest {
        setContent { Page { Picker(enabled = false, disabledText = "All time") } }
        val words = drawnAs("$ROOT.Text_disabled")
        assertTrue(words.shows(TOLD_APART.textDisabled), "faint words")
        assertFalse(words.shows(TOLD_APART.textPrimary))
    }

    /**
     * Between two parts of the quick menu a line stands in the middle of the gap: the menu's gap after the quick
     * select, a line a dp thick, and the gap again before the ranges offered by name.
     */
    @Test
    fun a_line_stands_in_the_middle_of_the_gap_between_two_parts() = runComposeUiTest {
        var gap = 0
        var kept = 0
        setContent {
            Page {
                gap = with(LocalDensity.current) { PantrixTheme.spacing.md.roundToPx() }
                kept = with(LocalDensity.current) { 4.dp.roundToPx() }
                Picker()
            }
        }
        onNodeWithTag("$ROOT.Button_quick_menu").performClick()
        waitForIdle()
        val menu = onNodeWithTag("Popover_${KEY}_quick_menu").fetchSemanticsNode().boundsInRoot
        val select = onNodeWithTag("Select_${KEY}_direction").fetchSemanticsNode().boundsInRoot
        val apply = onNodeWithTag("Button_${KEY}_quick_apply").fetchSemanticsNode().boundsInRoot
        val heading = onNodeWithText("Commonly used").fetchSemanticsNode().boundsInRoot
        val image = drawnAs("Popover_${KEY}_quick_menu")
        val x = image.width / 2
        // The row ends 4dp under the boxes: a field keeps 48 for its touch target round its box of 40.
        val from = (maxOf(select.bottom, apply.bottom) - menu.top).toInt() + kept
        val to = (heading.top - menu.top).toInt()
        val ground = image[x, from + 1]
        val lines = (from until to).filter { !image[x, it].isCloseTo(ground) }
        assertEquals((from + gap until from + gap + 2).toList(), lines, "a line two pixels thick, a gap after the row")
    }

    /** A line stays only where two parts meet now: a panel taken out of the menu takes its line along. */
    @Test
    fun the_lines_go_with_the_parts() = runComposeUiTest {
        var panels by mutableStateOf(listOf(ElasticQuickPanel("Saved") { PantrixText(text = "My range") }))
        setContent { Page { Picker(customQuickPanels = panels) } }
        onNodeWithTag("$ROOT.Button_quick_menu").performClick()
        waitForIdle()
        assertEquals(2, linesOfTheMenu(), "after the quick select and after the ranges offered by name")
        panels = emptyList()
        waitForIdle()
        assertEquals(1, linesOfTheMenu(), "the panel's line has gone with it")
    }

    /** The lines across the quick menu under its quick select, counted near the menu's end where no words stand. */
    private fun ComposeUiTest.linesOfTheMenu(): Int {
        val menu = onNodeWithTag("Popover_${KEY}_quick_menu").fetchSemanticsNode().boundsInRoot
        val apply = onNodeWithTag("Button_${KEY}_quick_apply").fetchSemanticsNode().boundsInRoot
        val image = drawnAs("Popover_${KEY}_quick_menu")
        // Just inside the content's end: the lines run across it, and no range's words reach so far.
        val x = (apply.right - menu.left).toInt() - 2
        val from = (apply.bottom - menu.top).toInt() + 1
        val ground = image[x, from]
        // Down through the menu's padding under its last part, and not into the menu's own edge.
        var lines = 0
        var inALine = false
        for (y in from until image.height - MENU_EDGE) {
            val line = !image[x, y].isCloseTo(ground)
            if (line && !inALine) lines++
            inALine = line
        }
        return lines
    }

    /** An end that has the focus is ringed in the theme's focus ring. */
    @Test
    fun a_focused_end_is_ringed() = runComposeUiTest {
        setKeyboardContent { Page { Picker() } }
        val ring = ringOf(stand = ROOT, focus = "$ROOT.Button_start", among = listOf(TOLD_APART.focusRing))
        assertTrue(TOLD_APART.focusRing in ring, "$ring")
    }

    /** The time an end falls in is filled in the primary role's container, with rounded corners. */
    @Test
    fun the_chosen_time_is_filled() = runComposeUiTest {
        setContent { Page { Picker() } }
        onNodeWithTag("$ROOT.Button_start").performClick()
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_absolute").performClick()
        waitForIdle()
        // The button is the fill: filled in its middle, its corners rounded.
        val chosen = drawnAs("$ROOT.Time_start_12_30")
        assertTrue(chosen[chosen.width / 2, chosen.height / 2].isCloseTo(TOLD_APART.primary.container), "the fill")
        assertFalse(chosen[1, 1].isCloseTo(TOLD_APART.primary.container), "a rounded corner")
        assertTrue(chosen.shows(TOLD_APART.primary.onContainer), "its words")
    }

    /** Now's button is the tab's one action, a solid one: filled in the primary role's colour, not its container. */
    @Test
    fun now_s_button_is_solid() = runComposeUiTest {
        setContent { Page { Picker() } }
        onNodeWithTag("$ROOT.Button_start").performClick()
        onNodeWithTag("Tabs_${KEY}_start_tab.Tab_start_now").performClick()
        waitForIdle()
        // An eighth of the way in, on its middle line: the fill, clear of the words in the button's middle.
        val button = drawnAs("Button_${KEY}_start_to_now")
        val fill = button[button.width / 8, button.height / 2]
        assertTrue(fill.isCloseTo(TOLD_APART.primary.color), "the fill")
        assertFalse(fill.isCloseTo(TOLD_APART.primary.container), "not a soft one")
    }

    /** Opens [part]'s panel and types [amount] minutes ago in it: an edit that waits. */
    private fun ComposeUiTest.edit(
        part: String,
        amount: String
    ) {
        onNodeWithTag("$ROOT.Button_$part").performClick()
        onNodeWithTag("TextField_${KEY}_${part}_amount").performTextReplacement(amount)
        waitForIdle()
    }

    /** A colour page at two pixels to a dp, in a window wide enough for the field. */
    @Composable
    private fun Page(content: @Composable () -> Unit) {
        ColorPage(colors = TOLD_APART) {
            CompositionLocalProvider(
                LocalDensity provides Density(2f),
                LocalPantrixWindow provides PantrixWindow(DpSize(1000.dp, 800.dp))
            ) { content() }
        }
    }

    /** A picker from 90 to 30 minutes ago: a range with no name, so that its two ends are drawn. */
    @Composable
    private fun Picker(
        enabled: Boolean = true,
        colors: ElasticDatePickerColors? = null,
        disabledText: String? = null,
        customQuickPanels: List<ElasticQuickPanel> = emptyList()
    ) {
        ElasticDatePicker(
            range = PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes)),
            onRangeChange = {},
            modifier = Modifier,
            options = ElasticOptions(
                commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
                recentlyUsed = null,
                updateButton = ElasticDatePickerUpdateButton.Text,
                presentation = DatePickerPresentation.Popover,
                loading = false,
                enabled = enabled,
                minDate = null,
                maxDate = null,
                roundRelativeUnits = true,
                firstDayOfWeek = null,
                is24Hour = true,
                disabledText = disabledText,
                customQuickPanels = customQuickPanels
            ),
            onRefresh = null,
            style = null,
            colors = colors,
            tagKey = KEY,
            clock = CLOCK,
            offsetAt = ISTANBUL
        )
    }
}

private const val KEY = "range"

/** The menu's edge and what is under it at its bottom, in the pixels of a colour page: kept out of a count of lines. */
private const val MENU_EDGE = 6
private const val ROOT = "ElasticDatePicker_range"
private val ISTANBUL: (Instant) -> Duration = { 3.hours }
private val CLOCK = object : Clock {
    override fun now(): Instant = Instant.parse("2026-10-17T11:25:30.250Z")
}
