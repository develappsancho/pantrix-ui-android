package com.pantrixui.android.foundation.a11y

import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The conventions a theme goes by: Android's touch target, and a focus ring that thickens in high contrast. The ones
 * a theme gets by default follow the system's setting.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixPlatformTest {
    /** Material's 48dp, a ring of 2dp, and the ring shown only to a keyboard. */
    @Test
    fun a_screen_has_the_conventions_of_android() {
        val platform = PantrixPlatform.of()
        assertEquals(48.dp, platform.minTouchTarget)
        assertEquals(2.dp, platform.focusRingWidth)
        assertEquals(true, platform.showFocusRingOnlyForKeyboard)
        assertEquals(PantrixPlatform(), platform)
    }

    /** High contrast thickens the ring and leaves the touch target as it is. */
    @Test
    fun the_focus_ring_thickens_in_high_contrast() {
        val platform = PantrixPlatform.of(highContrast = true)
        assertEquals(3.dp, platform.focusRingWidth)
        assertEquals(48.dp, platform.minTouchTarget)
    }

    /** A ring is drawn past a gap as wide as itself: it reaches twice its width past its element. */
    @Test
    fun a_focus_ring_reaches_its_gap_and_itself_past_its_element() {
        assertEquals(4.dp, PantrixPlatform.of().focusRingReach)
        assertEquals(6.dp, PantrixPlatform.of(highContrast = true).focusRingReach)
    }

    /** Spacious enlarges the touch target, and Compact never shrinks it below the guideline's. */
    @Test
    fun the_density_scales_the_touch_target_up_and_never_down() {
        val platform = PantrixPlatform.of()
        assertEquals(48.dp * PantrixDensity.Spacious.scale, platform.scaled(PantrixDensity.Spacious).minTouchTarget)
        assertEquals(48.dp, platform.scaled(PantrixDensity.Compact).minTouchTarget)
        assertEquals(platform, platform.scaled(PantrixDensity.Comfortable))
    }

    /** The conventions remembered with nothing given are the system's: a ring of 3dp while high contrast is on. */
    @Test
    fun the_remembered_conventions_follow_the_high_contrast_setting() = runComposeUiTest {
        val resolver = RuntimeEnvironment.getApplication().contentResolver
        Settings.Secure.putInt(resolver, HIGH_CONTRAST, 1)
        var platform: PantrixPlatform? = null
        setContent { platform = rememberPantrixPlatform() }
        assertEquals(PantrixPlatform.of(highContrast = true), platform)
    }

    @Test
    fun the_remembered_conventions_are_the_plain_ones_while_high_contrast_is_off() = runComposeUiTest {
        val resolver = RuntimeEnvironment.getApplication().contentResolver
        Settings.Secure.putInt(resolver, HIGH_CONTRAST, 0)
        var platform: PantrixPlatform? = null
        setContent { platform = rememberPantrixPlatform() }
        assertEquals(PantrixPlatform.of(), platform)
    }

    /**
     * The touch target is two things that must agree: the room a component reserves, and how far around what it
     * draws a finger is taken to have hit it. The theme gives both from its conventions.
     */
    @Test
    fun a_theme_reserves_and_hits_by_its_touch_target() = runComposeUiTest {
        var target by mutableStateOf(48.dp)
        var hitBy: DpSize? = null
        var clicks = 0
        setContent {
            PantrixTheme(platform = PantrixPlatform(minTouchTarget = target)) {
                hitBy = LocalViewConfiguration.current.minimumTouchTargetSize
                Box(Modifier.testTag("room").minTouchTarget(PantrixTheme.platform.minTouchTarget)) {
                    Box(Modifier.testTag("button").size(VISIBLE).clickable { clicks++ })
                }
            }
        }
        onNodeWithTag("room").assertWidthIsEqualTo(48.dp).assertHeightIsEqualTo(48.dp)
        assertEquals(DpSize(48.dp, 48.dp), hitBy)
        // A finger that lands beside the button, within the touch target, has pressed it.
        onNodeWithTag("button").performTouchInput { click(Offset(center.x, -BESIDE.toPx())) }
        assertEquals(1, clicks)

        // Given a smaller target, the room shrinks, and the same spot is outside it.
        target = 32.dp
        waitForIdle()
        onNodeWithTag("room").assertWidthIsEqualTo(32.dp).assertHeightIsEqualTo(32.dp)
        assertEquals(DpSize(32.dp, 32.dp), hitBy)
        onNodeWithTag("button").performTouchInput { click(Offset(center.x, -BESIDE.toPx())) }
        assertEquals(1, clicks)
    }
}

/** The secure setting behind Android's "high contrast text". */
private const val HIGH_CONTRAST = "high_text_contrast_enabled"

/** What the button draws: smaller than the touch target, as a checkbox is. */
private val VISIBLE: Dp = 20.dp

/**
 * How far above the button the finger lands: 10dp, which is inside a 48dp touch target around a 20dp button (14dp to
 * each side) and outside a 32dp one (6dp to each side).
 */
private val BESIDE: Dp = 10.dp
