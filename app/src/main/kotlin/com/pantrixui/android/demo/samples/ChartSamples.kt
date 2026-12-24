package com.pantrixui.android.demo.samples

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartMarkLabelPosition
import com.pantrixui.android.components.chart.cartesian.ChartPlaceLabel
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.ChartTimeUnit
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartDecimationAlgorithm
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.shell.LocalDemoDarkTheme
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.rememberFileSaver
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixPalette
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * Bir dizi yer boyunca değerler: her serinin her yerdeki değerinden geçen çizgiler ve dolgulu alanlar, altlarında
 * yerlerin, yanlarında değerlerin ekseniyle. Bir ölçümün aylar içindeki seyri, iki şeyin yan yana gidişi böyle
 * gösterilir.
 *
 * Grafik serilerini alır ve her seri kendi satırlarını taşır: neyden çizildiğini, bir satırın nerede durduğunu ve
 * değerinin ne olduğunu. Eksenler, lejant ve tooltip grafiğin parçalarıdır: her biri kendisini tarif eden değerle
 * verilir, `null` ile kaldırılır.
 *
 * - **Seriler.** Bir `LineSeries` bir çizgidir; `fill` ile çizginin altı dolar ve bir alan olur. Bir `BarSeries` her
 *   yerde bir çubuktur. Her seri bir anahtar (`key`), bir ad, satırları ve o satırlardan iki şeyi okuyan iki
 *   fonksiyon alır: `x` satırın yerini, `y` değerini. Değeri olmayan satır `null` verir. Farklı türden seriler aynı
 *   grafikte çizilir: çubukların üstünde bir çizgi.
 * - **Yığma.** Aynı `stack` adını veren seriler her yerde üst üste durur: çubuklar tek bir çubukta, alanlar
 *   birbirinin üstünde. Ad vermeyen seri sıfırın üstünde tek başına durur.
 * - **Yerler.** Yer, satırın `x`'inin verdiği şeydir: bir ad, bir gün, kendisine eşit olan herhangi bir şey. Grafik,
 *   serilerinden herhangi birinin adını verdiği her yeri, ilk verildiği sırayla dizer. Seriler aynı listeden okunmak
 *   zorunda değildir ve aynı yerlerde durmak zorunda da değildir.
 * - **Zaman ekseni.** Her yeri bir an olan grafik (`kotlin.time.Instant`) yerlerini zamana göre dizer: satırların
 *   sırası ne olursa olsun zaman sırasıyla, anları ne kadar uzaksa o kadar aralıklı. Eksen yuvarlak anlara
 *   işaretlenir (saat, gün, ay) ve bir yer tarih olarak yazılır: cihazın saatiyle ve temanın diliyle, `xAxis`'in
 *   `time`'ı (`ChartTime`) başka söylemedikçe. Tarih kütüphanesi gerekmez.
 * - **Eksenler.** `xAxis` yerlerin, `yAxis` değerlerin eksenidir. Bir `ChartAxis` başlığını, yazılıp yazılmayacağını,
 *   çizgisini ve kılavuz çizgilerini söyler; değerlerin ekseni ayrıca en azını, en çoğunu, sıfırdan başlayıp
 *   başlamayacağını ve kaç değerin işaretleneceğini. Değerler yuvarlak sayılara işaretlenir.
 * - **Bir yerin kendi yazısı.** `xAxis`'in `placeLabel`'ı her yer için bir `ChartPlaceLabel` verir: adını, altında
 *   daha küçük ikinci bir satırı, kendi rengini ve kalınlığını. İki satırlı ad tek bir yer sayılır; eğik yazılınca ya
 *   da yatay grafiğin yanında iki satır tek satıra iner. Tooltip ve ekran okuyucu iki satırı birlikte söyler.
 * - **İkinci eksen.** İki türden değeri olan grafikte (bir sayı ve bir oran) `axis = ChartYAxis.Second` diyen seri
 *   kendi ölçeğiyle çizilir; o ölçeğin ekseni (`secondYAxis`) grafiğin öbür yanında yazılır ve işaretleri ilk eksenin
 *   kılavuz çizgilerinin üstünde durur. Her değer kendi ekseninin yazımıyla yazılır. Bir yığın tek bir eksenin
 *   serilerinden oluşur.
 * - **Yazım.** Değerler temanın diliyle yazılır: eksenin yanında on binden itibaren kısa (`12 B`), tooltip'te tam.
 *   `format` bir eksenin değerlerinin, `label` yerlerinin nasıl yazılacağını söyler.
 * - **İşaretler.** `marks`, serilerin neye göre okunacağını çizer: bir değerde ya da bir yerde bir çizgi
 *   (`ChartReferenceLine`), iki değer ya da iki yer arasında gölgeli bir bant (`ChartReferenceBand`). Bir değerdeki
 *   işaret eksenini kendisini gösterecek kadar uzatır. Etiketi olan işaret ekran okuyucuya da söylenir.
 * - **Değer etiketleri.** Bir serinin `labels`'ı değerlerini işaretlerinin yanına yazar: çizginin noktasının üstüne,
 *   çubuğun ucuna, yığının çubuğunun içine. Yeri olmayan etiket atlanır.
 * - **Lejant.** Serilerin adları, her biri serinin nasıl çizildiğini gösteren bir örneğin yanında. Tek serili grafiğin
 *   lejantı yoktur. Bir kayda basmak seriyi grafikten çıkarır, yeniden basmak geri getirir; eksen kalan serilere göre
 *   yeniden kurulur. Lejant grafiğin dört yanından birinde durur.
 * - **Tooltip.** Gösterilen yerdeki değerler, yerin yanında küçük bir kartta. `shared` ile o yerdeki bütün serilerin
 *   değerleri birlikte, kapalıyken yalnızca imlece en yakın serinin değeri gösterilir. `format` kartın değerleri
 *   nasıl yazacağını söyler; verilmezse eksenin `format`'ı yazar. `content` kartın içini ekrana bırakır. Yanında yeri
 *   olmayan dar bir grafikte kart yerin üstünde, değerlerin olmadığı uçta durur. `pin` ile basılan yerin kartı
 *   açık kalır: başka bir yere dokununca oraya geçer, başındaki kapatma düğmesi onu kapatır; bir fare gidince de
 *   kaybolmaz. Ekranın `ChartState.selection` ile seçtiği yer de böyle açık durur.
 * - **Bir yeri göstermek.** Parmak dokunarak ya da grafik boyunca sürüklenerek en yakın yeri gösterir; gösterdiği
 *   yere yeniden dokununca bırakır. Bir fare bağlıyken imleç grafiğin üstündeyken gösterir. Yer bir çizgiyle
 *   işaretlenir; çubuğu olan grafikte yerin bandı gölgelenir.
 * - **Klavye.** Grafik Tab için tek bir duraktır. Yön tuşları yerden yere gider, Home ve End ilk ve son yere, Escape
 *   bırakır; Enter ve Space gösterilen değere basar. Tooltip serileri ayırıyorsa yukarı ve aşağı oklar bir serinin
 *   değerinden ötekine geçer.
 * - **Durum.** `ChartState` okuyucunun gizlediği serileri ve gösterdiği yeri tutar. Ekran onu `rememberChartState` ile
 *   kurup grafiğe verirse ikisini de okur ve söyler; aynı durumu alan iki grafik birlikte davranır.
 * - **Yakınlaştırma.** `zoom` verilen grafik (`ChartZoom`) yerlerinin bir kısmını çizim alanının genişliğinde gösterir
 *   ve geri kalanı boyunca kaydırılır. İki parmak açılarak yakınlaştırır, birlikte kaydırılarak yerleri taşır; tek
 *   parmak her grafikteki gibi bir yeri gösterir. Fareyle: Ctrl basılıyken tekerlek imlecin altındaki yere yakınlaşır,
 *   yana çevrilen tekerlek ve sürükleme yerler boyunca kaydırır; tuşsuz tekerlek sayfanındır. Klavyede artı ve eksi
 *   yakınlaştırıp uzaklaştırır, sıfır bütün yerleri geri getirir, oklar gittikleri yeri görünüme getirir. Bunların
 *   hiçbirini kullanmayan için düğmeler (`buttons`) ve çizim alanının altında bütün yerlerin durduğu gezgin şeridi
 *   (`navigator`) vardır. Görünen kısım `ChartState`'tedir (`window`, `zoomTo`, `resetZoom`): aynı durumu alan iki
 *   grafik birlikte yakınlaşır. Değer eksenleri bütün değerlere göre kalır ve kaydırırken oynamaz; `fitValues = true`
 *   onları görünen yerlerin değerlerine göre yeniden kurar, gezgin şeridi yine bütün değerlerin ekseninde kalır.
 *   `zoom` verilmeyen grafik bunların hiçbirini yapmaz.
 * - **Dışa aktarma.** `export` verilen grafik (`ChartExport`) düğmelerinin arasına bir dışa aktarma düğmesi koyar:
 *   okuyucu türü seçer (PNG, SVG, PDF), grafik dosyayı üretir ve `onExport`'a verir. Dosyanın nereye gideceğini
 *   uygulama söyler: paylaşılır ya da bir belge olarak kaydedilir. Dosya grafiği ekrandaki hâliyle gösterir: çıkarılan
 *   seri çıkmıştır, yakından bakılan grafiğin görünen kısmı vardır; gösterilen yer, tooltip ve düğmeler yoktur,
 *   lejant çizimin altındadır. SVG ve PDF çizgi ve şekildir, her boyutta keskindir; yazıları dosyayı açanın yazı
 *   tipiyle yazılır. `export` verilmeyen grafikte düğme de yoktur.
 * - **Çok nokta.** Piksel başına ikiden çok noktası olan çizgi seyreltilir (`decimation`, `ChartDecimation`):
 *   varsayılan `ChartDecimationAlgorithm.MinMax` her piksel kolonunun ilk, en yüksek, en düşük ve son noktasından
 *   geçer, aynı pikselleri boyar, çok daha az iş yapar; `ChartDecimationAlgorithm.Lttb` piksel başına bir nokta tutar ve
 *   çizginin şeklini korur. `threshold` kaç noktadan sonra seyreltileceğini söyler; `decimation = null` her
 *   noktayı çizer. Seyrelen çizgi düz çizilir ve noktalarının işaretleri çizilmez. Yakından bakılan grafik yalnızca
 *   görünen yerlerini çizer.
 * - **Boyut.** Grafik kendisine verilen genişliği doldurur. `modifier` ile verilen yükseklik grafiğin tamamınındır;
 *   verilmezse çizim alanı stilin söylediği kadar yüksektir ve üstteki ya da alttaki lejant ona eklenir. Yazılacak
 *   yeri kalmayan yer adları bir kuralla atlanır: her ikinci, her üçüncü.
 * - **Hareket.** Grafik yerlerin başladığı yandan çizilerek gelir; değerler değişince her biri eski yerinden yenisine
 *   gider. Sistem hareketi azaltmayı istiyorsa hiçbiri oynamaz.
 * - **Renk.** Bir seri kendi rengini söylemezse temanın grafik renklerinden sırasındakini alır; gizlenen seri
 *   yerini ve rengini korur. Kılavuz çizgileri ve yazılar temanındır; grafik bir dolgunun üstünde duruyorsa orada
 *   okunan renkten türerler.
 * - **Desenler.** `ChartStyle(patterns = true)` serileri renkten başka bir şeyle de ayırır: ilk seri düz kalır,
 *   ötekilerin dolgusuna sırayla bir desen oyulur (`ChartPattern`), çizgiler sırayla kesik ve noktalı çizilir,
 *   dördüncü çizgiden sonra noktalarına işaret konur. Şelalenin götüren adımı ve düşen mum da desen alır. Lejant,
 *   tooltip ve dışa aktarılan dosya aynı deseni gösterir. Söylenmezse sistem ayarına uyulur: Android'in renk
 *   düzeltmesi açıksa desenler de açıktır. Bir seri kendi desenini `pattern`, kendi kesiğini `dash` ile söyler;
 *   söylenen her zaman geçerlidir.
 * - **Yazı yönü.** Sağdan sola yazılan dilde yerler sağdan başlar ve değerler sağda yazılır.
 * - **Ekran okuyucu.** Grafik önce `description` ile verilen açıklamasını söyler, sonra her yeri, serilerin oradaki
 *   değerleriyle. Lejantın kayıtları birer anahtardır. İki yüzden çok yeri olan grafik yalnızca açıklamasıyla okunur.
 * - **Otomasyon.** `tagKey` ile grafik `Chart_<tagKey>`, çizim alanı `Chart_<tagKey>.Plot`, bir yeri
 *   `Chart_<tagKey>.Point_<numara>`, bir serinin lejant kaydı `Chart_<tagKey>.Legend_<serinin anahtarı>`, tooltip
 *   `Chart_<tagKey>.Tooltip` olur. Yakınlaştırma düğmeleri `Chart_<tagKey>.Zoom_in`, `.Zoom_out`, `.Zoom_all`,
 *   `.Zoom_back` ve `.Zoom_on`, gezgin şeridi `Chart_<tagKey>.Navigator`, dışa aktarma düğmesi
 *   `Chart_<tagKey>.Export` olur. Bir değere basmak `select`, bir lejant kaydına basmak `toggle`, bir yakınlaştırma
 *   düğmesine ya da tuşuna basmak `zoom`, bir dosya üretmek türüyle birlikte `export` olarak bildirilir;
 *   değerlerden hiçbir şey bildirilmez.
 */
@DemoPage(
    DemoComponent.Chart,
    api = [
        "PantrixChart",
        "ChartSeries",
        "LineSeries",
        "BarSeries",
        "ChartAxis",
        "ChartPlaceLabel",
        "ChartYAxis",
        "ChartTime",
        "ChartTimeUnit",
        "ChartMark",
        "ChartReferenceLine",
        "ChartMarkLabelPosition",
        "ChartStacking",
        "ChartReferenceBand",
        "ChartDataLabels",
        "ChartDataLabelPosition",
        "ChartLegend",
        "ChartLegendPosition",
        "ChartLegendAlignment",
        "ChartTooltip",
        "ChartZoom",
        "ChartDecimation",
        "ChartDecimationAlgorithm",
        "ChartPattern",
        "ChartExport",
        "ChartExportFormat",
        "ChartExportFile",
        "ChartState",
        "rememberChartState",
        "ChartSelection",
        "ChartPoint",
        "ChartCurve",
        "ChartFill",
        "ChartDash",
        "ChartMarker",
        "ChartMissing",
        "ChartStyle",
        "ChartColors"
    ]
)
internal object ChartDemo

/**
 * En yalın hâli: aynı satırlardan okunan iki seri. Her `LineSeries` anahtarını, adını, satırları ve o satırlardan
 * yeri (`x`) ve değeri (`y`) okuyan iki fonksiyonu alır.
 *
 * Gerisi kendiliğinden gelir: altta ayların, yanda yuvarlak değerlerin ekseni, değerlerde kılavuz çizgileri, iki
 * seri olduğu için bir lejant ve gösterilen yerin tooltip'i. Parmağını grafik boyunca sürükle ya da imleci üstünde
 * gezdir; lejanttaki bir ada basıp seriyi çıkar.
 */
@DemoExample(DemoComponent.Chart, "İki seri", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartTwoSeries() {
    val series: List<ChartSeries> = listOf(
        LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }),
        LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile })
    )
    PantrixChart(
        series = series,
        description = "Aylara göre masaüstü ve mobil ziyaretler",
        tagKey = "two_series"
    )
}

/**
 * Seriler aynı listeden okunmak zorunda değildir. Burada ölçülen değerler bir listeden, tahmin başka bir listeden
 * gelir ve ikisi yalnızca Eylül'de buluşur. Grafik, serilerinden herhangi birinin adını verdiği her yeri ilk
 * verildiği sırayla dizer; bir serinin değer vermediği yerde çizgisi yoktur.
 *
 * Tahmin kesik çizgiyle çizildi (`dash`) ve noktaları işaretlendi (`marker`): ölçülenden renginden fazlasıyla
 * ayrılır.
 */
@DemoExample(DemoComponent.Chart, "Kendi satırlarından seriler", uses = ["MEASURED", "FORECAST"])
@Composable
internal fun ChartOwnRows() {
    PantrixChart(
        series = listOf(
            LineSeries("measured", "Ölçülen", MEASURED, x = { it.first }, y = { it.second }),
            LineSeries(
                key = "forecast",
                name = "Tahmin",
                data = FORECAST,
                x = { it.first },
                y = { it.second },
                marker = ChartMarker.Circle,
                dash = ChartDash.Dashed
            )
        ),
        description = "Yılın ölçülen ve tahmin edilen satışları",
        tagKey = "own_rows"
    )
}

/**
 * Türler aynı grafikte karışır: her ayın siparişi bir çubuk (`BarSeries`), üç aylık ortalaması bir çizgi
 * (`LineSeries`). Çubuğu olan grafikte her yerin bir bandı vardır ve çizgi bantların ortasından geçer. Sonra verilen
 * seri öncekinin üstüne çizilir: çizgiyi çubuklardan sonra ver.
 *
 * Tooltip yerin iki değerini birlikte yazar; lejantta çubuk bir yama, çizgi işaretli kısa bir çizgidir.
 */
@DemoExample(DemoComponent.Chart, "Çubukların üstünde bir çizgi", uses = ["HALF_YEAR"])
@Composable
internal fun ChartBarsAndLine() {
    PantrixChart(
        series = listOf(
            BarSeries("orders", "Sipariş", HALF_YEAR, x = { it.first }, y = { it.second }),
            LineSeries(
                key = "average",
                name = "Üç aylık ortalama",
                data = HALF_YEAR,
                x = { it.first },
                y = { it.third },
                marker = ChartMarker.Circle
            )
        ),
        description = "Aylara göre sipariş ve üç aylık ortalaması",
        tagKey = "bars_and_line"
    )
}

/**
 * İki türden değer tek grafikte: her ayın siparişi bir sayı, iade oranı bir pay. Aynı eksende çizilseler oran sıfıra
 * yapışırdı. `axis = ChartYAxis.Second` diyen seri ikinci eksenle okunur; o eksen grafiğin öbür yanında yazılır
 * (`secondYAxis`) ve işaretleri ilk eksenin kılavuz çizgilerinin üstünde durur.
 *
 * Her değer kendi ekseninin yazımıyla yazılır: tooltip'te sipariş bir sayı, oran bir yüzdedir; ekran okuyucu da öyle
 * söyler. `secondYAxis = null` ekseni çizmez, seri yine kendi ölçeğiyle durur.
 */
@DemoExample(DemoComponent.Chart, "İki eksen", uses = ["RETURNS"])
@Composable
internal fun ChartTwoAxes() {
    val strings = PantrixTheme.strings
    PantrixChart(
        series = listOf(
            BarSeries("orders", "Sipariş", RETURNS, x = { it.first }, y = { it.second }),
            LineSeries(
                key = "returned",
                name = "İade oranı",
                data = RETURNS,
                x = { it.first },
                y = { it.third },
                marker = ChartMarker.Circle,
                axis = ChartYAxis.Second
            )
        ),
        yAxis = ChartAxis(title = "Sipariş"),
        secondYAxis = ChartAxis(title = "İade oranı", format = { strings.percent(it, fractionDigits = 1) }),
        description = "Aylara göre sipariş sayısı ve iade oranı",
        tagKey = "two_axes"
    )
}

/**
 * Seriler bir şeye göre okunur: bir hedefe, olağan bir aralığa, bir kampanyanın aylarına. `marks`, grafiğin serilerin
 * yanında çizdiği işaretleri alır.
 *
 * - `ChartReferenceLine(y = …)` bir değerde çizim alanı boyunca bir çizgi, `ChartReferenceLine(x = …)` bir yerde
 *   yukarı doğru bir çizgidir.
 * - `ChartReferenceBand(y1 = …, y2 = …)` iki değerin, `ChartReferenceBand(x1 = …, x2 = …)` iki yerin arasında gölgeli
 *   bir banttır. Tek ucu verilen bant eksenin sonuna kadar gider.
 *
 * Çizgiler serilerin üstüne, bantlar arkasına çizilir; `inFront` bunu değiştirir. Bir değerdeki işaret eksenini
 * kendisini gösterecek kadar uzatır: buradaki hedef, ziyaretlerin hiçbirinin ulaşmadığı 450'de. Etiketi olan işaret,
 * ekran okuyucuya grafiğin açıklamasından sonra söylenir.
 *
 * İşaretin yazısı serilerin üstünde, tooltip renginde bir zeminin üstüne yazılır: bir çizginin ya da çubuğun üstünde
 * de okunur. `labelPosition` yazının işaret boyunca yerini söyler: çizginin yazısı kendiliğinden sonundadır, bandınki
 * başında. Burada "Olağan" bandın sonunda, "Yeni site" çizginin dibinde.
 *
 * Çizgilerin kalınlığı ve bantların tonu stilin: burada iki dp ve rengin beşte biri (`markLineWidth`,
 * `markBandAlpha`).
 */
@DemoExample(DemoComponent.Chart, "Hedef çizgisi ve bantlar", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartMarks() {
    val marks: List<ChartMark> = listOf(
        ChartReferenceBand(y1 = 200, y2 = 300, label = "Olağan", labelPosition = ChartMarkLabelPosition.End),
        ChartReferenceBand(x1 = "Haz", x2 = "Ağu", label = "Yaz kampanyası"),
        ChartReferenceLine(
            x = "Eki",
            label = "Yeni site",
            dash = ChartDash.Dotted,
            labelPosition = ChartMarkLabelPosition.Start
        ),
        ChartReferenceLine(y = 450, label = "Hedef", color = PantrixTheme.colors.success.color)
    )
    PantrixChart(
        series = listOf(LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop })),
        marks = marks,
        description = "Aylara göre masaüstü ziyaretleri",
        style = ChartStyle(markLineWidth = 2.dp, markBandAlpha = 0.2f),
        tagKey = "marks"
    )
}

/**
 * Bir eksen `ChartAxis` ile tarif edilir. Burada değerlerin ekseninin bir başlığı var ve değerlerini temanın
 * diliyle kısa yazıyor (`format`); yerlerin ekseninin de bir başlığı var.
 *
 * Çizgilerden oluşan bir grafiğin ekseni sıfırdan başlamaz: okunan, çizginin inişi ve çıkışıdır. `startFromZero`
 * ekseni sıfıra indirir; anahtarı çevir, aynı değerlerin iki eksende nasıl göründüğüne bak. Dolgulu bir serisi olan
 * grafik kendiliğinden sıfırdan başlar: bir alanın yüksekliği miktar olarak okunur.
 */
@DemoExample(DemoComponent.Chart, "Eksenler", uses = ["REVENUE"])
@Composable
internal fun ChartAxes() {
    var fromZero by remember { mutableStateOf(false) }
    val strings = PantrixTheme.strings
    PantrixSwitchButton(
        checked = fromZero,
        onCheckedChange = { fromZero = it },
        label = "Değerlerin ekseni sıfırdan başlasın",
        tagKey = "chart_from_zero"
    )
    PantrixChart(
        series = listOf(LineSeries("revenue", "Gelir", REVENUE, x = { it.first }, y = { it.second })),
        xAxis = ChartAxis(title = "2026"),
        yAxis = ChartAxis(title = "Gelir (TL)", startFromZero = fromZero, format = { strings.compact(it) }),
        description = "2026 yılının aylık geliri",
        tagKey = "axes"
    )
}

/**
 * Lejant grafiğin dört yanından birinde durur. Üstte ve altta kayıtlar bir satıra dizilir ve sığmazsa alt satıra
 * geçer; yanlarda alt alta dururlar. `alignment` lejantın kendi yanındaki yerini söyler.
 *
 * Her kayıt serisinin bir anahtarıdır: basınca seri grafikten çıkar ve eksen kalanlara göre yeniden kurulur, kayıt
 * soluk çizilerek yerinde kalır. Çıkan seri rengini korur; ötekilerin rengi de değişmez.
 */
@DemoExample(DemoComponent.Chart, "Lejantın yeri", uses = ["Visits", "VISITS", "LEGEND_PLACES"])
@Composable
internal fun ChartLegendPlace() {
    var place by remember { mutableStateOf(ChartLegendPosition.Top) }
    PantrixSegmentButton(
        options = LEGEND_PLACES,
        selected = place,
        onSelect = { place = it },
        fullWidth = false,
        tagKey = "legend_place"
    )
    PantrixChart(
        series = listOf(
            LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile }),
            LineSeries("tablet", "Tablet", VISITS, x = { it.month }, y = { it.tablet })
        ),
        legend = ChartLegend(position = place),
        description = "Aylara göre üç cihazın ziyaretleri",
        tagKey = "legend"
    )
}

/**
 * Tooltip iki türlü okur. `shared` açıkken gösterilen yerdeki bütün serilerin değerleri birlikte gelir: grafik bir
 * yerde böyle okunur ve parmağın nişan alması gerekmez. Kapalıyken tooltip yalnızca imlece en yakın serinin
 * değeridir; klavyede yukarı ve aşağı oklar bir serinin değerinden ötekine geçer.
 *
 * `crosshair` gösterilen yerden geçen çizgidir. Tooltip'in yerine `null` verilirse kart hiç gösterilmez; yer yine
 * işaretlenir ve grafiğin durumuna yazılır.
 */
@DemoExample(DemoComponent.Chart, "Tooltip: birlikte ya da tek tek", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartTooltipKinds() {
    var shared by remember { mutableStateOf(true) }
    var crosshair by remember { mutableStateOf(true) }
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixSwitchButton(
            checked = shared,
            onCheckedChange = { shared = it },
            label = "Seriler birlikte",
            tagKey = "tooltip_shared"
        )
        PantrixSwitchButton(
            checked = crosshair,
            onCheckedChange = { crosshair = it },
            label = "Yerden geçen çizgi",
            tagKey = "tooltip_crosshair"
        )
    }
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "desktop",
                name = "Masaüstü",
                data = VISITS,
                x = { it.month },
                y = { it.desktop },
                marker = ChartMarker.Circle
            ),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile }, marker = ChartMarker.Square)
        ),
        tooltip = ChartTooltip(shared = shared, crosshair = crosshair),
        description = "Aylara göre masaüstü ve mobil ziyaretler",
        tagKey = "tooltip"
    )
}

/**
 * Kartın içi ekranın olabilir: `content`, gösterilen yerdeki değerleri alır ve onlardan istediğini çizer. Burada
 * iki serinin değeri toplanıyor ve mobilin payı yüzde olarak yazılıyor; ikisi de temanın sayı biçimiyle.
 *
 * Kartın kendisi, dolgusu, kenarı ve yeri grafiğin kalır.
 */
@DemoExample(DemoComponent.Chart, "Kendi tooltip'in", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartOwnTooltip() {
    val strings = PantrixTheme.strings
    PantrixChart(
        series = listOf(
            LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile })
        ),
        tooltip = ChartTooltip(
            content = { points ->
                val total = points.sumOf { it.value }
                val mobile = points.firstOrNull { it.series == "mobile" }?.value ?: 0.0
                PantrixText(text = points.first().label, style = PantrixTheme.typography.footnote)
                PantrixText(text = "${strings.decimal(total)} ziyaret", style = PantrixTheme.typography.label)
                PantrixText(
                    text = "Mobilin payı ${strings.percent(mobile / total)}",
                    style = PantrixTheme.typography.caption,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        ),
        description = "Aylara göre toplam ziyaret ve mobilin payı",
        tagKey = "own_tooltip"
    )
}

/**
 * `ChartState` okuyucunun gizlediği serileri ve gösterdiği yeri tutar. Ekran onu `rememberChartState` ile kurup
 * grafiğe verirse ikisini de okur: alttaki satır gösterilen ayı durumdan yazıyor.
 *
 * Aynı durumu alan iki grafik birlikte davranır. Üsttekinde bir ayı göster: alttaki de aynı ayı işaretler.
 * Birinin lejantında gizlenen seri ötekinde de gizlenir, çünkü iki grafiğin serileri aynı anahtarları taşır.
 *
 * Durum ekrandan da yazılır: düğme `state.selection`'a `ChartSelection(x = "Mar")` verir ve iki grafik de Mart'ı
 * gösterir.
 */
@DemoExample(DemoComponent.Chart, "Durumu paylaşan iki grafik", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartSharedState() {
    val state = rememberChartState()
    PantrixChart(
        series = listOf(
            LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile })
        ),
        modifier = Modifier.height(200.dp),
        state = state,
        description = "Aylara göre ziyaretler",
        tagKey = "shared_visits"
    )
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "desktop",
                name = "Masaüstü",
                data = VISITS,
                x = { it.month },
                y = { it.desktop * 3 / 100 },
                fill = ChartFill.Solid
            ),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile * 2 / 100 }, fill = ChartFill.Solid)
        ),
        modifier = Modifier.height(160.dp),
        legend = null,
        state = state,
        description = "Aylara göre siparişler",
        tagKey = "shared_orders"
    )
    PantrixText(
        text = state.selection?.let { "Gösterilen ay: ${it.x}" } ?: "Bir ay gösterilmiyor",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
    PantrixButton(
        text = "Mart'ı göster",
        onClick = { state.selection = ChartSelection(x = "Mar") },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Small,
        tagKey = "show_march"
    )
}

/**
 * `onSelect`, basılan değeri verir: serisini, yerini, değerini ve grafiğin onu nasıl yazdığını. Bir değere bas ya
 * da klavyeyle bir yere gidip Enter'a bas: kartın altındaki satır basılanı yazar.
 *
 * Tooltip burada serileri ayırıyor (`shared = false`), böylece basılan, gösterilen serinin değeridir. Seriler
 * birlikte gösterilirken basılan, basışa en yakın serinin değeridir.
 */
@DemoExample(DemoComponent.Chart, "Bir değere basmak", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartPressed() {
    val report = LocalExampleEvents.current
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "desktop",
                name = "Masaüstü",
                data = VISITS,
                x = { it.month },
                y = { it.desktop },
                marker = ChartMarker.Circle
            ),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile }, marker = ChartMarker.Circle)
        ),
        tooltip = ChartTooltip(shared = false),
        description = "Aylara göre masaüstü ve mobil ziyaretler",
        onSelect = { point: ChartPoint -> report("${point.label}, ${point.name}: ${point.text}") },
        tagKey = "pressed"
    )
}

/**
 * Değeri olmayan bir satırda çizginin ne yapacağını `missing` söyler. Bu sensör Nisan'da ve Ağustos'ta ölçüm
 * vermedi. `Gap` çizgiyi orada keser: eksik olanın eksik olduğu görülür. `Connect` bir önceki noktadan bir
 * sonrakine sürer. `Zero` satırı sıfır sayar.
 *
 * Öncesinde ve sonrasında nokta olmayan bir değer, işareti verilmemiş olsa da bir noktayla çizilir: tek bir
 * noktadan geçen çizginin gösterecek bir şeyi yoktur.
 */
@DemoExample(DemoComponent.Chart, "Eksik değerler", uses = ["SENSOR", "MISSING_KINDS"])
@Composable
internal fun ChartMissingValues() {
    var missing by remember { mutableStateOf(ChartMissing.Gap) }
    PantrixSegmentButton(
        options = MISSING_KINDS,
        selected = missing,
        onSelect = { missing = it },
        fullWidth = false,
        tagKey = "missing"
    )
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "sensor",
                name = "Sıcaklık",
                data = SENSOR,
                x = { it.first },
                y = { it.second },
                marker = ChartMarker.Circle,
                missing = missing
            )
        ),
        description = "Sensörün aylık ortalama sıcaklığı",
        tagKey = "missing"
    )
}

/**
 * Değeri olmayan grafik, çizim alanının ortasına temanın sözünü ("Veri yok") yazar. `empty` o sözün yerine kendi
 * içeriğini koyar: burada ne olduğunu söyleyen bir satır ve verileri getiren bir düğme. Ekran okuyucuya da "Veri
 * yok" söylenmez; içerik kendini söyler. Değerler gelince içerik gider.
 */
@DemoExample(DemoComponent.Chart, "Boş grafik", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartWithNoData() {
    var loaded by remember { mutableStateOf(false) }
    PantrixChart(
        series = listOf(
            BarSeries(
                key = "desktop",
                name = "Masaüstü",
                data = if (loaded) VISITS.take(6) else emptyList(),
                x = { it.month },
                y = { it.desktop }
            )
        ),
        empty = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PantrixText(
                    text = "Bu dönemde ziyaret yok",
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
                PantrixButton(
                    text = "Örnek verileri yükle",
                    onClick = { loaded = true },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Small,
                    tagKey = "no_data_load"
                )
            }
        },
        description = "Masaüstü ziyaretleri",
        tagKey = "no_data"
    )
    if (loaded) {
        PantrixButton(
            text = "Verileri kaldır",
            onClick = { loaded = false },
            variant = ButtonVariant.Soft,
            size = ButtonSize.Small,
            tagKey = "no_data_clear"
        )
    }
}

/**
 * Doksan gün. Günlerin adları yan yana sığmaz; grafik onları bir kuralla atlar, her altıncı ya da her onuncu, ve
 * ekran döndükçe ya da pencere daralıp genişledikçe aynı kuralı yeniden kurar. Değerlerin hepsi yerinde durur:
 * parmakla ya da imleçle her günün değeri gösterilir.
 *
 * Çizgi yumuşak geçiyor (`ChartCurve.Smooth`): noktalarının arasında kalır, değerlerin sahip olmadığı bir tepe ya
 * da çukur göstermez.
 */
@DemoExample(DemoComponent.Chart, "Çok yer", uses = ["DAILY"])
@Composable
internal fun ChartManyPlaces() {
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "sessions",
                name = "Oturum",
                data = DAILY,
                x = { it.first },
                y = { it.second },
                curve = ChartCurve.Smooth,
                fill = ChartFill.Gradient
            )
        ),
        xAxis = ChartAxis(label = { "$it. gün" }),
        description = "Son doksan günün günlük oturum sayısı",
        tagKey = "many"
    )
}

/**
 * Yerleri an olan bir grafik: bir sunucunun bir gün içinde düzensiz aralıklarla ölçülen yanıt süresi. Satırların
 * `x`'i bir `kotlin.time.Instant` verdiği için grafik onları zamana göre dizer: sık ölçülen saatler sıkışık, seyrek
 * ölçülenler aralıklı durur, ve eksen ölçümlere değil yuvarlak saatlere işaretlenir.
 *
 * Çizgi ve bant da anlarda durur, bir satırın anı olsun olmasın: dağıtımın yapıldığı an ve bakım penceresi. Ölçümlerden
 * sonraki bir işaret, ertesi sabahki bakım, ekseni kendisine kadar uzatır; bir değer eksenini uzatan hedef çizgisi
 * gibi. Saatler UTC'ye göre okunuyor (`ChartTime`'ın `offset`'i); verilmezse cihazın saatiyle okunur.
 *
 * Anlar da uygulamanın kendi yazdığı gibi yazılıyor (`ChartTime`'ın `format`'ı): eksenin saat başı işaretleri "saat 14"
 * diye, bir ölçümün anı ipucunda dakikasıyla. `format`'a verilen `ChartTimeUnit` neyin yazıldığını söyler: eksenin
 * işaretleri aralarındaki birimle, bir yer ise yerlerin ayrıldığı en ince birimle sorulur.
 */
@DemoExample(DemoComponent.Chart, "Zaman ekseni", uses = ["RESPONSE_TIMES", "momentAt"])
@Composable
internal fun ChartTimeAxis() {
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "response",
                name = "Yanıt süresi (ms)",
                data = RESPONSE_TIMES,
                x = { momentAt(it.first) },
                y = { it.second },
                marker = ChartMarker.Circle
            )
        ),
        xAxis = ChartAxis(time = ChartTime(format = ::clockOfUtc, offset = { Duration.ZERO })),
        marks = listOf(
            ChartReferenceBand(x1 = momentAt("02:00"), x2 = momentAt("04:00"), label = "Bakım"),
            ChartReferenceLine(x = momentAt("13:20"), label = "Dağıtım"),
            ChartReferenceLine(x = Instant.parse("2026-10-14T03:00:00Z"), label = "Sonraki bakım")
        ),
        description = "Bir sunucunun bir gün içindeki yanıt süresi, ölçüldüğü anlarda",
        tagKey = "time"
    )
}

/**
 * `zoom = ChartZoom()` grafiğe yakından bakmayı açar: doksan günün bir kısmı çizim alanının tamamını doldurur ve geri
 * kalanı boyunca kaydırılır. Çizim alanının üstündeki düğmeler sırayla geri ve ileri kaydırır, uzaklaştırır,
 * yakınlaştırır ve bütün günleri geri getirir; yapacak işi olmayan düğme soluk durur.
 *
 * İki parmağını grafiğin üstünde aç, sonra birlikte kaydır; tek parmak yine bir günü gösterir. Bir fare bağlıysa
 * Ctrl basılıyken tekerleği çevir: imlecin altındaki gün yerinde kalır; yakınlaşınca grafiği sürükle. Klavyede
 * grafiğe gelip artı, eksi ve sıfıra bas: yakınlaşınca daha çok günün adı yazılacak yer bulur.
 */
@DemoExample(DemoComponent.Chart, "Yakınlaştırma", uses = ["DAILY"])
@Composable
internal fun ChartZoomed() {
    PantrixChart(
        series = listOf(
            LineSeries("sessions", "Oturum", DAILY, x = { it.first }, y = { it.second }, marker = ChartMarker.Circle)
        ),
        xAxis = ChartAxis(label = { "$it. gün" }),
        zoom = ChartZoom(),
        description = "Son doksan günün günlük oturum sayısı, yakından bakılabilir",
        tagKey = "zoomed"
    )
}

/**
 * Gezgin şeridi (`navigator = true`) çizim alanının altında durur ve bütün yerleri taşır: seriler üstünde küçük
 * çizilir, görünen kısım işaretlidir. İşaretli kısmı ortasından tutup sürükle; iki ucundaki tutamaklarla genişlet ya
 * da daralt; şeridin başka bir yerine bas, kısım oraya gelsin. Klavyede şeride gelince oklar kısmı kaydırır, Home ve
 * End başa ve sona götürür.
 *
 * Yerler burada an: altmış günün saatlik ölçümleri. Yakınlaştıkça eksenin işaretleri aylardan günlere, günlerden
 * saatlere iner. Ekran okuyucu şeridi "görünen aralık" olarak, görünen ilk ve son anla söyler.
 */
@DemoExample(DemoComponent.Chart, "Gezgin şeridi", uses = ["HOURLY", "HOURS", "A_DAY", "hourAt"])
@Composable
internal fun ChartNavigated() {
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "load",
                name = "Yük (%)",
                data = HOURLY,
                x = { hourAt(it.first) },
                y = { it.second },
                fill = ChartFill.Gradient
            )
        ),
        xAxis = ChartAxis(time = ChartTime(offset = { Duration.ZERO })),
        yAxis = ChartAxis(min = 0.0, max = 100.0),
        zoom = ChartZoom(navigator = true),
        description = "Bir sunucunun altmış gün boyunca saatlik yükü",
        tagKey = "navigated"
    )
}

/**
 * Aynı `ChartState`'i alan iki grafik birlikte yakınlaşır: görünen kısım durumda tutulur ve ikisi de onu gösterir.
 * Üstteki grafiği yakınlaştır ya da alttakinin gezgin şeridini sürükle: öteki de aynı günleri gösterir. Bir günü
 * göstermek de ortaktır.
 *
 * Düğmeler üstteki grafikte, şerit alttakinde: `ChartZoom(buttons = false, navigator = true)`. İki grafiğin yerleri
 * aynı olduğu için aynı kısım aynı günlerdir.
 */
@DemoExample(DemoComponent.Chart, "Birlikte yakınlaşan iki grafik", uses = ["DAILY", "CONVERSION"])
@Composable
internal fun ChartZoomedTogether() {
    val state = rememberChartState()
    PantrixChart(
        series = listOf(LineSeries("sessions", "Oturum", DAILY, x = { it.first }, y = { it.second })),
        modifier = Modifier.height(220.dp),
        xAxis = ChartAxis(label = { "$it. gün" }),
        zoom = ChartZoom(),
        state = state,
        description = "Son doksan günün günlük oturum sayısı",
        tagKey = "together_sessions"
    )
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "conversion",
                name = "Dönüşüm (%)",
                data = CONVERSION,
                x = { it.first },
                y = { it.second },
                fill = ChartFill.Solid
            )
        ),
        modifier = Modifier.height(220.dp),
        xAxis = ChartAxis(label = { "$it. gün" }),
        zoom = ChartZoom(buttons = false, navigator = true),
        state = state,
        description = "Son doksan günün günlük dönüşüm oranı",
        tagKey = "together_conversion"
    )
}

/**
 * Görünen kısmı ekran da söyler: `ChartState.zoomTo`, yerlerin başından sonuna sıfırdan bire iki pay alır,
 * `resetZoom` hepsini geri getirir. Buradaki üç seçenek grafiğin kendi düğmelerinin yerine geçiyor
 * (`ChartZoom(buttons = false)`); parmak, fare ve klavye yine çalışır.
 *
 * Durum okunur da: alttaki satır `state.window`'u yazıyor. Görünen kısım, gizlenen serilerle birlikte ekran
 * döndürülünce de korunur (`rememberChartState`).
 */
@DemoExample(DemoComponent.Chart, "Ekranın kendi düğmeleri", uses = ["DAILY", "DAYS", "SPANS"])
@Composable
internal fun ChartZoomFromScreen() {
    val state = rememberChartState()
    var span by remember { mutableIntStateOf(DAYS) }
    PantrixSegmentButton(
        options = SPANS,
        selected = span,
        onSelect = { days ->
            span = days
            // Günler grafiğin başından sonuna eşit aralıklarla durur: son `days` gün, sondan o kadar geride başlar.
            if (days == DAYS) state.resetZoom() else state.zoomTo(1f - (days - 1f) / (DAYS - 1f), 1f)
        },
        fullWidth = false,
        tagKey = "zoom_span"
    )
    PantrixChart(
        series = listOf(
            LineSeries("sessions", "Oturum", DAILY, x = { it.first }, y = { it.second }, marker = ChartMarker.Circle)
        ),
        xAxis = ChartAxis(label = { "$it. gün" }),
        zoom = ChartZoom(buttons = false),
        state = state,
        description = "Son doksan günün günlük oturum sayısı",
        tagKey = "zoom_from_screen"
    )
    val from = (state.window.start * PERCENT).toInt()
    val to = (state.window.endInclusive * PERCENT).toInt()
    PantrixText(
        text = if (state.zoomed) "Görünen kısım: %$from – %$to" else "Bütün günler görünüyor",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Elli bin nokta: bir sensörün otuz beş gün boyunca dakikada bir ölçtüğü değer. Çizim alanı birkaç yüz piksel
 * genişliğinde olduğu için çizgi her piksel kolonunun ilk, en yüksek, en düşük ve son noktasından geçer: ekrandaki
 * çizgi bütün noktalardan geçenle aynı pikselleri boyar, tepeler ve çukurlar kaybolmaz.
 *
 * Yakınlaştır: yalnızca görünen dakikalar çizilir, ve piksel başına iki noktadan aza inince her nokta kendisi
 * çizilir. `closest` grafiğe en çok ne kadar yakından bakılacağını söyler: burada bin kat, yani elli dakika.
 *
 * "LTTB ile seyrelt" (`ChartDecimation(algorithm = ChartDecimationAlgorithm.Lttb)`) çizgiyi piksel başına bir noktadan
 * geçirir ve şeklini korur; tutulan iki nokta arasında kalan bir dakikalık titreme çizilmez, çizgi daha yumuşak
 * görünür. "Eksen görünen kısma otursun" (`ChartZoom(fitValues = true)`) yakınlaşınca değer eksenini yalnızca
 * görünen dakikalara göre kurar: birkaç saatin bir iki derecelik değişimi çizim alanını doldurur. Kapalıyken eksen
 * bütün günlere göre kalır ve kaydırırken oynamaz.
 */
@DemoExample(DemoComponent.Chart, "On binlerce nokta", uses = ["MINUTES", "MANY_MINUTES", "A_DAY", "minuteAt", "wave"])
@Composable
internal fun ChartManyPoints() {
    var lttb by remember { mutableStateOf(false) }
    var fit by remember { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = lttb,
        onCheckedChange = { lttb = it },
        label = "LTTB ile seyrelt",
        tagKey = "many_points_lttb"
    )
    PantrixSwitchButton(
        checked = fit,
        onCheckedChange = { fit = it },
        label = "Eksen görünen kısma otursun",
        tagKey = "many_points_fit"
    )
    PantrixChart(
        series = listOf(
            LineSeries("temperature", "Sıcaklık (°C)", MINUTES, x = { minuteAt(it.first) }, y = { it.second })
        ),
        xAxis = ChartAxis(time = ChartTime(offset = { Duration.ZERO })),
        zoom = ChartZoom(closest = 1000f, navigator = true, fitValues = fit),
        decimation = ChartDecimation(
            algorithm = if (lttb) ChartDecimationAlgorithm.Lttb else ChartDecimationAlgorithm.MinMax
        ),
        description = "Bir sensörün otuz beş gün boyunca dakikada bir ölçtüğü sıcaklık",
        tagKey = "many_points"
    )
}

/**
 * `export = ChartExport(...)` grafiğin düğmelerinin arasına bir dışa aktarma düğmesi koyar. Bas ve türü seç: grafik
 * dosyayı üretir ve `onExport`'a verir. Dosyanın nereye gideceği uygulamanındır: bu örnek adını, türünü ve boyunu
 * söyler, PNG ise resmi altında geri gösterir, ve "Dosyayı kaydet" onu sistemin yeni belge penceresiyle kaydettirir
 * (`rememberFileSaver`).
 *
 * Dosya grafiği ekrandaki hâliyle gösterir: lejanttan bir seriyi çıkar ve yeniden dışa aktar. Gösterilen yer ve
 * tooltip'i dosyada yoktur; lejant çizimin altında durur. SVG ve PDF her boyutta keskindir ve birkaç kilobayttır.
 */
@DemoExample(DemoComponent.Chart, "Dışa aktarma", uses = ["Visits", "VISITS", "KILOBYTE", "toImageBitmap"])
@Composable
internal fun ChartExported() {
    var file by remember { mutableStateOf<ChartExportFile?>(null) }
    val saver = rememberFileSaver()
    PantrixChart(
        series = listOf(
            LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }, fill = ChartFill.Gradient),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile }, dash = ChartDash.Dashed)
        ),
        export = ChartExport(fileName = "ziyaretler") { file = it },
        description = "Aylara göre masaüstü ve mobil ziyaretler",
        tagKey = "exported"
    )
    val made = file
    PantrixText(
        text = made?.let { "${it.name} · ${it.mimeType} · ${it.bytes.size / KILOBYTE + 1} KB" }
            ?: "Henüz bir dosya üretilmedi",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
    if (made != null) {
        PantrixButton(
            text = "Dosyayı kaydet",
            onClick = { saver.save(PantrixFile(made.name, made.bytes, made.mimeType)) {} },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "exported_save"
        )
    }
    if (made != null && made.format == ChartExportFormat.Png) {
        val picture = remember(made) { made.bytes.toImageBitmap() }
        PantrixImage(
            bitmap = picture,
            modifier = Modifier.fillMaxWidth().aspectRatio(picture.width.toFloat() / picture.height),
            contentDescription = "Üretilen resim"
        )
    }
}

/**
 * Tek bir tür verilince düğme seçim açmaz: basınca o dosyayı üretir. Burada yalnızca PNG, dp başına üç pikselle
 * (`scale = 3f`) ve beyaz bir zeminde (`background`); zemin verilmezse temanın zeminidir, koyu temada koyu.
 *
 * Grafik yakınlaştırılabiliyor: yakınlaş ve dışa aktar. Dosyaya görünen kısım çıkar, gezgin şeridi ve düğmeler
 * çıkmaz. Üretilen resim altta gösteriliyor; grafiğin çevresindeki boşluk dosyanın kendi payıdır (`padding`).
 */
@DemoExample(DemoComponent.Chart, "Görünen kısım, tek tür", uses = ["DAILY", "toImageBitmap"])
@Composable
internal fun ChartExportedPart() {
    var picture by remember { mutableStateOf<ImageBitmap?>(null) }
    val state = rememberChartState()
    // Grafik son otuz altı günü göstererek açılır.
    LaunchedEffect(state) { state.zoomTo(start = 0.6f, end = 1f) }
    PantrixChart(
        series = listOf(BarSeries("sessions", "Oturum", DAILY, x = { it.first }, y = { it.second })),
        xAxis = ChartAxis(label = { "$it. gün" }),
        zoom = ChartZoom(navigator = true),
        export = ChartExport(
            formats = listOf(ChartExportFormat.Png),
            fileName = "oturumlar",
            scale = 3f,
            background = Color.White
        ) { picture = it.bytes.toImageBitmap() },
        state = state,
        description = "Son doksan günün günlük oturum sayısı, dışa aktarılabilir",
        tagKey = "exported_part"
    )
    picture?.let { made ->
        PantrixImage(
            bitmap = made,
            modifier = Modifier.fillMaxWidth().aspectRatio(made.width.toFloat() / made.height),
            contentDescription = "Üretilen resim"
        )
    }
}

/**
 * Renk körlüğü için desenler (`ChartStyle(patterns = true)`): ilk seri düz kalır, ötekilerin çubuklarına sırayla bir
 * desen oyulur ve çizgiler sırayla kesik ve noktalı çizilir; lejant ve tooltip aynı deseni gösterir. Anahtarı kapat:
 * desenler gider, seriler yalnızca renkleriyle ayrılır.
 *
 * Bir seri kendi desenini `pattern` ile söyleyebilir (`ChartPattern`); söylenen desen anahtar kapalıyken de çizilir:
 * burada tabletin çubuklarındaki noktalar.
 */
@DemoExample(DemoComponent.Chart, "Renk körlüğü için desenler", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartPatterns() {
    var patterns by remember { mutableStateOf(true) }
    val half = VISITS.take(6)
    PantrixSwitchButton(
        checked = patterns,
        onCheckedChange = { patterns = it },
        label = "Desenler",
        tagKey = "chart_patterns"
    )
    PantrixChart(
        series = listOf(
            BarSeries("desktop", "Masaüstü", half, x = { it.month }, y = { it.desktop }),
            BarSeries("mobile", "Mobil", half, x = { it.month }, y = { it.mobile }),
            BarSeries("tablet", "Tablet", half, x = { it.month }, y = { it.tablet }, pattern = ChartPattern.Dots)
        ),
        description = "İlk altı ayın cihaza göre ziyaretleri, desenli çubuklarla",
        style = ChartStyle(patterns = patterns),
        tagKey = "patterns"
    )
    PantrixChart(
        series = listOf(
            LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile }),
            LineSeries("tablet", "Tablet", VISITS, x = { it.month }, y = { it.tablet })
        ),
        description = "Aylara göre cihazların ziyaretleri, sırayla kesik çizgilerle",
        style = ChartStyle(patterns = patterns),
        tagKey = "patterns_lines"
    )
}

/**
 * Bir grafiğin kendi renkleri ve ölçüleri. `ChartColors.series` serilere sırayla dağıtılan renklerdir; burada
 * temanın grafik renkleri yerine paletten iki mor. Kılavuz çizgileri de bu grafikte daha soluk.
 *
 * `ChartStyle` ölçüleri verir: çizgi daha kalın, işaretler daha büyük. Verilmeyen alan temanınki kalır. Bütün
 * grafikler için aynı şey temaya verilir: renkler `PantrixColors.chart` ile, ölçüler temanın `styles`'ı ile.
 */
@DemoExample(DemoComponent.Chart, "Kendi renklerin ve ölçülerin", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartOwnLook() {
    val dark = LocalDemoDarkTheme.current
    val violet = PantrixPalette.Violet
    val pink = PantrixPalette.Pink
    PantrixChart(
        series = listOf(
            LineSeries(
                key = "desktop",
                name = "Masaüstü",
                data = VISITS,
                x = { it.month },
                y = { it.desktop },
                marker = ChartMarker.Diamond
            ),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile }, marker = ChartMarker.Triangle)
        ),
        description = "Aylara göre masaüstü ve mobil ziyaretler",
        style = ChartStyle(lineWidth = 3.dp, markerSize = 10.dp),
        colors = ChartColors(
            series = if (dark) listOf(violet.shade400, pink.shade300) else listOf(violet.shade600, pink.shade500),
            grid = PantrixTheme.colors.divider.copy(alpha = 0.5f)
        ),
        tagKey = "own_look"
    )
}

/**
 * İki haftanın günlük siparişleri: hafta içi ve hafta sonu, üst üste. Her günün numarasının altında haftanın günü
 * daha küçük yazılır, hafta sonunun günleri çubuklarının renginde (`placeLabel`, `ChartPlaceLabel`). İki satırlı ad
 * tek bir yer sayılır: grafik daraldığında günler her ikinci, her üçüncü yazılır ya da eğik, tek satırda yazılır.
 * Bir güne dokun: tooltip günü haftanın günüyle birlikte yazar.
 */
@DemoExample(DemoComponent.Chart, "Günler ve haftanın günü", uses = ["DayOfOrders", "TWO_WEEKS"])
@Composable
internal fun ChartPlaceLabels() {
    val weekend = PantrixTheme.colors.chart[2]
    PantrixChart(
        series = listOf(
            BarSeries("weekdays", "Hafta içi", TWO_WEEKS, x = { it.day }, y = { it.weekday }, stack = "days"),
            BarSeries(
                key = "weekends",
                name = "Hafta sonu",
                data = TWO_WEEKS,
                x = { it.day },
                y = { it.weekend },
                color = weekend,
                stack = "days"
            )
        ),
        xAxis = ChartAxis(
            placeLabel = { place ->
                val day = TWO_WEEKS.first { it.day == place }
                ChartPlaceLabel(
                    text = day.day.toString(),
                    secondLine = day.name,
                    color = if (day.weekend != null) weekend else Color.Unspecified
                )
            }
        ),
        description = "İki haftanın günlük siparişleri, hafta içi ve hafta sonu",
        tagKey = "place_labels"
    )
}

/**
 * Basılan yerin kartı açık kalır (`ChartTooltip(pin = true)`). Başka bir aya dokununca kart oraya geçer; başındaki
 * kapatma düğmesi ya da ikinci bir dokunuş onu kapatır. Bir fare bağlıyken imleci başka bir aya götürmek ya da
 * grafikten çıkarmak kartı yerinden oynatmaz. Grafik mart ayı açık başlar: ekran `ChartState.selection`'ı kendisi
 * seçti.
 */
@DemoExample(DemoComponent.Chart, "Basılınca açık kalan tooltip", uses = ["Visits", "VISITS"])
@Composable
internal fun ChartPinnedTooltip() {
    val state = rememberChartState()
    LaunchedEffect(state) { state.selection = ChartSelection("Mar") }
    PantrixChart(
        series = listOf(
            LineSeries("desktop", "Masaüstü", VISITS, x = { it.month }, y = { it.desktop }),
            LineSeries("mobile", "Mobil", VISITS, x = { it.month }, y = { it.mobile })
        ),
        tooltip = ChartTooltip(pin = true),
        state = state,
        description = "Aylara göre masaüstü ve mobil ziyaretler",
        tagKey = "pinned"
    )
}

/** Bir günün siparişleri: hafta içiyse `weekday`'de, hafta sonuysa `weekend`'de. */
private data class DayOfOrders(
    val day: Int,
    val name: String,
    val weekday: Int?,
    val weekend: Int?
)

/** İki hafta, on ikinci günden başlayarak: on altısı ve on yedisi, yirmi üçü ve yirmi dördü hafta sonu. */
private val TWO_WEEKS = listOf("SAL", "ÇAR", "PER", "CUM", "CMT", "PAZ", "PZT").let { names ->
    (0 until 14).map { index ->
        val name = names[index % 7]
        val orders = 80 + (index * 37) % 41
        val weekend = name == "CMT" || name == "PAZ"
        DayOfOrders(12 + index, name, weekday = orders.takeUnless { weekend }, weekend = orders.takeIf { weekend })
    }
}

/** Bir ayın ziyaretleri, cihaza göre. */
private data class Visits(
    val month: String,
    val desktop: Int,
    val mobile: Int,
    val tablet: Int
)

/** Örneklerin ziyaretleri: bir yılın on iki ayı. */
private val VISITS = listOf(
    Visits("Oca", desktop = 186, mobile = 80, tablet = 40),
    Visits("Şub", desktop = 305, mobile = 200, tablet = 62),
    Visits("Mar", desktop = 237, mobile = 120, tablet = 58),
    Visits("Nis", desktop = 173, mobile = 190, tablet = 51),
    Visits("May", desktop = 209, mobile = 130, tablet = 66),
    Visits("Haz", desktop = 214, mobile = 140, tablet = 70),
    Visits("Tem", desktop = 280, mobile = 170, tablet = 76),
    Visits("Ağu", desktop = 310, mobile = 210, tablet = 83),
    Visits("Eyl", desktop = 268, mobile = 232, tablet = 90),
    Visits("Eki", desktop = 342, mobile = 250, tablet = 96),
    Visits("Kas", desktop = 390, mobile = 286, tablet = 91),
    Visits("Ara", desktop = 420, mobile = 301, tablet = 120)
)

/** Yılın ölçülen satışları: Eylül'e kadar. */
private val MEASURED = listOf(
    "Oca" to 42,
    "Şub" to 48,
    "Mar" to 45,
    "Nis" to 57,
    "May" to 61,
    "Haz" to 58,
    "Tem" to 66,
    "Ağu" to 71,
    "Eyl" to 69
)

/** Tahmin: ölçümün bittiği aydan yıl sonuna. */
private val FORECAST = listOf("Eyl" to 69, "Eki" to 74, "Kas" to 80, "Ara" to 88)

/** Bir yarıyılın aylık siparişi, ve o ayla önceki iki ayın ortalaması. */
private val HALF_YEAR = listOf(
    Triple("Oca", 310, 298),
    Triple("Şub", 285, 302),
    Triple("Mar", 342, 312),
    Triple("Nis", 398, 342),
    Triple("May", 371, 370),
    Triple("Haz", 426, 398)
)

/** Bir yarıyılın aylık siparişi ve o ayın iade oranı. */
private val RETURNS = listOf(
    Triple("Oca", 310, 0.042),
    Triple("Şub", 285, 0.051),
    Triple("Mar", 342, 0.038),
    Triple("Nis", 398, 0.036),
    Triple("May", 371, 0.047),
    Triple("Haz", 426, 0.031)
)

/** Bir yılın aylık geliri. */
private val REVENUE = listOf(
    "Oca" to 1_240_000,
    "Şub" to 1_310_000,
    "Mar" to 1_285_000,
    "Nis" to 1_420_000,
    "May" to 1_390_000,
    "Haz" to 1_510_000,
    "Tem" to 1_640_000,
    "Ağu" to 1_585_000,
    "Eyl" to 1_720_000,
    "Eki" to 1_790_000,
    "Kas" to 1_865_000,
    "Ara" to 1_950_000
)

/** Bir sensörün aylık ortalaması: iki ay ölçüm yok. */
private val SENSOR: List<Pair<String, Double?>> = listOf(
    "Oca" to 4.5,
    "Şub" to 6.1,
    "Mar" to 9.8,
    "Nis" to null,
    "May" to 18.2,
    "Haz" to 23.4,
    "Tem" to 26.9,
    "Ağu" to null,
    "Eyl" to 21.3,
    "Eki" to 15.6,
    "Kas" to 10.2,
    "Ara" to 5.9
)

private const val DAYS = 90
private const val BASE = 320
private const val GROWTH = 3

/** Haftanın yedi gününün ortalamadan farkı: hafta sonu düşer. */
private val WEEK = listOf(40, 62, 55, 70, 48, -90, -120)

/** Doksan günün oturum sayıları: haftalık bir dalga ve yavaş bir artış. */
private val DAILY: List<Pair<Int, Int>> = List(DAYS) { day ->
    (day + 1) to BASE + day * GROWTH + WEEK[day % WEEK.size]
}

/** Doksan günün dönüşüm oranı, yüzde olarak: oturumların tersine, hafta sonu yükselir. */
private val CONVERSION: List<Pair<Int, Double>> = List(DAYS) { day ->
    (day + 1) to 3.2 - WEEK[day % WEEK.size] / 100.0 + day / 120.0
}

/** Grafiğin son kaç gününün görüneceği. */
private val SPANS = listOf(
    SegmentOption(value = DAYS, label = "Tümü", tagKey = "all"),
    SegmentOption(value = 30, label = "Son 30 gün", tagKey = "month"),
    SegmentOption(value = 7, label = "Son 7 gün", tagKey = "week")
)

private const val PERCENT = 100

/** Bir kilobayt. */
private const val KILOBYTE = 1024

private const val HOURS = 24 * 60
private const val A_DAY = 24

/** Bir sunucunun altmış gün boyunca saatlik yükü, yüzde olarak: gün içinde bir dalga, hafta sonu daha az. */
private val HOURLY: List<Pair<Int, Int>> = List(HOURS) { hour ->
    val weekend = (hour / A_DAY) % WEEK.size >= WEEK.size - 2
    hour to (if (weekend) 36 else 52) + (wave(hour, A_DAY) * 26).toInt() + hour * 7 % 9
}

/** 15 Ağustos 2026'dan [hour] saat sonraki an, UTC'ye göre. */
private fun hourAt(hour: Int): Instant = Instant.parse("2026-08-15T00:00:00Z") + hour.hours

private const val MANY_MINUTES = 50_000

/** Bir sensörün dakikada bir ölçtüğü sıcaklık: günlük bir dalga, yavaş bir kayma ve ölçümün titremesi. */
private val MINUTES: List<Pair<Int, Double>> by lazy {
    List(MANY_MINUTES) { minute ->
        minute to 18.0 + wave(minute, A_DAY * 60) * 6.0 + minute / 20_000.0 + (minute * 7919 % 41 - 20) / 25.0
    }
}

/** 8 Eylül 2026'dan [minute] dakika sonraki an, UTC'ye göre. */
private fun minuteAt(minute: Int): Instant = Instant.parse("2026-09-08T00:00:00Z") + minute.minutes

/** [period] adımda bir tam dönen dalganın [step] adımındaki yüksekliği: eksi birden bire. */
private fun wave(
    step: Int,
    period: Int
): Double = sin(step * 2 * PI / period)

private val LEGEND_PLACES = listOf(
    SegmentOption(value = ChartLegendPosition.Top, label = "Üstte", tagKey = "top"),
    SegmentOption(value = ChartLegendPosition.Bottom, label = "Altta", tagKey = "bottom"),
    SegmentOption(value = ChartLegendPosition.Start, label = "Başta", tagKey = "start"),
    SegmentOption(value = ChartLegendPosition.End, label = "Sonda", tagKey = "end")
)

private val MISSING_KINDS = listOf(
    SegmentOption(value = ChartMissing.Gap, label = "Boşluk", tagKey = "gap"),
    SegmentOption(value = ChartMissing.Connect, label = "Birleştir", tagKey = "connect"),
    SegmentOption(value = ChartMissing.Zero, label = "Sıfır say", tagKey = "zero")
)

/** Bir sunucunun 13 Ekim 2026'daki yanıt süresi: ölçümün saati (UTC) ve milisaniye olarak süre. */
private val RESPONSE_TIMES = listOf(
    "00:10" to 182,
    "01:40" to 176,
    "02:30" to 240,
    "03:30" to 262,
    "05:00" to 190,
    "08:00" to 205,
    "09:00" to 231,
    "09:30" to 248,
    "10:00" to 236,
    "10:30" to 259,
    "11:00" to 244,
    "12:00" to 228,
    "13:00" to 252,
    "13:30" to 171,
    "14:00" to 158,
    "15:00" to 149,
    "17:30" to 144,
    "21:00" to 139,
    "23:30" to 133
)

/** 13 Ekim 2026'nın, UTC'ye göre [time] saatindeki anı. */
private fun momentAt(time: String): Instant = Instant.parse("2026-10-13T$time:00Z")

/** A moment of the response chart by the clock of UTC: a mark of an hour or more by its hour, a place to its minute. */
private fun clockOfUtc(moment: Instant, unit: ChartTimeUnit): String {
    val minute = moment.epochSeconds.floorDiv(SECONDS_IN_A_MINUTE).mod(MINUTES_IN_A_DAY)
    val hour = (minute / MINUTES_IN_AN_HOUR).toString().padStart(2, '0')
    val ofTheHour = (minute % MINUTES_IN_AN_HOUR).toString().padStart(2, '0')
    return if (unit >= ChartTimeUnit.Hour) "saat $hour" else "$hour:$ofTheHour"
}

private const val SECONDS_IN_A_MINUTE = 60
private const val MINUTES_IN_AN_HOUR = 60
private const val MINUTES_IN_A_DAY = 24 * 60

/** Grafiğin ürettiği bir PNG'nin baytlarından ekranda gösterilecek resim: Android'in kendi çözücüsüyle. */
private fun ByteArray.toImageBitmap(): ImageBitmap = BitmapFactory.decodeByteArray(this, 0, size).asImageBitmap()
