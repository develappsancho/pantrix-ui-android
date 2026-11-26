package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.jsonview.JsonKind
import com.pantrixui.android.components.data.jsonview.JsonLine
import com.pantrixui.android.components.data.jsonview.JsonLineKind
import com.pantrixui.android.components.data.jsonview.JsonViewColors
import com.pantrixui.android.components.data.jsonview.JsonViewPaint
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.components.data.jsonview.orTheme
import com.pantrixui.android.components.data.jsonview.written
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a JSON view is painted with: the theme's colours where it is given none, each kind of value in a colour of its
 * own on the theme's grounds and the whole document in the one colour that reads on a fill, and each colour on the
 * part it is for.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every colour of the view: its values, its lines, its guides, its marks and its button.
class JsonViewColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the second text's and the divider's are each a colour no other role
     * has: a name is a text, the punctuation the second text, and each kind of value one of the roles. The guides are
     * the edge's colour, and no other two parts share one.
     */
    @Test
    fun a_view_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: JsonViewPaint
        lateinit var empty: JsonViewPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: JsonViewColors? = null
                none = nothing.orTheme()
                empty = JsonViewColors().orTheme()
            }
        }
        assertEquals(THEME, none)
        assertEquals(THEME, empty)
        assertEquals(THEME.border, THEME.guide)
        assertEquals(PARTS, THEME.parts().toSet().size, "two parts of the theme's paint are one colour")
    }

    @Test
    fun a_colour_that_is_set_is_used_and_the_rest_stay_the_theme_s() = runComposeUiTest {
        val given = listOf(
            JsonViewColors(key = OWN_PURPLE),
            JsonViewColors(string = OWN_TEAL),
            JsonViewColors(number = OWN_ORANGE),
            JsonViewColors(literal = OWN_PINK),
            JsonViewColors(punctuation = OWN_AMBER),
            JsonViewColors(border = OWN_BROWN),
            JsonViewColors(guide = OWN_PINK),
            JsonViewColors(selectedContainer = OWN_TEAL),
            JsonViewColors(selectedContent = OWN_PINK)
        )
        lateinit var painted: List<JsonViewPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            THEME.copy(key = OWN_PURPLE),
            THEME.copy(string = OWN_TEAL),
            THEME.copy(number = OWN_ORANGE),
            THEME.copy(literal = OWN_PINK),
            THEME.copy(punctuation = OWN_AMBER),
            // An edge of its own colour leaves the guides the theme's: they are not the edge.
            THEME.copy(border = OWN_BROWN),
            THEME.copy(guide = OWN_PINK),
            // A fill no role has brings no pair: what is written on it stays the theme's.
            THEME.copy(selectedContainer = OWN_TEAL),
            THEME.copy(selectedContent = OWN_PINK)
        )
        assertEquals(expected, painted)
    }

    /**
     * What is laid behind the letters a search found brings what is written on it: a role's fill the role's own
     * pair, and a colour no role has nothing, so that the letters keep the colour they have.
     */
    @Test
    fun a_mark_s_colour_brings_what_the_theme_writes_on_it() = runComposeUiTest {
        val success = TOLD_APART.success
        val primary = TOLD_APART.primary
        val given = listOf(
            JsonViewColors(match = OWN_TEAL),
            JsonViewColors(match = success.container),
            JsonViewColors(match = primary.color),
            JsonViewColors(match = TOLD_APART.surface)
        )
        lateinit var painted: List<JsonViewPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            THEME.copy(match = OWN_TEAL, onMatch = Color.Unspecified),
            THEME.copy(match = success.container, onMatch = success.onContainer),
            THEME.copy(match = primary.color, onMatch = primary.onColor),
            THEME.copy(match = TOLD_APART.surface, onMatch = Color.Unspecified)
        )
        assertEquals(expected, painted)
        assertTrue(success.onContainer != THEME.onMatch, "the two pairs are one colour: one is not told")
    }

    /**
     * On a fill the theme's colours for the kinds of value are not known to read. A fill that is a role's writes the
     * whole document in what the role pairs with it; one no role has writes it in the theme's text colour. The
     * theme's own grounds, given, are grounds still.
     */
    @Test
    fun a_fill_writes_the_document_in_the_one_colour_that_reads_on_it() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val success = TOLD_APART.success
        val given = listOf(
            JsonViewColors(container = primary.color),
            JsonViewColors(container = success.container),
            JsonViewColors(container = OWN_BROWN),
            JsonViewColors(container = TOLD_APART.surface),
            JsonViewColors(container = TOLD_APART.background)
        )
        lateinit var painted: List<JsonViewPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            THEME.written(primary.onColor).copy(container = primary.color),
            THEME.written(success.onContainer).copy(container = success.container),
            THEME.written(TOLD_APART.textPrimary).copy(container = OWN_BROWN),
            THEME,
            THEME.copy(container = TOLD_APART.background)
        )
        assertEquals(expected, painted)
        assertTrue(TOLD_APART.background != TOLD_APART.surface, "the two grounds are one colour: one is not told")
        assertTrue(primary.onColor != success.onContainer, "the two pairs are one colour: one is not told")
    }

    /** What the caller gives goes before what the fill says, one colour at a time. */
    @Test
    fun on_a_fill_a_colour_that_is_given_is_still_used() = runComposeUiTest {
        val fill = TOLD_APART.success.container
        val written = THEME.written(TOLD_APART.success.onContainer).copy(container = fill)
        val given = listOf(
            JsonViewColors(container = fill, key = OWN_PURPLE),
            JsonViewColors(container = fill, string = OWN_TEAL),
            JsonViewColors(container = fill, number = OWN_ORANGE),
            JsonViewColors(container = fill, literal = OWN_PINK),
            JsonViewColors(container = fill, punctuation = OWN_AMBER),
            JsonViewColors(container = fill, border = OWN_BROWN),
            JsonViewColors(container = fill, guide = OWN_PINK),
            JsonViewColors(container = fill, match = OWN_TEAL)
        )
        lateinit var painted: List<JsonViewPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            written.copy(key = OWN_PURPLE),
            written.copy(string = OWN_TEAL),
            written.copy(number = OWN_ORANGE),
            written.copy(literal = OWN_PINK),
            written.copy(punctuation = OWN_AMBER),
            written.copy(border = OWN_BROWN),
            written.copy(guide = OWN_PINK),
            written.copy(match = OWN_TEAL)
        )
        assertEquals(expected, painted)
    }

    /**
     * A view with a transparent fill stands on what is behind it. On a fill that gives what stands on it a colour, it
     * is written in that colour; on a ground it keeps the theme's colours. A view with its own fill covers what is
     * behind it, and is the theme's wherever it stands.
     */
    @Test
    fun without_a_fill_of_its_own_a_view_is_written_as_what_stands_around_it_is() = runComposeUiTest {
        val bare = JsonViewColors(container = Color.Transparent)
        lateinit var onAGround: JsonViewPaint
        lateinit var onAFill: JsonViewPaint
        lateinit var covered: JsonViewPaint
        lateinit var told: JsonViewPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                onAGround = bare.orTheme()
                ProvidePantrixContentColor(OWN_PINK) {
                    val nothing: JsonViewColors? = null
                    onAFill = bare.orTheme()
                    covered = nothing.orTheme()
                    told = bare.copy(key = OWN_AMBER).orTheme()
                }
            }
        }
        assertEquals(THEME.copy(container = Color.Transparent), onAGround)
        val around = THEME.written(OWN_PINK).copy(container = Color.Transparent)
        assertEquals(around, onAFill)
        assertEquals(THEME, covered)
        assertEquals(around.copy(key = OWN_AMBER), told)
    }

    /** A name, each kind of value and what is left of a line, each in the colour the paint has for it. */
    @Test
    fun a_line_is_written_with_each_part_in_its_own_colour() {
        val paint = OWN.asPaint()

        fun leaf(
            name: String?,
            value: String,
            kind: JsonKind?
        ) = JsonLine(1, 0, JsonLineKind.Leaf, name, value, scalar = kind, comma = true).written(paint)
        val string = leaf("\"s\"", "\"x\"", JsonKind.String)
        assertEquals("\"s\": \"x\",", string.text)
        assertEquals(listOf("\"s\"" to OWN_PURPLE, "\"x\"" to OWN_TEAL), string.inks())
        val number = leaf("\"n\"", "-1.5e3", JsonKind.Number)
        assertEquals(listOf("\"n\"" to OWN_PURPLE, "-1.5e3" to OWN_ORANGE), number.inks())
        assertEquals(listOf("\"b\"" to OWN_PURPLE, "null" to OWN_PINK), leaf("\"b\"", "null", JsonKind.Literal).inks())
        // An item of an array has no name, and brackets are written in what the text is given: the punctuation's.
        assertEquals(listOf("true" to OWN_PINK), leaf(null, "true", JsonKind.Literal).inks())
        assertEquals(listOf("\"e\"" to OWN_PURPLE), leaf("\"e\"", "{}", null).inks())
        assertEquals("\"e\": {},", leaf("\"e\"", "{}", null).text)
        assertEquals(emptyList(), string.marks(), "a line that is searched for nothing")
    }

    /** A folded line: its brackets around an ellipsis, the comma, and after them how many things it holds. */
    @Test
    fun a_folded_line_is_written_with_how_many_things_it_holds_after_it() {
        val paint = OWN.asPaint()
        val folded = JsonLine(4, 1, JsonLineKind.Folded, "\"tags\"", "[ … ]", count = 12, comma = true)
        assertEquals("\"tags\": [ … ],  (12)", folded.written(paint).text)
        assertEquals(listOf("\"tags\"" to OWN_PURPLE), folded.written(paint).inks())
        val last = folded.copy(name = null, value = "{ … }", count = 1, comma = false)
        assertEquals("{ … }  (1)", last.written(paint).text)
        assertEquals(emptyList(), last.written(paint).inks())
        val open = folded.copy(kind = JsonLineKind.Open, value = "[", count = 0, comma = false)
        assertEquals("\"tags\": [", open.written(paint).text)
        val close = folded.copy(kind = JsonLineKind.Close, name = null, value = "]", count = 0)
        assertEquals("],", close.written(paint).text)
    }

    /**
     * What a search looks for is marked each time a name or a value has it, in capitals or in small letters: laid on
     * the paint's mark and written in what goes on it. The colours of the name and the value stay under the marks.
     */
    @Test
    fun what_a_search_looks_for_is_marked_wherever_a_line_has_it() {
        val paint = OWN.asPaint()
        val line = JsonLine(1, 0, JsonLineKind.Leaf, "\"name\"", "\"Anna\"", scalar = JsonKind.String, comma = true)
        val found = line.written(paint, "NA")
        assertEquals("\"name\": \"Anna\",", found.text)
        assertEquals(listOf(Mark("na", 1), Mark("na", 11)), found.marks())
        assertEquals(listOf("\"name\"" to OWN_PURPLE, "\"Anna\"" to OWN_TEAL), found.inks())
        found.spanStyles.filter { it.item.background.isSpecified }.forEach { mark ->
            assertEquals(OWN_MARK to OWN_ON_MARK, mark.item.background to mark.item.color)
        }
        // One after another, and never one inside another: "aaa" has "aa" once.
        val twice = line.copy(name = null, value = "\"aaaa a\"").written(paint, "aa")
        assertEquals(listOf(Mark("aa", 1), Mark("aa", 3)), twice.marks())
        assertEquals(listOf(Mark("a", 2), Mark("A", 9), Mark("a", 12)), line.written(paint, "a").marks())
        assertEquals(emptyList(), line.written(paint, "").marks())
        val spaced = line.copy(value = "\"Ada Lovelace\"")
        assertEquals(emptyList(), spaced.written(paint, " ").marks(), "a search of nothing but a space")
        assertEquals(listOf(Mark("a L", 11)), spaced.written(paint, "A l").marks(), "a search with a space in it")
        assertEquals(emptyList(), line.written(paint, "nothing").marks())
        // The colon and the comma are the view's own, and are not looked in.
        assertEquals(emptyList(), line.written(paint, ":").marks())
        assertEquals(emptyList(), line.written(paint, ",").marks())
    }

    /**
     * A bracket is nothing to look for, and a number folded away is not one either: a folded value that holds
     * something a search found is marked whole, and one that holds none of it is not marked for its brackets. A line
     * of a text that is not JSON is looked in as it is.
     */
    @Test
    fun a_folded_value_that_holds_what_was_found_is_marked_whole() {
        val paint = OWN.asPaint()
        val folded = JsonLine(4, 1, JsonLineKind.Folded, "\"tags\"", "[ … ]", count = 2, comma = true)
        assertEquals(emptyList(), folded.written(paint, "[").marks())
        assertEquals(emptyList(), folded.written(paint, "2").marks(), "the count is the view's own")
        assertEquals(listOf(Mark("ag", 2)), folded.written(paint, "ag").marks())
        val holding = folded.copy(holdsMatch = true).written(paint, "x")
        assertEquals("\"tags\": [ … ],  (2)", holding.text)
        assertEquals(listOf(Mark("[ … ]", 8)), holding.marks())
        val open = JsonLine(4, 1, JsonLineKind.Open, "\"tags\"", "[")
        assertEquals(emptyList(), open.written(paint, "[").marks())
        val empty = JsonLine(4, 1, JsonLineKind.Leaf, "\"none\"", "{}")
        assertEquals(emptyList(), empty.written(paint, "{").marks())
        val raw = JsonLine(1, 0, JsonLineKind.Raw, null, "nope {")
        assertEquals(listOf(Mark("{", 5)), raw.written(paint, "{").marks())
    }

    /** The lines on the screen are written as the paint says: read from the text each line is drawn from. */
    @Test
    fun the_lines_of_a_view_are_drawn_in_its_colours() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        setContent { TestTheme(colors = TOLD_APART) { Doc(colors = colors) } }
        assertEquals(
            Drawn(TOLD_APART.textSecondary, listOf(TOLD_APART.textPrimary, TOLD_APART.success.color)),
            drawn("\"s\": \"x\",")
        )
        assertEquals(
            Drawn(TOLD_APART.textSecondary, listOf(TOLD_APART.textPrimary, TOLD_APART.warning.color)),
            drawn("\"n\": 1,")
        )
        assertEquals(
            Drawn(TOLD_APART.textSecondary, listOf(TOLD_APART.textPrimary, TOLD_APART.primary.color)),
            drawn("\"b\": null,")
        )
        // A line that folds says what it is in words, and its text is not in the tree: the line that closes it is.
        assertEquals(Drawn(TOLD_APART.textSecondary, emptyList()), drawn("}"))
        colors = OWN
        waitForIdle()
        assertEquals(Drawn(OWN_AMBER, listOf(OWN_PURPLE, OWN_TEAL)), drawn("\"s\": \"x\","))
        assertEquals(Drawn(OWN_AMBER, listOf(OWN_PURPLE, OWN_ORANGE)), drawn("\"n\": 1,"))
        assertEquals(Drawn(OWN_AMBER, listOf(OWN_PURPLE, OWN_PINK)), drawn("\"b\": null,"))
        assertEquals(Drawn(OWN_AMBER, emptyList()), drawn("}"))
    }

    /** The dark theme's roles, in the dark: nothing of the light theme is kept. */
    @Test
    fun in_the_dark_theme_the_lines_are_drawn_in_its_roles() = runComposeUiTest {
        setContent { TestTheme(dark = true) { Doc(search = "x") } }
        val dark = PantrixColors.Dark
        val found = dark.warning.container to dark.warning.onContainer
        assertEquals(
            Drawn(dark.textSecondary, listOf(dark.textPrimary, dark.success.color), found),
            drawn("\"s\": \"x\",")
        )
        assertEquals(Drawn(dark.textSecondary, listOf(dark.textPrimary, dark.warning.color)), drawn("\"n\": 1,"))
        assertEquals(Drawn(dark.textSecondary, listOf(dark.textPrimary, dark.primary.color)), drawn("\"b\": null,"))
    }

    /**
     * What a search found is laid on the theme's soft warning fill and written in the role's own pair, on the screen
     * as in the paint; a colour of the view's own is used in its place, under letters that keep their colour.
     */
    @Test
    fun what_a_search_found_is_drawn_on_the_mark_s_colour() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Doc(search = "x", colors = colors) } }
        val warning = TOLD_APART.warning
        val inks = listOf(TOLD_APART.textPrimary, TOLD_APART.success.color)
        assertEquals(
            Drawn(TOLD_APART.textSecondary, inks, warning.container to warning.onContainer),
            drawn("\"s\": \"x\",")
        )
        assertTrue(drawnAs(jsonRow("/s")).shows(warning.container), "the mark is not drawn behind the letter")
        assertTrue(!drawnAs(jsonRow("/b")).shows(warning.container), "a line that has none of it is marked")
        colors = JsonViewColors(match = OWN_PINK)
        waitForIdle()
        assertEquals(
            Drawn(TOLD_APART.textSecondary, inks, OWN_PINK to Color.Unspecified),
            drawn("\"s\": \"x\",")
        )
        assertTrue(drawnAs(jsonRow("/s")).shows(OWN_PINK), "the view's own mark is not drawn")
        assertTrue(!drawnAs(jsonRow("/s")).shows(warning.container), "the theme's mark is drawn under the view's own")
    }

    /** The fill behind the lines, the edge around them, and the chevron of a line that folds. */
    @Test
    fun the_fill_the_edge_and_a_chevron_are_drawn_in_their_colours() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = colors) } }
        listOf(null to THEME, OWN to OWN.asPaint()).forEach { (given, paint) ->
            colors = given
            waitForIdle()
            val view = drawnAs(JSON_VIEW)
            assertClose(paint.border, view[view.width / 2, 1], "the edge, at the middle of the top")
            assertClose(paint.border, view[1, view.height / 2], "the edge, at the middle of the left")
            assertClose(paint.container, view[view.width / 2, EDGE_PX + OVER_PX / 2], "the fill, over the first line")
            // The fill ends at the edge's own corners: outside them the page shows.
            assertClose(COLOR_PAGE, view[0, 0], "outside the corner at the top")
            assertClose(COLOR_PAGE, view[view.width - 1, view.height - 1], "outside the corner at the bottom")
            val folded = drawnAs(jsonRow("/list"))
            val chevron = assertNotNull(folded.boundsOf(paint.punctuation, within = chevronAt(level = 1)), "a chevron")
            assertTrue(chevron.height > chevron.width, "a folded line's chevron points forward: $chevron")
            // Forward is to the right, where the document goes on: the chevron's two ends are at its left.
            val ends = folded.rowsOf(paint.punctuation, x = chevron.left, within = chevron)
            val tip = folded.rowsOf(paint.punctuation, x = chevron.right - 1, within = chevron)
            assertTrue(ends.last - ends.first > tip.last - tip.first, "the chevron's ends $ends and its tip $tip")
            assertNull(folded.boundsOf(paint.key, within = chevronAt(level = 1)), "a chevron in the name's colour")
            val open = drawnAs(jsonRow("root"))
            val down = assertNotNull(open.boundsOf(paint.punctuation, within = chevronAt(level = 0)), "a chevron")
            assertTrue(down.width > down.height, "an open line's chevron points down: $down")
        }
    }

    /**
     * A document is read from the left in every language, and its chevron points the way it is read: in an app that
     * is written from the right the folded line's chevron is not turned round, as a chevron of the app's own is.
     */
    @Test
    fun a_folded_line_s_chevron_points_to_the_right_in_an_app_written_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Doc() }
            }
        }
        val folded = drawnAs(jsonRow("/list"))
        val ink = TOLD_APART.textSecondary
        val chevron = assertNotNull(folded.boundsOf(ink, within = chevronAt(level = 1)), "a chevron at the left")
        val ends = folded.rowsOf(ink, x = chevron.left, within = chevron)
        val tip = folded.rowsOf(ink, x = chevron.right - 1, within = chevron)
        assertTrue(ends.last - ends.first > tip.last - tip.first, "the chevron's ends $ends and its tip $tip")
    }

    /**
     * A line runs down from every open value a line is in, under that value's chevron, from the line's top to its
     * foot: none on the text's own value, one a level in, two a level further. It is as wide as the style says.
     */
    @Test
    fun a_guide_runs_down_under_the_chevron_of_every_open_value_a_line_is_in() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        var style by mutableStateOf<JsonViewStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) { Doc(json = NESTED, depth = 2, colors = colors, style = style) }
        }
        val one = GUIDE_PX until GUIDE_PX + EDGE_PX
        val two = GUIDE_PX + INDENT_PX until GUIDE_PX + INDENT_PX + EDGE_PX
        listOf(null to TOLD_APART.divider, JsonViewColors(guide = OWN_PINK) to OWN_PINK).forEach { (given, guide) ->
            colors = given
            waitForIdle()
            assertEquals(emptyList(), drawnAs(jsonRow("root")).guides(guide), "the text's own value is in nothing")
            assertEquals(emptyList(), drawnAs(jsonEnd("root")).guides(guide), "the line that closes it")
            assertEquals(listOf(one), drawnAs(jsonRow("/list")).guides(guide), "an open line a level in")
            assertEquals(listOf(one), drawnAs(jsonEnd("/list")).guides(guide), "the line that closes it")
            assertEquals(listOf(one, two), drawnAs(jsonRow("/list/0")).guides(guide), "a line two levels in")
        }
        val theme = drawnAs(jsonRow("/list")).guides(TOLD_APART.divider)
        assertEquals(emptyList(), theme, "the theme's guide under the view's own")
        style = JsonViewStyle(guideWidth = 2.dp)
        waitForIdle()
        val wide = GUIDE_PX - EDGE_PX / 2 until GUIDE_PX + EDGE_PX + EDGE_PX / 2
        assertEquals(listOf(wide), drawnAs(jsonRow("/list")).guides(OWN_PINK), "a guide of 2dp")
        style = JsonViewStyle(guideWidth = 0.dp)
        waitForIdle()
        // A line of no width is drawn a hair wide, half a pixel to each side of where it stands, and in no colour
        // a test knows: nothing but the fill is where the guides were.
        val were = IntRect(GUIDE_PX - EDGE_PX, 0, GUIDE_PX + INDENT_PX + EDGE_PX * 2, LINE_PX)
        assertNull(drawnAs(jsonRow("/list/0")).boundsOfAnythingBut(TOLD_APART.surface, within = were), "no width")
        assertTrue(!drawnAs(JSON_VIEW).shows(OWN_PINK), "a guide of no width is drawn somewhere")
    }

    /**
     * Where the lines carry numbers a guide still stands under its chevron, which the numbers' room has moved; and
     * a number is written in the punctuation's colour, as what is not the document's own.
     */
    @Test
    fun a_guide_stands_under_its_chevron_where_the_lines_carry_numbers() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { Doc(json = NESTED, depth = 2, lineNumbers = true) }
        }
        val line = onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot()
        val chevron = jsonChevronOf("root")
        val middle = (((chevron.left + chevron.right) / 2 - line.left).value * PX).toInt()
        assertTrue(middle > SIDE_PX + CHEVRON_PX / 2, "the numbers took no room: the chevron's middle is at $middle")
        val guide = middle - EDGE_PX / 2 until middle + EDGE_PX / 2
        assertEquals(listOf(guide), drawnAs(jsonRow("/list")).guides(TOLD_APART.divider))
        val numbers = IntRect(SIDE_PX, 0, (((chevron.left - line.left).value) * PX).toInt() - INDENT_PX, LINE_PX)
        val drawn = drawnAs(jsonRow("/list"))
        assertNotNull(drawn.boundsOf(TOLD_APART.textSecondary, within = numbers), "a number in the punctuation's")
        assertNull(drawn.boundsOf(TOLD_APART.textPrimary, within = numbers), "a number in a name's colour")
    }

    /**
     * A line carries its own number: the ninth line draws one digit and the tenth two, each ending where the
     * numbers' room ends. Told by what is drawn, since a number is said to no screen reader and is in no tree.
     */
    @Test
    fun the_ninth_line_draws_one_digit_and_the_tenth_two() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { Doc(json = LONG, modifier = Modifier.height(ROOM), lineNumbers = true) }
        }
        // The bracket is the first line: the number 7 is on the ninth, and 8 on the tenth.
        onNode(hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW))).performScrollToIndex(NINTH_LINE - 2)
        waitForIdle()
        val line = onNodeWithTag(jsonRow("/7")).getUnclippedBoundsInRoot()
        val words = onNodeWithText("7,", useUnmergedTree = true).getUnclippedBoundsInRoot()
        // Before the words: the view's side, the numbers and a level after them, the line's own level, the chevron.
        val before = ((words.left - line.left).value * PX).toInt()
        val numbers = IntRect(SIDE_PX, 0, before - CHEVRON_PX - CHEVRON_PX / 4 - INDENT_PX * 2, LINE_PX)
        val nine = assertNotNull(drawnAs(jsonRow("/7")).boundsOf(TOLD_APART.textSecondary, within = numbers), "9")
        val ten = assertNotNull(drawnAs(jsonRow("/8")).boundsOf(TOLD_APART.textSecondary, within = numbers), "10")
        assertTrue(ten.width > nine.width + nine.width / 2, "nine is drawn $nine and ten $ten")
        assertTrue(ten.left < nine.left, "ten starts at ${ten.left} and nine at ${nine.left}")
        assertTrue(nine.right <= numbers.right && ten.right <= numbers.right, "a number runs past its room")
    }

    /**
     * A line is set in by no more than half the room it has, and has guides as far as that and none past it: the
     * values further in than that all open under one another. Where lines do not wrap it is set in by all its
     * levels, and has a guide for each.
     */
    @Test
    fun a_deep_line_has_guides_as_far_as_it_is_set_in() = runComposeUiTest {
        var wraps by mutableStateOf(true)
        var width by mutableStateOf(DEEP_WIDTH)
        var numbers by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(width)) {
                    JsonDoc(json = DEEP, softWrap = wraps, lineNumbers = numbers, copyable = false)
                }
            }
        }
        // A level is 12dp in: half the room of this view is three levels.
        val level = INDENT_PX
        val guides = List(DEEP_LEVELS) { out -> GUIDE_PX + out * level until GUIDE_PX + out * level + EDGE_PX }
        val deepest = jsonRow("/0".repeat(DEEP_LEVELS))
        val wrapped = drawnAs(deepest)
        assertEquals(guides.take(DEEP_LEVELS - 1), wrapped.guides(TOLD_APART.divider), "as far as it is set in")
        // A guide past that would run through the line's own words, and would not be one from top to foot.
        assertEquals(guides.take(DEEP_LEVELS - 1), wrapped.guidesOverTheWords(TOLD_APART.divider), "and none past it")
        // A level narrower, half the room is two levels and a half: the line has the guides of three.
        width = DEEP_WIDTH - LEVEL.dp
        waitForIdle()
        val narrower = drawnAs(deepest).guidesOverTheWords(TOLD_APART.divider)
        assertEquals(guides.take(DEEP_LEVELS - 2), narrower, "in a view a level narrower")
        // The numbers' room is no part of the room that is halved: with it the lines have less room, not more.
        width = DEEP_WIDTH
        numbers = true
        waitForIdle()
        val line = onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot()
        val gutter = jsonChevronOf("root").left - line.left - JSON_SIDE
        val room = (line.width - JSON_SIDE * 2 - gutter) / 2
        val reached = (room.value / LEVEL).toInt() + 1
        assertTrue(gutter > LEVEL.dp && reached < DEEP_LEVELS - 1, "numbers take $gutter, guides $reached")
        assertEquals(reached, drawnAs(deepest).guidesOverTheWords(TOLD_APART.divider).size, "beside numbers")
        numbers = false
        wraps = false
        waitForIdle()
        assertEquals(guides, drawnAs(deepest).guides(TOLD_APART.divider), "where lines do not wrap")
    }

    /** Under a finger a line too long for the view shows no thumb along the foot while it is at rest. */
    @Test
    fun a_line_too_long_shows_no_thumb_along_the_foot_at_rest() = runComposeUiTest {
        val json = """{"a":"${"word ".repeat(40).trim()}"}"""
        setContent { ColorPage(colors = TOLD_APART) { JsonDoc(json = json, softWrap = false) } }
        val foot = drawnAs(JSON_VIEW).let { it[THUMB_FROM_END_PX, it.height - THUMB_FROM_END_PX] }
        assertClose(THEME.container, foot, "the thumb's place along the foot")
    }

    /** On a fill the guides are a share of what is written there, as the edge is, and not the theme's line. */
    @Test
    fun on_a_fill_a_guide_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val success = TOLD_APART.success
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = JsonViewColors(container = success.container)) } }
        val guide = success.onContainer.asALine().compositeOver(success.container)
        assertEquals(listOf(GUIDE_PX until GUIDE_PX + EDGE_PX), drawnAs(jsonRow("/n")).guides(guide))
    }

    /** A view whose style has no edge draws none: not the hairline a border of no width is drawn as. */
    @Test
    fun a_view_with_an_edge_of_no_width_draws_no_edge() = runComposeUiTest {
        val edged = JsonViewColors(border = OWN_BROWN)
        var width by mutableStateOf(1.dp)
        setContent {
            ColorPage(colors = TOLD_APART) { Doc(colors = edged, style = JsonViewStyle(borderWidth = width)) }
        }
        assertTrue(drawnAs(JSON_VIEW).shows(OWN_BROWN), "an edge of 1dp is not drawn")
        width = 0.dp
        waitForIdle()
        assertTrue(!drawnAs(JSON_VIEW).shows(OWN_BROWN), "an edge of no width is drawn")
    }

    /** A line that holds one value has no chevron, and leaves its room empty. */
    @Test
    fun a_line_that_does_not_fold_has_no_chevron() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Doc() } }
        val line = drawnAs(jsonRow("/n"))
        val room = chevronAt(level = 1)
        assertNull(line.boundsOfAnythingBut(TOLD_APART.surface, within = room), "something in the chevron's room")
        assertNotNull(line.boundsOf(TOLD_APART.textPrimary), "the line's name")
    }

    /** A view with a transparent fill, edge and guides draws nothing but its lines: the page shows through it. */
    @Test
    fun a_view_with_no_fill_and_no_edge_shows_what_is_behind_it() = runComposeUiTest {
        val bare = JsonViewColors(
            container = Color.Transparent,
            border = Color.Transparent,
            guide = Color.Transparent
        )
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = bare) } }
        val view = drawnAs(JSON_VIEW)
        assertClose(COLOR_PAGE, view[view.width / 2, 1], "where the edge would be")
        assertClose(COLOR_PAGE, view[view.width / 2, EDGE_PX + OVER_PX / 2], "over the first line")
        assertTrue(!view.shows(TOLD_APART.surface), "the theme's surface is drawn")
        assertTrue(!view.shows(TOLD_APART.divider), "the theme's line is drawn")
        assertTrue(view.shows(TOLD_APART.textPrimary), "the names are not written")
    }

    /** On a fill the edge is a share of what is written there, since the theme's line is for its own grounds. */
    @Test
    fun on_a_fill_the_edge_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val success = TOLD_APART.success
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = JsonViewColors(container = success.container)) } }
        val view = drawnAs(JSON_VIEW)
        val edge = success.onContainer.asALine().compositeOver(success.container)
        assertClose(edge, view[view.width / 2, 1], "the edge, at the middle of the top")
        assertClose(success.container, view[view.width / 2, EDGE_PX + OVER_PX / 2], "the fill")
        assertTrue(!view.shows(TOLD_APART.divider), "the theme's line is drawn on a fill")
    }

    /**
     * The note over a text that is not JSON is the theme's danger role on the theme's grounds, its mark and its
     * words alike, and on a fill what is written there. The text under it is the punctuation's colour: it was not
     * read, and none of it is a name or a value.
     */
    @Test
    fun the_note_over_a_text_that_is_not_json_is_the_danger_role_s() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Doc(json = "nope", colors = colors) } }
        val success = TOLD_APART.success
        val cases = listOf(
            null to (TOLD_APART.danger.color to TOLD_APART.textSecondary),
            JsonViewColors(container = success.container) to (success.onContainer to success.onContainer),
            JsonViewColors(punctuation = OWN_AMBER) to (TOLD_APART.danger.color to OWN_AMBER)
        )
        cases.forEach { (given, expected) ->
            val (note, text) = expected
            colors = given
            waitForIdle()
            val words = inkOf("JSON could not be read: line 1, column 2", within = JSON_NOTE)
            assertEquals(note, words, "the note's words")
            val drawn = drawnAs(JSON_NOTE)
            val mark = drawn.boundsOf(note, within = IntRect(SIDE_PX, 0, SIDE_PX + CHEVRON_PX, drawn.height))
            assertNotNull(mark, "the note's mark in $note")
            assertEquals(text, inkOf("nope"), "the text under the note")
        }
    }

    /**
     * The focus ring inside a line is the theme's on the theme's grounds, and on a fill what is written there, where
     * the theme's ring is not known to show.
     */
    @Test
    fun the_focus_ring_is_the_theme_s_on_a_ground_and_what_is_written_on_a_fill() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        var round by mutableStateOf(0)
        setKeyboardContent { ColorPage(colors = TOLD_APART) { key(round) { Doc(colors = colors) } } }
        val success = TOLD_APART.success
        val rings = listOf(TOLD_APART.focusRing, success.onContainer, TOLD_APART.textPrimary, OWN_PURPLE)
        val cases = listOf(
            null to TOLD_APART.focusRing,
            JsonViewColors(container = success.container) to success.onContainer,
            JsonViewColors(container = Color.Transparent) to TOLD_APART.focusRing,
            // A name's own colour is the name's, and no ring's.
            JsonViewColors(key = OWN_PURPLE) to TOLD_APART.focusRing
        )
        cases.forEach { (given, ring) ->
            colors = given
            // Composed anew, so that nothing has the focus before the line that is looked at takes it. The first
            // line is the one that takes it when it is asked: the document's stop for Tab.
            round++
            waitForIdle()
            assertEquals(setOf(ring), ringOf(jsonRow("root"), jsonRow("root"), among = rings), "the ring with $given")
        }
    }

    /** The button that copies has a ring of its own, in the same colour, inside its own edges. */
    @Test
    fun the_button_that_copies_is_ringed_as_a_line_is() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        var round by mutableStateOf(0)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                FocusAway()
                key(round) { Doc(colors = colors) }
            }
        }
        val success = TOLD_APART.success
        val rings = listOf(TOLD_APART.focusRing, success.onContainer, TOLD_APART.textPrimary)
        val cases = listOf(
            null to TOLD_APART.focusRing,
            JsonViewColors(container = success.container) to success.onContainer
        )
        cases.forEach { (given, ring) ->
            colors = given
            round++
            waitForIdle()
            assertEquals(setOf(ring), ringOf(JSON_COPY, JSON_COPY, among = rings), "the ring with $given")
        }
    }

    /** A pointer over a line that folds lays a share of the name's colour under it, and under no other line. */
    @Test
    fun a_line_that_folds_is_marked_under_a_pointer_in_the_name_s_colour() = runComposeUiTest {
        val purple = JsonViewColors(key = OWN_PURPLE)
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = purple) } }
        val marked = OWN_PURPLE.copy(alpha = HOVER_SHARE).compositeOver(TOLD_APART.surface)
        assertClose(TOLD_APART.surface, drawnAs(jsonRow("/list"))[PROBE, PROBE], "a line at rest")
        onNodeWithTag(jsonRow("/list")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertClose(marked, drawnAs(jsonRow("/list"))[PROBE, PROBE], "a line under a pointer")
        assertClose(TOLD_APART.surface, drawnAs(jsonRow("root"))[PROBE, PROBE], "the line over it")
        onNodeWithTag(jsonRow("/n")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertClose(TOLD_APART.surface, drawnAs(jsonRow("/n"))[PROBE, PROBE], "a line that does not fold")
        assertClose(TOLD_APART.surface, drawnAs(jsonRow("/list"))[PROBE, PROBE], "the line the pointer left")
    }

    /**
     * A press is drawn over the line in the name's colour, as it is over a row of a list.
     *
     * On Android 8.1: from Android 9 a press held long enough to select shows the system's magnifier, which has no
     * surface to draw on in a test's window.
     */
    @Test
    @Config(sdk = [Build.VERSION_CODES.O_MR1])
    fun a_press_on_a_line_that_folds_is_drawn_in_the_name_s_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = JsonViewColors(key = OWN_PURPLE)) } }
        val pressed = OWN_PURPLE.copy(alpha = PRESS_SHARE).compositeOver(TOLD_APART.surface)
        onNodeWithTag(jsonRow("/list")).performTouchInput { down(center) }
        advanceTimeBy(PRESS_MILLIS)
        assertClose(pressed, drawnAs(jsonRow("/list"))[PROBE, PROBE], "a line under a finger")
        onNodeWithTag(jsonRow("/list")).performTouchInput { up() }
    }

    /**
     * The button that copies stands on the view's own fill, its mark in the punctuation's colour, and under a
     * pointer it is marked as a line is: by a share of the name's colour.
     */
    @Test
    fun the_button_that_copies_is_drawn_in_the_view_s_colours() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = colors) } }
        listOf(null to THEME, OWN to OWN.asPaint()).forEach { (given, paint) ->
            colors = given
            waitForIdle()
            onNodeWithTag(JSON_VIEW).performMouseInput { moveTo(Offset(2f, 2f)) }
            waitForIdle()
            val button = drawnAs(JSON_COPY)
            assertEquals(COPY_PX to COPY_PX, button.width to button.height)
            assertClose(paint.container, button[PROBE, button.height / 2], "the button's fill, beside its mark")
            val mark = assertNotNull(button.boundsOf(paint.punctuation), "the button's mark")
            val room = IntRect(MARK_INSET_PX, MARK_INSET_PX, COPY_PX - MARK_INSET_PX, COPY_PX - MARK_INSET_PX)
            assertTrue(room.contains(mark.topLeft) && mark.right <= room.right && mark.bottom <= room.bottom, "$mark")
            onNodeWithTag(JSON_COPY).performMouseInput { moveTo(center) }
            waitForIdle()
            val under = paint.key.copy(alpha = HOVER_SHARE).compositeOver(paint.container)
            assertClose(under, drawnAs(JSON_COPY)[PROBE, COPY_PX / 2], "the button under a pointer")
            // The mark is cut to the button's round corners: outside them the view's fill shows.
            assertClose(paint.container, drawnAs(JSON_COPY)[0, 0], "outside the button's corner")
        }
    }

    /** A finger on the button is drawn over it in the name's colour, as it is over a line that folds. */
    @Test
    fun a_press_on_the_button_that_copies_is_drawn_in_the_name_s_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Doc(colors = JsonViewColors(key = OWN_PURPLE)) } }
        val pressed = OWN_PURPLE.copy(alpha = PRESS_SHARE).compositeOver(TOLD_APART.surface)
        onNodeWithTag(JSON_COPY).performTouchInput { down(center) }
        advanceTimeBy(PRESS_MILLIS)
        assertClose(pressed, drawnAs(JSON_COPY)[PROBE, COPY_PX / 2], "the button under a finger")
        // The finger is taken away without a press: a press would write to the clipboard of whoever runs the tests.
        onNodeWithTag(JSON_COPY).performTouchInput { cancel() }
    }

    /**
     * The button has the view's fill of its own: where the lines do not wrap and the document is scrolled sideways,
     * the first line runs under the button, and is not seen through it.
     */
    @Test
    fun what_scrolls_under_the_button_that_copies_is_not_seen_through_it() = runComposeUiTest {
        val long = "word ".repeat(40).trim()
        setContent { ColorPage(colors = TOLD_APART) { JsonDoc(json = "\"$long\"", softWrap = false) } }
        assertTrue(!drawnAs(JSON_COPY).shows(TOLD_APART.success.color), "the first line is under the button at rest")
        onNodeWithTag(JSON_VIEW).performTouchInput {
            swipe(start = Offset(width * 0.8f, bottom - 10f), end = Offset(width * 0.2f, bottom - 10f))
        }
        waitForIdle()
        val button = onNodeWithTag(JSON_COPY).getUnclippedBoundsInRoot()
        val words = onNodeWithText("\"$long\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(words.left < button.left && words.right > button.right, "the words do not run under the button")
        assertTrue(!drawnAs(JSON_COPY).shows(TOLD_APART.success.color), "the words are seen through the button")
    }

    /** Under a finger the bar at the side shows no thumb while the document is at rest, in any colours. */
    @Test
    fun the_bar_at_the_side_shows_no_thumb_at_rest() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) { Doc(json = LONG, modifier = Modifier.height(ROOM), colors = colors) }
        }
        listOf(null to THEME, OWN to OWN.asPaint()).forEach { (given, paint) ->
            colors = given
            waitForIdle()
            val view = drawnAs(JSON_VIEW)
            assertClose(paint.container, view[view.width - THUMB_FROM_END_PX, THUMB_PX], "the thumb's place, at rest")
        }
    }

    /**
     * Under a finger the bar is not there at rest: it shows while the document moves, and goes when it stops.
     */
    @Test
    fun under_a_finger_the_bar_shows_only_while_the_document_moves() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Doc(json = LONG, modifier = Modifier.height(ROOM)) } }
        val moving = THEME.punctuation.copy(alpha = AT_REST_SHARE).compositeOver(THEME.container)

        fun thumb(): Color = drawnAs(JSON_VIEW).let { it[it.width - THUMB_FROM_END_PX, THUMB_PX] }
        assertClose(THEME.container, thumb(), "the thumb, at rest")
        onNodeWithTag(JSON_VIEW).performTouchInput {
            down(center)
            moveBy(Offset(0f, -DRAG_PX))
        }
        waitForIdle()
        assertClose(moving, thumb(), "the thumb, while a finger moves the document")
        onNodeWithTag(JSON_VIEW).performTouchInput { up() }
        waitForIdle()
        assertClose(THEME.container, thumb(), "the thumb, after the document stopped")
    }

    /**
     * The selected line's fill brings what the theme writes on it: a role's fill the role's own pair, and one of the
     * theme's grounds the theme's text colour. What is given for the line's words goes before both.
     */
    @Test
    fun the_selected_line_s_fill_brings_what_the_theme_writes_on_it() = runComposeUiTest {
        val success = TOLD_APART.success
        val given = listOf(
            JsonViewColors(selectedContainer = success.container),
            JsonViewColors(selectedContainer = TOLD_APART.surface),
            JsonViewColors(selectedContainer = success.container, selectedContent = OWN_PINK)
        )
        lateinit var painted: List<JsonViewPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            THEME.copy(selectedContainer = success.container, selectedContent = success.onContainer),
            THEME.copy(selectedContainer = TOLD_APART.surface, selectedContent = TOLD_APART.textPrimary),
            THEME.copy(selectedContainer = success.container, selectedContent = OWN_PINK)
        )
        assertEquals(expected, painted)
    }

    /**
     * The selected line is filled from side to side and everything on it, its name, its value, its punctuation and
     * its chevron, is written in the one colour that reads there; no other line is. The letters a search found keep
     * their mark on it.
     */
    @Test
    fun the_selected_line_is_filled_and_written_in_its_colours() = runComposeUiTest {
        var colors by mutableStateOf<JsonViewColors?>(null)
        var selected by mutableStateOf("/s")
        var search by mutableStateOf("")
        setContent {
            ColorPage(colors = TOLD_APART) { Doc(colors = colors, selectedPath = selected, search = search) }
        }
        listOf(null to THEME, OWN to OWN.asPaint()).forEach { (given, paint) ->
            colors = given
            selected = "/s"
            waitForIdle()
            val on = paint.selectedContent
            assertEquals(Drawn(on, listOf(on, on)), drawn("\"s\": \"x\","), "the selected line with $given")
            assertEquals(Drawn(paint.punctuation, listOf(paint.key, paint.number)), drawn("\"n\": 1,"))
            assertClose(paint.selectedContainer, drawnAs(jsonRow("/s"))[PROBE, PROBE], "the selected line's fill")
            val far = drawnAs(jsonRow("/s"))
            assertClose(paint.selectedContainer, far[far.width - 1 - PROBE, PROBE], "the fill at the line's end")
            assertClose(paint.container, drawnAs(jsonRow("/n"))[PROBE, PROBE], "a line that is not selected")
            selected = "/list"
            waitForIdle()
            val folded = drawnAs(jsonRow("/list"))
            assertNotNull(folded.boundsOf(on, within = chevronAt(level = 1)), "the chevron of the selected line")
            assertNull(folded.boundsOf(paint.punctuation, within = chevronAt(level = 1)), "a chevron in its own colour")
        }
        colors = null
        selected = "/s"
        search = "x"
        waitForIdle()
        val warning = TOLD_APART.warning
        val on = THEME.selectedContent
        assertEquals(Drawn(on, listOf(on, on), warning.container to warning.onContainer), drawn("\"s\": \"x\","))
    }

    /**
     * The diagnostics measure what the selected line is written in on its fill, as every text of the view on what it
     * stands on, whether a line is selected now or not: a pair given that does not read is found.
     */
    @Test
    fun a_selected_line_that_does_not_read_is_found() = runComposeUiTest {
        val findings = PantrixFindings()
        val pale = JsonViewColors(selectedContainer = Color(0xFFEEEEEE), selectedContent = Color(0xFFDDDDDD))
        setContent { TestTheme(diagnostics = findings) { Doc(colors = pale) } }
        advanceTimeBy(DIAGNOSED_MILLIS)
        val finding = findings.all.single()
        val where = listOf(finding.check, finding.component, finding.testTag)
        assertEquals(listOf(PantrixCheck.LowContrast, "JsonView", JSON_VIEW), where)
        assertTrue("selectedContent on selectedContainer" in finding.message, finding.message)
    }

    /** On the theme's own fill for the selected line, in the light theme and the dark, what is written there reads. */
    @Test
    fun the_selected_line_reads_on_the_theme_s_fill() {
        val failures = mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).mapNotNull { (mode, theme) ->
            val ratio = contrastRatio(theme.primary.onContainer, theme.primary.container)
            "$mode: the selected line is $ratio to 1".takeIf { ratio < TEXT_CONTRAST }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * The colours the view takes from the theme are read on both of the theme's grounds, in light and dark alike:
     * 4.5 to 1, which WCAG 1.4.3 asks of a text. What a search found is read on its mark as well.
     */
    @Test
    fun the_theme_s_colours_for_a_document_read_on_the_theme_s_grounds() {
        val failures = mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).flatMap { (mode, theme) ->
            val inks = mapOf(
                "a name" to theme.textPrimary,
                "a string" to theme.success.color,
                "a number" to theme.warning.color,
                "a literal" to theme.primary.color,
                "the punctuation" to theme.textSecondary,
                "the note" to theme.danger.color
            )
            val fills = listOf("surface" to theme.surface, "background" to theme.background)
            val grounds = fills.flatMap { (ground, fill) ->
                inks.filter { (_, ink) -> contrastRatio(ink, fill) < TEXT_CONTRAST }.map { (what, ink) ->
                    "$mode: $what on the $ground is ${contrastRatio(ink, fill)} to 1"
                }
            }
            val found = contrastRatio(theme.warning.onContainer, theme.warning.container)
            grounds + listOfNotNull("$mode: what was found is $found to 1 on its mark".takeIf { found < TEXT_CONTRAST })
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * What [line] is drawn in on the screen: the colour its text is given, the colours of its spans in order, and
     * what the letters a search found are laid on and written in.
     */
    private fun ComposeUiTest.drawn(line: String): Drawn {
        val input = onNodeWithText(line, useUnmergedTree = true).textLayout().layoutInput
        val (marks, spans) = input.text.spanStyles.partition { it.item.background.isSpecified }
        return Drawn(
            base = input.style.color,
            spans = spans.map { it.item.color },
            mark = marks.map { it.item.background to it.item.color }.toSet().singleOrNull()
        )
    }

    /** The rows of the column [x] of [within] that are drawn in [color], from the first to the last. */
    private fun PixelMap.rowsOf(
        color: Color,
        x: Int,
        within: IntRect
    ): IntRange {
        val rows = (within.top until within.bottom).filter { y -> this[x, y].isCloseTo(color) }
        return if (rows.isEmpty()) IntRange.EMPTY else rows.first()..rows.last()
    }

    /**
     * The guides in the picture of a line: the columns that are [color] from the picture's top to its foot, each run
     * of them, from the left.
     */
    private fun PixelMap.guides(color: Color): List<IntRange> {
        val columns = (0 until width).filter { x -> (0 until height).all { y -> this[x, y].isCloseTo(color) } }
        return columns.fold(emptyList()) { runs, x ->
            val last = runs.lastOrNull()
            if (last != null && last.last == x - 1) runs.dropLast(1) + listOf(last.first..x) else runs + listOf(x..x)
        }
    }

    /**
     * The guides in the first row of the picture of a line, over everything the line says: each run of [color]
     * there, from the left. A guide that runs on through the line's words is one here, and none to [guides].
     */
    private fun PixelMap.guidesOverTheWords(color: Color): List<IntRange> {
        val columns = (0 until width).filter { x -> this[x, 0].isCloseTo(color) }
        return columns.fold(emptyList()) { runs, x ->
            val last = runs.lastOrNull()
            if (last != null && last.last == x - 1) runs.dropLast(1) + listOf(last.first..x) else runs + listOf(x..x)
        }
    }

    /** The room of a chevron in the picture of a line at [level]: after the view's side and the level's indent. */
    private fun chevronAt(level: Int): IntRect {
        val left = SIDE_PX + level * INDENT_PX
        return IntRect(left, 0, left + CHEVRON_PX, LINE_PX)
    }

    @Composable
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    private fun Doc(
        json: String = SMALL,
        modifier: Modifier = Modifier,
        depth: Int = 1,
        search: String = "",
        lineNumbers: Boolean = false,
        copyable: Boolean = true,
        colors: JsonViewColors? = null,
        style: JsonViewStyle? = null,
        selectedPath: String? = null
    ) {
        JsonDoc(
            json = json,
            modifier = modifier,
            depth = depth,
            search = search,
            lineNumbers = lineNumbers,
            copyable = copyable,
            style = style,
            colors = colors,
            selectedPath = selectedPath
        )
    }

    /**
     * What a line is drawn in: the colour of its text, of its spans in the order they stand, and what the letters a
     * search found are laid on and written in, where it has some.
     */
    private data class Drawn(
        val base: Color,
        val spans: List<Color>,
        val mark: Pair<Color, Color>? = null
    )

    /** Letters a search found in a written line, and where they start in it. */
    private data class Mark(
        val letters: String,
        val start: Int
    )

    private companion object {
        /** Five lines open to their first level, the last a folded array: few enough for a colour page. */
        const val SMALL = """{"s":"x","n":1,"b":null,"list":[1]}"""

        /** An array in an object, open: five lines, the middle one two levels in. */
        const val NESTED = """{"list":[1]}"""

        /** An array of numbers, a number to a line: more lines than the room it is given shows. */
        val LONG = List(40) { it }.joinToString(prefix = "[", postfix = "]", separator = ",")

        /** A room a long document scrolls in, low enough for a colour page. */
        val ROOM = 120.dp

        /** How many colours a paint has that are no other part's: all but the guides', which is the edge's. */
        const val PARTS = 13

        /** Five arrays one in another and a number in the last: its line is five levels in. */
        const val DEEP_LEVELS = 5
        val DEEP = "[".repeat(DEEP_LEVELS) + "1" + "]".repeat(DEEP_LEVELS)

        /**
         * A view whose lines have, between its sides, room for six levels of 12dp: half of it is three, to the pixel,
         * so that a line three levels in is the last that is set in by all of its own.
         */
        val DEEP_WIDTH = 98.dp

        /** How many pixels a dp is on a colour page. */
        const val PX = 4

        // Android's preset on a colour page, which has four pixels to a dp.
        const val EDGE_PX = 4
        const val OVER_PX = 32
        const val SIDE_PX = 48
        const val INDENT_PX = 48

        /** How far a level is set in, in dp. */
        const val LEVEL = INDENT_PX / PX
        const val CHEVRON_PX = 64
        const val LINE_PX = 112

        /** Where a line's first guide starts: under the middle of the chevron of the text's own value, 1dp wide. */
        const val GUIDE_PX = SIDE_PX + CHEVRON_PX / 2 - EDGE_PX / 2

        /** The button that copies, and how far in from its edges its mark stands. */
        const val COPY_PX = 112
        const val MARK_INSET_PX = 24

        /** The room the button takes in the view's corner, which the bar at the side starts under. */
        const val CORNER_PX = 128

        /** A thumb: 4dp wide, 2dp from the edge's inner side, and no shorter than 24dp. */
        const val THUMB_WIDTH_PX = 16
        const val THUMB_INSET_PX = 8
        const val THUMB_LEAST_PX = 96

        /** How many lines [LONG] is written on. */
        const val LONG_LINES = 42

        /** The line whose number is the last of one digit. */
        const val NINTH_LINE = 9

        /** A pixel of the bar's thumb while the document is at its start: from the view's end, and from its top. */
        const val THUMB_FROM_END_PX = 20

        /** How far a thumb's length in a picture may be from the one worked out: its round ends and the edges. */
        const val THUMB_SLACK_PX = 6
        const val THUMB_PX = CORNER_PX + 48

        /** A pixel inside a line, near its top left corner, where nothing is written. */
        const val PROBE = 8

        const val HOVER_SHARE = 0.08f
        const val PRESS_SHARE = 0.1f
        const val AT_REST_SHARE = 0.4f
        const val HELD_SHARE = 0.7f
        const val PRESS_MILLIS = 500L
        const val DRAG_PX = 120f
        const val TEXT_CONTRAST = 4.5f

        /** Long enough for the diagnostics to have looked. */
        const val DIAGNOSED_MILLIS = 2_000L

        /** A fill no theme has and no other test's own colours are. */
        val OWN_FILL = Color(0xFF1A237E)

        /** A mark and what is written on it, which no theme has either. */
        val OWN_MARK = Color(0xFF827717)
        val OWN_ON_MARK = Color(0xFFB2EBF2)

        /** The selected line's fill and what is written on it, which no theme has either. */
        val OWN_SELECTED = Color(0xFF33691E)
        val OWN_ON_SELECTED = Color(0xFFFFF9C4)

        val OWN = JsonViewColors(
            container = OWN_FILL,
            key = OWN_PURPLE,
            string = OWN_TEAL,
            number = OWN_ORANGE,
            literal = OWN_PINK,
            punctuation = OWN_AMBER,
            border = OWN_BROWN,
            guide = OWN_BROWN,
            match = OWN_MARK,
            selectedContainer = OWN_SELECTED,
            selectedContent = OWN_ON_SELECTED
        )

        /** What a view of no colours is drawn in, in [TOLD_APART]. */
        val THEME = JsonViewPaint(
            container = TOLD_APART.surface,
            key = TOLD_APART.textPrimary,
            string = TOLD_APART.success.color,
            number = TOLD_APART.warning.color,
            literal = TOLD_APART.primary.color,
            punctuation = TOLD_APART.textSecondary,
            border = TOLD_APART.divider,
            guide = TOLD_APART.divider,
            match = TOLD_APART.warning.container,
            onMatch = TOLD_APART.warning.onContainer,
            fault = TOLD_APART.danger.color,
            ring = TOLD_APART.focusRing,
            selectedContainer = TOLD_APART.primary.container,
            selectedContent = TOLD_APART.primary.onContainer
        )

        /**
         * [OWN] as a paint: every colour given, and what is not given written in the theme's text colour. What goes
         * on the mark is a colour of the test's own, so that a mark's letters are told from every other part.
         */
        fun JsonViewColors.asPaint() = JsonViewPaint(
            container = container,
            key = key,
            string = string,
            number = number,
            literal = literal,
            punctuation = punctuation,
            border = border,
            guide = guide,
            match = match,
            onMatch = OWN_ON_MARK,
            fault = TOLD_APART.textPrimary,
            ring = TOLD_APART.textPrimary,
            selectedContainer = selectedContainer,
            selectedContent = selectedContent
        )

        /** This paint on a fill that writes everything in [content]. */
        fun JsonViewPaint.written(content: Color) = copy(
            key = content,
            string = content,
            number = content,
            literal = content,
            punctuation = content,
            border = content.asALine(),
            guide = content.asALine(),
            match = content.asALine(),
            onMatch = Color.Unspecified,
            fault = content,
            ring = content
        )

        fun JsonViewPaint.parts() = listOf(
            container,
            key,
            string,
            number,
            literal,
            punctuation,
            border,
            match,
            onMatch,
            fault,
            ring,
            selectedContainer,
            selectedContent
        )

        /** The spans of a written line that colour its letters: the words each covers, and its colour. */
        fun AnnotatedString.inks(): List<Pair<String, Color>> = spanStyles
            .filter { !it.item.background.isSpecified }
            .map { text.substring(it.start, it.end) to it.item.color }

        /** The letters of a written line that a search found, each run of them, from the line's start. */
        fun AnnotatedString.marks(): List<Mark> = spanStyles
            .filter { it.item.background.isSpecified }
            .map { Mark(text.substring(it.start, it.end), it.start) }
            .sortedBy { it.start }
    }
}
