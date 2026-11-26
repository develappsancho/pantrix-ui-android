package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.commandShortcuts
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** The commands' own shortcuts: each runs its command, one that cannot be run lets its key through, the first wins. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CommandShortcutsTest {
    @Test
    fun each_command_s_shortcut_runs_it_and_one_that_cannot_be_run_lets_its_key_through() = runComposeUiTest {
        val ran = mutableListOf<String>()
        val given = mutableListOf<Key>()
        setContent {
            Box(Modifier.commandShortcuts(COMMANDS, onRun = { ran += it.key })) {
                Box(
                    Modifier
                        .testTag(FIELD)
                        .size(10.dp)
                        .onKeyEvent {
                            if (it.type == KeyEventType.KeyDown) given += it.key
                            false
                        }
                        .focusable()
                )
            }
        }
        onNodeWithTag(FIELD).requestFocus()
        listOf(Key.B, Key.I, Key.D, Key.U).forEach { letter ->
            onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(letter) } }
        }
        onNodeWithTag(FIELD).performKeyInput { pressKey(Key.B) }
        assertEquals(listOf("bold", "italic", "first"), ran, "delete cannot be run; of two with one shortcut the first")
        assertEquals(listOf(Key.CtrlLeft, Key.CtrlLeft, Key.CtrlLeft, Key.D, Key.CtrlLeft, Key.B), given)
    }
}

private const val FIELD = "field"

private val COMMANDS = listOf(
    PantrixCommand(key = "bold", label = "Bold", shortcut = PantrixShortcut(Key.B, ctrl = true)),
    PantrixCommand(key = "plain", label = "Plain"),
    PantrixCommand(key = "italic", label = "Italic", shortcut = PantrixShortcut(Key.I, ctrl = true)),
    PantrixCommand(
        key = "delete",
        label = "Delete",
        shortcut = PantrixShortcut(Key.D, ctrl = true),
        enabled = false
    ),
    PantrixCommand(key = "first", label = "Underline", shortcut = PantrixShortcut(Key.U, ctrl = true)),
    PantrixCommand(key = "second", label = "Underline again", shortcut = PantrixShortcut(Key.U, ctrl = true))
)
