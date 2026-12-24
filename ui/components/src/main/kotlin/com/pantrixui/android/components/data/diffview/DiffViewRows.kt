package com.pantrixui.android.components.data.diffview

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.AsTallAsItsLines
import com.pantrixui.android.components.data.common.CodeWidth
import com.pantrixui.android.components.data.common.MANY_LINES
import com.pantrixui.android.components.data.common.SelectableCode
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.data.common.TALLEST
import com.pantrixui.android.components.data.common.TabRoom
import com.pantrixui.android.components.data.common.digitsWidth
import com.pantrixui.android.components.data.common.forLines
import com.pantrixui.android.components.data.common.rememberTabRoom
import com.pantrixui.android.components.data.common.scrolledByKeys
import com.pantrixui.android.components.data.common.scrollsSideways
import com.pantrixui.android.components.data.common.signsWidth
import com.pantrixui.android.components.data.common.windowRoom
import com.pantrixui.android.components.elements.scrollbar.ScrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.components.elements.scrollbar.span
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.launch

/**
 * What every row of a comparison view is drawn with.
 *
 * @property type The theme's code type as the lines set it: each line of text as tall as the type's line height.
 * @property softWrap Whether a line too long for its column goes on under itself.
 * @property digits How wide the widest line number is, or nothing where the lines carry no numbers.
 * @property sign How wide the wider of the two signs is, − and +.
 * @property tabs How a tab is laid out, four spaces wide ([rememberTabRoom]).
 * @property unified Whether the two texts are set out in one column.
 * @property reading The direction the app is written in, for the view's own words: a row of folded lines, the titles.
 */
@Immutable
@Suppress("LongParameterList") // Built in one place, by the view, and read by every row.
internal class DiffLook(
    val style: DiffViewStyle,
    val paint: DiffViewPaint,
    val type: TextStyle,
    val tag: String?,
    val tagKey: String?,
    val softWrap: Boolean,
    val digits: Dp,
    val sign: Dp,
    val tabs: TabRoom,
    val unified: Boolean,
    val reading: LayoutDirection
) {
    /** How many numbers a row of a column carries: a side's side by side, both sides' in one column, or none. */
    val numbers: Int
        get() = when {
            digits == 0.dp -> 0
            unified -> 2
            else -> 1
        }

    /** How far from a column's start its words start: past its side's room, the numbers and the sign, a gap each. */
    val codeStart: Dp get() = style.horizontalPadding + (digits + style.gutterGap) * numbers + sign + style.gutterGap

    /** The tag of a part of the view: a row by its key, a row of folded lines, the titles. */
    @Composable
    fun tagOf(
        part: String,
        key: String
    ): String = rememberPartTestTag(tag, tagKey, part = part, key = key)
}

/** What the rows of a view of [content] are drawn with, kept while nothing of it changes. */
@Composable
@Suppress("LongParameterList") // Everything the rows are drawn with, gathered once.
internal fun rememberDiffLook(
    style: DiffViewStyle,
    paint: DiffViewPaint,
    tag: String?,
    tagKey: String?,
    options: DiffOptions,
    content: DiffContent,
    unified: Boolean
): DiffLook {
    val code = PantrixTheme.typography.code
    val type = remember(code) { code.forLines() }
    val digits = digitsWidth(content.lastNumber, type, options.lineNumbers)
    val sign = signsWidth(SIGNS, type)
    val tabs = rememberTabRoom(type)
    val reading = LocalLayoutDirection.current
    return remember(style, paint, type, tag, tagKey, options.softWrap, digits, sign, tabs, unified, reading) {
        DiffLook(style, paint, type, tag, tagKey, options.softWrap, digits, sign, tabs, unified, reading)
    }
}

/**
 * The rows of a view one under another: its lines, and the unchanged ones that fold, folded into rows a press opens.
 * Only the rows on the screen are built, and they are laid out from the left, as code is written in every language.
 *
 * The rows scroll down as one, both columns together, and sideways as one where the lines do not go on under
 * themselves. With the focus on a row of folded lines, Alt and the down and up arrows go to the next change and the
 * one before.
 */
@Composable
internal fun DiffRows(
    content: DiffContent,
    options: DiffOptions,
    look: DiffLook,
    state: DiffViewState
) {
    var opened by remember(content, options.context) { mutableStateOf(emptySet<Int>()) }
    val rows = remember(content, options.context, opened, look.unified) {
        content.lines.rows(options.context, opened, look.unified)
    }
    SideEffect { state.shows(DiffViewShown(content.changes, rows.rowsOfChanges(content.changes.size), rows.size)) }
    val list = state.listState
    val scroll = remember { SidewaysScroll() }
    val width = remember(content, look.softWrap, look.type, look.unified) { CodeWidth(least = 0) }
    val bars = remember(list, scroll) {
        list.scrollBar() to
            ScrollBar(
                span = { scroll.span(fromTheRight = false) },
                scrollBy = { scroll.moveBy(it) },
                moving = { scroll.scrollable.isScrollInProgress }
            )
    }
    // A list with nothing to scroll takes no drag and no wheel: in a page that scrolls they are the page's.
    val scrolls by remember(list) { derivedStateOf { list.canScrollForward || list.canScrollBackward } }
    val room = if (rows.size > MANY_LINES) windowRoom(look.style.borderWidth) else TALLEST
    val lineHeight = with(LocalDensity.current) { look.type.lineHeight.toDp() } + look.style.linePadding * 2
    val keys = rememberChangeKeys(state, content.changes.size, look.tag)
    val open = rememberOpen(look.tag) { fold -> opened = opened + fold.from }
    ShownChange(state, content.changes.size)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .onPreviewKeyEvent(keys)
                .scrollBars(bars.first, bars.second, look.paint.code.lineNumber, topRoom = 0.dp)
                .scrolledByKeys(look.tagOf("Lines", "window"), look.paint.ring, lineHeight, list, scroll)
                .scrollsSideways(scroll, pastItsEnds = false)
                .limiting(scroll, width, look)
        ) {
            SelectableCode(options.selectable) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().then(AsTallAsItsLines(room)),
                    state = list,
                    contentPadding = PaddingValues(vertical = look.style.verticalPadding),
                    userScrollEnabled = scrolls
                ) {
                    val kind = { row: DiffRow -> if (row is DiffRow.Fold) FOLD else LINE }
                    items(items = rows, key = { it.key }, contentType = kind) { row ->
                        when (row) {
                            is DiffRow.Line -> LineRow(
                                row = row,
                                content = content,
                                look = look,
                                scroll = scroll,
                                width = width,
                                shown = row.change != null && row.change == state.shownChange
                            )

                            is DiffRow.Fold -> FoldRow(row, look, onOpen = { open(row) })
                        }
                    }
                }
            }
        }
    }
}

/**
 * What a press on a row of folded lines asks for, after telling the theme's analytics how many lines it held and
 * nothing of what they say.
 */
@Composable
private fun rememberOpen(
    tag: String?,
    onOpen: (DiffRow.Fold) -> Unit
): (DiffRow.Fold) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val asked by rememberUpdatedState(onOpen)
    return remember(analytics, screen, tag) {
        { fold ->
            analytics.track(PantrixUiEvent("DiffView", "expand", tag, screen, mapOf("lines" to fold.count.toString())))
            asked(fold)
        }
    }
}

/**
 * Alt and the down arrow, which show the change after the one shown, or the first, and bring it into view; Alt and
 * the up arrow, the one before, or the last. Each is reported as the view's `change`, with the change's place.
 */
@Composable
private fun rememberChangeKeys(
    state: DiffViewState,
    count: Int,
    tag: String?
): (KeyEvent) -> Boolean {
    val scope = rememberCoroutineScope()
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val changes by rememberUpdatedState(count)
    return remember(state, scope, analytics, screen, tag) {
        { event ->
            val down = event.key == Key.DirectionDown
            val walks = event.isAltPressed && (down || event.key == Key.DirectionUp) && changes > 0
            if (walks && event.type == KeyEventType.KeyDown) {
                val now = state.shownChange?.takeIf { it in 0 until changes }
                val next = when {
                    now == null -> if (down) 0 else changes - 1
                    down -> minOf(now + 1, changes - 1)
                    else -> maxOf(now - 1, 0)
                }
                analytics.track(PantrixUiEvent("DiffView", "change", tag, screen, mapOf("index" to next.toString())))
                scope.launch { state.scrollToChange(next) }
            }
            walks
        }
    }
}

/**
 * Tells [rows] how far the code can go sideways, each time the rows are measured: as far as brings the end of the
 * widest line the side's room away from its column's right edge. Code that goes on under itself goes nowhere.
 */
private fun Modifier.limiting(
    scroll: SidewaysScroll,
    width: CodeWidth,
    look: DiffLook
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val column = if (look.unified) placeable.width else columnWidth(placeable.width, look.style.borderWidth.roundToPx())
    val window = (column - look.codeStart.roundToPx()).coerceAtLeast(0)
    val range = if (look.softWrap) 0 else width.pixels + look.style.horizontalPadding.roundToPx() - window
    scroll.limitTo(range = range.coerceAtLeast(0), window = window)
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/** How wide the first column of a row [total] wide is, side by side, with a line [middle] wide between the two. */
internal fun columnWidth(
    total: Int,
    middle: Int
): Int = ((total - middle) / 2).coerceAtLeast(0)

/** What a view's diagnostics hold of its colours: each text on what it stands on. */
internal fun DiffViewPaint.contrastPairs(): List<ContrastPair> {
    val inks = listOf(
        "text" to code.text,
        "comment" to code.comment,
        "keyword" to code.keyword,
        "type" to code.type,
        "string" to code.string,
        "number" to code.number,
        "punctuation" to code.punctuation,
        "annotation" to code.annotation,
        "property" to code.property,
        "tag" to code.tag,
        "lineNumber" to code.lineNumber
    )
    return inks.map { (name, ink) -> ContrastPair("$name on container", ink, code.container, ContrastNeed.Text) } +
        listOf(
            ContrastPair("removedContent on removed", removed.content, removed.fill, ContrastNeed.Text),
            ContrastPair("removedContent on removedWord", removed.content, removed.word, ContrastNeed.Text),
            ContrastPair("addedContent on added", added.content, added.fill, ContrastNeed.Text),
            ContrastPair("addedContent on addedWord", added.content, added.word, ContrastNeed.Text),
            ContrastPair("foldContent on fold", foldContent, fold, ContrastNeed.Text)
        )
}

/** The two signs a changed line carries: − for a line the text after took out, + for one it put in. */
internal const val REMOVED_SIGN: String = "−"
internal const val ADDED_SIGN: String = "+"
private val SIGNS = setOf(REMOVED_SIGN, ADDED_SIGN)
private const val LINE = 0
private const val FOLD = 1
