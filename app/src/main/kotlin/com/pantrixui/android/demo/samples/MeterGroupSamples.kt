package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendAlignment
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.metergroup.MeterItem
import com.pantrixui.android.components.chart.metergroup.PantrixMeterGroup
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixPalette

/**
 * Bir bütünün birkaç miktarı, tek bir çubukta yan yana: bir depolamanın neyle dolduğu, bir bütçenin nereye gittiği.
 * Parçalar birbirine ve kalana göre okunur.
 *
 * Çubuk `max` kadar uzundur. Her `MeterItem` çubuktan değeri kadar yer alır; parçalar satırın başından sırayla
 * dizilir ve her biri, kendi rengini söylemedikçe, temanın sıradaki grafik rengiyle çizilir. Hiçbir parçanın almadığı
 * yer çubuğun izini gösterir.
 *
 * - **Değerler.** Bir parçanın değeri `max` ile aynı birimdendir. Değeri olmayan ya da sıfırı aşmayan parça çubukta
 *   yer almaz, lejantta adı durur. Parçaların toplamı `max`'i aşarsa fazlası çubuğun ucunda kesilir.
 * - **Lejant.** Her parçanın adını, ardından değerini, renginin yanında yazar. Çubuğun üstünde ya da altında durur:
 *   başta duran lejant üstte, sonda duran altta sayılır. Kayıtları burada anahtar değildir: çubuk kendisine verileni
 *   gösterir.
 * - **Yazım.** `format` bir değerin lejantta nasıl yazılacağını söyler; verilmezse temanın diliyle sayı olarak yazılır.
 * - **Ekran okuyucu.** Çubuk `description`'ıyla bir resimdir; parçaları lejantın kayıtları söyler. Lejantı olmayan
 *   çubuk parçalarını kendisi söyler.
 * - **Yön.** Sağdan sola okunan dilde ilk parça sağda durur.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `MeterGroup_<tagKey>`; çubuk `.Bar`, lejantın kayıtları `.Legend_<parçanın anahtarı>`.
 */
@DemoPage(DemoComponent.MeterGroup, api = ["PantrixMeterGroup", "MeterItem", "ChartLegend", "ChartStyle"])
internal object MeterGroupDemo

/**
 * En yalın hâli: altmış dört gigabaytlık bir depolamayı dolduran dört şey. Çubuğun dolmayan ucu boş kalan yeri
 * gösterir; lejant her parçayı değeriyle yazar.
 */
@DemoExample(DemoComponent.MeterGroup, "Bir bütünü dolduranlar", uses = ["METER_STORAGE"])
@Composable
internal fun MeterGroupPlain() {
    PantrixMeterGroup(
        items = METER_STORAGE,
        max = 64,
        format = { "${it.toInt()} GB" },
        description = "Depolama",
        tagKey = "plain"
    )
}

/**
 * Lejant çubuğun üstünde ve satırın başında (`ChartLegend(position = Top, alignment = Start)`). Değerler bütünün
 * payı olarak, temanın diliyle yazılıyor.
 */
@DemoExample(DemoComponent.MeterGroup, "Lejant üstte", uses = ["METER_BUDGET"])
@Composable
internal fun MeterGroupLegendAbove() {
    val strings = PantrixTheme.strings
    PantrixMeterGroup(
        items = METER_BUDGET,
        format = { strings.percent(it / 100) },
        legend = ChartLegend(position = ChartLegendPosition.Top, alignment = ChartLegendAlignment.Start),
        description = "Bütçenin dağılımı",
        tagKey = "legend_above"
    )
}

/**
 * Lejantsız bir çubuk (`legend = null`): bir satırın içinde, yanındaki yazı neyi gösterdiğini zaten söylerken. Ekran
 * okuyucu parçaları çubuğun kendisinden duyar.
 */
@DemoExample(DemoComponent.MeterGroup, "Yalnızca çubuk", uses = ["METER_STORAGE"])
@Composable
internal fun MeterGroupBarOnly() {
    PantrixMeterGroup(
        items = METER_STORAGE,
        max = 64,
        format = { "${it.toInt()} GB" },
        legend = null,
        description = "Depolama",
        tagKey = "bar_only"
    )
}

/**
 * Bir çubuğun kendi görünüşü: her parça kendi rengini söylüyor, çubuk daha kalın (`meterHeight`), uçları köşeli
 * (`barRadius`) ve parçaların arası kapalı (`sliceGap`). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.MeterGroup, "Kendi renklerin ve ölçülerin")
@Composable
internal fun MeterGroupOwnLook() {
    val violet = PantrixPalette.Violet
    PantrixMeterGroup(
        items = listOf(
            MeterItem("done", "Biten", 18, color = violet.shade700),
            MeterItem("doing", "Süren", 9, color = violet.shade500),
            MeterItem("waiting", "Bekleyen", 13, color = violet.shade300)
        ),
        max = 40,
        description = "İşlerin durumu",
        style = ChartStyle(meterHeight = 16.dp, barRadius = 0.dp, sliceGap = 0.dp),
        tagKey = "own_look"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada çubuk ve altında lejant durur: her parçanın adı ve değeri.
 */
@DemoExample(DemoComponent.MeterGroup, "Dışa aktarma", uses = ["METER_STORAGE"])
@Composable
internal fun MeterGroupExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixMeterGroup(
        items = METER_STORAGE,
        max = 64,
        format = { "${it.toInt()} GB" },
        description = "Depolama",
        export = ChartExport(fileName = "depolama") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** Bir depolamayı dolduranlar, gigabayt olarak. */
private val METER_STORAGE = listOf(
    MeterItem("apps", "Uygulamalar", 16),
    MeterItem("photos", "Fotoğraflar", 24),
    MeterItem("messages", "Mesajlar", 8),
    MeterItem("system", "Sistem", 10)
)

/** Bir bütçenin payları, yüzde olarak: toplamı yüz. */
private val METER_BUDGET = listOf(
    MeterItem("rent", "Kira", 40),
    MeterItem("food", "Mutfak", 25),
    MeterItem("transport", "Ulaşım", 15),
    MeterItem("savings", "Birikim", 20)
)
