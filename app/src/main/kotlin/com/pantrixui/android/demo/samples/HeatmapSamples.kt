package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.chart.common.ChartColorBand
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.heatmap.PantrixHeatmap
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Hücrelerden bir ızgara: her hücre, değerinin ne kadar olduğunu söyleyen bir tonda. İki adı ve bir sayısı olan şeye
 * yakışır: haftanın günlerinin saatleri, birkaç yılın ayları, bir listenin ötekiyle karşılaştırılması. Neyin çok,
 * neyin az olduğu bir bakışta görülür; aynı sayıların tablosunu ise okumak gerekir.
 *
 * Grafiğe verisi ve bir veriyi okumanın üç yolu verilir: durduğu kolon (`x`), satırı (`y`) ve değeri (`value`).
 * Kolonlar ve satırlar verinin adlandırdıklarıdır, ilk adlandırıldıkları sırayla. Değeri olmayan veri hücre
 * doldurmaz; hiçbir verinin doldurmadığı hücre soluk çizilir.
 *
 * - **Ölçek.** `ChartColorScale` bir değerin tona nasıl çevrileceğini söyler: iki ucu (`min`, `max`; verilmezse
 *   değerlerin en küçüğü ve en büyüğü), kaç tonu olduğu (`steps`; sıfırsa her değerin kendi tonu) ve rengi (`color`).
 *   Tek renkte ton, rengin grafiğin durduğu zeminin üstündeki payıdır: açık temada da koyu temada da okunur. `low`
 *   verilirse ölçek en küçüğün rengi `low`'dan `color`'a gider; aradaki tonlar iki rengin Oklab'da karışımıdır, her
 *   adım bir öncekiyle aynı ölçüde değişir.
 * - **Bantlar.** `ChartColorScale(bands)` ölçeği adı ve rengi olan bantlara böler (`ChartColorBand`): bir değer,
 *   eriştiği son bandın rengini alır; açıklama her bandın adını renginin yanına yazar.
 * - **Gölgesiz sütun.** `plainColumns`'taki sütunların hücreleri gölgelenmez: zeminde durur, değeri yazılır ve
 *   ölçeğe katılmaz; bir elde tutma ızgarasında kohortun büyüklüğü gibi.
 * - **Hücredeki değer.** `labels` ile her hücreye değeri yazılır, tonunun üstünde daha iyi okunan siyah ya da
 *   beyazla; sığmadığı hücrede yazılmaz.
 * - **Ölçek çubuğu.** `legend`, ton ölçeğinin nerede duracağını söyler: uçlarında en küçük ve en büyük değer yazar.
 * - **Adlar.** `xAxis` kolonların, `yAxis` satırların adlarıdır: yazılsın mı (`labels`), nasıl yazılsın (`label`).
 *   Sığmayan ad bir kuralla atlanır.
 * - **Gösterilen hücre.** Dokunulan ya da imlecin altındaki hücre çerçevelenir ve tooltip kolonunu, satırını ve
 *   değerini yazar.
 * - **Klavye.** Grafik, Tab için tek duraktır: oklar hücreden hücreye gider, boş hücreleri atlar; Home ve End ilk ve
 *   son hücreye gider, Escape bırakır, Enter ve boşluk gösterilen hücreye basar.
 * - **Durum ve basmak.** Gösterilen hücre `ChartState`'te, `x`'i verinin listedeki yeri olan bir seçim olarak durur.
 *   `onSelect` basılan hücreyi verir: `label` kolonu, `name` satırı, `value` değeri.
 * - **Ekran okuyucu.** Grafik `description`'ını, ardından satır satır her hücreyi kolonu, satırı ve değeriyle
 *   söyler. İki yüzden çok hücresi olan grafik yalnızca açıklamasıyla anlatılır.
 * - **Yön.** Sağdan sola okunan dilde kolonlar sağdan başlar, satır adları sağa yazılır.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `Heatmap_<tagKey>`; hücreler `.Plot`, bir hücre `.Cell_<sıra>`, ölçek `.Legend`, tooltip
 *   `.Tooltip`.
 */
@DemoPage(
    DemoComponent.Heatmap,
    api = ["PantrixHeatmap", "ChartColorScale", "ChartColorBand", "ChartDataLabels", "ChartAxis", "ChartLegend"]
)
internal object HeatmapDemo

/**
 * Bir mağazanın bir haftalık ziyaretçisi, günlere ve günün dilimlerine göre. Koyu hücre kalabalık saattir.
 *
 * Bir hücreye dokun ya da imleci üstüne getir: tooltip o günün o saatindeki ziyaretçiyi yazar.
 */
@DemoExample(DemoComponent.Heatmap, "Haftanın saatleri", uses = ["weekVisits", "SlotVisits"])
@Composable
internal fun HeatmapPlain() {
    PantrixHeatmap(
        data = weekVisits(),
        x = { it.hours },
        y = { it.day },
        value = { it.visits },
        description = "Güne ve saate göre ziyaret",
        tagKey = "plain"
    )
}

/**
 * Sınav puanları, yüz üzerinden. Ölçeğin beş tonu var (`steps`): her yirmi puan bir ton. Değerler hücrelere yazılı
 * (`labels`) ve ölçek grafiğin yanında duruyor. Sınava girmeyenin hücresi boş.
 */
@DemoExample(DemoComponent.Heatmap, "Beş ton, değerler yazılı", uses = ["examScores", "ExamScore"])
@Composable
internal fun HeatmapSteps() {
    PantrixHeatmap(
        data = examScores(),
        x = { it.subject },
        y = { it.student },
        value = { it.score },
        scale = ChartColorScale(min = 0.0, max = 100.0, steps = 5),
        labels = ChartDataLabels(),
        legend = ChartLegend(position = ChartLegendPosition.End),
        description = "Öğrencilerin derslere göre puanları",
        tagKey = "steps"
    )
}

/**
 * İki renkli bir ölçek, sıcaklık gibi: en az ziyaret `low` renginde (uyarı renginin kabı), en çoğu `color` renginde
 * (tehlike rengi); aradaki tonlar iki rengin Oklab'da karışımı. Renkler temadan alındığı için ölçek açık temada da
 * koyu temada da okunur.
 */
@DemoExample(DemoComponent.Heatmap, "İki renkli ölçek", uses = ["weekVisits", "SlotVisits"])
@Composable
internal fun HeatmapTwoColours() {
    val colors = PantrixTheme.colors
    PantrixHeatmap(
        data = weekVisits(),
        x = { it.hours },
        y = { it.day },
        value = { it.visits },
        scale = ChartColorScale(low = colors.warning.container, color = colors.danger.color),
        labels = ChartDataLabels(),
        description = "Güne ve saate göre ziyaret",
        tagKey = "two_colours"
    )
}

/**
 * `onSelect`, basılan hücreyi verir: bir hücreye bas ya da klavyeyle bir hücreye gidip Enter'a bas, kartın altındaki
 * satır basılanı yazar. Ölçeğin kendi rengi var (`ChartColorScale.color`) ve ölçek çubuğu yok (`legend = null`).
 */
@DemoExample(DemoComponent.Heatmap, "Bir hücreye basmak", uses = ["weekVisits", "SlotVisits"])
@Composable
internal fun HeatmapPressed() {
    val report = LocalExampleEvents.current
    PantrixHeatmap(
        data = weekVisits(),
        x = { it.hours },
        y = { it.day },
        value = { it.visits },
        scale = ChartColorScale(color = PantrixTheme.colors.success.color),
        legend = null,
        onSelect = { cell -> report("${cell.name}, ${cell.label}: ${cell.text}") },
        description = "Güne ve saate göre ziyaret",
        tagKey = "pressed"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada hücreler ve kenarlardaki adlar durur; renk ölçeği, ekranda nerede durursa dursun, dosyada hücrelerin
 * altındadır.
 */
@DemoExample(DemoComponent.Heatmap, "Dışa aktarma", uses = ["weekVisits", "SlotVisits"])
@Composable
internal fun HeatmapExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixHeatmap(
        data = weekVisits(),
        x = { it.hours },
        y = { it.day },
        value = { it.visits },
        description = "Güne ve saate göre ziyaret",
        export = ChartExport(fileName = "haftanin-saatleri") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/**
 * Bir elde tutma ızgarası: her satır bir aylık kohort, ilk sütun kohortun büyüklüğü, sonrakiler haftalar sonra geri
 * dönenlerin payı. `ChartColorScale(bands)` payları üç banda böler, her bandın kendi rengi ve adı var: hedefte, izle,
 * aşım; açıklama bantları adlarıyla yazar. `plainColumns` büyüklük sütununu gölgelemez: hücreleri grafiğin zemininde
 * durur, sayıları yazılır ve ölçeğin en küçüğüne ve en büyüğüne katılmaz.
 */
@DemoExample(DemoComponent.Heatmap, "Eşik bantları ve gölgesiz sütun", uses = ["cohortRetention", "CohortWeek"])
@Composable
internal fun HeatmapBands() {
    val colors = PantrixTheme.colors
    val strings = PantrixTheme.strings
    PantrixHeatmap(
        data = cohortRetention(),
        x = { it.week },
        y = { it.cohort },
        value = { it.value },
        scale = ChartColorScale(
            bands = listOf(
                ChartColorBand(from = 0.0, color = colors.danger.container, name = "Aşım"),
                ChartColorBand(from = 0.3, color = colors.warning.container, name = "İzle"),
                ChartColorBand(from = 0.5, color = colors.success.container, name = "Hedefte")
            )
        ),
        labels = ChartDataLabels(format = { if (it > 1.0) strings.compact(it) else strings.percent(it) }),
        tooltip = ChartTooltip(format = { if (it > 1.0) strings.decimal(it) else strings.percent(it) }),
        description = "Aylık kohortların haftalar sonra geri dönen payı",
        plainColumns = setOf(COHORT_SIZE),
        tagKey = "bands"
    )
}

/** Bir kohortun bir hücresi: kohortun ayı, hafta (ya da büyüklük sütunu) ve değeri. */
internal class CohortWeek(
    val cohort: String,
    val week: String,
    val value: Double
)

/** Dört aylık kohort: büyüklükleri ve dört hafta boyunca geri dönenlerin payı. */
internal fun cohortRetention(): List<CohortWeek> = listOf(
    "Oca" to listOf(1840.0, 0.62, 0.48, 0.41, 0.36),
    "Şub" to listOf(2210.0, 0.58, 0.44, 0.33, 0.27),
    "Mar" to listOf(1975.0, 0.66, 0.52, 0.45, 0.39),
    "Nis" to listOf(2430.0, 0.51, 0.36, 0.28, 0.22)
).flatMap { (cohort, values) ->
    values.mapIndexed { week, value -> CohortWeek(cohort, if (week == 0) COHORT_SIZE else "H$week", value) }
}

/** Kohortun büyüklüğünün sütunu. */
private const val COHORT_SIZE = "Kişi"

/** Bir günün bir dilimi: gün, saat ve o saatteki ziyaret. */
internal class SlotVisits(
    val day: String,
    val hours: String,
    val visits: Int
)

/** Bir hafta: yedi gün, her günde altı dilim. */
internal fun weekVisits(): List<SlotVisits> {
    val days = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    val hours = listOf("09", "11", "13", "15", "17", "19")
    val visits = listOf(
        listOf(12, 18, 34, 22, 41, 30),
        listOf(10, 16, 31, 20, 38, 28),
        listOf(14, 21, 36, 25, 44, 33),
        listOf(11, 19, 35, 27, 47, 36),
        listOf(16, 24, 42, 31, 58, 52),
        listOf(28, 45, 61, 66, 72, 57),
        listOf(22, 39, 54, 60, 49, 26)
    )
    return days.flatMapIndexed { day, name -> hours.mapIndexed { slot, at -> SlotVisits(name, at, visits[day][slot]) } }
}

/** Bir öğrencinin bir dersteki puanı; sınava girmediyse puanı yoktur. */
internal class ExamScore(
    val student: String,
    val subject: String,
    val score: Int?
)

/** Dört öğrenci, beş ders. */
internal fun examScores(): List<ExamScore> {
    val subjects = listOf("Matematik", "Fizik", "Kimya", "Tarih", "Dil")
    val scores = mapOf(
        "Ada" to listOf(92, 85, 78, 64, 88),
        "Lin" to listOf(71, 58, null, 90, 95),
        "Can" to listOf(45, 62, 70, 81, 39),
        "Ece" to listOf(84, 97, 91, 55, 73)
    )
    return scores.flatMap { (student, row) ->
        subjects.mapIndexed { at, subject -> ExamScore(student, subject, row[at]) }
    }
}
