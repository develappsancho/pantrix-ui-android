package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.theme.Poppins
import com.pantrixui.android.demo.theme.ownColors
import com.pantrixui.android.foundation.a11y.LocalPantrixPlatform
import com.pantrixui.android.foundation.adaptive.LocalPantrixLayouts
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.l10n.LocalPantrixLocale
import com.pantrixui.android.foundation.l10n.LocalPantrixStrings
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixPreviewTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.LocalPantrixColors
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.PantrixPalette
import com.pantrixui.android.foundation.token.color.rememberPantrixColors
import com.pantrixui.android.foundation.token.density.LocalPantrixDensity
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.elevation.LocalPantrixElevation
import com.pantrixui.android.foundation.token.motion.LocalPantrixMotion
import com.pantrixui.android.foundation.token.shape.LocalPantrixShapes
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.spacing.LocalPantrixSpacing
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.foundation.token.typography.LocalPantrixTypography
import com.pantrixui.android.foundation.token.typography.PantrixTypeface
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import com.pantrixui.android.foundation.token.typography.rememberPantrixFontFamily
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * İç içe tema: ekranın bir bölümü farklı görünecekse o bölüm ikinci bir `PantrixTheme` ile sarılır ve yalnızca değişen
 * şey verilir. İçteki tema, kendisine verilmeyen her ayarı dıştakinden alır; verilen onun olur.
 *
 * Örneklerde temanın o noktadaki değerleri satır satır yazar. Dıştaki temanınkinden farklı olan satırın sonunda
 * "(değişti)" durur: içteki temanın neyi değiştirdiği, neyi dıştakinden aldığı oradan okunur.
 *
 * - **Yalnızca verilen değişir.** Uygulamanın temasına söylediği dokunma hedefi, yoğunluk, dil ve metinleri, stiller
 *   ve olayların gittiği yer içteki temada da dıştakinindir.
 * - **Koyu ya da açık bölüm.** `darkTheme` verilmeyen bir tema, çevresindeki kadar koyudur ve onun renklerini korur.
 *   Açık bir temanın içinde koyu olması söylenirse dıştaki temanın kurulduğu preset'in koyu renklerini, preset yoksa
 *   Pantrix'in kendi koyu setini alır.
 * - **Kendi renkleri.** `colors` verilen bölüm o setle çizilir: tek bir rolü değişmiş bir set de olabilir.
 * - **Yoğunluk bir kez uygulanır.** `density` boşlukları ve yükseklikleri içteki temanın yoğunluğuyla ölçekler:
 *   dıştakinin üstüne değil, onun yerine. `Compact` dokunma hedefini küçültmez.
 * - **Dil ve yazı yönü.** `locale` verilen bölümde bileşenlerin kendiliğinden söyledikleri o dildedir ve yazı yönü o
 *   dilin yönüdür.
 * - **Olaylar.** `analytics` verilmeyen bir bölümün bileşenleri olaylarını dıştaki temanın verdiği yere bildirir.
 * - **Preset.** `PantrixTheme(preset = …)` bir bölümü bir markanın görünüşüne sokar: renkler, tipografi, şekiller ve
 *   bileşen ayarları preset'indir, gerisi dıştaki temanın. Bölüm, sistem ne derse desin, çevresindeki tema kadar
 *   koyudur.
 * - **Okurun seçtiği koyuluk.** `rememberPantrixColors(preset, darkTheme)` preset'in açık ya da koyu setini verir. En
 *   dıştaki tema durum çubuğunun ve gezinme çubuğunun simgelerini kendi koyuluğuna uydurur; çubuklarını kendisi
 *   ayarlayan uygulama `followSystemBars = false` verir.
 * - **Tema zemin çizmez.** Koyu bir bölümün zeminini, temanın içine konan bir `PantrixSurface` ya da bir kart çizer.
 * - **Tema bir düzen değildir.** İçindekileri, temanın içinde durduğu düzen yerleştirir: tema orada yokmuş gibi.
 * - **Önizlemenin teması.** `PantrixPreviewTheme` bir önizlemeyi verilen koyulukta, pencerede ve saatte çizer;
 *   uygulamanın teması onun içine konur ve bunları korur.
 */
@DemoPage(
    DemoComponent.ThemeInsideAnother,
    api = [
        "PantrixTheme", "PantrixDensity", "PantrixLocale", "PantrixAnalytics", "PantrixUiEvent", "DesignPreset",
        "PantrixPreviewTheme"
    ]
)
internal object NestedThemeDemo

/**
 * Çevresinin tersi renkte bir bölüm: açık temada koyu, koyu temada açık. İçteki temaya yalnızca `darkTheme` verilir;
 * yoğunluk, dokunma hedefi ve dil dıştaki temanınkidir. Satırlara bak: yalnızca "Renkler" değişti.
 *
 * Tema zemin çizmez. Bölümün zeminini içindeki `PantrixSurface` çizer: içteki temanın `surface` rengiyle. Yazı,
 * checkbox ve satırlar da renklerini içteki temadan okur.
 *
 * Anahtarı kapat: bölüme çevresinin kendi rengi söylenir, tema dıştakinin renklerini korur ve hiçbir satır değişmez.
 *
 * Bölümün içindeki `PantrixTheme.isDark` bölümün koyu olup olmadığını söyler: renklerini kendisi seçen bir uygulama
 * teması, bir kod düzenleyicinin sözdizimi renkleri, onu okur ve çevresindeki koyu temaya uyar.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Tersi renkte bölüm", uses = ["ThemeValueLines", "themeValues"])
@Composable
internal fun NestedThemeOppositeColors() {
    val outer = themeValues()
    var opposite by rememberSaveable { mutableStateOf(true) }
    var subscribed by rememberSaveable { mutableStateOf(false) }
    // Bölüm çevresinin tersidir: adı da çevresine göre söylenir.
    val named = if (outer.isDark) "Açık" else "Koyu"
    val dark = if (opposite) !outer.isDark else outer.isDark
    PantrixSwitchButton(
        checked = opposite,
        onCheckedChange = { opposite = it },
        label = "Bölüm sayfanın tersi renkte olsun",
        tagKey = "opposite_colors"
    )
    PantrixTheme(darkTheme = dark) {
        PantrixSurface(modifier = Modifier.fillMaxWidth().testTag("dark_part_ground")) {
            Column(
                modifier = Modifier.padding(PantrixTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText(text = "$named bölüm: yalnızca renkler değişir", style = PantrixTheme.typography.callout)
                ThemeValueLines(tagKey = "dark_part", outer = outer)
                PantrixText(text = "PantrixTheme.isDark = ${PantrixTheme.isDark}", style = PantrixTheme.typography.code)
                PantrixCheckbox(
                    checked = subscribed,
                    onCheckedChange = { subscribed = it },
                    label = "Bültene abone ol",
                    tagKey = "subscribe_in_dark_part"
                )
            }
        }
    }
    PantrixText(
        text = "PantrixTheme(darkTheme = $dark) { PantrixSurface { … } }",
        style = PantrixTheme.typography.code
    )
}

/**
 * Dıştaki temaya yalnızca bileşenlerin olaylarını sayan bir `analytics` verildi. Satırlar onun içinde yazar: renkler,
 * yoğunluk ve dil uygulamanın temasından gelir, hiçbiri değişmedi.
 *
 * Onun içindeki bölüm de bir temadır ve ona yalnızca `darkTheme` verildi. "Kaydet"e bas: olay, bölümün temasının
 * içinden, dıştaki temanın sayacına gider. Bölümün teması `analytics` vermez; dıştakininkini alır.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Dıştaki temaya giden olaylar", uses = ["ThemeValueLines"])
@Composable
internal fun NestedThemeEvents() {
    var reported by rememberSaveable { mutableIntStateOf(0) }
    var lastEvent by rememberSaveable { mutableStateOf("") }
    val counter = remember {
        PantrixAnalytics { event ->
            reported++
            lastEvent = "${event.component} · ${event.action}"
        }
    }
    PantrixTheme(analytics = counter) {
        val around = themeValues()
        ThemeValueLines(tagKey = "page")
        PantrixTheme(darkTheme = !around.isDark) {
            PantrixSurface(modifier = Modifier.fillMaxWidth()) {
                PantrixButton(
                    text = "Kaydet",
                    onClick = {},
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    tagKey = "save_in_dark_part"
                )
            }
        }
    }
    PantrixText(text = "Raporlanan olay: $reported", tagKey = "reported")
    if (lastEvent.isNotEmpty()) {
        PantrixText(
            text = "Son olay: $lastEvent",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "last_event"
        )
    }
}

/**
 * Aynı kontroller, önce sayfanın yoğunluğunda, sonra `Compact` bir bölümde: sıkışık bir tablo ya da bir araç çubuğu
 * için. İçteki temaya yalnızca `density` verilir. Yoğunluk havayı ölçekler: boşlukları ve yükseklikleri. Renkler ve
 * dil dıştaki temanınkidir.
 *
 * Yoğunluk bir kez uygulanır, dıştakinin üstüne değil: uygulamanın yoğunluğu "Ferah" iken de sıkışık bölümün boşluğu
 * `Compact`'in boşluğudur. "Ayarlar"da yoğunluğu değiştirip satırlara bak.
 *
 * Dokunma hedefi ayrı durur: `Spacious` onu büyütür, `Compact` küçültmez. 48dp bir tabandır; sıkışık bir bölümde de
 * parmağın basacağı yer küçülmez.
 */
@DemoExample(
    DemoComponent.ThemeInsideAnother,
    "Sıkışık bölüm: yalnızca yoğunluk değişir",
    uses = ["Controls", "ThemeValueLines"]
)
@Composable
internal fun NestedThemeDensePart() {
    val outer = themeValues()
    PantrixText(text = "Sayfanın yoğunluğunda")
    Controls(tagKey = "page_density")
    PantrixText(text = "Compact")
    PantrixTheme(density = PantrixDensity.Compact) {
        Controls(tagKey = "compact")
        ThemeValueLines(tagKey = "dense_part", outer = outer)
    }
}

/**
 * Uygulamanın konuşmadığı dilde bir bölüm: uygulama Türkçeyken İngilizce, İngilizceyken Türkçe. İçteki temaya yalnızca
 * `locale` verilir: bileşenlerin kendiliğinden söyledikleri ("Yükleniyor", "Kapat") o dilinkilerdir. Satırlarda dil ve
 * bileşenin kendi metni değişti; renkler, yoğunluk ve gerisi dıştaki temanınkidir.
 *
 * Uygulamanın kendi yazdığı metinleri tema çevirmez: satırların adları uygulamanın dilinde kaldı.
 */
@DemoExample(
    DemoComponent.ThemeInsideAnother,
    "Başka dilde bölüm: bileşenlerin kendi metinleri değişir",
    uses = ["ThemeValueLines"]
)
@Composable
internal fun NestedThemeOtherLanguage() {
    val outer = themeValues()
    // Bölüm çevresinin dilinde değildir: dili de çevresine göre seçilir.
    val other = if (PantrixTheme.locale.language == "en") PantrixLocale.Turkish else PantrixLocale.English
    PantrixTheme(locale = other) {
        ThemeValueLines(tagKey = "language_part", outer = outer)
    }
}

/**
 * Yazı yönü dilden gelir: tema, kendisine verilen dilin yönünü içindekilere söyler. `PantrixLocale.Arabic` sağdan sola
 * yazılır; bu bölümde satırın başı sağdadır ve "Birinci" düğmesi orada durur. Satıra ve düğmelere yön verilmedi: bir
 * bileşen dile bakmaz, yönü temanın söylediği yerden, Compose'un `LocalLayoutDirection`'ından okur.
 *
 * Bölümün içeriği temanın içindeki bir `Column`'dadır. Tema bir düzen olmadığı için yönü içindeki düzenler okur:
 * sütun satırlarını, satır düğmelerini sağdan başlatır. Alttaki satır temanın dilini ve o noktadaki yazı yönünü yazar.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Sağdan sola bölüm")
@Composable
internal fun NestedThemeRightToLeft() {
    PantrixTheme(locale = PantrixLocale.Arabic) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                PantrixButton(text = "Birinci", onClick = {}, tagKey = "rtl_first")
                PantrixButton(text = "İkinci", onClick = {}, variant = ButtonVariant.Outline, tagKey = "rtl_second")
            }
            PantrixText(
                text = "Dil: ${PantrixTheme.locale.languageTag} · Yön: ${LocalLayoutDirection.current.name}",
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                tagKey = "rtl_part"
            )
        }
    }
}

/**
 * `colors` verilen tema içindekilere o seti verir. Burada dıştaki temanın renkleri alınır ve yalnızca `primary` rolü
 * uygulamanın kendi moruyla değiştirilir: `PantrixTheme.colors.copy(primary = …)`. Bölümdeki düğmelere ve chip'e renk
 * verilmedi; `primary`'yi okuyan, moru alır.
 *
 * Yoğunluk, dil ve gerisi dıştaki temanınkidir: iki satırdaki kontroller yalnızca renkleriyle ayrılır.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Kendi renginde bölüm", uses = ["Controls"])
@Composable
internal fun NestedThemeOwnColors() {
    val own = ownColors()
    PantrixText(text = "Sayfanın renklerinde")
    Controls(tagKey = "page_colors")
    PantrixText(text = "primary rolü değişmiş bir temada")
    PantrixTheme(colors = PantrixTheme.colors.copy(primary = own)) {
        Controls(tagKey = "own_colors")
    }
}

/**
 * İçteki temanın içeriğini, temanın içinde durduğu düzen yerleştirir: tema araya bir kutu koymaz. "İleri" ve "Bitir"
 * bir temanın içindedir ama "Geri" ile aynı `Row`'un çocuklarıdır; yan yana dizilirler ve aralarını `Row` verir.
 *
 * Sıkışık olan yalnızca içteki temanın iki düğmesidir.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Tema bir düzen değildir")
@Composable
internal fun NestedThemeNoLayoutOfItsOwn() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixButton(text = "Geri", onClick = {}, variant = ButtonVariant.Outline, tagKey = "row_back")
        PantrixTheme(density = PantrixDensity.Compact) {
            PantrixButton(text = "İleri", onClick = {}, tagKey = "row_next")
            PantrixButton(text = "Bitir", onClick = {}, tagKey = "row_finish")
        }
    }
}

/**
 * Bir markanın görünüşü tek bir yerde: bir `DesignPreset` renklerini (açık ve koyu), tipografisini, şekillerini ve
 * bileşen ayarlarını verir. `PantrixTheme(preset = Harbor)` bölümü o markaya sokar; gerisi, dil, yoğunluk, olaylar,
 * dıştaki temanındır. Bölüm çevresi kadar koyudur: koyu bir sayfada markanın koyu renkleriyle çizilir.
 *
 * Markanın renkleri temanın dışında da okunur: `rememberPantrixColors(Harbor)` sistemin açık ya da koyu oluşuna göre
 * markanın setini verir, bir bildirimin ya da bir widget'ın rengi için. Alttaki çizgi onun ana rengidir.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Bir markanın hazır ayarı", uses = ["Harbor", "Controls"])
@Composable
internal fun NestedThemePreset() {
    PantrixTheme(preset = Harbor) {
        PantrixSurface(border = PantrixTheme.colors.divider) {
            Column(
                modifier = Modifier.padding(PantrixTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText(text = Harbor.name, style = PantrixTheme.typography.title)
                Controls(tagKey = "preset")
            }
        }
    }
    val brand = rememberPantrixColors(Harbor).primary.color
    Box(Modifier.fillMaxWidth().height(4.dp).background(brand, PantrixTheme.shapes.full))
}

/**
 * Okur koyu ya da açık temayı uygulamanın kendi ayarından seçer: preset'in o koyuluktaki seti
 * `rememberPantrixColors(Harbor, darkTheme = dark)` ile alınır ve temaya verilir. Sistemin modu ne derse desin bölüm
 * seçilen koyuluktadır.
 *
 * Uygulamanın kökündeki, en dıştaki tema durum çubuğunun ve gezinme çubuğunun simgelerini de bu seçime uydurur:
 * koyu bir zeminde açık, açık bir zeminde koyu. Buradaki tema içte durduğu için çubuklara dokunmaz. Çubuklarını
 * kendisi boyayan bir uygulama en dıştaki temaya `followSystemBars = false` verir.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Okurun seçtiği koyuluk", uses = ["Harbor", "Controls"])
@Composable
internal fun NestedThemeChosenDark() {
    var dark by rememberSaveable { mutableStateOf(true) }
    PantrixSwitchButton(
        checked = dark,
        onCheckedChange = { dark = it },
        label = "Koyu tema",
        tagKey = "chosen_dark"
    )
    PantrixTheme(preset = Harbor, colors = rememberPantrixColors(Harbor, darkTheme = dark)) {
        PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
            Column(
                modifier = Modifier.padding(PantrixTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText(text = if (dark) "Koyu" else "Açık", style = PantrixTheme.typography.title)
                Controls(tagKey = "chosen")
            }
        }
    }
}

/**
 * Temanın her değeri bir `CompositionLocal`'dır: `PantrixTheme.spacing` `LocalPantrixSpacing`'i okur,
 * `PantrixTheme.colors` `LocalPantrixColors`'ı. Satırlar aynı değerleri doğrudan yerellerden okur. Bir önizleme ya da
 * bir test bir yereli tek başına da verebilir: alttaki düğme `LocalPantrixShapes provides PantrixShapes.Pill` ile
 * çizildi. Uygulamada bir bölümü değiştirmenin yolu yine iç içe bir temadır: tema verdiği değerleri birbirine uydurur,
 * boşlukları yoğunlukla ölçekler; tek bir yerel bunu yapmaz.
 */
@DemoExample(DemoComponent.ThemeInsideAnother, "Temanın yerelleri", uses = ["localLines"])
@Composable
internal fun NestedThemeLocals() {
    localLines().forEach { line ->
        PantrixText(text = line, style = PantrixTheme.typography.footnote, color = PantrixTheme.colors.textSecondary)
    }
    CompositionLocalProvider(LocalPantrixShapes provides PantrixShapes.Pill) {
        PantrixButton(
            text = "Yalnız şekilleri hap",
            onClick = {},
            variant = ButtonVariant.Outline,
            tagKey = "pill_preview"
        )
    }
}

/**
 * Bir ekranın önizlemesi: `PantrixPreviewTheme` koyuluğu, pencereyi ve saati sabitler; uygulamanın teması, burada
 * Harbor preset'i, onun içine konur ve onları korur. Bölüm koyu, 412 × 915 dp'lik bir telefonun penceresinde ve 24 Ekim
 * 2026 öğlesindedir: hangi cihazda çizilirse çizilsin aynıdır. Bir `@Preview` aynı satırları yazar; ekran görüntüsü
 * testi aynı hâli `PantrixTestTheme`'de çizer.
 */
@DemoExample(
    DemoComponent.ThemeInsideAnother,
    "Bir önizlemenin teması",
    uses = ["Harbor", "Controls", "PREVIEW_CLOCK", "PREVIEW_WINDOW"]
)
@Composable
internal fun NestedThemePreview() {
    PantrixPreviewTheme(dark = true, window = PREVIEW_WINDOW, clock = PREVIEW_CLOCK) {
        PantrixTheme(preset = Harbor) {
            PantrixSurface(modifier = Modifier.fillMaxWidth(), border = PantrixTheme.colors.divider) {
                Column(
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
                ) {
                    PantrixText(
                        text = "${PantrixTheme.window.widthClass} · ${rememberToday()}",
                        style = PantrixTheme.typography.title
                    )
                    Controls(tagKey = "preview")
                }
            }
        }
    }
}

/** Önizlemenin saati: 24 Ekim 2026, öğle, UTC'de. */
private val PREVIEW_CLOCK = PantrixClock(
    object : Clock {
        override fun now(): Instant = Instant.parse("2026-10-24T12:00:00Z")
    }
) { Duration.ZERO }

/** Önizlemenin penceresi: dik tutulan bir telefonunki. */
private val PREVIEW_WINDOW = PantrixWindow(DpSize(412.dp, 915.dp))

/** Temanın değiştirdiğini gösteren birkaç kontrol: iki düğme ve bir chip. */
@Composable
private fun Controls(tagKey: String) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixButton(text = "Onayla", onClick = {}, tagKey = "confirm_$tagKey")
        PantrixButton(text = "Vazgeç", onClick = {}, variant = ButtonVariant.Outline, tagKey = "cancel_$tagKey")
        PantrixChip(label = "Filtre", onClick = {}, tagKey = "filter_$tagKey")
    }
}

/**
 * Temanın bu noktadaki değerleri, satır satır. [outer] verilirse dıştaki temanınkinden farklı olan satır "(değişti)"
 * diye işaretlenir: içteki temanın neyi değiştirdiği, neyi dıştakinden aldığı buradan okunur.
 */
@Composable
private fun ThemeValueLines(
    tagKey: String,
    outer: ThemeValues? = null
) {
    val now = themeValues()
    Column {
        ValueLine(name = "Renkler", now = now.colors, outer = outer?.colors, tagKey = "${tagKey}_colors")
        ValueLine(name = "Yoğunluk", now = now.density, outer = outer?.density, tagKey = "${tagKey}_density")
        ValueLine(name = "Boşluk (spacing.md)", now = now.spacing, outer = outer?.spacing, tagKey = "${tagKey}_spacing")
        ValueLine(
            name = "Dokunma hedefi",
            now = now.touchTarget,
            outer = outer?.touchTarget,
            tagKey = "${tagKey}_touch_target"
        )
        ValueLine(name = "Dil", now = now.language, outer = outer?.language, tagKey = "${tagKey}_language")
        ValueLine(
            name = "Bileşenin kendi metni",
            now = now.loading,
            outer = outer?.loading,
            tagKey = "${tagKey}_loading"
        )
    }
}

/** Temanın bir değeri. Dıştaki temanınkinden farklıysa işaretlenir ve öne çıkar. */
@Composable
private fun ValueLine(
    name: String,
    now: String,
    outer: String?,
    tagKey: String
) {
    val changed = outer != null && outer != now
    PantrixText(
        text = if (changed) "$name: $now (değişti)" else "$name: $now",
        style = PantrixTheme.typography.footnote,
        color = if (changed) PantrixTheme.colors.textPrimary else PantrixTheme.colors.textSecondary,
        tagKey = tagKey
    )
}

/**
 * Temanın bir noktadaki değerleri, yazıya dökülmüş: örnekler bunları dıştaki temanınkilerle karşılaştırır.
 *
 * @property isDark Renkler koyu mu: zemini siyaha beyazdan yakın mı.
 * @property colors "Koyu" ya da "Açık".
 * @property density Yoğunluğun adı.
 * @property spacing `spacing.md`, yoğunlukla ölçeklenmiş hâliyle.
 * @property touchTarget En küçük dokunma hedefi, yoğunlukla ölçeklenmiş hâliyle.
 * @property language Dilin etiketi: "tr", "en".
 * @property loading Bileşenlerin kendiliğinden söylediği metinlerden biri: yükleniyor.
 */
private data class ThemeValues(
    val isDark: Boolean,
    val colors: String,
    val density: String,
    val spacing: String,
    val touchTarget: String,
    val language: String,
    val loading: String
)

/** Çağrıldığı yerdeki temanın değerleri. */
@Composable
@ReadOnlyComposable
private fun themeValues(): ThemeValues {
    val isDark = PantrixTheme.colors.background.luminance() < HALF_LUMINANCE
    return ThemeValues(
        isDark = isDark,
        colors = if (isDark) "Koyu" else "Açık",
        density = PantrixTheme.density.name,
        spacing = "${PantrixTheme.spacing.md.value.roundToInt()} dp",
        touchTarget = "${PantrixTheme.platform.minTouchTarget.value.roundToInt()} dp",
        language = PantrixTheme.locale.languageTag,
        loading = PantrixTheme.strings.loading
    )
}

private const val HALF_LUMINANCE = 0.5f

/** Temanın değerleri, yerellerinden okunmuş: her satır bir yerel ve o noktadaki değeri. */
@Composable
private fun localLines(): List<String> {
    val sameColors = LocalPantrixColors.current == PantrixTheme.colors
    return listOf(
        "LocalPantrixColors · PantrixTheme.colors ile ${if (sameColors) "aynı" else "farklı"}",
        "LocalPantrixTypography · body ${LocalPantrixTypography.current.body.fontSize.value.toInt()}sp",
        "LocalPantrixTextStyle · ${LocalPantrixTextStyle.current.fontSize.value.toInt()}sp",
        "LocalPantrixSpacing · lg ${LocalPantrixSpacing.current.lg.value.toInt()}dp",
        "LocalPantrixElevation · lg ${LocalPantrixElevation.current.lg.value.toInt()}dp",
        "LocalPantrixMotion · normal ${LocalPantrixMotion.current.normal} ms",
        "LocalPantrixDensity · ${LocalPantrixDensity.current.name}",
        "LocalPantrixPlatform · dokunma hedefi ${LocalPantrixPlatform.current.minTouchTarget.value.toInt()}dp",
        "LocalPantrixLayouts · compact ${LocalPantrixLayouts.current.compact.margin.value.toInt()}dp",
        "LocalPantrixLocale · ${LocalPantrixLocale.current.languageTag}",
        "LocalPantrixStrings · ${LocalPantrixStrings.current.close}"
    )
}

/** Bir markanın hazır ayarı: deniz mavisi bir ana renk, Poppins başlıklar, küçük köşeler ve köşesi küçük düğmeler. */
private object Harbor : DesignPreset {
    override val name: String = "Harbor"

    override fun colors(dark: Boolean): PantrixColors {
        val teal = PantrixPalette.Teal
        return if (dark) {
            PantrixColors.Dark.copy(
                primary = PantrixColor(
                    color = teal.shade400,
                    onColor = teal.shade950,
                    container = teal.shade900,
                    onContainer = teal.shade100
                )
            )
        } else {
            PantrixColors.Light.copy(
                primary = PantrixColor(
                    color = teal.shade700,
                    onColor = Color.White,
                    container = teal.shade100,
                    onContainer = teal.shade900
                )
            )
        }
    }

    @Composable
    override fun typography(): PantrixTypography {
        val text = rememberPantrixFontFamily(PantrixTypeface.Default)
        val headings = rememberPantrixFontFamily(Poppins)
        return remember(text, headings) { buildPantrixTypography(fontFamily = text, headingFontFamily = headings) }
    }

    @Composable
    override fun shapes(): PantrixShapes = remember {
        PantrixShapes(md = RoundedCornerShape(4.dp), lg = RoundedCornerShape(6.dp), xl = RoundedCornerShape(8.dp))
    }

    override fun componentOverrides(): ComponentTokenOverrides =
        ComponentTokenOverrides(shapes = mapOf("button.shape" to ShapeRole.Small))
}
