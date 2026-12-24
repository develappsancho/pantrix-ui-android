package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isUnspecified
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.R
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.shell.LocalDemoSettings
import com.pantrixui.android.demo.shell.title
import com.pantrixui.android.demo.theme.PlusJakartaSans
import com.pantrixui.android.demo.theme.Poppins
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.demo.theme.defaultTypography
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.foundation.token.typography.PantrixFont
import com.pantrixui.android.foundation.token.typography.PantrixTypeface
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import com.pantrixui.android.foundation.token.typography.get
import com.pantrixui.android.foundation.token.typography.rememberPantrixFontFamily
import com.pantrixui.android.foundation.token.typography.rememberPantrixTypography
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Temanın yazı ölçeği: `PantrixTheme.typography`. Dokuz stil, büyükten küçüğe. Bir metin boyutunu punto ile değil
 * işiyle ister: sayfanın başlığı `display`'dir, bir kartın başlığı `title`, bir düğmenin etiketi `label`. O işin hangi
 * boyutta ve ağırlıkta yazıldığını tema söyler.
 *
 * Bu sayfadaki ölçüler elle yazılmadı. Her örneğin üstündeki satır stilin adını ve ölçülerini temadaki `TextStyle`'dan
 * okur: `boyut / satır yüksekliği · ağırlık · harf aralığı`. Tip ölçeği ya da yazı tipi değişince burası da
 * kendiliğinden değişir.
 *
 * - **Dokuz stil.** Başlıklar için `display`, `headline` ve `title`; metin için `callout`, `body`, `label`,
 *   `footnote` ve `caption`; kimlik taşıyan metin için `code`.
 * - **Stili verilmeyen yazı `label`'dır.** `PantrixText`, `PantrixLink` ve `PantrixAutoText` kendilerine `style`
 *   verilmediğinde temel yazıyla, `LocalPantrixTextStyle` ile yazılır. Tema onu `label`'la başlatır: bir kontrolün
 *   etiketinin stili. Bir kartın, dialog'un ve popover'ın içinde temel yazı `body`'dir. Bir bölüm kendi temel yazısını
 *   `ProvidePantrixTextStyle` ile verir. Compose Foundation'ın `BasicText`'i bu değeri okumaz: stili verilmeyen
 *   `BasicText` sistemin yazı tipiyle yazar.
 * - **Rolüyle anılan stil.** `TypeRole` ölçeğin bir rolüdür; `PantrixTheme.typography[TypeRole.Body]` onun
 *   stilidir. Bir bileşenin stili yazı tipi tutmadan rolü söyler: metin alanları `TextFieldStyle.textRole` ile, `body`
 *   ile yazar.
 * - **Ölçek ve yazı tipi ayrıdır.** `buildPantrixTypography(fontFamily = …)` ölçeği korur ve yazı tipini değiştirir:
 *   bir markanın ailesi verilir, boyutlar ve ağırlıklar aynı kalır.
 * - **Üç aile.** `fontFamily` metnin, `headingFontFamily` `display`, `headline` ve `title`'ın, `monoFamily` `code`'un
 *   ailesidir. Verilmeyen başlık ailesi metninkidir; verilmeyen eş aralıklı aile `FontFamily.Monospace`'tir.
 * - **Pantrix'in kendi yazı tipi.** `rememberPantrixTypography()` ölçeği kütüphanenin kendi kaynaklarındaki Plus
 *   Jakarta Sans ile verir. Uygulamanın temasına tipografi verilmezse o kullanılır.
 * - **Ağırlıklar.** Kütüphanenin yazı tipi tek bir değişken fonttur: ağırlık ekseni 200'den 800'e uzanır. Android
 *   eksenleri API 26'dan başlayarak okur; daha eski bir Android'de font kendi ağırlığında çizilir, SemiBold ve daha
 *   kalını Android'in kendi kalınlaştırmasıyla.
 * - **Bir uygulamanın yazı tipi.** `PantrixTypeface` bir yazı tipini font dosyalarıyla söyler; her dosya,
 *   uygulamanın `R.font`'undaki kaynağı ve ağırlığıyla bir `PantrixFont`'tur. `rememberPantrixTypography(typeface)`
 *   ölçeği o yazı tipiyle verir; `codeTypeface` kodu kendi yazı tipiyle yazdırır. `rememberPantrixFontFamily` yalnızca
 *   aileyi verir.
 * - **İlk kareden.** Android bir fontu istendiği yerde okur: yazı ilk karesinden kendi yazı tipiyle çizilir, yazı tipi
 *   değişince de yenisiyle. Yazı tipinde olmayan bir karakter, bir Arapça harf gibi, sistemin fontlarıyla çizilir.
 * - **Bir bölümün yazı tipi.** `PantrixTheme(typography = …)` içindeki her bileşene o tipografiyi verir: uygulamanın
 *   tamamına ya da yalnızca bir bölümüne.
 * - **Stil görünüştür, rol değil.** Başlık stiliyle yazılan metin TalkBack için başlık olmaz: onu `PantrixText`'in
 *   `role` parametresi söyler, `TextRole.Heading(level)`.
 * - **Sistemin yazı boyutu.** Ölçeğin boyutları, satır yükseklikleri ve harf aralıkları sp ile verilir: Android'in yazı
 *   boyutu ayarı büyütüldüğünde yazı da onunla büyür.
 */
@DemoPage(
    DemoComponent.Typography,
    api = [
        "PantrixTypography",
        "TypeRole",
        "LocalPantrixTextStyle",
        "ProvidePantrixTextStyle",
        "rememberPantrixTypography",
        "buildPantrixTypography",
        "PantrixTypeface",
        "PantrixFont",
        "rememberPantrixFontFamily"
    ]
)
internal object TypographyDemo

/**
 * Ölçeğin üç başlık stili. `display` sayfanın başlığıdır, çoğunlukla ekranda bir tane olur. `headline` bir bölümün
 * başlığıdır. `title` bir kartın, bir panelin ya da bir dialog'un başlığıdır.
 *
 * Her örneğin üstündeki satır stilin adını ve ölçülerini temadan okur. Üçü, ölçek kurulurken verilen başlık ailesiyle
 * yazılır (`headingFontFamily`).
 */
@DemoExample(DemoComponent.Typography, "Başlıklar", uses = ["TypeSpecimen", "metrics"])
@Composable
internal fun TypographyHeadings() {
    val type = PantrixTheme.typography
    TypeSpecimen(name = "display", style = type.display, text = "Tasarım sistemi")
    TypeSpecimen(name = "headline", style = type.headline, text = "Son siparişler")
    TypeSpecimen(name = "title", style = type.title, text = "Ödeme yöntemi")
}

/**
 * Metnin beş stili, büyükten küçüğe, her biri kullanılacağı yerde göreceği türden bir metinle. `callout` öne çıkan
 * gövdedir: bir giriş paragrafı, boş bir ekranın açıklaması. `body` gövde metnidir: bir paragraf, bir açıklama, bir
 * alana yazılan. `label` bir kontrolün etiketidir: düğme, sekme, form alanının adı. `footnote` yardım metnidir:
 * bir formun yardım metni, bir hatanın açıklaması. `caption` üst veridir: bir zaman, bir sayaç, bir tablo hücresinin
 * ayrıntısı.
 *
 * Gövde örneğinde Türkçe harflerin hepsi var ve paragraf birden çok satır sürer: satır yüksekliği orada görünür.
 */
@DemoExample(DemoComponent.Typography, "Metin stilleri", uses = ["TypeSpecimen"])
@Composable
internal fun TypographyTextStyles() {
    val type = PantrixTheme.typography
    TypeSpecimen(
        name = "callout",
        style = type.callout,
        text = "Henüz bir siparişin yok. İlk siparişini verdiğinde burada görünecek."
    )
    TypeSpecimen(
        name = "body",
        style = type.body,
        text = "Pijamalı hasta yağız şoföre çabucak güvendi. " +
            "Bu paragraf, satır yüksekliğinin birden çok satırda nasıl durduğunu gösterir."
    )
    TypeSpecimen(name = "label", style = type.label, text = "Sepete ekle")
    TypeSpecimen(name = "footnote", style = type.footnote, text = "Şifren en az 8 karakter olmalı.")
    TypeSpecimen(name = "caption", style = type.caption, text = "2 dakika önce güncellendi · 3 / 5")
}

/**
 * `code` kimlik taşıyan metnin stilidir: bir sipariş numarası, bir olay adı, bir kod parçası. Eş aralıklı bir aileyle
 * yazılır.
 *
 * Aile `buildPantrixTypography`'nin `monoFamily` parametresidir. Bir cümlenin içindeki tek bir kimlik için stilin
 * tamamı değil yalnızca ailesi alınır: ikinci satırdaki numara `code`'un ailesiyle, cümlenin kendi boyutunda yazıldı.
 */
@DemoExample(DemoComponent.Typography, "Kod ve eş aralıklı aile", uses = ["TypeSpecimen"])
@Composable
internal fun TypographyCode() {
    val type = PantrixTheme.typography
    TypeSpecimen(name = "code", style = type.code, text = "order_id = 8F2A-19C4")
    PantrixText(
        text = buildAnnotatedString {
            append("Sipariş ")
            withStyle(SpanStyle(fontFamily = type.code.fontFamily)) { append("8F2A-19C4") }
            append(" kargoya verildi.")
        },
        style = type.body
    )
}

/**
 * İlk yazıya stil verilmedi, ikincisine `label` verildi: ikisi aynı çizilir. `PantrixText` kendisine `style`
 * verilmediğinde temanın `label` stiliyle yazılır; `PantrixLink` ve `PantrixAutoText` de öyle.
 *
 * `label` bir kontrolün etiketinin stilidir. Bir paragraf, bir başlık ya da bir dipnot stilini açıkça ister:
 * `style = PantrixTheme.typography.body`.
 */
@DemoExample(DemoComponent.Typography, "Stili verilmeyen yazı")
@Composable
internal fun TypographyNoStyle() {
    PantrixText(text = "Stil verilmedi: Sepete ekle", tagKey = "no_style")
    PantrixText(text = "Stil label: Sepete ekle", style = PantrixTheme.typography.label, tagKey = "label_style")
    PantrixText(
        text = "label · ${PantrixTheme.typography.label.metrics()}",
        style = PantrixTheme.typography.caption,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Bir bölüm içindeki stili verilmeyen yazının stilini kendisi verir: `ProvidePantrixTextStyle`. Burada bir paragraf
 * bölümü `body` ile yazıyor. İçindeki bir bölüm yalnız kalınlığı verir: verdiği alan çevresindekinin üstüne gelir,
 * vermediği boyut ve satır yüksekliği olduğu gibi kalır. Stili açıkça verilen yazı yine kendi stilindedir.
 *
 * Bir bölümün temel yazısını `LocalPantrixTextStyle` söyler: son satır onu okur.
 */
@DemoExample(DemoComponent.Typography, "Bir bölümün temel yazısı")
@Composable
internal fun TypographyBaseOfAPart() {
    ProvidePantrixTextStyle(PantrixTheme.typography.body) {
        PantrixText(text = "Bu bölümde stili verilmeyen yazı body ile yazılır.", tagKey = "part_body")
        ProvidePantrixTextStyle(TextStyle(fontWeight = FontWeight.Bold)) {
            PantrixText(text = "İçindeki bir bölüm yalnız kalınlığını değiştirir.", tagKey = "part_bold")
        }
        PantrixText(
            text = "Stili açıkça verilen yazı kendi stilindedir.",
            style = PantrixTheme.typography.footnote,
            tagKey = "part_footnote"
        )
        PantrixText(
            text = "Bu bölümün temel yazısı: ${LocalPantrixTextStyle.current.metrics()}",
            style = PantrixTheme.typography.caption,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * Bir stil yerinde değiştirilebilir: `copy(fontWeight = …)` stilin boyutunu ve satır yüksekliğini korur, ağırlığını
 * değiştirir. Burada `body` stili yedi ağırlıkta.
 *
 * Yazı tipi burada temadan alınmadı, `rememberPantrixTypography()` ile kütüphanenin kendisinden alındı: o tek bir
 * değişken fonttur ve ağırlık ekseni 200'den 800'e uzanır; buradaki yedi ağırlığın her biri o eksende bir noktadır.
 * API 26'dan eski bir Android'de eksen okunmaz: ince ağırlıklar fontun kendi ağırlığında, SemiBold ve daha kalını
 * Android'in kalınlaştırmasıyla çizilir.
 */
@DemoExample(DemoComponent.Typography, "Ağırlıklar")
@Composable
internal fun TypographyWeights() {
    val body = rememberPantrixTypography().body
    val weights = listOf(
        "ExtraLight" to FontWeight.ExtraLight,
        "Light" to FontWeight.Light,
        "Normal" to FontWeight.Normal,
        "Medium" to FontWeight.Medium,
        "SemiBold" to FontWeight.SemiBold,
        "Bold" to FontWeight.Bold,
        "ExtraBold" to FontWeight.ExtraBold
    )
    Column {
        weights.forEach { (name, weight) ->
            PantrixText(text = "$name · Pijamalı hasta yağız şoföre güvendi", style = body.copy(fontWeight = weight))
        }
    }
}

/**
 * Uygulamanın kendi yazı tipi: `buildPantrixTypography(fontFamily = …)` Pantrix'in ölçeğini korur ve yazı tipini
 * değiştirir. Burada aile Poppins'tir, uygulamanın kendi font dosyalarından; `PantrixTheme(typography = …)` onu
 * içindeki her bileşene verir.
 *
 * Her örneğin üstündeki satır ölçülerin aynı kaldığını gösterir: boyut, satır yüksekliği, ağırlık ve harf aralığı
 * ölçeğinkilerdir, değişen yalnızca harflerin kendisidir.
 */
@DemoExample(DemoComponent.Typography, "Kendi yazı tipin", uses = ["TypeSpecimen"])
@Composable
internal fun TypographyOwnFont() {
    val poppins = rememberPantrixFontFamily(Poppins)
    val typography: PantrixTypography = remember(poppins) { buildPantrixTypography(fontFamily = poppins) }
    PantrixTheme(typography = typography) {
        val type = PantrixTheme.typography
        TypeSpecimen(name = "headline", style = type.headline, text = "Son siparişler")
        TypeSpecimen(name = "body", style = type.body, text = "Pijamalı hasta yağız şoföre çabucak güvendi.")
        TypeSpecimen(name = "label", style = type.label, text = "Sepete ekle")
    }
}

/**
 * Başlıklar ve metin ayrı ailelerde olabilir. `headingFontFamily` yalnızca `display`, `headline` ve `title`'ın
 * ailesidir; gerisi `fontFamily` ile yazılır. Burada başlık Poppins, altındaki paragraf Plus Jakarta Sans.
 *
 * `headingFontFamily` verilmezse başlıklar da `fontFamily` ile yazılır.
 */
@DemoExample(DemoComponent.Typography, "Başlıklar başka bir ailede")
@Composable
internal fun TypographyHeadingFamily() {
    val text = rememberPantrixFontFamily(PlusJakartaSans)
    val headings = rememberPantrixFontFamily(Poppins)
    val typography = remember(text, headings) {
        buildPantrixTypography(fontFamily = text, headingFontFamily = headings)
    }
    PantrixTheme(typography = typography) {
        PantrixText(text = "Son siparişler", style = PantrixTheme.typography.headline)
        PantrixText(
            text = "Henüz bir siparişin yok. İlk siparişini verdiğinde burada görünecek.",
            style = PantrixTheme.typography.body
        )
    }
}

/**
 * Bu uygulamanın üç tipografisi var: kütüphanenin kendisi (`rememberPantrixTypography()`), uygulamanın kendi
 * dosyalarından Plus Jakarta Sans ve Poppins. Üçü de aynı ölçektir. İlk ikisi yazı tipi olarak da aynıdır: kütüphanenin
 * kendi yazı tipi de Plus Jakarta Sans'tır, değişen yalnızca font dosyalarıdır. Harfleri başka olan Poppins'tir. Burada
 * her biri kendi temasının içinde, alt alta duruyor; "seçili" yazan, uygulamanın şu anki tipografisidir.
 *
 * "Ayarlar"daki "Yazı tipi" seçimi ve üst bar'daki menü uygulamanın tamamını ötekine geçirir. Seçim bir state'tir:
 * değiştiğinde tema yeniden kurulur ve her sayfa yeni yazı tipiyle çizilir.
 */
@DemoExample(DemoComponent.Typography, "Uygulamanın üç tipografisi")
@Composable
internal fun TypographyOfTheApp() {
    val chosen = LocalDemoSettings.current.typography
    TypographyStyle.entries.forEach { style ->
        PantrixTheme(typography = defaultTypography(style)) {
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                PantrixText(
                    text = if (style == chosen) "${style.title.here} · seçili" else style.title.here,
                    style = PantrixTheme.typography.caption,
                    color = PantrixTheme.colors.textSecondary
                )
                PantrixText(text = "Son siparişler", style = PantrixTheme.typography.headline)
                PantrixText(
                    text = "Pijamalı hasta yağız şoföre çabucak güvendi.",
                    style = PantrixTheme.typography.body
                )
            }
        }
    }
}

/**
 * Ölçeğin dokuz rolü, işleriyle: `TypeRole` bir yazının ne olduğunu söyler, `typography[role]` onun stilini verir. Bir
 * bileşenin stili de yazısını böyle, bir rolle söyler: tema değişince stil değil, rolün stili değişir.
 */
@DemoExample(DemoComponent.Typography, "Rolüyle bir stil")
@Composable
internal fun TypographyByRole() {
    val typography = PantrixTheme.typography
    TypeRole.entries.forEach { role ->
        PantrixText(text = role.name, style = typography[role], tagKey = "role_${role.name.lowercase()}")
    }
}

/**
 * Bir yazı tipi dosyalarından kurulur: her `PantrixFont` uygulamanın `R.font`'undaki bir dosya ve onun ağırlığıdır,
 * bir `PantrixTypeface` onların listesidir. `rememberPantrixFontFamily` dosyalardan bir aile kurar.
 *
 * Android fontu istendiği yerde okur: başlık ilk karesinden Poppins'le çizilir, beklenecek bir şey yoktur. Poppins'te
 * olmayan Arapça harfler sistemin fontlarıyla çizilir: satırın ikinci yarısı.
 */
@DemoExample(DemoComponent.Typography, "Dosyalarından bir yazı tipi", uses = ["HEADINGS"])
@Composable
internal fun TypographyFromFiles() {
    val family = rememberPantrixFontFamily(HEADINGS)
    PantrixText(
        text = "Poppins'in iki dosyası: normal ve kalın",
        style = PantrixTheme.typography.caption,
        color = PantrixTheme.colors.textSecondary
    )
    PantrixText(
        text = "Kış koleksiyonu · مجموعة الشتاء",
        style = PantrixTheme.typography.headline.copy(fontFamily = family)
    )
}

/**
 * Kodun yazı tipi metninkinden ayrı verilir: `rememberPantrixTypography(typeface, codeTypeface)` ölçeği `typeface` ile,
 * `code` stilini `codeTypeface` ile kurar. Verilmezse kod `FontFamily.Monospace` ile yazılır. Bir marka burada kendi eş
 * aralıklı yazı tipini verir; bu demo yalnızca iki aile taşıdığı için kod Poppins'le yazıldı.
 */
@DemoExample(DemoComponent.Typography, "Kodun kendi yazı tipi", uses = ["TypeSpecimen"])
@Composable
internal fun TypographyCodeTypeface() {
    val type = rememberPantrixTypography(PlusJakartaSans, codeTypeface = Poppins)
    TypeSpecimen(name = "body", style = type.body, text = "Sipariş kargoya verildi.")
    TypeSpecimen(name = "code", style = type.code, text = "order_id = 8F2A-19C4")
}

/** Bir stilin örneği: üstünde adı ve temadan okunan ölçüleri, altında o stille yazılmış [text]. */
@Composable
private fun TypeSpecimen(
    name: String,
    style: TextStyle,
    text: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixText(
            text = "$name · ${style.metrics()}",
            style = PantrixTheme.typography.caption,
            color = PantrixTheme.colors.textSecondary
        )
        PantrixText(text = text, style = style)
    }
}

/** `36 / 42 · Bold · harf aralığı -0.75`: boyut / satır yüksekliği, ağırlık ve harf aralığı. */
private fun TextStyle.metrics(): String = "${fontSize.formatted()} / ${lineHeight.formatted()} · " +
    "${fontWeight.label()} · harf aralığı ${letterSpacing.formatted()}"

/** En çok iki ondalıkla: `44.0` değil `44`, `0.75` olduğu gibi. */
private fun TextUnit.formatted(): String {
    if (isUnspecified) return "-"
    val hundredths = (value * 100).roundToInt()
    val sign = if (hundredths < 0) "-" else ""
    val whole = abs(hundredths) / 100
    val fraction = abs(hundredths) % 100
    val number = when {
        fraction == 0 -> "$whole"
        fraction % 10 == 0 -> "$whole.${fraction / 10}"
        else -> "$whole.${fraction.toString().padStart(2, '0')}"
    }
    return if (isEm) "$sign$number em" else "$sign$number"
}

/** Ağırlığın adı, 700 için `Bold`. */
private fun FontWeight?.label(): String = when (val weight = this?.weight) {
    null -> "-"
    100 -> "Thin"
    200 -> "ExtraLight"
    300 -> "Light"
    400 -> "Normal"
    500 -> "Medium"
    600 -> "SemiBold"
    700 -> "Bold"
    800 -> "ExtraBold"
    900 -> "Black"
    else -> "$weight"
}

/** Başlıkların yazı tipi: Poppins'in iki dosyası, normal ve kalın. */
private val HEADINGS = PantrixTypeface(
    PantrixFont(R.font.poppins_regular, FontWeight.Normal),
    PantrixFont(R.font.poppins_bold, FontWeight.Bold)
)
