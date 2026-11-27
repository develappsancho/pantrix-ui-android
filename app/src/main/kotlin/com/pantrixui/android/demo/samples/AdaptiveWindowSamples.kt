package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.LocalPantrixLayouts
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixLayout
import com.pantrixui.android.foundation.adaptive.PantrixLayouts
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowHeightClass
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.byHeight
import com.pantrixui.android.foundation.adaptive.byPosture
import com.pantrixui.android.foundation.adaptive.byWidth
import com.pantrixui.android.foundation.adaptive.isNarrow
import com.pantrixui.android.foundation.adaptive.isShort
import com.pantrixui.android.foundation.adaptive.maxContentWidth
import com.pantrixui.android.foundation.adaptive.rememberPantrixLayouts
import com.pantrixui.android.foundation.adaptive.rememberPantrixWindow
import com.pantrixui.android.foundation.adaptive.rememberWindowIsAtLeast
import com.pantrixui.android.foundation.adaptive.responsive
import com.pantrixui.android.foundation.adaptive.systemWindowPosture
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * Temanın verdiği pencere: içeriğin çizildiği pencerenin genişlik ve yükseklik sınıfı, boyutu ve cihazının katlanma
 * duruşu. Kurulumu yoktur: `PantrixTheme` onu sağlar, temanın içindeki her composable `PantrixTheme.window` ile okur.
 *
 * Cihaz ya da ekran değil, penceredir: bölünmüş ekranın yarısındaki ya da serbest biçimli bir penceredeki uygulama o
 * kadar geniştir. Bir düzen boyuta değil sınıfa sorar. Bu sayfadaki örnekler pencerenin o anki cevabını yazar:
 * telefonu çevirince, bölünmüş ekranda pencereyi daraltıp genişletince değerler değişir. Çoğu örneğin kartındaki
 * pencere seçicisi aynı cevapları pencereye dokunmadan gösterir: "Dar", "Orta", "Kısa" ve "Geniş" o örneğe sabit bir
 * pencere verir, "Gerçek" uygulamanınkini. Dördü dört ayrı genişlik sınıfındadır: `Compact`, `Medium`, `Expanded` ve
 * `Large`. Katlanmaya bakan örneklerin seçicisinde "Kitap" ile "Masa" da durur: yarı açık tutulan, katlanan bir
 * telefonun iç ekranı; kat yeri birinde dikey, ötekinde yataydır.
 *
 * - **Beş genişlik sınıfı.** `widthClass`: `Compact` 600 dp'den dar, `Medium` 600, `Expanded` 840, `Large` 1200,
 *   `ExtraLarge` 1600 dp'den itibaren. Sınıflar sıralıdır: "şu genişlikten itibaren" bir karşılaştırmadır,
 *   `widthClass >= WindowWidthClass.Expanded`.
 * - **Üç yükseklik sınıfı.** `heightClass`: `Compact` 480 dp'den kısa, `Medium` 480, `Expanded` 900 dp'den itibaren.
 *   Düzen önce genişliğe bakar; yükseklik, üst üste dizecek yer kalmadığını söyler.
 * - **Evet ya da hayır.** `isNarrow` genişlik sınıfının, `isShort` yükseklik sınıfının `Compact` olduğunu söyler:
 *   dikey tutulan telefon dardır, yatay tutulan kısadır.
 * - **Sınıfa göre değer.** `byWidth`, `byHeight` ve `byPosture` pencerenin sınıfına ya da duruşuna göre bir değer
 *   seçer: sütun sayısı, boşluk, yazı stili. Verilmeyen sınıf bir küçüğünün değerini alır.
 * - **Kısa yazım.** `responsive(...)` temanın penceresinin `byWidth`'idir: pencerenin kendisi gerekmeyen
 *   composable'da tek sözcük.
 * - **Sayfanın ölçüleri.** `PantrixTheme.layout` sayfanın kenar boşluğunu (`margin`), sütun arasını (`gutter`),
 *   ızgarasının sütun sayısını (`columns`) ve içeriğin en fazla genişliğini (`maxContentWidth`) pencerenin sınıfına
 *   göre verir; temanın yoğunluğu boşlukları ölçekler, sütun sayısını ve en fazla genişliği değil.
 * - **Sütunlara yayılmak.** `layout.spanWidth(available, span)` birkaç sütunluk bir parçanın genişliğidir;
 *   `Modifier.maxContentWidth()` içeriği temanın en fazla genişliğinde tutar, başta ya da ortada.
 * - **Kendi eşiğin.** `rememberWindowIsAtLeast(width)` sınıfların başlamadığı bir genişliği sorar ve yalnızca
 *   pencere o genişliği geçerken yeniden kurar.
 * - **Yeniden kurulma.** Sınıfı okuyan yalnızca sınıf değişince yeniden kurulur; `size` okuyan her değişimde.
 * - **Katlanma duruşu.** `posture` cihazın nasıl katlandığını söyler: kitap gibi (`isBook`), masadaki bir dizüstü
 *   gibi (`isTabletop`) ya da düz. Jetpack WindowManager'dan okunur; katlanmayan bir cihazda duruş düzdür.
 * - **Kendi sınırların.** Sınıfların başladığı yer `PantrixBreakpoints`'tir; varsayılanı Android'in pencere boyutu
 *   sınıflarıdır. Ürün kendi sınırlarını `rememberPantrixWindow(breakpoints = ...)` ile temaya verir.
 */
@DemoPage(
    DemoComponent.AdaptiveWindow,
    api = [
        "PantrixWindow",
        "PantrixWindow.isNarrow",
        "PantrixWindow.isShort",
        "PantrixWindow.byWidth",
        "PantrixWindow.byHeight",
        "PantrixWindow.byPosture",
        "responsive",
        "rememberWindowIsAtLeast",
        "rememberPantrixWindow",
        "systemWindowPosture",
        "WindowWidthClass",
        "WindowHeightClass",
        "FoldOrientation",
        "PantrixBreakpoints",
        "PantrixLayout",
        "PantrixLayouts",
        "Modifier.maxContentWidth",
        "WindowPosture",
        "WindowFold"
    ]
)
internal object AdaptiveWindowDemo

/**
 * `PantrixTheme.window` pencereyi verir; bir düzen onun sınıfına sorar. Dikey tutulan bir telefonda genişlik
 * `Compact`'tır; yatay çevrilince çoğu telefonda genişlik `Expanded`, yükseklik `Compact` olur. Yatay tutulan büyük
 * bir tablet 1200 dp'den itibaren `Large`'dır: bölünmüş ekranın ayırıcısını sürükleyince sınıflar sırayla değişir.
 * Karttaki pencere seçicisinde "Dar" `Compact`, "Orta" `Medium`, "Kısa" `Expanded`, "Geniş" `Large` genişlik yazar;
 * yükseklik "Kısa"da `Compact`, "Orta"da `Expanded`, öteki ikisinde `Medium`'dur.
 *
 * Sınıfı okuyan composable yalnızca sınıf değişince yeniden kurulur: pencere bir sınıfın içinde büyüyüp küçülürken
 * bu örnek yerinde durur. Son satır yükseklik sınıfına bakar: `WindowHeightClass.Compact` bir pencerede altta bir bar
 * için yer yoktur.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Genişlik ve yükseklik sınıfı", windowed = true)
@Composable
internal fun AdaptiveWindowClasses() {
    val window = PantrixTheme.window
    PantrixText(text = "Genişlik sınıfı: ${window.widthClass.name}", tagKey = "width_class")
    PantrixText(text = "Yükseklik sınıfı: ${window.heightClass.name}", tagKey = "height_class")
    val bars = if (window.heightClass == WindowHeightClass.Compact) "alta bar dizilmez" else "alta bar dizilir"
    PantrixText(text = "Yüksekliğe göre: $bars", tagKey = "bars_by_height")
}

/**
 * `isNarrow` genişlik sınıfının `Compact` olduğunu söyler: dikey tutulan telefon böyledir, tek panelli ve
 * gezinmesi altta olan düzenin sorusudur. `isShort` yükseklik sınıfının `Compact` olduğunu söyler: yatay tutulan
 * telefon böyledir; çoğu zaman geniştir ama alta bar dizecek yüksekliği yoktur.
 *
 * Dikey telefonda ilki evet, ikincisi hayır yazar; telefonu yatay çevirince çoğu telefonda tersi olur. Bölünmüş
 * ekranda pencereyi 600 dp'den dar ya da 480 dp'den kısa yapınca cevap değişir. Karttaki pencere seçicisinde "Dar"
 * ilkine, "Kısa" ikincisine evet yazar; "Orta" ve "Geniş" ikisine de hayır. "Şu genişlikten itibaren" için sınıf
 * karşılaştırılır: `widthClass >= WindowWidthClass.Expanded`.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Dar mı, kısa mı", windowed = true)
@Composable
internal fun AdaptiveWindowNarrowAndShort() {
    val window = PantrixTheme.window
    PantrixText(text = "isNarrow: ${if (window.isNarrow) "evet" else "hayır"}", tagKey = "is_narrow")
    PantrixText(text = "isShort: ${if (window.isShort) "evet" else "hayır"}", tagKey = "is_short")
}

/**
 * `byWidth` pencerenin genişlik sınıfına göre bir değer seçer. Burada sütun sayısı: `byWidth(compact = 2, medium = 4)`
 * ile dar pencerede kutular ikişer, 600 dp'den itibaren dördü yan yana durur. Verilmeyen sınıf bir küçüğünün değerini
 * alır: `Expanded` ve sonrası da 4'tür. Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene ya da telefonu çevir:
 * dizilim değişir.
 *
 * Kutuların arası, yanlarda da altta da, temanın sütun arasıdır: `PantrixTheme.layout.gutter`.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Sınıfa göre sütun sayısı", uses = ["KPIS"], windowed = true)
@Composable
internal fun AdaptiveWindowColumns() {
    val columns = PantrixTheme.window.byWidth(compact = 2, medium = 4)
    val gutter = PantrixTheme.layout.gutter
    Column(verticalArrangement = Arrangement.spacedBy(gutter)) {
        KPIS.withIndex().chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gutter)) {
                row.forEach { (index, kpi) ->
                    val (name, count) = kpi
                    PantrixCard(
                        modifier = Modifier.weight(1f),
                        variant = CardVariant.Filled,
                        contentPadding = PaddingValues(PantrixTheme.spacing.md),
                        tagKey = "kpi_$index"
                    ) {
                        PantrixText(text = count, style = PantrixTheme.typography.title)
                        PantrixText(text = name, style = PantrixTheme.typography.footnote)
                    }
                }
            }
        }
    }
}

/**
 * `byHeight` aynı işi yükseklik sınıfıyla yapar: yüksekliğin kıt olduğu yerde bir değeri küçültür. Burada bir barın
 * yüksekliği: kısa pencerede 44 dp, ötekilerde 56 dp. Karttaki pencere seçicisinden "Kısa"yı seçince ya da telefonu
 * yatay çevirince bar alçalır.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Yüksekliğe göre değer", windowed = true)
@Composable
internal fun AdaptiveWindowBarHeight() {
    val barHeight = PantrixTheme.window.byHeight(compact = 44.dp, medium = 56.dp)
    PantrixSurface(
        modifier = Modifier.fillMaxWidth().height(barHeight),
        color = PantrixTheme.colors.primary.container
    ) {
        PantrixText(
            text = "byHeight: ${barHeight.value.roundToInt()} dp yüksekliğinde bar",
            modifier = Modifier.align(Alignment.CenterStart).padding(horizontal = PantrixTheme.spacing.md),
            tagKey = "by_height"
        )
    }
}

/**
 * `responsive(...)`, temanın penceresinin `byWidth`'idir, tek sözcükle: pencerenin kendisi gerekmeyen, tek bir değer
 * isteyen composable'da kullanılır. Burada bir formun sütun sayısı: `Compact`'ta 1, `Medium`'dan itibaren 2,
 * `Large`'dan itibaren 3. `Expanded` verilmedi, `Medium`'un değerini alır; `ExtraLarge` da `Large`'ınkini. Karttaki
 * pencere seçicisinde "Dar" 1, "Orta" ve "Kısa" 2, "Geniş" 3 sütun yazar.
 *
 * Yalnızca genişliğe bakar ve yalnızca bir composable'ın içinde çağrılır; yükseklik için pencereye sorulur. Çağıran,
 * sınıf değişince yeniden kurulur; pencere sınıfın içinde boyut değiştirirken kurulmaz.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Kısa yazım: responsive", windowed = true)
@Composable
internal fun AdaptiveWindowResponsive() {
    val formColumns = responsive(compact = 1, medium = 2, large = 3)
    PantrixText(text = "responsive: $formColumns sütunlu form", tagKey = "responsive")
}

/**
 * `PantrixTheme.layout` sayfanın ölçülerini bu pencerenin sınıfı için verir; elle seçilmez. `margin` sayfanın
 * yanlardaki boşluğudur: telefonda 16, 600 dp'den itibaren 24, 1200 dp'den itibaren 32 dp. Bu uygulamanın her sayfası
 * içeriğini onunla içeri alır; pencere büyüdükçe sayfanın kenarları açılır. `gutter` sütunların ve yan yana panellerin
 * arasındaki boşluktur: 16, 840 dp'den itibaren 24 dp. `columns` ızgaranın sütun sayısıdır: 4, 600 dp'den itibaren 8,
 * 840 dp'den itibaren 12. `maxContentWidth` içeriğin en fazla genişliğidir: 1200 dp'ye kadar sınırsız, sonra 1040 dp.
 * Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene: sayılar büyür.
 *
 * Kenar boşluğu ile sütun arası boşluktur: temanın yoğunluğu onları boşluk ölçeğiyle birlikte ölçekler. Sütun sayısı
 * bir sayı, en fazla genişlik içeriğin ölçüsüdür; yoğunluk onları değiştirmez. "Ayarlar"dan yoğunluğu değiştir: ilk
 * iki sayı değişir. Okuyan, pencerenin sınıfı değişince yeniden kurulur.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Düzen ölçüleri", windowed = true)
@Composable
internal fun AdaptiveWindowMeasures() {
    val layout: PantrixLayout = PantrixTheme.layout
    PantrixText(
        text = "layout.margin: ${layout.margin.value.roundToInt()} dp sayfa kenar boşluğu",
        tagKey = "layout_margin"
    )
    PantrixText(
        text = "layout.gutter: ${layout.gutter.value.roundToInt()} dp sütun arası",
        tagKey = "layout_gutter"
    )
    PantrixText(text = "layout.columns: ${layout.columns} sütunluk ızgara", tagKey = "layout_columns")
    PantrixText(
        text = "layout.maxContentWidth: " + if (layout.maxContentWidth == Dp.Infinity) {
            "sınırsız"
        } else {
            "${layout.maxContentWidth.value.roundToInt()} dp"
        },
        tagKey = "layout_max_content_width"
    )
}

/**
 * Sayfanın ızgarası: her şerit bir sütun, aralarında temanın sütun arası. `layout.columns` telefonda 4, 600 dp'den
 * itibaren 8, 840 dp'den itibaren 12'dir; sütunlar sayfanın kenar boşluğunun içindeki yeri paylaşır. Karttaki pencere
 * seçicisinden "Dar", "Orta" ve "Geniş"i dene: şeritlerin sayısı değişir.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Sütun ızgarası", windowed = true)
@Composable
internal fun AdaptiveWindowGrid() {
    val layout = PantrixTheme.layout
    val colors = PantrixTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(96.dp),
            horizontalArrangement = Arrangement.spacedBy(layout.gutter)
        ) {
            repeat(layout.columns) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.primary.container, PantrixTheme.shapes.sm),
                    contentAlignment = Alignment.Center
                ) {
                    PantrixText(
                        text = "${index + 1}",
                        style = PantrixTheme.typography.caption,
                        color = colors.primary.onContainer
                    )
                }
            }
        }
        PantrixText(
            text = "${PantrixTheme.window.widthClass.name}: ${layout.columns} sütun, aralarında " +
                "${layout.gutter.value.roundToInt()} dp",
            style = PantrixTheme.typography.footnote,
            color = colors.textSecondary,
            tagKey = "grid_columns"
        )
    }
}

/**
 * `layout.spanWidth(available, span)` birkaç sütunluk bir parçanın genişliğini verir: sütunları ve aralarındaki sütun
 * aralarıyla birlikte. Burada bir makale ve yanındaki bağlantılar. Telefonda ikisi de 4 sütundur, alt alta durur;
 * 600 dp'den itibaren 5 ve 3 sütun, 840 dp'den itibaren 8 ve 4 sütun yan yana. Yan yana iki parça ve aralarındaki
 * sütun arası satırı tam doldurur. Hangi parçanın kaç sütun olduğunu `byWidth` seçer.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Sütunlara yayılan parçalar", windowed = true)
@Composable
internal fun AdaptiveWindowSpans() {
    val layout = PantrixTheme.layout
    val (article, links) = PantrixTheme.window.byWidth(compact = 4 to 4, medium = 5 to 3, expanded = 8 to 4)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val articleWidth = layout.spanWidth(maxWidth, span = article)
        val linksWidth = layout.spanWidth(maxWidth, span = links)
        if (article + links <= layout.columns) {
            Row(horizontalArrangement = Arrangement.spacedBy(layout.gutter)) {
                SpannedPart(name = "Makale", span = article, width = articleWidth, tagKey = "span_article")
                SpannedPart(name = "Bağlantılar", span = links, width = linksWidth, tagKey = "span_links")
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(layout.gutter)) {
                SpannedPart(name = "Makale", span = article, width = articleWidth, tagKey = "span_article")
                SpannedPart(name = "Bağlantılar", span = links, width = linksWidth, tagKey = "span_links")
            }
        }
    }
}

/** Bir parça: adı, kaç sütuna yayıldığı ve genişliği. */
@Composable
private fun SpannedPart(
    name: String,
    span: Int,
    width: Dp,
    tagKey: String
) {
    PantrixCard(
        modifier = Modifier.width(width),
        variant = CardVariant.Filled,
        contentPadding = PaddingValues(PantrixTheme.spacing.md),
        tagKey = tagKey
    ) {
        PantrixText(text = name, style = PantrixTheme.typography.title)
        PantrixText(
            text = "$span sütun · ${width.value.roundToInt()} dp",
            style = PantrixTheme.typography.footnote,
            tagKey = "${tagKey}_width"
        )
    }
}

/**
 * `Modifier.maxContentWidth()` içeriği temanın en fazla genişliğinde tutar: 1200 dp'den geniş bir pencerede 1040 dp,
 * daha darında sınırsız. Bir tabletin yatay ekranı boyunca uzanan bir satır okunmaz; geri kalan yer içeriğin yanında
 * boş kalır. İçerik başa ya da ortaya hizalanır: başta, başlığıyla aynı hizada; ortada, iki yanında eşit boşlukla.
 * Karttaki pencere seçicisinden "Geniş"i seç: yazı 1040 dp'de durur, çerçeve onun ötesine uzanır. "Orta"da yazı
 * çerçeve kadar geniştir.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "İçeriğin en fazla genişliği", windowed = true)
@Composable
internal fun AdaptiveWindowContentWidth() {
    var centred by rememberSaveable { mutableStateOf(false) }
    val colors = PantrixTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption(false, "Başta", tagKey = "content_start"),
                SegmentOption(true, "Ortada", tagKey = "content_centre")
            ),
            selected = centred,
            onSelect = { centred = it },
            fullWidth = false,
            tagKey = "content_alignment"
        )
        // Sayfanın yeri: içerik onun içinde en fazla genişliğe kadar uzanır.
        Box(modifier = Modifier.fillMaxWidth().border(1.dp, colors.border, PantrixTheme.shapes.sm)) {
            PantrixSurface(
                modifier = Modifier.maxContentWidth(if (centred) Alignment.CenterHorizontally else Alignment.Start),
                color = colors.primary.container
            ) {
                PantrixText(
                    text = "Bir paragraf tabletin yatay ekranı boyunca uzanırsa göz satırın sonundan bir sonrakinin " +
                        "başına dönerken yolunu kaybeder. İçerik bir genişlikte durur, pencerenin geri kalanı " +
                        "yanında boş kalır.",
                    modifier = Modifier.padding(PantrixTheme.spacing.md),
                    color = colors.primary.onContainer,
                    tagKey = "content_text"
                )
            }
        }
        val widest = PantrixTheme.layout.maxContentWidth
        PantrixText(
            text = "${PantrixTheme.window.widthClass.name}: en fazla " +
                if (widest == Dp.Infinity) "sınırsız" else "${widest.value.roundToInt()} dp",
            style = PantrixTheme.typography.footnote,
            color = colors.textSecondary,
            tagKey = "content_width"
        )
    }
}

/**
 * `rememberWindowIsAtLeast(1000.dp)`: pencere en az 1000 dp geniş mi. 840'ta başlayan `Expanded`'ın da 1200'de
 * başlayan `Large`'ın da karşılamadığı, bir ekrana özgü eşik içindir. Bir tablette bölünmüş ekranın ayırıcısını
 * 1000 dp'nin iki yanına sürükle: cevap orada değişir. Karttaki pencere seçicisinde "Dar", "Orta" ve "Kısa" hayır,
 * "Geniş" evet yazar.
 *
 * Bu composable yalnızca pencere 1000 dp'yi geçerken yeniden kurulur; aynı soruyu `window.size.width >= 1000.dp` diye
 * sormak onu her boyutta yeniden kurardı.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Sınıflara uymayan bir eşik", windowed = true)
@Composable
internal fun AdaptiveWindowOwnThreshold() {
    val threeColumns = rememberWindowIsAtLeast(1000.dp)
    PantrixText(
        text = "rememberWindowIsAtLeast(1000.dp): ${if (threeColumns) "evet, üç sütun" else "hayır, iki sütun"}",
        tagKey = "at_least_1000"
    )
}

/**
 * `size` pencerenin boyutudur. Onu okuyan her değişimi izler: bir dönüşün her karesinde, bölünmüş ekranın sürüklenen
 * ayırıcısının her pikselinde yeniden kurulur. Bu yüzden bir düzen kararı için okunmaz. Burada yalnızca gösterilir;
 * bu örnek kendi composable'ında okuduğu için sayfanın gerisi pencere değişirken yerinde durur.
 *
 * Android pencerenin boyutunu ilk kompozisyondan söyler: bir karar onu beklemeden verilir.
 *
 * Karttaki pencere seçicisinin "Dar", "Orta", "Kısa" ve "Geniş" pencereleri sabit birer boyuttur: burada o boyut
 * yazar.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Pencerenin boyutu", windowed = true)
@Composable
internal fun AdaptiveWindowSize() {
    val size = PantrixTheme.window.size
    PantrixText(text = "Boyut: ${size.width.value.roundToInt()} × ${size.height.value.roundToInt()} dp", tagKey = "size")
}

/**
 * `posture` cihazın nasıl katlandığını söyler. Düzen iki duruş için yazılır: `isBook` yarı açık ve kat yeri dikey
 * (yan yana iki panel, kat yerinden bölünmüş), `isTabletop` yarı açık ve kat yeri yatay (bakılacaklar üstte, kontroller
 * altta). Düz açılmış tek ekranlı bir katlanabilirde kat yeri vardır ama hiçbir şeyi ayırmaz; iki ekranlı bir cihazın
 * menteşesi düz açıkken de pencereyi ayırır (`separatingFold`).
 *
 * `byPosture` duruşa göre bir değer seçer; verilmeyen duruş `flat`'in değerini alır, yani katlanmayan cihazda hiçbir
 * şey değişmez. Katlanmayan bir telefonda burada "Düz" ve "tek parça" yazar; ötekiler katlanabilir bir cihazda ya da
 * Android Emulator'ün katlanan cihazında görülür. Karttaki pencere seçicisinden "Kitap" ile "Masa"yı seç: ikisi de
 * yarı açık bir kat yeri olan sabit bir penceredir. Son satır yine gerçeği yazar: sistemin söylediği, örneğe verilen
 * pencereden bağımsızdır.
 *
 * Her kat yeri bir `WindowFold`'dur: yönü, yarı açık olup olmadığı, pencereyi ayırıp ayırmadığı, bir şeyi örtüp
 * örtmediği. Temanın penceresi duruşu sistemden okur, `systemWindowPosture()`; son satır onu doğrudan sorar.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Katlanma duruşu", windowed = true, folds = true)
@Composable
internal fun AdaptiveWindowPosture() {
    val window = PantrixTheme.window
    val posture: WindowPosture = window.posture
    val named = when {
        posture.isBook -> "Kitap (yarı açık, kat yeri dikey)"
        posture.isTabletop -> "Masa (yarı açık, kat yeri yatay)"
        posture.separatingFold != null -> "Düz, iki ekran (menteşe pencereyi ayırıyor)"
        posture.folds.isNotEmpty() -> "Düz (kat yeri var, ekran tek parça)"
        else -> "Düz"
    }
    // İki yarının dizilişi duruşa göre: kitapta yan yana, masada alt alta, öteki her durumda tek parça.
    val halves = window.byPosture(flat = "tek parça", book = "yan yana iki yarı", tabletop = "alt alta iki yarı")
    PantrixText(text = "Duruş: $named", tagKey = "posture")
    PantrixText(text = "byPosture: $halves", tagKey = "by_posture")
    posture.folds.forEach { fold: WindowFold ->
        PantrixText(
            text = "Kat yeri: ${fold.orientation.name}, yarı açık: ${if (fold.isHalfOpened) "evet" else "hayır"}, " +
                "ayırıyor: ${if (fold.isSeparating) "evet" else "hayır"}, örtüyor: ${if (fold.isOccluding) "evet" else "hayır"}",
            style = PantrixTheme.typography.footnote
        )
    }
    PantrixText(
        text = "Sistemin söylediği kat yeri sayısı: ${systemWindowPosture().folds.size}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Yardımcılar bir araya gelince: bir düzen bu pencerede neyi seçerdi. Gezinmenin yeri, panel sayısı ve ana
 * eylemin yeri. Kurallar bu örneğin kodundadır ve bir ürünün düzeni için örnektir; kütüphanenin kuralı değildir.
 *
 * Dikey telefonda altta sekme bar'ı, tek panel ve altta sabit bir eylem bar'ı yazar. Yatay çevrilince gezinme
 * yana geçer ve eylem başlığa çıkar: kısa pencerede alta bar dizilmez. 840 dp'den itibaren liste ve detay yan
 * yana gelir; 1200 dp'den itibaren gezinme bir sidebar, düzen çok sütunlu bir pano olur. Karttaki pencere
 * seçicisinden "Dar", "Orta", "Kısa" ve "Geniş"i dene: dördünde de başka bir düzen yazar. Kitap duruşunda iki panel
 * tam kat yerinden ayrılır; iki ekranlı bir cihazın dikey menteşesi düz açıkken de panelleri orada ayırır.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Bu pencerede bir düzenin seçeceği", windowed = true, folds = true)
@Composable
internal fun AdaptiveWindowLayoutChoice() {
    val window = PantrixTheme.window
    // Masa duruşunda alt yarı kontrollerin yeridir. Kısa pencerede ray yanda kalır ama sekme bar'ının beş öğesini
    // taşır: daha fazlası o yüksekliğe sığmaz.
    val navigation = when {
        window.posture.isTabletop -> "Alt yarıda sekme bar'ı"
        window.isNarrow -> "Altta sekme bar'ı"
        window.isShort -> "Yanda ray, beş öğeyle (kısa pencere)"
        window.widthClass >= WindowWidthClass.Large -> "Sidebar ve üst bar"
        else -> "Yanda etiketli ray"
    }
    // Panel sayısı: önce duruşa, düz pencerede genişliğe göre. İki yardımcı iç içe: `byPosture`'ın `flat` değerini
    // `byWidth` seçer.
    val atTheHinge = "İki panel, kat yerinden bölünmüş"
    val hingeBetweenScreens = window.posture.separatingFold?.orientation == FoldOrientation.Vertical
    val byItsWidth = window.byWidth(
        compact = "Tek panel; detay üstüne açılır",
        medium = "Tek, geniş panel",
        expanded = "Liste (340 dp) ve detay yan yana",
        large = "Çok sütunlu pano"
    )
    val panes = window.byPosture(
        flat = if (hingeBetweenScreens) atTheHinge else byItsWidth,
        book = atTheHinge,
        tabletop = "Üst yarı bakılacaklar, alt yarı kontroller"
    )
    // Ana eylem yalnızca dikey telefonda altta sabit durur.
    val mainAction = if (window.isNarrow && !window.isShort) "Altta sabit bar" else "Başlıktaki düğme"
    PantrixText(text = "Gezinme: $navigation", tagKey = "navigation")
    PantrixText(text = "Paneller: $panes", tagKey = "panes")
    PantrixText(text = "Ana eylem: $mainAction", tagKey = "main_action")
}

/**
 * Sınıfların sınırları `PantrixBreakpoints`'tir. Varsayılanı Android'in pencere boyutu sınıflarıdır: genişlikte 600,
 * 840, 1200 ve 1600 dp, yükseklikte 480 ve 900 dp. Düzenleri başka genişliklerde değişen bir ürün kendi sınırlarını
 * temaya verir, `PantrixTheme(window = rememberPantrixWindow(breakpoints = ...))`, ve her yardımcı onlara uyar.
 *
 * Burada aynı genişlik iki sınırla sınıflanır: temanın penceresininkilerle ve `Medium`'u 360 dp'de başlayan bir
 * ürününkilerle. Dikey tutulan, en az 360 dp genişliğindeki bir telefon ilkinde `Compact`, ikincisinde `Medium`'dur;
 * 600 dp'den itibaren ikisi aynı cevabı verir. Karttaki pencere seçicisinde "Dar" böyle bir telefondur; "Geniş"te
 * iki satır da `Large` yazar.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Kendi sınırlarıyla sınıflanan pencere", windowed = true)
@Composable
internal fun AdaptiveWindowBreakpoints() {
    val window = PantrixTheme.window
    val own = PantrixBreakpoints(medium = 360.dp)
    PantrixText(text = "Temanın sınırlarıyla: ${window.widthClass.name}", tagKey = "theme_breakpoints")
    // Elle sınıflamak boyutu okur: bu örnek pencerenin her boyutunda yeniden kurulur. Bir ürün bunu yapmaz, sınırlarını
    // temaya verir.
    PantrixText(
        text = "Medium 360 dp'de başlarsa: ${own.widthClassOf(window.size.width).name}",
        tagKey = "own_breakpoints"
    )
}

/**
 * Bir ürünün kendi sınırları ve kendi düzen ölçüleri, bir temada. İçteki temaya `rememberPantrixWindow(breakpoints =
 * …)` ile `Medium`'u 360 dp'de başlayan bir pencere ve `PantrixLayouts(…)` ile kendi kenar boşlukları verildi: 360
 * dp'lik bir telefon orada `Medium`'dur ve sayfanın kenarı 28 dp'dir. Son satır kütüphanenin kendi ölçülerini
 * (`rememberPantrixLayouts()`) ve temanın ölçülerini doğrudan (`LocalPantrixLayouts`) okur.
 *
 * Bu örneğin kartında pencere seçicisi yoktur: içteki tema pencereyi kendisi, cihazdan okur.
 */
@DemoExample(DemoComponent.AdaptiveWindow, "Kendi sınırların ve düzen ölçülerin", uses = ["OWN_LAYOUTS"])
@Composable
internal fun AdaptiveWindowOwnLayouts() {
    val library = rememberPantrixLayouts()
    val window = rememberPantrixWindow(breakpoints = PantrixBreakpoints(medium = 360.dp))
    PantrixTheme(window = window, layouts = OWN_LAYOUTS) {
        PantrixText(text = "Genişlik sınıfı: ${PantrixTheme.window.widthClass.name}", tagKey = "own_width_class")
        PantrixText(text = "Sayfanın kenarı: ${PantrixTheme.layout.margin.value.roundToInt()} dp", tagKey = "own_margin")
        PantrixText(
            text = "Kütüphanenin Medium kenarı: ${library.medium.margin.value.roundToInt()} dp · bu temanın: " +
                "${LocalPantrixLayouts.current.medium.margin.value.roundToInt()} dp",
            style = PantrixTheme.typography.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/** Bir ürünün kendi düzen ölçüleri: kenarlar biraz daha geniş, sütun araları biraz daha dar. */
private val OWN_LAYOUTS = PantrixLayouts(
    compact = PantrixLayout(margin = 20.dp, gutter = 12.dp),
    medium = PantrixLayout(margin = 28.dp, gutter = 16.dp),
    expanded = PantrixLayout(margin = 32.dp, gutter = 20.dp)
)

private val KPIS = listOf("Uygulama" to "12", "Build" to "48", "Testçi" to "310", "Davet" to "5")
