package com.pantrixui.android.foundation.platform

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The outermost theme tells Android which icons its bars show: dark ones on a light theme and light ones on a dark one,
 * whatever the system's dark mode is. Android calls a bar with dark icons a light bar.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SystemBarsTest {
    @Test
    fun the_bars_icons_follow_the_theme_as_it_changes() = runComposeUiTest {
        var dark by mutableStateOf(true)
        var activity: Activity? = null
        setContent {
            activity = LocalView.current.context.activity()
            PantrixTheme(darkTheme = dark) { Box(Modifier.size(8.dp)) }
        }
        waitForIdle()
        assertEquals(Icons(darkInStatusBar = false, darkInNavigationBar = false), checkNotNull(activity).icons())
        dark = false
        waitForIdle()
        assertEquals(Icons(darkInStatusBar = true, darkInNavigationBar = true), checkNotNull(activity).icons())
    }

    @Test
    fun a_theme_told_not_to_leaves_the_bars_as_the_app_set_them() = runComposeUiTest {
        var activity: Activity? = null
        setContent {
            val window = checkNotNull(LocalView.current.context.activity()).window
            activity = LocalView.current.context.activity()
            // The app's own: light icons, which a light theme would have turned dark.
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
            PantrixTheme(darkTheme = false, followSystemBars = false) { Box(Modifier.size(8.dp)) }
        }
        waitForIdle()
        assertEquals(Icons(darkInStatusBar = false, darkInNavigationBar = false), checkNotNull(activity).icons())
    }

    /** A dark part of a light screen is the screen's to colour, not the window's bars. */
    @Test
    fun a_theme_inside_another_changes_nothing_of_the_bars() = runComposeUiTest {
        var activity: Activity? = null
        setContent {
            activity = LocalView.current.context.activity()
            PantrixTheme(darkTheme = false) {
                PantrixTheme(darkTheme = true) { Box(Modifier.size(8.dp)) }
            }
        }
        waitForIdle()
        assertEquals(Icons(darkInStatusBar = true, darkInNavigationBar = true), checkNotNull(activity).icons())
    }

    private data class Icons(
        val darkInStatusBar: Boolean,
        val darkInNavigationBar: Boolean
    )

    private fun Activity.icons(): Icons {
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        return Icons(bars.isAppearanceLightStatusBars, bars.isAppearanceLightNavigationBars)
    }
}
