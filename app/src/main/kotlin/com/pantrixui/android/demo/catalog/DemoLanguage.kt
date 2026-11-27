package com.pantrixui.android.demo.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.systemPantrixLocale

/**
 * Uygulamanın konuştuğu iki dil. Uygulama cihazın dilinde açılır ([ofSystem]) ve dil "Ayarlar"dan ya da üst bar'daki
 * düğmeden değiştirilir; değişince uygulamanın her sözü değişir: kabuğun metinleri, sayfaların özeti ve örnek
 * açıklamaları, API sekmesindeki açıklamalar, örneklerin kendi içindeki metinler ve bileşenlerin kendiliğinden
 * söyledikleri ("Kapat", "Yükleniyor").
 *
 * @property title dilin kendi dilindeki adı: seçicide öyle yazar, hangi dil seçili olursa olsun.
 * @property locale bileşenlerin kendiliğinden söylediklerinin dili.
 */
enum class DemoLanguage(
    val title: String,
    val locale: PantrixLocale
) {
    Turkish(title = "Türkçe", locale = PantrixLocale.Turkish),
    English(title = "English", locale = PantrixLocale.English);

    companion object {
        /**
         * Cihazın dili: Türkçe bir cihazda Türkçe, başka her dilde İngilizce. Sistemin dili, kütüphanenin okuduğu
         * gibi, yapılandırmanın ilk dilidir (`systemPantrixLocale()`).
         */
        @Composable
        fun ofSystem(): DemoLanguage = if (systemPantrixLocale().language == "tr") Turkish else English
    }
}

/**
 * Uygulamanın o anki dili, içindeki her ekrana. Uygulamanın dışında, bir testte tek başına çizilen bir sayfada
 * Türkçedir: sayfalar Türkçe yazıldı ve testler o metinlere bakar.
 */
val LocalDemoLanguage: ProvidableCompositionLocal<DemoLanguage> = staticCompositionLocalOf { DemoLanguage.Turkish }

/**
 * İki dilde bir metin.
 *
 * Uygulamanın kaynaklardan okuduğu metinler tek bir dilde yazılıdır: sayfaların ve örneklerin açıklamaları Türkçe,
 * kütüphanenin kendi belgeleri İngilizce. Ötekinin dili uygulamanın yanında tutulur (`src/main/translations`) ve
 * katalog ikisini birlikte taşır. Kaynakta değişen bir metnin çevirisi kalmaz; yenisi yazılana dek iki alan da onu
 * kaynaktaki gibi taşır. Hangilerinin eksik olduğunu `generatedUntranslated` söyler.
 */
@Immutable
class Bilingual(
    val tr: String,
    val en: String
) {
    /** Metnin [language] dilindeki hâli. */
    operator fun get(language: DemoLanguage): String = if (language == DemoLanguage.English) en else tr

    companion object {
        /** Hiçbir şey söylemeyen metin: açıklaması olmayan bir parametre, notu olmayan bir varsayılan. */
        val None = Bilingual(tr = "", en = "")
    }
}

/** Metnin uygulamanın o anki dilindeki hâli. */
val Bilingual.here: String
    @Composable
    @ReadOnlyComposable
    get() = this[LocalDemoLanguage.current]

/**
 * İki dilde yazılmış bir metnin, uygulamanın o anki dilindeki hâli: kabuğun kendi metinleri için, ve bir örnekte,
 * içinde harf olmadığı için çeviri dosyasının bilmediği bir yazı için, bir yüzde gibi. Metnin iki dili kullanıldığı
 * yerde yan yana durur; bir düğmenin adını değiştiren ikisini birlikte görür.
 */
@Composable
@ReadOnlyComposable
fun said(
    tr: String,
    en: String
): String = if (LocalDemoLanguage.current == DemoLanguage.English) en else tr
