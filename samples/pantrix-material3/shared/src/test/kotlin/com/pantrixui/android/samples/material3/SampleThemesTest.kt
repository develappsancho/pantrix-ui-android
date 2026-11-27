package com.pantrixui.android.samples.material3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The sample's two themes are one: written as a Material app, Pantrix takes the brand's scheme; written as a Pantrix
 * app, Material takes Pantrix's colours; and the screen's control switches between the two.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SampleThemesTest {
    @Test
    fun written_as_a_material_app_pantrix_takes_the_brand_s_scheme() = runComposeUiTest {
        lateinit var pantrix: PantrixColors
        lateinit var material: ColorScheme
        setContent {
            SampleThemes(source = ThemeSource.Material, dark = false) {
                pantrix = PantrixTheme.colors
                material = MaterialTheme.colorScheme
            }
        }
        waitForIdle()
        assertEquals(BRAND_LIGHT.primary, material.primary)
        assertEquals(BRAND_LIGHT.primary, pantrix.primary.color)
        assertEquals(BRAND_LIGHT.surfaceContainerLow, pantrix.surface)
    }

    @Test
    fun written_as_a_pantrix_app_material_takes_pantrix_s_colours() = runComposeUiTest {
        lateinit var pantrix: PantrixColors
        lateinit var material: ColorScheme
        setContent {
            SampleThemes(source = ThemeSource.Pantrix, dark = true) {
                pantrix = PantrixTheme.colors
                material = MaterialTheme.colorScheme
            }
        }
        waitForIdle()
        assertEquals(PantrixColors.Dark, pantrix)
        assertEquals(PantrixColors.Dark.primary.color, material.primary)
        assertEquals(PantrixColors.Dark.surface, material.surfaceContainerLow)
    }

    /** Both forms are on the screen, and the theme's control turns the app from a Material one into a Pantrix one. */
    @Test
    fun the_screen_shows_both_forms_and_switches_the_theme_it_is_written_in() = runComposeUiTest {
        lateinit var pantrix: PantrixColors
        setContent {
            var source by remember { mutableStateOf(ThemeSource.Material) }
            SampleThemes(source = source, dark = false) {
                pantrix = PantrixTheme.colors
                SampleScreen(source = source, onSourceChange = { source = it }, dark = false, onDarkChange = {})
            }
        }
        onNodeWithText("A Pantrix text on Material's container").assertExists()
        onNodeWithText("A Material text on Pantrix's fill").assertExists()
        assertEquals(BRAND_LIGHT.primary, pantrix.primary.color)
        onNodeWithText("Pantrix theme").performClick()
        waitForIdle()
        assertEquals(PantrixColors.Light, pantrix)
    }

    /**
     * A theme change moves the screen into the other theme: what the forms hold stays. Each press scrolls to what it
     * presses first: on a phone the forms are one under the other, and the Pantrix one starts below the screen.
     */
    @Test
    fun the_forms_keep_their_values_when_the_theme_changes() = runComposeUiTest {
        setContent {
            var source by remember { mutableStateOf(ThemeSource.Material) }
            SampleThemes(source = source, dark = false) {
                SampleScreen(source = source, onSourceChange = { source = it }, dark = false, onDarkChange = {})
            }
        }
        val agree = hasText("I agree") and isToggleable()
        onNode(agree).performScrollTo().performClick().assertIsOn()
        onNodeWithText("Pantrix theme").performScrollTo().performClick()
        onNode(agree).assertIsOn()
        onNodeWithText("Material theme").performScrollTo().performClick()
        onNode(agree).assertIsOn()
    }
}
