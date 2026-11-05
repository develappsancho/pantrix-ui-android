package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.filedrop.PantrixFileItem
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A file's row: its name, its size as the language writes one, or what went wrong in its place; its remove button,
 * named for the file and reported; how far it is sent, as a screen reader hears a bar; and its height.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FileItemTest {
    /** The row says the file's name and its size, as one thing, in the language's writing. */
    @Test
    fun a_row_says_the_name_and_the_size_as_one_thing() = runComposeUiTest {
        setContent { Item(size = 1_234) }
        assertEquals(listOf(NAME, "1.2 KB"), wordsOf(ROW_WORDS))
        onNodeWithTag(ROW).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    @Test
    fun the_size_is_written_in_the_language_s_way() = runComposeUiTest {
        setContent { Item(size = 1_234, locale = PantrixLocale.Turkish) }
        onNodeWithText("1,2 KB", useUnmergedTree = true).assertExists()
    }

    /** What went wrong stands in the size's place, and a screen reader hears it as the error. */
    @Test
    fun an_error_stands_in_the_size_s_place_and_is_said_as_the_error() = runComposeUiTest {
        setContent { Item(size = 1_234, error = "Too large") }
        assertEquals(listOf(NAME, "Too large"), wordsOf(ROW_WORDS))
        onNode(hasErrorOf("Too large")).assertExists()
    }

    /** A row of no size and no error says its name alone. */
    @Test
    fun a_row_of_no_size_says_its_name_alone() = runComposeUiTest {
        setContent { Item() }
        assertEquals(listOf(NAME), wordsOf(ROW_WORDS))
    }

    /** The remove button is named for the file, runs what it is given and is reported once, in the row's tag. */
    @Test
    fun the_remove_button_is_named_for_the_file_and_reported() = runComposeUiTest {
        var removed = 0
        val analytics = RecordingAnalytics()
        setContent { Item(onRemove = { removed++ }, analytics = analytics) }
        onNodeWithTag(REMOVE).assertContentDescriptionEquals("Remove $NAME").performClick()
        assertEquals(1, removed)
        assertEquals(
            listOf(PantrixUiEvent("IconButton", "click", REMOVE, screen = ROW, props = mapOf("variant" to "Text"))),
            analytics.events
        )
    }

    /** A row given nothing to do on removal has no button. */
    @Test
    fun a_row_with_nothing_to_do_on_removal_has_no_button() = runComposeUiTest {
        setContent { Item(onRemove = null) }
        assertEquals(0, onAllNodesWithTag(REMOVE).fetchSemanticsNodes().size)
    }

    /** A row that cannot be changed has a button that cannot be pressed. */
    @Test
    fun a_row_that_is_not_enabled_has_a_button_that_cannot_be_pressed() = runComposeUiTest {
        var removed = 0
        setContent { Item(onRemove = { removed++ }, enabled = false) }
        onNodeWithTag(REMOVE).assertIsNotEnabled().performClick()
        assertEquals(0, removed)
    }

    /** How far the file is sent is a bar a screen reader hears, from nought to one, and never past them. */
    @Test
    fun how_far_a_file_is_sent_is_a_bar_from_nought_to_one() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFileItem(name = "a", progress = 0.4f, tagKey = "a")
                PantrixFileItem(name = "b", progress = 1.7f, tagKey = "b")
                PantrixFileItem(name = "c", progress = -1f, tagKey = "c")
                PantrixFileItem(name = "d", tagKey = "d")
            }
        }
        onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.4f, 0f..1f)), useUnmergedTree = true).assertExists()
        onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1f, 0f..1f)), useUnmergedTree = true).assertExists()
        onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0f, 0f..1f)), useUnmergedTree = true).assertExists()
        val bars = onAllNodes(BAR, useUnmergedTree = true)
        assertEquals(3, bars.fetchSemanticsNodes().size, "a row with no progress has no bar")
    }

    /** The bar fills from the start of the reading direction: the left in English. */
    @Test
    fun the_bar_fills_from_the_left_in_a_left_to_right_language() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixFileItem(name = NAME, modifier = Modifier.width(WIDTH), progress = 0.25f, tagKey = KEY)
            }
        }
        val drawn = onNode(BAR, useUnmergedTree = true).captureToImage().toPixelMap()
        assertTrue(drawn[2, drawn.height / 2].isCloseTo(TOLD_APART.primary.color), "the left is filled")
        assertTrue(drawn[drawn.width - 3, drawn.height / 2].isCloseTo(TOLD_APART.primary.container), "the right is not")
    }

    /** In a right-to-left language the bar fills from the right. */
    @Test
    fun the_bar_fills_from_the_right_in_a_right_to_left_language() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PantrixFileItem(name = NAME, modifier = Modifier.width(WIDTH), progress = 0.25f, tagKey = KEY)
                }
            }
        }
        val drawn = onNode(BAR, useUnmergedTree = true).captureToImage().toPixelMap()
        assertTrue(drawn[drawn.width - 3, drawn.height / 2].isCloseTo(TOLD_APART.primary.color), "the right is filled")
        assertTrue(drawn[2, drawn.height / 2].isCloseTo(TOLD_APART.primary.container), "the left is not")
    }

    /** A row fills the width it is given. */
    @Test
    fun a_row_fills_its_width() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(WIDTH)) { PantrixFileItem(name = NAME, tagKey = KEY) } } }
        val row = onNodeWithTag(ROW).getUnclippedBoundsInRoot()
        assertEquals(WIDTH, row.right - row.left)
    }

    /** A row is as tall as a list's row on a phone: 56dp. */
    @Test
    fun a_row_is_as_tall_as_a_list_s_row() = runComposeUiTest {
        setContent { TestTheme { PantrixFileItem(name = NAME, tagKey = "phone") } }
        val phone = onNodeWithTag("FileItem_phone").getUnclippedBoundsInRoot()
        assertEquals(56.dp, phone.bottom - phone.top)
    }

    @Composable
    private fun Item(
        size: Long? = null,
        error: String? = null,
        onRemove: (() -> Unit)? = {},
        enabled: Boolean = true,
        locale: PantrixLocale = PantrixLocale.English,
        analytics: PantrixAnalytics = PantrixAnalytics.NoOp
    ) {
        TestTheme(locale = locale, analytics = analytics) {
            PantrixFileItem(
                name = NAME,
                size = size,
                onRemove = onRemove,
                error = error,
                enabled = enabled,
                tagKey = KEY
            )
        }
    }

    /** The words of the row's merged words, as a screen reader reads them. */
    private fun ComposeUiTest.wordsOf(matcher: SemanticsMatcher): List<String> =
        onNode(matcher).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    private fun hasErrorOf(words: String) = SemanticsMatcher.expectValue(SemanticsProperties.Error, words)
}

private const val KEY = "report"
private const val NAME = "report.pdf"
private const val ROW = "FileItem_report"
private const val REMOVE = "FileItem_report.IconButton_remove"
private val WIDTH = 300.dp

/** A progress bar. */
private val BAR = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)

/** The node that holds the row's words: the one that says the name. */
private val ROW_WORDS = SemanticsMatcher("the row's words") { node ->
    node.config.getOrNull(SemanticsProperties.Text)?.any { it.text == NAME } == true
}
