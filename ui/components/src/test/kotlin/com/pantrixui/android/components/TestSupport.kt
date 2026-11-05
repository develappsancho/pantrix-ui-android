package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
    performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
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
 * Shows [content] in a window that is in keyboard mode, as a key pressed on a keyboard plugged into the device puts
 * it: a focus ring shown only to a keyboard is drawn then, and a press takes the focus where it can. A test's window
 * starts in touch mode, as a phone's does.
 *
 * The content comes once the window is in keyboard mode. Android gives the focus to the window's first control as the
 * window leaves touch mode, which a keyboard plugged in does not: nothing has the focus here until the test gives it.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setKeyboardContent(content: @Composable () -> Unit) {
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
