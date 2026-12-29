package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.shape.ShapeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A navigation rail's colours, as they are drawn. The rail takes a navigation bar's colours and works them out as
 * the bar does, which the bar's tests hold: here is where the rail draws them, the line along its end edge, and what
 * its header is drawn in.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NavigationRailColorsTest {
    /**
     * On the theme's own ground: the pill of the style's size and what is on it, the two labels' colours, an icon in
     * the header in an icon's own colour, and the theme's line along the end edge, from the top to the bottom. In
     * [TOLD_APART], where each of them is a colour no other role has.
     */
    @Test
    fun on_the_theme_s_ground_each_part_is_drawn_in_its_own_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Rail(colors = null) } }
        val theme = TOLD_APART
        val rail = drawnAs(RAIL)
        assertEquals(theme.surface, rail[2, 2], "the rail's fill")
        val current = drawnAs(CURRENT)
        val pill = assertNotNull(current.boundsOf(theme.primary.container), "no pill behind the current icon")
        assertTrue(pill.width in PILL_WIDTH_PX - 2..PILL_WIDTH_PX, "the pill is ${pill.width} pixels wide")
        assertEquals(PILL_HEIGHT_PX, pill.height, "the pill's height")
        val icon = assertNotNull(current.boundsOf(theme.primary.onContainer, within = pill), "no icon on the pill")
        assertTrue(icon.width in ICON_PX * 3 / 4..ICON_PX, "the icon is ${icon.width} pixels wide")
        assertEquals(theme.textPrimary, inkOf("Starred"), "the current destination's label")
        assertNull(drawnAs(OTHER).boundsOf(theme.primary.container), "a pill behind a destination the app is not at")
        assertEquals(theme.textSecondary, inkOf("Inbox"))
        assertTrue(rail.shows(theme.onSurface), "an icon in the header, in an icon's own colour")
        // The line is a hairline along the end edge, inside the rail's width and from its top to its bottom.
        val columns = (0 until rail.width).filter { x -> rail[x, 2] == theme.divider }
        assertEquals((rail.width - HAIRLINE_PX until rail.width).toList(), columns, "the columns the line covers")
        assertEquals(theme.divider, rail[rail.width - 1, rail.height - 1], "the line at the rail's foot")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_rail() = runComposeUiTest {
        setContent { ColorPage { Rail(colors = OWN) } }
        val rail = drawnAs(RAIL)
        assertEquals(OWN.container, rail[2, 2], "the rail's fill")
        val current = drawnAs(CURRENT)
        val pill = assertNotNull(current.boundsOf(OWN.selectedContainer), "no pill in its own colour")
        assertNotNull(current.boundsOf(OWN.selectedContent, within = pill), "no icon in its own colour on the pill")
        assertEquals(OWN.content, inkOf("Starred"), "the current destination's label, under its pill")
        assertEquals(OWN.content, inkOf("Inbox"), "a destination the app is not at")
        assertEquals(OWN.divider, rail[rail.width - 1, rail.height / 2], "the line along the end edge")
        assertEquals(OWN.container, rail[rail.width - HAIRLINE_PX - 1, rail.height / 2], "the fill beside the line")
        val theme = LIGHT_THEME
        assertFalse(rail.shows(theme.surface) || rail.shows(theme.divider), "the theme's fill or its line")
        assertFalse(rail.shows(theme.onSurface), "the header's icon in the theme's colour, on a fill")
    }

    /** A style that draws no line has none, and one that marks by colour alone draws no pill. */
    @Test
    fun a_style_says_whether_there_is_a_line_and_a_pill() = runComposeUiTest {
        val plain = NavigationRailStyle(divider = false, indicator = NavigationIndicator.None)
        setContent { ColorPage { Rail(colors = OWN, style = plain) } }
        val rail = drawnAs(RAIL)
        assertEquals(OWN.container, rail[rail.width - 1, rail.height / 2], "the fill at the end edge")
        assertFalse(rail.shows(OWN.divider), "a line where the style draws none")
        assertFalse(rail.shows(OWN.selectedContainer), "a pill where the style draws none")
        assertEquals(OWN.selectedTint, inkOf("Starred"), "the current destination, marked by its colour alone")
    }

    /**
     * A pill that holds the label goes round the icon and the label in the shape the style gives it, and both are
     * written in what reads on it. It is as large as the style says, and larger where the two need more.
     */
    @Test
    fun a_pill_that_holds_the_label_goes_round_the_two() = runComposeUiTest {
        var width by mutableStateOf(64.dp)
        setContent {
            val style = NavigationRailStyle(
                indicatorWidth = width,
                indicatorHeight = 52.dp,
                indicatorShape = ShapeRole.Medium,
                indicatorHoldsLabel = true
            )
            ColorPage(colors = TOLD_APART) { Rail(colors = null, style = style) }
        }
        val theme = TOLD_APART

        fun pill(): IntRect {
            waitForIdle()
            return assertNotNull(drawnAs(CURRENT).boundsOf(theme.primary.container), "no pill behind the destination")
        }
        val large = pill()
        assertTrue(large.width in 64 * PX - 2..64 * PX && large.height in 52 * PX - 2..52 * PX, "as given: $large")
        assertEquals(theme.primary.onContainer, inkOf("Starred"), "the label, on the pill")
        assertEquals(theme.textSecondary, inkOf("Inbox"), "a destination the app is not at")
        val corner = drawnAs(CURRENT)[large.left + 2 * PX, large.top + 3 * PX]
        assertEquals(theme.primary.container, corner, "a corner of the middle radius, and not a round end")
        width = 10.dp
        val around = pill()
        val area = onNodeWithTag(CURRENT).fetchSemanticsNode().boundsInRoot.topLeft
        val label = onNodeWithText("Starred", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.translate(-area)
        assertTrue(around.left <= label.left + 1 && around.right >= label.right - 1, "$around round $label")
        assertTrue(around.top < label.top && around.bottom >= label.bottom - 1, "$around round $label")
    }

    /** Where lines are written from the right the rail's end is its left edge, and the line is there. */
    @Test
    fun right_to_left_the_line_is_along_the_left_edge() = runComposeUiTest {
        setContent {
            ColorPage {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Rail(colors = OWN) }
            }
        }
        val rail = drawnAs(RAIL)
        val columns = (0 until rail.width).filter { x -> rail[x, rail.height / 2] == OWN.divider }
        assertEquals((0 until HAIRLINE_PX).toList(), columns, "the columns the line covers")
    }

    /**
     * On a fill the theme's line would not read: the line along the end is a share of what is written there, drawn
     * over the fill, and the destinations and the header's icon are written in what the theme pairs with the fill.
     */
    @Test
    fun on_a_fill_the_line_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent { ColorPage(colors = TOLD_APART) { Rail(colors = NavigationColors(container = primary.color)) } }
        val rail = drawnAs(RAIL)
        val line = primary.onColor.asALine().compositeOver(primary.color)
        assertClose(line, rail[rail.width - 1, rail.height / 2], "the line along the end edge, on the brand's fill")
        assertClose(line, rail[rail.width - HAIRLINE_PX, rail.height / 2], "the line's first column")
        assertEquals(primary.color, rail[rail.width - HAIRLINE_PX - 1, rail.height / 2], "the fill beside the line")
        assertFalse(rail.shows(TOLD_APART.divider), "the theme's line on a fill")
        assertEquals(primary.onColor, inkOf("Inbox"), "a destination the app is not at, on the brand's fill")
        assertFalse(rail.shows(TOLD_APART.onSurface), "the header's icon in an icon's own colour, on a fill")
    }
}

/** A rail of two destinations under an icon, in a room as tall as the colour page has: the current one and another. */
@Composable
private fun Rail(
    colors: NavigationColors?,
    style: NavigationRailStyle? = null
) {
    Box(Modifier.height(RAIL_HEIGHT)) {
        PantrixNavigationRail(
            items = DESTINATIONS,
            selected = "starred",
            onSelect = {},
            style = style,
            colors = colors,
            header = { PantrixIcon(imageVector = PantrixIcons.Menu, contentDescription = null) },
            tagKey = "main"
        )
    }
}

private val DESTINATIONS = listOf(
    NavigationItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    NavigationItem(key = "inbox", label = "Inbox", icon = PantrixIcons.Inbox)
)

/** A colour for each part of a rail, every one unlike the others and unlike the theme's. */
private val OWN = NavigationColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    selectedContainer = OWN_TEAL,
    selectedContent = OWN_ORANGE,
    selectedTint = OWN_PINK,
    divider = OWN_BROWN
)

private const val RAIL = "NavigationRail_main"
private const val CURRENT = "$RAIL.Item_starred"
private const val OTHER = "$RAIL.Item_inbox"

/** A header and two destinations with the room around them, inside the colour page's window. */
private val RAIL_HEIGHT = 170.dp

/** The preset's pill, its icon and a hairline on the colour page, which has four pixels to a dp. */
private const val PILL_WIDTH_PX = 224
private const val PILL_HEIGHT_PX = 112
private const val ICON_PX = 80
private const val HAIRLINE_PX = 4

/** The colour page's pixels to a dp. */
private const val PX = 4
