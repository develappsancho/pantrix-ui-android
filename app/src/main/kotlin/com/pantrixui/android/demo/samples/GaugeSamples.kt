package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.gauge.GaugeSegment
import com.pantrixui.android.components.chart.gauge.PantrixGauge
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir ölçekte tek bir değer: bir yayın ne kadarını doldurduğuyla okunur. Bir hız, bir yük, bir kotanın kullanılan
 * payı: en azına ve en çoğuna göre okunan bir ölçüm.
 *
 * Ölçek, turun dörtte üçü boyunca saat yönünde döner: sol altta `min`, sağ altta `max`; ikisi de uçların altına
 * yazılır. Değer, yayı ölçeğin başından kendisine kadar doldurur ve göstergenin ortasına yazılır.
 *
 * - **Ölçek.** `min` ve `max` ölçeğin uçlarıdır. Ucu aşan değer o uçta durur ve olduğu gibi yazılır. Değeri
 *   olmayan gösterge (`null`) yalnızca ölçeğini gösterir.
 * - **Aralıklar.** `segments`, ölçeğin parçalarına bir renk ve bir ad verir: iyi olan aralık, fazla olan aralık.
 *   Her `GaugeSegment` nerede bittiğini söyler (`upTo`); ilki ölçeğin başından başlar, ötekiler bir öncekinin
 *   bittiği yerden. Yay, değerin ulaştığı aralığın rengiyle dolar; aralıkların kendisi soluk renkleriyle altında
 *   durur.
 * - **İbre.** `needle` ile ortadan değere bir ibre uzanır ve değer ibrenin altına yazılır. Hem ibresi hem aralıkları
 *   olan göstergede aralıklar tam renkleriyle çizilir ve yay dolmaz: ibre onlara göre okunur.
 * - **Yazım.** `format` değerin ve ölçeğin iki ucunun nasıl yazılacağını söyler; verilmezse temanın diliyle sayı
 *   olarak yazılırlar. `center` değerin yazısının yerine kendi içeriğini koyar.
 * - **Ekran okuyucu.** Gösterge tek bir şeydir: `description`'ı, ardından yazıldığı gibi değer ve, adı varsa,
 *   içinde olduğu aralığın adı.
 * - **Boyut ve hareket.** Gösterge verilen yer kadar geniş, grafik stilinin söylediği kadar yüksektir; yay bu yere
 *   sığan en büyük yaydır. Değer değişince yay ve ibre yeni değere gider; sistem azaltılmış hareket istiyorsa
 *   gitmez, orada olur.
 * - **Yön.** Ölçek sağdan sola okunan dilde de aynı yöne döner.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `Gauge_<tagKey>`.
 */
@DemoPage(DemoComponent.Gauge, api = ["PantrixGauge", "GaugeSegment", "ChartStyle", "ChartColors"])
internal object GaugeDemo

/**
 * En yalın hâli: bir değer ve ölçeğin sonu. Elli gigabaytlık bir depolamanın otuz ikisi dolu; `format` değeri ve
 * ölçeğin iki ucunu birimiyle yazar.
 */
@DemoExample(DemoComponent.Gauge, "Bir ölçekte bir değer")
@Composable
internal fun GaugePlain() {
    PantrixGauge(
        value = 32,
        max = 50,
        format = { "${it.toInt()} GB" },
        description = "Kullanılan depolama",
        tagKey = "plain"
    )
}

/**
 * Ölçeğin üç aralığı var: altmışa kadar olağan, seksen beşe kadar yüksek, ondan sonra kritik. Yay, değerin ulaştığı
 * aralığın rengiyle dolar; aralıklar soluk renkleriyle altında görünür.
 *
 * Bir değer seç: yay oraya gider ve rengi ulaştığı aralığa göre değişir. Ekran okuyucu değerden sonra aralığın adını
 * da söyler: "%72, Yüksek". Değeri `format` temanın diliyle yazıyor (`PantrixTheme.strings.percent`).
 *
 * Aralıklar burada renklerini kendileri söylüyor: temanın başarı, uyarı ve tehlike renkleri. Rengi verilmeyen aralık
 * temanın sıradaki grafik rengini alır; o renkler bir anlam taşımaz.
 */
@DemoExample(DemoComponent.Gauge, "Aralıklar", uses = ["loadRanges", "loadReadings"])
@Composable
internal fun GaugeSegments() {
    var load by remember { mutableIntStateOf(72) }
    val strings = PantrixTheme.strings
    PantrixSegmentButton(
        options = loadReadings(),
        selected = load,
        onSelect = { load = it },
        fullWidth = false,
        tagKey = "gauge_load"
    )
    PantrixGauge(
        value = load,
        segments = loadRanges(),
        format = { strings.percent(it / 100) },
        description = "İşlemci yükü",
        tagKey = "segments"
    )
}

/**
 * İbreli gösterge: ortadan değere bir ibre uzanır, değer ibrenin altına yazılır. Aralıklar tam renkleriyle çizilir ve
 * yay dolmaz: ibre onlara göre okunur.
 */
@DemoExample(DemoComponent.Gauge, "İbre", uses = ["loadRanges", "loadReadings"])
@Composable
internal fun GaugeNeedle() {
    var load by remember { mutableIntStateOf(40) }
    val strings = PantrixTheme.strings
    PantrixSegmentButton(
        options = loadReadings(),
        selected = load,
        onSelect = { load = it },
        fullWidth = false,
        tagKey = "gauge_needle_load"
    )
    PantrixGauge(
        value = load,
        segments = loadRanges(),
        needle = true,
        format = { strings.percent(it / 100) },
        description = "İşlemci yükü",
        tagKey = "needle"
    )
}

/**
 * Aralıksız, ibreli bir gösterge: yay değere kadar dolar ve ibre de değeri gösterir. Ölçek sıfırdan başlamak zorunda
 * değildir: bu termometre eksi yirmiden kırka gider.
 */
@DemoExample(DemoComponent.Gauge, "Sıfırdan başlamayan ölçek")
@Composable
internal fun GaugeBelowZero() {
    val strings = PantrixTheme.strings
    PantrixGauge(
        value = 7.5,
        min = -20,
        max = 40,
        needle = true,
        format = { "${strings.decimal(it, fractionDigits = 1)}°" },
        description = "Dış sıcaklık",
        tagKey = "below_zero"
    )
}

/**
 * `center`, değerin yazısının yerine kendi içeriğini koyar: burada değerin altında birimi. İçerik, yayın ortasında
 * bıraktığı yere sığar.
 *
 * Ekran okuyucu değeri göstergenin kendisinden duyar (`description` ve `format`); ortadaki yazılar gözün içindir.
 */
@DemoExample(DemoComponent.Gauge, "Ortada kendi içeriğin")
@Composable
internal fun GaugeOwnCenter() {
    PantrixGauge(
        value = 86,
        max = 120,
        format = { "${it.toInt()} km/sa" },
        center = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PantrixText(text = "86", style = PantrixTheme.typography.headline)
                PantrixText(text = "km/sa", color = PantrixTheme.colors.textSecondary)
            }
        },
        description = "Hız",
        tagKey = "own_center"
    )
}

/**
 * Bir göstergenin kendi ölçüleri: yay daha ince (`gaugeWidth`) ve gösterge daha alçak (`height`). Aralıkların arası
 * kapalı (`sliceGap`). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.Gauge, "Kendi ölçülerin", uses = ["loadRanges"])
@Composable
internal fun GaugeOwnLook() {
    val strings = PantrixTheme.strings
    PantrixGauge(
        value = 54,
        segments = loadRanges(),
        format = { strings.percent(it / 100) },
        description = "İşlemci yükü",
        style = ChartStyle(gaugeWidth = 8.dp, height = 160.dp, sliceGap = 0.dp),
        tagKey = "own_look"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Ortadaki değer dosyada da yazılıdır; ortaya `center` ile konan bir içerik ise dosyaya çıkmaz.
 */
@DemoExample(DemoComponent.Gauge, "Dışa aktarma")
@Composable
internal fun GaugeExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixGauge(
        value = 32,
        max = 50,
        format = { "${it.toInt()} GB" },
        description = "Kullanılan depolama",
        export = ChartExport(fileName = "depolama") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** Yükün üç aralığı: olağan, yüksek, kritik; temanın başarı, uyarı ve tehlike renkleriyle. */
@Composable
private fun loadRanges(): List<GaugeSegment> {
    val colors = PantrixTheme.colors
    return listOf(
        GaugeSegment(upTo = 60, color = colors.success.color, name = "Olağan"),
        GaugeSegment(upTo = 85, color = colors.warning.color, name = "Yüksek"),
        GaugeSegment(upTo = 100, color = colors.danger.color, name = "Kritik")
    )
}

/** Örneklerin seçtirdiği üç yük: her aralıktan biri, temanın diliyle yazılı. */
@Composable
private fun loadReadings(): List<SegmentOption<Int>> {
    val strings = PantrixTheme.strings
    return listOf(40 to "low", 72 to "high", 93 to "critical").map { (load, key) ->
        SegmentOption(value = load, label = strings.percent(load / 100.0), tagKey = key)
    }
}
