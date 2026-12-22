package com.pantrixui.android.foundation.diagnostics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixGround
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Colours that are hard to read on the colours under them: the theme's own, and those a component draws. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LowContrastTest {
    @Test
    fun pantrix_s_own_colours_read_in_both_modes() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings, colors = PantrixColors.Light) {
                PantrixTheme(colors = PantrixColors.Dark) { }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_brand_s_pale_colour_is_found_where_it_carries_words_and_where_it_is_written_on_the_page() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings, colors = PALE_BRAND) { } }
        advanceTimeBy(A_SECOND)
        val pairs = findings.all.map { it.message.substringAfter("The ").substringBefore(" of the theme") }
        assertEquals(
            listOf("primary.onColor on primary.color", "primary.color on background", "primary.color on surface"),
            pairs
        )
        val first = findings.all.first()
        assertEquals(PantrixCheck.LowContrast, first.check)
        assertEquals(null, first.component)
        assertEquals("4.50", first.values["needed"])
        assertEquals("#FFE082", first.values["background"])
        assertTrue(first.values.getValue("ratio").toFloat() < 4.5f, first.toString())
    }

    @Test
    fun a_theme_inside_another_of_the_same_colours_is_one_finding_for_each_pair() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings, colors = PALE_BRAND) {
                PantrixTheme(colors = PALE_BRAND) { }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(3, findings.all.size, findings.all.joinToString("\n"))
    }

    @Test
    fun a_component_s_colours_are_found_once_however_many_of_it_show_them() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings) {
                TestScope(PAY) {
                    Column {
                        Drawn(GO, GREY_ON_SILVER)
                        Drawn(BACK, GREY_ON_SILVER)
                    }
                }
            }
        }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals("Button", finding.component)
        assertEquals(GO, finding.testTag)
        assertEquals(PAY, finding.screen)
        assertTrue("label on container of Button" in finding.message, finding.message)
        assertNotNull(findings.boundsOf(finding), "the finding does not know where its button is")
    }

    @Test
    fun a_component_without_a_fill_is_read_on_the_theme_s_grounds() = runComposeUiTest {
        val findings = PantrixFindings()
        val unfilled = ContrastPair("label on container", LIGHT_GREY, Color.Transparent, ContrastNeed.Text)
        setContent { PantrixTheme(diagnostics = findings) { Drawn(GO, unfilled) } }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertTrue(finding.values["ground"] in setOf("background", "surface"), finding.toString())
    }

    /**
     * On a fill that tells its ground, a translucent tile is read over that ground, even where the fill gives a content
     * colour of its own: white at a sixth on a deep blue holds white words, and on a pale one it does not.
     */
    @Test
    fun a_translucent_fill_is_read_over_the_ground_its_fill_tells() = runComposeUiTest {
        val findings = PantrixFindings()
        val tile = ContrastPair("icon on its tile", Color.White, Color.White.copy(alpha = 1f / 6), ContrastNeed.Text)
        setContent {
            PantrixTheme(diagnostics = findings) {
                Column {
                    ProvidePantrixContentColor(Color.White) {
                        ProvidePantrixGround(DEEP_BLUE) { Drawn(GO, tile) }
                        ProvidePantrixGround(PALE_BLUE) { Drawn(BACK, tile) }
                        // A fill that tells nothing measures nothing, as before.
                        Drawn(PAY, tile)
                    }
                }
            }
        }
        mainClock.advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals(BACK, finding.testTag)
        assertEquals("told ground", finding.values["ground"])
        assertTrue("on the ground its fill tells" in finding.message, finding.message)
    }

    @Test
    fun colours_that_read_are_no_finding_and_nothing_is_measured_while_the_diagnostics_are_off() = runComposeUiTest {
        val findings = PantrixFindings()
        var asked = 0
        setContent {
            Column {
                PantrixTheme(diagnostics = findings) { Drawn(GO, BLACK_ON_WHITE) }
                PantrixTheme {
                    Box(
                        Modifier.size(SIDE).checkContrast("Button") {
                            asked++
                            listOf(GREY_ON_SILVER)
                        }
                    )
                }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
        assertEquals(0, asked, "the pairs were asked for while the diagnostics were off")
    }

    @Test
    fun a_mark_is_held_to_three_to_one_and_text_to_four_and_a_half() {
        assertEquals(4.5f, ContrastNeed.Text.ratio)
        assertEquals(3f, ContrastNeed.LargeText.ratio)
        assertEquals(3f, ContrastNeed.Mark.ratio)
    }

    /** A button tagged [tag] that draws [pair]. */
    @Composable
    private fun Drawn(
        tag: String,
        pair: ContrastPair
    ) {
        Box(Modifier.size(SIDE).pantrixTestTag(tag).checkContrast("Button") { listOf(pair) })
    }

    private companion object {
        const val PAY = "Pay"
        const val GO = "Pay.Button_go"
        const val BACK = "Pay.Button_back"
        const val A_SECOND = 1_000L
        val SIDE = 20.dp
        val LIGHT_GREY = Color(0xFFBBBBBB)
        val GREY_ON_SILVER = ContrastPair("label on container", Color(0xFF888888), Color(0xFFCCCCCC), ContrastNeed.Text)
        val BLACK_ON_WHITE = ContrastPair("label on container", Color.Black, Color.White, ContrastNeed.Text)
        val PALE_BRAND = PantrixColors.Light.copy(
            primary = PantrixColors.Light.primary.copy(color = Color(0xFFFFE082), onColor = Color.White)
        )
    }
}

/** A ground white words read on through a tile of white at a sixth, and one they do not. */
private val DEEP_BLUE = Color(0xFF1A3FB0)
private val PALE_BLUE = Color(0xFF9EB8FF)
