package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.toolbar.PantrixToolbar
import com.pantrixui.android.components.container.toolbar.ToolbarItem
import com.pantrixui.android.components.container.toolbar.ToolbarMenuItem
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A toolbar: everything stands in a bar wide enough, with no "…" button; as it narrows, the items give way one at a
 * time, the lowest priority first and of two alike the later one, a button with an icon drawn as its icon before it
 * folds into the menu, where each is a row with its tag in the bar; a menu's button is one row there that shows its
 * rows in the menu's place; the menu's own rows stand whatever the room; the bar is one stop of Tab, walked by the
 * arrows, Home and End; and a screen reader hears it by its name.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ToolbarTest {
    @Test
    fun everything_stands_in_a_bar_wide_enough_with_no_more_button() = runComposeUiTest {
        setContent { Bar(width = WIDE) }
        KEYS.forEach { onNodeWithTag(action(it)).assertExists() }
        onNodeWithTag(MORE).assertDoesNotExist()
        // The copy button is an icon whatever the room.
        assertEquals(KEYS.associateWith { if (it == "copy") Form.Icon else Form.Words }, forms())
    }

    /**
     * As the bar narrows, the items give way one at a time by their priority, the later of two alike first: the
     * lowest is drawn as its icon and then folds before the next gives up anything; the copy button, the highest, last.
     */
    @Test
    fun a_narrowing_bar_turns_buttons_into_icons_and_then_folds_them_by_priority() = runComposeUiTest {
        var width by mutableStateOf(WIDE)
        setContent { Bar(width = width) }
        val seen = mutableListOf<Map<String, Form>>()
        while (width > NARROWEST) {
            waitForIdle()
            forms().let { if (seen.lastOrNull() != it) seen += it }
            width -= STEP
        }
        val expected = listOf(
            mapOf("format" to Form.Words, "minify" to Form.Words, "convert" to Form.Words, "copy" to Form.Icon),
            mapOf("format" to Form.Words, "minify" to Form.Words, "convert" to Form.Icon, "copy" to Form.Icon),
            mapOf("format" to Form.Words, "minify" to Form.Words, "convert" to Form.Folded, "copy" to Form.Icon),
            mapOf("format" to Form.Words, "minify" to Form.Icon, "convert" to Form.Folded, "copy" to Form.Icon),
            mapOf("format" to Form.Words, "minify" to Form.Folded, "convert" to Form.Folded, "copy" to Form.Icon),
            mapOf("format" to Form.Folded, "minify" to Form.Folded, "convert" to Form.Folded, "copy" to Form.Icon),
            mapOf("format" to Form.Folded, "minify" to Form.Folded, "convert" to Form.Folded, "copy" to Form.Folded)
        )
        assertEquals(expected, seen)
    }

    /** What folded is in the menu, in the order given, each by its tag in the bar, and a row runs what it runs. */
    @Test
    fun what_folds_is_a_row_of_the_menu_by_the_same_tag() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent { Bar(width = NARROWEST, onPress = { pressed += it }) }
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        val rows = KEYS.map { onNodeWithTag(action(it)).fetchSemanticsNode().boundsInRoot.top }
        assertEquals(rows.sorted(), rows, "the rows stand in the order the items are given")
        onNodeWithTag(action("minify")).performClick()
        waitForIdle()
        assertEquals(listOf("minify"), pressed)
        onNodeWithTag(action("format")).assertDoesNotExist()
    }

    /** The menu's own rows stand under the folded ones whatever the room, and bring the "…" button to a wide bar. */
    @Test
    fun the_menu_s_own_rows_stand_whatever_the_room() = runComposeUiTest {
        var closed = false
        setContent { Bar(width = WIDE, own = listOf(ToolbarMenuItem("close", "Close", onClick = { closed = true }))) }
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        onNodeWithText("Close").performClick()
        waitForIdle()
        assertTrue(closed)
    }

    /**
     * A menu's button opens its rows; folded, it is one row of the bar's menu that shows them in the menu's place,
     * under a row that goes back.
     */
    @Test
    fun a_menu_opens_its_rows_in_the_bar_and_in_the_bar_s_menu() = runComposeUiTest {
        var chosen = "json"
        var width by mutableStateOf(WIDE)
        setContent { Bar(width = width, formats = { chosen = it }, chosen = { chosen }) }
        onNodeWithTag(action("kind")).performClick()
        waitForIdle()
        onNodeWithText("YAML").performClick()
        waitForIdle()
        assertEquals("yaml", chosen)
        width = NARROWEST
        waitForIdle()
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        onNodeWithTag(action("kind")).performClick()
        waitForIdle()
        onNodeWithText("YAML", useUnmergedTree = true).assertExists()
        onNodeWithText("Minify").assertDoesNotExist()
        onNodeWithText("JSON").performClick()
        waitForIdle()
        assertEquals("json", chosen)
    }

    @Test
    fun the_row_that_goes_back_shows_the_bar_s_rows_again() = runComposeUiTest {
        setContent { Bar(width = NARROWEST, formats = {}) }
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        onNodeWithTag(action("kind")).performClick()
        waitForIdle()
        onNodeWithText("Kind").performClick()
        waitForIdle()
        onNodeWithText("Minify").assertExists()
    }

    /** The bar is one stop of Tab: the arrows walk its buttons and the "…" one, Home and End go to the ends. */
    @Test
    fun the_bar_is_one_stop_walked_by_the_arrows() = runComposeUiTest {
        setKeyboardContent {
            Row {
                PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                Bar(width = WIDE, own = listOf(ToolbarMenuItem("close", "Close", onClick = {})))
                PantrixButton(text = "After", onClick = {}, tagKey = "after")
            }
        }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(action("format")).assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag(action("minify")).assertIsFocused().performKeyInput { pressKey(Key.MoveEnd) }
        onNodeWithTag(MORE).assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused()
            .performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag(MORE).assertIsFocused().performKeyInput { pressKey(Key.MoveHome) }
        onNodeWithTag(action("format")).assertIsFocused()
    }

    @Test
    fun in_a_right_to_left_layout_the_arrows_walk_the_other_way() = runComposeUiTest {
        setContent { Bar(width = WIDE, locale = PantrixLocale.Arabic) }
        onNodeWithTag(action("format")).requestFocus().performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag(action("minify")).assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag(action("format")).assertIsFocused()
    }

    @Test
    fun a_screen_reader_hears_the_bar_by_its_name() = runComposeUiTest {
        setContent { Bar(width = WIDE) }
        onNodeWithTag(BAR).assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(NAME)))
    }

    @Test
    fun two_items_with_one_key_are_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent {
                TestTheme {
                    PantrixToolbar(
                        start = listOf(
                            ToolbarItem.Button("a", "A", onClick = {}),
                            ToolbarItem.Button("a", "B", onClick = {})
                        )
                    )
                }
            }
        }
        assertEquals("No two items of a toolbar have one key: [a]", refused.message)
    }

    /**
     * A button and a menu told what TalkBack calls them are called so in the bar, in their icon's form, and as
     * rows of the bar's menu once folded; told nothing, their words.
     */
    @Test
    fun a_button_and_a_menu_are_called_what_they_are_told() = runComposeUiTest {
        var width by mutableStateOf(WIDE)
        setContent {
            TestTheme {
                Box(Modifier.width(width)) {
                    PantrixToolbar(
                        start = listOf(
                            ToolbarItem.Menu(
                                key = "kind",
                                label = "JSON",
                                items = listOf(ToolbarMenuItem("yaml", "YAML", onClick = {})),
                                contentDescription = "Format: JSON. Change the format"
                            ),
                            ToolbarItem.Button(
                                key = "format",
                                label = "Format",
                                onClick = {},
                                icon = PantrixIcons.Code,
                                contentDescription = "Format the document"
                            ),
                            ToolbarItem.Button(key = "minify", label = "Minify", onClick = {})
                        ),
                        tagKey = KEY
                    )
                }
            }
        }

        fun named(key: String) =
            onNodeWithTag(action(key)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("Format: JSON. Change the format"), named("kind"))
        assertEquals(listOf("Format the document"), named("format"))
        assertEquals(null, named("minify"), "a button told nothing is heard by its words")
        width = NARROWEST
        waitForIdle()
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        assertEquals(listOf("Format: JSON. Change the format"), named("kind"), "the menu's row")
        assertEquals(listOf("Format the document"), named("format"), "the button's row")
    }

    /**
     * The button in effect is told to TalkBack as selected, in the bar and as a row of the menu once folded;
     * one that is not says nothing of it.
     */
    @Test
    fun a_selected_button_is_told_as_selected_in_the_bar_and_in_the_menu() = runComposeUiTest {
        var width by mutableStateOf(WIDE)
        setContent {
            TestTheme {
                Box(Modifier.width(width)) {
                    PantrixToolbar(
                        start = listOf(
                            ToolbarItem.Button(key = "query", label = "Query", onClick = {}, selected = true),
                            ToolbarItem.Button(key = "convert", label = "Convert", onClick = {})
                        ),
                        tagKey = KEY
                    )
                }
            }
        }
        val selected = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
        onNodeWithTag(action("query")).assert(selected)
        onNodeWithTag(action("convert")).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        width = NARROWEST
        waitForIdle()
        onNodeWithTag(MORE).performClick()
        waitForIdle()
        onNodeWithTag(action("query")).assert(selected)
    }

    /** Each item's form: its words, its icon alone, or folded into the menu. */
    private fun ComposeUiTest.forms(): Map<String, Form> = KEYS.associateWith { key ->
        val nodes = onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, action(key)))
            .fetchSemanticsNodes()
        val node = nodes.singleOrNull() ?: return@associateWith Form.Folded
        val named = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        if (named.isNotEmpty()) Form.Icon else Form.Words
    }

    @Composable
    private fun Bar(
        width: Dp,
        onPress: (String) -> Unit = {},
        own: List<ToolbarMenuItem> = emptyList(),
        formats: ((String) -> Unit)? = null,
        chosen: () -> String = { "json" },
        locale: PantrixLocale = PantrixLocale.English
    ) {
        TestTheme(locale = locale) {
            Box(Modifier.width(width)) {
                PantrixToolbar(
                    start = listOfNotNull(
                        formats?.let { choose ->
                            ToolbarItem.Menu(
                                key = "kind",
                                label = "Kind",
                                items = listOf("json" to "JSON", "yaml" to "YAML").map { (key, label) ->
                                    ToolbarMenuItem(key, label, onClick = { choose(key) }, selected = key == chosen())
                                },
                                priority = 1
                            )
                        },
                        ToolbarItem.Button(
                            "format",
                            "Format",
                            onClick = { onPress("format") },
                            variant = ButtonVariant.Solid,
                            priority = 3
                        ),
                        ToolbarItem.Button("minify", "Minify", { onPress("minify") }, icon = PantrixIcons.Minus),
                        ToolbarItem.Divider("made"),
                        ToolbarItem.Button("convert", "Convert", { onPress("convert") }, icon = PantrixIcons.Code)
                    ),
                    end = listOf(
                        ToolbarItem.IconButton("copy", PantrixIcons.Copy, "Copy", { onPress("copy") }, priority = 5)
                    ),
                    menuItems = own,
                    contentDescription = NAME,
                    tagKey = KEY
                )
            }
        }
    }

    private enum class Form { Words, Icon, Folded }

    private companion object {
        const val KEY = "doc"
        const val NAME = "Doc"
        const val BAR = "Toolbar_$KEY"
        const val MORE = "$BAR.More_actions"
        val KEYS = listOf("format", "minify", "convert", "copy")
        val WIDE = 900.dp
        val NARROWEST = 60.dp
        val STEP = 4.dp

        fun action(key: String) = "$BAR.Action_$key"
    }
}
