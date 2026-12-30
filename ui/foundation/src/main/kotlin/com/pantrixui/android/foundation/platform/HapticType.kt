package com.pantrixui.android.foundation.platform

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/** What a haptic is communicating, not which motor pattern to play. */
public enum class HapticType {
    /** Moving through options: a radio group, a slider tick, a segmented control. */
    Selection,

    /** A switch or a checkbox turned on. */
    ToggleOn,

    /** A switch or a checkbox turned off. */
    ToggleOff,

    /** An action that has succeeded: a form sent, a file saved. */
    Success,

    /** Something that needs the user's attention before it goes wrong. */
    Warning,

    /** An action that has failed, or a value that is not accepted. */
    Error,

    /** A generic bump for a completed drag or a snap. */
    Impact,

    /**
     * A press that has been held long enough to mean something of its own: a tooltip that comes up under the finger,
     * a menu a held press opens. It tells the finger that its lifting will not be a tap.
     */
    LongPress,

    /** A key of a keyboard the app draws itself, going down under the finger: a game's letters, a pin's digits. */
    KeyPress
}

/**
 * Haptic feedback, abstracted so components state intent rather than the view's feedback constants.
 *
 * A test and a preview get [NoOp], and components can call it unconditionally.
 */
@Immutable
public fun interface PantrixHaptics {
    /** Plays the device's pattern for [type]; nothing where the device has no motor or its user turned haptics off. */
    public fun perform(type: HapticType)

    /** Holds [NoOp], the haptics that play nothing. */
    public companion object {
        /** The haptics that play nothing: what a composition outside a theme gets. */
        public val NoOp: PantrixHaptics = PantrixHaptics { }
    }
}

/** The device's haptics: the view's own haptic feedback, which follows the system's haptics setting. */
@Composable
public fun rememberPlatformHaptics(): PantrixHaptics {
    val view = LocalView.current
    return remember(view) { AndroidHaptics(view) }
}

/**
 * The haptics in effect, which `PantrixTheme` provides: what `PantrixTheme.haptics` reads. Outside a theme,
 * [PantrixHaptics.NoOp].
 */
public val LocalPantrixHaptics: ProvidableCompositionLocal<PantrixHaptics> =
    staticCompositionLocalOf { PantrixHaptics.NoOp }

/**
 * Haptics through the view's own feedback, which follows the system's haptics setting.
 *
 * @param view The view the feedback is performed on.
 */
private class AndroidHaptics(private val view: View) : PantrixHaptics {
    override fun perform(type: HapticType) {
        // performHapticFeedback respects the user's system haptics setting, so there is
        // nothing extra to check before calling it.
        view.performHapticFeedback(type.toConstant())
    }

    // CONFIRM and REJECT came with Android 11. Before it, a press of a key stands for a confirmation and a long press
    // for a refusal, the nearest patterns the system has: an unknown constant would play nothing.
    private fun HapticType.toConstant(): Int = when (this) {
        HapticType.Selection -> HapticFeedbackConstants.CLOCK_TICK
        HapticType.ToggleOn -> confirm()
        HapticType.ToggleOff -> HapticFeedbackConstants.CLOCK_TICK
        HapticType.Success -> confirm()
        HapticType.Warning -> HapticFeedbackConstants.LONG_PRESS
        HapticType.Error -> reject()
        HapticType.Impact -> HapticFeedbackConstants.CONTEXT_CLICK
        HapticType.LongPress -> HapticFeedbackConstants.LONG_PRESS
        HapticType.KeyPress -> HapticFeedbackConstants.KEYBOARD_TAP
    }

    private fun confirm(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.CONFIRM
    } else {
        HapticFeedbackConstants.VIRTUAL_KEY
    }

    private fun reject(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.REJECT
    } else {
        HapticFeedbackConstants.LONG_PRESS
    }
}
