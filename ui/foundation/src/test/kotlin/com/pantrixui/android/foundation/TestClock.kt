package com.pantrixui.android.foundation

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Announces what the test has changed, and moves the test's clock on by [millis].
 *
 * A state the test sets is announced to what reads it by a message Compose posts to the main looper, and Robolectric
 * runs that message only when the looper is idled: a test that only moves the clock would draw its frames as if
 * nothing had changed.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.advanceTimeBy(millis: Long) {
    Snapshot.sendApplyNotifications()
    mainClock.advanceTimeBy(millis)
}

/** Announces what the test has changed, as [advanceTimeBy] does, and moves the test's clock on by a frame. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.advanceTimeByFrame() {
    Snapshot.sendApplyNotifications()
    mainClock.advanceTimeByFrame()
}
