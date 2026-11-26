package com.pantrixui.android.components

import android.view.Window
import androidx.core.view.WindowCompat

/** Which icons a window shows in its two system bars. Android calls a bar with dark icons a light bar. */
internal data class BarIcons(
    val darkInStatusBar: Boolean,
    val darkInNavigationBar: Boolean
)

internal val DARK_ICONS = BarIcons(darkInStatusBar = true, darkInNavigationBar = true)
internal val LIGHT_ICONS = BarIcons(darkInStatusBar = false, darkInNavigationBar = false)

/** Tells a window which icons to show the way androidx does, which is how `enableEdgeToEdge()` tells an app's. */
internal fun Window.show(icons: BarIcons) {
    val bars = WindowCompat.getInsetsController(this, decorView)
    bars.isAppearanceLightStatusBars = icons.darkInStatusBar
    bars.isAppearanceLightNavigationBars = icons.darkInNavigationBar
}

/** The icons a window shows, asked the way androidx asks. */
internal fun Window.icons(): BarIcons {
    val bars = WindowCompat.getInsetsController(this, decorView)
    return BarIcons(bars.isAppearanceLightStatusBars, bars.isAppearanceLightNavigationBars)
}
