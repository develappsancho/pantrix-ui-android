package com.pantrixui.android.demo.shell

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.pantrixui.android.foundation.icons.PantrixIcons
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
 * @param category süzülen bölüm, ya da hepsi için null. Durumu uygulama tutar: genel bakıştaki bir bölüm kartı ve bir
 *   sayfadaki ekmek kırıntısı kataloğu süzülmüş olarak açar.
 */
@Composable
internal fun CataloguePage(
    category: DemoCategory?,
    onCategoryChange: (DemoCategory?) -> Unit,
    onOpen: (DemoComponent) -> Unit,
    modifier: Modifier = Modifier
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
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        PantrixTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = said(
                tr = "Bileşen, özellik ya da API adı ara",
                en = "Search a component, a feature or an API name"
            ),
            leadingIcon = { PantrixIcon(imageVector = PantrixIcons.Search, contentDescription = null) },
            showClearButton = true,
            contentDescription = said(tr = "Sayfalarda ara", en = "Search the pages"),
            tagKey = "search"
        )
        // Etiketler tek satırdadır ve dar pencerede yana kayar: telefonda üç satıra bölünen dokuz etiket, altındaki
        // listeyi ekranın yarısına iter.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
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
        if (found.isEmpty()) {
            PantrixAlert(
                message = said(
                    tr = "Başka bir sözcük dene ya da bölüm süzgecini kaldır.",
                    en = "Try another word, or clear the section filter."
                ),
                tone = AlertTone.Neutral,
                title = said(tr = "\"$query\" ile eşleşen bir sayfa yok", en = "No page matches \"$query\""),
                tagKey = "no_results"
            )
        }
        found.forEach { (group, components) ->
            Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                SectionTitle(title = group.title.here, summary = group.summary.here)
                DemoGrid(items = components) { component, fill ->
                    ComponentCard(component = component, onClick = { onOpen(component) }, modifier = fill)
                }
            }
        }
    }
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
