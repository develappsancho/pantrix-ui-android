package com.pantrixui.android.components.data.diffview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How a [PantrixDiffView] sets the two texts out. */
public enum class DiffLayout {
    /** Side by side where the view is as wide as the window's medium breakpoint or wider, in one column below it. */
    Adaptive,

    /** The text before in one column and the text after beside it, each line across from the one standing for it. */
    SideBySide,

    /** One column: each change's lines of the text before, and under them its lines of the text after. */
    Unified
}

/**
 * Two texts compared a line at a time: what the second took out of the first, what it put in, and what it wrote
 * otherwise, side by side in a wide view and in one column in a narrow one, the two columns scrolling as one.
 *
 * A line the text after took out is drawn on the danger role's soft fill with a − before it, a line it put in on the
 * success role's with a +, and of a line it wrote otherwise, which stands across from the line it was, the words that
 * differ are laid on a stronger share of each. Across from a line one text alone has, the other column is crossed
 * with thin lines. The unchanged lines are drawn as a code block draws its lines, in the colours a [highlighter]
 * gives their tokens; the changed lines are written in the one colour that reads on their fill.
 *
 * Unchanged lines further than [context] lines from every change fold into one row, which says how many it holds and
 * opens at a press. The lines are numbered as each text numbers them, both numbers in one column, and a line that is
 * too long goes on under itself, the row as tall as its taller side; with [softWrap] off the two columns scroll
 * sideways together.
 *
 * [state] holds the changes, the one shown to the reader, drawn with a bar down its start, and the way to bring one
 * into view: `state.scrollToChange(index)`. With the focus in the view, Alt and the down arrow go to the next change,
 * Alt and the up arrow to the one before, and a screen reader is told which it is. Given a height, the view scrolls
 * inside it and builds only the rows on the screen; with no height, in a page that scrolls, it is as tall as its rows
 * up to the window's height.
 *
 * The texts are compared with [diffLines]: two texts of a few thousand lines at once, longer ones away from the main
 * thread, with the comparison before shown until the new one is ready, and a spinner the first time. A screen that
 * has its own comparison, of what a document means rather than of its lines, gives it as [DiffLine]s, to the overload
 * that takes them.
 *
 * Each side of a line can carry what is said about it, its [DiffLine.beforeMark] and [DiffLine.afterMark]: a finding a
 * review reports, the line a reader was sent to. A mark is drawn as a code block draws one, with its bar down the
 * side's start and its message and its actions under the line; an unchanged line is drawn on the mark's band, and a
 * line taken out or put in keeps its side's fill. A marked line is never folded away: it stands with [context] lines
 * around it, as a change does. A screen marks the lines [diffLines] gives it and hands them to the overload that takes
 * lines.
 *
 * Lines of code are laid out from the left in every language.
 *
 * ```
 * PantrixDiffView(before = saved, after = edited, beforeTitle = "saved.json", afterTitle = "edited.json")
 * ```
 *
 * @param before the text before, a line to each line feed.
 * @param after the text after.
 * @param modifier the view's modifier. A height given here is the room the rows scroll in.
 * @param layout how the two texts are set out: side by side or in one column by the view's width, or always one way.
 * @param context how many unchanged lines stand before and after each change before the rest fold: three by default,
 *   and none folds where it is null.
 * @param ignoreWhitespace whether two lines that differ only in their spaces are the same: each is shown as written.
 * @param softWrap whether a line too long for its column goes on under itself. False keeps every line on one line, and
 *   the columns scroll sideways together.
 * @param lineNumbers whether each line carries its number in its text, before its sign.
 * @param selectable whether what the lines say can be selected, by a pointer drawn over it or a finger held on it, and
 *   copied by the system's own means. The numbers and the signs are not selected.
 * @param highlighter what colours the tokens of the unchanged lines, as a code editor's does: none by default, and the
 *   lines are written in the text's colour.
 * @param beforeTitle the name of the text before, over its column: a file's name, a version. With [afterTitle] it
 *   makes a row of titles over the rows, with how many lines were put in and taken out at its end; with neither the
 *   view has no such row.
 * @param afterTitle the name of the text after, over its column.
 * @param state the changes, the one shown, and where the rows are scrolled to.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this view's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param tagKey the view's automation key: the view is `DiffView_<tagKey>`, a row of lines in it
 *   `DiffView_<tagKey>.Row_<line>` with the line's place among the comparison's lines, in one column
 *   `Row_<line>_before` and `Row_<line>_after` for a changed line's two sides, a row of folded lines
 *   `DiffView_<tagKey>.Fold_<line>` with the place of its first line, the row of titles
 *   `DiffView_<tagKey>.Header_titles`, a mark's message under a line `DiffView_<tagKey>.Note_<line>_before` or
 *   `Note_<line>_after` by its side, and its actions `NoteAction_<line>_<side>_<n>` from one. A row opened is reported
 *   as a `DiffView` event, `expand`, with how many lines it held; a change gone to by its keys as `change`, with its
 *   place. Nothing of the texts is reported.
 */
@PantrixComponent(
    name = "DiffView",
    category = "data",
    description = "Two texts compared line by line: removed, added and changed lines side by side or in one column, " +
        "changed words marked, unchanged runs folded, and the changes to go to.",
    keywords = ["diff", "compare", "side by side", "changes", "text comparison", "merge view", "version history"]
)
@PantrixExample(
    title = "Two versions of a file",
    code = """
PantrixDiffView(before = saved, after = edited, beforeTitle = "saved.json", afterTitle = "edited.json", tagKey = "file")
"""
)
@PantrixExample(
    title = "The screen's own list of the changes, each brought into view",
    code = """
val compare = rememberDiffViewState()
val scope = rememberCoroutineScope()
compare.changes.forEachIndexed { at, change ->
    PantrixButton(text = "${'$'}{change.afterLines}", onClick = { scope.launch { compare.scrollToChange(at) } })
}
PantrixDiffView(
    before = saved,
    after = edited,
    modifier = Modifier.height(400.dp),
    state = compare,
    tagKey = "review"
)
"""
)
@PantrixExample(
    title = "A finding on the line a change put in, with what can be done about it",
    code = """
val lines = remember(saved, edited) {
    diffLines(saved, edited).map { line ->
        if (line.afterNumber != 22) return@map line
        val finding = CodeMark(
            CodeTone.Danger,
            message = "This trust manager trusts every certificate.",
            source = "lint",
            actions = listOf(CodeMarkAction("Open the issue") { openIssue(4211) })
        )
        line.copy(afterMark = finding)
    }
}
PantrixDiffView(lines = lines, tagKey = "review")
"""
)
@Composable
public fun PantrixDiffView(
    before: String,
    after: String,
    modifier: Modifier = Modifier,
    layout: DiffLayout = DiffLayout.Adaptive,
    context: Int? = DIFF_CONTEXT,
    ignoreWhitespace: Boolean = false,
    softWrap: Boolean = true,
    lineNumbers: Boolean = true,
    selectable: Boolean = true,
    highlighter: CodeHighlighter<*>? = null,
    beforeTitle: String? = null,
    afterTitle: String? = null,
    state: DiffViewState = rememberDiffViewState(),
    style: DiffViewStyle? = null,
    colors: DiffViewColors? = null,
    tagKey: String? = null
) {
    val content = rememberCompared(before, after, ignoreWhitespace, highlighter)
    DiffViewBody(
        content = content,
        options = DiffOptions(layout, context, softWrap, lineNumbers, selectable, beforeTitle, afterTitle),
        state = state,
        modifier = modifier,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * [PantrixDiffView] for a comparison its caller made: what a document means compared rather than its lines, or
 * [diffLines]' lines made away from the screen, or marked by the screen.
 *
 * @param lines the comparison's lines, in the order the texts have them; the changes are the runs of lines that are
 *   not [DiffKind.Unchanged]. A line's marks, [DiffLine.beforeMark] and [DiffLine.afterMark], are drawn with it.
 * @param modifier the view's modifier. A height given here is the room the rows scroll in.
 * @param layout how the two texts are set out.
 * @param context how many unchanged lines stand before and after each change before the rest fold; null folds none.
 * @param softWrap whether a line too long for its column goes on under itself.
 * @param lineNumbers whether each line carries its number in its text.
 * @param selectable whether what the lines say can be selected and copied by the system's own means.
 * @param highlighter what colours the tokens of the unchanged lines; it reads each text's lines in their order.
 * @param beforeTitle the name of the text before, over its column.
 * @param afterTitle the name of the text after, over its column.
 * @param state the changes, the one shown, and where the rows are scrolled to.
 * @param style this call's own style: over every enclosing one and under the density.
 * @param colors this view's own colours, where they are not the theme's.
 * @param tagKey the view's automation key, as the other overload has it.
 */
@Composable
public fun PantrixDiffView(
    lines: List<DiffLine>,
    modifier: Modifier = Modifier,
    layout: DiffLayout = DiffLayout.Adaptive,
    context: Int? = DIFF_CONTEXT,
    softWrap: Boolean = true,
    lineNumbers: Boolean = true,
    selectable: Boolean = true,
    highlighter: CodeHighlighter<*>? = null,
    beforeTitle: String? = null,
    afterTitle: String? = null,
    state: DiffViewState = rememberDiffViewState(),
    style: DiffViewStyle? = null,
    colors: DiffViewColors? = null,
    tagKey: String? = null
) {
    val content = remember(lines, highlighter) { DiffContent.of(lines, highlighter) }
    DiffViewBody(
        content = content,
        options = DiffOptions(layout, context, softWrap, lineNumbers, selectable, beforeTitle, afterTitle),
        state = state,
        modifier = modifier,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * The comparison of two texts, made in the composition where the texts are short and away from the main thread
 * where they are long; null until the first long one is made, and the one before while another is made.
 */
@Composable
private fun rememberCompared(
    before: String,
    after: String,
    ignoreWhitespace: Boolean,
    highlighter: CodeHighlighter<*>?
): DiffContent? {
    val short = before.length + after.length <= AT_ONCE
    val now = remember(before, after, ignoreWhitespace, highlighter, short) {
        if (short) DiffContent.of(diffLines(before, after, ignoreWhitespace), highlighter) else null
    }
    val later by produceState<DiffContent?>(null, before, after, ignoreWhitespace, highlighter, short) {
        if (!short) {
            value = withContext(Dispatchers.Default) {
                DiffContent.of(diffLines(before, after, ignoreWhitespace), highlighter)
            }
        }
    }
    return now ?: later
}

/**
 * The view itself: its fill and its edge, the row of titles, its rows, the bars that say how far they are scrolled,
 * and a spinner while the first comparison is made.
 */
@Composable
private fun DiffViewBody(
    content: DiffContent?,
    options: DiffOptions,
    state: DiffViewState,
    modifier: Modifier,
    style: DiffViewStyle?,
    colors: DiffViewColors?,
    tagKey: String?
) {
    val resolved = PantrixTheme.style(DiffViewStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag("DiffView", tagKey = tagKey)
    val edge = resolved.shape.toShape()
    val breakpoints = PantrixTheme.window.breakpoints
    // The view sets its texts out by its own width, as a scaffold does, at the window's breakpoints: a view in a pane
    // of a wide window has the pane's room.
    BoxWithConstraints(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast("DiffView") { paint.contrastPairs() }
            .clip(edge)
            .background(paint.code.container)
            .thenIf(resolved.borderWidth > 0.dp) { border(resolved.borderWidth, paint.border, edge) }
            .padding(resolved.borderWidth)
    ) {
        val unified = when (options.layout) {
            DiffLayout.SideBySide -> false
            DiffLayout.Unified -> true
            DiffLayout.Adaptive -> breakpoints.widthClassOf(maxWidth) < WindowWidthClass.Medium
        }
        if (content == null) {
            Box(Modifier.fillMaxWidth().heightIn(min = WAITING_ROOM), contentAlignment = Alignment.Center) {
                PantrixSpinner(size = SPINNER, color = paint.code.lineNumber)
            }
        } else {
            val look = rememberDiffLook(resolved, paint, tag, tagKey, options, content, unified)
            Column {
                if (options.beforeTitle != null || options.afterTitle != null) Titles(content, options, look)
                DiffRows(content, options, look, state)
            }
        }
    }
}

/**
 * What a view was asked for beside its texts and its look.
 *
 * @property beforeTitle The name of the text before, or null.
 * @property afterTitle The name of the text after, or null.
 */
internal class DiffOptions(
    val layout: DiffLayout,
    val context: Int?,
    val softWrap: Boolean,
    val lineNumbers: Boolean,
    val selectable: Boolean,
    val beforeTitle: String?,
    val afterTitle: String?
)

/** How many unchanged lines a view keeps before and after each change by default. */
private const val DIFF_CONTEXT = 3

/** How many characters two texts may hold together to be compared in the composition, at once. */
private const val AT_ONCE = 64_000

/** How tall a view is while its first comparison is made, and its spinner. */
private val WAITING_ROOM = 96.dp
private val SPINNER = 24.dp
