package com.pantrixui.android.foundation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.rememberPantrixColors
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * `PantrixTheme` comes in two forms: one built on a preset, and Pantrix's own look. A call that names a preset is the
 * first; every other call is the second, which follows the system unless it is told whether it is dark. The preset has
 * no default, so no call fits both.
 *
 * Told nothing, it is light or dark as the system is: the tests set the system's night mode and hold both.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixThemeTest {
    /** The preset's own colours, dark when the system is. */
    @Test
    fun a_theme_built_on_a_preset_follows_the_system() = runComposeUiTest {
        var system: PantrixColors? = null
        var provided: PantrixColors? = null
        setContent {
            system = TestPreset.colors(dark = isSystemInDarkTheme())
            PantrixTheme(preset = TestPreset) { provided = PantrixTheme.colors }
        }
        assertEquals(system, provided)
    }

    /** Nothing asked for: Pantrix's own colours, dark when the system is. */
    @Test
    fun a_theme_given_nothing_follows_the_system() = runComposeUiTest {
        var system: PantrixColors? = null
        var provided: PantrixColors? = null
        setContent {
            system = rememberPantrixColors(darkTheme = isSystemInDarkTheme())
            PantrixTheme { provided = PantrixTheme.colors }
        }
        assertEquals(system, provided)
    }

    @Test
    @Config(qualifiers = NIGHT)
    fun a_theme_given_nothing_is_dark_while_the_system_is() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme { provided = PantrixTheme.colors }
        }
        assertEquals(PantrixColors.Dark, provided)
    }

    @Test
    @Config(qualifiers = DAY)
    fun a_theme_given_nothing_is_light_while_the_system_is() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme { provided = PantrixTheme.colors }
        }
        assertEquals(PantrixColors.Light, provided)
    }

    /** A call that names neither a preset nor `darkTheme` is still the theme's own form. */
    @Test
    fun a_theme_given_only_colours_uses_them() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme(colors = PantrixColors.Dark) { provided = PantrixTheme.colors }
        }
        assertEquals(PantrixColors.Dark, provided)
    }

    /** Colours given by name win over the ones `darkTheme` would pick. */
    @Test
    fun a_theme_given_colours_uses_them() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme(darkTheme = false, colors = PantrixColors.Dark) { provided = PantrixTheme.colors }
        }
        assertEquals(PantrixColors.Dark, provided)
    }

    @Test
    fun a_theme_told_it_is_dark_is_dark() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme(darkTheme = true) { provided = PantrixTheme.colors }
        }
        assertEquals(PantrixColors.Dark, provided)
    }

    /** Told whether it is dark, the theme does not ask the system. */
    @Test
    @Config(qualifiers = NIGHT)
    fun a_theme_told_it_is_light_is_light_while_the_system_is_dark() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme(darkTheme = false) { provided = PantrixTheme.colors }
        }
        assertEquals(PantrixColors.Light, provided)
    }

    /**
     * A theme inside another is as dark as the one around it, and not as the system is: light in a light theme while
     * the system is dark. The theme's nested tests hold the other half, on a system that is light.
     */
    @Test
    @Config(qualifiers = NIGHT)
    fun a_theme_inside_a_light_one_is_light_while_the_system_is_dark() = runComposeUiTest {
        var provided: PantrixColors? = null
        setContent {
            PantrixTheme(darkTheme = false) {
                PantrixTheme { provided = PantrixTheme.colors }
            }
        }
        assertEquals(PantrixColors.Light, provided)
    }

    /** A theme given no conventions has Android's: its touch target of 48dp, and a ring of 2dp. */
    @Test
    @Config(qualifiers = DAY)
    fun a_theme_given_nothing_has_the_conventions_of_android() = runComposeUiTest {
        var platform: PantrixPlatform? = null
        setContent {
            PantrixTheme { platform = PantrixTheme.platform }
        }
        assertEquals(48.dp, platform?.minTouchTarget)
        assertEquals(2.dp, platform?.focusRingWidth)
        assertEquals(true, platform?.showFocusRingOnlyForKeyboard)
    }

    /**
     * The test tags are shown to UI automation once, by the outermost theme that asks for them: a theme inside it adds
     * no root of its own.
     */
    @Test
    @Config(qualifiers = DAY)
    fun the_tags_are_shown_to_automation_once_by_the_outermost_theme() = runComposeUiTest {
        setContent {
            PantrixTheme {
                PantrixTheme(darkTheme = true) { Box(Modifier.size(10.dp)) }
            }
        }
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(1)
    }

    /** In a theme that shows none, the one that asks for them is the outermost that does, and has the root. */
    @Test
    @Config(qualifiers = DAY)
    fun a_theme_that_shows_its_tags_inside_one_that_shows_none_has_the_root() = runComposeUiTest {
        var asks by mutableStateOf(false)
        setContent {
            PantrixTheme(testTagPolicy = TestTagPolicy.Off) {
                if (asks) {
                    PantrixTheme(testTagPolicy = TestTagPolicy.Stable) { Box(Modifier.size(10.dp)) }
                } else {
                    // Told nothing, it keeps the outer theme's word, and shows none either.
                    PantrixTheme { Box(Modifier.size(10.dp)) }
                }
            }
        }
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(0)

        asks = true
        waitForIdle()
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(1)
    }

    /** A preset of the test's own, whose colours differ from the default sets, so the theme can be seen to use them. */
    private object TestPreset : DesignPreset {
        override val name: String = "Test"

        override fun colors(dark: Boolean): PantrixColors = if (dark) {
            PantrixColors.Dark.copy(scrim = Color.Red)
        } else {
            PantrixColors.Light.copy(scrim = Color.Blue)
        }

        @Composable
        override fun typography(): PantrixTypography = buildPantrixTypography()

        @Composable
        override fun shapes(): PantrixShapes = PantrixShapes()
    }
}

/** A node that shows the test tags under it to UI automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

/** A phone's window with the system's night mode on and off. */
private const val NIGHT = "w400dp-h800dp-night-mdpi"
private const val DAY = "w400dp-h800dp-notnight-mdpi"
