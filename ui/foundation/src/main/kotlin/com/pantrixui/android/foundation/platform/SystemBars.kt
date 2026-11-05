package com.pantrixui.android.foundation.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Makes the parts of the screen the system draws follow the app's theme, [dark] or light, rather than the system's
 * own: what the outermost `PantrixTheme` does unless it is told not to.
 *
 * The status bar's and the navigation bar's icons are dark on a light theme and light on a dark one: Android calls a
 * bar with dark icons a light bar. The app draws behind both bars, as an edge-to-edge app does. They are set after
 * every composition that changes [dark], so that a call to `enableEdgeToEdge`, which sets them by the system's dark
 * mode, is followed by the theme's.
 */
@Composable
internal fun FollowSystemBars(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.activity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

/** The activity this context belongs to, or null where it belongs to none, as a preview's does. */
internal tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
