package com.pantrixui.android.demo.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.minus
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.accordion.AccordionSection
import com.pantrixui.android.components.container.accordion.AccordionVariant
import com.pantrixui.android.components.container.accordion.PantrixAccordion
import com.pantrixui.android.components.container.alert.PantrixAlert
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import com.pantrixui.android.demo.catalog.PageContent
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.navigation.DemoSection
import com.pantrixui.android.demo.shell.title
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import kotlin.math.roundToInt

/**
 * Bir bileşenin sayfası. Her sayfa aynı düzendedir, böylece biri okunduğunda hepsi okunmuş olur:
 * - Nerede olunduğunu söyleyen ekmek kırıntısı: "Bileşenler", bölüm, sayfa. İlk ikisi kataloğa döner.
 * - Bileşenin adı, ne olduğunu anlatan özet ve özelliklerinin listesi.
 * - "Örnekler" sekmesi: her özelliğin başlığı ve açıklamasıyla canlı bir örneği, ve o örneği çizen kod.
 * - "API" sekmesi: bileşenin imzası ve her parametresinin kütüphanedeki açıklaması.
 *
 * İçerik [DemoComponent.page]'den gelir: derleme sırasında sayfanın kendi dosyasından ve kütüphanenin kaynağından
 * yazılır. Bu dosya yalnızca çerçevedir.
 *
 * Sayfa tembel bir listedir: başı, sekmeleri ve her örneğin kartı ayrı birer satırdır, ve yalnızca ekrandakiler
 * kurulur. Data Table'ın on altı tablosu bir sütunda birden kurulsa sayfa binlerce semantik düğüm tutardı; bir
 * erişilebilirlik hizmeti açıkken Compose her değişiklikte o ağacın tamamını dolaşır. Bir kartın `rememberSaveable`
 * ile tuttuğu, kart ekrandan çıkıp dönünce kalır; düz `remember` ile tuttuğu baştan başlar. Liste alttaki bar'ın
 * altından kayar: her satırı listenin kenarlarında bıraktığı yeri söyler (`Modifier.scrollPadding`), ve odağı alan
 * bar'ın üstüne getirilir.
 *
 * @param onOpenCatalogue ekmek kırıntısındaki "Bileşenler"e ya da bölüme basılınca: kataloğu, bölüm verildiyse o
 *   bölüme süzülmüş olarak açar.
 * @param contentPadding listenin kenarlarında bırakacağı yer: sayfa iskeletinin verdiği, bar'ın ve klavyenin yeri.
 * @param state listenin kaydırması.
 */
@Composable
internal fun ComponentPage(
    component: DemoComponent,
    onOpenCatalogue: (DemoCategory?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    state: LazyListState = rememberLazyListState()
) {
    val page = component.page
    var tab by rememberSaveable { mutableIntStateOf(EXAMPLES) }
    val spacing = PantrixTheme.spacing
    val noted = PantrixTheme.density != PantrixDensity.Comfortable
    // Kartların arası lg; sayfanın başı, not ve sekmeler ile kartlar arası xl, bir sütunda olduğu gibi.
    val apart = Modifier.padding(bottom = spacing.xl - spacing.lg)
    // Klavye açıkken liste onun üstünde biter ve alttaki bar klavyenin arkasındadır: onun payı çıkarılır.
    val shown = Modifier.scrollPadding(contentPadding - WindowInsets.ime.asPaddingValues())
    LazyColumn(
        modifier = modifier.fillMaxSize().pantrixTestTag(rememberPantrixTestTag("Page", tagKey = "examples")),
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        item(key = HEAD) {
            Box(apart.then(shown)) {
                PageHeader(component = component, page = page, onOpenCatalogue = onOpenCatalogue)
            }
        }
        if (noted) item(key = NOTE) { Box(apart.then(shown)) { DensityNote() } }
        // API'si olmayan bir sayfada, temanın ya da pencerenin bir konusunda, geçilecek ikinci sekme yoktur.
        if (page.api.isNotEmpty()) {
            item(key = PAGE_TABS) {
                PantrixTabs(
                    tabs = listOf(
                        TabItem(
                            label = said(tr = "Örnekler (${page.examples.size})", en = "Examples (${page.examples.size})"),
                            tagKey = "examples"
                        ),
                        TabItem(label = "API (${page.api.size})", tagKey = "api")
                    ),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    modifier = apart.then(shown),
                    tagKey = "page"
                )
            }
        }
        if (tab == EXAMPLES || page.api.isEmpty()) {
            items(page.examples, key = { it.key }) { example -> ExampleCard(example = example, modifier = shown) }
        } else {
            item(key = PAGE_API) { ApiReference(api = page.api, modifier = shown) }
        }
    }
}

/**
 * Yoğunluk varsayılan değilken sayfanın başındaki not.
 *
 * Sayfaların ve API sekmesinin yazdığı dp ölçüleri varsayılan yoğunluk içindir. Tema bir stilin yüksekliklerini, iç
 * boşluklarını, aralıklarını ve kenar boşluklarını yoğunluğun oranıyla çarpar: "Ayarlar"da "Sıkı" seçiliyken 80 dp
 * yazan bir bar ekranda 68 dp'dir. Not bunu her sayfada, tek bir yerden söyler; varsayılan yoğunlukta hiçbir şey
 * çizilmez. Sayfa okuyan gelmeden önce de oradadır: ekran okuyucuya ayrıca duyurulmaz.
 */
@Composable
private fun DensityNote() {
    val density = PantrixTheme.density
    if (density == PantrixDensity.Comfortable) return
    val name = density.title.here
    val default = PantrixDensity.Comfortable.title.here
    val ratio = densityRatio(scale = density.scale, decimal = said(tr = ",", en = "."))
    PantrixAlert(
        message = said(
            tr = "Bu sayfadaki dp ölçüleri varsayılan yoğunluk ($default) içindir. Yükseklikler, iç boşluklar, " +
                "aralıklar ve kenar boşlukları şu an bu oranla çizilir; çizgiler, kenarlar ve ikonlar aynı kalır.",
            en = "The dp measures on this page are for the default density ($default). Heights, paddings, gaps and " +
                "margins are drawn at this ratio right now; strokes, borders and icons stay as they are."
        ),
        title = said(tr = "Yoğunluk: $name (×$ratio)", en = "Density: $name (×$ratio)"),
        announce = false,
        tagKey = "density"
    )
}

/** Bir yoğunluğun oranı, iki ondalıkla ve dilin ondalık işaretiyle: 0,85 ya da 1.15. */
internal fun densityRatio(
    scale: Float,
    decimal: String
): String {
    val hundredths = (scale * HUNDRED).roundToInt()
    return "${hundredths / HUNDRED}$decimal${(hundredths % HUNDRED).toString().padStart(2, '0')}"
}

/**
 * Bir sayfanın örnekleri, alt alta, her biri kendi kartında. Testler bir sayfanın örneklerini, sayfanın başı ve
 * sekmeleri olmadan, bununla çizer.
 */
@Composable
internal fun ComponentExamples(
    component: DemoComponent,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        component.page.examples.forEach { example -> ExampleCard(example = example) }
    }
}

/** Sayfanın başı: ekmek kırıntısı, ad, bölümü ve içindekileri söyleyen etiketler, özet ve özellikler. */
@Composable
private fun PageHeader(
    component: DemoComponent,
    page: PageContent,
    onOpenCatalogue: (DemoCategory?) -> Unit
) {
    val spacing = PantrixTheme.spacing
    val category = component.category
    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        PantrixBreadcrumb(
            items = listOf(
                BreadcrumbItem(key = CATALOGUE, label = DemoSection.Components.title.here),
                BreadcrumbItem(key = category.key, label = category.title.here),
                BreadcrumbItem(key = component.key, label = component.title.here)
            ),
            onSelect = { key -> if (key != component.key) onOpenCatalogue(category.takeIf { it.key == key }) },
            tagKey = "page"
        )
        PantrixText(
            text = component.title.here,
            style = PantrixTheme.typography.headline,
            role = TextRole.Heading(level = 1)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            PantrixChip(
                label = category.title.here,
                onClick = { onOpenCatalogue(category) },
                leadingIcon = category.icon,
                tagKey = "category"
            )
            // Türkçede sayıdan sonra gelen ad tekildir; İngilizcede birden çoğu çoğuldur.
            val examples = page.examples.size
            val declarations = page.api.size
            if (examples > 0) {
                PantrixChip(
                    label = said(tr = "$examples örnek", en = if (examples == 1) "1 example" else "$examples examples"),
                    onClick = null
                )
            }
            if (declarations > 0) {
                PantrixChip(
                    label = said(
                        tr = "$declarations API bildirimi",
                        en = if (declarations == 1) "1 API declaration" else "$declarations API declarations"
                    ),
                    onClick = null
                )
            }
        }
        DocBlocks(text = page.summary.here)
        if (page.features.isNotEmpty()) Features(features = page.features.map { it.here })
    }
}

/**
 * Bileşenin özellikleri: açılıp kapanan bir bölümde, her biri bir onay işaretiyle.
 *
 * Geniş pencerede açık başlar ve iki sütundur. Telefonda kapalı başlar: sekiz maddelik bir liste örnekleri iki ekran
 * aşağı iter, oysa sayfaya çoğunlukla örnekler için gelinir. Orada tek sütundur da: yarım genişlikteki bir cümle üç
 * satıra bölünür.
 */
@Composable
private fun Features(features: List<String>) {
    val compact = PantrixTheme.window.widthClass == WindowWidthClass.Compact
    var open by rememberSaveable(compact) { mutableStateOf(!compact) }
    PantrixAccordion(
        sections = listOf(
            AccordionSection(
                key = FEATURES,
                title = said(tr = "Özellikler", en = "Features"),
                subtitle = said(tr = "${features.size} madde", en = "${features.size} items"),
                tagKey = FEATURES
            ) {
                FeatureColumns(features = features, columns = if (compact) 1 else 2)
            }
        ),
        expanded = if (open) setOf(FEATURES) else emptySet(),
        onExpandedChange = { open = FEATURES in it },
        modifier = Modifier.fillMaxWidth(),
        variant = AccordionVariant.Bordered,
        tagKey = FEATURES
    )
}

@Composable
private fun FeatureColumns(
    features: List<String>,
    columns: Int
) {
    val spacing = PantrixTheme.spacing
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        features.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xl)) {
                row.forEach { feature -> Feature(text = feature, modifier = Modifier.weight(1f)) }
                // Tek kalan özellik satırın yarısında durur, tamamına yayılmaz.
                repeat(columns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Feature(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixIcon(
            imageVector = PantrixIcons.Check,
            contentDescription = null,
            modifier = Modifier.padding(top = CHECK_DROP),
            size = CHECK,
            tint = PantrixTheme.colors.success.color
        )
        DocText(text = text, modifier = Modifier.weight(1f), style = PantrixTheme.typography.footnote)
    }
}

private const val EXAMPLES = 0

/** Sayfanın listesinde, örneklerin anahtarlarıyla karışmayan satırların anahtarları. */
private const val HEAD = "page:head"
private const val NOTE = "page:note"

/** Sekmelerin satırının anahtarı: testler sekmelere bununla kaydırır. */
internal const val PAGE_TABS = "page:tabs"

/** API sekmesinin satırının anahtarı. */
internal const val PAGE_API = "page:api"
private const val FEATURES = "features"
private const val HUNDRED = 100
private const val CATALOGUE = "components"
private val CHECK = 16.dp
private val CHECK_DROP = 2.dp
