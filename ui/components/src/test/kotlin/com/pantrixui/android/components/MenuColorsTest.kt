package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.overlay.menu.MenuColors
import com.pantrixui.android.components.overlay.menu.MenuPaint
import com.pantrixui.android.components.overlay.menu.MenuStyle
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.menu.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A menu's own colours. One that is set is what that part is drawn in, and one that is left out stays the theme's:
 * the surface, a text's colours for the rows, the danger colour for a row that deletes, and the divider for the
 * hairline around the panel.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MenuColorsTest {
    /**
     * On the theme's surface a row is written as a text is there: its label in the first text colour, its shortcut in
     * the second, and a row that cannot be chosen in the disabled text's, none of them in what a mark is drawn in.
     */
    @Test
    fun left_to_the_theme_a_menu_is_the_surface_and_its_rows_are_texts_on_it() = runComposeUiTest {
        lateinit var none: MenuPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: MenuColors? = null
                none = nothing.orTheme()
            }
        }
        assertEquals(THEME, none)
    }

    /** A row's colour, a destructive row's and the hairline's each change themselves alone. */
    @Test
    fun a_colour_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var content: MenuPaint
        lateinit var destructive: MenuPaint
        lateinit var border: MenuPaint
        lateinit var surface: MenuPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                content = MenuColors(content = OWN_AMBER).orTheme()
                destructive = MenuColors(destructive = OWN_ORANGE).orTheme()
                border = MenuColors(border = OWN_TEAL).orTheme()
                // The theme's own fill, given again, changes nothing.
                surface = MenuColors(container = TOLD_APART.surface).orTheme()
            }
        }
        // A chosen row with no fill of its own is written as the others are.
        assertEquals(THEME.copy(content = OWN_AMBER, selectedContent = OWN_AMBER), content)
        assertEquals(THEME.copy(destructive = OWN_ORANGE), destructive)
        assertEquals(THEME.copy(border = OWN_TEAL), border)
        assertEquals(THEME, surface)
    }

    /** On the theme's other ground a text is still a text, the second and the disabled one among them. */
    @Test
    fun a_fill_that_is_the_theme_s_background_keeps_the_text_colours() = runComposeUiTest {
        lateinit var onBackground: MenuPaint
        setContent {
            TestTheme(colors = TOLD_APART) { onBackground = MenuColors(container = TOLD_APART.background).orTheme() }
        }
        assertEquals(THEME.copy(container = TOLD_APART.background), onBackground)
    }

    /**
     * A fill that is one of the theme's role colours brings the colour the theme pairs with it for the rows: the
     * theme's text colours would not read there. A shortcut is in that colour too, and a row that cannot be chosen
     * and the hairline in a share of it each, for the theme names a second and a disabled text, and draws its line,
     * for its own grounds alone. What stands among the rows is given the rows' colour.
     */
    @Test
    fun a_fill_that_is_a_role_s_takes_the_rows_paired_with_it() = runComposeUiTest {
        lateinit var onRole: MenuPaint
        lateinit var onRoleWithItsOwnRows: MenuPaint
        setContent {
            TestTheme {
                onRole = MenuColors(container = LIGHT_THEME.primary.color).orTheme()
                onRoleWithItsOwnRows =
                    MenuColors(container = LIGHT_THEME.danger.container, content = OWN_AMBER).orTheme()
            }
        }
        val pair = LIGHT_THEME.primary.onColor
        assertEquals(pair, onRole.content)
        assertEquals(pair, onRole.shortcut)
        assertEquals(pair.copy(alpha = DISABLED_SHARE), onRole.disabled)
        assertEquals(LIGHT_THEME.danger.color, onRole.destructive)
        assertEquals(pair.asALine(), onRole.border)
        assertEquals(pair, onRole.amongTheRows)
        assertEquals(OWN_AMBER, onRoleWithItsOwnRows.content)
        assertEquals(OWN_AMBER, onRoleWithItsOwnRows.shortcut)
        assertEquals(OWN_AMBER.asALine(), onRoleWithItsOwnRows.border)
        assertEquals(OWN_AMBER, onRoleWithItsOwnRows.amongTheRows)
    }

    /**
     * A chosen row is filled only where it is told to be. A fill that is a role's colour brings the colour the theme
     * pairs with it, one no role has keeps the rows' own, and a colour given for the chosen row goes over both.
     */
    @Test
    fun a_chosen_row_s_fill_takes_what_the_theme_pairs_with_it() = runComposeUiTest {
        lateinit var onRole: MenuPaint
        lateinit var onOwn: MenuPaint
        lateinit var told: MenuPaint
        setContent {
            TestTheme {
                onRole = MenuColors(selectedContainer = LIGHT_THEME.primary.container).orTheme()
                onOwn = MenuColors(content = OWN_AMBER, selectedContainer = OWN_PURPLE).orTheme()
                told = MenuColors(selectedContainer = LIGHT_THEME.primary.container, selectedContent = OWN_TEAL)
                    .orTheme()
            }
        }
        assertEquals(LIGHT_THEME.primary.container, onRole.selectedContainer)
        assertEquals(LIGHT_THEME.primary.onContainer, onRole.selectedContent)
        assertEquals(OWN_AMBER, onOwn.selectedContent)
        assertEquals(OWN_TEAL, told.selectedContent)
    }

    /** On a fill no role has, the theme's first text colour is all there is to go by, unless the rows' is given. */
    @Test
    fun a_fill_no_role_has_keeps_the_text_colour_for_its_rows() = runComposeUiTest {
        lateinit var onOwn: MenuPaint
        setContent { TestTheme(colors = TOLD_APART) { onOwn = MenuColors(container = OWN_PURPLE).orTheme() } }
        assertEquals(TOLD_APART.textPrimary, onOwn.content)
        assertEquals(TOLD_APART.textPrimary, onOwn.shortcut)
        assertEquals(TOLD_APART.textPrimary.copy(alpha = DISABLED_SHARE), onOwn.disabled)
        assertEquals(TOLD_APART.textPrimary.asALine(), onOwn.border)
        assertEquals(TOLD_APART.textPrimary, onOwn.amongTheRows)
    }

    /**
     * A share of the rows' colour is a share of what there is of it: a row that cannot be chosen is sheerer than the
     * others where their colour is sheer already.
     */
    @Test
    fun on_a_fill_a_row_that_cannot_be_chosen_keeps_a_share_of_a_sheer_colour_too() = runComposeUiTest {
        val sheer = OWN_AMBER.copy(alpha = 0.5f)
        lateinit var onOwn: MenuPaint
        setContent {
            TestTheme { onOwn = MenuColors(container = OWN_PURPLE, content = sheer).orTheme() }
        }
        assertEquals(sheer, onOwn.content)
        assertEquals(sheer.copy(alpha = sheer.alpha * DISABLED_SHARE), onOwn.disabled)
        assertEquals(sheer.asALine(), onOwn.border, "the hairline on a fill written in a sheer colour")
    }

    /**
     * On a fill the theme's line would not read: the hairline around the panel and a line between two groups of rows
     * are a share of the rows' colour, drawn over the fill. The line is given no colour by who puts it there.
     */
    @Test
    fun on_a_fill_the_hairline_and_a_line_between_rows_are_a_share_of_the_rows_colour() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent {
            ColorPage(colors = TOLD_APART) { ColouredMenu(MenuColors(container = primary.color)) { TwoGroups() } }
        }
        val shared = primary.onColor.asALine().compositeOver(primary.color)
        val drawn = drawnAs(MENU)
        assertClose(shared, drawn[drawn.width / 2, 1], "the hairline along the top")
        assertClose(shared, drawn[1, drawn.height / 2], "the hairline along the start")
        val line = drawnAs(LINE)
        assertClose(shared, line[line.width / 2, line.height / 2], "the line between the two groups")
        assertFalse(drawn.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    /**
     * A fill no role has says nothing of what reads on it: the rows' colour is the caller's to give, and the lines
     * are told by it too. On the theme's own ground the theme's line reads, whatever colour the rows are given.
     */
    @Test
    fun a_line_between_rows_follows_the_rows_colour_on_a_fill_and_the_theme_on_a_ground() = runComposeUiTest {
        var colors by mutableStateOf(MenuColors(container = OWN_PURPLE, content = OWN_AMBER))
        setContent { ColorPage(colors = TOLD_APART) { ColouredMenu(colors) { TwoGroups() } } }
        val shared = OWN_AMBER.asALine().compositeOver(OWN_PURPLE)
        val onAFill = drawnAs(LINE)
        assertClose(shared, onAFill[onAFill.width / 2, onAFill.height / 2], "the line on a fill no role has")
        val panel = drawnAs(MENU)
        assertClose(shared, panel[panel.width / 2, 1], "the hairline there")

        colors = MenuColors(content = OWN_AMBER)
        waitForIdle()
        val onAGround = drawnAs(LINE)
        val theme = TOLD_APART.divider
        assertClose(theme, onAGround[onAGround.width / 2, onAGround.height / 2], "the line on the theme's ground")
        val ground = drawnAs(MENU)
        assertClose(theme, ground[ground.width / 2, 1], "the hairline there")
    }

    @Test
    fun every_part_of_a_menu_is_drawn_in_its_own_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredMenu(OWN) } }
        assertEquals(OWN_AMBER, inkOf("Rename"))
        assertEquals(OWN_AMBER, inkOf(SHORTCUT))
        assertEquals(OWN_ORANGE, inkOf("Delete"))
        assertEquals(OWN_AMBER.copy(alpha = DISABLED_SHARE), inkOf("Export"))
        val drawn = drawnAs(MENU)
        assertTrue(drawn.shows(OWN_PURPLE), "the panel's fill")
        // The hairline runs along the panel's edges: in the middle of its top and of its start edge.
        assertClose(OWN_TEAL, drawn[drawn.width / 2, 1], "the hairline along the top")
        assertClose(OWN_TEAL, drawn[1, drawn.height / 2], "the hairline along the start")
        val inside = drawn.outsideTheCorners(OVERLAY_CORNERS_PX)
        assertFalse(inside.any { it.isCloseTo(LIGHT_THEME.surface) }, "the theme's surface is somewhere")
        assertFalse(inside.any { it.isCloseTo(LIGHT_THEME.divider) }, "the theme's divider is somewhere")
    }

    /**
     * A row's icon is drawn in the row's colour, a destructive row's in the destructive one, and the icon of a row
     * that cannot be chosen in the disabled one: looked for where the icon is, before the label.
     */
    @Test
    fun an_icon_is_drawn_in_its_row_s_colour() = runComposeUiTest {
        setContent { ColorPage { ColouredMenu(MenuColors(content = OWN_AMBER, destructive = OWN_ORANGE)) } }
        val row = drawnAs(RENAME)
        assertNotNull(row.boundsOf(OWN_AMBER, within = row.whereTheIconIs()), "the icon of a row")
        val destructive = drawnAs(DELETE)
        assertNotNull(
            destructive.boundsOf(OWN_ORANGE, within = destructive.whereTheIconIs()),
            "the icon of a destructive row"
        )
        assertFalse(destructive.shows(OWN_AMBER), "something in a destructive row is in the rows' colour")
        val disabled = drawnAs(EXPORT)
        assertNotNull(
            disabled.boundsOf(LIGHT_THEME.textDisabled, within = disabled.whereTheIconIs()),
            "the icon of a row that cannot be chosen"
        )
        assertFalse(disabled.shows(OWN_AMBER), "something in a row that cannot be chosen is in the rows' colour")
    }

    /** Left to the theme, the panel is the theme's surface inside the theme's divider. */
    @Test
    fun left_to_the_theme_it_is_the_theme_s_surface_inside_a_hairline() = runComposeUiTest {
        setContent { ColorPage { ColouredMenu(colors = null) } }
        val drawn = drawnAs(MENU)
        assertClose(LIGHT_THEME.surface, drawn[drawn.width / 2, HAIRLINE_PX * 3], "the fill")
        assertClose(LIGHT_THEME.divider, drawn[drawn.width / 2, 1], "the hairline along the top")
        assertEquals(LIGHT_THEME.textPrimary, inkOf("Rename"))
        assertEquals(LIGHT_THEME.textSecondary, inkOf(SHORTCUT))
        assertEquals(LIGHT_THEME.danger.color, inkOf("Delete"))
        assertEquals(LIGHT_THEME.textDisabled, inkOf("Export"))
    }

    /**
     * A row's second line is in the shortcut's quieter colour, and in the disabled one where the row cannot be chosen.
     * The row holds both lines, and a screen reader hears the second after the label.
     */
    @Test
    fun a_row_s_second_line_is_in_the_shortcut_s_colour_and_the_disabled_one_where_it_cannot_be_chosen() =
        runComposeUiTest {
            setContent {
                ColorPage(colors = TOLD_APART) {
                    ColouredMenu(colors = null) {
                        PantrixMenuItem(text = "English", onClick = {}, supportingText = "/docs", tagKey = "en")
                        PantrixMenuItem(
                            text = "Türkçe",
                            onClick = {},
                            enabled = false,
                            tagKey = "tr",
                            supportingText = "/tr/docs"
                        )
                        PantrixMenuItem(text = "Plain", onClick = {}, tagKey = "plain")
                    }
                }
            }
            assertEquals(TOLD_APART.textPrimary, inkOf("English"))
            assertEquals(TOLD_APART.textSecondary, inkOf("/docs"))
            assertEquals(TOLD_APART.textDisabled, inkOf("/tr/docs"))
            val row = onNode(hasText("English") and hasClickAction())
            row.assertTextEquals("English", "/docs")
            val plain = onNode(hasText("Plain") and hasClickAction()).fetchSemanticsNode().boundsInRoot
            val label = onNodeWithText("English", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val second = onNodeWithText("/docs", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue(row.fetchSemanticsNode().boundsInRoot.height >= plain.height, "the row grows to hold both")
            assertTrue(label.bottom <= second.top, "the second line is under the label")
        }

    /**
     * A row's second line is set in the type it is given, and keeps the row's colours: a colour in that type is not
     * the line's, which stays quieter than the label, or disabled with the row.
     */
    @Test
    fun a_second_line_given_a_type_is_set_in_it_and_keeps_the_row_s_colours() = runComposeUiTest {
        lateinit var mono: TextStyle
        setContent {
            ColorPage(colors = TOLD_APART) {
                mono = PantrixTheme.typography.code.copy(color = Color.Magenta)
                ColouredMenu(colors = null) {
                    PantrixMenuItem(
                        text = "English",
                        onClick = {},
                        tagKey = "en",
                        supportingText = "/docs",
                        supportingTextStyle = mono
                    )
                    PantrixMenuItem(
                        text = "Türkçe",
                        onClick = {},
                        enabled = false,
                        tagKey = "tr",
                        supportingText = "/tr/docs",
                        supportingTextStyle = mono
                    )
                }
            }
        }
        val type = onNodeWithText("/docs", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(mono.fontFamily to mono.fontSize, type.fontFamily to type.fontSize, "the second line's type")
        assertEquals(TOLD_APART.textSecondary, inkOf("/docs"))
        assertEquals(TOLD_APART.textDisabled, inkOf("/tr/docs"))
    }

    /** A row that cannot be chosen is written in the disabled colour to its end: its shortcut is no key to press. */
    @Test
    fun a_row_that_cannot_be_chosen_has_its_shortcut_in_the_disabled_colour() = runComposeUiTest {
        setContent {
            ColorPage {
                ColouredMenu(colors = null) {
                    PantrixMenuItem(
                        text = "Export",
                        onClick = {},
                        shortcut = SHORTCUT,
                        enabled = false,
                        tagKey = "export"
                    )
                }
            }
        }
        assertEquals(LIGHT_THEME.textDisabled, inkOf("Export"))
        assertEquals(LIGHT_THEME.textDisabled, inkOf(SHORTCUT))
    }

    /** A row that cannot be chosen looks so whatever it would do: one that deletes is not left in the danger colour. */
    @Test
    fun a_destructive_row_that_cannot_be_chosen_looks_as_any_that_cannot() = runComposeUiTest {
        setContent {
            ColorPage {
                ColouredMenu(colors = null) {
                    PantrixMenuItem(
                        text = "Delete",
                        onClick = {},
                        icon = PantrixIcons.Close,
                        enabled = false,
                        destructive = true,
                        tagKey = "delete"
                    )
                }
            }
        }
        assertEquals(LIGHT_THEME.textDisabled, inkOf("Delete"))
        assertFalse(drawnAs(DELETE).shows(LIGHT_THEME.danger.color), "something in the row is in the danger colour")
    }

    /** A hairline in a colour that is all transparent is none: the fill runs to the panel's edge. */
    @Test
    fun a_transparent_hairline_draws_none() = runComposeUiTest {
        setContent { ColorPage { ColouredMenu(MenuColors(container = OWN_PURPLE, border = Color.Transparent)) } }
        val drawn = drawnAs(MENU)
        assertClose(OWN_PURPLE, drawn[drawn.width / 2, 1], "the fill at the top edge")
    }
}

/** A menu in [colors], with no shadow to dim the page around it. */
@Composable
private fun ColouredMenu(
    colors: MenuColors?,
    content: @Composable ColumnScope.() -> Unit = { OneRowOfEachKind() }
) {
    PantrixMenu(
        visible = true,
        onDismissRequest = {},
        anchor = { Box(Modifier.size(width = 100.dp, height = 24.dp).testTag("anchor")) },
        style = MenuStyle(elevation = 0.dp),
        colors = colors,
        tagKey = "actions",
        content = content
    )
}

/** A row with a shortcut, one that cannot be chosen and one that deletes, each with an icon. */
@Composable
private fun OneRowOfEachKind() {
    PantrixMenuItem(
        text = "Rename",
        onClick = {},
        icon = PantrixIcons.Info,
        shortcut = SHORTCUT,
        tagKey = "rename"
    )
    PantrixMenuItem(
        text = "Export",
        onClick = {},
        icon = PantrixIcons.Folder,
        enabled = false,
        tagKey = "export"
    )
    PantrixMenuItem(
        text = "Delete",
        onClick = {},
        icon = PantrixIcons.Close,
        destructive = true,
        tagKey = "delete"
    )
}

/** Two groups of a row each, and between them a line that is given no colour. */
@Composable
private fun TwoGroups() {
    PantrixMenuItem(text = "Rename", onClick = {}, tagKey = "rename")
    PantrixDivider(modifier = Modifier.testTag(LINE))
    PantrixMenuItem(text = "Delete", onClick = {}, destructive = true, tagKey = "delete")
}

/**
 * The part of a row's picture its icon is in: after the row's padding and as wide as an icon, by Android's style on
 * the colour page. The label begins a gap further on.
 */
private fun PixelMap.whereTheIconIs(): IntRect = IntRect(ICON_START_PX, 0, ICON_START_PX + ICON_PX, height)

/** What a menu is drawn in when it is left to the theme whose colours are told apart. */
private val THEME = MenuPaint(
    container = TOLD_APART.surface,
    // A text's own colours on the theme's surface, and not what an icon or a mark is drawn in there.
    content = TOLD_APART.textPrimary,
    shortcut = TOLD_APART.textSecondary,
    destructive = TOLD_APART.danger.color,
    disabled = TOLD_APART.textDisabled,
    // The line between sections, and not the edge of a control.
    border = TOLD_APART.divider,
    // On the theme's surface a line and a text among the rows have their own colours.
    amongTheRows = Color.Unspecified,
    // A chosen row has no fill of its own, and is written as the others are.
    selectedContainer = Color.Unspecified,
    selectedContent = TOLD_APART.textPrimary
)

/** Every colour a menu takes, each one no theme has. */
private val OWN = MenuColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    destructive = OWN_ORANGE,
    border = OWN_TEAL
)

private const val MENU = "Menu_actions"
private const val RENAME = "$MENU.MenuItem_rename"
private const val EXPORT = "$MENU.MenuItem_export"
private const val DELETE = "$MENU.MenuItem_delete"
private const val SHORTCUT = "Ctrl+R"
private const val LINE = "line"

/** How much of the rows' colour a row that cannot be chosen keeps on a fill for which the theme names no such text. */
private const val DISABLED_SHARE = 0.38f

/** The hairline on the colour page, where a dp is four pixels. */
private const val HAIRLINE_PX = 4

/** Android's row there: 12dp before a 24dp icon. */
private const val ICON_START_PX = 48
private const val ICON_PX = 96
