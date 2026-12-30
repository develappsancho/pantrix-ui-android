package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMarkLabelPosition
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir kez verilen satırlardan bir çubuk grafiği: satırların adını verdiği her yerde, satırlardan okunan her değer
 * için bir çubuk. Yer yer karşılaştırılan miktarlar içindir: ayların satışı, kanalların payı.
 *
 * Serilerinin hepsi çubuk olan ve hepsi aynı satırlardan okunan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler,
 * lejant, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
 *
 * - **Yan yana ya da yığılı.** Bir yerin çubukları yan yana durur; `stacking` ile üst üste biner, `values`'ın
 *   sırasıyla. Yan yana, her yerde karşılaştırılan birkaç değere uyar; yığılı, bir bütünün parçalarına: bütün de
 *   okunur. Yığının tooltip'i değerlerin ardından toplamı yazar. `ChartStyle.stackGap` parçaların arasına boşluk
 *   koyar: renkleri ayırt edemeyen bir göz de onları ayırır.
 * - **Paylar.** `stacking = ChartStacking.Percent` her yığını yüzde yüz sayar: bütün değil, parçaların payı
 *   okunur. Eksen yüzde yazar, tooltip her değerin yanına payını ekler, etiket payı yazar.
 * - **Sıfır.** Çubuk grafiğinin değer ekseni sıfırdan başlar: bir çubuğun boyu miktar olarak okunur. Sıfırın
 *   altındaki değer sıfırdan aşağı iner; yığında, aşağı inen ötekilerin altına.
 * - **Bant.** Her yerin, grafiğin genişliğinden bir bandı vardır ve çubukları o bandın ortasında durur. Bir çubuk,
 *   ne kadar yeri olursa olsun belli bir genişliği aşmaz (`ChartStyle.barMaxWidth`); dar yerde çubuklar incelir.
 * - **Yatay.** `orientation = ChartOrientation.Horizontal` yerleri grafiğin yanından aşağı dizer, çubuklar soldan
 *   (sağdan sola okunan dilde sağdan) uzanır: bir sıralama ya da uzun adlı yerler için. Her ad kendi satırında, yatay
 *   yazılır; kutunun üçte birinden geniş ad kısaltılır. Değerler grafiğin altına, ikinci eksen üstüne yazılır. Oklardan
 *   aşağı ve yukarı yerler arasında, sağa ve sola değerler arasında gezer. Yakından bakılan yatay grafik (`zoom`)
 *   yerlerinde yukarı ve aşağı gider; gezgin şeridi grafiğin yanında, çizgilerin bittiği tarafta dikey durur.
 * - **Gösterilen yer.** İmlecin ya da parmağın altındaki yerin bandı gölgelenir ve tooltip o yerin değerlerini
 *   gösterir. Tooltip serileri ayırıyorsa (`shared = false`) imlecin üstündeki çubuğun çevresine bir halka çizilir.
 * - **Çizgiyle birlikte.** Çubukların üstünde bir çizgi isteyen grafik bir `PantrixChart`'tır: her çubuk dizisi için
 *   bir `BarSeries`, çizgi için bir `LineSeries` alır. Örneği "Chart" sayfasındadır.
 * - **Değer etiketleri.** `labels` değerleri çubukların ucuna, yığılı çubuklarda içine yazar; `position` başka bir
 *   yer söyler, `total` yığının toplamını ucunun ötesine yazar. Yeri olmayan etiket atlanır.
 * - **İşaretler.** `marks` bir hedef çizgisini ya da bir aralığın bandını çizer; "Chart" sayfasında anlatıldığı
 *   gibidir.
 * - **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`.
 */
@DemoPage(
    DemoComponent.BarChart,
    api = [
        "PantrixBarChart",
        "ChartValue",
        "BarSeries",
        "ChartDataLabels",
        "ChartDataLabelPosition",
        "ChartStacking",
        "ChartOrientation"
    ]
)
internal object BarChartDemo

/**
 * En yalın hâli: satırlar, satırın yerini veren `x` ve tek bir değer. Tek serili grafiğin lejantı yoktur.
 *
 * Bir aya dokun ya da imleci üstüne getir: ayın bandı gölgelenir ve tooltip o ayın satışını yazar.
 */
@DemoExample(DemoComponent.BarChart, "Tek bir miktar", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartPlain() {
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(ChartValue("online", "İnternet") { it.online }),
        description = "Aylara göre internet satışı",
        tagKey = "plain"
    )
}

/**
 * Üç satış kanalı, her ay yan yana: her ayda hangisinin önde olduğu okunur. Anahtarı çevir: çubuklar üst üste biner
 * (`stacking`) ve her ayın toplamı da okunur; kanalların payı renklerden görülür. Parçaların arasında 2dp boşluk var
 * (`ChartStyle.stackGap`): verilmezse birbirine değerler.
 *
 * Lejanttaki bir ada bas: kanal çıkar, kalan çubuklar genişler ya da yığın alçalır.
 */
@DemoExample(DemoComponent.BarChart, "Yan yana ya da yığılı", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartStacked() {
    var stacked by remember { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = stacked,
        onCheckedChange = { stacked = it },
        label = "Üst üste",
        tagKey = "bar_stacked"
    )
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("stores", "Mağazalar") { it.stores },
            ChartValue("partners", "Bayiler") { it.partners }
        ),
        stacking = if (stacked) ChartStacking.Normal else null,
        style = ChartStyle(stackGap = 2.dp),
        description = "Aylara göre üç kanalın satışı",
        tagKey = "stacked"
    )
}

/**
 * Sıfırın iki yanında değerler: bir ayın kârı ya da zararı. Kâr sıfırdan yukarı, zarar sıfırdan aşağı iner; sıfırda
 * bir çizgi çizilir. Değerler kısa yazılıyor (`format`).
 */
@DemoExample(DemoComponent.BarChart, "Sıfırın altına inen değerler", uses = ["BALANCE"])
@Composable
internal fun BarChartBelowZero() {
    val strings = PantrixTheme.strings
    PantrixBarChart(
        data = BALANCE,
        x = { it.first },
        values = listOf(ChartValue("balance", "Kâr") { it.second }),
        yAxis = ChartAxis(format = { strings.compact(it) }),
        description = "Aylara göre kâr ve zarar",
        tagKey = "below_zero"
    )
}

/**
 * Tooltip serileri ayırıyor (`shared = false`): imlecin ya da parmağın altındaki çubuk bir halkayla işaretlenir ve
 * tooltip yalnızca onun değerini yazar. Bağlı bir klavyede yukarı ve aşağı oklar bir çubuktan ötekine geçer. Bir
 * çubuğa bas: alttaki satır basılanı yazar.
 */
@DemoExample(DemoComponent.BarChart, "Tek tek okunan çubuklar", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartOneByOne() {
    var pressed by remember { mutableStateOf<String?>(null) }
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("stores", "Mağazalar") { it.stores }
        ),
        tooltip = ChartTooltip(shared = false),
        onSelect = { pressed = "${it.label}, ${it.name}: ${it.text}" },
        description = "Aylara göre internet ve mağaza satışı",
        tagKey = "one_by_one"
    )
    PantrixText(text = pressed ?: "Bir çubuğa bas")
}

/**
 * Otuz gün. Her günün bandı dardır ve çubuklar ona göre incelir; günlerin adları bir kuralla atlanır. Değerlerin
 * hepsi yerinde durur: parmakla ya da imleçle her günün değeri gösterilir.
 */
@DemoExample(DemoComponent.BarChart, "Çok yer", uses = ["DAYS"])
@Composable
internal fun BarChartManyPlaces() {
    PantrixBarChart(
        data = DAYS,
        x = { it.first },
        values = listOf(ChartValue("orders", "Sipariş") { it.second }),
        xAxis = ChartAxis(label = { "$it. gün" }),
        description = "Son otuz günün günlük sipariş sayısı",
        tagKey = "many_places"
    )
}

/**
 * Uzun adlı yerler: bir mağazanın en çok satan sekiz ürünü. Adlar yan yana sığmayınca, eğik yazıldıklarında daha
 * çoğu sığıyorsa sekizde bir tur eğik yazılır ve uçları yerlerinin altında durur; eğik de sığmayan olursa yine her
 * ikinci, her üçüncü yazılır. İlk ve son ad hep yazılır. Çok uzun bir ad, grafiğin yüksekliğinin üçte birinden aşağı
 * inmeyecek kadar, kutunun kenarına gelen ad da kutuda kalacak kadar kısaltılır. Kısa adlar düz kalır.
 */
@DemoExample(DemoComponent.BarChart, "Uzun adlar", uses = ["BEST_SELLERS"])
@Composable
internal fun BarChartLongNames() {
    PantrixBarChart(
        data = BEST_SELLERS,
        x = { it.first },
        values = listOf(ChartValue("sold", "Satış (adet)") { it.second }),
        description = "En çok satan sekiz ürünün bu ayki satışı",
        tagKey = "long_names"
    )
}

/**
 * Aynı sekiz ürün, yatay çubuklarla (`orientation = ChartOrientation.Horizontal`): adlar grafiğin yanında, her biri
 * kendi satırında, yatay yazılır; çubuklar soldan uzanır ve değerleri uçlarına yazılır (`labels`). Hedef çizgisi
 * (`marks`) değer ekseninde durduğu için grafiği yukarıdan aşağı keser.
 *
 * Bir ürüne dokun ya da imleci üstüne getir: satırı gölgelenir ve tooltip değerini yazar. Bağlı bir klavyede grafiğe
 * gelince aşağı ve yukarı oklar ürünler arasında gezer.
 */
@DemoExample(DemoComponent.BarChart, "Yatay çubuklar", uses = ["BEST_SELLERS"])
@Composable
internal fun BarChartHorizontal() {
    PantrixBarChart(
        data = BEST_SELLERS,
        x = { it.first },
        values = listOf(ChartValue("sold", "Satış (adet)") { it.second }),
        orientation = ChartOrientation.Horizontal,
        labels = ChartDataLabels(),
        marks = listOf(ChartReferenceLine(y = 300, label = "Hedef")),
        description = "En çok satan sekiz ürünün bu ayki satışı, yatay çubuklarla",
        tagKey = "horizontal"
    )
}

/**
 * Yatay çubuklar da yan yana ya da yığılı durur: burada üç kanalın aylık satışı, yığılı. Lejant bir kanalı çıkarır;
 * yığının toplamı her çubuğun ucuna yazılır (`total`).
 */
@DemoExample(DemoComponent.BarChart, "Yatay ve yığılı", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartHorizontalStacked() {
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("stores", "Mağazalar") { it.stores },
            ChartValue("partners", "Bayiler") { it.partners }
        ),
        stacking = ChartStacking.Normal,
        orientation = ChartOrientation.Horizontal,
        labels = ChartDataLabels(total = true),
        description = "Aylara göre üç kanalın satışı, yatay ve yığılı çubuklarla",
        tagKey = "horizontal_stacked"
    )
}

/**
 * Kırk ilin mağaza sayısı, büyükten küçüğe: bu kadar satır grafiğin yüksekliğine sığmaz. Yakından bakılan yatay
 * grafikte (`zoom`) ilk on il çizim alanını doldurur (`ChartState.zoomTo`); gezgin şeridi (`navigator = true`)
 * grafiğin sağında dikey durur ve bütün illeri gösterir, görünen kısım şeritte sürüklenir ya da uçlarından büyütülür.
 *
 * Grafiği parmakla yukarı aşağı sürükle ya da iki parmağı açıp kapat: açmak yakınlaştırır. Bağlı bir farede tekerlek
 * kaydırır, Ctrl ile tekerlek yakınlaştırır. Düğmeler yukarı ve aşağı götürür, uzaklaştırır, yakınlaştırır ve bütün
 * illeri yeniden gösterir. Bağlı bir klavyede aşağı ok bir sonraki ile gider; görünmeyen bir ile gelince görünen
 * kısım kayar.
 */
@DemoExample(DemoComponent.BarChart, "Uzun bir sıralama", uses = ["PROVINCES", "PROVINCE_NAMES"])
@Composable
internal fun BarChartLongRanking() {
    val state = rememberChartState()
    LaunchedEffect(state) { state.zoomTo(start = 0f, end = 0.25f) }
    PantrixBarChart(
        data = PROVINCES,
        x = { it.first },
        values = listOf(ChartValue("stores", "Mağaza") { it.second }),
        modifier = Modifier.height(360.dp),
        orientation = ChartOrientation.Horizontal,
        zoom = ChartZoom(navigator = true),
        state = state,
        description = "Kırk ilin mağaza sayısı, büyükten küçüğe",
        tagKey = "long_ranking"
    )
}

/**
 * Değerler çubukların yanına yazılır (`labels`): tek başına duran çubuğun ucunun üstüne, sıfırın altına inen çubuğun
 * altına. Anahtarı çevir: yığılı çubuklarda değer çubuğun içine, çubuğun renginde daha iyi okunan siyahla ya da
 * beyazla yazılır, yığının toplamı da ucunun üstüne (`total`). Çizgi, hiçbir ayın ulaşmadığı bir hedefi gösteriyor
 * (`marks`); bir etiketin içinden geçtiği yerde etiket bir zeminin üstüne yazılır ve çizgi orada örtülür. Hedefin
 * yazısı çizginin başında (`labelPosition`): sonunda, en yüksek ayların etiketlerinin yerini alırdı.
 *
 * Düğmelerden biriyle etiketin yerini seç (`position`): "Kendi" yeri olan yerdir; ötekiler çubuğun dışı, ucu,
 * ortası ve dibidir. Yığılı çubuğun dışı bir sonraki çubuktur: orada etiket kendi çubuğunun ucuna yazılır.
 *
 * Bir etiket yeri olan yerde yazılır: başka bir etiketin üstüne gelecek, grafikten taşacak ya da çubuğuna sığmayacak
 * etiket atlanır; değer tooltip'te ve ekran okuyucuda durur. `ChartDataLabels(format = …)` değerin nasıl yazılacağını
 * söyler; verilmezse eksenin yazımı geçerlidir.
 */
@DemoExample(DemoComponent.BarChart, "Değerleri çubukların üstünde", uses = ["Sales", "SALES", "LABEL_PLACES"])
@Composable
internal fun BarChartLabels() {
    var stacked by remember { mutableStateOf(false) }
    var position by remember { mutableStateOf(ChartDataLabelPosition.Auto) }
    PantrixSwitchButton(
        checked = stacked,
        onCheckedChange = { stacked = it },
        label = "Üst üste",
        tagKey = "bar_labels_stacked"
    )
    PantrixSegmentButton(
        options = LABEL_PLACES,
        selected = position,
        onSelect = { position = it },
        fullWidth = false,
        tagKey = "label_place"
    )
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("stores", "Mağazalar") { it.stores }
        ),
        stacking = if (stacked) ChartStacking.Normal else null,
        labels = ChartDataLabels(position = position, total = stacked),
        marks = listOf(
            ChartReferenceLine(
                y = if (stacked) 140 else 75,
                label = "Hedef",
                labelPosition = ChartMarkLabelPosition.Start
            )
        ),
        description = "Aylara göre internet ve mağaza satışı, değerleriyle",
        tagKey = "labels"
    )
}

/**
 * Üç kanalın her aydaki payı: her ayın çubuğu yüzde yüzdür ve kanallar ondan paylarını alır (`stacking =
 * ChartStacking.Percent`). Satışın kendisi değil, nasıl paylaşıldığı okunur: hangi ayda internetin payı arttı. Eksen
 * yüzde yazar, etiketler payı; tooltip her kanalın satışını payıyla birlikte, ardından da ayın toplamını yazar.
 */
@DemoExample(DemoComponent.BarChart, "Paylar olarak yığılı", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartShares() {
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("stores", "Mağazalar") { it.stores },
            ChartValue("partners", "Bayiler") { it.partners }
        ),
        stacking = ChartStacking.Percent,
        labels = ChartDataLabels(),
        description = "Aylara göre üç kanalın satıştaki payı",
        tagKey = "shares"
    )
}

/**
 * İki türlü bir değer: satış bin lira, internetin payı yüzde. Pay ikinci eksenle okunur (`ChartValue(axis =
 * ChartYAxis.Second)`); o eksen grafiğin öbür yanında, kendi yazımıyla durur (`secondYAxis`). İki eksen de sıfırdan
 * başlar ve sıfırları aynı çizgidedir.
 */
@DemoExample(DemoComponent.BarChart, "İkinci eksen", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartSecondAxis() {
    val strings = PantrixTheme.strings
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("share", "İnternetin payı", axis = ChartYAxis.Second) {
                it.online.toDouble() / (it.online + it.stores)
            }
        ),
        secondYAxis = ChartAxis(format = { strings.percent(it) }),
        description = "Aylara göre internet satışı ve satışın içindeki payı",
        tagKey = "second_axis"
    )
}

/**
 * Bir grafiğin kendi ölçüleri: çubukların ucu köşeli (`barRadius`), en fazla yirmi dört dp genişliğinde
 * (`barMaxWidth`), yan yana duranların arası açık (`barGap`) ve bir ayın bandının onda dokuzunu alıyorlar
 * (`barBandShare`). Verilmeyen alan temanınki kalır.
 */
@DemoExample(DemoComponent.BarChart, "Kendi ölçülerin", uses = ["Sales", "SALES"])
@Composable
internal fun BarChartOwnLook() {
    PantrixBarChart(
        data = SALES,
        x = { it.month },
        values = listOf(
            ChartValue("online", "İnternet") { it.online },
            ChartValue("stores", "Mağazalar") { it.stores }
        ),
        description = "Aylara göre internet ve mağaza satışı",
        style = ChartStyle(barRadius = 0.dp, barMaxWidth = 24.dp, barGap = 6.dp, barBandShare = 0.9f),
        tagKey = "own_look"
    )
}

/** Bir ayın satışı, kanallara göre, bin lira olarak. */
private data class Sales(
    val month: String,
    val online: Int,
    val stores: Int,
    val partners: Int
)

/** Örneklerin satışı: bir yarıyılın altı ayı. */
private val SALES = listOf(
    Sales("Oca", online = 42, stores = 58, partners = 21),
    Sales("Şub", online = 51, stores = 49, partners = 18),
    Sales("Mar", online = 48, stores = 61, partners = 26),
    Sales("Nis", online = 63, stores = 55, partners = 24),
    Sales("May", online = 70, stores = 52, partners = 31),
    Sales("Haz", online = 66, stores = 64, partners = 29)
)

/** Bir mağazanın en çok satan sekiz ürünü ve bu ayki satışı. */
private val BEST_SELLERS = listOf(
    "Kablosuz kulaklık" to 412,
    "Akıllı saat" to 356,
    "Taşınabilir şarj aleti" to 298,
    "Bluetooth hoparlör" to 251,
    "Oyun faresi" to 214,
    "Mekanik klavye" to 187,
    "Yüksek çözünürlüklü web kamerası" to 143,
    "USB-C çoklayıcı" to 121
)

/** Mağaza sayısına göre ilk kırk il. */
private val PROVINCE_NAMES = (
    "İstanbul Ankara İzmir Bursa Antalya Konya Adana Gaziantep Şanlıurfa Kocaeli " +
        "Mersin Diyarbakır Hatay Manisa Kayseri Samsun Balıkesir Kahramanmaraş Van Aydın " +
        "Tekirdağ Sakarya Denizli Muğla Eskişehir Mardin Trabzon Malatya Ordu Erzurum " +
        "Afyonkarahisar Sivas Tokat Zonguldak Adıyaman Elazığ Batman Çorum Kütahya Şırnak"
).split(" ")

/** Kırk ilin mağaza sayısı: sıralamada aşağı indikçe azalan. */
private val PROVINCES = PROVINCE_NAMES.mapIndexed { place, name -> name to 2400 / (place + 3) + 5 }

/** Bir değer etiketinin seçilebilen yerleri. */
private val LABEL_PLACES = listOf(
    SegmentOption(value = ChartDataLabelPosition.Auto, label = "Kendi", tagKey = "auto"),
    SegmentOption(value = ChartDataLabelPosition.Outside, label = "Dışı", tagKey = "outside"),
    SegmentOption(value = ChartDataLabelPosition.InsideEnd, label = "Ucu", tagKey = "inside_end"),
    SegmentOption(value = ChartDataLabelPosition.Center, label = "Ortası", tagKey = "center"),
    SegmentOption(value = ChartDataLabelPosition.InsideStart, label = "Dibi", tagKey = "inside_start")
)

/** Bir yarıyılın aylık kârı: ortasında iki ay zarar. */
private val BALANCE = listOf(
    "Oca" to 64_000,
    "Şub" to 31_000,
    "Mar" to -12_000,
    "Nis" to -38_000,
    "May" to 22_000,
    "Haz" to 87_000
)

/** Otuz günün sipariş sayısı: hafta sonlarında düşen, ay boyunca yükselen bir sayı. */
private val DAYS = List(30) { day -> (day + 1) to 120 + day * 4 - (if (day % 7 >= 5) 45 else 0) + (day * 37) % 23 }
