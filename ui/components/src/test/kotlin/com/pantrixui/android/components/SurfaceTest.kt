package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A surface filled with a role's colour lends what it holds the colour that reads on it, unless it is given one. On
 * the theme's own surface it lends none, and a text is drawn in its own colour. It holds its content inside its shape
 * and its border.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SurfaceTest {
    @Test
    fun text_on_a_surface_takes_the_colour_that_reads_on_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column {
                    PantrixSurface(color = colors.primary.container) { PantrixText(text = "Tinted") }
                    PantrixSurface(color = colors.danger.color) { PantrixText(text = "Filled") }
                    PantrixSurface { PantrixText(text = "Plain") }
                }
            }
        }
        assertEquals(colors.primary.onContainer, onNodeWithText("Tinted").textLayout().layoutInput.style.color)
        assertEquals(colors.danger.onColor, onNodeWithText("Filled").textLayout().layoutInput.style.color)
        // The theme's own surface is a ground: a text on it is the primary text colour. `TextColorTest` tells that
        // colour from `onSurface`, which the built-in themes give the same.
        assertEquals(colors.textPrimary, onNodeWithText("Plain").textLayout().layoutInput.style.color)
    }

    /**
     * The dark theme fills a disabled control with the neutral container's colour. A surface filled with the neutral
     * container is not disabled, and what it holds is drawn to be read.
     */
    @Test
    fun text_on_a_neutral_surface_is_the_neutral_role_s_in_the_dark_theme_too() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(dark = true) {
                colors = PantrixTheme.colors
                PantrixSurface(color = colors.neutral.container) { PantrixText(text = "Neutral") }
            }
        }
        assertEquals(colors.neutral.onContainer, onNodeWithText("Neutral").textLayout().layoutInput.style.color)
    }

    @Test
    fun a_content_colour_given_to_the_surface_wins() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSurface(color = PantrixTheme.colors.primary.container, contentColor = Color.Red) {
                    PantrixText(text = "Red")
                }
            }
        }
        assertEquals(Color.Red, onNodeWithText("Red").textLayout().layoutInput.style.color)
    }

    /** Nothing says what reads on such a colour: the surface gives none, and a content colour is the caller's. */
    @Test
    fun on_a_colour_the_theme_does_not_know_a_text_keeps_its_own_colour() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                PantrixSurface(color = Color(0xFF123456)) { PantrixText(text = "Unknown") }
            }
        }
        assertEquals(colors.textPrimary, onNodeWithText("Unknown").textLayout().layoutInput.style.color)
    }

    /** [TOLD_APART] tells the surface's colour from the inverse text's, which the light theme gives the same. */
    @Test
    fun a_surface_given_no_colour_is_filled_with_the_theme_s_surface() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface(modifier = Modifier.size(40.dp).testTag("surface"), shape = RectangleShape) {}
            }
        }
        val pixels = onNodeWithTag("surface").captureToImage().toPixelMap()
        assertClose(TOLD_APART.surface, pixels[pixels.width / 2, pixels.height / 2], "the middle")
    }

    @Test
    fun a_surface_clips_what_it_holds_to_its_shape() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.background(Color.White).testTag("frame")) {
                    PantrixSurface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.White) {
                        Box(Modifier.fillMaxSize().background(Color.Red))
                    }
                }
            }
        }
        val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
        assertClose(Color.White, pixels[1, 1], "the corner outside the circle")
        assertClose(Color.Red, pixels[pixels.width / 2, pixels.height / 2], "the middle")
    }

    @Test
    fun a_border_runs_around_the_edge() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSurface(
                    modifier = Modifier.size(40.dp).testTag("surface"),
                    shape = RectangleShape,
                    color = Color.White,
                    border = Color.Red
                ) {}
            }
        }
        val pixels = onNodeWithTag("surface").captureToImage().toPixelMap()
        assertClose(Color.Red, pixels[0, pixels.height / 2], "the start edge")
        assertClose(Color.White, pixels[pixels.width / 2, pixels.height / 2], "the middle")
    }
}
