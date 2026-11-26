package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.foundation.primitives.PantrixPressIndication
import com.pantrixui.android.foundation.primitives.pantrixPressIndication
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertNotEquals

/**
 * The colour a component draws in comes from where it sits: the content colour a button or a surface provides, and the
 * component's own default where nothing does. Each is checked in what the component paints.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ContentColorTest {
    @Test
    fun an_icon_without_a_tint_is_drawn_in_the_content_colour() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                ProvidePantrixContentColor(Color.Red) {
                    Box(Modifier.testTag("icon")) { PantrixIcon(imageVector = SQUARE, contentDescription = null) }
                }
            }
        }
        val pixels = onNodeWithTag("icon").captureToImage().toPixelMap()
        assertClose(Color.Red, pixels[pixels.width / 2, pixels.height / 2], "the icon's middle")
    }

    /**
     * The theme's own grounds give what they hold no colour, so an icon on a surface and in a card is drawn as one on
     * the page is: in the colour of what marks a surface, which [TOLD_APART] tells from the text's.
     */
    @Test
    fun an_icon_on_a_surface_and_in_a_card_is_drawn_in_its_own_default() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    Box(Modifier.testTag("page")) { PantrixIcon(SQUARE, contentDescription = null) }
                    PantrixSurface {
                        Box(Modifier.testTag("surface")) { PantrixIcon(SQUARE, contentDescription = null) }
                    }
                    PantrixCard {
                        Box(Modifier.testTag("card")) { PantrixIcon(SQUARE, contentDescription = null) }
                    }
                }
            }
        }
        listOf("page", "surface", "card").forEach { tag ->
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            assertClose(TOLD_APART.onSurface, pixels[pixels.width / 2, pixels.height / 2], "the icon on the $tag")
        }
    }

    /** Nothing provides a content colour here, so the spinner's own default applies: the brand's colour. */
    @Test
    fun a_spinner_on_its_own_is_drawn_in_primary() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            PantrixTheme(darkTheme = false) {
                Box(Modifier.testTag("spinner")) { PantrixSpinner(size = 90.dp, contentDescription = null) }
            }
        }
        advanceTimeByFrame()
        assertClose(PantrixColors.Light.primary.color, arcBottomOf("spinner"), "the arc's bottom")
    }

    /** A surface is one of the theme's grounds and gives none either: a spinner on it is the brand's as on the page. */
    @Test
    fun a_spinner_on_a_surface_is_drawn_in_primary_too() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface {
                    Box(Modifier.testTag("spinner")) { PantrixSpinner(size = 90.dp, contentDescription = null) }
                }
            }
        }
        advanceTimeByFrame()
        assertClose(TOLD_APART.primary.color, arcBottomOf("spinner"), "the arc's bottom")
    }

    @Test
    fun the_press_colour_follows_the_theme() = runComposeUiTest {
        var dark by mutableStateOf(false)
        var indication: PantrixPressIndication? = null
        setContent {
            PantrixTheme(darkTheme = dark) { indication = pantrixPressIndication() }
        }
        val light = indication
        dark = true
        waitForIdle()
        assertNotEquals(light, indication, "the press colour stayed the light theme's")
    }

    /**
     * The colour at the bottom of the arc of the spinner in [tag]. At its first frame the arc starts near three
     * o'clock and sweeps clockwise past six: the bottom middle is on it, half a stroke in from the edge. The stroke
     * is a ninth of the spinner.
     */
    private fun ComposeUiTest.arcBottomOf(tag: String): Color {
        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
        val stroke = pixels.width / STROKE_RATIO
        return pixels[pixels.width / 2, pixels.height - 1 - stroke / 2]
    }

    private companion object {
        const val STROKE_RATIO = 9

        /** A plain black square: whatever colour it is drawn in is the colour the icon was given. */
        val SQUARE: ImageVector = ImageVector.Builder(
            name = "Square",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(0f, 0f)
            lineTo(24f, 0f)
            lineTo(24f, 24f)
            lineTo(0f, 24f)
            close()
        }.build()
    }
}
