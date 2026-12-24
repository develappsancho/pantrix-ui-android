package com.pantrixui.android.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.filedrop.PantrixFileItem
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A name on one line with less room than it needs is cut in its middle, or at its start, so that its end, a file's
 * extension, still shows. TalkBack hears it whole.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MiddleCutTest {
    /** A file's long name in a narrow row keeps its two ends, and is heard whole. */
    @Test
    fun a_file_s_name_is_cut_in_its_middle_and_heard_whole() = runComposeUiTest {
        setContent { TestTheme { PantrixFileItem(name = NAME, modifier = Modifier.width(160.dp), tagKey = "a") } }
        val words = onNodeWithTag("FileItem_a").fetchSemanticsNode().children.flatMap { child ->
            child.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text }
        }
        assertTrue(NAME in words, "heard: $words")
        val cut = onNodeWithText(NAME, useUnmergedTree = true).textLayout()
        assertEquals(TextOverflow.MiddleEllipsis, cut.layoutInput.overflow)
        assertEquals(1, cut.lineCount)
        assertTrue(cut.isLineEllipsized(0), "the name is not cut")
    }

    /** A text says for itself where it is cut: at its start, a path keeps the folder it ends in. */
    @Test
    fun a_text_is_cut_where_it_says() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixText(
                    text = NAME,
                    modifier = Modifier.width(160.dp),
                    overflow = TextOverflow.StartEllipsis,
                    maxLines = 1,
                    tagKey = "path"
                )
            }
        }
        val cut = onNodeWithTag("Text_path").textLayout()
        assertEquals(TextOverflow.StartEllipsis, cut.layoutInput.overflow)
        assertTrue(cut.isLineEllipsized(0), "the text is not cut")
    }
}

private const val NAME = "Quarterly report for the board of directors 2026.pdf"
