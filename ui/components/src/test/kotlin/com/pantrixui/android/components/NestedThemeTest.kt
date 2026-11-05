package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.avatar.AvatarStyle
import com.pantrixui.android.components.elements.badge.BadgeStyle
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.style.PantrixStyles
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A dark part of a light screen is a theme inside the screen's own. What the app told its theme still holds for the
 * components in that part: the platform and its touch target, the language, where a press is reported, and the styles
 * in effect.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NestedThemeTest {
    /**
     * A kiosk's app tells its theme that a finger needs more room than a phone gives it, speaks Turkish and reports
     * its presses. A dark panel in it is one line, and its controls still take the kiosk's room, in Turkish, and are
     * reported.
     */
    @Test
    fun the_controls_in_a_dark_part_keep_what_the_app_told_its_theme() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var colors: PantrixColors? = null
        var strings: PantrixStrings? = null
        setContent {
            PantrixTheme(
                darkTheme = false,
                motion = PantrixMotion(reduceMotion = true),
                platform = PantrixPlatform(minTouchTarget = KIOSK),
                locale = PantrixLocale.Turkish,
                analytics = analytics
            ) {
                PantrixTheme(darkTheme = true) {
                    colors = PantrixTheme.colors
                    strings = PantrixTheme.strings
                    Column {
                        Box(Modifier.testTag("room")) {
                            PantrixCheckbox(checked = false, onCheckedChange = {}, contentDescription = "Abone ol")
                        }
                        PantrixButton(text = "Kaydet", onClick = {}, tagKey = "save")
                    }
                }
            }
        }
        assertEquals(PantrixColors.Dark, colors)
        assertEquals(PantrixStrings.Turkish, strings)
        // The kiosk's 56dp, and not the 48dp of a phone.
        val room = onNodeWithTag("room", useUnmergedTree = true).getBoundsInRoot()
        assertEquals(DpSize(KIOSK, KIOSK), DpSize(room.width, room.height))
        onNodeWithTag("Button_save").performClick()
        assertEquals(listOf("Button"), analytics.events.map { it.component })
    }

    /**
     * The styles in effect where the inner theme stands are the outer theme's and those of every provider between the
     * two: the theme inside keeps them all, and adds its own where it is given some.
     */
    @Test
    fun a_theme_inside_another_keeps_the_styles_in_effect_around_it() = runComposeUiTest {
        val ofTheApp = pantrixStyles(AvatarStyle.override(AvatarStyle(size = 56.dp)))
        val ofTheScreen = pantrixStyles(BadgeStyle.override(BadgeStyle(height = 22.dp)))
        var kept: PantrixStyles? = null
        var keptByAPreset: PantrixStyles? = null
        var given: PantrixStyles? = null
        setContent {
            PantrixTheme(styles = ofTheApp) {
                ProvidePantrixStyles(ofTheScreen) {
                    PantrixTheme(darkTheme = true) { kept = PantrixTheme.styles }
                    PantrixTheme(preset = PlainPreset) { keptByAPreset = PantrixTheme.styles }
                    PantrixTheme(styles = PantrixStyles.None) { given = PantrixTheme.styles }
                }
            }
        }
        assertEquals(ofTheApp + ofTheScreen, kept)
        assertEquals(ofTheApp + ofTheScreen, keptByAPreset, "the form built on a preset")
        assertEquals(PantrixStyles.None, given)
    }
}

/** The touch target of a finger. */
private val KIOSK = 56.dp

/** A preset that says nothing of its own beyond what every preset must. */
private object PlainPreset : DesignPreset {
    override val name: String = "Plain"

    override fun colors(dark: Boolean): PantrixColors = if (dark) PantrixColors.Dark else PantrixColors.Light

    @Composable
    override fun typography(): PantrixTypography = buildPantrixTypography()

    @Composable
    override fun shapes(): PantrixShapes = PantrixShapes()
}
