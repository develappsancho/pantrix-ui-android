package com.pantrixui.android.foundation.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.motion.PantrixMotion

/**
 * Pantrix's theme as a preview shows a screen: in the dark or the light, in the window and at the moment the preview
 * chooses, whatever the machine the preview is drawn on. A screen's previews then draw its states as a screenshot
 * test of the same states draws them in `PantrixTestTheme`.
 *
 * The app's own theme goes inside it. A theme inside another keeps what this one sets unless it sets it itself: the
 * window and the clock, Android's conventions, and its own colours dark or light as [dark] says.
 *
 * ```
 * @Preview(widthDp = 412, heightDp = 915)
 * @Composable
 * private fun CheckoutDarkPreview() {
 *     PantrixPreviewTheme(dark = true) {
 *         AppTheme { CheckoutScreen(state = CheckoutState.Filled) }
 *     }
 * }
 * ```
 *
 * Motion is reduced, so that nothing is drawn halfway, and the conventions are Android's with high contrast text off,
 * as in a test. The language is the device's unless the theme inside gives one.
 *
 * @param dark whether the screen is in the dark theme.
 * @param window the window the screen is told it is in, its size and its folds, standing over the whole preview;
 *   null for the preview's own.
 * @param clock the time the screen reads: its today, the hour a time picker opens at, a chart's moments; null for the
 *   device's.
 * @param content the screen, in the app's own theme.
 */
@Composable
public fun PantrixPreviewTheme(
    dark: Boolean = false,
    window: PantrixWindow? = null,
    clock: PantrixClock? = null,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPantrixClock provides (clock ?: LocalPantrixClock.current)) {
        PantrixTheme(
            darkTheme = dark,
            colors = if (dark) PantrixColors.Dark else PantrixColors.Light,
            motion = PantrixMotion(reduceMotion = true),
            platform = PantrixPlatform.of()
        ) {
            val room = if (window != null) Modifier.fillMaxSize() else Modifier
            PantrixWindowFrame(window, modifier = room, content = content)
        }
    }
}
