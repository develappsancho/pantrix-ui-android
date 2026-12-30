package com.pantrixui.android.foundation.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.adaptive.LocalPantrixLayouts
import com.pantrixui.android.foundation.adaptive.PantrixLayout
import com.pantrixui.android.foundation.adaptive.PantrixLayouts
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.PantrixHaptics
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.LocalPantrixColors
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.rememberPantrixColors
import com.pantrixui.android.foundation.token.density.LocalPantrixDensity
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.elevation.PantrixElevation
import com.pantrixui.android.foundation.token.iconsize.PantrixIconSizes
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.spacing.PantrixSpacing
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import com.pantrixui.android.foundation.token.typography.writtenIn
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * A theme inside another: a dark part of a light screen, a dense table on a roomy page. It takes from the theme around
 * it whatever it is not given, so that one line changes one thing. The conventions the app told its theme, the
 * language, where its events are reported and how its content is spaced are still the app's inside it.
 *
 * Every value the outer theme is given here is one no theme has by itself, so that a value kept is told from a value
 * that went back to its default.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NestedThemeTest {
    /** An app that lets its reader choose dark takes its preset's colours for the choice, not for the system. */
    @Test
    fun a_preset_s_colours_are_given_for_the_dark_asked_for() = runComposeUiTest {
        var dark: PantrixColors? = null
        var light: PantrixColors? = null
        setContent {
            dark = rememberPantrixColors(TestPreset, darkTheme = true)
            light = rememberPantrixColors(TestPreset, darkTheme = false)
        }
        waitForIdle()
        assertEquals(TestPreset.colors(dark = true), dark)
        assertEquals(TestPreset.colors(dark = false), light)
    }

    @Test
    fun a_theme_inside_another_keeps_everything_it_is_not_given() = runComposeUiTest {
        var outer: Seen? = null
        var inner: Seen? = null
        setContent {
            OuterTheme {
                outer = seen()
                PantrixTheme { inner = seen() }
            }
        }
        assertEquals(outer, inner)
        // And what the outer theme has is what it was given, and not what a theme has by itself.
        assertEquals(PantrixDensity.Spacious, inner?.density)
        assertEquals(BRAND, inner?.colors)
        assertEquals(OWN_STRINGS, inner?.strings)
        assertEquals(TestTagPolicy.Off, inner?.testTagPolicy)
        assertEquals(ICON_SIZES, inner?.iconSizes)
    }

    /** An icon is part of what a control says, as type is: a denser theme draws it at the size it was given. */
    @Test
    fun a_theme_s_density_leaves_its_icon_sizes_alone() = runComposeUiTest {
        var sizes: PantrixIconSizes? = null
        setContent {
            PantrixTheme(density = PantrixDensity.Compact, iconSizes = ICON_SIZES) { sizes = PantrixTheme.iconSizes }
        }
        waitForIdle()
        assertEquals(ICON_SIZES, sizes)
    }

    /**
     * The spacing, the layout measures and the touch target are handed on scaled by the density. A theme inside takes
     * them as they were given and scales them by the density it has, the outer one's here: once, and not a second
     * time on top of the outer theme's.
     */
    @Test
    fun what_the_density_scales_is_scaled_once_inside_another_theme() = runComposeUiTest {
        var inner: Seen? = null
        setContent {
            OuterTheme {
                PantrixTheme { inner = seen() }
            }
        }
        val scale = PantrixDensity.Spacious.scale
        assertEquals(SPACING.md * scale, inner?.spacing?.md)
        assertEquals(LAYOUTS.compact.margin * scale, inner?.layouts?.compact?.margin)
        assertEquals(PLATFORM.minTouchTarget * scale, inner?.platform?.minTouchTarget)
    }

    /** A dense table on a roomy page: the outer theme's spacing, at the density the table's theme is given. */
    @Test
    fun a_theme_given_a_density_scales_the_outer_theme_s_spacing_by_its_own() = runComposeUiTest {
        var inner: Seen? = null
        setContent {
            OuterTheme {
                PantrixTheme(density = PantrixDensity.Compact) { inner = seen() }
            }
        }
        val scale = PantrixDensity.Compact.scale
        assertEquals(PantrixDensity.Compact, inner?.density)
        assertEquals(SPACING.md * scale, inner?.spacing?.md)
        assertEquals(LAYOUTS.compact.margin * scale, inner?.layouts?.compact?.margin)
        // The rest is still the outer theme's.
        assertEquals(OWN_STRINGS, inner?.strings)
        assertEquals(BRAND, inner?.colors)
    }

    /**
     * The owner's case: a dark part of a light screen. The colours are Pantrix's dark set, since the brand's light
     * ones say nothing of its dark ones, and everything else is the screen's.
     */
    @Test
    fun a_dark_part_of_a_light_theme_changes_the_colours_and_nothing_else() = runComposeUiTest {
        var outer: Seen? = null
        var inner: Seen? = null
        setContent {
            OuterTheme {
                outer = seen()
                PantrixTheme(darkTheme = true) { inner = seen() }
            }
        }
        assertEquals(PantrixColors.Dark, inner?.colors)
        assertEquals(outer?.copy(colors = PantrixColors.Dark), inner)
    }

    /** It is as dark as the theme around it, whatever the system is set to, and keeps that theme's colours. */
    @Test
    fun a_theme_inside_a_dark_one_is_dark_unless_it_is_told_otherwise() = runComposeUiTest {
        val brandDark = PantrixColors.Dark.copy(scrim = Color.Red)
        var system: Boolean? = null
        var kept: PantrixColors? = null
        var told: PantrixColors? = null
        setContent {
            system = isSystemInDarkTheme()
            PantrixTheme(colors = brandDark) {
                PantrixTheme { kept = PantrixTheme.colors }
                PantrixTheme(darkTheme = false) { told = PantrixTheme.colors }
            }
        }
        // The test would say nothing where the system is dark itself.
        assertEquals(false, system)
        assertEquals(brandDark, kept)
        assertEquals(PantrixColors.Light, told)
    }

    /**
     * `PantrixTheme.isDark` is the nearest theme's dark, its own or the one around it, and the system's outside every
     * theme: an app's theme reads it to choose colours of its own as a dark theme around it is.
     */
    @Test
    fun is_dark_is_the_nearest_theme_s_and_the_system_s_outside_every_theme() = runComposeUiTest {
        val seen = mutableListOf<Boolean>()
        var system: Boolean? = null
        setContent {
            system = isSystemInDarkTheme()
            seen += PantrixTheme.isDark
            PantrixTheme(colors = PantrixColors.Dark.copy(scrim = Color.Red)) {
                seen += PantrixTheme.isDark
                PantrixTheme { seen += PantrixTheme.isDark }
                PantrixTheme(darkTheme = false) { seen += PantrixTheme.isDark }
            }
        }
        waitForIdle()
        assertEquals(listOf(system == true, true, true, false), seen.take(4))
    }

    /** What the inner theme is given is its own, each by itself: the others stay the outer theme's. */
    @Test
    fun what_a_theme_inside_another_is_given_is_its_own() = runComposeUiTest {
        val analytics = PantrixAnalytics { }
        val platform = PantrixPlatform(minTouchTarget = 56.dp)
        var outer: Seen? = null
        var inner: Seen? = null
        setContent {
            OuterTheme {
                outer = seen()
                PantrixTheme(platform = platform, locale = PantrixLocale.Arabic, analytics = analytics) {
                    inner = seen()
                }
            }
        }
        val scaled = platform.scaled(PantrixDensity.Spacious)
        val expected = outer?.copy(
            // The type is the outer theme's, written in the inner one's language and not in Turkish.
            typography = TYPE,
            platform = scaled,
            locale = PantrixLocale.Arabic,
            // A theme given another language takes that language's strings, and not the outer theme's own.
            strings = PantrixStrings.Arabic,
            analytics = analytics
        )
        assertEquals(expected, inner)
    }

    /** The form built on a preset keeps the outer theme's as well; the preset's own four are the preset's. */
    @Test
    fun a_theme_built_on_a_preset_inside_another_keeps_what_the_preset_does_not_say() = runComposeUiTest {
        var outer: Seen? = null
        var inner: Seen? = null
        setContent {
            OuterTheme {
                outer = seen()
                PantrixTheme(preset = TestPreset) { inner = seen() }
            }
        }
        val expected = outer?.copy(
            colors = TestPreset.colors(dark = false),
            typography = buildPantrixTypography().writtenIn(PantrixLocale.Turkish),
            shapes = PRESET_SHAPES,
            componentOverrides = PRESET_OVERRIDES
        )
        assertEquals(expected, inner)
        assertNotEquals(outer?.typography, inner?.typography, "the preset's type gave way to the outer theme's")
    }

    /**
     * A dark part of a brand's light theme is in the brand's dark colours, and not in Pantrix's: the theme around it
     * tells the one inside which preset its look is built on. A theme that names no preset hands the one around it
     * on, so a light part of that dark part is the brand's again.
     */
    @Test
    fun a_dark_part_of_a_theme_built_on_a_preset_is_in_the_preset_s_dark_colours() = runComposeUiTest {
        var dark: PantrixColors? = null
        var lightAgain: PantrixColors? = null
        setContent {
            PantrixTheme(preset = TestPreset, colors = TestPreset.colors(dark = false)) {
                PantrixTheme(darkTheme = true) {
                    dark = PantrixTheme.colors
                    PantrixTheme(darkTheme = false) { lightAgain = PantrixTheme.colors }
                }
            }
        }
        assertEquals(TestPreset.colors(dark = true), dark)
        assertEquals(TestPreset.colors(dark = false), lightAgain)
    }

    /** As the other form is: as dark as the theme around it, in the preset's own colours of that kind. */
    @Test
    fun a_theme_built_on_a_preset_is_as_dark_as_the_theme_around_it() = runComposeUiTest {
        var system: Boolean? = null
        var inADarkTheme: PantrixColors? = null
        var inALightTheme: PantrixColors? = null
        var told: PantrixColors? = null
        setContent {
            system = isSystemInDarkTheme()
            PantrixTheme(darkTheme = true) {
                PantrixTheme(preset = TestPreset) { inADarkTheme = PantrixTheme.colors }
                PantrixTheme(preset = TestPreset, colors = BRAND) { told = PantrixTheme.colors }
            }
            PantrixTheme(darkTheme = false) {
                PantrixTheme(preset = TestPreset) { inALightTheme = PantrixTheme.colors }
            }
        }
        // The test would say nothing where the system is dark itself.
        assertEquals(false, system)
        assertEquals(TestPreset.colors(dark = true), inADarkTheme)
        assertEquals(TestPreset.colors(dark = false), inALightTheme)
        assertEquals(BRAND, told)
    }

    /**
     * A theme inside another is no layout of its own: what stands in it is laid out by what the theme stands in, as if
     * the theme were not there. The box through which a theme shows its test tags to UI automation is the outermost
     * theme's, and one is enough.
     */
    @Test
    fun a_theme_inside_another_leaves_its_content_to_the_layout_around_it() = runComposeUiTest {
        setContent {
            PantrixTheme {
                Column {
                    PantrixTheme(darkTheme = true) {
                        Box(Modifier.size(40.dp).testTag("first"))
                        Box(Modifier.size(40.dp).testTag("second"))
                    }
                }
            }
        }
        val first = onNodeWithTag("first").getUnclippedBoundsInRoot()
        val second = onNodeWithTag("second").getUnclippedBoundsInRoot()
        assertEquals(first.bottom, second.top, "the second stands under the first, as the column has them")
    }

    /**
     * The outermost theme has a box around its content, where the window's root is. A theme that shows no tags to
     * automation has the box for the root alone, and it hands on the constraints the theme was given, as if it were
     * not there. The box that shows the tags lays its content out as it always has: as small as the content is.
     */
    @Test
    fun the_box_around_the_outermost_theme_s_content_lays_it_out_as_before() = runComposeUiTest {
        setContent {
            Column {
                Box(Modifier.size(200.dp), propagateMinConstraints = true) {
                    PantrixTheme(testTagPolicy = TestTagPolicy.Off) { Box(Modifier.testTag("as given")) }
                }
                Box(Modifier.size(200.dp), propagateMinConstraints = true) {
                    PantrixTheme(testTagPolicy = TestTagPolicy.Stable) { Box(Modifier.testTag("its own")) }
                }
            }
        }
        val asGiven = onNodeWithTag("as given").getUnclippedBoundsInRoot()
        assertEquals(200.dp, asGiven.right - asGiven.left)
        assertEquals(200.dp, asGiven.bottom - asGiven.top)
        val itsOwn = onNodeWithTag("its own").getUnclippedBoundsInRoot()
        assertEquals(0.dp, itsOwn.right - itsOwn.left)
        assertEquals(0.dp, itsOwn.bottom - itsOwn.top)
    }

    /**
     * The box lies over all that the theme holds, and takes no pointer for itself: what stands under the theme, beside
     * it in its parent, is pressed where the theme shows nothing over it, with either box around the content.
     */
    @Test
    fun what_stands_under_the_theme_is_pressed_through_the_box_around_its_content() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            Column {
                TestTagPolicy.entries.forEach { policy ->
                    Box {
                        Box(Modifier.size(100.dp).testTag("under ${policy.name}").clickable { pressed += policy.name })
                        PantrixTheme(testTagPolicy = policy) { Box(Modifier.size(100.dp)) }
                    }
                }
            }
        }
        TestTagPolicy.entries.forEach { policy -> onNodeWithTag("under ${policy.name}").performClick() }
        assertEquals(TestTagPolicy.entries.map { it.name }, pressed)
    }

    /**
     * What it keeps is the outer theme's as that is now. An app changes its theme while it runs, and each of the
     * values the inner theme does not read where its content does, the three before their density and the preset,
     * is followed by itself.
     */
    @Test
    fun a_theme_inside_another_follows_the_one_around_it_as_it_changes() = runComposeUiTest {
        var preset by mutableStateOf<DesignPreset>(TestPreset)
        var spacing by mutableStateOf(SPACING)
        var layouts by mutableStateOf(LAYOUTS)
        var platform by mutableStateOf(PLATFORM)
        var inner: Seen? = null
        setContent {
            PantrixTheme(preset = preset, spacing = spacing, platform = platform, layouts = layouts) {
                PantrixTheme(darkTheme = true) { inner = seen() }
            }
        }
        val scale = PantrixDensity.Comfortable.scale
        assertEquals(TestPreset.colors(dark = true), inner?.colors)
        assertEquals(SPACING.md * scale, inner?.spacing?.md)
        assertEquals(LAYOUTS.compact.margin * scale, inner?.layouts?.compact?.margin)
        assertEquals(PLATFORM.minTouchTarget, inner?.platform?.minTouchTarget)

        spacing = PantrixSpacing(md = 17.dp)
        waitForIdle()
        assertEquals(17.dp * scale, inner?.spacing?.md)

        layouts = PantrixLayouts(compact = PantrixLayout(margin = 28.dp, gutter = 12.dp))
        waitForIdle()
        assertEquals(28.dp * scale, inner?.layouts?.compact?.margin)

        platform = PantrixPlatform(minTouchTarget = 60.dp)
        waitForIdle()
        assertEquals(60.dp, inner?.platform?.minTouchTarget)

        preset = OtherPreset
        waitForIdle()
        assertEquals(OtherPreset.colors(dark = true), inner?.colors)
    }

    /**
     * What is kept is what a theme gave. A value that something else provided around a theme in no other is not the
     * app's theme speaking, and the theme has its own.
     */
    @Test
    fun a_value_that_no_theme_gave_is_not_taken_for_a_theme_s() = runComposeUiTest {
        var seen: Seen? = null
        setContent {
            CompositionLocalProvider(
                LocalPantrixDensity provides PantrixDensity.Spacious,
                LocalPantrixAnalytics provides ANALYTICS,
                LocalPantrixColors provides PantrixColors.Dark
            ) {
                PantrixTheme { seen = seen() }
            }
        }
        assertEquals(PantrixDensity.Comfortable, seen?.density)
        assertEquals(PantrixAnalytics.NoOp, seen?.analytics)
        // Light, as the system these tests run on is, and not as dark as the colours around it.
        assertEquals(PantrixColors.Light, seen?.colors)
    }

    /** Outside a theme there is nothing to keep: a theme has what it has by itself, as it always had. */
    @Test
    fun a_theme_in_no_other_has_its_own_defaults() = runComposeUiTest {
        var seen: Seen? = null
        setContent {
            PantrixTheme(darkTheme = false) { seen = seen() }
        }
        assertEquals(PantrixColors.Light, seen?.colors)
        assertEquals(PantrixDensity.Comfortable, seen?.density)
        assertEquals(PantrixSpacing(), seen?.spacing)
        assertEquals(PantrixIconSizes(), seen?.iconSizes)
        assertEquals(PantrixLayouts(), seen?.layouts)
        assertEquals(TestTagPolicy.Stable, seen?.testTagPolicy)
        assertEquals(PantrixAnalytics.NoOp, seen?.analytics)
        assertEquals(ComponentTokenOverrides.None, seen?.componentOverrides)
    }

    /** A theme given every value a theme takes, each one no theme has by itself, on a window of the test's own. */
    @Composable
    private fun OuterTheme(content: @Composable () -> Unit) {
        PantrixTheme(
            colors = BRAND,
            typography = TYPE,
            density = PantrixDensity.Spacious,
            shapes = SHAPES,
            motion = MOTION,
            spacing = SPACING,
            elevation = ELEVATION,
            platform = PLATFORM,
            window = WINDOW,
            layouts = LAYOUTS,
            componentOverrides = OVERRIDES,
            locale = PantrixLocale.Turkish,
            strings = OWN_STRINGS,
            testTagPolicy = TestTagPolicy.Off,
            analytics = ANALYTICS,
            haptics = HAPTICS,
            iconSizes = ICON_SIZES,
            content = content
        )
    }

    /** Everything a theme hands its content, as the content reads it. */
    @Composable
    @ReadOnlyComposable
    private fun seen(): Seen = Seen(
        colors = PantrixTheme.colors,
        typography = PantrixTheme.typography,
        density = PantrixTheme.density,
        shapes = PantrixTheme.shapes,
        motion = PantrixTheme.motion,
        spacing = PantrixTheme.spacing,
        elevation = PantrixTheme.elevation,
        platform = PantrixTheme.platform,
        window = PantrixTheme.window,
        layouts = LocalPantrixLayouts.current,
        componentOverrides = PantrixTheme.componentOverrides,
        locale = PantrixTheme.locale,
        strings = PantrixTheme.strings,
        testTagPolicy = LocalTestTagPolicy.current,
        analytics = PantrixTheme.analytics,
        haptics = PantrixTheme.haptics,
        iconSizes = PantrixTheme.iconSizes
    )

    private data class Seen(
        val colors: PantrixColors,
        val typography: PantrixTypography,
        val density: PantrixDensity,
        val shapes: PantrixShapes,
        val motion: PantrixMotion,
        val spacing: PantrixSpacing,
        val elevation: PantrixElevation,
        val platform: PantrixPlatform,
        val window: PantrixWindow,
        val layouts: PantrixLayouts,
        val componentOverrides: ComponentTokenOverrides,
        val locale: PantrixLocale,
        val strings: PantrixStrings,
        val testTagPolicy: TestTagPolicy,
        val analytics: PantrixAnalytics,
        val haptics: PantrixHaptics,
        val iconSizes: PantrixIconSizes
    )

    /** A preset whose own four values are none of the outer theme's. */
    private object TestPreset : DesignPreset {
        override val name: String = "Test"

        override fun colors(dark: Boolean): PantrixColors = if (dark) {
            PantrixColors.Dark.copy(scrim = Color.Green)
        } else {
            PantrixColors.Light.copy(scrim = Color.Green)
        }

        @Composable
        override fun typography(): PantrixTypography = buildPantrixTypography()

        @Composable
        override fun shapes(): PantrixShapes = PRESET_SHAPES

        override fun componentOverrides(): ComponentTokenOverrides = PRESET_OVERRIDES
    }

    /** Another brand's preset, told from [TestPreset] by its colours. */
    private object OtherPreset : DesignPreset {
        override val name: String = "Other"

        override fun colors(dark: Boolean): PantrixColors = TestPreset.colors(dark).copy(scrim = Color.Yellow)

        @Composable
        override fun typography(): PantrixTypography = buildPantrixTypography()

        @Composable
        override fun shapes(): PantrixShapes = PRESET_SHAPES
    }

    private companion object {
        val BRAND = PantrixColors.Light.copy(scrim = Color.Blue)
        val TYPE = buildPantrixTypography().let { it.copy(body = it.body.copy(fontSize = 31.sp)) }
        val SHAPES = PantrixShapes(md = RoundedCornerShape(9.dp))
        val PRESET_SHAPES = PantrixShapes(md = RoundedCornerShape(5.dp))
        val MOTION = PantrixMotion(fast = 7)
        val SPACING = PantrixSpacing(md = 13.dp)
        val ICON_SIZES = PantrixIconSizes(xs = 11.dp, sm = 13.dp, md = 17.dp, lg = 21.dp, xl = 27.dp)
        val ELEVATION = PantrixElevation(md = 3.dp)
        val PLATFORM = PantrixPlatform(minTouchTarget = 52.dp, focusRingWidth = 4.dp)
        val WINDOW = PantrixWindow(DpSize(360.dp, 640.dp))
        val LAYOUTS = PantrixLayouts(compact = PantrixLayout(margin = 20.dp, gutter = 12.dp))
        val OVERRIDES = ComponentTokenOverrides(shapes = mapOf("button.shape" to ShapeRole.Full))
        val PRESET_OVERRIDES = ComponentTokenOverrides(shapes = mapOf("card.shape" to ShapeRole.Small))
        val OWN_STRINGS = PantrixStrings.Turkish.copy { loading = "Bekleyin" }
        val ANALYTICS = PantrixAnalytics { }
        val HAPTICS = PantrixHaptics { }
    }
}
