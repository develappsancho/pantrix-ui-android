package com.pantrixui.android.components.data.datatable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor

/**
 * A group of rows of a [PantrixDataTable], as its `rowGroup` names it for each of them: what the heading over the
 * group's rows says.
 *
 * ```
 * PantrixDataTable(
 *     rows = alerts.sortedByDescending { it.open },
 *     columns = columns,
 *     rowGroup = { if (it.open) DataTableGroup("open", openNow, count = 3) else DataTableGroup("earlier", earlier) }
 * )
 * ```
 *
 * @property key What tells the group from the others, the same in every language: rows that follow one another with
 *   one key stand under one heading, and the heading's automation key is `Group_<key>`.
 * @property header The group's name, as the heading writes it.
 * @property count How many there are in the group, written after its name in the theme's digits. Null writes none. It
 *   is the caller's to say: the rows a table is given may be one page of them.
 */
@Immutable
public data class DataTableGroup(
    public val key: String,
    public val header: String,
    public val count: Int? = null
)

/**
 * Rows of one group that follow one another: what stands under one heading.
 *
 * @property group The group, as the first of the [rows] names it.
 */
@Immutable
internal class GroupRun<T>(
    val group: DataTableGroup,
    val rows: List<T>
)

/**
 * Where a heading stands over [rows], and what stands under it, by the place of its first row. A group whose rows are
 * apart has a heading over each part of them, and rows [groupOf] names no group for have none.
 */
internal fun <T> groupRuns(
    rows: List<T>,
    groupOf: ((row: T) -> DataTableGroup?)?
): Map<Int, GroupRun<T>> {
    if (groupOf == null) return emptyMap()
    val runs = LinkedHashMap<Int, GroupRun<T>>()
    val groups = rows.map(groupOf)
    var start = 0
    while (start < rows.size) {
        val group = groups[start]
        var end = start + 1
        while (end < rows.size && groups[end]?.key == group?.key) end++
        if (group != null) runs[start] = GroupRun(group, rows.subList(start, end).toList())
        start = end
    }
    return runs
}

/** [groupRuns] of [rows], kept until the rows change or a state of the caller's that [groupOf] reads does. */
@Composable
internal fun <T> rememberGroups(
    rows: List<T>,
    groupOf: ((row: T) -> DataTableGroup?)?
): Map<Int, GroupRun<T>> {
    val runs by remember(rows, groupOf) { derivedStateOf { groupRuns(rows, groupOf) } }
    return runs
}

/**
 * The heading over a group's rows, across the table and not moved with its columns: the group's name and how many it
 * holds, or the caller's own [content]. It lies on the table's stripe, so that nobody takes it for a row, and it is
 * none: it is not chosen, pressed or counted, and the keyboard passes it by. A screen reader reads its name and its
 * count together, as a heading.
 *
 * @param run the group, and the rows under the heading.
 * @param below whether rows stand over the heading, which a line then parts from them.
 * @param edge the room at the table's sides besides a cell's own.
 */
@Composable
internal fun <T> GroupHeading(
    look: TableLook,
    run: GroupRun<T>,
    below: Boolean,
    edge: Dp,
    content: (@Composable (group: DataTableGroup, rows: List<T>) -> Unit)?
) {
    Row(
        modifier = Modifier
            .pantrixTestTag(look.tagAsWritten("Group", run.group.key))
            .fillMaxWidth()
            .thenIf(below) { lineAlong(look, top = true, between = true) }
            .background(look.paint.stripe)
            .semantics(mergeDescendants = true) { heading() }
            .heightIn(min = look.groupMinHeight)
            .padding(horizontal = look.style.cellPadding + edge, vertical = look.style.cellVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (content != null) {
            ProvidePantrixContentColor(look.paint.slots) { content(run.group, run.rows) }
            return@Row
        }
        val type = PantrixTheme.typography.label
        PantrixText(
            text = run.group.header,
            // The name gives way, and the count after it is read whole.
            modifier = Modifier.weight(1f, fill = false),
            style = type.copy(fontWeight = FontWeight.SemiBold),
            color = look.paint.ink,
            maxLines = 1
        )
        run.group.count?.let {
            PantrixText(PantrixTheme.strings.number(it), style = type, color = look.paint.quiet, maxLines = 1)
        }
    }
}
