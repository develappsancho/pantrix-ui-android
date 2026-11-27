package com.pantrixui.android.demo.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.generatedComponentCount
import com.pantrixui.android.demo.catalog.generatedLineCoverage
import com.pantrixui.android.demo.catalog.here
import com.pantrixui.android.demo.catalog.said
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.CodeBlock
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Uygulamanın açıldığı sayfa: kütüphanenin ne olduğu, içinde ne kadar şey olduğu, bir uygulamaya nasıl kurulduğu ve
 * sayfaların bölümleri.
 *
 * Sayılar elle yazılmaz: sayfalardan ve örneklerinden sayılır, biri eklendiğinde kendiliğinden artar. Testlerin
 * kapsaması Kover'ın ölçtüğüdür, `./gradlew :updateLineCoverage`'ın kökteki `line-coverage.txt`'ye son yazdığı.
 *
 * @param onOpen bir bileşenin sayfasını açar.
 * @param onBrowse kataloğu açar; bir bölüm verildiyse o bölüme süzülmüş olarak.
 */
@Composable
internal fun OverviewPage(
    onOpen: (DemoComponent) -> Unit,
    onBrowse: (DemoCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        Hero(onOpen = onOpen, onBrowse = onBrowse)
        Numbers()
        GettingStarted()
        Categories(onBrowse = onBrowse)
    }
}

/** Sayfanın başı: markanın renginde bir yüzeyde kütüphanenin adı, bir cümleyle ne olduğu ve iki düğme. */
@Composable
private fun Hero(
    onOpen: (DemoComponent) -> Unit,
    onBrowse: (DemoCategory?) -> Unit
) {
    val spacing = PantrixTheme.spacing
    val brand = PantrixTheme.colors.primary
    PantrixSurface(
        modifier = Modifier.fillMaxWidth(),
        color = brand.container,
        contentColor = brand.onContainer,
        shape = PantrixTheme.shapes.xl
    ) {
        Column(modifier = Modifier.padding(spacing.xl), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            PantrixText(
                text = "Pantrix UI",
                style = PantrixTheme.typography.display,
                role = TextRole.Heading(level = 1)
            )
            PantrixText(
                text = said(
                    tr = "Jetpack Compose için bir tasarım sistemi ve uyarlanabilir arayüz kütüphanesi. " +
                        "Doğrudan Compose Foundation üstüne kuruludur; Material'e bağlı değildir.",
                    en = "A design system and adaptive UI library for Jetpack Compose. Built directly on " +
                        "Compose Foundation; no Material dependency."
                ),
                style = PantrixTheme.typography.callout
            )
            PantrixText(
                text = said(
                    tr = "Android 7.0 ve üstü · telefon, tablet, katlanan telefon",
                    en = "Android 7.0 and later · phones, tablets, foldables"
                ),
                style = PantrixTheme.typography.label
            )
            FlowRow(
                modifier = Modifier.padding(top = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                PantrixButton(
                    text = said(tr = "Bileşenlere göz at", en = "Browse the components"),
                    onClick = { onBrowse(null) },
                    trailingIcon = { PantrixIcon(imageVector = PantrixIcons.ArrowForward, contentDescription = null) },
                    tagKey = "browse"
                )
                PantrixButton(
                    text = said(tr = "Button ile başla", en = "Start with Button"),
                    onClick = { onOpen(DemoComponent.Button) },
                    variant = ButtonVariant.Outline,
                    tagKey = "start"
                )
            }
        }
    }
}

/**
 * Kütüphanede ve uygulamada ne kadar şey olduğu: bileşen, sayfa, örnek ve bölüm sayıları, bir de kütüphanenin
 * testlerinin satır kapsaması. Bileşenler kütüphanenin kaynağından sayılır (`@PantrixComponent` taşıyanlar); sayfalar
 * bileşenlerden fazladır, temanın ve pencerenin konuları da birer sayfadır. Kapsama, bilgisayarda Robolectric ile
 * koşan testlerinkidir.
 */
@Composable
private fun Numbers() {
    // Örnekleri saymak her sayfanın içeriğini kurar; bir kez yapılır.
    val examples = remember { DemoComponent.entries.sumOf { it.page.examples.size } }
    val numbers = listOf(
        "$generatedComponentCount" to said(tr = "bileşen", en = "components"),
        "${DemoComponent.entries.size}" to said(tr = "sayfa", en = "pages"),
        "$examples" to said(tr = "canlı örnek", en = "live examples"),
        "${DemoCategory.entries.size}" to said(tr = "bölüm", en = "sections"),
        percent(generatedLineCoverage) to said(tr = "test kapsaması", en = "test coverage")
    )
    DemoGrid(items = numbers, minCell = NUMBER_CELL, maxColumns = numbers.size) { (figure, label), fill ->
        PantrixCard(modifier = fill, variant = CardVariant.Outlined) {
            PantrixText(text = figure, style = PantrixTheme.typography.headline)
            PantrixText(
                text = label,
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/** Yüzdenin onda biri olarak [tenths], uygulamanın dilinin yazdığı gibi: `%98,1`, `98.1%`. */
@Composable
@ReadOnlyComposable
private fun percent(tenths: Int): String {
    val whole = tenths / TENTHS
    val tenth = tenths % TENTHS
    return said(tr = "%$whole,$tenth", en = "$whole.$tenth%")
}

/** Kütüphanenin bir uygulamaya nasıl kurulduğu: tema, içinde bir scaffold, içinde bileşenler. */
@Composable
private fun GettingStarted() {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        SectionTitle(
            title = said(tr = "Başlarken", en = "Getting started"),
            summary = said(
                tr = "Bir uygulama `PantrixTheme` ile başlar: renkleri, yazı ölçeğini, boşlukları ve dokunma " +
                    "ölçülerini içindeki her bileşene o verir. Sayfanın iskeleti bir `PantrixScaffold`'dur.",
                en = "An app starts with `PantrixTheme`: it gives every component inside it the colours, the type " +
                    "scale, the spacing and the touch measures. The page's frame is a `PantrixScaffold`."
            )
        )
        CodeBlock(code = GETTING_STARTED.here, tagKey = "copy_getting_started")
    }
}

/** Sayfaların bölümleri: her biri kataloğu kendi bölümüne süzülmüş olarak açan bir kart. */
@Composable
private fun Categories(onBrowse: (DemoCategory?) -> Unit) {
    val spacing = PantrixTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        SectionTitle(
            title = said(tr = "Bölümler", en = "Sections"),
            summary = said(
                tr = "Her sayfa aynı düzendedir: bileşenin ne olduğu, özellikleri, açıklamalı canlı örnekleri ve " +
                    "onları çizen kod, ve parametreleriyle API'si.",
                en = "Every page has the same layout: what the component is, its features, its described live " +
                    "examples with the code that draws them, and its API with its parameters."
            )
        )
        DemoGrid(items = DemoCategory.entries) { category, fill ->
            PantrixCard(
                modifier = fill,
                variant = CardVariant.Outlined,
                onClick = { onBrowse(category) },
                tagKey = category.key
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(ICON_TILE)
                            .background(PantrixTheme.colors.primary.container, PantrixTheme.shapes.md),
                        contentAlignment = Alignment.Center
                    ) {
                        PantrixIcon(
                            imageVector = category.icon,
                            contentDescription = null,
                            tint = PantrixTheme.colors.primary.onContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val pages = category.components.size
                        PantrixText(text = category.title.here, style = PantrixTheme.typography.callout)
                        PantrixText(
                            text = said(tr = "$pages sayfa", en = if (pages == 1) "1 page" else "$pages pages"),
                            style = PantrixTheme.typography.caption,
                            color = PantrixTheme.colors.textSecondary
                        )
                    }
                }
                PantrixText(
                    text = category.summary.here,
                    modifier = Modifier.padding(top = spacing.sm),
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        }
    }
}

/**
 * "Başlarken"de gösterilen kod, iki dilde: aynı kod, içindeki üç metin Türkçe ya da İngilizce. Bir örneğin kodu gibi
 * kaynaktan okunmaz: bir uygulamanın tamamıdır ve bu uygulamanın içinde çizilecek bir şey değildir.
 */
private val GETTING_STARTED: Bilingual = Bilingual(
    tr = gettingStarted(title = "Merhaba", button = "Selam ver", message = "Merhaba, Pantrix!"),
    en = gettingStarted(title = "Hello", button = "Say hello", message = "Hello, Pantrix!")
)

private fun gettingStarted(
    title: String,
    button: String,
    message: String
): String =
    """
    class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()
            setContent { App() }
        }
    }

    @Composable
    fun App() {
        PantrixTheme {
            val snackbars = rememberPantrixSnackbarState()
            val scope = rememberCoroutineScope()
            PantrixScaffold(
                topBar = { insets -> PantrixTopBar(title = "$title", insets = insets) },
                snackbars = snackbars
            ) { padding ->
                PantrixButton(
                    text = "$button",
                    onClick = { scope.launch { snackbars.show(message = "$message") } },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
    """.trimIndent()

private val NUMBER_CELL = 140.dp
private val ICON_TILE = 40.dp

/** Bir yüzdedeki ondalar: kapsama yüzdenin onda biri olarak yazılır. */
private const val TENTHS = 10
