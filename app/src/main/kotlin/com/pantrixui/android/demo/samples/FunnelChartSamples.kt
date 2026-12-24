package com.pantrixui.android.demo.samples

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.funnel.FunnelLoss
import com.pantrixui.android.components.chart.funnel.FunnelRate
import com.pantrixui.android.components.chart.funnel.FunnelShape
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.elements.divider.DividerDash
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
 * Gittikçe daha azının geçtiği bir yolun aşamalarını gösteren grafik: aşamalar alt alta durur ve her biri, ona
 * ulaşanların sayısı kadar geniştir. Ötekilerin nerede kaybedildiğini gösterir: ziyaret edenlerden üye olanlar, üye
 * olanlardan deneyenler, deneyenlerden ödeyenler.
 *
 * - **Biçim.** En büyük aşama grafik kadar geniştir; her aşama, kendinden sonrakinin genişliğine doğru daralır ve
 *   aşamalar tek bir huni oluşturur. Sonuncu genişliğini korur. Kendinden öncekinden büyük olan aşama daralmaz,
 *   genişler: grafik kendisine verileni çizer. `shape = FunnelShape.Bars` her aşamayı değeri kadar geniş bir çubuk
 *   olarak çizer; `orientation = Orientation.Horizontal` aşamaları satırların başladığı yandan yan yana dizer, her biri
 *   değeri kadar yüksektir. `FunnelShape.Steps` çubukları grafiğin bir kenarına oturtur: yan yanayken altına, alt alta
 *   dururken satırların başladığı kenara.
 * - **Kayıp.** Çubuklarla çizilen bir huni `loss` (`FunnelLoss`) ile her aşamanın bir öncekine göre kaybettiğini
 *   gösterir: aşamanın çubuğunun arkasında bir önceki aşama kadar bir kutu, verilmezse tehlike rolünün soluk
 *   dolgusunda, kaç kişinin kaybedildiği sığıyorsa içinde: oturan bir çubuğun üstünde kutunun tepesine. Sayıyı
 *   `format` kendi biçimiyle, `countColor` ve `countWeight` kendi rengi ve kalınlığıyla yazar. Oturan çubukların
 *   yalnızca boşta kalan ucu yuvarlanır ve çubuklar eksenin renginde bir çizginin üstünde durur.
 * - **Aşamanın başı ve ayağı.** `stageHead` ve `stageFoot` uygulamanın kendi parçasını bir aşamanın iki ucuna,
 *   grafiğin dışına koyar: yan yanayken sütunun üstüne ve altına, alt alta dururken satırın önüne ve arkasına. Dışa
 *   aktarılan dosyada yer almazlar.
 * - **Yazılar.** Aşamanın adı ve değeri içine yazılır; değerin yanında payı durur: ilk aşamaya göre, bir öncekine
 *   göre ya da ikisi (`rate`). Yazısına dar gelen aşamanın adı ve değeri yanına, yatay hunide altına yazılır; ikisine
 *   de yer yoksa yalnızca adı kalır. `labels = null` hiçbir şey yazmaz.
 * - **Gösterilen aşama.** Parmağın ya da imlecin satırında durduğu aşama bir halkayla işaretlenir ve tooltip onun
 *   adını, değerini ve payını yazar. Klavyede oklar aşamadan aşamaya geçer: yukarı ve aşağı, yatay hunide sağ ve
 *   sol.
 * - **Renkler.** Her aşama, sırasına göre temanın grafik renklerinden birini alır; `FunnelStage`'in `color` alanı
 *   bir aşamaya kendi rengini verir.
 * - **Ekran okuyucu.** Önce grafiğin açıklaması, sonra sırasıyla her aşama: adı, değeri ve payları. İlk aşamaya
 *   göre pay tek başına yazılıyorsa çıplak okunur, öbür durumlarda her pay neyin payı olduğuyla.
 * - **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip
 *   olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
 * - **Otomasyon.** Grafik `Funnel_<tagKey>`, bir aşama `Funnel_<tagKey>.Stage_<numara>` olarak etiketlenir. Bir
 *   aşamaya basış, aşamanın anahtarıyla bir `select` olayı olarak bildirilir.
 */
@DemoPage(
    DemoComponent.FunnelChart,
    api = ["PantrixFunnelChart", "FunnelStage", "FunnelShape", "FunnelRate", "FunnelLoss", "ChartDataLabels"]
)
internal object FunnelChartDemo

/**
 * En yalın hâli: sırasıyla verilen aşamalar. Her aşamanın anahtarı, adı ve değeri vardır.
 *
 * Bir aşamaya dokun ya da imleci satırına getir: aşama halkalanır ve tooltip değerini, ilk aşamaya göre payıyla
 * birlikte yazar.
 */
@DemoExample(DemoComponent.FunnelChart, "Ziyaretten ödemeye", uses = ["FUNNEL_STEPS"])
@Composable
internal fun FunnelChartPlain() {
    PantrixFunnelChart(
        stages = FUNNEL_STEPS,
        description = "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar",
        tagKey = "plain"
    )
}

/**
 * Aşamaların biçimi ve yönü. "Çubuk" her aşamayı değeri kadar geniş bir çubuk olarak çizer
 * (`shape = FunnelShape.Bars`), "Adım" bu çubukları grafiğin bir kenarına oturtur (`FunnelShape.Steps`); anahtarı
 * çevir: aşamalar yan yana durur (`orientation = Orientation.Horizontal`), her biri değeri kadar yüksek. Klavyede oklar
 * o zaman sağa ve sola gider.
 */
@DemoExample(DemoComponent.FunnelChart, "Biçim ve yön", uses = ["FUNNEL_STEPS", "FUNNEL_SHAPES"])
@Composable
internal fun FunnelChartShape() {
    var shape by remember { mutableStateOf(FunnelShape.Funnel) }
    var horizontal by remember { mutableStateOf(false) }
    PantrixSegmentButton(
        options = FUNNEL_SHAPES,
        selected = shape,
        onSelect = { shape = it },
        fullWidth = false,
        tagKey = "funnel_shape"
    )
    PantrixSwitchButton(
        checked = horizontal,
        onCheckedChange = { horizontal = it },
        label = "Yatay",
        tagKey = "funnel_horizontal"
    )
    PantrixFunnelChart(
        stages = FUNNEL_STEPS,
        shape = shape,
        orientation = if (horizontal) Orientation.Horizontal else Orientation.Vertical,
        description = "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar",
        tagKey = "shape"
    )
}

/**
 * Bir ürünün hunisi böyle okunur: adımlar yan yana, grafiğin altına oturmuş çubuklar (`FunnelShape.Steps`), her biri
 * girenlerin ne kadarının oraya ulaştığı kadar yüksek. `loss` her adımın bir öncekine göre kaybettiğini çubuğun
 * üstüne, kesikli kenarlı soluk bir kutu olarak koyar ve sığıyorsa kaç kişinin düştüğünü kutunun tepesine yazar:
 * burada kısa ve işaretli (`format`), tehlike renginde (`countColor`) ve kalın (`countWeight`). Çubukların yalnızca
 * üst ucu yuvarlak, ve hepsi eksen renginde bir çizginin üstünde durur.
 *
 * `stageHead` her adımın sütununun üstüne o adıma ulaşanların sayısını ve payını, `stageFoot` altına adımın numarasını
 * ve adını yazar: ikisi de grafiğin etiket rengini ve yazısını alır, isteyen kendi rengini seçer. Grafik onlara yer
 * açar.
 */
@DemoExample(DemoComponent.FunnelChart, "Adımlar ve kayıplar", uses = ["FUNNEL_STEPS"])
@Composable
internal fun FunnelChartSteps() {
    val strings = PantrixTheme.strings
    val first = FUNNEL_STEPS.first().value.toDouble()
    PantrixFunnelChart(
        stages = FUNNEL_STEPS,
        modifier = Modifier.height(280.dp),
        labels = null,
        description = "Bir ziyaretin ödemeye varana kadar geçtiği adımlar ve her adımda düşenler",
        shape = FunnelShape.Steps,
        orientation = Orientation.Horizontal,
        loss = FunnelLoss(
            dash = DividerDash(dash = 4.dp, gap = 3.dp),
            format = { lost -> "−" + strings.compact(lost) },
            countColor = PantrixTheme.colors.danger.onContainer,
            countWeight = FontWeight.Bold
        ),
        stageHead = { stage ->
            PantrixText(
                text = "${strings.decimal(stage.value)} · ${strings.percent(stage.value.toDouble() / first)}",
                color = PantrixTheme.colors.textPrimary
            )
        },
        stageFoot = { stage -> PantrixText(text = "${FUNNEL_STEPS.indexOf(stage) + 1}. ${stage.name}") },
        tagKey = "steps"
    )
}

/**
 * Dönüşüm oranları (`rate`). "İlkine göre" her aşamanın ilk aşamadaki payını, "Öncekine göre" bir önceki aşamaya
 * ulaşanların ne kadarının bu aşamaya geçtiğini, "İkisi" ikisini birden yazar. Aşamanın üstünde paylar yalın durur,
 * ikisi bir noktayla ayrılır; tooltip ve ekran okuyucu her payın neye göre olduğunu söyler.
 */
@DemoExample(DemoComponent.FunnelChart, "Dönüşüm oranları", uses = ["FUNNEL_STEPS", "FUNNEL_RATES"])
@Composable
internal fun FunnelChartRates() {
    var rate by remember { mutableStateOf(FunnelRate.Previous) }
    PantrixSegmentButton(
        options = FUNNEL_RATES,
        selected = rate,
        onSelect = { rate = it },
        fullWidth = false,
        tagKey = "funnel_rate"
    )
    PantrixFunnelChart(
        stages = FUNNEL_STEPS,
        rate = rate,
        description = "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar, dönüşüm oranlarıyla",
        tagKey = "rates"
    )
}

/**
 * Büyük sayılar kısa yazılır (`ChartDataLabels`'ın `format`'ı): aşamaların içinde yer kalır. Anahtarı çevir: yazılar
 * kalkar (`labels = null`) ve değerler yalnızca tooltip'te ve ekran okuyucuda durur.
 */
@DemoExample(DemoComponent.FunnelChart, "Kısa yazılan değerler", uses = ["CAMPAIGN_STEPS"])
@Composable
internal fun FunnelChartLabels() {
    var written by remember { mutableStateOf(true) }
    val strings = PantrixTheme.strings
    PantrixSwitchButton(
        checked = written,
        onCheckedChange = { written = it },
        label = "Yazılar",
        tagKey = "funnel_labels"
    )
    PantrixFunnelChart(
        stages = CAMPAIGN_STEPS,
        labels = if (written) ChartDataLabels(format = { strings.compact(it) }) else null,
        description = "Bir kampanyanın gösterimden satışa aşamaları",
        tagKey = "labels"
    )
}

/**
 * Bir basış, aşamayı alır: anahtarı `series`'inde, adı `name`'inde, değeri `value`'sunda, grafiğin yazdığı metin
 * `text`'indedir. Bir aşamaya bas: alttaki satır basılanı yazar.
 */
@DemoExample(DemoComponent.FunnelChart, "Bir aşamaya basmak", uses = ["FUNNEL_STEPS"])
@Composable
internal fun FunnelChartPress() {
    var pressed by remember { mutableStateOf<String?>(null) }
    PantrixFunnelChart(
        stages = FUNNEL_STEPS,
        onSelect = { pressed = "${it.name}: ${it.text}" },
        description = "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar",
        tagKey = "press"
    )
    PantrixText(text = pressed ?: "Bir aşamaya bas")
}

/**
 * Bir aşama kendinden öncekinden büyük olabilir: aranan kişiler, başvuranlardan çok. Grafik sırayı da sayıyı da
 * değiştirmez; o aşama daralmak yerine genişler ve payı yüzde yüzü geçer.
 *
 * Son aşama yazısına dar geldiği için adı ve değeri yanında durur.
 */
@DemoExample(DemoComponent.FunnelChart, "Genişleyen bir aşama")
@Composable
internal fun FunnelChartWidening() {
    PantrixFunnelChart(
        stages = listOf(
            FunnelStage("leads", "Başvuru", 800),
            FunnelStage("calls", "Arama", 950),
            FunnelStage("offers", "Teklif", 300),
            FunnelStage("won", "Satış", 40)
        ),
        description = "Başvurudan satışa: aramalar başvurulardan çok",
        tagKey = "widening"
    )
}

/**
 * Aşamaların kendi renkleri: temanın bir rolü, aşamadan aşamaya açılarak. Her `FunnelStage` rengini kendi taşır;
 * verilmeyen aşama sırasının grafik rengini alır.
 */
@DemoExample(DemoComponent.FunnelChart, "Kendi renklerin", uses = ["FUNNEL_STEPS"])
@Composable
internal fun FunnelChartOwnColors() {
    val tone = PantrixTheme.colors.primary.color
    PantrixFunnelChart(
        stages = FUNNEL_STEPS.mapIndexed { place, stage ->
            FunnelStage(stage.key, stage.name, stage.value, tone.copy(alpha = 1f - place * 0.2f))
        },
        description = "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar, tek renkte",
        tagKey = "own_colors"
    )
}

/**
 * `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da
 * PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet"
 * onu Android'in yeni belge penceresiyle kaydettirir.
 *
 * Dosyada aşamalar, değerleri ve oranları durur.
 */
@DemoExample(DemoComponent.FunnelChart, "Dışa aktarma", uses = ["FUNNEL_STEPS"])
@Composable
internal fun FunnelChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    PantrixFunnelChart(
        stages = FUNNEL_STEPS,
        description = "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar",
        export = ChartExport(fileName = "ziyaretten-odemeye") { file = it },
        tagKey = "exported"
    )
    ExportedFile(file, tagKey = "exported")
}

/** Bir ziyaretin dört aşaması. */
private val FUNNEL_STEPS = listOf(
    FunnelStage("visits", "Ziyaret", 3000),
    FunnelStage("signups", "Üyelik", 1240),
    FunnelStage("trials", "Deneme", 520),
    FunnelStage("paid", "Ödeme", 310)
)

/** Aşamaların üç biçimi. */
private val FUNNEL_SHAPES = listOf(
    SegmentOption(value = FunnelShape.Funnel, label = "Huni", tagKey = "funnel"),
    SegmentOption(value = FunnelShape.Bars, label = "Çubuk", tagKey = "bars"),
    SegmentOption(value = FunnelShape.Steps, label = "Adım", tagKey = "steps")
)

/** Payların üç yazılışı. */
private val FUNNEL_RATES = listOf(
    SegmentOption(value = FunnelRate.First, label = "İlkine göre", tagKey = "first"),
    SegmentOption(value = FunnelRate.Previous, label = "Öncekine göre", tagKey = "previous"),
    SegmentOption(value = FunnelRate.Both, label = "İkisi", tagKey = "both")
)

/** Bir kampanyanın beş aşaması, büyük sayılarla. */
private val CAMPAIGN_STEPS = listOf(
    FunnelStage("shown", "Gösterim", 1_250_000),
    FunnelStage("clicks", "Tıklama", 410_000),
    FunnelStage("carts", "Sepet", 96_000),
    FunnelStage("orders", "Sipariş", 38_500),
    FunnelStage("repeat", "Yeniden alan", 9_200)
)
