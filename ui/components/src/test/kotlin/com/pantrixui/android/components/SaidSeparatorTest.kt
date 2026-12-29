package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.data.treeview.PantrixTreeView
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.date.elasticdatepicker.PantrixAutoRefresh
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.timetextfield.PantrixTimeTextField
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a component tells TalkBack in several parts is parted by the mark of its language: the Arabic comma in Arabic,
 * whose voices make no pause at a Latin one.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SaidSeparatorTest {
    @Test
    fun a_field_and_a_destination_part_their_words_by_the_language_s_mark() = runComposeUiTest {
        show {
            PantrixTimeTextField(value = null, onValueChange = {}, contentDescription = "الوقت")
            PantrixNavigationBar(
                items = listOf(
                    NavigationItem("inbox", "الوارد", PantrixIcons.Inbox, badge = ItemBadge("٣ جديدة", count = 3))
                ),
                selected = "inbox",
                onSelect = {},
                tagKey = "main"
            )
        }
        assertPartedInArabic(least = 2)
    }

    /** The amount and the unit of the refresh in the quick menu. */
    @Test
    fun the_elastic_picker_parts_its_words_by_the_language_s_mark() = runComposeUiTest {
        show {
            PantrixElasticDatePicker(
                range = PantrixTimeRange(Relative(-15, Minutes), Now),
                onRangeChange = {},
                autoRefresh = PantrixAutoRefresh(every = 5),
                onAutoRefreshChange = {},
                tagKey = "range"
            )
        }
        onNodeWithTag("ElasticDatePicker_range.Button_quick_menu").performClick()
        assertPartedInArabic(least = 2)
    }

    @Test
    fun a_table_and_the_trees_part_their_words_by_the_language_s_mark() = runComposeUiTest {
        show {
            PantrixDataTable(
                rows = listOf("ا" to "ب"),
                columns = listOf(
                    DataTableColumn.text(key = "a", header = "الاسم", sortable = true) { it.first },
                    DataTableColumn.text(key = "b", header = "المدينة", sortable = true) { it.second }
                ),
                modifier = Modifier.width(400.dp).height(120.dp),
                rowKey = { it.first },
                sort = listOf(DataTableSort("a"), DataTableSort("b")),
                onSortChange = {}
            )
            PantrixTreeView(
                nodes = listOf(TreeNode("src", "المصدر", children = listOf(TreeNode("main", "الرئيسي")))),
                expanded = emptySet(),
                onExpandedChange = {}
            )
            PantrixJsonView(json = """{"a": [1, 2]}""", expandedDepth = 1)
            PantrixGraph(
                nodes = listOf(GraphNode("a", "ا"), GraphNode("b", "ب")),
                links = listOf(GraphLink("a", "b")),
                modifier = Modifier.width(400.dp).height(200.dp)
            ) { PantrixText(it.label) }
        }
        assertPartedInArabic(least = 5)
    }

    private fun ComposeUiTest.show(content: @Composable () -> Unit) {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Column { content() } } }
    }

    /** Of all that is said and not shown nothing is parted by a Latin comma, and [least] or more by an Arabic one. */
    private fun ComposeUiTest.assertPartedInArabic(least: Int) {
        waitForIdle()
        val said = onAllNodes(SemanticsMatcher("any node") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                    listOfNotNull(node.config.getOrNull(SemanticsProperties.StateDescription))
            }
        assertEquals(emptyList(), said.filter { ", " in it }, "parted by a Latin comma")
        val parted = said.filter { "، " in it }
        assertTrue(parted.size >= least, "$least or more in several parts: $parted")
    }
}
