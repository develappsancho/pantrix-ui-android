package com.pantrixui.android.demo.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView
import com.pantrixui.android.components.data.lazytreeview.TreeSource
import com.pantrixui.android.components.data.lazytreeview.TreeViewState
import com.pantrixui.android.components.data.lazytreeview.rememberTreeViewState
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole
import kotlinx.coroutines.launch

/**
 * Kendi alanında kayan, binlerce satırlık bir hiyerarşi: bir belgenin değerleri, bir projenin dosyaları, binlerce
 * başlıklı bir taslak. Yalnızca görünen satırlar kompoze edilir; yüz bin açık satırlı bir ağaç ekranın gösterdiği
 * kadarını kurar. Kaydıran bir sayfada duran birkaç düzine satırlık ağaç `PantrixTreeView`'dür.
 *
 * - **Kardeşi.** Satırları `PantrixTreeView`'ünkilerle aynıdır: açık dallar ve seçili satırlar ekranın durumudur
 *   (`expanded`, `selected`), seçim, onay kutuları, açınca yükleme (`loading`), süzme (`filter`) ve kılavuz çizgileri
 *   (`guides`) orada nasılsa burada da öyledir.
 * - **Kaydırma.** `rememberTreeViewState()` satırların nereye kaydığını tutar. `state.scrollToKey(key)` görünen bir
 *   satırı en kısa yoldan görünüme getirir: aşağıdaki satır alta, yukarıdaki üste gelir, görünendeki yerinde kalır.
 *   Kapalı bir dalın içindeki satır, dalı açılıp ağaç yeniden kompoze edildikten sonra getirilir: bunu dalı açan
 *   değişikliğin bir efekti yapar, `LaunchedEffect(key) { state.scrollToKey(key) }`.
 * - **Bir satırın taşıdıkları.** `TreeNode.styledLabel` etiketi kendi biçimleriyle çizer, bir belgenin sözdizimi
 *   renkleri gibi; metni `label`'ınkiyle aynıdır, süzmenin bulduğu harfler onun üstüne işaretlenir. `TreeViewStyle`'ın
 *   `labelRole`'ü etiketleri başka bir yazıyla, kodunkiyle yazar. `trailing` her satırın sonuna, düğümün kendi
 *   yazısından sonra bir şey çizer: bir etiket, bir değerin türü. Satırla birlikte okunur, kendi basışı yoktur.
 * - **Klavye.** Ağaç Tab için tek duraktır: odağın en son durduğu satır görünürdeyse o, değilse görünürdeki seçili
 *   satır ya da görünürdeki ilk satır; odak gözden uzak bir satıra gönderilmez. Oklar, Home, End, harfler ve `*`
 *   kardeşindeki gibi gezer, ağaç vardıkları satıra kayar.
 * - **Hareket.** Açılan ve kapanan dalların satırları temanın hareketiyle gelip gider, altlarındaki satırlar onunla
 *   kayar.
 * - **Boyut.** Ağaç verilen genişlik kadar geniştir. Verilen alana kadar açık satırları kadar uzun ya da modifier'ın
 *   verdiği boydadır; satırları onun içinde kayar. Kaydıran bir sütunda kendi boyu verilir. Satırların sonunda bir
 *   kaydırma çubuğu durur.
 * - **Bir kaynaktan.** Bir liste olarak verilemeyecek kadar büyük bir ağaç `source` alır: bir `TreeSource` her açık
 *   dalın kaç çocuğu olduğunu ve sıradaki çocuğunu verir, ağaç yalnızca görünen satırların düğümünü ister. Süzme ve onay
 *   kutuları bütün düğümleri okuyacağı için bu biçimde yoktur.
 * - **Otomasyon.** `tagKey` ile ağaç `LazyTreeView_<tagKey>`, bir satırı `LazyTreeView_<tagKey>.Node_<key>`, oku
 *   `LazyTreeView_<tagKey>.Twisty_<key>` olur. Basışlar düğümün anahtarıyla `LazyTreeView` olayı olarak bildirilir.
 */
@DemoPage(
    DemoComponent.LazyTreeView,
    api = [
        "PantrixLazyTreeView",
        "TreeViewState",
        "rememberTreeViewState",
        "TreeNode",
        "TreeViewStyle",
        "TreeRowAction",
        "TreeSource"
    ]
)
internal object LazyTreeViewDemo

/**
 * Yüz siparişin her birinde yüz kalem: on bin satırdan fazlası, yalnızca görünenleri kompoze edilir. "Seçiliye git"
 * seçili kalemi görünüme getirir. "Sipariş 73, kalem 42" o siparişin dalını açar, kalemi seçer ve ağaç onu
 * gösterdikten sonra bir efektle oraya kayar.
 */
@DemoExample(
    DemoComponent.LazyTreeView,
    "On bin satırlık bir belge",
    uses = ["ORDER_TREE", "itemKey", "ORDER_COUNT", "ITEMS_EACH"]
)
@Composable
internal fun LazyTreeViewOrders() {
    var open by rememberSaveable { mutableStateOf(setOf("orders")) }
    var chosen by rememberSaveable { mutableStateOf(setOf(itemKey(order = 2, item = 5))) }
    val tree: TreeViewState = rememberTreeViewState()
    val scope = rememberCoroutineScope()
    // Dalı açılan kalem, ağaç onu gösterdikten sonra görünüme getirilir.
    var target by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(target) {
        target?.let { tree.scrollToKey(it) }
        target = null
    }
    PantrixLazyTreeView(
        nodes = ORDER_TREE,
        expanded = open,
        onExpandedChange = { open = it },
        modifier = Modifier.fillMaxWidth().height(360.dp),
        state = tree,
        selection = TreeSelection.Single,
        selected = chosen,
        onSelectionChange = { chosen = it },
        guides = true,
        tagKey = "orders"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Seçiliye git",
            onClick = { scope.launch { chosen.firstOrNull()?.let { tree.scrollToKey(it) } } },
            variant = ButtonVariant.Outline,
            tagKey = "reveal"
        )
        PantrixButton(
            text = "Sipariş 73, kalem 42",
            onClick = {
                val key = itemKey(order = 73, item = 42)
                open = open + "order73"
                chosen = setOf(key)
                target = key
            },
            variant = ButtonVariant.Outline,
            tagKey = "jump"
        )
    }
    PantrixText(
        text = "Seçilen: ${chosen.firstOrNull() ?: "yok"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * Bir kişinin JSON belgesi: anahtarlar temanın birincil renginde (`styledLabel`), etiketler kodun yazısında
 * (`TreeViewStyle(labelRole = TypeRole.Code)`), her değerin türü satırın sonunda bir etiketle (`trailing`).
 *
 * Bir bağlantı olan değerin satırının bir eylemi var (`rowAction`): sondaki düğme bağlantıyı açar ve satırı seçmez.
 * Bir klavyede odaktaki satırda Shift+Enter, TalkBack'te satırın eylemleri aynı işi görür. Örnek bağlantıyı açmaz,
 * açılacak adresi altına yazar.
 */
@DemoExample(
    DemoComponent.LazyTreeView,
    "Kod yazısında anahtarlar, sonda türleri",
    uses = ["personOf", "KINDS", "LINKS"]
)
@Composable
internal fun LazyTreeViewDocument() {
    var open by rememberSaveable { mutableStateOf(setOf("$", "$.address")) }
    var asked by rememberSaveable { mutableStateOf<String?>(null) }
    val key = PantrixTheme.colors.primary.color
    val nodes = remember(key) { personOf(key) }
    PantrixLazyTreeView(
        nodes = nodes,
        expanded = open,
        onExpandedChange = { open = it },
        modifier = Modifier.fillMaxWidth().height(320.dp),
        guides = true,
        trailing = { node -> KINDS[node.key]?.let { PantrixTag(text = it) } },
        style = TreeViewStyle(labelRole = TypeRole.Code),
        rowAction = { node ->
            LINKS[node.key]?.let { address ->
                TreeRowAction(icon = PantrixIcons.ExternalLink, label = "Bağlantıyı aç") { asked = address }
            }
        },
        tagKey = "person"
    )
    PantrixText(
        text = "Açılacak bağlantı: ${asked ?: "yok"}",
        style = PantrixTheme.typography.footnote,
        color = PantrixTheme.colors.textSecondary
    )
}

/**
 * On bin satırda süzme: alana yazılan, adlarda aranır; bulunan kalemler ve durdukları siparişler görünür, bulunan
 * harfler işaretlenir. "kalem 42" yazınca yüz siparişin her birinden bir kalem kalır.
 */
@DemoExample(
    DemoComponent.LazyTreeView,
    "On bin satırda süzme",
    uses = ["ORDER_TREE", "itemKey", "ORDER_COUNT", "ITEMS_EACH"]
)
@Composable
internal fun LazyTreeViewFiltered() {
    val query = rememberTextFieldState()
    var open by rememberSaveable { mutableStateOf(setOf("orders")) }
    PantrixTextField(
        state = query,
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Kalemlerde ara",
        showClearButton = true,
        contentDescription = "Kalemlerde ara",
        tagKey = "order_search"
    )
    PantrixLazyTreeView(
        nodes = ORDER_TREE,
        expanded = open,
        onExpandedChange = { open = it },
        modifier = Modifier.fillMaxWidth().height(320.dp),
        filter = query.text.toString(),
        tagKey = "orders_filtered"
    )
}

/**
 * Bir kaynaktan yüz bin kayıt (`source`, `TreeSource`): ağaç her açık dalın kaç çocuğu olduğunu ve sıradaki çocuğunu
 * kaynaktan ister, düğümü yalnızca satırı görünmek üzereyken kurar; kaydırılıp geçilen satırlar hiç kurulmaz.
 * "Kayıt 50000'e git" o kaydın yerini kaynağın anahtardan söylediği sıradan bulur (`TreeSource.indexOf`).
 *
 * "Arşiv"in çocukları henüz yüklenmedi: düğümü kaç tane olacağını söyler (`TreeNode.childCount`) ve ekran okuyucu
 * kapalı satırda bunu duyar. Açınca yerinde bir yükleme göstergesi döner.
 */
@DemoExample(DemoComponent.LazyTreeView, "Bir kaynaktan yüz bin kayıt", uses = ["RecordsSource", "RECORD_FIELDS"])
@Composable
internal fun LazyTreeViewSource() {
    val source = remember { RecordsSource(count = 100_000) }
    var open by rememberSaveable { mutableStateOf(setOf("records")) }
    val tree = rememberTreeViewState()
    val scope = rememberCoroutineScope()
    PantrixLazyTreeView(
        source = source,
        expanded = open,
        onExpandedChange = { open = it },
        modifier = Modifier.fillMaxWidth().height(320.dp),
        state = tree,
        loading = setOf("archive").intersect(open),
        tagKey = "records"
    )
    PantrixButton(
        text = "Kayıt 50000'e git",
        onClick = { scope.launch { tree.scrollToKey("record/49999") } },
        variant = ButtonVariant.Outline,
        tagKey = "go_to_record"
    )
}

/**
 * Yüz bin kaydın kaynağı: en üstte "Kayıtlar" ve henüz yüklenmemiş "Arşiv", her kayıtta üç alan. Bir kaydın yerini
 * anahtarındaki sayı söyler.
 */
private class RecordsSource(private val count: Int) : TreeSource {
    override fun childCount(parent: TreeNode?): Int = when {
        parent == null -> 2
        parent.key == "records" -> count
        parent.key.startsWith("record/") -> RECORD_FIELDS.size
        else -> 0
    }

    override fun childAt(
        parent: TreeNode?,
        index: Int
    ): TreeNode = when {
        parent == null && index == 0 -> TreeNode("records", "Kayıtlar", hasChildren = true, trailing = "$count")
        parent == null -> TreeNode("archive", "Arşiv", hasChildren = true, childCount = 1_200)
        parent.key == "records" -> TreeNode("record/$index", "Kayıt ${index + 1}", hasChildren = true)
        else -> TreeNode("${parent.key}/${RECORD_FIELDS[index]}", RECORD_FIELDS[index])
    }

    override fun indexOf(
        parent: TreeNode?,
        key: String
    ): Int = when {
        parent == null -> listOf("records", "archive").indexOf(key)
        parent.key == "records" -> key.removePrefix("record/").toIntOrNull()?.takeIf { it in 0 until count } ?: -1
        else -> RECORD_FIELDS.indexOf(key.removePrefix("${parent.key}/"))
    }
}

/** Bir kaydın alanları. */
private val RECORD_FIELDS = listOf("ad", "şehir", "tutar")

/** Sipariş [order]'ın kalemi [item]'ın anahtarı. */
private fun itemKey(
    order: Int,
    item: Int
): String = "order$order.item$item"

/** Bir mağazanın yüz siparişi, her birinde yüz kalem ve fiyatları. */
private val ORDER_TREE: List<TreeNode> = listOf(
    TreeNode(
        key = "orders",
        label = "Siparişler",
        children = (1..ORDER_COUNT).map { order ->
            TreeNode(
                key = "order$order",
                label = "Sipariş $order",
                children = (1..ITEMS_EACH).map { item ->
                    TreeNode(
                        key = itemKey(order, item),
                        label = "Kalem $item",
                        trailing = "${(order * item) % 90 + 10} TL"
                    )
                }
            )
        }
    )
)

/** Bir kişinin belgesi, anahtarları [key] renginde. */
private fun personOf(key: Color): List<TreeNode> {
    fun value(
        at: String,
        name: String,
        value: String = "",
        children: List<TreeNode> = emptyList(),
        tag: String? = null
    ) = TreeNode(
        key = at,
        label = if (value.isEmpty()) name else "$name: $value",
        children = children,
        tagKey = tag,
        styledLabel = buildAnnotatedString {
            withStyle(SpanStyle(color = key)) { append(name) }
            if (value.isNotEmpty()) append(": $value")
        }
    )
    return listOf(
        value(
            "$",
            "kişi",
            children = listOf(
                value("$.name", "ad", "\"Ada\""),
                value("$.web", "web", "\"https://example.com/ada\"", tag = "web"),
                value("$.born", "doğum", "1815"),
                value(
                    "$.address",
                    "adres",
                    children = listOf(
                        value("$.address.city", "şehir", "\"Londra\""),
                        value("$.address.zip", "posta", "\"W1\"")
                    )
                ),
                value("$.tags", "etiketler", children = listOf(value("$.tags[0]", "0", "\"matematik\""))),
                value("$.alive", "yaşıyor", "false")
            )
        )
    )
}

/** Belgedeki her değerin türü, anahtarına göre. */
private val KINDS = mapOf(
    "$" to "nesne",
    "$.name" to "metin",
    "$.web" to "bağlantı",
    "$.born" to "sayı",
    "$.address" to "nesne",
    "$.address.city" to "metin",
    "$.address.zip" to "metin",
    "$.tags" to "dizi",
    "$.tags[0]" to "metin",
    "$.alive" to "mantıksal"
)

/** Belgede bağlantı olan değerler ve adresleri, anahtarlarına göre. */
private val LINKS = mapOf("$.web" to "https://example.com/ada")

private const val ORDER_COUNT = 100
private const val ITEMS_EACH = 100
