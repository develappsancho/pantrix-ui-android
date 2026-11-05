package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/**
 * `PantrixTheme.layout`: the measures a page is laid out by, which change with the class of the window. The margin is
 * the room between the edge of the window and the content, the gutter the room between columns and between panes.
 *
 * A phone has little width to give away and a tablet has it to spare, so both grow with the window: the
 * margin is 16dp, 24dp from Medium and 32dp from Large; the gutter 16dp, and 24dp from Expanded.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixLayoutTest {
    @Test
    fun the_margin_and_the_gutter_of_each_class_are_these() {
        val layouts = PantrixLayouts()
        assertEquals(
            listOf(16.dp, 24.dp, 24.dp, 32.dp, 32.dp),
            WindowWidthClass.entries.map { layouts.forWidth(it).margin }
        )
        assertEquals(
            listOf(16.dp, 16.dp, 24.dp, 24.dp, 24.dp),
            WindowWidthClass.entries.map { layouts.forWidth(it).gutter }
        )
    }

    @Test
    fun each_class_has_the_measures_it_was_given() {
        val layouts = PantrixLayouts(
            compact = PantrixLayout(margin = 1.dp, gutter = 2.dp),
            medium = PantrixLayout(margin = 3.dp, gutter = 4.dp),
            expanded = PantrixLayout(margin = 5.dp, gutter = 6.dp),
            large = PantrixLayout(margin = 7.dp, gutter = 8.dp),
            extraLarge = PantrixLayout(margin = 9.dp, gutter = 10.dp)
        )
        assertEquals(
            listOf(layouts.compact, layouts.medium, layouts.expanded, layouts.large, layouts.extraLarge),
            WindowWidthClass.entries.map { layouts.forWidth(it) }
        )
        val classes = WindowWidthClass.entries
        assertEquals(listOf(1.dp, 3.dp, 5.dp, 7.dp, 9.dp), classes.map { layouts.forWidth(it).margin })
        assertEquals(listOf(2.dp, 4.dp, 6.dp, 8.dp, 10.dp), classes.map { layouts.forWidth(it).gutter })
    }

    /** A product changes the classes it has its own measures for, and the rest stay the library's. */
    @Test
    fun a_class_left_out_keeps_the_default_measures() {
        val phone = PantrixLayout(margin = 20.dp, gutter = 12.dp)
        val layouts = PantrixLayouts(compact = phone)
        assertEquals(phone, layouts.compact)
        assertEquals(PantrixLayouts().medium, layouts.medium)
        assertEquals(PantrixLayouts().expanded, layouts.expanded)
        assertEquals(PantrixLayouts().large, layouts.large)
    }

    /** The widest class has no design of its own in most products: it takes Large's measures unless given some. */
    @Test
    fun extra_large_takes_the_measures_of_large_unless_given_its_own() {
        val tablet = PantrixLayout(margin = 40.dp, gutter = 32.dp)
        assertEquals(tablet, PantrixLayouts(large = tablet).extraLarge)
        val wide = PantrixLayout(margin = 64.dp, gutter = 32.dp)
        assertEquals(wide, PantrixLayouts(large = tablet, extraLarge = wide).extraLarge)
        assertEquals(tablet, PantrixLayouts(large = tablet, extraLarge = wide).large)
    }

    @Test
    fun the_theme_gives_the_measures_of_the_class_of_its_window() = runComposeUiTest {
        val read = mutableMapOf<Dp, PantrixLayout>()
        setContent {
            widths.forEach { width ->
                PantrixTheme(window = PantrixWindow(DpSize(width, 800.dp))) { read[width] = PantrixTheme.layout }
            }
        }
        assertEquals(listOf(16.dp, 24.dp, 24.dp, 32.dp, 32.dp), widths.map { read.getValue(it).margin })
        assertEquals(listOf(16.dp, 16.dp, 24.dp, 24.dp, 24.dp), widths.map { read.getValue(it).gutter })
    }

    /**
     * The measures follow the window as it is resized. Their reader is composed again when the class changes, and not
     * at every size within it: a window dragged by its edge reports a new size at every pixel.
     */
    @Test
    fun a_reader_follows_the_window_and_is_composed_again_only_when_the_class_changes() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(700.dp, 800.dp))
        val composed = mutableListOf<PantrixLayout>()
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme { LayoutReader(onComposed = { composed += it }) }
            }
        }
        waitForIdle()
        assertEquals(listOf(MEDIUM), composed)

        for (width in 701..839 step 23) {
            info.size = DpSize(width.dp, 800.dp)
            waitForIdle()
        }
        assertEquals(1, composed.size, "composed again while the class stood")

        info.size = DpSize(900.dp, 800.dp)
        waitForIdle()
        info.size = DpSize(1300.dp, 800.dp)
        waitForIdle()
        info.size = DpSize(500.dp, 800.dp)
        waitForIdle()
        assertEquals(
            listOf(
                MEDIUM,
                EXPANDED,
                LARGE,
                PantrixLayout(margin = 16.dp, gutter = 16.dp)
            ),
            composed
        )
    }

    /** The margin and the gutter are air, which the interface density scales as it scales the spacing. */
    @Test
    fun the_density_scales_the_margin_and_the_gutter() = runComposeUiTest {
        val read = mutableMapOf<PantrixDensity, PantrixLayout>()
        val spacings = mutableMapOf<PantrixDensity, Dp>()
        setContent {
            PantrixDensity.entries.forEach { density ->
                PantrixTheme(density = density, window = PantrixWindow(DpSize(700.dp, 800.dp))) {
                    read[density] = PantrixTheme.layout
                    spacings[density] = PantrixTheme.spacing.xl
                }
            }
        }
        assertEquals(MEDIUM, read[PantrixDensity.Comfortable])
        for (density in listOf(PantrixDensity.Compact, PantrixDensity.Spacious)) {
            assertEquals(24.dp * density.scale, read.getValue(density).margin, "$density")
            assertEquals(16.dp * density.scale, read.getValue(density).gutter, "$density")
            // The margin of a Medium window is the spacing's xl step at every density.
            assertEquals(spacings.getValue(density), read.getValue(density).margin, "$density")
        }
    }

    /** A density that changes while the theme stands rescales the measures, as it rescales the spacing. */
    @Test
    fun a_density_that_changes_rescales_the_measures() = runComposeUiTest {
        var density by mutableStateOf(PantrixDensity.Comfortable)
        var read: PantrixLayout? = null
        setContent {
            val window = PantrixWindow(DpSize(700.dp, 800.dp))
            PantrixTheme(density = density, window = window) { read = PantrixTheme.layout }
        }
        assertEquals(MEDIUM, read)

        density = PantrixDensity.Spacious
        waitForIdle()
        assertEquals(24.dp * PantrixDensity.Spacious.scale, read?.margin)
        assertEquals(16.dp * PantrixDensity.Spacious.scale, read?.gutter)
    }

    @Test
    fun the_measures_given_to_the_theme_are_the_ones_read() = runComposeUiTest {
        var layouts by mutableStateOf(PantrixLayouts(medium = PantrixLayout(margin = 40.dp, gutter = 8.dp)))
        var read: PantrixLayout? = null
        setContent {
            val window = PantrixWindow(DpSize(700.dp, 800.dp))
            PantrixTheme(window = window, layouts = layouts) { read = PantrixTheme.layout }
        }
        assertEquals(PantrixLayout(margin = 40.dp, gutter = 8.dp), read)

        layouts = PantrixLayouts()
        waitForIdle()
        assertEquals(MEDIUM, read)
    }

    /** The theme has two forms, and each takes the measures and gives them. */
    @Test
    fun a_theme_built_on_a_preset_takes_the_measures_too() = runComposeUiTest {
        val own = PantrixLayouts(medium = PantrixLayout(margin = 40.dp, gutter = 8.dp))
        var default: PantrixLayout? = null
        var given: PantrixLayout? = null
        setContent {
            val window = PantrixWindow(DpSize(700.dp, 800.dp))
            PantrixTheme(preset = PlainPreset, window = window) { default = PantrixTheme.layout }
            PantrixTheme(preset = PlainPreset, window = window, layouts = own) { given = PantrixTheme.layout }
        }
        assertEquals(MEDIUM, default)
        assertEquals(PantrixLayout(margin = 40.dp, gutter = 8.dp), given)
    }

    /** The table scales the measures of every class; a factor of one gives the table back as it is. */
    @Test
    fun a_table_is_scaled_class_by_class() {
        val layouts = PantrixLayouts()
        assertSame(layouts, layouts.scaled(1f))
        val doubled = layouts.scaled(2f)
        assertEquals(
            listOf(32.dp, 48.dp, 48.dp, 64.dp, 64.dp),
            WindowWidthClass.entries.map { doubled.forWidth(it).margin }
        )
        assertEquals(
            listOf(32.dp, 32.dp, 48.dp, 48.dp, 48.dp),
            WindowWidthClass.entries.map { doubled.forWidth(it).gutter }
        )
        val halved = PantrixLayout(margin = 16.dp, gutter = 24.dp).scaled(0.5f)
        assertEquals(PantrixLayout(margin = 8.dp, gutter = 12.dp), halved)
    }

    /**
     * A component lays itself out by the room it has and not by the window: it asks the measures of its own box. A
     * narrow pane in a wide window has a phone's margin.
     */
    @Test
    fun a_component_asks_the_measures_of_its_own_box() = runComposeUiTest {
        var ofWindow: PantrixLayout? = null
        var ofBox: PantrixLayout? = null
        var ofHandedOn: PantrixLayout? = null
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1300.dp, 800.dp))) {
                BoxWithPantrixWindow(Modifier.size(320.dp, 500.dp)) { box ->
                    ofWindow = PantrixTheme.layout
                    ofBox = PantrixTheme.layout(box)
                    CompositionLocalProvider(LocalPantrixWindow provides box) { ofHandedOn = PantrixTheme.layout }
                }
            }
        }
        assertEquals(LARGE, ofWindow)
        assertEquals(PantrixLayout(margin = 16.dp, gutter = 16.dp), ofBox)
        assertEquals(PantrixLayout(margin = 16.dp, gutter = 16.dp), ofHandedOn)
    }

    /** The measures of a box are the theme's, scaled as the theme's are. */
    @Test
    fun the_measures_of_a_box_are_the_theme_s_own_and_scaled_with_them() = runComposeUiTest {
        var ofBox: PantrixLayout? = null
        setContent {
            PantrixTheme(
                density = PantrixDensity.Spacious,
                window = PantrixWindow(DpSize(1300.dp, 800.dp)),
                layouts = PantrixLayouts(medium = PantrixLayout(margin = 40.dp, gutter = 20.dp))
            ) {
                ofBox = PantrixTheme.layout(PantrixWindow(DpSize(700.dp, 500.dp)))
            }
        }
        assertEquals(40.dp * PantrixDensity.Spacious.scale, ofBox?.margin)
        assertEquals(20.dp * PantrixDensity.Spacious.scale, ofBox?.gutter)
    }

    @Test
    fun outside_a_theme_the_measures_are_the_default_ones_of_the_window_compose_reports() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(1300.dp, 800.dp))
        var read: PantrixLayout? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) { read = PantrixTheme.layout }
        }
        assertEquals(LARGE, read)

        info.size = DpSize(400.dp, 800.dp)
        waitForIdle()
        assertEquals(PantrixLayout(margin = 16.dp, gutter = 16.dp), read)
    }

    /** One width in each class, narrowest first. */
    private val widths = listOf(400.dp, 700.dp, 900.dp, 1300.dp, 1700.dp)

    private companion object {
        /** The default measures of the three classes whose grid is not a phone's. */
        val MEDIUM = PantrixLayout(margin = 24.dp, gutter = 16.dp, columns = 8)
        val EXPANDED = PantrixLayout(margin = 24.dp, gutter = 24.dp, columns = 12)
        val LARGE = PantrixLayout(margin = 32.dp, gutter = 24.dp, columns = 12, maxContentWidth = 1040.dp)
    }
}

/** Tells [onComposed] the layout's measures each time it is composed. */
@Composable
private fun LayoutReader(onComposed: (PantrixLayout) -> Unit) {
    val layout = PantrixTheme.layout
    SideEffect { onComposed(layout) }
}
