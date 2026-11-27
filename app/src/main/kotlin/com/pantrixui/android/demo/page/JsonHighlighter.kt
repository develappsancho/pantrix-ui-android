package com.pantrixui.android.demo.page

import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter

/** Yorumlu JSON'un bir satırının başladığı yer: kodda ya da önceki bir satırın açtığı yorumun içinde. */
internal enum class JsonLine { Code, Comment }

/**
 * Yorumlu JSON'un renklendirilecek parçaları, satır satır: iki noktadan önceki ad bir özellik, tırnak içi bir metin,
 * `true`, `false` ve `null` dilin sözcükleri, sayılar sayı, satır ve blok yorumları yorumdur.
 * `PantrixCodeEditor` dil bilmez: neyin ne olduğunu ona çağıranın okuyucusu söyler, bu uygulamada söyleyen de budur.
 *
 * Bir satırı, önceki satırın bittiği durumdan okur: birkaç satır süren bir yorum sonraki satırlara geçer. Editör
 * satırları bir değişiklikten sonra yalnızca durumu değişen yere kadar yeniden okur.
 */
internal object JsonHighlighter : CodeHighlighter<JsonLine> {
    override val initialState: JsonLine = JsonLine.Code

    override fun highlight(
        line: String,
        state: JsonLine
    ): CodeHighlight<JsonLine> {
        val tokens = mutableListOf<CodeToken>()
        var mode = state
        var at = 0
        while (at < line.length) {
            if (mode == JsonLine.Comment) {
                val close = line.indexOf("*/", at)
                val end = if (close < 0) line.length else close + 2
                tokens += CodeToken(at, end, CodeTokenKind.Comment)
                if (close >= 0) mode = JsonLine.Code
                at = end
                continue
            }
            val char = line[at]
            when {
                line.startsWith("//", at) -> {
                    tokens += CodeToken(at, line.length, CodeTokenKind.Comment)
                    at = line.length
                }

                // Yorum, açıldığı yerden yukarıdaki dalla okunur.
                line.startsWith("/*", at) -> {
                    mode = JsonLine.Comment
                }

                char == '"' -> {
                    at = taken(tokens, at, stringEnd(line, at)) { kindOfString(line, it) }
                }

                char == '-' || char.isDigit() -> {
                    at = taken(tokens, at, numberEnd(line, at)) { CodeTokenKind.Number }
                }

                char.isLetter() -> {
                    at = taken(tokens, at, wordEnd(line, at)) { CodeTokenKind.Keyword }
                }

                char in "{}[],:" -> {
                    at = taken(tokens, at, at + 1) { CodeTokenKind.Punctuation }
                }

                else -> {
                    at++
                }
            }
        }
        return CodeHighlight(tokens, mode)
    }

    /** [start]'tan [end]'e kadarki parçayı, sonuna göre [kind]'ın söylediği türle ekler ve sonunu döndürür. */
    private inline fun taken(
        tokens: MutableList<CodeToken>,
        start: Int,
        end: Int,
        kind: (Int) -> CodeTokenKind
    ): Int {
        tokens += CodeToken(start, end, kind(end))
        return end
    }

    /** [start]'ta başlayan metnin bittiği yer: kapanan tırnağından sonra ya da satırın sonunda. */
    private fun stringEnd(
        line: String,
        start: Int
    ): Int {
        var at = start + 1
        while (at < line.length) {
            when (line[at]) {
                '\\' -> at += 2
                '"' -> return at + 1
                else -> at++
            }
        }
        return line.length
    }

    /** Ardından iki nokta gelen metin bir üyenin adıdır. */
    private fun kindOfString(
        line: String,
        end: Int
    ): CodeTokenKind {
        var at = end
        while (at < line.length && line[at] == ' ') at++
        return if (at < line.length && line[at] == ':') CodeTokenKind.Property else CodeTokenKind.StringLiteral
    }

    private fun numberEnd(
        line: String,
        start: Int
    ): Int {
        var at = start + 1
        while (at < line.length && (line[at].isDigit() || line[at] in ".eE+-")) at++
        return at
    }

    private fun wordEnd(
        line: String,
        start: Int
    ): Int {
        var at = start
        while (at < line.length && line[at].isLetter()) at++
        return at
    }
}
