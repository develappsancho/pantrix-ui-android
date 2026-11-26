package com.pantrixui.android.components.container.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy
import kotlin.math.roundToInt

/**
 * One thing a row that folds holds: a page's action, a toolbar's button, a status bar's text.
 *
 * @property key what names it in the row and in the menu: the same in every language, one to a row.
 * @property priority how long it stays in the row: the lowest folds first, and of two alike the later one.
 * @property forms how many forms it can be drawn in, widest first: a button with words and an icon has two, the words
 *   and the icon alone. Room runs short, and it takes its narrower forms before anything folds.
 * @property divider whether it is a line between two groups: shown only between two things shown, and never folded.
 * @property alwaysFolded whether it is in the menu whatever the room.
 * @property content draws it in a form, `0` its widest. Where `probe` is true it is a copy that is only measured: it is
 *   given no tag, since a screen reader and a test never meet it.
 */
@Immutable
internal class FoldEntry(
    val key: String,
    val priority: Int = 0,
    val forms: Int = 1,
    val divider: Boolean = false,
    val alwaysFolded: Boolean = false,
    val content: @Composable (form: Int, probe: Boolean) -> Unit
)

/**
 * What a row shows: the form of each entry it shows, by its key, the keys of the entries folded, in order, and whether
 * the "…" button stands: where anything is folded, or the menu has rows of its own.
 */
internal class FoldPlan(
    val forms: Map<String, Int>,
    val folded: List<String>,
    val menu: Boolean
)

/**
 * Which of [start] and [end] a row of [room] shows, and in which form, the "…" button [more] wide standing after them
 * where anything is folded or the menu has rows of its own ([ownMenu]).
 *
 * The entries keep their widest forms while they fit. Where they do not, they give way one at a time in one order, the
 * lowest priority first and of two alike the later one: an entry takes its narrower forms one step at a time, and
 * where even its narrowest is too wide it folds into the menu, before the next entry gives up anything. So an entry of
 * a higher priority keeps its words while one of a lower priority has room to give. A divider is shown only between two
 * entries shown, and once between them.
 *
 * @param widths each entry's width in each of its forms, by its key; a divider's in its one form.
 * @param between the room between two things side by side.
 */
@Suppress("LongParameterList") // What a fold is worked out from: the two groups, their widths, the room and the menu.
internal fun planFolding(
    start: List<FoldEntry>,
    end: List<FoldEntry>,
    widths: Map<String, List<Int>>,
    room: Int,
    between: Int,
    more: Int,
    ownMenu: Boolean
): FoldPlan {
    val all = start + end
    val fold = Fold(start, end, widths, between, more, ownMenu)
    val order = all.withIndex()
        .filter { (_, entry) -> entry.key in fold.forms }
        .sortedWith(compareBy({ it.value.priority }, { -it.index }))
        .map { it.value }
    fold.settle(order, room)
    val folded = all.filter { !it.divider && it.key !in fold.forms }.map { it.key }
    return FoldPlan(fold.forms, folded, menu = folded.isNotEmpty() || ownMenu)
}

/** The forms of a row's entries while what it shows is worked out, by key: an entry that is not there is folded. */
private class Fold(
    private val start: List<FoldEntry>,
    private val end: List<FoldEntry>,
    private val widths: Map<String, List<Int>>,
    private val between: Int,
    private val more: Int,
    private val ownMenu: Boolean
) {
    val forms: MutableMap<String, Int> =
        (start + end).filter { !it.divider && !it.alwaysFolded }.associateTo(mutableMapOf()) { it.key to 0 }

    private val entries = (start + end).count { !it.divider }

    /**
     * Makes the entries of [order] give way one after another, each narrowed a step at a time and then folded, until
     * the row fits in [room].
     */
    fun settle(
        order: List<FoldEntry>,
        room: Int
    ) {
        if (fits(room)) return
        order.firstOrNull { entry -> narrowed(entry, room) || folded(entry, room) }
    }

    /** Whether [entry], folded into the menu, makes the row fit. */
    private fun folded(
        entry: FoldEntry,
        room: Int
    ): Boolean {
        forms.remove(entry.key)
        return fits(room)
    }

    /** Whether [entry], taking its narrower forms one by one, makes the row fit. */
    private fun narrowed(
        entry: FoldEntry,
        room: Int
    ): Boolean {
        while (forms.getValue(entry.key) < entry.forms - 1) {
            forms[entry.key] = forms.getValue(entry.key) + 1
            if (fits(room)) return true
        }
        return false
    }

    private fun fits(room: Int): Boolean {
        val folding = ownMenu || forms.size < entries
        val parts = listOf(widthOf(start), widthOf(end), if (folding) more else 0).filter { it > 0 }
        return parts.sum() + between * (parts.size - 1).coerceAtLeast(0) <= room
    }

    private fun widthOf(group: List<FoldEntry>): Int {
        val shown = shownOf(group, forms.keys)
        val sum = shown.sumOf { entry -> widths.getValue(entry.key)[forms[entry.key] ?: 0] }
        return sum + between * (shown.size - 1).coerceAtLeast(0)
    }
}

/**
 * What of [group] a row draws while the entries [shown] are in it: those, and each divider that has one of them on
 * either side of it and is not the second of two in a row.
 */
internal fun shownOf(
    group: List<FoldEntry>,
    shown: Set<String>
): List<FoldEntry> {
    val drawn = mutableListOf<FoldEntry>()
    var afterAnEntry = false
    group.forEachIndexed { index, entry ->
        if (entry.divider) {
            val anEntryAfter = group.drop(index + 1).any { !it.divider && it.key in shown }
            if (afterAnEntry && anEntryAfter) {
                drawn += entry
                afterAnEntry = false
            }
        } else if (entry.key in shown) {
            drawn += entry
            afterAnEntry = true
        }
    }
    return drawn
}

/**
 * A row of [start] and [end] that folds what has no room into a menu: the entries take their narrower forms and then
 * go into the menu by their priority ([planFolding]), and [more], the "…" button with its menu of the keys folded,
 * stands after [end]. [trailing] stands after it whatever the room.
 *
 * The row is as wide as what it shows; where [end] has entries it is as wide as it may be, [start] at its start and
 * [end] at its end. Its entries take no more than [share] of its width, so that what stands beside it keeps the rest.
 *
 * @param ownMenu whether the menu has rows of its own, so that [more] stands whatever is folded.
 * @param onPlan told what the row shows each time it is laid out, as a toolbar's keyboard moves among what is shown.
 */
@Suppress("LongParameterList") // A row's groups, its menu and its room, each the caller's.
@Composable
internal fun FoldingRow(
    start: List<FoldEntry>,
    end: List<FoldEntry>,
    gap: Dp,
    more: @Composable (folded: List<String>, probe: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    ownMenu: Boolean = false,
    share: Float = 1f,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onPlan: ((FoldPlan) -> Unit)? = null
) {
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val between = gap.roundToPx()
        val tail = trailing?.let { row ->
            subcompose(FoldSlot.Trailing) { Row(verticalAlignment = Alignment.CenterVertically, content = row) }
                .single()
                .measure(loose)
        }
        val all = start + end
        val widths = probedWidths(all, loose)
        val moreWidth = if (all.any { !it.divider } || ownMenu) {
            probedWidth(FoldSlot.MoreProbe, loose) { more(emptyList(), true) }
        } else {
            0
        }
        val room = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth * share).roundToInt() - (tail?.let { it.width + between } ?: 0)
        } else {
            Int.MAX_VALUE
        }
        val plan = planFolding(start, end, widths, room, between, moreWidth, ownMenu)
        onPlan?.invoke(plan)
        val menu = if (plan.menu) {
            subcompose(FoldSlot.More) { more(plan.folded, false) }.single().measure(loose)
        } else {
            null
        }
        placed(
            head = shownPlaceables(start, plan, loose),
            after = shownPlaceables(end, plan, loose) + listOfNotNull(menu, tail),
            spread = end.isNotEmpty(),
            between = between,
            constraints = constraints
        )
    }
}

/**
 * Each entry's width in each of its forms, measured as a copy that is never placed: what has no room is not in the
 * row at all, and is found only in the menu.
 */
private fun SubcomposeMeasureScope.probedWidths(
    all: List<FoldEntry>,
    loose: Constraints
): Map<String, List<Int>> = all.associate { entry ->
    entry.key to List(if (entry.alwaysFolded) 0 else entry.forms) { form ->
        probedWidth(FoldSlot.Probe(entry.key, form), loose) { entry.content(form, true) }
    }
}

/** The width of [content] drawn as a [Probe] in the composition [slot]. */
private fun SubcomposeMeasureScope.probedWidth(
    slot: FoldSlot,
    loose: Constraints,
    content: @Composable () -> Unit
): Int = subcompose(slot) { Probe(content) }.single().measure(loose).width

/** The entries of [group] the [plan] shows, each composed in its form and measured. */
private fun SubcomposeMeasureScope.shownPlaceables(
    group: List<FoldEntry>,
    plan: FoldPlan,
    loose: Constraints
): List<Placeable> = shownOf(group, plan.forms.keys).map { entry ->
    val form = plan.forms[entry.key] ?: 0
    subcompose(FoldSlot.Shown(entry.key)) { entry.content(form, false) }.single().measure(loose)
}

/**
 * The row laid out: [head] from its start and [after] after it, or at its end where the row is to [spread] across
 * the width it may have, each in the middle of the row's height.
 */
private fun SubcomposeMeasureScope.placed(
    head: List<Placeable>,
    after: List<Placeable>,
    spread: Boolean,
    between: Int,
    constraints: Constraints
): MeasureResult {
    fun widthOf(row: List<Placeable>) = row.sumOf { it.width } + between * (row.size - 1).coerceAtLeast(0)
    val needed = listOf(widthOf(head), widthOf(after)).filter { it > 0 }
        .let { it.sum() + between * (it.size - 1).coerceAtLeast(0) }
    val width = (if (spread && constraints.hasBoundedWidth) maxOf(needed, constraints.maxWidth) else needed)
        .coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = (head + after).maxOfOrNull { it.height }?.coerceAtLeast(constraints.minHeight)
        ?: constraints.minHeight
    return layout(width, height) {
        var x = 0
        head.forEach { placeable ->
            placeable.placeRelative(x, (height - placeable.height) / 2)
            x += placeable.width + between
        }
        x = if (spread) width - widthOf(after) else x
        after.forEach { placeable ->
            placeable.placeRelative(x, (height - placeable.height) / 2)
            x += placeable.width + between
        }
    }
}

/**
 * A copy of what a row shows, which is measured and never placed: a screen reader, a test and the diagnostics never
 * meet it. Its tags are off, so that the app's own item, whose tags the row does not know, is not counted twice.
 */
@Composable
private fun Probe(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalTestTagPolicy provides TestTagPolicy.Off,
        LocalPantrixDiagnostics provides PantrixDiagnostics.Off
    ) {
        Box(Modifier.clearAndSetSemantics {}) { content() }
    }
}

/** The compositions of a row that folds. */
private sealed interface FoldSlot {
    /** What stands after the row whatever the room. */
    data object Trailing : FoldSlot

    /** The copy of the "…" button that is measured. */
    data object MoreProbe : FoldSlot

    /** The "…" button with its menu. */
    data object More : FoldSlot

    /** The copy of an entry in one of its forms that is measured. */
    data class Probe(val key: String, val form: Int) : FoldSlot

    /** An entry shown in the row. */
    data class Shown(val key: String) : FoldSlot
}
