package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.components.overlay.sheet.orTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A sheet's own colours. One that is set is what that part is drawn in, and one that is left out stays the theme's:
 * the surface, the primary text's colour for the title, a faint handle, an icon's colour for the close button and the
 * theme's scrim.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SheetColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: SheetColors
        lateinit var changed: List<SheetColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SheetColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(SheetColors()).orTheme() }
            }
        }
        untilShown()
        val theme = SheetColors(
            container = TOLD_APART.surface,
            // A text's own colour on the theme's surface, and an icon's own for the close button.
            title = TOLD_APART.textPrimary,
            handle = TOLD_APART.textSecondary.copy(alpha = HANDLE_ALPHA),
            closeIcon = TOLD_APART.onSurface,
            scrim = TOLD_APART.scrim,
            closeContainer = Color.Transparent,
            closeBorder = TOLD_APART.border
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    /**
     * What it holds is written in no colour of its own on the theme's grounds, in the role's pair on a role's fill, and
     * as the title is on a fill no role has, unless it is given one.
     */
    @Test
    fun what_it_holds_is_written_as_its_fill_asks() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            SheetColors(container = TOLD_APART.background) to Color.Unspecified,
            SheetColors(container = primary.color) to primary.onColor,
            SheetColors(container = OWN_PURPLE, title = OWN_AMBER) to OWN_AMBER,
            SheetColors(container = OWN_PURPLE, content = OWN_TEAL) to OWN_TEAL
        )
        lateinit var written: List<Color>
        setContent { TestTheme(colors = TOLD_APART) { written = given.map { (own) -> own.orTheme().content } } }
        assertEquals(given.map { it.second }, written)
    }

    /**
     * A fill that is one of the theme's role colours brings the colour the theme pairs with it for all that is drawn
     * on it: the theme's text colours would not read there. The handle stays faint.
     */
    @Test
    fun a_fill_that_is_a_role_s_takes_the_content_paired_with_it() = runComposeUiTest {
        lateinit var onRole: SheetColors
        lateinit var onRoleWithItsOwnTitle: SheetColors
        setContent {
            TestTheme {
                onRole = SheetColors(container = LIGHT_THEME.primary.color).orTheme()
                onRoleWithItsOwnTitle =
                    SheetColors(container = LIGHT_THEME.danger.container, title = OWN_AMBER).orTheme()
            }
        }
        untilShown()
        val onPrimary = LIGHT_THEME.primary.onColor
        assertEquals(
            listOf(onPrimary, onPrimary.copy(alpha = HANDLE_ALPHA), onPrimary),
            listOf(onRole.title, onRole.handle, onRole.closeIcon)
        )
        val onDanger = LIGHT_THEME.danger.onContainer
        assertEquals(
            listOf(OWN_AMBER, onDanger.copy(alpha = HANDLE_ALPHA), onDanger),
            listOf(onRoleWithItsOwnTitle.title, onRoleWithItsOwnTitle.handle, onRoleWithItsOwnTitle.closeIcon)
        )
    }

    @Test
    fun every_part_of_a_sheet_along_the_bottom_edge_is_drawn_in_its_own_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredSheet(OWN, SheetEdge.Bottom) } }
        untilShown()
        assertEquals(OWN_AMBER, inkOf(TITLE))
        val drawn = drawnAs(SHEET)
        assertTrue(drawn.shows(OWN_PURPLE), "the sheet's fill")
        assertTrue(drawn.shows(OWN_TEAL), "the handle")
        assertTrue(!drawn.shows(LIGHT_THEME.surface), "the theme's surface is nowhere")
        // The window's corner is nothing but scrim.
        assertEquals(OWN_BROWN, onNode(isDialog()).captureToImage().toPixelMap()[1, 1])
    }

    @Test
    fun the_close_button_of_a_side_sheet_is_drawn_in_its_own_colour() = runComposeUiTest {
        setContent { ColorPage { ColouredSheet(OWN, SheetEdge.End) } }
        untilShown()
        val drawn = drawnAs(SHEET)
        assertTrue(drawn.shows(OWN_ORANGE), "the close icon")
        assertTrue(drawn.shows(OWN_PURPLE), "the sheet's fill")
        // A side sheet has no handle.
        assertTrue(!drawn.shows(OWN_TEAL), "a handle on a side sheet")
    }

    /**
     * With a shape for its button the cross of a side sheet stands in an outlined button, in the sheet's own colours.
     * The button ends as far from the sheet's side as the title starts from the other.
     */
    @Test
    fun the_cross_of_a_side_sheet_stands_in_a_button_of_its_own_colours() = runComposeUiTest {
        val style = SheetStyle(horizontalPadding = 20.dp, closeButtonShape = ShapeRole.Medium, sideWidth = 240.dp)
        var colors by mutableStateOf(OWN.copy(closeContainer = OWN_PINK, closeBorder = OWN_TEAL))
        setContent { ColorPage(colors = TOLD_APART) { ColouredSheet(colors, SheetEdge.End, style) } }
        untilShown()
        val drawn = drawnAs(SHEET)
        val edge = assertNotNull(drawn.boundsOf(OWN_TEAL), "the button's edge")
        assertNotNull(drawn.boundsOf(OWN_PINK, within = edge), "the button's fill")
        assertNotNull(drawn.boundsOf(OWN_ORANGE, within = edge), "the cross in it")
        val sheet = onNodeWithTag(SHEET).fetchSemanticsNode()
        val title = onNodeWithText(TITLE, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val sides = with(sheet.layoutInfo.density) { 20.dp.roundToPx() }
        assertEquals(sides, (title.left - sheet.boundsInRoot.left).roundToInt(), "the title from the sheet's start")
        assertTrue(abs(sheet.size.width - edge.right - sides) <= 1, "the button from its end: $edge, ${sheet.size}")
        // Left out, the button has no fill, and its edge is the theme's.
        colors = OWN
        waitForIdle()
        val plain = drawnAs(SHEET)
        assertTrue(plain.shows(TOLD_APART.border) && plain.shows(OWN_ORANGE), "the theme's edge round the cross")
        assertTrue(!plain.shows(OWN_PINK), "a fill nobody gave")
    }

    /** What a caller puts in the sheet takes the colour that reads on a role's fill, as it does on a surface. */
    @Test
    fun the_content_of_a_sheet_filled_with_a_role_s_colour_reads_on_it() = runComposeUiTest {
        val colors = SheetColors(container = LIGHT_THEME.primary.color)
        setContent { ColorPage { ColouredSheet(colors, SheetEdge.Bottom) { PantrixText(text = "Report.pdf") } } }
        untilShown()
        assertEquals(LIGHT_THEME.primary.onColor, inkOf("Report.pdf"))
    }

    /**
     * Left to the theme, the sheet is the theme's surface, and the app behind it is dimmed by the theme's scrim: black
     * at its own alpha over whatever is there. The sheet's window draws the scrim, and the app's window under it shows
     * through: the window holds the scrim as it is, its alpha and all.
     */
    @Test
    fun the_theme_s_scrim_dims_the_app_behind_the_sheet() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.fillMaxSize().background(COLOR_PAGE))
                ColouredSheet(colors = null, edge = SheetEdge.Bottom)
            }
        }
        untilShown()
        assertTrue(drawnAs(SHEET).shows(LIGHT_THEME.surface), "the sheet's fill")
        val window = onNode(isDialog()).captureToImage().toPixelMap()
        assertClose(LIGHT_THEME.scrim, window[1, 1], where = "the scrim over the page")
    }
}

/** A sheet with a title and one line of content, in [colors], along [edge]. */
@Composable
private fun ColouredSheet(
    colors: SheetColors?,
    edge: SheetEdge,
    style: SheetStyle? = null,
    content: @Composable () -> Unit = {}
) {
    PantrixSheet(
        visible = true,
        onDismissRequest = {},
        title = TITLE,
        edge = edge,
        style = style,
        colors = colors,
        tagKey = "sort"
    ) {
        content()
    }
}

/**
 * Every colour a sheet takes, each one no theme has, and the handle and the scrim with no alpha, so that their pixels
 * are their own.
 */
private val OWN = SheetColors(
    container = OWN_PURPLE,
    title = OWN_AMBER,
    handle = OWN_TEAL,
    closeIcon = OWN_ORANGE,
    scrim = OWN_BROWN
)

/** One colour set at a time, each to a colour of the tests' own. */
private val CHANGES: List<(SheetColors) -> SheetColors> = listOf(
    // On a fill no role has, what it holds is written as its title is.
    { it.copy(container = OWN_PURPLE, content = TOLD_APART.textPrimary) },
    { it.copy(title = OWN_AMBER) },
    { it.copy(handle = OWN_TEAL) },
    { it.copy(closeIcon = OWN_ORANGE) },
    { it.copy(scrim = OWN_BROWN) },
    { it.copy(closeContainer = OWN_PINK) },
    { it.copy(closeBorder = OWN_TEAL) },
    { it.copy(content = OWN_AMBER) }
)

private const val TITLE = "Sort by"
private const val SHEET = "Sheet_sort"

/** How faint the handle is on what it stands on. */
private const val HANDLE_ALPHA = 0.4f
