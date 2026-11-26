package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.data.pagination.PantrixPagination
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A control a press can choose shows it while a mouse's pointer is over it, with a faint cover of its own colour, and
 * the cover goes with the pointer. What a press would not change, the chosen segment and the page on screen, takes
 * none.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PointerOverTest {
    @Test
    fun a_pointer_over_a_control_lays_a_cover_on_it_that_goes_with_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip(label = "Kotlin", onClick = {}, tagKey = "kotlin")
                    PantrixSegmentButton(SORTS, selected = "newest", onSelect = {}, tagKey = "sort")
                    PantrixTabs(
                        tabs = listOf(TabItem("One", tagKey = "one"), TabItem("Two", tagKey = "two")),
                        selectedIndex = 0,
                        onSelect = {},
                        tagKey = "mail"
                    )
                    PantrixCard(onClick = {}, tagKey = "order") { PantrixText(text = "Order 1043") }
                    PantrixCheckbox(checked = false, onCheckedChange = {}, label = "Terms", tagKey = "terms")
                    PantrixPagination(page = 2, pageCount = 3, onPageChange = {}, tagKey = "pages")
                    // Out of every control's way: where the pointer goes to leave them.
                    PantrixText(text = "Away", tagKey = "away")
                }
            }
        }
        listOf(
            "Chip_kotlin",
            "SegmentButton_sort.Segment_nearest",
            "Tabs_mail.Tab_two",
            "Card_order",
            "Checkbox_terms",
            "Pagination_pages.Page_1"
        ).forEach { tag -> assertTrue(coveredUnderAPointer(tag), "$tag under a pointer") }
        listOf("SegmentButton_sort.Segment_newest", "Pagination_pages.Page_2").forEach { tag ->
            assertFalse(coveredUnderAPointer(tag), "$tag, which a press would not change, under a pointer")
        }
    }

    /** Whether the node tagged [tag] is drawn otherwise under a pointer, and as it was once the pointer has left. */
    private fun ComposeUiTest.coveredUnderAPointer(tag: String): Boolean {
        val before = drawnAs(tag)
        onNodeWithTag(tag).performMouseInput { moveTo(center) }
        waitForIdle()
        val under = drawnAs(tag)
        onNodeWithTag("Text_away").performMouseInput { moveTo(center) }
        waitForIdle()
        assertTrue(before.sameAs(drawnAs(tag)), "$tag is drawn as it was once the pointer has left")
        return !before.sameAs(under)
    }

    private fun PixelMap.sameAs(other: PixelMap): Boolean = width == other.width &&
        height == other.height &&
        (0 until height).all { y -> (0 until width).all { x -> this[x, y] == other[x, y] } }

    private companion object {
        val SORTS = listOf(
            SegmentOption("newest", "Newest", tagKey = "newest"),
            SegmentOption("nearest", "Nearest", tagKey = "nearest")
        )
    }
}
