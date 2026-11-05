package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** What a screen reader hears of an icon, and the one colour an icon is drawn in. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class IconTest {
    @Test
    fun an_icon_with_a_description_is_read_out() = runComposeUiTest {
        setContent {
            TestTheme { PantrixIcon(PantrixIcons.Warning, contentDescription = "Warning", tagKey = "warning") }
        }
        onNodeWithTag("Icon_warning")
            .assertContentDescriptionEquals("Warning")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
    }

    @Test
    fun an_icon_without_one_is_hidden_from_screen_readers() = runComposeUiTest {
        setContent { TestTheme { PantrixIcon(PantrixIcons.Check, contentDescription = null, tagKey = "check") } }
        onNodeWithTag("Icon_check").assert(hiddenFromScreenReaders)
    }

    @Test
    fun an_icon_is_tagged_only_when_it_is_given_a_key() = runComposeUiTest {
        setContent { TestTheme { PantrixIcon(PantrixIcons.Check, contentDescription = "Done") } }
        onNodeWithContentDescription("Done").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.TestTag))
    }

    @Test
    fun a_bitmap_and_a_painter_are_icons_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixIcon(bitmap = ImageBitmap(8, 8), contentDescription = "Bitmap", tagKey = "bitmap")
                    PantrixIcon(
                        painter = ColorPainter(Color.Black),
                        contentDescription = "Painter",
                        size = 16.dp,
                        tagKey = "painter"
                    )
                }
            }
        }
        onNodeWithTag("Icon_bitmap").assertContentDescriptionEquals("Bitmap").assertWidthIsEqualTo(24.dp)
        onNodeWithTag("Icon_painter")
            .assertContentDescriptionEquals("Painter")
            .assertWidthIsEqualTo(16.dp)
            .assertHeightIsEqualTo(16.dp)
    }

    @Test
    fun a_tint_wins_over_the_content_colour() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixContentColor(Color.Blue) {
                    Box(Modifier.testTag("icon")) {
                        PantrixIcon(painter = ColorPainter(Color.Black), contentDescription = null, tint = Color.Red)
                    }
                }
            }
        }
        val pixels = onNodeWithTag("icon").captureToImage().toPixelMap()
        assertClose(Color.Red, pixels[pixels.width / 2, pixels.height / 2], "the icon's middle")
    }
}
