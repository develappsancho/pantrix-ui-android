package com.pantrixui.android.material3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.rememberPantrixTypography
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The two themes as an app writes them: a Pantrix theme inside a Material one takes its colours, type and shapes, a
 * Material theme inside a Pantrix one takes Pantrix's, and the text of either reads where the other has drawn a fill.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MaterialThemesTest {
    @Test
    fun inside_a_material_theme_pantrix_takes_its_colours_its_type_and_its_shapes() = runComposeUiTest {
        val scheme = darkColorScheme(primary = Color(0xFFB39DDB))
        lateinit var material: Typography
        lateinit var materialShapes: Shapes
        lateinit var own: PantrixTypography
        lateinit var colors: PantrixColors
        lateinit var typography: PantrixTypography
        lateinit var shapes: PantrixShapes
        setContent {
            MaterialTheme(colorScheme = scheme) {
                material = MaterialTheme.typography
                materialShapes = MaterialTheme.shapes
                PantrixThemeFromMaterial {
                    own = rememberPantrixTypography()
                    colors = PantrixTheme.colors
                    typography = PantrixTheme.typography
                    shapes = PantrixTheme.shapes
                }
            }
        }
        waitForIdle()
        assertEquals(scheme.toPantrixColors(), colors)
        assertEquals(PantrixColors.Dark.success, colors.success)
        assertEquals(material.toPantrixTypography(own), typography)
        assertEquals(materialShapes.toPantrixShapes(), shapes)
    }

    @Test
    fun inside_a_pantrix_theme_material_takes_its_colours_its_type_and_its_shapes() = runComposeUiTest {
        lateinit var pantrixTypography: PantrixTypography
        lateinit var pantrixShapes: PantrixShapes
        lateinit var scheme: ColorScheme
        lateinit var typography: Typography
        lateinit var shapes: Shapes
        setContent {
            PantrixTheme(darkTheme = true) {
                pantrixTypography = PantrixTheme.typography
                pantrixShapes = PantrixTheme.shapes
                MaterialThemeFromPantrix {
                    scheme = MaterialTheme.colorScheme
                    typography = MaterialTheme.typography
                    shapes = MaterialTheme.shapes
                }
            }
        }
        waitForIdle()
        assertEquals(PantrixColors.Dark.toColorScheme().toString(), scheme.toString())
        assertEquals(pantrixTypography.toMaterialTypography(), typography)
        assertEquals(pantrixShapes.toMaterialShapes(), shapes)
    }

    /** A Material text in a dark Pantrix theme takes the theme's text colour and style, not Material's black. */
    @Test
    fun a_material_text_in_a_pantrix_theme_is_drawn_as_a_pantrix_text() = runComposeUiTest {
        var color = Color.Unspecified
        lateinit var style: TextStyle
        lateinit var pantrixStyle: TextStyle
        setContent {
            PantrixTheme(darkTheme = true) {
                pantrixStyle = LocalPantrixTextStyle.current
                MaterialThemeFromPantrix {
                    color = LocalContentColor.current
                    style = LocalTextStyle.current
                }
            }
        }
        waitForIdle()
        assertEquals(PantrixColors.Dark.textPrimary, color)
        assertEquals(pantrixStyle, style)
    }

    /**
     * At a dark Material theme's root, where no Material surface has given a colour, Pantrix's text keeps its own
     * colour, the scheme's text colour, and not Material's default black; it takes Material's text style.
     */
    @Test
    fun pantrix_s_text_at_a_material_theme_s_root_keeps_its_own_colour() = runComposeUiTest {
        var color = Color.Black
        lateinit var style: TextStyle
        lateinit var materialStyle: TextStyle
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                materialStyle = LocalTextStyle.current
                PantrixThemeFromMaterial {
                    color = LocalPantrixContentColor.current
                    style = LocalPantrixTextStyle.current
                }
            }
        }
        waitForIdle()
        assertEquals(Color.Unspecified, color)
        assertEquals(materialStyle, style)
    }

    /** Pantrix's content in a Material surface takes the colour Material's content takes there. */
    @Test
    fun pantrix_s_content_in_a_material_surface_takes_the_surface_s_content_colour() = runComposeUiTest {
        val scheme = lightColorScheme()
        var color = Color.Unspecified
        lateinit var style: TextStyle
        lateinit var materialStyle: TextStyle
        setContent {
            MaterialTheme(colorScheme = scheme) {
                PantrixThemeFromMaterial {
                    Surface(color = scheme.primaryContainer) {
                        materialStyle = LocalTextStyle.current
                        PantrixContentFromMaterial {
                            color = LocalPantrixContentColor.current
                            style = LocalPantrixTextStyle.current
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(scheme.onPrimaryContainer, color)
        assertEquals(materialStyle, style)
    }

    /** Material's content on a Pantrix fill takes the colour Pantrix's content takes there. */
    @Test
    fun material_s_content_on_a_pantrix_fill_takes_the_fill_s_content_colour() = runComposeUiTest {
        var color = Color.Unspecified
        setContent {
            PantrixTheme(darkTheme = false) {
                MaterialThemeFromPantrix {
                    ProvidePantrixContentColor(PantrixColors.Light.primary.onColor) {
                        MaterialContentFromPantrix { color = LocalContentColor.current }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(PantrixColors.Light.primary.onColor, color)
    }

    /** Pantrix's own scale, in its own face, there and back through Material is the same scale. */
    @Test
    fun pantrix_s_own_scale_there_and_back_is_the_same_scale() = runComposeUiTest {
        lateinit var own: PantrixTypography
        setContent { own = rememberPantrixTypography() }
        waitForIdle()
        assertEquals(own, own.toMaterialTypography().toPantrixTypography(base = own))
    }
}
