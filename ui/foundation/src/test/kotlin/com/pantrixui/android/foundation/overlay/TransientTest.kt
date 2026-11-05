package com.pantrixui.android.foundation.overlay

import android.view.KeyEvent
import android.view.View
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pantrixui.android.foundation.platform.activity
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What comes up by itself over a window, as a tooltip does, goes as lightly as it came: Escape puts it away wherever
 * the focus is, and the next such thing takes its place. Here is the window's own part of that: who is told to go,
 * and whose the key is. What a tooltip does when it is told is the tooltip's own test.
 *
 * Nothing has the focus while the window is in touch mode, and a key reaches no control there. A key that nothing in
 * the window took is handed to the listeners its views have for it, before the system falls back on it: where the
 * device's key map says so, Escape falls back on back. The theme's root listens there, and Escape puts away what has
 * come up by itself in the window, on such a device instead of leaving the screen. The tests of that hand the window
 * a key the way the system hands one that nothing took.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TransientTest {
    /**
     * The focus is on a control that has nothing to do with what came up. Escape puts that away all the same, and is
     * pressed for it alone: the focused control does not hear the key.
     */
    @Test
    fun escape_puts_away_what_has_come_up_wherever_the_focus_is_and_goes_no_further() = runComposeUiTest {
        var dismissed = 0
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = true, onDismiss = { dismissed++ })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, dismissed)
        assertEquals(emptyList(), heard)
        onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    /**
     * While something is up Tab goes to the first control, as it does from nothing, and from the last control it goes
     * to the first again: the root is no stop between them, in either direction.
     */
    @Test
    fun tab_never_stops_at_the_root() = runComposeUiTest {
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = true, onDismiss = {})
                    Control(ELSEWHERE, heard)
                    Control(AFTER_IT, heard)
                }
            }
        }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(ELSEWHERE).assertIsFocused()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(AFTER_IT).assertIsFocused()
        onNodeWithTag(AFTER_IT).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(ELSEWHERE).assertIsFocused()

        onNodeWithTag(ELSEWHERE).performKeyInput {
            keyDown(Key.ShiftLeft)
            pressKey(Key.Tab)
            keyUp(Key.ShiftLeft)
        }
        onNodeWithTag(AFTER_IT).assertIsFocused()
    }

    /** A control that has the focus keeps it as something comes up: the root takes the focus from no one. */
    @Test
    fun a_control_that_has_the_focus_keeps_it_as_something_comes_up() = runComposeUiTest {
        var shown by mutableStateOf(false)
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = shown, onDismiss = {})
                    Control(ELSEWHERE, heard)
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        shown = true
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    /** With nothing up, Escape is not the root's: it goes to the control that has the focus, as any key does. */
    @Test
    fun with_nothing_up_escape_is_the_focused_control_s() = runComposeUiTest {
        var shown by mutableStateOf(true)
        var dismissed = 0
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = shown, onDismiss = { dismissed++ })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        shown = false
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(0, dismissed)
        assertEquals(listOf(Key.Escape), heard)
    }

    /** A thing that is in the composition and not up is not there to be put away. */
    @Test
    fun what_was_never_up_is_not_put_away() = runComposeUiTest {
        var dismissed = 0
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = false, onDismiss = { dismissed++ })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(0, dismissed)
        assertEquals(listOf(Key.Escape), heard)
    }

    /** Escape is the key going down. Another key puts nothing away, and neither does Escape's own lifting. */
    @Test
    fun only_escape_going_down_puts_it_away() = runComposeUiTest {
        var shown by mutableStateOf(false)
        var dismissed = 0
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = shown, onDismiss = { dismissed++ })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { keyDown(Key.Escape) }
        shown = true
        waitForIdle()
        onNodeWithTag(ELSEWHERE).performKeyInput { keyUp(Key.Escape) }
        assertEquals(0, dismissed, "the lifting of Escape put it away")

        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.A) }
        assertEquals(0, dismissed, "another key put it away")
        assertEquals(listOf(Key.Escape, Key.A), heard)
    }

    /** One at a time: what comes up puts away what was up, and is not put away itself. */
    @Test
    fun what_comes_up_puts_away_what_was_up() = runComposeUiTest {
        var first by mutableStateOf(false)
        var second by mutableStateOf(false)
        val dismissed = mutableListOf<String>()
        setContent {
            PantrixTheme {
                PantrixTransient(shown = first, onDismiss = { dismissed += FIRST })
                PantrixTransient(shown = second, onDismiss = { dismissed += SECOND })
            }
        }
        first = true
        waitForIdle()
        assertEquals(emptyList(), dismissed)

        second = true
        waitForIdle()
        assertEquals(listOf(FIRST), dismissed)

        // The first is told once. It has gone by now, and what is up is the second alone.
        first = false
        waitForIdle()
        assertEquals(listOf(FIRST), dismissed)
    }

    /**
     * What has gone leaves nothing behind: Escape is not pressed for it any more, and what comes up after it puts
     * nothing away.
     */
    @Test
    fun what_has_gone_is_neither_put_away_again_nor_in_the_next_one_s_way() = runComposeUiTest {
        var first by mutableStateOf(true)
        var second by mutableStateOf(false)
        val dismissed = mutableListOf<String>()
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = first, onDismiss = { dismissed += FIRST })
                    PantrixTransient(shown = second, onDismiss = { dismissed += SECOND })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        first = false
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(emptyList(), dismissed)
        assertEquals(listOf(Key.Escape), heard)

        second = true
        waitForIdle()
        assertEquals(emptyList(), dismissed)
    }

    /** Telling again that the same thing is up is not another thing coming up. */
    @Test
    fun what_is_up_does_not_put_itself_away_as_it_is_composed_again() = runComposeUiTest {
        var times by mutableStateOf(0)
        var dismissed = 0
        setContent {
            PantrixTheme {
                PantrixTransient(shown = times >= 0, onDismiss = { dismissed++ })
            }
        }
        repeat(times = 3) {
            times++
            waitForIdle()
        }
        assertEquals(0, dismissed)
    }

    /** The caller is told through the callback it has now, not the one it had when the thing came up. */
    @Test
    fun the_caller_is_told_through_the_callback_it_has_now() = runComposeUiTest {
        var which by mutableStateOf(FIRST)
        val dismissed = mutableListOf<String>()
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    val told = which
                    PantrixTransient(shown = true, onDismiss = { dismissed += told })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        which = SECOND
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(listOf(SECOND), dismissed)
    }

    /** A theme inside another is in the same window: what comes up in it is the window's, and the window's root's. */
    @Test
    fun a_theme_inside_another_is_in_the_same_window() = runComposeUiTest {
        var inner by mutableStateOf(false)
        val dismissed = mutableListOf<String>()
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                Column {
                    PantrixTransient(shown = true, onDismiss = { dismissed += FIRST })
                    PantrixTheme(darkTheme = true) {
                        PantrixTransient(shown = inner, onDismiss = { dismissed += SECOND })
                    }
                    Control(ELSEWHERE, heard)
                }
            }
        }
        inner = true
        waitForIdle()
        assertEquals(listOf(FIRST), dismissed)

        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(listOf(FIRST, SECOND), dismissed)
        assertEquals(emptyList(), heard)
    }

    /**
     * Two themes side by side stand for two windows. What comes up in one is nothing to the other: it puts nothing
     * away there, and an Escape pressed in the one is pressed for the one alone.
     */
    @Test
    fun what_is_up_in_one_window_is_nothing_to_another() = runComposeUiTest {
        var second by mutableStateOf(false)
        val dismissed = mutableListOf<String>()
        val heard = mutableListOf<Key>()
        setContent {
            Column {
                PantrixTheme { PantrixTransient(shown = true, onDismiss = { dismissed += FIRST }) }
                PantrixTheme {
                    Column {
                        PantrixTransient(shown = second, onDismiss = { dismissed += SECOND })
                        Control(ELSEWHERE, heard)
                    }
                }
            }
        }
        second = true
        waitForIdle()
        assertEquals(emptyList(), dismissed)

        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(listOf(SECOND), dismissed)
        assertEquals(emptyList(), heard)
    }

    /** The root is the outermost theme's whether or not it shows its tags to automation. */
    @Test
    fun a_theme_that_shows_no_tags_is_a_root_all_the_same() = runComposeUiTest {
        var dismissed = 0
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme(testTagPolicy = TestTagPolicy.Off) {
                Column {
                    PantrixTransient(shown = true, onDismiss = { dismissed++ })
                    Control(ELSEWHERE, heard)
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, dismissed)
        assertEquals(emptyList(), heard)
    }

    /**
     * An overlay that takes the keyboard is a layer of its own, and a key pressed in it reaches nothing of the app
     * under it, the theme's root among that. The overlay marks the node that holds what it shows, and Escape is heard
     * there. Without the mark the key is the overlay's own, and what came up stays.
     */
    @Test
    fun an_overlay_that_takes_the_keyboard_hears_escape_at_a_root_of_its_own() = runComposeUiTest {
        var marked by mutableStateOf(false)
        var dismissed = 0
        val heard = mutableListOf<Key>()
        setContent {
            PantrixTheme {
                PantrixTransient(shown = true, onDismiss = { dismissed++ })
                Popup(properties = PopupProperties(focusable = true)) {
                    Box(if (marked) Modifier.pantrixTransientsRoot() else Modifier) { Control(IN_THE_OVERLAY, heard) }
                }
            }
        }
        onNodeWithTag(IN_THE_OVERLAY).requestFocus()
        onNodeWithTag(IN_THE_OVERLAY).performKeyInput { pressKey(Key.Escape) }
        assertEquals(0, dismissed, "a key pressed in the overlay reached the root of the app under it")
        assertEquals(listOf(Key.Escape), heard)

        marked = true
        waitForIdle()
        onNodeWithTag(IN_THE_OVERLAY).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, dismissed)
        assertEquals(listOf(Key.Escape), heard)
    }

    @Test
    fun an_escape_that_nothing_took_puts_away_what_is_up_and_is_the_system_s_no_more() = runComposeUiTest {
        var dismissed = 0
        lateinit var view: View
        setContent {
            view = LocalView.current
            PantrixTheme { PantrixTransient(shown = true, onDismiss = { dismissed++ }) }
        }
        waitForIdle()
        assertEquals(true, nothingTook(view, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(1, dismissed)
        // The lifting of that Escape is no Escape of the system's either.
        assertEquals(true, nothingTook(view, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(1, dismissed)
    }

    @Test
    fun another_key_that_nothing_took_is_left_to_the_system() = runComposeUiTest {
        var dismissed = 0
        lateinit var view: View
        setContent {
            view = LocalView.current
            PantrixTheme { PantrixTransient(shown = true, onDismiss = { dismissed++ }) }
        }
        waitForIdle()
        assertEquals(false, nothingTook(view, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK))
        assertEquals(false, nothingTook(view, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK))
        assertEquals(0, dismissed)
    }

    /** With nothing up, Escape is the system's, its going down and its lifting: it is back, as it always was. */
    @Test
    fun with_nothing_up_an_escape_that_nothing_took_is_left_to_the_system() = runComposeUiTest {
        var shown by mutableStateOf(true)
        var dismissed = 0
        lateinit var view: View
        setContent {
            view = LocalView.current
            PantrixTheme { PantrixTransient(shown = shown, onDismiss = { dismissed++ }) }
        }
        shown = false
        waitForIdle()
        assertEquals(false, nothingTook(view, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(false, nothingTook(view, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(0, dismissed)
    }

    /**
     * A root that leaves the composition takes its listener off the view: Escape is the system's again. The window's
     * transients are the test's own here and outlive the root: a listener left behind would still put away what they
     * hold.
     */
    @Test
    fun a_root_that_has_gone_listens_no_more() = runComposeUiTest {
        var rooted by mutableStateOf(true)
        var dismissed = 0
        val transients = Transients()
        transients.show(Transient { dismissed++ })
        lateinit var view: View
        setContent {
            view = LocalView.current
            CompositionLocalProvider(LocalTransients provides transients) {
                if (rooted) Box(Modifier.hearingEscapeWithNoFocus())
            }
        }
        waitForIdle()
        assertEquals(true, nothingTook(view, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(true, nothingTook(view, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(1, dismissed, "the root did not listen while it was there")

        rooted = false
        waitForIdle()
        assertEquals(false, nothingTook(view, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ESCAPE))
        assertEquals(1, dismissed)
    }

    /**
     * Before Android 9 a view has no listeners for the keys nothing took: androidx.core keeps them, and the activity
     * hands them a key nothing took. Android 7.0 is the oldest the library runs on.
     */
    @Test
    @Config(sdk = [24])
    fun before_android_9_an_escape_that_nothing_took_puts_away_what_is_up_all_the_same() = runComposeUiTest {
        var dismissed = 0
        lateinit var view: View
        setContent {
            view = LocalView.current
            PantrixTheme { PantrixTransient(shown = true, onDismiss = { dismissed++ }) }
        }
        waitForIdle()
        val activity = checkNotNull(view.context.activity())
        runOnUiThread { activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ESCAPE)) }
        assertEquals(1, dismissed)
    }

    /**
     * Hands the window of [view] a key the way the system hands one that no view took, and says whether a listener
     * took it. The system calls this on the window's root itself; it is no part of the API an app can call.
     */
    private fun ComposeUiTest.nothingTook(
        view: View,
        action: Int,
        keyCode: Int
    ): Boolean = runOnUiThread {
        val dispatch = View::class.java.getDeclaredMethod("dispatchUnhandledKeyEvent", KeyEvent::class.java)
        dispatch.isAccessible = true
        dispatch.invoke(view.rootView, KeyEvent(action, keyCode)) != null
    }
}

/** A control that takes the focus and adds every key that goes down and reaches it to [heard]. */
@Composable
private fun Control(
    tag: String,
    heard: MutableList<Key>
) {
    Box(
        Modifier
            .size(40.dp)
            .testTag(tag)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) heard += event.key
                false
            }
            .focusable()
    )
}

private const val ELSEWHERE = "elsewhere"
private const val AFTER_IT = "after it"
private const val IN_THE_OVERLAY = "in the overlay"
private const val FIRST = "first"
private const val SECOND = "second"
