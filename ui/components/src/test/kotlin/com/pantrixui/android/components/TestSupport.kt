package com.pantrixui.android.components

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
import androidx.compose.ui.input.pointer.stylusHoverIcon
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
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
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

/** Whether a stylus that hovers over the node is shown as [icon]: what its `stylusHoverIcon` says. */
internal fun SemanticsNodeInteraction.showsStylusPointer(icon: PointerIcon): Boolean =
    fetchSemanticsNode().layoutInfo.getModifierInfo().any { it.modifier == Modifier.stylusHoverIcon(icon) }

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

/** The flags of the newest popup's window: whether it takes the keyboard, and the presses beside it. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.popupFlags(): Int {
    val popup = onAllNodes(isPopup()).fetchSemanticsNodes().last()
    val window = checkNotNull((popup.root as? ViewRootForTest)?.view?.rootView) { "a popup without a window" }
    return (window.layoutParams as WindowManager.LayoutParams).flags
}

/** Whether the window of the node tagged [tag] is in touch mode, which is its Compose's input mode on Android. */
internal fun ComposeUiTest.windowIsInTouchMode(tag: String): Boolean = windowOf(tag).isInTouchMode

/** The root view of the window the node tagged [tag] is in. */
private fun ComposeUiTest.windowOf(tag: String): View =
    checkNotNull((onNodeWithTag(tag).fetchSemanticsNode().root as? ViewRootForTest)?.view).rootView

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

/** Where the node tagged [tag] is, in the tests' root. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.boundsOf(tag: String): DpRect =
    onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
