package com.pantrixui.android.demo.page

import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind

/**
 * Kotlin kodunun renklendirilecek parçaları: anahtar sözcükler, metinler, sayılar, yorumlar, `@` ile başlayan adlar ve
 * büyük harfle başlayan adlar, yani türler ve composable'lar. `PantrixCodeBlock` dil bilmez: neyin ne olduğunu ona
 * çağıran söyler, bu uygulamada söyleyen de budur.
 *
 * Bir derleyici değildir: kodu sözcük sözcük okur ve tanıdığını bildirir, tanımadığını atlar. Parçaların yerleri
 * metnin tamamının harfleriyle sayılır; birkaç satır süren bir yorumu satırlarına `codeLines` böler.
 */
internal fun kotlinTokens(code: String): List<CodeToken> {
    val tokens = mutableListOf<CodeToken>()
    var at = 0
    while (at < code.length) {
        val (end, kind) = tokenAt(code, at)
        if (kind != null) tokens += CodeToken(at, end, kind)
        at = end
    }
    return tokens
}

/** [at]'te başlayan parçanın bittiği yer ve ne olduğu; boyanmayacak bir parça için tür null'dır. */
private fun tokenAt(
    code: String,
    at: Int
): Pair<Int, CodeTokenKind?> {
    val char = code[at]
    return when {
        code.startsWith("//", at) -> {
            endOrLength(code.indexOf('\n', at), code) to CodeTokenKind.Comment
        }

        code.startsWith("/*", at) -> {
            endOrLength(code.indexOf("*/", at + 2), code, past = 2) to CodeTokenKind.Comment
        }

        code.startsWith(RAW, at) -> {
            endOrLength(code.indexOf(RAW, at + RAW.length), code, RAW.length) to CodeTokenKind.StringLiteral
        }

        char == '"' -> {
            stringEnd(code, at) to CodeTokenKind.StringLiteral
        }

        char == '@' && code.getOrNull(at + 1)?.isLetter() == true -> {
            wordEnd(code, at + 1) to CodeTokenKind.Annotation
        }

        char.isDigit() -> {
            numberEnd(code, at) to CodeTokenKind.Number
        }

        char.isLetter() || char == '_' -> {
            val end = wordEnd(code, at)
            val word = code.substring(at, end)
            end to when {
                word in KEYWORDS -> CodeTokenKind.Keyword
                word.first().isUpperCase() -> CodeTokenKind.Type
                else -> null
            }
        }

        else -> {
            at + 1 to null
        }
    }
}

private fun endOrLength(
    found: Int,
    code: String,
    past: Int = 0
): Int = if (found < 0) code.length else found + past

/** Tırnakla açılan metnin bittiği yer: ters bölüyle kaçırılmış bir tırnak onu kapatmaz. */
private fun stringEnd(
    code: String,
    at: Int
): Int {
    var end = at + 1
    while (end < code.length && code[end] != '"' && code[end] != '\n') end += if (code[end] == '\\') 2 else 1
    return (end + 1).coerceAtMost(code.length)
}

private fun wordEnd(
    code: String,
    at: Int
): Int {
    var end = at
    while (end < code.length && (code[end].isLetterOrDigit() || code[end] == '_')) end++
    return end
}

/** Bir sayının bittiği yer: `16.dp`'nin noktası sayının değildir, `0.5f`'ninki sayınındır. */
private fun numberEnd(
    code: String,
    at: Int
): Int {
    var end = at
    while (end < code.length) {
        val char = code[end]
        val fraction = char == '.' && code.getOrNull(end + 1)?.isDigit() == true
        if (!char.isLetterOrDigit() && char != '_' && !fraction) break
        end++
    }
    return end
}

private const val RAW = "\"\"\""

/** Boyanan anahtar sözcükler. Bir satırda, aralarında boşlukla yazılır: alt alta elli satır okunmaz. */
private val KEYWORDS: Set<String> = (
    "val var fun if else when for while do return in is as null true false this super object class interface by " +
        "private internal public override data enum sealed companion suspend const try catch finally throw break " +
        "continue"
).split(' ').toSet()
