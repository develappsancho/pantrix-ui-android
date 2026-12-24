package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.waterfall.PantrixWaterfallChart
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir miktarın adım adım nasıl oluştuğunu gösteren grafik: her çubuk bir öncekinin bittiği yerden başlar; satırın
 * eklediği kadar yukarı, götürdüğü kadar aşağı gider. Bir dönemin nakit akışı, bir bütçenin kalemleri, bir stokun
 * giriş ve çıkışları içindir.
 *
 * Tek bir `WaterfallSeries` taşıyan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler, tooltip, durum, klavye ve ekran
 * okuyucu "Chart" sayfasında anlatıldığı gibidir.
 *
 * - **Adımlar.** Satırın değeri eklediği miktardır; sıfırın altındaysa götürdüğü. Ekleyen adım grafiğin `rising`
 *   renginde, götüren adım `falling` renginde çizilir: temanın `success` ve `danger` renkleri, `colors` başka
 *   söylemedikçe.
 * - **Toplamlar.** `total`'ın toplam dediği satır sıfırın üstünde durur ve kendinden önceki adımların vardığı yeri
 *   gösterir; kendi değeri sorulmaz. Kendi değeri olan bir toplam, sayımın yeniden başladığı yerdir: ilk adımdan
 *   önceki açılış tutarı gibi. Toplamlar serinin kendi renginde çizilir (`color`).
 * - **Bağlantı çizgileri.** Her çubuğun ucundan bir sonrakinin başladığı yere ince bir çizgi gider (`connectors`).
 * - **Sıfır.** Değer ekseni sıfırı içine alır: toplamlar onun üstünde durur.
 * - **Tooltip ve ekran okuyucu.** Bir adım eklediğiyle, işaretiyle yazılır ("+310"); bir toplam vardığı yerle. Bir
 *   basış, noktanın `value`'sunda adımı, `from`'unda adımın başladığı seviyeyi alır.
 * - **Değer etiketleri.** `labels` her çubuğun neyi gösterdiğini ucuna yazar: yukarı gidenin üstüne, aşağı gidenin
 *   altına.
 * - **Yatay.** `orientation = ChartOrientation.Horizontal` kalemleri grafiğin yanından aşağı dizer; her çubuk üstündekinin bittiği yerden
 *   başlar, ekleyen sağa, götüren sola gider (sağdan sola okunan dilde tersi). Değerler grafiğin altına yazılır.
 * - **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`. Tek serisinin anahtarı
 *   `steps`'tir.
 */
@DemoPage(
    DemoComponent.WaterfallChart,
    api = ["PantrixWaterfallChart", "WaterfallSeries", "ChartOrientation", "ChartColors"]
)
internal object WaterfallChartDemo

/**
 * Bir çeyreğin nakit akışı: açılış tutarı, gelirler, giderler ve kapanış. Açılış, kendi değeri olan bir toplamdır:
 * sayım ondan başlar. Kapanışın değeri yoktur: adımların vardığı yeri gösterir.
 *
 * Bir çubuğa dokun ya da imleci üstüne getir: tooltip adımı işaretiyle yazar. Çubukların arasındaki ince çizgiler her
 * adımın bir öncekinin bittiği yerden başladığını gösterir.
 */
@DemoExample(DemoComponent.WaterfallChart, "Açılıştan kapanışa", uses = ["CashMove", "QUARTER_CASH"])
@Composable
internal fun WaterfallChartPlain() {
    PantrixWaterfallChart(
        data = QUARTER_CASH,
        x = { it.name },
        y = { it.amount },
        name = "Nakit (bin TL)",
        total = { it.total },
        description = "Bir çeyreğin nakit akışı, açılıştan kapanışa",
        tagKey = "plain"
    )
}

/**
 * Yolun ortasında ara toplamlar: her çeyreğin sonunda, o ana kadar varılan yer. Ara toplam sıfırın üstünde durur ve
 * sayım ondan sonra kaldığı yerden sürer.
 */
@DemoExample(DemoComponent.WaterfallChart, "Ara toplamlar", uses = ["CashMove", "HALF_YEAR_CASH"])
@Composable
internal fun WaterfallChartSubtotals() {
    PantrixWaterfallChart(
        data = HALF_YEAR_CASH,
        x = { it.name },
        y = { it.amount },
        name = "Nakit (bin TL)",
        total = { it.total },
        description = "Bir yarıyılın aylık nakit değişimi, çeyrek sonlarında ara toplamla",
        tagKey = "subtotals"
    )
}

/**
 * Her çubuğun neyi gösterdiği ucuna yazılır (`labels`): ekleyen adımın üstüne, götüren adımın altına, işaretiyle;
 * toplamın üstüne, olduğu gibi.
 *
 * Yeri olmayan etiket atlanır; değer tooltip'te ve ekran okuyucuda durur.
 */
@DemoExample(DemoComponent.WaterfallChart, "Değerler çubukların ucunda", uses = ["CashMove", "QUARTER_CASH"])
@Composable
internal fun WaterfallChartLabels() {
    PantrixWaterfallChart(
        data = QUARTER_CASH,
        x = { it.name },
        y = { it.amount },
        name = "Nakit (bin TL)",
        total = { it.total },
        labels = ChartDataLabels(),
        description = "Bir çeyreğin nakit akışı, değerleriyle",
        tagKey = "labels"
    )
}

/**
 * Aynı çeyrek yatay (`orientation = ChartOrientation.Horizontal`): kalemler grafiğin yanından aşağı dizilir ve her çubuk üstündekinin bittiği
 * yerden başlar. Kalemlerin adları uzun ya da kalemler çok olduğunda yatay şelale daha kolay okunur: dar bir telefon
 * ekranında da.
 */
@DemoExample(DemoComponent.WaterfallChart, "Yatay", uses = ["CashMove", "QUARTER_CASH"])
@Composable
internal fun WaterfallChartHorizontal() {
    PantrixWaterfallChart(
        data = QUARTER_CASH,
        x = { it.name },
        y = { it.amount },
        name = "Nakit (bin TL)",
        total = { it.total },
        orientation = ChartOrientation.Horizontal,
        labels = ChartDataLabels(),
        description = "Bir çeyreğin nakit akışı, yatay çubuklarla",
        tagKey = "horizontal_steps"
    )
}

/**
 * Adımların iki rengi grafiğin renklerinden gelir (`ChartColors`'ın `rising` ve `falling` alanları), toplamların
 * rengi serinin kendisinden (`color`). Anahtarı çevir: çubukların arasındaki çizgiler kalkar (`connectors`).
 *
 * Renk tek başına anlam taşımamalı: bir adımın yönü çubuğun nereden nereye gittiğinden ve değerinin işaretinden de
 * okunur.
 */
@DemoExample(DemoComponent.WaterfallChart, "Kendi renklerin", uses = ["CashMove", "QUARTER_CASH"])
@Composable
internal fun WaterfallChartOwnColors() {
    var connectors by remember { mutableStateOf(true) }
    val theme = PantrixTheme.colors
    PantrixSwitchButton(
        checked = connectors,
        onCheckedChange = { connectors = it },
        label = "Bağlantı çizgileri",
        tagKey = "waterfall_connectors"
    )
    PantrixWaterfallChart(
        data = QUARTER_CASH,
        x = { it.name },
        y = { it.amount },
        name = "Nakit (bin TL)",
        total = { it.total },
        connectors = connectors,
        color = theme.neutral.color,
        colors = ChartColors(rising = theme.info.color, falling = theme.warning.color),
        description = "Bir çeyreğin nakit akışı, kendi renkleriyle",
        tagKey = "own_colors"
    )
}

/**
 * Bir basış adımı ve başladığı seviyeyi alır: noktanın `value`'su adımın eklediği, `from`'u adımın başladığı
 * seviyedir; ikisinin toplamı adımdan sonra varılan yerdir. Toplamın `from`'u yoktur. Bir çubuğa bas: alttaki satır
 * basılanı yazar.
 */
@DemoExample(DemoComponent.WaterfallChart, "Bir adıma basmak", uses = ["CashMove", "QUARTER_CASH"])
@Composable
internal fun WaterfallChartPress() {
    var pressed by remember { mutableStateOf<String?>(null) }
    val strings = PantrixTheme.strings
    PantrixWaterfallChart(
        data = QUARTER_CASH,
        x = { it.name },
        y = { it.amount },
        name = "Nakit (bin TL)",
        total = { it.total },
        onSelect = { point ->
            val start = point.from
            pressed = if (start == null) {
                "${point.label}: toplam ${point.text}"
            } else {
                "${point.label}: ${point.text}, sonrasında ${strings.decimal(start + point.value)}"
            }
        },
        description = "Bir çeyreğin nakit akışı",
        tagKey = "press"
    )
    PantrixText(text = pressed ?: "Bir çubuğa bas")
}

/**
 * Kısa yazılışın açtığı grafik: tek bir `WaterfallSeries` taşıyan bir `PantrixChart`. Uzun yazılışta seri anahtarını ve
 * adını kendisi taşır; `orientation` iki yazılışta da aynıdır. Şelaleyi başka şeylerle bir arada isteyen ekran bu
 * yazılışı kullanır: burada kapanış hedefini gösteren bir çizgi.
 */
@DemoExample(DemoComponent.WaterfallChart, "Uzun yazılış", uses = ["CashMove", "QUARTER_CASH"])
@Composable
internal fun WaterfallChartAsSeries() {
    PantrixChart(
        series = listOf(
            WaterfallSeries(
                key = "cash",
                name = "Nakit (bin TL)",
                data = QUARTER_CASH,
                x = { it.name },
                y = { it.amount },
                total = { it.total }
            )
        ),
        orientation = ChartOrientation.Horizontal,
        marks = listOf(ChartReferenceLine(y = 500, label = "Hedef")),
        description = "Bir çeyreğin nakit akışı ve kapanış hedefi, yatay çubuklarla",
        tagKey = "as_series"
    )
}

/** Bir nakit hareketi: adı, bin lira olarak tutarı, ve bir toplam olup olmadığı. */
private data class CashMove(
    val name: String,
    val amount: Int?,
    val total: Boolean = false
)

/** Bir çeyrek: açılış tutarı, iki gelir, üç gider ve kapanış. */
private val QUARTER_CASH = listOf(
    CashMove("Açılış", amount = 420, total = true),
    CashMove("Satış", amount = 310),
    CashMove("Hizmet", amount = 120),
    CashMove("Maaş", amount = -260),
    CashMove("Kira", amount = -90),
    CashMove("Vergi", amount = -70),
    CashMove("Kapanış", amount = null, total = true)
)

/** Bir yarıyıl: her ayın net değişimi, ve her çeyreğin sonunda bir ara toplam. */
private val HALF_YEAR_CASH = listOf(
    CashMove("Oca", amount = 180),
    CashMove("Şub", amount = -60),
    CashMove("Mar", amount = 140),
    CashMove("1. çeyrek", amount = null, total = true),
    CashMove("Nis", amount = -110),
    CashMove("May", amount = 90),
    CashMove("Haz", amount = 210),
    CashMove("2. çeyrek", amount = null, total = true)
)
