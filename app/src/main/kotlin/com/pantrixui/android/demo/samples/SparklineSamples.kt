package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.sparkline.PantrixSparkline
import com.pantrixui.android.components.chart.sparkline.SparklineKind
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir sayının gidişi, bir sözcüğün yerinde: ait olduğu sayının yanında durur. Ekseni, lejantı ve gösterilecek bir
 * yeri yoktur: sayının ne yöne gittiğini gösterir, gerisini bir grafik gösterir.
 *
 * - **Değerler.** Değerler satırın başından sonuna eşit adımlarla dizilir. Çizgi ve alan, değerlerin en azı ile en
 *   çoğu arasında çizilir: gidiş, sahip olduğu yüksekliği doldurur. Çubuklar sıfırdan çizilir.
 * - **Uçlar.** `min` yüksekliğin dibindeki, `max` tepesindeki değerdir: birkaç gidiş aynı ölçekte okunur. Uçların
 *   dışında kalan değer kutunun kenarında kesilir. Verilmeyen uç değerlerden ve referans çizgisinden gelir.
 * - **Eğri.** `curve` çizginin ve alanın bir değerden ötekine nasıl gittiğini söyler (`ChartCurve`): düz, değerlerin
 *   dışına taşmadan yuvarlak ya da basamaklı. Çubukların eğrisi yoktur.
 * - **Son değer.** `markLast = true` son değeri işaretler: çizgide ve alanda bir nokta, çubuklarda son çubuk tam
 *   renkte, ötekiler daha soluk. Son değer, sayı olan son değerdir.
 * - **Referans çizgisi.** `reference` değerlerin arkasına, grafiklerin yazı renginde kesikli bir çizgi çizer: bir
 *   hedef ya da gidişin başladığı yer.
 * - **Stil.** `style` temanın ölçülerinin üstüne konur: çizginin kalınlığı (`lineWidth`), çubukların arası
 *   (`barGap`), son değerin noktası (`markerSize`), referans çizgisinin kalınlığı (`markLineWidth`).
 * - **Tür.** `SparklineKind.Line` bir çizgi, `Area` altı soluk dolu bir çizgi, `Bar` her değer için bir çubuktur.
 * - **Eksik değer.** `null` olan ya da sayı olmayan değer çizgide bir boşluk, çubuklarda boş bir yerdir.
 * - **Boyut ve renk.** Modifier başka söylemedikçe 96dp genişliğinde ve 32dp yüksekliğindedir; `color` ile, verilmezse
 *   temanın ilk grafik rengiyle çizilir.
 * - **Ekran okuyucu.** `contentDescription` verilirse o adla bir resimdir; verilmezse hiç okunmaz: aynı şeyi söyleyen
 *   bir sayının yanındaki gidiş için uygun olan budur.
 * - **Yön.** Sağdan sola okunan dilde ilk değer sağda durur.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `Sparkline_<tagKey>`.
 */
@DemoPage(DemoComponent.Sparkline, api = ["PantrixSparkline", "SparklineKind"])
internal object SparklineDemo

/**
 * En yalın hâli: bir sayının yanında, o sayının son on iki haftadaki gidişi. Sayı ve adı yanında yazdığı için
 * gidişin ekran okuyucuya ayrıca söyleyeceği bir şey yok (`contentDescription = null`).
 */
@DemoExample(DemoComponent.Sparkline, "Bir sayının yanında", uses = ["SPARK_VISITS"])
@Composable
internal fun SparklinePlain() {
    val strings = PantrixTheme.strings
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            PantrixText(text = "Ziyaret", color = PantrixTheme.colors.textSecondary)
            PantrixText(text = strings.decimal(SPARK_VISITS.last()), style = PantrixTheme.typography.title)
        }
        PantrixSparkline(values = SPARK_VISITS, tagKey = "plain")
    }
}

/** Aynı değerler üç türde: çizgi, altı dolu çizgi ve çubuklar. Çubuklar sıfırdan başlar; çizgi en az değerden. */
@DemoExample(DemoComponent.Sparkline, "Çizgi, alan, çubuk", uses = ["SPARK_VISITS"])
@Composable
internal fun SparklineKinds() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixSparkline(values = SPARK_VISITS, contentDescription = "Ziyaretler, çizgi", tagKey = "line")
        PantrixSparkline(
            values = SPARK_VISITS,
            kind = SparklineKind.Area,
            contentDescription = "Ziyaretler, alan",
            tagKey = "area"
        )
        PantrixSparkline(
            values = SPARK_VISITS,
            kind = SparklineKind.Bar,
            contentDescription = "Ziyaretler, çubuk",
            tagKey = "bar"
        )
    }
}

/**
 * Ölçüm gelmeyen haftalar (`null`) çizgide bir boşluktur; öncesi ve sonrası olmayan tek değer bir noktadır. Sıfırın
 * altına inen değerlerin çubukları sıfırdan aşağı iner.
 */
@DemoExample(DemoComponent.Sparkline, "Eksik değerler ve sıfırın altı", uses = ["SPARK_GAPS", "SPARK_BALANCE"])
@Composable
internal fun SparklineGapsAndBelowZero() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixSparkline(values = SPARK_GAPS, contentDescription = "Eksik haftalarıyla ölçüm", tagKey = "gaps")
        PantrixSparkline(
            values = SPARK_BALANCE,
            kind = SparklineKind.Bar,
            contentDescription = "Aylık kâr ve zarar",
            tagKey = "balance"
        )
    }
}

/**
 * Boyutu modifier verir, rengi `color`: yükselen bir gidiş başarı renginde, düşen bir gidiş tehlike renginde, daha
 * geniş bir yerde.
 */
@DemoExample(DemoComponent.Sparkline, "Kendi boyutun ve rengin", uses = ["SPARK_VISITS"])
@Composable
internal fun SparklineOwnLook() {
    val colors = PantrixTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixSparkline(
            values = SPARK_VISITS,
            modifier = Modifier.size(160.dp, 48.dp),
            kind = SparklineKind.Area,
            color = colors.success.color,
            contentDescription = "Yükselen ziyaretler",
            tagKey = "up"
        )
        PantrixSparkline(
            values = SPARK_VISITS.reversed(),
            modifier = Modifier.size(160.dp, 48.dp),
            kind = SparklineKind.Area,
            color = colors.danger.color,
            contentDescription = "Düşen ziyaretler",
            tagKey = "down"
        )
    }
}

/**
 * `curve` çizginin bir değerden ötekine nasıl gittiğini söyler: `Smooth` değerlerin dışına taşmadan yuvarlar,
 * `StepAfter` her değeri bir sonrakine kadar tutar. `markLast = true` son değeri bir noktayla işaretler; çubuklarda
 * son çubuk tam renkte, ötekiler daha soluk çizilir. `reference` arkaya kesikli bir çizgi çizer: burada sıcaklıkta
 * 20 derece, siparişte günlük hedef.
 */
@DemoExample(DemoComponent.Sparkline, "Eğri, son değer ve hedef", uses = ["SPARK_TEMPERATURE", "SPARK_ORDERS"])
@Composable
internal fun SparklineCurveAndTarget() {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixSparkline(
            values = SPARK_TEMPERATURE,
            contentDescription = "Bugünün sıcaklığı",
            curve = ChartCurve.Smooth,
            markLast = true,
            reference = 20,
            tagKey = "smooth"
        )
        PantrixSparkline(
            values = SPARK_TEMPERATURE,
            contentDescription = "Bugünün sıcaklığı, basamaklı",
            curve = ChartCurve.StepAfter,
            markLast = true,
            tagKey = "steps"
        )
        PantrixSparkline(
            values = SPARK_ORDERS,
            kind = SparklineKind.Bar,
            contentDescription = "Bu haftanın siparişleri",
            markLast = true,
            reference = 40,
            tagKey = "orders"
        )
    }
}

/**
 * `min` ve `max` yüksekliğin uçlarını verir: iki sunucunun işlemci kullanımı aynı ölçekte, sıfırdan yüze. Biri az
 * çalışıyor, öteki dolu; uçlar verilmeseydi her çizgi kendi değerleriyle eşiğin arasına yayılır, ikisi yan yana
 * karşılaştırılamazdı. Kesikli çizgi ikisinde de yüzde seksendeki uyarı eşiği (`reference`). `style` çizgiyi
 * kalınlaştırır, son değerin noktasını büyütür.
 */
@DemoExample(DemoComponent.Sparkline, "Ortak ölçek ve kendi stili", uses = ["SPARK_QUIET", "SPARK_BUSY"])
@Composable
internal fun SparklineSharedScale() {
    val style = ChartStyle(lineWidth = 3.dp, markerSize = 10.dp)
    val servers = listOf(Triple("Sunucu A", SPARK_QUIET, "quiet"), Triple("Sunucu B", SPARK_BUSY, "busy"))
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        servers.forEach { (name, load, key) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixText(text = name, modifier = Modifier.width(80.dp))
                PantrixSparkline(
                    values = load,
                    modifier = Modifier.size(160.dp, 40.dp),
                    contentDescription = "$name, işlemci kullanımı",
                    style = style,
                    markLast = true,
                    reference = 80,
                    min = 0,
                    max = 100,
                    tagKey = key
                )
                PantrixText(text = PantrixTheme.strings.percent(load.last() / 100.0))
            }
        }
    }
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Küçük bir çizgi de dışa aktarılır: düğme çizginin üstünde durur, dosya yalnızca çizgidir.
 */
@DemoExample(DemoComponent.Sparkline, "Dışa aktarma", uses = ["SPARK_VISITS"])
@Composable
internal fun SparklineExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixSparkline(
        values = SPARK_VISITS,
        contentDescription = "Son on iki haftanın ziyareti",
        export = ChartExport(fileName = "ziyaret") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** On iki haftanın ziyaretleri: dalgalanarak yükselen bir sayı. */
private val SPARK_VISITS = listOf(8200, 8650, 8400, 9100, 9800, 9300, 10400, 10100, 11200, 11800, 11500, 12480)

/** Bir günün sıcaklığı, iki saatte bir: sabah serin, öğleden sonra yirmi derecenin üstünde. */
private val SPARK_TEMPERATURE = listOf(12.5, 11.8, 13.2, 16.4, 19.8, 22.6, 24.1, 23.4, 21.0, 18.2, 16.9, 15.7)

/** Bu haftanın günlük siparişleri: günlük hedef kırk. */
private val SPARK_ORDERS = listOf(32, 45, 38, 51, 29, 47, 43)

/** Az çalışan bir sunucunun işlemci kullanımı, yüzde. */
private val SPARK_QUIET = listOf(12, 18, 15, 22, 19, 14, 25, 21, 17, 23)

/** Dolu çalışan bir sunucunun işlemci kullanımı, yüzde. */
private val SPARK_BUSY = listOf(71, 78, 84, 80, 92, 88, 95, 99, 90, 86)

/** Üç haftası eksik bir ölçüm: ortada bir boşluk, sonda tek başına kalan bir değer. */
private val SPARK_GAPS = listOf(12, 15, 14, null, null, 18, 21, 19, null, 24)

/** Sekiz ayın kârı: iki ay zarar. */
private val SPARK_BALANCE = listOf(64, 31, -12, -38, 22, 47, 58, 87)
