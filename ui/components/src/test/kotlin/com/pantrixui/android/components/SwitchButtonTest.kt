package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.switchbutton.SwitchStyle
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A switch is a track and its label in one target: a press anywhere on the row turns it, a screen reader hears one
 * thing with a name and a state, and the track stands on the first line of what it is the switch of. Its thumb sits
 * in the middle of the track's end at every size, can be dragged along the track, and takes the track's colour with
 * it. A switch that is off can be seen, and bound to a form's field it takes the field's value, error and name.
 */
@OptIn(ExperimentalTestApi::class)
@Suppress("LargeClass") // Every behaviour of the switch, its thumb, its drag and its form.
@RunWith(RobolectricTestRunner::class)
class SwitchButtonTest {
    @Test
    fun a_switch_says_what_it_is_and_whether_it_is_on() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSwitchButton(checked = true, onCheckedChange = {}, tagKey = "on")
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, tagKey = "off")
                }
            }
        }
        onNodeWithTag("SwitchButton_on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOn()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "On"))
        onNodeWithTag("SwitchButton_off")
            .assertIsOff()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Off"))
    }

    @Test
    fun a_press_turns_it_and_so_does_a_press_on_its_label() = runComposeUiTest {
        setContent { TestTheme { Notifications() } }
        // One target, named by its label: the words are most of what a finger can hit.
        onNodeWithTag("SwitchButton_notifications").assertIsOff().assertTextEquals("Notifications").performClick()
        onNodeWithTag("SwitchButton_notifications").assertIsOn()
        onNodeWithText("Notifications", useUnmergedTree = true).performClick()
        onNodeWithTag("SwitchButton_notifications").assertIsOff()
    }

    /** A switch only asks. It is on when its caller says so. */
    @Test
    fun a_press_asks_for_the_other_value_and_changes_nothing_by_itself() = runComposeUiTest {
        val asked = mutableListOf<Boolean>()
        setContent {
            TestTheme {
                Column {
                    PantrixSwitchButton(checked = true, onCheckedChange = { asked += it }, tagKey = "on")
                    PantrixSwitchButton(checked = false, onCheckedChange = { asked += it }, tagKey = "off")
                }
            }
        }
        onNodeWithTag("SwitchButton_on").performClick()
        onNodeWithTag("SwitchButton_off").performClick()
        assertEquals(listOf(false, true), asked)
        onNodeWithTag("SwitchButton_on").assertIsOn()
        onNodeWithTag("SwitchButton_off").assertIsOff()
    }

    /** The tag stays as it is in every language. What is read out does not. */
    @Test
    fun the_state_is_read_out_in_the_theme_s_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                PantrixSwitchButton(checked = true, onCheckedChange = {}, tagKey = "wifi")
            }
        }
        onNodeWithTag("SwitchButton_wifi")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Açık"))
    }

    /**
     * A switch without a callback only shows a setting. It is still one thing with a name: a screen reader that met a
     * switch saying "on" and, further on, a text saying what, would have to put the two together itself.
     */
    @Test
    fun a_read_only_switch_takes_no_press_and_still_says_its_name_and_its_state() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                PantrixSwitchButton(checked = true, onCheckedChange = null, label = "Backups", tagKey = "backups")
            }
        }
        onNodeWithTag("SwitchButton_backups")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOn()
            .assertTextEquals("Backups")
            .performClick()
        onNodeWithTag("SwitchButton_backups").assertIsOn()
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a read-only switch reported ${analytics.events} and played ${haptics.played}"
        )
    }

    @Test
    fun a_disabled_switch_says_so_and_cannot_be_turned() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        var changes = 0
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                Column {
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = { changes++ },
                        enabled = false,
                        label = "Notifications",
                        tagKey = "notifications"
                    )
                    // Nothing to press, and still disabled for whoever cannot see its colours.
                    PantrixSwitchButton(checked = true, onCheckedChange = null, enabled = false, tagKey = "summary")
                }
            }
        }
        onNodeWithTag("SwitchButton_notifications").assertIsNotEnabled().assertIsOff().performClick()
        onNodeWithTag("SwitchButton_notifications").performTouchInput { swipe(THUMB_OFF, THUMB_ON) }
        onNodeWithTag("SwitchButton_summary").assertIsNotEnabled().assertIsOn()
        assertEquals(0, changes)
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a disabled switch reported ${analytics.events} and played ${haptics.played}"
        )
    }

    /** A switch at the end of a row of the app's own has no words beside it, and still has to say what it turns. */
    @Test
    fun a_switch_without_a_label_takes_its_name_from_the_description() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        contentDescription = "Wi-Fi",
                        tagKey = "wifi"
                    )
                    PantrixSwitchButton(
                        checked = true,
                        onCheckedChange = null,
                        contentDescription = "Bluetooth",
                        tagKey = "bluetooth"
                    )
                }
            }
        }
        onNodeWithTag("SwitchButton_wifi").assertContentDescriptionEquals("Wi-Fi")
        onNodeWithTag("SwitchButton_bluetooth").assertContentDescriptionEquals("Bluetooth")
    }

    /** An error that can be seen and not heard is no error state for whoever listens. */
    @Test
    fun an_error_is_announced_and_colours_the_message_and_without_one_nothing_is() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column {
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        label = "Two-step sign-in",
                        supportingText = "Your organisation needs it on",
                        error = true,
                        tagKey = "two_step"
                    )
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, tagKey = "fine")
                }
            }
        }
        onNodeWithTag("SwitchButton_two_step")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
            .assertTextEquals("Two-step sign-in", "Your organisation needs it on")
        onNodeWithTag("SwitchButton_fine").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        assertEquals(colors.danger.color, colorOfText("Your organisation needs it on"), "the message")
        assertEquals(colors.textPrimary, colorOfText("Two-step sign-in"), "the label")
    }

    @Test
    fun a_change_is_reported_by_the_switch_s_identity_with_the_new_value_and_felt() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                TestScope("Settings") { Notifications() }
            }
        }
        onNodeWithTag("Settings.SwitchButton_notifications").performClick()
        onNodeWithTag("Settings.SwitchButton_notifications").assertIsOn().performClick()
        // The value it was turned to, and never its label.
        assertEquals(
            listOf("true", "false").map { checked ->
                PantrixUiEvent(
                    component = "SwitchButton",
                    action = "toggle",
                    testTag = "Settings.SwitchButton_notifications",
                    screen = "Settings",
                    props = mapOf("checked" to checked)
                )
            },
            analytics.events
        )
        assertEquals(listOf(HapticType.ToggleOn, HapticType.ToggleOff), haptics.played)
    }

    @Test
    fun space_and_enter_turn_a_switch_that_has_the_focus() = runComposeUiTest {
        setKeyboardContent { TestTheme { Notifications() } }
        onNodeWithTag("SwitchButton_notifications").requestFocus()
        onNodeWithTag("SwitchButton_notifications").assertIsFocused().performKeyInput { pressKey(Key.Spacebar) }
        onNodeWithTag("SwitchButton_notifications").assertIsOn().performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("SwitchButton_notifications").assertIsOff()
    }

    /**
     * The ring of keyboard focus goes around the track, a gap as wide as the ring away from it, and the row keeps
     * room for it. A row as tight as its track draws the ring outside itself, where whatever clips the row, a list
     * that scrolls, cuts it off.
     */
    @Test
    fun the_focus_ring_goes_around_the_track_inside_the_row() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setKeyboardContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface { Notifications() }
            }
        }
        val track = assertNotNull(pixelsOf("notifications").trackBounds(), "the track")
        assertNull(pixelsOf("notifications").boundsOf(colors.focusRing), "a ring around a switch without the focus")
        onNodeWithTag("SwitchButton_notifications").requestFocus()
        waitForIdle()
        val focused = pixelsOf("notifications")
        assertNotNull(focused.boundsOf(colors.focusRing), "the ring around a switch with the focus")
        // What is drawn where the track is has grown by the gap and the ring, on every side.
        assertEquals(track.inflate(RING_REACH_PX), focused.trackBounds())
    }

    /**
     * The track is 32dp high, and a finger needs 48: the switch takes that room in the layout, and a press in the
     * room beside the track reaches it.
     */
    @Test
    fun a_switch_keeps_the_platform_s_touch_target_around_its_track() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) { Notifications(label = null) }
            }
        }
        val room = onNodeWithTag("room").getBoundsInRoot()
        assertEquals(TOUCH_TARGET, room.height)
        assertTrue(room.width >= TRACK_WIDTH, "the room is ${room.width} wide")
        onNodeWithTag("SwitchButton_notifications").performTouchInput { click(Offset(center.x, -OUTSIDE.toPx())) }
        onNodeWithTag("SwitchButton_notifications").assertIsOn()
    }

    /**
     * The track is as large as the preset says, and the thumb sits in the middle of the track's round end at the size
     * the preset gives it, as far from the end as from the sides. The thumb is small when off and larger when on, as
     * Material draws it: 8dp from the end at 16dp, and 4dp at 24dp.
     */
    @Test
    fun the_thumb_sits_in_the_middle_of_the_track_s_end() = runComposeUiTest {
        setContent {
            TestTheme {
                OnASurface {
                    // Without the shadow, which is drawn around the thumb and would be measured with it.
                    val flat = SwitchStyle(thumbShadow = 0.dp)
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, style = flat, tagKey = "off")
                    PantrixSwitchButton(checked = true, onCheckedChange = {}, style = flat, tagKey = "on")
                }
            }
        }
        val style = SwitchStyle.preset
        val edge = style.strokeWidth.px
        val off = onNodeWithTag("SwitchButton_off").captureToImage().toPixelMap()
        val offTrack = assertNotNull(off.trackBounds(), "the track that is off")
        assertEquals(style.trackWidth.px to style.trackHeight.px, sizeOf(offTrack), "the track")
        val offThumb = off.thumbOn(offTrack, on = false, edge = edge)
        assertEquals(style.thumbSizeOff.px to style.thumbSizeOff.px, sizeOf(offThumb), "the thumb, off")
        assertEquals(
            offThumb.top - offTrack.top,
            offThumb.left - offTrack.left,
            "the thumb that is off, from the track's end and from its side"
        )
        val on = onNodeWithTag("SwitchButton_on").captureToImage().toPixelMap()
        val onTrack = assertNotNull(on.trackBounds(), "the track that is on")
        assertEquals(offTrack, onTrack, "the track, on and off")
        val onThumb = on.thumbOn(onTrack, on = true, edge = 0)
        assertEquals(style.thumbSizeOn.px to style.thumbSizeOn.px, sizeOf(onThumb), "the thumb, on")
        assertEquals(
            onThumb.top - onTrack.top,
            onTrack.right - onThumb.right,
            "the thumb that is on, from the track's end and from its side"
        )
    }

    /**
     * Held, Android's thumb grows to its pressed size where it stands, and is still in the middle of the track's end:
     * 2dp from the end and from the sides. Let go, the switch is turned. It is held at the on end, where the thumb
     * is not the colour of the track's edge and can be told from it.
     */
    @Test
    fun a_thumb_that_is_held_grows_where_it_stands() = runComposeUiTest {
        setContent {
            TestTheme { OnASurface { Notifications(label = null, initial = true) } }
        }
        // Found before the press: a press takes the focus in a test, and the focus ring is drawn around the track.
        val track = assertNotNull(pixelsOf("notifications").trackBounds(), "the track")
        onNodeWithTag("SwitchButton_notifications").performTouchInput { down(center) }
        waitForIdle()
        val thumb = pixelsOf("notifications").thumbOn(track, on = true, edge = 0)
        assertEquals(THUMB_PRESSED to THUMB_PRESSED, sizeOf(thumb))
        assertEquals(thumb.top - track.top, track.right - thumb.right, "the held thumb, from the end and from the side")
        onNodeWithTag("SwitchButton_notifications").performTouchInput { up() }
        onNodeWithTag("SwitchButton_notifications").assertIsOff()
        val rest = pixelsOf("notifications").thumbOn(track, on = false, edge = EDGE_PX)
        assertEquals(THUMB_OFF_DP, rest.width, "the thumb, let go and off")
    }

    /**
     * A switch stands on a ground, which gives what it holds no colour: its press is drawn in the colour of what marks
     * a surface. [TOLD_APART] tells that colour from a text's.
     */
    @Test
    fun a_press_on_a_switch_is_drawn_in_the_colour_of_a_surface_s_marks() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                OnASurface { Notifications(label = null) }
            }
        }
        onNodeWithTag("SwitchButton_notifications").performTouchInput { down(center) }
        waitForIdle()
        val pressed = TOLD_APART.onSurface.copy(alpha = PRESS_ALPHA).compositeOver(TOLD_APART.surface)
        assertClose(pressed, pixelsOf("notifications")[0, 0], "the corner of a pressed switch's row")
        onNodeWithTag("SwitchButton_notifications").performTouchInput { up() }
    }

    /**
     * Off, the track is a pale tint inside an edge of the border colour, with the thumb in that colour. On, it is
     * filled with the primary role, and the thumb is drawn in the colour that reads on it.
     */
    @Test
    fun the_track_is_edged_when_it_is_off_and_filled_when_it_is_on() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, tagKey = "off")
                    PantrixSwitchButton(checked = true, onCheckedChange = {}, tagKey = "on")
                }
            }
        }
        val off = pixelsOf("off")
        val offTrack = assertNotNull(off.trackBounds(), "the track that is off")
        // A switch that is off is its edge and its thumb, in the colour of a control's mark, on a tint of it.
        val mark = colors.borderStrong
        assertClose(mark, off[offTrack.center.x, offTrack.top], "the edge of a track that is off")
        val tint = off[offTrack.right - EDGE_PX - 1, offTrack.center.y]
        assertFalse(tint.isCloseTo(colors.surface) || tint.isCloseTo(mark), "the fill of a track that is off")
        val offThumb = off.thumbOn(offTrack, on = false, edge = EDGE_PX)
        assertClose(mark, off[offThumb.center.x, offThumb.center.y], "the thumb of a switch that is off")
        assertNull(off.boundsOf(colors.primary.color), "the primary role in a switch that is off")
        val on = pixelsOf("on")
        val onTrack = assertNotNull(on.trackBounds(), "the track that is on")
        assertClose(colors.primary.color, on[onTrack.center.x, onTrack.top], "the rim of a track that is on")
        assertClose(colors.primary.color, on[onTrack.left + onTrack.height / 2, onTrack.center.y], "its fill")
        val onThumb = on.thumbOn(onTrack, on = true, edge = 0)
        assertClose(colors.primary.onColor, on[onThumb.center.x, onThumb.center.y], "the thumb of a switch that is on")
    }

    /**
     * A switch that is off has to be seen: its edge stands out from what is behind it and its thumb from its track,
     * 3 to 1 (WCAG 1.4.11), on the page and on a surface, in the light theme and the dark. The track that is on
     * stands out as well. A style that keeps the thumb light, a white thumb on a pale track with no edge, is not held
     * to this.
     */
    @Test
    fun a_switch_can_be_seen_off_and_on_in_both_themes() = runComposeUiTest {
        val cases = listOf(false, true).flatMap { dark -> listOf(false, true).map { onPage -> dark to onPage } }
        setContent {
            Column {
                cases.forEach { (dark, onPage) ->
                    TestTheme(dark = dark) {
                        val colors = PantrixTheme.colors
                        TestScope(nameOf(dark, onPage)) {
                            Column(Modifier.background(if (onPage) colors.background else colors.surface)) {
                                PantrixSwitchButton(checked = false, onCheckedChange = {}, tagKey = "off")
                                PantrixSwitchButton(checked = true, onCheckedChange = {}, tagKey = "on")
                            }
                        }
                    }
                }
            }
        }
        cases.forEach { (dark, onPage) ->
            val name = nameOf(dark, onPage)
            val off = onNodeWithTag("$name.SwitchButton_off").captureToImage().toPixelMap()
            val offTrack = assertNotNull(off.trackBounds(), "$name: the track that is off")
            val backdrop = off[0, 0]
            assertReads(off[offTrack.center.x, offTrack.top], backdrop, "$name: the edge of a track that is off")
            val offThumb = off.thumbOn(offTrack, on = false, edge = EDGE_PX)
            val tint = off[offTrack.right - EDGE_PX - 1, offTrack.center.y]
            assertReads(off[offThumb.center.x, offThumb.center.y], tint, "$name: the thumb on a track that is off")
            val on = onNodeWithTag("$name.SwitchButton_on").captureToImage().toPixelMap()
            val onTrack = assertNotNull(on.trackBounds(), "$name: the track that is on")
            val fill = on[onTrack.left + onTrack.height / 2, onTrack.center.y]
            assertReads(fill, backdrop, "$name: a track that is on")
            val onThumb = on.thumbOn(onTrack, on = true, edge = 0)
            assertReads(on[onThumb.center.x, onThumb.center.y], fill, "$name: the thumb on a track that is on")
        }
    }

    /**
     * A thumb the style keeps light is white whatever the theme and the state, and stands above its track: its shadow
     * falls on the track under it, which is what gives a white thumb its rim on a pale track. A style without one
     * draws none.
     */
    @Test
    fun a_light_thumb_is_white_in_both_themes_and_casts_a_shadow() = runComposeUiTest {
        setContent {
            Column {
                listOf(false, true).forEach { dark ->
                    TestTheme(dark = dark) {
                        TestScope(if (dark) "Dark" else "Light") {
                            OnASurface {
                                PantrixSwitchButton(false, onCheckedChange = {}, style = LIGHT, tagKey = "off")
                                PantrixSwitchButton(true, onCheckedChange = {}, style = LIGHT, tagKey = "on")
                                PantrixSwitchButton(
                                    checked = false,
                                    onCheckedChange = {},
                                    style = LIGHT.merge(SwitchStyle(thumbShadow = 0.dp)),
                                    tagKey = "flat"
                                )
                            }
                        }
                    }
                }
            }
        }
        listOf("Light", "Dark").forEach { theme ->
            val flat = onNodeWithTag("$theme.SwitchButton_flat").captureToImage().toPixelMap()
            val track = assertNotNull(flat.trackBounds(), "$theme: the track")
            val thumb = flat.thumbOn(track, on = false, edge = 0)
            listOf("off", "flat").forEach { key ->
                val pixels = onNodeWithTag("$theme.SwitchButton_$key").captureToImage().toPixelMap()
                assertClose(Color.White, pixels[thumb.center.x, thumb.center.y], "$theme: the thumb of $key")
            }
            val on = onNodeWithTag("$theme.SwitchButton_on").captureToImage().toPixelMap()
            assertClose(Color.White, on[track.right - track.height / 2, track.center.y], "$theme: the thumb, on")
        }
        // Just under the thumb's rim, on the track: the track's own colour without a shadow, and darker with one.
        // Looked for in the light theme, where the shadow is what is seen of it: on a dark track it is lost.
        val flat = onNodeWithTag("Light.SwitchButton_flat").captureToImage().toPixelMap()
        val track = assertNotNull(flat.trackBounds(), "the track")
        val thumb = flat.thumbOn(track, on = false, edge = 0)
        val fill = flat[track.right - FILL_INSET_PX, track.center.y]
        assertClose(fill, flat[thumb.center.x, thumb.bottom], "under a thumb without a shadow")
        val shadowed = onNodeWithTag("Light.SwitchButton_off").captureToImage().toPixelMap()
        val under = shadowed[thumb.center.x, thumb.bottom]
        assertTrue(!under.isCloseTo(fill) && under.luminance() < fill.luminance(), "no shadow under the thumb: $under")
    }

    /** Right to left the switch starts at the right: off, its thumb is at the right end of the track. */
    @Test
    fun right_to_left_the_track_is_at_the_right_of_its_label_and_its_off_end_too() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    OnASurface {
                        PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Backups", tagKey = "rtl")
                        PantrixSwitchButton(checked = false, onCheckedChange = {}, tagKey = "bare")
                    }
                }
            }
        }
        val row = onNodeWithTag("SwitchButton_rtl").fetchSemanticsNode().boundsInRoot
        val labelEnd = boundsOfText("Backups").right - row.left
        val trackStart = row.width - TRACK_WIDTH.value
        assertTrue(labelEnd <= trackStart, "the label ends at $labelEnd, and the track starts at $trackStart or before")
        val bare = pixelsOf("bare")
        val track = assertNotNull(bare.trackBounds(), "the track")
        // Off, the thumb is at the right: the fill is read at the left end.
        val thumb = bare.thumbOn(track, on = true, edge = EDGE_PX)
        assertEquals(thumb.top - track.top, track.right - thumb.right, "the thumb that is off, from the right end")
    }

    /**
     * The track belongs to the label's first line, as a bullet does. In the middle of the label and its supporting
     * text, or of a label that runs on to a second line, it would be the switch of neither.
     */
    @Test
    fun the_track_stands_on_the_first_line_of_its_label() = runComposeUiTest {
        setContent {
            TestTheme {
                OnASurface {
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "One line", tagKey = "one")
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        label = "Supported",
                        supportingText = "With a line of help under it",
                        tagKey = "supported"
                    )
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        label = "Two lines\nof label",
                        tagKey = "two"
                    )
                }
            }
        }
        val lineHeight = boundsOfText("One line").height
        val labels = listOf("one" to "One line", "supported" to "Supported", "two" to "Two lines\nof label")
        labels.forEach { (key, label) ->
            val row = onNodeWithTag("SwitchButton_$key").fetchSemanticsNode().boundsInRoot
            val track = assertNotNull(pixelsOf(key).trackBounds(), "the track of $key")
            val trackMiddle = (track.top + track.bottom) / 2f
            val firstLineMiddle = boundsOfText(label).top - row.top + lineHeight / 2f
            assertEquals(firstLineMiddle, trackMiddle, ONE_PIXEL, "the middle of $key's track, against its first line")
        }
        assertTrue(boundsOfText("With a line of help under it").top >= boundsOfText("Supported").bottom)
    }

    /**
     * The label is set in the theme's label type unless the switch is given another, and the track stands on its
     * first line in that type too. A colour in the type given is the label's while the switch is enabled, and a form's
     * switch takes the type as the controlled one does.
     */
    @Test
    fun the_label_is_set_in_the_type_given_and_the_track_stands_on_its_first_line() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        lateinit var colors: PantrixColors
        lateinit var large: TextStyle
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                large = PantrixTheme.typography.headline.copy(
                    fontWeight = FontWeight.Bold,
                    color = colors.primary.color
                )
                OnASurface {
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        enabled = enabled,
                        label = "Large",
                        tagKey = "large",
                        labelStyle = large
                    )
                    val form = rememberFormState()
                    PantrixSwitchButton(
                        field = form.field("bound", initial = false),
                        label = "Bound",
                        labelStyle = large
                    )
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Plain", tagKey = "plain")
                }
            }
        }

        fun drawn(label: String): TextStyle =
            onNodeWithText(label, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(large.fontSize to FontWeight.Bold, drawn("Large").fontSize to drawn("Large").fontWeight)
        assertEquals(large.fontSize, drawn("Bound").fontSize, "the type of a form's switch")
        assertNotEquals(large.fontSize, drawn("Plain").fontSize, "a switch given no type")
        val row = onNodeWithTag("SwitchButton_large").fetchSemanticsNode().boundsInRoot
        val track = assertNotNull(pixelsOf("large").trackBounds(), "the track of a switch of large type")
        val firstLineMiddle = boundsOfText("Large").top - row.top + boundsOfText("Large").height / 2f
        assertEquals(firstLineMiddle, (track.top + track.bottom) / 2f, ONE_PIXEL, "the track against the first line")
        assertEquals(colors.primary.color, colorOfText("Large"), "the type's own colour, while it is enabled")
        enabled = false
        waitForIdle()
        assertEquals(colors.textDisabled, colorOfText("Large"), "a disabled switch's label")
    }

    @Test
    fun a_disabled_switch_is_drawn_and_written_in_the_disabled_colours() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // The light theme gives the disabled fill the divider's colour, and the disabled content the disabled
            // text's: `TOLD_APART` gives each its own.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixSwitchButton(checked = false, onCheckedChange = {}, enabled = false, tagKey = "off")
                    PantrixSwitchButton(checked = true, onCheckedChange = {}, enabled = false, tagKey = "on")
                    PantrixSwitchButton(
                        checked = false,
                        onCheckedChange = {},
                        enabled = false,
                        label = "Notifications",
                        supportingText = "Turned off by your admin",
                        tagKey = "labelled"
                    )
                }
            }
        }
        listOf("off" to false, "on" to true).forEach { (key, on) ->
            val pixels = pixelsOf(key)
            val track = assertNotNull(pixels.trackBounds(), "the disabled track that is $key")
            // One fill and no edge, on and off: where the thumb is says which it is.
            assertClose(colors.disabledContainer, pixels[track.center.x, track.top], "a disabled track's rim, $key")
            val thumb = pixels.thumbOn(track, on = on, edge = 0)
            assertClose(colors.disabledContent, pixels[thumb.center.x, thumb.center.y], "a disabled thumb, $key")
            assertNull(pixels.boundsOf(colors.primary.color), "the primary role in a disabled switch that is $key")
        }
        // Beside the switch, on whatever it is put on: the text of what cannot be used.
        assertEquals(colors.textDisabled, colorOfText("Notifications"))
        assertEquals(colors.textDisabled, colorOfText("Turned off by your admin"))
    }

    @Test
    fun the_supporting_text_is_under_the_label_quieter_than_it_and_read_with_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                PantrixSwitchButton(
                    checked = false,
                    onCheckedChange = {},
                    label = "Notifications",
                    supportingText = "Order updates and reminders",
                    tagKey = "notifications"
                )
            }
        }
        onNodeWithTag("SwitchButton_notifications").assertTextEquals("Notifications", "Order updates and reminders")
        assertEquals(colors.textPrimary, colorOfText("Notifications"))
        assertEquals(colors.textSecondary, colorOfText("Order updates and reminders"))
        val label = boundsOfText("Notifications")
        val help = boundsOfText("Order updates and reminders")
        assertTrue(help.top >= label.bottom && help.left == label.left, "the help at $help, the label at $label")
    }

    /** Past the middle of the track a thumb let go turns the switch on, and dragged back past it, off again. */
    @Test
    fun dragging_the_thumb_past_the_middle_turns_the_switch() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        var slop = 0f
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                slop = LocalViewConfiguration.current.touchSlop
                Notifications(label = null)
            }
        }
        onNodeWithTag("SwitchButton_notifications").performTouchInput {
            swipe(THUMB_OFF, THUMB_OFF + Offset(slop + PAST_THE_MIDDLE, 0f))
        }
        onNodeWithTag("SwitchButton_notifications").assertIsOn()
        onNodeWithTag("SwitchButton_notifications").performTouchInput {
            swipe(THUMB_ON, THUMB_ON - Offset(slop + PAST_THE_MIDDLE, 0f))
        }
        onNodeWithTag("SwitchButton_notifications").assertIsOff()
        // A drag changes the switch the way a press does: one event and one haptic for each change.
        assertEquals(listOf("true", "false"), analytics.events.map { it.props["checked"] })
        assertEquals(listOf(HapticType.ToggleOn, HapticType.ToggleOff), haptics.played)
    }

    /**
     * A thumb let go on the side it started from settles back, and nothing is reported: not when it was dragged a
     * little way and back short of the middle, and not when it was pushed further against its own end.
     */
    @Test
    fun a_thumb_let_go_short_of_the_middle_settles_back_and_reports_nothing() = runComposeUiTest {
        val changes = mutableListOf<Boolean>()
        val analytics = RecordingAnalytics()
        var slop = 0f
        setContent {
            TestTheme(analytics = analytics) {
                slop = LocalViewConfiguration.current.touchSlop
                OnASurface { PantrixSwitchButton(checked = false, onCheckedChange = { changes += it }, tagKey = "off") }
            }
        }
        val before = pixelsOf("off")
        val track = assertNotNull(before.trackBounds(), "the track")
        val rest = before.thumbOn(track, on = false, edge = EDGE_PX)
        onNodeWithTag("SwitchButton_off").performTouchInput {
            swipe(THUMB_OFF, THUMB_OFF + Offset(slop + SHORT_OF_THE_MIDDLE, 0f))
        }
        onNodeWithTag("SwitchButton_off").performTouchInput {
            swipe(THUMB_OFF, THUMB_OFF - Offset(slop + PAST_THE_MIDDLE, 0f))
        }
        waitForIdle()
        onNodeWithTag("SwitchButton_off").assertIsOff()
        assertTrue(
            changes.isEmpty() && analytics.events.isEmpty(),
            "drags that changed nothing asked for $changes: ${analytics.events}"
        )
        assertEquals(rest, pixelsOf("off").thumbOn(track, on = false, edge = EDGE_PX), "the thumb, at rest")
    }

    /**
     * Under a finger the thumb goes where the finger goes, and the track turns with it: half way along, the track is
     * half way to the colour of a switch that is on. A track that waited for the finger to let go would show a switch
     * that is off with its thumb at the on end.
     */
    @Test
    fun a_dragged_thumb_follows_the_finger_and_the_track_turns_with_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        var slop = 0f
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                slop = LocalViewConfiguration.current.touchSlop
                OnASurface { Notifications(label = null) }
            }
        }
        val before = pixelsOf("notifications")
        val track = assertNotNull(before.trackBounds(), "the track")
        val rest = before.thumbOn(track, on = false, edge = EDGE_PX)
        val tint = before[track.right - EDGE_PX - 1, track.center.y]
        onNodeWithTag("SwitchButton_notifications").performTouchInput {
            down(THUMB_OFF)
            moveBy(Offset(slop + SHORT_OF_THE_MIDDLE, 0f))
        }
        waitForIdle()
        val midway = pixelsOf("notifications")
        val held = midway.thumbOn(track, on = false, edge = EDGE_PX)
        assertTrue(held.center.x > rest.center.x, "the thumb has not moved: $held, from $rest")
        assertTrue(held.right < track.right - EDGE_PX, "the thumb is at the far end already: $held")
        val fill = midway[track.right - EDGE_PX - 1, track.center.y]
        // The press's own highlight lies over the row while the finger is down, so the fill is told from the tint by
        // more than the highlight changes it: it has gone towards the primary role's blue.
        assertTrue(fill.blue - fill.red > tint.blue - tint.red + TURNED, "the track has not begun to turn: $fill")
        assertFalse(fill.isCloseTo(colors.primary.color), "the track is on already, short of the middle")
        onNodeWithTag("SwitchButton_notifications").performTouchInput { up() }
        onNodeWithTag("SwitchButton_notifications").assertIsOff()
    }

    /** The drag runs with the reading direction: right to left, the on end is the left, where a press sends it. */
    @Test
    fun right_to_left_dragging_the_thumb_to_the_left_turns_the_switch_on() = runComposeUiTest {
        var slop = 0f
        setContent {
            TestTheme {
                slop = LocalViewConfiguration.current.touchSlop
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Notifications(label = null)
                }
            }
        }
        // Mirrored: off, the thumb is where the on end is in a left-to-right layout.
        onNodeWithTag("SwitchButton_notifications").performTouchInput {
            swipe(THUMB_ON, THUMB_ON + Offset(slop + PAST_THE_MIDDLE, 0f))
        }
        onNodeWithTag("SwitchButton_notifications").assertIsOff()
        onNodeWithTag("SwitchButton_notifications").performTouchInput {
            swipe(THUMB_ON, THUMB_ON - Offset(slop + PAST_THE_MIDDLE, 0f))
        }
        onNodeWithTag("SwitchButton_notifications").assertIsOn()
    }

    @Test
    fun a_read_only_switch_cannot_be_dragged() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSwitchButton(checked = false, onCheckedChange = null, tagKey = "summary")
            }
        }
        onNodeWithTag("SwitchButton_summary").performTouchInput { swipe(THUMB_OFF, THUMB_ON) }
        onNodeWithTag("SwitchButton_summary").assertIsOff()
    }

    /**
     * Turned, the thumb slides to the other end and the track turns with it: part of the way along, the thumb is
     * between the ends and the track between the two colours.
     */
    @Test
    fun turning_the_switch_slides_the_thumb_and_turns_the_track_with_it() = runComposeUiTest {
        mainClock.autoAdvance = false
        var checked by mutableStateOf(false)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                OnASurface { PantrixSwitchButton(checked = checked, onCheckedChange = {}, tagKey = "sliding") }
            }
        }
        settle()
        val before = pixelsOf("sliding")
        val track = assertNotNull(before.trackBounds(), "the track")
        val rest = before.thumbOn(track, on = false, edge = EDGE_PX)
        val tint = before[track.right - EDGE_PX - 1, track.center.y]
        // Turned from outside and not by a press, whose own highlight would lie over the track while it turns.
        checked = true
        // A frame to take the new state up, one for the slide to start in, and a few of the slide itself.
        repeat(MIDWAY_FRAMES) { advanceTimeByFrame() }
        val midway = pixelsOf("sliding")
        val sliding = midway.thumbOn(track, on = false, edge = EDGE_PX)
        assertTrue(sliding.center.x > rest.center.x, "part of the way, the thumb has not left: $sliding")
        assertTrue(sliding.right < track.right - EDGE_PX, "part of the way, the thumb has arrived: $sliding")
        val fill = midway[track.right - EDGE_PX - 1, track.center.y]
        assertFalse(fill.isCloseTo(tint), "part of the way, the track has not begun to turn")
        assertFalse(fill.isCloseTo(colors.primary.color), "part of the way, the track is on already")
        advanceTimeBy(SLIDE_MILLIS * 2)
        val after = pixelsOf("sliding")
        val arrived = after.thumbOn(track, on = true, edge = 0)
        assertEquals(arrived.top - track.top, track.right - arrived.right, "the thumb, arrived at the on end")
        assertClose(colors.primary.color, after[track.left + track.height / 2, track.center.y], "the track, on")
    }

    @Test
    fun under_reduced_motion_the_switch_is_turned_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var checked by mutableStateOf(false)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface { PantrixSwitchButton(checked = checked, onCheckedChange = {}, tagKey = "still") }
            }
        }
        settle()
        val track = assertNotNull(pixelsOf("still").trackBounds(), "the track")
        checked = true
        settle()
        val on = pixelsOf("still")
        val thumb = on.thumbOn(track, on = true, edge = 0)
        assertEquals(thumb.top - track.top, track.right - thumb.right, "the thumb, at the on end at once")
        assertClose(colors.primary.color, on[track.left + track.height / 2, track.center.y], "the track, on at once")
        checked = false
        settle()
        val off = pixelsOf("still")
        val back = off.thumbOn(track, on = false, edge = EDGE_PX)
        assertEquals(back.top - track.top, back.left - track.left, "the thumb, at the off end at once")
        assertNull(off.boundsOf(colors.primary.color), "what is left of the fill")
    }

    @Test
    fun a_form_s_switch_takes_its_value_and_its_name_from_the_field() = runComposeUiTest {
        lateinit var marketing: FormField<Boolean>
        setContent {
            TestTheme {
                TestScope("Signup") {
                    val form = rememberFormState()
                    marketing = form.field("marketing", initial = true)
                    PantrixSwitchButton(field = marketing, label = "Marketing e-mails")
                }
            }
        }
        // The field's id is the switch's key: a form's field needs no tag of its own.
        onNodeWithTag("Signup.SwitchButton_marketing").assertIsOn().assertTextEquals("Marketing e-mails").performClick()
        onNodeWithTag("Signup.SwitchButton_marketing").assertIsOff()
        assertEquals(false to true, marketing.value to marketing.touched)
    }

    /**
     * A rule's message takes the place of the supporting text rather than standing beside it, and only once the user
     * has touched the switch: a message on a form nobody has touched yet is a telling-off for nothing.
     */
    @Test
    fun a_rule_s_message_replaces_the_supporting_text_once_the_switch_has_been_touched() = runComposeUiTest {
        setContent { TestTheme { TwoStepForm() } }
        onNodeWithTag("SwitchButton_two_step")
            .assertTextEquals("Two-step sign-in", "A code by text message at each sign-in")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
            .performClick()
        onNodeWithTag("SwitchButton_two_step")
            .assertIsOn()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        onNodeWithTag("SwitchButton_two_step").performClick()
        onNodeWithTag("SwitchButton_two_step")
            .assertIsOff()
            .assertTextEquals("Two-step sign-in", "Your organisation needs it on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
    }

    @Test
    fun a_form_that_is_sent_shows_the_message_and_sends_the_focus_to_the_switch() = runComposeUiTest {
        lateinit var form: FormState
        setKeyboardContent { TestTheme { TwoStepForm(onForm = { form = it }) } }
        runOnIdle { assertFalse(form.validateAll(), "a form with two-step sign-in off is valid") }
        onNodeWithTag("SwitchButton_two_step").assertTextEquals("Two-step sign-in", "Your organisation needs it on")
        runOnIdle { assertTrue(form.focusFirstError(), "the form found no field in error to focus") }
        onNodeWithTag("SwitchButton_two_step").assertIsFocused()
    }

    /** Lets what was just set take place: a few frames, which is less than any slide lasts. */
    private fun ComposeUiTest.settle() = repeat(SETTLE_FRAMES) { advanceTimeByFrame() }

    /** The switch [key] as it is drawn: its row, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap =
        onNodeWithTag("SwitchButton_$key").captureToImage().toPixelMap()

    /** Where the text [text] is, in the root. */
    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    private fun sizeOf(bounds: IntRect): Pair<Int, Int> = bounds.width to bounds.height

    /** A size in pixels, in a test where a dp is one. */
    private val Dp.px: Int get() = value.toInt()

    private fun nameOf(
        dark: Boolean,
        onPage: Boolean
    ): String = (if (dark) "Dark" else "Light") + (if (onPage) "Page" else "Surface")

    /**
     * What is drawn where the track is, at the start of a row in a left-to-right layout: the track, and the focus
     * ring around it when there is one. It leaves the label out, which starts beyond it. What is behind the track is
     * whatever the row's first pixel shows: the surface, or the surface under a press's highlight.
     */
    private fun PixelMap.trackBounds(): IntRect? =
        boundsOfAnythingBut(this[0, 0], within = IntRect(0, 0, minOf(TRACK_COLUMN_PX, width), height))

    /**
     * Where the thumb is on [track]: as wide as what is not the track's fill along the track's middle row, and as
     * tall as what is not the fill down the thumb's own middle column. A circle is measured through its middle, where
     * its edge is sharp, and never by a box around it, whose corners the track's round end cuts.
     *
     * @param on whether the thumb is in the half the track ends in, so that the fill is read where the track starts.
     * @param edge how thick the track's edge is, in pixels. The search stays a pixel further in than the edge, whose
     *   inner side is soft along a round end, as the rim of a track without an edge is.
     */
    private fun PixelMap.thumbOn(
        track: IntRect,
        on: Boolean,
        edge: Int
    ): IntRect {
        val y = track.center.y
        val clear = edge + 1
        val fill = if (on) this[track.left + clear + FILL_INSET_PX, y] else this[track.right - clear - FILL_INSET_PX, y]
        val row = IntRect(track.left + clear, y, track.right - clear, y + 1)
        val across = assertNotNull(boundsOfAnythingBut(fill, within = row), "no thumb along the track's middle")
        val x = across.center.x
        val column = IntRect(x, track.top + clear, x + 1, track.bottom - clear)
        val down = assertNotNull(boundsOfAnythingBut(fill, within = column), "no thumb down its middle")
        return IntRect(across.left, down.top, across.right, down.bottom)
    }

    /** [foreground] stands out from [fill] by 3 to 1 at the least, as WCAG measures it. */
    private fun assertReads(
        foreground: Color,
        fill: Color,
        what: String
    ) {
        val contrast = contrastRatio(foreground, fill)
        assertTrue(contrast >= SEEN_CONTRAST, "$what is $contrast to 1")
    }
}

/** A switch that keeps its own value, starting at [initial], in the row `SwitchButton_notifications`. */
@Composable
private fun Notifications(
    label: String? = "Notifications",
    initial: Boolean = false
) {
    var checked by remember { mutableStateOf(initial) }
    PantrixSwitchButton(checked = checked, onCheckedChange = { checked = it }, label = label, tagKey = "notifications")
}

/** A form whose one field is a setting that has to be on, bound to the switch `SwitchButton_two_step`. */
@Composable
private fun TwoStepForm(onForm: (FormState) -> Unit = {}) {
    val form = rememberFormState()
    onForm(form)
    PantrixSwitchButton(
        field = form.field("two_step", initial = false, Rules.mustBeTrue("Your organisation needs it on")),
        label = "Two-step sign-in",
        supportingText = "A code by text message at each sign-in"
    )
}

/** A column on the surface colour, so that what is behind a switch is known. */
@Composable
private fun OnASurface(content: @Composable () -> Unit) {
    Column(Modifier.background(PantrixTheme.colors.surface)) { content() }
}

/** The preset: Material 3's switch, and its touch target. */
private val TRACK_WIDTH = 52.dp
private val TOUCH_TARGET = 48.dp
private const val EDGE_PX = 2
private const val THUMB_OFF_DP = 16
private const val THUMB_PRESSED = 28

/** A switch whose thumb is always white, with a shadow and no edge, on a track of its own size. */
private val LIGHT = SwitchStyle(
    trackWidth = 51.dp,
    trackHeight = 31.dp,
    thumbSizeOff = 27.dp,
    thumbSizeOn = 27.dp,
    thumbSizePressed = 27.dp,
    strokeWidth = 0.dp,
    thumbAlwaysLight = true,
    thumbShadow = 2.dp
)

/** As far as a track and the focus ring around it reach from the start of a row: 4dp, the 52dp track, and 4dp. */
private const val TRACK_COLUMN_PX = 60

/** How far inside the track's end its fill is read: clear of the edge, and of a thumb at the other end. */
private const val FILL_INSET_PX = 3

/**
 * The middle of the thumb at each end of Android's track, in the row of a switch without a label: inside the track
 * whether or not the row keeps room around it.
 */
private val THUMB_OFF = Offset(20f, 20f)
private val THUMB_ON = Offset(40f, 20f)

/** How far past the touch slop a drag goes to be let go past the middle of the track, and short of it. */
private const val PAST_THE_MIDDLE = 16f
private const val SHORT_OF_THE_MIDDLE = 5f

/** How much bluer than it was a track is that has begun to turn to the primary role. */
private const val TURNED = 0.04f

/** How much of its colour a press lays over what is pressed. */
private const val PRESS_ALPHA = 0.1f

/** How far the focus ring's outer side is from the track: a 2dp gap and the 2dp ring. */
private const val RING_REACH_PX = 4

/** Just outside the visible switch, and inside its touch target: the row is 40dp high in a room of 48. */
private val OUTSIDE = 2.dp

/** The theme's normal duration, which the thumb's slide takes. */
private const val SLIDE_MILLIS = 200L
private const val MIDWAY_FRAMES = 5
private const val SETTLE_FRAMES = 3
private const val ONE_PIXEL = 1f

private const val SEEN_CONTRAST = 3f
