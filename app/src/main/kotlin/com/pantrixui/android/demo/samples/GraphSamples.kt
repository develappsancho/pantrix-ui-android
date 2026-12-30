package com.pantrixui.android.demo.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.graph.GraphColors
import com.pantrixui.android.components.data.graph.GraphDirection
import com.pantrixui.android.components.data.graph.GraphFoldButton
import com.pantrixui.android.components.data.graph.GraphGround
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphLinkShape
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.GraphPanning
import com.pantrixui.android.components.data.graph.GraphStyle
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.data.graph.PantrixGraphZoom
import com.pantrixui.android.components.data.graph.expandedToLevel
import com.pantrixui.android.components.data.graph.rememberGraphState
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.buttongroup.GroupButton
import com.pantrixui.android.components.elements.buttongroup.PantrixButtonGroup
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.DemoExample
import com.pantrixui.android.demo.catalog.DemoPage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * Düğümler ve aralarındaki bağlar, kartlar olarak: bir belgenin yapısı, bir ekip, bir işin adımları. Kartların yerini
 * grafik kendisi bulur; zemin sürüklenir ve yakınlaştırılır.
 *
 * - **Yerleşim.** Hiçbir düğüme iki bağ gelmiyorsa grafik bir ağaçtır: her ebeveyn çocuklarının ortasında, her alt
 *   ağaç bir öncekine sınırlarının el verdiği kadar yakın. Gelen varsa katmanlara dizilir, bağların en az kesiştiği
 *   sırayla. Döngüyü kapatan bağ kesik çizgiyle, geriye çizilir ve tanılama onu bildirir.
 * - **Yön.** `GraphDirection.StartToEnd` baştan sona (Arapçada sağdan sola), `TopToBottom` yukarıdan aşağı.
 * - **Kart.** Çerçeve grafiğin, içi uygulamanın: `GraphNodeScope` kartın seçili, odakta, açık olup olmadığını söyler.
 *   Boyutu verilen kart oluşturulmadan yerleşir ve yalnızca görünürken oluşturulur; verilmeyen bir kez ölçülür.
 * - **Seçim ve kapama.** Seçili kart ve açık kartlar uygulamanındır (`selectedKey`, `expanded`). `GraphFoldButton`
 *   kartı kapatır ve açar; `expandedToLevel` bir düzeye kadar açar. Kartlar yeni yerlerine kayar; basılan kart
 *   ekranda yerinde kalır.
 * - **Gezinme.** Sürükleme ve iki parmak; bir fareyle tekerlek, Ctrl ile tekerlek yakınlaştırır. `GraphState`
 *   yakınlaştırır, sığdırır ve bir kartı görünüme getirir; `PantrixGraphZoom` aynı düğmeleri ekranın kendi yerine
 *   koyar.
 * - **Klavye ve ekran okuyucu.** Oklar grafiğin yönünde karttan karta gider, Enter seçer, + ve − yakınlaştırır, 0
 *   sığdırır. Ekran okuyucu kartı adı, kardeşleri arasındaki yeri ve düzeyiyle, ağacın sırasıyla okur.
 * - **Otomasyon.** `tagKey` ile grafik `Graph_<tagKey>`, kartları `Graph_<tagKey>.Node_<anahtar>` olur.
 */
@DemoPage(
    DemoComponent.Graph,
    api = [
        "PantrixGraph", "GraphNode", "GraphLink", "GraphDirection", "GraphGround", "GraphLinkShape", "GraphStyle",
        "GraphColors", "GraphState", "rememberGraphState", "GraphNodeScope", "GraphNodeScope.GraphFoldButton",
        "PantrixGraphZoom", "GraphPanning", "expandedToLevel"
    ]
)
internal object GraphDemo

/**
 * Bir siparişin yapısı, her nesne ve dizi bir kart: başında adı ve sayısı, satırlarında tek satırlık değerleri.
 * İçindeki nesne ve dizi kendi kartıdır, ona anahtarıyla ya da sırasıyla bağlıdır. Seçili kartın başı boyanır;
 * düzey düğmeleri `expandedToLevel` ile açar, kartın oku kapatır.
 */
@DemoExample(DemoComponent.Graph, "Bir belgenin yapısı")
@Composable
internal fun GraphDocument() {
    var chosen by remember { mutableStateOf("customer") }
    var open by remember { mutableStateOf(expandedToLevel(ORDER_NODES, ORDER_LINKS, level = 3)) }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButtonGroup(
            buttons = LEVELS.map { (name, level, tagKey) ->
                GroupButton(
                    text = name,
                    onClick = { open = expandedToLevel(ORDER_NODES, ORDER_LINKS, level) },
                    tagKey = tagKey
                )
            },
            size = ButtonSize.Small
        )
        PantrixGraph(
            nodes = ORDER_NODES,
            links = ORDER_LINKS,
            modifier = Modifier.fillMaxWidth().height(420.dp),
            selectedKey = chosen,
            onSelect = { chosen = it },
            expanded = open,
            onExpandedChange = { open = it },
            tagKey = "order"
        ) { node ->
            val card = ORDER.getValue(node.key)
            val colors = PantrixTheme.colors
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HEAD)
                        .background(if (selected) colors.primary.container else Color.Transparent)
                        .padding(start = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val head = if (selected) colors.primary.onContainer else colors.textPrimary
                    PantrixText(text = card.title, style = PantrixTheme.typography.code, color = head)
                    PantrixText(
                        text = card.count,
                        modifier = Modifier.weight(1f),
                        style = PantrixTheme.typography.code,
                        color = if (selected) head else colors.textSecondary
                    )
                    GraphFoldButton()
                }
                card.rows.forEach { (key, value) ->
                    Row(modifier = Modifier.height(ROW).padding(horizontal = 10.dp)) {
                        PantrixText(text = "$key: ", style = PantrixTheme.typography.code, color = colors.primary.color)
                        PantrixText(
                            text = value,
                            style = PantrixTheme.typography.code,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bir ekip yukarıdan aşağı, telefonun dar ekranındaki gibi; yakınlaştırma düğmeleri grafiğin köşesinde değil,
 * ekranın kendi araç çubuğunda: `GraphState` yakınlaştırır, uzaklaştırır, %100'e getirir ve sığdırır.
 */
@DemoExample(DemoComponent.Graph, "Yukarıdan aşağı, kendi düğmeleriyle")
@Composable
internal fun GraphTeam() {
    val graph = rememberGraphState(initialZoom = 0.8f, zoomRange = 0.5f..1.5f)
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            PantrixIconButton(
                imageVector = PantrixIcons.ZoomOut,
                contentDescription = "Uzaklaştır",
                onClick = graph::zoomOut,
                size = ButtonSize.Small,
                enabled = graph.canZoomOut,
                tagKey = "team_out"
            )
            PantrixText(text = "%${(graph.zoom * 100).roundToInt()}", modifier = Modifier.padding(horizontal = 4.dp))
            PantrixIconButton(
                imageVector = PantrixIcons.ZoomIn,
                contentDescription = "Yakınlaştır",
                onClick = graph::zoomIn,
                size = ButtonSize.Small,
                enabled = graph.canZoomIn,
                tagKey = "team_in"
            )
            PantrixButton(
                text = "%100",
                onClick = { graph.zoomTo(1f) },
                variant = ButtonVariant.Text,
                size = ButtonSize.Small,
                tagKey = "team_actual"
            )
            PantrixIconButton(
                imageVector = PantrixIcons.FitScreen,
                contentDescription = "Sığdır",
                onClick = graph::fit,
                size = ButtonSize.Small,
                tagKey = "team_fit"
            )
            PantrixText(
                text = "${graph.zoomRange.start.percent()}–${graph.zoomRange.endInclusive.percent()}",
                color = PantrixTheme.colors.textSecondary,
                style = PantrixTheme.typography.footnote
            )
        }
        PantrixGraph(
            nodes = TEAM.map { person -> GraphNode(key = person.id, label = person.name, size = PERSON) },
            links = TEAM.mapNotNull { person -> person.lead?.let { GraphLink(from = it, to = person.id) } },
            modifier = Modifier.fillMaxWidth().height(360.dp),
            state = graph,
            direction = GraphDirection.TopToBottom,
            zoomButtons = false,
            tagKey = "team"
        ) { node ->
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                PantrixText(text = node.label, style = PantrixTheme.typography.label)
                PantrixText(
                    text = TEAM.first { it.id == node.key }.role,
                    style = PantrixTheme.typography.caption,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        }
    }
}

/**
 * Bir sürümün adımları: kimi adıma iki adımdan bağ gelir, bu yüzden grafik katmanlara dizilir ve uçları oklu
 * bağlarla; derlemeden imzaya giden bağ testlerin katmanından geçer. Bağın biçimi seçilir; yakınlaştırma düğmeleri
 * grafiğin üstündeki `PantrixGraphZoom`'dadır. Döngüyü kapatan bir bağın nasıl çizildiği "Tanılama" sayfasındadır.
 */
@DemoExample(DemoComponent.Graph, "Katmanlar ve oklar")
@Composable
internal fun GraphPipeline() {
    var shape by remember { mutableStateOf(GraphLinkShape.Curve) }
    val graph = rememberGraphState()
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixSegmentButton(
            options = LINK_SHAPES.map { (name, value) -> SegmentOption(value, name, tagKey = name.lowercase()) },
            selected = shape,
            onSelect = { shape = it },
            fullWidth = false,
            tagKey = "shape"
        )
        PantrixGraphZoom(state = graph, tagKey = "pipeline")
        PantrixGraph(
            nodes = STEPS.map { (id, label) -> GraphNode(key = id, label = label, size = STEP) },
            links = STEP_LINKS,
            modifier = Modifier.fillMaxWidth().height(320.dp),
            state = graph,
            zoomButtons = false,
            style = GraphStyle(linkShape = shape, arrowSize = 7.dp, layerGap = 56.dp),
            tagKey = "pipeline"
        ) { node -> PantrixText(text = node.label, modifier = Modifier.padding(10.dp)) }
    }
}

/**
 * Bin beş yüz kart: yalnızca görünenler ve kenarlarındakiler oluşturulur, yerleşim ana iş parçacığının dışında
 * hesaplanır. Grafik açılırken sığdırılır; düğme rastgele bir kartı seçer ve görünüme getirir.
 *
 * Bu grafik kayan bir sayfanın içinde: `panning = GraphPanning.TwoFingers` ile üstüne düşen tek parmak sayfayı
 * kaydırır, grafiği iki parmak taşır. Bağlı bir fare ve klavye onu yine tek başına taşır.
 */
@DemoExample(DemoComponent.Graph, "Binlerce kart")
@Composable
internal fun GraphLarge() {
    val graph = rememberGraphState()
    var chosen by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { graph.fit() }
    chosen?.let { key -> LaunchedEffect(key) { graph.bringIntoView(key) } }
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixButton(
            text = "Rastgele bir karta git",
            onClick = { chosen = LARGE_NODES.random().key },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Small,
            tagKey = "random"
        )
        PantrixGraph(
            nodes = LARGE_NODES,
            links = LARGE_LINKS,
            modifier = Modifier.fillMaxWidth().height(360.dp),
            state = graph,
            selectedKey = chosen,
            onSelect = { chosen = it },
            panning = GraphPanning.TwoFingers,
            tagKey = "large"
        ) { node -> PantrixText(text = node.label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
    }
}

/**
 * Kendi renkleri, düz zemini ve dik açılı bağlarıyla bir grafik; kartlarının boyutu verilmemiştir, her biri
 * içeriği kadar ölçülür. Kart kendi kapatma düğmesini `toggle()` ile kurar: kapalıyken kaç çocuğu olduğunu yazar,
 * klavye üstündeyken kenarına bir işaret koyar.
 */
@DemoExample(DemoComponent.Graph, "Kendi renkleri ve ölçülen kartlar")
@Composable
internal fun GraphOwnLook() {
    var open by remember { mutableStateOf(setOf("pantrix", "foundation", "components")) }
    val colors = PantrixTheme.colors
    PantrixGraph(
        nodes = MODULES.map { (id, _) -> GraphNode(key = id, label = id.replaceFirstChar { it.uppercase() }) },
        links = MODULES.mapNotNull { (id, parent) -> parent?.let { GraphLink(from = it, to = id) } },
        modifier = Modifier.fillMaxWidth().height(300.dp),
        expanded = open,
        onExpandedChange = { open = it },
        ground = GraphGround.Plain,
        style = GraphStyle(linkShape = GraphLinkShape.Elbow, layerGap = 48.dp),
        colors = GraphColors(
            ground = colors.info.container,
            node = colors.surface,
            border = colors.info.color,
            link = colors.info.color,
            linkLabel = colors.info.onContainer
        ),
        tagKey = "modules"
    ) { node ->
        val children = MODULES.count { it.second == node.key }
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PantrixText(text = if (focused) "▸ ${node.label}" else node.label)
            if (hasChildren) {
                PantrixButton(
                    text = if (expanded) "Kapat" else "Aç ($children)",
                    onClick = { toggle() },
                    variant = ButtonVariant.Text,
                    size = ButtonSize.ExtraSmall,
                    tagKey = "toggle_${node.key}"
                )
            }
        }
    }
}

/** Bir sayıyı yüzde olarak. */
private fun Float.percent() = "%${(this * 100).roundToInt()}"

/** Bir kartın başı ve bir satırı ne kadar yüksektir. */
private val HEAD = 32.dp
private val ROW = 24.dp

/** Bir siparişin bir kartı: otomasyon anahtarı, başlığı, sayısı ve satırları. */
private class DocumentCard(
    val id: String,
    val title: String,
    val count: String,
    val rows: List<Pair<String, String>>
)

/** Siparişin kartları, anahtarlarıyla. */
private val ORDER = linkedMapOf(
    "$" to DocumentCard(
        "root",
        "order.json",
        "{11}",
        listOf(
            "id" to "\"ord_8842\"",
            "status" to "\"shipped\"",
            "createdAt" to "\"2026-10-28T14:32:00Z\"",
            "total" to "129.90",
            "currency" to "\"EUR\"",
            "paid" to "true",
            "coupon" to "null"
        )
    ),
    "customer" to DocumentCard(
        "customer",
        "customer",
        "{4}",
        listOf("name" to "\"Elif Yılmaz\"", "email" to "\"elif@example.com\"")
    ),
    "theme" to DocumentCard("theme", "theme", "{1}", listOf("accent" to "\"#0F766E\"")),
    "items" to DocumentCard("items", "items", "[2]", emptyList()),
    "items0" to DocumentCard(
        "item_0",
        "items[0]",
        "{4}",
        listOf("sku" to "\"TS-001\"", "qty" to "2", "price" to "39.95")
    ),
    "items1" to DocumentCard(
        "item_1",
        "items[1]",
        "{4}",
        listOf("sku" to "\"MG-014\"", "qty" to "1", "price" to "50.00")
    ),
    "shipping" to DocumentCard(
        "shipping",
        "shipping",
        "{3}",
        listOf("method" to "\"express\"", "eta" to "\"2026-11-04\"")
    ),
    "address" to DocumentCard("address", "address", "{2}", listOf("city" to "\"İzmir\"", "country" to "\"TR\""))
)

private val ORDER_NODES = ORDER.map { (key, card) ->
    val rows = card.rows.size
    val height = HEAD + ROW * rows + if (rows > 0) 6.dp else 0.dp
    GraphNode(key = key, label = "${card.title}, ${card.count}", size = DpSize(200.dp, height), tagKey = card.id)
}

private val ORDER_LINKS = listOf(
    GraphLink("$", "customer", "customer"),
    GraphLink("$", "theme", "theme"),
    GraphLink("$", "items", "items"),
    GraphLink("$", "shipping", "shipping"),
    GraphLink("items", "items0", "[0]"),
    GraphLink("items", "items1", "[1]"),
    GraphLink("shipping", "address", "address")
)

/** Düzey düğmeleri: adları ve açtıkları düzey. */
private val LEVELS = listOf(
    Triple("1", 1, "level_1"),
    Triple("2", 2, "level_2"),
    Triple("3", 3, "level_3"),
    Triple("Tümü", Int.MAX_VALUE, "level_all")
)

/** Ekipten biri: otomasyon anahtarı, adı, görevi ve yöneticisinin anahtarı. */
private class Person(
    val id: String,
    val name: String,
    val role: String,
    val lead: String?
)

/** Ekip. */
private val TEAM = listOf(
    Person("lead", "Deniz", "Ürün sorumlusu", null),
    Person("design", "Ece", "Tasarım", "lead"),
    Person("mobile", "Kerem", "Mobil", "lead"),
    Person("backend", "Mert", "Sunucu", "lead"),
    Person("ui", "Selin", "Arayüz", "design"),
    Person("research", "Bora", "Araştırma", "design"),
    Person("android", "Aslı", "Android", "mobile"),
    Person("wear", "Can", "Wear OS", "mobile"),
    Person("api", "Defne", "API", "backend")
)

private val PERSON = DpSize(132.dp, 52.dp)

/** Bir sürümün adımları, otomasyon anahtarlarıyla, ve aralarındaki bağlar. */
private val STEPS = listOf(
    "code" to "Kod",
    "build" to "Derleme",
    "unit" to "Birim testleri",
    "ui" to "Arayüz testleri",
    "sign" to "İmza",
    "release" to "Yayın"
)
private val STEP_LINKS = listOf(
    GraphLink("code", "build"),
    GraphLink("build", "unit"),
    GraphLink("build", "ui"),
    GraphLink("unit", "sign"),
    GraphLink("ui", "sign"),
    GraphLink("build", "sign", "paket"),
    GraphLink("sign", "release")
)
private val STEP = DpSize(128.dp, 40.dp)

private val LINK_SHAPES = listOf(
    "Eğri" to GraphLinkShape.Curve,
    "Dik" to GraphLinkShape.Elbow,
    "Düz" to GraphLinkShape.Straight
)

/** Bin beş yüz kartlık bir ağaç: her kartın üç çocuğu. */
private const val LARGE = 1500
private val LARGE_NODES = List(LARGE) { GraphNode(key = "k$it", label = "Kart $it", size = DpSize(96.dp, 32.dp)) }
private val LARGE_LINKS = List(LARGE - 1) { GraphLink(from = "k${it / 3}", to = "k${it + 1}") }

/** Bir kütüphanenin modülleri ve üst modülleri, otomasyon anahtarlarıyla. */
private val MODULES = listOf(
    "pantrix" to null,
    "foundation" to "pantrix",
    "components" to "pantrix",
    "testing" to "pantrix",
    "theme" to "foundation",
    "tokens" to "foundation",
    "a11y" to "foundation",
    "elements" to "components",
    "data" to "components",
    "chart" to "components"
)
