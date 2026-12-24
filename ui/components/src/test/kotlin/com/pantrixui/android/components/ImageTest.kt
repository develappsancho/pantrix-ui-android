package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What a screen reader hears of a picture, and the colours it keeps: its own, unlike an icon's. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ImageTest {
    @Test
    fun a_picture_with_a_description_is_read_out() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixImage(
                    painter = ColorPainter(Color.Red),
                    contentDescription = "A red square",
                    modifier = Modifier.size(40.dp),
                    tagKey = "square"
                )
            }
        }
        onNodeWithTag("Image_square")
            .assertContentDescriptionEquals("A red square")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
    }

    @Test
    fun a_decorative_picture_is_hidden_from_screen_readers() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixImage(painter = ColorPainter(Color.Red), modifier = Modifier.size(40.dp), tagKey = "pattern")
            }
        }
        onNodeWithTag("Image_pattern").assert(hiddenFromScreenReaders)
    }

    /** The caller's modifier stands around the picture's own, as every component's: its padding is outside the tag. */
    @Test
    fun the_caller_s_modifier_is_outside_the_picture() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixImage(
                    imageVector = PantrixIcons.Inbox,
                    modifier = Modifier.padding(10.dp).size(20.dp),
                    contentDescription = "Inbox",
                    tagKey = "inbox"
                )
            }
        }
        onNodeWithTag("Image_inbox").assertWidthIsEqualTo(20.dp).assertLeftPositionInRootIsEqualTo(10.dp)
    }

    @Test
    fun a_vector_and_a_bitmap_are_pictures_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixImage(imageVector = PantrixIcons.Star, contentDescription = "Star", tagKey = "star")
                    PantrixImage(
                        bitmap = ImageBitmap(8, 8),
                        contentDescription = "Pixels",
                        modifier = Modifier.size(32.dp),
                        tagKey = "pixels"
                    )
                }
            }
        }
        onNodeWithTag("Image_star").assertContentDescriptionEquals("Star").assertWidthIsEqualTo(24.dp)
        onNodeWithTag("Image_pixels").assertContentDescriptionEquals("Pixels").assertWidthIsEqualTo(32.dp)
    }

    @Test
    fun a_picture_keeps_its_own_colours_where_an_icon_would_not() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixContentColor(Color.Blue) {
                    Box(Modifier.testTag("image")) {
                        PantrixImage(painter = ColorPainter(Color.Red), modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        val pixels = onNodeWithTag("image").captureToImage().toPixelMap()
        assertClose(Color.Red, pixels[pixels.width / 2, pixels.height / 2], "the picture's middle")
    }

    @Test
    fun a_colour_filter_changes_its_colours() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.testTag("image")) {
                    PantrixImage(
                        painter = ColorPainter(Color.Red),
                        modifier = Modifier.size(20.dp),
                        colorFilter = ColorFilter.tint(Color.Green)
                    )
                }
            }
        }
        val pixels = onNodeWithTag("image").captureToImage().toPixelMap()
        assertClose(Color.Green, pixels[pixels.width / 2, pixels.height / 2], "the picture's middle")
    }

    /**
     * The quality a picture is scaled in can change while the picture stays the same one: a photograph that is
     * sharpened when a zoom stops. Its painter is made again for it; kept, it would go on drawing in the old quality.
     */
    @Test
    fun a_bitmap_given_another_quality_is_drawn_in_it() = runComposeUiTest {
        val checker = checkerOfTwoByTwo()
        var quality by mutableStateOf(FilterQuality.None)
        setContent {
            TestTheme {
                Box(Modifier.testTag("image")) {
                    PantrixImage(
                        bitmap = checker,
                        modifier = Modifier.size(40.dp),
                        contentScale = ContentScale.FillBounds,
                        filterQuality = quality
                    )
                }
            }
        }
        // Scaled with no filter, each of the four pixels is a block of one colour.
        assertEquals(2, coloursOf("image").size)

        quality = FilterQuality.High
        waitForIdle()
        // Filtered, the blocks run into one another: there are colours between black and white.
        assertTrue(coloursOf("image").size > 2, "the picture is still drawn with no filter")
    }

    private fun ComposeUiTest.coloursOf(tag: String): Set<Color> {
        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
        return buildSet {
            for (x in 0 until pixels.width) {
                for (y in 0 until pixels.height) add(pixels[x, y])
            }
        }
    }

    /** Black, white, white, black: two pixels by two. */
    private fun checkerOfTwoByTwo(): ImageBitmap {
        val bitmap = ImageBitmap(2, 2)
        val canvas = Canvas(bitmap)
        canvas.drawRect(Rect(0f, 0f, 2f, 2f), Paint().apply { color = Color.White })
        canvas.drawRect(Rect(0f, 0f, 1f, 1f), Paint().apply { color = Color.Black })
        canvas.drawRect(Rect(1f, 1f, 2f, 2f), Paint().apply { color = Color.Black })
        return bitmap
    }
}
