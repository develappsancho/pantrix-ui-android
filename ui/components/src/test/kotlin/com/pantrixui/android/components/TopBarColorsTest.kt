package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.topbar.PantrixBackButton
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.container.topbar.TopBarColors
import com.pantrixui.android.components.container.topbar.TopBarPaint
import com.pantrixui.android.components.container.topbar.orTheme
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A top bar's colours. One that is set is drawn on its part of the bar and what follows from it follows, one that is
 * left out stays the theme's, and what the bar holds is given a colour only where its own would not read.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TopBarColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the second text's, an icon's, the surface's and the divider's are each
     * a colour no other role has. The light theme gives some of them another role's colour, and a bar that took that
     * role would be the same bar there.
     */
    @Test
    fun a_bar_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: TopBarPaint
        lateinit var empty: TopBarPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: TopBarColors? = null
                none = nothing.orTheme()
                empty = TopBarColors().orTheme()
            }
        }
        assertEquals(THEME, none)
        assertEquals(THEME, empty)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_what_follows_from_it_follows() = runComposeUiTest {
        val given = listOf(
            TopBarColors(container = OWN_PURPLE),
            TopBarColors(content = OWN_AMBER),
            TopBarColors(divider = OWN_BROWN)
        )
        lateinit var painted: List<TopBarPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val text = TOLD_APART.textPrimary
        val expected = listOf(
            // A fill no role has: the title keeps a text's colour, and the subtitle, the slots and the line are told
            // by it.
            THEME.onAFill(OWN_PURPLE, content = text),
            // A colour for what the bar holds, on the theme's own ground: all of the bar is written in the one, and
            // the line is the theme's still.
            THEME.written(OWN_AMBER),
            THEME.copy(divider = OWN_BROWN)
        )
        assertEquals(expected, painted)
        assertEquals(given.size + 1, (painted + THEME).toSet().size, "every change shows")
    }

    /**
     * A fill that is a role's brings what the role pairs with it, and what is given goes before the pair: a colour
     * for what the bar holds, and a line. The theme's own grounds, given, are grounds still, with the theme's line.
     */
    @Test
    fun a_fill_that_is_a_role_s_brings_its_pair_and_a_ground_stays_a_ground() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            TopBarColors(container = primary.color),
            TopBarColors(container = primary.color, content = OWN_AMBER),
            TopBarColors(container = primary.container),
            TopBarColors(container = primary.color, divider = OWN_BROWN),
            TopBarColors(container = TOLD_APART.surface),
            TopBarColors(container = TOLD_APART.background),
            TopBarColors(container = TOLD_APART.background, content = OWN_PINK)
        )
        lateinit var painted: List<TopBarPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val soft = primary.onContainer
        val expected = listOf(
            THEME.onAFill(primary.color, content = primary.onColor),
            THEME.onAFill(primary.color, content = OWN_AMBER),
            THEME.onAFill(primary.container, content = soft),
            THEME.onAFill(primary.color, content = primary.onColor).copy(divider = OWN_BROWN),
            THEME,
            THEME.copy(container = TOLD_APART.background),
            THEME.written(OWN_PINK).copy(container = TOLD_APART.background)
        )
        assertEquals(expected, painted)
        assertTrue(TOLD_APART.background != TOLD_APART.surface, "the two grounds are one colour: one is not told")
    }

    /** On the theme's own ground each part has its own colour: a title, a second line, an icon, a text beside. */
    @Test
    fun on_the_theme_s_ground_each_part_is_drawn_in_its_own_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Inbox(colors = null) } }
        val theme = TOLD_APART
        val bar = drawnAs(BAR)
        assertEquals(theme.surface, bar[2, 2], "the bar's fill")
        assertEquals(theme.textPrimary, inkOf(TITLE))
        assertEquals(theme.textSecondary, inkOf(SUBTITLE))
        assertEquals(theme.textPrimary, inkOf(ACTION), "a text among the actions")
        assertTrue(drawnAs(NAVIGATION).shows(theme.onSurface), "an icon before the title, in an icon's own colour")
        assertFalse(drawnAs(NAVIGATION).shows(theme.textPrimary), "an icon before the title, in a text's colour")
        assertEquals(theme.divider, bar[bar.width / 2, bar.height - 1], "the line along the bottom edge")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_bar() = runComposeUiTest {
        setContent { ColorPage { Inbox(colors = OWN, insets = PaddingValues(top = INSET, start = INSET)) } }
        val bar = drawnAs(BAR)
        assertEquals(OWN.container, bar[2, 2], "the fill, behind the room the bar keeps clear")
        assertEquals(OWN.container, bar[bar.width - 2, bar.height / 2], "the fill at the bar's end")
        assertEquals(OWN.content, inkOf(TITLE))
        assertEquals(OWN.content, inkOf(SUBTITLE))
        assertEquals(OWN.content, inkOf(ACTION), "a text among the actions")
        assertTrue(drawnAs(NAVIGATION).shows(OWN.content), "an icon before the title")
        assertEquals(OWN.divider, bar[bar.width / 2, bar.height - 1], "the line along the bottom edge")
        // The line runs behind the room the bar keeps clear too, from one edge to the other.
        assertEquals(0 until bar.width, bar.columnsOf(OWN.divider, y = bar.height - 1), "the line's run")
        val theme = LIGHT_THEME
        assertFalse(bar.shows(theme.surface) || bar.shows(theme.divider), "the theme's fill or its line")
        assertFalse(bar.shows(theme.textPrimary) || bar.shows(theme.onSurface), "a text or an icon in the theme's")
    }

    /**
     * A type that has a colour of its own keeps it; one that has none takes the bar's, as a line given no type does.
     */
    @Test
    fun a_type_with_a_colour_of_its_own_keeps_it_and_one_without_takes_the_bar_s() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val type = PantrixTheme.typography
                PantrixTopBar(
                    title = TITLE,
                    subtitle = SUBTITLE,
                    titleStyle = type.callout.copy(color = OWN_PINK),
                    subtitleStyle = type.caption
                )
                PantrixTopBar(
                    title = "Other",
                    subtitle = "Second",
                    titleStyle = type.callout,
                    subtitleStyle = type.caption.copy(color = OWN_TEAL),
                    colors = TopBarColors(content = OWN_AMBER)
                )
            }
        }
        assertEquals(OWN_PINK to TOLD_APART.textSecondary, inkOf(TITLE) to inkOf(SUBTITLE), "on the theme's ground")
        assertEquals(OWN_AMBER to OWN_TEAL, inkOf("Other") to inkOf("Second"), "in a bar with a colour of its own")
    }

    /**
     * On a fill the theme's line would not read: the line under a scrolled bar is a share of what is written there,
     * drawn over the fill, and a hairline as on a ground.
     */
    @Test
    fun on_a_fill_the_line_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent { ColorPage(colors = TOLD_APART) { Inbox(colors = TopBarColors(container = primary.color)) } }
        val bar = drawnAs(BAR)
        val line = primary.onColor.asALine().compositeOver(primary.color)
        val middle = bar.width / 2
        assertClose(line, bar[middle, bar.height - 1], "the line along the bottom edge, on the brand's fill")
        assertClose(line, bar[middle, bar.height - HAIRLINE_PX], "the line's first row")
        assertEquals(primary.color, bar[middle, bar.height - HAIRLINE_PX - 1], "the fill over the line")
        assertFalse(bar.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    /**
     * The line is a hairline along the bottom edge, inside the bar's height: the bar is no taller for it, and what
     * is under the bar does not move as it comes and goes.
     */
    @Test
    fun the_line_under_a_scrolled_bar_is_a_hairline_inside_the_bar_s_height() = runComposeUiTest {
        var scrolled by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixTopBar(title = TITLE, scrolled = scrolled, tagKey = KEY) }
        }
        val line = TOLD_APART.divider
        val resting = drawnAs(BAR)
        assertFalse(resting.shows(line), "a line under a bar that nothing is scrolled under")
        scrolled = true
        waitForIdle()
        val over = drawnAs(BAR)
        assertEquals(resting.width to resting.height, over.width to over.height, "the bar's size with its line")
        val rows = (0 until over.height).filter { y -> over[over.width / 2, y] == line }
        assertEquals((over.height - HAIRLINE_PX until over.height).toList(), rows, "the rows the line covers")
        assertEquals(0 until over.width, over.columnsOf(line, y = over.height - HAIRLINE_PX), "the line's run")
        scrolled = false
        waitForIdle()
        assertFalse(drawnAs(BAR).shows(line), "the line once the content is back at its top")
    }

    /**
     * What stands before and after the title is given no colour on the theme's own ground, where a text and an icon
     * have their own, whatever is around the bar; on a fill, and where the caller gave one, the bar's colour.
     */
    @Test
    fun the_slots_are_given_the_bar_s_colour_on_a_fill_and_none_on_a_ground() = runComposeUiTest {
        val given = mutableMapOf<String, Color>()
        val bars = mapOf(
            "ground" to null,
            "filled" to TopBarColors(container = TOLD_APART.primary.color),
            "written" to TopBarColors(content = OWN_AMBER)
        )
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_PINK) {
                    Column {
                        bars.forEach { (name, colors) ->
                            PantrixTopBar(
                                title = TITLE,
                                navigationIcon = { given["$name navigation"] = LocalPantrixContentColor.current },
                                actions = { given["$name actions"] = LocalPantrixContentColor.current },
                                colors = colors
                            )
                        }
                    }
                }
            }
        }
        val onPrimary = TOLD_APART.primary.onColor
        val expected = mapOf(
            "ground navigation" to Color.Unspecified,
            "ground actions" to Color.Unspecified,
            "filled navigation" to onPrimary,
            "filled actions" to onPrimary,
            "written navigation" to OWN_AMBER,
            "written actions" to OWN_AMBER
        )
        assertEquals(expected, given)
    }

    /**
     * A back button is an icon button, and on a ground it is drawn as one: in the brand's colour. On a fill, and in a
     * bar that was given a colour for what it holds, it is drawn in that colour, on no fill of its own.
     */
    @Test
    fun a_back_button_is_the_brand_s_colour_on_a_ground_and_the_colour_around_it_elsewhere() = runComposeUiTest {
        val primary = TOLD_APART.primary
        var colors by mutableStateOf<TopBarColors?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixTopBar(
                    title = TITLE,
                    navigationIcon = { PantrixBackButton(onClick = {}, tagKey = "back") },
                    colors = colors
                )
                PantrixBackButton(onClick = {}, tagKey = "alone")
                ProvidePantrixContentColor(OWN_TEAL) { PantrixBackButton(onClick = {}, tagKey = "around") }
            }
        }
        assertTrue(drawnAs("IconButton_alone").shows(primary.color), "a back button by itself")
        val ground = drawnAs(BACK)
        assertTrue(ground.shows(primary.color), "a back button in a bar on the theme's ground")
        assertFalse(ground.shows(TOLD_APART.onSurface), "a back button in an icon's own colour")
        val around = drawnAs("IconButton_around")
        assertTrue(around.shows(OWN_TEAL), "a back button where a colour is around it")
        assertFalse(around.shows(primary.color), "the brand's colour where another is around the button")
        assertEquals(COLOR_PAGE, around[around.width / 2, around.height / 8], "the page, over the arrow")

        colors = TopBarColors(container = primary.color)
        waitForIdle()
        val filled = drawnAs(BACK)
        assertTrue(filled.shows(primary.onColor), "a back button on the brand's fill")
        assertEquals(primary.color, filled[filled.width / 2, filled.height / 8], "the bar's fill, over the arrow")

        colors = TopBarColors(content = OWN_AMBER)
        waitForIdle()
        val written = drawnAs(BACK)
        assertTrue(written.shows(OWN_AMBER), "a back button in a bar that was given a colour")
        assertFalse(written.shows(primary.color), "the brand's colour in a bar that was given another")
    }
}

/** A bar with every part there is to colour: an icon before the title, two lines, a text after, and its line. */
@Composable
private fun Inbox(
    colors: TopBarColors?,
    insets: PaddingValues = PaddingValues()
) {
    PantrixTopBar(
        title = TITLE,
        subtitle = SUBTITLE,
        navigationIcon = {
            Box(modifier = Modifier.testTag(NAVIGATION)) {
                PantrixIcon(imageVector = PantrixIcons.Menu, contentDescription = null)
            }
        },
        actions = { PantrixText(text = ACTION) },
        scrolled = true,
        colors = colors,
        insets = insets,
        tagKey = KEY
    )
}

/** [this] with all the bar holds written in [content]: on a fill, and where the caller gave a colour. */
private fun TopBarPaint.written(content: Color): TopBarPaint =
    copy(title = content, subtitle = content, slots = content)

/** [this] on [fill], which is no ground of the theme's: all of it written in [content], its line a share of that. */
private fun TopBarPaint.onAFill(
    fill: Color,
    content: Color
): TopBarPaint = written(content).copy(container = fill, divider = content.asALine())

/** What a bar given no colours is drawn in, in [TOLD_APART]. */
private val THEME = TopBarPaint(
    container = TOLD_APART.surface,
    title = TOLD_APART.textPrimary,
    subtitle = TOLD_APART.textSecondary,
    slots = Color.Unspecified,
    divider = TOLD_APART.divider
)

private val OWN = TopBarColors(container = OWN_PURPLE, content = OWN_AMBER, divider = OWN_TEAL)

private const val KEY = "inbox"
private const val BAR = "TopBar_inbox"
private const val BACK = "IconButton_back"
private const val NAVIGATION = "navigation"
private const val TITLE = "Inbox"
private const val SUBTITLE = "3 unread"
private const val ACTION = "Edit"

/** A hairline on the colour page, which has four pixels to a dp. */
private const val HAIRLINE_PX = 4
private val INSET = 12.dp
