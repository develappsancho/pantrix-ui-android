package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.data.jsonview.JsonViewColors
import com.pantrixui.android.components.data.jsonview.JsonViewState
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.data.jsonview.rememberJsonViewState

/** The view the JSON view's tests look at: keyed `doc`, with what a test does not say left as the view has it. */
@Composable
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
internal fun JsonDoc(
    json: String = JSON_PERSON,
    modifier: Modifier = Modifier,
    depth: Int = Int.MAX_VALUE,
    search: String = "",
    softWrap: Boolean = true,
    lineNumbers: Boolean = false,
    copyable: Boolean = true,
    onCopy: ((Boolean) -> Unit)? = null,
    style: JsonViewStyle? = null,
    colors: JsonViewColors? = null,
    selectedPath: String? = null,
    onSelect: ((String) -> Unit)? = null,
    state: JsonViewState = rememberJsonViewState()
) {
    PantrixJsonView(
        json = json,
        modifier = modifier,
        expandedDepth = depth,
        search = search,
        softWrap = softWrap,
        lineNumbers = lineNumbers,
        copyable = copyable,
        onCopy = onCopy,
        style = style,
        colors = colors,
        selectedPath = selectedPath,
        onSelect = onSelect,
        state = state,
        tagKey = "doc"
    )
}

/** The tag of the line of the value at [path]: a path as it is written, or `root` for the text's own value. */
internal fun jsonRow(path: String): String = "$JSON_VIEW.Row_$path"

/** The tag of the line that closes the open value at [path]. */
internal fun jsonEnd(path: String): String = "$JSON_VIEW.End_$path"

/**
 * The bounds of the chevron of the line at [path]. A line that folds says what it is in words, so its own words and
 * its chevron are both passed over by a screen reader: the chevron is the one of them that is lower than a line of
 * text.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.jsonChevronOf(path: String): DpRect {
    val passedOver = hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(jsonRow(path)))
    val marks = onAllNodes(passedOver, useUnmergedTree = true)
    val bounds = marks.fetchSemanticsNodes().indices.map { marks[it].getUnclippedBoundsInRoot() }
    return bounds.single { it.height < JSON_TEXT_LINE }
}

/** A line of the document that has the focus. */
internal val focusedJsonRow: SemanticsMatcher = isFocused() and SemanticsMatcher("is a line of the document") { node ->
    node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("$JSON_VIEW.Row_") == true
}

/**
 * Takes the focus to the line at [path] as a keyboard does. The document is one stop for Tab, and only that line
 * takes the focus when it is asked: the first line, until the focus has been in the document. From there Home goes
 * to the first line and the down arrow walks, a line at a time.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.walkToJsonRow(path: String) {
    if (onAllNodes(focusedJsonRow).fetchSemanticsNodes().isEmpty()) onNodeWithTag(jsonRow("root")).requestFocus()
    onNodeWithTag(JSON_VIEW).performKeyInput { pressKey(Key.MoveHome) }
    waitForIdle()
    repeat(JSON_FARTHEST_WALK) {
        if (onAllNodes(focusedJsonRow and hasTestTag(jsonRow(path))).fetchSemanticsNodes().isNotEmpty()) return
        onNodeWithTag(JSON_VIEW).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
    }
    onNodeWithTag(jsonRow(path)).assertIsFocused()
}

internal const val JSON_VIEW = "JsonView_doc"
internal const val JSON_NOTE = "$JSON_VIEW.Note_fault"
internal const val JSON_COPY = "$JSON_VIEW.Button_copy"

/** A small document with a value of every kind, an array and an object that fold, and one of each that holds none. */
internal const val JSON_PERSON =
    """{"id":42,"name":"Ada","tags":["a",true],"address":{"city":"London","zip":null},"none":{},"empty":[]}"""

// Android's preset, which the tests' theme is in.
internal val JSON_EDGE = 1.dp
internal val JSON_SIDE = 12.dp
internal val JSON_OVER = 8.dp
internal val JSON_LINE_ROOM = 4.dp
internal val JSON_INDENT = 12.dp
internal val JSON_CHEVRON = 16.dp
internal val JSON_GAP = 4.dp

/** A line of the theme's code type. */
internal val JSON_TEXT_LINE: Dp = 20.dp

/** A line of the view: a line of text and the room over and under it. */
internal val JSON_LINE: Dp = JSON_TEXT_LINE + JSON_LINE_ROOM * 2

/** What a view is taller than its lines by: its edge and the room over the first line and under the last. */
internal val JSON_FRAME: Dp = (JSON_EDGE + JSON_OVER) * 2

private const val JSON_FARTHEST_WALK = 40
