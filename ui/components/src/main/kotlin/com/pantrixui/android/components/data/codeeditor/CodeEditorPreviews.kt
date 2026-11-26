package com.pantrixui.android.components.data.codeeditor

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone

@Preview
@Composable
private fun CodeEditorPreview() {
    CodeEditorSample(dark = false)
}

@Preview
@Composable
private fun CodeEditorDarkPreview() {
    CodeEditorSample(dark = true)
}

/**
 * A short file of settings with its lines numbered, its keys and values coloured and the caret on its third line, a
 * line of it marked and a stretch of it underlined; and the same file in an editor that is disabled.
 */
@Composable
private fun CodeEditorSample(dark: Boolean) {
    PreviewPage(dark) {
        val state = remember { CodeEditorState(SETTINGS, initialSelection = TextRange(SETTINGS.indexOf("3,"))) }
        val name = SETTINGS.indexOf("\"Formatico\"")
        PantrixCodeEditor(
            state = state,
            modifier = Modifier.height(PREVIEW_HEIGHT),
            highlighter = PreviewHighlighter,
            lineMarks = mapOf(3 to CodeMark(CodeTone.Warning, message = "Not sent any more")),
            rangeMarks = listOf(
                CodeRangeMark(name, name + NAME_LENGTH, CodeMark(CodeTone.Danger, message = "Too long"))
            )
        )
        PantrixCodeEditor(
            state = remember { CodeEditorState(SETTINGS) },
            modifier = Modifier.height(PREVIEW_HEIGHT),
            highlighter = PreviewHighlighter,
            enabled = false
        )
    }
}

/** Keys before a colon, strings, numbers and words: as much of JSON as the preview shows. */
private object PreviewHighlighter : CodeHighlighter<Unit> {
    override val initialState = Unit

    override fun highlight(
        line: String,
        state: Unit
    ): CodeHighlight<Unit> {
        val tokens = Regex("\"[^\"]*\"\\s*:|\"[^\"]*\"|-?\\d+(\\.\\d+)?|true|false|null").findAll(line).map { match ->
            val key = match.value.endsWith(":")
            val kind = when {
                key -> CodeTokenKind.Property
                match.value.startsWith("\"") -> CodeTokenKind.StringLiteral
                match.value.first().isLetter() -> CodeTokenKind.Keyword
                else -> CodeTokenKind.Number
            }
            // A key's run ends at its closing quote, and leaves the colon to the punctuation.
            val end = if (key) match.range.first + match.value.lastIndexOf('"') + 1 else match.range.last + 1
            CodeToken(match.range.first, end, kind)
        }
        return CodeHighlight(tokens.toList(), state)
    }
}

private val PREVIEW_HEIGHT = 160.dp

/** How long the quoted name the stretch is drawn under is. */
private const val NAME_LENGTH = 11

private const val SETTINGS =
    "{\n" +
        "  \"name\": \"Formatico\",\n" +
        "  \"version\": 3,\n" +
        "  \"telemetry\": false\n" +
        "}"
