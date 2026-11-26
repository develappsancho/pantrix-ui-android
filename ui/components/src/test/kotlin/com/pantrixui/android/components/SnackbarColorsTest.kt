package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.android.components.overlay.snackbar.SnackbarColors
import com.pantrixui.android.components.overlay.snackbar.SnackbarDuration
import com.pantrixui.android.components.overlay.snackbar.SnackbarTone
import com.pantrixui.android.components.overlay.snackbar.orToneOf
import com.pantrixui.android.foundation.token.color.PantrixColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A snackbar host's own colours. One that is set is drawn on every snackbar the host shows, whatever its tone, and one
 * that is left out stays the tone's. A tone still gives a snackbar its icon and the way it is announced.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SnackbarColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_tone_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: List<SnackbarColors>
        lateinit var changed: List<List<SnackbarColors>>
        setContent {
            TestTheme {
                val nothing: SnackbarColors? = null
                none = SnackbarTone.entries.map { tone -> nothing.orToneOf(tone) }
                changed = SnackbarTone.entries.map { tone ->
                    CHANGES.map { change -> change(SnackbarColors()).orToneOf(tone) }
                }
            }
        }
        val tones = SnackbarTone.entries.map { tone ->
            val role = roleOf(tone)
            SnackbarColors(container = role.color, content = role.onColor)
        }
        assertEquals(tones, none)
        assertEquals(tones.map { tone -> CHANGES.map { change -> change(tone) } }, changed)
    }

    /**
     * A fill that is one of the theme's own colours brings the colour the theme pairs with it, as a surface's does: a
     * caller that fills with a role's colour and says no more means the role's content with it.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_content_paired_with_it() = runComposeUiTest {
        lateinit var paired: SnackbarColors
        setContent {
            TestTheme { paired = SnackbarColors(container = LIGHT_THEME.info.container).orToneOf(SnackbarTone.Danger) }
        }
        assertEquals(LIGHT_THEME.info.onContainer, paired.content)
    }

    @Test
    fun every_part_of_a_snackbar_is_drawn_in_the_host_s_colours() = runComposeUiTest {
        val snackbars = ShownIn(OWN)
        setContent { ColorPage { snackbars.Host() } }
        snackbars.show(SnackbarTone.Danger)
        waitForIdle()
        val snackbar = drawnAs(SNACKBAR)
        // Just inside the start edge, halfway down: the fill, clear of the rounded corners and the content.
        assertClose(OWN.container, snackbar[2, snackbar.height / 2], "the fill")
        assertEquals(listOf(OWN.content, OWN.content), listOf(inkOf(MESSAGE), inkOf(ACTION)))
        assertTrue(drawnAs("SnackbarClose_$KEY").shows(OWN.content), "the close button's cross")
        // Not the icon, the message, the action or the cross: nothing is left in the tone's colours.
        val tone = LIGHT_THEME.danger
        assertFalse(snackbar.shows(tone.color) || snackbar.shows(tone.onColor), "a part in the tone's colours")
        // What the tone says of the snackbar is the tone's still.
        onNodeWithTag(SNACKBAR)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive))
    }

    @Test
    fun a_host_with_a_fill_of_its_own_keeps_each_tone_s_content() = runComposeUiTest {
        val snackbars = ShownIn(SnackbarColors(container = OWN_PURPLE))
        setContent { ColorPage { snackbars.Host() } }
        snackbars.show(SnackbarTone.Success)
        waitForIdle()
        val snackbar = drawnAs(SNACKBAR)
        assertClose(OWN_PURPLE, snackbar[2, snackbar.height / 2], "the fill")
        assertEquals(LIGHT_THEME.success.onColor, inkOf(MESSAGE))
    }

    @Test
    fun a_host_without_colours_shows_each_snackbar_in_its_tone_s() = runComposeUiTest {
        val snackbars = ShownIn(colors = null)
        setContent { ColorPage { snackbars.Host() } }
        snackbars.show(SnackbarTone.Success)
        waitForIdle()
        val snackbar = drawnAs(SNACKBAR)
        assertClose(LIGHT_THEME.success.color, snackbar[2, snackbar.height / 2], "the fill")
        assertEquals(LIGHT_THEME.success.onColor, inkOf(MESSAGE))
    }
}

/** A snackbar host in [colors] over an empty screen, and a way to ask it for a snackbar from the test. */
private class ShownIn(private val colors: SnackbarColors?) {
    private val state = PantrixSnackbarState()
    private lateinit var scope: CoroutineScope

    @Composable
    fun Host() {
        scope = rememberCoroutineScope()
        Box(Modifier.fillMaxSize()) { PantrixSnackbarHost(state, colors = colors) }
    }

    /** A snackbar with every part one can have: an icon where [tone] has one, an action and a close button. */
    fun show(tone: SnackbarTone): Job = scope.launch {
        state.show(MESSAGE, ACTION, SnackbarDuration.UntilDismissed, tone = tone, tagKey = KEY)
    }
}

private fun roleOf(tone: SnackbarTone): PantrixColor = when (tone) {
    SnackbarTone.Info -> LIGHT_THEME.info
    SnackbarTone.Success -> LIGHT_THEME.success
    SnackbarTone.Warning -> LIGHT_THEME.warning
    SnackbarTone.Danger -> LIGHT_THEME.danger
    SnackbarTone.Primary -> LIGHT_THEME.primary
    SnackbarTone.Neutral -> LIGHT_THEME.neutral
}

private val OWN = SnackbarColors(container = OWN_PURPLE, content = OWN_AMBER)

private val CHANGES: List<(SnackbarColors) -> SnackbarColors> = listOf(
    { it.copy(container = OWN_PURPLE) },
    { it.copy(content = OWN_AMBER) }
)

private const val MESSAGE = "Saved"
private const val ACTION = "Undo"
private const val KEY = "saved"
private const val SNACKBAR = "Snackbar_$KEY"
