package com.pantrixui.android.testing

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.files.FilePicker
import com.pantrixui.android.foundation.files.LocalFilePicker
import com.pantrixui.android.foundation.files.LocalFileSaver
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.platform.LocalShareSheet
import com.pantrixui.android.foundation.platform.PantrixHaptics
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion

/**
 * Pantrix's theme as a test sees a screen: the same on every machine and in every run, whatever the device or the
 * system settings under the test. By default the screen is in the light theme and in English, at the comfortable
 * density and a font scale of one, with Android's conventions as they are with high contrast text off, and with
 * motion reduced so that nothing is caught moving; each is a parameter where a test needs another.
 *
 * The diagnostics are on: what they find goes to [findings], which `assertNoFindings` reads, or to Logcat where the
 * test gives no sink. The device's services are the test's own: [analytics] and [haptics] keep what the screen tells
 * them where the test gives recorders, [clipboard] keeps what it copies, [filePicker] answers its pickers and [clock]
 * is the time it reads. Left out, the clipboard and the picker are the theme's own, so that nothing of the device's
 * is written to or opened; the clock is the device's. The screen's file saver is always the theme's own, a
 * [TestFileSaver]: a test that reads what was saved gives its own through `LocalFileSaver`, inside the theme. So is
 * its sheet for sending a text to another app, a [TestShareSheet]: a test gives its own through `LocalShareSheet`, or
 * none for a screen shown as if it had no sheet.
 *
 * ```
 * val findings = PantrixFindings()
 * val analytics = RecordingAnalytics()
 * setContent { PantrixTestTheme(findings = findings, analytics = analytics) { CheckoutScreen() } }
 * onPantrixNode("Button", "pay").performClick()
 * assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
 * assertNoFindings(findings)
 * ```
 *
 * @param dark whether the theme is the dark one.
 * @param locale the language the screen is in, and with it the direction of its writing.
 * @param density how close together the screen's controls stand.
 * @param fontScale how much larger the system writes than the theme's sizes: `2f` for Android's largest.
 * @param window the window the screen is told it is in, its size and its folds: a phone's, a tablet's, one half of a
 *   foldable; null for the one the test draws in. It stands over the whole room the test draws in, so that a dialog
 *   or a sheet opened in it covers that room, whatever the screen under it measures.
 * @param findings where the diagnostics' findings are kept; null to write them to Logcat.
 * @param analytics what the screen's components report to.
 * @param haptics what the screen's components play their feedback with.
 * @param clipboard the clipboard the screen copies to, with the traits it has; null for one of the theme's own.
 * @param filePicker the picker the screen's pickers open, `rememberFilePicker()` and the file drop zones; null for
 *   one of the theme's own, which never answers, as a user who closes it.
 * @param clock the time the screen reads: its today, the hour a time picker opens at, a chart's moments; null for the
 *   device's.
 * @param content the screen.
 */
@Composable
public fun PantrixTestTheme(
    dark: Boolean = false,
    locale: PantrixLocale = PantrixLocale.English,
    density: PantrixDensity = PantrixDensity.Comfortable,
    fontScale: Float = 1f,
    window: PantrixWindow? = null,
    findings: PantrixFindings? = null,
    analytics: PantrixAnalytics = PantrixAnalytics.NoOp,
    haptics: PantrixHaptics = PantrixHaptics.NoOp,
    clipboard: TestClipboard? = null,
    filePicker: FilePicker? = null,
    clock: TestClock? = null,
    content: @Composable () -> Unit
) {
    val ownClipboard = remember { TestClipboard() }
    val ownPicker = remember { TestFilePicker() }
    val ownSaver = remember { TestFileSaver() }
    val ownShareSheet = remember { TestShareSheet() }
    val board = clipboard ?: ownClipboard
    val screenClock = remember(clock) { clock?.let { PantrixClock(it, it.utcOffset) } }
    val drawn = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides remember(drawn, fontScale) { Density(drawn.density, fontScale) },
        LocalClipboard provides board,
        LocalClipboardTraits provides board.traits,
        LocalFilePicker provides (filePicker ?: ownPicker),
        LocalFileSaver provides ownSaver,
        LocalShareSheet provides ownShareSheet,
        LocalPantrixClock provides (screenClock ?: LocalPantrixClock.current)
    ) {
        PantrixTheme(
            darkTheme = dark,
            colors = if (dark) PantrixColors.Dark else PantrixColors.Light,
            density = density,
            motion = PantrixMotion(reduceMotion = true),
            platform = PantrixPlatform.of(),
            locale = locale,
            analytics = analytics,
            haptics = haptics,
            diagnostics = findings ?: PantrixDiagnostics.Log
        ) {
            // Always the frame, given a window or not: a test that changes its window keeps the screen's state. An
            // overlay opened in a frame covers the frame, which fills the test's room and does not wrap the screen.
            val room = if (window != null) Modifier.fillMaxSize() else Modifier
            PantrixWindowFrame(window, modifier = room, content = content)
        }
    }
}
