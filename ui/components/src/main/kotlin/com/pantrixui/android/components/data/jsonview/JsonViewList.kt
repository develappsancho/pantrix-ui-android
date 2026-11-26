package com.pantrixui.android.components.data.jsonview

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.AsTallAsItsLines
import com.pantrixui.android.components.data.common.COPY_INSET
import com.pantrixui.android.components.data.common.COPY_ROOM
import com.pantrixui.android.components.data.common.MANY_LINES
import com.pantrixui.android.components.data.common.TALLEST
import com.pantrixui.android.components.data.common.windowRoom
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.flow.first

/**
 * The lines of a view one under another, under a note where the text could not be read. Only the lines on the screen
 * are built.
 *
 * @param toggle what a press on a line that folds asks for.
 * @param select what a press on a line asks for where lines are selected, or null where they are not.
 * @param sideways what scrolls the document from side to side, where its lines do not go on under themselves.
 * @param noteDirection the direction the app is written in. The note is the app's own words and is laid out as they
 *   are, in a document that is laid out from the left.
 */
@Composable
internal fun JsonViewLines(
    document: JsonDocument,
    lines: List<JsonLine>,
    toggle: (JsonLine) -> Unit,
    select: ((JsonLine) -> Unit)?,
    options: JsonViewOptions,
    look: JsonViewLook,
    state: LazyListState,
    sideways: ScrollState,
    noteDirection: LayoutDirection
) {
    val shown by rememberUpdatedState(lines)
    val scope = rememberCoroutineScope()
    val walk = remember(state, scope) { LineWalk(state, scope) }
    val (selected, stop) = rememberStop(lines, walk, options.selectedPath)
    // Whether the focus is on one of the lines. While it is not, Tab comes to a line that is on the screen.
    var inside by remember { mutableStateOf(false) }
    val entry by remember(lines, stop, state) {
        derivedStateOf { lines.entryFor(stop, inside, state.layoutInfo.visibleItemsInfo.map { it.key }) }
    }
    // A list with nothing to scroll takes no drag and no wheel: in a page that scrolls they are the page's.
    val scrolls by remember(state) { derivedStateOf { state.canScrollForward || state.canScrollBackward } }
    // A document of many lines is not built whole where it is told no height: it is no taller than the window, and
    // scrolls. A text that is not JSON has the lines it is written on.
    val long = (document.root?.lineCount ?: lines.size) > MANY_LINES
    val room = if (long) windowRoom(look.style.borderWidth) else TALLEST
    val widest = rememberWidest(document, options.softWrap, look, lines.size)
    val rowWidth = remember(widest) { { widest.pixels.intValue } }
    val fault = document.fault
    // What stands under the button in the view's corner ends before it: the first line, or the note over the lines.
    val underTheButton = (COPY_ROOM + COPY_INSET - look.style.horizontalPadding).coerceAtLeast(0.dp)
    val endRoom = if (options.copyable) underTheButton else 0.dp
    BringWhatWasFound(options.search, before = if (fault == null) 0 else 1, lines = { shown }, state = state)
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .thenIf(!options.softWrap) { horizontalScroll(sideways).keepingTheWidest(widest) }
            .then(AsTallAsItsLines(room))
            .onFocusChanged { inside = it.hasFocus },
        state = state,
        contentPadding = PaddingValues(vertical = look.style.verticalPadding),
        userScrollEnabled = scrolls
    ) {
        if (fault != null) {
            item(key = FAULT, contentType = FAULT) {
                CompositionLocalProvider(LocalLayoutDirection provides noteDirection) {
                    FaultNote(fault, look, endRoom)
                }
            }
        }
        itemsIndexed(
            items = lines,
            key = { _, line -> line.number },
            contentType = { _, line -> line.kind }
        ) { index, line ->
            Line(
                line = line,
                look = look,
                walk = walk,
                isStop = line.number == entry,
                endRoom = if (index == 0 && fault == null) endRoom else 0.dp,
                rowWidth = rowWidth,
                onToggle = {
                    walk.goTo(index, line)
                    toggle(line)
                },
                onKey = { key -> shown.onKey(key, index, walk) { toggle(line) } },
                selected = line.number == selected,
                onSelect = select?.selecting(line, index, walk)
            )
        }
    }
}

/**
 * What selecting [line], at [index] of the lines, asks for: the focus goes to it and it is the stop from then on, as a
 * press on a line that folds makes it, and this is told the line.
 */
private fun ((JsonLine) -> Unit).selecting(
    line: JsonLine,
    index: Int,
    walk: LineWalk
): () -> Unit = {
    walk.goTo(index, line)
    this(line)
}

/**
 * The number of the line of [path] among [lines], the one that is shown selected, or null where no line is, or its
 * value is folded away or nowhere; and the number of the line Tab stops on: the one the [walk] stopped on last, or
 * the selected one before the focus has been in the document.
 */
@Composable
private fun rememberStop(
    lines: List<JsonLine>,
    walk: LineWalk,
    path: String?
): Pair<Int?, Int> {
    val selected = remember(lines, path) {
        path?.let { wanted -> lines.firstOrNull { it.walked && it.path == wanted }?.number }
    }
    val stop = remember(lines, walk.stop, selected) {
        lines.stopFor(if (walk.stop == NO_LINE) selected ?: NO_LINE else walk.stop)
    }
    return selected to stop
}

/**
 * How wide the lines of a document that scrolls sideways are together: the widest they have been, kept while they
 * are scrolled out and in.
 *
 * @property lines How many lines the document showed when it was last looked at.
 * @property pixels That width, which no line is narrower than: a state the lines are measured by.
 * @property viewport How wide the view was that the lines were last measured in, in pixels.
 */
private class Widest(
    var lines: Int
) {
    val pixels = mutableIntStateOf(0)
    var viewport = NOT_MEASURED
}

/**
 * The widest the lines have been. It starts again with another [document], with whatever else makes a line of the
 * same words another width, and when lines are folded away: a line that is no longer among the [lineCount] shown may
 * have been the widest, and the width is learned again from the lines that are left.
 */
@Composable
private fun rememberWidest(
    document: JsonDocument,
    softWrap: Boolean,
    look: JsonViewLook,
    lineCount: Int
): Widest {
    val widest = remember(document, softWrap, look.style, look.digits) { Widest(lineCount) }
    LaunchedEffect(lineCount) {
        if (lineCount < widest.lines) widest.pixels.intValue = 0
        widest.lines = lineCount
    }
    return widest
}

/**
 * Keeps in [widest] how wide what it is set on is, in pixels: the lines of a document that scrolls sideways. No line
 * is narrower than that, so the lines stay as wide together while the widest of them is scrolled away. It looks each
 * time the lines are measured, not only when their width becomes another: a width that was forgotten when lines were
 * folded away is learned again from lines that are as wide together as before.
 *
 * In a view of another width than the lines were last measured in, they start again from their own widths: a view
 * that was made narrower is not scrolled sideways across the room it had before. The lines on the screen were
 * measured for the other width and are not measured again in the same pass, so nothing is learned from them: they
 * are in the next.
 */
private fun Modifier.keepingTheWidest(widest: Widest): Modifier = layout { measurable, constraints ->
    val another = widest.viewport != NOT_MEASURED && widest.viewport != constraints.minWidth
    widest.viewport = constraints.minWidth
    val placeable = measurable.measure(constraints)
    widest.pixels.intValue = if (another) 0 else placeable.width
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * Brings the first line that shows what a search found on the screen, each time the search becomes another: in a
 * view that scrolls in its own height, where that line may be thousands of lines on. A view that is as tall as its
 * lines has them all on the page, and the page is its owner's to scroll.
 *
 * @param before how many things the list holds over the lines: the note over a text that is not JSON.
 */
@Composable
private fun BringWhatWasFound(
    search: String,
    before: Int,
    lines: () -> List<JsonLine>,
    state: LazyListState
) {
    val language = PantrixTheme.locale.language
    LaunchedEffect(search, language) {
        val all = lines()
        val first = all.indexOfFirst { it.matches(search, language) }
        if (first < 0) return@LaunchedEffect
        // Where an effect starts before its frame is laid out, as on Android, the list still has the lines of the
        // search before, and what this one opened is not among them: it is asked once it holds these lines.
        snapshotFlow { state.layoutInfo.totalItemsCount }.first { it == all.size + before }
        if (!state.shows(first + before)) state.scrollToItem(first + before)
    }
}

/** Whether the whole of what is at [index] of this list is on the screen: a line the view's foot cuts is not. */
private fun LazyListState.shows(index: Int): Boolean {
    val info = layoutInfo
    return info.visibleItemsInfo.any { item ->
        item.index == index && item.offset >= info.viewportStartOffset &&
            item.offset + item.size <= info.viewportEndOffset
    }
}

/**
 * What a [key] pressed on the line at [index] of these lines does, and whether the key was the document's. An arrow
 * that folds or unfolds the line does that, which [toggle] is; any other of the document's keys sends the focus where
 * it goes, or nowhere at the end of its way. Such a key is taken all the same: the focus does not leave the document
 * for whatever lies beside it.
 */
private fun List<JsonLine>.onKey(
    key: Key,
    index: Int,
    walk: LineWalk,
    toggle: () -> Unit
): Boolean {
    val line = getOrNull(index) ?: return false
    return when {
        line.isFoldedBy(key) -> true.also { toggle() }
        key.walksADocument() -> true.also { walkTo(key, index)?.let { to -> walk.goTo(to, this[to]) } }
        else -> false
    }
}

/** The width of a view that has measured nothing yet: no width a view can have. */
private const val NOT_MEASURED = -1
