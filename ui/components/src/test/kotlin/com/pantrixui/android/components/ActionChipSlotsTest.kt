package com.pantrixui.android.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * An action chip's own slots: a quieter word in the icon's place before its label, and what follows the label before
 * the remove button. The word is as wide as it is, and not cut to an icon's size.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ActionChipSlotsTest {
    /**
     * The word stands before the label at the icon's room, whole; the count follows the label at the same room, and
     * the remove button after it. A screen reader hears the words in their order, and the remove button by itself.
     */
    @Test
    fun a_word_stands_before_the_label_and_a_count_after_it_before_the_remove_button() = runComposeUiTest {
        var removed = 0
        setContent {
            TestTheme {
                PantrixChip(
                    label = "device_brand = Samsung",
                    onClick = null,
                    leadingIcon = PantrixIcons.Star,
                    onRemove = { removed++ },
                    leading = { PantrixText("where") },
                    trailing = { PantrixText("12") },
                    tagKey = "filter"
                )
            }
        }
        val style = ChipStyle.preset
        val chip = bounds("Chip_filter")
        val word = textBounds("where")
        val label = textBounds("device_brand = Samsung")
        val count = textBounds("12")
        val remove = bounds("ChipRemove_filter")
        assertEquals(style.iconPadding, word.left - chip.left, "before the word")
        assertEquals(style.iconPadding, label.left - word.right, "between the word and the label")
        val whole = onNode(hasText("where") and hasAnyAncestor(hasTestTag("Chip_filter")), useUnmergedTree = true)
            .textLayout()
            .multiParagraph
            .intrinsics
            .maxIntrinsicWidth
        assertTrue(word.right - word.left >= with(density) { whole.toDp() }, "the word is whole")
        assertEquals(style.iconPadding, count.left - label.right, "between the label and the count")
        assertTrue(remove.left >= count.right, "the remove button after the count")
        onNodeWithTag("Chip_filter").assertTextEquals("where", "device_brand = Samsung", "12")
        onNodeWithTag("ChipRemove_filter").performClick()
        assertEquals(1, removed)
    }

    /**
     * In [TOLD_APART]: the word and the count are in the icon's quieter colour, the theme's secondary text, and the
     * label in its primary text.
     */
    @Test
    fun the_word_and_the_count_take_the_quieter_colour() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixChip(
                    label = "device_brand = Samsung",
                    onClick = {},
                    onRemove = {},
                    leading = { PantrixText("where") },
                    trailing = { PantrixText("12") },
                    tagKey = "filter"
                )
            }
        }
        assertEquals(TOLD_APART.textSecondary, inkOf("where", within = "Chip_filter"))
        assertEquals(TOLD_APART.textPrimary, inkOf("device_brand = Samsung", within = "Chip_filter"))
        assertEquals(TOLD_APART.textSecondary, inkOf("12", within = "Chip_filter"))
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = rectOf(onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot)

    private fun ComposeUiTest.textBounds(text: String): DpRect = rectOf(
        onNode(hasText(text) and hasAnyAncestor(hasTestTag("Chip_filter")), useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
    )

    private fun ComposeUiTest.rectOf(rect: Rect): DpRect = with(density) {
        DpRect(rect.left.toDp(), rect.top.toDp(), rect.right.toDp(), rect.bottom.toDp())
    }
}
