package com.pantrixui.android.testing

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.keyboard.onShortcut
import com.pantrixui.android.foundation.keyboard.shortcutRoot
import com.pantrixui.android.foundation.platform.onPaste
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** What a test asserts of a node, and does to it, in Pantrix's own terms. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixAssertionsTest {
    /** A node is named by what describes it where something does, and otherwise by its text. */
    @Test
    fun a_node_is_named_by_its_description_or_its_text() = runComposeUiTest {
        setContent {
            Column {
                Box(Modifier.tagged("IconButton", "close").semantics { contentDescription = "Close" })
                Box(
                    Modifier.tagged("Button", "save").semantics {
                        text = AnnotatedString("Save")
                        contentDescription = "Save the draft"
                    }
                )
                Box(Modifier.tagged("Text", "title").semantics { text = AnnotatedString("Orders") })
            }
        }
        onPantrixNode("IconButton", "close").assertHasName("Close")
        onPantrixNode("Button", "save").assertHasName("Save the draft")
        onPantrixNode("Text", "title").assertHasName("Orders")
        val failure = assertFailsWith<AssertionError> { onPantrixNode("Text", "title").assertHasName("Order") }
        assertTrue("'Orders'" in failure.message.orEmpty(), "${failure.message}")
    }

    /** A node's text is what a text field holds, and otherwise its texts one to a line. */
    @Test
    fun a_node_s_text_is_read() = runComposeUiTest {
        setContent {
            Column {
                Box(
                    Modifier.tagged("TextField", "email").semantics {
                        text = AnnotatedString("Email")
                        editableText = AnnotatedString("ada@example.com")
                    }
                )
                Box(Modifier.tagged("Card", "plan").semantics(mergeDescendants = true) {}) {
                    Box(Modifier.semantics { text = AnnotatedString("Pro") })
                    Box(Modifier.semantics { text = AnnotatedString("12 € a month") })
                }
                Box(Modifier.tagged("Divider", "top"))
            }
        }
        assertEquals("ada@example.com", onPantrixNode("TextField", "email").readText())
        assertEquals("Pro\n12 € a month", onPantrixNode("Card", "plan").readText())
        assertEquals("", onPantrixNode("Divider", "top").readText())
    }

    /**
     * A touch target is Android's 48dp unless the test gives other conventions; what counts is the region that takes a
     * press.
     */
    @Test
    fun a_touch_target_is_android_s_unless_other_conventions_are_given() = runComposeUiTest {
        setContent {
            Column {
                Box(Modifier.tagged("IconButton", "small").size(44.dp, 44.dp))
                Box(Modifier.tagged("IconButton", "narrow").size(32.dp, 48.dp))
                Box(Modifier.tagged("IconButton", "large").size(48.dp, 48.dp))
            }
        }
        val small = onPantrixNode("IconButton", "small")
        val failure = assertFailsWith<AssertionError> { small.assertTouchTargetOf() }
        assertTrue("48" in failure.message.orEmpty(), "${failure.message}")
        small.assertTouchTargetOf(PantrixPlatform(minTouchTarget = 44.dp))
        assertFailsWith<AssertionError> { onPantrixNode("IconButton", "narrow").assertTouchTargetOf() }
        onPantrixNode("IconButton", "large").assertTouchTargetOf()
    }

    /** A shortcut is pressed with its modifiers held, Ctrl first: one with Shift more is another shortcut. */
    @Test
    fun a_shortcut_is_pressed_with_its_modifiers() = runComposeUiTest {
        val search = PantrixShortcut(Key.K, ctrl = true)
        val shifted = PantrixShortcut(Key.K, ctrl = true, shift = true)
        val refresh = PantrixShortcut(Key.F5)
        val pressed = mutableListOf<String>()
        val focus = FocusRequester()
        setContent {
            PantrixTestTheme {
                // Of a size: on Android a node of none takes no focus.
                Box(
                    Modifier
                        .size(20.dp)
                        .tagged("Screen", "orders")
                        .onShortcut(search) { pressed += "search" }
                        .onShortcut(shifted) { pressed += "shifted" }
                        .onShortcut(refresh) { pressed += "refresh" }
                        .focusRequester(focus)
                        .focusable()
                )
            }
        }
        runOnIdle { focus.requestFocus() }
        val screen = onPantrixNode("Screen", "orders")
        screen.performShortcut(search)
        screen.performShortcut(shifted)
        screen.performShortcut(refresh)
        assertEquals(listOf("search", "shifted", "refresh"), pressed)
    }

    /** A shortcut that is a character is typed by the keys Android's keyboard has it on, Shift among them. */
    @Test
    fun a_shortcut_that_is_a_character_is_typed() = runComposeUiTest {
        val pressed = mutableListOf<Char>()
        val focus = FocusRequester()
        setContent {
            PantrixTestTheme {
                Box(
                    Modifier
                        .size(20.dp)
                        .tagged("Screen", "orders")
                        .onShortcut(PantrixShortcut('?')) { pressed += '?' }
                        .onShortcut(PantrixShortcut('/')) { pressed += '/' }
                        .focusRequester(focus)
                        .focusable()
                )
            }
        }
        runOnIdle { focus.requestFocus() }
        val screen = onPantrixNode("Screen", "orders")
        screen.performShortcut(PantrixShortcut('?'))
        screen.performShortcut(PantrixShortcut('/'))
        assertEquals(listOf('?', '/'), pressed)
    }

    /** A paste by the key brings its text to what hears it, and the text goes on the clipboard. */
    @Test
    fun a_paste_brings_its_text_to_what_hears_it() = runComposeUiTest {
        val clipboard = TestClipboard()
        val pasted = mutableListOf<String>()
        val focus = FocusRequester()
        setContent {
            PantrixTestTheme(clipboard = clipboard) {
                // Of a size: on Android a node of none takes no focus.
                Box(
                    Modifier
                        .size(20.dp)
                        .tagged("Screen", "start")
                        .onPaste { pasted += it }
                        .focusRequester(focus)
                        .focusable()
                )
            }
        }
        runOnIdle { focus.requestFocus() }
        val screen = onPantrixNode("Screen", "start")
        screen.performPaste(PASTED, clipboard)
        screen.performPaste("[2]", clipboard)
        waitForIdle()
        assertEquals(listOf(PASTED, "[2]"), pasted)
        assertEquals("[2]", clipboard.text())
    }

    /**
     * On a window's root after `shortcutRoot`, whose focus is the root's own, as an app's start screen hears a paste:
     * the node that hears it stands after the one that takes the focus.
     */
    @Test
    fun a_paste_is_heard_on_a_window_s_root_after_its_shortcut_root() = runComposeUiTest {
        val clipboard = TestClipboard()
        val pasted = mutableListOf<String>()
        setContent {
            PantrixTestTheme(clipboard = clipboard) {
                Box(Modifier.size(100.dp).tagged("Screen", "start").shortcutRoot().onPaste { pasted += it })
            }
        }
        waitForIdle()
        onPantrixNode("Screen", "start").performPaste(PASTED, clipboard)
        waitForIdle()
        assertEquals(listOf(PASTED), pasted)
    }

    /** A Pantrix tag on a node, as a component would set it. */
    private fun Modifier.tagged(
        component: String,
        tagKey: String
    ): Modifier = pantrixTestTag(pantrixTestTagOf(component, tagKey))

    private companion object {
        /** A document as a reader pastes one, with a line break and letters beyond ASCII. */
        const val PASTED = "{\"city\": \"İzmir\",\n \"a\": 1}"
    }
}
