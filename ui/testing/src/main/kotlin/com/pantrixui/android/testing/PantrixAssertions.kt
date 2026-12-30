package com.pantrixui.android.testing

import android.view.KeyCharacterMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeysDown
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.keyboard.PantrixShortcut

/**
 * Asserts that the theme's diagnostics found nothing on the screen: no control without a name, no words too faint to
 * read on what they stand on, no touch target squeezed, no tag on two nodes. A squeezed touch target is reported once
 * it has lasted half a second and a tag on two nodes once it has lasted a second and a half, so the test's clock is
 * moved on past that first, as [advanceTimeBy] moves it. [findings] is the sink the screen's theme was given, as
 * [PantrixTestTheme]'s `findings`.
 *
 * @throws AssertionError naming each finding.
 */
@ExperimentalTestApi
public fun ComposeUiTest.assertNoFindings(findings: PantrixFindings) {
    advanceTimeBy(SETTLING_MILLIS)
    waitForIdle()
    val found = findings.all
    if (found.isNotEmpty()) {
        throw AssertionError("The diagnostics found ${found.size}:\n" + found.joinToString("\n") { "- ${it.told()}" })
    }
}

/**
 * Asserts that a screen reader names the node [name]: by what describes it where something does, its content
 * description, and otherwise by its text. A control a screen reader names by nothing is a finding of the diagnostics
 * as well.
 *
 * @throws AssertionError where it is named otherwise.
 */
public fun SemanticsNodeInteraction.assertHasName(name: String): SemanticsNodeInteraction {
    val said = fetchSemanticsNode("Failed to read the name of the node.").nameRead()
    if (said != name) throw AssertionError("A screen reader names the node ${said?.let { "'$it'" }}, not '$name'.")
    return this
}

/**
 * Asserts that a finger has as much of the node to press, each way, as [platform] asks of a control: by default
 * Android's 48dp, and what a screen's theme was given where it has conventions of its own. What counts is the region
 * that takes a press, which may reach past what is drawn.
 *
 * @throws AssertionError where it is smaller either way.
 */
public fun SemanticsNodeInteraction.assertTouchTargetOf(
    platform: PantrixPlatform = PantrixPlatform.of()
): SemanticsNodeInteraction {
    val node = fetchSemanticsNode("Failed to read the touch target of the node.")
    val least = platform.minTouchTarget
    val size = with(node.layoutInfo.density) { node.touchBoundsInRoot.size.toDpSize() }
    if (size.width < least - TOLERANCE || size.height < least - TOLERANCE) {
        throw AssertionError("The node takes a press in $size, less than $least each way.")
    }
    return this
}

/**
 * Presses [shortcut] on the node as a keyboard plugged into the device does: its modifiers held, Ctrl first, and its
 * key pressed. The node takes the keys where it has the focus or holds what has it.
 *
 * A shortcut that is a character, `PantrixShortcut('?')`, is typed as Android's own keyboard types it, whatever keys it
 * takes there. A character that keyboard has no key for, as a letter with a mark of its own, cannot be typed.
 *
 * @throws IllegalArgumentException where Android's keyboard has no key for the shortcut's character.
 */
public fun SemanticsNodeInteraction.performShortcut(shortcut: PantrixShortcut): SemanticsNodeInteraction {
    val character = shortcut.character
    if (character != null) {
        keysTyping(character).forEach { performKeyPress(it) }
        return this
    }
    return performKeyInput {
        val held = listOfNotNull(
            Key.CtrlLeft.takeIf { shortcut.ctrl },
            Key.ShiftLeft.takeIf { shortcut.shift },
            Key.AltLeft.takeIf { shortcut.alt }
        )
        withKeysDown(held) { pressKey(shortcut.key) }
    }
}

/** What Android's own keyboard sends as it types [character]: its key, and those held with it, going down and up. */
private fun keysTyping(character: Char): List<KeyEvent> {
    val keyboard = KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD)
    val events = requireNotNull(keyboard.getEvents(charArrayOf(character))) { "No key types '$character' on Android" }
    return events.map(::KeyEvent)
}

/**
 * Pastes [text] on the node as a reader does, by the paste key: [text] goes on [clipboard] first, as another app's
 * copy would, and V is pressed with Ctrl. What hears the key away from a text field, `Modifier.onPaste`, has [text].
 *
 * [clipboard] is the one the screen's theme was given, [PantrixTestTheme]'s `clipboard`. The node takes the key where
 * it has the focus or holds what has it. A text field is typed into with `performTextInput`.
 *
 * ```
 * val clipboard = TestClipboard()
 * setContent { PantrixTestTheme(clipboard = clipboard) { StartScreen(open = { opened += it }) } }
 * onPantrixNode("Screen", "start").performPaste("{\"a\": 1}", clipboard)
 * assertEquals(listOf("{\"a\": 1}"), opened)
 * ```
 */
public fun SemanticsNodeInteraction.performPaste(
    text: String,
    clipboard: TestClipboard
): SemanticsNodeInteraction {
    clipboard.putText(text)
    return performKeyInput { withKeysDown(listOf(Key.CtrlLeft)) { pressKey(Key.V) } }
}

/**
 * The text the node shows: what it holds where it is a text field, and otherwise its texts and those of what it
 * merges, in their order, one to a line. Empty where it shows none.
 */
public fun SemanticsNodeInteraction.readText(): String {
    val config = fetchSemanticsNode("Failed to read the text of the node.").config
    config.getOrNull(SemanticsProperties.EditableText)?.let { return it.text }
    return config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString("\n") { it.text }
}

/** What a screen reader names the node by: its content description, or its text; null where it has neither. */
private fun SemanticsNode.nameRead(): String? =
    config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(", ")
        ?: config.getOrNull(SemanticsProperties.Text)?.joinToString(", ") { it.text }

/** A finding as a line of a failed assertion: what was found, on what, and the diagnostics' own words. */
private fun PantrixFinding.told(): String =
    listOfNotNull(check.name, component, testTag?.let { "($it)" }).joinToString(" ") + ": $message"

/** How long a finding of the layout lasts before it is reported, and a frame more: what `assertNoFindings` waits. */
private const val SETTLING_MILLIS = 1_600L

/** How far a size may fall short of a touch target and still be it: half a dp, as a pixel is rounded. */
private val TOLERANCE = 0.5.dp
