package com.pantrixui.android.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.middleCut
import com.pantrixui.android.components.elements.filedrop.PantrixFileItem
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A text cut in its middle: whole where it fits, and otherwise as many characters as fit, half from its start and
 * half from its end, never parting the two halves of one character. A screen reader hears it whole.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MiddleCutTest {
    /** Each character is ten pixels wide here, the ellipsis too. */
    private val widthOf: (String) -> Int = { it.length * CHARACTER }

    @Test
    fun a_text_that_fits_is_whole() {
        assertEquals("report.pdf", middleCut("report.pdf", 100, widthOf))
        assertEquals("report.pdf", middleCut("report.pdf", Constraints.Infinity, widthOf))
    }

    /** As many as fit, the larger half from the start: the end, the extension, shows. */
    @Test
    fun a_text_too_long_keeps_its_start_and_its_end() {
        assertEquals("Quar\u2026.pdf", middleCut("Quarterly report.pdf", 90, widthOf))
        assertEquals("Quar\u2026.pdf", middleCut("Quarterly report.pdf", 99, widthOf))
        assertEquals("Q\u2026", middleCut("Quarterly report.pdf", 20, widthOf))
        assertEquals("\u2026", middleCut("Quarterly report.pdf", 5, widthOf))
    }

    /** A character written with two never loses one of them at the cut. */
    @Test
    fun a_character_of_two_halves_is_never_parted() {
        val smile = "\uD83D\uDE00"
        // A smile is two characters: a cut through one keeps neither of its halves, the start's here.
        assertEquals("a\u2026$smile", middleCut("a${smile}cdef$smile", 40, widthOf))
        assertEquals("ab\u2026", middleCut("abcdef$smile", 40, widthOf))
        assertEquals("ab\u2026$smile", middleCut("abcdefg$smile", 50, widthOf))
        // Two kept, one from the start, which is half of a smile: neither of its halves is kept.
        assertEquals("\u2026f", middleCut("${smile}abcdef", 30, widthOf))
    }

    /** A file's long name in a narrow row is heard whole. */
    @Test
    fun a_name_cut_on_the_screen_is_heard_whole() = runComposeUiTest {
        val name = "Quarterly report for the board of directors 2026.pdf"
        setContent { TestTheme { PantrixFileItem(name = name, modifier = Modifier.width(160.dp), tagKey = "a") } }
        val words = onNodeWithTag("FileItem_a").fetchSemanticsNode().children.flatMap { child ->
            child.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text }
        }
        assertTrue(name in words, "heard: $words")
        onNodeWithTag("FileItem_a").assertExists()
        SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
    }
}

private const val CHARACTER = 10
