package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyAlign
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyOrder
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.platform.ExportedFile
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Neyin nereden nereye, ne kadar aktığını gösteren grafik. Düğümler kolonlarda durur; aralarında, akan miktar kadar
 * geniş bantlar uzanır: bir sitenin ziyaretçilerinin nereden gelip neye devam ettiği, bir bütçenin neyden oluşup
 * neye harcandığı.
 *
 * - **Düğümler ve bağlantılar.** Grafik düğümlerini (`SankeyNode`) ve aralarındaki bağlantıları (`SankeyLink`) alır;
 *   bir bağlantı iki düğümünü anahtarlarıyla söyler. Aynı iki düğüm arasındaki bağlantılar tek bir akıştır.
 * - **Kolonlar.** Kolonlar bağlantılardan çıkar: içine hiçbir şey akmayan düğüm ilk kolonda, ötekiler kendisine
 *   akanların sonuncusundan bir kolon ileride, dışına hiçbir şey akmayan düğüm son kolonda durur. `align` birden çok
 *   kolonda durabilecek düğümün yerini seçer: `Justify`, `Start`, `End`, `Center`. Bir kolonun düğümleri, akışları
 *   olabildiğince kesişmeyecek sıraya dizilir; `order = SankeyOrder.Given` verildikleri sırada bırakır.
 * - **Ölçü.** Bir düğüm, içine akanla dışına akanın büyüğü kadar yüksektir; bir bant, akan miktar kadar geniştir.
 *   Düğümün genişliği ve bir kolonun iki düğümü arası `ChartStyle`'ın `nodeWidth`'i ve `nodeGap`'idir.
 * - **Değerler ve paylar.** `labels = ChartDataLabels()` her düğümün saydığı miktarı adından sonra yazar;
 *   `format`'ı onu bir paya da çevirebilir. İkisine birden yer yoksa ad kısalır, değer durur.
 * - **Akışın rengi.** Bir akış çıktığı düğümün rengindedir; `SankeyLink`'in `color`'ı onu ötekilerden ayırır,
 *   bandını da tooltip'teki satırını da.
 * - **Gösterilen düğüm.** Dokunulan düğüm ya da bir fareyle üstüne gelinen düğüm bir halkayla işaretlenir, akışları
 *   belirginleşir, ötekiler soluklaşır. Tooltip düğümü ve her akışını, öbür ucundaki düğümün adıyla yazar. Takılı bir
 *   klavyede oklar gösterdikleri yöndeki en yakın düğüme gider.
 * - **Gösterilen akış.** Bir akışa dokunulunca akış belirginleşir, ötekiler soluklaşır ve tooltip iki düğümünü akış
 *   yönünde yazar ("Arama → Üye oldu"). Klavye düğümlerde kalır.
 * - **Reddedilenler.** Bir düğümden kendisine giden bağlantı, başladığı yere geri dönen bağlantılar ve grafikte
 *   olmayan bir düğümü söyleyen bağlantı reddedilir.
 * - **Ekran okuyucu.** Önce grafiğin açıklaması, sonra kolon kolon her düğüm: saydığı miktar ve her akışı, nereden
 *   geldiği ya da nereye gittiğiyle.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** Grafik `Sankey_<tagKey>`, bir düğüm `Sankey_<tagKey>.Node_<numara>` olarak etiketlenir. Bir
 *   düğüme basış, düğümün anahtarıyla, bir akışa basış iki düğümünün anahtarıyla (`kaynak>hedef`) bir `select` olayı
 *   olarak bildirilir.
 */
@DemoPage(
    DemoComponent.SankeyChart,
    api = ["PantrixSankeyChart", "SankeyNode", "SankeyLink", "SankeyAlign", "SankeyOrder"]
)
internal object SankeyChartDemo

/**
 * Üç kolon: ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son. Kolonları grafik bağlantılardan
 * kendi çıkarır; bir kolonun düğümlerini de akışları kesişmesin diye kendi sıralar.
 *
 * Bir düğüme dokun: düğümün akışları belirginleşir ve tooltip her birini öbür ucundaki düğümle birlikte yazar. Bir
 * akışa dokununca yalnızca o akış belirginleşir ve tooltip onu iki düğümüyle yazar.
 */
@DemoExample(
    DemoComponent.SankeyChart,
    "Ziyaretçiler nereden gelip nereye gidiyor",
    uses = ["VISITOR_NODES", "VISITOR_LINKS"]
)
@Composable
internal fun SankeyChartPlain() {
    PantrixSankeyChart(
        nodes = VISITOR_NODES,
        links = VISITOR_LINKS,
        modifier = Modifier.height(280.dp),
        description = "Ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son",
        tagKey = "plain"
    )
}

/**
 * İki kolon: bir ayın gelirleri ve harcandıkları yerler. Tooltip'in değerleri kısa yazılıyor (`ChartTooltip`'in
 * `format`'ı). Anahtarı çevir: düğümlerin adları kalkar (`names = false`) ve adlar yalnızca tooltip'te durur.
 */
@DemoExample(DemoComponent.SankeyChart, "Gelir ve harcama", uses = ["BUDGET_NODES", "BUDGET_LINKS"])
@Composable
internal fun SankeyChartBudget() {
    var named by remember { mutableStateOf(true) }
    val strings = PantrixTheme.strings
    PantrixSwitchButton(
        checked = named,
        onCheckedChange = { named = it },
        label = "Düğüm adları",
        tagKey = "sankey_names"
    )
    PantrixSankeyChart(
        nodes = BUDGET_NODES,
        links = BUDGET_LINKS,
        names = named,
        tooltip = ChartTooltip(format = { strings.compact(it) + " TL" }),
        description = "Bir ayın gelirleri ve harcandıkları yerler",
        tagKey = "budget"
    )
}

/**
 * Her düğümün payı adından sonra yazılıyor (`labels`): `format` düğümün saydığını haftanın bin ziyaretçisine bölüyor.
 * Sığmayan bir ad kısalır, pay durur. Ayrılanlara giden akış, çıktığı düğümün değil kendi renginde, gri
 * (`SankeyLink`'in `color`'ı); ona dokun: tooltip'teki satırı da o renkte.
 */
@DemoExample(DemoComponent.SankeyChart, "Paylar ve ayrılanların akışı", uses = ["VISITOR_NODES", "VISITOR_LINKS"])
@Composable
internal fun SankeyChartShares() {
    val strings = PantrixTheme.strings
    val gone = PantrixTheme.colors.textDisabled
    PantrixSankeyChart(
        nodes = VISITOR_NODES,
        links = VISITOR_LINKS.map { if (it.to == "left") SankeyLink(it.from, it.to, it.value, color = gone) else it },
        modifier = Modifier.height(280.dp),
        description = "Ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son",
        labels = ChartDataLabels(format = { strings.percent(it / 1000) }),
        tagKey = "shares"
    )
}

/**
 * Bir basış, düğümü alır: anahtarı `series`'inde, adı `name`'inde, saydığı miktar `value`'sundadır. Bir akışa basış
 * akışı alır: çıktığı düğümün anahtarı `series`'inde, vardığı düğümünkü `x`'inde. Bir düğüme ya da iki kolon
 * arasında bir akışa bas: alttaki satır basılanı yazar.
 */
@DemoExample(DemoComponent.SankeyChart, "Bir düğüme basmak", uses = ["VISITOR_NODES", "VISITOR_LINKS"])
@Composable
internal fun SankeyChartPress() {
    var pressed by remember { mutableStateOf<String?>(null) }
    PantrixSankeyChart(
        nodes = VISITOR_NODES,
        links = VISITOR_LINKS,
        modifier = Modifier.height(280.dp),
        onSelect = { pressed = "${it.name}: ${it.text} ziyaretçi" },
        description = "Ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son",
        tagKey = "press"
    )
    PantrixText(text = pressed ?: "Bir düğüme bas")
}

/**
 * Kolonların hizası (`align`). Reklamdan gelenler doğrudan ödemeye, aramadan gelenlerin bir kısmı hemen çıkışa akar:
 * bu iki düğüm birden çok kolonda durabilir. "Yasla" dışına bir şey akmayanı son kolona, "Başa" olabildiğince öne,
 * "Sona" içine bir şey akmayanı olabildiğince geriye, "Ortala" içine bir şey akmayanı aktığı ilk düğümün bir önüne
 * koyar. Anahtarı çevir: düğümler kolonda verildikleri sırada durur (`order = SankeyOrder.Given`).
 */
@DemoExample(
    DemoComponent.SankeyChart,
    "Kolonların hizası ve sıra",
    uses = ["ALIGN_NODES", "ALIGN_LINKS", "SANKEY_ALIGNS"]
)
@Composable
internal fun SankeyChartAlign() {
    var align by remember { mutableStateOf(SankeyAlign.Justify) }
    var given by remember { mutableStateOf(false) }
    PantrixSegmentButton(
        options = SANKEY_ALIGNS,
        selected = align,
        onSelect = { align = it },
        fullWidth = false,
        tagKey = "sankey_align"
    )
    PantrixSwitchButton(
        checked = given,
        onCheckedChange = { given = it },
        label = "Verildiği sırayla",
        tagKey = "sankey_given"
    )
    PantrixSankeyChart(
        nodes = ALIGN_NODES,
        links = ALIGN_LINKS,
        modifier = Modifier.height(260.dp),
        align = align,
        order = if (given) SankeyOrder.Given else SankeyOrder.Untangled,
        description = "Ziyaretçilerin geldiği yerler ve vardıkları son",
        tagKey = "align"
    )
}

/**
 * Düğümlerin kendi ölçüleri: daha geniş düğümler (`nodeWidth`) ve bir kolonun düğümleri arasında daha çok boşluk
 * (`nodeGap`). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.SankeyChart, "Kendi ölçülerin", uses = ["BUDGET_NODES", "BUDGET_LINKS"])
@Composable
internal fun SankeyChartOwnSizes() {
    PantrixSankeyChart(
        nodes = BUDGET_NODES,
        links = BUDGET_LINKS,
        description = "Bir ayın gelirleri ve harcandıkları yerler",
        style = ChartStyle(nodeWidth = 24.dp, nodeGap = 16.dp),
        tagKey = "own_sizes"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada düğümler, akışlar ve adlar durur; gösterilen akış ya da düğüm dosyada öne çıkmaz.
 */
@DemoExample(DemoComponent.SankeyChart, "Dışa aktarma", uses = ["VISITOR_NODES", "VISITOR_LINKS"])
@Composable
internal fun SankeyChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixSankeyChart(
        nodes = VISITOR_NODES,
        links = VISITOR_LINKS,
        modifier = Modifier.height(280.dp),
        description = "Ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son",
        export = ChartExport(fileName = "ziyaretciler") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** Ziyaretçilerin kaynakları, sitede yaptıkları ve vardıkları son. */
private val VISITOR_NODES = listOf(
    SankeyNode("search", "Arama"),
    SankeyNode("social", "Sosyal"),
    SankeyNode("direct", "Doğrudan"),
    SankeyNode("signup", "Üye oldu"),
    SankeyNode("browse", "Gezindi"),
    SankeyNode("paid", "Ödedi"),
    SankeyNode("free", "Ücretsiz kaldı"),
    SankeyNode("left", "Ayrıldı")
)

/** Bir haftanın ziyaretçi akışı. */
private val VISITOR_LINKS = listOf(
    SankeyLink("search", "signup", 300),
    SankeyLink("search", "browse", 200),
    SankeyLink("social", "signup", 100),
    SankeyLink("social", "browse", 200),
    SankeyLink("direct", "signup", 120),
    SankeyLink("direct", "browse", 80),
    SankeyLink("signup", "paid", 220),
    SankeyLink("signup", "free", 300),
    SankeyLink("browse", "free", 180),
    SankeyLink("browse", "left", 300)
)

/**
 * Ziyaretçilerin geldiği yerler ve vardıkları son: biri hemen çıkar, biri doğrudan öder. Son kolonun düğümleri
 * karışık sırada: verildiği sırayla dururlarsa akışları kesişir.
 */
private val ALIGN_NODES = listOf(
    SankeyNode("search", "Arama"),
    SankeyNode("ads", "Reklam"),
    SankeyNode("signup", "Üye oldu"),
    SankeyNode("browse", "Gezindi"),
    SankeyNode("left", "Ayrıldı"),
    SankeyNode("paid", "Ödedi"),
    SankeyNode("bounce", "Hemen çıktı")
)

/** Bir haftanın akışı. */
private val ALIGN_LINKS = listOf(
    SankeyLink("search", "signup", 300),
    SankeyLink("search", "browse", 200),
    SankeyLink("search", "bounce", 100),
    SankeyLink("ads", "paid", 60),
    SankeyLink("signup", "paid", 120),
    SankeyLink("signup", "left", 180),
    SankeyLink("browse", "left", 200)
)

/** Kolonların dört hizası. */
private val SANKEY_ALIGNS = listOf(
    SegmentOption(value = SankeyAlign.Justify, label = "Yasla", tagKey = "justify"),
    SegmentOption(value = SankeyAlign.Start, label = "Başa", tagKey = "start"),
    SegmentOption(value = SankeyAlign.End, label = "Sona", tagKey = "end"),
    SegmentOption(value = SankeyAlign.Center, label = "Ortala", tagKey = "center")
)

/** Bir ayın gelirleri ve harcandıkları yerler. */
private val BUDGET_NODES = listOf(
    SankeyNode("salary", "Maaş"),
    SankeyNode("extra", "Ek gelir"),
    SankeyNode("rent", "Kira"),
    SankeyNode("food", "Mutfak"),
    SankeyNode("bills", "Faturalar"),
    SankeyNode("saved", "Birikim")
)

/** Bir ayın bütçesi, lira olarak. */
private val BUDGET_LINKS = listOf(
    SankeyLink("salary", "rent", 28_000),
    SankeyLink("salary", "food", 16_000),
    SankeyLink("salary", "bills", 9_000),
    SankeyLink("salary", "saved", 12_000),
    SankeyLink("extra", "saved", 8_000),
    SankeyLink("extra", "food", 4_000)
)
