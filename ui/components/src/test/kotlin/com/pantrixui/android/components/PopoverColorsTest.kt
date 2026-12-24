package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.lineWhereItStands
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverColors
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.components.overlay.popover.PopoverSurface
import com.pantrixui.android.components.overlay.popover.orTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A popover's own colours. One that is set is what that part is drawn in, and one that is left out stays the
 * theme's: the surface, a text's colour for the title, and the divider for the hairline around it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PopoverColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: PopoverColors
        lateinit var changed: List<PopoverColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: PopoverColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(PopoverColors()).orTheme() }
            }
        }
        val theme = PopoverColors(
            container = TOLD_APART.surface,
            // A text's own colour on the theme's surface, and not what an icon is drawn in there.
            title = TOLD_APART.textPrimary,
            // The line between sections, and not the edge of a control.
            border = TOLD_APART.divider
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    /**
     * A fill that is one of the theme's role colours brings the colour the theme pairs with it for the title: the
     * theme's text colour would not read there, and neither would its line. The hairline is a share of the title's
     * colour unless it is given.
     */
    @Test
    fun a_fill_that_is_a_role_s_takes_the_title_paired_with_it() = runComposeUiTest {
        lateinit var onRole: PopoverColors
        lateinit var onRoleWithItsOwnTitle: PopoverColors
        setContent {
            TestTheme {
                onRole = PopoverColors(container = LIGHT_THEME.primary.color).orTheme()
                onRoleWithItsOwnTitle =
                    PopoverColors(container = LIGHT_THEME.danger.container, title = OWN_AMBER).orTheme()
            }
        }
        assertEquals(LIGHT_THEME.primary.onColor, onRole.title)
        assertEquals(LIGHT_THEME.primary.onColor, onRole.content)
        assertEquals(LIGHT_THEME.primary.onColor.asALine(), onRole.border)
        assertEquals(OWN_AMBER, onRoleWithItsOwnTitle.title)
        assertEquals(OWN_AMBER.asALine(), onRoleWithItsOwnTitle.border)
    }

    /**
     * A fill no role has says nothing of what reads on it: the title keeps a text's colour unless one is given, and
     * the hairline is a share of the title's, for the theme draws its line for its own grounds alone. A hairline that
     * is given is used there as anywhere.
     */
    @Test
    fun a_fill_no_role_has_keeps_the_text_colour_and_its_hairline_is_a_share_of_it() = runComposeUiTest {
        val given = listOf(
            PopoverColors(container = OWN_PURPLE),
            PopoverColors(container = OWN_PURPLE, title = OWN_AMBER),
            PopoverColors(container = OWN_PURPLE, border = OWN_TEAL)
        )
        lateinit var painted: List<PopoverColors>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val text = TOLD_APART.textPrimary
        val expected = listOf(
            PopoverColors(container = OWN_PURPLE, title = text, border = text.asALine(), content = text),
            PopoverColors(
                container = OWN_PURPLE,
                title = OWN_AMBER,
                border = OWN_AMBER.asALine(),
                content = OWN_AMBER
            ),
            PopoverColors(container = OWN_PURPLE, title = text, border = OWN_TEAL, content = text)
        )
        assertEquals(expected, painted)
    }

    /** On the theme's other ground a text is still a text, and the theme's line its line, as on its surface, given. */
    @Test
    fun a_fill_that_is_the_theme_s_background_keeps_the_text_colour() = runComposeUiTest {
        lateinit var onBackground: PopoverColors
        lateinit var onSurface: PopoverColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                onBackground = PopoverColors(container = TOLD_APART.background).orTheme()
                onSurface = PopoverColors(container = TOLD_APART.surface).orTheme()
            }
        }
        assertEquals(TOLD_APART.textPrimary, onBackground.title)
        assertEquals(TOLD_APART.divider, onBackground.border)
        assertEquals(TOLD_APART.divider, onSurface.border)
        assertTrue(TOLD_APART.background != TOLD_APART.surface, "the two grounds are one colour: one is not told")
    }

    /**
     * What a popover holds is written in the colour it is given, a line in it a share of that colour, and its title in
     * that colour too where it has none of its own.
     */
    @Test
    fun what_a_popover_holds_is_written_in_the_colour_it_is_given() = runComposeUiTest {
        lateinit var paint: PopoverColors
        var line = Color.Unspecified
        var ink = Color.Unspecified
        setContent {
            TestTheme(colors = TOLD_APART) {
                paint = PopoverColors(container = OWN_PURPLE, content = OWN_AMBER).orTheme()
                PopoverSurface(title = null, style = PantrixTheme.style(PopoverStyle), colors = paint) {
                    line = lineWhereItStands()
                    ink = LocalPantrixContentColor.current
                }
            }
        }
        assertEquals(OWN_AMBER, paint.title)
        assertEquals(OWN_AMBER, ink)
        assertEquals(OWN_AMBER.asALine(), line)
    }

    @Test
    fun every_part_of_a_popover_is_drawn_in_its_own_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredPopover(OWN) } }
        assertEquals(OWN_AMBER, inkOf(TITLE))
        val drawn = drawnAs(POPOVER)
        assertTrue(drawn.shows(OWN_PURPLE), "the popover's fill")
        // The hairline runs along the popover's edges: in the middle of its top and of its start edge.
        assertClose(OWN_TEAL, drawn[drawn.width / 2, 1], "the hairline along the top")
        assertClose(OWN_TEAL, drawn[1, drawn.height / 2], "the hairline along the start")
        // Outside its round corners the popover draws nothing, and its window is captured on the test's window
        // background there: the corners' squares are left out.
        val inside = drawn.outsideTheCorners(OVERLAY_CORNERS_PX)
        assertFalse(inside.any { it.isCloseTo(LIGHT_THEME.surface) }, "the theme's surface is somewhere")
        assertFalse(inside.any { it.isCloseTo(LIGHT_THEME.divider) }, "the theme's divider is somewhere")
    }

    /**
     * On a fill the theme's line would not read: the hairline around the popover is a share of the title's colour,
     * drawn over the fill, and so is a line the caller puts in the popover and gives no colour.
     */
    @Test
    fun on_a_fill_the_hairline_and_a_line_in_the_popover_are_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent {
            ColorPage(colors = TOLD_APART) {
                ColouredPopover(PopoverColors(container = primary.color)) {
                    PantrixDivider(modifier = Modifier.width(120.dp).testTag(LINE))
                }
            }
        }
        val shared = primary.onColor.asALine().compositeOver(primary.color)
        val drawn = drawnAs(POPOVER)
        assertClose(shared, drawn[drawn.width / 2, 1], "the hairline along the top")
        assertClose(shared, drawn[1, drawn.height / 2], "the hairline along the start")
        val line = drawnAs(LINE)
        assertClose(shared, line[line.width / 2, line.height / 2], "a line in the popover")
        assertFalse(drawn.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    /** Left to the theme, the popover is the theme's surface inside the theme's divider. */
    @Test
    fun left_to_the_theme_it_is_the_theme_s_surface_inside_a_hairline() = runComposeUiTest {
        setContent { ColorPage { ColouredPopover(colors = null) } }
        val drawn = drawnAs(POPOVER)
        assertClose(LIGHT_THEME.surface, drawn[drawn.width / 2, drawn.height - HAIRLINE_PX * 3], "the fill")
        assertClose(LIGHT_THEME.divider, drawn[drawn.width / 2, 1], "the hairline along the top")
    }

    /** A hairline in a colour that is all transparent is none: the fill runs to the popover's edge. */
    @Test
    fun a_transparent_hairline_draws_none() = runComposeUiTest {
        setContent { ColorPage { ColouredPopover(PopoverColors(container = OWN_PURPLE, border = Color.Transparent)) } }
        val drawn = drawnAs(POPOVER)
        assertClose(OWN_PURPLE, drawn[drawn.width / 2, 1], "the fill at the top edge")
    }

    /** What a caller puts in the popover takes the colour that reads on a role's fill, as it does on a surface. */
    @Test
    fun the_content_of_a_popover_filled_with_a_role_s_colour_reads_on_it() = runComposeUiTest {
        val colors = PopoverColors(container = LIGHT_THEME.primary.color)
        setContent { ColorPage { ColouredPopover(colors) { PantrixText(text = "Report.pdf") } } }
        assertEquals(LIGHT_THEME.primary.onColor, inkOf("Report.pdf"))
        assertEquals(LIGHT_THEME.primary.onColor, inkOf(TITLE))
    }
}

/** A popover with a title, in [colors], with no shadow to dim the page around it. */
@Composable
private fun ColouredPopover(
    colors: PopoverColors?,
    content: @Composable ColumnScope.() -> Unit = { Box(Modifier.size(width = 120.dp, height = 40.dp)) }
) {
    PantrixPopover(
        visible = true,
        onDismissRequest = {},
        anchor = { Box(Modifier.size(width = 100.dp, height = 24.dp).testTag("anchor")) },
        title = TITLE,
        style = PopoverStyle(elevation = 0.dp),
        colors = colors,
        tagKey = "delivery",
        content = content
    )
}

/** Every colour a popover takes, each one no theme has. */
private val OWN = PopoverColors(
    container = OWN_PURPLE,
    title = OWN_AMBER,
    border = OWN_TEAL
)

/**
 * One colour set at a time, each to a colour of the tests' own. A fill is not among them: the hairline follows it,
 * and it has a test of its own.
 */
private val CHANGES: List<(PopoverColors) -> PopoverColors> = listOf(
    { it.copy(title = OWN_AMBER) },
    { it.copy(border = OWN_TEAL) }
)

private const val TITLE = "Delivery"
private const val LINE = "line"
private const val POPOVER = "Popover_delivery"

/** The hairline on the colour page, where a dp is four pixels. */
private const val HAIRLINE_PX = 4
