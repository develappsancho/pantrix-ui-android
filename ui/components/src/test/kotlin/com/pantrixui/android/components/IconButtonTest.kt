package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** A button that is only an icon: named by its description, reported like a button, and as large as a touch needs. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class IconButtonTest {
    @Test
    fun a_click_runs_the_action_and_is_reported() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixIconButton(
                    imageVector = PantrixIcons.Close,
                    contentDescription = "Close",
                    onClick = { clicks++ },
                    variant = ButtonVariant.Soft,
                    tagKey = "close"
                )
            }
        }
        onNodeWithContentDescription("Close")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .performClick()
        assertEquals(1, clicks)
        val event = analytics.events.single()
        assertEquals(
            listOf("IconButton", "click", "IconButton_close"),
            listOf(event.component, event.action, event.testTag)
        )
        assertEquals(mapOf("variant" to "Soft"), event.props)
    }

    @Test
    fun a_disabled_icon_button_does_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixIconButton(
                    imageVector = PantrixIcons.Close,
                    contentDescription = "Close",
                    onClick = { clicks++ },
                    enabled = false
                )
            }
        }
        onNodeWithContentDescription("Close").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
        assertTrue(analytics.events.isEmpty(), "a disabled icon button reported ${analytics.events}")
    }

    /**
     * What a disabled icon button holds is drawn in the disabled content's colour, which [TOLD_APART] tells from a
     * disabled text's and from an edge's under a pointer.
     */
    @Test
    fun a_disabled_icon_button_gives_what_it_holds_the_disabled_content_colour() = runComposeUiTest {
        var given = Color.Unspecified
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixIconButton(contentDescription = "Close", onClick = {}, enabled = false) {
                    given = LocalPantrixContentColor.current
                }
            }
        }
        assertEquals(TOLD_APART.disabledContent, given)
    }

    /**
     * An icon button with no fill of its own, on a fill that says what is written on it, is written as the fill says:
     * the theme's `primary` would hardly be told from it. One that cannot be pressed keeps a share of that, and one
     * with a fill of its own keeps its colours. On the theme's grounds, which give their own ink, it keeps `primary`.
     */
    @Test
    fun on_a_fill_an_icon_button_with_no_fill_of_its_own_is_written_as_the_fill_says() = runComposeUiTest {
        val given = mutableMapOf<String, Color>()
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_AMBER) {
                    for ((key, variant, enabled) in listOf(
                        Triple("text", ButtonVariant.Text, true),
                        Triple("outline", ButtonVariant.Outline, true),
                        Triple("off", ButtonVariant.Text, false),
                        Triple("solid", ButtonVariant.Solid, true)
                    )) {
                        PantrixIconButton(
                            contentDescription = key,
                            onClick = {},
                            variant = variant,
                            enabled = enabled
                        ) { given[key] = LocalPantrixContentColor.current }
                    }
                }
                ProvidePantrixContentColor(TOLD_APART.textPrimary) {
                    PantrixIconButton(contentDescription = "ground", onClick = {}, variant = ButtonVariant.Text) {
                        given["ground"] = LocalPantrixContentColor.current
                    }
                }
            }
        }
        assertEquals(OWN_AMBER, given["text"])
        assertEquals(OWN_AMBER, given["outline"])
        assertEquals(OWN_AMBER.copy(alpha = 0.38f), given["off"])
        assertEquals(TOLD_APART.primary.onColor, given["solid"])
        assertEquals(TOLD_APART.primary.color, given["ground"])
    }

    /** A pointer over an icon button lays a light cover of its icon's colour on it, and the cover goes with it. */
    @Test
    fun a_pointer_over_an_icon_button_lays_a_cover_on_it() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixIconButton(PantrixIcons.Close, contentDescription = "Close", onClick = {}, tagKey = "close")
                PantrixIconButton(PantrixIcons.Check, contentDescription = "Done", onClick = {}, tagKey = "done")
            }
        }

        fun ground(tag: String) = drawnAs(tag).let { it[it.width / 2, it.height / 6] }
        assertEquals(COLOR_PAGE, ground("IconButton_close"), "an icon button at rest")
        onNodeWithTag("IconButton_close").performMouseInput { moveTo(center) }
        waitForIdle()
        assertNotEquals(COLOR_PAGE, ground("IconButton_close"), "an icon button under a pointer")
        onNodeWithTag("IconButton_done").performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(COLOR_PAGE, ground("IconButton_close"), "the one the pointer left")
    }

    @Test
    fun without_a_description_it_is_hidden_from_screen_readers() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixIconButton(
                    imageVector = PantrixIcons.Close,
                    contentDescription = null,
                    onClick = {},
                    tagKey = "close"
                )
            }
        }
        onNodeWithTag("IconButton_close").assert(hiddenFromScreenReaders)
    }

    /**
     * A button a screen reader cannot find is not one the keyboard stops on either: focus would land on something that
     * is never announced. It repeats what something else does, and a pointer still presses it.
     */
    @Test
    fun without_a_description_it_is_no_stop_for_the_keyboard_and_a_pointer_still_presses_it() = runComposeUiTest {
        var clicks = 0
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    PantrixIconButton(PantrixIcons.Close, contentDescription = null, { clicks++ }, tagKey = "hidden")
                    PantrixIconButton(PantrixIcons.Close, contentDescription = "Close", {}, tagKey = "named")
                }
            }
        }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("IconButton_named").assertIsFocused()
        onNodeWithTag("IconButton_hidden").performTouchInput { click() }
        assertEquals(1, clicks)
    }

    @Test
    fun it_is_square_and_keeps_the_theme_s_touch_target_around_it() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) {
                    PantrixIconButton(
                        imageVector = PantrixIcons.Check,
                        contentDescription = "Confirm",
                        onClick = { clicks++ },
                        size = ButtonSize.ExtraSmall
                    )
                }
            }
        }
        val bounds = onNodeWithContentDescription("Confirm").getUnclippedBoundsInRoot()
        assertEquals(bounds.width, bounds.height)
        // The layout keeps room for a finger around the smaller button, and a touch in that room reaches it.
        onNodeWithTag("room").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        onNodeWithContentDescription("Confirm").performTouchInput { click(Offset(centerX, -ABOVE_THE_BUTTON.toPx())) }
        assertEquals(1, clicks)
    }

    /**
     * The icon is a picture of what the button says, and no node of its own: under a described button a node of its
     * own gave the button a second node for its description on Android. What is in the slot form is a picture too: a
     * badge's count belongs in the button's description, which a screen reader hears alone.
     */
    @Test
    fun an_icon_button_is_one_leaf_for_a_screen_reader_in_both_of_its_forms() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixIconButton(PantrixIcons.Close, contentDescription = "Close", onClick = {}, tagKey = "close")
                    PantrixIconButton(contentDescription = "Inbox, 3 unread", onClick = {}, tagKey = "inbox") {
                        PantrixBadgedBox(badge = { PantrixBadge(count = 3, contentDescription = "3") }) {
                            PantrixIcon(PantrixIcons.Inbox, contentDescription = null)
                        }
                    }
                }
            }
        }
        listOf("close", "inbox").forEach { key ->
            val node = onNodeWithTag("IconButton_$key").fetchSemanticsNode()
            assertTrue(node.config.isClearingSemantics, "what is in the $key button is left in the tree")
        }
        onNodeWithTag("IconButton_close").assertContentDescriptionEquals("Close")
        onNodeWithTag("IconButton_inbox").assertContentDescriptionEquals("Inbox, 3 unread")
    }

    @Test
    fun the_slot_form_draws_its_content() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                PantrixIconButton(contentDescription = "Inbox", onClick = { clicks++ }) {
                    PantrixIcon(PantrixIcons.Inbox, contentDescription = null, tagKey = "inbox")
                }
            }
        }
        onNodeWithTag("Icon_inbox", useUnmergedTree = true).assertExists()
        onNodeWithContentDescription("Inbox").performClick()
        assertEquals(1, clicks)
    }

    private companion object {
        /** Above the visible button, inside the room around it: an extra-small icon button is well under 44dp. */
        val ABOVE_THE_BUTTON = 6.dp
    }
}
