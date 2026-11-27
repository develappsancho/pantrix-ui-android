package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.HorizontalScrollFrame
import com.pantrixui.android.foundation.adaptive.BoxWithPantrixWindow
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.isNarrow
import com.pantrixui.android.foundation.adaptive.isShort
import com.pantrixui.android.foundation.adaptive.responsive
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * Örnek vaka: bir sipariş tablosu. Yer genişken sütunlu düz bir tablo, dar yerde kartlardan bir liste.
 *
 * Bu bir ekran değil bileşendir, o yüzden pencereye değil kendisine verilen yere bakar. Aynı tablo geniş bir
 * pencerede dar bir panelin içine konabilir; pencereye sorsaydı orada da tablo çizer ve sığmazdı. Bileşen kendi yerini
 * `BoxWithPantrixWindow` ile öğrenir: kutu, içeriğine verilen yeri bir pencere gibi söyler ve bir ekranın pencereye
 * sorduğu her şeyi kutu için cevaplar.
 *
 * - **Kendi yeri.** `BoxWithPantrixWindow(modifier) { box -> ... }` içeriğine alabileceği en fazla yeri söyler:
 *   altında `BoxWithConstraints` vardır, söylediği onun `maxWidth` ve `maxHeight`'ıdır.
 * - **Aynı yardımcılar.** `box` bir `PantrixWindow`'dur: `box.isNarrow`, `box.byWidth(...)`,
 *   `box.widthClass >= WindowWidthClass.Expanded`. Ekran pencereye ne soruyorsa bileşen kutusuna onu sorar.
 * - **Pencerenin sınırları.** Kutu, temanın penceresi hangi sınırlarla sınıflanıyorsa onlarla sınıflanır; bileşenin
 *   kendi eşikleri `breakpoints` ile verilir.
 * - **Gereksiz yere kurulmaz.** Kutunun bir sınıfını okuyan içerik o sınıf değişince yeniden kurulur,
 *   `BoxWithConstraints`'in içeriği gibi her boyutta değil. `size` okuyan her değişimi izler.
 * - **Yükseklik pencereden.** Kaydırılan bir sayfada kutunun alabileceği yüksekliğin sonu yoktur: yükseklik sınıfı
 *   `Expanded` okunur ve kutu hiçbir zaman kısa değildir. Genişlik kutuya, yükseklik pencereye sorulur.
 * - **Kutu düzdür.** Kat yeri pencerenindir: duruş pencereye sorulur. Kutuyu nerede kestiğini
 *   `rememberFoldsInNode()` söyler; "İki panel" sayfası onu anlatır.
 * - **Kutunun ölçüleri.** `PantrixTheme.layout(box)` kenar boşluğunu ve sütun arasını pencerenin değil kutunun
 *   sınıfına göre verir.
 * - **İçindekilere pencere olarak.** Kutunun içinde `PantrixTheme.window` ve `responsive` yine pencereye sorar; her
 *   şey kutuya sorsun istenirse kutu `LocalPantrixWindow` ile içeriğe verilir.
 * - **İçeriğin yeri.** `contentAlignment` kutudan küçük içeriği yerleştirir; `propagateMinConstraints` içeriği en az
 *   kutunun en küçük boyutu kadar yapar.
 * - **Ölçülürken kurulur.** `BoxWithConstraints` gibi içeriğini ölçülürken kurar: `IntrinsicSize` ile boyutlanan bir
 *   satırın ya da sütunun içine konmaz.
 */
@DemoPage(
    DemoComponent.AdaptiveTable,
    api = [
        "BoxWithPantrixWindow",
        "PantrixWindow",
        "PantrixWindow.isNarrow",
        "PantrixWindow.isShort",
        "PantrixWindow.byWidth",
        "LocalPantrixWindow",
        "WindowWidthClass",
        "WindowHeightClass",
        "PantrixBreakpoints",
        "PantrixLayout"
    ]
)
internal object AdaptiveTableDemo

/**
 * `OrdersTable` iki kez durur: sayfanın genişliğinde ve 280 dp'lik bir kutuda. Bileşen pencereye değil kendi kutusuna
 * sorar (`box.isNarrow`): 600 dp'den dar yerde liste, 600 dp'den itibaren tablodur. Tarih sütunu 840 dp'den itibaren
 * görünür.
 *
 * Telefonda ikisi de listedir. Telefonu çevirince ya da pencereyi genişletince üstteki, kendisine 600 dp kaldığında
 * tabloya döner; alttaki liste kalır. Karttaki pencere seçicisi aynı şeyi pencereye dokunmadan gösterir: "Dar"da ikisi
 * de listedir, "Geniş"te üstteki tablo, alttaki listedir. "Gerçek"te üstteki, pencere `Medium` okurken de liste
 * olabilir: yan menü ve sayfanın kenarları pencerenin genişliğinden pay alır. Pencereye sorsaydı kalan o dar yere
 * tablo dizerdi.
 *
 * Seçili sipariş bileşenin dışında, iki görünümün üstünde tutulur: içlerinde dursaydı görünüm değişince kaybolurdu.
 * Alttaki listede bir karta bas: aynı sipariş üstteki görünümde de seçilidir.
 */
@DemoExample(DemoComponent.AdaptiveTable, "Aynı bileşen, iki ayrı yerde", uses = ["OrdersTable"], windowed = true)
@Composable
internal fun AdaptiveTableOwnRoom() {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    PantrixText(text = "Sayfanın genişliğinde", style = PantrixTheme.typography.label)
    OrdersTable(
        orders = ORDERS,
        selectedId = selectedId,
        onSelect = { selectedId = it },
        modifier = Modifier.fillMaxWidth(),
        tagKey = "page"
    )
    PantrixText(text = "Aynı bileşen, 280 dp'lik bir kutuda", style = PantrixTheme.typography.label)
    OrdersTable(
        orders = ORDERS,
        selectedId = selectedId,
        onSelect = { selectedId = it },
        modifier = Modifier.width(280.dp),
        tagKey = "box"
    )
    PantrixText(text = "Seçili sipariş: ${selectedId?.let { "#$it" } ?: "yok"}", tagKey = "selected_order")
}

/**
 * Bileşenin üç hâli, pencereye dokunmadan: kutunun genişliği seçilir. 320 dp'de liste, 700 dp'de dört sütunlu tablo,
 * 900 dp'de tarih sütunuyla beş sütun. Kutu ekrandan genişse yana kaydırılır.
 *
 * Pencere hiç değişmedi; değişen, bileşene verilen yerdir. Listeyi `box.isNarrow`, tarih sütununu
 * `box.widthClass >= WindowWidthClass.Expanded` seçer. Bir satır seç ve genişliği değiştir: seçim kalır.
 */
@DemoExample(DemoComponent.AdaptiveTable, "Genişliği seçilen kutu")
@Composable
internal fun AdaptiveTableBoxWidths() {
    var width by rememberSaveable { mutableIntStateOf(320) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    PantrixSegmentButton(
        options = listOf(
            SegmentOption(value = 320, label = "320 dp", tagKey = "320"),
            SegmentOption(value = 700, label = "700 dp", tagKey = "700"),
            SegmentOption(value = 900, label = "900 dp", tagKey = "900")
        ),
        selected = width,
        onSelect = { width = it },
        tagKey = "box_width"
    )
    HorizontalScrollFrame {
        OrdersTable(
            orders = ORDERS,
            selectedId = selectedId,
            onSelect = { selectedId = it },
            modifier = Modifier.width(width.dp),
            tagKey = "sized"
        )
    }
}

/**
 * Kutu, temanın penceresi hangi sınırlarla sınıflanıyorsa onlarla sınıflanır: ürün pencereye kendi sınırlarını
 * verdiyse bileşenleri de onlara uyar, bir şey yazmak gerekmez. Bileşenin kendi eşikleri varsa `breakpoints` ile
 * verilir.
 *
 * İki kutu da 240 dp genişliğindedir. İlki pencerenin sınırlarıyla sınıflanır ve `Compact`'tır. İkincisine `Medium`'u
 * 200 dp'de başlayan sınırlar verildi: aynı genişlikte `Medium` okunur ve dar değildir. Pencerenin boyutu ikisini de
 * değiştirmez.
 */
@DemoExample(DemoComponent.AdaptiveTable, "Kutunun sınırları")
@Composable
internal fun AdaptiveTableBreakpoints() {
    val frame = Modifier.width(240.dp).border(1.dp, PantrixTheme.colors.border, PantrixTheme.shapes.md)
    BoxWithPantrixWindow(modifier = frame) { box ->
        PantrixText(
            text = "Pencerenin sınırlarıyla: ${box.widthClass.name}",
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            tagKey = "box_window_breakpoints"
        )
    }
    BoxWithPantrixWindow(modifier = frame, breakpoints = PantrixBreakpoints(medium = 200.dp)) { box ->
        PantrixText(
            text = "Medium 200 dp'de başlarsa: ${box.widthClass.name}",
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            tagKey = "box_own_breakpoints"
        )
    }
}

/**
 * Kaydırılan bir sayfanın içinde bir kutunun alabileceği yüksekliğin sonu yoktur: yükseklik sınıfı `Expanded` okunur
 * ve `box.isShort` hiçbir zaman true olmaz. Bu yüzden bileşen genişliği kutusuna, yüksekliği pencereye sorar.
 *
 * İlk kutu bu sayfanın içinde, yüksekliği verilmeden durur. İkincisine 72 dp yükseklik verildi: yüksekliği sınırlı
 * bir kutu kendi yüksekliğini söyler ve kısadır. Son satır pencerenin cevabıdır: yatay tutulan bir telefonda ya da
 * 480 dp'den kısa bir pencerede evet yazar. Karttaki pencere seçicisinden "Kısa"yı seç: son satır değişir, iki kutunun
 * cevabı değişmez.
 */
@DemoExample(DemoComponent.AdaptiveTable, "Genişlik kutudan, yükseklik pencereden", windowed = true)
@Composable
internal fun AdaptiveTableHeight() {
    val frame = Modifier.fillMaxWidth().border(1.dp, PantrixTheme.colors.border, PantrixTheme.shapes.md)
    BoxWithPantrixWindow(modifier = frame) { box ->
        PantrixText(
            text = "Yüksekliği verilmeyen kutu: ${box.heightClass.name}, isShort: " +
                if (box.isShort) "evet" else "hayır",
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            tagKey = "box_free_height"
        )
    }
    BoxWithPantrixWindow(modifier = frame.height(72.dp)) { box ->
        PantrixText(
            text = "72 dp'lik kutu: ${box.heightClass.name}, isShort: " + if (box.isShort) "evet" else "hayır",
            modifier = Modifier.padding(PantrixTheme.spacing.md),
            tagKey = "box_fixed_height"
        )
    }
    val window = PantrixTheme.window
    PantrixText(
        text = "Pencere: ${window.heightClass.name}, isShort: " + if (window.isShort) "evet" else "hayır",
        tagKey = "window_height"
    )
}

/**
 * `PantrixTheme.layout` ölçüleri pencerenin sınıfına göre verir. Kendi kutusuna bakan bir bileşen
 * `PantrixTheme.layout(box)` diye sorar ve kutunun sınıfının ölçülerini alır: kutunun yeri pencereninki değildir.
 *
 * Kutu 240 dp genişliğindedir, içindeki iki dikdörtgenin arası onun sütun arasıdır. Altındaki satırlar ikisini yan
 * yana yazar: 840 dp'den itibaren pencerenin sütun arası büyür, kutununki aynı kalır. Ondan dar bir pencerede ikisi
 * eşittir. Karttaki pencere seçicisinden "Dar" ve "Geniş"i dene: yalnızca pencereninki değişir.
 */
@DemoExample(DemoComponent.AdaptiveTable, "Kutunun ölçüleri", windowed = true)
@Composable
internal fun AdaptiveTableLayoutOfTheBox() {
    BoxWithPantrixWindow(modifier = Modifier.width(240.dp)) { box ->
        val gutter = PantrixTheme.layout(box).gutter
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            Row(horizontalArrangement = Arrangement.spacedBy(gutter)) {
                repeat(2) {
                    PantrixSurface(
                        modifier = Modifier.weight(1f).height(48.dp),
                        color = PantrixTheme.colors.neutral.container
                    ) {}
                }
            }
            PantrixText(text = "Kutunun sütun arası: ${gutter.value.roundToInt()} dp", tagKey = "box_gutter")
            PantrixText(
                text = "Pencerenin sütun arası: ${PantrixTheme.layout.gutter.value.roundToInt()} dp",
                tagKey = "window_gutter"
            )
        }
    }
}

/**
 * Kutunun içinde `PantrixTheme.window` ve `responsive(...)` yine pencereye sorar. İçteki her şey kutuya sorsun
 * isteniyorsa, içeriği kendi başına bir ekran olan bir panelde olduğu gibi, kutu içeriğe pencere olarak verilir:
 * `CompositionLocalProvider(LocalPantrixWindow provides box)`.
 *
 * Kutu 240 dp genişliğindedir. İlk satır `responsive`'i olduğu gibi çağırır: cevabı pencereninkidir. İkincisi kutu
 * verildikten sonra çağırır: cevabı kutununkidir, dar. Dar bir pencerede iki satır aynı şeyi yazar; farkı görmek için
 * karttaki pencere seçicisinden "Geniş"i seç ya da telefonu çevir.
 */
@DemoExample(DemoComponent.AdaptiveTable, "Kutuyu içindekilere pencere olarak vermek", windowed = true)
@Composable
internal fun AdaptiveTableBoxAsWindow() {
    BoxWithPantrixWindow(modifier = Modifier.width(240.dp)) { box ->
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixText(
                text = "Pencereye sorar: ${responsive(compact = "dar", medium = "geniş")}",
                tagKey = "asks_window"
            )
            CompositionLocalProvider(LocalPantrixWindow provides box) {
                PantrixText(
                    text = "Kutuya sorar: ${responsive(compact = "dar", medium = "geniş")}",
                    tagKey = "asks_box"
                )
            }
        }
    }
}

/**
 * `contentAlignment` kutudan küçük içeriği kutunun içinde yerleştirir: ilk kutuda yazı ortadadır.
 * `propagateMinConstraints` kutunun en küçük boyutunu içeriğe de verir: ikinci kutunun yüksekliği 72 dp'dir ve içindeki
 * yüzey, kendisine bir boyut verilmediği hâlde, kutuyu doldurur.
 */
@DemoExample(DemoComponent.AdaptiveTable, "İçeriğin kutudaki yeri")
@Composable
internal fun AdaptiveTableContentPlacement() {
    val frame = Modifier
        .fillMaxWidth()
        .height(72.dp)
        .border(1.dp, PantrixTheme.colors.border, PantrixTheme.shapes.md)
    BoxWithPantrixWindow(modifier = frame, contentAlignment = Alignment.Center) { box ->
        PantrixText(text = "Ortadaki içerik, ${box.widthClass.name} bir kutuda", tagKey = "box_centered")
    }
    BoxWithPantrixWindow(modifier = frame, propagateMinConstraints = true) { box ->
        PantrixSurface(color = PantrixTheme.colors.primary.container) {
            PantrixText(
                text = "Kutuyu dolduran içerik, ${box.widthClass.name} bir kutuda",
                modifier = Modifier.padding(PantrixTheme.spacing.md),
                tagKey = "box_filled"
            )
        }
    }
}

/**
 * Sipariş tablosu: kendisine verilen yer genişse sütunlu bir tablo, darsa kartlardan bir liste.
 *
 * `BoxWithPantrixWindow` bileşene verilen yeri bir pencere olarak söyler: bir ekranın pencereye sorduğu her şeyi
 * kutu için cevaplar (`isNarrow`, `byWidth`, `widthClass >= …`). Kutu, temanın penceresi hangi sınırlarla
 * sınıflanıyorsa onlarla sınıflanır: ürün kendi sınırlarını verdiyse bileşen de onlara uyar.
 *
 * Seçim dışarıdan gelir ([selectedId]) ve dışarıya bildirilir ([onSelect]): iki görünüm de aynı seçimi gösterir.
 *
 * @param tagKey sayfada bileşenden iki tane olduğu için satırların otomasyon etiketine eklenen ad.
 */
@Composable
internal fun OrdersTable(
    orders: List<Order>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    tagKey: String = "orders"
) {
    // Bileşenin kendi kutusu, pencere gibi. İçerik kutunun boyutu her değiştiğinde değil, burada okunan genişlik
    // sınıfı değiştiğinde yeniden kurulur.
    BoxWithPantrixWindow(modifier = modifier) { box ->
        if (box.isNarrow) {
            OrderList(orders, selectedId, onSelect, tagKey)
        } else {
            // Orta genişlikte dört sütun; tarih, Expanded'dan itibaren beşinci sütundur.
            OrderGrid(orders, selectedId, onSelect, tagKey, showDate = box.widthClass >= WindowWidthClass.Expanded)
        }
    }
}

/** Dar yerdeki görünüm: her sipariş bir kart, bilgileri iki satırda. */
@Composable
private fun OrderList(
    orders: List<Order>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    tagKey: String
) {
    val spacing = PantrixTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        orders.forEach { order ->
            PantrixCard(
                modifier = Modifier.fillMaxWidth(),
                // Seçili kartın zemini dolar: seçim iki görünümde de görünür.
                variant = if (order.id == selectedId) CardVariant.Filled else CardVariant.Outlined,
                onClick = { onSelect(order.id) },
                contentPadding = PaddingValues(spacing.md),
                tagKey = "${tagKey}_card_${order.id}"
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PantrixText(
                        text = order.customer,
                        modifier = Modifier.weight(1f),
                        style = PantrixTheme.typography.label
                    )
                    PantrixText(text = order.total)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PantrixText(
                        text = "#${order.id} · ${order.date}",
                        modifier = Modifier.weight(1f),
                        style = PantrixTheme.typography.footnote,
                        color = PantrixTheme.colors.textSecondary
                    )
                    PantrixChip(label = order.status, onClick = null)
                }
            }
        }
    }
}

/** Geniş yerdeki görünüm: başlık satırı ve sütunları olan düz bir tablo. [showDate] tarih sütununu açar. */
@Composable
private fun OrderGrid(
    orders: List<Order>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    tagKey: String,
    showDate: Boolean
) {
    val colors = PantrixTheme.colors
    PantrixSurface(border = colors.border, shape = PantrixTheme.shapes.md) {
        Column {
            OrderRow(modifier = Modifier.testTag("${tagKey}_header")) {
                HeaderCell("Sipariş", weight = ID_WEIGHT)
                HeaderCell("Müşteri", weight = CUSTOMER_WEIGHT)
                if (showDate) HeaderCell("Tarih", weight = DATE_WEIGHT)
                HeaderCell("Durum", weight = STATUS_WEIGHT)
                HeaderCell("Tutar", weight = TOTAL_WEIGHT, align = TextAlign.End)
            }
            orders.forEach { order ->
                val selected = order.id == selectedId
                PantrixHorizontalDivider()
                OrderRow(
                    modifier = Modifier
                        .testTag("${tagKey}_row_${order.id}")
                        .selectable(selected = selected, onClick = { onSelect(order.id) })
                        .background(if (selected) colors.primary.container else Color.Transparent)
                ) {
                    val text = if (selected) colors.primary.onContainer else Color.Unspecified
                    Cell("#${order.id}", weight = ID_WEIGHT, color = text)
                    Cell(order.customer, weight = CUSTOMER_WEIGHT, color = text)
                    if (showDate) Cell(order.date, weight = DATE_WEIGHT, color = text)
                    Cell(order.status, weight = STATUS_WEIGHT, color = text)
                    Cell(order.total, weight = TOTAL_WEIGHT, color = text, align = TextAlign.End)
                }
            }
        }
    }
}

/** Tablonun bir satırı: hücreler yan yana, satırın genişliğini paylaşır. */
@Composable
private fun OrderRow(
    modifier: Modifier = Modifier,
    cells: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PantrixTheme.spacing.md, vertical = PantrixTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        content = cells
    )
}

@Composable
private fun RowScope.HeaderCell(
    text: String,
    weight: Float,
    align: TextAlign = TextAlign.Start
) {
    PantrixText(
        text = text,
        modifier = Modifier.weight(weight),
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary,
        textAlign = align,
        maxLines = 1
    )
}

@Composable
private fun RowScope.Cell(
    text: String,
    weight: Float,
    color: Color,
    align: TextAlign = TextAlign.Start
) {
    PantrixText(text = text, modifier = Modifier.weight(weight), color = color, textAlign = align, maxLines = 1)
}

/** Bir sipariş: tabloda bir satır, listede bir kart. */
internal data class Order(
    val id: String,
    val customer: String,
    val date: String,
    val status: String,
    val total: String
)

internal val ORDERS = listOf(
    Order("1042", "Ayşe Yılmaz", "02.10.2026", "Hazırlanıyor", "1.240 TL"),
    Order("1041", "Mehmet Demir", "02.10.2026", "Kargoda", "380 TL"),
    Order("1040", "Zeynep Kaya", "01.10.2026", "Teslim edildi", "2.915 TL"),
    Order("1039", "Can Öztürk", "30.09.2026", "Teslim edildi", "640 TL"),
    Order("1038", "Elif Şahin", "29.09.2026", "İptal", "95 TL")
)

// Sütunların satırın genişliğinden aldığı paylar.
private const val ID_WEIGHT = 0.8f
private const val CUSTOMER_WEIGHT = 2f
private const val DATE_WEIGHT = 1.2f
private const val STATUS_WEIGHT = 1.4f
private const val TOTAL_WEIGHT = 1f
