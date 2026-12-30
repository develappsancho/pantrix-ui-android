package com.pantrixui.android.foundation.platform

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A haptic is the view's own feedback, which follows the system's setting. A component says what the feedback is
 * for, and here is what the view is asked to play for each: a held press is the system's long press, the one a
 * tooltip and a context menu give everywhere else on the device.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class HapticsTest {
    @Test
    fun each_kind_plays_the_view_s_own_feedback_for_it() = runComposeUiTest {
        assertEquals(
            mapOf(
                HapticType.Selection to HapticFeedbackConstants.CLOCK_TICK,
                HapticType.ToggleOn to HapticFeedbackConstants.CONFIRM,
                HapticType.ToggleOff to HapticFeedbackConstants.CLOCK_TICK,
                HapticType.Success to HapticFeedbackConstants.CONFIRM,
                HapticType.Warning to HapticFeedbackConstants.LONG_PRESS,
                HapticType.Error to HapticFeedbackConstants.REJECT,
                HapticType.Impact to HapticFeedbackConstants.CONTEXT_CLICK,
                HapticType.LongPress to HapticFeedbackConstants.LONG_PRESS,
                HapticType.KeyPress to HapticFeedbackConstants.KEYBOARD_TAP
            ),
            playedForEachKind()
        )
    }

    /**
     * A confirmation and a rejection have feedback of their own from Android 11 on. Before it a confirmation is a
     * press of a key and a rejection a long press: Android 7.0, the oldest the library runs on, plays those.
     */
    @Test
    @Config(sdk = [24])
    fun before_android_11_a_confirmation_is_a_key_and_a_rejection_a_long_press() = runComposeUiTest {
        val played = playedForEachKind()
        assertEquals(HapticFeedbackConstants.VIRTUAL_KEY, played[HapticType.ToggleOn])
        assertEquals(HapticFeedbackConstants.VIRTUAL_KEY, played[HapticType.Success])
        assertEquals(HapticFeedbackConstants.LONG_PRESS, played[HapticType.Error])
        assertEquals(HapticFeedbackConstants.CLOCK_TICK, played[HapticType.Selection])
    }

    /** What the view was asked to play for each kind, one after another. */
    private fun ComposeUiTest.playedForEachKind(): Map<HapticType, Int> {
        lateinit var haptics: PantrixHaptics
        lateinit var view: View
        setContent {
            view = LocalView.current
            haptics = rememberPlatformHaptics()
        }
        return HapticType.entries.associateWith { type ->
            runOnUiThread { haptics.perform(type) }
            shadowOf(view).lastHapticFeedbackPerformed()
        }
    }
}
