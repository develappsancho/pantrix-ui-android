package com.pantrixui.android.demo.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.demo.catalog.AppName
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.ExampleContent
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Kodun altındaki not: kodun çağırdığı, kütüphanenin değil bu uygulamanın olan adlar ([ExampleContent.appNames]).
 * `LocalExampleEvents` ya da `ownColors` gibi bir ad, kodu kopyalayanın elinde yoktur; not önce bunu ve yerlerine ne
 * geleceğini söyler, sonra her adı ne olduğuyla birlikte sayar. Böyle bir ad yoksa hiçbir şey çizilmez.
 *
 * @param tagKey notun ilk satırının otomasyon anahtarı: `Text_<tagKey>`.
 */
@Composable
internal fun AppNamesNote(
    names: List<AppName>,
    modifier: Modifier = Modifier,
    tagKey: String? = null
) {
    if (names.isEmpty()) return
    val language = LocalDemoLanguage.current
    val style = PantrixTheme.typography.footnote
    val color = PantrixTheme.colors.textSecondary
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        DocText(text = appNamesNote(names.size, language), style = style, color = color, tagKey = tagKey)
        names.forEach { own ->
            DocBullet(text = appNameLine(own, language), style = style, color = color)
        }
    }
}

/**
 * Notun ilk satırı, [language] dilinde: adların demo'nun olduğunu ve yerlerine ne geleceğini söyler. Tek bir ad
 * tekil, birden çoğu çoğul söylenir.
 */
internal fun appNamesNote(
    count: Int,
    language: DemoLanguage
): String = if (count == 1) {
    Bilingual(
        tr = "Bu kodda demo'nun olan, kütüphanenin olmayan bir ad var; kendi uygulamanda yerine kendi kodun gelir:",
        en = "This code calls a name that is the demo's, not the library's; in your own app, your own code takes " +
            "its place:"
    )[language]
} else {
    Bilingual(
        tr = "Bu kodda demo'nun olan, kütüphanenin olmayan adlar var; kendi uygulamanda yerlerine kendi kodun gelir:",
        en = "This code calls names that are the demo's, not the library's; in your own app, your own code takes " +
            "their place:"
    )[language]
}

/** Bir adın satırı: kod olarak adı ve, varsa, uygulamanın onun için söylediği. */
internal fun appNameLine(
    name: AppName,
    language: DemoLanguage
): String {
    val said = name.description[language]
    return if (said.isEmpty()) "`${name.name}`" else "`${name.name}`: $said"
}
