package com.pantrixui.android.demo

import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.platform.app.InstrumentationRegistry
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame

/**
 * Lets a dialog or a sheet that the last action opened come in. A modal has a window of its own, and it enters when
 * that window has drawn for the first time; Robolectric never draws one, so it enters once [MODAL_FIRST_DRAW_WAIT_MILLIS]
 * have passed, which the test's clock does not pass by itself.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.untilShown() {
    waitForIdle()
    advanceTimeByFrame()
    waitForIdle()
    advanceTimeBy(MODAL_FIRST_DRAW_WAIT_MILLIS)
    advanceTimeByFrame()
    waitForIdle()
}

/** How long a modal waits for its window's first draw before it enters anyway. */
private const val MODAL_FIRST_DRAW_WAIT_MILLIS = 500L

/**
 * Tells the window of the newest popup, a menu, a popover or a list, that a press landed outside it, as Android tells
 * a window that watches for such presses. A test hands a press to the window of the node it names, past any window
 * over it: what a popup is told of a press beside it has to be told it here.
 */
internal fun ComposeUiTest.pressOutsideThePopup() {
    val popup = onAllNodes(isPopup()).fetchSemanticsNodes().last()
    val window = checkNotNull((popup.root as? ViewRootForTest)?.view?.rootView) { "a popup without a window" }
    runOnUiThread {
        val outside = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_OUTSIDE, 0f, 0f, 0)
        window.dispatchTouchEvent(outside)
        outside.recycle()
    }
    waitForIdle()
}

/**
 * Presses the key [keyCode] in the window of the node tagged [tag] by the steps Android's own window takes, which a
 * test's key, handed to Compose alone, passes by:
 *
 * - A key that brings a keyboard into use takes the screen out of touch mode first, and one that was pressed for that
 *   alone goes no further.
 * - The window's root has the key, and gives it to what has the focus: a popup's window takes Escape as back there,
 *   and a dialog's closes on an Escape that nothing in it took.
 * - The listeners for a key that nothing took are asked before a dialog's or an activity's window takes the key for
 *   itself, and after the root in a window with no callback of its own, a popup's.
 *
 * Robolectric gives no window the window focus, without which Android's own steps drop a key: they are taken here one
 * by one, as `ViewRootImpl` takes them.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pressAsTheWindowDoes(tag: String, keyCode: Int) {
    val window = windowOf(tag)
    val others = windows() - window
    runOnUiThread {
        val viewRoot = window.parent
        val unhandled = viewRoot.field("mUnhandledKeyManager")
        for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            val event = KeyEvent(action, keyCode)
            unhandled.call("preDispatch", KEY to event)
            val wasInTouchMode = window.isInTouchMode
            val consumed = viewRoot.call("checkForLeavingTouchModeAndConsume", KEY to event) as Boolean
            if (wasInTouchMode && !window.isInTouchMode) {
                // The screen leaves touch mode with the window: Android tells every other window of it as well.
                others.forEach { other -> other.parent.call("ensureTouchModeLocally", BOOLEAN to false) }
            }
            val handled = consumed ||
                unhandled.call("preViewDispatch", KEY to event) as Boolean ||
                window.dispatchKeyEvent(event)
            if (!handled) unhandled.call("dispatch", View::class.java to window, KEY to event)
        }
    }
    // A window opened later starts as the screen is now.
    if (!window.isInTouchMode) InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
    waitForIdle()
}

/** The root view of the window the node tagged [tag] is in. */
private fun ComposeUiTest.windowOf(tag: String): View =
    checkNotNull((onNodeWithTag(tag).fetchSemanticsNode().root as? ViewRootForTest)?.view).rootView

/** The root view of every window that holds a composition: the app's, and each dialog's and popup's. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.windows(): List<View> = onAllNodes(isRoot()).fetchSemanticsNodes()
    .mapNotNull { node -> (node.root as? ViewRootForTest)?.view?.rootView }
    .distinct()

/** Calls this object's own method [name], which Android keeps from apps, with [arguments] paired with their types. */
private fun Any.call(name: String, vararg arguments: Pair<Class<*>, Any?>): Any? {
    val method = javaClass.getDeclaredMethod(name, *arguments.map { it.first }.toTypedArray())
    method.isAccessible = true
    return method.invoke(this, *arguments.map { it.second }.toTypedArray())
}

/** This object's own field [name], which Android keeps from apps. */
private fun Any.field(name: String): Any {
    val field = javaClass.getDeclaredField(name)
    field.isAccessible = true
    return checkNotNull(field.get(this))
}

private val BOOLEAN: Class<*> = checkNotNull(Boolean::class.javaPrimitiveType)
private val KEY: Class<*> = KeyEvent::class.java

/**
 * Presses the node tagged [tag], beside the newest popup, as Android does: the finger goes down on the node, at [at] or
 * in its middle, the popup's window is told that a press landed outside it, and the finger comes up.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pressBesideThePopup(
    tag: String,
    at: Offset? = null
) {
    onNodeWithTag(tag).performTouchInput { down(at ?: center) }
    pressOutsideThePopup()
    onNodeWithTag(tag).performTouchInput { up() }
    waitForIdle()
}

/**
 * Takes every window out of touch mode, as a keyboard that comes into use does: Android leaves touch mode for the
 * whole screen, and each window does what it does then, the Compose in it included. A window opened later is out of
 * touch mode from the start. A test's key is handed to Compose alone and takes no window out of touch mode, and
 * Robolectric keeps each window's touch mode apart: [pressAsTheWindowDoes] takes this step for a key of its own.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.leaveTouchModeAsAKeyDoes() {
    val screen = windows()
    InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
    runOnUiThread { screen.forEach { window -> window.parent.call("ensureTouchModeLocally", BOOLEAN to false) } }
    waitForIdle()
}
