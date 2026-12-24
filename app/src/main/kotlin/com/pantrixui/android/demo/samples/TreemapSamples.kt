package com.pantrixui.android.demo.samples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Karolara bölünmüş bir kutu: her karo, değerinin bütüne oranı kadar büyük. Çok parçalı bir bütüne yakışır; pastanın
 * okunamayacak kadar çok dilimi olacağı yerde: bir diskin klasörleri, kalemleriyle bir bütçe, şirketleriyle bir
 * pazar. Büyük olan hemen görülür, küçük parçaların da yeri vardır.
 *
 * Grafiğe öğeleri verilir. Her `TreemapItem` bir karodur ya da kendi öğeleri karoları olan bir gruptur
 * (`children`). Bir grubun karoları bir blokta, grubun renginde, yer varsa grubun adı üstlerinde olarak birlikte
 * durur. Bloklar en büyüğünden başlayarak dizilir, her blokta karolar da öyle.
 *
 * - **Karodaki yazı.** `labels` ile her karoya adı ve altına değeri yazılır, renginin üstünde daha iyi okunan siyah
 *   ya da beyazla. Adına yer olmayan karoya ikisi de yazılmaz; tooltip ve ekran okuyucu ikisini de söyler.
 * - **Gruplar.** `children` veren öğe gruptur: değeri karolarının toplamıdır, kendisine verilen değer okunmaz.
 * - **Renk.** Verilen her öğe temanın grafik renklerinden sırasına düşeni alır; bir grubun karoları grubun
 *   rengindedir. `color` ile bir öğeye ya da bir karoya kendi rengi verilir.
 * - **Değere göre ton.** `scale` verilirse her karo, heatmap'in hücreleri gibi değerinin ölçekteki tonunda çizilir
 *   (`ChartColorScale`): büyük karo ölçeğin ucuna daha yakındır. Öğenin ve grubun rengi o zaman okunmaz; bloklar ve
 *   grupların adları kalır. Ölçek çubuğu `legend`'ın söylediği yerde durur.
 * - **Gösterilen karo.** Dokunulan ya da imlecin altındaki karo çerçevelenir ve tooltip grubunu, adını, değerini ve
 *   bütündeki payını yazar.
 * - **Klavye.** Grafik, Tab için tek duraktır: bir ok, gösterdiği yöndeki en yakın karoya gider; Home ve End en
 *   büyük ve son karoya gider, Escape bırakır, Enter ve boşluk gösterilen karoya basar.
 * - **Durum ve basmak.** Gösterilen karo `ChartState`'te, `x`'i öğenin anahtarı olan bir seçim olarak durur.
 *   `onSelect` basılan karoyu verir.
 * - **Ekran okuyucu.** Grafik `description`'ını, ardından en büyük bloktan başlayarak her karoyu grubu, adı, değeri
 *   ve payıyla söyler. İki yüzden çok karosu olan grafik yalnızca açıklamasıyla anlatılır.
 * - **Yön.** Sağdan sola okunan dilde en büyük karo sağda durur.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** `Treemap_<tagKey>`; karolar `.Plot`, bir karo `.Tile_<sıra>`, ölçek `.Legend`, tooltip `.Tooltip`.
 */
@DemoPage(
    DemoComponent.Treemap,
    api = [
        "PantrixTreemap",
        "TreemapItem",
        "ChartColorScale",
        "ChartDataLabels",
        "ChartLegend",
        "ChartTooltip",
        "ChartStyle"
    ]
)
internal object TreemapDemo

/**
 * Bir diski dolduranlar, gigabayt olarak. Her klasör bir karo: en büyüğü en başta.
 *
 * Bir karoya dokun ya da imleci üstüne getir: tooltip klasörün boyutunu ve diskteki payını yazar.
 */
@DemoExample(DemoComponent.Treemap, "Diski dolduranlar", uses = ["diskFolders"])
@Composable
internal fun TreemapPlain() {
    PantrixTreemap(
        items = diskFolders(),
        description = "Diski dolduran klasörler",
        tagKey = "plain"
    )
}

/**
 * Bir bütçe, bölümlere ve bölümlerin kalemlerine göre. Her bölüm bir grup: kalemleri bir blokta, bölümün renginde
 * ve bölümün adı üstlerinde durur.
 */
@DemoExample(DemoComponent.Treemap, "Gruplar", uses = ["budgetByDepartment"])
@Composable
internal fun TreemapGrouped() {
    PantrixTreemap(
        items = budgetByDepartment(),
        description = "Bölümlere göre bütçe",
        tagKey = "grouped"
    )
}

/**
 * Aynı bütçe, karoları değerlerine göre tonlanmış (`scale`): ölçek temanın birincil renginin kabından birincil
 * rengine gider, büyük kalem daha koyu. Ölçek çubuğu grafiğin altında; grupların rengi bu durumda okunmaz.
 */
@DemoExample(DemoComponent.Treemap, "Değere göre ton", uses = ["budgetByDepartment"])
@Composable
internal fun TreemapShaded() {
    val colors = PantrixTheme.colors
    PantrixTreemap(
        items = budgetByDepartment(),
        scale = ChartColorScale(low = colors.primary.container, color = colors.primary.color),
        description = "Bölümlere göre bütçe",
        tagKey = "shaded"
    )
}

/**
 * `onSelect`, basılan karoyu verir: bir karoya bas ya da takılı bir klavyeyle bir karoya gidip Enter'a bas, kartın
 * altındaki satır basılanı yazar. Değerler kendi biçimiyle yazılıyor: karolarda `ChartDataLabels(format)`, tooltip'te
 * `ChartTooltip(format)`.
 */
@DemoExample(DemoComponent.Treemap, "Bir karoya basmak", uses = ["diskFolders"])
@Composable
internal fun TreemapPressed() {
    val report = LocalExampleEvents.current
    PantrixTreemap(
        items = diskFolders(),
        labels = ChartDataLabels(format = { "${it.toInt()} GB" }),
        tooltip = ChartTooltip(format = { "${it.toInt()} GB" }),
        onSelect = { tile -> report("${tile.name}: ${tile.text}") },
        description = "Diski dolduran klasörler",
        tagKey = "pressed"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada karolar ve adları durur; gösterilen karonun tooltip'i dosyada yoktur.
 */
@DemoExample(DemoComponent.Treemap, "Dışa aktarma", uses = ["diskFolders"])
@Composable
internal fun TreemapExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixTreemap(
        items = diskFolders(),
        description = "Diski dolduran klasörler",
        tagKey = "exported",
        export = ChartExport(fileName = "disk") { file = it }
    )
    ExportedFile(file, tagKey = "exported")
}

/** Bir diskin klasörleri, gigabayt olarak. */
internal fun diskFolders(): List<TreemapItem> = listOf(
    TreemapItem("photos", "Fotoğraflar", 148),
    TreemapItem("video", "Videolar", 96),
    TreemapItem("apps", "Uygulamalar", 64),
    TreemapItem("music", "Müzik", 41),
    TreemapItem("docs", "Belgeler", 27),
    TreemapItem("mail", "Posta", 14),
    TreemapItem("other", "Öteki", 9)
)

/** Bir yılın bütçesi: üç bölüm, her birinin kalemleri, bin lira olarak. */
internal fun budgetByDepartment(): List<TreemapItem> = listOf(
    TreemapItem(
        key = "product",
        name = "Ürün",
        children = listOf(
            TreemapItem("engineering", "Mühendislik", 420),
            TreemapItem("design", "Tasarım", 160),
            TreemapItem("research", "Araştırma", 90)
        )
    ),
    TreemapItem(
        key = "growth",
        name = "Büyüme",
        children = listOf(
            TreemapItem("ads", "Reklam", 240),
            TreemapItem("events", "Etkinlik", 110),
            TreemapItem("content", "İçerik", 70)
        )
    ),
    TreemapItem(
        key = "operations",
        name = "İşletme",
        children = listOf(
            TreemapItem("support", "Destek", 130),
            TreemapItem("office", "Ofis", 80),
            TreemapItem("legal", "Hukuk", 45)
        )
    )
)
