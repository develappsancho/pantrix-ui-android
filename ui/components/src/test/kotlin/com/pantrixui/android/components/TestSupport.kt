package com.pantrixui.android.components

import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.PantrixHaptics
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.PantrixTestTheme
import com.pantrixui.android.testing.TestClipboard
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import kotlin.test.assertTrue

/**
 * Pantrix's test theme (`PantrixTestTheme`), light unless [dark], at [density], in English unless
 * [locale] says otherwise, reporting to [analytics] and [haptics], and its findings to [diagnostics]. Motion is off
 * unless [motion] says otherwise, so that nothing is caught moving and a snackbar enters and leaves in a frame.
 * [colors] are the built-in set of that light or dark unless a test needs colours of its own, as [TOLD_APART] are.
 * What a test here changes and the module's theme keeps fixed, the colours, the motion and the diagnostics, is given by
 * a theme of its own inside it. A font scale given around it is kept, and the clipboard is [clipboard], or the module's
 * theme's own.
 */
@Composable
internal fun TestTheme(
    dark: Boolean = false,
    motion: PantrixMotion = PantrixMotion(reduceMotion = true),
    density: PantrixDensity = PantrixDensity.Comfortable,
    locale: PantrixLocale = PantrixLocale.English,
    analytics: PantrixAnalytics = PantrixAnalytics.NoOp,
    haptics: PantrixHaptics = PantrixHaptics.NoOp,
    colors: PantrixColors = if (dark) PantrixColors.Dark else PantrixColors.Light,
    diagnostics: PantrixDiagnostics = PantrixDiagnostics.Off,
    clipboard: TestClipboard? = null,
    content: @Composable () -> Unit
) {
    PantrixTestTheme(
        dark = dark,
        locale = locale,
        density = density,
        fontScale = LocalDensity.current.fontScale,
        analytics = analytics,
        haptics = haptics,
        clipboard = clipboard
    ) {
        PantrixTheme(colors = colors, motion = motion, diagnostics = diagnostics, content = content)
    }
}

/**
 * A place whose room the test sets: [wide] while it is wider than 500dp, and a line that says [NO_ROOM_FOR_IT]
 * otherwise, chosen by a layout that composes while it measures. Narrowing [width] across that line throws [wide]
 * away inside a measuring pass, the window being what it was: the moment at which a scene must not be asked to close
 * a layer.
 */
@Composable
internal fun WhileItHasRoom(
    width: Dp,
    wide: @Composable () -> Unit
) {
    Box(Modifier.requiredWidth(width)) {
        BoxWithConstraints {
            if (maxWidth > ROOM_FOR_THE_WIDE) wide() else PantrixText(NO_ROOM_FOR_IT)
        }
    }
}

internal const val NO_ROOM_FOR_IT = "No room for it"
private val ROOM_FOR_THE_WIDE = 500.dp

/** What a screen reader skips: the node is in the tree, but marked to be passed over. */
internal val hiddenFromScreenReaders: SemanticsMatcher =
    SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility)

/**
 * Whether a pointer over the node is shown as [icon]: what its `pointerHoverIcon` says, read from the node's
 * modifiers, since no semantics carry it.
 */
internal fun SemanticsNodeInteraction.showsPointer(icon: PointerIcon): Boolean =
    fetchSemanticsNode().layoutInfo.getModifierInfo().any { it.modifier == Modifier.pointerHoverIcon(icon) }

/** The node's text as it was laid out, with the style it was drawn in, from the text-layout action. */
internal fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
    val results = mutableListOf<TextLayoutResult>()
    performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertTrue(it(results)) }
    return results.single()
}

/** What a report says: who, what, about which tag, and with what. Two reports that say the same are equal. */
internal data class Told(
    val component: String,
    val action: String,
    val tag: String?,
    val props: Map<String, String>
)

/**
 * Where this node is on the screen, as Android places the window it is in. A popup is a window of its own, which the
 * window manager is told to put at a place of the screen; Robolectric moves no window, so a node in one is where its
 * window was told to go, plus where it is in that window. The app's window and a dialog's lie at the screen's corner.
 */
internal val SemanticsNode.boundsOnTheScreen: Rect
    get() = boundsInWindow.translate(windowPlace())

/** Where this node's top left corner is on the screen: see [boundsOnTheScreen]. */
internal val SemanticsNode.positionOnTheScreen: Offset
    get() = positionInWindow + windowPlace()

/** Where the window this node is in was told to go, from the screen's corner. */
private fun SemanticsNode.windowPlace(): Offset {
    val params = (root as? ViewRootForTest)?.view?.rootView?.layoutParams as? WindowManager.LayoutParams
    return if (params == null) Offset.Zero else Offset(params.x.toFloat(), params.y.toFloat())
}

/**
 * Tells the window of the newest popup that a press landed outside it, as Android tells a window that watches for
 * such presses. A test hands a press to the window of the node it names, past any window over it: what a popup is told
 * of a press beside it has to be told it here.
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
 * Presses the node tagged [tag], beside the newest popup, as Android does: the finger goes down on the node, the
 * popup's window is told that a press landed outside it, and the finger comes up. A popup that lets presses through
 * hears of the press while it is under way, as the window under it does.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pressBesideThePopup(tag: String) {
    onNodeWithTag(tag).performTouchInput { down(center) }
    pressOutsideThePopup()
    onNodeWithTag(tag).performTouchInput { up() }
    waitForIdle()
}

/** The flags of the newest popup's window: whether it takes the keyboard, and the presses beside it. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.popupFlags(): Int {
    val popup = onAllNodes(isPopup()).fetchSemanticsNodes().last()
    val window = checkNotNull((popup.root as? ViewRootForTest)?.view?.rootView) { "a popup without a window" }
    return (window.layoutParams as WindowManager.LayoutParams).flags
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

/** Whether the window of the node tagged [tag] is in touch mode, which is its Compose's input mode on Android. */
internal fun ComposeUiTest.windowIsInTouchMode(tag: String): Boolean = windowOf(tag).isInTouchMode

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
 * Waits for a modal that has just been asked to show to be shown. A modal enters once its window has drawn for the
 * first time, and Robolectric draws no window: the modal comes at the end of the wait it keeps for that draw.
 *
 * The wait starts once the window is attached, which Android does from its main looper after the frame that composed
 * the window: with the clock held by the test, that frame comes first, and the looper is drained after it.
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

/**
 * How long a modal waits for its window's first draw before it enters anyway. The frame after it starts the enter:
 * a test that holds the clock sees the enter from its start.
 */
private const val MODAL_FIRST_DRAW_WAIT_MILLIS = 500L

/**
 * Shows [content] in a window that is in keyboard mode, as a key pressed on a keyboard plugged into the device puts
 * it: a focus ring shown only to a keyboard is drawn then, and a press takes the focus where it can. A test's window
 * starts in touch mode, as a phone's does.
 *
 * The content comes once the window is in keyboard mode. Android gives the focus to the window's first control as the
 * window leaves touch mode, which a keyboard plugged in does not: nothing has the focus here until the test gives it.
 *
 * The whole screen leaves touch mode, as it does for a keyboard plugged in: a window opened later, a dialog's or a
 * popup's, is in keyboard mode from the start too.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setKeyboardContent(content: @Composable () -> Unit) {
    InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
    var shown by mutableStateOf(false)
    setContent {
        val inputModes = LocalInputModeManager.current
        LaunchedEffect(inputModes) { inputModes.requestInputMode(InputMode.Keyboard) }
        if (shown) content()
    }
    waitForIdle()
    shown = true
    waitForIdle()
}

/**
 * Shows [content] in keyboard mode where [keyboard], as [setKeyboardContent] does, and in touch mode, as a phone's
 * window starts, where not.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.showIn(
    keyboard: Boolean,
    content: @Composable () -> Unit
) {
    if (keyboard) setKeyboardContent(content) else setContent(content)
}

/** A phone's screen, 400 by 800dp at a pixel to a dp: the qualifiers of a test that looks at what a phone shows. */
internal const val PHONE_QUALIFIERS = "w400dp-h800dp-mdpi"
