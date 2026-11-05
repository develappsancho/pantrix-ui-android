package com.pantrixui.android.foundation.platform

import android.content.ClipData
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.KeyInjectionScope
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A paste heard around the focus: Ctrl+V reads the clipboard, the key a text field pastes by as well. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class OnPasteTest {
    @Test
    fun the_paste_key_hands_the_clipboard_s_text_to_the_node_around_the_focus() = runComposeUiTest {
        val pasted = mutableListOf<String>()
        onAClipboardHolding(CLIP_TEXT) {
            Box(Modifier.onPaste { pasted += it }) { Focusable() }
        }
        pasteInside()
        assertPasted(listOf(CLIP_TEXT), pasted)
    }

    /** After the node that takes the focus, in its own chain, as on a window's root after `shortcutRoot`. */
    @Test
    fun after_the_node_that_takes_the_focus_in_its_chain_it_hears_the_paste_key() = runComposeUiTest {
        val pasted = mutableListOf<String>()
        onAClipboardHolding(CLIP_TEXT) {
            Box(Modifier.size(10.dp).testTag(INSIDE).focusable().onPaste { pasted += it })
        }
        pasteInside()
        assertPasted(listOf(CLIP_TEXT), pasted)
    }

    /** A paste before the focus is inside is heard by nothing: the key goes to what has the focus. */
    @Test
    fun the_paste_key_is_heard_only_around_the_focus() = runComposeUiTest {
        val pasted = mutableListOf<String>()
        onAClipboardHolding(CLIP_TEXT) {
            Box(Modifier.onPaste { pasted += it }.size(10.dp))
            Focusable()
        }
        pasteInside()
        assertEquals(emptyList(), pasted)
    }

    /**
     * A field pastes the key into itself, and keeps it from the node around it. The field reads the system's
     * clipboard, as fields do; the node around it reads the test's, which holds a text.
     */
    @Test
    fun a_field_inside_pastes_into_itself_and_the_node_hears_nothing() = runComposeUiTest {
        val pasted = mutableListOf<String>()
        setContent {
            val system = LocalClipboard.current
            CompositionLocalProvider(LocalClipboard provides holding(CLIP_TEXT)) {
                Box(Modifier.onPaste { pasted += it }) {
                    CompositionLocalProvider(LocalClipboard provides system) {
                        BasicTextField(rememberTextFieldState(), Modifier.testTag(INSIDE))
                    }
                }
            }
        }
        pasteInside()
        assertEquals(emptyList(), pasted)
    }

    @Test
    fun of_two_nodes_around_the_focus_the_inner_one_has_the_paste() = runComposeUiTest {
        val outer = mutableListOf<String>()
        val inner = mutableListOf<String>()
        onAClipboardHolding(CLIP_TEXT) {
            Box(Modifier.onPaste { outer += it }) {
                Box(Modifier.onPaste { inner += it }) { Focusable() }
            }
        }
        pasteInside()
        assertPasted(listOf(CLIP_TEXT), inner)
        assertEquals(emptyList(), outer)
    }

    @Test
    fun a_node_that_is_not_enabled_leaves_the_paste_to_the_one_around_it() = runComposeUiTest {
        val outer = mutableListOf<String>()
        val inner = mutableListOf<String>()
        onAClipboardHolding(CLIP_TEXT) {
            Box(Modifier.onPaste { outer += it }) {
                Box(Modifier.onPaste(enabled = false) { inner += it }) { Focusable() }
            }
        }
        pasteInside()
        assertEquals(emptyList(), inner)
        assertPasted(listOf(CLIP_TEXT), outer)
    }

    @Test
    fun a_clipboard_that_holds_no_text_pastes_nothing() = runComposeUiTest {
        val pasted = mutableListOf<String>()
        onAClipboardHolding(null) {
            Box(Modifier.onPaste { pasted += it }) { Focusable() }
        }
        pasteInside()
        assertEquals(emptyList(), pasted)
    }

    @Composable
    private fun Focusable() {
        Box(Modifier.size(10.dp).testTag(INSIDE).focusable())
    }

    /** Shows [content] on a clipboard of the test's own holding [text]. */
    private fun ComposeUiTest.onAClipboardHolding(
        text: String?,
        content: @Composable () -> Unit
    ) {
        setContent {
            CompositionLocalProvider(LocalClipboard provides holding(text), content = content)
        }
    }

    /** A clipboard of the test's own, holding [text] as Android holds a copy, or nothing. */
    private fun holding(text: String?): RecordingClipboard =
        RecordingClipboard().apply { if (text != null) entries += ClipEntry(ClipData.newPlainText(CLIP_LABEL, text)) }

    /** Focuses the control inside, and presses the paste on it: Ctrl+V. */
    private fun ComposeUiTest.pasteInside() {
        onNodeWithTag(INSIDE).requestFocus()
        onNodeWithTag(INSIDE).performKeyInput { pressPaste() }
        waitForIdle()
    }

    /** Waits for what is to be pasted, which is read in a coroutine, and holds that [pasted] is [expected]. */
    private fun ComposeUiTest.assertPasted(
        expected: List<String>,
        pasted: List<String>
    ) {
        if (expected.isNotEmpty()) waitUntil(timeoutMillis = WAIT_MILLIS) { pasted.size >= expected.size }
        assertEquals(expected, pasted)
    }

    private fun KeyInjectionScope.pressPaste() {
        withKeyDown(Key.CtrlLeft) { pressKey(Key.V) }
    }

    private companion object {
        const val INSIDE = "inside"
        const val WAIT_MILLIS = 2_000L
    }
}
