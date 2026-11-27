package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.data.pagination.PantrixPageSize
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.l10n.ListConjunction
import com.pantrixui.android.foundation.l10n.LocalPantrixLocale
import com.pantrixui.android.foundation.l10n.LocalPantrixStrings
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.l10n.PantrixTimeWords
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bileşenlerin kendiliğinden söyledikleri: "Kapat", "Yükleniyor", "Sayfada", bir ekran okuyucuya söylenen her şey. Tema
 * onları dilinden alır; uygulamanın kendi metinleri uygulamanındır.
 *
 * - **Dil.** `PantrixLocale` bir dil ve yazısının yönüdür; `forLanguageTag("ar-EG")` yönü etiketten çıkarır.
 *   `PantrixTheme(locale = …)` dili içindekilere verir, `PantrixTheme.locale` en yakın temanınkidir.
 * - **Sözler.** `PantrixStrings` bileşenlerin sözleridir. Türkçe, İngilizce ve Arapça paketleri gelir
 *   (`PantrixStrings.forLocale(locale)`); başka bir dil bir paketin `copy`'siyle verilir: `PantrixTheme(strings = …)`.
 * - **Zamanın sözleri.** `PantrixTimeWords` zamanı sayan sözlerdir: "Son 15 dakika", "~ 2 saat önce", "3 gün sonra";
 *   bir paketin `timeWords`'ü.
 */
@DemoPage(
    DemoComponent.Language,
    api = ["PantrixLocale", "PantrixTimeWords", "LocalPantrixLocale", "LocalPantrixStrings", "ListConjunction"]
)
internal object LanguageDemo

/**
 * Üç paketin sözleri: her satır bir paketin "Kapat"ı, "Yükleniyor"u ve bir sayıyı yazışı. Arapça kendi rakamlarıyla
 * yazar. Paket dilden bulunur: `PantrixStrings.forLocale(PantrixLocale.forLanguageTag("ar-EG"))` Arapçanınkidir.
 */
@DemoExample(DemoComponent.Language, "Üç paket")
@Composable
internal fun LanguagePacks() {
    val packs = listOf(
        "tr" to PantrixStrings.Turkish,
        "en" to PantrixStrings.English,
        "ar-EG" to PantrixStrings.forLocale(PantrixLocale.forLanguageTag("ar-EG"))
    )
    packs.forEach { (tag, strings) ->
        PantrixText(
            text = "$tag · ${strings.close} · ${strings.loading} · ${strings.number(1_234_567)}",
            style = PantrixTheme.typography.footnote
        )
    }
}

/**
 * Pantrix'in paketi olmayan bir dil: Almanca. İçteki temaya `PantrixLocale.forLanguageTag("de-DE")` ve İngilizce
 * paketin Almancaya çevrilmiş bir kopyası verildi. Sayfa boyu seçicisi sözünü yeni paketten okur. Alttaki satır dili ve
 * "Kapat"ı doğrudan yerellerden okur (`LocalPantrixLocale`, `LocalPantrixStrings`).
 */
@DemoExample(DemoComponent.Language, "Pantrix'in bilmediği bir dil", uses = ["GERMAN"])
@Composable
internal fun LanguageOwnPack() {
    var pageSize by remember { mutableIntStateOf(25) }
    PantrixTheme(locale = PantrixLocale.forLanguageTag("de-DE"), strings = GERMAN) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixPageSize(pageSize = pageSize, onPageSizeChange = { pageSize = it }, tagKey = "german_size")
            PantrixText(
                text = "${LocalPantrixLocale.current.languageTag} · ${LocalPantrixStrings.current.close}",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/**
 * Zamanın sözleri üç dilde: bir aralık ("son 15 dakika"), yaklaşık bir geçmiş ("~ 2 saat önce") ve bir gelecek ("3 gün
 * sonra"). Türkçede sayıdan sonra ad tekil kalır, İngilizcede çoğul olur, Arapçada sayıya göre değişir.
 */
@DemoExample(DemoComponent.Language, "Zamanın sözleri")
@Composable
internal fun LanguageTimeWords() {
    listOf(PantrixTimeWords.Turkish, PantrixTimeWords.English, PantrixTimeWords.Arabic).forEach { words ->
        PantrixText(
            text = "${words.last(15, PantrixTimeUnit.Minutes)} · " +
                "${words.ago(2, PantrixTimeUnit.Hours, approximate = true)} · " +
                words.fromNow(3, PantrixTimeUnit.Days, approximate = false),
            style = PantrixTheme.typography.footnote
        )
    }
}

/**
 * Bir tarih ve birkaç ad, her paketin kendi kalıbıyla: `fullDate` haftanın günü olmadan ayın adıyla yazar ("28 Ekim
 * 2026", "October 28, 2026"), `list` adları dilin bağlacıyla bir cümlede birleştirir ("Ada, Grace ve Alan"). Adlardan
 * biri kastedildiğinde `ListConjunction.Or` dilin "veya"sını koyar ("Ada, Grace veya Alan"); `listWithMore`
 * söylemediği adları sonda sayar ("Ada ve 2 tane daha"). Arapça kendi virgülünü ve bağlacını kullanır.
 */
@DemoExample(DemoComponent.Language, "Bir tarih ve bir liste")
@Composable
internal fun LanguageDateAndList() {
    val names = listOf("Ada", "Grace", "Alan")
    listOf(PantrixStrings.Turkish, PantrixStrings.English, PantrixStrings.Arabic).forEach { strings ->
        PantrixText(
            text = "${strings.fullDate(day = 28, month = 10, year = 2026)} · ${strings.list(names)}",
            style = PantrixTheme.typography.footnote
        )
        PantrixText(
            text = "${strings.list(names, ListConjunction.Or)} · ${strings.listWithMore(names.take(1), more = 2)}",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Dilin harfleriyle aramak: `contains` iki metni temanın dilinin küçük harfleriyle karşılaştırır. Türkçede "İ"nin
 * küçüğü "i", "I"nınki "ı"dır: "IŞIK" "ışık"ı bulur, İngilizcede bulmaz. `fold` bir metni o harflere çevirir; sonuç
 * metinle aynı uzunluktadır, bir eşleşmenin yeri metinde de aynı yerdedir.
 */
@DemoExample(DemoComponent.Language, "Dilin harfleriyle arama")
@Composable
internal fun LanguageSearch() {
    var query by remember { mutableStateOf("IŞIK") }
    val places = listOf("Işıklar Caddesi", "İstiklal Caddesi", "Iğdır", "ılık su")
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixTextField(value = query, onValueChange = { query = it }, label = "Ara", tagKey = "search_places")
        listOf(PantrixLocale.Turkish, PantrixLocale.English).forEach { locale ->
            val found = places.filter { locale.contains(it, query) }
            PantrixText(
                text = "${locale.languageTag} · ${locale.fold(query)} · ${found.joinToString().ifEmpty { "—" }}",
                style = PantrixTheme.typography.footnote
            )
        }
    }
}

/** İngilizce paketin Almancaya çevrilmiş birkaç sözü: verilmeyenler İngilizce kalır. */
private val GERMAN = PantrixStrings.English.copy(
    close = "Schließen",
    loading = "Wird geladen",
    perPage = "Pro Seite",
    goToPage = "Gehe zu Seite"
)
