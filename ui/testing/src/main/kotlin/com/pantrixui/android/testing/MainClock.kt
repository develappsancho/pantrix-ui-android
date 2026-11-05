package com.pantrixui.android.testing

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Tells what reads the states the test has changed, and moves the test's clock on by [milliseconds]: what a test calls
 * where it would call `mainClock.advanceTimeBy` after setting a state.
 *
 * A state a test sets is told to what reads it by a message Compose puts on the main looper, and Robolectric runs that
 * message only when the looper is idled. A test that only moves the clock draws its frames as if nothing had changed:
 * a check that waits for a moment, as the diagnostics' do, never sees the change.
 *
 * ```
 * var diagnostics: PantrixDiagnostics by mutableStateOf(PantrixDiagnostics.Off)
 * setContent { PantrixTestTheme { PantrixTheme(diagnostics = diagnostics) { CheckoutScreen() } } }
 * diagnostics = findings
 * advanceTimeBy(2_000)
 * ```
 */
@ExperimentalTestApi
public fun ComposeUiTest.advanceTimeBy(milliseconds: Long) {
    Snapshot.sendApplyNotifications()
    mainClock.advanceTimeBy(milliseconds)
}

/** Tells what reads the states the test has changed, as [advanceTimeBy] does, and moves the test's clock on a frame. */
@ExperimentalTestApi
public fun ComposeUiTest.advanceTimeByFrame() {
    Snapshot.sendApplyNotifications()
    mainClock.advanceTimeByFrame()
}
