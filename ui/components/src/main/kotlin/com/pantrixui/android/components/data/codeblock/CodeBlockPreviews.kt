package com.pantrixui.android.components.data.codeblock

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun CodeBlockPreview() {
    CodeBlockSample(dark = false)
}

@Preview
@Composable
private fun CodeBlockDarkPreview() {
    CodeBlockSample(dark = true)
}

/** A part of a file under its name, numbered from where it started there and coloured by the tokens it is given. */
@Composable
private fun CodeBlockSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixCodeBlock(
            code = CODE,
            tokens = listOf(
                "suspend" to CodeTokenKind.Keyword,
                "fun" to CodeTokenKind.Keyword,
                "String" to CodeTokenKind.Type,
                "val" to CodeTokenKind.Keyword,
                "3600" to CodeTokenKind.Number,
                "return" to CodeTokenKind.Keyword
            ).map { (word, kind) -> CodeToken(CODE.indexOf(word), CODE.indexOf(word) + word.length, kind) },
            title = "AuthRepository.kt",
            language = "Kotlin",
            lineNumbers = true,
            firstLineNumber = 98
        )
    }
}

private const val CODE =
    "suspend fun token(): String {\n" +
        "    val cached = cache.token\n" +
        "    cache.keep(cached, seconds = 3600)\n" +
        "    return cached.value\n" +
        "}"
