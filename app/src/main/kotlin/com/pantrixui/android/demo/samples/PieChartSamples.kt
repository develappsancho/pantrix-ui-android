package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieOthers
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.PieSort
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.demo.shell.LocalDemoDarkTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixPalette

/**
 * Bir bütünün parçaları, bir dairenin dilimleri olarak: her dilim, değerinin toplamdaki payı kadar yer tutar. Ortası
 * oyulunca (`hole`) bir halka olur ve oyukta bir toplam ya da bir başlık için yer açılır.
 *
 * Grafik dilimlerini alır: her `PieSlice` bir anahtar, bir ad ve bir değerdir. Dilimler verildikleri sırayla, saat
 * on ikiden başlayıp saat yönünde dizilir; her biri, kendi rengini söylemedikçe, temanın sıradaki grafik rengiyle
 * çizilir. Lejant, tooltip ve durum, eksenli grafiklerle aynı parçalardır ve "Chart" sayfasında anlatıldığı gibi
 * verilir.
 *
 * - **Açı.** `startAngle` ilk dilimin başladığı yerdir, saat on ikiden saat yönünde derece; `sweepAngle` dilimlerin
 *   birlikte tuttuğu dönüştür: 360 tam pasta, 180 yarım pasta. Yarım pasta kutusunun izin verdiği kadar geniştir.
 * - **Sıra ve küçük dilimler.** `sort` dilimleri verildikleri gibi, büyükten küçüğe ya da küçükten büyüğe dizer.
 *   `others` bütünün bir payından küçük dilimleri sonda tek bir dilimde toplar; o dilimin tooltip'i ve ekran
 *   okuyucuya söylenişi içindekileri tek tek yazar.
 *
 * - **Değerler.** Bir dilimin değeri bir miktardır; payını grafik hesaplar. Değeri olmayan ya da sıfırı aşmayan
 *   dilimin pastada yeri yoktur, lejantta adı durur.
 * - **Halka.** `hole` yarıçapın ne kadarının oyulacağını söyler: sıfır tam bir pasta, onda altı içine yazı sığan bir
 *   halka. `center` oyuğun içinde, oyuğa sığan en büyük kutuda durur; yarım halkada çizilen yarının oyuğunda.
 * - **Gösterilen dilim.** Dokunulan dilim ya da bir fareyle üstüne gelinen dilim pastanın kenarından dışarı taşar ve
 *   tooltip değerini ve payını yazar. Gösterilen dilime yeniden dokunmak onu bırakır.
 * - **Klavye.** Takılı bir klavyede pasta Tab için tek duraktır: oklar dilimden dilime geçer ve son dilimden sonra yine
 *   ilkine döner; Home ve End ilk ve son dilime gider, Escape bırakır, Enter ve boşluk gösterilen dilime basar.
 * - **Lejant.** Dilimlerin adları, her biri kendi renginin yanında. Bir kayda basmak dilimi pastadan çıkarır; kalan
 *   dilimler bütünü yeniden paylaşır.
 * - **Etiketler.** `labels` her dilimin payını dilimin üstüne yazar, dilimin renginde daha iyi okunan siyahla ya da
 *   beyazla; `format` verilirse değeri. Yazısı sığmayan dilimin etiketi dışarıya, dilimin adıyla yazılır ve dilimin
 *   renginde bir çizgi onu dilimine bağlar. `position` bunu değiştirir: `Outside` hepsini dışarıya, `Center` yalnızca
 *   içeriye yazar. Pasta dışarıdaki yazılara iki yanında yer açar; o yer pastayı yarısından küçük bırakacaksa yazılar
 *   yalnızca içeride kalır.
 * - **Ekran okuyucu.** Grafik önce `description`'ını, ardından her dilimi adı, değeri ve payıyla söyler.
 * - **Yön.** Pasta sağdan sola okunan dilde de saat yönünde döner; lejantı okuma yönüne uyar.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** Grafik `PieChart_<tagKey>`; pasta `.Plot`, dilimler `.Slice_<sıra>`, lejantın kayıtları
 *   `.Legend_<dilimin anahtarı>`, tooltip `.Tooltip`.
 */
@DemoPage(
    DemoComponent.PieChart,
    api = [
        "PantrixPieChart",
        "PieSlice",
        "PieSort",
        "PieOthers",
        "ChartLegend",
        "ChartTooltip",
        "ChartDataLabels",
        "ChartState",
        "ChartPoint"
    ]
)
internal object PieChartDemo

/**
 * En yalın hâli: dilimler, her biri anahtarı, adı ve değeriyle. İlk dilim saat on ikiden başlar, ötekiler saat
 * yönünde onu izler; lejant grafiğin altında durur.
 *
 * Bir dilime dokun: dilim dışarı taşar ve tooltip ziyaret sayısını ve toplamdaki payını yazar. Lejanttaki bir ada
 * bas: dilim çıkar ve kalanlar bütünü yeniden paylaşır.
 */
@DemoExample(DemoComponent.PieChart, "Bir bütünün payları", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartPlain() {
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        description = "Kaynaklara göre ziyaret",
        tagKey = "plain"
    )
}

/**
 * Ortası oyulmuş pasta bir halkadır: yarıçapın onda altısı oyuldu (`hole`) ve oyuğa toplam yazıldı (`center`).
 *
 * Lejanttan bir dilimi çıkar: ortadaki sayı kalan dilimlerin toplamı olur. Ekran grafiğin durumunu kendisi tutuyor
 * (`rememberChartState`) ve gizlenen dilimleri ondan okuyor.
 */
@DemoExample(DemoComponent.PieChart, "Ortasında toplamı olan halka", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartRing() {
    val state = rememberChartState()
    val strings = PantrixTheme.strings
    val total = VISIT_SOURCES.filter { it.key !in state.hidden }.sumOf { it.visits }
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        hole = 0.6f,
        center = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PantrixText(text = strings.decimal(total), style = PantrixTheme.typography.title)
                PantrixText(text = "ziyaret", color = PantrixTheme.colors.textSecondary)
            }
        },
        state = state,
        description = "Kaynaklara göre ziyaret, ortasında toplamıyla",
        tagKey = "ring"
    )
}

/**
 * Paylar dilimlerin üstünde (`labels`): her dilime toplamdaki payı yazılır, dilimin renginde daha iyi okunan siyahla
 * ya da beyazla. Anahtarı çevir: etiketler payı değil değeri yazar (`ChartDataLabels(format = …)`).
 *
 * Yazısı dilime sığmayan etiket dışarıya, dilimin adıyla yazılır; bir çizgi onu dilimine bağlar.
 */
@DemoExample(DemoComponent.PieChart, "Payları dilimlerin üstünde", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartLabels() {
    var values by remember { mutableStateOf(false) }
    val strings = PantrixTheme.strings
    PantrixSwitchButton(
        checked = values,
        onCheckedChange = { values = it },
        label = "Değerleri yaz",
        tagKey = "pie_labels_values"
    )
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        labels = if (values) ChartDataLabels(format = { strings.decimal(it) }) else ChartDataLabels(),
        description = "Kaynaklara göre ziyaret, paylarıyla",
        tagKey = "labels"
    )
}

/**
 * Etiketlerin yeri (`ChartDataLabels(position = …)`). "Otomatik" (`Auto`) her payı dilimin üstüne, sığmayanı
 * dışarıya yazar; "Dışarıda" (`Outside`) her dilimin adını ve payını pastanın yanına yazar; "İçeride" (`Center`)
 * sığmayanı atlar. Dışarıdaki yazıyı dilimine kendi renginde bir çizgi bağlar ve pasta onlara iki yanında yer açar.
 */
@DemoExample(DemoComponent.PieChart, "Etiketlerin yeri", uses = ["VisitSource", "VISIT_SOURCES", "PIE_LABEL_PLACES"])
@Composable
internal fun PieChartLabelPlace() {
    var place by remember { mutableStateOf(ChartDataLabelPosition.Outside) }
    PantrixSegmentButton(
        options = PIE_LABEL_PLACES,
        selected = place,
        onSelect = { place = it },
        fullWidth = false,
        tagKey = "pie_label_place"
    )
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        labels = ChartDataLabels(position = place),
        legend = null,
        description = "Kaynaklara göre ziyaret, paylarıyla",
        tagKey = "label_place"
    )
}

/**
 * Yarım bir halka: dilimler saat dokuzdan başlar (`startAngle = 270f`) ve dönüşün yarısını tutar (`sweepAngle =
 * 180f`). Halka kutusunun izin verdiği kadar geniştir ve toplam, çizilen yarının oyuğunda durur.
 */
@DemoExample(DemoComponent.PieChart, "Yarım halka", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartHalf() {
    val total = PantrixTheme.strings.decimal(VISIT_SOURCES.sumOf { it.visits })
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        hole = 0.6f,
        startAngle = 270f,
        sweepAngle = 180f,
        center = { PantrixText(text = total, style = PantrixTheme.typography.title) },
        description = "Kaynaklara göre ziyaret, yarım halka",
        tagKey = "half"
    )
}

/**
 * Tarayıcılara göre ziyaret, büyükten küçüğe (`sort = PieSort.Descending`). Bütünün yüzde beşinden küçük dilimler
 * sonda tek bir dilimde toplanır (`others = PieOthers(share = 0.05f)`); adı temanın sözcüğüdür. Toplanan dilime dokun:
 * tooltip içindekileri tek tek yazar. Anahtarı kapat: bütün dilimler görünür.
 */
@DemoExample(DemoComponent.PieChart, "Sıralama ve küçük dilimler", uses = ["Browser", "BROWSER_VISITS"])
@Composable
internal fun PieChartGathered() {
    var gathered by remember { mutableStateOf(true) }
    PantrixSwitchButton(
        checked = gathered,
        onCheckedChange = { gathered = it },
        label = "Küçükleri topla",
        tagKey = "pie_gathered"
    )
    PantrixPieChart(
        slices = BROWSER_VISITS.map { PieSlice(it.key, it.name, it.visits) },
        sort = PieSort.Descending,
        others = if (gathered) PieOthers(share = 0.05f) else null,
        labels = ChartDataLabels(),
        legend = ChartLegend(position = ChartLegendPosition.End),
        description = "Tarayıcılara göre ziyaret",
        tagKey = "gathered"
    )
}

/**
 * Lejant grafiğin dört yanından birinde durur. Üstte ve altta kayıtlar bir satıra dizilir ve sığmazsa alt satıra
 * geçer; yanlarda alt alta dururlar ve genişliğin onda dördünden fazlasını almazlar. Pasta, lejanttan kalan yerin
 * ortasında, oraya sığan en büyük dairedir.
 */
@DemoExample(
    DemoComponent.PieChart,
    "Lejantın yeri",
    uses = ["VisitSource", "VISIT_SOURCES", "PIE_LEGEND_PLACES"]
)
@Composable
internal fun PieChartLegendPlace() {
    var place by remember { mutableStateOf(ChartLegendPosition.End) }
    PantrixSegmentButton(
        options = PIE_LEGEND_PLACES,
        selected = place,
        onSelect = { place = it },
        fullWidth = false,
        tagKey = "pie_legend_place"
    )
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        hole = 0.6f,
        legend = ChartLegend(position = place),
        description = "Kaynaklara göre ziyaret",
        tagKey = "legend"
    )
}

/**
 * `onSelect`, basılan dilimi verir: anahtarını, adını, değerini ve grafiğin onu nasıl yazdığını. Bir dilime bas ya
 * da klavyeyle bir dilime gidip Enter'a bas: kartın altındaki satır basılanı yazar.
 */
@DemoExample(DemoComponent.PieChart, "Bir dilime basmak", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartPressed() {
    val report = LocalExampleEvents.current
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        description = "Kaynaklara göre ziyaret",
        onSelect = { point -> report("${point.name}: ${point.text}") },
        tagKey = "pressed"
    )
}

/**
 * Değerler değişince dilimler eski yerlerinden yenilerine gider. Anahtarı çevir: grafik geçen yılın ziyaretlerini
 * gösterir. Dilimleri anahtarları eşler: adı ya da değeri değişen dilim aynı dilimdir, rengini ve lejanttaki
 * yerini korur.
 */
@DemoExample(DemoComponent.PieChart, "Değişen değerler", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartChanging() {
    var before by remember { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = before,
        onCheckedChange = { before = it },
        label = "Geçen yıl",
        tagKey = "pie_before"
    )
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, if (before) it.before else it.visits) },
        hole = 0.6f,
        labels = ChartDataLabels(),
        description = if (before) "Geçen yıl kaynaklara göre ziyaret" else "Bu yıl kaynaklara göre ziyaret",
        tagKey = "changing"
    )
}

/**
 * Bir grafiğin kendi görünüşü. Her dilim kendi rengini söylüyor (`PieSlice(color = …)`): temanın grafik renkleri
 * yerine paletten tek bir morun tonları. `ChartStyle` ölçüleri verir: dilimlerin arası kapalı (`sliceGap`) ve grafik
 * daha alçak (`height`). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.PieChart, "Kendi renklerin ve ölçülerin", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartOwnLook() {
    val dark = LocalDemoDarkTheme.current
    val violet = PantrixPalette.Violet
    val tones = if (dark) {
        listOf(violet.shade300, violet.shade400, violet.shade500, violet.shade600, violet.shade700)
    } else {
        listOf(violet.shade800, violet.shade600, violet.shade500, violet.shade400, violet.shade300)
    }
    PantrixPieChart(
        slices = VISIT_SOURCES.mapIndexed { index, source ->
            PieSlice(source.key, source.name, source.visits, color = tones[index])
        },
        labels = ChartDataLabels(),
        description = "Kaynaklara göre ziyaret",
        style = ChartStyle(sliceGap = 0.dp, height = 180.dp),
        tagKey = "own_look"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada pasta ekrandaki hâliyle, lejant altında durur; gösterilen dilim ve tooltip'i dosyada yoktur. Deliğe `center`
 * ile konan da dosyaya çıkmaz.
 */
@DemoExample(DemoComponent.PieChart, "Dışa aktarma", uses = ["VisitSource", "VISIT_SOURCES"])
@Composable
internal fun PieChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixPieChart(
        slices = VISIT_SOURCES.map { PieSlice(it.key, it.name, it.visits) },
        hole = 0.6f,
        center = { PantrixText(text = "Ziyaret", color = PantrixTheme.colors.textSecondary) },
        description = "Kaynaklara göre ziyaret",
        export = ChartExport(fileName = "ziyaret-kaynaklari") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** Bir kaynaktan gelen ziyaretler: bu yıl ve geçen yıl. */
private data class VisitSource(
    val key: String,
    val name: String,
    val visits: Int,
    val before: Int
)

/** Örneklerin ziyaretleri: beş kaynak, her yıl bin ziyaret. */
private val VISIT_SOURCES = listOf(
    VisitSource("direct", "Doğrudan", visits = 420, before = 380),
    VisitSource("search", "Arama", visits = 310, before = 240),
    VisitSource("social", "Sosyal", visits = 150, before = 260),
    VisitSource("mail", "E-posta", visits = 80, before = 90),
    VisitSource("other", "Diğer", visits = 40, before = 30)
)

/** Bir tarayıcıdan gelen ziyaretler. */
private data class Browser(
    val key: String,
    val name: String,
    val visits: Int
)

/** Sekiz tarayıcı, bin ziyaret: verildikleri sıra büyüklüklerine göre değil. */
private val BROWSER_VISITS = listOf(
    Browser("safari", "Safari", 198),
    Browser("firefox", "Firefox", 42),
    Browser("chrome", "Chrome", 612),
    Browser("opera", "Opera", 24),
    Browser("edge", "Edge", 54),
    Browser("uc", "UC", 17),
    Browser("samsung", "Samsung", 31),
    Browser("yandex", "Yandex", 22)
)

/** Etiketlerin durabileceği yerler. */
private val PIE_LABEL_PLACES = listOf(
    SegmentOption(value = ChartDataLabelPosition.Auto, label = "Otomatik", tagKey = "auto"),
    SegmentOption(value = ChartDataLabelPosition.Outside, label = "Dışarıda", tagKey = "outside"),
    SegmentOption(value = ChartDataLabelPosition.Center, label = "İçeride", tagKey = "inside")
)

/** Lejantın durabileceği yerler. */
private val PIE_LEGEND_PLACES = listOf(
    SegmentOption(value = ChartLegendPosition.Top, label = "Üstte", tagKey = "top"),
    SegmentOption(value = ChartLegendPosition.Bottom, label = "Altta", tagKey = "bottom"),
    SegmentOption(value = ChartLegendPosition.Start, label = "Başta", tagKey = "start"),
    SegmentOption(value = ChartLegendPosition.End, label = "Sonda", tagKey = "end")
)
