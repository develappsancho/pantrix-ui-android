package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InspectableValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The grid of a page and its content's widest, which change with the class of the window as the margin and the gutter
 * do: 4 columns, 8 from Medium and 12 from Expanded; content without a bound until Large, where it stops at 1040dp.
 * `spanWidth` says how wide a part of a few columns is, and `Modifier.maxContentWidth()` keeps content to the bound.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LayoutColumnsTest {
    @Test
    fun the_columns_and_the_widest_content_of_each_class_are_these() {
        val layouts = PantrixLayouts()
        assertEquals(listOf(4, 8, 12, 12, 12), WindowWidthClass.entries.map { layouts.forWidth(it).columns })
        assertEquals(
            listOf(Dp.Infinity, Dp.Infinity, Dp.Infinity, 1040.dp, 1040.dp),
            WindowWidthClass.entries.map { layouts.forWidth(it).maxContentWidth }
        )
    }

    /** Measures given without them have a phone's: 4 columns and no bound. */
    @Test
    fun a_layout_given_its_margin_and_gutter_alone_has_a_phone_s_grid() {
        val given = PantrixLayout(margin = 20.dp, gutter = 12.dp)
        assertEquals(4, given.columns)
        assertEquals(Dp.Infinity, given.maxContentWidth)
        assertFailsWith<IllegalArgumentException> { PantrixLayout(margin = 20.dp, gutter = 12.dp, columns = 0) }
        // One column is a grid too: its part is the whole room.
        assertEquals(300.dp, PantrixLayout(margin = 20.dp, gutter = 12.dp, columns = 1).spanWidth(300.dp, span = 1))
    }

    /** The density scales the air, and neither the count of the columns nor the content's widest. */
    @Test
    fun the_density_scales_neither_the_columns_nor_the_widest_content() = runComposeUiTest {
        val read = mutableMapOf<PantrixDensity, PantrixLayout>()
        setContent {
            PantrixDensity.entries.forEach { density ->
                PantrixTheme(density = density, window = PantrixWindow(DpSize(1300.dp, 800.dp))) {
                    read[density] = PantrixTheme.layout
                }
            }
        }
        for (density in PantrixDensity.entries) {
            assertEquals(12, read.getValue(density).columns, "$density")
            assertEquals(1040.dp, read.getValue(density).maxContentWidth, "$density")
            assertEquals(32.dp * density.scale, read.getValue(density).margin, "$density")
        }
        val doubled = PantrixLayouts().scaled(2f).large
        assertEquals(PantrixLayout(margin = 64.dp, gutter = 48.dp, columns = 12, maxContentWidth = 1040.dp), doubled)
    }

    /** A part's width is its columns and the gutters between them; the columns share what the gutters leave. */
    @Test
    fun a_part_is_as_wide_as_its_columns_and_the_gutters_between_them() {
        val wide = PantrixLayout(margin = 32.dp, gutter = 24.dp, columns = 12)
        // 1000dp less eleven gutters of 24 leaves 736dp for twelve columns: 61.33 each.
        assertClose(736.dp / 12, wide.spanWidth(1000.dp, span = 1))
        assertClose(736.dp / 12 * 4 + 24.dp * 3, wide.spanWidth(1000.dp, span = 4))
        assertClose(736.dp / 12 * 8 + 24.dp * 7, wide.spanWidth(1000.dp, span = 8))
        assertClose(1000.dp, wide.spanWidth(1000.dp, span = 12))
        // Two parts side by side with a gutter between them fill the room.
        assertClose(1000.dp, wide.spanWidth(1000.dp, 8) + 24.dp + wide.spanWidth(1000.dp, 4))

        val phone = PantrixLayout(margin = 16.dp, gutter = 16.dp, columns = 4)
        // 348dp less three gutters of 16 leaves 75dp for each of four columns; two and the gutter between them: 166.
        assertClose(166.dp, phone.spanWidth(348.dp, span = 2))
    }

    @Test
    fun a_room_too_narrow_for_its_gutters_leaves_the_columns_no_width() {
        val wide = PantrixLayout(margin = 32.dp, gutter = 24.dp, columns = 12)
        assertEquals(0.dp, wide.spanWidth(100.dp, span = 1))
        assertEquals(48.dp, wide.spanWidth(100.dp, span = 3))
    }

    @Test
    fun a_part_spans_one_to_all_the_columns_of_a_room_of_known_width() {
        val tablet = PantrixLayout(margin = 24.dp, gutter = 16.dp, columns = 8)
        assertFailsWith<IllegalArgumentException> { tablet.spanWidth(700.dp, span = 0) }
        assertFailsWith<IllegalArgumentException> { tablet.spanWidth(700.dp, span = 9) }
        assertFailsWith<IllegalArgumentException> { tablet.spanWidth(Dp.Infinity, span = 2) }
    }

    /**
     * In a window of the Large class the content stops at 1040dp, at the start of its room; in a narrower one it
     * fills it. The bound follows the window as it is resized from one class into another.
     */
    @Test
    fun content_is_no_wider_than_the_bound_of_its_window_s_class() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(1400.dp, 800.dp))
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) { PantrixTheme { Bounded(room = 1300.dp) } }
        }
        assertBounds(left = 0.dp, width = 1040.dp)
        assertClose(1300.dp, onNodeWithTag(BOUNDED).getUnclippedBoundsInRoot().width)

        info.size = DpSize(1100.dp, 800.dp)
        waitForIdle()
        assertBounds(left = 0.dp, width = 1300.dp)
        info.size = DpSize(1250.dp, 800.dp)
        waitForIdle()
        assertBounds(left = 0.dp, width = 1040.dp)
    }

    @Test
    fun content_stands_where_it_is_aligned_in_a_wider_room() = runComposeUiTest {
        var alignment by mutableStateOf<Alignment.Horizontal>(Alignment.CenterHorizontally)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1400.dp, 800.dp))) {
                // Inside the theme, which sets the direction of its own language.
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Bounded(room = 1300.dp, alignment = alignment)
                }
            }
        }
        assertBounds(left = 130.dp, width = 1040.dp)
        alignment = Alignment.End
        waitForIdle()
        assertBounds(left = 260.dp, width = 1040.dp)
        // The start is on the right where the language is read from right to left.
        alignment = Alignment.Start
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertBounds(left = 260.dp, width = 1040.dp)
        alignment = Alignment.End
        waitForIdle()
        assertBounds(left = 0.dp, width = 1040.dp)
    }

    /** A product's own bound is the one content keeps to. */
    @Test
    fun the_bound_is_the_one_the_theme_was_given() = runComposeUiTest {
        setContent {
            PantrixTheme(
                window = PantrixWindow(DpSize(1400.dp, 800.dp)),
                layouts = PantrixLayouts(
                    large = PantrixLayout(margin = 32.dp, gutter = 24.dp, columns = 12, maxContentWidth = 600.dp)
                )
            ) {
                Bounded(room = 1300.dp)
            }
        }
        assertBounds(left = 0.dp, width = 600.dp)
    }

    /** A component that hands its own box on as the window is bounded by the box's class, not the window's. */
    @Test
    fun in_a_component_s_narrow_box_the_content_fills_its_room() = runComposeUiTest {
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1400.dp, 800.dp))) {
                CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(500.dp, 800.dp))) {
                    Bounded(room = 1300.dp)
                }
            }
        }
        assertBounds(left = 0.dp, width = 1300.dp)
    }

    /**
     * A room no wider than the bound, to the pixel, holds nothing back: narrower content keeps its own width and stands
     * where its parent puts it, not where it is aligned.
     */
    @Test
    fun in_a_room_as_wide_as_the_bound_narrower_content_keeps_its_width() = runComposeUiTest {
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1400.dp, 800.dp))) {
                Box(Modifier.wrapContentWidth(align = Alignment.Start, unbounded = true).width(1040.dp)) {
                    Box(Modifier.testTag(BOUNDED).maxContentWidth(Alignment.End)) {
                        Box(Modifier.width(300.dp).height(10.dp).testTag(CONTENT))
                    }
                }
            }
        }
        assertBounds(left = 0.dp, width = 300.dp)
        assertClose(300.dp, onNodeWithTag(BOUNDED).getUnclippedBoundsInRoot().width)
    }

    /** A room of no bounded width has nothing to fill: the content is measured as it is. */
    @Test
    fun without_a_bounded_width_the_content_is_measured_as_it_is() = runComposeUiTest {
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1400.dp, 800.dp))) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    Box(Modifier.testTag(BOUNDED).maxContentWidth()) {
                        Box(Modifier.width(1200.dp).height(10.dp).testTag(CONTENT))
                    }
                }
            }
        }
        assertBounds(left = 0.dp, width = 1200.dp)
        assertClose(1200.dp, onNodeWithTag(BOUNDED).getUnclippedBoundsInRoot().width)
    }

    /** The inspector names the modifier, the bound it keeps to and where it lays the content. */
    @Test
    fun the_inspector_is_told_the_bound_and_the_alignment() = runComposeUiTest {
        var inspected: InspectableValue? = null
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1400.dp, 800.dp))) {
                inspected = Modifier.maxContentWidth(Alignment.End) as InspectableValue
            }
        }
        val value = assertNotNull(inspected)
        assertEquals("maxContentWidth", value.nameFallback)
        assertEquals(
            listOf("widest" to 1040.dp, "alignment" to Alignment.End),
            value.inspectableElements.map { it.name to it.value }.toList()
        )
    }

    /** Where the content stands, from the start of its room on the left and from its top, and how wide it is. */
    private fun ComposeUiTest.assertBounds(
        left: Dp,
        width: Dp
    ) {
        val room = onNodeWithTag(BOUNDED).getUnclippedBoundsInRoot()
        val bounds = onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertClose(left, bounds.left - room.left)
        assertClose(0.dp, bounds.top - room.top)
        assertClose(width, bounds.width)
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp
    ) = assertTrue((expected - actual).value in -0.5f..0.5f, "expected $expected, was $actual")
}

/**
 * [room] wide, and in it content that would fill it, kept to the bound and placed by [alignment]. The room may be
 * wider than the test's window, which is 1024dp: it is not held to it.
 */
@Composable
private fun Bounded(
    room: Dp,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Box(Modifier.wrapContentWidth(align = Alignment.Start, unbounded = true).width(room)) {
        Box(Modifier.testTag(BOUNDED).maxContentWidth(alignment)) {
            Box(Modifier.fillMaxWidth().height(10.dp).testTag(CONTENT))
        }
    }
}

private const val BOUNDED = "bounded"
private const val CONTENT = "content"
