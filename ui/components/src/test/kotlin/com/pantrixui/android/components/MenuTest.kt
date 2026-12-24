package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.menu.MenuColors
import com.pantrixui.android.components.overlay.menu.MenuStyle
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.pressOutsideThePopup
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A menu: a list of actions in a panel beside the control they belong to. Here is what it does that the shell it
 * shares with the popover does not: its rows, how the keyboard walks them, how a row that is chosen closes it, and how
 * wide and tall the panel and its rows are. Where the panel is placed and how it enters and leaves are the shell's,
 * tested with the popover.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the menu and its rows, in the app's window and in its own.
class MenuTest {
    @Test
    fun a_menu_that_is_not_shown_composes_its_anchor_alone() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu(visible = false) } } }
        onNodeWithTag(ANCHOR).assertExists()
        onNodeWithTag(MENU).assertDoesNotExist()
        onNodeWithTag(RENAME).assertDoesNotExist()
    }

    /**
     * A row says what it does and nothing about the menu: choosing one asks the menu to close, and then tells the
     * row. In that order, so that what the row starts, a dialog or another page, finds the menu already on its way
     * out.
     */
    @Test
    fun choosing_a_row_asks_the_menu_to_close_and_then_tells_the_row() = runComposeUiTest {
        val happened = mutableListOf<String>()
        setContent {
            TestTheme { OnThePage { RowMenu(onDismissRequest = { happened += ASKED_TO_CLOSE }, chosen = happened) } }
        }
        onNodeWithTag(DUPLICATE).performClick()
        assertEquals(listOf(ASKED_TO_CLOSE, "duplicate"), happened)
    }

    /**
     * Among rows that each choose one thing, the one in effect is selected: a check at its end, in its label's colour,
     * and a screen reader told so. The other rows are told nothing of it, and choosing one of them moves the check.
     */
    @Test
    fun the_choice_in_effect_is_selected_with_a_check_at_its_end_and_choosing_another_moves_it() = runComposeUiTest {
        var language by mutableStateOf("tr")
        setContent {
            TestTheme {
                OnThePage {
                    RowMenu {
                        Choice("Türkçe", key = "tr", chosen = language) { language = it }
                        Choice("English", key = "en", chosen = language) { language = it }
                    }
                }
            }
        }
        val selected = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
        val untold = SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected)
        onNodeWithTag(TURKISH).assert(selected)
        onNodeWithTag(ENGLISH).assert(untold)
        val ink = inkOf("Türkçe")
        assertTrue(drawnAs(TURKISH).atTheEnd().countOf(ink) > 0, "a check at the chosen row's end")
        assertEquals(0, drawnAs(ENGLISH).atTheEnd().countOf(ink), "none at the other's")
        onNodeWithTag(ENGLISH).performClick()
        waitForIdle()
        assertEquals("en", language)
        onNodeWithTag(ENGLISH).assert(selected)
        onNodeWithTag(TURKISH).assert(untold)
        assertEquals(0, drawnAs(TURKISH).atTheEnd().countOf(ink), "the check has left the row")
        assertTrue(drawnAs(ENGLISH).atTheEnd().countOf(ink) > 0, "and stands at the chosen one's end")
    }

    /**
     * A menu drawn as a design draws its rows inside the panel: the room its style gives at the panel's sides, each
     * row in its corners, the chosen one filled and written in what the theme pairs with its fill, every label in the
     * style's type, and no check where the fill alone tells the choice. A screen reader is still told it.
     */
    @Test
    fun a_chosen_row_stands_inside_the_panel_filled_in_its_corners_and_set_in_the_style_s_type() = runComposeUiTest {
        var fill = Color.Unspecified
        var ink = Color.Unspecified
        var surface = Color.Unspecified
        lateinit var type: TextStyle
        setContent {
            TestTheme {
                fill = PantrixTheme.colors.primary.container
                ink = PantrixTheme.colors.primary.onContainer
                surface = PantrixTheme.colors.surface
                type = PantrixTheme.typography.footnote
                OnThePage {
                    RowMenu(
                        style = MenuStyle(
                            elevation = 0.dp,
                            horizontalPadding = INSET.dp,
                            itemShape = ShapeRole.Small,
                            labelRole = TypeRole.Footnote,
                            labelWeight = FontWeight.Bold,
                            checksSelected = false
                        ),
                        colors = MenuColors(selectedContainer = fill)
                    ) {
                        Choice("Türkçe", key = "tr", chosen = "tr") {}
                        Choice("English", key = "en", chosen = "tr") {}
                    }
                }
            }
        }
        val menu = menu()
        listOf(TURKISH, ENGLISH).forEach { tag ->
            assertEquals(menu.left + dp(HAIRLINE + INSET), row(tag).left, "where $tag starts")
            assertEquals(menu.right - dp(HAIRLINE + INSET), row(tag).right, "where $tag ends")
        }
        val chosen = drawnAs(TURKISH)
        // Clear of the label and of the ring the row the menu opens on has inside its edge.
        val clear = chosen.width - dp(INSET * 2).toInt() to chosen.height / 2
        assertTrue(chosen[clear.first, clear.second].isCloseTo(fill), "the chosen row is filled")
        assertTrue(chosen[0, 0].isCloseTo(surface), "out of its corner the panel shows")
        assertTrue(drawnAs(ENGLISH)[clear.first, clear.second].isCloseTo(surface), "the other row is not filled")
        assertEquals(ink, inkOf("Türkçe"))
        assertEquals(0, chosen.atTheEnd().countOf(ink), "no check at the chosen row's end")
        onNodeWithTag(TURKISH).assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        val label = onNodeWithText("English", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(type.fontSize to FontWeight.Bold, label.fontSize to label.fontWeight, "the style's type")
    }

    /**
     * A row given a type of its own is set in it, over the style's. A colour in that type writes a row that can be
     * chosen, a quieter action, and not a chosen row, which keeps the colour that reads on its fill.
     */
    @Test
    fun a_row_given_a_type_is_set_in_it() = runComposeUiTest {
        lateinit var heavy: TextStyle
        setContent {
            TestTheme {
                heavy = PantrixTheme.typography.title.copy(fontWeight = FontWeight.ExtraBold, color = Color.Magenta)
                OnThePage {
                    RowMenu(style = MenuStyle(labelWeight = FontWeight.SemiBold)) {
                        PantrixMenuItem(
                            text = "Pantrix",
                            onClick = {},
                            selected = true,
                            textStyle = heavy,
                            tagKey = "tr"
                        )
                        PantrixMenuItem(text = "Acme", onClick = {}, tagKey = "en")
                        PantrixMenuItem(text = "New", onClick = {}, textStyle = heavy, tagKey = "new")
                    }
                }
            }
        }
        val own = onNodeWithText("Pantrix", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(heavy.fontSize to FontWeight.ExtraBold, own.fontSize to own.fontWeight, "the row's own type")
        assertTrue(inkOf("Pantrix") != Color.Magenta, "the chosen row's colour, not the type's")
        assertEquals(Color.Magenta, inkOf("New"), "the type's colour on a row that can be chosen")
        val usual = onNodeWithText("Acme", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(FontWeight.SemiBold, usual.fontWeight, "the style's weight on the others")
    }

    /** The menu is asked to close as the caller says now, and not as it said when the menu opened. */
    @Test
    fun a_row_asks_the_menu_to_close_as_the_caller_says_now() = runComposeUiTest {
        val happened = mutableListOf<String>()
        var later by mutableStateOf(false)
        setContent {
            TestTheme {
                OnThePage {
                    RowMenu(onDismissRequest = if (later) ({ happened += "later" }) else ({ happened += "first" }))
                }
            }
        }
        later = true
        waitForIdle()
        onNodeWithTag(DUPLICATE).performClick()
        assertEquals(listOf("later"), happened)
    }

    /** The menu never hides itself: it stays until the caller says it is not shown. */
    @Test
    fun the_menu_stays_until_the_caller_hides_it() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { TestTheme { OnThePage { RowMenu(visible = visible) } } }
        onNodeWithTag(DUPLICATE).performClick()
        onNodeWithTag(MENU).assertExists()

        visible = false
        waitForIdle()
        onNodeWithTag(MENU).assertDoesNotExist()
    }

    @Test
    fun a_row_that_cannot_be_chosen_takes_no_press_and_asks_nothing() = runComposeUiTest {
        val happened = mutableListOf<String>()
        setContent {
            TestTheme { OnThePage { RowMenu(onDismissRequest = { happened += ASKED_TO_CLOSE }, chosen = happened) } }
        }
        onNodeWithTag(EXPORT).assertIsNotEnabled()
        onNodeWithTag(EXPORT).performTouchInput { click() }
        assertEquals(emptyList(), happened)
    }

    @Test
    fun escape_and_a_press_outside_ask_to_close() = runComposeUiTest {
        var asked = 0
        setKeyboardContent { TestTheme { OnThePage { RowMenu(onDismissRequest = { asked++ }) } } }
        onNodeWithTag(RENAME).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, asked)
        pressOutsideThePopup()
        assertEquals(2, asked)
        onNodeWithTag(MENU).assertExists()
    }

    /** A row outside a menu has no menu to close. It is drawn as the theme draws a menu's row, and is chosen. */
    @Test
    fun a_row_outside_a_menu_is_chosen_all_the_same() = runComposeUiTest {
        var chosen = 0
        setContent {
            TestTheme { PantrixMenuItem(text = "Rename", onClick = { chosen++ }, tagKey = "rename") }
        }
        onNodeWithTag("MenuItem_rename").performClick()
        assertEquals(1, chosen)
        assertEquals(dp(ANDROID_ROW), row("MenuItem_rename").height)
    }

    // The keyboard.

    @Test
    fun opened_by_the_keyboard_its_first_row_has_the_focus() = runComposeUiTest {
        setKeyboardContent { TestTheme { OnThePage { RowMenu() } } }
        waitForIdle()
        onNodeWithTag(RENAME).assertIsFocused()
    }

    /**
     * An arrow down goes to the next row and an arrow up to the previous one, past a row that cannot be chosen, and
     * round: from the last row down to the first, and from the first up to the last.
     */
    @Test
    fun the_arrows_walk_the_rows_and_go_round() = runComposeUiTest {
        setKeyboardContent { TestTheme { OnThePage { RowMenu() } } }
        waitForIdle()
        press(Key.DirectionDown)
        onNodeWithTag(DUPLICATE).assertIsFocused()
        press(Key.DirectionDown)
        onNodeWithTag(DELETE).assertIsFocused()
        press(Key.DirectionDown)
        onNodeWithTag(RENAME).assertIsFocused()

        press(Key.DirectionUp)
        onNodeWithTag(DELETE).assertIsFocused()
        press(Key.DirectionUp)
        onNodeWithTag(DUPLICATE).assertIsFocused()
    }

    /**
     * Home and End go to the first row and the last from wherever the focus is, and not one row on or back: among
     * more rows than the panel shows, to rows that are out of view.
     */
    @Test
    fun home_and_end_go_to_the_first_row_and_the_last() = runComposeUiTest {
        setKeyboardContent { TestTheme { OnThePage(at = NEAR_THE_TOP) { RowMenu { ManyRows() } } } }
        waitForIdle()
        press(Key.DirectionDown)
        press(Key.DirectionDown)
        onNodeWithTag(rowOf(2)).assertIsFocused()

        press(Key.MoveEnd)
        onNodeWithTag(rowOf(LAST_OF_MANY)).assertIsFocused()
        press(Key.DirectionUp)
        press(Key.DirectionUp)
        onNodeWithTag(rowOf(LAST_OF_MANY - 2)).assertIsFocused()
        press(Key.MoveHome)
        onNodeWithTag(rowOf(0)).assertIsFocused()
        onNodeWithTag(rowOf(0)).assertIsDisplayed()
    }

    /**
     * Home and End start from the panel itself, which is no stop of the keyboard's, and leave it none behind them:
     * Tab still finds the rows alone.
     */
    @Test
    fun after_home_and_end_the_panel_is_still_no_stop() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        waitForIdle()
        press(Key.MoveEnd)
        onNodeWithTag(DELETE).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(RENAME).assertIsFocused()

        press(Key.MoveHome)
        onNodeWithTag(RENAME).assertIsFocused()
        onNodeWithTag(RENAME).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag(DELETE).assertIsFocused()
    }

    /** The rows are the only stops in the panel, so Tab walks them too, and stays in the menu. */
    @Test
    fun tab_walks_the_rows_and_stays_in_the_menu() = runComposeUiTest {
        setKeyboardContent { TestTheme { OnThePage { RowMenu(anchor = { MoreButton() }) } } }
        waitForIdle()
        press(Key.Tab)
        onNodeWithTag(DUPLICATE).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(DELETE).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(RENAME).assertIsFocused()
        onNodeWithTag(RENAME).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag(DELETE).assertIsFocused()
    }

    @Test
    fun enter_and_the_space_bar_choose_the_row_that_has_the_focus() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setKeyboardContent { TestTheme { OnThePage { RowMenu(chosen = chosen) } } }
        waitForIdle()
        press(Key.Enter)
        press(Key.DirectionDown)
        press(Key.Spacebar)
        assertEquals(listOf("rename", "duplicate"), chosen)
    }

    /**
     * The keys that walk the rows are the menu's and go no further: a page under it would scroll for them, and a host
     * would hear them as its own. Any other key is not the menu's.
     */
    @Test
    fun a_key_that_walks_the_rows_goes_no_further_and_another_does() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setContent { TestTheme { OnThePage { RowMenu(modifier = Modifier.hearingKeys(passedOn)) } } }
        waitForIdle()
        listOf(Key.DirectionDown, Key.DirectionUp, Key.MoveEnd, Key.MoveHome).forEach { press(it) }
        assertEquals(emptyList(), passedOn)

        press(Key.A)
        press(Key.DirectionRight)
        assertEquals(listOf(Key.A, Key.DirectionRight), passedOn)
    }

    /** The lifting of a key walks nothing: one press of an arrow is one row. */
    @Test
    fun one_press_of_an_arrow_is_one_row() = runComposeUiTest {
        setKeyboardContent { TestTheme { OnThePage { RowMenu() } } }
        waitForIdle()
        onNodeWithTag(RENAME).performKeyInput { keyDown(Key.DirectionDown) }
        onNodeWithTag(DUPLICATE).assertIsFocused()
        onNodeWithTag(DUPLICATE).performKeyInput { keyUp(Key.DirectionDown) }
        onNodeWithTag(DUPLICATE).assertIsFocused()
    }

    /**
     * Once the menu has closed, a keyboard user is back on the control that opened it: they left it to reach the
     * rows.
     */
    @Test
    fun closed_by_the_keyboard_the_focus_is_back_on_the_anchor() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    RowMenu(visible = visible, onDismissRequest = { visible = false }, anchor = { MoreButton() })
                }
            }
        }
        waitForIdle()
        onNodeWithTag(RENAME).assertIsFocused()
        press(Key.DirectionDown)
        press(Key.Enter)
        waitForIdle()
        onNodeWithTag(MENU).assertDoesNotExist()
        onNodeWithTag(MORE).assertIsFocused()
    }

    /**
     * A menu that a touch or a click opened shows no focus on any row. A key reaches nothing where nothing has the
     * focus, so the panel holds it, and the first key that walks the rows brings the keyboard into use on a row: the
     * first for an arrow down, and from there the arrows go on as they do.
     */
    @Test
    fun opened_by_a_touch_no_row_has_the_focus_and_an_arrow_down_starts_at_the_first() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        setContent {
            TestTheme {
                inputMode = LocalInputModeManager.current
                InTouchMode()
                OnThePage { RowMenu() }
            }
        }
        waitForIdle()
        listOf(RENAME, DUPLICATE, DELETE).forEach { onNodeWithTag(it).assertIsNotFocused() }
        assertEquals(InputMode.Touch, inputMode.inputMode)

        press(Key.DirectionDown)
        onNodeWithTag(RENAME).assertIsFocused()
        // The menu's window has left touch mode, and the device's other windows with it.
        assertFalse(windowIsInTouchMode(RENAME), "the menu's window is still in touch mode")
        press(Key.DirectionDown)
        onNodeWithTag(DUPLICATE).assertIsFocused()
    }

    @Test
    fun opened_by_a_touch_an_arrow_up_starts_at_the_last_row() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { RowMenu() }
            }
        }
        waitForIdle()
        press(Key.DirectionUp)
        onNodeWithTag(DELETE).assertIsFocused()
        press(Key.DirectionUp)
        onNodeWithTag(DUPLICATE).assertIsFocused()
    }

    @Test
    fun opened_by_a_touch_home_starts_at_the_first_row() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { RowMenu() }
            }
        }
        waitForIdle()
        press(Key.MoveHome)
        onNodeWithTag(RENAME).assertIsFocused()
    }

    @Test
    fun opened_by_a_touch_end_starts_at_the_last_row() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { RowMenu() }
            }
        }
        waitForIdle()
        press(Key.MoveEnd)
        onNodeWithTag(DELETE).assertIsFocused()
    }

    /**
     * While the keyboard is in use the panel is no stop of its own: Tab that brings the keyboard into a menu opened
     * by a touch lands on the first row, and going round passes the rows alone.
     */
    @Test
    fun opened_by_a_touch_tab_brings_the_keyboard_to_the_first_row_and_the_panel_is_no_stop() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { RowMenu() }
            }
        }
        waitForIdle()
        pressAsTheWindowDoes(MENU, KeyEvent.KEYCODE_TAB)
        onNodeWithTag(RENAME).assertIsFocused()
        press(Key.Tab)
        press(Key.Tab)
        onNodeWithTag(DELETE).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(RENAME).assertIsFocused()
    }

    /** Escape closes a menu that a touch opened as well: the panel that holds the focus hands the key on. */
    @Test
    fun opened_by_a_touch_escape_still_asks_to_close() = runComposeUiTest {
        var asked = 0
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { RowMenu(onDismissRequest = { asked++ }) }
            }
        }
        waitForIdle()
        press(Key.Escape)
        assertEquals(1, asked)
    }

    // The panel and its rows.

    /**
     * A menu hangs from what opened it. Told nothing of where to be, it is below its anchor, the style's gap away,
     * their start edges in line.
     */
    @Test
    fun left_to_itself_it_hangs_below_its_anchor_from_the_anchor_s_start_edge() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixMenu(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(ANCHOR)) },
                        tagKey = "actions"
                    ) {
                        PantrixMenuItem(text = "Rename", onClick = {}, tagKey = "rename")
                    }
                }
            }
        }
        assertEquals(anchor().bottom + dp(ANDROID_GAP), menu().top)
        assertEquals(anchor().left, menu().left)
    }

    @Test
    fun it_sits_and_lines_up_as_it_is_asked_to() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage(at = LOW_IN_THE_WINDOW) { RowMenu(side = PopoverSide.Top, alignment = PopoverAlignment.End) }
            }
        }
        assertEquals(anchor().top - dp(ANDROID_GAP), menu().bottom)
        assertEquals(anchor().right, menu().right)
    }

    @Test
    fun in_a_right_to_left_layout_it_hangs_from_the_anchor_s_right_edge_and_a_row_starts_at_the_right() =
        runComposeUiTest {
            setContent { TestTheme(locale = PantrixLocale.Arabic) { OnThePage { RowMenu() } } }
            assertEquals(anchor().right, menu().right)
            val row = row(DUPLICATE)
            val label = shown("Duplicate")
            val shortcut = shown(SHORTCUT)
            assertEquals(row.right - dp(ANDROID_ROW_PADDING), label.right)
            assertEquals(row.left + dp(ANDROID_ROW_PADDING), shortcut.left)
        }

    /**
     * The panel is as wide as its widest row asks to be, and every row reaches from one edge of the panel to the
     * other, inside the hairline around it: so does what shows a row is under a pointer or has the focus.
     */
    @Test
    fun it_is_as_wide_as_its_widest_row_and_every_row_is_as_wide_as_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        val menu = menu()
        assertTrue(menu.width > dp(ANDROID_MIN_WIDTH), "the panel is at its narrowest: ${menu.width}")
        assertTrue(menu.width < dp(ANDROID_MAX_WIDTH), "the panel is at its widest: ${menu.width}")
        listOf(RENAME, DUPLICATE, EXPORT, DELETE).forEach { tag ->
            assertEquals(menu.left + dp(HAIRLINE), row(tag).left, "where $tag starts")
            assertEquals(menu.right - dp(HAIRLINE), row(tag).right, "where $tag ends")
        }
        // The widest row is the one with a shortcut after its label: nothing is left over in it.
        val row = row(DUPLICATE)
        assertEquals(row.left + dp(ANDROID_ROW_PADDING), shown("Duplicate").left)
        assertEquals(shown("Duplicate").right + dp(ANDROID_ICON_GAP), shown(SHORTCUT).left, absoluteTolerance = 1f)
        assertEquals(row.right - dp(ANDROID_ROW_PADDING), shown(SHORTCUT).right, absoluteTolerance = 1f)
    }

    @Test
    fun it_is_no_narrower_than_the_style_s_least() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage { RowMenu { PantrixMenuItem(text = "Go", onClick = {}, tagKey = "rename") } }
            }
        }
        assertEquals(dp(ANDROID_MIN_WIDTH), menu().width)
        assertEquals(dp(ANDROID_MIN_WIDTH) - 2 * dp(HAIRLINE), row(RENAME).width)
    }

    /** At its widest a longer label is cut at one line: a menu's row is a word or two. */
    @Test
    fun it_is_no_wider_than_the_style_s_most_and_a_longer_label_is_cut() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage { RowMenu { PantrixMenuItem(text = LONG_LABEL, onClick = {}, tagKey = "rename") } }
            }
        }
        assertEquals(dp(ANDROID_MAX_WIDTH), menu().width)
        val label = onNodeWithText(LONG_LABEL, useUnmergedTree = true).textLayout()
        assertEquals(1, label.lineCount)
        assertTrue(label.getLineEnd(lineIndex = 0, visibleEnd = true) < LONG_LABEL.length, "the label is not cut")
    }

    /** A shortcut is a few keys. One longer than the panel is wide is cut at one line as well, and wraps into none. */
    @Test
    fun a_shortcut_longer_than_the_panel_is_cut_at_one_line() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    RowMenu { PantrixMenuItem(text = "Go", onClick = {}, shortcut = LONG_SHORTCUT, tagKey = "rename") }
                }
            }
        }
        assertEquals(dp(ANDROID_MAX_WIDTH), menu().width)
        assertEquals(1, onNodeWithText(LONG_SHORTCUT, useUnmergedTree = true).textLayout().lineCount)
    }

    /** More rows than fit the style's tallest height scroll, and the keyboard brings the row it lands on into view. */
    @Test
    fun more_rows_than_fit_scroll_and_the_keyboard_brings_a_row_into_view() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = NEAR_THE_TOP) { RowMenu { ManyRows() } } } }
        waitForIdle()
        assertEquals(dp(ANDROID_MAX_HEIGHT), menu().height)
        onNodeWithTag(rowOf(LAST_OF_MANY)).assertIsNotDisplayed()

        press(Key.MoveEnd)
        waitForIdle()
        onNodeWithTag(rowOf(LAST_OF_MANY)).assertIsFocused()
        onNodeWithTag(rowOf(LAST_OF_MANY)).assertIsDisplayed()
    }

    /**
     * A menu none of whose rows can be chosen has no row to put the focus on, and holds it itself, as its shell does
     * for an overlay with nothing to focus. The arrows scroll the rows then: that is how a keyboard reads the ones
     * below.
     */
    @Test
    fun a_menu_whose_rows_cannot_be_chosen_scrolls_by_the_arrows() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                OnThePage(at = NEAR_THE_TOP) {
                    RowMenu {
                        repeat(times = MANY) { index ->
                            PantrixMenuItem(text = "Row $index", onClick = {}, enabled = false, tagKey = "row_$index")
                        }
                    }
                }
            }
        }
        waitForIdle()
        val before = onNodeWithTag(rowOf(0)).fetchSemanticsNode().positionOnTheScreen.y
        press(Key.DirectionDown)
        val after = onNodeWithTag(rowOf(0)).fetchSemanticsNode().positionOnTheScreen.y
        assertTrue(after < before, "the rows stand where they did: at $after, from $before")
    }

    /** The rows start the style's padding under the panel's top edge, and end as far above its bottom edge. */
    @Test
    fun the_style_s_padding_is_above_the_first_row_and_below_the_last() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        assertEquals(menu().top + dp(ANDROID_VERTICAL_PADDING), row(RENAME).top)
        assertEquals(menu().bottom - dp(ANDROID_VERTICAL_PADDING), row(DELETE).bottom)
    }

    /** A row is as tall as the preset says, which is Android's touch target. */
    @Test
    fun a_row_is_as_tall_as_its_style_says() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        assertEquals(dp(ANDROID_ROW), row(RENAME).height)
    }

    /**
     * A row is never shorter than Android's touch target: not in a theme that is denser, which tightens what is inside
     * a row and around it.
     */
    @Test
    fun a_row_is_no_shorter_than_the_touch_target() = runComposeUiTest {
        setContent { TestTheme(density = PantrixDensity.Compact) { OnThePage { RowMenu() } } }
        assertEquals(dp(ANDROID_ROW), row(RENAME).height, "in a denser theme")
        val compact = MenuStyle.resolve(density = PantrixDensity.Compact)
        assertTrue(compact.itemHorizontalPadding < ANDROID_ROW_PADDING.dp, "the theme is no denser")
        val padding = with(density) { compact.itemHorizontalPadding.toPx() }
        assertEquals(row(DUPLICATE).left + padding, shown("Duplicate").left, absoluteTolerance = 0.5f)
    }

    /**
     * An icon is the style's size and stands before the label, the style's gap from it. A row without one starts with
     * its label.
     */
    @Test
    fun an_icon_stands_before_the_label_the_style_s_gap_from_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        val withIcon = row(RENAME)
        val start = withIcon.left + dp(ANDROID_ROW_PADDING)
        assertEquals(start + dp(ANDROID_ICON) + dp(ANDROID_ICON_GAP), shown("Rename").left)
        assertEquals(row(DELETE).left + dp(ANDROID_ROW_PADDING), shown("Delete").left)
    }

    @Test
    fun a_call_s_own_style_goes_over_the_theme_s_for_the_panel_and_its_rows() = runComposeUiTest {
        val own = MenuStyle(
            gap = 20.dp,
            itemHeight = 60.dp,
            itemHorizontalPadding = 30.dp,
            verticalPadding = 2.dp,
            iconSize = IconSizeSpec.Fixed(40.dp)
        )
        setContent { TestTheme { OnThePage { RowMenu(style = own) } } }
        assertEquals(anchor().bottom + dp(value = 20), menu().top)
        assertEquals(dp(value = 60), row(RENAME).height)
        assertEquals(menu().top + dp(value = 2), row(RENAME).top)
        assertEquals(row(DELETE).left + dp(value = 30), shown("Delete").left)
        assertEquals(row(RENAME).left + dp(value = 30 + 40) + dp(ANDROID_ICON_GAP), shown("Rename").left)
    }

    /**
     * The rows are drawn with their menu's style and in its colours, and follow each as the caller changes it while
     * the menu is shown.
     */
    @Test
    fun the_rows_follow_their_menu_s_style_and_colours_as_these_change() = runComposeUiTest {
        var style by mutableStateOf<MenuStyle?>(null)
        var colors by mutableStateOf<MenuColors?>(null)
        setContent { TestTheme { OnThePage { RowMenu(style = style, colors = colors) } } }
        assertEquals(dp(ANDROID_ROW), row(RENAME).height)
        assertEquals(LIGHT_THEME.textPrimary, inkOf("Rename"))

        style = MenuStyle(itemHeight = 60.dp)
        waitForIdle()
        assertEquals(dp(value = 60), row(RENAME).height)

        colors = MenuColors(content = OWN_AMBER)
        waitForIdle()
        assertEquals(OWN_AMBER, inkOf("Rename"))
        assertEquals(dp(value = 60), row(RENAME).height)
    }

    /** At the window's edge the panel keeps the style's margin, which is not the gap it keeps to its anchor. */
    @Test
    fun it_keeps_the_style_s_margin_from_the_window_s_edge() = runComposeUiTest {
        val own = MenuStyle(gap = 4.dp, margin = 24.dp)
        setContent { TestTheme { OnThePage(at = NEAR_THE_END) { RowMenu(style = own) } } }
        val page = onNodeWithTag(PAGE).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(anchor().bottom + dp(value = 4), menu().top)
        assertEquals(page.right - dp(value = 24), menu().right)
    }

    /** What a row holds stands in the middle of its height. */
    @Test
    fun a_row_s_label_is_in_the_middle_of_its_height() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        assertEquals(row(DELETE).center.y, shown("Delete").center.y, absoluteTolerance = 0.5f)
        assertEquals(row(DUPLICATE).center.y, shown(SHORTCUT).center.y, absoluteTolerance = 0.5f)
    }

    /**
     * A shortcut stands at the end of its row however short the label before it: the labels of a menu are one column
     * and its shortcuts another. It is written in the theme's footnote, smaller than the label, which is a control's
     * label and set in that type.
     */
    @Test
    fun a_shortcut_stands_at_the_end_of_its_row_in_smaller_type() = runComposeUiTest {
        var footnote = TextUnit.Unspecified
        var own = TextUnit.Unspecified
        setContent {
            TestTheme {
                footnote = PantrixTheme.typography.footnote.fontSize
                own = PantrixTheme.typography.label.fontSize
                OnThePage {
                    RowMenu {
                        PantrixMenuItem(text = "Go", onClick = {}, shortcut = SHORTCUT, tagKey = "rename")
                        PantrixMenuItem(text = "Duplicate the whole folder", onClick = {}, tagKey = "duplicate")
                    }
                }
            }
        }
        assertTrue(row(RENAME).width > dp(ANDROID_MIN_WIDTH), "the panel is no wider than the short row asks")
        assertEquals(row(RENAME).right - dp(ANDROID_ROW_PADDING), shown(SHORTCUT).right, absoluteTolerance = 1f)
        val label = onNodeWithText("Go", useUnmergedTree = true).textLayout().layoutInput.style.fontSize
        val shortcut = onNodeWithText(SHORTCUT, useUnmergedTree = true).textLayout().layoutInput.style.fontSize
        assertEquals(footnote, shortcut)
        assertEquals(own, label, "a row's label, in the type of a control's label")
        assertTrue(shortcut.value < label.value, "a shortcut of $shortcut beside a label of $label")
    }

    /** A row is as tall as its label needs, where a reader's larger type makes that more than the style's height. */
    @Test
    fun a_row_grows_with_a_reader_s_larger_type() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    OnThePage(at = NEAR_THE_TOP) { RowMenu() }
                }
            }
        }
        val label = shown("Delete")
        assertTrue(label.height > dp(ANDROID_ROW), "a label in large type is ${label.height} tall")
        assertEquals(label.height, row(DELETE).height, absoluteTolerance = 0.5f)
    }

    // What a screen reader and automation are told.

    @Test
    fun a_row_is_a_button_named_by_its_label_and_its_shortcut() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        onNodeWithTag(RENAME).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        onNodeWithTag(RENAME).assertIsEnabled()
        assertEquals(listOf("Rename"), said(RENAME))
        assertEquals(listOf("Duplicate", SHORTCUT), said(DUPLICATE))
        // The icon is a picture of what the label says: the row has no description of its own.
        onNodeWithTag(RENAME).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    /** A row takes the modifier it is given, as every component does. */
    @Test
    fun a_row_takes_the_modifier_it_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    RowMenu {
                        PantrixMenuItem(
                            text = "Rename",
                            onClick = {},
                            modifier = Modifier.semantics { stateDescription = "New" },
                            tagKey = "rename"
                        )
                    }
                }
            }
        }
        onNodeWithTag(RENAME).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "New"))
    }

    /**
     * The panel has no name of its own for a screen reader to announce: it has no title, and a name would have to be
     * written in the app's language. Its rows are read as what they are, in their own layer.
     */
    @Test
    fun the_panel_has_no_name_of_its_own() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RowMenu() } } }
        onNodeWithTag(MENU).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.PaneTitle))
    }

    /**
     * A menu with a key of its own is the place its rows are named in, as a control names its parts: two menus with
     * the same rows on one screen tag them apart. Without one a row is named by its own key alone.
     */
    @Test
    fun a_row_is_named_inside_its_menu_s_tag() = runComposeUiTest {
        var keyed by mutableStateOf(true)
        setContent { TestTheme { OnThePage { RowMenu(tagKey = if (keyed) "actions" else null) } } }
        onNodeWithTag("Menu_actions").assertExists()
        onNodeWithTag("Menu_actions.MenuItem_rename").assertExists()

        keyed = false
        waitForIdle()
        onNodeWithTag("MenuItem_rename").assertExists()
        onNodeWithTag("Menu_actions.MenuItem_rename").assertDoesNotExist()
    }

    /**
     * The menu reports that it opened and that it was dismissed, and a row that it was chosen, saying whether it was
     * destructive. A row that is chosen is no dismissal, and one that cannot be chosen reports nothing.
     */
    @Test
    fun opening_dismissing_and_choosing_are_reported() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var visible by mutableStateOf(false)
        setContent {
            TestTheme(analytics = analytics) { OnThePage { RowMenu(visible = visible) } }
        }
        assertEquals(emptyList(), analytics.events)

        visible = true
        waitForIdle()
        onNodeWithTag(DELETE).performClick()
        onNodeWithTag(EXPORT).performTouchInput { click() }
        onNodeWithTag(RENAME).performKeyInput { pressKey(Key.Escape) }
        assertEquals(
            listOf(
                Told("Menu", "open", MENU, emptyMap()),
                Told("MenuItem", "click", DELETE, mapOf("destructive" to "true")),
                Told("Menu", "dismiss", MENU, emptyMap())
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
    }

    @Test
    fun a_row_under_a_pointer_is_told_from_the_others() = runComposeUiTest {
        setContent { ColorPage { OnThePage { RowMenu(style = MenuStyle(elevation = 0.dp)) } } }
        val before = drawnAs(DELETE)
        onNodeWithTag(DELETE).performMouseInput { moveTo(center) }
        waitForIdle()
        val under = drawnAs(DELETE)
        // Near the row's end, where nothing is written: the row's own fill.
        val x = before.width - PROBE_FROM_THE_END
        val y = before.height / 2
        assertTrue(under[x, y] != before[x, y], "a row under a pointer looks as it did")

        onNodeWithTag(RENAME).performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(before[x, y], drawnAs(DELETE)[x, y], "a row the pointer has left is still filled")
    }

    /** A row that is pressed shows it: a finger has no pointer to say which row it is on. */
    @Test
    fun a_row_that_is_pressed_shows_it() = runComposeUiTest {
        setContent { ColorPage { OnThePage { RowMenu(style = MenuStyle(elevation = 0.dp)) } } }
        waitForIdle()
        val before = drawnAs(DUPLICATE)
        // Near the row's end, past its shortcut, where nothing is written: the row's own fill.
        val x = before.width - PROBE_FROM_THE_END
        val y = before.height / 2
        onNodeWithTag(DUPLICATE).performTouchInput { down(center) }
        advanceTimeBy(PRESS_SHOWS_MILLIS)
        waitForIdle()
        assertTrue(drawnAs(DUPLICATE)[x, y] != before[x, y], "a pressed row looks as it did")
        onNodeWithTag(DUPLICATE).performTouchInput { up() }
    }

    /**
     * The panel is cut to the shape its style names. Four pixels in from a corner is inside a corner of 2dp and
     * outside one of 8dp, on a page of four pixels to a dp.
     */
    @Test
    fun the_panel_is_cut_to_the_style_s_shape() = runComposeUiTest {
        var shape by mutableStateOf(ShapeRole.ExtraSmall)
        val filled = MenuColors(container = OWN_PURPLE, border = Color.Transparent)
        setContent {
            ColorPage { RowMenu(style = MenuStyle(shape = shape, elevation = 0.dp), colors = filled) }
        }
        assertClose(OWN_PURPLE, drawnAs(MENU)[CORNER_PROBE_PX, CORNER_PROBE_PX], "in at a corner of 2dp")

        shape = ShapeRole.Medium
        waitForIdle()
        assertClose(COLOR_PAGE, drawnAs(MENU)[CORNER_PROBE_PX, CORNER_PROBE_PX], "in at a corner of 8dp")
    }

    /**
     * The row with the focus shows it by a ring inside its own edges: the rows reach from one side of the panel to
     * the other, and a ring around one would be cut by the panel. It is as wide at the row's two ends as above and
     * below it, for the rows stand inside the hairline around the panel and not under it.
     */
    @Test
    fun the_row_with_the_focus_has_a_ring_of_one_width_inside_its_edges() = runComposeUiTest {
        setKeyboardContent { ColorPage { RowMenu(style = MenuStyle(elevation = 0.dp)) } }
        waitForIdle()
        onNodeWithTag(RENAME).assertIsFocused()
        val row = drawnAs(RENAME)
        val ring = LIGHT_THEME.focusRing
        val middle = row.height / 2
        assertEquals(0 until row.width, row.columnsOf(ring, y = middle), "the ring at the row's two ends")
        assertClose(ring, row[RING_PX - 1, middle], "the ring's inner edge at the start")
        assertFalse(row[RING_PX, middle].isCloseTo(ring), "the ring is wider at the start than Android's")
        assertClose(ring, row[row.width / 2, RING_PX - 1], "the ring's inner edge at the top")
        assertFalse(row[row.width / 2, RING_PX].isCloseTo(ring), "the ring is wider at the top than Android's")
        assertFalse(drawnAs(DUPLICATE).shows(ring), "a ring on a row without the focus")
    }

    /**
     * A layout that composes while it measures throws its content away inside a measuring pass when its room crosses a
     * line. An open menu that is thrown away there goes in the next composition: its layer is composed at the root.
     */
    @Test
    fun a_menu_whose_anchor_is_thrown_away_while_the_window_is_measured_goes_with_it() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { WhileItHasRoom(width) { RowMenu() } } }
        onNodeWithTag(MENU).assertExists()

        width = 400.dp
        waitForIdle()
        onNodeWithText(NO_ROOM_FOR_IT).assertExists()
        onNodeWithTag(MENU).assertDoesNotExist()
    }

    /**
     * A menu's title stands over its rows, read and never pressed, in the panel and as the sheet's title; a row's
     * trailing text stands at its end, written in a sheet too, and is heard after the label.
     */
    @Test
    fun a_title_stands_over_the_rows_and_a_trailing_text_at_a_row_s_end() = runComposeUiTest {
        var presentation by mutableStateOf(OverlayPresentation.Popover)
        setContent {
            TestTheme {
                OnThePage {
                    PantrixMenu(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(100.dp, 40.dp).testTag(ANCHOR)) },
                        presentation = presentation,
                        title = "Copy the path as",
                        tagKey = "actions"
                    ) {
                        PantrixMenuItem(text = "JSONPath", onClick = {}, trailingText = "$.orders[2]", tagKey = "path")
                    }
                }
            }
        }
        val title = shown("Copy the path as")
        val row = row("$MENU.MenuItem_path")
        assertTrue(title.bottom <= row.top, "the title at ${title.bottom}, the row at ${row.top}")
        onNodeWithText("Copy the path as", useUnmergedTree = true).assertHasNoClickAction()
        assertTrue(shown("$.orders[2]").left > shown("JSONPath").right, "at the row's end")
        assertEquals(listOf("JSONPath", "$.orders[2]"), said("$MENU.MenuItem_path"))
        presentation = OverlayPresentation.Sheet
        untilShown()
        onNodeWithText("Copy the path as", useUnmergedTree = true).assertExists()
        onNodeWithText("$.orders[2]", useUnmergedTree = true).assertExists()
    }

    /**
     * What stands at the end of the title's line is drawn there in the panel, in the title's type and colour, and on
     * the sheet's title line in the sheet's; a screen reader hears it right after the title. Without a title there is
     * no line, and nothing of it is drawn.
     */
    @Test
    fun what_ends_the_title_s_line_stands_after_it_in_its_type_and_colour() = runComposeUiTest {
        var presentation by mutableStateOf(OverlayPresentation.Popover)
        var titled by mutableStateOf(true)
        var quiet = Color.Unspecified
        var footnote = TextStyle.Default
        var sheetTitle = TextStyle.Default
        var ink = Color.Unspecified
        var type = TextStyle.Default
        setContent {
            TestTheme {
                quiet = PantrixTheme.colors.textSecondary
                footnote = PantrixTheme.typography.footnote
                sheetTitle = PantrixTheme.typography.title
                OnThePage {
                    PantrixMenu(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(100.dp, 40.dp).testTag(ANCHOR)) },
                        presentation = presentation,
                        title = "Domain".takeIf { titled },
                        titleTrailing = {
                            ink = LocalPantrixContentColor.current
                            type = LocalPantrixTextStyle.current
                            PantrixText("5 domains")
                        },
                        tagKey = "actions"
                    ) {
                        PantrixMenuItem(text = "api.example.com", onClick = {}, tagKey = "api")
                    }
                }
            }
        }
        val title = shown("Domain")
        val count = shown("5 domains")
        assertTrue(count.left > title.right, "the count after the title")
        assertTrue(count.bottom <= row("$MENU.MenuItem_api").top, "the count over the rows")
        assertEquals(quiet, ink)
        assertEquals(footnote.fontSize to footnote.fontWeight, type.fontSize to type.fontWeight, "the footnote")
        assertEquals(listOf("Domain", "5 domains"), readInTheMenu().take(2))

        presentation = OverlayPresentation.Sheet
        untilShown()
        assertTrue(shown("5 domains").left > shown("Domain").right, "the count after the sheet's title")
        assertEquals(sheetTitle.fontSize to sheetTitle.fontWeight, type.fontSize to type.fontWeight, "the title")
        assertEquals(listOf("Domain", "5 domains"), readInTheMenu().take(2))

        titled = false
        waitForIdle()
        onNodeWithText("5 domains", useUnmergedTree = true).assertDoesNotExist()
        presentation = OverlayPresentation.Popover
        waitForIdle()
        onNodeWithText("5 domains", useUnmergedTree = true).assertDoesNotExist()
    }

    /** The words a screen reader meets in the menu, in the order it meets them. */
    private fun ComposeUiTest.readInTheMenu(): List<String> = onAllNodes(
        hasAnyAncestor(hasTestTag(MENU)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text),
        useUnmergedTree = true
    ).fetchSemanticsNodes().flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }

    /**
     * What leads a row stands before its label in place of an icon, in the label's colour, and what ends it after its
     * trailing text, in the quieter colour; a screen reader hears what they say after the label.
     */
    @Test
    fun a_row_holds_what_leads_and_ends_it_in_its_colours() = runComposeUiTest {
        var label = Color.Unspecified
        var quiet = Color.Unspecified
        var leadingColor = Color.Unspecified
        var trailingColor = Color.Unspecified
        setContent {
            TestTheme {
                label = PantrixTheme.colors.textPrimary
                quiet = PantrixTheme.colors.textSecondary
                OnThePage {
                    PantrixMenu(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(100.dp, 40.dp).testTag(ANCHOR)) },
                        tagKey = "actions"
                    ) {
                        PantrixMenuItem(
                            text = "My invitations",
                            onClick = {},
                            leading = {
                                leadingColor = LocalPantrixContentColor.current
                                Box(Modifier.size(24.dp).testTag("mark"))
                            },
                            trailing = {
                                trailingColor = LocalPantrixContentColor.current
                                PantrixText("2")
                            },
                            tagKey = "invitations"
                        )
                    }
                }
            }
        }
        val mark = onNodeWithTag("mark", useUnmergedTree = true).fetchSemanticsNode().boundsInWindow
        assertTrue(mark.right < shown("My invitations").left, "the mark before the label")
        assertTrue(shown("2").left > shown("My invitations").right, "the count after the label")
        assertEquals(label, leadingColor)
        assertEquals(quiet, trailingColor)
        assertEquals(listOf("My invitations", "2"), said("$MENU.MenuItem_invitations"))
    }

    private fun ComposeUiTest.anchor(): Rect = onNodeWithTag(ANCHOR).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.menu(): Rect = onNodeWithTag(MENU).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.row(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsOnTheScreen

    /** Where [text] is drawn in the window. */
    private fun ComposeUiTest.shown(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsOnTheScreen

    /** What the row tagged [tag] says: its texts, in the order a screen reader is told them. */
    private fun ComposeUiTest.said(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

    /** Presses [key] in the menu: it goes to whatever has the focus there. */
    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(MENU).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    // What a menu is on Android: a popup window of its own, which back and Escape reach, which a press outside
    // closes, and whose rows' test tags are shown to automation. On a phone's screen, 400 by 800dp at a pixel to a dp.

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun its_window_hangs_below_the_anchor_from_the_anchor_s_start_edge() = runComposeUiTest {
        setContent { Themed { OnAPhone { FileMenu() } } }
        waitForIdle()
        val anchor = anchor()
        assertEquals(IntOffset(anchor.left.toInt(), anchor.bottom.toInt() + GAP), menusWindow().attributes())
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_on_a_row_asks_the_menu_to_close_and_then_tells_the_row() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent { Themed { OnAPhone { FileMenu(told = told) } } }
        waitForIdle()
        onNodeWithTag(FILE_DUPLICATE).performClick()
        assertEquals(listOf(ASKED_TO_CLOSE, "duplicate"), told)
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_and_escape_ask_to_close() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent { Themed { OnAPhone { FileMenu(told = told) } } }
        waitForIdle()
        runOnUiThread { menusWindow().press(KeyEvent.KEYCODE_BACK) }
        runOnUiThread { menusWindow().press(KeyEvent.KEYCODE_ESCAPE) }
        assertEquals(listOf(ASKED_TO_CLOSE, ASKED_TO_CLOSE), told)
    }

    /** The platform tells a window that takes the keyboard of a press outside it, and gives the press to no one. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_outside_asks_to_close() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent { Themed { OnAPhone { FileMenu(told = told) } } }
        waitForIdle()
        runOnUiThread { menusWindow().pressOutside() }
        assertEquals(listOf(ASKED_TO_CLOSE), told)
    }

    /**
     * A window is in touch mode until a key says otherwise, so a menu that has just opened shows the focus on no row.
     * A key of the pad that its window is handed starts at the first row, and goes on to the next and round: down
     * from the last row is the first again, which Android's own search for the next stop would not do.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_pad_walks_the_rows_in_the_menu_s_window_and_goes_round() = runComposeUiTest {
        setContent { Themed { OnAPhone { FileMenu() } } }
        waitForIdle()
        onNodeWithTag(FILE_RENAME).assertIsNotFocused()
        onNodeWithTag(FILE_DUPLICATE).assertIsNotFocused()

        runOnUiThread { menusWindow().press(KeyEvent.KEYCODE_DPAD_DOWN) }
        waitForIdle()
        onNodeWithTag(FILE_RENAME).assertIsFocused()
        runOnUiThread { menusWindow().press(KeyEvent.KEYCODE_DPAD_DOWN) }
        waitForIdle()
        onNodeWithTag(FILE_DUPLICATE).assertIsFocused()
        runOnUiThread { menusWindow().press(KeyEvent.KEYCODE_DPAD_DOWN) }
        waitForIdle()
        onNodeWithTag(FILE_RENAME).assertIsFocused()
        runOnUiThread { menusWindow().press(KeyEvent.KEYCODE_DPAD_UP) }
        waitForIdle()
        onNodeWithTag(FILE_DUPLICATE).assertIsFocused()
    }

    /** Once the menu has been hidden its window is gone, and with it everything it held. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun hidden_its_window_is_gone() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { Themed { OnAPhone { FileMenu(visible = visible) } } }
        waitForIdle()
        onNode(isPopup()).assertExists()

        visible = false
        waitForIdle()
        onNode(isPopup()).assertDoesNotExist()
        onNodeWithTag(FILE_RENAME).assertDoesNotExist()
    }

    /**
     * The theme marks the root of the app's window so that UI Automator sees the test tags as resource ids. A menu
     * is another window: the tags of its rows are seen because the menu's layer marks its own root.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_tags_of_its_rows_are_shown_to_automation() = runComposeUiTest {
        setContent { Themed { OnAPhone { FileMenu() } } }
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION and hasAnyAncestor(isPopup()), useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag(FILE_RENAME).assertExists()
        onNodeWithTag(FILE_DUPLICATE).assertExists()
    }

    /**
     * In a phone's window the menu that is not told otherwise is a sheet: its rows are named as in the panel, in the
     * sheet's window of a dialog's kind and in no popup, and back asks the menu to close.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun in_a_phone_s_window_an_adaptive_menu_is_a_sheet() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent { Themed { OnAPhone { FileMenu(told = told, presentation = OverlayPresentation.Adaptive) } } }
        // A modal's content enters once its window has drawn, or after half a second: Robolectric does not draw.
        waitForIdle()
        mainClock.advanceTimeBy(FIRST_DRAW_WAIT_MILLIS)
        waitForIdle()
        onNodeWithTag(FILE_RENAME).assert(hasAnyAncestor(isDialog()))
        onNodeWithTag(FILE_DUPLICATE).assert(hasAnyAncestor(isDialog()))
        onAllNodes(isPopup()).assertCountEquals(0)

        runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        assertEquals(listOf(ASKED_TO_CLOSE), told)
    }

    /** The menu's own window: the view Android's window manager was handed, which holds what the menu draws. */
    private fun ComposeUiTest.menusWindow(): View {
        val root = onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest
        return root.view.parent as View
    }

    /** Where the window manager was told to put the window, from the corner of the app's window. */
    private fun View.attributes(): IntOffset {
        val params = layoutParams as WindowManager.LayoutParams
        return IntOffset(params.x, params.y)
    }

    private fun View.press(keyCode: Int) {
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun View.pressOutside() {
        val outside = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_OUTSIDE, 0f, 0f, 0)
        onTouchEvent(outside)
        outside.recycle()
    }
}

/** The window as a page, with [content] placed [at] a point of it: an anchor with room around it on every side. */
@Composable
private fun OnThePage(
    at: DpOffset = DpOffset(400.dp, 200.dp),
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        Box(Modifier.offset(at.x, at.y)) { content() }
    }
}

/**
 * The menu under test, beside an anchor of 100 by 40dp unless a test gives its own: a row with an icon, one with a
 * shortcut, one that cannot be chosen, a divider and a destructive row, each adding its key to [chosen] when it is
 * chosen.
 */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
private fun RowMenu(
    visible: Boolean = true,
    side: PopoverSide = PopoverSide.Bottom,
    alignment: PopoverAlignment = PopoverAlignment.Start,
    style: MenuStyle? = null,
    colors: MenuColors? = null,
    tagKey: String? = "actions",
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    chosen: MutableList<String>? = null,
    anchor: @Composable () -> Unit = { Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(ANCHOR)) },
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    PantrixMenu(
        visible = visible,
        onDismissRequest = onDismissRequest,
        anchor = anchor,
        modifier = modifier,
        side = side,
        alignment = alignment,
        style = style,
        colors = colors,
        tagKey = tagKey
    ) {
        if (content != null) {
            content()
        } else {
            PantrixMenuItem(
                text = "Rename",
                onClick = { chosen?.add("rename") },
                icon = PantrixIcons.Info,
                tagKey = "rename"
            )
            PantrixMenuItem(
                text = "Duplicate",
                onClick = { chosen?.add("duplicate") },
                shortcut = SHORTCUT,
                tagKey = "duplicate"
            )
            PantrixMenuItem(text = "Export", onClick = { chosen?.add("export") }, enabled = false, tagKey = "export")
            PantrixDivider()
            PantrixMenuItem(
                text = "Delete",
                onClick = { chosen?.add("delete") },
                destructive = true,
                tagKey = "delete"
            )
        }
    }
}

/** The last fifth of this image, across it: the end of a row, where its check is, clear of a short label. */
private fun PixelMap.atTheEnd(): List<Color> =
    (0 until height).flatMap { y -> (width * 4 / 5 until width).map { x -> this[x, y] } }

/** How many of these pixels are drawn in [color]. */
private fun List<Color>.countOf(color: Color): Int = count { it.isCloseTo(color) }

/** A row that chooses [key], selected while it is the one [chosen]; choosing it tells [choose]. */
@Composable
private fun Choice(
    text: String,
    key: String,
    chosen: String,
    choose: (String) -> Unit
) {
    PantrixMenuItem(text = text, onClick = { choose(key) }, tagKey = key, selected = chosen == key)
}

/** More rows than a menu shows at once. */
@Composable
private fun ManyRows() {
    repeat(times = MANY) { index -> PantrixMenuItem(text = "Row $index", onClick = {}, tagKey = "row_$index") }
}

/** A button a menu hangs from, which the keyboard can go back to. */
@Composable
private fun MoreButton() {
    PantrixIconButton(
        imageVector = PantrixIcons.MoreHorizontal,
        contentDescription = "More",
        onClick = {},
        tagKey = "more"
    )
}

/**
 * Puts the window in touch mode, as it is after a press of a finger or a mouse: a menu that opens then gives no row
 * the focus. A test scene starts in keyboard mode.
 */
@Composable
private fun InTouchMode() {
    val inputModeManager = LocalInputModeManager.current
    SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
}

/** Every key that goes down and reaches this modifier, taken by nothing under it, is added to [heard]. */
private fun Modifier.hearingKeys(heard: MutableList<Key>): Modifier = onKeyEvent { event ->
    if (event.type == KeyEventType.KeyDown) heard += event.key
    false
}

private fun rowOf(index: Int): String = "$MENU.MenuItem_row_$index"

private const val PAGE = "page"
private const val ANCHOR = "anchor"
private const val MORE = "IconButton_more"
private const val MENU = "Menu_actions"
private const val RENAME = "$MENU.MenuItem_rename"
private const val DUPLICATE = "$MENU.MenuItem_duplicate"
private const val EXPORT = "$MENU.MenuItem_export"
private const val DELETE = "$MENU.MenuItem_delete"
private const val TURKISH = "$MENU.MenuItem_tr"
private const val ENGLISH = "$MENU.MenuItem_en"
private const val SHORTCUT = "Ctrl+D"

/** The room a design gives at a panel's sides, around rows in their corners. */
private const val INSET = 6
private const val ASKED_TO_CLOSE = "asked to close"
private const val LONG_LABEL = "Move everything that was delivered to this address since last Tuesday to the archive"
private const val MANY = 20
private const val LAST_OF_MANY = MANY - 1

/** The preset's row: Android's touch target. */
private const val ANDROID_GAP = 8
private const val ANDROID_MIN_WIDTH = 112
private const val ANDROID_MAX_WIDTH = 280
private const val ANDROID_MAX_HEIGHT = 320
private const val ANDROID_VERTICAL_PADDING = 8
private const val ANDROID_ROW = 48
private const val ANDROID_ROW_PADDING = 12
private const val ANDROID_ICON = 24
private const val ANDROID_ICON_GAP = 12

/** How far from a row's end its fill is read: clear of what is written in it. */
private const val PROBE_FROM_THE_END = 12

/** The hairline around the panel, which the rows stand inside. */
private const val HAIRLINE = 1

/** The focus ring on the colour page: 2dp, at four pixels to the dp. */
private const val RING_PX = 8

/** How far in from a corner, along both axes, the shape is looked at: a dp on a page of four pixels to a dp. */
private const val CORNER_PROBE_PX = 4

/** Longer than a press waits before it shows in what scrolls, in case the press was the start of a scroll. */
private const val PRESS_SHOWS_MILLIS = 200L

/** A reader's larger type: a label three times as large is taller than a row. */
private const val LARGE_TYPE = 3f

/** A shortcut no row of any panel is wide enough for. */
private const val LONG_SHORTCUT = "Ctrl+Shift+Alt+Windows+Backspace, and then Ctrl+Shift+Alt+Windows+Delete, twice"

/** A menu high in the window, so that one as tall as it may be has room under its anchor. */
private val NEAR_THE_TOP = DpOffset(400.dp, 40.dp)

/** An anchor with room for the whole menu above it. */
private val LOW_IN_THE_WINDOW = DpOffset(400.dp, 500.dp)

/** An anchor so near the window's end that a panel hanging from its start edge would run past the window. */
private val NEAR_THE_END = DpOffset(900.dp, 200.dp)

/** Pantrix's light theme with motion off, so that the menu is there at once. */
@Composable
private fun Themed(content: @Composable () -> Unit) {
    PantrixTheme(
        darkTheme = false,
        motion = PantrixMotion(reduceMotion = true),
        content = content
    )
}

/** The window as a page, with [content] placed at a point of it that has room for a menu on every side. */
@Composable
private fun OnAPhone(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.offset(x = 150.dp, y = 200.dp)) { content() }
    }
}

/**
 * A menu of two rows beside an anchor of 100 by 40dp, each row and each call to close adding its name to [told]: the
 * panel, unless told another [presentation].
 */
@Composable
private fun FileMenu(
    visible: Boolean = true,
    told: MutableList<String>? = null,
    presentation: OverlayPresentation = OverlayPresentation.Popover
) {
    PantrixMenu(
        visible = visible,
        onDismissRequest = { told?.add(ASKED_TO_CLOSE) },
        anchor = { Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(ANCHOR)) },
        tagKey = "file",
        presentation = presentation
    ) {
        PantrixMenuItem(text = "Rename", onClick = { told?.add("rename") }, tagKey = "rename")
        PantrixMenuItem(text = "Duplicate", onClick = { told?.add("duplicate") }, tagKey = "duplicate")
    }
}

/** A node that shows the test tags under it to Android's automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

/** Android's preset, in dp and so in the test's pixels. */
private const val GAP = 8

/** Past the half second a modal waits for its window's first frame. */
private const val FIRST_DRAW_WAIT_MILLIS = 1_000L

/** The rows of the file menu the tests of its window open. */
private const val FILE_RENAME = "Menu_file.MenuItem_rename"
private const val FILE_DUPLICATE = "Menu_file.MenuItem_duplicate"
