package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.data.datatable.DataTableCell
import com.pantrixui.android.components.data.datatable.DataTableChevron
import com.pantrixui.android.components.data.datatable.DataTableColors
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableExpander
import com.pantrixui.android.components.data.datatable.DataTableGroup
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTablePin
import com.pantrixui.android.components.data.datatable.DataTableSelection
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.DataTableSortArrowPlace
import com.pantrixui.android.components.data.datatable.DataTableSortMark
import com.pantrixui.android.components.data.datatable.DataTableStyle
import com.pantrixui.android.components.data.datatable.DataTableTone
import com.pantrixui.android.components.data.datatable.DataTableVariant
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.datatable.comparator
import com.pantrixui.android.components.data.datatable.rememberDataTableState
import com.pantrixui.android.components.data.pagination.PantrixPagination
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.foundation.l10n.rememberTextOrder
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Kayıtları satır satır, değerlerini kolon kolon gösteren tablo: siparişler, kullanıcılar, faturalar. Başlığı
 * satırları sıralar, kutuları satırları seçtirir, satırları açılır, kolonları yerinde durur ya da yana kayar; dar bir
 * ekranda kayıtların listesine döner.
 *
 * Satırlar çağıranındır. Tablo `rows` ile verilen satırları verildikleri sırayla gösterir ve kendiliğinden hiçbir
 * şeyi değiştirmez: bir başlığa basılınca istenen sıra `onSortChange` ile, bir kutuya basılınca seçilecek satırlar
 * `onSelectionChange` ile, bir oka basılınca açılacak satırlar `onExpandedChange` ile bildirilir. Aynı tablo böylece
 * hem ekranın elinde tuttuğu ve kendi sıraladığı satırları, hem de sunucunun sıralayıp sayfa sayfa gönderdiği satırları
 * gösterir.
 *
 * - **Kolonlar.** Bir kolon `DataTableColumn` ile tanımlanır: anahtarı (`key`), başlığı (`header`) ve bir satırın o
 *   kolonda ne gösterdiği (`cell`). Düz yazı gösteren kolon `DataTableColumn.text` ile kısaca yazılır: uzun yazı üç
 *   noktayla kesilir. Hücre herhangi bir içerik olabilir: bir rozet, bir düğme, bir avatar.
 * - **Genişlik.** `width` verilen kolon o genişliktedir. Verilmeyenler kalan yeri `weight` paylarına göre bölüşür ve
 *   `minWidth`'ten, o da verilmediyse stilin `columnMinWidth`'inden dar olmaz. `alignment` başlığı ve değerleri
 *   kolonun bir yanına yaslar: sayılar sona yaslanır ki basamakları alt alta gelsin.
 * - **Yana kaydırma.** Kolonlar en dar hâlleriyle de tabloya sığmıyorsa tablo yana kayar: parmakla sürükleyerek,
 *   bir fareyle satırların altındaki çubukla ve klavyeyle: odağı alan hücre görünür yere getirilir.
 * - **Sabit kolonlar.** `pin = DataTablePin.Start` kolonu tablonun başında, `DataTablePin.End` sonunda tutar: ötekiler
 *   onların altından kayar. Kayan bir tablonun genişliğinin beşte üçünden çoğu yerinde duracaksa sabit kolonlar da
 *   ötekilerle kayar, yalnızca kutular yerinde kalır.
 * - **Sıralama.** `sortable = true` olan ya da bir `comparator` verilen kolonun başlığı bir düğmedir. İlk basış
 *   küçükten büyüğe, ikincisi büyükten küçüğe sıralar, üçüncüsü sırayı kaldırır. Ok yukarıyı gösteriyorsa küçük olan
 *   öndedir. `multiSort = true` basılan kolonu sıraya ekler: satırlar ilk kolona göre dizilir, onun eşit saydıklarını
 *   sonraki ayırır; başlıklarda kolonun sıradaki yeri yazar. Satırları sıralamak çağıranın işidir:
 *   `sort.comparator(columns)` kolonların karşılaştırıcılarından tek bir karşılaştırıcı kurar. Yazı kolonu, dilin
 *   alfabesine göre sıralansın diye `textOrder` alır: `rememberTextOrder()` temanın dilininkini verir.
 * - **Seçim.** `onSelectionChange` verilen tablonun her satırında bir kutu vardır; seçili satırların anahtarları
 *   `selected` ile verilir. Başlıktaki kutu gösterilen satırların hepsini seçer ya da bırakır ve başka sayfalarda
 *   seçilmiş olanlara dokunmaz; bir kısmı seçiliyken çizgilidir. `DataTableSelection.Single` kutuların yerine radyo
 *   düğmeleri koyar: bir satır seçilince öteki bırakılır.
 * - **Açılan satırlar.** `rowDetail` ve `onExpandedChange` verilen tablonun her satırında bir ok vardır: basılınca
 *   satırın altında, tablonun genişliğinde ayrıntısı açılır. Açık satırların anahtarları `expanded` ile verilir. Ok
 *   satırın sonunda durur ve kolonlar kayarken yerinde kalır; `DataTableStyle(expander = DataTableExpander.Start)` onu
 *   başa alır.
 * - **Basılan satırlar.** `onRowClick` her satırı tablonun genişliğinde bir düğme yapar.
 * - **Kapalı satırlar.** `rowEnabled` bir satırı kapatır: soluk çizilir, seçilemez ve basılamaz, başlıktaki kutu onu
 *   ne seçer ne bırakır. Oku onu yine açar; hücrelerindeki düğmeleri kapatmak çağıranın işidir.
 * - **Tonlar.** `rowTone` bir satırı temanın rollerinden birinin yumuşak dolgusuna yatırır ve yazısını o dolguyla
 *   eşlenen renge çevirir; bir kolonun `tone`'u başlığını boyar. Rengin söylediği satırda sözle de yazılmalıdır.
 * - **Yükseklik.** Yüksekliği söylenmeyen tablo satırları kadar yüksektir ve hepsini kurar: kayan bir sayfadaki bir
 *   sayfa satır içindir, ve başlığı sayfayla birlikte kayar. Yüksekliği söylenen tablonun başlığı yerinde durur,
 *   satırları altında kayar ve yalnızca görünenler kurulur: binlerce satırı taşır. Başlığı yerinde dursun istenen
 *   tabloya yükseklik söylenir.
 * - **Durum.** Satırların ve kolonların nereye kaydırıldığı ve kolonların sürüklendiği genişlikler bir
 *   `DataTableState`'te durur. Ekran onu `rememberDataTableState()` ile kendi tutarsa genişlikleri okur, saklar,
 *   sıfırlar (`columnWidths`) ve bir kolona kaydırır (`animateScrollToColumn`).
 * - **Dar yerde.** `DataTableLayout.Auto` tablosu, kendi genişliği stilin `compactWidth`'inden (600dp) dar olduğunda
 *   kayıtların listesidir: her satır bir blok, her değerin önünde kolonunun adı. Kutular, oklar ve sıralama kalır.
 *   `showInList = false` bir kolonu listenin dışında tutar; `listContent` bir kaydı kendi bildiği gibi çizer.
 * - **Yüklenirken ve boşken.** `loading = true` satırların yerine, tablonun kolonlarında, iskelet satırları koyar.
 *   Satırı olmayan tablo temanın "Satır yok" sözünü ya da `empty` ile verileni gösterir.
 * - **Araç çubuğu ve ayak.** `toolbar` başlığın üstünde, `footer` satırların altında, tablonun kenarının içinde durur:
 *   bir başlık ve seçilenlerle yapılacak iş; bir `PantrixPagination`.
 * - **Görünüm.** `DataTableVariant.Plain` satırların arasına birer çizgi çeker, `Bordered` tablonun çevresine bir kenar
 *   daha, `Grid` kolonların arasına da çizgi çeker. `striped = true` her iki satırdan birini soluk bir dolguya yatırır.
 *   Stilin `rowDash`'i satırların arasındaki çizgiyi kesikli çizer, `edgePadding`'i tablonun yanlarına hücrelerin
 *   arasındakinden başka bir pay bırakır.
 * - **Sessiz satırlar ve yayılan hücreler.** `rowQuiet` bir satırı kapalı bir satır kadar soluk çizer ama basılır ve
 *   açılır. Bir kolonun `span`'i o satırdaki hücresini arkasındaki kolonlara da yayar: bir satırın neden sayısı
 *   olmadığını onların yerine yazar.
 * - **Genişliği değişen kolonlar.** `resizable = true` olan kolonun başlığının sonu fareyle sürüklenir. Klavye oraya
 *   kolonun adından sonra Tab ile gelir ve satır boyunca ok tuşları kolonu genişletir ya da daraltır; ekran okuyucuya
 *   genişlik, değiştirilebilen bir değer olarak söylenir. Parmak onu sürüklemez, o dar şerit bir parmağın tutacağı yer
 *   değildir; telefona ya da tablete bağlanan bir fare sürükler.
 * - **Kolonları seçtirme.** Hangi kolonların hangi sırayla görüneceği `columns` listesinin kendisidir: bir kolonu
 *   gizleyen ya da yerini değiştiren ekran tabloya başka bir liste verir.
 * - **Başlıkların yazısı.** `headerTextStyle` başlıkların yazı stilidir. Başlıklar yazıldıkları gibi yazılır: küçük,
 *   aralıklı büyük harfler isteyen tablo stili verir ve başlıklarını büyük harfle yazar.
 * - **Sıralamanın işaretleri.** Stilin `sortMark`'ı sıralayan her başlığa, satırlar ona göre dizili değilken de iki
 *   yönlü bir işaret koyar; `sortArrowPlace` oku sona yaslanan kolonlarda da adın ardına alır. Satırların dizildiği
 *   kolonun adı `DataTableColors`'ın `sortedHeaderContent`'iyle ve `sortedHeaderTextStyle`'la yazılır.
 * - **Satırın dolgusu ve oku.** `rowFill` bir satırı uygulamanın kendi rengine yatırır, yazısını tablonunki gibi
 *   bırakır. Stilin `expanderChevron`'ı satırı açan oku satır boyunca baktırır; satır açılınca ok aşağı döner.
 * - **Satırın başındaki işaret.** `rowAccent` satırın başına, seçim kutusundan önce, tonun rolünün renginde ince bir
 *   çizgi koyar: bütün satırı boyamadan bir durumu işaretler. Genişliği, satırın üstünden ve altından uzaklığı ve
 *   köşeleri stilin `accentWidth`, `accentInset` ve `accentCorner`'ıdır.
 * - **Satır grupları.** `rowGroup` bir satırın hangi grupta olduğunu bir `DataTableGroup` ile söyler: anahtarı, adı ve
 *   istenirse sayısı. Art arda gelen satırların üstünde grubun başlığı durur, tabloyu boydan boya geçer. Başlık bir
 *   satır değildir: seçilmez, sıralanmaz, sayılmaz; TalkBack onu başlık olarak okur. `groupHeader` başlığın içini
 *   uygulamaya çizdirir.
 * - **İçeriği kadar kolonlar.** `fitsContent = true` olan kolon başlığı, okunun yeriyle, ve en geniş hücresi kadar
 *   geniştir; kalanı paylaşan kolonlara kalır. Tablo bunun için her satırın hücresini bir kez daha, görünmeden ölçer:
 *   bir sayfa satır içindir, binlercesi için değil.
 * - **Renkler.** `DataTableColors` tablonun dolgusunu, yazısını, başlığın şeridini ve yazısını, şeridi, seçili satırın
 *   dolgusunu ve çizgileri ayrı ayrı boyar; verilmeyen temanınkidir.
 * - **Klavye.** Tab sıralayan başlıklardan, kutulardan, oklardan, basılan satırlardan ve hücrelerin içindekilerden
 *   geçer; ok tuşları odağı o yöndeki en yakın olana taşır. Basılacak bir şey tutmayan hücre durak değildir: bu,
 *   okunan ve üstünde iş yapılan bir tablodur, hücre hücre gezilen bir ızgara değil. Bir klavyeyle, tablo kayıyorsa,
 *   satırların penceresi de bir duraktır: orada ok tuşları, Page Up, Page Down, Home ve End tabloyu kaydırır.
 * - **Ekran okuyucu.** Bir başlık, başlık olduğunu ve kolonuna göre nasıl sıralandığını söyler. `rowLabel` verilirse
 *   bir satırın kutusu satırın adıyla okunur: "Ada Lovelace satırını seç". Bir hücre kaçıncı satırda ve kolonda
 *   olduğunu söyler.
 * - **Otomasyon.** `tagKey` verilen tablo `DataTable_<tagKey>` olur ve parçaları onun içinde adlandırılır:
 *   `Header_<kolon>`, `Row_<satır>`, `Cell_<satır>/<kolon>`, `Select_<satır>`, `Toggle_<satır>`, `Detail_<satır>`,
 *   `Group_<grup>`. Basışlar `DataTable` olayı olarak bildirilir: `sort`, `select`, `selectAll`, `expand`,
 *   `collapse`, `open`.
 */
@DemoPage(
    DemoComponent.DataTable,
    api = [
        "PantrixDataTable",
        "DataTableColumn",
        "DataTableSort",
        "DataTablePin",
        "DataTableVariant",
        "DataTableLayout",
        "DataTableSelection",
        "DataTableTone",
        "DataTableExpander",
        "DataTableSortMark",
        "DataTableSortArrowPlace",
        "DataTableChevron",
        "DataTableGroup",
        "DataTableState",
        "rememberDataTableState",
        "DataTableStyle",
        "DataTableColors",
        "DataTableCell",
        "List<DataTableSort>.comparator",
        "PantrixLocale.textOrder",
        "rememberTextOrder"
    ]
)
internal object DataTableDemo

/**
 * En yalın hâli: satırlar (`rows`) ve kolonlar (`columns`). Dört kolonun dördü de düz yazıdır ve
 * `DataTableColumn.text` ile yazılır; adet ve tutar sona yaslanır ki basamakları alt alta gelsin.
 *
 * Kolonlara genişlik verilmedi: tablonun genişliğini eşit paylaşırlar. Dar bir ekranda, dik tutulan bir telefonda,
 * tablo kendiliğinden kayıtların listesine döner: her sipariş bir blok olur ve her değerin önünde kolonunun adı yazar.
 *
 * Her başlığın altında, daha küçük yazıyla, kolonun değerlerinin türü yazar: `subtitle`. Ekran okuyucu onu başlıktan
 * sonra okur. Kayıtların listesinde yalnızca başlık yazar.
 */
@DemoExample(DemoComponent.DataTable, "Satırlar ve kolonlar")
@Composable
internal fun DataTablePlain() {
    PantrixDataTable(
        rows = TABLE_ORDERS.take(5),
        columns = remember {
            listOf(
                DataTableColumn.text(key = "customer", header = "Müşteri", subtitle = "yazı") { it.customer },
                DataTableColumn.text(key = "city", header = "Şehir", subtitle = "yazı") { it.city },
                DataTableColumn.text(key = "items", header = "Adet", alignment = Alignment.End, subtitle = "sayı") {
                    "${it.items}"
                },
                DataTableColumn.text(key = "total", header = "Tutar", alignment = Alignment.End, subtitle = "para") {
                    "${it.total} ₺"
                }
            )
        },
        tagKey = "plain"
    )
}

/**
 * Seçili bir hücre (`selectedCell`): bir belgenin metnindeki imlecin tabloda gösterdiği değer, `$.orders[2].total`.
 * Hücrenin tamamı temanın birincil renginde bir çerçeveyle durur, satırının yüksekliğinde; ekran okuyucuya seçili
 * olduğu söylenir. Bir satıra bas: çerçeve o satıra geçer; kolonu üstteki segment seçer. Ok tuşları hücreden hücreye
 * gitmez: tablo okumak içindir, hücreleri dolaşılan bir ızgara değil.
 */
@DemoExample(DemoComponent.DataTable, "Seçili hücre")
@Composable
internal fun DataTableSelectedCell() {
    val rows = TABLE_ORDERS.take(4)
    var cell by rememberSaveable(stateSaver = CELL_SAVER) { mutableStateOf(DataTableCell(rows[2].id, "total")) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = listOf(
                SegmentOption("customer", "Müşteri", tagKey = "customer"),
                SegmentOption("city", "Şehir", tagKey = "city"),
                SegmentOption("total", "Tutar", tagKey = "total")
            ),
            selected = cell.column,
            onSelect = { cell = cell.copy(column = it) },
            contentDescription = "Seçili hücrenin kolonu",
            tagKey = "cell_column"
        )
        PantrixDataTable(
            rows = rows,
            columns = remember {
                listOf(
                    DataTableColumn.text(key = "customer", header = "Müşteri") { it.customer },
                    DataTableColumn.text(key = "city", header = "Şehir") { it.city },
                    DataTableColumn.text(key = "total", header = "Tutar", alignment = Alignment.End) { "${it.total} ₺" }
                )
            },
            rowKey = { it.id },
            onRowClick = { cell = cell.copy(row = it.id) },
            selectedCell = cell,
            tagKey = "cell"
        )
        PantrixText(
            text = "$.orders[${rows.indexOfFirst { it.id == cell.row }}].${cell.column}",
            style = PantrixTheme.typography.code,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/** Seçili hücre, ekran dönünce de kalsın diye: satırının ve kolonunun anahtarı. */
private val CELL_SAVER = listSaver<DataTableCell, String>(
    save = { listOf(it.row, it.column) },
    restore = { DataTableCell(it[0], it[1]) }
)

/**
 * `sortable = true` olan kolonun başlığı bir düğmedir. Bir başlığa bas: satırlar o kolona göre küçükten büyüğe
 * dizilir ve başlığın yanında yukarıyı gösteren bir ok belirir. Yeniden bas: büyükten küçüğe. Üçüncü basış sırayı
 * kaldırır ve satırlar verildikleri sıraya döner.
 *
 * Sıra ekranın durumudur (`sort`); tablo yalnızca istenen sırayı bildirir (`onSortChange`). Satırları sıralamak da
 * ekranın işidir: `sort.comparator(columns)` kolonların karşılaştırıcılarından tek bir karşılaştırıcı kurar. Yazı
 * kolonları yazılarına göre, büyük küçük harf ayırmadan ve dilin alfabesine göre sıralanır (`textOrder`,
 * `rememberTextOrder()`): Müşteri'ye bas, "İpek Güneş" "Emre Koç" ile "Kerem Aksoy" arasına girer; verilmeseydi "İ"
 * ile başladığı için en sona, "Zeynep Demir"den sonraya düşerdi. Adet ve tutar sayıdır ve kendi karşılaştırıcılarını
 * verir: yazı olarak "10", "9"dan önce gelirdi.
 *
 * "Birden çok kolon" açıkken basılan kolon sıraya eklenir: önce Şehir'e, sonra Tutar'a bas. Siparişler şehirlere göre
 * dizilir, aynı şehirdekiler tutarlarına göre; başlıklarda kolonun sıradaki yeri yazar.
 */
@DemoExample(DemoComponent.DataTable, "Başlığa basarak sıralama")
@Composable
internal fun DataTableSorted() {
    val report = LocalExampleEvents.current
    var sort by remember { mutableStateOf(listOf(DataTableSort("total", descending = true))) }
    var several by rememberSaveable { mutableStateOf(false) }
    val order = rememberTextOrder()
    val columns = remember(order) { orderColumns(textOrder = order) }
    PantrixSwitchButton(
        checked = several,
        onCheckedChange = { several = it },
        label = "Birden çok kolon",
        tagKey = "several"
    )
    PantrixDataTable(
        rows = remember(sort) { TABLE_ORDERS.sortedWith(sort.comparator(columns)) },
        columns = columns,
        sort = sort,
        onSortChange = { asked ->
            sort = asked
            report(asked.joinToString { "${it.columnKey} ${if (it.descending) "↓" else "↑"}" }.ifEmpty { "sıra yok" })
        },
        multiSort = several,
        tagKey = "sorted"
    )
}

/**
 * `onSelectionChange` verilen tablonun her satırında bir kutu vardır. Seçili satırların anahtarları ekranın durumudur
 * (`selected`); satırları birbirinden `rowKey` ayırır. Başlıktaki kutu satırların hepsini seçer ya da bırakır; bir
 * kısmı seçiliyken çizgilidir.
 *
 * Tablonun üstündeki araç çubuğu (`toolbar`) kaç satırın seçildiğini temanın sözleriyle yazar
 * (`PantrixTheme.strings.selectedCount`) ve seçilenleri bırakan bir düğme taşır. `rowLabel` kutuları ekran okuyucuya
 * satırın adıyla okutur: "Deniz Arslan satırını seç".
 *
 * "Tek satır" açıkken kutuların yerini radyo düğmeleri alır (`DataTableSelection.Single`): bir satır seçilince öteki
 * bırakılır ve başlıkta kutu kalmaz.
 */
@DemoExample(DemoComponent.DataTable, "Satır seçme ve araç çubuğu")
@Composable
internal fun DataTableSelected() {
    val report = LocalExampleEvents.current
    var chosen by remember { mutableStateOf(setOf("1042")) }
    var single by rememberSaveable { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = single,
        onCheckedChange = {
            single = it
            chosen = chosen.take(1).toSet()
        },
        label = "Tek satır",
        tagKey = "single"
    )
    PantrixDataTable(
        rows = TABLE_ORDERS.take(6),
        columns = remember { orderColumns() },
        rowKey = { it.id },
        rowLabel = { it.customer },
        selected = chosen,
        onSelectionChange = { asked ->
            chosen = asked
            report("${asked.size} satır seçili")
        },
        selection = if (single) DataTableSelection.Single else DataTableSelection.Multiple,
        toolbar = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixText(text = PantrixTheme.strings.selectedCount(chosen.size), tagKey = "chosen")
                PantrixButton(
                    text = "Seçimi bırak",
                    onClick = { chosen = emptySet() },
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Small,
                    enabled = chosen.isNotEmpty(),
                    tagKey = "clear"
                )
            }
        },
        variant = DataTableVariant.Bordered,
        tagKey = "selected"
    )
}

/**
 * `rowDetail` ve `onExpandedChange` verilen tablonun her satırının sonunda bir ok vardır. Oka bas: satırın altında,
 * tablonun genişliğinde ayrıntısı açılır ve ok döner; yeniden basınca kapanır. Açık satırların anahtarları ekranın
 * durumudur (`expanded`): ekran bir satırı kendisi de açabilir.
 *
 * `onRowClick` satırın kendisini de bir düğme yapar: satıra basınca hangi siparişin açıldığı kartın "Son olay" satırına
 * yazılır. Ok ve satır ayrı ayrı basılır.
 */
@DemoExample(DemoComponent.DataTable, "Açılan ve basılan satırlar")
@Composable
internal fun DataTableExpandable() {
    val report = LocalExampleEvents.current
    var open by remember { mutableStateOf(setOf("1043")) }
    PantrixDataTable(
        rows = TABLE_ORDERS.take(5),
        columns = remember { orderColumns() },
        rowKey = { it.id },
        rowLabel = { it.customer },
        expanded = open,
        onExpandedChange = { open = it },
        rowDetail = { order ->
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                PantrixText(text = "Sipariş #${order.id}", style = PantrixTheme.typography.body)
                PantrixText(
                    text = "${order.items} ürün, ${order.city} adresine gönderilecek. Durumu: ${order.status}.",
                    color = PantrixTheme.colors.textSecondary
                )
            }
        },
        onRowClick = { report("#${it.id} açıldı") },
        tagKey = "expandable"
    )
}

/**
 * Yedi kolonun her birine genişlik verildi ve toplamları tablodan geniş: tablo yana kayar. Parmakla sürükle ya da,
 * bir fare bağlıyken, satırların altındaki çubuğu sürükle.
 *
 * Müşteri kolonu başa, düğmenin kolonu sona sabitlendi (`pin`): ötekiler onların altından kayar ve bir şey altlarına
 * girdiğinde kenarlarında birer çizgi belirir. Dik tutulan bir telefonda sabit kolonlar tablonun beşte üçünden
 * çoğunu tutardı: orada onlar da ötekilerle kayar.
 *
 * Şehir ve Durum kolonlarının başlıklarının sonu fareyle sürüklenir (`resizable`): kolon genişler ya da daralır ve
 * tablo o genişliği tutar. Klavyeyle: Tab ile başlığın sonuna gel, sağ ve sol ok tuşlarıyla genişlet ya da daralt.
 * Tab ile düğmelere git: odağı alan düğme, sabit bir kolonun altında kalmışsa, görünür yere kaydırılır.
 *
 * Tablonun durumunu ekran tutuyor (`rememberDataTableState()`). "Tutar'a kaydır" kolonları o kolon görünene kadar
 * kaydırır (`animateScrollToColumn`); "Genişlikleri sıfırla" sürüklenen genişlikleri bırakır (`columnWidths`).
 *
 * Örnek her genişlikte tablodur (`DataTableLayout.Table`): dar ekranda listeye dönmez.
 */
@DemoExample(DemoComponent.DataTable, "Sabit kolonlar ve yana kaydırma")
@Composable
internal fun DataTablePinned() {
    val report = LocalExampleEvents.current
    val table = rememberDataTableState()
    val scope = rememberCoroutineScope()
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Tutar'a kaydır",
            onClick = { scope.launch { table.animateScrollToColumn("total") } },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "to_total"
        )
        PantrixButton(
            text = "Genişlikleri sıfırla",
            onClick = { table.columnWidths = emptyMap() },
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            enabled = table.columnWidths.isNotEmpty(),
            tagKey = "reset_widths"
        )
    }
    PantrixDataTable(
        rows = TABLE_ORDERS.take(6),
        columns = remember(report) {
            listOf(
                DataTableColumn.text(key = "customer", header = "Müşteri", width = 160.dp, pin = DataTablePin.Start) {
                    it.customer
                },
                DataTableColumn.text(key = "id", header = "Sipariş", width = 110.dp) { "#${it.id}" },
                DataTableColumn.text(key = "city", header = "Şehir", width = 140.dp, resizable = true) { it.city },
                DataTableColumn.text(key = "status", header = "Durum", width = 160.dp, resizable = true) { it.status },
                DataTableColumn.text(key = "date", header = "Tarih", width = 130.dp) { it.date },
                DataTableColumn.text(key = "items", header = "Adet", width = 100.dp, alignment = Alignment.End) {
                    "${it.items}"
                },
                DataTableColumn.text(key = "total", header = "Tutar", width = 130.dp, alignment = Alignment.End) {
                    "${it.total} ₺"
                },
                DataTableColumn(key = "open", header = "", width = 112.dp, pin = DataTablePin.End, showInList = false) {
                    PantrixButton(
                        text = "Aç",
                        onClick = { report("#${it.id} açıldı") },
                        variant = ButtonVariant.Text,
                        size = ButtonSize.Small,
                        tagKey = "open_${it.id}"
                    )
                }
            )
        },
        rowKey = { it.id },
        variant = DataTableVariant.Bordered,
        layout = DataTableLayout.Table,
        state = table,
        tagKey = "pinned"
    )
}

/**
 * Sunucudan sayfa sayfa gelen bir liste: tablo yalnızca ekrandaki sayfanın satırlarını bilir. Ayağında (`footer`) kaç
 * siparişin göründüğü, temanın sözleriyle (`PantrixTheme.strings.rowRange`), ve bir `PantrixPagination` durur.
 *
 * Başka bir sayfaya git: satırlar gelene kadar tablo yüklenir (`loading`) ve satırların yerinde, tablonun kolonlarında,
 * iskelet satırları durur; başlık ve ayak yerindedir. Burada bekleme yarım saniyelik bir gecikmeyle taklit ediliyor;
 * "Yüklenirken tut" iskeleti bakmak için yerinde tutar.
 *
 * Tablonun yüksekliği söylendi (320dp): başlık yerinde durur, satırlar altında kayar ve yalnızca görünenler kurulur.
 * Son sayfada iki sipariş vardır; tablo aynı yükseklikte kalır ve ayağı yerinden oynamaz.
 */
@DemoExample(DemoComponent.DataTable, "Sayfa sayfa, yüklenirken iskeletle")
@Composable
internal fun DataTablePaged() {
    var page by rememberSaveable { mutableIntStateOf(1) }
    var loading by remember { mutableStateOf(false) }
    var shown by rememberSaveable { mutableIntStateOf(1) }
    var held by rememberSaveable { mutableStateOf(false) }
    PantrixSwitchButton(
        checked = held,
        onCheckedChange = { held = it },
        label = "Yüklenirken tut",
        tagKey = "hold_loading"
    )
    // Sunucunun yerine: istenen sayfa yarım saniye sonra gelir.
    LaunchedEffect(page) {
        if (page != shown) {
            loading = true
            delay(LOAD_MILLIS.milliseconds)
            shown = page
            loading = false
        }
    }
    val first = (shown - 1) * PAGE_SIZE
    val rows = TABLE_ORDERS.drop(first).take(PAGE_SIZE)
    PantrixDataTable(
        rows = rows,
        columns = remember { orderColumns(sortable = false) },
        modifier = Modifier.height(320.dp),
        rowKey = { it.id },
        loading = loading || held,
        loadingRows = PAGE_SIZE,
        footer = {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                PantrixText(
                    text = PantrixTheme.strings.rowRange(first + 1, first + rows.size, TABLE_ORDERS.size),
                    color = PantrixTheme.colors.textSecondary,
                    tagKey = "range"
                )
                PantrixPagination(
                    page = page,
                    pageCount = (TABLE_ORDERS.size + PAGE_SIZE - 1) / PAGE_SIZE,
                    onPageChange = { page = it },
                    tagKey = "pages"
                )
            }
        },
        variant = DataTableVariant.Bordered,
        tagKey = "paged"
    )
}

/**
 * Satırı olmayan tablo. İlkine bir şey verilmedi: temanın sözü yazar, "Satır yok". İkincisi kendi içeriğini verir
 * (`empty`): ne olduğunu söyleyen bir yazı ve ne yapılacağını söyleyen bir düğme. İkisinde de başlık yerindedir ve
 * tablo birkaç satır yüksekliğindedir: bir süzgecin boşalttığı tablo başlığına kadar katlanmaz.
 *
 * Başlıktaki kutu, seçilecek satır olmadığı için basılmaz.
 */
@DemoExample(DemoComponent.DataTable, "Satırı olmayan tablo")
@Composable
internal fun DataTableEmpty() {
    val report = LocalExampleEvents.current
    val columns = remember { orderColumns(sortable = false) }
    PantrixDataTable(rows = emptyList(), columns = columns, variant = DataTableVariant.Bordered, tagKey = "empty")
    PantrixDataTable(
        rows = emptyList(),
        columns = columns,
        rowKey = { it.id },
        onSelectionChange = {},
        empty = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText(text = "Bu süzgece uyan sipariş yok", color = PantrixTheme.colors.textSecondary)
                PantrixButton(
                    text = "Süzgeci kaldır",
                    onClick = { report("Süzgeç kaldırıldı") },
                    variant = ButtonVariant.Outline,
                    size = ButtonSize.Small,
                    tagKey = "reset"
                )
            }
        },
        variant = DataTableVariant.Bordered,
        tagKey = "empty_own"
    )
}

/**
 * Aynı tablonun üç görünümü. `Plain` satırların arasına birer çizgi çeker ve çevresine bir şey çizmez: bir kartın
 * içindeki tablo için. `Bordered` tablonun çevresine, stilin şekliyle, bir kenar çeker. `Grid` kolonların arasına da
 * çizgi çeker: gözün satır boyunca olduğu kadar kolon boyunca da okuduğu sık bir rapor için.
 *
 * "Şeritli" her iki satırdan birini soluk bir dolguya yatırır (`striped`): geniş bir tabloda göz satırını yitirmez.
 * "Başlık şeridi" başlığın arkasına temanın nötr dolgusunu koyar (`DataTableColors.headerContainer`); başlığın yazısı
 * temanın o dolguyla eşleştirdiği renge döner.
 */
@DemoExample(DemoComponent.DataTable, "Görünümler, şeritler ve renkler")
@Composable
internal fun DataTableVariants() {
    var variant by rememberSaveable { mutableStateOf(DataTableVariant.Grid) }
    var striped by rememberSaveable { mutableStateOf(true) }
    var band by rememberSaveable { mutableStateOf(true) }
    PantrixSegmentButton(
        options = remember { DataTableVariant.entries.map { SegmentOption(value = it, label = it.name) } },
        selected = variant,
        onSelect = { variant = it },
        tagKey = "variant"
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        PantrixSwitchButton(
            checked = striped,
            onCheckedChange = { striped = it },
            label = "Şeritli",
            tagKey = "striped"
        )
        PantrixSwitchButton(checked = band, onCheckedChange = { band = it }, label = "Başlık şeridi", tagKey = "band")
    }
    PantrixDataTable(
        rows = TABLE_ORDERS.take(6),
        columns = remember { orderColumns(sortable = false) },
        variant = variant,
        striped = striped,
        colors = DataTableColors(headerContainer = PantrixTheme.colors.neutral.container).takeIf { band },
        tagKey = "variants"
    )
}

/**
 * Aynı satırlar, üç düzende. `Auto` tablonun kendi genişliğine bakar: 600dp'den darsa liste, değilse tablo. `Table`
 * her genişlikte tablodur: kolonlar en dar hâllerini korur ve tablo yana kayar. `List` her genişlikte listedir.
 *
 * Listede her sipariş bir bloktur ve her değerin önünde kolonunun adı yazar. Kutular ve sıralama kalır: listenin
 * üstündeki şeritte hepsini seçen kutu ve sıralanabilen kolonların adları durur.
 *
 * Düzeni pencere değil, tabloya kalan genişlik belirler: geniş bir ekranın dar bir panelindeki tablo da listedir.
 */
@DemoExample(DemoComponent.DataTable, "Dar yerde kayıtların listesi")
@Composable
internal fun DataTableAsList() {
    var layout by rememberSaveable { mutableStateOf(DataTableLayout.List) }
    var sort by remember { mutableStateOf(emptyList<DataTableSort>()) }
    var chosen by remember { mutableStateOf(emptySet<String>()) }
    val columns = remember { orderColumns() }
    PantrixSegmentButton(
        options = remember { DataTableLayout.entries.map { SegmentOption(value = it, label = it.name) } },
        selected = layout,
        onSelect = { layout = it },
        tagKey = "layout"
    )
    PantrixDataTable(
        rows = remember(sort) { TABLE_ORDERS.take(4).sortedWith(sort.comparator(columns)) },
        columns = columns,
        rowKey = { it.id },
        rowLabel = { it.customer },
        sort = sort,
        onSortChange = { sort = it },
        selected = chosen,
        onSelectionChange = { chosen = it },
        variant = DataTableVariant.Bordered,
        layout = layout,
        tagKey = "as_list"
    )
}

/**
 * `rowTone` bir satırı temanın rollerinden birinin yumuşak dolgusuna yatırır: iptal edilen siparişler tehlike,
 * hazırlananlar uyarı tonundadır, ve satırın yazısı temanın o dolguyla eşlediği renge döner. Ton şeridin üstündedir;
 * seçili satırın boyası tonun da üstüne gelir. Rengin söylediğini Durum kolonu sözle de söyler: renk, görmeyene bir
 * şey söylemez.
 *
 * Bir kolonun `tone`'u başlığını boyar: Tutar başlığı bilgi tonundadır.
 *
 * Teslim edilen siparişler kapalıdır (`rowEnabled`): soluk çizilirler, kutuları basılmaz ve başlıktaki kutu onları
 * ne seçer ne bırakır. Başlıktaki kutuya bas: yalnızca açık satırlar seçilir.
 */
@DemoExample(DemoComponent.DataTable, "Tonlar ve kapalı satırlar")
@Composable
internal fun DataTableTones() {
    val report = LocalExampleEvents.current
    var chosen by remember { mutableStateOf(emptySet<String>()) }
    PantrixDataTable(
        rows = TABLE_ORDERS.take(7),
        columns = remember { orderColumns(sortable = false, totalTone = DataTableTone.Info) },
        rowKey = { it.id },
        rowLabel = { it.customer },
        rowEnabled = {
            when (it.status) {
                "Teslim edildi" -> false
                else -> true
            }
        },
        rowTone = {
            when (it.status) {
                "İptal edildi" -> DataTableTone.Danger
                "Hazırlanıyor" -> DataTableTone.Warning
                else -> null
            }
        },
        selected = chosen,
        onSelectionChange = { asked ->
            chosen = asked
            report("${asked.size} satır seçili")
        },
        variant = DataTableVariant.Bordered,
        striped = true,
        tagKey = "tones"
    )
}

/**
 * Hangi kolonların, hangi sırayla görüneceği `columns` listesinin kendisidir: bir kolonu gizlemek onu listeden
 * çıkarmak, yerini değiştirmek listeyi yeniden dizmektir. Tablo bunun için ayrı bir şey tutmaz.
 *
 * Üstteki çoklu seçim kutusu gösterilecek kolonları seçtirir; tablo, kolonların tamamından seçilenleri alır. Seçim
 * ekranın durumudur: saklanırsa kullanıcı tabloyu bıraktığı gibi bulur.
 */
@DemoExample(DemoComponent.DataTable, "Kolonları seçtirme")
@Composable
internal fun DataTableColumnsChosen() {
    val all = remember { orderColumns() }
    var shown by remember { mutableStateOf(setOf("customer", "city", "total")) }
    PantrixMultiSelect(
        options = remember(all) { all.map { SelectOption(value = it.key, label = it.header) } },
        selected = shown,
        onSelectionChange = { shown = it },
        label = "Kolonlar",
        tagKey = "columns"
    )
    PantrixDataTable(
        rows = TABLE_ORDERS.take(5),
        columns = remember(all, shown) { all.filter { it.key in shown } },
        variant = DataTableVariant.Bordered,
        tagKey = "chosen"
    )
}

/**
 * Kendi stiliyle sık bir tablo: `DataTableStyle` satırların ve başlığın en az yüksekliğini, hücrelerin iç boşluğunu ve
 * kutunun köşesini verir. `expander = DataTableExpander.End` açılan satırın okunu satırın sonuna, bir listenin okunun
 * durduğu yere koyar.
 */
@DemoExample(DemoComponent.DataTable, "Kendi stiliyle sık satırlar")
@Composable
internal fun DataTableOwnStyle() {
    PantrixDataTable(
        rows = TABLE_ORDERS.take(5),
        columns = remember {
            listOf(
                DataTableColumn.text(key = "customer", header = "Müşteri") { it.customer },
                DataTableColumn.text(key = "city", header = "Şehir") { it.city },
                DataTableColumn.text(key = "total", header = "Tutar", alignment = Alignment.End) { "${it.total} ₺" }
            )
        },
        style = DataTableStyle(
            shape = ShapeRole.Small,
            headerMinHeight = 36.dp,
            rowMinHeight = 32.dp,
            cellPadding = 8.dp,
            cellVerticalPadding = 4.dp,
            expander = DataTableExpander.End
        ),
        tagKey = "dense"
    )
}

/**
 * Bir kartın içinde, kenarlarına kolonların arasındaki boşluktan geniş yer bırakan bir tablo: `edgePadding` tablonun
 * iki yanındaki boşluktur, `cellPadding` her hücrenin kendi boşluğu. Başlığın dolgusu ve çizgiler yine kenarlara kadar
 * uzanır. `rowDash` satırların arasındaki çizgiyi kesiklere böler; başlığın çizgisi düz kalır.
 *
 * Teslim edilen siparişler sessizdir (`rowQuiet`): soluk çizilirler ama kapalı değildir, satıra basmak onları da
 * açar. İptal edilen siparişin durum hücresi tutarın kolonuna da yayılır (`span`): tutar yerine neden olmadığını
 * yazar.
 */
@DemoExample(DemoComponent.DataTable, "Kenar payı, sessiz satırlar ve yayılan hücre")
@Composable
internal fun DataTableEdgeQuietSpan() {
    val report = LocalExampleEvents.current
    PantrixCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        PantrixDataTable(
            rows = TABLE_ORDERS.take(6),
            columns = remember {
                listOf(
                    DataTableColumn.text(key = "customer", header = "Müşteri") { it.customer },
                    DataTableColumn.text(key = "city", header = "Şehir", width = 96.dp) { it.city },
                    DataTableColumn(
                        key = "status",
                        header = "Durum",
                        width = 120.dp,
                        span = { if (it.status == "İptal edildi") 2 else 1 }
                    ) { order ->
                        val cancelled = order.status == "İptal edildi"
                        PantrixText(
                            text = if (cancelled) "İptal edildi, tutar iade edildi" else order.status,
                            maxLines = 1
                        )
                    },
                    DataTableColumn.text(key = "total", header = "Tutar", width = 96.dp, alignment = Alignment.End) {
                        "${it.total} ₺"
                    }
                )
            },
            rowKey = { it.id },
            rowQuiet = { it.status == "Teslim edildi" },
            onRowClick = { report("${it.customer} açıldı") },
            layout = DataTableLayout.Table,
            style = DataTableStyle(cellPadding = 6.dp, edgePadding = 20.dp, rowDash = DividerDash(dash = 3.dp)),
            tagKey = "edged"
        )
    }
}

/**
 * Bir raporun tablosu. Sıralayan her başlık, satırlar ona göre dizili değilken de iki yönlü bir işaret taşır
 * (`sortMark = DataTableSortMark.Always`). Satırların dizildiği kolonun adı ve oku birincil renkte
 * (`sortedHeaderContent`) ve daha kalın (`sortedHeaderTextStyle`) yazılır. Ok, sona yaslanan Adet ve Tutar'da da
 * adın ardında durur (`sortArrowPlace = DataTableSortArrowPlace.AfterName`).
 *
 * İptal edilen siparişler sayfanın zeminine yatar (`rowFill`): yazıları tablonunki gibi kalır. Satırın başındaki ok
 * satır boyunca bakar ve satır açılınca aşağı döner (`expanderChevron = DataTableChevron.Along`).
 *
 * Adet ve Tutar içerikleri kadar geniştir (`fitsContent = true`): başlıkları, okun yeriyle, ve en geniş değerleri
 * kadar; kalan yer Müşteri, Şehir ve Durum'a kalır.
 */
@DemoExample(DemoComponent.DataTable, "Raporun başlıkları ve dolgulu satırlar")
@Composable
internal fun DataTableReport() {
    var sort by remember { mutableStateOf(listOf(DataTableSort("total", descending = true))) }
    var open by remember { mutableStateOf(emptySet<String>()) }
    val columns = remember { orderColumns(fits = true) }
    val ground = PantrixTheme.colors.background
    PantrixDataTable(
        rows = remember(sort) { TABLE_ORDERS.take(6).sortedWith(sort.comparator(columns)) },
        columns = columns,
        rowKey = { it.id },
        sort = sort,
        onSortChange = { sort = it },
        expanded = open,
        onExpandedChange = { open = it },
        rowDetail = { PantrixText(text = "${it.customer}: ${it.items} ürün, ${it.date}") },
        style = DataTableStyle(
            expander = DataTableExpander.Start,
            sortMark = DataTableSortMark.Always,
            sortArrowPlace = DataTableSortArrowPlace.AfterName,
            expanderChevron = DataTableChevron.Along
        ),
        colors = DataTableColors(sortedHeaderContent = PantrixTheme.colors.primary.color),
        rowFill = { if (it.status == "İptal edildi") ground else Color.Unspecified },
        sortedHeaderTextStyle = TextStyle(fontWeight = FontWeight.ExtraBold),
        tagKey = "report"
    )
}

/**
 * Her siparişin durumu satırın başında ince bir çizgiyle de durur (`rowAccent`): iptal edilen kırmızı, hazırlanan
 * turuncu, teslim edilen yeşil; yoldaki siparişin çizgisi yoktur. Çizgi satırın kenarında, seçim kutusundan önce
 * durur ve satırın zeminini değiştirmez: `rowTone` bütün satırı boyar, `rowAccent` yalnızca başını işaretler.
 *
 * Çizginin genişliği, satırın üstünden ve altından uzaklığı ve kenardan uzak köşelerinin yuvarlaklığı stilden gelir
 * (`accentWidth`, `accentInset`, `accentCorner`); verilmezse 3dp genişliğinde, satır boyunca ve köşesizdir. Dar bir
 * ekranda kayıtların listesinde de her kaydın başında durur, sağdan sola dillerde sağdadır. Çizgi yalnızca çizilir:
 * ne anlama geldiğini satırın Durum hücresi söyler.
 */
@DemoExample(DemoComponent.DataTable, "Satırın başındaki işaret")
@Composable
internal fun DataTableAccents() {
    var chosen by remember { mutableStateOf(emptySet<String>()) }
    PantrixDataTable(
        rows = TABLE_ORDERS.take(6),
        columns = remember { orderColumns(sortable = false) },
        rowKey = { it.id },
        rowLabel = { it.customer },
        selected = chosen,
        onSelectionChange = { chosen = it },
        style = DataTableStyle(accentWidth = 3.dp, accentInset = 8.dp, accentCorner = 2.dp),
        rowAccent = {
            when (it.status) {
                "İptal edildi" -> DataTableTone.Danger
                "Hazırlanıyor" -> DataTableTone.Warning
                "Teslim edildi" -> DataTableTone.Success
                else -> null
            }
        },
        tagKey = "accents"
    )
}

/**
 * Siparişler iki gruba ayrılır: açık olanlar ve sonuçlananlar. `rowGroup` her satırın grubunu bir `DataTableGroup` ile
 * söyler: anahtarı (`key`), adı (`header`) ve sayısı (`count`). Tablo, art arda gelen satırların üstüne grubun
 * başlığını kendisi yazar. Sayıyı uygulama verir: gösterilen satırlar bir sayfa olabilir.
 *
 * Satırları gruplarına göre dizmek uygulamanın işidir. Burada önce açık olanlar gelir (`compareBy`), grubun içini
 * basılan başlık dizer (`then`): Tutar'a bas, iki grup da kendi içinde sıralanır. Başlıktaki kutu satırları seçer,
 * grupların başlıklarını değil. Dar bir ekranda, kayıtların listesinde de aynı başlıklar durur.
 */
@DemoExample(DemoComponent.DataTable, "Satır grupları")
@Composable
internal fun DataTableGroups() {
    var sort by remember { mutableStateOf(emptyList<DataTableSort>()) }
    var chosen by remember { mutableStateOf(emptySet<String>()) }
    val columns = remember { orderColumns() }
    val orders = TABLE_ORDERS.take(7)
    val open = orders.count { it.isOpen }
    PantrixDataTable(
        rows = remember(sort) {
            orders.sortedWith(compareBy<TableOrder> { !it.isOpen }.then(sort.comparator(columns)))
        },
        columns = columns,
        rowKey = { it.id },
        rowLabel = { it.customer },
        sort = sort,
        onSortChange = { sort = it },
        selected = chosen,
        onSelectionChange = { chosen = it },
        rowGroup = {
            if (it.isOpen) {
                DataTableGroup(key = "open", header = "Açık siparişler", count = open)
            } else {
                DataTableGroup(key = "closed", header = "Sonuçlananlar", count = orders.size - open)
            }
        },
        tagKey = "groups"
    )
}

/**
 * Başlığın içini uygulama çizer (`groupHeader`): güne göre ayrılmış siparişlerin üstünde günün adı ve o günün toplamı
 * durur. Slot grubu ve başlığın altındaki satırları alır; ne çizerse çizsin TalkBack onu başlık olarak okur.
 *
 * Başlık en az bir satır kadar yüksektir; burada stilin `groupMinHeight`'ı onu alçaltır, satırlar yerinde kalır.
 * Tablonun yüksekliği söylendiği için satırlar tablonun içinde kayar ve grupların başlıkları onlarla birlikte gider.
 */
@DemoExample(DemoComponent.DataTable, "Kendi grup başlığı")
@Composable
internal fun DataTableOwnGroupHeader() {
    PantrixDataTable(
        rows = TABLE_ORDERS,
        columns = remember { orderColumns(sortable = false) },
        modifier = Modifier.height(320.dp),
        rowKey = { it.id },
        variant = DataTableVariant.Bordered,
        style = DataTableStyle(groupMinHeight = 32.dp),
        rowGroup = { DataTableGroup(key = it.date, header = it.date) },
        groupHeader = { day, orders ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PantrixText(text = day.header, style = PantrixTheme.typography.label)
                PantrixText(text = "${orders.sumOf { it.total }} ₺", style = PantrixTheme.typography.code)
            }
        },
        tagKey = "days"
    )
}

/** Bir sipariş: tablonun bir satırı. */
private data class TableOrder(
    val id: String,
    val customer: String,
    val city: String,
    val status: String,
    val date: String,
    val items: Int,
    val total: Int
) {
    /** Siparişin henüz sonuçlanmadığı: ne teslim edildiği ne iptal edildiği. */
    val isOpen: Boolean get() = status == "Hazırlanıyor" || status == "Yolda"
}

/** Örneklerin siparişleri. */
private val TABLE_ORDERS = listOf(
    TableOrder("1041", "Deniz Arslan", "İzmir", "Hazırlanıyor", "3 Ekim", items = 3, total = 1240),
    TableOrder("1042", "Elif Kaya", "Ankara", "Yolda", "3 Ekim", items = 1, total = 320),
    TableOrder("1043", "Mert Yıldız", "İstanbul", "Teslim edildi", "2 Ekim", items = 12, total = 8750),
    TableOrder("1044", "Zeynep Demir", "Bursa", "İptal edildi", "2 Ekim", items = 2, total = 460),
    TableOrder("1045", "Can Öztürk", "İzmir", "Yolda", "1 Ekim", items = 5, total = 2100),
    TableOrder("1046", "Ayşe Şahin", "Antalya", "Teslim edildi", "1 Ekim", items = 9, total = 5600),
    TableOrder("1047", "Burak Çelik", "Ankara", "Hazırlanıyor", "30 Eylül", items = 4, total = 990),
    TableOrder("1048", "Selin Aydın", "İstanbul", "Yolda", "30 Eylül", items = 7, total = 3480),
    TableOrder("1049", "Emre Koç", "Adana", "Teslim edildi", "29 Eylül", items = 10, total = 6120),
    TableOrder("1050", "Naz Polat", "Bursa", "Hazırlanıyor", "29 Eylül", items = 6, total = 2890),
    TableOrder("1051", "Kerem Aksoy", "İzmir", "Teslim edildi", "28 Eylül", items = 8, total = 4300),
    TableOrder("1052", "İpek Güneş", "Antalya", "Yolda", "28 Eylül", items = 11, total = 7050)
)

/**
 * Bir sipariş tablosunun beş kolonu. Yazı kolonları yazılarına göre sıralanır, [textOrder] verilirse o dilin
 * alfabesiyle; adet ve tutar sayıdır ve kendi karşılaştırıcılarını verir. [totalTone] tutarın başlığını boyar; [fits]
 * adedi ve tutarı içerikleri kadar geniş yapar.
 */
private fun orderColumns(
    sortable: Boolean = true,
    textOrder: Comparator<String>? = null,
    totalTone: DataTableTone? = null,
    fits: Boolean = false
): List<DataTableColumn<TableOrder>> = listOf(
    DataTableColumn.text(
        key = "customer",
        header = "Müşteri",
        weight = 1.4f,
        sortable = sortable,
        textOrder = textOrder
    ) { it.customer },
    DataTableColumn.text(key = "city", header = "Şehir", sortable = sortable, textOrder = textOrder) { it.city },
    DataTableColumn.text(key = "status", header = "Durum", weight = 1.2f) { it.status },
    DataTableColumn.text(
        key = "items",
        header = "Adet",
        alignment = Alignment.End,
        comparator = compareBy<TableOrder> { it.items }.takeIf { sortable },
        fitsContent = fits
    ) { "${it.items}" },
    DataTableColumn.text(
        key = "total",
        header = "Tutar",
        alignment = Alignment.End,
        comparator = compareBy<TableOrder> { it.total }.takeIf { sortable },
        tone = totalTone,
        fitsContent = fits
    ) { "${it.total} ₺" }
)

/** Bir sayfada gösterilen sipariş: on iki sipariş üç sayfa eder ve sonuncusunda iki sipariş kalır. */
private const val PAGE_SIZE = 5

/** Bir sayfanın gelmesinin ne kadar sürdüğü. */
private const val LOAD_MILLIS = 500L
