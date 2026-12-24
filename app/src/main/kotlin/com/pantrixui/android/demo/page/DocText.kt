package com.pantrixui.android.demo.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.maxContentWidth
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Katalogdan gelen bir metni çizer: paragraflar, liste maddeleri ve kod blokları. Bloklar boş bir satırla ayrılır;
 * `- ` ile başlayan blok bir maddedir, üç ters tırnakla başlayan blok koddur.
 *
 * Metinler elle yazılmaz: örneklerin ve sayfaların açıklamaları kaynaktaki KDoc'tan, parametrelerinki kütüphanenin
 * kendi KDoc'undan gelir. Orada bir adı kod yapan ters tırnak burada da aynı işi görür.
 *
 * Kod blokları metindeki sıralarıyla anahtarlanır, `code_1`, `code_2`: bir metnin iki bloğunun etiketleri ayrıdır.
 *
 * Sayfalar geniş pencerede bütün yeri alır, ama paragraflar ve maddeler temanın içerik genişliğinde kalır
 * (`Modifier.maxContentWidth()`): bir tabletin yatay ekranı boyunca uzanan satır okunmaz. Kod blokları metnin
 * genişliğindedir.
 */
@Composable
internal fun DocBlocks(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = PantrixTheme.typography.body,
    color: Color = Color.Unspecified
) {
    if (text.isBlank()) return
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        var codes = 0
        text.split(BLOCK_GAP).forEach { block ->
            when {
                block.startsWith(FENCE) -> CodeBlock(
                    code = block.lines().drop(1).dropLast(1).joinToString("\n"),
                    tagKey = "code_${++codes}"
                )

                block.startsWith(BULLET) -> DocBullet(
                    text = block.removePrefix(BULLET),
                    modifier = Modifier.maxContentWidth(),
                    style = style,
                    color = color
                )

                else -> DocText(text = block, modifier = Modifier.maxContentWidth(), style = style, color = color)
            }
        }
    }
}

/** Bir liste maddesi: ilk satırının ortasında bir nokta, yanında metin. */
@Composable
internal fun DocBullet(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = PantrixTheme.typography.body,
    color: Color = Color.Unspecified
) {
    val firstLine = with(LocalDensity.current) { style.lineHeight.toDp() }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        Box(
            modifier = Modifier
                .padding(top = (firstLine - DOT) / 2)
                .size(DOT)
                .background(color.takeOrElse { PantrixTheme.colors.textSecondary }, CircleShape)
        )
        DocText(text = text, modifier = Modifier.weight(1f), style = style, color = color)
    }
}

/** Tek bir paragraf: ters tırnak arasındaki adlar kod olarak, iki yıldız arasındaki sözcükler kalın. */
@Composable
internal fun DocText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = PantrixTheme.typography.body,
    color: Color = Color.Unspecified,
    tagKey: String? = null
) {
    val code = SpanStyle(
        fontFamily = PantrixTheme.typography.code.fontFamily,
        fontSize = style.fontSize * CODE_SCALE,
        background = PantrixTheme.colors.neutral.container.copy(alpha = CODE_GROUND)
    )
    val marked = remember(text, code) { marked(text, code) }
    PantrixText(text = marked, modifier = modifier, style = style, color = color, tagKey = tagKey)
}

/**
 * [text], işaretleri çizime çevrilmiş olarak: tek sayıdaki her ters tırnak bir kod parçası açar, sonraki kapatır.
 * Kodun dışında iki yıldız arasındaki sözcükler kalın, tek yıldız arasındakiler eğik yazılır; kütüphanenin KDoc'u
 * ikisini de kullanır.
 *
 * Yıldızlar, kod parçalarının yerinde birer işaret duran metinde aranır. Böylece bir kod parçasının kendi yıldızları
 * işaret sayılmaz, kalın bir parça da içinde kod taşıyabilir: `**Stili verilmeyen yazı `label`'dır.**` baştan sona
 * kalındır ve `label` onun içinde koddur.
 */
internal fun marked(
    text: String,
    code: SpanStyle
): AnnotatedString = buildAnnotatedString {
    val parts = text.split('`')
    val spans = parts.filterIndexed { index, _ -> index % 2 == 1 }
    val prose = parts.mapIndexed { index, part -> if (index % 2 == 1) SPAN.toString() else part }.joinToString("")
    var span = 0

    // Kod olmayan bir parça, yerlerini tutan işaretlerin yerine kod parçalarıyla.
    fun appendWithCode(run: String) {
        run.split(SPAN).forEachIndexed { index, piece ->
            // Kodun iki yanında birer boşluk: zemini harflere yapışmaz. Türkçe bir ekin kesme işareti ise ada yapışıktır.
            val end = if (piece.startsWith('\'') || piece.startsWith('’')) "" else " "
            if (index > 0) withStyle(code) { append(" ${spans[span++]}$end") }
            append(piece)
        }
    }

    var at = 0
    // İşaret, bitişiğinde boşluk olmayan bir yıldızla açılır ve öyle biriyle kapanır: tek başına duran bir yıldız, bir
    // çarpma işareti ya da bir madde imi, işaret değildir.
    EMPHASIS.findAll(prose).forEach { found ->
        appendWithCode(prose.substring(at, found.range.first))
        val strong = found.groupValues[1]
        val style = SpanStyle(
            fontWeight = FontWeight.SemiBold.takeIf { strong.isNotEmpty() },
            fontStyle = FontStyle.Italic.takeIf { strong.isEmpty() }
        )
        withStyle(style) { appendWithCode(strong.ifEmpty { found.groupValues[2] }) }
        at = found.range.last + 1
    }
    appendWithCode(prose.substring(at))
}

/** İki yıldız arasındaki kalın ya da tek yıldız arasındaki eğik bir parça. */
private val EMPHASIS = Regex("""\*\*(.+?)\*\*|(?<![\w*])\*(?!\s)([^*]+?)(?<!\s)\*(?![\w*])""")

/** Yıldızlar aranırken bir kod parçasının yerinde duran işaret: hiçbir metinde geçmeyen bir karakter. */
private const val SPAN = '\uFFFC'

internal const val BLOCK_GAP = "\n\n"
internal const val BULLET = "- "
internal const val FENCE = "```"

private val DOT = 5.dp
private const val CODE_SCALE = 0.9f
private const val CODE_GROUND = 0.6f
