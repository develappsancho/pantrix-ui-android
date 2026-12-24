package com.pantrixui.android.components

import android.view.KeyEvent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectPaint
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.components.overlay.select.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.testing.pressAsTheWindowDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A select's own colours. Its list's are [SelectColors]: one that is set is what that part is drawn in, and one that
 * is left out stays the theme's, the surface, a text's colours for the options, the primary role's container and its
 * pair for the chosen one, and the divider for the hairline around the panel. Its box's are a text field's, and the
 * box is drawn as a field with the focus while its list is open.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SelectColorsTest {
    /**
     * On the theme's surface an option is written as a text is there, one that cannot be chosen in the disabled
     * text's colour, and what the list says while it is empty in the second text's.
     */
    @Test
    fun left_to_the_theme_a_list_is_the_surface_and_its_options_are_texts_on_it() = runComposeUiTest {
        lateinit var none: SelectPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SelectColors? = null
                none = nothing.orTheme()
            }
        }
        assertEquals(THEME, none)
    }

    @Test
    fun a_colour_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var changed: List<SelectPaint>
        setContent {
            TestTheme(colors = TOLD_APART) {
                changed = listOf(
                    SelectColors(content = OWN_AMBER).orTheme(),
                    SelectColors(selectedContainer = OWN_PURPLE).orTheme(),
                    SelectColors(selectedContent = OWN_ORANGE).orTheme(),
                    SelectColors(border = OWN_TEAL).orTheme(),
                    // The theme's own fills, given again, change nothing.
                    SelectColors(container = TOLD_APART.surface).orTheme(),
                    SelectColors(selectedContainer = TOLD_APART.primary.container).orTheme()
                )
            }
        }
        assertEquals(
            listOf(
                THEME.copy(content = OWN_AMBER),
                // A fill of the caller's for the chosen row: the theme's ring is not known to read on it.
                THEME.copy(selectedContainer = OWN_PURPLE, selectedRing = Color.Unspecified),
                THEME.copy(selectedContent = OWN_ORANGE),
                THEME.copy(border = OWN_TEAL),
                THEME,
                THEME
            ),
            changed
        )
    }

    /** On the theme's other ground a text is still a text, the second and the disabled one among them. */
    @Test
    fun a_fill_that_is_the_theme_s_background_keeps_the_text_colours() = runComposeUiTest {
        lateinit var onBackground: SelectPaint
        setContent {
            TestTheme(colors = TOLD_APART) { onBackground = SelectColors(container = TOLD_APART.background).orTheme() }
        }
        assertEquals(THEME.copy(container = TOLD_APART.background), onBackground)
    }

    /**
     * A fill that is one of the theme's role colours brings the colour the theme pairs with it, for the options and
     * for the chosen one alike. What the list says while it is empty is in that colour too, and an option that cannot
     * be chosen and the hairline in a share of it each, for the theme names a second and a disabled text, and draws
     * its line, for its own grounds alone.
     */
    @Test
    fun a_fill_that_is_a_role_s_takes_what_is_paired_with_it() = runComposeUiTest {
        lateinit var onRole: SelectPaint
        lateinit var chosenOnRole: SelectPaint
        lateinit var withItsOwn: SelectPaint
        setContent {
            TestTheme {
                onRole = SelectColors(container = LIGHT_THEME.info.container).orTheme()
                chosenOnRole = SelectColors(selectedContainer = LIGHT_THEME.success.color).orTheme()
                withItsOwn = SelectColors(
                    container = LIGHT_THEME.neutral.container,
                    content = OWN_AMBER,
                    selectedContainer = LIGHT_THEME.success.color,
                    selectedContent = OWN_ORANGE
                ).orTheme()
            }
        }
        // A role whose pair no text is written in: the neutral role's is the first text colour, and would hold nothing.
        val pair = LIGHT_THEME.info.onContainer
        assertFalse(pair == LIGHT_THEME.textPrimary, "the pair is a text's colour")
        assertEquals(pair, onRole.content)
        assertEquals(pair, onRole.quiet)
        assertEquals(pair.copy(alpha = pair.alpha * DISABLED_SHARE), onRole.disabled)
        assertEquals(LIGHT_THEME.primary.onContainer, onRole.selectedContent)
        assertEquals(pair.asALine(), onRole.border)

        // A fill for the chosen row alone leaves the list on the theme's ground, with the theme's line.
        assertEquals(LIGHT_THEME.success.onColor, chosenOnRole.selectedContent)
        assertEquals(LIGHT_THEME.textPrimary, chosenOnRole.content)
        assertEquals(LIGHT_THEME.textDisabled, chosenOnRole.disabled)
        assertEquals(LIGHT_THEME.divider, chosenOnRole.border)

        assertEquals(OWN_AMBER, withItsOwn.content)
        assertEquals(OWN_AMBER.asALine(), withItsOwn.border)
        assertEquals(OWN_AMBER, withItsOwn.quiet)
        assertEquals(OWN_ORANGE, withItsOwn.selectedContent)
    }

    /**
     * The pair is the role's own, and not a text's colour that happens to be the same: on a role's strong colour,
     * the primary's among them, what is written is that colour's pair, which no text is written in.
     */
    @Test
    fun on_a_role_s_strong_colour_the_options_are_written_in_its_pair() = runComposeUiTest {
        lateinit var onInfo: SelectPaint
        lateinit var onPrimary: SelectPaint
        lateinit var chosenOnTheSurface: SelectPaint
        setContent {
            TestTheme {
                onInfo = SelectColors(container = LIGHT_THEME.info.color).orTheme()
                onPrimary = SelectColors(container = LIGHT_THEME.primary.color).orTheme()
                chosenOnTheSurface = SelectColors(selectedContainer = LIGHT_THEME.surface).orTheme()
            }
        }
        assertFalse(LIGHT_THEME.info.onColor == LIGHT_THEME.textPrimary, "the pair is a text's colour")
        assertEquals(LIGHT_THEME.info.onColor, onInfo.content)
        assertEquals(LIGHT_THEME.primary.onColor, onPrimary.content)
        // A chosen row filled with the theme's surface is a ground: what is written on it is a text.
        assertEquals(LIGHT_THEME.textPrimary, chosenOnTheSurface.selectedContent)
    }

    /** On a fill no role has, the theme's own colours are all there is to go by, unless what is written is given. */
    @Test
    fun a_fill_no_role_has_keeps_the_theme_s_colours_for_what_is_written() = runComposeUiTest {
        lateinit var onOwn: SelectPaint
        val sheer = OWN_AMBER.copy(alpha = 0.5f)
        lateinit var sheerOnOwn: SelectPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                onOwn = SelectColors(container = OWN_PURPLE, selectedContainer = OWN_TEAL).orTheme()
                sheerOnOwn = SelectColors(container = OWN_PURPLE, content = sheer).orTheme()
            }
        }
        assertEquals(TOLD_APART.textPrimary, onOwn.content)
        assertEquals(TOLD_APART.textPrimary, onOwn.quiet)
        assertEquals(TOLD_APART.textPrimary.copy(alpha = DISABLED_SHARE), onOwn.disabled)
        assertEquals(TOLD_APART.primary.onContainer, onOwn.selectedContent)
        // A share of a sheer colour is a share of what there is of it.
        assertEquals(sheer.copy(alpha = sheer.alpha * DISABLED_SHARE), sheerOnOwn.disabled)
    }

    @Test
    fun every_part_of_a_list_is_drawn_in_its_own_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredSelect(OWN) } }
        open()
        assertEquals(OWN_AMBER, inkOf("Documents", within = LIST))
        assertEquals(OWN_ORANGE, inkOf("Pictures", within = LIST))
        assertEquals(OWN_AMBER.copy(alpha = DISABLED_SHARE), inkOf("Archive", within = LIST))
        val list = drawnAs(LIST)
        assertTrue(list.shows(OWN_PURPLE), "the panel's fill")
        // The hairline runs along the panel's edges: in the middle of its top and of its start edge.
        assertClose(OWN_TEAL, list[list.width / 2, 1], "the hairline along the top")
        assertClose(OWN_TEAL, list[1, list.height / 2], "the hairline along the start")
        assertFalse(list.showsInsideItsCorners(LIGHT_THEME.surface), "the theme's surface is somewhere")
        assertFalse(list.showsInsideItsCorners(LIGHT_THEME.divider), "the theme's divider is somewhere")
        assertFalse(list.shows(LIGHT_THEME.primary.container), "the theme's fill for a chosen row is somewhere")
    }

    /**
     * The chosen option is marked by its row's fill and by a tick at the row's end, both in its own colours, and its
     * icon is in the same colour as its label. No other row has the fill or a tick.
     */
    @Test
    fun the_chosen_option_has_a_fill_and_a_tick_and_no_other_has() = runComposeUiTest {
        setContent { ColorPage { ColouredSelect(OWN) } }
        open()
        val chosen = drawnAs(PICTURES)
        // Near the row's start, before its icon: the row's own fill.
        assertClose(OWN_BROWN, chosen[PROBE_PX, chosen.height / 2], "the chosen row's fill")
        assertNotNull(chosen.boundsOf(OWN_ORANGE, within = chosen.whereTheIconIs()), "the chosen option's icon")
        assertNotNull(chosen.boundsOf(OWN_ORANGE, within = chosen.whereTheTickIs()), "the tick")
        assertFalse(chosen.shows(OWN_AMBER), "something in the chosen row is in the other options' colour")

        val other = drawnAs(DOCUMENTS)
        assertNotNull(other.boundsOf(OWN_AMBER, within = other.whereTheIconIs()), "an option's icon")
        assertEquals(null, other.boundsOf(OWN_AMBER, within = other.whereTheTickIs()), "a tick where nothing is chosen")

        // The row under the pointer that opened the list is tinted by it, whatever its fill: that a row which is not
        // chosen has no fill of its own is read in a row the pointer is not over.
        val last = drawnAs(ARCHIVE)
        assertClose(OWN_PURPLE, last[PROBE_PX, last.height / 2], "a row that is not chosen has a fill of its own")
    }

    /** Left to the theme, the panel is the theme's surface inside the theme's divider, and the chosen row the primary
     *  role's container with its pair on it. */
    @Test
    fun left_to_the_theme_the_list_is_drawn_in_the_theme_s_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredSelect(colors = null) } }
        open()
        val list = drawnAs(LIST)
        assertClose(LIGHT_THEME.surface, list[list.width / 2, HAIRLINE_PX * 3], "the fill")
        assertClose(LIGHT_THEME.divider, list[list.width / 2, 1], "the hairline along the top")
        assertEquals(LIGHT_THEME.textPrimary, inkOf("Documents", within = LIST))
        assertEquals(LIGHT_THEME.primary.onContainer, inkOf("Pictures", within = LIST))
        assertEquals(LIGHT_THEME.textDisabled, inkOf("Archive", within = LIST))
        // The box writes its choice as a field writes its text, whatever the row is written in.
        assertEquals(LIGHT_THEME.textPrimary, inkOf("Pictures", within = SELECT))
        val chosen = drawnAs(PICTURES)
        assertClose(LIGHT_THEME.primary.container, chosen[PROBE_PX, chosen.height / 2], "the chosen row's fill")
    }

    /** A list with nothing to show says so in the quiet colour: the theme's second text on the theme's surface. */
    @Test
    fun what_an_empty_list_says_is_in_the_quiet_colour() = runComposeUiTest {
        var colors: SelectColors? = null
        setContent {
            ColorPage {
                PantrixSelect(
                    options = emptyList<SelectOption<String>>(),
                    selected = null,
                    onSelect = {},
                    colors = colors,
                    tagKey = "folder"
                )
            }
        }
        open()
        assertEquals(LIGHT_THEME.textSecondary, inkOf("No options"))
    }

    /** The panel's corners are round: its hairline does not reach into them. */
    @Test
    fun the_panel_s_corners_are_round() = runComposeUiTest {
        setContent { ColorPage { ColouredSelect(OWN) } }
        open()
        val list = drawnAs(LIST)
        assertClose(OWN_TEAL, list[list.width / 2, 1], "the hairline at the top edge")
        assertFalse(list[1, 1] == OWN_TEAL, "the hairline is in the panel's corner")
        assertFalse(list[list.width - 2, list.height - 2] == OWN_TEAL, "the hairline is in the panel's far corner")
    }

    /** A hairline in a colour that is all transparent is none: the fill runs to the panel's edge. */
    @Test
    fun a_transparent_hairline_draws_none() = runComposeUiTest {
        setContent { ColorPage { ColouredSelect(SelectColors(container = OWN_PURPLE, border = Color.Transparent)) } }
        open()
        val list = drawnAs(LIST)
        assertClose(OWN_PURPLE, list[list.width / 2, 1], "the fill at the top edge")
    }

    /**
     * While its list is open the box is drawn as a field with the focus, wherever the focus is: with the focused
     * border's colour. Closed, and without the focus, it has the border of a field at rest again.
     */
    @Test
    fun while_its_list_is_open_the_box_is_drawn_as_a_field_with_the_focus() = runComposeUiTest {
        val box = TextFieldColors(border = OWN_TEAL, hoveredBorder = OWN_TEAL, focusedBorder = OWN_ORANGE)
        setContent { ColorPage { ColouredSelect(colors = null, fieldColors = box, options = ONE_FOLDER) } }
        waitForIdle()
        assertTrue(drawnAs(SELECT).shows(OWN_TEAL), "the box at rest has no border of its own")
        assertFalse(drawnAs(SELECT).shows(OWN_ORANGE), "the box at rest is drawn with the focus")

        open()
        assertTrue(drawnAs(SELECT).shows(OWN_ORANGE), "the box of an open list is drawn at rest")
        assertFalse(drawnAs(SELECT).shows(OWN_TEAL), "the box of an open list keeps its border at rest")
    }

    /**
     * A box with the focus is drawn as a field with the focus, before its list has opened and again once it has
     * closed: the focus is back on the field then, and the field shows it.
     */
    @Test
    fun once_its_list_has_closed_the_box_shows_the_focus_it_has_again() = runComposeUiTest {
        val box = TextFieldColors(border = OWN_TEAL, hoveredBorder = OWN_TEAL, focusedBorder = OWN_ORANGE)
        setKeyboardContent { ColorPage { ColouredSelect(colors = null, fieldColors = box, options = ONE_FOLDER) } }
        onNodeWithTag(SELECT).requestFocus()
        waitForIdle()
        assertTrue(drawnAs(SELECT).shows(OWN_ORANGE), "a box with the focus is drawn at rest")

        onNodeWithTag(SELECT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).assertIsFocused()
        assertTrue(drawnAs(SELECT).shows(OWN_ORANGE), "the box has the focus again and is drawn at rest")
        assertFalse(drawnAs(SELECT).shows(OWN_TEAL), "the box has the focus again and keeps its border at rest")
    }

    /**
     * The field a list is searched by is the list's and not the box's: it has no fill and no border of its own, what
     * is typed in it is in the options' colour, its lens is in the list's quiet colour, the words it shows while it
     * is empty are in a share of it on a fill, and the line under it is the hairline's.
     */
    @Test
    fun the_field_a_list_is_searched_by_is_drawn_in_the_list_s_colours() = runComposeUiTest {
        val box = TextFieldColors(
            container = OWN_BROWN,
            text = OWN_PINK,
            placeholder = OWN_PINK,
            icon = OWN_PINK,
            border = OWN_ORANGE,
            hoveredBorder = OWN_ORANGE,
            focusedBorder = OWN_ORANGE
        )
        val list = SelectColors(container = OWN_PURPLE, content = OWN_AMBER, border = OWN_TEAL)
        setKeyboardContent {
            ColorPage {
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = null,
                    onSelect = {},
                    searchable = true,
                    searchPlaceholder = "Find a folder",
                    style = SelectStyle(elevation = 0.dp),
                    colors = list,
                    fieldColors = box,
                    tagKey = "folder"
                )
            }
        }
        open()
        val empty = drawnAs(SEARCH)
        assertFalse(empty.shows(OWN_BROWN), "the field has the box's fill")
        assertFalse(empty.shows(OWN_ORANGE), "the field has the box's border")
        assertFalse(empty.shows(OWN_PINK), "something of the field is in the box's colours")
        // On a fill of the caller's the quiet colour is the options' own.
        assertNotNull(empty.boundsOf(OWN_AMBER, within = empty.whereTheLensIs()), "no lens in the list's colour")
        // The words of the empty field are a share of it, told from what is typed.
        assertNull(empty.boundsOf(OWN_AMBER, within = empty.whereTheWordsAre()), "words in the options' whole colour")
        val hint = OWN_AMBER.copy(alpha = 0.7f).compositeOver(OWN_PURPLE)
        assertNotNull(empty.boundsOf(hint, within = empty.whereTheWordsAre()), "no words in the empty field")

        // The line under the field, in the middle of the panel's width: clear of the hairline around the panel.
        val panel = drawnAs(LIST)
        val under = (bounds(SEARCH).bottom - bounds(LIST).top).toInt() + HAIRLINE_PX / 2
        assertClose(OWN_TEAL, panel[panel.width / 2, under], "the line under the field")

        onNodeWithTag(SEARCH).requestFocus()
        onNodeWithTag(SEARCH).performTextInput("x")
        waitForIdle()
        val typedIn = drawnAs(SEARCH)
        assertFalse(typedIn.shows(OWN_ORANGE), "the field with the focus has the box's border")
        assertFalse(typedIn.shows(OWN_PINK), "what is typed is in the box's colour")
        assertEquals(OWN_AMBER, onNodeWithTag(SEARCH).textLayout().layoutInput.style.color)
    }

    /**
     * On a fill the theme's line would not read: the hairline around the panel, and the line that parts the rows
     * from the field they are searched by, are a share of the options' colour, drawn over the fill.
     */
    @Test
    fun on_a_fill_the_hairline_and_the_line_by_the_field_are_a_share_of_the_options_colour() = runComposeUiTest {
        val info = TOLD_APART.info
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = null,
                    onSelect = {},
                    searchable = true,
                    style = SelectStyle(elevation = 0.dp),
                    colors = SelectColors(container = info.container),
                    tagKey = "folder"
                )
            }
        }
        open()
        val shared = info.onContainer.asALine().compositeOver(info.container)
        val panel = drawnAs(LIST)
        assertClose(shared, panel[panel.width / 2, 1], "the hairline along the top")
        val under = (bounds(SEARCH).bottom - bounds(LIST).top).toInt() + HAIRLINE_PX / 2
        assertClose(shared, panel[panel.width / 2, under], "the line under the field")
        assertFalse(panel.showsInsideItsCorners(TOLD_APART.divider), "the theme's line on a fill")
    }

    /**
     * Above its box a list has its field at its bottom edge, next to the box, and the line that parts the field from
     * the rows is over the field: under it there is the panel's own hairline and no second line.
     */
    @Test
    fun above_its_box_the_line_is_between_the_rows_and_the_field() = runComposeUiTest {
        val list = SelectColors(container = OWN_PURPLE, content = OWN_AMBER, border = OWN_TEAL)
        setContent {
            ColorPage {
                // The page's window is 192dp tall: under a box this low there is no room for a row, above it there is.
                Spacer(Modifier.height(LOW_ON_THE_PAGE.dp))
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = null,
                    onSelect = {},
                    searchable = true,
                    style = SelectStyle(elevation = 0.dp),
                    colors = list,
                    tagKey = "folder"
                )
            }
        }
        open()
        assertTrue(bounds(LIST).bottom <= bounds(SELECT).top, "the list is not above its box")
        val panel = drawnAs(LIST)
        val fieldTop = (bounds(SEARCH).top - bounds(LIST).top).toInt()
        assertClose(OWN_TEAL, panel[panel.width / 2, fieldTop - HAIRLINE_PX / 2], "the line over the field")
        assertClose(OWN_PURPLE, panel[panel.width / 2, fieldTop - HAIRLINE_PX - HAIRLINE_PX / 2], "over that line")
    }

    /** The box's own colours are a text field's: what is chosen is written in its text colour, as a field's text is. */
    @Test
    fun the_box_takes_a_text_field_s_colours() = runComposeUiTest {
        val box = TextFieldColors(container = OWN_PURPLE, text = OWN_AMBER, icon = OWN_PINK, border = OWN_TEAL)
        setContent { ColorPage { ColouredSelect(colors = null, fieldColors = box) } }
        assertEquals(OWN_AMBER, inkOf("Pictures"))
        val drawn = drawnAs(SELECT)
        assertTrue(drawn.shows(OWN_PURPLE), "the box's fill")
        assertTrue(drawn.shows(OWN_PINK), "the chevron")
    }

    /**
     * The search field has a lens before what is typed in it. Left to the theme, what is typed is in the first
     * text colour and the lens in the second, so that once something is typed the lens is all that is in the second
     * colour at the field's start.
     */
    @Test
    fun the_search_field_has_a_lens_before_what_is_typed() = runComposeUiTest {
        setKeyboardContent {
            ColorPage {
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = null,
                    onSelect = {},
                    searchable = true,
                    style = SelectStyle(elevation = 0.dp),
                    tagKey = "folder"
                )
            }
        }
        open()
        onNodeWithTag(SEARCH).requestFocus()
        onNodeWithTag(SEARCH).performTextInput("x")
        waitForIdle()
        val typedIn = drawnAs(SEARCH)
        assertNotNull(typedIn.boundsOf(LIGHT_THEME.textSecondary, within = typedIn.whereTheLensIs()), "no lens")
    }

    /**
     * The panel is as wide as its list whatever it holds: a list with no options has the line that says so, which is
     * as wide as its words, and the panel's hairline is still at the list's far edge.
     */
    @Test
    fun the_panel_of_a_list_with_no_options_is_as_wide_as_the_list() = runComposeUiTest {
        setContent { ColorPage { ColouredSelect(colors = OWN, options = emptyList()) } }
        open()
        val list = drawnAs(LIST)
        assertClose(OWN_TEAL, list[list.width - 2, list.height / 2], "the hairline at the list's far edge")
        assertClose(OWN_PURPLE, list[list.width - PROBE_PX, list.height / 2], "the panel's fill near its far edge")
    }

    /** A select that is disabled writes its choice in the colour of what is disabled. */
    @Test
    fun a_disabled_box_writes_its_choice_in_the_disabled_colour() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = "pictures",
                    onSelect = {},
                    enabled = false,
                    tagKey = "folder"
                )
            }
        }
        assertEquals(LIGHT_THEME.disabledContent, inkOf("Pictures"))
    }

    /** In a list that is searched the chosen row shows no ring until an arrow has put the mark on it. */
    @Test
    fun the_chosen_row_of_a_searched_list_shows_no_ring_by_itself() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = "pictures",
                    onSelect = {},
                    searchable = true,
                    style = SelectStyle(elevation = 0.dp),
                    tagKey = "folder"
                )
            }
        }
        open()
        assertFalse(drawnAs(PICTURES).shows(LIGHT_THEME.focusRing), "a ring in the chosen row")
    }

    /**
     * The chosen row's tick is as large as the style's icons are: in a list whose icons are larger than the theme's,
     * the tick is larger with them.
     */
    @Test
    fun the_tick_is_as_large_as_the_style_s_icons() = runComposeUiTest {
        val large = SelectStyle(elevation = 0.dp, iconSize = IconSizeSpec.Fixed(LARGE_ICON.dp))
        setContent {
            ColorPage {
                PantrixSelect(
                    options = ONE_FOLDER,
                    selected = "pictures",
                    onSelect = {},
                    style = large,
                    colors = OWN,
                    tagKey = "folder"
                )
            }
        }
        open()
        val row = drawnAs(PICTURES)
        // The tick alone is drawn in the row's last third: the star and the label are at its start.
        val tick = assertNotNull(
            row.boundsOf(OWN_ORANGE, within = IntRect(row.width * 2 / 3, 0, row.width, row.height)),
            "no tick"
        )
        // At 24dp a tick's lines are no wider than 96 pixels here; at the style's 40dp they are wider.
        assertTrue(tick.width > 96, "the tick is ${tick.width} px wide")
    }

    /**
     * A row with the keyboard's focus shows the focus ring inside itself: around it the ring would be cut by the
     * panel's edge and by the rows beside it.
     */
    @Test
    fun a_row_with_the_focus_shows_its_ring_inside_itself() = runComposeUiTest {
        setKeyboardContent { ColorPage { ColouredSelect(colors = null) } }
        onNodeWithTag(SELECT).requestFocus()
        onNodeWithTag(SELECT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertTrue(drawnAs(PICTURES).shows(LIGHT_THEME.focusRing), "no ring inside the row with the focus")
        assertFalse(drawnAs(DOCUMENTS).shows(LIGHT_THEME.focusRing), "a ring in a row without the focus")
    }

    /**
     * A row's ring is drawn on the list: the theme's ring on the theme's surface and on its own fill of the chosen
     * row, and on a list of the caller's colours the row's own ink, the chosen row's on its own fill.
     */
    @Test
    fun a_row_s_ring_is_the_theme_s_on_the_theme_s_list() = runComposeUiTest {
        setKeyboardContent { ColorPage(colors = TOLD_APART) { ColouredSelect(colors = null) } }
        assertEquals(listOf(TOLD_APART.focusRing, TOLD_APART.focusRing), ringsOfTheChosenRowAndTheOneOverIt())
    }

    @Test
    fun a_row_s_ring_is_the_row_s_ink_on_a_list_of_its_own_colour() = runComposeUiTest {
        setKeyboardContent { ColorPage(colors = TOLD_APART) { ColouredSelect(OWN) } }
        assertEquals(listOf(OWN_ORANGE, OWN_AMBER), ringsOfTheChosenRowAndTheOneOverIt())
    }

    /** The theme's fill of the chosen row on a list of another colour: nothing says the theme's ring reads there. */
    @Test
    fun the_chosen_row_s_ring_is_its_ink_on_a_list_of_its_own_colour_too() = runComposeUiTest {
        val own = SelectColors(container = OWN_PURPLE, content = OWN_AMBER)
        setKeyboardContent { ColorPage(colors = TOLD_APART) { ColouredSelect(own) } }
        assertEquals(listOf(TOLD_APART.primary.onContainer, OWN_AMBER), ringsOfTheChosenRowAndTheOneOverIt())
    }

    @Test
    fun the_chosen_row_s_ring_is_its_ink_on_a_fill_of_its_own_and_the_others_keep_the_theme_s() = runComposeUiTest {
        val own = SelectColors(selectedContainer = OWN_BROWN, selectedContent = OWN_ORANGE)
        setKeyboardContent { ColorPage(colors = TOLD_APART) { ColouredSelect(own) } }
        assertEquals(listOf(OWN_ORANGE, TOLD_APART.focusRing), ringsOfTheChosenRowAndTheOneOverIt())
    }

    /**
     * Opens the list by the keyboard, which puts the focus in the chosen row, and then goes a row up: what is drawn
     * at the start edge of each of the two rows while it has the focus, where a ring inside a row is.
     */
    private fun ComposeUiTest.ringsOfTheChosenRowAndTheOneOverIt(): List<Color> {
        onNodeWithTag(SELECT).requestFocus()
        onNodeWithTag(SELECT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        val chosen = drawnAs(PICTURES)
        val first = chosen[RING_PROBE_PX, chosen.height / 2]
        onNodeWithTag(PICTURES).performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        val over = drawnAs(DOCUMENTS)
        return listOf(first, over[RING_PROBE_PX, over.height / 2])
    }

    /** The chevron turns over while the list is open: what is drawn at the box's end is another picture. */
    @Test
    fun the_chevron_turns_over_while_the_list_is_open() = runComposeUiTest {
        val box = TextFieldColors(icon = OWN_PINK)
        setContent { ColorPage { ColouredSelect(colors = null, fieldColors = box, options = ONE_FOLDER) } }
        waitForIdle()
        val closed = assertNotNull(drawnAs(SELECT).pixelsIn(OWN_PINK), "no chevron in a closed box")
        open()
        val opened = assertNotNull(drawnAs(SELECT).pixelsIn(OWN_PINK), "no chevron in the box of an open list")
        assertTrue(closed != opened, "the chevron of an open list points as that of a closed one")
        // Closed it points down, at the list it opens: its lines meet at its lowest point.
        assertTrue(closed.pointsDown(), "the chevron of a closed box points up")
        assertFalse(opened.pointsDown(), "the chevron of an open list points down")

        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        assertEquals(closed, drawnAs(SELECT).pixelsIn(OWN_PINK), "the chevron has not turned back")
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.open() {
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
    }
}

/**
 * A select with one option of each kind in [colors], with no shadow to dim the page around its list: an option, the
 * chosen one, and one that cannot be chosen, each with an icon.
 */
@Composable
private fun ColouredSelect(
    colors: SelectColors?,
    fieldColors: TextFieldColors? = null,
    options: List<SelectOption<String>> = FOLDERS
) {
    PantrixSelect(
        options = options,
        selected = "pictures",
        onSelect = {},
        style = SelectStyle(elevation = 0.dp),
        colors = colors,
        fieldColors = fieldColors,
        tagKey = "folder"
    )
}

private val FOLDERS = listOf(
    SelectOption(value = "documents", label = "Documents", icon = PantrixIcons.Folder, tagKey = "documents"),
    SelectOption(value = "pictures", label = "Pictures", icon = PantrixIcons.Star, tagKey = "pictures"),
    SelectOption(value = "archive", label = "Archive", icon = PantrixIcons.Inbox, enabled = false, tagKey = "archive")
)

/**
 * The chosen folder alone: a list short enough to hang under its box on the colour page, where three rows are over
 * it, so that the whole box is seen while the list is open. It has no icon: the box shows the chosen option's icon in
 * the icon's colour, which would be read as a part of the chevron.
 */
private val ONE_FOLDER = FOLDERS.filter { it.value == "pictures" }.map {
    SelectOption(it.value, it.label, tagKey = it.tagKey)
}

/**
 * Whether a chevron drawn in these pixels points down: its two lines are closer in its lowest quarter, where they
 * meet, than in its highest.
 */
private fun Set<Pair<Int, Int>>.pointsDown(): Boolean {
    val top = minOf { it.second }
    val bottom = maxOf { it.second }
    val quarter = (bottom - top) / QUARTER
    return widthIn(bottom - quarter..bottom) < widthIn(top..top + quarter)
}

/** How far apart the leftmost and the rightmost of these pixels are in the [rows]. */
private fun Set<Pair<Int, Int>>.widthIn(rows: IntRange): Int {
    val across = filter { it.second in rows }.map { it.first }
    return across.max() - across.min()
}

/**
 * The places of every pixel drawn in [color], or null where there is none: what a shape in that colour looks like,
 * told from the same shape turned.
 */
private fun PixelMap.pixelsIn(color: Color): Set<Pair<Int, Int>>? {
    val pixels = mutableSetOf<Pair<Int, Int>>()
    for (y in 0 until height) {
        for (x in 0 until width) {
            if (this[x, y].isCloseTo(color)) pixels += x to y
        }
    }
    return pixels.ifEmpty { null }
}

/**
 * Whether anything of a panel's picture is drawn in [color], its four corners left out: outside its round corners the
 * picture shows what the list lies over, which on the colour page, too short for three rows under a box, is the box.
 */
private fun PixelMap.showsInsideItsCorners(color: Color): Boolean {
    val across = IntRect(0, CORNER_PX, width, height - CORNER_PX)
    val down = IntRect(CORNER_PX, 0, width - CORNER_PX, height)
    return boundsOf(color, within = across) != null || boundsOf(color, within = down) != null
}

/** The part of the search field's picture its lens is in: from its start to where its words begin. */
private fun PixelMap.whereTheLensIs(): IntRect = IntRect(0, 0, WORDS_START_PX, height)

/** The part of the search field's picture its words are in: after the lens, and before the button that empties it. */
private fun PixelMap.whereTheWordsAre(): IntRect = IntRect(WORDS_START_PX, 0, width - WORDS_START_PX, height)

/**
 * The part of a row's picture its icon is in: after the row's padding and as wide as an icon, by Android's style on
 * the colour page. The label begins a gap further on.
 */
private fun PixelMap.whereTheIconIs(): IntRect = IntRect(ICON_START_PX, 0, ICON_START_PX + ICON_PX, height)

/** The part of a row's picture a tick is in: as wide as an icon, before the padding at the row's end. */
private fun PixelMap.whereTheTickIs(): IntRect =
    IntRect(width - ICON_START_PX - ICON_PX, 0, width - ICON_START_PX, height)

/** What a list is drawn in when it is left to the theme whose colours are told apart. */
private val THEME = SelectPaint(
    container = TOLD_APART.surface,
    // A text's own colours on the theme's surface, and not what an icon or a mark is drawn in there.
    content = TOLD_APART.textPrimary,
    selectedContainer = TOLD_APART.primary.container,
    selectedContent = TOLD_APART.primary.onContainer,
    disabled = TOLD_APART.textDisabled,
    quiet = TOLD_APART.textSecondary,
    hint = TOLD_APART.textSecondary,
    // The line between sections, and not the edge of a control.
    border = TOLD_APART.divider,
    // The theme's ring, on the theme's surface and on its own fill of the chosen row.
    ring = TOLD_APART.focusRing,
    selectedRing = TOLD_APART.focusRing
)

/** Every colour a list takes, each one no theme has. */
private val OWN = SelectColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    selectedContainer = OWN_BROWN,
    selectedContent = OWN_ORANGE,
    border = OWN_TEAL
)

private const val QUARTER = 4

/** A pixel inside a row's ring at its start edge: the ring is 2dp wide there, 8 pixels on the colour page. */
private const val RING_PROBE_PX = 3

/** An icon size larger than any platform's own. */
private const val LARGE_ICON = 40

/** How far down the colour page a select stands with no room under it and room for its list above it. */
private const val LOW_ON_THE_PAGE = 114

private const val SELECT = "Select_folder"
private const val LIST = "SelectList_folder"
private const val SEARCH = "SelectSearch_folder"
private const val DOCUMENTS = "$SELECT.SelectOption_documents"
private const val PICTURES = "$SELECT.SelectOption_pictures"
private const val ARCHIVE = "$SELECT.SelectOption_archive"

/** How much of the options' colour one that cannot be chosen keeps on a fill for which the theme names no such text. */
private const val DISABLED_SHARE = 0.38f

/** The hairline on the colour page, where a dp is four pixels. */
private const val HAIRLINE_PX = 4

/** A square that holds a corner of the panel, whatever the theme's radius for it: 16dp. */
private const val CORNER_PX = 64

/** Where the search field's words begin in its picture: after its padding, its 24dp lens and the gap, 44dp in all. */
private const val WORDS_START_PX = 176

/** How far into a row its fill is read: clear of the ring a row with the focus has, and before its icon. */
private const val PROBE_PX = 40

/** Android's row there: 14dp from the panel's edge, the hairline counted in, before a 24dp icon. */
private const val ICON_START_PX = 52
private const val ICON_PX = 96
