package com.pantrixui.android.demo.page

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Kodun parçalarına ayrılması ve açıklamalardaki işaretlerin çizime çevrilmesi. İkisi de metni sözcük sözcük okur;
 * burada her parçanın doğru yerde başlayıp bittiği sınanır.
 */
class CodeTextTest {
    /** Parçalar metnin kendi harflerini gösterir: sırayla gelir, üst üste binmez ve metnin dışına taşmaz. */
    @Test
    fun the_tokens_stand_on_the_code_in_its_order_and_none_over_another() {
        val code = "val count = 3 // sayaç\n    PantrixBadge(count = count)"
        val tokens = kotlinTokens(code)
        assertEquals(listOf("val", "3", "// sayaç", "PantrixBadge"), tokens.map { code.substring(it.start, it.end) })
        tokens.zipWithNext().forEach { (one, next) -> assertEquals(true, one.end <= next.start, "$one before $next") }
    }

    @Test
    fun keywords_types_and_plain_names_are_told_apart() {
        val found = kinds("val saving by remember { mutableStateOf(false) }")
        assertEquals(CodeTokenKind.Keyword, found["val"])
        assertEquals(CodeTokenKind.Keyword, found["by"])
        assertEquals(CodeTokenKind.Keyword, found["false"])
        val more = kinds("private suspend fun x() { continue }")
        assertEquals(List(3) { CodeTokenKind.Keyword }, listOf(more["private"], more["suspend"], more["continue"]))
        assertEquals(null, found["saving"])
        assertEquals(null, found["remember"])
        assertEquals(CodeTokenKind.Type, kinds("PantrixBadge(tone = BadgeTone.Danger)")["PantrixBadge"])
        assertEquals(CodeTokenKind.Type, kinds("PantrixBadge(tone = BadgeTone.Danger)")["Danger"])
        // Bir anahtar sözcükle başlayan bir ad anahtar sözcük değildir.
        assertEquals(null, kinds("value = 1")["value"])
        assertEquals(null, kinds("isOpen = true")["isOpen"])
    }

    @Test
    fun a_string_runs_to_its_closing_quote_past_an_escaped_one() {
        val found = kinds("""text = "Bir \"alıntı\" içinde", next = 1""")
        assertEquals(CodeTokenKind.StringLiteral, found["\"Bir \\\"alıntı\\\" içinde\""])
        assertEquals(null, found["next"])
        // Boş bir metin iki tırnaktır: ikincisi onu kapatır, ardındaki kod metnin değildir.
        assertEquals(CodeTokenKind.StringLiteral, kinds("a = \"\" + b")["\"\""])
        // Kapanmayan bir tırnak satırın sonunda biter, kodun kalanını yutmaz.
        val open = kinds("text = \"yarım\nval x = 1")
        assertEquals(CodeTokenKind.Keyword, open["val"])
    }

    @Test
    fun a_raw_string_runs_over_lines() {
        val found = kinds("code = \"\"\"\n    val x = 1\n\"\"\"\nval y = 2")
        assertEquals(CodeTokenKind.StringLiteral, found["\"\"\"\n    val x = 1\n\"\"\""])
        assertEquals(CodeTokenKind.Keyword, found["val"])
    }

    @Test
    fun a_number_keeps_its_fraction_and_its_suffix_and_leaves_a_unit_s_dot() {
        assertEquals(CodeTokenKind.Number, kinds("height(16.dp)")["16"])
        assertEquals(null, kinds("height(16.dp)")["dp"])
        assertEquals(CodeTokenKind.Number, kinds("alpha = 0.35f")["0.35f"])
        assertEquals(CodeTokenKind.Number, kinds("alpha = 0.5f")["0.5f"])
        assertEquals(CodeTokenKind.Number, kinds("millis = 6_000L")["6_000L"])
        // Bir adın içindeki rakam bir sayı değildir.
        assertEquals(null, kinds("slide2 = 1")["slide2"])
    }

    @Test
    fun comments_run_to_the_end_of_the_line_or_to_their_close() {
        val code = "val x = 1 // sayaç\nval y = 2"
        val comment = kotlinTokens(code).single { it.kind == CodeTokenKind.Comment }
        assertEquals("// sayaç", code.substring(comment.start, comment.end))
        val block = kinds("a /* iki\nsatır */ b")
        assertEquals(CodeTokenKind.Comment, block["/* iki\nsatır */"])
        // Yorumun içindeki bir anahtar sözcük boyanmaz.
        assertEquals(1, kotlinTokens("// val x").size)
        // Yorumu açan iki karakter onu kapatmaz: `/*/` bir yorumun başıdır, sonu değil.
        assertEquals(CodeTokenKind.Comment, kinds("/*/ x */ val y")["/*/ x */"])
    }

    @Test
    fun an_annotation_is_its_at_sign_and_its_name() {
        assertEquals(CodeTokenKind.Annotation, kinds("@Composable\nfun X()")["@Composable"])
        // Bir e-posta adresindeki işaret bir bildirim değildir: önünde bir ad vardır ama ardında harf yoksa boyanmaz.
        assertEquals(null, kinds("a @ b")["@"])
    }

    @Test
    fun a_name_between_backticks_is_drawn_as_code_and_the_backticks_are_gone() {
        val code = SpanStyle(fontFamily = FontFamily.Monospace)
        val text = marked("`count` verilmezse bir nokta.", code)
        assertEquals(" count  verilmezse bir nokta.", text.text)
        val span = text.spanStyles.single()
        assertEquals(" count ", text.text.substring(span.start, span.end))
        assertEquals(FontFamily.Monospace, span.item.fontFamily)
    }

    @Test
    fun words_between_two_stars_are_strong_and_code_keeps_its_stars() {
        val code = SpanStyle(fontFamily = FontFamily.Monospace)
        val text = marked("**Altı ton.** `a ** b` kalır.", code)
        assertEquals("Altı ton.  a ** b  kalır.", text.text)
        val strong = text.spanStyles.single { it.item.fontWeight == FontWeight.SemiBold }
        assertEquals("Altı ton.", text.text.substring(strong.start, strong.end))
    }

    /** Kalın bir başlık bir ad da anabilir: ad kodla çizilir, başlık baştan sona kalındır ve yıldızları görünmez. */
    @Test
    fun a_strong_run_can_hold_a_name_between_backticks() {
        val code = SpanStyle(fontFamily = FontFamily.Monospace)
        val text = marked("**Stili verilmeyen yazı `label`'dır.** `PantrixText` öyle yazılır.", code)
        assertEquals("Stili verilmeyen yazı  label'dır.  PantrixText  öyle yazılır.", text.text)
        val strong = text.spanStyles.single { it.item.fontWeight == FontWeight.SemiBold }
        assertEquals("Stili verilmeyen yazı  label'dır.", text.text.substring(strong.start, strong.end))
        val names = text.spanStyles.filter { it.item.fontFamily == FontFamily.Monospace }
        // A suffix is written against the name: what stands around a name's ground is left out before it.
        assertEquals(listOf(" label", " PantrixText "), names.map { text.text.substring(it.start, it.end) })
    }

    /** Kodun içindeki yıldızlar, çevresi kalın olsa da, yazıldığı gibi kalır. */
    @Test
    fun a_name_inside_a_strong_run_keeps_its_stars() {
        val code = SpanStyle(fontFamily = FontFamily.Monospace)
        val text = marked("**Çarpım `a ** b` ile.** Sonra `c * d`.", code)
        assertEquals("Çarpım  a ** b  ile. Sonra  c * d .", text.text)
        val strong = text.spanStyles.single { it.item.fontWeight == FontWeight.SemiBold }
        assertEquals("Çarpım  a ** b  ile.", text.text.substring(strong.start, strong.end))
    }

    @Test
    fun a_text_with_no_marks_is_itself() {
        val text = marked("Düz bir cümle.", SpanStyle())
        assertEquals("Düz bir cümle.", text.text)
        assertEquals(0, text.spanStyles.size)
    }

    /** Kodun boyanan parçaları, yazıldıkları gibi, ne olduklarıyla. Boyanmayan bir parça haritada yoktur. */
    private fun kinds(code: String): Map<String, CodeTokenKind> =
        kotlinTokens(code).associate { code.substring(it.start, it.end) to it.kind }
}
