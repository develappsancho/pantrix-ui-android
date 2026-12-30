package com.pantrixui.android.components.overlay.modal

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.Window
import android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
import android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

/**
 * A window over the whole app, for one modal overlay.
 *
 * It is Compose's `Dialog`, a window of its own: it keeps TalkBack inside it, and receives the back button and Escape.
 *
 * Everything the window would otherwise decide for the content is switched off: its width, its dim, its insets, a
 * click outside it and its animation. The content fills the window, so Pantrix draws the scrim, places the content and
 * animates it.
 *
 * What it holds is drawn by the caller's density. A window has the system's of its own, and an app that writes its text
 * larger than the system does would write it so on its page and not in its sheets.
 *
 * @param onBack called for back and Escape; `null` ignores both.
 * @param scrimColor what the content draws over the app. The window draws nothing itself; the colour decides which
 *   icons read in the system bars the window lies over.
 */
@Composable
internal fun ModalWindow(
    onBack: (() -> Unit)?,
    scrimColor: Color,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    Dialog(
        onDismissRequest = { onBack?.invoke() },
        properties = modalWindowProperties(dismissOnBack = onBack != null)
    ) {
        val grounds = remember { ModalBarGrounds() }
        ModalWindowLook(
            scrimColor = scrimColor,
            statusBarGround = grounds.statusBar,
            navigationBarGround = grounds.navigationBar
        )
        CompositionLocalProvider(
            LocalDensity provides density,
            LocalModalBarGrounds provides grounds,
            content = content
        )
    }
}

/**
 * What a modal's content draws under the system bars, where it reaches under them: a sheet's surface under the
 * navigation bar, and under the status bar too once the sheet fills the window. Unspecified under a bar the content
 * does not reach under: the app shows there, under the scrim.
 *
 * The content says so, and the window chooses each bar's icons by it.
 */
@Stable
internal class ModalBarGrounds {
    var statusBar: Color by mutableStateOf(Color.Unspecified)
    var navigationBar: Color by mutableStateOf(Color.Unspecified)
}

/** The grounds of the modal window the content is in, and null outside one. */
internal val LocalModalBarGrounds: ProvidableCompositionLocal<ModalBarGrounds?> = staticCompositionLocalOf { null }

/** `DialogProperties` with the window's width, outside click and insets turned off, and the window edge to edge. */
internal fun modalWindowProperties(dismissOnBack: Boolean): DialogProperties = DialogProperties(
    dismissOnBackPress = dismissOnBack,
    dismissOnClickOutside = false,
    usePlatformDefaultWidth = false,
    // Edge to edge: the window reaches under the system bars, so the scrim covers them and the content reads the
    // insets itself.
    decorFitsSystemWindows = false
)

/**
 * What has to change inside the window: its own dim and animation, and the icons in the system bars, which the window
 * lies over. Under a bar the content reaches under, the icons are the ones that read on [statusBarGround] or
 * [navigationBarGround]. Under a bar it does not, where those are unspecified, they are the ones the app shows, unless
 * [scrimColor] makes a light bar too dark for dark ones.
 */
@Composable
internal fun ModalWindowLook(
    scrimColor: Color,
    statusBarGround: Color,
    navigationBarGround: Color
) {
    val view = LocalView.current
    val window = (view.parent as? DialogWindowProvider)?.window
    SideEffect {
        // Pantrix draws the scrim and animates the content. The window's own dim and animation would draw a second
        // scrim and run a second animation over the first.
        window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        window?.setWindowAnimations(0)
        // The window lies over the system bars, so the icons in them are its own to choose, and a window shows light
        // ones until it is told otherwise: over a light app the clock would turn white on the scrim's grey.
        window?.showBarIcons(view.context.activityWindow(), scrimColor, statusBarGround, navigationBarGround)
    }
}

/**
 * Shows in this window's system bars the icons that read on what lies under each bar.
 *
 * Under a bar the modal's content reaches under, that is the content's own ground, [statusBarGround] or
 * [navigationBarGround]. Under a bar it does not, where those are unspecified, it is the app under the scrim: the bar
 * keeps the icons [app]'s window shows, each bar its own, unless [scrim] makes a light bar too dark to read dark icons
 * on. Then it takes light ones, as it does where there is no [app] to ask.
 *
 * An app has two ways to say which icons it shows, and neither tells of the other. androidx, and `enableEdgeToEdge()`
 * with it, sets the view's flags below Android 15; an app may as well tell the platform's own controller. Both are
 * asked.
 */
@SuppressLint("InlinedApi") // Numbers inlined: below Android 11 the appearance read is 0.
private fun Window.showBarIcons(
    app: Window?,
    scrim: Color,
    statusBarGround: Color,
    navigationBarGround: Color
) {
    val asked = app?.let { WindowCompat.getInsetsController(it, it.decorView) }
    val told = app?.insetsControllerAppearance() ?: 0
    val darkInStatusBar = asked?.isAppearanceLightStatusBars == true || told has APPEARANCE_LIGHT_STATUS_BARS
    val darkInNavigationBar =
        asked?.isAppearanceLightNavigationBars == true || told has APPEARANCE_LIGHT_NAVIGATION_BARS
    val darkIconsReadUnderScrim = darkIconsReadOn(scrim.compositeOver(Color.White))
    // Android calls a bar with dark icons a light bar.
    val own = WindowCompat.getInsetsController(this, decorView)
    own.isAppearanceLightStatusBars = when {
        statusBarGround.isSpecified -> darkIconsReadOn(statusBarGround)
        else -> darkIconsReadUnderScrim && darkInStatusBar
    }
    own.isAppearanceLightNavigationBars = when {
        navigationBarGround.isSpecified -> darkIconsReadOn(navigationBarGround)
        else -> darkIconsReadUnderScrim && darkInNavigationBar
    }
}

/**
 * The appearance the platform's own controller holds for this window's bars. Android 11 and newer have one; an older
 * Android has only the view's flags, which androidx reads.
 */
private fun Window.insetsControllerAppearance(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    insetsController?.systemBarsAppearance ?: 0
} else {
    0
}

/** Whether black reads better than white on [ground], by the WCAG contrast ratio. */
private fun darkIconsReadOn(ground: Color): Boolean = ground.luminance() > EQUAL_CONTRAST_LUMINANCE

private infix fun Int.has(flag: Int): Boolean = (this and flag) != 0

/** The window of the activity a context belongs to, through whatever wraps the context. */
private tailrec fun Context.activityWindow(): Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.activityWindow()
    else -> null
}

/**
 * The luminance of a ground on which black and white read equally well, by the WCAG contrast ratio: black reads
 * better above it, white below it.
 */
private const val EQUAL_CONTRAST_LUMINANCE = 0.179f
