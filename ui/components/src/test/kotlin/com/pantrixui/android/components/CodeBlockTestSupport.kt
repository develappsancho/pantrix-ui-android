package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.components.data.codeblock.CodeLine
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock

/** The block the code block's tests look at: keyed `code`, with what a test does not say left as the block has it. */
@Composable
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
internal fun Code(
    code: String = CODE_SNIPPET,
    modifier: Modifier = Modifier,
    tokens: List<CodeToken> = emptyList(),
    title: String? = null,
    language: String? = null,
    icon: ImageVector? = null,
    lineNumbers: Boolean = false,
    firstLineNumber: Int = 1,
    softWrap: Boolean = false,
    copyable: Boolean = true,
    onCopy: ((Boolean) -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    style: CodeBlockStyle? = null,
    colors: CodeBlockColors? = null,
    leading: (@Composable RowScope.() -> Unit)? = null,
    textStyle: TextStyle? = null
) {
    PantrixCodeBlock(
        code = code,
        modifier = modifier,
        tokens = tokens,
        title = title,
        language = language,
        icon = icon,
        lineNumbers = lineNumbers,
        firstLineNumber = firstLineNumber,
        softWrap = softWrap,
        copyable = copyable,
        onCopy = onCopy,
        trailing = trailing,
        style = style,
        colors = colors,
        tagKey = "code",
        leading = leading,
        textStyle = textStyle
    )
}

/** The same block given its lines one by one, each with what is said about it. */
@Composable
internal fun Marked(
    lines: List<CodeLine>,
    modifier: Modifier = Modifier,
    lineNumbers: Boolean = false,
    firstLineNumber: Int = 1,
    softWrap: Boolean = false,
    copyable: Boolean = true,
    style: CodeBlockStyle? = null,
    colors: CodeBlockColors? = null
) {
    PantrixCodeBlock(
        lines = lines,
        modifier = modifier,
        lineNumbers = lineNumbers,
        firstLineNumber = firstLineNumber,
        softWrap = softWrap,
        copyable = copyable,
        style = style,
        colors = colors,
        tagKey = "code"
    )
}

/** The tag of the line numbered [number]. */
internal fun codeLine(number: Int): String = "$CODE_BLOCK.Line_$number"

/** The tag of the message under the line numbered [number]. */
internal fun codeNote(number: Int): String = "$CODE_BLOCK.Note_$number"

/** Where the block is. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.codeBlock(): DpRect = onNodeWithTag(CODE_BLOCK).getUnclippedBoundsInRoot()

/** Where the line numbered [number] is: the whole of it, from one side of the block to the other. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.codeLineAt(number: Int): DpRect = onNodeWithTag(codeLine(number)).getUnclippedBoundsInRoot()

/** Where the words [text] of a line are. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.codeWords(text: String): DpRect =
    onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

/**
 * Where the number before the line numbered [number] is. A number says nothing to a screen reader, and is not found
 * by what it says: it is what the line holds that a screen reader passes over.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.codeNumberOf(number: Int): DpRect {
    val passedOver = hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(codeLine(number)))
    return onNode(passedOver, useUnmergedTree = true).getUnclippedBoundsInRoot()
}

/** How many things the line numbered [number] holds that a screen reader passes over: its number, or nothing. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.codeNumbersOn(number: Int): Int {
    val passedOver = hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(codeLine(number)))
    return onAllNodes(passedOver, useUnmergedTree = true).fetchSemanticsNodes().size
}

/** What scrolls the code sideways: it says how far the code is, and how far it can go. */
internal val scrollsSideways: SemanticsMatcher =
    SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange) and
        hasAnyAncestor(hasTestTag(CODE_BLOCK))

/** How far the code is scrolled sideways and how far it can go, in pixels, or null where nothing scrolls so. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.codeSideways(): Pair<Float, Float>? {
    val nodes = onAllNodes(scrollsSideways).fetchSemanticsNodes()
    val range = nodes.singleOrNull()?.config?.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)
    return range?.let { it.value() to it.maxValue() }
}

internal const val CODE_BLOCK = "CodeBlock_code"
internal const val CODE_COPY = "$CODE_BLOCK.Button_copy"
internal const val CODE_WINDOW = "$CODE_BLOCK.Lines_window"

/** Three short lines. */
internal const val CODE_SNIPPET = "val one = 1\nval two = 2\nval three = 3"

// Android's preset, which the tests' theme is in.
internal val CODE_EDGE = 1.dp
internal val CODE_SIDE = 12.dp
internal val CODE_OVER = 8.dp
internal val CODE_LINE_ROOM = 2.dp
internal val CODE_HEADER = 44.dp
internal val CODE_GAP = 12.dp
internal val CODE_ICON = 16.dp
internal val CODE_BAR = 3.dp

/** Between the things in the header, and in a message under a line. */
internal val CODE_BETWEEN = 8.dp

/** A line of the theme's code type. */
internal val CODE_TEXT_LINE: Dp = 20.dp

/** A line of the block: a line of text and the room over and under it. */
internal val CODE_LINE: Dp = CODE_TEXT_LINE + CODE_LINE_ROOM * 2

/** Where the first line starts under the top of a block that has a header: its edge, the header, the line under it. */
internal val CODE_UNDER_HEADER: Dp = CODE_EDGE + CODE_HEADER + CODE_EDGE + CODE_OVER

/** The strip of a button that stands alone over the code: the button, and what is between it and the block's top. */
internal val CODE_STRIP: Dp = 32.dp

/** Where the first line starts under the top of a block whose button stands alone: its edge, and the strip. */
internal val CODE_UNDER_STRIP: Dp = CODE_EDGE + CODE_STRIP
