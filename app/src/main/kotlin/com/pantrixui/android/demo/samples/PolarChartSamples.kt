package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile

/**
 * Bir ortanın çevresine dizilmiş çubuklar: her biri ortadan dışarı, değeri kadar uzun. Dönüp gelen şeylere yakışır:
 * günün saatleri, yılın ayları, pusulanın yönleri; ve hangisinin ne kadar uzandığı bir bakışta karşılaştırılacak
 * olana.
 *
 * Grafiğe serileri verilir; her `PolarSeries` kendi satırlarını taşır: satırın durduğu dilim (`x`) ve oradaki değeri
 * (`y`). Dilimler, serilerin adlandırdığı sırayla, saat on ikiden başlayıp saat yönünde dizilir ve turdan eşit pay
 * alır. Değer ekseni ortadan dışarı gider: sıfırdan değerlerin üstündeki yuvarlak bir sayıya.
 *
 * - **Yan yana ve üst üste.** Birkaç serinin çubukları bir dilimde yan yana durur; aynı `stack`'i söyleyen seriler
 *   orada tek bir çubuğu paylaşır, her biri bir öncekinin dışında.
 * - **Ortadaki boşluk.** `hole` ile çubuklar bir halkadan başlar: en kısası da görünür. En çok yarıçapın onda dokuzu.
 * - **Halkalar.** Değer halkaları yuvarlaktır: çubukların ucu da öyledir ve onlara göre okunur. `grid =
 *   RadialGrid.Polygon` ile halkalar bir dilimin kenarından ötekine düz çizilir, çubukların ucu da düz olur. İşaretli
 *   değerler ilk dilimin başındaki çizginin üstüne, çubukların üzerine yazılır.
 * - **Dolgu.** `fillAlpha`, bir serinin çubuklarının renginin ne kadarıyla doldurulacağını söyler: birden azında
 *   arkadaki halkalar görünür. Lejant ve tooltip rengin tamamını gösterir.
 * - **Eksenler.** `xAxis` dilimlerdir: adları (`labels`, `label`) ve aralarındaki çizgiler (`line`). `yAxis` değer
 *   eksenidir: uçları, işaretlenen değer sayısı, yazımı, değerler (`labels`) ve halkalar (`grid`).
 * - **Gösterilen dilim.** Dokunulan dilim ya da bir fareyle üstüne gelinen dilim gölgelenir ve tooltip serilerin
 *   oradaki değerlerini yazar.
 * - **Klavye.** Takılı bir klavyede grafik Tab için tek duraktır: oklar dilimden dilime grafiğin çevresinde döner,
 *   sondan sonra başa gelir; Home ve End ilk ve son dilime gider, Escape bırakır, Enter ve boşluk gösterilen değere
 *   basar.
 * - **Ekran okuyucu.** Grafik `description`'ını, ardından her dilimi serilerin oradaki değerleriyle söyler.
 * - **Yön.** Grafik sağdan sola okunan dilde de aynı yöne döner.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `PolarChart_<tagKey>`; çizim alanı `.Plot`, dilimler `.Point_<sıra>`, lejant kayıtları
 *   `.Legend_<seri>`, tooltip `.Tooltip`.
 */
@DemoPage(
    DemoComponent.PolarChart,
    api = ["PantrixPolarChart", "PolarSeries", "RadialGrid", "ChartAxis", "ChartStyle"]
)
internal object PolarChartDemo

/**
 * Bir mağazanın günün saatlerine göre ziyaretçisi, ikişer saatlik dilimlerle. Ortada bir boşluk var (`hole`): gece
 * saatlerinin kısa çubukları da görünür.
 *
 * Bir dilime dokun: dilim gölgelenir ve tooltip o saatlerin ziyaretçisini yazar.
 */
@DemoExample(DemoComponent.PolarChart, "Günün saatleri", uses = ["shopHours", "ShopHours"])
@Composable
internal fun PolarChartPlain() {
    PantrixPolarChart(
        series = listOf(PolarSeries("visits", "Ziyaret", shopHours(), x = { it.hours }, y = { it.weekday })),
        hole = 0.25f,
        description = "Saatlere göre ziyaret",
        tagKey = "plain"
    )
}

/** Hafta içi ve hafta sonu, her dilimde yan yana: aynı saatlerde iki günün farkı okunur. */
@DemoExample(DemoComponent.PolarChart, "Yan yana iki seri", uses = ["shopHours", "ShopHours"])
@Composable
internal fun PolarChartGrouped() {
    val hours = shopHours()
    PantrixPolarChart(
        series = listOf(
            PolarSeries("weekday", "Hafta içi", hours, x = { it.hours }, y = { it.weekday }),
            PolarSeries("weekend", "Hafta sonu", hours, x = { it.hours }, y = { it.weekend })
        ),
        hole = 0.25f,
        description = "Saatlere göre ziyaret, hafta içi ve hafta sonu",
        tagKey = "grouped"
    )
}

/**
 * Aynı `stack`'i söyleyen iki seri her dilimde tek bir çubuğu paylaşır: çubuğun tamamı toplamı, parçaları kimden
 * geldiğini gösterir.
 */
@DemoExample(DemoComponent.PolarChart, "Üst üste", uses = ["shopHours", "ShopHours"])
@Composable
internal fun PolarChartStacked() {
    val hours = shopHours()
    PantrixPolarChart(
        series = listOf(
            PolarSeries("store", "Mağaza", hours, x = { it.hours }, y = { it.weekday }, stack = "all"),
            PolarSeries("online", "İnternet", hours, x = { it.hours }, y = { it.online }, stack = "all")
        ),
        description = "Saatlere göre ziyaret, mağaza ve internet",
        tagKey = "stacked"
    )
}

/**
 * Düz halkalar (`RadialGrid.Polygon`): her halka bir dilimin kenarından ötekine düz, çubukların ucu da düz ve
 * halkasının çizgisine oturur. Çubuklar renklerinin yüzde altmışıyla dolu (`fillAlpha`): arkalarındaki halkalar
 * görünür.
 */
@DemoExample(DemoComponent.PolarChart, "Düz halkalar", uses = ["shopHours", "ShopHours"])
@Composable
internal fun PolarChartPolygon() {
    PantrixPolarChart(
        series = listOf(
            PolarSeries("visits", "Ziyaret", shopHours(), x = { it.hours }, y = { it.weekday }, fillAlpha = 0.6f)
        ),
        hole = 0.25f,
        grid = RadialGrid.Polygon,
        description = "Saatlere göre ziyaret",
        tagKey = "polygon"
    )
}

/**
 * Bir grafiğin kendi görünüşü: çubukların arası daha açık (`sliceGap`), dilimlerin arasında çizgi yok (`xAxis`'in
 * `line`'ı) ve eksen dört değer işaretler (`yAxis`'in `ticks`'i). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.PolarChart, "Kendi görünüşü", uses = ["shopHours", "ShopHours"])
@Composable
internal fun PolarChartOwnLook() {
    PantrixPolarChart(
        series = listOf(PolarSeries("visits", "Ziyaret", shopHours(), x = { it.hours }, y = { it.weekend })),
        xAxis = ChartAxis(line = false),
        yAxis = ChartAxis(ticks = 4),
        description = "Hafta sonu, saatlere göre ziyaret",
        style = ChartStyle(sliceGap = 6.dp),
        tagKey = "own_look"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada halkalar, saatler ve dilimler durur.
 */
@DemoExample(DemoComponent.PolarChart, "Dışa aktarma", uses = ["shopHours", "ShopHours"])
@Composable
internal fun PolarChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixPolarChart(
        series = listOf(PolarSeries("visits", "Ziyaret", shopHours(), x = { it.hours }, y = { it.weekday })),
        hole = 0.25f,
        description = "Saatlere göre ziyaret",
        export = ChartExport(fileName = "saatler") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** İki saatlik bir dilim: adı ve o saatlerdeki ziyaretler. */
internal class ShopHours(
    val hours: String,
    val weekday: Int,
    val weekend: Int,
    val online: Int
)

/** Günün on iki dilimi. */
internal fun shopHours(): List<ShopHours> = listOf(
    ShopHours("00", weekday = 4, weekend = 9, online = 12),
    ShopHours("02", weekday = 2, weekend = 5, online = 7),
    ShopHours("04", weekday = 2, weekend = 3, online = 4),
    ShopHours("06", weekday = 8, weekend = 4, online = 6),
    ShopHours("08", weekday = 26, weekend = 12, online = 14),
    ShopHours("10", weekday = 41, weekend = 30, online = 22),
    ShopHours("12", weekday = 58, weekend = 47, online = 27),
    ShopHours("14", weekday = 46, weekend = 62, online = 25),
    ShopHours("16", weekday = 52, weekend = 70, online = 29),
    ShopHours("18", weekday = 63, weekend = 55, online = 38),
    ShopHours("20", weekday = 35, weekend = 41, online = 44),
    ShopHours("22", weekday = 14, weekend = 24, online = 30)
)
