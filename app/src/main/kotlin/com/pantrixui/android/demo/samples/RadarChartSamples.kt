package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.radar.PantrixRadarChart
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.platform.ExportedFile

/**
 * Bir şeyin birkaç ölçüsü, bir ortanın çevresindeki kollara dizilir ve bir ağ olarak birleştirilir: biçimi bir
 * bakışta okunur, iki şey biçimleriyle ayrılır. İki kişinin becerileri, bir ürün ile rakibi, bu yıl ile geçen yıl.
 *
 * Grafiğe serileri verilir; her `RadarSeries` kendi satırlarını taşır: satırın durduğu kol (`x`) ve oradaki değeri
 * (`y`). Kollar, serilerin adlandırdığı sırayla, saat on ikiden başlayıp saat yönünde dizilir. Bütün kollar tek bir
 * değer ekseniyle okunur: ortadan dışarı, sıfırdan değerlerin üstündeki yuvarlak bir sayıya.
 *
 * - **Ağ.** Her seri bir ağdır: çizgisi, renginin bir payıyla dolgusu (`filled`; payı `fillAlpha`, verilmezse beşte
 *   bir) ve her değerinde bir işaret (`marker`). Çizgi kesikli ya da noktalı olabilir (`dash`): bir hedefi
 *   ölçülenden ayırmak için. Bütün dolgular bütün çizgilerin altında durur.
 * - **Halkalar.** `grid`, değer halkalarının koldan kola düz mü (ağ gibi) yoksa yuvarlak mı çizileceğini söyler.
 * - **Eksenler.** `xAxis` kollardır: adları yazılsın mı (`labels`), nasıl yazılsın (`label`), kollar çizilsin mi
 *   (`line`). `yAxis` değer eksenidir: uçları, işaretlenen değer sayısı, yazımı, değerler yazılsın mı (`labels`)
 *   ve halkalar çizilsin mi (`grid`). Değer ekseni, başka söylenmedikçe sıfırdan başlar.
 * - **Gösterilen kol.** Dokunulan kol ya da bir fareyle en yakınına gelinen kol gösterilir: kol belirginleşir,
 *   üstündeki değerler büyür ve tooltip serilerin oradaki değerlerini yazar. `ChartTooltip(shared = false)` ile tooltip
 *   yalnızca dokunulan yere en yakın serinin değerini yazar.
 * - **Klavye.** Takılı bir klavyede grafik Tab için tek duraktır: oklar koldan kola grafiğin çevresinde döner, sondan
 *   sonra başa gelir; Home ve End ilk ve son kola gider, Escape bırakır, Enter ve boşluk gösterilen değere basar.
 * - **Ekran okuyucu.** Grafik `description`'ını, ardından her kolu serilerin oradaki değerleriyle söyler.
 * - **Yön.** Grafik sağdan sola okunan dilde de aynı yöne döner.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `RadarChart_<tagKey>`; çizim alanı `.Plot`, kollar `.Point_<sıra>`, lejant kayıtları
 *   `.Legend_<seri>`, tooltip `.Tooltip`.
 */
@DemoPage(
    DemoComponent.RadarChart,
    api = ["PantrixRadarChart", "RadarSeries", "RadialGrid", "ChartAxis", "ChartTooltip"]
)
internal object RadarChartDemo

/**
 * İki kişinin altı becerideki puanı, on üzerinden. İki ağın biçimi kimin nerede güçlü olduğunu gösterir.
 *
 * Bir kolun yakınına dokun: tooltip iki kişinin o becerideki puanını yazar. Lejanttaki bir kayda basmak o kişiyi
 * grafikten çıkarır.
 */
@DemoExample(DemoComponent.RadarChart, "İki ağ", uses = ["teamSkills", "TeamSkill"])
@Composable
internal fun RadarChartPlain() {
    val skills = teamSkills()
    PantrixRadarChart(
        series = listOf(
            RadarSeries("ada", "Ada", skills, x = { it.name }, y = { it.ada }),
            RadarSeries("lin", "Lin", skills, x = { it.name }, y = { it.lin })
        ),
        yAxis = ChartAxis(max = 10.0),
        description = "Ada ve Lin'in becerileri",
        tagKey = "plain"
    )
}

/**
 * Ölçülen ile hedef: ölçülen dolu bir ağ, hedef kesikli bir çizgi (`filled = false`, `dash`), işaretsiz. Halkalar
 * burada yuvarlak (`RadialGrid.Circle`).
 */
@DemoExample(DemoComponent.RadarChart, "Hedefe karşı", uses = ["teamSkills", "TeamSkill"])
@Composable
internal fun RadarChartTarget() {
    val skills = teamSkills()
    PantrixRadarChart(
        series = listOf(
            RadarSeries("now", "Şimdi", skills, x = { it.name }, y = { it.ada }),
            RadarSeries(
                key = "target",
                name = "Hedef",
                data = skills,
                x = { it.name },
                y = { it.target },
                filled = false,
                marker = ChartMarker.None,
                dash = ChartDash.Dashed
            )
        ),
        yAxis = ChartAxis(max = 10.0),
        grid = RadialGrid.Circle,
        description = "Ada'nın becerileri, hedefle birlikte",
        tagKey = "target"
    )
}

/**
 * `ChartTooltip(shared = false)` ile tooltip kolun bütün serilerini değil, dokunulan yere en yakın olanı yazar.
 * Klavyede yukarı ve aşağı oklar aynı koldaki serilerden birinden ötekine geçer.
 */
@DemoExample(DemoComponent.RadarChart, "Serileri ayrı göstermek", uses = ["teamSkills", "TeamSkill"])
@Composable
internal fun RadarChartApart() {
    val skills = teamSkills()
    PantrixRadarChart(
        series = listOf(
            RadarSeries("ada", "Ada", skills, x = { it.name }, y = { it.ada }),
            RadarSeries("lin", "Lin", skills, x = { it.name }, y = { it.lin }, marker = ChartMarker.Square)
        ),
        yAxis = ChartAxis(max = 10.0),
        tooltip = ChartTooltip(shared = false),
        description = "Ada ve Lin'in becerileri",
        tagKey = "apart"
    )
}

/**
 * Ada'nın ağı daha koyu doldurulmuş (`fillAlpha = 0.5f`), Lin'inki daha açık (`0.08f`): biri öne çıkar, öteki
 * arkada kalır. Lin'in çizgisi yine Ada'nın dolgusunun üstünde.
 */
@DemoExample(DemoComponent.RadarChart, "Dolgunun koyuluğu", uses = ["teamSkills", "TeamSkill"])
@Composable
internal fun RadarChartFills() {
    val skills = teamSkills()
    PantrixRadarChart(
        series = listOf(
            RadarSeries("ada", "Ada", skills, x = { it.name }, y = { it.ada }, fillAlpha = 0.5f),
            RadarSeries("lin", "Lin", skills, x = { it.name }, y = { it.lin }, fillAlpha = 0.08f)
        ),
        yAxis = ChartAxis(max = 10.0),
        description = "Ada ve Lin'in becerileri",
        tagKey = "fills"
    )
}

/**
 * `onSelect`, basılan değeri verir: bir kola bas ya da klavyeyle bir kola gidip Enter'a bas, kartın altındaki satır
 * basılanı yazar.
 */
@DemoExample(DemoComponent.RadarChart, "Bir değere basmak", uses = ["teamSkills", "TeamSkill"])
@Composable
internal fun RadarChartPressed() {
    val report = LocalExampleEvents.current
    val skills = teamSkills()
    PantrixRadarChart(
        series = listOf(RadarSeries("ada", "Ada", skills, x = { it.name }, y = { it.ada })),
        yAxis = ChartAxis(max = 10.0),
        onSelect = { point -> report("${point.label}: ${point.text}") },
        description = "Ada'nın becerileri",
        tagKey = "pressed"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada halkalar, adlar ve iki ağ durur; lejant altlarındadır.
 */
@DemoExample(DemoComponent.RadarChart, "Dışa aktarma", uses = ["teamSkills", "TeamSkill"])
@Composable
internal fun RadarChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    val skills = teamSkills()
    PantrixRadarChart(
        series = listOf(
            RadarSeries("ada", "Ada", skills, x = { it.name }, y = { it.ada }),
            RadarSeries("lin", "Lin", skills, x = { it.name }, y = { it.lin })
        ),
        yAxis = ChartAxis(max = 10.0),
        description = "Ada ve Lin'in becerileri",
        export = ChartExport(fileName = "beceriler") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** Bir beceri: adı, iki kişinin on üzerinden puanı ve hedef. */
internal class TeamSkill(
    val name: String,
    val ada: Int,
    val lin: Int,
    val target: Int
)

/** Altı beceri. */
internal fun teamSkills(): List<TeamSkill> = listOf(
    TeamSkill("Tasarım", ada = 8, lin = 5, target = 7),
    TeamSkill("Kod", ada = 6, lin = 9, target = 8),
    TeamSkill("Test", ada = 5, lin = 7, target = 7),
    TeamSkill("Yazı", ada = 9, lin = 4, target = 6),
    TeamSkill("Sunum", ada = 7, lin = 6, target = 8),
    TeamSkill("Planlama", ada = 4, lin = 8, target = 7)
)
