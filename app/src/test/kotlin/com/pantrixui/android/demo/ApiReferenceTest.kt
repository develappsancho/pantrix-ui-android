package com.pantrixui.android.demo

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import com.pantrixui.android.demo.catalog.ApiContent
import com.pantrixui.android.demo.catalog.ApiParameter
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.page.ApiReference
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.theme.AppTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * "API" sekmesinin bir fonksiyonun ne döndürdüğünü söylediği iki yer, burada kurulan bir içerikle: sayfanın adını
 * andığı bir fonksiyonda parametrelerin altında kendi başlığıyla, bir türün fonksiyonunda parametre maddelerinin
 * altında bir madde daha olarak. İkisi de uygulamanın dilindedir.
 *
 * Katalogdaki bir sayfaya bakılmaz: kütüphanede bunu söyleyen tek fonksiyon `jsonViewPaths`'tir ([DemoShellTest] ona
 * bakar) ve bir türün hiçbir fonksiyonu söylemez.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ApiReferenceTest {
    @Test
    fun a_function_says_what_it_returns_under_its_parameters_with_a_label_of_its_own() = reference(Paths) { settings ->
        val parameter = onNodeWithText("Metin.").getUnclippedBoundsInRoot()
        val label = onNodeWithText("Döndürdüğü").getUnclippedBoundsInRoot()
        val told = onNodeWithText("Yollar, sırayla.").getUnclippedBoundsInRoot()
        assertTrue(label.top >= parameter.bottom, "the label is at $label, the parameter at $parameter")
        assertTrue(told.top >= label.bottom, "what it returns is at $told, its label at $label")
        // Başlık öteki başlıklarla aynı hizadadır.
        assertEquals(onNodeWithText("Parametreler").getUnclippedBoundsInRoot().left, label.left)

        settings.language = DemoLanguage.English
        waitForIdle()
        onNodeWithText("Returns").assertExists()
        onNodeWithText("The paths, in order.").assertExists()
        onNodeWithText("Döndürdüğü").assertDoesNotExist()
        onNodeWithText("Yollar, sırayla.").assertDoesNotExist()
    }

    /** Parametresi olmayan bir fonksiyon da ne döndürdüğünü söyler: başlığın üstünde bir parametre listesi yoktur. */
    @Test
    fun a_function_without_parameters_says_what_it_returns_too() = reference(Now) {
        onNodeWithText("Parametreler").assertDoesNotExist()
        val signature = onNodeWithText("İmza").getUnclippedBoundsInRoot()
        val label = onNodeWithText("Döndürdüğü").getUnclippedBoundsInRoot()
        assertTrue(label.top > signature.bottom, "the label is at $label, the signature's at $signature")
        onNodeWithText("Şimdiki an.").assertExists()
    }

    @Test
    fun a_declaration_that_says_nothing_of_what_it_returns_has_no_such_label() = reference(Silent) { settings ->
        onNodeWithText("Parametreler").assertExists()
        onNodeWithText("Döndürdüğü").assertDoesNotExist()
        settings.language = DemoLanguage.English
        waitForIdle()
        onNodeWithText("Parameters").assertExists()
        onNodeWithText("Returns").assertDoesNotExist()
    }

    /**
     * Bir türün fonksiyonu türün satırlarından biridir ve parametreleri açıklamasının altında birer maddedir. Ne
     * döndürdüğü o maddelerin altında bir madde daha olur: onlarla aynı hizada, başında adın yerine başlığıyla.
     */
    @Test
    fun a_function_of_a_type_says_what_it_returns_in_an_item_under_its_parameters() = reference(Colors) { settings ->
        val does = onNodeWithText("Bu renkler, üstlerinde ötekilerle.").getUnclippedBoundsInRoot()
        val parameter = onNodeWithText("üste konan renkler.", substring = true).getUnclippedBoundsInRoot()
        val returns = onNodeWithText("Döndürdüğü: Yeni renkler.").getUnclippedBoundsInRoot()
        assertTrue(returns.top >= parameter.bottom, "what it returns is at $returns, its parameter at $parameter")
        assertEquals(parameter.left, returns.left, "an item starts where the item above it does")
        assertTrue(returns.left > does.left, "an item stands in from the paragraph: $returns, $does")
        // Türün kendisi bir şey döndürmez: bölümün kendi başlığı yoktur.
        onNodeWithText("Döndürdüğü").assertDoesNotExist()
        // Açıklaması olmayan bir fonksiyonda madde tek başına durur, imzasının hemen altında: üstünde boş bir paragraf
        // yoktur. Ne döndürdüğünü söylemeyen fonksiyonun maddesi yoktur ve açıklaması da imzasından o kadar aşağıdadır.
        val alone = onNodeWithText("Döndürdüğü: Boş mu.").getUnclippedBoundsInRoot()
        val plain = onNodeWithText("Hepsini siler.").getUnclippedBoundsInRoot()
        assertEquals(
            plain.top - onNodeWithText("fun clear()").getUnclippedBoundsInRoot().bottom,
            alone.top - onNodeWithText("fun isEmpty(): Boolean").getUnclippedBoundsInRoot().bottom
        )

        settings.language = DemoLanguage.English
        waitForIdle()
        onNodeWithText("Returns: New colours.").assertExists()
        onNodeWithText("Returns: Whether they are empty.").assertExists()
        onNodeWithText("Döndürdüğü: Yeni renkler.").assertDoesNotExist()
        onNodeWithText("Returns").assertDoesNotExist()
    }

    /** [declared]'i tek bölümü olan bir "API" sekmesinde çizer: ilk bölüm açık başlar. Dil ayarlardan değişir. */
    private fun reference(
        declared: ApiContent,
        test: ComposeUiTest.(DemoSettings) -> Unit
    ) = runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
        val settings = DemoSettings()
        setContent { AppTheme(settings = settings) { ApiReference(api = listOf(declared)) } }
        test(settings)
    }

    private companion object {
        const val WIDTH = 1200
        const val HEIGHT = 900

        /** Ne döndürdüğünü söyleyen, bir parametreli bir fonksiyon. */
        val Paths = ApiContent(
            name = "jsonViewPaths",
            kind = "fun",
            description = Bilingual(tr = "Bir belgenin yolları.", en = "The paths of a document."),
            signature = "fun jsonViewPaths(json: String): Set<String>",
            parameters = listOf(ApiParameter("json", "String", null, Bilingual(tr = "Metin.", en = "The text."))),
            returns = Bilingual(tr = "Yollar, sırayla.", en = "The paths, in order.")
        )

        /** Ne döndürdüğünü söyleyen, parametresi olmayan bir fonksiyon. */
        val Now = ApiContent(
            name = "now",
            kind = "fun",
            description = Bilingual(tr = "Saati okur.", en = "Reads the clock."),
            signature = "fun now(): Instant",
            parameters = emptyList(),
            returns = Bilingual(tr = "Şimdiki an.", en = "This instant.")
        )

        /** Ne döndürdüğünü söylemeyen bir fonksiyon. */
        val Silent = ApiContent(
            name = "clear",
            kind = "fun",
            description = Bilingual(tr = "Belgeyi boşaltır.", en = "Empties the document."),
            signature = "fun clear(json: String)",
            parameters = listOf(ApiParameter("json", "String", null, Bilingual(tr = "Metin.", en = "The text.")))
        )

        /**
         * Üç fonksiyonu olan bir tür, üreticinin yazdığı gibi: fonksiyonun adı imzasıdır, parametreleri açıklamasının
         * altında birer maddedir ve ne döndürdüğü adıyla verilir.
         */
        val Colors = ApiContent(
            name = "BadgeColors",
            kind = "class",
            description = Bilingual(tr = "Bir rozetin renkleri.", en = "The colours of a badge."),
            signature = "class BadgeColors",
            parameters = listOf(
                ApiParameter(
                    "fun merge(other: BadgeColors): BadgeColors",
                    "",
                    null,
                    Bilingual(
                        tr = "Bu renkler, üstlerinde ötekilerle.\n\n- `other`: üste konan renkler.",
                        en = "These colours with the others over them.\n\n- `other`: the colours laid over."
                    ),
                    returns = Bilingual(tr = "Yeni renkler.", en = "New colours.")
                ),
                ApiParameter(
                    "fun isEmpty(): Boolean",
                    "",
                    null,
                    Bilingual.None,
                    returns = Bilingual(tr = "Boş mu.", en = "Whether they are empty.")
                ),
                ApiParameter("fun clear()", "", null, Bilingual(tr = "Hepsini siler.", en = "Clears them all."))
            )
        )
    }
}
