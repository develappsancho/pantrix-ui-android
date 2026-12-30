package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabelPriority
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.line.PantrixLineChart
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir kez verilen satırlardan bir çizgi grafiği: satırlardan okunan her değer (`values`) için bir çizgi, satırların
 * adını verdiği yerler (`x`) boyunca.
 *
 * Serilerinin hepsi çizgi olan ve hepsi aynı satırlardan okunan bir `PantrixChart`'ın kısa yazılışıdır: bir grafiğin
 * yaptığı her şeyi yapar. Eksenler, lejant, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı
 * gibidir.
 *
 * - **Satırlar ve değerler.** `data` satırları, `x` bir satırın yerini verir. Her `ChartValue` bir seridir:
 *   anahtarı, adı ve satırdan değerini okuyan fonksiyonu.
 * - **Çizginin gidişi.** `curve` çizginin bir noktadan ötekine nasıl gittiğini söyler: düz, yumuşak ya da basamaklı.
 *   Yumuşak çizgi iki noktanın arasında kalır; değerlerin sahip olmadığı bir tepe ya da çukur göstermez.
 * - **Renkten fazlası.** Bir serinin `dash`'i çizgisini kesik ya da noktalı çizer, `marker`'ı noktalarına bir şekil
 *   koyar. İkisi de lejantta ve tooltip'te serinin örneğinde görünür.
 * - **Eksik değerler.** `missing`, değeri olmayan satırda çizginin ne yapacağını söyler: keser, birleştirir ya da
 *   sıfır sayar.
 * - **Sayı ekseni.** Yerler sayıysa ve `xAxis = ChartAxis(numeric = true)` ise noktalar sayıları kadar aralıklı
 *   durur ve eksen yuvarlak sayılara işaretlenir; verilmezse sayılar da birer addır, eşit aralıklarla dizilir.
 * - **Değer etiketleri ve işaretler.** `labels` değerleri noktaların üstüne yazar; hepsine yer yoksa hangilerinin
 *   önce yazılacağını `priority` söyler. `marks` bir hedef çizgisini ya da bir aralığın bandını çizer.
 * - **Ne zaman `PantrixChart`.** Serileri farklı listelerden gelen, farklı türden olan ya da ikinci bir eksenle
 *   okunan bir grafik için: her seri kendi `LineSeries`'ini alır.
 * - **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`.
 */
@DemoPage(
    DemoComponent.LineChart,
    api = [
        "PantrixLineChart",
        "ChartValue",
        "ChartCurve",
        "ChartDash",
        "ChartMarker",
        "ChartMissing",
        "ChartDataLabels",
        "ChartDataLabelPriority"
    ]
)
internal object LineChartDemo

/**
 * En yalın hâli: satırlar, satırın yerini veren `x` ve her seri için bir `ChartValue`. Seri, anahtarını ve adını
 * alır; sondaki blok satırdan değerini okur.
 *
 * Üç seri temanın ilk üç grafik rengini alır. Lejanttaki bir ada bas: seri çıkar, kalanlar renklerini korur.
 */
@DemoExample(DemoComponent.LineChart, "Aynı satırlardan çizgiler", uses = ["Traffic", "TRAFFIC"])
@Composable
internal fun LineChartPlain() {
    PantrixLineChart(
        data = TRAFFIC,
        x = { it.day },
        values = listOf(
            ChartValue("search", "Arama") { it.search },
            ChartValue("direct", "Doğrudan") { it.direct },
            ChartValue("social", "Sosyal") { it.social }
        ),
        description = "Haftanın günlerine göre ziyaretin üç kaynağı",
        tagKey = "plain"
    )
}

/**
 * Bir yürüyüş yolunun yüksekliği, yol üzerinde düzensiz aralıklarla ölçülmüş: yerler kilometre olarak birer sayı.
 * `xAxis = ChartAxis(numeric = true)` ile noktalar sayıları kadar aralıklı durur: 0,8 km ile 1,2 km birbirine yakın,
 * 7,5 km ile 11 km uzak; eksen yuvarlak kilometrelere işaretlenir ve yazımını `format` verir. Zirvenin çizgisi 9,6
 * km'de, yuvarlak kilometrelerin arasında duruyor.
 *
 * Anahtarı kapat: sayılar birer ad olur ve eşit aralıklarla dizilir; yolun dikliği yanlış okunur.
 */
@DemoExample(DemoComponent.LineChart, "Sayı ekseni", uses = ["TRAIL"])
@Composable
internal fun LineChartNumeric() {
    var numeric by remember { mutableStateOf(true) }
    val strings = PantrixTheme.strings
    PantrixSwitchButton(
        checked = numeric,
        onCheckedChange = { numeric = it },
        label = "Sayı ekseni",
        tagKey = "line_numeric"
    )
    PantrixLineChart(
        data = TRAIL,
        x = { it.first },
        values = listOf(ChartValue("height", "Yükseklik (m)") { it.second }),
        curve = ChartCurve.Smooth,
        xAxis = ChartAxis(numeric = numeric, format = { "${strings.decimal(it)} km" }),
        marks = listOf(ChartReferenceLine(x = 9.6, label = "Zirve")),
        description = "Bir yürüyüş yolunun, yol boyunca ölçülen yüksekliği",
        tagKey = "numeric"
    )
}

/**
 * `curve` çizginin bir noktadan ötekine nasıl gittiğini söyler. `Linear` düz gider. `Smooth` noktalardan yuvarlak
 * geçer ama onların arasında kalır: bir tepe ya da çukur uydurmaz. Basamaklı olanlar değeri bir noktadan ötekine
 * düz taşır: `StepAfter` değer değişene kadar yerinde durur, bir stok ya da bir fiyat gibi; `StepBefore` bir sonraki
 * değere önceden geçer; `Step` ikisinin ortasında basamak atar.
 */
@DemoExample(DemoComponent.LineChart, "Çizginin gidişi", uses = ["Traffic", "TRAFFIC", "CURVES"])
@Composable
internal fun LineChartCurves() {
    var curve by remember { mutableStateOf(ChartCurve.Smooth) }
    PantrixSegmentButton(
        options = CURVES,
        selected = curve,
        onSelect = { curve = it },
        fullWidth = false,
        tagKey = "curve"
    )
    PantrixLineChart(
        data = TRAFFIC,
        x = { it.day },
        values = listOf(ChartValue("search", "Arama", marker = ChartMarker.Circle) { it.search }),
        curve = curve,
        description = "Haftanın günlerine göre aramadan gelen ziyaret",
        tagKey = "curves"
    )
}

/**
 * Renk tek başına her okuyucuya yetmez: kırmızıyla yeşili ayırmayan bir göze, siyah beyaz bir çıktıya, çok serili
 * bir grafiğe. Burada her seri renginden fazlasıyla da ayrılıyor: biri düz çizgi ve daire, biri kesik çizgi ve
 * kare, biri noktalı çizgi ve üçgen.
 *
 * Aynı örnek lejantta ve tooltip'te de durur: seri orada da çizgisiyle ve şekliyle tanınır.
 */
@DemoExample(DemoComponent.LineChart, "Renkten fazlasıyla ayrılan seriler", uses = ["Traffic", "TRAFFIC"])
@Composable
internal fun LineChartToldApart() {
    PantrixLineChart(
        data = TRAFFIC,
        x = { it.day },
        values = listOf(
            ChartValue("search", "Arama", marker = ChartMarker.Circle) { it.search },
            ChartValue("direct", "Doğrudan", dash = ChartDash.Dashed, marker = ChartMarker.Square) { it.direct },
            ChartValue("social", "Sosyal", dash = ChartDash.Dotted, marker = ChartMarker.Triangle) { it.social }
        ),
        description = "Haftanın günlerine göre ziyaretin üç kaynağı",
        tagKey = "told_apart"
    )
}

/**
 * İki ayın günlük siparişleri, değerleriyle. Her günün etiketine yer yok: önce yazılan yerini alır, onun üstüne
 * gelecek olan atlanır. Hangisinin önce yazılacağını etiketlerin `priority`'si söyler.
 *
 * Düğmelerden birini seç: "Sırayla" ilk günden başlar ve iki zirvenin değeri komşularının arasında kaybolabilir; "En
 * büyük" en yüksek değerden aşağı iner, zirveler hep okunur; "En son" son günden geriye gider, bugünün değeri hep
 * oradadır.
 */
@DemoExample(DemoComponent.LineChart, "Hangi değer önce yazılır", uses = ["SIXTY_DAYS", "PRIORITIES"])
@Composable
internal fun LineChartLabelPriority() {
    var priority by remember { mutableStateOf(ChartDataLabelPriority.Largest) }
    PantrixSegmentButton(
        options = PRIORITIES,
        selected = priority,
        onSelect = { priority = it },
        fullWidth = false,
        tagKey = "label_priority"
    )
    PantrixLineChart(
        data = SIXTY_DAYS,
        x = { it.first },
        values = listOf(ChartValue("orders", "Sipariş") { it.second }),
        labels = ChartDataLabels(priority = priority),
        xAxis = ChartAxis(label = { "$it. gün" }),
        description = "Son altmış günün günlük sipariş sayısı",
        tagKey = "priority"
    )
}

/**
 * Bir kartın köşesindeki küçük bir çizgi: eksenleri ve lejantı yok (`null`), yüksekliği altmış dp. Değerleri yine
 * yerinde durur: parmakla gösterilen günün değeri tooltip'te okunur, TalkBack günleri tek tek söyler.
 *
 * Ekseni olmayan grafik, değerlerinin nasıl yazılacağını tooltip'ine söyler (`ChartTooltip.format`): burada sayının
 * ardına neyin sayısı olduğu ekleniyor.
 */
@DemoExample(DemoComponent.LineChart, "Eksensiz, küçük bir çizgi", uses = ["Traffic", "TRAFFIC"])
@Composable
internal fun LineChartBare() {
    val strings = PantrixTheme.strings
    PantrixLineChart(
        data = TRAFFIC,
        x = { it.day },
        values = listOf(ChartValue("search", "Arama") { it.search }),
        modifier = Modifier.height(60.dp),
        curve = ChartCurve.Smooth,
        xAxis = null,
        yAxis = null,
        tooltip = ChartTooltip(format = { "${strings.decimal(it)} ziyaret" }),
        description = "Haftanın günlerine göre aramadan gelen ziyaret",
        tagKey = "bare"
    )
}

/** Bir günün ziyaretleri, geldikleri yere göre. */
private data class Traffic(
    val day: String,
    val search: Int,
    val direct: Int,
    val social: Int
)

/** Örneklerin ziyaretleri: bir haftanın yedi günü. */
private val TRAFFIC = listOf(
    Traffic("Pzt", search = 420, direct = 240, social = 130),
    Traffic("Sal", search = 480, direct = 260, social = 120),
    Traffic("Çar", search = 455, direct = 300, social = 165),
    Traffic("Per", search = 530, direct = 280, social = 190),
    Traffic("Cum", search = 510, direct = 330, social = 240),
    Traffic("Cmt", search = 360, direct = 210, social = 310),
    Traffic("Paz", search = 330, direct = 180, social = 285)
)

private val CURVES = listOf(
    SegmentOption(value = ChartCurve.Linear, label = "Düz", tagKey = "linear"),
    SegmentOption(value = ChartCurve.Smooth, label = "Yumuşak", tagKey = "smooth"),
    SegmentOption(value = ChartCurve.Step, label = "Basamak", tagKey = "step"),
    SegmentOption(value = ChartCurve.StepBefore, label = "Önce", tagKey = "before"),
    SegmentOption(value = ChartCurve.StepAfter, label = "Sonra", tagKey = "after")
)

private val PRIORITIES = listOf(
    SegmentOption(value = ChartDataLabelPriority.InOrder, label = "Sırayla", tagKey = "in_order"),
    SegmentOption(value = ChartDataLabelPriority.Largest, label = "En büyük", tagKey = "largest"),
    SegmentOption(value = ChartDataLabelPriority.Latest, label = "En son", tagKey = "latest")
)

/** Altmış günün siparişleri: birbirine yakın günler ve iki kampanya günü. */
private val SIXTY_DAYS = List(60) { day ->
    val usual = 180 + day * 37 % 23
    day + 1 to if (day == 21 || day == 46) usual + 140 else usual
}

/** Bir yürüyüş yolunun yüksekliği, metre: yol boyunca kilometrelerde ölçülmüş. */
private val TRAIL = listOf(
    0.0 to 420,
    0.8 to 455,
    1.2 to 470,
    2.5 to 560,
    4.0 to 610,
    7.5 to 820,
    9.6 to 1_040,
    11.0 to 930,
    12.4 to 780
)
