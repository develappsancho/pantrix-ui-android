package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.scatter.BubbleSizes
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * İki değere göre dizilmiş noktalar: biri grafik boyunca, öteki yukarı doğru. İki şeyin birlikte nasıl gittiğini
 * gösterir: sıcaklık arttıkça satış artıyor mu, fiyatı yüksek olanın puanı da yüksek mi. Her noktaya üçüncü bir
 * değerle bir büyüklük verilirse bir balon grafiği olur.
 *
 * Grafiğe serileri verilir; her `ScatterSeries` kendi satırlarını taşır: satırın boyuna yeri (`x`), yukarı yeri (`y`)
 * ve, balonlar için, büyüklüğü (`size`). İki eksen de değer eksenidir: her biri değerlerinin altındaki yuvarlak bir
 * sayıdan üstündekine gider ve aradaki yuvarlak değerleri işaretler.
 *
 * - **Balonlar.** `size` verilen serinin noktaları balondur. Bir balonun alanı, büyüklüğünün grafikteki en büyük
 *   büyüklüğe oranı kadardır: iki katı değer iki katı alan. En küçük ve en büyük balonun ölçüsü grafik stilindedir
 *   (`bubbleMinSize`, `bubbleMaxSize`). Balonlu grafik, eksenlerinin uçlarında en büyük balona yer bırakır.
 * - **Noktanın adı.** `label`, bir noktanın ne diye anıldığını söyler: bir ülke, bir ürün. Tooltip'in başlığı ve
 *   ekran okuyucunun söylediği odur.
 * - **Eksenler.** `xAxis` ve `yAxis`, eksenli grafiğin `ChartAxis`'idir: başlık, biçim, uçlar, kılavuz çizgileri.
 *   Başlıklar tooltip'te değerlerin adı olur. `sizes` (`BubbleSizes`) büyüklüğün adını (`title`), yazımını (`format`)
 *   ve en büyük balonun karşıladığı değeri (`max`) söyler.
 * - **İşaretler.** `marks` ile bir değerde çizgi ya da iki değer arasında bant çizilir; burada bir işaretin `x`'i
 *   grafik boyunca uzanan eksenin bir değeridir.
 * - **Gösterilen nokta.** Parmakla dokunulan ya da bir farenin altındaki ya da yakınındaki nokta gösterilir:
 *   çevresinde bir halka, içinden geçen iki çizgi ve değerlerini yazan tooltip. Üst üste duran noktalardan en küçüğü
 *   gösterilir.
 * - **Klavye.** Takılı bir klavyede grafik Tab için tek duraktır: sağ ve sol oklar serinin noktaları arasında grafik
 *   boyunca gider, yukarı ve aşağı oklar önceki ve sonraki seriye geçer, Home ve End serinin ilk ve son noktasına
 *   gider, Escape bırakır, Enter ve boşluk gösterilen noktaya basar.
 * - **Durum ve basmak.** Gösterilen nokta `ChartState`'te, `x`'i satırın serisindeki yeri ve `series`'i serinin
 *   anahtarı olan bir seçim olarak durur. `onSelect` basılan noktayı aynı yerle verir.
 * - **Ekran okuyucu.** Grafik `description`'ını, ardından seri seri her noktayı adı ve değerleriyle söyler. İki
 *   yüzden çok noktası olan grafik yalnızca açıklamasıyla anlatılır.
 * - **Yön.** Sağdan sola okunan dilde boyuna değerler sağdan başlar, yukarı değerler sağa yazılır.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Yakınlaşma.** `zoom` ile iki değere birden yakından bakılır: iki parmak, Ctrl ile fare tekerleği, artı ve eksi
 *   tuşları ve düğmeler yakınlaşır; sürükleme görüneni her yöne taşır.
 * - **Otomasyon.** `ScatterChart_<tagKey>`; çizim alanı `.Plot`, noktalar `.Point_<seri>_<sıra>`, lejant kayıtları
 *   `.Legend_<seri>`, tooltip `.Tooltip`.
 */
@DemoPage(
    DemoComponent.ScatterChart,
    api = [
        "PantrixScatterChart",
        "ScatterSeries",
        "BubbleSizes",
        "ChartAxis",
        "ChartReferenceLine",
        "ChartReferenceBand",
        "ChartStyle"
    ]
)
internal object ScatterChartDemo

/**
 * Bir kafenin elli günü: günün sıcaklığı ve o gün satılan soğuk içecek. Hafta içi ve hafta sonu ayrı seriler;
 * noktalar sıcaklıkla birlikte yukarı gidiyor, hafta sonları daha da yukarıda.
 *
 * Bir noktaya dokun: tooltip günün iki değerini eksenlerin başlıklarıyla yazar. Lejanttaki bir kayda basmak o seriyi
 * grafikten çıkarır.
 */
@DemoExample(DemoComponent.ScatterChart, "İki değer, iki grup", uses = ["cafeDays", "CafeDay"])
@Composable
internal fun ScatterChartPlain() {
    PantrixScatterChart(
        series = listOf(
            ScatterSeries("weekdays", "Hafta içi", cafeDays(weekend = false), x = { it.heat }, y = { it.sold }),
            ScatterSeries("weekend", "Hafta sonu", cafeDays(weekend = true), x = { it.heat }, y = { it.sold })
        ),
        xAxis = ChartAxis(title = "Sıcaklık (°C)"),
        yAxis = ChartAxis(title = "Soğuk içecek"),
        description = "Sıcaklığa göre satılan soğuk içecek",
        tagKey = "plain"
    )
}

/**
 * Bir mağazanın ürünleri: fiyatı, puanı ve, balonun büyüklüğü olarak, ay içinde satılan adet. Her nokta ürünün
 * adıyla anılıyor (`label`); `sizes` büyüklüğün ne olduğunu söylüyor.
 *
 * Alan değere göre büyür: iki katı satan ürünün balonu iki katı alan kaplar, iki katı genişlik değil. Üst üste gelen
 * balonların altındaki görünsün diye balonlar yarı saydam çizilir.
 */
@DemoExample(DemoComponent.ScatterChart, "Balonlar", uses = ["shopProducts", "ShopProduct"])
@Composable
internal fun ScatterChartBubbles() {
    val strings = PantrixTheme.strings
    PantrixScatterChart(
        series = listOf(
            ScatterSeries(
                key = "products",
                name = "Ürünler",
                data = shopProducts(),
                x = { it.price },
                y = { it.rating },
                size = { it.sold },
                label = { it.name }
            )
        ),
        xAxis = ChartAxis(title = "Fiyat", format = { "${strings.decimal(it)} ₺" }),
        yAxis = ChartAxis(title = "Puan", min = 3.0, max = 5.0),
        sizes = BubbleSizes(title = "Satış", format = { "${strings.decimal(it)} adet" }),
        description = "Ürünlerin fiyatı, puanı ve satışı",
        tagKey = "bubbles"
    )
}

/**
 * Noktaları okumaya yardım eden işaretler: ortalama sıcaklıkta bir çizgi, günün hedefinde bir çizgi ve en sıcak
 * günlerin üstünde bir bant. Bir işaretin `x`'i burada bir yer adı değil, grafik boyunca uzanan eksenin bir
 * değeridir.
 */
@DemoExample(DemoComponent.ScatterChart, "Çizgiler ve bantlar", uses = ["cafeDays", "CafeDay"])
@Composable
internal fun ScatterChartMarks() {
    PantrixScatterChart(
        series = listOf(
            ScatterSeries("days", "Günler", cafeDays(weekend = false), x = { it.heat }, y = { it.sold })
        ),
        xAxis = ChartAxis(title = "Sıcaklık (°C)"),
        yAxis = ChartAxis(title = "Soğuk içecek"),
        marks = listOf(
            ChartReferenceBand(x1 = 28, label = "Sıcak günler"),
            ChartReferenceLine(y = 150, label = "Hedef"),
            ChartReferenceLine(x = 21, label = "Ortalama")
        ),
        description = "Sıcaklığa göre satılan soğuk içecek, hedefle birlikte",
        tagKey = "marks"
    )
}

/**
 * Seriler yalnızca renkle değil biçimle de ayrılır: her seri kendi işaretiyle çizilir (`marker`). Renkleri ayırt
 * edemeyen biri için de, siyah beyaz bir çıktıda da okunur.
 */
@DemoExample(DemoComponent.ScatterChart, "Biçimle ayırmak", uses = ["cafeDays", "CafeDay"])
@Composable
internal fun ScatterChartMarkers() {
    val days = cafeDays(weekend = false)
    PantrixScatterChart(
        series = listOf(
            ScatterSeries("cold", "Soğuk içecek", days, x = { it.heat }, y = { it.sold }),
            ScatterSeries("hot", "Sıcak içecek", days, x = { it.heat }, y = { it.hot }, marker = ChartMarker.Square),
            ScatterSeries("food", "Yiyecek", days, x = { it.heat }, y = { it.food }, marker = ChartMarker.Triangle)
        ),
        xAxis = ChartAxis(title = "Sıcaklık (°C)"),
        yAxis = ChartAxis(title = "Satış"),
        description = "Sıcaklığa göre üç ürün grubunun satışı",
        tagKey = "markers"
    )
}

/**
 * `onSelect`, basılan noktayı verir: `x`'i satırın serisindeki yeridir, `label`'ı noktanın adı. Bir balona bas ya
 * da klavyeyle bir balona gidip Enter'a bas, kartın altındaki satır basılan ürünü yazar.
 */
@DemoExample(DemoComponent.ScatterChart, "Bir noktaya basmak", uses = ["shopProducts", "ShopProduct"])
@Composable
internal fun ScatterChartPressed() {
    val report = LocalExampleEvents.current
    val products = shopProducts()
    PantrixScatterChart(
        series = listOf(
            ScatterSeries(
                key = "products",
                name = "Ürünler",
                data = products,
                x = { it.price },
                y = { it.rating },
                size = { it.sold },
                label = { it.name }
            )
        ),
        xAxis = ChartAxis(title = "Fiyat"),
        yAxis = ChartAxis(title = "Puan", min = 3.0, max = 5.0),
        sizes = BubbleSizes(title = "Satış"),
        onSelect = { point -> report("${point.label}: ${products[point.x as Int].sold} adet") },
        description = "Ürünlerin fiyatı, puanı ve satışı",
        tagKey = "pressed"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada eksenler, noktalar ve altında lejant durur; gösterilen nokta ve tooltip'i dosyada yoktur.
 */
@DemoExample(DemoComponent.ScatterChart, "Dışa aktarma", uses = ["cafeDays", "CafeDay"])
@Composable
internal fun ScatterChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixScatterChart(
        series = listOf(
            ScatterSeries("weekdays", "Hafta içi", cafeDays(weekend = false), x = { it.heat }, y = { it.sold }),
            ScatterSeries("weekend", "Hafta sonu", cafeDays(weekend = true), x = { it.heat }, y = { it.sold })
        ),
        xAxis = ChartAxis(title = "Sıcaklık (°C)"),
        yAxis = ChartAxis(title = "Soğuk içecek"),
        description = "Sıcaklığa göre satılan soğuk içecek",
        export = ChartExport(fileName = "soguk-icecek") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/**
 * `zoom = ChartZoom()` iki değere birden yakından bakmayı sağlar: iki parmak ve Ctrl ile fare tekerleği aralarındaki
 * noktaya, takılı bir klavyede artı ve eksi gösterilen noktaya, düğmeler ortaya yakınlaşır. Sürükleme görüneni her
 * yöne taşır; oklarla gidilen nokta görünüre gelir.
 *
 * İki eksen görünen değerler için yeniden işaretlenir, çizim alanının kenarlarının dışı kesilir. Yataydaki kısım
 * `state.window`, dikeydeki `state.valueWindow`'dur.
 */
@DemoExample(DemoComponent.ScatterChart, "Yakınlaşma", uses = ["cafeDays", "CafeDay"])
@Composable
internal fun ScatterChartZoomed() {
    PantrixScatterChart(
        series = listOf(
            ScatterSeries("weekdays", "Hafta içi", cafeDays(weekend = false), x = { it.heat }, y = { it.sold }),
            ScatterSeries("weekend", "Hafta sonu", cafeDays(weekend = true), x = { it.heat }, y = { it.sold })
        ),
        xAxis = ChartAxis(title = "Sıcaklık (°C)"),
        yAxis = ChartAxis(title = "Soğuk içecek"),
        description = "Sıcaklığa göre satılan soğuk içecek",
        zoom = ChartZoom(),
        tagKey = "zoomed"
    )
}

/** Bir kafenin bir günü: sıcaklık ve o gün satılanlar. */
internal class CafeDay(
    val heat: Double,
    val sold: Int,
    val hot: Int,
    val food: Int
)

/**
 * Elli günün hafta içi ya da hafta sonu günleri. Sayılar bir kuraldan çıkar, rastgele değildir: örnek her açılışta
 * aynı görünür.
 */
internal fun cafeDays(weekend: Boolean): List<CafeDay> = List(50) { it }
    .filter { (it % 7 >= 5) == weekend }
    .map { day ->
        val heat = 12.0 + (day * 7 % 19) + (day % 4) * 0.5
        val wobble = (day * 37 % 29) - 14
        val busy = if (weekend) 45 else 0
        CafeDay(
            heat = heat,
            sold = (heat * 6.5 - 40 + wobble + busy).toInt().coerceAtLeast(4),
            hot = (190 - heat * 4.5 + wobble).toInt().coerceAtLeast(4),
            food = 85 + wobble + busy / 3
        )
    }

/** Bir ürün: adı, fiyatı, beş üzerinden puanı ve ay içinde satılan adet. */
internal class ShopProduct(
    val name: String,
    val price: Double,
    val rating: Double,
    val sold: Int
)

/** Bir mağazanın on iki ürünü. */
internal fun shopProducts(): List<ShopProduct> = listOf(
    ShopProduct("Kulaklık", 1450.0, 4.6, 820),
    ShopProduct("Klavye", 980.0, 4.3, 540),
    ShopProduct("Fare", 420.0, 4.4, 1260),
    ShopProduct("Monitör", 5200.0, 4.7, 310),
    ShopProduct("Web kamerası", 760.0, 3.9, 280),
    ShopProduct("Hoparlör", 1890.0, 4.1, 190),
    ShopProduct("Mikrofon", 2350.0, 4.5, 150),
    ShopProduct("Şarj aleti", 310.0, 4.0, 1640),
    ShopProduct("Kablo", 120.0, 3.6, 2100),
    ShopProduct("Tablet kalemi", 1150.0, 4.2, 95),
    ShopProduct("Laptop standı", 640.0, 4.8, 470),
    ShopProduct("Harici disk", 2780.0, 4.4, 360)
)
