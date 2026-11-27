package com.pantrixui.android.demo.shell

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity

/**
 * Görünüş ayarları: tema, yazı tipi, yoğunluk ve yazı yönü. Her biri uygulamanın tamamına hemen uygulanır: ayar
 * değiştirilir, sonra istenen bileşenin sayfası açılıp öyle görülür.
 *
 * Bir bileşen kütüphanesinin sözü, bileşenlerinin her temada, her yazı tipinde ve iki yönde de doğru durmasıdır; bu
 * sayfa onu sınamanın yoludur. Ayarlar [LocalDemoSettings]'ten okunur ve oraya yazılır.
 */
@Composable
internal fun SettingsPage(modifier: Modifier = Modifier) {
    val settings = LocalDemoSettings.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        Setting(
            title = said(tr = "Dil", en = "Language"),
            summary = said(
                tr = "Uygulamanın dili: kabuğun metinleri, sayfalar, örnekler ve API açıklamaları birlikte değişir. " +
                    "Bileşenlerin kendiliğinden söyledikleri de ona uyar. Uygulama cihazın dilinde açılır.",
                en = "The app's language: the shell's texts, the pages, the examples and the API descriptions " +
                    "change together. What the components say by themselves follows it too. The app opens in the " +
                    "device's language."
            )
        ) {
            PantrixSegmentButton(
                // Bir dilin adı kendi dilinde yazar: Türkçe bilmeyen "English"i, İngilizce bilmeyen "Türkçe"yi bulur.
                options = DemoLanguage.entries.map { SegmentOption(value = it, label = it.title, tagKey = it.name) },
                selected = settings.language,
                onSelect = { settings.language = it },
                tagKey = "language"
            )
        }
        Setting(
            title = said(tr = "Tema", en = "Theme"),
            summary = said(
                tr = "\"Sistem\" cihazın açık ya da koyu modunu izler. Renkler temanın rollerinden gelir: bir " +
                    "bileşen rengini değil rolünü bilir, tema değişince kendiliğinden değişir.",
                en = "\"System\" follows the device's light or dark mode. The colours come from the theme's roles: " +
                    "a component knows its role, not its colour, and changes by itself when the theme does."
            )
        ) {
            PantrixSegmentButton(
                options = ThemeMode.entries.map { SegmentOption(value = it, label = it.title.here, tagKey = it.name) },
                selected = settings.theme,
                onSelect = { settings.theme = it },
                tagKey = "theme"
            )
        }
        Setting(
            title = said(tr = "Yazı tipi", en = "Typeface"),
            summary = said(
                tr = "Yazı ölçeği aynı kalır, yalnızca yazı tipi değişir: her bileşen metnini ölçekten aldığı için " +
                    "hiçbirine dokunmak gerekmez.",
                en = "The type scale stays as it is and only the typeface changes: every component takes its text " +
                    "from the scale, so none of them has to be touched."
            )
        ) {
            PantrixSegmentButton(
                options = TypographyStyle.entries.map { style ->
                    SegmentOption(value = style, label = style.shortTitle.here, tagKey = style.name)
                },
                selected = settings.typography,
                onSelect = { settings.typography = it },
                tagKey = "typography"
            )
        }
        Setting(
            title = said(tr = "Yoğunluk", en = "Density"),
            summary = said(
                tr = "Bileşenlerin içindeki ve aralarındaki boşluğun ölçeği. Dokunma hedefleri Android'in 48 dp'lik " +
                    "en küçük ölçüsünün altına inmez.",
                en = "The scale of the room inside the components and between them. Touch targets never go below " +
                    "Android's smallest, 48 dp."
            )
        ) {
            PantrixSegmentButton(
                options = PantrixDensity.entries.map {
                    SegmentOption(value = it, label = it.title.here, tagKey = it.name)
                },
                selected = settings.density,
                onSelect = { settings.density = it },
                tagKey = "density"
            )
        }
        Setting(
            title = said(tr = "Yazı yönü", en = "Reading direction"),
            summary = said(
                tr = "Arapça ya da İbranice bir arayüzde her şey aynalanır: başlangıç kenarı sağdadır, geri oku " +
                    "sağa bakar. Bileşenler sol ve sağı değil başlangıcı ve bitişi bilir.",
                en = "In an Arabic or a Hebrew interface everything is mirrored: the start edge is on the right, " +
                    "and the back arrow points right. The components know start and end, not left and right."
            )
        ) {
            PantrixSwitchButton(
                checked = settings.rightToLeft,
                onCheckedChange = { settings.rightToLeft = it },
                label = said(tr = "Sağdan sola", en = "Right to left"),
                supportingText = said(
                    tr = "Uygulamanın tamamını sağdan sola çizer.",
                    en = "Draws the whole app from right to left."
                ),
                tagKey = "right_to_left"
            )
        }
        Setting(
            title = said(tr = "Tanılama", en = "Diagnostics"),
            summary = said(
                tr = "Temanın tanılaması yalnızca çalışan bir ekranın gösterebildiği kusurları arar: iki düğümde aynı " +
                    "etiket, okunmayan renkler, sıkışan bir dokunma hedefi, boş bir ad. Bulduğu, sağ alttaki " +
                    "düğmede ve Logcat'te görünür.",
                en = "The theme's diagnostics look for the defects only a running screen shows: one tag on two " +
                    "nodes, colours that do not read, a squeezed touch target, a blank name. What they find shows " +
                    "on the button at the bottom end and in Logcat."
            )
        ) {
            PantrixSwitchButton(
                checked = settings.diagnostics,
                onCheckedChange = { settings.diagnostics = it },
                label = said(tr = "Tanılama açık", en = "Diagnostics on"),
                tagKey = "diagnostics"
            )
        }
        About()
    }
}

/** Bir ayarın kartı: adı, ne işe yaradığını anlatan bir iki cümle ve altında denetimi. */
@Composable
private fun Setting(
    title: String,
    summary: String,
    control: @Composable () -> Unit
) {
    val spacing = PantrixTheme.spacing
    PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined) {
        PantrixText(text = title, style = PantrixTheme.typography.callout, role = TextRole.Heading(level = 2))
        PantrixText(
            text = summary,
            modifier = Modifier.padding(top = spacing.xs, bottom = spacing.md),
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
        control()
    }
}

/**
 * Uygulamanın nerede çalıştığı, temanın gördüğü hâliyle: Android'in sürümü, pencerenin şu anki sınıfları ve, katlanan
 * bir telefonda, duruşu.
 */
@Composable
private fun About() {
    val window = PantrixTheme.window
    val posture = when {
        window.posture.isBook -> said(tr = "Kitap", en = "Book")
        window.posture.isTabletop -> said(tr = "Masa", en = "Tabletop")
        else -> said(tr = "Düz", en = "Flat")
    }
    Setting(
        title = said(tr = "Bu cihaz", en = "This device"),
        summary = said(
            tr = "Bileşenlerin düzenleri pencerenin sınıfına, katlanan bir telefonda da duruşuna göre seçilir.",
            en = "The components' layouts are chosen by the window's class, and on a foldable by its posture too."
        )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
            Fact(name = "Android", value = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            Fact(name = said(tr = "Pencere genişliği", en = "Window width"), value = window.widthClass.name)
            Fact(name = said(tr = "Pencere yüksekliği", en = "Window height"), value = window.heightClass.name)
            Fact(name = said(tr = "Duruş", en = "Posture"), value = posture)
        }
    }
}

@Composable
private fun Fact(
    name: String,
    value: String
) {
    PantrixText(text = "$name: $value", style = PantrixTheme.typography.footnote)
}

/** Yazı tipinin, dar bir telefonda üç bölmeli bir düğmeye sığan kısa adı. */
private val TypographyStyle.shortTitle: Bilingual
    get() = when (this) {
        TypographyStyle.NONE -> Bilingual(tr = "Varsayılan", en = "Default")
        TypographyStyle.PLUS_JAKARTA_SANS -> Bilingual(tr = "Jakarta", en = "Jakarta")
        TypographyStyle.POPPINS -> Bilingual(tr = "Poppins", en = "Poppins")
    }
