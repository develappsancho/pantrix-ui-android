package com.pantrixui.android.demo.shell

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.minus
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import com.pantrixui.android.components.container.alert.AlertTone
import com.pantrixui.android.components.container.alert.PantrixAlert
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.foundation.a11y.scrollPadding
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Katalog: bütün sayfalar, bölümlerine göre gruplanmış kartlar hâlinde. Dar pencerede bir sayfaya buradan gidilir;
 * geniş pencerede yan menünün yanında, sayfaları özetleriyle birlikte görmenin yoludur.
 *
 * Üstteki alan sayfaları arar: sayfanın adında, özetinde ve belgelediği API adlarında. "PantrixBadgedBox" yazınca
 * "Badge" çıkar. Altındaki etiketler tek bir bölüme süzer. İkisi birlikte çalışır; eşleşen bir şey kalmazsa bunu bir
 * uyarı söyler.
 *
 * Bir kartın tamamı tek bir düğmedir ([PantrixCard]'ın `onClick`'i): ekran okuyucu sayfanın adını ve özetini bir kez,
 * düğme olarak okur. Sondaki ok süstür, okunmaz.
 *
 * Katalog tembel bir listedir: yalnızca ekrandaki kartlar kurulur. Compose, bir erişilebilirlik hizmeti ekranı okurken
 * ağacın tamamını her değişiklikte dolaşır; yüzden çok kartın hepsi birden kurulu olsaydı kaydırma onu beklerdi.
 *
 * @param category süzülen bölüm, ya da hepsi için null. Durumu uygulama tutar: genel bakıştaki bir bölüm kartı ve bir
 *   sayfadaki ekmek kırıntısı kataloğu süzülmüş olarak açar.
 * @param contentPadding listenin kenarlarında bırakacağı yer: sayfa iskeletinin verdiği, bar'ın ve klavyenin yeri.
 * @param state listenin kaydırması.
 */
@Composable
internal fun CataloguePage(
    category: DemoCategory?,
    onCategoryChange: (DemoCategory?) -> Unit,
    onOpen: (DemoComponent) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    state: LazyListState = rememberLazyListState()
) {
    val spacing = PantrixTheme.spacing
    var query by rememberSaveable { mutableStateOf("") }
    val language = LocalDemoLanguage.current
    val found = remember(query, category, language) {
        DemoCategory.entries
            .filter { category == null || it == category }
            .associateWith { group -> group.components.filter { it.matches(query, language) } }
            .filterValues { it.isNotEmpty() }
    }
    // Odağı alan bir kart, kenarlardaki bar'ların altında kalmayacak kadar kaydırılır. Klavye açıkken liste onun
    // üstünde biter ve alttaki bar arkasındadır: klavyenin payı çıkarılır.
    val clear = Modifier.scrollPadding(contentPadding - WindowInsets.ime.asPaddingValues())
    val sides = LocalLayoutDirection.current.let {
        contentPadding.calculateStartPadding(it) + contentPadding.calculateEndPadding(it)
    }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = demoGridColumns(maxWidth - sides, gap = spacing.md)
        LazyColumn(
            modifier = Modifier.fillMaxSize().pantrixTestTag(rememberPantrixTestTag("Page", tagKey = "catalogue")),
            state = state,
            contentPadding = contentPadding
        ) {
            item(key = SEARCH) { SearchField(query, onQueryChange = { query = it }, modifier = clear) }
            item(key = CHIPS) {
                CategoryChips(category, onCategoryChange, Modifier.padding(top = spacing.lg).then(clear))
            }
            if (found.isEmpty()) {
                item(key = NOTHING) { NothingFound(query, Modifier.padding(top = spacing.lg).then(clear)) }
            }
            found.forEach { (group, components) ->
                // "Form" hem bir bölümün hem bir sayfanın adıdır: bölümün anahtarı bölüm olduğunu da söyler.
                item(key = "$SECTION ${group.name}", contentType = SECTION) {
                    SectionTitle(
                        title = group.title.here,
                        modifier = Modifier.padding(top = spacing.lg).then(clear),
                        summary = group.summary.here
                    )
                }
                items(components.chunked(columns), key = { it.first().name }, contentType = { CARDS }) { row ->
                    DemoGridRow(row, columns, Modifier.padding(top = spacing.md).then(clear)) { component, fill ->
                        ComponentCard(component = component, onClick = { onOpen(component) }, modifier = fill)
                    }
                }
            }
        }
    }
}

/** Sayfalarda arayan alan. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    PantrixTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = said(
            tr = "Bileşen, özellik ya da API adı ara",
            en = "Search a component, a feature or an API name"
        ),
        leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Search, contentDescription = null) },
        showClearButton = true,
        contentDescription = said(tr = "Sayfalarda ara", en = "Search the pages"),
        tagKey = "search"
    )
}

/**
 * Bölümlerin etiketleri, tek satırda; dar pencerede yana kayarlar. Telefonda üç satıra bölünen dokuz etiket altındaki
 * listeyi ekranın yarısına iterdi.
 */
@Composable
private fun CategoryChips(
    category: DemoCategory?,
    onCategoryChange: (DemoCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixChip(
            label = said(tr = "Tümü", en = "All"),
            selected = category == null,
            onSelectedChange = { onCategoryChange(null) },
            tagKey = "all"
        )
        DemoCategory.entries.forEach { group ->
            PantrixChip(
                label = group.title.here,
                selected = category == group,
                // Seçili etikete yeniden basmak süzgeci kaldırır.
                onSelectedChange = { selected -> onCategoryChange(group.takeIf { selected }) },
                tagKey = group.name
            )
        }
    }
}

/** Aramaya ve süzgece uyan bir sayfa olmadığını söyleyen uyarı. */
@Composable
private fun NothingFound(
    query: String,
    modifier: Modifier = Modifier
) {
    PantrixAlert(
        message = said(
            tr = "Başka bir sözcük dene ya da bölüm süzgecini kaldır.",
            en = "Try another word, or clear the section filter."
        ),
        modifier = modifier,
        tone = AlertTone.Neutral,
        title = said(tr = "\"$query\" ile eşleşen bir sayfa yok", en = "No page matches \"$query\""),
        tagKey = "no_results"
    )
}

/** Bir sayfanın kartı: adı, özetinin başı ve sonunda, kartın bir sayfa açtığını gösteren ok. */
@Composable
private fun ComponentCard(
    component: DemoComponent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = PantrixTheme.spacing
    PantrixCard(
        modifier = modifier,
        variant = CardVariant.Outlined,
        onClick = onClick,
        tagKey = component.name
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(
                text = component.title.here,
                modifier = Modifier.weight(1f),
                style = PantrixTheme.typography.callout
            )
            PantrixIcon(
                imageVector = PantrixIcons.ChevronForward,
                contentDescription = null,
                tint = PantrixTheme.colors.textSecondary
            )
        }
        val summary = component.shortSummary(LocalDemoLanguage.current)
        if (summary.isNotEmpty()) {
            PantrixText(
                text = summary,
                modifier = Modifier.padding(top = spacing.xs),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                maxLines = SUMMARY_LINES,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Sayfanın özetinin ilk paragrafı, [language] dilinde ve kod işaretleri olmadan: kartta düz yazıdır. */
private fun DemoComponent.shortSummary(language: DemoLanguage): String =
    page.summary[language].substringBefore("\n\n").replace("`", "")

/**
 * Sayfa [query] ile eşleşiyor mu: adında, anahtarında, özetinde ya da belgelediği bir API adında geçiyorsa. Özetin
 * [language] dilindeki hâline bakılır, kartta o yazdığı için; adın iki dildeki hâline de: "Colours" yazan da "Renkler"
 * yazan da aynı sayfayı arıyordur.
 */
private fun DemoComponent.matches(
    query: String,
    language: DemoLanguage
): Boolean {
    val wanted = query.trim()
    if (wanted.isEmpty()) return true
    return listOf(title.tr, title.en, name, page.summary[language]).any { it.contains(wanted, ignoreCase = true) } ||
        page.api.any { it.name.contains(wanted, ignoreCase = true) }
}

private const val SUMMARY_LINES = 3

/** Listenin satırlarının anahtarları ve türleri: aynı türden bir satır, ekrandan çıkanın yerine kurulur. */
private const val SEARCH = "search"
private const val CHIPS = "chips"
private const val NOTHING = "nothing"
private const val SECTION = "section"
private const val CARDS = "cards"
