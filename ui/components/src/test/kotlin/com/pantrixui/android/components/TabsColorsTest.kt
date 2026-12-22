package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabIndicator
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.container.tab.TabsColors
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.container.tab.orTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A row of tabs' own colours. One that is set is drawn on its part of the row and on no other, one that is left out
 * stays the theme's role, and a tab that cannot be selected is drawn in the theme's disabled colour whatever the row
 * is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TabsColorsTest {
    /**
     * In [TOLD_APART], where the secondary text and the divider are each a colour no other role has. The light theme
     * gives each of them another role's colour, and tabs that took that role would be the same tabs there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: TabsColors
        lateinit var changed: List<TabsColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: TabsColors? = null
                none = nothing.orTheme(pill = false)
                changed = CHANGES.map { change -> change(TabsColors()).orTheme(pill = false) }
            }
        }
        val themes = TabsColors(
            selectedContent = TOLD_APART.primary.color,
            unselectedContent = TOLD_APART.textSecondary,
            indicator = TOLD_APART.primary.color,
            divider = TOLD_APART.divider
        )
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        // The line and the selected label are one colour in the theme: every change comes to colours of its own.
        assertEquals(CHANGES.size, changed.toSet().size, "every change shows")
    }

    /** A pill is the primary role's container, and the label on it the colour paired with that. */
    @Test
    fun a_row_of_pills_takes_the_theme_s_pair_where_it_has_no_colours_of_its_own() = runComposeUiTest {
        lateinit var none: TabsColors
        lateinit var own: TabsColors
        setContent {
            TestTheme {
                val nothing: TabsColors? = null
                none = nothing.orTheme(pill = true)
                own = OWN.orTheme(pill = true)
            }
        }
        val pair = LIGHT_THEME.primary.container to LIGHT_THEME.primary.onContainer
        assertEquals(pair, none.indicator to none.selectedContent)
        assertEquals(OWN, own)
    }

    /**
     * A pill that is one of the theme's own colours brings the label the theme pairs with it. A line is no fill: the
     * label beside it stays as it was.
     */
    @Test
    fun a_pill_that_is_the_theme_s_own_takes_the_label_paired_with_it() = runComposeUiTest {
        lateinit var pill: TabsColors
        lateinit var line: TabsColors
        val mark = TabsColors(indicator = LIGHT_THEME.success.color)
        setContent {
            TestTheme {
                pill = mark.orTheme(pill = true)
                line = mark.orTheme(pill = false)
            }
        }
        assertEquals(LIGHT_THEME.success.onColor, pill.selectedContent)
        assertEquals(LIGHT_THEME.primary.color, line.selectedContent)
    }

    /**
     * A row of tabs has no fill of its own. On a fill, which says what is written on it, the theme's colours would not
     * read: the selected tab and its mark are written as the fill says, the others in a share of it, and the hairline
     * under the row in a smaller share. A colour that is given is used.
     */
    @Test
    fun on_a_fill_the_tabs_and_the_hairline_are_written_as_the_fill_says() = runComposeUiTest {
        lateinit var onAFill: TabsColors
        lateinit var given: TabsColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_AMBER) {
                    val nothing: TabsColors? = null
                    onAFill = nothing.orTheme(pill = false)
                    given = TabsColors(divider = OWN_TEAL).orTheme(pill = false)
                }
            }
        }
        val written = TabsColors(
            selectedContent = OWN_AMBER,
            unselectedContent = OWN_AMBER.copy(alpha = 0.6f),
            indicator = OWN_AMBER,
            divider = OWN_AMBER.asALine()
        )
        assertEquals(written, onAFill)
        assertEquals(written.copy(divider = OWN_TEAL), given)
    }

    /** On a role's surface the hairline is drawn over the fill, in a share of what the surface pairs with it. */
    @Test
    fun the_hairline_under_a_row_on_a_role_s_surface_is_told_by_the_surface() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSurface(color = primary.container, shape = RectangleShape) {
                    Box(Modifier.width(ROW)) { PantrixTabs(VIEWS, selectedIndex = 0, onSelect = {}, tagKey = "row") }
                }
            }
        }
        val row = drawnAs("Tabs_row")
        val shared = primary.onContainer.asALine().compositeOver(primary.container)
        // Under the last tab, clear of the line under the selected one.
        assertClose(shared, row[row.width - HAIRLINE_PX, row.height - 1], "the hairline under the row")
        assertFalse(row.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_row() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.width(ROW)) {
                    PantrixTabs(VIEWS, selectedIndex = 0, onSelect = {}, colors = OWN, tagKey = "row")
                }
            }
        }
        assertEquals(OWN.selectedContent, inkOf("Overview"))
        assertEquals(OWN.unselectedContent, inkOf("Activity"))
        // A tab that cannot be selected says so in the theme's colour, whatever the row's own are.
        assertEquals(LIGHT_THEME.textDisabled, inkOf("Settings"))
        val row = drawnAs("Tabs_row")
        assertTrue(row.shows(OWN.indicator), "the line under the selected tab")
        assertTrue(row.shows(OWN.divider), "the hairline under the row")
        assertFalse(row.shows(LIGHT_THEME.primary.color) || row.shows(LIGHT_THEME.divider), "the theme's line")
    }

    /**
     * An unsaved tab draws a dot in its colour where its cross is, and the cross under a pointer: 2dp beside the
     * middle of that room the dot is filled, and the cross, whose strokes run on the diagonals, leaves the ground.
     */
    @Test
    fun an_unsaved_tab_draws_a_dot_where_its_cross_is_and_the_cross_under_a_pointer() = runComposeUiTest {
        lateinit var style: TabsStyle
        setContent {
            ColorPage {
                style = PantrixTheme.style(TabsStyle)
                Box(Modifier.width(ROW)) {
                    PantrixTabs(
                        listOf(TabItem("Draft", onClose = {}, unsaved = true, tagKey = "draft")),
                        selectedIndex = 0,
                        onSelect = {},
                        scrollable = true,
                        colors = OWN,
                        tagKey = "row"
                    )
                }
            }
        }
        val beside = {
            val tab = drawnAs("Tabs_row.Tab_draft")
            val fromEnd = (style.horizontalPadding + style.iconSize.onOwnScale / 2 + 2.dp).value * PIXELS_PER_DP
            tab[tab.width - fromEnd.toInt(), tab.height / 2]
        }
        assertEquals(OWN.selectedContent, beside(), "the dot")
        onNodeWithTag("Tabs_row.Tab_draft").performMouseInput { moveTo(center) }
        waitForIdle()
        assertNotEquals(OWN.selectedContent, beside(), "the cross under the pointer")
    }

    /** A row whose style gives its divider no width draws no hairline, and keeps the line under the selected tab. */
    @Test
    fun a_row_given_a_divider_of_no_width_draws_none() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.width(ROW)) {
                    PantrixTabs(
                        VIEWS,
                        selectedIndex = 0,
                        onSelect = {},
                        style = TabsStyle(dividerWidth = 0.dp),
                        colors = OWN,
                        tagKey = "row"
                    )
                }
            }
        }
        val row = drawnAs("Tabs_row")
        assertTrue(row.shows(OWN.indicator), "the line under the selected tab")
        assertFalse(row.shows(OWN.divider), "a hairline of no width")
    }

    @Test
    fun a_pill_is_filled_in_the_indicator_s_colour() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.width(ROW)) {
                    PantrixTabs(VIEWS, 0, onSelect = {}, style = PILLS, colors = OWN, tagKey = "pills")
                }
            }
        }
        val row = drawnAs("Tabs_pills")
        assertTrue(row.shows(OWN.indicator), "the pill behind the selected tab")
        assertFalse(row.shows(OWN.divider), "a hairline under a row of pills")
        assertEquals(OWN.selectedContent, inkOf("Overview"))
    }
}

private val OWN = TabsColors(
    selectedContent = OWN_PURPLE,
    unselectedContent = OWN_BROWN,
    indicator = OWN_ORANGE,
    divider = OWN_TEAL
)

private val CHANGES: List<(TabsColors) -> TabsColors> = listOf(
    { it.copy(selectedContent = OWN_PURPLE) },
    { it.copy(unselectedContent = OWN_BROWN) },
    { it.copy(indicator = OWN_ORANGE) },
    { it.copy(divider = OWN_TEAL) }
)

private val VIEWS = listOf(TabItem("Overview"), TabItem("Activity"), TabItem("Settings", enabled = false))
private val PILLS = TabsStyle(indicator = TabIndicator.Pill)
private val ROW = 200.dp

/** A hairline on the colour page, which has four pixels to a dp. */
private const val HAIRLINE_PX = 4

/** The colour page's pixels to a dp. */
private const val PIXELS_PER_DP = 4
