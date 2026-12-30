package com.pantrixui.android.foundation.keyboard

import android.view.KeyCharacterMap
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.InspectableValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.KeyInjectionScope
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A shortcut: how it is written, which keys press it, what the focused control is given of them, and a window's root,
 * which holds the focus while nothing else does so that its shortcuts are heard.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ShortcutsTest {
    /** A shortcut is written in words joined by a plus, its modifiers first: Ctrl, Alt, Shift. */
    @Test
    fun a_shortcut_is_written_in_words_joined_by_a_plus() {
        val all = PantrixShortcut(Key.K, ctrl = true, shift = true, alt = true)
        assertEquals(listOf("Ctrl", "Alt", "Shift", "K"), all.keys())
        assertEquals("Ctrl+Alt+Shift+K", all.written())
        assertEquals("Ctrl+K", PantrixShortcut(Key.K, ctrl = true).written())
        assertEquals("Shift+Enter", PantrixShortcut(Key.Enter, shift = true).written())
        assertEquals("F5", PantrixShortcut(Key.F5).written())
    }

    /** Every key with a name of its own, as its keycap calls it. */
    @Test
    fun the_keys_have_the_names_their_keycaps_carry() {
        val names = mapOf(
            Key.A to "A",
            Key.Z to "Z",
            Key.Zero to "0",
            Key.Nine to "9",
            Key.F1 to "F1",
            Key.F12 to "F12",
            Key.Comma to ",",
            Key.Period to ".",
            Key.Slash to "/",
            Key.Backslash to "\\",
            Key.Semicolon to ";",
            Key.Apostrophe to "'",
            Key.Grave to "`",
            Key.Minus to "-",
            Key.Equals to "=",
            Key.Plus to "+",
            Key.LeftBracket to "[",
            Key.RightBracket to "]",
            Key.DirectionUp to "\u2191",
            Key.DirectionDown to "\u2193",
            Key.DirectionLeft to "\u2190",
            Key.DirectionRight to "\u2192",
            Key.Enter to "Enter",
            Key.Escape to "Esc",
            Key.Tab to "Tab",
            Key.Spacebar to "Space",
            Key.Backspace to "Backspace",
            Key.Delete to "Delete",
            Key.MoveHome to "Home",
            Key.MoveEnd to "End",
            Key.PageUp to "PgUp",
            Key.PageDown to "PgDn"
        )
        names.forEach { (key, written) -> assertEquals(written, PantrixShortcut(key).written(), "$key") }
        assertEquals("#${Key.CapsLock.keyCode}", PantrixShortcut(Key.CapsLock).written())
    }

    /** The space bar is called what the reader's language calls it, and every other key what is written on it. */
    @Test
    fun the_space_bar_is_written_in_the_reader_s_language() {
        val space = PantrixShortcut(Key.Spacebar, ctrl = true)
        assertEquals(listOf("Ctrl", "Boşluk"), space.keys(PantrixStrings.Turkish))
        assertEquals("Ctrl+Boşluk", space.written(PantrixStrings.Turkish))
        assertEquals("Shift+Enter", PantrixShortcut(Key.Enter, shift = true).written(PantrixStrings.Turkish))
    }

    /** A shortcut that is a character is written as the character, and is no shortcut of a key. */
    @Test
    fun a_character_is_a_shortcut_by_itself() {
        val help = PantrixShortcut('?')
        assertEquals('?', help.character)
        assertEquals(listOf("?"), help.keys())
        assertEquals("?", help.written(PantrixStrings.Turkish))
        assertEquals("PantrixShortcut(character=?)", help.toString())
        assertEquals(help, PantrixShortcut('?'))
        assertEquals(help.hashCode(), PantrixShortcut('?').hashCode())
        listOf(PantrixShortcut('/'), PantrixShortcut(Key.Slash), PantrixShortcut(Key.Unknown)).forEach { other ->
            assertNotEquals(help, other)
        }
        assertNull(PantrixShortcut(Key.Slash).character)
        val unwritten = mapOf(' ' to "\\u0020", '\n' to "\\u000a", '\u001B' to "\\u001b", '\uD83D' to "\\ud83d")
        unwritten.forEach { (character, number) ->
            val refused = assertFailsWith<IllegalArgumentException> { PantrixShortcut(character) }
            assertTrue(refused.message.orEmpty().endsWith(number), "${refused.message}")
        }
    }

    /**
     * A character runs its shortcut where nothing types it, by the keys Android's keyboard has it on, Shift among them.
     * Another character does not, nor a key that types nothing, nor the character's own keys with Ctrl or Meta held.
     */
    @Test
    fun a_character_runs_its_shortcut_when_it_is_typed() = runComposeUiTest {
        var runs = 0
        setContent {
            Box(Modifier.testTag(FIELD).size(10.dp).onShortcut(PantrixShortcut('?')) { runs++ }.focusable())
        }
        onNodeWithTag(FIELD).requestFocus().performTyping('?')
        assertEquals(1, runs)
        onNodeWithTag(FIELD).performTyping('/')
        assertEquals(1, runs, "another character of the same key")
        onNodeWithTag(FIELD).performKeyInput {
            listOf(Key.DirectionLeft, Key.PageUp, Key.Escape, Key.Enter, Key.ShiftLeft).forEach { pressKey(it) }
            listOf(Key.CtrlLeft, Key.MetaLeft).forEach { held ->
                withKeyDown(held) { withKeyDown(Key.ShiftLeft) { pressKey(Key.Slash) } }
            }
        }
        assertEquals(1, runs, "keys that type nothing, and other shortcuts")
        onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Slash) } }
        assertEquals(2, runs, "by its keys")
    }

    /**
     * What has the focus is given a character first, unlike a key: a text field types it and the shortcut around it
     * does not run. Of two shortcuts the inner one runs, and the outer one shadows nothing.
     */
    @Test
    fun a_field_types_a_character_and_the_shortcut_around_it_does_not_run() = runComposeUiTest {
        val ran = mutableListOf<String>()
        val text = TextFieldState()
        var inner by mutableStateOf(false)
        setContent {
            Box(Modifier.onShortcut(PantrixShortcut('?')) { ran += "outer" }) {
                Column(Modifier.onShortcut(PantrixShortcut('?'), enabled = inner) { ran += "inner" }) {
                    BasicTextField(text, Modifier.testTag("typed"))
                    Box(Modifier.testTag(FIELD).size(10.dp).focusable())
                }
            }
        }
        onNodeWithTag("typed").requestFocus().performTyping('?')
        assertEquals("?" to emptyList<String>(), text.text.toString() to ran, "the field typed it")
        onNodeWithTag(FIELD).requestFocus().performTyping('?')
        assertEquals(listOf("outer"), ran)
        inner = true
        waitForIdle()
        onNodeWithTag(FIELD).performTyping('?')
        assertEquals(listOf("outer", "inner"), ran, "the inner one hears it first")
    }

    @Test
    fun shortcuts_with_the_same_keys_are_equal_and_name_their_fields() {
        val shortcut = PantrixShortcut(Key.K, ctrl = true)
        assertEquals(shortcut, PantrixShortcut(Key.K, ctrl = true))
        assertEquals(shortcut.hashCode(), PantrixShortcut(Key.K, ctrl = true).hashCode())
        val others = listOf(
            PantrixShortcut(Key.J, ctrl = true),
            PantrixShortcut(Key.K),
            PantrixShortcut(Key.K, ctrl = true, shift = true),
            PantrixShortcut(Key.K, ctrl = true, alt = true)
        )
        others.forEach { assertNotEquals(shortcut, it) }
        assertEquals(others.size + 1, (others + shortcut).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(shortcut, Key.K)
        assertEquals("PantrixShortcut(key=${Key.K}, ctrl=true, shift=false, alt=false)", shortcut.toString())
    }

    /**
     * A shortcut is pressed by its keys and no others: Shift or Alt more is another shortcut, and Meta, which Android
     * keeps for the system's own shortcuts, presses none.
     */
    @Test
    fun a_shortcut_is_pressed_by_its_keys_and_no_others() = runComposeUiTest {
        var runs = 0
        setContent {
            Box(Modifier.testTag(FIELD).size(10.dp).onShortcut(SEARCH) { runs++ }.focusable())
        }
        onNodeWithTag(FIELD).requestFocus()

        fun pressed(keys: KeyInjectionScope.() -> Unit): Boolean {
            val before = runs
            onNodeWithTag(FIELD).performKeyInput(keys)
            return runs > before
        }
        assertTrue(pressed { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }, "Ctrl+K")
        assertTrue(pressed { withKeyDown(Key.CtrlRight) { pressKey(Key.K) } }, "with the Ctrl on the right too")
        assertTrue(!pressed { withKeyDown(Key.CtrlLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.K) } } }, "+Shift")
        assertTrue(!pressed { withKeyDown(Key.CtrlLeft) { withKeyDown(Key.AltLeft) { pressKey(Key.K) } } }, "nor +Alt")
        assertTrue(!pressed { pressKey(Key.K) }, "nor K")
        assertTrue(!pressed { withKeyDown(Key.CtrlLeft) { pressKey(Key.J) } }, "nor Ctrl+J")
        assertTrue(!pressed { withKeyDown(Key.MetaLeft) { pressKey(Key.K) } }, "nor Meta+K")
        assertTrue(
            !pressed { withKeyDown(Key.CtrlLeft) { withKeyDown(Key.MetaLeft) { pressKey(Key.K) } } },
            "nor both"
        )
    }

    /**
     * The focused control is given neither the key that runs a shortcut nor its going up; a key that runs nothing, and
     * a shortcut that is not enabled, it is given.
     */
    @Test
    fun the_focused_control_is_not_given_the_keys_of_a_shortcut_that_ran() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        var runs = 0
        val given = mutableListOf<String>()
        setContent {
            Box(Modifier.onShortcut(SEARCH, enabled = enabled) { runs++ }) {
                Box(
                    Modifier
                        .testTag(FIELD)
                        .size(10.dp)
                        .onKeyEvent {
                            if (it.key == Key.K) given += "${it.type}"
                            false
                        }
                        .focusable()
                )
            }
        }
        onNodeWithTag(FIELD).requestFocus().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        assertEquals(1, runs)
        assertEquals(emptyList(), given, "neither the key going down nor up")
        onNodeWithTag(FIELD).performKeyInput { pressKey(Key.K) }
        assertEquals(listOf("${KeyEventType.KeyDown}", "${KeyEventType.KeyUp}"), given, "a key that runs nothing")
        given.clear()
        enabled = false
        waitForIdle()
        onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        assertEquals(1, runs, "a shortcut that is not enabled does not run")
        assertEquals(listOf("${KeyEventType.KeyDown}", "${KeyEventType.KeyUp}"), given, "and lets its key through")
    }

    /** A shortcut and what it runs, changed after it was composed, are the ones heard from then on. */
    @Test
    fun a_shortcut_changed_after_it_is_composed_is_the_one_heard() = runComposeUiTest {
        var shortcut by mutableStateOf(SEARCH)
        var second by mutableStateOf(false)
        val ran = mutableListOf<String>()
        setContent {
            val trigger = if (second) ({ ran += "second" }) else ({ ran += "first" })
            Box(Modifier.testTag(FIELD).size(10.dp).onShortcut(shortcut, onTrigger = trigger).focusable())
        }
        onNodeWithTag(FIELD).requestFocus().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        shortcut = PantrixShortcut(Key.J, ctrl = true)
        waitForIdle()
        onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.J) } }
        second = true
        waitForIdle()
        onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.J) } }
        assertEquals(listOf("first", "first", "second"), ran, "K, then J and not K, then J by what runs now")
    }

    /** The layout inspector names the two modifiers and what a shortcut holds. */
    @Test
    fun the_inspector_names_the_modifiers_and_what_a_shortcut_holds() {
        val shortcut = Modifier.onShortcut(SEARCH, enabled = false) {} as InspectableValue
        assertEquals("onShortcut", shortcut.nameFallback)
        assertEquals(
            listOf("shortcut" to SEARCH, "enabled" to false),
            shortcut.inspectableElements.map { it.name to it.value }.toList()
        )
        assertEquals("shortcutRoot", (Modifier.shortcutRoot() as InspectableValue).nameFallback)
    }

    /** Of two shortcuts one key presses, the outer one runs and the inner one is not given the key. */
    @Test
    fun of_two_shortcuts_one_key_presses_the_outer_one_runs() = runComposeUiTest {
        val ran = mutableListOf<String>()
        setContent {
            Box(Modifier.onShortcut(SEARCH) { ran += "outer" }) {
                Box(Modifier.testTag(FIELD).size(10.dp).onShortcut(SEARCH) { ran += "inner" }.focusable())
            }
        }
        onNodeWithTag(FIELD).requestFocus().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        assertEquals(listOf("outer"), ran)
    }

    /**
     * A window's root holds the focus while nothing inside it has it: at first, and once the focus has been cleared.
     * Its shortcuts are heard then. It gives the focus up to what asks for it.
     */
    @Test
    fun a_root_holds_the_focus_while_nothing_inside_has_it() = runComposeUiTest {
        var root: FocusState? = null
        var runs = 0
        lateinit var focus: FocusManager
        setContent {
            focus = LocalFocusManager.current
            Window(onRoot = { root = it }, onRun = { runs++ })
        }
        waitForIdle()
        assertEquals(true, root?.isFocused, "at first")
        onNodeWithTag(ROOT).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        assertEquals(1, runs, "heard with nothing else focused")
        onNodeWithTag(FIRST).requestFocus().assertIsFocused()
        assertEquals(true, root?.hasFocus == true && root.isFocused == false, "given up to what asked for it")
        onNodeWithTag(FIRST).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
        assertEquals(2, runs, "and heard from inside")
        runOnIdle { focus.clearFocus() }
        waitForIdle()
        assertEquals(true, root?.isFocused, "taken back once the focus is cleared")
    }

    /**
     * Two roots side by side, as two screens of one window while one gives way to the other: the focus settles on one
     * of them and stays there. Each used to take it back as the other took it, without end.
     */
    @Test
    fun two_roots_side_by_side_do_not_take_the_focus_from_each_other() = runComposeUiTest {
        mainClock.autoAdvance = false
        val heard = mutableListOf<Pair<Int, FocusState>>()
        setContent {
            Column {
                repeat(2) { side -> Box(Modifier.onFocusChanged { heard += side to it }.shortcutRoot().size(10.dp)) }
            }
        }
        repeat(SETTLING) { mainClock.advanceTimeByFrame() }
        val settled = heard.size
        repeat(SETTLING * 4) { mainClock.advanceTimeByFrame() }
        assertEquals(settled, heard.size, "the focus settled")
        val last = (0..1).map { side -> heard.lastOrNull { it.first == side }?.second }
        assertEquals(1, last.count { it?.isFocused == true }, "on one of them")
    }

    /**
     * Tab goes from the root into what it holds, and Shift+Tab to its last control; round from the last control to the
     * first, and back, they pass it by.
     */
    @Test
    fun the_root_is_no_stop_for_tab() = runComposeUiTest {
        var root: FocusState? = null
        lateinit var focus: FocusManager
        setContent {
            focus = LocalFocusManager.current
            Window(onRoot = { root = it }, onRun = {})
        }
        waitForIdle()
        assertEquals(true, root?.isFocused)
        // As the key goes down, as Tab does everywhere.
        onNodeWithTag(ROOT).performKeyInput { keyDown(Key.Tab) }
        onNodeWithTag(FIRST).assertIsFocused()
        onNodeWithTag(FIRST).performKeyInput { keyUp(Key.Tab) }
        onNodeWithTag(FIRST).assertIsFocused()
        onNodeWithTag(FIRST).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(LAST).assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(FIRST).assertIsFocused()
        onNodeWithTag(FIRST).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag(LAST).assertIsFocused()
        runOnIdle { focus.clearFocus() }
        waitForIdle()
        assertEquals(true, root?.isFocused)
        onNodeWithTag(ROOT).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag(LAST).assertIsFocused()
    }

    /** Only a Tab going down takes the focus from the root: one let go of there leaves it where it is. */
    @Test
    fun only_a_tab_going_down_takes_the_focus_from_the_root() = runComposeUiTest {
        var root: FocusState? = null
        lateinit var focus: FocusManager
        setContent {
            focus = LocalFocusManager.current
            Window(onRoot = { root = it }, onRun = {})
        }
        waitForIdle()
        onNodeWithTag(ROOT).performKeyInput { keyDown(Key.Tab) }
        onNodeWithTag(FIRST).assertIsFocused()
        runOnIdle { focus.clearFocus() }
        waitForIdle()
        assertEquals(true, root?.isFocused, "taken back while the key is down")
        onNodeWithTag(ROOT).performKeyInput { keyUp(Key.Tab) }
        assertEquals(true, root?.isFocused, "and kept as it is let go")
    }

    /** A root that has the focus is told of it by what watches it from outside. */
    @Composable
    private fun Window(
        onRoot: (FocusState) -> Unit,
        onRun: () -> Unit
    ) {
        Column(Modifier.testTag(ROOT).onFocusChanged(onRoot).shortcutRoot().onShortcut(SEARCH, onTrigger = onRun)) {
            Box(Modifier.testTag(FIRST).size(10.dp).focusable())
            Box(Modifier.testTag(LAST).size(10.dp).focusable())
        }
    }
}

/** Types [character] with the keys Android's own keyboard has it on. */
private fun SemanticsNodeInteraction.performTyping(character: Char) {
    val keyboard = KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD)
    checkNotNull(keyboard.getEvents(charArrayOf(character))).forEach { performKeyPress(KeyEvent(it)) }
}

private val SEARCH = PantrixShortcut(Key.K, ctrl = true)

private const val FIELD = "field"
private const val ROOT = "root"
private const val FIRST = "first"
private const val LAST = "last"

/** How many frames the focus is given to settle in. */
private const val SETTLING = 5
