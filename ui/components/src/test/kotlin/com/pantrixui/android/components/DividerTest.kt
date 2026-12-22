package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.divider.DividerOrientation
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals

/**
 * A divider is decoration to a screen reader unless it carries a label, and it is as long, as thick and as far in as
 * it is told. [DividerLabelTest] has the lines beside a label.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DividerTest {
    @Test
    fun a_plain_divider_is_hidden_from_screen_readers() = runComposeUiTest {
        setContent { TestTheme { PantrixDivider(modifier = Modifier.testTag("line")) } }
        onNodeWithTag("line").assert(hiddenFromScreenReaders)
    }

    @Test
    fun a_labelled_divider_reads_its_label() = runComposeUiTest {
        setContent { TestTheme { PantrixDivider(label = "Or") } }
        onNodeWithText("Or").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
    }

    /**
     * A divider given no colour is the theme's divider, and its label the secondary text. [TOLD_APART] tells the first
     * from a disabled fill and the second from the neutral role, which the light theme gives the same colours.
     */
    @Test
    fun a_divider_given_no_colour_is_the_theme_s_divider_and_its_label_the_secondary_text() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    PantrixDivider(thickness = 4.dp, modifier = Modifier.testTag("line"))
                    PantrixHorizontalDivider(thickness = 4.dp, modifier = Modifier.testTag("across"))
                    Row(Modifier.height(40.dp)) {
                        PantrixVerticalDivider(thickness = 4.dp, modifier = Modifier.testTag("down"))
                    }
                    PantrixDivider(label = "Or")
                }
            }
        }
        listOf("line", "across", "down").forEach { tag ->
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            assertClose(TOLD_APART.divider, pixels[pixels.width / 2, pixels.height / 2], "the divider tagged $tag")
        }
        assertEquals(TOLD_APART.textSecondary, inkOf("Or"))
    }

    /**
     * On a fill a divider given no colour is a share of what is written there, drawn over the fill, across and down
     * alike: whatever painted the fill said what that is. Its label is written in that colour, and a divider that is
     * given a colour keeps it. [TOLD_APART] tells the theme's own line, which is not drawn here.
     */
    @Test
    fun on_a_fill_a_divider_given_no_colour_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface(modifier = Modifier.testTag("fill"), color = primary.color, shape = RectangleShape) {
                    Column(Modifier.width(200.dp)) {
                        PantrixDivider(thickness = 4.dp, modifier = Modifier.testTag("line"))
                        PantrixHorizontalDivider(thickness = 4.dp, modifier = Modifier.testTag("across"))
                        Row(Modifier.height(40.dp)) {
                            PantrixVerticalDivider(thickness = 4.dp, modifier = Modifier.testTag("down"))
                            PantrixDivider(
                                orientation = DividerOrientation.Vertical,
                                thickness = 4.dp,
                                modifier = Modifier.testTag("turned")
                            )
                        }
                        PantrixDivider(color = OWN_TEAL, thickness = 4.dp, modifier = Modifier.testTag("given"))
                        PantrixDivider(label = "Or", thickness = 4.dp, modifier = Modifier.testTag("labelled"))
                    }
                }
            }
        }
        val shared = primary.onColor.asALine().compositeOver(primary.color)
        listOf("line", "across", "down", "turned").forEach { tag ->
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            assertClose(shared, pixels[pixels.width / 2, pixels.height / 2], "the divider tagged $tag")
        }
        val given = onNodeWithTag("given").captureToImage().toPixelMap()
        assertClose(OWN_TEAL, given[given.width / 2, given.height / 2], "a divider that is given a colour")
        // The lines beside the label, at the row's start and at its end, and the label itself.
        val labelled = onNodeWithTag("labelled").captureToImage().toPixelMap()
        assertClose(shared, labelled[2, labelled.height / 2], "the line before a label")
        assertClose(shared, labelled[labelled.width - 3, labelled.height / 2], "the line after a label")
        assertEquals(primary.onColor, inkOf("Or"))
        val fill = onNodeWithTag("fill").captureToImage().toPixelMap()
        assertFalse(fill.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    /**
     * A ground of the theme's on a fill is a ground again: what the fill gave its content does not reach a divider
     * that stands on a surface inside it.
     */
    @Test
    fun on_a_ground_inside_a_fill_a_divider_is_the_theme_s_again() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface(color = TOLD_APART.primary.color) {
                    PantrixSurface(modifier = Modifier.width(200.dp)) {
                        PantrixDivider(thickness = 4.dp, modifier = Modifier.testTag("line"))
                    }
                }
            }
        }
        val pixels = onNodeWithTag("line").captureToImage().toPixelMap()
        assertClose(TOLD_APART.divider, pixels[pixels.width / 2, pixels.height / 2], "a divider on a surface")
    }

    @Test
    fun a_divider_is_as_wide_as_its_container_and_as_thick_as_it_is_told() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(200.dp)) { PantrixDivider(thickness = 3.dp, modifier = Modifier.testTag("line")) }
            }
        }
        onNodeWithTag("line").assertWidthIsEqualTo(200.dp).assertHeightIsEqualTo(3.dp)
    }

    @Test
    fun a_vertical_divider_is_as_tall_as_its_container_and_hidden_too() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.height(40.dp)) {
                    PantrixDivider(orientation = DividerOrientation.Vertical, modifier = Modifier.testTag("line"))
                }
            }
        }
        onNodeWithTag("line")
            .assert(hiddenFromScreenReaders)
            .assertHeightIsEqualTo(40.dp)
            .assertWidthIsEqualTo(1.dp)
    }

    @Test
    fun a_start_indent_leaves_a_gap_before_the_line() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(200.dp).background(Color.White).testTag("frame")) {
                    PantrixDivider(color = Color.Red, thickness = 4.dp, startIndent = 24.dp)
                }
            }
        }
        val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
        val indent = with(density) { 24.dp.roundToPx() }
        val middle = pixels.height / 2
        assertClose(Color.White, pixels[indent / 2, middle], "the indent")
        assertClose(Color.Red, pixels[indent + indent / 2, middle], "the line")
    }

    @Test
    fun a_vertical_divider_leaves_its_indent_above_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.size(width = 20.dp, height = 100.dp).background(Color.White).testTag("frame")) {
                    PantrixVerticalDivider(color = Color.Red, thickness = 4.dp, startIndent = 24.dp)
                }
            }
        }
        val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
        val indent = with(density) { 24.dp.roundToPx() }
        val middle = with(density) { 2.dp.roundToPx() }
        assertClose(Color.White, pixels[middle, indent / 2], "the indent")
        assertClose(Color.Red, pixels[middle, indent + indent / 2], "the line")
    }

    /** A dashed line is its dashes and its gaps from its start: the left, and the right where it is read from there. */
    @Test
    fun a_dashed_line_is_broken_into_its_dashes_from_its_start() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.width(200.dp).background(Color.White).testTag("frame")) {
                        PantrixHorizontalDivider(color = Color.Red, thickness = 4.dp, dash = DividerDash(12.dp, 4.dp))
                    }
                }
            }
        }

        fun at(x: Int): Color {
            val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
            return pixels[with(density) { x.dp.roundToPx() }, pixels.height / 2]
        }
        assertClose(Color.Red, at(6), "the first dash")
        assertClose(Color.White, at(14), "the first gap")
        assertClose(Color.Red, at(22), "the second dash")
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertClose(Color.Red, at(14), "a dash from the right, 186 along")
        assertClose(Color.White, at(186), "the first gap from the right, 14 from it")
    }

    @Test
    fun a_dashed_vertical_line_is_broken_from_its_top() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.size(width = 20.dp, height = 100.dp).background(Color.White).testTag("frame")) {
                    PantrixVerticalDivider(color = Color.Red, thickness = 4.dp, dash = DividerDash(dash = 8.dp))
                }
            }
        }
        val pixels = onNodeWithTag("frame").captureToImage().toPixelMap()
        val middle = with(density) { 2.dp.roundToPx() }
        assertClose(Color.Red, pixels[middle, with(density) { 4.dp.roundToPx() }], "a dash")
        assertClose(Color.White, pixels[middle, with(density) { 12.dp.roundToPx() }], "a gap")
    }

    @Test
    fun a_dash_is_a_length_and_its_gap_is_as_long_unless_told() {
        assertEquals(DividerDash(3.dp, 3.dp), DividerDash(3.dp))
        assertEquals(DividerDash(3.dp).hashCode(), DividerDash(3.dp, 3.dp).hashCode())
        assertNotEquals(DividerDash(3.dp), DividerDash(3.dp, 4.dp))
        assertEquals("DividerDash(dash=${3.dp}, gap=${4.dp})", DividerDash(3.dp, 4.dp).toString())
        assertFailsWith<IllegalArgumentException> { DividerDash(0.dp) }
    }

    /**
     * The line a component draws on a fill that is no ground of the theme's is three tenths of what is written
     * there, and of how solid that already is: a colour that is see-through is not made more solid for its line.
     */
    @Test
    fun a_line_on_a_fill_is_a_share_of_what_is_written_there() {
        assertEquals(OWN_AMBER.copy(alpha = 0.3f), OWN_AMBER.asLineOnAFill())
        val veiled = OWN_AMBER.copy(alpha = 0.5f)
        assertEquals(veiled.copy(alpha = veiled.alpha * 0.3f), veiled.asLineOnAFill())
        assertNotEquals(OWN_AMBER.asLineOnAFill(), veiled.asLineOnAFill(), "a see-through colour's line")
    }
}
