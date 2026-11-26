package com.pantrixui.android.material3

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The two themes in an Android window: Material's components draw in a Pantrix app's theme, Pantrix's take a Material
 * app's colours, and the system bars' icons follow the Material scheme.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK])
class MaterialThemesOnAndroidTest {
    /** A Material button in a dark Pantrix app is drawn, and the text beside it takes the theme's text colour. */
    @Test
    fun material_s_components_draw_in_a_pantrix_app_s_theme() = runComposeUiTest {
        var color = Color.Unspecified
        setContent {
            PantrixTheme(darkTheme = true) {
                MaterialThemeFromPantrix {
                    color = LocalContentColor.current
                    Button(onClick = {}) { Text("Save") }
                }
            }
        }
        onNodeWithText("Save").assertExists()
        assertEquals(PantrixColors.Dark.textPrimary, color)
    }

    /** Inside a Material app's theme, Pantrix's components take its colours. */
    @Test
    fun pantrix_s_components_take_a_material_app_s_colours() = runComposeUiTest {
        val scheme = darkColorScheme(primary = Color(0xFFB39DDB))
        lateinit var colors: PantrixColors
        setContent {
            MaterialTheme(colorScheme = scheme) {
                PantrixThemeFromMaterial { colors = PantrixTheme.colors }
            }
        }
        waitForIdle()
        assertEquals(scheme.toPantrixColors(), colors)
    }

    /**
     * The Pantrix theme a Material app's screen is drawn in is the outermost Pantrix theme there: the bars' icons
     * follow the scheme's dark, not the system's light, unless the app keeps them for itself.
     */
    @Test
    fun the_bars_icons_follow_the_material_scheme_unless_the_app_keeps_them() = runComposeUiTest {
        var follow by mutableStateOf(true)
        var activity: Activity? = null
        setContent {
            activity = LocalView.current.context.activity()
            MaterialTheme(colorScheme = darkColorScheme()) {
                PantrixThemeFromMaterial(followSystemBars = follow) { Box(Modifier.size(8.dp)) }
            }
        }
        waitForIdle()
        val bars = checkNotNull(activity).let { WindowCompat.getInsetsController(it.window, it.window.decorView) }
        assertFalse("light icons on the dark scheme", bars.isAppearanceLightStatusBars)
        assertFalse(bars.isAppearanceLightNavigationBars)
        follow = false
        bars.isAppearanceLightStatusBars = true
        waitForIdle()
        assertTrue("the app's own setting is left alone", bars.isAppearanceLightStatusBars)
    }
}

/** The activity a view's context is, or wraps. */
private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

private const val ROBOLECTRIC_SDK = 34
