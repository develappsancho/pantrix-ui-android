package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Bir planın görevlerini gösteren grafik: her görev bir satırda, başladığı andan bittiği ana uzanan bir çubuk. Neyin
 * ne zaman yürüdüğünü, nelerin üst üste geldiğini ve her görevin ne kadarının bittiğini gösterir.
 *
 * - **Görevler.** Grafik görevlerini (`GanttTask`) satırlarının sırasıyla alır; her görevin bir anahtarı, bir adı,
 *   başladığı ve bittiği an vardır. Anlar `kotlin.time.Instant`'tır: tarih kütüphanesi gerekmez.
 * - **Zaman.** Zaman, ilk görevin başından son görevin sonuna, grafik boyunca uzanır. Ekseni yuvarlak anlara
 *   işaretlenir (gün, hafta, ay), yeri olduğu kadarına, ve her işarette satırların içinden bir çizgi geçer. Anlar
 *   cihazın saatiyle okunur ve temanın diliyle yazılır; `time` (`ChartTime`) başka söylemedikçe.
 * - **İlerleme.** `progress` veren görevin çubuğunun o kadarı tam renkte, gerisi soluk çizilir.
 * - **Kilometre taşı.** Başladığı anda biten görev bir andır ve bir baklava olarak çizilir.
 * - **Bugün.** `today` verilirse ve grafiğin zamanının içindeyse, o anda çubukların üstünden bir çizgi geçer ve
 *   satırların üstündeki kendi satırına "Bugün" yazılır. Grafiğin kendi saati yoktur: okunduğu anı çağıran verir.
 * - **Gruplar.** `group` veren görevler grubun kendi satırının altında toplanır: grubun çubuğu ilk görevinin
 *   başından son görevinin sonuna uzanır, uçları aşağı sivrilir; görevlerin adları grubunkinden biraz içeride
 *   durur. Grubun adı görevlerin tooltip'inde başlık olur ve ekran okuyucu da onu söyler.
 * - **Satırlar.** Aynı `row`'u veren görevler bir satırı paylaşır, zamanda yan yana, ve satır o adla anılır: bir
 *   kişinin işleri kendi satırında. Zamanları çakışan görevler satırın içinde alt alta durur ve satır her biri için
 *   bir satır boyu uzar. Parmak ya da imleç satırın içinde üstünde durduğu göreve gider; görevler satırı aralarındaki
 *   yarı yoldan paylaşır.
 * - **Döngü.** Birbirinin ardından gelen görevler bir halka kuramaz: kendisinin ardından gelen bir görevin ardından
 *   gelen görev reddedilir.
 * - **Bağımlılıklar.** `after`, görevin ardından geldiği görevlerin anahtarlarıdır: her birinin bittiği yerden bu
 *   görevin başladığı yere dik açıyla dönen bir ok çizilir; görev erken başlıyorsa ok alttan ya da üstten dolanır.
 *   Grafikte olmayan bir anahtar ya da görevin kendisi reddedilir.
 * - **Hafta sonları.** `weekends = true` cumartesileri ve pazarları grafiğin saatine göre soluk boyar; bir gün iki
 *   pikselden darsa boyamaz.
 * - **Adlar.** Görev adları satırların başında bir kolonda durur, grafiğin beşte ikisinden geniş olmayan; sığmayan
 *   ad üç noktayla kısaltılır. `names = false` kolonu kaldırır.
 * - **Gösterilen görev.** Parmağın ya da imlecin satırında durduğu görevin çubuğu halkalanır ve tooltip adını,
 *   başladığı ve bittiği anı, bittiyse ne kadarının bittiğini yazar. Klavyede yukarı ve aşağı oklar görevden
 *   göreve geçer.
 * - **Boyut.** Yükseklik verilmezse grafik satırlarının gerektirdiği kadar yüksektir: grup başlıkları da içinde,
 *   satır başına otuz iki dp; "Bugün" yazılıyorsa üstüne bir satır daha.
 * - **Ekran okuyucu.** Önce grafiğin açıklaması, bugün çizgisi varsa "Bugün" ve günü, sonra görevlerin sırasıyla
 *   her görev: grubu ve satırı varsa onlar, adı, başı, sonu ve ilerlemesi.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Yakınlaşma.** `zoom` ile zamanın bir kısmı grafiğin genişliğinde gösterilir: iki parmak, Ctrl basılıyken
 *   tekerlek, artı ve eksi tuşları ve düğmeler yakınlaşır; sürükleme ve düğmeler zamanda ilerletir.
 * - **Otomasyon.** Grafik `Gantt_<tagKey>`, bir görev `Gantt_<tagKey>.Task_<numara>` olarak etiketlenir. Bir
 *   göreve basış, görevin anahtarıyla bir `select` olayı olarak bildirilir.
 */
@DemoPage(DemoComponent.GanttChart, api = ["PantrixGanttChart", "GanttTask", "ChartTime"])
internal object GanttChartDemo

/**
 * Bir sürümün planı: dört görev ve iki kilometre taşı. Biten görevler tam renkte, sürenlerin bitmiş kısmı tam renkte
 * ve kalanı soluk. Dikey çizgi bugünü gösterir (`today`): solunda kalan geçmiştir.
 *
 * Bir satıra dokun ya da imleci üstüne getir: çubuk halkalanır ve tooltip görevin başını, sonunu ve ilerlemesini
 * yazar. Günler UTC'nin günleri olduğu için grafik de UTC'ye göre okunuyor (`ChartTime`'ın `offset`'i).
 */
@DemoExample(DemoComponent.GanttChart, "Bir sürümün planı", uses = ["RELEASE_PLAN", "dayAt"])
@Composable
internal fun GanttChartPlain() {
    PantrixGanttChart(
        tasks = RELEASE_PLAN,
        time = ChartTime(offset = { Duration.ZERO }),
        today = dayAt("04-14"),
        description = "Bahar sürümünün planı: araştırmadan yayına",
        tagKey = "plain"
    )
}

/**
 * Her görev kendi rengini taşıyabilir (`GanttTask`'ın `color` alanı): burada tasarım işleri bir renkte, yazılım
 * işleri öbüründe, kilometre taşları üçüncüsünde. Anahtarı çevir: adların kolonu kalkar (`names = false`) ve çubuklar
 * bütün genişliği alır; adlar tooltip'te ve ekran okuyucuda kalır.
 */
@DemoExample(DemoComponent.GanttChart, "Kendi renklerin ve adsız satırlar", uses = ["RELEASE_PLAN"])
@Composable
internal fun GanttChartOwnColors() {
    var named by remember { mutableStateOf(true) }
    val theme = PantrixTheme.colors
    val design = setOf("research", "design")
    PantrixSwitchButton(
        checked = named,
        onCheckedChange = { named = it },
        label = "Görev adları",
        tagKey = "gantt_names"
    )
    PantrixGanttChart(
        tasks = RELEASE_PLAN.map { task ->
            val color = when {
                task.start == task.end -> theme.warning.color
                task.key in design -> theme.info.color
                else -> theme.success.color
            }
            GanttTask(task.key, task.name, task.start, task.end, task.progress, color)
        },
        time = ChartTime(offset = { Duration.ZERO }),
        names = named,
        description = "Bahar sürümünün planı, ekiplerin renkleriyle",
        tagKey = "own_colors"
    )
}

/**
 * Bir günün saatleri: bir yayın gününün adımları. Anlar aynı günün içinde olduğu için eksen saatlere işaretlenir ve
 * tooltip başı ve sonu saatiyle yazar. Dar bir ekranda ikinci görevin adı kolonuna sığmaz ve üç noktayla kısalır;
 * tooltip adı tam yazar.
 */
@DemoExample(DemoComponent.GanttChart, "Bir günün saatleri", uses = ["RELEASE_DAY", "hourAt"])
@Composable
internal fun GanttChartHours() {
    PantrixGanttChart(
        tasks = RELEASE_DAY,
        time = ChartTime(offset = { Duration.ZERO }),
        today = hourAt("11:20"),
        description = "Yayın gününün adımları, saat saat",
        tagKey = "hours"
    )
}

/**
 * Bir basış görevi alır: anahtarı `series`'inde, adı `name`'inde, kaç gün sürdüğü `value`'sunda, grafiğin yazdığı
 * metin `text`'indedir. Bir satıra bas: alttaki satır basılanı yazar.
 */
@DemoExample(DemoComponent.GanttChart, "Bir göreve basmak", uses = ["RELEASE_PLAN"])
@Composable
internal fun GanttChartPress() {
    var pressed by remember { mutableStateOf<String?>(null) }
    val strings = PantrixTheme.strings
    PantrixGanttChart(
        tasks = RELEASE_PLAN,
        time = ChartTime(offset = { Duration.ZERO }),
        onSelect = { pressed = "${it.name}: ${strings.decimal(it.value)} gün" },
        description = "Bahar sürümünün planı",
        tagKey = "press"
    )
    PantrixText(text = pressed ?: "Bir göreve bas")
}

/**
 * Görevler ekiplerinin gruplarında (`group`): her grubun kendi satırı ve görevlerini baştan sona özetleyen çubuğu
 * var. Oklar hangi görevin hangisinin ardından geldiğini gösterir (`after`): Geliştirme, Tasarım bitince başlar.
 * Test, Geliştirme bitmeden başladığı için onun oku alttan dolanıyor.
 */
@DemoExample(DemoComponent.GanttChart, "Gruplar ve bağımlılıklar", uses = ["GROUPED_PLAN", "dayAt"])
@Composable
internal fun GanttChartGroups() {
    PantrixGanttChart(
        tasks = GROUPED_PLAN,
        time = ChartTime(offset = { Duration.ZERO }),
        today = dayAt("04-14"),
        description = "Bahar sürümünün planı, ekiplere göre",
        tagKey = "groups"
    )
}

/**
 * Kişilerin satırları (`row`): her kişinin görevleri kendi satırında, yan yana. Ada'nın acil düzeltmesi profille
 * aynı günlere düştüğü için satırında onun altında durur. Hafta sonları soluk (`weekends`). Parmağını bir satırda
 * gezdir: üstünde durduğun görev gösterilir.
 */
@DemoExample(DemoComponent.GanttChart, "Kişilerin satırları ve hafta sonları", uses = ["SPRINT", "dayAt"])
@Composable
internal fun GanttChartRows() {
    PantrixGanttChart(
        tasks = SPRINT,
        time = ChartTime(offset = { Duration.ZERO }),
        description = "İki haftalık sprintte kim ne yapıyor",
        weekends = true,
        tagKey = "rows"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada satırlar, çubuklar, zamanın işaretleri ve bugünün çizgisi ile adı durur.
 */
@DemoExample(DemoComponent.GanttChart, "Dışa aktarma", uses = ["RELEASE_PLAN", "dayAt"])
@Composable
internal fun GanttChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixGanttChart(
        tasks = RELEASE_PLAN,
        time = ChartTime(offset = { Duration.ZERO }),
        today = dayAt("04-14"),
        description = "Bahar sürümünün planı: araştırmadan yayına",
        export = ChartExport(fileName = "bahar-surumu") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/**
 * `zoom = ChartZoom()` zamana yakından bakmayı sağlar: iki parmak, Ctrl basılıyken tekerlek, grafikteyken artı ve
 * eksi, ve grafiğin üstündeki düğmeler zamanın bir kısmını grafiğin genişliğinde gösterir. Sürükleme ve düğmeler
 * zamanda ilerletir; oklarla gidilen görev görünüre gelir.
 *
 * Görünen kısmın dışı zamanın iki ucunda kesilir, adlar yerinde kalır. Kısım durumdadır (`state.window`): bu grafik
 * planın ilk yarısını göstererek açılır, sıfır tuşu ya da son düğme hepsini yeniden gösterir.
 */
@DemoExample(DemoComponent.GanttChart, "Zamanda yakınlaşma", uses = ["RELEASE_PLAN", "dayAt"])
@Composable
internal fun GanttChartZoomed() {
    val state = rememberChartState()
    // Grafik planın ilk yarısını göstererek açılır.
    LaunchedEffect(state) { state.zoomTo(start = 0f, end = 0.5f) }
    PantrixGanttChart(
        tasks = RELEASE_PLAN,
        time = ChartTime(offset = { Duration.ZERO }),
        today = dayAt("04-14"),
        state = state,
        description = "Bahar sürümünün planı: araştırmadan yayına",
        zoom = ChartZoom(),
        tagKey = "zoomed"
    )
}

/** 2026'nın, UTC'ye göre [day] gününün ("ay-gün") gece yarısı. */
private fun dayAt(day: String): Instant = Instant.parse("2026-${day}T00:00:00Z")

/** 4 Mayıs 2026'nın, UTC'ye göre [time] saatindeki anı. */
private fun hourAt(time: String): Instant = Instant.parse("2026-05-04T$time:00Z")

/** Bahar sürümünün planı: dört görev ve iki kilometre taşı. */
private val RELEASE_PLAN = listOf(
    GanttTask("research", "Araştırma", start = dayAt("03-02"), end = dayAt("03-14"), progress = 1f),
    GanttTask("design", "Tasarım", start = dayAt("03-09"), end = dayAt("03-28"), progress = 1f),
    GanttTask("build", "Geliştirme", start = dayAt("03-23"), end = dayAt("04-25"), progress = 0.55f),
    GanttTask("test", "Test", start = dayAt("04-13"), end = dayAt("05-02"), progress = 0.1f),
    GanttTask("candidate", "Sürüm adayı", start = dayAt("04-27"), end = dayAt("04-27")),
    GanttTask("release", "Yayın", start = dayAt("05-04"), end = dayAt("05-04"))
)

/** Yayın gününün adımları. */
private val RELEASE_DAY = listOf(
    GanttTask("freeze", "Kod dondurma", start = hourAt("08:00"), end = hourAt("09:00"), progress = 1f),
    GanttTask(
        key = "checks",
        name = "Son denetimler, onaylar ve sürüm notları",
        start = hourAt("09:00"),
        end = hourAt("11:30"),
        progress = 0.9f
    ),
    GanttTask("rollout", "Kademeli yayın", start = hourAt("11:30"), end = hourAt("15:00")),
    GanttTask("watch", "İzleme", start = hourAt("11:30"), end = hourAt("18:00")),
    GanttTask("done", "Tamamlandı", start = hourAt("18:00"), end = hourAt("18:00"))
)

/** Bahar sürümünün planı, ekiplerin gruplarında ve hangi görevin hangisinin ardından geldiğiyle. */
private val GROUPED_PLAN = listOf(
    GanttTask("research", "Araştırma", dayAt("03-02"), dayAt("03-14"), progress = 1f, group = "Ürün"),
    GanttTask(
        key = "design",
        name = "Tasarım",
        start = dayAt("03-16"),
        end = dayAt("03-28"),
        progress = 1f,
        after = listOf("research"),
        group = "Ürün"
    ),
    GanttTask(
        key = "build",
        name = "Geliştirme",
        start = dayAt("03-30"),
        end = dayAt("04-25"),
        progress = 0.55f,
        after = listOf("design"),
        group = "Yazılım"
    ),
    GanttTask(
        key = "test",
        name = "Test",
        start = dayAt("04-13"),
        end = dayAt("05-02"),
        progress = 0.1f,
        after = listOf("build"),
        group = "Yazılım"
    ),
    GanttTask("release", "Yayın", dayAt("05-04"), dayAt("05-04"), after = listOf("test"))
)

/** İki haftalık bir sprint: üç kişinin işleri, kendi satırlarında. 2 Mart 2026 bir pazartesi. */
private val SPRINT = listOf(
    GanttTask("login", "Giriş ekranı", dayAt("03-02"), dayAt("03-05"), progress = 1f, row = "Ada"),
    GanttTask("profile", "Profil", dayAt("03-05"), dayAt("03-11"), progress = 0.5f, row = "Ada"),
    GanttTask("hotfix", "Acil düzeltme", dayAt("03-06"), dayAt("03-10"), progress = 0.3f, row = "Ada"),
    GanttTask("api", "API", dayAt("03-02"), dayAt("03-07"), progress = 1f, row = "Lin"),
    GanttTask("sync", "Eşitleme", dayAt("03-09"), dayAt("03-14"), after = listOf("api"), row = "Lin"),
    GanttTask("review", "Gözden geçirme", dayAt("03-11"), dayAt("03-14"), after = listOf("profile"), row = "Can"),
    GanttTask("demo", "Demo", dayAt("03-16"), dayAt("03-16"), after = listOf("review", "sync"), row = "Can")
)
