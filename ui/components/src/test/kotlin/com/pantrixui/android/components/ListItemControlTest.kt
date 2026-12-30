package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.listitem.ListItemControl
import com.pantrixui.android.components.data.listitem.PantrixListItem
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A list's row that is a switch or a checkbox as a whole: laid out as the rows around it that lead on, turned by a
 * press anywhere on it and by the keys, and told to TalkBack as the one control it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ListItemControlTest {
    /** Under a row that leads on, its words start where theirs do and it is as tall, for the lines it has. */
    @Test
    fun it_lines_up_with_the_rows_that_lead_on() = runComposeUiTest {
        var supporting by mutableStateOf<String?>("Turkish")
        setContent {
            TestTheme {
                Column(Modifier.width(WIDTH)) {
                    PantrixListItem("Language", supportingText = supporting, onClick = {}, tagKey = "leads")
                    ListItemControl.entries.forEach { control ->
                        PantrixListItem(
                            headline = control.name,
                            checked = true,
                            onCheckedChange = {},
                            control = control,
                            supportingText = supporting,
                            tagKey = control.name.lowercase()
                        )
                    }
                }
            }
        }
        listOf("Turkish", null).forEach { under ->
            supporting = under
            waitForIdle()
            val leads = boundsOf("ListItem_leads")
            val words = onNodeWithText("Language", useUnmergedTree = true).getUnclippedBoundsInRoot()
            ListItemControl.entries.forEach { control ->
                val row = boundsOf("ListItem_${control.name.lowercase()}")
                val own = onNodeWithText(control.name, useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertEquals(leads.bottom - leads.top, row.bottom - row.top, "how tall, $control over $under")
                assertEquals(words.left, own.left, "where its words start, $control over $under")
                assertEquals(words.top - leads.top, own.top - row.top, "how far down, $control over $under")
            }
        }
    }

    /** One press on the words, or beside them, asks for the other value once, is felt and is reported with it. */
    @Test
    fun a_press_anywhere_on_the_row_turns_it() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        var on by mutableStateOf(false)
        val asked = mutableListOf<Boolean>()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                PantrixListItem(
                    headline = "Dark mode",
                    checked = on,
                    onCheckedChange = {
                        asked += it
                        on = it
                    },
                    modifier = Modifier.width(WIDTH),
                    tagKey = KEY
                )
            }
        }
        onNodeWithTag(ROW).performClick()
        waitForIdle()
        onNodeWithTag(ROW).performTouchInput { click(centerRight.copy(x = width - 4f)) }
        waitForIdle()
        assertEquals(listOf(true, false), asked)
        assertEquals(listOf(HapticType.ToggleOn, HapticType.ToggleOff), haptics.played)
        val told = listOf("true", "false")
            .map { PantrixUiEvent("ListItem", "toggle", ROW, null, mapOf("checked" to it)) }
        assertEquals(told, analytics.events)
    }

    /** Tab comes to the row, and Space and Enter turn it, as they do a switch. */
    @Test
    fun the_keys_turn_it() = runComposeUiTest {
        val asked = mutableListOf<Boolean>()
        setKeyboardContent {
            TestTheme { PantrixListItem("Dark mode", checked = false, onCheckedChange = { asked += it }, tagKey = KEY) }
        }
        onNodeWithTag(ROW).requestFocus().performKeyInput {
            pressKey(Key.Spacebar)
            pressKey(Key.Enter)
        }
        assertEquals(listOf(true, true), asked)
    }

    /** TalkBack hears one control, named by the row's words, with its state in the theme's language. */
    @Test
    fun talkback_hears_one_control_named_by_the_row_s_words() = runComposeUiTest {
        var control by mutableStateOf(ListItemControl.Switch)
        var on by mutableStateOf(true)
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                PantrixListItem(
                    headline = "Koyu tema",
                    checked = on,
                    onCheckedChange = {},
                    control = control,
                    supportingText = "Göz yormaz",
                    tagKey = KEY
                )
            }
        }
        val roles = listOf(ListItemControl.Switch to Role.Switch, ListItemControl.Checkbox to Role.Checkbox)
        roles.forEach { (one, role) ->
            control = one
            listOf(true to "Açık", false to "Kapalı").forEach { (checked, state) ->
                on = checked
                waitForIdle()
                val said = onNodeWithTag(ROW).fetchSemanticsNode().config
                assertEquals(role, said[SemanticsProperties.Role])
                assertEquals(ToggleableState(checked), said[SemanticsProperties.ToggleableState])
                assertEquals(state, said[SemanticsProperties.StateDescription], "$one")
                assertEquals(listOf("Koyu tema", "Göz yormaz"), said[SemanticsProperties.Text].map { it.text })
                assertTrue(onNodeWithTag(ROW).fetchSemanticsNode().children.isEmpty(), "nothing is heard by itself")
            }
        }
    }

    /** Read-only it takes no press and no focus, and disabled it says so: both still say what they are and stand at. */
    @Test
    fun one_that_is_only_read_and_one_that_is_disabled_say_their_state_and_take_no_press() = runComposeUiTest {
        val asked = mutableListOf<Boolean>()
        setContent {
            TestTheme {
                Column {
                    PantrixListItem("Read", checked = true, onCheckedChange = null, tagKey = "read")
                    PantrixListItem("Off", true, onCheckedChange = { asked += it }, enabled = false, tagKey = "off")
                }
            }
        }
        val on = SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On)
        onNodeWithTag("ListItem_read").assertHasNoClickAction().assert(on)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
        assertNull(onNodeWithTag("ListItem_read").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Disabled))
        onNodeWithTag("ListItem_off").assertIsNotEnabled().assert(on).performClick()
        assertEquals(emptyList(), asked)
    }

    /** At the start the control stands before what leads the row, and at the end after the words. */
    @Test
    fun the_control_stands_at_the_row_s_end_or_at_its_start() = runComposeUiTest {
        var position by mutableStateOf(ControlPosition.End)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixListItem(
                    headline = "Photo",
                    checked = true,
                    onCheckedChange = {},
                    modifier = Modifier.width(140.dp),
                    control = ListItemControl.Checkbox,
                    controlPosition = position,
                    leading = { Box(Modifier.testTag(LEADS).size(8.dp)) },
                    tagKey = KEY
                )
            }
        }
        val leads = boundsOf(LEADS)
        val row = boundsOf(ROW)
        val words = onNodeWithText("Photo", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val box = boxOf(TOLD_APART.primary.color)
        assertTrue(leads.right < words.left && box.first > (words.right - row.left).value, "after the words: $box")
        position = ControlPosition.Start
        waitForIdle()
        val before = boxOf(TOLD_APART.primary.color)
        val moved = boundsOf(LEADS)
        assertTrue(before.second < (moved.left - row.left).value, "before what leads the row: $before, $moved")
    }

    /** The control is drawn in the theme's own colours, and disabled in the disabled ones, whatever the row's are. */
    @Test
    fun the_control_is_in_the_theme_s_colours() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        var control by mutableStateOf(ListItemControl.Switch)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixListItem(
                    headline = "Photo",
                    checked = true,
                    onCheckedChange = {},
                    modifier = Modifier.width(140.dp),
                    control = control,
                    enabled = enabled,
                    tagKey = KEY
                )
            }
        }
        ListItemControl.entries.forEach { one ->
            control = one
            enabled = true
            waitForIdle()
            assertTrue(drawnAs(ROW).shows(TOLD_APART.primary.color), "$one")
            enabled = false
            waitForIdle()
            assertTrue(!drawnAs(ROW).shows(TOLD_APART.primary.color), "a disabled $one in the primary role")
            assertTrue(drawnAs(ROW).shows(TOLD_APART.disabledContainer), "a disabled $one in the disabled colours")
        }
    }

    /** Where along the row, in dp, [color] is drawn: its left and its right. */
    private fun ComposeUiTest.boxOf(color: Color): Pair<Float, Float> {
        val box = assertNotNull(drawnAs(ROW).boundsOf(color))
        return box.left / PIXELS to box.right / PIXELS
    }

    private companion object {
        const val KEY = "dark"
        const val ROW = "ListItem_dark"
        const val LEADS = "leads"
        val WIDTH = 360.dp

        /** The pixels of a dp on a [ColorPage]. */
        const val PIXELS = 4f
    }
}
