package com.pantrixui.android.demo.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.container.accordion.AccordionSection
import com.pantrixui.android.components.container.accordion.AccordionVariant
import com.pantrixui.android.components.container.accordion.PantrixAccordion
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.ApiContent
import com.pantrixui.android.demo.catalog.ApiParameter
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Bir sayfanın "API" sekmesi: sayfanın belgelediği her bildirim açılıp kapanan bir bölümdür, içinde kütüphanedeki
 * açıklaması, kaynakta yazıldığı gibi imzası ve parametreleri vardır; bir fonksiyonun ne döndürdüğü de, kütüphane
 * söylüyorsa. İlki açık başlar.
 *
 * Hiçbiri uygulamaya yazılmadı: imzalar ve açıklamalar derleme sırasında kütüphanenin kendi kaynağından okunur; bir
 * parametre eklendiğinde ya da açıklaması değiştiğinde burada da değişir. Açıklamalar kaynakta İngilizcedir;
 * uygulama Türkçeyken Türkçeleriyle gösterilir ([com.pantrixui.android.demo.catalog.Bilingual]).
 */
@Composable
internal fun ApiReference(
    api: List<ApiContent>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable(stateSaver = listSaver(save = { it.toList() }, restore = { it.toSet() })) {
        mutableStateOf(setOf(sectionKey(0)))
    }
    val language = LocalDemoLanguage.current
    val sections = remember(api, language) {
        api.mapIndexed { index, declared ->
            AccordionSection(
                key = sectionKey(index),
                title = declared.name,
                subtitle = declared.label(language),
                tagKey = "api_$index",
                // Her bildirim kendi bölümünde: imzasının ve açıklamasının kod blokları ötekilerinkiyle karışmaz.
                content = { TestScope("api_$index") { ApiBody(declared) } }
            )
        }
    }
    PantrixAccordion(
        sections = sections,
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth(),
        variant = AccordionVariant.Separated,
        tagKey = "api"
    )
}

/**
 * Bir bildirimin içi: açıklaması, imzası ve parametreleri. Bir fonksiyonun ne döndürdüğü, kütüphane söylüyorsa
 * (`@return`), parametrelerinin altında kendi başlığıyla durur; parametresi olmayan bir fonksiyonda da öyle.
 */
@Composable
private fun ApiBody(api: ApiContent) {
    val spacing = PantrixTheme.spacing
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        DocBlocks(text = api.description.here)
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            SectionLabel(text = said(tr = "İmza", en = "Signature"))
            CodeBlock(code = api.signature, tagKey = "signature")
        }
        if (api.parameters.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                SectionLabel(text = api.parametersLabel().here)
                api.parameters.forEachIndexed { index, parameter ->
                    if (index > 0) PantrixHorizontalDivider()
                    ParameterRow(parameter)
                }
            }
        }
        val returns = api.returns.here
        if (returns.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                SectionLabel(text = returnsLabel())
                // Bir parametrenin açıklaması gibi yazılır: aynı yazı, satırının iç boşluğuyla. Kod blokları kendi
                // bölümünde: açıklamanın ve parametrelerin bloklarıyla karışmaz.
                TestScope("returns") {
                    DocBlocks(
                        text = returns,
                        modifier = Modifier.padding(vertical = spacing.xs),
                        style = PantrixTheme.typography.footnote
                    )
                }
            }
        }
    }
}

/**
 * Bir parametre: adı, türü ve varsayılanı kod olarak bir satırda, altında açıklaması. Dar bir pencerede tür ve
 * varsayılan alt satıra geçer: dört sütunlu bir tablo telefona sığmaz.
 *
 * Varsayılanı kütüphanenin dışarıya açmadığı bir fonksiyonu çağıran parametrenin altında bir not daha durur.
 *
 * Bir türün fonksiyonu da böyle bir satırdır: adı imzasının tamamıdır, parametreleri açıklamasının altında birer
 * maddedir. Ne döndürdüğü, kütüphane söylüyorsa, o maddelerin altında bir madde daha olur ([told]).
 */
@Composable
private fun ParameterRow(parameter: ApiParameter) {
    val spacing = PantrixTheme.spacing
    val colors = PantrixTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.xs)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = parameter.name, style = PantrixTheme.typography.code, color = colors.primary.color)
            if (parameter.type.isNotEmpty()) {
                PantrixText(text = parameter.type, style = PantrixTheme.typography.code, color = colors.textSecondary)
            }
            parameter.default?.let { default ->
                PantrixText(text = "= $default", style = PantrixTheme.typography.code, color = colors.textSecondary)
            }
        }
        // Açıklamanın kod blokları parametrenin kendi bölümünde: iki parametrenin blokları ayrı etiketlenir.
        TestScope(parameter.name) { DocBlocks(text = parameter.told(), style = PantrixTheme.typography.footnote) }
        // Varsayılanın adını andığı ama okuyanın göremediği fonksiyon: kütüphanenin onun için söylediği.
        DocBlocks(
            text = parameter.defaultNote.here,
            style = PantrixTheme.typography.footnote,
            color = colors.textSecondary
        )
    }
}

/**
 * Satırın açıklaması, uygulamanın dilinde. Bir türün fonksiyonunda ne döndürdüğü de onun bir maddesidir:
 * parametrelerinin maddelerinin altında, adın yerinde ne olduğunu söyleyen başlıkla.
 */
@Composable
@ReadOnlyComposable
private fun ApiParameter.told(): String {
    val does = description.here
    val gives = returns.here
    if (gives.isEmpty()) return does
    val item = "$BULLET**${returnsLabel()}:** $gives"
    return if (does.isEmpty()) item else does + BLOCK_GAP + item
}

@Composable
private fun SectionLabel(text: String) {
    PantrixText(text = text, style = PantrixTheme.typography.label, color = PantrixTheme.colors.textSecondary)
}

/** Bir fonksiyonun ne döndürdüğünü söyleyen metnin başlığı: bir bölümün başında ve bir maddenin başında aynıdır. */
@Composable
@ReadOnlyComposable
private fun returnsLabel(): String = said(tr = "Döndürdüğü", en = "Returns")

private fun sectionKey(index: Int): String = "api-$index"

/** Bölümün başlığının altındaki satır, [language] dilinde: ne olduğu ve kaç parametresi olduğu. */
private fun ApiContent.label(language: DemoLanguage): String {
    val what = when {
        kind == "fun" && signature.startsWith("@Composable") -> Bilingual(tr = "Composable", en = "Composable")
        kind == "fun" -> Bilingual(tr = "Fonksiyon", en = "Function")
        kind == "enum" -> Bilingual(tr = "Enum", en = "Enum")
        kind == "class" -> Bilingual(tr = "Sınıf", en = "Class")
        kind == "object" -> Bilingual(tr = "Nesne", en = "Object")
        kind == "interface" -> Bilingual(tr = "Arayüz", en = "Interface")
        else -> Bilingual(tr = "Özellik", en = "Property")
    }
    // Bir enum'un değerlerinin türü yoktur; kurucusundaki özellikler değer sayılmaz.
    val count = if (kind == "enum") parameters.count { it.type.isEmpty() } else parameters.size
    // Türkçede sayıdan sonra gelen ad tekildir: "12 parametre". İngilizcede birden çoğu çoğuldur.
    val counted = when (kind) {
        "fun" -> Bilingual(tr = "parametre", en = if (count == 1) "parameter" else "parameters")
        "enum" -> Bilingual(tr = "değer", en = if (count == 1) "value" else "values")
        "class" -> Bilingual(tr = "özellik", en = if (count == 1) "property" else "properties")
        else -> Bilingual(tr = "üye", en = if (count == 1) "member" else "members")
    }
    return if (count == 0) what[language] else "${what[language]} · $count ${counted[language]}"
}

/** Listenin başlığı: bir sınıfın kurucusundaki özellikler ve fonksiyonları, bir nesnenin ya da arayüzün üyeleri. */
private fun ApiContent.parametersLabel(): Bilingual = when (kind) {
    "fun" -> Bilingual(tr = "Parametreler", en = "Parameters")
    "enum" -> Bilingual(tr = "Değerler", en = "Values")
    "class" -> Bilingual(tr = "Özellikler", en = "Properties")
    else -> Bilingual(tr = "Üyeler", en = "Members")
}
