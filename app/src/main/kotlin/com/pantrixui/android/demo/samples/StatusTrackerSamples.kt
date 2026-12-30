package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.statustracker.PantrixStatusTracker
import com.pantrixui.android.components.chart.statustracker.StatusBlock
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir dizi adım, bir sıra blok olarak: her blok, o adımda olanın renginde. Bir hizmetin ayakta olduğu günler, geçen
 * derlemeler: kötü olanların nerede olduğu bir bakışta görülür, hangileri olduğu dokunulunca okunur.
 *
 * Her `StatusBlock` bir ad ve bir renktir. Bloklar satırın başından yan yana dizilir ve her biri genişlikten eşit
 * pay alır. Rengi verilmeyen blok grafiğin kılavuz renginde çizilir: hakkında bir şey bilinmeyen adım.
 *
 * - **Gösterilen blok.** Dokunulan bloğun ya da bir farenin altındakinin adı, renginin yanında, sıranın altına yazılır;
 *   ötekiler soluk çizilir. Gösterilen bloğa yeniden dokunmak onu bırakır.
 * - **Alttaki satır.** `caption` kapatılırsa ad yazılmaz. Satırın yeri, bir blok gösterilse de gösterilmese de
 *   tutulur: sıra yerinden oynamaz.
 * - **Yarısı dolu.** `StatusBlock`'un `fraction`'ı bloğun ne kadarının kendi renginde olduğudur, altından yukarı;
 *   kalanı kılavuz rengindedir. Ne kadar olduğunu adı da söyler: ekran okuyucu yalnızca onu duyar.
 * - **İşaretli aralık.** `highlighted` verilen aralığın bloklarının altına bir çizgi çizer: ekranda gösterilen günler
 *   gibi. Gösterilen bloktan bağımsızdır; ekran okuyucu o blokların seçili olduğunu söyler.
 * - **Klavye.** Takılı bir klavyede sıra Tab için tek duraktır: oklar bloktan bloğa gider ve uçlarda durur, Home ve End
 *   ilk ve son bloğa gider, Escape bırakır, Enter ve boşluk gösterilen bloğa basar.
 * - **Basmak.** `onSelect`, basılan bloğun sıfırdan sayılan yerini verir.
 * - **Durum.** Gösterilen blok `ChartState`'te, `x`'i bloğun yeri olan bir seçim olarak durur.
 * - **Ekran okuyucu.** Sıra `description`'ını, ardından her bloğu adıyla söyler. İki yüzden çok bloğu olan sıra
 *   yalnızca açıklamasıyla anlatılır.
 * - **Yön.** Sağdan sola okunan dilde ilk blok sağda durur ve oklar gösterdikleri yöne gider.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `StatusTracker_<tagKey>`; sıra `.Blocks`, bloklar `.Block_<sıra>`, alttaki satır `.Caption`.
 */
@DemoPage(DemoComponent.StatusTracker, api = ["PantrixStatusTracker", "StatusBlock", "ChartState"])
internal object StatusTrackerDemo

/**
 * Bir hizmetin son otuz günü: yeşil günlerde ayakta, sarı günlerde yavaş, kırmızı günde kesik; gri günün kaydı yok.
 *
 * Bir bloğa dokun: günün adı sıranın altına yazılır ve öteki günler solar. Klavyede oklar günden güne gider.
 */
@DemoExample(DemoComponent.StatusTracker, "Bir hizmetin günleri", uses = ["uptimeDays"])
@Composable
internal fun StatusTrackerPlain() {
    PantrixStatusTracker(
        blocks = uptimeDays(),
        description = "Son otuz günün durumu",
        tagKey = "plain"
    )
}

/**
 * `onSelect`, basılan bloğun yerini verir: bir güne bas ya da klavyeyle bir güne gidip Enter'a bas, kartın altındaki
 * satır basılanı yazar. Burada alttaki ad satırı kapalı (`caption = false`).
 */
@DemoExample(DemoComponent.StatusTracker, "Bir bloğa basmak", uses = ["uptimeDays"])
@Composable
internal fun StatusTrackerPressed() {
    val report = LocalExampleEvents.current
    val days = uptimeDays()
    PantrixStatusTracker(
        blocks = days,
        caption = false,
        description = "Son otuz günün durumu",
        onSelect = { report(days[it].name) },
        tagKey = "pressed"
    )
}

/**
 * Gelecek iki haftanın doluluğu: her blok, o gün ne kadar doluysa o kadar yeşildir (`fraction`), boş günler kılavuz
 * renginde. Alttaki çizgi gösterilen haftadır (`highlighted`): düğmelerle haftayı değiştir, çizgi onunla gider.
 */
@DemoExample(DemoComponent.StatusTracker, "Yarısı dolu günler ve gösterilen hafta")
@Composable
internal fun StatusTrackerPartlyFull() {
    var week by remember { mutableIntStateOf(0) }
    val full = PantrixTheme.colors.success.color
    val taken = listOf(24, 24, 18, 24, 12, 6, 0, 24, 12, 12, 4, 0, 0, 0)
    PantrixStatusTracker(
        blocks = taken.mapIndexed { day, places ->
            StatusBlock("${day + 1}. gün: 24 yerden $places dolu", full, fraction = places / 24f)
        },
        description = "Gelecek iki haftanın doluluğu",
        highlighted = week * 7..week * 7 + 6,
        tagKey = "partly_full"
    )
    PantrixSegmentButton(
        options = listOf(SegmentOption(0, "Bu hafta"), SegmentOption(1, "Gelecek hafta")),
        selected = week,
        onSelect = { week = it },
        tagKey = "week"
    )
}

/**
 * Bir sıranın kendi ölçüleri: bloklar daha yüksek (`trackerHeight`), araları daha açık (`barGap`) ve köşeleri keskin
 * (`barRadius`). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.StatusTracker, "Kendi ölçülerin", uses = ["uptimeDays"])
@Composable
internal fun StatusTrackerOwnLook() {
    PantrixStatusTracker(
        blocks = uptimeDays().take(14),
        description = "Son iki haftanın durumu",
        style = ChartStyle(trackerHeight = 48.dp, barGap = 6.dp, barRadius = 0.dp),
        tagKey = "own_look"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada blokların satırı durur; altındaki, gösterilen bloğun adını yazan satır dosyada yoktur.
 */
@DemoExample(DemoComponent.StatusTracker, "Dışa aktarma", uses = ["uptimeDays"])
@Composable
internal fun StatusTrackerExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixStatusTracker(
        blocks = uptimeDays(),
        description = "Son otuz günün durumu",
        export = ChartExport(fileName = "son-otuz-gun") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/**
 * Otuz günün durumu: çoğu sorunsuz, iki gün yavaş, bir gün kesik, bir günün kaydı yok. Renkler temanın başarı, uyarı
 * ve tehlike renkleridir; kaydı olmayan gün rengini söylemez.
 */
@Composable
private fun uptimeDays(): List<StatusBlock> {
    val colors = PantrixTheme.colors
    return List(30) { index ->
        val day = "${index + 1}. gün"
        when (index) {
            7, 21 -> StatusBlock("$day: Yavaş", colors.warning.color)
            13 -> StatusBlock("$day: Kesinti", colors.danger.color)
            26 -> StatusBlock("$day: Kayıt yok")
            else -> StatusBlock("$day: Sorunsuz", colors.success.color)
        }
    }
}
